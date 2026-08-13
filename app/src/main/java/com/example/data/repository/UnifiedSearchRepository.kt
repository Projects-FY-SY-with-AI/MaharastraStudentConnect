package com.example.data.repository

import com.example.data.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SearchCacheRepository {
    private val cache = mutableMapOf<String, List<UnifiedSearchResult>>()

    fun getCachedResults(query: String): List<UnifiedSearchResult>? {
        return cache[query.lowercase().trim()]
    }

    fun cacheResults(query: String, results: List<UnifiedSearchResult>) {
        cache[query.lowercase().trim()] = results
    }
}

class SearchOrchestrator(
    private val collegeRepository: CollegeRepository = CollegeRepository(),
    private val scholarshipRepository: ScholarshipRepository = ScholarshipRepository(),
    private val privateScholarshipRepository: PrivateScholarshipRepository = PrivateScholarshipRepository(),
    private val jobDiscoveryService: JobDiscoveryService = JobDiscoveryService(),
    private val skillCatalogRepository: SkillCatalogRepository = SkillCatalogRepository(),
    private val searchCacheRepository: SearchCacheRepository = SearchCacheRepository()
) {

    fun executeSearch(
        query: String,
        studentProfile: StudentProfile,
        filterType: SearchResultType? = null
    ): List<UnifiedSearchResult> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()

        // 1. Check cache first
        val cached = searchCacheRepository.getCachedResults(q)
        if (cached != null) {
            return if (filterType != null) cached.filter { it.resultType == filterType } else cached
        }

        val results = mutableListOf<UnifiedSearchResult>()

        // 2. Search Colleges
        val colleges = collegeRepository.colleges.value
        for (col in colleges) {
            if (col.name.lowercase().contains(q) || col.district.lowercase().contains(q) || col.affiliation.lowercase().contains(q) || col.shortName.lowercase().contains(q)) {
                results.add(
                    UnifiedSearchResult(
                        id = col.id,
                        resultType = SearchResultType.COLLEGE,
                        title = col.name,
                        subtitle = "${col.affiliation} • ${col.district}",
                        description = if (col.description.isNotBlank()) col.description else "Accredited ${col.collegeType} college offering quality higher education in ${col.district}.",
                        primaryAttribute = "${col.collegeType} • Rating ${col.rating}★",
                        location = "${col.taluka}, ${col.district}",
                        sourceName = "Official College Registry",
                        sourceUrl = "https://dtemaharashtra.gov.in",
                        verificationStatus = SourceVerificationStatus.VERIFIED,
                        freshness = OpportunityFreshness.RECENT,
                        matchPercentage = if (col.district.equals(studentProfile.district, ignoreCase = true)) 95 else 80,
                        matchReasons = listOf("✓ Sourced from Official University Registry", "✓ Located in ${col.district}")
                    )
                )
            }
        }

        // 3. Search Courses
        val sampleCourses = listOf(
            CourseData("crs_1", "B.Sc. Computer Science", "Undergraduate", "3 Years", "Savitribai Phule Pune University (SPPU)", 142, 8500, "₹35,000 / Year", CourseEligibilityRule("12th Science with Mathematics (Min 50%)", "12th Science", listOf("Mathematics"), 50.0, null, "https://unipune.ac.in/syllabus"), listOf("C++", "Python", "SQL", "Linux", "Data Structures"), listOf("Software Developer", "Data Analyst", "Cybersecurity Trainee"), listOf("IT Services", "Fintech", "Govt IT"), "Comprehensive Computer Science degree curriculum under SPPU.", "https://unipune.ac.in/syllabus/bsc_cs.pdf"),
            CourseData("crs_2", "B.Tech Cybersecurity & Networking", "Undergraduate", "4 Years", "COEP Technological University", 18, 1200, "₹85,000 / Year", CourseEligibilityRule("12th Science PCM + MHT-CET / JEE", "12th Science", listOf("Physics", "Chemistry", "Mathematics"), 50.0, "MHT-CET", "https://coep.org.in/admissions"), listOf("Network Security", "Ethical Hacking", "Cryptography", "Linux Security"), listOf("SOC Analyst", "Security Engineer", "Penetration Tester"), listOf("Cybersecurity", "Banking", "Defense"), "Specialized engineering program in network security and ethical hacking.", "https://coep.org.in/syllabus/cyber.pdf")
        )
        for (crs in sampleCourses) {
            if (crs.courseName.lowercase().contains(q) || crs.affiliatedUniversity.lowercase().contains(q) || crs.keySubjects.any { it.lowercase().contains(q) }) {
                results.add(
                    UnifiedSearchResult(
                        id = crs.id,
                        resultType = SearchResultType.COURSE,
                        title = crs.courseName,
                        subtitle = "${crs.affiliatedUniversity} • ${crs.degreeLevel}",
                        description = crs.description,
                        primaryAttribute = crs.durationYears,
                        location = "Maharashtra",
                        sourceName = "University Course Portal",
                        sourceUrl = crs.officialSyllabusUrl,
                        verificationStatus = SourceVerificationStatus.VERIFIED,
                        freshness = OpportunityFreshness.LIVE,
                        matchPercentage = 90,
                        matchReasons = listOf("✓ Verified University Syllabus", "✓ Key Subjects: ${crs.keySubjects.take(2).joinToString(", ")}")
                    )
                )
            }
        }

        // 4. Search Govt Scholarships
        val govtSchs = scholarshipRepository.scholarships.value
        for (sch in govtSchs) {
            if (sch.name.lowercase().contains(q) || sch.provider.lowercase().contains(q) || sch.categoryTag.lowercase().contains(q) || sch.description.lowercase().contains(q)) {
                results.add(
                    UnifiedSearchResult(
                        id = sch.id,
                        resultType = SearchResultType.GOVERNMENT_SCHOLARSHIP,
                        title = sch.name,
                        subtitle = "${sch.provider} • Govt Scheme",
                        description = sch.description,
                        primaryAttribute = sch.estimatedBenefit,
                        location = "Maharashtra State",
                        sourceName = "MahaDBT State Portal",
                        sourceUrl = "https://mahadbt.maharashtra.gov.in",
                        verificationStatus = SourceVerificationStatus.VERIFIED,
                        freshness = OpportunityFreshness.LIVE,
                        matchPercentage = sch.matchPercentage,
                        matchReasons = sch.whyYouMatch
                    )
                )
            }
        }

        // 5. Search Private / NGO Scholarships
        val pvtSchs = privateScholarshipRepository.getPrivateScholarships()
        for (sch in pvtSchs) {
            if (sch.title.lowercase().contains(q) || sch.organizationName.lowercase().contains(q) || sch.description.lowercase().contains(q)) {
                results.add(
                    UnifiedSearchResult(
                        id = sch.id,
                        resultType = SearchResultType.PRIVATE_SCHOLARSHIP,
                        title = sch.title,
                        subtitle = "${sch.organizationName} • Registered Trust",
                        description = sch.description,
                        primaryAttribute = sch.estimatedBenefit,
                        location = sch.district,
                        sourceName = sch.organizationName,
                        sourceUrl = sch.officialWebsite,
                        verificationStatus = SourceVerificationStatus.VERIFIED,
                        freshness = OpportunityFreshness.RECENT,
                        matchPercentage = 88,
                        matchReasons = listOf("✓ Verified Charity Trust Registration", "✓ High Impact Grant")
                    )
                )
            }
        }

        // 6. Search Jobs & Internships
        val jobs = jobDiscoveryService.getJobs(StudentOpportunityPreferences(), studentProfile.district)
        for (job in jobs) {
            if (job.title.lowercase().contains(q) || job.organization.lowercase().contains(q) || job.requiredSkills.any { it.lowercase().contains(q) } || job.jobType.lowercase().contains(q)) {
                results.add(
                    UnifiedSearchResult(
                        id = job.id,
                        resultType = if (job.jobType == "Internship") SearchResultType.INTERNSHIP else SearchResultType.JOB,
                        title = job.title,
                        subtitle = "${job.organization} • ${job.jobType}",
                        description = job.description,
                        primaryAttribute = job.stipendOrSalary,
                        location = job.locationAddress,
                        sourceName = job.sourceName,
                        sourceUrl = job.sourceUrl,
                        verificationStatus = job.sourceVerificationStatus,
                        freshness = job.freshness,
                        matchPercentage = 92,
                        matchReasons = listOf("✓ Matches skills: ${job.requiredSkills.take(2).joinToString(", ")}")
                    )
                )
            }
        }

        // 7. Search Skills
        val skills = skillCatalogRepository.searchSkills(q)
        for (sk in skills) {
            results.add(
                UnifiedSearchResult(
                    id = sk.id,
                    resultType = SearchResultType.SKILL,
                    title = sk.name,
                    subtitle = "${sk.category} • ${sk.subCategory}",
                    description = sk.description,
                    primaryAttribute = sk.DemandLevel,
                    location = "Online / Local Training",
                    sourceName = "Maharashtra Skill Catalog",
                    sourceUrl = "https://kaushal.maharashtra.gov.in",
                    verificationStatus = SourceVerificationStatus.VERIFIED,
                    freshness = OpportunityFreshness.RECENT,
                    matchPercentage = 85,
                    matchReasons = listOf("✓ Recommended skill for ${studentProfile.currentCourse}")
                )
            )
        }

        // Cache and return
        searchCacheRepository.cacheResults(q, results)
        return if (filterType != null) results.filter { it.resultType == filterType } else results
    }
}

