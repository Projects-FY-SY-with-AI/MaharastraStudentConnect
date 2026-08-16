package com.example.ui.screens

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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.*
import com.example.services.ingestion.RealWorldDataIngestionPipeline
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataNetworkHubScreen(
    ingestionPipeline: RealWorldDataIngestionPipeline,
    onNavigateBack: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    var isIngesting by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) } // 0: Connectors & Health, 1: Ingestion Audits, 2: Deduplication & Changes
    val auditRuns by ingestionPipeline.auditRuns.collectAsState()

    var healthSnapshots by remember {
        mutableStateOf(
            listOf(
                ConnectorHealthSnapshot(
                    connectorId = "conn_mahadbt",
                    sourceId = "src_mahadbt_gov",
                    sourceName = "MahaDBT Official Government Portal",
                    healthState = SourceHealthState.HEALTHY,
                    successRatePercentage = 99,
                    averageLatencyMs = 145L,
                    lastSuccessfulSync = "14 Aug 2026, 08:00 AM",
                    recordYield = 3,
                    dataQualityScore = 98
                ),
                ConnectorHealthSnapshot(
                    connectorId = "conn_sppu_notices",
                    sourceId = "src_sppu_official",
                    sourceName = "SPPU Examination & Circulars Feed",
                    healthState = SourceHealthState.HEALTHY,
                    successRatePercentage = 98,
                    averageLatencyMs = 95L,
                    lastSuccessfulSync = "14 Aug 2026, 08:30 AM",
                    recordYield = 2,
                    dataQualityScore = 96
                ),
                ConnectorHealthSnapshot(
                    connectorId = "conn_persistent_csr",
                    sourceId = "src_persistent_foundation",
                    sourceName = "Persistent Foundation Kiran CSR",
                    healthState = SourceHealthState.HEALTHY,
                    successRatePercentage = 100,
                    averageLatencyMs = 180L,
                    lastSuccessfulSync = "14 Aug 2026, 09:00 AM",
                    recordYield = 1,
                    dataQualityScore = 95
                ),
                ConnectorHealthSnapshot(
                    connectorId = "conn_lila_trust",
                    sourceId = "src_lila_poonawalla",
                    sourceName = "Lila Poonawalla Foundation NGO Trust",
                    healthState = SourceHealthState.HEALTHY,
                    successRatePercentage = 97,
                    averageLatencyMs = 210L,
                    lastSuccessfulSync = "14 Aug 2026, 09:15 AM",
                    recordYield = 1,
                    dataQualityScore = 95
                ),
                ConnectorHealthSnapshot(
                    connectorId = "conn_company_careers",
                    sourceId = "src_cybershield_careers",
                    sourceName = "Enterprise Verified Careers Portal",
                    healthState = SourceHealthState.HEALTHY,
                    successRatePercentage = 100,
                    averageLatencyMs = 110L,
                    lastSuccessfulSync = "14 Aug 2026, 09:30 AM",
                    recordYield = 2,
                    dataQualityScore = 96
                ),
                ConnectorHealthSnapshot(
                    connectorId = "conn_campus_earn_learn",
                    sourceId = "src_sppu_earn_learn",
                    sourceName = "Karmaveer Bhaurao Patil Earn & Learn",
                    healthState = SourceHealthState.HEALTHY,
                    successRatePercentage = 100,
                    averageLatencyMs = 130L,
                    lastSuccessfulSync = "14 Aug 2026, 09:45 AM",
                    recordYield = 2,
                    dataQualityScore = 98
                )
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Data Network & Trust Hub", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Phase 13 Ingestion & Provenance Control", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                isIngesting = true
                                ingestionPipeline.runAllConnectors()
                                isIngesting = false
                            }
                        },
                        enabled = !isIngesting,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("run_all_ingestion_button")
                    ) {
                        if (isIngesting) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(Modifier.width(6.dp))
                            Text("Syncing...", fontSize = 12.sp)
                        } else {
                            Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Sync All Sources", fontSize = 12.sp)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Tab Selector
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Connectors", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.Hub, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Audits", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Moderation & Changes", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.Rule, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("Trust & Policies", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }

            when (selectedTab) {
                0 -> ConnectorsTabContent(
                    healthSnapshots = healthSnapshots,
                    onSyncConnector = { connectorId ->
                        coroutineScope.launch {
                            ingestionPipeline.runIngestionForConnector(connectorId)
                        }
                    }
                )
                1 -> IngestionAuditsTabContent(auditRuns = auditRuns)
                2 -> ModerationAndChangesTabContent()
                3 -> DeduplicationAndTrustTabContent()
            }
        }
    }
}

