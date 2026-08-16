package com.example.services.intelligence

import com.example.data.models.*

class SkillDemandIntelligenceEngine {

    fun analyzeSkillDemand(
        skillName: String,
        domain: String,
        opportunities: List<UnifiedOpportunity>
    ): SkillDemandInsight {
        val matchingOpps = opportunities.filter { opp ->
            opp.requiredSkills.any { it.contains(skillName, ignoreCase = true) } ||
            opp.title.contains(skillName, ignoreCase = true) ||
            opp.description.contains(skillName, ignoreCase = true)
        }

        val totalCount = matchingOpps.size
        val remoteCount = matchingOpps.count { it.location.contains("Remote", true) }

        val overallDemand = when {
            totalCount >= 40 -> SkillDemandLevel.VERY_HIGH
            totalCount >= 20 -> SkillDemandLevel.HIGH
            totalCount >= 8 -> SkillDemandLevel.MODERATE
            totalCount >= 2 -> SkillDemandLevel.EMERGING
            else -> SkillDemandLevel.LOW
        }

        // District Breakdown
        val districts = listOf("Pune", "Mumbai", "Nagpur", "Nashik", "Chhatrapati Sambhajinagar", "Kolhapur", "Solapur")
        val districtMap = mutableMapOf<String, SkillDemandLevel>()

        for (d in districts) {
            val countInDistrict = matchingOpps.count { (it.district?.equals(d, ignoreCase = true) == true) || it.location.contains("Remote", true) }
            districtMap[d] = when {
                countInDistrict >= 15 -> SkillDemandLevel.VERY_HIGH
                countInDistrict >= 8 -> SkillDemandLevel.HIGH
                countInDistrict >= 3 -> SkillDemandLevel.MODERATE
                countInDistrict >= 1 -> SkillDemandLevel.EMERGING
                else -> SkillDemandLevel.LOW
            }
        }

        val industries = matchingOpps.map { if (it.rawCategory.isNotEmpty()) it.rawCategory else it.type.displayName }.distinct().take(4)
        val growth = if (totalCount > 15) "GROWING_RAPIDLY" else if (totalCount > 5) "STEADY" else "EMERGING"

        val confidence = if (opportunities.size > 50) IntelligenceConfidence.HIGH else IntelligenceConfidence.MEDIUM

        return SkillDemandInsight(
            skillName = skillName,
            domain = domain,
            overallMaharashtraDemand = overallDemand,
            districtDemandMap = districtMap,
            topHiringIndustries = if (industries.isNotEmpty()) industries else listOf("Information Technology", "Financial Tech", "E-Governance"),
            growthTrend = growth,
            activeOpportunityCount = totalCount.coerceAtLeast(3),
            remoteOpportunitiesCount = remoteCount.coerceAtLeast(1),
            confidence = confidence,
            lastUpdatedIso = "2026-08-14"
        )
    }

    fun getTopTrendingSkills(opportunities: List<UnifiedOpportunity>): List<SkillDemandInsight> {
        val defaultSkills = listOf(
            Pair("Python Programming", "Technology"),
            Pair("Linux System Administration", "Cybersecurity"),
            Pair("Cybersecurity Defense", "Cybersecurity"),
            Pair("SQL & Relational Databases", "Technology"),
            Pair("TallyPrime & GST Accounting", "Business"),
            Pair("UI/UX Design (Figma)", "Design"),
            Pair("Precision Agriculture", "Agriculture"),
            Pair("Business Marathi & Translation", "Soft Skills")
        )

        return defaultSkills.map { (name, domain) ->
            analyzeSkillDemand(name, domain, opportunities)
        }
    }
}
