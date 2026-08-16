package com.example.services.ai.engines

import com.example.data.models.NaturalLanguageFilter

class NaturalLanguageSearchInterpreter {

    fun interpret(query: String): NaturalLanguageFilter {
        val q = query.lowercase().trim()
        val skills = mutableListOf<String>()
        var entityType: String? = null
        var district: String? = null
        var workMode: String? = null
        var minStipend: Double? = null

        // Detect Entity
        when {
            q.contains("scholarship") || q.contains("mahadbt") || q.contains("fellowship") || q.contains("grant") || q.contains("freeship") -> entityType = "SCHOLARSHIP"
            q.contains("internship") || q.contains("intern") || q.contains("trainee") -> entityType = "INTERNSHIP"
            q.contains("job") || q.contains("engineer") || q.contains("developer") || q.contains("hiring") -> entityType = "JOB"
            q.contains("college") || q.contains("university") || q.contains("institute") || q.contains("campus") -> entityType = "COLLEGE"
            q.contains("notice") || q.contains("circular") || q.contains("timetable") -> entityType = "NOTICE"
            q.contains("course") || q.contains("syllabus") || q.contains("curriculum") -> entityType = "COURSE"
        }

        // Detect Districts
        val maharashtraDistricts = listOf(
            "pune", "mumbai", "nagpur", "nashik", "aurangabad", "chhatrapati sambhajinagar",
            "thane", "solapur", "kolhapur", "amravati", "nanded", "jalgaon", "akola",
            "latur", "dhule", "ahmednagar", "satara", "ratnagiri", "sangli"
        )
        for (dist in maharashtraDistricts) {
            if (q.contains(dist)) {
                district = dist.replaceFirstChar { it.uppercase() }
                break
            }
        }

        // Detect Skills
        val skillKeywords = listOf(
            "python", "java", "kotlin", "cybersecurity", "cyber", "ai", "machine learning",
            "react", "android", "compose", "sql", "cloud", "aws", "docker", "gst", "tally", "design", "figma"
        )
        for (sk in skillKeywords) {
            if (q.contains(sk)) {
                skills.add(sk.replaceFirstChar { it.uppercase() })
            }
        }

        // Work Mode
        when {
            q.contains("remote") || q.contains("work from home") || q.contains("wfh") -> workMode = "REMOTE"
            q.contains("hybrid") -> workMode = "HYBRID"
            q.contains("on-site") || q.contains("in-office") -> workMode = "ON_SITE"
        }

        // Stipend hints
        if (q.contains("10k") || q.contains("10000")) minStipend = 10000.0
        if (q.contains("15k") || q.contains("15000")) minStipend = 15000.0
        if (q.contains("20k") || q.contains("20000")) minStipend = 20000.0
        if (q.contains("25k") || q.contains("25000")) minStipend = 25000.0

        return NaturalLanguageFilter(
            rawQuery = query,
            entityType = entityType,
            district = district,
            skills = skills,
            workMode = workMode,
            minStipend = minStipend
        )
    }
}
