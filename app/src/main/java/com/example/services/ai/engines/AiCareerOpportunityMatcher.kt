package com.example.services.ai.engines

import com.example.data.models.*

data class OpportunityMatchEvaluation(
    val opportunity: OpportunityItem,
    val overallScore: Int,
    val matchedSkills: List<String>,
    val missingSkills: List<String>,
    val locationCompatibility: String,
    val applicationAdvice: String
)

class AiCareerOpportunityMatcher {

    fun evaluateOpportunities(
        opportunities: List<OpportunityItem>,
        studentSkills: List<StudentSkillItem>,
        profile: StudentProfile,
        careerProfile: StudentCareerProfile? = null
    ): List<OpportunityMatchEvaluation> {
        val studentSkillNames = studentSkills.map { it.skillName.lowercase().trim() }.toSet()

        return opportunities.map { opp ->
            val required = opp.requiredSkills.map { it.trim() }
            val matched = required.filter { studentSkillNames.contains(it.lowercase()) }
            val missing = required.filter { !studentSkillNames.contains(it.lowercase()) }

            val skillRatio = if (required.isNotEmpty()) (matched.size.toFloat() / required.size.toFloat()) else 0.8f
            val baseScore = (skillRatio * 60).toInt() + 30
            val finalScore = Math.min(98, Math.max(50, baseScore))

            val locationMatch = if (opp.location.contains(profile.district, ignoreCase = true) || opp.location.contains("Remote", ignoreCase = true)) {
                "High (${opp.location} aligns with your district)"
            } else {
                "Moderate (${opp.location})"
            }

            val advice = when {
                missing.isEmpty() -> "Strong profile fit! You have all required skills. Recommended to submit application immediately."
                missing.size == 1 -> "Good match! Recommended to quickly review ${missing.first()} before interviewing."
                else -> "Partial match. Consider learning ${missing.take(2).joinToString(", ")} to boost selection probability."
            }

            OpportunityMatchEvaluation(
                opportunity = opp,
                overallScore = finalScore,
                matchedSkills = matched,
                missingSkills = missing,
                locationCompatibility = locationMatch,
                applicationAdvice = advice
            )
        }.sortedByDescending { it.overallScore }
    }
}
