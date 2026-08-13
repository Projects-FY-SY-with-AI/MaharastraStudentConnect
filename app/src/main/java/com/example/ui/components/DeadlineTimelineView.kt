package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.DeadlineGroup
import com.example.data.models.DeadlineTimelineItem
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue

@Composable
fun DeadlineTimelineView(
    timeline: Map<DeadlineGroup, List<DeadlineTimelineItem>>,
    onSelectOpportunity: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("deadline_timeline_view")
    ) {
        timeline.forEach { (group, items) ->
            if (items.isNotEmpty()) {
                val groupTitle = when (group) {
                    DeadlineGroup.TODAY -> "🔴 TODAY"
                    DeadlineGroup.TOMORROW -> "🟠 TOMORROW"
                    DeadlineGroup.CRITICAL_THIS_WEEK -> "⚡ THIS WEEK"
                    DeadlineGroup.NEXT_WEEK -> "📅 NEXT WEEK"
                    DeadlineGroup.UPCOMING -> "🗓️ UPCOMING"
                    DeadlineGroup.NO_DEADLINE -> "📌 ONGOING"
                }

                Text(
                    text = groupTitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                    color = PrimaryBlue,
                    modifier = Modifier.padding(vertical = 6.dp)
                )

                items.forEach { item ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                )
                                Text(
                                    text = "${item.sourceName} • ${item.deadlineText}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, color = AccentSaffron)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}
