package com.example.data.models

import kotlinx.serialization.Serializable

@Serializable
data class AIResponseMetadata(
    val provider: String = "Gemini AI",
    val model: String = "gemini-3.5-flash",
    val responseTimeMs: Long = 0L,
    val confidenceLevel: Float = 0.95f,
    val usedVerifiedData: Boolean = true,
    val sourceCount: Int = 1,
    val fallbackUsed: Boolean = false,
    val generatedAt: Long = System.currentTimeMillis()
)
