package com.example.services.intelligence

import com.example.data.models.*

class PersonalCareerActionPlanEngine {

    fun generateActionPlan(
        studentId: String,
        careerProfile: StudentCareerProfile,
        studentSkills: List<StudentSkillItem>,
        journeys: List<StudentApplicationJourney>,
        resumes: List<ResumeProfile>
    ): PersonalCareerActionPlan {
        val targetGoal = careerProfile.careerGoals.firstOrNull() ?: "Cybersecurity & Technology"

        val highPriority = mutableListOf<CareerActionTask>()
        val thisWeek = mutableListOf<CareerActionTask>()
        val thisMonth = mutableListOf<CareerActionTask>()
        val future = mutableListOf<CareerActionTask>()

        // Resume check
        if (resumes.isEmpty() || resumes.first().projectsText.length < 20) {
            highPriority.add(
                CareerActionTask(
                    title = "Update Targeted Resume with Project Details",
                    description = "Add at least 2 practical academic or self-directed projects showing practical skill application.",
                    priority = ActionTaskPriority.HIGH_PRIORITY,
                    actionCategory = "RESUME",
                    navigationTarget = "RESUME_BUILDER"
                )
            )
        }

        // Skills check
        if (studentSkills.none { it.skillName.contains("Linux", true) || it.skillName.contains("Python", true) }) {
            highPriority.add(
                CareerActionTask(
                    title = "Verify Core Foundational Skills",
                    description = "Add Linux Administration or Python Programming to your verified Skill Portfolio.",
                    priority = ActionTaskPriority.HIGH_PRIORITY,
                    actionCategory = "SKILL",
                    navigationTarget = "CAREER_INTELLIGENCE"
                )
            )
        }

        // This Week tasks
        val pendingApplications = journeys.filter { it.status == ApplicationJourneyStatus.PREPARING || it.isActionRequired }
        if (pendingApplications.isNotEmpty()) {
            thisWeek.add(
                CareerActionTask(
                    title = "Complete ${pendingApplications.first().opportunityTitle} Submission",
                    description = "Submit required documents before the upcoming deadline.",
                    priority = ActionTaskPriority.THIS_WEEK,
                    actionCategory = "APPLICATION",
                    navigationTarget = "MY_JOURNEY"
                )
            )
        } else {
            thisWeek.add(
                CareerActionTask(
                    title = "Apply to 2 Matching Opportunities",
                    description = "Submit applications to verified listings in ${careerProfile.preferredLocations.firstOrNull() ?: "Pune"}.",
                    priority = ActionTaskPriority.THIS_WEEK,
                    actionCategory = "APPLICATION",
                    navigationTarget = "OPPORTUNITIES"
                )
            )
        }

        thisWeek.add(
            CareerActionTask(
                title = "Explore SIEM & Security Log Analysis Basics",
                description = "Spend 2 hours reviewing open-source log analysis tools (Splunk / ELK fundamentals).",
                priority = ActionTaskPriority.THIS_WEEK,
                actionCategory = "SKILL",
                navigationTarget = "SKILL_EXPLORER"
            )
        )

        // This Month tasks
        thisMonth.add(
            CareerActionTask(
                title = "Build Network Port Scanner or REST API Project",
                description = "Complete a runnable GitHub repository showcasing networking socket programming.",
                priority = ActionTaskPriority.THIS_MONTH,
                actionCategory = "PORTFOLIO",
                navigationTarget = "RESUME_BUILDER"
            )
        )

        thisMonth.add(
            CareerActionTask(
                title = "Review MahaDBT & Private Trust Deadlines",
                description = "Verify renewal eligibility for ongoing merit and department scholarships.",
                priority = ActionTaskPriority.THIS_MONTH,
                actionCategory = "SCHOLARSHIP",
                navigationTarget = "SCHOLARSHIPS"
            )
        )

        // Future milestones
        future.add(
            CareerActionTask(
                title = "Secure Summer SOC or Software Internship",
                description = "Target full-time 8-week corporate or government technical internship placement.",
                priority = ActionTaskPriority.FUTURE_GOAL,
                actionCategory = "APPLICATION",
                navigationTarget = "OPPORTUNITIES"
            )
        )

        future.add(
            CareerActionTask(
                title = "Attempt CompTIA Security+ or NPTEL Domain Certification",
                description = "Earn a standardized credential to elevate recruiter interview callbacks.",
                priority = ActionTaskPriority.FUTURE_GOAL,
                actionCategory = "SKILL",
                navigationTarget = "CAREER_INTELLIGENCE"
            )
        )

        return PersonalCareerActionPlan(
            studentId = studentId,
            careerGoal = targetGoal,
            planTitle = "30-Day Growth Plan: $targetGoal",
            highPriorityTasks = highPriority,
            thisWeekTasks = thisWeek,
            thisMonthTasks = thisMonth,
            futureMilestones = future,
            generatedAt = System.currentTimeMillis()
        )
    }
}
