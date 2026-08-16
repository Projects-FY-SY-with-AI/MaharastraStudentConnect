package com.example.testing

import com.example.data.models.*
import com.example.services.changes.DataChangeDetectorEngine
import com.example.services.changes.OpportunityChangeType
import com.example.services.deduplication.CrossSourceDeduplicator
import com.example.services.ingestion.*
import com.example.services.quality.DataQualityEngine
import com.example.services.security.DataSecuritySanitizer
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Comprehensive Phase 18 Integration Test Harness
 */
class Phase18IntegrationTestHarness {

    private lateinit var registry: ExternalDataConnectorRegistry

    @Before
    fun setup() {
        registry = ExternalDataConnectorRegistry()
    }

    @Test
    fun testGovernmentConnectorReturnsOfficialSchemesWithHighTrust() = runBlocking {
        val connector = GovernmentDataConnector()
        val result = connector.fetchData(ConnectorRequest(district = "Pune"))

        assertTrue("Government connector should succeed", result.isSuccess)
        assertTrue("Should return at least 3 official schemes", result.items.size >= 3)

        val ebc = result.items.firstOrNull { it.id.contains("ebc") }
        assertNotNull("EBC scheme must exist", ebc)
        assertEquals(OpportunityTrustLevel.OFFICIAL_SOURCE, ebc?.provenance?.trustLevel)
        assertTrue("Must contain MahaDBT portal link", ebc?.applicationUrl?.contains("mahadbt.maharashtra.gov.in") == true)
        assertTrue("Must have Domicile and Income eligibility requirements", ebc?.eligibility?.any { it.contains("Income") } == true)
    }

    @Test
    fun testUniversityConnectorFetchesNotices() = runBlocking {
        val connector = UniversityNoticeDataConnector()
        val result = connector.fetchData(ConnectorRequest())

        assertTrue("University connector should succeed", result.isSuccess)
        assertTrue("Should contain SPPU or Mumbai University notices", result.items.isNotEmpty())
        assertEquals(OpportunityFreshness.LIVE, connector.getFreshness())
    }

    @Test
    fun testScholarshipFoundationConnectorPipeline() = runBlocking {
        val connector = ScholarshipFoundationDataConnector()
        val result = connector.fetchData(ConnectorRequest())

        assertTrue(result.isSuccess)
        val lilaPoonawalla = result.items.firstOrNull { it.id.contains("lila_poonawalla") }
        assertNotNull("Lila Poonawalla scholarship must be present", lilaPoonawalla)
        assertEquals(OpportunitySourceType.OFFICIAL_NGO_SOURCE, lilaPoonawalla?.provenance?.sourceType)
    }

    @Test
    fun testCrossSourceDeduplicationMergesDuplicateListings() {
        val opp1 = UnifiedOpportunity(
            id = "opp_1",
            type = OpportunityType.INTERNSHIP,
            title = "Android Kotlin Developer Intern",
            description = "Develop modern Android apps using Kotlin and Compose.",
            source = "Sahyadri Mobile Systems",
            sourceAuthority = "Enterprise Direct Posting",
            verificationStatus = SourceVerificationStatus.VERIFIED,
            confidenceLevel = DataConfidence.HIGH,
            deadline = "2026-09-30",
            applicationUrl = "https://sahyadritech.co.in/apply",
            provenance = OpportunityProvenance(sourceName = "Company Portal", trustLevel = OpportunityTrustLevel.DIRECT_VERIFIED)
        )

        val opp2 = UnifiedOpportunity(
            id = "opp_2",
            type = OpportunityType.INTERNSHIP,
            title = "Android Kotlin Developer Intern",
            description = "Develop modern Android apps using Kotlin and Compose.",
            source = "Sahyadri Mobile Systems",
            sourceAuthority = "Campus Placement Cell",
            verificationStatus = SourceVerificationStatus.VERIFIED,
            confidenceLevel = DataConfidence.HIGH,
            deadline = "2026-09-30",
            applicationUrl = "https://sahyadritech.co.in/apply",
            provenance = OpportunityProvenance(sourceName = "Placement Board", trustLevel = OpportunityTrustLevel.VERIFIED_PARTNER)
        )

        val merged = CrossSourceDeduplicator.deduplicateAndMerge(listOf(opp1, opp2))
        assertEquals("Duplicate listings should be merged into 1 canonical item", 1, merged.size)
        assertTrue("Merged item should mention additional partner sources in match reasons",
            merged.first().matchReasons.any { it.contains("Also verified on 1 additional partner source") })
    }

