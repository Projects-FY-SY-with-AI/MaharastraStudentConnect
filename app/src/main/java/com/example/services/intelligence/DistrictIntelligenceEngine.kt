package com.example.services.intelligence

import com.example.data.models.*

class DistrictIntelligenceEngine(
    private val pipeline: StudentIntelligencePipeline = StudentIntelligencePipeline()
) {

    private val supportedDistricts = listOf(
        "All Maharashtra",
        "Pune",
        "Mumbai",
        "Nagpur",
        "Nashik",
        "Chhatrapati Sambhajinagar",
        "Kolhapur",
        "Solapur",
        "Amravati",
        "Nanded",
        "Thane",
        "Satara",
        "Sangli",
        "Ahmednagar",
        "Jalgaon",
        "Latur",
        "Akola",
        "Dhule",
        "Chandrapur",
        "Ratnagiri",
        "Sindhudurg"
    )

    fun getSupportedDistricts(): List<String> = supportedDistricts

    fun getDistrictSummary(
        districtName: String,
        opportunities: List<UnifiedOpportunity>
    ): DistrictIntelligenceSummary {
        return pipeline.executePipeline(opportunities, districtName)
    }

    fun getAllDistrictSummaries(opportunities: List<UnifiedOpportunity>): List<DistrictIntelligenceSummary> {
        return supportedDistricts.map { getDistrictSummary(it, opportunities) }
    }
}
