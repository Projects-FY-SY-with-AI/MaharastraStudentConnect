package com.example.data.repository

import com.example.data.models.MockData
import com.example.data.models.Opportunity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.*

class OpportunityRepository {
    private val _opportunities = MutableStateFlow<List<Opportunity>>(MockData.opportunitiesList)
    val opportunities: StateFlow<List<Opportunity>> = _opportunities.asStateFlow()

    fun addOpportunity(opportunity: Opportunity) {
        _opportunities.value = listOf(opportunity) + _opportunities.value
    }

    // Geolocation distance formula (Haversine)
    fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0 // Radius of Earth in kilometers
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        val rawDist = r * c
        return (rawDist * 10.0).roundToInt() / 10.0
    }
}
