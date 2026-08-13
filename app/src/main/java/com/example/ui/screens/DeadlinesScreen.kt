package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.Scholarship
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.PrimaryBlue

@Composable
fun DeadlinesScreen(
    scholarships: List<Scholarship>,
    reminderScholarshipIds: Set<String>,
    onToggleReminder: (String) -> Unit,
    onSelectScholarship: (Scholarship) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("📅 Application Deadlines & Reminders", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            Text("Never miss a MahaDBT or State scholarship application window.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        items(scholarships, key = { it.id }) { sch ->
            val isReminded = reminderScholarshipIds.contains(sch.id)
            Surface(
                onClick = { onSelectScholarship(sch) },
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sch.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        Text(sch.provider, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("⏳ Closes: ${sch.deadline}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = AccentSaffron))
                    }

                    IconButton(
                        onClick = { onToggleReminder(sch.id) },
                        modifier = Modifier.testTag("deadline_reminder_btn_${sch.id}")
                    ) {
                        Icon(
                            imageVector = if (isReminded) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
                            contentDescription = "Toggle Reminder",
                            tint = if (isReminded) AccentSaffron else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
