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
import com.example.services.recommendation.FeedbackAction
import com.example.services.recommendation.RecommendationFeedback

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecommendationFeedbackSheet(
    recommendationTitle: String,
    recommendationType: String,
    onDismissRequest: () -> Unit,
    onSubmitFeedback: (RecommendationFeedback) -> Unit
) {
    var selectedAction by remember { mutableStateOf<FeedbackAction?>(null) }
    var notesText by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .navigationBarsPadding()
                .testTag("recommendation_feedback_sheet")
        ) {
            Text(
                text = "Help Us Improve Recommendations",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "How relevant is \"$recommendationTitle\" for your profile?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            val options = listOf(
                FeedbackAction.HELPFUL to ("👍 Highly Relevant & Helpful" to "Exact match for my degree and goals"),
                FeedbackAction.ALREADY_APPLIED to ("✅ Already Applied" to "I have already registered for this"),
                FeedbackAction.NOT_RELEVANT to ("👎 Not Relevant To Me" to "Does not align with my stream or location"),
                FeedbackAction.NOT_INTERESTED to ("🚫 Not Interested Right Now" to "Hide similar opportunities"),
                FeedbackAction.REPORTED_INCORRECT to ("⚠️ Wrong Information" to "Outdated deadline or incorrect eligibility")
            )

            options.forEach { (action, pair) ->
                val (label, subtitle) = pair
                val isSelected = selectedAction == action

                Surface(
                    onClick = { selectedAction = action },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        RadioButton(
                            selected = isSelected,
                            onClick = { selectedAction = action }
                        )
                    }
                }
            }

            if (selectedAction != null) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("Optional feedback details...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }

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
                    enabled = selectedAction != null,
                    onClick = {
                        selectedAction?.let { act ->
                            onSubmitFeedback(
                                RecommendationFeedback(
                                    studentId = "stu_current",
                                    recommendationId = "rec_item",
                                    recommendationType = recommendationType,
                                    action = act,
                                    feedbackNotes = notesText.ifBlank { null }
                                )
                            )
                            onDismissRequest()
                        }
                    }
                ) {
                    Text("Submit Feedback")
                }
            }
        }
    }
}
