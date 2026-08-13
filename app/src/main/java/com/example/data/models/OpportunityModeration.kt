package com.example.data.models

enum class OpportunityStatus {
    DRAFT,
    PENDING_REVIEW,
    PUBLISHED,
    REJECTED,
    EXPIRED
}

enum class ModerationAction {
    APPROVE,
    REJECT,
    REQUEST_CHANGES,
    FLAG,
    SUSPEND_POSTER
}

data class OpportunityModerationLog(
    val id: String,
    val opportunityId: String,
    val action: ModerationAction,
    val moderatorId: String,
    val reason: String? = null,
    val timestamp: String = "2026-08-13"
)
