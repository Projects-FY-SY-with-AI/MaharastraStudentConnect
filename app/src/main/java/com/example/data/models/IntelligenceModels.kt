package com.example.data.models

import java.util.UUID

enum class IntelligenceConfidence(val label: String, val description: String) {
    HIGH("High Confidence", "Based on verified feeds, large sample size (>100 records), and recent data (<7 days)."),
    MEDIUM("Medium Confidence", "Based on moderate sample size (20-100 records) or partner feeds updated within 30 days."),
    LOW("Low Confidence", "Limited dataset or older data point. Treat as general indication rather than definitive trend."),
    INSUFFICIENT_DATA("Insufficient Data", "Fewer than minimum threshold records available to compute privacy-safe analytics.")
}

enum class DataSourceTrustLevel {
    VERIFIED_GOVERNMENT,
    ACCREDITED_UNIVERSITY,
    VERIFIED_ENTERPRISE,
    REGISTERED_NGO_TRUST,
    PLATFORM_AGGREGATED,
    DEMO_SAMPLE
}

enum class DataFreshnessLevel(val label: String) {
    REALTIME("Real-time (< 24 hrs)"),
    RECENT("Recent (< 7 days)"),
    MONTHLY("Monthly Snapshot"),
    HISTORICAL("Historical Reference"),
    STALE("Stale (> 60 days)")
}

enum class ForecastState(val label: String) {
    FORECAST_AVAILABLE("Forecast Available"),
    LOW_CONFIDENCE("Low Confidence Forecast"),
    MEDIUM_CONFIDENCE("Medium Confidence Forecast"),
    HIGH_CONFIDENCE("High Confidence Forecast"),
    INSUFFICIENT_DATA("Insufficient Data for Forecast")
}

enum class SkillDemandLevel(val label: String, val rank: Int) {
    VERY_HIGH("Very High Demand", 5),
    HIGH("High Demand", 4),
    MODERATE("Moderate Demand", 3),
    EMERGING("Emerging Skill", 2),
    LOW("Low Demand", 1),
    INSUFFICIENT_DATA("Insufficient Data", 0)
}

enum class ScorecardDimension(val title: String, val iconKey: String) {
    CAREER_READINESS("Career Readiness", "work"),
    PROFILE_COMPLETENESS("Profile Completeness", "person"),
    SKILL_ALIGNMENT("Skill Alignment", "psychology"),
    OPPORTUNITY_READINESS("Opportunity Readiness", "assignment_turned_in"),
    APPLICATION_MOMENTUM("Application Momentum", "trending_up"),
    ACADEMIC_CONTEXT("Academic Context", "school"),
    DOCUMENT_READINESS("Document Readiness", "folder");

    val label: String get() = title
}

enum class ScorecardStatus(val label: String) {
    EXCELLENT("Excellent Alignment"),
    STRONG("Strong Foundation"),
    IN_PROGRESS("In Progress"),
    NEEDS_ATTENTION("Needs Attention"),
    EARLY_STAGE("Early Exploration")
}

data class ScorecardDimensionResult(
    val dimension: ScorecardDimension,
    val scorePercentage: Int, // 0 - 100
    val status: ScorecardStatus,
    val summary: String,
    val whyItMatters: String,
    val factorsConsidered: List<String>,
    val improvementActions: List<String>
)

data class StudentIntelligenceScorecard(
    val studentId: String,
    val overallReadinessScore: Int, // 0 - 100
    val overallStatus: ScorecardStatus,
    val headline: String,
    val dimensions: List<ScorecardDimensionResult>,
    val topNextActions: List<String>,
    val calculatedAt: Long = System.currentTimeMillis(),
    val confidence: IntelligenceConfidence = IntelligenceConfidence.HIGH
)

data class ReadinessDimension(
    val name: String,
    val scorePercentage: Int, // 0 - 100
    val isComplete: Boolean,
    val details: String
)

data class ReadinessActionItem(
    val title: String,
    val isUrgent: Boolean = false,
    val actionType: String // "UPLOAD_DOC", "ADD_PROJECT", "LEARN_SKILL", "UPDATE_RESUME", "APPLY"
)

data class OpportunityReadinessReport(
    val opportunityId: String,
    val opportunityTitle: String,
    val organizationName: String,
    val overallMatchPercentage: Int,
    val profileScore: Int,
    val skillsScore: Int,
    val educationScore: Int,
    val documentsScore: Int,
    val matchingQualifications: List<String>,
    val missingRequirements: List<String>,
    val recommendedActions: List<ReadinessActionItem>,
    val canApplyDirectly: Boolean,
    val calculatedAt: Long = System.currentTimeMillis()
)

