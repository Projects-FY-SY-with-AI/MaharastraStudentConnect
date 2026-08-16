package com.example.testing

import com.example.data.models.*
import com.example.services.ai.AIGatewayService
import com.example.services.ai.GeminiProvider
import com.example.services.ai.context.AiContextSanitizer
import com.example.services.ai.context.AiPromptTemplates
import com.example.services.ai.resilience.AiCircuitBreaker
import com.example.services.ai.resilience.GeminiQuotaManager
import com.example.services.ai.routing.AiProviderRouter
import com.example.services.ai.routing.GeminiModelCategory
import com.example.services.ai.routing.GeminiModelRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Comprehensive Unit and Integration Test Suite for Gemini AI & Multi-Provider AI Architecture
 */
class GeminiAiIntegrationTestHarness {

    private lateinit var gatewayService: AIGatewayService
    private lateinit var quotaManager: GeminiQuotaManager
    private lateinit var circuitBreaker: AiCircuitBreaker
    private lateinit var router: AiProviderRouter
    private lateinit var sanitizer: AiContextSanitizer

    @Before
    fun setup() {
        quotaManager = GeminiQuotaManager(maxRequestsPerMinute = 15, maxRequestsPerDay = 1500)
        quotaManager.resetCooldown()
        circuitBreaker = AiCircuitBreaker()
        router = AiProviderRouter(circuitBreaker)
        sanitizer = AiContextSanitizer()
        gatewayService = AIGatewayService(
            circuitBreaker = circuitBreaker,
            contextSanitizer = sanitizer
        )
    }

    @Test
    fun testGeminiModelRegistryTaskMapping() {
        assertEquals("gemini-3.1-flash-lite-preview", GeminiModelRegistry.getModelForCategory(GeminiModelCategory.FAST))
        assertEquals("gemini-3.5-flash", GeminiModelRegistry.getModelForCategory(GeminiModelCategory.BALANCED))
        assertEquals("gemini-3.1-pro-preview", GeminiModelRegistry.getModelForCategory(GeminiModelCategory.HIGH_REASONING))

        // Check task-level resolution
        assertEquals(GeminiModelRegistry.MODEL_FLASH_LITE, GeminiModelRegistry.getModelForTask(AiTaskType.FAST_CHAT))
        assertEquals(GeminiModelRegistry.MODEL_FLASH_LITE, GeminiModelRegistry.getModelForTask(AiTaskType.NOTICE_SUMMARIZATION))
        assertEquals(GeminiModelRegistry.MODEL_FLASH, GeminiModelRegistry.getModelForTask(AiTaskType.STUDENT_CONVERSATION))
        assertEquals(GeminiModelRegistry.MODEL_PRO, GeminiModelRegistry.getModelForTask(AiTaskType.COMPLEX_REASONING))
        assertEquals(GeminiModelRegistry.MODEL_PRO, GeminiModelRegistry.getModelForTask(AiTaskType.MULTI_OPPORTUNITY_COMPARISON))
    }

    @Test
    fun testGeminiQuotaManagerRateLimitingAndCooldown() {
        assertTrue("Quota manager should initially allow execution", quotaManager.canExecute())

        // Simulate 429 rate limit error
        quotaManager.recordRateLimit(retryAfterSeconds = 30, errorMessage = "HTTP 429: Too Many Requests")

        assertTrue("Cooldown should be active after 429", quotaManager.isCoolingDown())
        assertFalse("Cannot execute while in cooldown", quotaManager.canExecute())
        assertTrue("Remaining cooldown should be positive", quotaManager.getCooldownRemainingSeconds() > 0)

        val status = quotaManager.getStatus()
        assertEquals(CircuitState.OPEN, status.circuitState)
        assertTrue(status.isCoolingDown)

        // Reset cooldown
        quotaManager.resetCooldown()
        assertFalse(quotaManager.isCoolingDown())
        assertTrue(quotaManager.canExecute())
    }

    @Test
    fun testCircuitBreakerStateTransitions() {
        val providerName = "Gemini AI"
        assertTrue(circuitBreaker.canExecute(providerName))

        // Record 3 consecutive failures to trigger trip
        circuitBreaker.recordFailure(providerName, RuntimeException("API Timeout"))
        circuitBreaker.recordFailure(providerName, RuntimeException("Connection Refused"))
        circuitBreaker.recordFailure(providerName, RuntimeException("Server Error 500"))

        assertFalse("Circuit should be open after threshold failures", circuitBreaker.canExecute(providerName))
        assertEquals(CircuitState.OPEN, circuitBreaker.getState(providerName))

        // Reset
        circuitBreaker.reset(providerName)
        assertTrue(circuitBreaker.canExecute(providerName))
        assertEquals(CircuitState.CLOSED, circuitBreaker.getState(providerName))
    }

