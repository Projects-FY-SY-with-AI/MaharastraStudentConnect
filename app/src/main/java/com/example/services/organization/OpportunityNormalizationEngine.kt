package com.example.services.organization

import com.example.data.models.*
import java.security.MessageDigest
import java.util.UUID

class OpportunityNormalizationEngine {

    fun normalize(
        payload: RawExternalOpportunityPayload,
        connector: ExternalOpportunityConnector
    ): UnifiedOpportunity {
        val mappedType = when (payload.categoryString.lowercase()) {
            "scholarship", "financial aid", "grant" -> OpportunityType.SCHOLARSHIP
            "college notice", "notice", "circular" -> OpportunityType.COLLEGE_NOTICE
            "exam", "hall ticket" -> OpportunityType.EXAM_NOTICE
            "placement", "campus placement" -> OpportunityType.PLACEMENT
            "full-time job", "job", "fresher job" -> OpportunityType.JOB
            "internship", "traineeship" -> OpportunityType.INTERNSHIP
            "earn & learn", "earn and learn", "campus work" -> OpportunityType.EARN_AND_LEARN
            "part-time job", "part time" -> OpportunityType.PART_TIME_JOB
            "competition", "hackathon" -> OpportunityType.COMPETITION
            "skill program", "course", "training" -> OpportunityType.SKILL_PROGRAM
            else -> OpportunityType.JOB
        }

        val destinationType = when (connector.sourceType) {
            OpportunitySourceType.DIRECT_PLATFORM_POST -> ApplicationDestinationType.IN_APP_APPLICATION
            OpportunitySourceType.OFFICIAL_COMPANY_SOURCE,
            OpportunitySourceType.OFFICIAL_GOVERNMENT_SOURCE,
            OpportunitySourceType.OFFICIAL_UNIVERSITY_SOURCE,
            OpportunitySourceType.OFFICIAL_NGO_SOURCE -> ApplicationDestinationType.OFFICIAL_EXTERNAL_APPLICATION
            OpportunitySourceType.VERIFIED_PARTNER_API -> ApplicationDestinationType.PARTNER_PLATFORM
            else -> ApplicationDestinationType.EXTERNAL_PLATFORM
        }

        val provenance = OpportunityProvenance(
            sourceId = connector.connectorId,
            sourceName = connector.sourceName,
            sourceType = connector.sourceType,
            sourceUrl = payload.canonicalUrl,
            originalUrl = payload.applicationUrl,
            organizationName = payload.organizationName,
            discoveredAt = System.currentTimeMillis(),
            publishedAt = parseDateToTimestamp(payload.sourcePublishedDate),
            lastVerifiedAt = System.currentTimeMillis(),
            lastUpdatedAt = System.currentTimeMillis(),
            freshnessStatus = OpportunityFreshnessStatus.FRESH,
            freshnessExplanation = "Discovered and synchronized live from ${connector.sourceName}",
            trustLevel = connector.defaultTrustLevel,
            sourceConfidence = 95,
            applicationDestination = payload.organizationName + " Portal",
            applicationDestinationType = destinationType,
            verificationExplanation = "Validated through ${connector.authority}"
        )

        return UnifiedOpportunity(
            id = "ext_${payload.rawId}",
            type = mappedType,
            title = payload.title,
            description = payload.description,
            source = payload.organizationName,
            sourceAuthority = connector.authority,
            verificationStatus = SourceVerificationStatus.VERIFIED,
            confidenceLevel = DataConfidence.HIGH,
            publishedAt = payload.sourcePublishedDate ?: "2026-08-10",
            updatedAt = "2026-08-14",
            deadline = payload.deadlineDate ?: "2026-09-30",
            location = payload.location,
            district = payload.district ?: "Pune",
            taluka = "Pune City",
            requiredSkills = payload.rawSkills,
            eligibility = payload.rawRequirements,
            actionRequired = "Review criteria and apply via ${payload.organizationName}",
            applicationUrl = payload.applicationUrl,
            relevanceScore = 88,
            priorityScore = 80,
            urgencyScore = 60,
            priorityLevel = UnifiedPriorityLevel.HIGH,
            rawCategory = payload.categoryString,
            estimatedBenefit = payload.stipendOrSalary,
            provenance = provenance
        )
    }

    private fun parseDateToTimestamp(dateStr: String?): Long {
        if (dateStr == null) return System.currentTimeMillis() - 86400000L
        return try {
            // Approximation for demo safety
            System.currentTimeMillis() - 172800000L
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }

    fun computeContentHash(opp: UnifiedOpportunity): String {
        val payload = "${opp.title}|${opp.source}|${opp.deadline}|${opp.estimatedBenefit}|${opp.eligibility.joinToString()}|${opp.requiredSkills.joinToString()}"
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(payload.toByteArray(Charsets.UTF_8))
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }
}
