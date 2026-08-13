package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.OpportunityLifecycleState
import com.example.data.models.UnifiedOpportunity
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue

@Composable
fun ActionCenterCard(
    opportunity: UnifiedOpportunity,
    onSelectDetail: () -> Unit,
    onMarkCompleted: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelectDetail() }
            .testTag("action_center_card_${opportunity.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${getTypeEmoji(opportunity.type)} ${opportunity.title}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "${opportunity.source} • Deadline: ${opportunity.deadline ?: "Upcoming"}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = AccentSaffron
                )
            }

            IconButton(onClick = onMarkCompleted) {
                Icon(
                    imageVector = Icons.Default.CheckCircleOutline,
                    contentDescription = "Mark Complete",
                    tint = PrimaryBlue
                )
            }
        }
    }
}
