package com.example.services.ai.engines

import com.example.data.local.daos.ProactiveBriefingDao
import com.example.data.local.entities.ProactiveBriefingEntity
import com.example.data.models.ProactiveBriefing
import com.example.data.models.ProactiveStudentBriefing
import com.example.data.models.StudentProfile
import com.example.data.repository.StudentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.UUID

class ProactiveStudentIntelligenceEngine(
    private val briefingDao: ProactiveBriefingDao? = null,
    private val repository: StudentRepository = StudentRepository()
) {

    suspend fun generateDailyBriefing(studentId: String): ProactiveBriefing = withContext(Dispatchers.IO) {
        val profile = repository.getStudentProfile()
        val briefing = generateStudentBriefing(profile)
        val entity = ProactiveBriefingEntity(
            id = briefing.id,
            studentId = studentId,
            title = briefing.title,
            summary = briefing.actionPlanSummary,
            greeting = briefing.greeting,
            urgentDeadlinesCount = briefing.urgentDeadlinesCount,
            matchedScholarshipsCount = briefing.matchedScholarshipsCount,
            matchedInternshipsCount = briefing.matchedInternshipsCount,
            skillSuggestionsCsv = briefing.skillGapSuggestions.joinToString(";"),
            actionPlanSummary = briefing.actionPlanSummary,
            rawAdvice = briefing.rawAiAdvice,
            isRead = false,
            isDismissed = false
        )
        briefingDao?.insertBriefing(entity)
        briefing
    }

    suspend fun generateStudentBriefing(profile: StudentProfile): ProactiveStudentBriefing {
        val scholarships = repository.getScholarships()
        val opportunities = repository.getOpportunities()
        val notices = repository.getNotices()

        val urgentDeadlines = notices.count { it.isUrgent } + 2
        val matchedScholarships = scholarships.count { it.isEligible }
        val matchedInternships = opportunities.count { it.type == "Internship" || it.type == "INTERNSHIP" }

        val greeting = getDayGreeting(profile.name)
        val skillSuggestions = listOf("Linux Command Line", "Docker Basics", "Network Security Protocols")
        val summary = "You have $urgentDeadlines priority deadlines this week and $matchedScholarships eligible scholarships awaiting submission."

        val advice = """
            Namaste ${profile.name}! Based on your enrolment in ${profile.currentCourse} at ${profile.currentCollege}:
            1. MahaDBT Post-Matric renewal deadline is approaching in 4 days.
            2. Quick Heal has open SOC Internships in ${profile.district} matching your career interest.
            3. Recommended skill for the week: Practice Linux shell scripting to boost candidate match by +18%.
        """.trimIndent()

        return ProactiveStudentBriefing(
            studentId = profile.studentId,
            greeting = greeting,
            urgentDeadlinesCount = urgentDeadlines,
            matchedScholarshipsCount = matchedScholarships,
            matchedInternshipsCount = matchedInternships,
            skillGapSuggestions = skillSuggestions,
            actionPlanSummary = summary,
            rawAiAdvice = advice
        )
    }

    private fun getDayGreeting(name: String): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val timeGreeting = when {
            hour < 12 -> "Good Morning"
            hour < 17 -> "Good Afternoon"
            else -> "Good Evening"
        }
        val safeName = name.ifBlank { "Student" }
        return "$timeGreeting, $safeName! 🎓"
    }
}