    @Test
    fun testDataQualityEngineComputesAccurateTrustScore() {
        val opportunity = UnifiedOpportunity(
            id = "gov_test_01",
            type = OpportunityType.SCHOLARSHIP,
            title = "State Merit Scholarship for Higher Education",
            description = "Government scheme providing annual financial assistance to top meritorious undergraduate students.",
            source = "Directorate of Higher Education, Maharashtra",
            sourceAuthority = "Official Government Portal",
            verificationStatus = SourceVerificationStatus.VERIFIED,
            confidenceLevel = DataConfidence.HIGH,
            deadline = "31 Oct 2026",
            estimatedBenefit = "₹10,000 / Year",
            eligibility = listOf("Minimum 80% in 12th standard", "Maharashtra Domicile"),
            applicationUrl = "https://mahadbt.maharashtra.gov.in/scheme",
            provenance = OpportunityProvenance(
                sourceName = "MahaDBT",
                sourceType = OpportunitySourceType.OFFICIAL_GOVERNMENT_SOURCE,
                sourceUrl = "https://mahadbt.maharashtra.gov.in",
                trustLevel = OpportunityTrustLevel.OFFICIAL_SOURCE,
                freshnessStatus = OpportunityFreshnessStatus.FRESH
            )
        )

        val audit = DataQualityEngine.evaluateOpportunityQuality(opportunity)
        assertTrue("High authority government scheme should score >= 90", audit.score >= 90)
        assertTrue("Audit should evaluate as trustworthy", audit.isTrustworthy)
        assertEquals("A+ (Official & Highly Verified)", audit.grade)
    }

    @Test
    fun testDataChangeDetectorIdentifiesDeadlineExtensionAndFingerprint() {
        val original = UnifiedOpportunity(
            id = "opp_test_change",
            type = OpportunityType.SCHOLARSHIP,
            title = "Pre-Matric Scholarship",
            description = "Financial assistance for pre-matric students.",
            source = "Social Justice Dept",
            sourceAuthority = "Official Government",
            verificationStatus = SourceVerificationStatus.VERIFIED,
            confidenceLevel = DataConfidence.HIGH,
            deadline = "15 Sep 2026",
            estimatedBenefit = "₹5,000 / Year",
            provenance = OpportunityProvenance(sourceName = "MahaDBT")
        )

        val updated = original.copy(
            deadline = "31 Oct 2026"
        )

        val fp1 = DataChangeDetectorEngine.computeOpportunityFingerprint(original)
        val fp2 = DataChangeDetectorEngine.computeOpportunityFingerprint(updated)
        assertNotEquals("Fingerprints must differ when deadline changes", fp1, fp2)

        val events = DataChangeDetectorEngine.detectChanges(original, updated)
        assertEquals("Should detect 1 change event", 1, events.size)
        assertEquals(OpportunityChangeType.DEADLINE_EXTENDED, events.first().changeType)
        assertEquals("15 Sep 2026", events.first().oldValue)
        assertEquals("31 Oct 2026", events.first().newValue)
    }

    @Test
    fun testScamDetectionSanitizerBlocksPayToApplyListings() {
        val scamOpportunity = UnifiedOpportunity(
            id = "scam_job_01",
            type = OpportunityType.PART_TIME_JOB,
            title = "Easy Typing Job - Earn ₹40,000/mo",
            description = "Simple copy paste work. Pay ₹999 registration fee to receive starter kit.",
            source = "QuickEarn Freelance Hub",
            sourceAuthority = "External Post",
            verificationStatus = SourceVerificationStatus.UNVERIFIED,
            confidenceLevel = DataConfidence.LOW,
            provenance = OpportunityProvenance(sourceName = "QuickEarn", trustLevel = OpportunityTrustLevel.COMMUNITY_REPORTED)
        )

        val sanitized = DataSecuritySanitizer.sanitizeOpportunity(scamOpportunity)
        assertEquals("Scam listings must be quarantined as RESTRICTED", OpportunityTrustLevel.RESTRICTED, sanitized.provenance.trustLevel)
        assertEquals("Verification status must be flagged as UNVERIFIED", SourceVerificationStatus.UNVERIFIED, sanitized.verificationStatus)
        assertTrue("Warning notice must be attached", sanitized.provenance.verificationExplanation.contains("Scam Risk Detected") || sanitized.provenance.verificationExplanation.contains("Payment Demand Blocked"))
    }
}
