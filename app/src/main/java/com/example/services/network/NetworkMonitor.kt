package com.example.services.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class NetworkState(val label: String, val isConnected: Boolean) {
    ONLINE("Online", isConnected = true),
    OFFLINE("Offline", isConnected = false),
    LIMITED("Limited Connection", isConnected = true),
    UNKNOWN("Network Unknown", isConnected = false)
}

class NetworkMonitor(context: Context) {

    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _networkState = MutableStateFlow(determineCurrentState())
    val networkState: StateFlow<NetworkState> = _networkState.asStateFlow()

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _networkState.value = NetworkState.ONLINE
        }

        override fun onLost(network: Network) {
            _networkState.value = NetworkState.OFFLINE
        }

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            val hasInternet =
                networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                        networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)

            _networkState.value = if (hasInternet) NetworkState.ONLINE else NetworkState.LIMITED
        }
    }

    init {
        try {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            connectivityManager.registerNetworkCallback(request, networkCallback)
        } catch (e: Exception) {
            _networkState.value = NetworkState.UNKNOWN
        }
    }

    private fun determineCurrentState(): NetworkState {
        return try {
            val activeNetwork = connectivityManager.activeNetwork ?: return NetworkState.OFFLINE
            val capabilities =
                connectivityManager.getNetworkCapabilities(activeNetwork) ?: return NetworkState.OFFLINE

            if (capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            ) {
                NetworkState.ONLINE
            } else {
                NetworkState.LIMITED
            }
        } catch (e: Exception) {
            NetworkState.OFFLINE
        }
    }

    fun isOnline(): Boolean = _networkState.value.isConnected
}