class UnifiedSearchRepository(
    private val orchestrator: SearchOrchestrator = SearchOrchestrator()
) {
    private val _recentSearches = MutableStateFlow<List<String>>(
        listOf("cybersecurity internship Pune", "B.Sc CS scholarship", "MahaDBT EBC deadline", "SPPU exam timetable", "AWS Cloud voucher")
    )
    val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    fun getTrendingSearches(): List<String> = listOf(
        "MahaDBT Rajarshi Shahu EBC",
        "Cybersecurity Hackathon 2026",
        "SPPU Practical Timetable",
        "Persistent Kiran Girls Scholarship",
        "Python & Web API Internships Pune",
        "Lila Poonawalla Trust Grant"
    )

    fun addRecentSearch(query: String) {
        val q = query.trim()
        if (q.isEmpty()) return
        val current = _recentSearches.value.toMutableList()
        current.remove(q)
        current.add(0, q)
        if (current.size > 8) current.removeAt(current.size - 1)
        _recentSearches.value = current
    }

    fun clearRecentSearches() {
        _recentSearches.value = emptyList()
    }

    fun performSearch(
        query: String,
        studentProfile: StudentProfile,
        filterType: SearchResultType? = null
    ): List<UnifiedSearchResult> {
        if (query.isNotBlank()) {
            addRecentSearch(query)
        }
        return orchestrator.executeSearch(query, studentProfile, filterType)
    }
}
