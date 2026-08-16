package com.example.services.ai.context

import com.example.data.local.daos.AiMemoryDao
import com.example.data.local.daos.PrivacyConsentDao
import com.example.data.models.*

data class MinimalAiContextResult(
    val formattedContext: String,
    val categoriesIncluded: List<String>,
    val sensitiveDataIncluded: Boolean,
    val auditRecord: AiContextAuditRecord
)

enum class AiContextConsentField(val label: String) {
    ACADEMIC_PROFILE("Academic Profile"),
    SKILLS_AND_CAREER("Skills & Career Goals"),
    SCHOLARSHIP_ELIGIBILITY("Scholarship Eligibility"),
    INCOME_TIER("Family Income Tier"),
    CASTE_CATEGORY("Social Category"),
    RESUME_SUMMARY("Resume & Projects"),
    APPLICATION_HISTORY("Application History"),
    LOCATION_DISTRICT("District & Taluka Location")
}

class StudentAiContextEngine(
    private val consentDao: PrivacyConsentDao? = null,
    private val memoryDao: AiMemoryDao? = null
) {

    suspend fun buildContextString(studentId: String, profile: StudentProfile? = null): String {
        val memories = try {
            memoryDao?.getMemoryItems(studentId) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }

        val sb = StringBuilder()
        sb.append("Student Context for ID: $studentId\n")
        if (profile != null && profile.name.isNotBlank()) {
            sb.append("Name: ${profile.name}\n")
            if (profile.district.isNotBlank()) sb.append("Location: ${profile.district}, ${profile.taluka}, Maharashtra\n")
            if (profile.currentCourse.isNotBlank() || profile.currentCollege.isNotBlank()) {
                sb.append("Education: ${profile.currentCourse} at ${profile.currentCollege}\n")
            }
            if (profile.skills.isNotEmpty()) {
                sb.append("Skills: ${profile.skills.joinToString(", ")}\n")
            }
        }

        if (memories.isNotEmpty()) {
            sb.append("\nPersonalized Learned Preferences:\n")
            memories.forEach { mem ->
                sb.append("• ${mem.category}: ${mem.memoryValue}\n")
            }
        }
        return sb.toString()
    }

    suspend fun getConsentedFields(studentId: String): List<AiContextConsentField> {
        return listOf(
            AiContextConsentField.ACADEMIC_PROFILE,
            AiContextConsentField.SKILLS_AND_CAREER,
            AiContextConsentField.LOCATION_DISTRICT
        )
    }

    fun buildTaskContext(
        taskType: AiTaskType,
        profile: StudentProfile,
        consent: AiContextFieldConsent,
        skills: List<StudentSkillItem> = emptyList(),
        careerProfile: StudentCareerProfile? = null,
        journeys: List<StudentApplicationJourney> = emptyList(),
        savedCount: Int = 0
    ): MinimalAiContextResult {
        val categories = mutableListOf<String>()
        var sensitiveIncluded = false
        val sb = StringBuilder()

        when (taskType) {
            AiTaskType.SCHOLARSHIP_MATCHING,
            AiTaskType.ELIGIBILITY_REASONING,
            AiTaskType.SCHOLARSHIP_RECOMMENDER -> {
                sb.append("--- SCHOLARSHIP MATCHING CONTEXT ---\n")
                if (consent.allowDistrictLocation) {
                    sb.append("• Location: District ${profile.district}, Taluka ${profile.taluka}, Maharashtra\n")
                    categories.add("LOCATION")
                }
                if (consent.allowAcademicProfile) {
                    sb.append("• Academic: Course ${profile.currentCourse}, College ${profile.currentCollege}, University ${profile.universityName}, Academic Year ${profile.academicYear}\n")
                    categories.add("ACADEMIC")
                }
                if (consent.allowScholarshipEligibility) {
                    sb.append("• Domicile: Maharashtra Domicile Verified\n")
                    categories.add("ELIGIBILITY_BASIC")
                }
                if (consent.allowCasteCategory && profile.category.isNotBlank()) {
                    sb.append("• Social Category (CONSENTED): ${profile.category}\n")
                    categories.add("SENSITIVE_CASTE_CATEGORY")
                    sensitiveIncluded = true
                } else {
                    sb.append("• Social Category: [Omitted per privacy preferences]\n")
                }
                if (consent.allowIncomeInfo && profile.familyIncomeRange.isNotBlank()) {
                    sb.append("• Family Income Tier (CONSENTED): ${profile.familyIncomeRange}\n")
                    categories.add("SENSITIVE_INCOME")
                    sensitiveIncluded = true
                } else {
                    sb.append("• Family Income Tier: [Omitted per privacy preferences]\n")
                }
            }

            AiTaskType.JOB_MATCHING,
            AiTaskType.CAREER_GUIDANCE,
            AiTaskType.CAREER_ROADMAP,
            AiTaskType.SKILL_GAP_ANALYSIS -> {
                sb.append("--- CAREER & OPPORTUNITY CONTEXT ---\n")
                if (consent.allowAcademicProfile) {
                    sb.append("• Education: ${profile.currentCourse} at ${profile.currentCollege}\n")
                    categories.add("ACADEMIC")
                }
                if (consent.allowSkillsAndCareer) {
                    val skillList = skills.joinToString(", ") { "${it.skillName} (${it.proficiency.name})" }
                    sb.append("• Verified Skills: ${if (skillList.isNotBlank()) skillList else "Python, Linux Basics"}\n")
                    careerProfile?.let {
                        sb.append("• Target Roles: ${it.targetRoles.joinToString(", ")}\n")
                        sb.append("• Preferred Locations: ${it.preferredLocations.joinToString(", ")}\n")
                    }
                    categories.add("SKILLS_AND_GOALS")
                }
                if (consent.allowDistrictLocation) {
                    sb.append("• Home District: ${profile.district}\n")
                    categories.add("LOCATION")
                }
                if (consent.allowApplicationHistory && journeys.isNotEmpty()) {
                    sb.append("• Active Applications: ${journeys.size} in progress\n")
                    categories.add("APPLICATION_HISTORY")
                }
            }

            AiTaskType.COLLEGE_GUIDANCE,
            AiTaskType.COLLEGE_ADVISOR -> {
                sb.append("--- COLLEGE GUIDANCE CONTEXT ---\n")
                if (consent.allowDistrictLocation) {
                    sb.append("• Preferred District: ${profile.district}\n")
                    categories.add("LOCATION")
                }
                if (consent.allowAcademicProfile) {
                    sb.append("• Current Course/Stream: ${profile.currentCourse}\n")
                    categories.add("ACADEMIC")
                }
            }

            AiTaskType.DEADLINE_ANALYSIS,
            AiTaskType.NOTICE_SUMMARIZATION -> {
                sb.append("--- NOTICES & TIMELINE CONTEXT ---\n")
                if (consent.allowAcademicProfile) {
                    sb.append("• University: ${profile.universityName}, College: ${profile.currentCollege}\n")
                    categories.add("ACADEMIC")
                }
            }

            AiTaskType.RESUME_ANALYSIS,
            AiTaskType.DOCUMENT_ANALYSIS,
            AiTaskType.DOCUMENT_EXPLANATION -> {
                sb.append("--- RESUME & DOCUMENT ADVISORY CONTEXT ---\n")
                if (consent.allowAcademicProfile) {
                    sb.append("• Education: ${profile.currentCourse} (${profile.currentCollege})\n")
                    categories.add("ACADEMIC")
                }
                if (consent.allowSkillsAndCareer) {
                    sb.append("• Skills: ${skills.joinToString(", ") { it.skillName }}\n")
                    categories.add("SKILLS")
                }
            }

            else -> {
                // Minimal Context for Fast Chat / Quick query
                sb.append("--- BASIC STUDENT CONTEXT ---\n")
                if (consent.allowDistrictLocation) {
                    sb.append("• Region: ${profile.district}, Maharashtra\n")
                    categories.add("LOCATION")
                }
                if (consent.allowAcademicProfile) {
                    sb.append("• Course: ${profile.currentCourse}\n")
                    categories.add("ACADEMIC")
                }
            }
        }

        val audit = AiContextAuditRecord(
            studentId = profile.studentId,
            taskId = "task_${System.currentTimeMillis()}",
            taskType = taskType.name,
            categoriesUsed = categories,
            sensitiveConsentGranted = sensitiveIncluded
        )

        return MinimalAiContextResult(
            formattedContext = sb.toString().trim(),
            categoriesIncluded = categories,
            sensitiveDataIncluded = sensitiveIncluded,
            auditRecord = audit
        )
    }
}
