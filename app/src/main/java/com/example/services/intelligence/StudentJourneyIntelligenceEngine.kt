package com.example.services.intelligence

import com.example.data.models.*

class StudentJourneyIntelligenceEngine {

    fun generateJourneyInsights(
        journeys: List<StudentApplicationJourney>,
        resumes: List<ResumeProfile>,
        studentSkills: List<StudentSkillItem>
    ): List<JourneyIntelligenceInsight> {
        val insights = mutableListOf<JourneyIntelligenceInsight>()

        val closingSoon = journeys.filter { it.isActionRequired }
        if (closingSoon.isNotEmpty()) {
            insights.add(
                JourneyIntelligenceInsight(
                    title = "${closingSoon.size} Application Actions Pending",
                    description = "Key deadlines are approaching for '${closingSoon.first().opportunityTitle}'. Submit required verifications.",
                    urgencyLevel = "URGENT",
                    relatedJourneyId = closingSoon.first().id,
                    actionText = "Review Application",
                    targetRoute = "MY_JOURNEY"
                )
            )
        }

        if (resumes.isEmpty()) {
            insights.add(
                JourneyIntelligenceInsight(
                    title = "Resume Profile Not Configured",
                    description = "Having an active resume profile increases your verified application match score by up to 40%.",
                    urgencyLevel = "ACTION_REQUIRED",
                    actionText = "Build Resume",
                    targetRoute = "RESUME_BUILDER"
                )
            )
        }

        if (studentSkills.size >= 3) {
            insights.add(
                JourneyIntelligenceInsight(
                    title = "Strong Verified Skill Base",
                    description = "You have verified ${studentSkills.size} skills in your profile. You are competitive for entry-level internships.",
                    urgencyLevel = "CONGRATULATORY",
                    actionText = "Explore Matched Roles",
                    targetRoute = "OPPORTUNITIES"
                )
            )
        }

        return insights
    }
}
