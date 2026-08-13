package com.example.data.models

object OpportunityMappers {

    fun fromScholarship(scholarship: Scholarship, context: StudentUnifiedContext): UnifiedOpportunity {
        val (relevance, reasonsPair) = OpportunityRelevanceEngine.calculateRelevance(
            UnifiedOpportunity(
                id = scholarship.id,
                type = OpportunityType.SCHOLARSHIP,
                title = scholarship.name,
                description = scholarship.description,
                source = scholarship.provider,
                sourceAuthority = "MahaDBT / Portal Authority",
                deadline = scholarship.deadline,
                estimatedBenefit = scholarship.estimatedBenefit,
                rawCategory = scholarship.categoryTag,
                eligibility = listOf("Category: ${scholarship.categoryTag}", "Required Income Cap: ${scholarship.maxIncome}") + scholarship.requiredDocuments
            ),
            context
        )

        val unrefined = UnifiedOpportunity(
            id = scholarship.id,
            type = OpportunityType.SCHOLARSHIP,
            title = scholarship.name,
            description = scholarship.description,
            source = scholarship.provider,
            sourceAuthority = "Government & Institutional Authority",
            verificationStatus = SourceVerificationStatus.VERIFIED,
            confidenceLevel = DataConfidence.HIGH,
            deadline = scholarship.deadline,
            estimatedBenefit = scholarship.estimatedBenefit,
            eligibility = listOf("Category: ${scholarship.categoryTag}", "Required Income Cap: ${scholarship.maxIncome}") + scholarship.requiredDocuments,
            applicationUrl = "https://mahadbt.maharashtra.gov.in",
            relevanceScore = relevance.coerceAtLeast(scholarship.matchPercentage),
            matchReasons = if (scholarship.whyYouMatch.isNotEmpty()) scholarship.whyYouMatch else reasonsPair.first,
            missingRequirements = if (scholarship.missingInfo.isNotEmpty()) scholarship.missingInfo else reasonsPair.second,
            rawCategory = scholarship.categoryTag,
            lifecycleState = if (context.preferenceSignals.savedItemIds.contains(scholarship.id)) OpportunityLifecycleState.SAVED else OpportunityLifecycleState.DISCOVERED
        )

        val (priorityLevel, priorityScore) = UnifiedPriorityEngine.calculatePriority(unrefined, context)
        return unrefined.copy(priorityLevel = priorityLevel, priorityScore = priorityScore)
    }

    fun fromStudentNotice(notice: StudentNotice, context: StudentUnifiedContext): UnifiedOpportunity {
        val type = when (notice.category) {
            NoticeCategory.EXAM, NoticeCategory.TIMETABLE, NoticeCategory.RESULT -> OpportunityType.EXAM_NOTICE
            NoticeCategory.PLACEMENT, NoticeCategory.INTERNSHIP -> OpportunityType.PLACEMENT
            NoticeCategory.SCHOLARSHIP -> OpportunityType.SCHOLARSHIP
            else -> OpportunityType.COLLEGE_NOTICE
        }

        val unrefined = UnifiedOpportunity(
            id = notice.id,
            type = type,
            title = notice.title,
            description = notice.description ?: "Official notice published on ${notice.sourceInfo.sourceName}.",
            source = notice.sourceInfo.sourceName,
            sourceAuthority = notice.sourceInfo.sourceType.name,
            verificationStatus = notice.sourceInfo.verificationStatus,
            confidenceLevel = notice.sourceInfo.confidence,
            publishedAt = notice.publishedAt,
            deadline = notice.deadline,
            actionRequired = notice.updateNotes ?: "Review official schedule and take necessary action.",
            applicationUrl = notice.sourceUrl,
            college = context.collegeName,
            university = context.universityName,
            relevanceScore = if (notice.priority == NoticePriority.URGENT || notice.priority == NoticePriority.HIGH) 92 else 80,
            matchReasons = listOf("✓ Direct update from ${notice.sourceInfo.sourceName}", "✓ Applies to ${context.courseName} students"),
            lifecycleState = if (context.preferenceSignals.savedItemIds.contains(notice.id)) OpportunityLifecycleState.SAVED else OpportunityLifecycleState.DISCOVERED
        )

        val (priorityLevel, priorityScore) = UnifiedPriorityEngine.calculatePriority(unrefined, context)
        return unrefined.copy(priorityLevel = priorityLevel, priorityScore = priorityScore)
    }

    fun fromEarnOpportunity(opportunity: Opportunity, context: StudentUnifiedContext): UnifiedOpportunity {
        val type = when {
            opportunity.category.contains("Internship", ignoreCase = true) -> OpportunityType.INTERNSHIP
            opportunity.category.contains("Campus Work", ignoreCase = true) || opportunity.category.contains("Earn", ignoreCase = true) -> OpportunityType.EARN_AND_LEARN
            else -> OpportunityType.PART_TIME_JOB
        }

        val unrefined = UnifiedOpportunity(
            id = opportunity.id,
            type = type,
            title = opportunity.title,
            description = opportunity.description,
            source = opportunity.organization,
            sourceAuthority = "Verified District Opportunity Desk",
            location = "${opportunity.location}, ${opportunity.district}",
            district = opportunity.district,
            taluka = opportunity.taluka,
            requiredSkills = opportunity.requiredSkills,
            estimatedBenefit = opportunity.earnings,
            contactEmail = opportunity.contactEmail,
            applicationUrl = "https://mahasconnect.gov.in/opportunities/${opportunity.id}",
            relevanceScore = opportunity.matchPercentage,
            matchReasons = listOf("✓ Matches skills (${opportunity.requiredSkills.take(2).joinToString(", ")})", "✓ Located in ${opportunity.district} (${opportunity.distanceKm} km away)"),
            lifecycleState = if (context.preferenceSignals.savedItemIds.contains(opportunity.id)) OpportunityLifecycleState.SAVED else OpportunityLifecycleState.DISCOVERED
        )

        val (priorityLevel, priorityScore) = UnifiedPriorityEngine.calculatePriority(unrefined, context)
        return unrefined.copy(priorityLevel = priorityLevel, priorityScore = priorityScore)
    }
}
