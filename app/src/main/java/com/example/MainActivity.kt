package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.services.notification.NativeNotificationManager
import com.example.services.sync.WorkManagerSyncScheduler
import com.example.ui.screens.MainAppScreen
import com.example.ui.theme.StudentConnectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize WorkManager Background Coordinated Workers
        val syncScheduler = WorkManagerSyncScheduler(applicationContext)
        syncScheduler.scheduleAllBackgroundSyncs()

        // Extract Notification Deep Link Extras if opened from System Tray
        val deepLinkType = intent?.getStringExtra(NativeNotificationManager.EXTRA_DEEP_LINK_TYPE)
        val deepLinkId = intent?.getStringExtra(NativeNotificationManager.EXTRA_DEEP_LINK_ID)

        setContent {
            StudentConnectTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainAppScreen(
                        deepLinkType = deepLinkType,
                        deepLinkId = deepLinkId
                    )
                }
            }
        }
    }
}


