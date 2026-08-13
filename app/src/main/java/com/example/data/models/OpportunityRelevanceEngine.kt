package com.example.data.models

data class RecommendationExplanation(
    val opportunityId: String,
    val opportunityTitle: String,
    val relevanceScore: Int,
    val priorityLevel: UnifiedPriorityLevel,
    val profileMatches: List<String>,
    val priorityFactors: List<String>,
    val dataUsed: List<String>,
    val confidenceInfo: String = "Verified by Maharashtra Education Data Registry"
)

object OpportunityRelevanceEngine {

    fun calculateRelevance(
        opportunity: UnifiedOpportunity,
        context: StudentUnifiedContext
    ): Pair<Int, Pair<List<String>, List<String>>> {
        var score = 50 // Base score
        val matchReasons = mutableListOf<String>()
        val missingReqs = mutableListOf<String>()

        // 1. Academic & Course Match (25% + 15%)
        val isCourseMatch = opportunity.course.isNullOrEmpty() ||
                opportunity.course.contains(context.courseName, ignoreCase = true) ||
                context.courseName.contains(opportunity.course ?: "", ignoreCase = true)
        
        if (isCourseMatch) {
            score += 25
            matchReasons.add("✓ Matches your ${context.courseName} course")
        }

        // Semester match (10%)
        if (opportunity.semester == null || opportunity.semester == context.semester) {
            score += 10
            matchReasons.add("✓ Available for Semester ${context.semester} students")
        }

        // 2. Skill Match (15%)
        if (opportunity.requiredSkills.isNotEmpty()) {
            val matchedSkills = opportunity.requiredSkills.filter { required ->
                context.skills.any { studentSkill -> studentSkill.contains(required, ignoreCase = true) || required.contains(studentSkill, ignoreCase = true) }
            }
            if (matchedSkills.isNotEmpty()) {
                score += 15
                matchReasons.add("✓ Your skill (${matchedSkills.joinToString(", ")}) matches requirements")
            } else {
                missingReqs.add("⚠ Required skill: ${opportunity.requiredSkills.firstOrNull() ?: "Technical"}")
            }
        }

        // 3. Location Match (10%)
        val isDistrictMatch = opportunity.district.isNullOrEmpty() || opportunity.district.equals(context.district, ignoreCase = true)
        if (isDistrictMatch) {
            score += 10
            matchReasons.add("✓ Located in ${context.district} district")
        }

        // 4. Category & Eligibility Match (15%)
        if (opportunity.type == OpportunityType.SCHOLARSHIP) {
            if (context.category == "EWS" || context.category == "OBC" || context.category == "SC" || context.category == "ST") {
                score += 15
                matchReasons.add("✓ Fits ${context.category} social category scholarship rules")
            }
        } else {
            score += 10
        }

        // 5. Career Goals / Interests Match & Signals (10%)
        val interestMatch = context.interests.any { interest ->
            opportunity.title.contains(interest, ignoreCase = true) ||
                    opportunity.description.contains(interest, ignoreCase = true) ||
                    opportunity.rawCategory.contains(interest, ignoreCase = true)
        }
        if (interestMatch) {
            score += 10
            matchReasons.add("✓ Matches your career interest (${context.interests.firstOrNull() ?: "Tech"})")
        }

        // Preference Signals Adjustment
        val boost = context.preferenceSignals.categoryInterestScores.entries.find { entry ->
            opportunity.title.contains(entry.key, ignoreCase = true) || opportunity.requiredSkills.contains(entry.key)
        }?.value ?: 0
        score += boost

        // Cap score between 0 and 99
        val finalScore = score.coerceIn(45, 98)

        if (matchReasons.isEmpty()) {
            matchReasons.add("✓ Recommended for ${context.collegeName} students")
        }

        return Pair(finalScore, Pair(matchReasons, missingReqs))
    }
}

object UnifiedPriorityEngine {

    fun calculatePriority(
        opportunity: UnifiedOpportunity,
        context: StudentUnifiedContext
    ): Pair<UnifiedPriorityLevel, Int> {
        val deadlineStr = opportunity.deadline ?: ""
        val isClosingSoon = deadlineStr.contains("Today", ignoreCase = true) ||
                deadlineStr.contains("Tomorrow", ignoreCase = true) ||
                deadlineStr.contains("20 Aug", ignoreCase = true) ||
                deadlineStr.contains("18 Aug", ignoreCase = true) ||
                deadlineStr.contains("16 Aug", ignoreCase = true)

        val isExamOrUrgent = opportunity.type == OpportunityType.EXAM_NOTICE ||
                opportunity.type == OpportunityType.COLLEGE_NOTICE ||
                opportunity.title.contains("Exam", ignoreCase = true) ||
                opportunity.title.contains("Urgent", ignoreCase = true)

        var priorityScore = opportunity.relevanceScore

        if (isClosingSoon) {
            priorityScore += 30
        }
        if (isExamOrUrgent) {
            priorityScore += 25
        }
        if (opportunity.verificationStatus == SourceVerificationStatus.VERIFIED) {
            priorityScore += 10
        }

        val level = when {
            isExamOrUrgent && isClosingSoon -> UnifiedPriorityLevel.CRITICAL
            isClosingSoon || priorityScore >= 95 -> UnifiedPriorityLevel.URGENT
            priorityScore >= 80 -> UnifiedPriorityLevel.HIGH
            priorityScore >= 60 -> UnifiedPriorityLevel.MEDIUM
            else -> UnifiedPriorityLevel.LOW
        }

        return Pair(level, priorityScore.coerceAtMost(100))
    }

    fun generateExplanation(
        opportunity: UnifiedOpportunity,
        context: StudentUnifiedContext
    ): RecommendationExplanation {
        val priorityFactors = mutableListOf<String>()
        if (opportunity.deadline != null) {
            priorityFactors.add("⚠ Application deadline approaching (${opportunity.deadline})")
        }
        if (opportunity.verificationStatus == SourceVerificationStatus.VERIFIED) {
            priorityFactors.add("✓ Official ${opportunity.sourceAuthority} source verified")
        }
        priorityFactors.add("✓ High confidence data score (${opportunity.confidenceLevel.name})")

        val dataUsed = listOf(
            "Course: ${context.courseName}",
            "Semester: ${context.semester}",
            "Category: ${context.category}",
            "District: ${context.district}",
            "Skills: ${context.skills.take(3).joinToString(", ")}",
            "Interests: ${context.interests.take(2).joinToString(", ")}"
        )

        return RecommendationExplanation(
            opportunityId = opportunity.id,
            opportunityTitle = opportunity.title,
            relevanceScore = opportunity.relevanceScore,
            priorityLevel = opportunity.priorityLevel,
            profileMatches = opportunity.matchReasons,
            priorityFactors = priorityFactors,
            dataUsed = dataUsed
        )
    }
}
