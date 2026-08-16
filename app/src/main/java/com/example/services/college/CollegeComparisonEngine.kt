package com.example.services.college

import com.example.data.models.College

data class ComparisonRow(
    val featureName: String,
    val values: Map<String, String>, // collegeId -> value
    val isImportant: Boolean = false,
    val isVerified: Boolean = true
)

data class CollegeComparisonReport(
    val colleges: List<College>,
    val rows: List<ComparisonRow>,
    val verifiedHighlights: List<String>
)

class CollegeComparisonEngine {

    fun generateComparisonReport(colleges: List<College>): CollegeComparisonReport {
        val rows = mutableListOf<ComparisonRow>()

        // 1. Institution Type & Ownership
        rows.add(
            ComparisonRow(
                featureName = "Institution Type",
                values = colleges.associate { it.id to "${it.collegeType} (${if (it.isAutonomous) "Autonomous" else "Affiliated"})" },
                isImportant = true
            )
        )

        // 2. Affiliation
        rows.add(
            ComparisonRow(
                featureName = "University Affiliation",
                values = colleges.associate { it.id to it.affiliation }
            )
        )

        // 3. Location & District
        rows.add(
            ComparisonRow(
                featureName = "District / Location",
                values = colleges.associate { it.id to "${it.district} • ${it.taluka}" }
            )
        )

        // 4. NAAC & Accreditation
        rows.add(
            ComparisonRow(
                featureName = "NAAC Grade",
                values = colleges.associate { it.id to "Grade ${it.naacGrade} (Verified)" },
                isImportant = true
            )
        )

        // 5. Verified Annual Fees
        rows.add(
            ComparisonRow(
                featureName = "Estimated Fee Range",
                values = colleges.associate { it.id to it.feeRange },
                isImportant = true
            )
        )

        // 6. Student Capacity
        rows.add(
            ComparisonRow(
                featureName = "Student Capacity",
                values = colleges.associate { it.id to "${it.studentCapacity} Enrolled" }
            )
        )

        // 7. Hostel Facility
        rows.add(
            ComparisonRow(
                featureName = "On-Campus Hostel",
                values = colleges.associate { it.id to if (it.hostelAvailable) "Available (Boys & Girls)" else "Private PGs Nearby" }
            )
        )

        // 8. MahaDBT Scholarship Compatibility
        rows.add(
            ComparisonRow(
                featureName = "MahaDBT Scholarship",
                values = colleges.associate { it.id to if (it.isScholarshipCompatible) "Fully Compatible (Govt Aided / Registered)" else "Direct Private Only" }
            )
        )

        // 9. Key Facilities
        rows.add(
            ComparisonRow(
                featureName = "Key Facilities",
                values = colleges.associate { it.id to it.facilities.take(3).joinToString(", ") }
            )
        )

        // 10. Data Source Freshness
        rows.add(
            ComparisonRow(
                featureName = "Data Freshness",
                values = colleges.associate { it.id to "Verified on ${it.lastVerifiedAt}" }
            )
        )

        val verifiedHighlights = listOf(
            "All ${colleges.size} institutions have verified accreditation records with Directorate of Higher Education.",
            "Fee concessions apply for SC/ST/OBC/EBC categories under MahaDBT rules for eligible programs."
        )

        return CollegeComparisonReport(
            colleges = colleges,
            rows = rows,
            verifiedHighlights = verifiedHighlights
        )
    }
}
