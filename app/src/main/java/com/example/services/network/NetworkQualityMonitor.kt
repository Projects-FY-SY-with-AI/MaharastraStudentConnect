package com.example.services.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.example.data.models.NetworkMetrics
import com.example.data.models.NetworkQuality
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Phase 15 Network Quality Intelligence Monitor
 * Distinguishes between High-speed WiFi/5G, Limited 2G/3G, Metered Cellular, and Complete Offline.
 */
class NetworkQualityMonitor(context: Context) {

    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _networkMetrics = MutableStateFlow(determineInitialMetrics())
    val networkMetrics: StateFlow<NetworkMetrics> = _networkMetrics.asStateFlow()

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            updateMetrics(network)
        }

        override fun onLost(network: Network) {
            _networkMetrics.value = NetworkMetrics(
                quality = NetworkQuality.OFFLINE,
                latencyMs = 0L,
                bandwidthKbps = 0L,
                isMetered = false,
                lastStateChange = System.currentTimeMillis()
            )
        }

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            updateMetrics(network, networkCapabilities)
        }
    }

    init {
        try {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            connectivityManager.registerNetworkCallback(request, networkCallback)
        } catch (e: Exception) {
            // Fallback gracefully
        }
    }

    private fun updateMetrics(network: Network, capabilities: NetworkCapabilities? = null) {
        val caps = capabilities ?: connectivityManager.getNetworkCapabilities(network)
        if (caps == null) {
            _networkMetrics.value = NetworkMetrics(quality = NetworkQuality.OFFLINE)
            return
        }

        val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val isValidated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        val isMetered = !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
        val downstreamBandwidth = caps.linkDownstreamBandwidthKbps.toLong()

        val quality = when {
            !hasInternet -> NetworkQuality.OFFLINE
            !isValidated -> NetworkQuality.LIMITED
            downstreamBandwidth > 15_000 -> NetworkQuality.EXCELLENT
            downstreamBandwidth > 3_000 -> NetworkQuality.GOOD
            downstreamBandwidth > 500 -> NetworkQuality.LIMITED
            else -> NetworkQuality.POOR
        }

        val latencyEst = when (quality) {
            NetworkQuality.EXCELLENT -> 25L
            NetworkQuality.GOOD -> 60L
            NetworkQuality.LIMITED -> 180L
            NetworkQuality.POOR -> 450L
            NetworkQuality.OFFLINE -> 0L
        }

        _networkMetrics.value = NetworkMetrics(
            quality = quality,
            latencyMs = latencyEst,
            bandwidthKbps = downstreamBandwidth.coerceAtLeast(1000L),
            isMetered = isMetered,
            lastStateChange = System.currentTimeMillis()
        )
    }

    private fun determineInitialMetrics(): NetworkMetrics {
        return try {
            val activeNetwork = connectivityManager.activeNetwork
            val caps = connectivityManager.getNetworkCapabilities(activeNetwork)
            if (caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                NetworkMetrics(quality = NetworkQuality.EXCELLENT)
            } else {
                NetworkMetrics(quality = NetworkQuality.GOOD)
            }
        } catch (e: Exception) {
            NetworkMetrics(quality = NetworkQuality.GOOD)
        }
    }
}
