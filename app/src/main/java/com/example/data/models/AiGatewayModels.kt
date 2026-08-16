package com.example.data.models

import kotlinx.serialization.Serializable

enum class AiRole {
    SYSTEM,
    USER,
    ASSISTANT,
    TOOL
}

enum class AiTaskType {
    FAST_CHAT,
    FAST_CLASSIFICATION,
    STUDENT_CONVERSATION,
    SCHOLARSHIP_MATCHING,
    SCHOLARSHIP_RECOMMENDER,
    ELIGIBILITY_REASONING,
    JOB_MATCHING,
    CAREER_GUIDANCE,
    CAREER_ROADMAP,
    SKILL_GAP_ANALYSIS,
    COLLEGE_GUIDANCE,
    COLLEGE_ADVISOR,
    NOTICE_SUMMARIZATION,
    DEADLINE_ANALYSIS,
    DOCUMENT_EXPLANATION,
    DOCUMENT_ANALYSIS,
    RESUME_ANALYSIS,
    APPLICATION_GUIDANCE,
    MULTI_OPPORTUNITY_COMPARISON,
    COMPLEX_REASONING,
    TOOL_ORCHESTRATION,
    TOOL_EXECUTION,
    DATA_EXTRACTION,
    CLASSIFICATION,
    SAFETY_MODERATION,
    SAFETY_CLASSIFICATION,
    SEMANTIC_RETRIEVAL,
    EXAM_STUDY_PLANNER,
    TRANSLATION_MARATHI
}

enum class CircuitState {
    CLOSED,
    OPEN,
    HALF_OPEN
}

enum class AiGroundingConfidence {
    VERIFIED_FACT,
    LIKELY_MATCH,
    ESTIMATED,
    DEMO_DATA,
    UNABLE_TO_VERIFY
}

enum class AiFailureReason {
    TIMEOUT,
    RATE_LIMIT_429,
    QUOTA_EXHAUSTED,
    AUTH_ERROR,
    NETWORK_ERROR,
    MODEL_UNAVAILABLE,
    CIRCUIT_OPEN,
    PARSING_ERROR,
    UNKNOWN
}

enum class AiResponseLanguage {
    ENGLISH,
    MARATHI,
    HINGLISH
}

@Serializable
data class AiToolCall(
    val id: String,
    val toolName: String,
    val argumentsJson: String
)

@Serializable
data class AiToolResult(
    val toolCallId: String,
    val toolName: String,
    val outputJson: String,
    val isSuccess: Boolean = true,
    val errorMessage: String? = null
)

