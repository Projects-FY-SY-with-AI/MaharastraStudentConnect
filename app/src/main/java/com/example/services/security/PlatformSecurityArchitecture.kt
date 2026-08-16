package com.example.services.security

import com.example.data.models.*

/**
 * Phase 14: Centralized Platform Security Architecture
 * Defines Zero-Trust Client boundaries, Threat Matrix, and Authorization Rules.
 */
object PlatformSecurityArchitecture {

    val SYSTEM_THREAT_MODEL: List<ThreatModelEntry> = listOf(
        ThreatModelEntry(
            threatId = "THREAT_01_UNAUTHORIZED_DOC_ACCESS",
            threatCategory = "Broken Object Level Authorization (BOLA)",
            attackSurface = "Direct ID manipulation on Student Document Vault endpoints",
            impact = "Unauthorized disclosure of sensitive student income, domicile, and caste records",
            existingMitigation = "Basic user ID matching in client repositories",
            phase14Mitigation = "Server-enforced Supabase RLS policies + 5-minute signed URLs gated by explicit active UserConsentRecords",
            residualRisk = "Minimal — Compromised temporary signed URL valid for max 300s only."
        ),
        ThreatModelEntry(
            threatId = "THREAT_02_PAY_TO_APPLY_SCAM",
            threatCategory = "Fraud & Malicious Publisher Exploitation",
            attackSurface = "Unverified employers publishing job listings demanding registration or training fees",
            impact = "Financial fraud and extortion targeting vulnerable college graduates",
            existingMitigation = "Keyword sanitization in Phase 11/13 ingestion",
            phase14Mitigation = "OpportunityRiskAssessmentEngine with mandatory fee-demand quarantine, multi-signal scoring, and manual moderator queue",
            residualRisk = "Low — New obfuscated phrasing caught by heuristic review + immediate student reporting alerts."
        ),
        ThreatModelEntry(
            threatId = "THREAT_03_AI_PROMPT_INJECTION",
            threatCategory = "Prompt Injection & System Instruction Override",
            attackSurface = "Malicious text embedded within scraped external college circulars or job requirements",
            impact = "AI Assistant (Mitra) executing unauthorized system commands or leaking internal instructions",
            phase14Mitigation = "UntrustedContentBoundary separating instructions from ingested text, combined with AiContextPrivacyFilter data redaction",
            existingMitigation = "Basic prompt templating",
            residualRisk = "Very Low — Strict XML envelope isolation and zero secret inclusion."
        ),
        ThreatModelEntry(
            threatId = "THREAT_04_CLIENT_ROLE_MANIPULATION",
            threatCategory = "Privilege Escalation via Client Memory Tampering",
            attackSurface = "Tampering with local AuthUser.role or Room database records on rooted Android devices",
            impact = "Unauthorized attempt to access Platform Admin Dashboard or Organization Owner controls",
            existingMitigation = "UI tab hiding",
            phase14Mitigation = "Zero-Trust Client Architecture — all state mutations checked via AuthorizationPolicyEngine & Supabase JWT claims",
            residualRisk = "Zero on backend — Tampered client only modifies its own local UI before backend rejects the RPC."
        ),
        ThreatModelEntry(
            threatId = "THREAT_05_MASS_SPAM_AND_SCRAPING",
            threatCategory = "Rate Limit Exhaustion & Automated Abuse",
            attackSurface = "Rapid API bombardment on search, application submission, or messaging",
            impact = "Server degradation, denial of service, and student inbox spamming",
            existingMitigation = "Client-side debounce",
            phase14Mitigation = "Token-bucket RateLimiterEngine across 10 sensitive action categories with progressive cooldowns and abuse flagging",
            residualRisk = "Minimal — Distributed attacks throttled at Edge Function / Cloudflare layer."
        ),
        ThreatModelEntry(
            threatId = "THREAT_06_OFFLINE_CACHE_LEAKAGE",
            threatCategory = "Insecure Data Storage on Shared Android Devices",
            attackSurface = "Residual SQLite data remaining after student logout in college lab or cyber cafe",
            impact = "Subsequent student inspecting previous user's applications, notes, and profile",
            existingMitigation = "Manual state reset",
            phase14Mitigation = "Account-scoped clearUserScopedData() executing deterministic Room purges on logout, account switch, or deletion",
            residualRisk = "Low — OS-level sandbox protects private app directories."
        )
    )

    fun getTrustBoundaries(): List<SecurityTrustBoundary> = SecurityTrustBoundary.values().toList()
}
