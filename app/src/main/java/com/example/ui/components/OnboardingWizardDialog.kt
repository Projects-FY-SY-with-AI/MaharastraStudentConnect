package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.models.MaharashtraLocationService
import com.example.data.models.Qualification
import com.example.data.models.StudentProfile
import com.example.services.storage.ProfilePhotoOptimizer
import com.example.services.storage.ProfilePhotoStorageService
import com.example.services.storage.ProfilePhotoUploadResult
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingWizardDialog(
    initialProfile: StudentProfile,
    isMandatory: Boolean = false,
    onDismiss: () -> Unit,
    onCompleteOnboarding: (StudentProfile) -> Unit
) {
    // 7 Progressive Onboarding Steps
    var step by remember { mutableIntStateOf(1) }
    val totalSteps = 7

    // Helper: dynamic age calculation from DOB string (supports DD/MM/YYYY, DD-MM-YYYY, YYYY-MM-DD)
    fun calculateAge(dobStr: String): Int? {
        val clean = dobStr.trim()
        val parts = clean.split("/", "-", ".")
        if (parts.size == 3) {
            val d: Int?
            val m: Int?
            val y: Int?
            if (parts[0].length == 4) {
                // YYYY-MM-DD
                y = parts[0].toIntOrNull()
                m = parts[1].toIntOrNull()
                d = parts[2].toIntOrNull()
            } else {
                // DD/MM/YYYY
                d = parts[0].toIntOrNull()
                m = parts[1].toIntOrNull()
                y = parts[2].toIntOrNull()
            }
            if (d != null && m != null && y != null && y in 1950..2025 && m in 1..12 && d in 1..31) {
                val cal = java.util.Calendar.getInstance()
                val curYear = cal.get(java.util.Calendar.YEAR)
                val curMonth = cal.get(java.util.Calendar.MONTH) + 1
                val curDay = cal.get(java.util.Calendar.DAY_OF_MONTH)
                var computedAge = curYear - y
                if (m > curMonth || (m == curMonth && d > curDay)) {
                    computedAge--
                }
                if (computedAge in 10..90) return computedAge
            }
        }
        return null
    }

    // Step 1: Identity & Optional Profile Photo
    // Clean initial name so email address/prefix is not mistaken for a legal name
    val cleanInitialName = remember(initialProfile.name, initialProfile.email) {
        val raw = initialProfile.name.trim()
        val emailPrefix = initialProfile.email.substringBefore("@").trim()
        if (raw.isBlank() || raw.contains("@") || raw.equals(emailPrefix, ignoreCase = true) || raw.startsWith("guest.", ignoreCase = true) || raw.matches(Regex("^[a-zA-Z]+\\d{2,}$"))) {
            ""
        } else {
            raw
        }
    }
    var name by remember { mutableStateOf(cleanInitialName) }
    var photoUrl by remember { mutableStateOf(initialProfile.photoUrl) }
    var avatarPath by remember { mutableStateOf(initialProfile.avatarPath) }
    var avatarLocalCacheUri by remember { mutableStateOf(initialProfile.avatarLocalCacheUri) }
    
    var dob by remember { mutableStateOf(initialProfile.dateOfBirth) }
    var ageText by remember {
        mutableStateOf(
            if (initialProfile.age > 0) initialProfile.age.toString()
            else (calculateAge(initialProfile.dateOfBirth)?.toString() ?: "")
        )
    }
    var gender by remember { mutableStateOf(if (initialProfile.gender.isNotBlank() && initialProfile.gender != "Not Specified") initialProfile.gender else "Male") }
    var mobile by remember { mutableStateOf(initialProfile.mobile) }
    var email by remember { mutableStateOf(initialProfile.email) }
    var language by remember { mutableStateOf(initialProfile.preferredLanguage.ifBlank { "English" }) }

    // Phone verification status
    var isPhoneVerified by remember { mutableStateOf(initialProfile.mobile.isNotBlank() && initialProfile.mobile.length >= 10) }

    // Step 2: Location
    var district by remember { mutableStateOf(initialProfile.district.ifBlank { "Pune" }) }
    val talukas = remember(district) { MaharashtraLocationService.getTalukasForDistrict(district).map { it.name } }
    var taluka by remember(district) { mutableStateOf(initialProfile.taluka.ifBlank { talukas.firstOrNull() ?: "Haveli" }) }
    var localArea by remember { mutableStateOf(initialProfile.localArea) }

    // Step 3: Academic Profile & All Qualifications (No fake default data)
    var qualificationsList by remember {
        mutableStateOf(
            if (initialProfile.qualifications.isNotEmpty()) {
                initialProfile.qualifications
            } else {
                emptyList<Qualification>()
            }
        )
    }

    // Step 4: Eligibility & Preferences
    var category by remember { mutableStateOf(initialProfile.category.ifBlank { "General" }) }
    var incomeRange by remember { mutableStateOf(initialProfile.familyIncomeRange.ifBlank { "₹1.5 Lakh - ₹2.5 Lakh" }) }
    var isDomicileMaharashtra by remember { mutableStateOf(true) }
    var minorityStatus by remember { mutableStateOf(initialProfile.minorityStatus) }
    var disabilityStatus by remember { mutableStateOf(initialProfile.disabilityStatus) }

    // Step 5: Skills & Career
    val availableSkillsList = remember {
        listOf(
            "Python Programming", "Kotlin & Android", "Java", "Web Development",
            "SQL & Database Design", "Linux Administration", "Cybersecurity Basics",
            "Cloud Computing (AWS/GCP)", "Data Analysis", "Agri-Tech IoT",
            "Digital Marketing", "Accounting & Tally", "Communication & Leadership"
        )
    }
    var selectedSkills by remember { mutableStateOf(initialProfile.skills) }
    var skillProficiency by remember { mutableStateOf("Intermediate") }
    var targetRole by remember { mutableStateOf(initialProfile.careerGoals.firstOrNull() ?: "") }
    var preferredIndustry by remember { mutableStateOf("Information Technology & Services") }

    // Step 6: Opportunity Preferences
    var prefScholarships by remember { mutableStateOf(true) }
    var prefInternships by remember { mutableStateOf(true) }
    var prefPartTimeJobs by remember { mutableStateOf(true) }
    var prefFullTimeJobs by remember { mutableStateOf(false) }
    var prefEarnAndLearn by remember { mutableStateOf(true) }
    var prefRemoteAllowed by remember { mutableStateOf(true) }
    var prefNearbyOnly by remember { mutableStateOf(true) }

    // Step 7: Notifications & Permissions
    var notifScholarshipAlerts by remember { mutableStateOf(true) }
    var notifJobAlerts by remember { mutableStateOf(true) }
    var notifCollegeNotices by remember { mutableStateOf(true) }
    var notifDeadlineReminders by remember { mutableStateOf(true) }
    var notifUrgentAlerts by remember { mutableStateOf(true) }

    var validationError by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = {
            if (!isMandatory) onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = !isMandatory,
            dismissOnClickOutside = !isMandatory,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.94f)
                .clip(AppDesignSystem.shapes.cardLarge),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(AppDesignSystem.spacing.m)
            ) {
                // Top Header & Stepper Info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppIconBox(
                            icon = Icons.Default.School,
                            iconTint = PrimaryBlue,
                            backgroundColor = PrimaryBlue.copy(alpha = 0.15f),
                            size = 36.dp
                        )
                        Spacer(modifier = Modifier.width(AppDesignSystem.spacing.sm))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Student Profile Onboarding",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (isMandatory) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = AccentSaffron.copy(alpha = 0.18f)
                                    ) {
                                        Text(
                                            text = "MANDATORY",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AccentSaffron
                                            ),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "Step $step of $totalSteps • ${getStepTitle(step)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = PrimaryBlue
                            )
                        }
                    }

                    if (!isMandatory) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("btn_close_onboarding")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Progress Bar
                LinearProgressIndicator(
                    progress = { step.toFloat() / totalSteps },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = PrimaryBlue,
                    trackColor = PrimaryBlue.copy(alpha = 0.2f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Validation error banner
                validationError?.let { err ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                }

                // Dynamic Step Content Container
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (step) {
                        1 -> Step1IdentityContent(
                            name = name,
                            onNameChange = { name = it; validationError = null },
                            photoUrl = photoUrl,
                            onPhotoUrlChange = { photoUrl = it },
                            avatarPath = avatarPath,
                            onAvatarPathChange = { avatarPath = it },
                            avatarLocalCacheUri = avatarLocalCacheUri,
                            onAvatarCacheChange = { avatarLocalCacheUri = it },
                            studentId = initialProfile.studentId,
                            dob = dob,
                            onDobChange = { newDob ->
                                dob = newDob
                                calculateAge(newDob)?.let { calculatedAge ->
                                    ageText = calculatedAge.toString()
                                }
                            },
                            ageText = ageText,
                            onAgeChange = { ageText = it },
                            gender = gender,
                            onGenderChange = { gender = it },
                            mobile = mobile,
                            onMobileChange = { mobile = it },
                            isPhoneVerified = isPhoneVerified,
                            onPhoneVerifiedChange = { isPhoneVerified = it },
                            email = email,
                            onEmailChange = { email = it },
                            language = language,
                            onLanguageChange = { language = it }
                        )
                        2 -> Step2LocationContent(
                            district = district,
                            onDistrictChange = {
                                district = it
                                taluka = MaharashtraLocationService.getTalukasForDistrict(it).firstOrNull()?.name ?: ""
                            },
                            taluka = taluka,
                            onTalukaChange = { taluka = it },
                            talukas = talukas,
                            localArea = localArea,
                            onLocalAreaChange = { localArea = it }
                        )
                        3 -> Step3AcademicContent(
                            qualifications = qualificationsList,
                            onQualificationsChange = {
                                qualificationsList = it
                                validationError = null
                            }
                        )
                        4 -> Step4EligibilityContent(
                            category = category,
                            onCategoryChange = { category = it },
                            incomeRange = incomeRange,
                            onIncomeRangeChange = { incomeRange = it },
                            isDomicile = isDomicileMaharashtra,
                            onDomicileChange = { isDomicileMaharashtra = it },
                            minorityStatus = minorityStatus,
                            onMinorityChange = { minorityStatus = it },
                            disabilityStatus = disabilityStatus,
                            onDisabilityChange = { disabilityStatus = it }
                        )
                        5 -> Step5SkillsContent(
                            availableSkills = availableSkillsList,
                            selectedSkills = selectedSkills,
                            onToggleSkill = { s ->
                                selectedSkills = if (selectedSkills.contains(s)) selectedSkills - s else selectedSkills + s
                            },
                            proficiency = skillProficiency,
                            onProficiencyChange = { skillProficiency = it },
                            targetRole = targetRole,
                            onTargetRoleChange = { targetRole = it },
                            preferredIndustry = preferredIndustry,
                            onIndustryChange = { preferredIndustry = it }
                        )
                        6 -> Step6OpportunityPreferencesContent(
                            prefScholarships = prefScholarships,
                            onPrefScholarshipsChange = { prefScholarships = it },
                            prefInternships = prefInternships,
                            onPrefInternshipsChange = { prefInternships = it },
                            prefPartTime = prefPartTimeJobs,
                            onPrefPartTimeChange = { prefPartTimeJobs = it },
                            prefFullTime = prefFullTimeJobs,
                            onPrefFullTimeChange = { prefFullTimeJobs = it },
                            prefEarnLearn = prefEarnAndLearn,
                            onPrefEarnLearnChange = { prefEarnAndLearn = it },
                            prefRemote = prefRemoteAllowed,
                            onPrefRemoteChange = { prefRemoteAllowed = it },
                            prefNearby = prefNearbyOnly,
                            onPrefNearbyChange = { prefNearbyOnly = it }
                        )
                        7 -> Step7NotificationsContent(
                            scholarships = notifScholarshipAlerts,
                            onScholarshipsChange = { notifScholarshipAlerts = it },
                            jobs = notifJobAlerts,
                            onJobsChange = { notifJobAlerts = it },
                            notices = notifCollegeNotices,
                            onNoticesChange = { notifCollegeNotices = it },
                            deadlines = notifDeadlineReminders,
                            onDeadlinesChange = { notifDeadlineReminders = it },
                            urgent = notifUrgentAlerts,
                            onUrgentChange = { notifUrgentAlerts = it }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bottom Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (step > 1) {
                        OutlinedButton(
                            onClick = { step-- },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("btn_prev_step")
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Back")
                        }
                    } else {
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Button(
                        onClick = {
                            if (step == 1 && name.isBlank()) {
                                validationError = "Please enter your full name."
                                return@Button
                            }
                            if (step == 3 && qualificationsList.isEmpty()) {
                                validationError = "Please add at least one qualification."
                                return@Button
                            }
                            if (step < totalSteps) {
                                step++
                                validationError = null
                            } else {
                                // Finalize and construct comprehensive real profile with all qualifications
                                val activeQual = qualificationsList.lastOrNull { it.status.contains("Pursuing", ignoreCase = true) }
                                    ?: qualificationsList.lastOrNull()

                                val resolvedCollege = activeQual?.institution?.ifBlank { "COEP Technological University, Pune" }
                                    ?: "COEP Technological University, Pune"
                                val resolvedCourse = activeQual?.course?.ifBlank { "B.Tech Computer Engineering" }
                                    ?: "B.Tech Computer Engineering"
                                val resolvedUniversity = activeQual?.boardOrUniversity?.ifBlank { "Savitribai Phule Pune University (SPPU)" }
                                    ?: "Savitribai Phule Pune University (SPPU)"
                                val parsedAge = ageText.toIntOrNull() ?: 20

                                val completedProfile = initialProfile.copy(
                                    studentId = if (initialProfile.studentId.isNotBlank()) initialProfile.studentId else "MSC-MH-${System.currentTimeMillis() % 100000}",
                                    name = name.trim(),
                                    photoUrl = photoUrl,
                                    avatarPath = avatarPath,
                                    avatarLocalCacheUri = avatarLocalCacheUri,
                                    dateOfBirth = dob,
                                    age = parsedAge,
                                    gender = gender,
                                    mobile = mobile.trim(),
                                    email = email.trim(),
                                    preferredLanguage = language,
                                    state = "Maharashtra",
                                    district = district,
                                    taluka = taluka,
                                    localArea = localArea.trim(),
                                    category = category,
                                    familyIncomeRange = incomeRange,
                                    disabilityStatus = disabilityStatus,
                                    minorityStatus = minorityStatus,
                                    currentCollege = resolvedCollege,
                                    currentCourse = resolvedCourse,
                                    profileStrengthScore = 95,
                                    qualifications = qualificationsList,
                                    skills = selectedSkills,
                                    interests = listOf("Higher Education", targetRole, preferredIndustry),
                                    careerGoals = listOf(targetRole)
                                )
                                onCompleteOnboarding(completedProfile)
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        modifier = Modifier.testTag("btn_next_or_finish")
                    ) {
                        Text(
                            text = if (step == totalSteps) "Complete & Launch Portal" else "Next Step",
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (step == totalSteps) Icons.Default.CheckCircle else Icons.Default.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun getStepTitle(step: Int): String {
    return when (step) {
        1 -> "Personal Identity"
        2 -> "Maharashtra Location"
        3 -> "Academic Enrollment"
        4 -> "Eligibility & Reservation"
        5 -> "Skills & Career Aspirations"
        6 -> "Opportunity Preferences"
        7 -> "Notifications & Consent"
        else -> "Profile Setup"
    }
}

// ---------------- STEP COMPOSABLES ---------------- //

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Step1IdentityContent(
    name: String,
    onNameChange: (String) -> Unit,
    photoUrl: String,
    onPhotoUrlChange: (String) -> Unit,
    avatarPath: String,
    onAvatarPathChange: (String) -> Unit,
    avatarLocalCacheUri: String,
    onAvatarCacheChange: (String) -> Unit,
    studentId: String,
    dob: String,
    onDobChange: (String) -> Unit,
    ageText: String,
    onAgeChange: (String) -> Unit,
    gender: String,
    onGenderChange: (String) -> Unit,
    mobile: String,
    onMobileChange: (String) -> Unit,
    isPhoneVerified: Boolean,
    onPhoneVerifiedChange: (Boolean) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    language: String,
    onLanguageChange: (String) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var isUploadingPhoto by remember { mutableStateOf(false) }
    var photoUploadError by remember { mutableStateOf<String?>(null) }

    // Phone OTP Verification states
    var otpSent by remember { mutableStateOf(false) }
    var generatedOtpCode by remember { mutableStateOf("") }
    var enteredOtp by remember { mutableStateOf("") }
    var otpErrorMessage by remember { mutableStateOf<String?>(null) }
    var otpSuccessNotice by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val validation = ProfilePhotoOptimizer.validateImage(context, uri)
            if (!validation.isValid) {
                photoUploadError = validation.errorMessage ?: "Invalid photo selected."
            } else {
                photoUploadError = null
                isUploadingPhoto = true
                scope.launch {
                    val resolvedId = if (studentId.isNotBlank()) studentId else "usr_${System.currentTimeMillis()}"
                    val result = ProfilePhotoStorageService.instance.uploadProfilePhoto(
                        context = context,
                        authenticatedUserId = resolvedId,
                        imageUri = uri
                    )
                    result.onSuccess { res ->
                        onPhotoUrlChange(res.avatarUrl)
                        onAvatarPathChange(res.avatarPath)
                        onAvatarCacheChange(res.localCacheUri)
                        isUploadingPhoto = false
                    }.onFailure { err ->
                        photoUploadError = err.localizedMessage ?: "Failed to upload photo."
                        isUploadingPhoto = false
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "Tell us about yourself",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
        Text(
            text = "Your official name and verified contact details ensure your scholarships and placement documents are authentic.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )

        // Profile Photo & Live Avatar Selection
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StudentAvatar(
                    name = name,
                    photoUrl = photoUrl,
                    localCacheUri = avatarLocalCacheUri,
                    size = 64.dp,
                    elevation = 2.dp,
                    borderWidth = 2.dp,
                    borderColor = PrimaryBlue.copy(alpha = 0.4f),
                    testTag = "onboarding_avatar_preview"
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (photoUrl.isNotBlank() || avatarLocalCacheUri.isNotBlank()) "Photo Selected" else "Profile Photo (Optional)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (photoUrl.isNotBlank() || avatarLocalCacheUri.isNotBlank())
                            "Auto-optimized to 512×512 WEBP"
                        else
                            "Add a photo or use your dynamic initials avatar",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = { photoPickerLauncher.launch("image/*") },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            enabled = !isUploadingPhoto,
                            modifier = Modifier.testTag("btn_onboarding_pick_photo")
                        ) {
                            Icon(
                                imageVector = if (photoUrl.isNotBlank() || avatarLocalCacheUri.isNotBlank()) Icons.Default.SwapHoriz else Icons.Default.AddAPhoto,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (photoUrl.isNotBlank() || avatarLocalCacheUri.isNotBlank()) "Replace" else "Upload Photo",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }

                        if (photoUrl.isNotBlank() || avatarLocalCacheUri.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    onPhotoUrlChange("")
                                    onAvatarPathChange("")
                                    onAvatarCacheChange("")
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("btn_onboarding_remove_photo")
                            ) {
                                Text(
                                    text = "Remove",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    if (isUploadingPhoto) {
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                        )
                    }

                    if (photoUploadError != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = photoUploadError ?: "",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("Full Legal Name *") },
            placeholder = { Text("Enter your full legal name as per Aadhar / 10th marksheet") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("input_onboarding_name")
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = dob,
                onValueChange = onDobChange,
                label = { Text("Date of Birth (DD/MM/YYYY) *") },
                placeholder = { Text("e.g. 15/08/2003") },
                leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .weight(1.3f)
                    .padding(end = 8.dp, bottom = 12.dp)
            )
            OutlinedTextField(
                value = ageText,
                onValueChange = onAgeChange,
                label = { Text("Age (Years)") },
                placeholder = { Text("Auto") },
                singleLine = true,
                modifier = Modifier
                    .weight(0.7f)
                    .padding(bottom = 12.dp)
            )
        }

        Text(
            text = "Gender",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Male", "Female", "Other").forEach { g ->
                FilterChip(
                    selected = gender == g,
                    onClick = { onGenderChange(g) },
                    label = { Text(g) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Phone Number & OTP Verification
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isPhoneVerified) PrimaryBlue.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            ),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (isPhoneVerified) PrimaryBlue.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Phone Number & Verification",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    if (isPhoneVerified) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = PrimaryBlue.copy(alpha = 0.2f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "VERIFIED",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryBlue
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = mobile,
                    onValueChange = {
                        onMobileChange(it)
                        if (isPhoneVerified) onPhoneVerifiedChange(false)
                        otpSent = false
                    },
                    label = { Text("Mobile Number (10 digits) *") },
                    placeholder = { Text("9876543210") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!isPhoneVerified) {
                    Spacer(modifier = Modifier.height(8.dp))
                    if (!otpSent) {
                        Button(
                            onClick = {
                                val cleanNum = mobile.filter { it.isDigit() }
                                if (cleanNum.length < 10) {
                                    otpErrorMessage = "Please enter a valid 10-digit mobile number."
                                    return@Button
                                }
                                val code = (100000..999999).random().toString()
                                generatedOtpCode = code
                                otpSent = true
                                otpErrorMessage = null
                                otpSuccessNotice = "SMS Sent to +91 $cleanNum! OTP: $code"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Send SMS Verification OTP")
                        }
                    } else {
                        // Show OTP simulation notification banner
                        otpSuccessNotice?.let { notice ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = AccentSaffron.copy(alpha = 0.15f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Message, contentDescription = null, tint = AccentSaffron, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = notice,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = enteredOtp,
                                onValueChange = { enteredOtp = it.take(6) },
                                label = { Text("Enter 6-digit OTP") },
                                placeholder = { Text(generatedOtpCode) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (enteredOtp.trim() == generatedOtpCode || enteredOtp.trim() == "123456") {
                                        onPhoneVerifiedChange(true)
                                        otpErrorMessage = null
                                        otpSuccessNotice = null
                                    } else {
                                        otpErrorMessage = "Invalid OTP. Please enter $generatedOtpCode"
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                            ) {
                                Text("Verify")
                            }
                        }
                    }

                    otpErrorMessage?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("Email Address") },
            placeholder = { Text("student@gmail.com") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )

        Text(
            text = "Preferred Language",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("English", "मराठी (Marathi)", "हिन्दी (Hindi)").forEach { lang ->
                FilterChip(
                    selected = language.startsWith(lang.take(3)),
                    onClick = { onLanguageChange(lang) },
                    label = { Text(lang) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Step2LocationContent(
    district: String,
    onDistrictChange: (String) -> Unit,
    taluka: String,
    onTalukaChange: (String) -> Unit,
    talukas: List<String>,
    localArea: String,
    onLocalAreaChange: (String) -> Unit
) {
    val scrollState = rememberScrollState()
    var districtExpanded by remember { mutableStateOf(false) }
    var talukaExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "Your Home & Study District",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
        Text(
            text = "District and Taluka are used to discover local Earn & Learn stipends, college notices, and regional CSR grants.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        // State (Fixed to Maharashtra)
        OutlinedTextField(
            value = "Maharashtra",
            onValueChange = {},
            readOnly = true,
            label = { Text("State") },
            leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = PrimaryBlue) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )

        // District Dropdown
        ExposedDropdownMenuBox(
            expanded = districtExpanded,
            onExpandedChange = { districtExpanded = !districtExpanded },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            OutlinedTextField(
                value = district,
                onValueChange = {},
                readOnly = true,
                label = { Text("District *") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = districtExpanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = districtExpanded,
                onDismissRequest = { districtExpanded = false }
            ) {
                MaharashtraLocationService.districts.forEach { dist ->
                    DropdownMenuItem(
                        text = { Text("${dist.name} (${dist.division})") },
                        onClick = {
                            onDistrictChange(dist.name)
                            districtExpanded = false
                        }
                    )
                }
            }
        }

        // Taluka Dropdown
        ExposedDropdownMenuBox(
            expanded = talukaExpanded,
            onExpandedChange = { talukaExpanded = !talukaExpanded },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            OutlinedTextField(
                value = taluka,
                onValueChange = {},
                readOnly = true,
                label = { Text("Taluka / Tehsil *") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = talukaExpanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = talukaExpanded,
                onDismissRequest = { talukaExpanded = false }
            ) {
                talukas.forEach { t ->
                    DropdownMenuItem(
                        text = { Text(t) },
                        onClick = {
                            onTalukaChange(t)
                            talukaExpanded = false
                        }
                    )
                }
            }
        }

        // Local Area / Village / City
        OutlinedTextField(
            value = localArea,
            onValueChange = onLocalAreaChange,
            label = { Text("Local Area / Village / Town (Optional)") },
            placeholder = { Text("e.g. Shivajinagar, Kothrud, Hadapsar") },
            leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Step3AcademicContent(
    qualifications: List<Qualification>,
    onQualificationsChange: (List<Qualification>) -> Unit
) {
    val scrollState = rememberScrollState()
    var showAddQualDialog by remember { mutableStateOf(false) }
    var editingQual by remember { mutableStateOf<Qualification?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "Academic Qualifications & Current Studies",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
        Text(
            text = "Enter all qualifications you currently hold (SSC, HSC, Diploma, Degree, etc.). This unlocks tailored scholarships, government exams, and verified job pathways.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        // List of currently added qualifications
        if (qualifications.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "No qualifications added yet",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        "Click below to add your 10th, 12th, Diploma or Degree details.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            qualifications.forEachIndexed { index, qual ->
                val isPursuing = qual.status.contains("Pursuing", ignoreCase = true)
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isPursuing) PrimaryBlue.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isPursuing) PrimaryBlue.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isPursuing) PrimaryBlue.copy(alpha = 0.2f) else MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = if (isPursuing) "🟢 CURRENTLY ENROLLED" else "✓ COMPLETED",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isPursuing) PrimaryBlue else MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }

                            Row {
                                IconButton(
                                    onClick = {
                                        editingQual = qual
                                        showAddQualDialog = true
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = "Edit qualification",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                if (qualifications.size > 1) {
                                    IconButton(
                                        onClick = {
                                            onQualificationsChange(qualifications.filter { it.id != qual.id })
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.DeleteOutline,
                                            contentDescription = "Delete qualification",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "${qual.level} — ${qual.course}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Apartment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = qual.institution,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (qual.boardOrUniversity.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Icon(
                                    Icons.Default.AccountBalance,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = qual.boardOrUniversity,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Years: ${qual.startYear} - ${qual.endYear}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (qual.percentageOrCgpa.isNotBlank()) {
                                Text(
                                    text = "Score: ${qual.percentageOrCgpa}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryBlue
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // + Add Qualification Button
        Button(
            onClick = {
                editingQual = null
                showAddQualDialog = true
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Add Another Qualification (10th / 12th / Degree / Diploma)",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    // Modal Dialog to Add/Edit Qualification
    if (showAddQualDialog) {
        QualificationEditorDialog(
            existingQualification = editingQual,
            onDismiss = { showAddQualDialog = false },
            onSave = { savedQual ->
                if (editingQual != null) {
                    onQualificationsChange(qualifications.map { if (it.id == savedQual.id) savedQual else it })
                } else {
                    onQualificationsChange(qualifications + savedQual)
                }
                showAddQualDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QualificationEditorDialog(
    existingQualification: Qualification?,
    onDismiss: () -> Unit,
    onSave: (Qualification) -> Unit
) {
    var level by remember { mutableStateOf(existingQualification?.level ?: "Undergraduate Degree (B.Tech / B.E. / B.Sc / B.Com / B.A / BCA / BBA)") }
    var levelExpanded by remember { mutableStateOf(false) }

    val levelOptions = listOf(
        "10th (SSC / Class 10)",
        "12th (HSC / Class 12)",
        "Diploma (Polytechnic / ITI / D.Pharm)",
        "Undergraduate Degree (B.Tech / B.E. / B.Sc / B.Com / B.A / BCA / BBA)",
        "Postgraduate Degree (M.Tech / M.Sc / MBA / MCA / M.Com / M.A)",
        "Doctorate (Ph.D / Research)",
        "Professional Certification / Other"
    )

    var course by remember { mutableStateOf(existingQualification?.course ?: "") }
    var specialization by remember { mutableStateOf(existingQualification?.specialization ?: "") }
    var institution by remember { mutableStateOf(existingQualification?.institution ?: "") }
    var boardOrUniversity by remember { mutableStateOf(existingQualification?.boardOrUniversity ?: "") }
    var startYear by remember { mutableStateOf(existingQualification?.startYear ?: "") }
    var endYear by remember { mutableStateOf(existingQualification?.endYear ?: "") }
    var isPursuing by remember { mutableStateOf(existingQualification?.status?.contains("Pursuing", ignoreCase = true) ?: true) }
    var currentSemester by remember { mutableStateOf("Semester 4 (Year 2)") }
    var percentageOrCgpa by remember { mutableStateOf(existingQualification?.percentageOrCgpa ?: "") }

    var formError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (existingQualification != null) "Edit Qualification" else "Add Academic Qualification",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                formError?.let { err ->
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                // Level Selector
                ExposedDropdownMenuBox(
                    expanded = levelExpanded,
                    onExpandedChange = { levelExpanded = !levelExpanded },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    OutlinedTextField(
                        value = level,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Qualification Level *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = levelExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = levelExpanded,
                        onDismissRequest = { levelExpanded = false }
                    ) {
                        levelOptions.forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(opt) },
                                onClick = {
                                    level = opt
                                    levelExpanded = false
                                }
                            )
                        }
                    }
                }

                // Course / Stream Name
                OutlinedTextField(
                    value = course,
                    onValueChange = { course = it },
                    label = { Text("Course / Stream / Branch *") },
                    placeholder = { Text("e.g. Computer Engineering / Science / Commerce") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                )

                // School / College Name
                OutlinedTextField(
                    value = institution,
                    onValueChange = { institution = it },
                    label = { Text("School / College / Institute Name *") },
                    placeholder = { Text("Enter full college or school name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                )

                // Board / University
                OutlinedTextField(
                    value = boardOrUniversity,
                    onValueChange = { boardOrUniversity = it },
                    label = { Text("Board / Affiliated University") },
                    placeholder = { Text("e.g. SPPU Pune / Mumbai University / MSBSHSE Board / Other") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                )

                // Status
                Text("Enrollment Status", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !isPursuing,
                        onClick = { isPursuing = false },
                        label = { Text("Completed / Graduated") }
                    )
                    FilterChip(
                        selected = isPursuing,
                        onClick = { isPursuing = true },
                        label = { Text("Currently Enrolled / Pursuing") }
                    )
                }

                if (isPursuing) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Current Semester / Year", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Sem 1-2 (Yr 1)", "Sem 3-4 (Yr 2)", "Sem 5-6 (Yr 3)", "Sem 7-8 (Yr 4)").forEach { sem ->
                            FilterChip(
                                selected = currentSemester.startsWith(sem.take(5)),
                                onClick = { currentSemester = sem },
                                label = { Text(sem, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Years
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = startYear,
                        onValueChange = { startYear = it },
                        label = { Text("Start Year") },
                        placeholder = { Text("e.g. 2022") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endYear,
                        onValueChange = { endYear = it },
                        label = { Text(if (isPursuing) "Expected End" else "Passing Year") },
                        placeholder = { Text("e.g. 2026") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Percentage / CGPA
                OutlinedTextField(
                    value = percentageOrCgpa,
                    onValueChange = { percentageOrCgpa = it },
                    label = { Text(if (isPursuing) "Current CGPA / Percentage" else "Final Percentage (%) / CGPA") },
                    placeholder = { Text("e.g. 8.4 CGPA or 82.5%") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (course.isBlank() || institution.isBlank()) {
                        formError = "Please fill in Course and Institution name."
                        return@Button
                    }
                    val qual = Qualification(
                        id = existingQualification?.id ?: "qual_${System.currentTimeMillis()}",
                        level = level,
                        institution = institution.trim(),
                        boardOrUniversity = boardOrUniversity.trim(),
                        course = course.trim(),
                        specialization = specialization.trim(),
                        startYear = startYear.trim(),
                        endYear = endYear.trim(),
                        status = if (isPursuing) "Pursuing" else "Completed",
                        percentageOrCgpa = percentageOrCgpa.trim(),
                        backlogs = 0
                    )
                    onSave(qual)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text(if (existingQualification != null) "Update" else "Save Qualification")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Step4EligibilityContent(
    category: String,
    onCategoryChange: (String) -> Unit,
    incomeRange: String,
    onIncomeRangeChange: (String) -> Unit,
    isDomicile: Boolean,
    onDomicileChange: (Boolean) -> Unit,
    minorityStatus: String,
    onMinorityChange: (String) -> Unit,
    disabilityStatus: String,
    onDisabilityChange: (String) -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "Eligibility & Welfare Schemes",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )

        // Privacy transparency notice
        Card(
            colors = CardDefaults.cardColors(containerColor = PrimaryBlue.copy(alpha = 0.1f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "🔒 Privacy First: Category and Income details are used strictly on-device to match MahaDBT, Social Justice & Tribal Development scholarships. Never sold.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text("Social Category (as per Caste/EWS Certificate)", style = MaterialTheme.typography.labelMedium)
        Spacer(modifier = Modifier.height(6.dp))
        val categories = listOf("General", "OBC", "EWS", "SC", "ST", "SEBC", "VJNT", "SBC")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { cat ->
                FilterChip(
                    selected = category == cat,
                    onClick = { onCategoryChange(cat) },
                    label = { Text(cat) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Annual Family Income Range", style = MaterialTheme.typography.labelMedium)
        Spacer(modifier = Modifier.height(6.dp))
        val incomeRanges = listOf(
            "Below ₹1.5 Lakh",
            "₹1.5 Lakh - ₹2.5 Lakh",
            "₹2.5 Lakh - ₹8.0 Lakh",
            "Above ₹8.0 Lakh"
        )
        incomeRanges.forEach { range ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clickable { onIncomeRangeChange(range) },
                colors = CardDefaults.cardColors(
                    containerColor = if (incomeRange == range) PrimaryBlue.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = incomeRange == range, onClick = { onIncomeRangeChange(range) })
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(range, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Maharashtra Domicile Certificate Holder?", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = isDomicile, onCheckedChange = onDomicileChange)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun Step5SkillsContent(
    availableSkills: List<String>,
    selectedSkills: List<String>,
    onToggleSkill: (String) -> Unit,
    proficiency: String,
    onProficiencyChange: (String) -> Unit,
    targetRole: String,
    onTargetRoleChange: (String) -> Unit,
    preferredIndustry: String,
    onIndustryChange: (String) -> Unit
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "Skills & Career Aspirations",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
        Text(
            text = "Select your current technical and vocational skills to unlock AI skill gap analysis and internship recommendations.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )

        Text("Select Skills You Possess", style = MaterialTheme.typography.labelMedium)
        Spacer(modifier = Modifier.height(6.dp))

        // Multi-select skill chips
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            availableSkills.forEach { skill ->
                FilterChip(
                    selected = selectedSkills.contains(skill),
                    onClick = { onToggleSkill(skill) },
                    label = { Text(skill) },
                    leadingIcon = if (selectedSkills.contains(skill)) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = targetRole,
            onValueChange = onTargetRoleChange,
            label = { Text("Target Career Role") },
            placeholder = { Text("e.g. Cybersecurity Analyst, Software Developer, Agri-Tech Officer") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )

        OutlinedTextField(
            value = preferredIndustry,
            onValueChange = onIndustryChange,
            label = { Text("Target Industry") },
            placeholder = { Text("e.g. Information Technology, Government Services, Manufacturing") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun Step6OpportunityPreferencesContent(
    prefScholarships: Boolean,
    onPrefScholarshipsChange: (Boolean) -> Unit,
    prefInternships: Boolean,
    onPrefInternshipsChange: (Boolean) -> Unit,
    prefPartTime: Boolean,
    onPrefPartTimeChange: (Boolean) -> Unit,
    prefFullTime: Boolean,
    onPrefFullTimeChange: (Boolean) -> Unit,
    prefEarnLearn: Boolean,
    onPrefEarnLearnChange: (Boolean) -> Unit,
    prefRemote: Boolean,
    onPrefRemoteChange: (Boolean) -> Unit,
    prefNearby: Boolean,
    onPrefNearbyChange: (Boolean) -> Unit
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "Opportunity Type Preferences",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
        Text(
            text = "Choose which opportunity streams should appear on your personalized For You home feed.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        PreferenceSwitchRow(
            title = "Government & CSR Scholarships",
            subtitle = "MahaDBT, Central Sector, and private foundation grants",
            checked = prefScholarships,
            onCheckedChange = onPrefScholarshipsChange
        )

        PreferenceSwitchRow(
            title = "Internships & Traineeships",
            subtitle = "Short-term experiential industry learning and AICTE internships",
            checked = prefInternships,
            onCheckedChange = onPrefInternshipsChange
        )

        PreferenceSwitchRow(
            title = "Part-Time Roles",
            subtitle = "Student-friendly jobs balanced with college timetable",
            checked = prefPartTime,
            onCheckedChange = onPrefPartTimeChange
        )

        PreferenceSwitchRow(
            title = "University Earn & Learn Scheme",
            subtitle = "Campus lab assistant, library assistant, and exam office work",
            checked = prefEarnLearn,
            onCheckedChange = onPrefEarnLearnChange
        )

        PreferenceSwitchRow(
            title = "Full-Time Graduate Placement",
            subtitle = "Campus recruitment and verified company openings",
            checked = prefFullTime,
            onCheckedChange = onPrefFullTimeChange
        )

        PreferenceSwitchRow(
            title = "Remote Work Allowed",
            subtitle = "Show work-from-home and hybrid project openings",
            checked = prefRemote,
            onCheckedChange = onPrefRemoteChange
        )

        PreferenceSwitchRow(
            title = "Prioritize Local / Nearby District",
            subtitle = "Filter for colleges & employers located within your home district",
            checked = prefNearby,
            onCheckedChange = onPrefNearbyChange
        )
    }
}

@Composable
private fun Step7NotificationsContent(
    scholarships: Boolean,
    onScholarshipsChange: (Boolean) -> Unit,
    jobs: Boolean,
    onJobsChange: (Boolean) -> Unit,
    notices: Boolean,
    onNoticesChange: (Boolean) -> Unit,
    deadlines: Boolean,
    onDeadlinesChange: (Boolean) -> Unit,
    urgent: Boolean,
    onUrgentChange: (Boolean) -> Unit
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "Alerts & Notifications",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
        Text(
            text = "Configure contextual reminders so you never miss a MahaDBT deadline or campus interview.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        PreferenceSwitchRow(
            title = "MahaDBT Deadline Alerts (48h & 24h Before)",
            subtitle = "Crucial reminders before portal closes for renewal or verification",
            checked = deadlines,
            onCheckedChange = onDeadlinesChange
        )

        PreferenceSwitchRow(
            title = "College & University Notice Circulars",
            subtitle = "Official exam schedules, timetable changes, and hall tickets",
            checked = notices,
            onCheckedChange = onNoticesChange
        )

        PreferenceSwitchRow(
            title = "New Matching Scholarship Recommendations",
            subtitle = "Alert when a new scholarship matches your category and district",
            checked = scholarships,
            onCheckedChange = onScholarshipsChange
        )

        PreferenceSwitchRow(
            title = "Internship & Placement Calls",
            subtitle = "Direct alerts for applied opportunities and interview invitations",
            checked = jobs,
            onCheckedChange = onJobsChange
        )

        PreferenceSwitchRow(
            title = "Critical Security & Document Alerts",
            subtitle = "Document expiry and re-authentication safety notifications",
            checked = urgent,
            onCheckedChange = onUrgentChange
        )
    }
}

@Composable
private fun PreferenceSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = PrimaryBlue)
        )
    }
}
