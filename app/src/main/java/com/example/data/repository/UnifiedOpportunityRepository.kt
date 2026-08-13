package com.example.data.repository

import com.example.data.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class OpportunitySortOption {
    MOST_RELEVANT,
    MOST_URGENT,
    CLOSING_SOON,
    NEWEST,
    HIGHEST_MATCH
}

class UnifiedOpportunityRepository(
    private val scholarshipRepository: ScholarshipRepository = ScholarshipRepository(),
    private val noticeRepository: StudentNoticeRepository = StudentNoticeRepository(),
    private val opportunityRepository: OpportunityRepository = OpportunityRepository(),
    private val activityRepository: StudentActivityRepository = StudentActivityRepository()
) {

    private val _unifiedOpportunities = MutableStateFlow<List<UnifiedOpportunity>>(emptyList())
    val unifiedOpportunities: StateFlow<List<UnifiedOpportunity>> = _unifiedOpportunities.asStateFlow()

    private val _lastRefreshedAt = MutableStateFlow("13 Aug 2026, 06:30 AM")
    val lastRefreshedAt: StateFlow<String> = _lastRefreshedAt.asStateFlow()

    private val _isOfflineCached = MutableStateFlow(false)
    val isOfflineCached: StateFlow<Boolean> = _isOfflineCached.asStateFlow()

    init {
        refreshUnifiedFeed(StudentUnifiedContext())
    }

    fun refreshUnifiedFeed(context: StudentUnifiedContext) {
        val mappedList = mutableListOf<UnifiedOpportunity>()

        // 1. Convert Scholarships
        scholarshipRepository.scholarships.value.forEach { scholarship ->
            mappedList.add(OpportunityMappers.fromScholarship(scholarship, context))
        }

        // 2. Convert Notices
        noticeRepository.notices.value.forEach { notice ->
            mappedList.add(OpportunityMappers.fromStudentNotice(notice, context))
        }

        // 3. Convert Opportunities
        opportunityRepository.opportunities.value.forEach { opp ->
            mappedList.add(OpportunityMappers.fromEarnOpportunity(opp, context))
        }

        // 4. Additional High-Value Skill & Career Programs
        mappedList.addAll(getExtraSkillAndCareerOpportunities(context))

        // Update states from activityRepository
        val activityStates = activityRepository.lifecycleStates.value
        val updatedList = mappedList.map { item ->
            val currentState = activityStates[item.id] ?: item.lifecycleState
            item.copy(lifecycleState = currentState)
        }.filter { it.lifecycleState != OpportunityLifecycleState.DISMISSED }

        // Sort by Priority then Relevance
        val sortedList = updatedList.sortedWith(
            compareByDescending<UnifiedOpportunity> { it.priorityLevel.ordinal }
                .thenByDescending { it.relevanceScore }
        )

        _unifiedOpportunities.value = sortedList
        _lastRefreshedAt.value = "13 Aug 2026, 06:30 AM"
        _isOfflineCached.value = false
    }

    fun getFilteredOpportunities(
        typeFilter: OpportunityType? = null,
        priorityFilter: UnifiedPriorityLevel? = null,
        searchQuery: String = "",
        onlySaved: Boolean = false,
        onlyUrgent: Boolean = false,
        sortOption: OpportunitySortOption = OpportunitySortOption.MOST_RELEVANT
    ): List<UnifiedOpportunity> {
        val queryLower = searchQuery.trim().lowercase()

        val filtered = _unifiedOpportunities.value.filter { opp ->
            val matchesType = typeFilter == null || opp.type == typeFilter
            val matchesPriority = priorityFilter == null || opp.priorityLevel == priorityFilter
            val matchesSearch = queryLower.isEmpty() ||
                    opp.title.lowercase().contains(queryLower) ||
                    opp.description.lowercase().contains(queryLower) ||
                    opp.source.lowercase().contains(queryLower) ||
                    opp.requiredSkills.any { it.lowercase().contains(queryLower) }
            val matchesSaved = !onlySaved || opp.lifecycleState == OpportunityLifecycleState.SAVED
            val matchesUrgent = !onlyUrgent || (opp.priorityLevel == UnifiedPriorityLevel.CRITICAL || opp.priorityLevel == UnifiedPriorityLevel.URGENT)

            matchesType && matchesPriority && matchesSearch && matchesSaved && matchesUrgent
        }

        return when (sortOption) {
            OpportunitySortOption.MOST_RELEVANT -> filtered.sortedByDescending { it.relevanceScore }
            OpportunitySortOption.MOST_URGENT -> filtered.sortedWith(compareByDescending<UnifiedOpportunity> { it.priorityLevel.ordinal }.thenByDescending { it.urgencyScore })
            OpportunitySortOption.CLOSING_SOON -> filtered.sortedBy { it.deadline ?: "ZZZZ" }
            OpportunitySortOption.NEWEST -> filtered.sortedByDescending { it.publishedAt ?: "" }
            OpportunitySortOption.HIGHEST_MATCH -> filtered.sortedByDescending { it.relevanceScore }
        }
    }

    private fun getExtraSkillAndCareerOpportunities(context: StudentUnifiedContext): List<UnifiedOpportunity> {
        return listOf(
            UnifiedOpportunity(
                id = "opp_cert_1",
                type = OpportunityType.CERTIFICATION,
                title = "AWS Certified Cloud Practitioner Student Bootcamp",
                description = "Free subsidized AWS certification training voucher for B.Sc CS / B.Tech engineering students in Maharashtra.",
                source = "AWS Academy & CDAC Maharashtra",
                sourceAuthority = "Official State Skill Development Cell",
                verificationStatus = SourceVerificationStatus.VERIFIED,
                confidenceLevel = DataConfidence.HIGH,
                publishedAt = "12 Aug 2026",
                deadline = "22 Aug 2026",
                location = "Online / Hybrid Pune",
                district = context.district,
                requiredSkills = listOf("Cloud Computing", "Linux Administration", "Networking Fundamentals"),
                estimatedBenefit = "Free Certification Voucher ($100 Value)",
                applicationUrl = "https://skill.maharashtra.gov.in/aws_bootcamp",
                relevanceScore = 88,
                priorityLevel = UnifiedPriorityLevel.HIGH,
                matchReasons = listOf("✓ Matches your Cloud Computing interest", "✓ Free certification voucher for ${context.courseName} students")
            ),
            UnifiedOpportunity(
                id = "opp_comp_1",
                type = OpportunityType.COMPETITION,
                title = "Maharashtra State Cybersecurity Innovation Hackathon 2026",
                description = "Build secure web API & AI intrusion detection prototypes. Prize pool ₹5,00,000 + Direct interview rounds with top Pune tech firms.",
                source = "Maharashtra State Cyber Security Cell",
                sourceAuthority = "Government Cyber Cell Authority",
                verificationStatus = SourceVerificationStatus.VERIFIED,
                confidenceLevel = DataConfidence.HIGH,
                publishedAt = "11 Aug 2026",
                deadline = "25 Aug 2026",
                location = "COEP Tech Campus, Pune",
                district = "Pune",
                requiredSkills = listOf("Python", "Cybersecurity Basics", "Linux Administration", "SQL"),
                estimatedBenefit = "₹5,00,000 Cash Prize + Placement Direct Interview",
                applicationUrl = "https://cyber.maharashtra.gov.in/hackathon2026",
                relevanceScore = 95,
                priorityLevel = UnifiedPriorityLevel.URGENT,
                matchReasons = listOf("✓ Direct match for Cybersecurity & Python skills", "✓ Hosted at ${context.collegeName}")
            ),
            UnifiedOpportunity(
                id = "opp_gov_1",
                type = OpportunityType.GOVERNMENT_SCHEME,
                title = "Chief Minister Youth Skill Fellowship 2026",
                description = "Monthly stipend of ₹10,000 for undergraduate students assisting in government digital governance & IT modernization projects.",
                source = "MahaSkill & CM Youth Welfare Cell",
                sourceAuthority = "Chief Minister's Secretariat",
                verificationStatus = SourceVerificationStatus.VERIFIED,
                confidenceLevel = DataConfidence.HIGH,
                publishedAt = "10 Aug 2026",
                deadline = "30 Aug 2026",
                location = "Pune District Collectorate",
                district = "Pune",
                estimatedBenefit = "₹10,000 / month Stipend",
                applicationUrl = "https://cmfellowship.maharashtra.gov.in",
                relevanceScore = 91,
                priorityLevel = UnifiedPriorityLevel.HIGH,
                matchReasons = listOf("✓ Official government fellowship with monthly stipend", "✓ Open to Semester ${context.semester} students")
            )
        )
    }
}