@Serializable
data class AiMessage(
    val id: String,
    val role: AiRole,
    val content: String,
    val toolCalls: List<AiToolCall> = emptyList(),
    val toolResultId: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
data class AiCapabilities(
    val supportsStreaming: Boolean = true,
    val supportsTools: Boolean = true,
    val supportsStructuredJson: Boolean = true,
    val supportsFunctionCalling: Boolean = true,
    val supportsVision: Boolean = false,
    val supportsJsonOutput: Boolean = true,
    val maxContextWindow: Int = 128000,
    val contextWindowTokens: Int = 128000,
    val supportedTaskTypes: List<AiTaskType> = emptyList(),
    val costTier: String = "FREE_TEST_TIER"
)

@Serializable
data class AiModelConfiguration(
    val provider: String,
    val modelId: String,
    val priority: Int = 1,
    val taskCapabilities: List<AiTaskType> = emptyList(),
    val contextWindow: Int = 128000,
    val supportsStreaming: Boolean = true,
    val supportsTools: Boolean = true,
    val supportsStructuredOutput: Boolean = true,
    val costTier: String = "FREE_SHOWCASE",
    val healthScore: Double = 1.0,
    val enabled: Boolean = true
)

@Serializable
data class ProviderHealth(
    val providerName: String,
    val isHealthy: Boolean = true,
    val isAvailable: Boolean = true,
    val latencyMs: Long = 0,
    val lastCheckedTimestamp: Long = System.currentTimeMillis(),
    val failureCount: Int = 0,
    val activeModel: String = "",
    val message: String = "Ready",
    val errorDetail: String? = null,
    val circuitState: CircuitState = CircuitState.CLOSED
)

@Serializable
data class AiRoutingDecision(
    val selectedProvider: String,
    val selectedModel: String,
    val fallbackChain: List<String> = emptyList(),
    val rationale: String,
    val taskCategory: AiTaskType
) {
    val primaryProvider: String get() = selectedProvider
    val fallbackProvider: String get() = fallbackChain.firstOrNull()?.substringBefore(" ")?.trim() ?: "LOCAL_RULE_BASED"
}

@Serializable
data class AiCitation(
    val sourceTitle: String,
    val sourceUrl: String? = null,
    val verificationStatus: String = "VERIFIED_OFFICIAL",
    val lastVerified: String = "Recently verified"
)

@Serializable
data class AiGroundingMetadata(
    val confidence: AiGroundingConfidence = AiGroundingConfidence.VERIFIED_FACT,
    val whyRecommended: List<String> = emptyList(),
    val missingRequirements: List<String> = emptyList(),
    val sourceName: String = "Maharashtra State Data Registry",
    val lastVerified: String = "Today",
    val isDataFresh: Boolean = true,
    val citations: List<AiCitation> = emptyList()
)

data class AiRequest(
    val taskId: String = "task_${System.currentTimeMillis()}",
    val taskType: AiTaskType = AiTaskType.FAST_CHAT,
    val prompt: String,
    val messages: List<AiMessage> = emptyList(),
    val studentContext: String? = null,
    val tools: List<String> = emptyList(),
    val temperature: Float = 0.7f,
    val maxTokens: Int = 1500,
    val stream: Boolean = false,
    val preferredLanguage: AiResponseLanguage = AiResponseLanguage.ENGLISH,
    val contextConsent: AiContextFieldConsent = AiContextFieldConsent()
)

@Serializable
data class AiResponse(
    val id: String = "resp_${System.currentTimeMillis()}",
    val text: String,
    val providerName: String,
    val modelName: String = "",
    val toolCalls: List<AiToolCall> = emptyList(),
    val toolResults: List<AiToolResult> = emptyList(),
    val routingDecision: AiRoutingDecision? = null,
    val grounding: AiGroundingMetadata = AiGroundingMetadata(),
    val confidenceScore: Float = 0.95f,
    val groundingStatus: AiGroundingConfidence = AiGroundingConfidence.VERIFIED_FACT,
    val sources: List<AiCitation> = emptyList(),
    val isFallback: Boolean = false,
    val isCached: Boolean = false,
    val latencyMs: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val suggestedActions: List<String> = emptyList(),
    val targetTabShortcut: String? = null,
    val taskType: AiTaskType = AiTaskType.FAST_CHAT,
    val metadata: AIResponseMetadata? = null
)

sealed class AiStreamEvent {
    data class Token(val token: String) : AiStreamEvent()
    data class TextChunk(val text: String) : AiStreamEvent()
    data class ToolCallStarted(val toolCall: AiToolCall) : AiStreamEvent()
    data class ToolResultReceived(val toolResult: AiToolResult) : AiStreamEvent()
    data class Completed(val fullResponse: AiResponse) : AiStreamEvent()
    data class Error(val errorMessage: String) : AiStreamEvent()
    data class Failed(val reason: AiFailureReason, val message: String) : AiStreamEvent()
}

@Serializable
data class AiContextFieldConsent(
    val allowAcademicProfile: Boolean = true,
    val allowSkillsAndCareer: Boolean = true,
    val allowScholarshipEligibility: Boolean = true,
    val allowIncomeInfo: Boolean = false, // Sensitive - default false until consented
    val allowCasteCategory: Boolean = false, // Sensitive - default false until consented
    val allowResumeInfo: Boolean = true,
    val allowApplicationHistory: Boolean = true,
    val allowSavedOpportunities: Boolean = true,
    val allowDistrictLocation: Boolean = true,
    val allowMemoryPersonalization: Boolean = true
)

@Serializable
data class StudentAiMemoryItem(
    val id: String,
    val studentId: String,
    val category: String, // e.g. "CAREER_GOAL", "LOCATION_PREFERENCE", "SKILL_INTEREST"
    val key: String,
    val value: String,
    val userVisibleSummary: String,
    val consented: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class AiContextAuditRecord(
    val id: String = "audit_${System.currentTimeMillis()}",
    val studentId: String,
    val taskId: String,
    val taskType: String,
    val categoriesUsed: List<String>,
    val sensitiveConsentGranted: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
data class StudentActionItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val targetTab: String? = null,
    val deepLinkId: String? = null,
    val isCompleted: Boolean = false,
    val priority: String = "HIGH" // HIGH, MEDIUM, LOW
)

@Serializable
data class StudentActionPlan(
    val id: String = "plan_${System.currentTimeMillis()}",
    val studentId: String,
    val targetRole: String = "Cybersecurity Analyst",
    val todayActions: List<StudentActionItem> = emptyList(),
    val thisWeekActions: List<StudentActionItem> = emptyList(),
    val thisMonthActions: List<StudentActionItem> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class ProactiveStudentBriefing(
    val id: String = "briefing_${System.currentTimeMillis()}",
    val studentId: String = "student_atharva_pune",
    val title: String = "Daily Intelligence Briefing",
    val summary: String = "",
    val greeting: String = "",
    val urgentDeadlinesCount: Int = 0,
    val matchedScholarshipsCount: Int = 0,
    val matchedInternshipsCount: Int = 0,
    val skillGapSuggestions: List<String> = emptyList(),
    val actionPlanSummary: String = "",
    val rawAiAdvice: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

typealias ProactiveBriefing = ProactiveStudentBriefing

@Serializable
data class NaturalLanguageFilter(
    val rawQuery: String,
    val entityType: String? = null, // SCHOLARSHIP, JOB, INTERNSHIP, COLLEGE, NOTICE, COURSE
    val district: String? = null,
    val taluka: String? = null,
    val course: String? = null,
    val skills: List<String> = emptyList(),
    val incomeCap: Double? = null,
    val workMode: String? = null, // REMOTE, ON_SITE, HYBRID
    val minStipend: Double? = null,
    val category: String? = null
)

typealias OpportunityItem = Opportunity
typealias ScholarshipItem = Scholarship
typealias CollegeNoticeItem = StudentNotice

