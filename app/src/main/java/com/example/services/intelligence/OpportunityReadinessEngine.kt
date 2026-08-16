package com.example.services.intelligence

import com.example.data.models.*

class OpportunityReadinessEngine {

    fun evaluateReadiness(
        opportunity: UnifiedOpportunity,
        profile: StudentProfile,
        studentSkills: List<StudentSkillItem>,
        resumes: List<ResumeProfile>,
        documents: List<StudentDocument>
    ): OpportunityReadinessReport {
        // 1. Profile Match (max 100)
        var profileScore = 70
        if (profile.profileStrengthScore >= 80) profileScore += 20
        profileScore = profileScore.coerceIn(0, 100)

        // 2. Skills Match (max 100)
        val required = opportunity.requiredSkills
        val matchedSkills = required.filter { req ->
            studentSkills.any { it.skillName.contains(req, ignoreCase = true) }
        }
        val skillsScore = if (required.isNotEmpty()) {
            (matchedSkills.size * 100 / required.size).coerceIn(0, 100)
        } else 85

        // 3. Education Match (max 100)
        val courseMatches = opportunity.eligibility.isEmpty() ||
                opportunity.eligibility.any { it.contains(profile.currentCourse, ignoreCase = true) } ||
                opportunity.eligibility.any { it.contains("All", ignoreCase = true) }
        val educationScore = if (courseMatches) 100 else 60

        // 4. Documents Match (max 100)
        val hasResume = resumes.isNotEmpty()
        val docCount = documents.size
        var docsScore = 40
        if (hasResume) docsScore += 40
        if (docCount >= 2) docsScore += 20
        docsScore = docsScore.coerceIn(0, 100)

        // Overall Weighted Average
        val overall = (profileScore * 0.2f + skillsScore * 0.4f + educationScore * 0.2f + docsScore * 0.2f).toInt().coerceIn(0, 100)

        val matchingQuals = mutableListOf<String>()
        val missingReqs = mutableListOf<String>()
        val actions = mutableListOf<ReadinessActionItem>()

        if (hasResume) {
            matchingQuals.add("Active targeted resume ready for export")
        } else {
            missingReqs.add("Resume not generated")
            actions.add(ReadinessActionItem("Create a targeted resume in Resume Builder", true, "UPDATE_RESUME"))
        }

        matchedSkills.forEach {
            matchingQuals.add("Skill verified: $it")
        }

        val missingSkills = required.filter { req ->
            studentSkills.none { it.skillName.contains(req, ignoreCase = true) }
        }
        missingSkills.forEach {
            missingReqs.add("Missing required skill: $it")
            actions.add(ReadinessActionItem("Complete introductory module on $it", false, "LEARN_SKILL"))
        }

        if (courseMatches) {
            matchingQuals.add("Academic eligibility matches: ${profile.currentCourse}")
        }

        if (docCount < 2) {
            missingReqs.add("Latest marksheet or Aadhaar verification document recommended")
            actions.add(ReadinessActionItem("Upload latest semester marksheet to Document Vault", false, "UPLOAD_DOC"))
        }

        if (actions.isEmpty()) {
            actions.add(ReadinessActionItem("Submit application with single-click verified consent", false, "APPLY"))
        }

        return OpportunityReadinessReport(
            opportunityId = opportunity.id,
            opportunityTitle = opportunity.title,
            organizationName = opportunity.source,
            overallMatchPercentage = overall,
            profileScore = profileScore,
            skillsScore = skillsScore,
            educationScore = educationScore,
            documentsScore = docsScore,
            matchingQualifications = matchingQuals,
            missingRequirements = missingReqs,
            recommendedActions = actions,
            canApplyDirectly = overall >= 65 && hasResume
        )
    }
}
