package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.*
import com.example.services.security.PlatformSecurityArchitecture
import com.example.services.security.PlatformSecurityRepository
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityOperationsCenterScreen(
    securityRepository: PlatformSecurityRepository,
    onNavigateBack: () -> Unit
) {
    val auditLogs by securityRepository.securityAuditLogs.collectAsStateWithLifecycle()
    val incidents by securityRepository.securityIncidents.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(0) } // 0: Incident Queue, 1: Audit Log Stream, 2: Threat Matrix, 3: Rate Limits
    val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.US) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Security Operations Center (SOC)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite))
                            Surface(shape = RoundedCornerShape(4.dp), color = Color(0xFFD32F2F)) {
                                Text("PLATFORM ADMIN", color = TextWhite, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                        Text("Zero-Trust Auditing, Abuse Defense & Threat Matrix", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SophisticatedDarkNavBg)
            )
        },
        containerColor = SophisticatedDarkNavBg
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Navigation Tabs
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = SophisticatedDarkNavBg,
                contentColor = ModernAccentBlue,
                edgePadding = 16.dp,
                divider = { HorizontalDivider(color = DarkBorderColor) }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Incident Queue (${incidents.size})", fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Audit Stream (${auditLogs.size})", fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Threat Model Matrix", fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal) }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("Rate Limiter Status", fontWeight = if (selectedTab == 3) FontWeight.Bold else FontWeight.Normal) }
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        // 1. Incidents Queue
                        item {
                            Text("ACTIVE & TRIAGED SECURITY INCIDENTS", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = TextMuted))
                        }
                        items(incidents, key = { it.incidentId }) { incident ->
                            IncidentCard(
                                incident = incident,
                                dateFormat = dateFormat,
                                onResolve = {
                                    securityRepository.updateIncidentStatus(
                                        incidentId = incident.incidentId,
                                        newStatus = IncidentStatus.RESOLVED,
                                        notes = "Resolved by SOC Operator via Platform Admin Console."
                                    )
                                }
                            )
                        }
                    }

                    1 -> {
                        // 2. Audit Log Stream
                        item {
                            Text("IMMUTABLE AUDIT TRAIL (LAST 100 EVENTS)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = TextMuted))
                        }
                        items(auditLogs, key = { it.auditId }) { log ->
                            AuditLogItem(log = log, dateFormat = dateFormat)
                        }
                    }

                    2 -> {
                        // 3. Threat Model Matrix
                        item {
                            Text("ZERO-TRUST CLIENT THREAT ASSESSMENT", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = TextMuted))
                        }
                        items(PlatformSecurityArchitecture.SYSTEM_THREAT_MODEL, key = { it.threatId }) { entry ->
                            ThreatModelCard(entry = entry)
                        }
                    }

                    3 -> {
                        // 4. Rate Limiter Status
                        item {
                            Text("TOKEN BUCKET RATE LIMITING CONFIGURATION", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = TextMuted))
                        }
                        items(RateLimitAction.values().toList(), key = { it.name }) { action ->
                            RateLimitActionCard(action = action)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IncidentCard(
    incident: SecurityIncidentRecord,
    dateFormat: SimpleDateFormat,
    onResolve: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when (incident.severity) {
                        IncidentSeverity.CRITICAL, IncidentSeverity.HIGH -> Color(0xFFD32F2F).copy(alpha = 0.2f)
                        IncidentSeverity.MEDIUM -> ModernWarmAccent.copy(alpha = 0.2f)
                        else -> ModernAccentBlue.copy(alpha = 0.2f)
                    }
                ) {
                    Text(
                        text = incident.severity.name,
                        color = when (incident.severity) {
                            IncidentSeverity.CRITICAL, IncidentSeverity.HIGH -> Color(0xFFEF5350)
                            IncidentSeverity.MEDIUM -> ModernWarmAccent
                            else -> ModernAccentBlue
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (incident.status == IncidentStatus.RESOLVED) ModernSuccessGreen.copy(alpha = 0.2f) else Color(0xFFF57C00).copy(alpha = 0.2f)
                ) {
                    Text(
                        text = incident.status.name,
                        color = if (incident.status == IncidentStatus.RESOLVED) ModernSuccessGreen else Color(0xFFFFA726),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(incident.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhite))
            Text(incident.summary, style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))

            if (incident.mitigationNotes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF1E293B),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Mitigation: ${incident.mitigationNotes}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = TextWhite),
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Detected: ${dateFormat.format(Date(incident.detectedAt))}",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 11.sp)
                )
                if (incident.status != IncidentStatus.RESOLVED) {
                    FilledTonalButton(
                        onClick = onResolve,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Mark Resolved", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditLogItem(
    log: PlatformSecurityAuditLog,
    dateFormat: SimpleDateFormat
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(log.category.name, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = ModernAccentBlue))
                    Text("•", color = TextMuted)
                    Text(log.action, style = MaterialTheme.typography.labelSmall.copy(color = TextWhite))
                }
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (log.outcome == "SUCCESS") ModernSuccessGreen.copy(alpha = 0.15f) else Color(0xFFEF5350).copy(alpha = 0.15f)
                ) {
                    Text(
                        text = log.outcome,
                        color = if (log.outcome == "SUCCESS") ModernSuccessGreen else Color(0xFFEF5350),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text("Actor: ${log.actorUserId} (${log.actorRole}) → Target: ${log.targetResource}", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp))
            Text("IP: ${log.ipAddressMasked} | Timestamp: ${dateFormat.format(Date(log.timestamp))}", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp))
        }
    }
}

@Composable
private fun ThreatModelCard(entry: ThreatModelEntry) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(entry.threatCategory, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = ModernWarmAccent))
            Spacer(modifier = Modifier.height(4.dp))
            Text("Attack Surface: ${entry.attackSurface}", style = MaterialTheme.typography.bodySmall.copy(color = TextWhite))
            Text("Impact: ${entry.impact}", style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFEF5350)))
            Spacer(modifier = Modifier.height(6.dp))
            Text("Phase 14 Defense: ${entry.phase14Mitigation}", style = MaterialTheme.typography.bodySmall.copy(color = ModernSuccessGreen))
            Spacer(modifier = Modifier.height(4.dp))
            Text("Residual Risk: ${entry.residualRisk}", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 11.sp))
        }
    }
}

@Composable
private fun RateLimitActionCard(action: RateLimitAction) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(action.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhite))
                Text("Max Burst: ${action.maxRequestsPerMinute} req/min", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
            }
            Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF1E293B)) {
                Text("Cooldown: ${action.cooldownSeconds}s", style = MaterialTheme.typography.labelSmall.copy(color = ModernAccentBlue), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
        }
    }
}
