package com.example.data.repository

import com.example.data.local.MaharashtraStudentDatabase
import com.example.data.local.entities.StudentIntelligencePreferencesEntity
import com.example.data.models.*
import com.example.services.intelligence.MaharashtraStudentIntelligenceEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class StudentIntelligenceRepository(
    private val database: MaharashtraStudentDatabase? = null,
    val intelligenceEngine: MaharashtraStudentIntelligenceEngine = MaharashtraStudentIntelligenceEngine()
) {

    private val _preferences = MutableStateFlow(StudentIntelligencePreferences())
    val preferences: StateFlow<StudentIntelligencePreferences> = _preferences.asStateFlow()

    fun getStudentScorecard(
        studentProfile: StudentProfile,
        careerProfile: StudentCareerProfile,
        studentSkills: List<StudentSkillItem>,
        journeys: List<StudentApplicationJourney>,
        resumes: List<ResumeProfile>,
        documents: List<StudentDocument> = emptyList()
    ): StudentIntelligenceScorecard {
        return intelligenceEngine.calculateScorecard(
            studentProfile, careerProfile, studentSkills, journeys, resumes, documents
        )
    }

    fun getMarketSkillGaps(
        careerGoal: String,
        studentSkills: List<StudentSkillItem>,
        opportunities: List<UnifiedOpportunity>
    ): List<MarketSkillGapResult> {
        return intelligenceEngine.calculateMarketSkillGaps(careerGoal, studentSkills, opportunities)
    }

    fun getDistrictSummary(districtName: String, opportunities: List<UnifiedOpportunity>): DistrictIntelligenceSummary {
        return intelligenceEngine.districtEngine.getDistrictSummary(districtName, opportunities)
    }

    fun getAllDistricts(): List<String> {
        return intelligenceEngine.districtEngine.getSupportedDistricts()
    }

    fun getTrendingSkills(opportunities: List<UnifiedOpportunity>): List<SkillDemandInsight> {
        return intelligenceEngine.skillDemandEngine.getTopTrendingSkills(opportunities)
    }

    fun getCareerPathsForDegree(degree: String): List<CareerPathNode> {
        return intelligenceEngine.careerPathEngine.findCareersForDegree(degree)
    }

    fun getAllCareerPaths(): List<CareerPathNode> {
        return intelligenceEngine.careerPathEngine.getAllCareerPaths()
    }

    fun getActionPlan(
        studentId: String,
        careerProfile: StudentCareerProfile,
        studentSkills: List<StudentSkillItem>,
        journeys: List<StudentApplicationJourney>,
        resumes: List<ResumeProfile>
    ): PersonalCareerActionPlan {
        return intelligenceEngine.actionPlanEngine.generateActionPlan(
            studentId, careerProfile, studentSkills, journeys, resumes
        )
    }

    fun evaluateOpportunityReadiness(
        opportunity: UnifiedOpportunity,
        profile: StudentProfile,
        studentSkills: List<StudentSkillItem>,
        resumes: List<ResumeProfile>,
        documents: List<StudentDocument> = emptyList()
    ): OpportunityReadinessReport {
        return intelligenceEngine.opportunityReadinessEngine.evaluateReadiness(
            opportunity, profile, studentSkills, resumes, documents
        )
    }

    fun getDomainHistoricalTrend(domain: String, opportunities: List<UnifiedOpportunity>): CareerMarketTrend {
        return intelligenceEngine.timelineEngine.getDomainHistoricalTrend(domain, opportunities)
    }

    fun getDomainForecast(domain: String, trend: CareerMarketTrend): TrendForecastInsight {
        return intelligenceEngine.forecastEngine.generateConservativeForecast(domain, trend)
    }

    fun getEducationCareerPathway(
        degree: String,
        studentSkills: List<StudentSkillItem>,
        opportunities: List<UnifiedOpportunity>
    ): EducationCareerPathway {
        return intelligenceEngine.educationCareerEngine.getEducationCareerPathway(degree, studentSkills, opportunities)
    }

    fun getCollegeEcosystem(college: College, opportunities: List<UnifiedOpportunity>): CollegeCareerEcosystem {
        return intelligenceEngine.collegeCareerEngine.getCollegeEcosystem(college, opportunities)
    }

    fun updatePreferences(updated: StudentIntelligencePreferences) {
        _preferences.value = updated
    }
}