@Composable
private fun ConnectorsTabContent(
    healthSnapshots: List<ConnectorHealthSnapshot>,
    onSyncConnector: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2E7D32)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text("Multi-Source Ingestion Pipeline Active", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("6 sources operational • 0% pay-to-apply tolerance • Live integrity checking", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        items(healthSnapshots) { snapshot ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(snapshot.sourceName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("ID: ${snapshot.connectorId} • Source: ${snapshot.sourceId}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFE8F5E9))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text("HEALTHY (${snapshot.successRatePercentage}%)", color = Color(0xFF2E7D32), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Avg Latency", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${snapshot.averageLatencyMs} ms", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Column {
                            Text("Record Yield", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${snapshot.recordYield} records", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Column {
                            Text("Quality Score", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${snapshot.dataQualityScore}/100", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF2E7D32))
                        }
                        Column {
                            Text("Last Sync", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(snapshot.lastSuccessfulSync.take(11), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = { onSyncConnector(snapshot.connectorId) },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Trigger Immediate Resync", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun IngestionAuditsTabContent(
    auditRuns: List<DataIngestionAuditRun>
) {
    if (auditRuns.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.HistoryEdu, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                Text("No Ingestion Runs Logged Yet", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Tap 'Sync All Sources' above to execute connector ingestion and record audit entries.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(auditRuns) { run ->
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(run.sourceName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            val statusColor = if (run.status == "SUCCESS") Color(0xFF2E7D32) else Color(0xFFC62828)
                            Text(run.status, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = statusColor)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Started: ${run.startedAt} • Took ${run.executionTimeMs}ms", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text("Discovered: ${run.recordsDiscovered}", fontSize = 12.sp)
                            Text("Accepted: ${run.recordsAccepted}", fontSize = 12.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.SemiBold)
                            Text("Duplicates: ${run.duplicatesDetected}", fontSize = 12.sp, color = Color(0xFFE65100))
                            Text("Rejected: ${run.recordsRejected}", fontSize = 12.sp, color = Color(0xFFC62828))
                        }
                        if (run.warnings.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text("Warnings: ${run.warnings.joinToString("; ")}", fontSize = 11.sp, color = Color(0xFFE65100))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeduplicationAndTrustTabContent() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("SHA-256 Canonical Fingerprint Engine", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Each opportunity is cryptographically fingerprinted using normalized (Organization + Title + Location + URL). Cross-source duplicates are consolidated under canonical IDs, preserving full provenance history.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Text("Trust & Authority Hierarchy", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        item {
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AuthorityTierRow("Tier 1: High Authority", "Government Portals (MahaDBT, DTE) & State Universities (SPPU, COEP)", Color(0xFF1B5E20))
                    AuthorityTierRow("Tier 2: Medium Authority", "Verified Enterprises (CyberShield, TCS) & Registered Trusts (Persistent, Lila Poonawalla)", Color(0xFF0D47A1))
                    AuthorityTierRow("Tier 3: Standard Authority", "Direct Campus Job Boards & Community Verified Listings", Color(0xFFE65100))
                }
            }
        }

        item {
            Text("Zero-Tolerance Scam Policy", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        item {
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.Gavel, contentDescription = null, tint = Color(0xFFC62828))
                    Column {
                        Text("Pay-to-Apply Protection Guarantee", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFC62828))
                        Text(
                            "Any external listing demanding registration fees, kit charges, or refundable deposits is automatically quarantined and permanently blocked by DataSecuritySanitizer.",
                            fontSize = 11.sp,
                            color = Color(0xFFB71C1C)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthorityTierRow(title: String, desc: String, color: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Column {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = color)
            Text(desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ModerationAndChangesTabContent() {
    var selectedFilter by remember { mutableStateOf("All Pending") }
    val filters = listOf("All Pending", "Stale Sources", "Potential Conflicts", "Recent Changes")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Phase 18 Ingestion Governance & Moderation Queue", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "All external sources undergo automatic quality scoring, scam heuristics checking, and change detection. Items requiring human review or flagged for re-verification are queued below.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Live Changes Feed Section
        item {
            Text("Real-Time Opportunity Change Events", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        item {
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("⏰ Deadline Extended", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF2E7D32))
                        Text("14 Aug 2026, 10:00 AM", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Rajarshi Chhatrapati Shahu Maharaj Shikshan Shulkh (EBC)", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text("Official deadline extended from 15 Sep 2026 to 31 Oct 2026 on MahaDBT portal.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    Text("Affected Students Notified: 4,820", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("💰 Stipend Updated", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1565C0))
                        Text("14 Aug 2026, 09:45 AM", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Junior SOC & Threat Intelligence Intern (CyberShield Labs)", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text("Monthly stipend revised from ₹12,000/mo to ₹14,000/mo + PPO consideration.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Moderation Items
        item {
            Text("Ingestion Moderation Queue", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        item {
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Tata Trusts Means & Merit Grant", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFFFFF3E0)
                        ) {
                            Text("INCOMPLETE RULES", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Reason: Specific category cutoffs could not be fully parsed automatically. Marked for secondary rule audit.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { /* approve */ },
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                        ) {
                            Text("Approve with Disclaimer", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = { /* re-verify */ },
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("Re-verify Source", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

