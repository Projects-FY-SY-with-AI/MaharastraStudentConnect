package com.example.services.search

import com.example.data.models.*

/**
 * Phase 13 Search Intent Classifier
 * Accurately detects student intent and extracts parameters (domain, location, skills, course).
 */
object SearchIntentClassifier {

    private val DISTRICT_NAMES = listOf("pune", "mumbai", "nagpur", "nashik", "sambhajinagar", "aurangabad", "kolhapur", "solapur", "amravati", "thane")
    private val COURSE_KEYWORDS = listOf("b.sc", "bsc", "b.tech", "btech", "bca", "b.com", "bcom", "m.sc", "msc", "m.tech", "diploma", "polytechnic")
    private val SKILL_KEYWORDS = listOf("python", "cybersecurity", "cyber", "linux", "sql", "android", "kotlin", "siem", "tally", "figma", "machine learning", "cloud", "aws")

    fun classify(query: String): ParsedSearchIntent {
        val q = query.trim().lowercase()

        // 1. Intent Detection
        val intent = when {
            q.contains("scholarship") || q.contains("grant") || q.contains("ebc") || q.contains("mahadbt") || q.contains("fee waiver") || q.contains("stipend scheme") -> SearchIntentType.SCHOLARSHIP_SEARCH
            q.contains("internship") || q.contains("intern") || q.contains("trainee") || q.contains("summer training") -> SearchIntentType.INTERNSHIP_SEARCH
            q.contains("earn and learn") || q.contains("earn & learn") || q.contains("campus job") || q.contains("library assistant") || q.contains("lab assistant") -> SearchIntentType.EARN_AND_LEARN_SEARCH
            q.contains("job") || q.contains("developer") || q.contains("engineer") || q.contains("analyst") || q.contains("hiring") -> SearchIntentType.JOB_SEARCH
            q.contains("college") || q.contains("university") || q.contains("institute") || q.contains("campus") || q.contains("sppu") || q.contains("coep") -> SearchIntentType.COLLEGE_SEARCH
            q.contains("course") || q.contains("degree") || q.contains("syllabus") || q.contains("curriculum") || q.contains("b.sc") || q.contains("b.tech") -> SearchIntentType.COURSE_SEARCH
            q.contains("notice") || q.contains("exam") || q.contains("timetable") || q.contains("result") || q.contains("circular") || q.contains("hall ticket") -> SearchIntentType.NOTICES_AND_EXAMS_SEARCH
            q.contains("skill") || q.contains("learn") || q.contains("certification") || q.contains("training") -> SearchIntentType.SKILL_SEARCH
            else -> SearchIntentType.GENERAL_DISCOVERY
        }

        // 2. Extract Location
        val matchedDistrict = DISTRICT_NAMES.find { q.contains(it) }?.replaceFirstChar { it.uppercase() }

        // 3. Extract Course
        val matchedCourse = COURSE_KEYWORDS.find { q.contains(it) }?.uppercase()

        // 4. Extract Skills
        val matchedSkills = SKILL_KEYWORDS.filter { q.contains(it) }.map { it.replaceFirstChar { char -> char.uppercase() } }

        // 5. Flags
        val isRemote = q.contains("remote") || q.contains("work from home") || q.contains("wfh")
        val isGovt = q.contains("govt") || q.contains("government") || q.contains("mahadbt") || q.contains("dte") || q.contains("state")
        val isZeroFee = q.contains("free") || q.contains("100% waiver") || q.contains("full scholarship")

        val targetCategory = when (intent) {
            SearchIntentType.SCHOLARSHIP_SEARCH -> SearchResultType.GOVERNMENT_SCHOLARSHIP
            SearchIntentType.INTERNSHIP_SEARCH -> SearchResultType.INTERNSHIP
            SearchIntentType.JOB_SEARCH -> SearchResultType.JOB
            SearchIntentType.COLLEGE_SEARCH -> SearchResultType.COLLEGE
            SearchIntentType.COURSE_SEARCH -> SearchResultType.COURSE
            SearchIntentType.NOTICES_AND_EXAMS_SEARCH -> SearchResultType.NOTICES
            SearchIntentType.SKILL_SEARCH -> SearchResultType.SKILL
            else -> null
        }

        return ParsedSearchIntent(
            rawQuery = query,
            primaryIntent = intent,
            targetCategory = targetCategory,
            extractedLocation = matchedDistrict,
            extractedCourse = matchedCourse,
            extractedSkills = matchedSkills,
            isRemoteOnly = isRemote,
            isGovernmentOnly = isGovt,
            isZeroFeeOnly = isZeroFee
        )
    }
}
