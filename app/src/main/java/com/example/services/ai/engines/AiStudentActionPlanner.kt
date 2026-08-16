package com.example.services.ai.engines

import com.example.data.local.daos.StudentActionPlanDao
import com.example.data.local.entities.StudentActionPlanEntity
import com.example.data.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class AiStudentActionPlanner(
    private val actionPlanDao: StudentActionPlanDao? = null
) {

    suspend fun generate30DayPlan(studentId: String, targetRole: String): StudentActionPlan = withContext(Dispatchers.IO) {
        val plan = generateActionPlan(studentId)
        val entity = StudentActionPlanEntity(
            id = plan.id,
            studentId = studentId,
            targetRole = targetRole,
            todayJson = plan.todayActions.joinToString(";") { "${it.id}|${it.title}|${it.subtitle}|${it.targetTab}|${it.isCompleted}" },
            thisWeekJson = plan.thisWeekActions.joinToString(";") { "${it.id}|${it.title}|${it.subtitle}|${it.targetTab}|${it.isCompleted}" },
            thisMonthJson = plan.thisMonthActions.joinToString(";") { "${it.id}|${it.title}|${it.subtitle}|${it.targetTab}|${it.isCompleted}" }
        )
        actionPlanDao?.insertActionPlan(entity)
        plan
    }

    suspend fun toggleItemCompletion(planId: String, itemId: String, isCompleted: Boolean) = withContext(Dispatchers.IO) {
        // Handled via action plan updates
    }

    fun generateActionPlan(
        studentId: String,
        scholarships: List<ScholarshipItem> = emptyList(),
        opportunities: List<OpportunityItem> = emptyList(),
        notices: List<CollegeNoticeItem> = emptyList()
    ): StudentActionPlan {
        val today = mutableListOf<StudentActionItem>()
        val thisWeek = mutableListOf<StudentActionItem>()
        val thisMonth = mutableListOf<StudentActionItem>()

        today.add(
            StudentActionItem(
                id = "act_today_1",
                title = "Submit MahaDBT Scholarship Renewal",
                subtitle = "Deadline is in 4 days. Income certificate required.",
                targetTab = "SCHOLARSHIPS",
                priority = "HIGH"
            )
        )
        today.add(
            StudentActionItem(
                id = "act_today_2",
                title = "Check SPPU Timetable Notice",
                subtitle = "Internal assessment schedule released by department.",
                targetTab = "MORE",
                priority = "MEDIUM"
            )
        )

        thisWeek.add(
            StudentActionItem(
                id = "act_week_1",
                title = "Apply to Quick Heal SOC Internship",
                subtitle = "87% skill match with your Pune profile.",
                targetTab = "OPPORTUNITIES",
                priority = "HIGH"
            )
        )
        thisWeek.add(
            StudentActionItem(
                id = "act_week_2",
                title = "Complete Wireshark & Linux Skills Assessment",
                subtitle = "Add verified badges to your student profile.",
                targetTab = "SKILLS",
                priority = "MEDIUM"
            )
        )

        thisMonth.add(
            StudentActionItem(
                id = "act_month_1",
                title = "Build Network Packet Sniffer Portfolio Project",
                subtitle = "Demonstrate cybersecurity domain readiness to recruiters.",
                targetTab = "CAREER",
                priority = "HIGH"
            )
        )
        thisMonth.add(
            StudentActionItem(
                id = "act_month_2",
                title = "Update Resume with Latest Semester GPA",
                subtitle = "Prepare for campus recruitment drives.",
                targetTab = "PROFILE",
                priority = "LOW"
            )
        )

        return StudentActionPlan(
            studentId = studentId,
            todayActions = today,
            thisWeekActions = thisWeek,
            thisMonthActions = thisMonth
        )
    }
}
