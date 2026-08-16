package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.OpportunityFreshness
import com.example.data.models.SourceVerificationStatus

@Composable
fun ProvenanceTrustBadge(
    verificationStatus: SourceVerificationStatus,
    sourceName: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, borderColor, icon, label) = when {
        sourceName.contains("MahaDBT", ignoreCase = true) || sourceName.contains("Government", ignoreCase = true) || sourceName.contains("DTE", ignoreCase = true) -> {
            BadgeConfig(
                bgColor = Color(0xFFE8F5E9),
                textColor = Color(0xFF1B5E20),
                borderColor = Color(0xFFA5D6A7),
                icon = Icons.Default.Verified,
                label = "Official Government Source"
            )
        }
        sourceName.contains("SPPU", ignoreCase = true) || sourceName.contains("University", ignoreCase = true) || sourceName.contains("COEP", ignoreCase = true) -> {
            BadgeConfig(
                bgColor = Color(0xFFE3F2FD),
                textColor = Color(0xFF0D47A1),
                borderColor = Color(0xFF90CAF9),
                icon = Icons.Default.School,
                label = "Verified University Feed"
            )
        }
        verificationStatus == SourceVerificationStatus.VERIFIED -> {
            BadgeConfig(
                bgColor = Color(0xFFF3E5F5),
                textColor = Color(0xFF4A148C),
                borderColor = Color(0xFFCE93D8),
                icon = Icons.Default.CheckCircle,
                label = "Direct Verified Publisher"
            )
        }
        verificationStatus == SourceVerificationStatus.PARTIALLY_VERIFIED -> {
            BadgeConfig(
                bgColor = Color(0xFFFFF8E1),
                textColor = Color(0xFFF57F17),
                borderColor = Color(0xFFFFE082),
                icon = Icons.Default.Info,
                label = "Partially Verified Source"
            )
        }
        else -> {
            BadgeConfig(
                bgColor = Color(0xFFFAFAFA),
                textColor = Color(0xFF616161),
                borderColor = Color(0xFFE0E0E0),
                icon = Icons.Default.Public,
                label = "Web Aggregated Source"
            )
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = textColor,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = label,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun FreshnessPill(
    freshness: OpportunityFreshness,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, text) = when (freshness) {
        OpportunityFreshness.LIVE -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), "● Live Sync")
        OpportunityFreshness.RECENT -> Triple(Color(0xFFE3F2FD), Color(0xFF1565C0), "✓ Recent")
        OpportunityFreshness.STALE -> Triple(Color(0xFFFFF3E0), Color(0xFFE65100), "⏳ Needs Refresh")
        OpportunityFreshness.EXPIRED -> Triple(Color(0xFFFFEBEE), Color(0xFFC62828), "✕ Expired")
        OpportunityFreshness.CACHED -> Triple(Color(0xFFF5F5F5), Color(0xFF616161), "💾 Cached")
        OpportunityFreshness.DEMO -> Triple(Color(0xFFEDE7F6), Color(0xFF5E35B1), "✨ Demo Sample")
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

private data class BadgeConfig(
    val bgColor: Color,
    val textColor: Color,
    val borderColor: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String
)
