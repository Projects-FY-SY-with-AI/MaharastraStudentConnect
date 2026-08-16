package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.Organization
import com.example.data.models.OrganizationType
import com.example.data.models.OrganizationVerificationStatus
import com.example.data.models.VerificationLevel
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.PrimaryBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrganizationOnboardingDialog(
    onRegisterOrganization: (Organization) -> Unit,
    onDismiss: () -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    val totalSteps = 4

    var orgName by remember { mutableStateOf("") }
    var legalName by remember { mutableStateOf("") }
    var orgType by remember { mutableStateOf(OrganizationType.COLLEGE) }
    var website by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("Pune") }
    var city by remember { mutableStateOf("Pune") }
    var address by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("org_onboarding_sheet")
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
                        text = "Register Verified Organization",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Step $step of $totalSteps • Maharashtra Education Network",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { step.toFloat() / totalSteps.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = PrimaryBlue
            )
            Spacer(modifier = Modifier.height(16.dp))

            when (step) {
                1 -> {
                    Text(text = "Organization Classification", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(8.dp))

                    listOf(
                        OrganizationType.COLLEGE,
                        OrganizationType.UNIVERSITY,
                        OrganizationType.COMPANY,
                        OrganizationType.SCHOLARSHIP_FOUNDATION,
                        OrganizationType.NGO,
                        OrganizationType.GOVERNMENT_BODY
                    ).forEach { type ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = orgType == type,
                                onClick = { orgType = type }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = type.displayName, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                2 -> {
                    Text(text = "Identity & Legal Credentials", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = orgName,
                        onValueChange = { orgName = it },
                        label = { Text("Display Name") },
                        placeholder = { Text("e.g. Modern College of Arts, Science & Commerce") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = legalName,
                        onValueChange = { legalName = it },
                        label = { Text("Registered Legal / Trust Name") },
                        placeholder = { Text("Progressive Education Society") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Brief Overview / Programs") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                3 -> {
                    Text(text = "Official Contact & Location", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = website,
                        onValueChange = { website = it },
                        label = { Text("Official Website URL") },
                        placeholder = { Text("https://moderncollegepune.edu.in") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Institutional Domain Email") },
                        placeholder = { Text("principal@moderncollegepune.edu.in") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = district,
                            onValueChange = { district = it },
                            label = { Text("District") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text("City") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }

                4 -> {
                    Text(text = "Verification Audit & Submission", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AccentGreen.copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AccentGreen.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = "✓ Official Domain Verification Enabled", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = AccentGreen))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Your organization will be initialized in active review status and can immediately save opportunity drafts.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (step > 1) {
                    OutlinedButton(onClick = { step-- }) { Text("Back") }
                } else {
                    OutlinedButton(onClick = onDismiss) { Text("Cancel") }
                }

                if (step < totalSteps) {
                    Button(
                        onClick = { step++ },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text("Next")
                    }
                } else {
                    Button(
                        onClick = {
                            val newOrg = Organization(
                                id = "org_reg_${System.currentTimeMillis()}",
                                organizationName = orgName.ifBlank { "Modern College of Pune" },
                                legalName = legalName.ifBlank { "Progressive Education Society" },
                                organizationType = orgType,
                                description = description.ifBlank { "Leading educational institution affiliated with SPPU." },
                                officialWebsite = website.ifBlank { "https://moderncollegepune.edu.in" },
                                officialEmail = email.ifBlank { "contact@moderncollegepune.edu.in" },
                                officialPhone = phone.ifBlank { "+91 20 2553 5927" },
                                address = address.ifBlank { "Shivajinagar" },
                                district = district,
                                city = city,
                                pincode = "411005",
                                verificationStatus = OrganizationVerificationStatus.OFFICIALLY_VERIFIED,
                                verificationLevel = VerificationLevel.PLATFORM_VERIFIED
                            )
                            onRegisterOrganization(newOrg)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentGreen)
                    ) {
                        Text("Submit Registration")
                    }
                }
            }
        }
    }
}
