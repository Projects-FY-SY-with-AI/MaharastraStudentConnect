package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "ai_conversations",
    indices = [Index(value = ["studentId"]), Index(value = ["updatedAt"])]
)
data class AiConversationEntity(
    @PrimaryKey
    val id: String,
    val studentId: String,
    val title: String,
    val taskType: String = "FAST_CHAT",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "ai_messages",
    indices = [Index(value = ["conversationId"]), Index(value = ["timestamp"])]
)
data class AiMessageEntity(
    @PrimaryKey
    val id: String,
    val conversationId: String,
    val sender: String = "USER", // "USER", "ASSISTANT", "SYSTEM", "TOOL"
    val messageText: String,
    val providerName: String = "",
    val modelName: String = "",
    val confidenceScore: Float = 0.95f,
    val groundingStatus: String = "VERIFIED_FACT",
    val sourceAttributions: String = "",
    val suggestedActions: String = "",
    val latencyMs: Long = 0,
    val isFallback: Boolean = false,
    val isCached: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "ai_memory_items",
    indices = [Index(value = ["studentId"]), Index(value = ["category"])]
)
data class AiMemoryEntity(
    @PrimaryKey
    val id: String,
    val studentId: String,
    val category: String,
    val memoryKey: String,
    val memoryValue: String,
    val summary: String = "",
    val confidence: Float = 0.9f,
    val isConsented: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

// Alias for backward compatibility
typealias AiMemoryItemEntity = AiMemoryEntity

@Entity(
    tableName = "ai_context_audit",
    indices = [Index(value = ["studentId"]), Index(value = ["timestamp"])]
)
data class AiAuditLogEntity(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),
    val studentId: String,
    val action: String = "AI_QUERY_EXECUTION",
    val taskType: String = "",
    val providerUsed: String = "",
    val modelUsed: String = "",
    val contextFieldsAccessed: String = "",
    val piiRedacted: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

// Alias for backward compatibility
typealias AiContextAuditEntity = AiAuditLogEntity

@Entity(
    tableName = "ai_usage_metrics",
    indices = [Index(value = ["actualProvider"]), Index(value = ["taskType"]), Index(value = ["timestamp"])]
)
data class AiExecutionMetricEntity(
    @PrimaryKey
    val requestId: String,
    val taskType: String,
    val primaryProvider: String = "",
    val actualProvider: String,
    val modelName: String = "",
    val isFallback: Boolean = false,
    val latencyMs: Long = 0,
    val status: String = "SUCCESS",
    val failureReason: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

// Alias for backward compatibility
typealias AiUsageMetricEntity = AiExecutionMetricEntity

@Entity(
    tableName = "ai_provider_health",
    indices = [Index(value = ["providerName"])]
)
data class AiProviderHealthEntity(
    @PrimaryKey
    val providerName: String,
    val isHealthy: Boolean = true,
    val latencyMs: Long = 0,
    val activeModel: String = "",
    val circuitState: String = "CLOSED", // CLOSED, OPEN, HALF_OPEN
    val failureCount: Int = 0,
    val lastCheckedAt: Long = System.currentTimeMillis(),
    val message: String = "Ready",
    val errorDetail: String? = null
)

@Entity(
    tableName = "ai_generated_briefings",
    indices = [Index(value = ["studentId"]), Index(value = ["timestamp"])]
)
data class ProactiveBriefingEntity(
    @PrimaryKey
    val id: String,
    val studentId: String,
    val title: String = "Daily Intelligence Briefing",
    val summary: String = "",
    val greeting: String = "",
    val urgentDeadlinesCount: Int = 0,
    val matchedScholarshipsCount: Int = 0,
    val matchedInternshipsCount: Int = 0,
    val skillSuggestionsCsv: String = "",
    val actionPlanSummary: String = "",
    val rawAdvice: String = "",
    val isRead: Boolean = false,
    val isDismissed: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

// Alias for backward compatibility
typealias AiBriefingEntity = ProactiveBriefingEntity

@Entity(
    tableName = "ai_action_plans",
    indices = [Index(value = ["studentId"]), Index(value = ["createdAt"])]
)
data class StudentActionPlanEntity(
    @PrimaryKey
    val id: String,
    val studentId: String,
    val targetRole: String = "Cybersecurity Analyst",
    val todayJson: String = "",
    val thisWeekJson: String = "",
    val thisMonthJson: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

// Alias for backward compatibility
typealias AiActionPlanEntity = StudentActionPlanEntity

@Entity(
    tableName = "ai_response_cache",
    indices = [Index(value = ["cacheKey"]), Index(value = ["expiresAt"])]
)
data class AiResponseCacheEntity(
    @PrimaryKey
    val cacheKey: String,
    val promptHash: String = "",
    val taskType: String = "",
    val responseText: String = "",
    val providerName: String = "",
    val modelName: String = "",
    val confidence: String = "VERIFIED_FACT",
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + (6 * 3600 * 1000) // 6 hours default
)

@Entity(
    tableName = "ai_privacy_consents",
    indices = [Index(value = ["studentId"])]
)
data class AiPrivacyConsentEntity(
    @PrimaryKey
    val studentId: String,
    val fieldName: String = "ALL",
    val isConsented: Boolean = true,
    val allowAcademicProfile: Boolean = true,
    val allowSkillsAndCareer: Boolean = true,
    val allowScholarshipEligibility: Boolean = true,
    val allowIncomeInfo: Boolean = false,
    val allowCasteCategory: Boolean = false,
    val allowResumeInfo: Boolean = true,
    val allowApplicationHistory: Boolean = true,
    val allowSavedOpportunities: Boolean = true,
    val allowDistrictLocation: Boolean = true,
    val allowMemoryPersonalization: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

