package com.example.services.college

import com.example.data.models.*

class CollegeMatchEngine {

    fun calculateMatch(
        college: College,
        studentProfile: StudentProfile,
        careerProfile: StudentCareerProfile? = null
    ): CollegeMatchResult {
        var score = 50
        val positiveFactors = mutableListOf<String>()
        val cautionFactors = mutableListOf<String>()

        // 1. Course Match
        val offeredCourses = EducationCatalogRepository.academicCourses.filter { college.courseIds.contains(it.id) }
        val courseMatch = offeredCourses.any {
            it.name.contains(studentProfile.currentCourse, ignoreCase = true) ||
            studentProfile.currentCourse.contains(it.shortName, ignoreCase = true) ||
            (studentProfile.currentCourse.contains("Computer", ignoreCase = true) && it.stream == StreamType.COMPUTER_SCIENCE_IT)
        }

        if (courseMatch) {
            score += 20
            positiveFactors.add("Offers your stream / selected course (${studentProfile.currentCourse})")
        } else {
            cautionFactors.add("Does not explicitly match your current enrolled course")
        }

        // 2. District / Location Match
        val locationMatch = college.district.equals(studentProfile.district, ignoreCase = true) ||
                (studentProfile.district == "Pune" && college.district == "Pune") ||
                (studentProfile.district.contains("Mumbai", ignoreCase = true) && college.district.contains("Mumbai", ignoreCase = true))

        if (locationMatch) {
            score += 15
            positiveFactors.add("Located in your home / preferred district (${college.district})")
        } else {
            positiveFactors.add("Located in ${college.district} district")
        }

        // 3. Career Alignment
        val careerGoals = careerProfile?.careerGoals ?: listOf("Cybersecurity Analyst", "Software Development")
        val careerMatch = careerGoals.any { goal ->
            offeredCourses.any { course ->
                course.careerProspects.any { it.contains(goal, ignoreCase = true) || goal.contains(it, ignoreCase = true) }
            } || college.description.contains("technical", ignoreCase = true)
        }

        if (careerMatch) {
            score += 10
            positiveFactors.add("Directly aligns with your career target (${careerGoals.firstOrNull()})")
        }

        // 4. Autonomous / Accreditation
        if (college.naacGrade.contains("A", ignoreCase = true)) {
            score += 5
            positiveFactors.add("High NAAC Accreditation (${college.naacGrade}) verified")
        }

        // 5. Scholarship Compatibility
        if (college.isScholarshipCompatible) {
            positiveFactors.add("Eligible for MahaDBT Government Scholarships & fee concessions")
        }

        // 6. Fee Provenance Check
        val offeringWithFee = EducationCatalogRepository.courseOfferings.find { it.collegeId == college.id }
        val feeAffordable = true
        if (offeringWithFee?.verifiedFeesPerYear != null) {
            positiveFactors.add("Verified fee structure: ${offeringWithFee.verifiedFeesPerYear}")
        } else {
            cautionFactors.add("Detailed department fee breakdown requires institutional prospectus verification")
        }

        return CollegeMatchResult(
            collegeId = college.id,
            matchPercentage = score.coerceIn(40, 98),
            positiveFactors = positiveFactors,
            cautionFactors = cautionFactors,
            courseMatchFound = courseMatch,
            locationMatch = locationMatch,
            feeAffordable = feeAffordable,
            careerAlignment = careerMatch
        )
    }
}