data class CareerMilestone(
    val stageName: String, // "FOUNDATION", "INTERMEDIATE", "EXPERIENCE", "ENTRY_JOBS", "ADVANCEMENT"
    val description: String,
    val keySkills: List<String>,
    val recommendedCertifications: List<String> = emptyList(),
    val suggestedProjects: List<String> = emptyList(),
    val targetRoles: List<String> = emptyList()
)

data class CareerPathNode(
    val careerId: String,
    val careerTitle: String,
    val domain: String, // Technology, Business, Design, Agriculture, Healthcare, etc.
    val description: String,
    val typicalDegrees: List<String>,
    val foundationSkills: List<String>,
    val coreSkills: List<String>,
    val advancedSkills: List<String>,
    val milestones: List<CareerMilestone>,
    val averageStartingSalaryBand: String = "Industry Standard (Entry)",
    val demandTrend: SkillDemandLevel = SkillDemandLevel.HIGH,
    val maharashtraHubs: List<String> = listOf("Pune", "Mumbai", "Nagpur")
)

data class MarketSkillGapResult(
    val skillName: String,
    val domain: String,
    val demandLevel: SkillDemandLevel,
    val opportunityDemandPercentage: Int, // e.g. 78% of cybersecurity jobs require Linux
    val studentHasSkill: Boolean,
    val studentProficiency: SkillProficiencyLevel?,
    val gapSeverity: String, // "CRITICAL_MISSING", "RECOMMENDED_IMPROVEMENT", "ALIGNED", "OPTIONAL"
    val importance: String, // "MANDATORY", "PREFERRED", "NICE_TO_HAVE"
    val recommendedAction: String,
    val confidence: IntelligenceConfidence = IntelligenceConfidence.HIGH,
    val dataSampleSize: Int = 120
)

data class SkillDemandInsight(
    val skillName: String,
    val domain: String,
    val overallMaharashtraDemand: SkillDemandLevel,
    val districtDemandMap: Map<String, SkillDemandLevel>, // "Pune" -> VERY_HIGH, "Mumbai" -> HIGH
    val topHiringIndustries: List<String>,
    val growthTrend: String, // "GROWING_RAPIDLY", "STEADY", "EMERGING", "PLATEAUED"
    val activeOpportunityCount: Int,
    val remoteOpportunitiesCount: Int,
    val confidence: IntelligenceConfidence = IntelligenceConfidence.HIGH,
    val lastUpdatedIso: String = "2026-08-14"
)

data class IndustryDemandMetric(
    val industryName: String,
    val activeListingsCount: Int,
    val growthPercentage: Int,
    val topRoleProfiles: List<String>
)

data class DistrictIntelligenceSummary(
    val districtName: String,
    val activeOpportunitiesCount: Int,
    val internshipsCount: Int,
    val fullTimeJobsCount: Int,
    val activeScholarshipsCount: Int,
    val earnAndLearnCount: Int,
    val topDemandedSkills: List<String>,
    val topHiringIndustries: List<IndustryDemandMetric>,
    val keyEducationalInstitutionsCount: Int,
    val trendSummary: String,
    val remoteFriendlyPercentage: Int,
    val confidence: IntelligenceConfidence = IntelligenceConfidence.HIGH,
    val freshness: DataFreshnessLevel = DataFreshnessLevel.REALTIME,
    val lastCalculatedAt: Long = System.currentTimeMillis()
)

data class EducationCareerPathway(
    val degreeOrCourse: String,
    val stream: String, // Science, Commerce, Arts, Engineering, Management, Agriculture
    val potentialCareerDirections: List<CareerPathNode>,
    val coreCurricularSkills: List<String>,
    val highSynergyCrossDisciplinarySkills: List<String>,
    val liveMatchingOpportunitiesCount: Int,
    val advisoryNote: String = "Based on observed industry hiring patterns in Maharashtra. Degree programs offer versatile career entry points."
)

data class CollegeCareerEcosystem(
    val collegeId: String,
    val collegeName: String,
    val district: String,
    val affiliatedUniversity: String,
    val popularCareerPathways: List<String>,
    val strongSkillClusters: List<String>,
    val activeDistrictOpportunityCount: Int,
    val scholarshipProgramsAvailable: Int,
    val dataSourceCategory: DataSourceTrustLevel = DataSourceTrustLevel.ACCREDITED_UNIVERSITY,
    val verifiedPlacementNoticeAvailable: Boolean = true,
    val transparentNotice: String = "All metrics derived from verified institution releases and aggregated active listings. Individual career outcomes depend on student initiative."
)

data class CareerMarketTimelinePoint(
    val periodLabel: String, // "Jan 2026", "Feb 2026", "Mar 2026", "Apr 2026", "May 2026", "Jun 2026"
    val activeOpportunityCount: Int,
    val newPostingsCount: Int
)

