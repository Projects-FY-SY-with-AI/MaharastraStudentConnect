package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.OpportunityLifecycleState
import com.example.data.models.OpportunityType
import com.example.data.models.UnifiedOpportunity
import com.example.data.models.UnifiedPriorityLevel
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue

@Composable
fun UnifiedOpportunityCard(
    opportunity: UnifiedOpportunity,
    onSelectDetail: () -> Unit,
    onSelectWhyRecommended: () -> Unit,
    onToggleSave: () -> Unit,
    onOpenSourceTransparency: () -> Unit = {}
) {
    val isSaved = opportunity.lifecycleState == OpportunityLifecycleState.SAVED

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            when (opportunity.priorityLevel) {
                UnifiedPriorityLevel.CRITICAL -> MaterialTheme.colorScheme.error
                UnifiedPriorityLevel.URGENT -> AccentSaffron
                UnifiedPriorityLevel.HIGH -> PrimaryBlue.copy(alpha = 0.5f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelectDetail() }
            .testTag("unified_opp_card_${opportunity.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Type, Priority, Relevance Match Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Type Pill
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(0.6.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "${getTypeEmoji(opportunity.type)} ${getTypeLabel(opportunity.type)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Priority Badge
                    val (priorityBg, priorityFg, priorityText) = when (opportunity.priorityLevel) {
                        UnifiedPriorityLevel.CRITICAL -> Triple(MaterialTheme.colorScheme.error, Color.White, "🔴 CRITICAL")
                        UnifiedPriorityLevel.URGENT -> Triple(AccentSaffron, Color.Black, "🟠 URGENT")
                        UnifiedPriorityLevel.HIGH -> Triple(PrimaryBlue, Color.White, "🔵 HIGH")
                        UnifiedPriorityLevel.MEDIUM -> Triple(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.onSurface, "🟢 MEDIUM")
                        UnifiedPriorityLevel.LOW -> Triple(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.onSurfaceVariant, "⚪ LOW")
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = priorityBg,
                        contentColor = priorityFg
                    ) {
                        Text(
                            text = priorityText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }

                // Clickable Match Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AccentGreen.copy(alpha = 0.15f),
                    modifier = Modifier.clickable { onSelectWhyRecommended() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${opportunity.relevanceScore}% MATCH",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = AccentGreen,
                                fontSize = 10.sp
                            )
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(Icons.Default.Info, contentDescription = "Why am I seeing this?", tint = AccentGreen, modifier = Modifier.size(12.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title
            Text(
                text = opportunity.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    lineHeight = 20.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Source & Verification Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onOpenSourceTransparency() }
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Default.Verified,
                        contentDescription = "Verified Source",
                        tint = AccentGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${opportunity.source} • ${opportunity.provenance.trustLevel.title}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = opportunity.provenance.freshnessStatus.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Description Snippet
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = opportunity.description,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 17.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )

            // Deadline Timer
            opportunity.deadline?.let { deadlineStr ->
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Event, contentDescription = null, tint = AccentSaffron, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Deadline: $deadlineStr",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = AccentSaffron,
                            fontSize = 11.sp
                        )
                    )
                }
            }

            // Match Reason Chips
            if (opportunity.matchReasons.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    opportunity.matchReasons.take(2).forEach { reason ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = PrimaryBlue.copy(alpha = 0.08f)
                        ) {
                            Text(
                                text = reason,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = PrimaryBlue,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleSave) {
                        Icon(
                            imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Save Opportunity",
                            tint = if (isSaved) PrimaryBlue else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    TextButton(onClick = onSelectWhyRecommended) {
                        Text("Why am I seeing this?", fontSize = 11.sp, color = PrimaryBlue)
                    }
                }

                Button(
                    onClick = onSelectDetail,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("View & Apply", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

fun getTypeEmoji(type: OpportunityType): String {
    return when (type) {
        OpportunityType.SCHOLARSHIP -> "🎓"
        OpportunityType.COLLEGE_NOTICE -> "📢"
        OpportunityType.EXAM_NOTICE -> "📝"
        OpportunityType.PLACEMENT -> "💼"
        OpportunityType.JOB -> "💼"
        OpportunityType.INTERNSHIP -> "🤝"
        OpportunityType.EARN_AND_LEARN -> "💰"
        OpportunityType.PART_TIME_JOB -> "⏱️"
        OpportunityType.COURSE_ADMISSION -> "🏛️"
        OpportunityType.SKILL_PROGRAM -> "⚡"
        OpportunityType.CERTIFICATION -> "📜"
        OpportunityType.COMPETITION -> "🏆"
        OpportunityType.GOVERNMENT_SCHEME -> "🏛️"
        OpportunityType.EVENT -> "🎉"
        OpportunityType.CAREER_RECOMMENDATION -> "🎯"
    }
}

fun getTypeLabel(type: OpportunityType): String {
    return when (type) {
        OpportunityType.SCHOLARSHIP -> "Scholarship"
        OpportunityType.COLLEGE_NOTICE -> "College Notice"
        OpportunityType.EXAM_NOTICE -> "Exam Schedule"
        OpportunityType.PLACEMENT -> "Placement Drive"
        OpportunityType.JOB -> "Full-Time Job"
        OpportunityType.INTERNSHIP -> "Internship"
        OpportunityType.EARN_AND_LEARN -> "Earn & Learn"
        OpportunityType.PART_TIME_JOB -> "Part-Time Job"
        OpportunityType.COURSE_ADMISSION -> "Admission"
        OpportunityType.SKILL_PROGRAM -> "Skill Program"
        OpportunityType.CERTIFICATION -> "Certification"
        OpportunityType.COMPETITION -> "Hackathon"
        OpportunityType.GOVERNMENT_SCHEME -> "Govt Scheme"
        OpportunityType.EVENT -> "College Event"
        OpportunityType.CAREER_RECOMMENDATION -> "Career Rec"
    }
}
