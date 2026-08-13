package com.example.data.models

data class Qualification(
    val id: String,
    val level: String, // Class 10, Class 12, B.Sc. Computer Science, etc.
    val institution: String,
    val boardOrUniversity: String,
    val course: String,
    val specialization: String = "",
    val startYear: String,
    val endYear: String,
    val status: String, // Completed, Pursuing
    val percentageOrCgpa: String,
    val backlogs: Int = 0
)

data class StudentProfile(
    val studentId: String = "MSC-2026-8892",
    val name: String = "Rohan Patil",
    val photoUrl: String = "",
    val dateOfBirth: String = "14/08/2004",
    val age: Int = 21,
    val gender: String = "Male",
    val mobile: String = "+91 98765 43210",
    val email: String = "rohan.patil@fergusson.edu.in",
    val preferredLanguage: String = "English", // English, Marathi, Hindi
    val state: String = "Maharashtra",
    val district: String = "Pune",
    val taluka: String = "Haveli",
    val localArea: String = "Shivajinagar, Pune",
    val category: String = "EWS", // General, OBC, EWS, SC, ST, SEBC
    val familyIncomeRange: String = "₹1.5 Lakh - ₹2.5 Lakh",
    val disabilityStatus: String = "No",
    val minorityStatus: String = "No",
    val currentCollege: String = "Fergusson College, Pune",
    val currentCourse: String = "B.Sc. Computer Science",
    val profileStrengthScore: Int = 82,
    val qualifications: List<Qualification> = listOf(
        Qualification(
            id = "q1",
            level = "Class 10 (SSC)",
            institution = "Modern High School, Pune",
            boardOrUniversity = "Maharashtra State Board",
            course = "General Education",
            specialization = "Science & Mathematics",
            startYear = "2018",
            endYear = "2019",
            status = "Completed",
            percentageOrCgpa = "89.4%"
        ),
        Qualification(
            id = "q2",
            level = "Class 12 (HSC)",
            institution = "Fergusson Junior College, Pune",
            boardOrUniversity = "Maharashtra State Board",
            course = "Science Stream",
            specialization = "Physics, Chemistry, Math, CS",
            startYear = "2019",
            endYear = "2021",
            status = "Completed",
            percentageOrCgpa = "82.6%"
        ),
        Qualification(
            id = "q3",
            level = "Undergraduate",
            institution = "Fergusson College, Pune",
            boardOrUniversity = "Savitribai Phule Pune University",
            course = "B.Sc. Computer Science",
            specialization = "Cybersecurity & Software Engineering",
            startYear = "2024",
            endYear = "2027",
            status = "Pursuing",
            percentageOrCgpa = "8.8 CGPA",
            backlogs = 0
        )
    ),
    val skills: List<String> = listOf("C Programming", "Python", "Linux Administration", "Cybersecurity Basics", "Networking Fundamentals", "SQL"),
    val interests: List<String> = listOf("Cybersecurity", "Cloud Computing", "Earn & Learn Work", "Competitive Programming"),
    val careerGoals: List<String> = listOf("Cybersecurity Analyst", "Cloud Security Engineer", "System Administrator"),
    val savedItemIds: Set<String> = setOf("sch_1", "sch_3", "opp_1", "col_1", "crs_2")
)
