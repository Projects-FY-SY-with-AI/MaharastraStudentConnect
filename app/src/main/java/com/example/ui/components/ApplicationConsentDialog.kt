package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.ApplicationConsent
import com.example.data.models.Opportunity
import com.example.data.models.StudentProfile
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplicationConsentDialog(
    opportunity: Opportunity,
    studentProfile: StudentProfile,
    onConfirmApplication: (ApplicationConsent) -> Unit,
    onDismiss: () -> Unit
) {
    var shareName by remember { mutableStateOf(true) }
    var shareEmail by remember { mutableStateOf(true) }
    var shareEducation by remember { mutableStateOf(true) }
    var shareResume by remember { mutableStateOf(true) }
    var sharePhone by remember { mutableStateOf(false) }
    var sharePortfolio by remember { mutableStateOf(true) }

    val vaultDocuments = listOf(
        "MahaDBT Domicile Certificate" to true,
        "Class 12 Marksheet" to true,
        "College Bonafide Certificate" to false,
        "Income Certificate" to false
    )
    var selectedDocs by remember { mutableStateOf(vaultDocuments.filter { it.second }.map { it.first }.toSet()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("application_consent_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Application Consent & Data Sharing",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Applying to ${opportunity.source ?: "Verified Publisher"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Privacy Security Guarantee Box
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = AccentGreen.copy(alpha = 0.08f),
                border = androidx.compose.foundation.BorderStroke(1.dp, AccentGreen.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Security, contentDescription = null, tint = AccentGreen, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "You maintain full sovereignty over your data. Only items with checked consent below will be shared with the recruiter.",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "PROFILE INFORMATION TO SHARE:",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                color = MaterialTheme.colorScheme.primary
            )

            // Essential Fields
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Checkbox(checked = shareName, onCheckedChange = { shareName = it })
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Full Name (${studentProfile.name})", style = MaterialTheme.typography.bodyMedium)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Checkbox(checked = shareEducation, onCheckedChange = { shareEducation = it })
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Education Summary (${studentProfile.currentCourse} • ${studentProfile.district})", style = MaterialTheme.typography.bodyMedium)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Checkbox(checked = shareResume, onCheckedChange = { shareResume = it })
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Student Resume & Skills Portfolio", style = MaterialTheme.typography.bodyMedium)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Checkbox(checked = sharePhone, onCheckedChange = { sharePhone = it })
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Contact Phone Number (Optional for Interview Calling)", style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "VAULT CERTIFICATES TO ATTACH:",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                color = MaterialTheme.colorScheme.primary
            )

            vaultDocuments.forEach { (docName, _) ->
                val isChecked = selectedDocs.contains(docName)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                ) {
                    Checkbox(
                        checked = isChecked,
                        onCheckedChange = { checked ->
                            selectedDocs = if (checked) selectedDocs + docName else selectedDocs - docName
                        }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = docName, style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val consent = ApplicationConsent(
                        applicationId = "app_${System.currentTimeMillis()}",
                        opportunityId = opportunity.id,
                        studentId = "stu_curr",
                        organizationId = opportunity.source ?: "org_default",
                        consentedName = shareName,
                        consentedEmail = shareEmail,
                        consentedEducationSummary = shareEducation,
                        consentedResume = shareResume,
                        consentedPhone = sharePhone,
                        consentedPortfolio = sharePortfolio,
                        consentedVaultDocumentIds = selectedDocs.toList()
                    )
                    onConfirmApplication(consent)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("confirm_apply_with_consent_btn")
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Confirm & Submit Application", fontWeight = FontWeight.Bold)
            }
        }
    }
}
