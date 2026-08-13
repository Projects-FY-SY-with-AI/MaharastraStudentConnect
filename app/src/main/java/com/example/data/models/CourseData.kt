package com.example.data.models

data class CourseEligibilityRule(
    val ruleText: String,
    val minQualification: String, // e.g. "12th Science", "10th SSC", "Diploma in Engg"
    val requiredSubjects: List<String> = emptyList(), // e.g. ["Mathematics", "Physics"]
    val minAggregatePercentage: Double = 50.0,
    val entranceExamRequired: String? = null, // e.g. "MHT-CET", "JEE Main"
    val sourceRegulationUrl: String,
    val lastVerifiedDate: String = "13 Aug 2026"
)

data class CourseData(
    val id: String,
    val courseName: String, // e.g. "B.Sc. Computer Science"
    val degreeLevel: String, // "Undergraduate", "Postgraduate", "Diploma", "Certificate"
    val durationYears: String, // "3 Years", "4 Years (NEP 2020 Honors)"
    val affiliatedUniversity: String, // e.g. "Savitribai Phule Pune University (SPPU)"
    val collegeCountInState: Int = 142,
    val totalIntakeCapacity: Int = 8500,
    val averageFeePerYear: String = "₹25,000 - ₹65,000 / Year",
    val eligibilityRule: CourseEligibilityRule,
    val keySubjects: List<String>,
    val careerProspects: List<String>,
    val topRecruitingSectors: List<String>,
    val description: String,
    val officialSyllabusUrl: String
)
