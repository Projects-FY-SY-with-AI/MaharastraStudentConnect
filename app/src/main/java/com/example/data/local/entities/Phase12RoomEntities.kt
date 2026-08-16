package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "district_intelligence_snapshots")
data class DistrictIntelligenceSnapshotEntity(
    @PrimaryKey val districtName: String,
    val activeOpportunitiesCount: Int,
    val internshipsCount: Int,
    val fullTimeJobsCount: Int,
    val activeScholarshipsCount: Int,
    val earnAndLearnCount: Int,
    val topDemandedSkillsJson: String,
    val topHiringIndustriesJson: String,
    val trendSummary: String,
    val confidence: String,
    val freshness: String,
    val lastCalculatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "skill_demand_snapshots")
data class SkillDemandSnapshotEntity(
    @PrimaryKey val skillName: String,
    val domain: String,
    val overallDemandLevel: String,
    val activeOpportunityCount: Int,
    val remoteOpportunitiesCount: Int,
    val growthTrend: String,
    val districtDemandMapJson: String,
    val topHiringIndustriesJson: String,
    val confidence: String,
    val lastUpdatedIso: String
)

@Entity(tableName = "career_trend_snapshots")
data class CareerTrendSnapshotEntity(
    @PrimaryKey val careerDomain: String,
    val observationPeriod: String,
    val trendDirection: String,
    val growthRatePercentage: Int,
    val sampleSizeTotal: Int,
    val dataPointsJson: String,
    val confidence: String,
    val lastUpdated: String
)

@Entity(tableName = "career_action_plans")
data class CareerActionPlanEntity(
    @PrimaryKey val studentId: String,
    val careerGoal: String,
    val planTitle: String,
    val tasksJson: String,
    val generatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "student_readiness_snapshots")
data class StudentReadinessSnapshotEntity(
    @PrimaryKey val studentId: String,
    val overallReadinessScore: Int,
    val overallStatus: String,
    val headline: String,
    val dimensionsJson: String,
    val topNextActionsJson: String,
    val calculatedAt: Long = System.currentTimeMillis(),
    val confidence: String
)

@Entity(tableName = "intelligence_metadata")
data class IntelligenceMetadataEntity(
    @PrimaryKey val key: String,
    val value: String,
    val lastSyncTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "student_intelligence_preferences")
data class StudentIntelligencePreferencesEntity(
    @PrimaryKey val studentId: String,
    val enableCareerInsights: Boolean,
    val enableMarketTrends: Boolean,
    val enableDistrictIntelligence: Boolean,
    val enablePersonalizedSkillRecommendations: Boolean,
    val enableOpportunityTrendAlerts: Boolean,
    val enableAnonymousAggregateContribution: Boolean,
    val lastUpdated: Long = System.currentTimeMillis()
)
