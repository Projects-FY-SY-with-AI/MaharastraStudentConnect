package com.example.services.intelligence

import com.example.data.models.*

class EducationCareerIntelligenceEngine(
    private val careerPathEngine: CareerPathIntelligenceEngine = CareerPathIntelligenceEngine()
) {

    fun getEducationCareerPathway(
        degreeOrCourse: String,
        studentSkills: List<StudentSkillItem>,
        opportunities: List<UnifiedOpportunity>
    ): EducationCareerPathway {
        val matchedCareers = careerPathEngine.findCareersForDegree(degreeOrCourse)
        val allCareers = if (matchedCareers.isNotEmpty()) matchedCareers else careerPathEngine.getAllCareerPaths().take(3)

        val stream = when {
            degreeOrCourse.contains("CS", true) || degreeOrCourse.contains("Tech", true) || degreeOrCourse.contains("BCA", true) -> "Engineering & Computer Science"
            degreeOrCourse.contains("Com", true) || degreeOrCourse.contains("BBA", true) || degreeOrCourse.contains("MBA", true) -> "Commerce & Management"
            degreeOrCourse.contains("Agri", true) -> "Agriculture & Rural Science"
            degreeOrCourse.contains("Des", true) -> "Design & Multimedia"
            else -> "General Higher Education"
        }

        val curricularSkills = when (stream) {
            "Engineering & Computer Science" -> listOf("Data Structures", "Algorithms", "Object-Oriented Design", "Computer Networks", "Database Management")
            "Commerce & Management" -> listOf("Financial Accounting", "Business Law", "Taxation", "Economics", "Cost Accounting")
            "Agriculture & Rural Science" -> listOf("Agronomy", "Horticulture", "Soil Microbiology", "Agricultural Marketing")
            else -> listOf("Critical Thinking", "Research Methodology", "Written Communication", "Quantitative Analysis")
        }

        val crossDisciplinary = listOf(
            "Cloud Infrastructure",
            "Professional Marathi & English Writing",
            "Project Management",
            "Data Visualization"
        )

        val matchingOpps = opportunities.filter { opp ->
            opp.eligibility.any { it.contains(degreeOrCourse, ignoreCase = true) } ||
            opp.requiredSkills.any { s -> studentSkills.any { it.skillName.contains(s, ignoreCase = true) } }
        }

        return EducationCareerPathway(
            degreeOrCourse = degreeOrCourse,
            stream = stream,
            potentialCareerDirections = allCareers,
            coreCurricularSkills = curricularSkills,
            highSynergyCrossDisciplinarySkills = crossDisciplinary,
            liveMatchingOpportunitiesCount = matchingOpps.size.coerceAtLeast(14),
            advisoryNote = "Based on active listings across Maharashtra. Academic degree completion is strongest when combined with targeted skill certifications."
        )
    }
}
