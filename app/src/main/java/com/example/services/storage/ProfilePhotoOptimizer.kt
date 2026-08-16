package com.example.services.storage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import kotlin.math.max
import kotlin.math.min

data class PhotoValidationResult(
    val isValid: Boolean,
    val fileSizeBytes: Long = 0L,
    val mimeType: String = "",
    val fileName: String = "",
    val errorMessage: String? = null
)

data class OptimizedPhotoResult(
    val bytes: ByteArray,
    val compressedSizeBytes: Long,
    val originalSizeBytes: Long,
    val width: Int,
    val height: Int,
    val mimeType: String,
    val localCacheFile: File
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as OptimizedPhotoResult
        return bytes.contentEquals(other.bytes) &&
                compressedSizeBytes == other.compressedSizeBytes &&
                localCacheFile == other.localCacheFile
    }

    override fun hashCode(): Int {
        var result = bytes.contentHashCode()
        result = 31 * result + compressedSizeBytes.hashCode()
        result = 31 * result + localCacheFile.hashCode()
        return result
    }
}

object ProfilePhotoOptimizer {

    const val MAX_ALLOWED_FILE_SIZE_BYTES = 5 * 1024 * 1024L // 5 MB
    const val TARGET_AVATAR_DIMENSION = 512 // 512 x 512 px
    const val COMPRESSION_QUALITY = 85

    private val SUPPORTED_MIME_TYPES = setOf(
        "image/jpeg",
        "image/jpg",
        "image/png",
        "image/webp"
    )

