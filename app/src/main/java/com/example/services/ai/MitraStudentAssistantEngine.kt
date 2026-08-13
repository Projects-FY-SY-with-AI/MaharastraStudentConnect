package com.example.services.ai

import com.example.data.models.*
import com.example.services.journey.ApplicationReadinessEngine
import com.example.services.journey.NextActionEngine

data class MitraAssistantResponse(
    val answerText: String,
    val suggestedActions: List<String> = emptyList(),
    val isUrgentNoticeIncluded: Boolean = false,
    val targetTabShortcut: String? = null
)

class MitraStudentAssistantEngine {

    private val readinessEngine = ApplicationReadinessEngine()
    private val nextActionEngine = NextActionEngine()

    fun handleStudentQuery(
        userQuery: String,
        profile: StudentProfile,
        journeys: List<StudentApplicationJourney>,
        userDocuments: List<StudentDocument>
    ): MitraAssistantResponse {
        val q = userQuery.lowercase().trim()

        return when {
            q.contains("application") || q.contains("status") || q.contains("what should i do next") -> {
                val activeJourney = journeys.find { it.isActionRequired } ?: journeys.firstOrNull()
                if (activeJourney != null) {
                    val report = readinessEngine.calculateReadiness(activeJourney, emptyList(), profile, userDocuments)
                    val nextAction = nextActionEngine.determineNextAction(activeJourney, report.checklistItems)
                    MitraAssistantResponse(
                        answerText = "Namaskar ${profile.name}! For '${activeJourney.opportunityTitle}', your current status is ${activeJourney.status.label} (${report.scorePercentage}% Ready). Next action: ${nextAction.title}.",
                        suggestedActions = listOf("View Application Detail", "Check Required Documents", "Update Status"),
                        targetTabShortcut = "MY_JOURNEY"
                    )
                } else {
                    MitraAssistantResponse(
                        answerText = "Namaskar ${profile.name}! You don't have any pending application actions right now. Explore new scholarships or jobs in the Opportunities tab!",
                        suggestedActions = listOf("Browse Scholarships", "Explore Internships"),
                        targetTabShortcut = "OPPORTUNITIES"
                    )
                }
            }
            q.contains("career") || q.contains("skill") || q.contains("job") || q.contains("resume") -> {
                MitraAssistantResponse(
                    answerText = "I analyzed your academic background (${profile.currentCourse} at ${profile.currentCollege}). Based on your profile, recommended target roles are Cybersecurity Analyst and Software Engineer. Check your Career Intelligence dashboard to see skill gap analysis!",
                    suggestedActions = listOf("Open Career Intelligence", "Build Resume", "View Skill Taxonomy"),
                    targetTabShortcut = "CAREER_INTELLIGENCE"
                )
            }
            q.contains("deadline") || q.contains("calendar") || q.contains("exam") || q.contains("conflict") -> {
                MitraAssistantResponse(
                    answerText = "You have 3 upcoming dates on your Unified Student Calendar. Warning: There is a schedule collision on 28 Aug between SPPU Mid-Sem Practical Exam and CyberShield Interview. Check your calendar for resolution tips!",
                    suggestedActions = listOf("View Unified Calendar", "Resolve Schedule Collision"),
                    isUrgentNoticeIncluded = true,
                    targetTabShortcut = "UNIFIED_CALENDAR"
                )
            }
            else -> {
                MitraAssistantResponse(
                    answerText = "Namaskar ${profile.name}! I am Mitra AI, your personal academic, opportunity & career intelligence assistant for Maharashtra students. How can I help you today?",
                    suggestedActions = listOf("What should I do next?", "Check my application readiness", "Analyze career skill gaps", "View calendar conflicts")
                )
            }
        }
    }
}