    @Test
    fun testAiProviderRouterPrioritizesGemini() {
        val chatPlan = router.determineRouting(AiTaskType.STUDENT_CONVERSATION)
        assertEquals("Gemini", chatPlan.primaryProvider)
        assertTrue("Fallback chain should contain NVIDIA, Teamo, OpenRouter, and Local",
            chatPlan.fallbackProviders.any { it.first == "NVIDIA" } &&
            chatPlan.fallbackProviders.any { it.first == "TeamoRouter" } &&
            chatPlan.fallbackProviders.any { it.first == "LocalFallback" }
        )

        val reasoningPlan = router.determineRouting(AiTaskType.COMPLEX_REASONING)
        assertEquals("Gemini", reasoningPlan.primaryProvider)
        assertEquals(GeminiModelRegistry.MODEL_PRO, reasoningPlan.primaryModel)

        val marathiPlan = router.determineRouting(AiTaskType.TRANSLATION_MARATHI)
        assertEquals("Gemini", marathiPlan.primaryProvider)
    }

    @Test
    fun testContextSanitizationAndPiiRedaction() {
        val dirtyInput = "My Aadhaar is 2345-6789-0123 and phone is 9876543210. What scholarships apply to Pune?"
        val result = sanitizer.sanitize(dirtyInput)

        assertFalse("Aadhaar must not be exposed", result.sanitizedText.contains("2345-6789-0123"))
        assertFalse("Phone number must not be exposed", result.sanitizedText.contains("9876543210"))
        assertTrue("Redacted text should mask sensitive details", result.sanitizedText.contains("[REDACTED_AADHAAR]") || result.sanitizedText.contains("[REDACTED_PHONE]"))
        assertTrue(result.redactedTypes.isNotEmpty())
    }

    @Test
    fun testGatewayOfflineFallbackResilience() = runBlocking {
        // Even when online providers fail or have no live network in local JVM test, gateway executes deterministically
        val resp = gatewayService.execute(
            studentId = "student_pune_test",
            prompt = "What are the MahaDBT scholarship deadlines for OBC students in Pune?",
            forceTaskType = AiTaskType.SCHOLARSHIP_MATCHING
        )

        assertNotNull(resp)
        assertTrue("Response text should be non-empty", resp.text.isNotBlank())
        assertTrue("Must have provider and model information", resp.providerName.isNotBlank())
        assertNotNull("Grounding metadata must be generated", resp.groundingMetadata)
    }

    @Test
    fun testPromptTemplatesGrounding() {
        val scholarshipPrompt = AiPromptTemplates.buildScholarshipAdvisorPrompt(
            studentContext = "Student in SPPU, OBC Category, Income ₹1,80,000",
            verifiedSchemes = listOf(
                Scholarship(
                    id = "mahadbt_ebc_01",
                    name = "Rajarshi Chhatrapati Shahu Maharaj Shikshan Shulkh Shishyavrutti Yojna (EBC)",
                    provider = "MahaDBT",
                    categoryTag = "Open / EBC / OBC",
                    matchPercentage = 95,
                    estimatedBenefit = "50% Tuition Fee Waiver",
                    deadline = "31-Aug-2026",
                    requiredDocuments = listOf("Income Certificate", "Domicile Certificate"),
                    whyYouMatch = listOf("Family income is below ₹8 Lakhs", "Maharashtra Domicile"),
                    description = "State Government fee waiver for higher education"
                )
            ),
            deterministicEligibilitySummary = "CONFIRMED: Eligible for 50% tuition waiver under EBC/OBC scheme.",
            userQuery = "Am I eligible for fee waiver?"
        )

        assertTrue(scholarshipPrompt.contains("Rajarshi Chhatrapati Shahu Maharaj"))
        assertTrue(scholarshipPrompt.contains("MahaDBT"))
        assertTrue(scholarshipPrompt.contains("Do not invent scholarships"))
        assertTrue(scholarshipPrompt.contains("Never request Aadhaar numbers"))

        val careerPrompt = AiPromptTemplates.buildCareerAdvisorPrompt(
            studentContext = "Final year B.Tech Computer Engineering",
            studentSkills = listOf("Linux", "Python", "SQL"),
            targetRole = "SOC Analyst",
            skillGaps = listOf("SIEM Tools", "Network Packet Analysis"),
            userQuery = "What should I prepare for Pune campus placements?"
        )

        assertTrue(careerPrompt.contains("SOC Analyst"))
        assertTrue(careerPrompt.contains("SIEM Tools"))
        assertTrue(careerPrompt.contains("Pune"))
    }
}
