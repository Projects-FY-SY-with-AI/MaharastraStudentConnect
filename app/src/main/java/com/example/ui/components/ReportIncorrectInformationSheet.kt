package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.services.quality.DataIssueReport
import com.example.services.quality.IssueReportCategory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportIncorrectInformationSheet(
    entityTitle: String,
    entityType: String, // SCHOLARSHIP, JOB, NOTICE, COLLEGE
    entityId: String,
    onDismissRequest: () -> Unit,
    onSubmitReport: (DataIssueReport) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(IssueReportCategory.WRONG_DEADLINE) }
    var detailsText by remember { mutableStateOf("") }
    var showSuccessBanner by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .navigationBarsPadding()
                .testTag("report_incorrect_info_sheet")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ReportProblem,
                    contentDescription = "Report Issue",
                    tint = MaterialTheme.colorScheme.error
                )
                Text(
                    text = "Report Incorrect Information",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Item: $entityTitle",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Select what is inaccurate:",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            val categories = listOf(
                IssueReportCategory.WRONG_DEADLINE to "Wrong Deadline Date",
                IssueReportCategory.WRONG_ELIGIBILITY to "Incorrect Eligibility / Income Cap",
                IssueReportCategory.OPPORTUNITY_CLOSED to "Opportunity Already Closed / Expired",
                IssueReportCategory.DUPLICATE to "Duplicate Entry",
                IssueReportCategory.SCAM to "Suspicious / Unverified Contact Link",
                IssueReportCategory.WRONG_LOCATION to "Incorrect District / College Address",
                IssueReportCategory.OTHER to "Other Data Discrepancy"
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                categories.forEach { (cat, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = detailsText,
                onValueChange = { detailsText = it },
                label = { Text("Describe the correction (e.g. Correct deadline is Aug 30 according to official PDF)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismissRequest) {
                    Text("Cancel")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val report = DataIssueReport(
                            studentId = "stu_current",
                            entityType = entityType,
                            entityId = entityId,
                            entityTitle = entityTitle,
                            reportCategory = selectedCategory,
                            detailsText = detailsText
                        )
                        onSubmitReport(report)
                        onDismissRequest()
                    }
                ) {
                    Text("Submit Report")
                }
            }
        }
    }
}
