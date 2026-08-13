package com.example.data.models

data class College(
    val id: String,
    val name: String,
    val shortName: String,
    val district: String,
    val taluka: String,
    val location: String,
    val collegeType: String, // Government, Autonomous, Private, Deemed
    val affiliation: String, // e.g. Savitribai Phule Pune University
    val courseIds: List<String>,
    val studentCapacity: Int,
    val feeRange: String,
    val rating: Double,
    val facilities: List<String>,
    val isScholarshipCompatible: Boolean = true,
    val heroImageUrl: String = "",
    val description: String = ""
)

data class Course(
    val id: String,
    val name: String,
    val category: String, // Computer Science, Engineering, Commerce, Arts, Science, Medical, Law, Management, Agriculture, ITI, Diploma, Skill Development
    val durationYears: String,
    val degreeType: String, // B.Sc, B.Tech, Diploma, Certificate, M.Sc, etc.
    val requiredQualification: String,
    val avgFeePerYear: String,
    val skillsLearned: List<String>,
    val careerPaths: List<String>,
    val description: String = ""
)