data class CareerMarketTrend(
    val careerDomain: String,
    val observationPeriod: String, // "Last 6 Months (Feb - Aug 2026)"
    val dataPoints: List<CareerMarketTimelinePoint>,
    val trendDirection: String, // "INCREASING", "STABLE", "EMERGING", "DECLINING", "INSUFFICIENT_DATA"
    val growthRatePercentage: Int,
    val sampleSizeTotal: Int,
    val confidence: IntelligenceConfidence = IntelligenceConfidence.HIGH,
    val lastUpdated: String = "August 2026"
)

data class TrendForecastInsight(
    val targetArea: String, // e.g. "Cybersecurity & Cloud Roles", "Rural Agri-Tech"
    val forecastState: ForecastState,
    val forecastStatement: String,
    val historicalBasis: String,
    val confidence: IntelligenceConfidence,
    val forecastHorizon: String, // "Next 3-6 Months"
    val knownLimitations: String,
    val isConservativeGuidance: Boolean = true
)

enum class ActionTaskPriority {
    HIGH_PRIORITY,
    THIS_WEEK,
    THIS_MONTH,
    FUTURE_GOAL
}

data class CareerActionTask(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val priority: ActionTaskPriority,
    val actionCategory: String, // "SKILL", "RESUME", "APPLICATION", "PORTFOLIO", "SCHOLARSHIP"
    val isCompleted: Boolean = false,
    val targetDeadline: String? = null,
    val navigationTarget: String? = null
)

data class PersonalCareerActionPlan(
    val studentId: String,
    val careerGoal: String,
    val planTitle: String,
    val highPriorityTasks: List<CareerActionTask>,
    val thisWeekTasks: List<CareerActionTask>,
    val thisMonthTasks: List<CareerActionTask>,
    val futureMilestones: List<CareerActionTask>,
    val generatedAt: Long = System.currentTimeMillis()
)

data class JourneyIntelligenceInsight(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val urgencyLevel: String, // "URGENT", "ACTION_REQUIRED", "ADVISORY", "CONGRATULATORY"
    val relatedJourneyId: String? = null,
    val actionText: String? = null,
    val targetRoute: String? = null
)

data class ScholarshipIntelligenceInsight(
    val closingSoonScholarshipsCount: Int,
    val eligibleUnderUtilizedScholarshipsCount: Int,
    val missingDocumentsImpact: List<String>,
    val recommendedUrgentAction: String,
    val matchingScholarshipNames: List<String>
)

data class MaharashtraEducationGraphNode(
    val id: String,
    val label: String,
    val nodeType: String // "DISTRICT", "UNIVERSITY", "COLLEGE", "COURSE", "CAREER", "SKILL", "INDUSTRY", "OPPORTUNITY", "SCHOLARSHIP"
)

data class MaharashtraEducationGraphEdge(
    val sourceId: String,
    val targetId: String,
    val relationship: String // "OFFERS", "DEVELOPS", "REQUIRED_BY", "ASSOCIATED_WITH", "PUBLISHES", "LOCATED_IN", "SUPPORTS"
)

data class DataTransparencyAuditInfo(
    val insightTitle: String,
    val dataSources: List<String>,
    val recordCountAnalyzed: Int,
    val dateWindow: String,
    val freshness: DataFreshnessLevel,
    val confidence: IntelligenceConfidence,
    val smallGroupThresholdApplied: Boolean = true,
    val minimumThreshold: Int = 10,
    val privacyGuarantees: List<String> = listOf(
        "Zero personally identifiable student data included.",
        "Suppression of subgroups smaller than 10 entities.",
        "Fully anonymous aggregation on trusted platform servers.",
        "No individual tracking or profiling sold to third parties."
    ),
    val limitationsNote: String = "Aggregated data reflects listings and registered institutions on Maharashtra Student Connect. Off-platform private opportunities are not represented."
)

data class StudentIntelligencePreferences(
    val studentId: String = "student_default",
    val enableCareerInsights: Boolean = true,
    val enableMarketTrends: Boolean = true,
    val enableDistrictIntelligence: Boolean = true,
    val enablePersonalizedSkillRecommendations: Boolean = true,
    val enableOpportunityTrendAlerts: Boolean = true,
    val enableAnonymousAggregateContribution: Boolean = true,
    val lastUpdated: Long = System.currentTimeMillis()
)

data class DistrictIntelligenceSnapshot(
    val districtName: String,
    val snapshotJson: String,
    val recordCount: Int,
    val confidence: String,
    val generatedAt: Long = System.currentTimeMillis(),
    val freshness: String = "REALTIME"
)

data class SkillDemandSnapshot(
    val skillName: String,
    val demandLevel: String,
    val opportunityCount: Int,
    val districtJson: String,
    val confidence: String,
    val generatedAt: Long = System.currentTimeMillis()
)

data class CareerTrendSnapshot(
    val domain: String,
    val trendDirection: String,
    val sampleSize: Int,
    val growthRate: Int,
    val generatedAt: Long = System.currentTimeMillis()
)
