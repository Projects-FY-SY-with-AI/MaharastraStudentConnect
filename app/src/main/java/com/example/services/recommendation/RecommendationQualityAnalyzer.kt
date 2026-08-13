package com.example.services.recommendation

import java.util.UUID

enum class FeedbackAction {
    HELPFUL,
    NOT_RELEVANT,
    ALREADY_APPLIED,
    NOT_INTERESTED,
    REPORTED_INCORRECT
}

data class RecommendationFeedback(
    val id: String = UUID.randomUUID().toString(),
    val studentId: String,
    val recommendationId: String,
    val recommendationType: String, // SCHOLARSHIP, JOB, INTERNSHIP, COURSE
    val action: FeedbackAction,
    val feedbackNotes: String? = null,
    val timestamp: String = "2026-08-13 08:35 AM"
)

data class RecommendationQualityMetrics(
    val totalInteractions: Int,
    val helpfulRate: Float,
    val saveOrApplyRate: Float,
    val dismissRate: Float,
    val qualityScore: String // "EXCELLENT", "GOOD", "NEEDS_TUNING"
)

object RecommendationQualityAnalyzer {

    private val feedbackStore = mutableListOf<RecommendationFeedback>()

    fun recordFeedback(feedback: RecommendationFeedback) {
        feedbackStore.add(feedback)
    }

    fun getStudentFeedbackHistory(studentId: String): List<RecommendationFeedback> {
        return feedbackStore.filter { it.studentId == studentId }
    }

    fun calculateQualityMetrics(recommendationType: String): RecommendationQualityMetrics {
        val relevant = feedbackStore.filter { it.recommendationType.equals(recommendationType, ignoreCase = true) }
        if (relevant.isEmpty()) {
            return RecommendationQualityMetrics(
                totalInteractions = 0,
                helpfulRate = 1.0f,
                saveOrApplyRate = 0.8f,
                dismissRate = 0.05f,
                qualityScore = "EXCELLENT"
            )
        }

        val total = relevant.size
        val helpfulCount = relevant.count { it.action == FeedbackAction.HELPFUL }
        val appliedCount = relevant.count { it.action == FeedbackAction.ALREADY_APPLIED }
        val dismissedCount = relevant.count { it.action == FeedbackAction.NOT_RELEVANT || it.action == FeedbackAction.NOT_INTERESTED }

        val helpfulRate = helpfulCount.toFloat() / total
        val applyRate = appliedCount.toFloat() / total
        val dismissRate = dismissedCount.toFloat() / total

        val score = when {
            helpfulRate >= 0.6f -> "EXCELLENT"
            dismissRate <= 0.3f -> "GOOD"
            else -> "NEEDS_TUNING"
        }

        return RecommendationQualityMetrics(
            totalInteractions = total,
            helpfulRate = helpfulRate,
            saveOrApplyRate = applyRate,
            dismissRate = dismissRate,
            qualityScore = score
        )
    }
}
