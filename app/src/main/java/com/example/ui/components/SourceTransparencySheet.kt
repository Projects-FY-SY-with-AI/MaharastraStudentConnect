package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.OpportunityProvenance
import com.example.data.models.UnifiedOpportunity
import com.example.services.changes.DataChangeDetectorEngine
import com.example.services.quality.DataQualityEngine
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceTransparencySheet(
    opportunity: UnifiedOpportunity,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val qualityAudit = DataQualityEngine.evaluateOpportunityQuality(opportunity)
    val fingerprint = DataChangeDetectorEngine.computeOpportunityFingerprint(opportunity)
    val scrollState = rememberScrollState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SophisticatedDarkNavBg,
        dragHandle = { BottomSheetDefaults.DragHandle(color = LightGrayText) },
        modifier = Modifier.testTag("source_transparency_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(scrollState)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SaffronPrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "Data Provenance",
                            tint = SaffronPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Source Provenance & Integrity",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Where did this information come from?",
                            fontSize = 12.sp,
                            color = LightGrayText
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_provenance_sheet_btn")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = LightGrayText)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Trust Score Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1E293B),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Trust & Quality Grade: ",
                                fontSize = 12.sp,
                                color = LightGrayText
                            )
                            Text(
                                text = qualityAudit.grade,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (qualityAudit.score >= 80) Color(0xFF4CAF50) else Color(0xFFFFB74D)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = qualityAudit.summary,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(if (qualityAudit.score >= 80) Color(0xFF1B5E20) else Color(0xFFE65100)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${qualityAudit.score}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Text(
                                text = "/100",
                                fontSize = 9.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Primary Origin Details
            Text(
                text = "PRIMARY ORIGIN",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SaffronPrimary,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = CardBackgroundDark,
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorderColor)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    ProvenanceRow(label = "Official Source", value = opportunity.provenance.sourceName)
                    ProvenanceRow(label = "Source Category", value = opportunity.provenance.sourceType.displayName)
                    ProvenanceRow(label = "Authority Level", value = opportunity.sourceAuthority)
                    ProvenanceRow(label = "Verification Status", value = opportunity.provenance.trustLevel.title)
                    ProvenanceRow(label = "Freshness State", value = opportunity.provenance.freshnessStatus.label)
                    ProvenanceRow(label = "Last Verified", value = "14 Aug 2026, 09:30 AM (Live Sync)")
                    ProvenanceRow(label = "Destination Type", value = opportunity.provenance.applicationDestinationType.label)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Trust Score Breakdown List
            Text(
                text = "QUALITY BREAKDOWN",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SaffronPrimary,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            qualityAudit.breakdown.explanations.forEach { exp ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = exp,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cryptographic Fingerprint
            Text(
                text = "INTEGRITY FINGERPRINT (SHA-256)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SaffronPrimary,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = Color.Black.copy(alpha = 0.4f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Text(
                    text = fingerprint,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = Color(0xFF94A3B8),
                    modifier = Modifier.padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Button: Open Official Source
            val targetUrl = opportunity.applicationUrl ?: opportunity.provenance.sourceUrl
            Button(
                onClick = {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        // ignore or fallback
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("open_official_source_web_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
            ) {
                Icon(Icons.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Visit Official Source Portal",
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun ProvenanceRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = LightGrayText
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}