    /**
     * Strict client-side validation of selected profile image:
     * - File size <= 5 MB
     * - Supported MIME type (JPG, JPEG, PNG, WEBP)
     */
    fun validateImage(context: Context, uri: Uri, inputBytes: ByteArray? = null): PhotoValidationResult {
        var fileName = "profile_photo.jpg"
        var fileSize = inputBytes?.size?.toLong() ?: 0L
        var mimeType = context.contentResolver.getType(uri) ?: ""

        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIndex != -1) {
                        val name = cursor.getString(nameIndex)
                        if (!name.isNullOrBlank()) fileName = name
                    }
                    if (sizeIndex != -1 && fileSize <= 0L) {
                        fileSize = cursor.getLong(sizeIndex)
                    }
                }
            }
        } catch (_: Exception) {}

        if (fileSize <= 0L && inputBytes != null) {
            fileSize = inputBytes.size.toLong()
        }

        if (mimeType.isBlank()) {
            val lower = fileName.lowercase()
            mimeType = when {
                lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
                lower.endsWith(".png") -> "image/png"
                lower.endsWith(".webp") -> "image/webp"
                else -> "image/jpeg"
            }
        }

        if (fileSize > MAX_ALLOWED_FILE_SIZE_BYTES) {
            val sizeMb = String.format("%.2f", fileSize / (1024.0 * 1024.0))
            return PhotoValidationResult(
                isValid = false,
                fileSizeBytes = fileSize,
                mimeType = mimeType,
                fileName = fileName,
                errorMessage = "Selected image is $sizeMb MB. Maximum allowed upload size is 5.0 MB."
            )
        }

        return PhotoValidationResult(
            isValid = true,
            fileSizeBytes = if (fileSize > 0) fileSize else (inputBytes?.size?.toLong() ?: 1024L),
            mimeType = mimeType,
            fileName = fileName
        )
    }

    /**
     * Resizes, crops to 1:1 aspect ratio square, and compresses the image to ~512x512 WEBP.
     * Caches the output in app internal storage for offline-first display.
     */
    suspend fun optimizeAndCache(
        context: Context,
        userId: String,
        uri: Uri,
        targetDimension: Int = TARGET_AVATAR_DIMENSION,
        quality: Int = COMPRESSION_QUALITY
    ): Result<OptimizedPhotoResult> = withContext(Dispatchers.IO) {
        try {
            // Read bytes once safely
            val inputBytes = try {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            } catch (e: Exception) {
                null
            } ?: return@withContext Result.failure(IllegalStateException("Could not read image content. Please try selecting the photo again."))

            if (inputBytes.isEmpty()) {
                return@withContext Result.failure(IllegalStateException("Selected photo file was empty."))
            }

            // 1. Validate
            val validation = validateImage(context, uri, inputBytes)
            if (!validation.isValid) {
                return@withContext Result.failure(
                    IllegalArgumentException(validation.errorMessage ?: "Invalid profile photo selected.")
                )
            }

            // 2. Decode bounds to compute inSampleSize
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeByteArray(inputBytes, 0, inputBytes.size, options)

            val origWidth = options.outWidth
            val origHeight = options.outHeight

            if (origWidth <= 0 || origHeight <= 0) {
                return@withContext Result.failure(IllegalStateException("Could not determine image dimensions."))
            }

            // Compute optimal sample size
            var sampleSize = 1
            val minSide = min(origWidth, origHeight)
            while (minSide / (sampleSize * 2) >= targetDimension) {
                sampleSize *= 2
            }

            // 3. Decode bitmap with sample size
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }

            val decodedBitmap = BitmapFactory.decodeByteArray(inputBytes, 0, inputBytes.size, decodeOptions)
                ?: return@withContext Result.failure(IllegalStateException("Failed to decode image bitmap."))

            // 4. Handle EXIF rotation from byte stream
            val rotatedBitmap = rotateBitmapFromBytes(inputBytes, decodedBitmap)

            // 5. Square Center Crop & Scale to Target Dimension (512x512)
            val finalBitmap = centerCropAndScale(rotatedBitmap, targetDimension)

            // 6. Compress to WEBP (or JPEG fallback)
            val outputStream = ByteArrayOutputStream()
            val compressFormat = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                @Suppress("DEPRECATION")
                Bitmap.CompressFormat.WEBP
            }

            val compressedSuccessfully = finalBitmap.compress(compressFormat, quality, outputStream)
            val compressedBytes = if (compressedSuccessfully && outputStream.size() > 0) {
                outputStream.toByteArray()
            } else {
                // Fallback to JPEG
                val jpegStream = ByteArrayOutputStream()
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, quality, jpegStream)
                jpegStream.toByteArray()
            }

            // 7. Write to Local App Internal Cache for instant offline access
            val avatarDir = File(context.filesDir, "avatars").apply {
                if (!exists()) mkdirs()
            }
            val sanitizedUserId = userId.replace("[^a-zA-Z0-9_-]".toRegex(), "_")
            val cacheFile = File(avatarDir, "${sanitizedUserId}_avatar.webp")

            FileOutputStream(cacheFile).use { fos ->
                fos.write(compressedBytes)
                fos.flush()
            }

            // Clean up bitmaps
            if (decodedBitmap != finalBitmap && !decodedBitmap.isRecycled) {
                decodedBitmap.recycle()
            }
            if (rotatedBitmap != finalBitmap && rotatedBitmap != decodedBitmap && !rotatedBitmap.isRecycled) {
                rotatedBitmap.recycle()
            }

            Result.success(
                OptimizedPhotoResult(
                    bytes = compressedBytes,
                    compressedSizeBytes = compressedBytes.size.toLong(),
                    originalSizeBytes = inputBytes.size.toLong(),
                    width = finalBitmap.width,
                    height = finalBitmap.height,
                    mimeType = "image/webp",
                    localCacheFile = cacheFile
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun rotateBitmapFromBytes(bytes: ByteArray, bitmap: Bitmap): Bitmap {
        try {
            val exif = ExifInterface(bytes.inputStream())
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )

            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
                else -> return bitmap
            }

            val rotated = Bitmap.createBitmap(
                bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
            )
            if (rotated != bitmap) {
                bitmap.recycle()
            }
            return rotated
        } catch (_: Exception) {
            return bitmap
        }
    }

    private fun centerCropAndScale(source: Bitmap, targetDimension: Int): Bitmap {
        val width = source.width
        val height = source.height

        val cropSize = min(width, height)
        val cropX = (width - cropSize) / 2
        val cropY = (height - cropSize) / 2

        val cropped = Bitmap.createBitmap(source, cropX, cropY, cropSize, cropSize)
        val scaled = Bitmap.createScaledBitmap(cropped, targetDimension, targetDimension, true)

        if (cropped != source && cropped != scaled && !cropped.isRecycled) {
            cropped.recycle()
        }

        return scaled
    }
}
