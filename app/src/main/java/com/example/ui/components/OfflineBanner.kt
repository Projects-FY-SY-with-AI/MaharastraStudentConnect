package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.services.network.NetworkState
import kotlinx.coroutines.delay

@Composable
fun OfflineBanner(
    networkState: NetworkState,
    modifier: Modifier = Modifier
) {
    var showRestoredBanner by remember { mutableStateOf(false) }
    var previousState by remember { mutableStateOf(networkState) }

    LaunchedEffect(networkState) {
        if (!previousState.isConnected && networkState.isConnected) {
            showRestoredBanner = true
            delay(3500)
            showRestoredBanner = false
        }
        previousState = networkState
    }

    val isOffline = !networkState.isConnected

    AnimatedVisibility(
        visible = isOffline || showRestoredBanner,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier.testTag("connectivity_banner")
    ) {
        val backgroundColor = if (isOffline) Color(0xFFD32F2F) else Color(0xFF2E7D32)
        val icon = if (isOffline) Icons.Default.WifiOff else Icons.Default.CheckCircle
        val message = if (isOffline) "📡 You're offline • Showing your saved information" else "✓ Connection restored • Syncing data"

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundColor)
                .padding(vertical = 6.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = if (isOffline) "Offline" else "Online",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = message,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
