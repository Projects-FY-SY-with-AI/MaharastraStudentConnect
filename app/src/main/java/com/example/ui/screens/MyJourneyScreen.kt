package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import com.example.data.models.*
import com.example.services.journey.NextActionEngine
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.DarkSurfaceColor
import com.example.ui.theme.PrimaryBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyJourneyScreen(
    journeys: List<StudentApplicationJourney>,
    onSelectJourney: (StudentApplicationJourney) -> Unit,
    onOpenCalendarClick: () -> Unit,
    onOpenCareerClick: () -> Unit,
    onOpenResumeClick: () -> Unit,
    onOpenProgressClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSectionIndex by remember { mutableIntStateOf(0) }
    val nextActionEngine = remember { NextActionEngine() }

    val needsActionList = journeys.filter { it.isActionRequired || it.status == ApplicationJourneyStatus.PREPARING || it.status == ApplicationJourneyStatus.INTERVIEW }
    val inProgressList = journeys.filter { it.status == ApplicationJourneyStatus.RESEARCHING || it.status == ApplicationJourneyStatus.APPLICATION_STARTED || it.status == ApplicationJourneyStatus.READY_TO_APPLY }
    val submittedList = journeys.filter { it.status == ApplicationJourneyStatus.SUBMITTED || it.status == ApplicationJourneyStatus.UNDER_REVIEW || it.status == ApplicationJourneyStatus.DOCUMENT_VERIFICATION || it.status == ApplicationJourneyStatus.WAITLISTED }
    val completedList = journeys.filter { it.status == ApplicationJourneyStatus.SELECTED || it.status == ApplicationJourneyStatus.COMPLETED }
    val historyList = journeys.filter { it.status == ApplicationJourneyStatus.REJECTED || it.status == ApplicationJourneyStatus.EXPIRED || it.status == ApplicationJourneyStatus.WITHDRAWN }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("my_journey_screen")
    ) {
        // Top Header
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shadowElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = "My Journey & Application Center",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Track, prepare & succeed in your academic and career goals",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onOpenCalendarClick,
                        modifier = Modifier.testTag("journey_calendar_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Calendar",
                            tint = PrimaryBlue
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action Shortcut Chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AssistChip(
                        onClick = onOpenCalendarClick,
                        label = { Text("Calendar", fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Default.Event, null, modifier = Modifier.size(14.dp)) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = PrimaryBlue.copy(alpha = 0.15f))
                    )
                    AssistChip(
                        onClick = onOpenCareerClick,
                        label = { Text("Career Profile", fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Default.WorkOutline, null, modifier = Modifier.size(14.dp)) }
                    )
                    AssistChip(
                        onClick = onOpenResumeClick,
                        label = { Text("Resume Builder", fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Default.Description, null, modifier = Modifier.size(14.dp)) }
                    )
                    AssistChip(
                        onClick = onOpenProgressClick,
                        label = { Text("Progress", fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Default.Speed, null, modifier = Modifier.size(14.dp)) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Section Tabs
                ScrollableTabRow(
                    selectedTabIndex = selectedSectionIndex,
                    edgePadding = 0.dp,
                    containerColor = Color.Transparent,
                    contentColor = PrimaryBlue
                ) {
                    Tab(
                        selected = selectedSectionIndex == 0,
                        onClick = { selectedSectionIndex = 0 },
                        text = { Text("🔥 Needs Action (${needsActionList.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    )
                    Tab(
                        selected = selectedSectionIndex == 1,
                        onClick = { selectedSectionIndex = 1 },
                        text = { Text("🟡 In Progress (${inProgressList.size})", fontWeight = FontWeight.SemiBold, fontSize = 12.sp) }
                    )
                    Tab(
                        selected = selectedSectionIndex == 2,
                        onClick = { selectedSectionIndex = 2 },
                        text = { Text("🔵 Submitted (${submittedList.size})", fontWeight = FontWeight.SemiBold, fontSize = 12.sp) }
                    )
                    Tab(
                        selected = selectedSectionIndex == 3,
                        onClick = { selectedSectionIndex = 3 },
                        text = { Text("🟢 Completed (${completedList.size})", fontWeight = FontWeight.SemiBold, fontSize = 12.sp) }
                    )
                    Tab(
                        selected = selectedSectionIndex == 4,
                        onClick = { selectedSectionIndex = 4 },
                        text = { Text("⚪ History (${historyList.size})", fontWeight = FontWeight.Normal, fontSize = 12.sp) }
                    )
                }
            }
        }

        // Active List
        val currentList = when (selectedSectionIndex) {
            0 -> needsActionList
            1 -> inProgressList
            2 -> submittedList
            3 -> completedList
            else -> historyList
        }

        if (currentList.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No items in this section",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Save or apply to scholarships, internships, or college admissions to track your progress.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(currentList, key = { it.id }) { journey ->
                    JourneyItemCard(
                        journey = journey,
                        nextActionEngine = nextActionEngine,
                        onClick = { onSelectJourney(journey) }
                    )
                }
            }
        }
    }
}

@Composable
fun JourneyItemCard(
    journey: StudentApplicationJourney,
    nextActionEngine: NextActionEngine,
    onClick: () -> Unit
) {
    val nextAction = remember(journey) { nextActionEngine.determineNextAction(journey, emptyList()) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("journey_card_${journey.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = PrimaryBlue.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = journey.opportunityType.label,
                        color = PrimaryBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Status Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(android.graphics.Color.parseColor(journey.status.badgeColorHex)).copy(alpha = 0.2f)
                ) {
                    Text(
                        text = journey.status.label,
                        color = Color(android.graphics.Color.parseColor(journey.status.badgeColorHex)),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = journey.opportunityTitle,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = journey.organizationName,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Completion Progress Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                LinearProgressIndicator(
                    progress = { journey.completionPercentage / 100f },
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp),
                    color = PrimaryBlue,
                    trackColor = MaterialTheme.colorScheme.surface
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "${journey.completionPercentage}%",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Smart Next Action Card
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AccentSaffron.copy(alpha = 0.15f),
                border = androidx.compose.foundation.BorderStroke(1.dp, AccentSaffron.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = AccentSaffron,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "NEXT ACTION: ${nextAction.title}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = nextAction.description,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
