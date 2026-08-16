package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import com.example.data.models.DataTransparencyAuditInfo
import com.example.data.models.IntelligenceConfidence
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntelligenceDataTransparencySheet(
    auditInfo: DataTransparencyAuditInfo,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SophisticatedDarkNavBg,
        dragHandle = { BottomSheetDefaults.DragHandle(color = LightGrayText) },
        modifier = Modifier.testTag("intelligence_transparency_sheet")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(PrimaryBlue.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = PrimaryBlue)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Data Transparency Audit", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(auditInfo.insightTitle, color = SaffronPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Confidence & Quality Grid
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Statistical Confidence", color = LightGrayText, fontSize = 13.sp)
                            val confColor = if (auditInfo.confidence == IntelligenceConfidence.HIGH) AccentGreen else AccentSaffron
                            Text(auditInfo.confidence.label, color = confColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Divider(color = Color.DarkGray.copy(alpha = 0.5f))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Verified Records Sample", color = LightGrayText, fontSize = 13.sp)
                            Text("${auditInfo.recordCountAnalyzed} listings", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Divider(color = Color.DarkGray.copy(alpha = 0.5f))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Data Freshness", color = LightGrayText, fontSize = 13.sp)
                            Text(auditInfo.freshness.label, color = PrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Divider(color = Color.DarkGray.copy(alpha = 0.5f))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Observation Window", color = LightGrayText, fontSize = 13.sp)
                            Text(auditInfo.dateWindow, color = TextWhite, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Data Sources
            item {
                Text("VERIFIED DATA SOURCES", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            items(auditInfo.dataSources) { source ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkSurfaceColor)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AccentGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(source, color = TextWhite, fontSize = 13.sp)
                }
            }

            // Privacy Protections
            item {
                Text("PRIVACY & SUPPRESSION POLICY", color = SaffronPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            items(auditInfo.privacyGuarantees) { guarantee ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkSurfaceColor)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Shield, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(guarantee, color = TextWhite, fontSize = 12.sp)
                }
            }

            // Limitations Note
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Outlined.Info, contentDescription = null, tint = AccentSaffron, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(auditInfo.limitationsNote, color = LightGrayText, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                }
            }

            item {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Close Audit Inspection", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
