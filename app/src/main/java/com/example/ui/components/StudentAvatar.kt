package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.VerifiedGreen
import kotlin.math.abs

/**
 * 8 Vibrant, high-contrast Material 3 harmonic gradient pairs for initials avatars.
 * Derived deterministically from student name hash to give every student a distinct personal aesthetic.
 */
private val AVATAR_GRADIENTS = listOf(
    Pair(Color(0xFF1E3C72), Color(0xFF2A5298)), // Maharashtra Royal Navy
    Pair(Color(0xFFE65100), Color(0xFFFF9800)), // Saffron Amber
    Pair(Color(0xFF0F766E), Color(0xFF14B8A6)), // Emerald Teal
    Pair(Color(0xFF5B21B6), Color(0xFF7C3AED)), // Royal Purple
    Pair(Color(0xFF1D4ED8), Color(0xFF38BDF8)), // Sky Azure
    Pair(Color(0xFF9F1239), Color(0xFFFB7185)), // Crimson Rose
    Pair(Color(0xFF334155), Color(0xFF64748B)), // Steel Slate
    Pair(Color(0xFF065F46), Color(0xFF10B981))  // Growth Green
)

/**
 * Derives a consistent, elegant gradient pair based on student name or ID
 */
fun getAvatarGradient(nameOrId: String): Pair<Color, Color> {
    if (nameOrId.isBlank()) return AVATAR_GRADIENTS[0]
    val hashIndex = abs(nameOrId.hashCode()) % AVATAR_GRADIENTS.size
    return AVATAR_GRADIENTS[hashIndex]
}

/**
 * Standalone Initials Avatar displaying clean typography over a gradient canvas.
 */
@Composable
fun InitialsAvatar(
    name: String,
    size: Dp = 48.dp,
    shape: Shape = CircleShape,
    modifier: Modifier = Modifier
) {
    val (color1, color2) = remember(name) { getAvatarGradient(name) }
    val initials = remember(name) {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return@remember "MH"
        val parts = trimmed.split("\\s+".toRegex()).filter { it.isNotBlank() }
        when {
            parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
            parts.size == 1 && parts[0].isNotEmpty() -> "${parts[0].take(2)}".uppercase()
            else -> "MH"
        }
    }

    val fontSize = (size.value * 0.40f).coerceIn(10f, 44f).sp

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(color1, color2)
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.25f), shape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            letterSpacing = if (initials.length > 1) 0.5.sp else 0.sp
        )
    }
}

/**
 * Universal Student Avatar:
 * Loads uploaded photo (remote URL or offline local cache) using Coil.
 * Seamlessly falls back to crisp InitialsAvatar if no photo is available or if offline/error.
 */
@Composable
fun StudentAvatar(
    name: String,
    photoUrl: String? = null,
    localCacheUri: String? = null,
    size: Dp = 48.dp,
    shape: Shape = CircleShape,
    elevation: Dp = 0.dp,
    borderColor: Color = Color.Transparent,
    borderWidth: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    testTag: String = "student_avatar",
    modifier: Modifier = Modifier,
    badge: (@Composable BoxScope.() -> Unit)? = null
) {
    val context = LocalContext.current
    val imageTarget = remember(photoUrl, localCacheUri) {
        when {
            !localCacheUri.isNullOrBlank() -> localCacheUri
            !photoUrl.isNullOrBlank() -> photoUrl
            else -> null
        }
    }

    var isImageError by remember(imageTarget) { mutableStateOf(false) }

    val baseModifier = modifier
        .size(size)
        .then(if (elevation > 0.dp) Modifier.shadow(elevation, shape) else Modifier)
        .clip(shape)
        .then(if (borderWidth > 0.dp) Modifier.border(borderWidth, borderColor, shape) else Modifier)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .testTag(testTag)

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (!imageTarget.isNullOrBlank() && !isImageError) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(imageTarget)
                    .crossfade(true)
                    .build(),
                contentDescription = "Profile Photo of $name",
                contentScale = ContentScale.Crop,
                modifier = baseModifier,
                loading = {
                    InitialsAvatar(name = name, size = size, shape = shape)
                },
                error = {
                    isImageError = true
                    InitialsAvatar(name = name, size = size, shape = shape)
                }
            )
        } else {
            InitialsAvatar(
                name = name,
                size = size,
                shape = shape,
                modifier = baseModifier
            )
        }

        // Optional badge overlay (e.g. edit camera icon or verified checkmark)
        if (badge != null) {
            badge()
        }
    }
}

/**
 * Editable Student Avatar with prominent Camera badge overlay & progress loading support
 */
@Composable
fun EditableStudentAvatar(
    name: String,
    photoUrl: String? = null,
    localCacheUri: String? = null,
    size: Dp = 100.dp,
    isUploading: Boolean = false,
    uploadProgress: Float = 0f,
    onClickChangePhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clickable(onClick = onClickChangePhoto)
            .testTag("editable_student_avatar"),
        contentAlignment = Alignment.Center
    ) {
        StudentAvatar(
            name = name,
            photoUrl = photoUrl,
            localCacheUri = localCacheUri,
            size = size,
            elevation = 4.dp,
            borderWidth = 2.dp,
            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        )

        // Upload progress ring indicator
        if (isUploading) {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { uploadProgress.coerceIn(0.1f, 1.0f) },
                    modifier = Modifier.size(size * 0.7f),
                    color = AccentSaffron,
                    strokeWidth = 3.dp
                )
            }
        } else {
            // Edit camera badge icon on bottom right
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(size * 0.32f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Change Photo",
                        modifier = Modifier.size(size * 0.18f),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}
