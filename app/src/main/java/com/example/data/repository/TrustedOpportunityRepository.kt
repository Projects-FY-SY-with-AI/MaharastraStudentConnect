package com.example.data.repository

import android.content.Context
import com.example.data.local.MaharashtraStudentDatabase
import com.example.data.models.*
import com.example.services.organization.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class TrustedOpportunityRepository(
    private val context: Context? = null,
    val discoveryEngine: ExternalOpportunityDiscoveryEngine = ExternalOpportunityDiscoveryEngine(),
    val interviewEngine: InterviewSchedulingEngine = InterviewSchedulingEngine(),
    val messagingEngine: ApplicationMessagingEngine = ApplicationMessagingEngine(),
    val riskEngine: OpportunityRiskEngine = OpportunityRiskEngine(),
    val moderationEngine: ContentModerationEngine = ContentModerationEngine(),
    val healthMonitor: PlatformHealthMonitor = PlatformHealthMonitor()
) {
    private val scope = CoroutineScope(Dispatchers.IO)
    private val db: MaharashtraStudentDatabase? = context?.let { MaharashtraStudentDatabase.getInstance(it) }

    private val _allOpportunities = MutableStateFlow<List<UnifiedOpportunity>>(emptyList())
    val allOpportunities: StateFlow<List<UnifiedOpportunity>> = _allOpportunities.asStateFlow()

    private val _studentSafetyReports = MutableStateFlow<List<StudentSafetyReport>>(
        listOf(
            StudentSafetyReport(
                id = "rep_01",
                reporterStudentId = "std_pune_01",
                targetType = "OPPORTUNITY",
                targetId = "fake_opp_99",
                targetName = "Work From Home Data Entry (₹50,000/month)",
                reason = "Asked for ₹1,500 security deposit on WhatsApp.",
                details = "Employer sent a QR code demanding application kit fees.",
                status = "RESOLVED"
            )
        )
    )
    val studentSafetyReports: StateFlow<List<StudentSafetyReport>> = _studentSafetyReports.asStateFlow()

    private val _blockedOrganizations = MutableStateFlow<List<BlockedEntity>>(emptyList())
    val blockedOrganizations: StateFlow<List<BlockedEntity>> = _blockedOrganizations.asStateFlow()

    private val _sharedDocuments = MutableStateFlow<List<SharedApplicationDocument>>(
        listOf(
            SharedApplicationDocument(
                id = "shared_doc_01",
                applicationId = "app_cyber_01",
                studentId = "std_pune_01",
                organizationId = "org_tcs",
                organizationName = "TCS Innovation Labs Pune",
                opportunityTitle = "Cybersecurity Associate Trainee",
                documentId = "doc_resume_01",
                documentName = "Rohan_Deshmukh_Resume_2026.pdf",
                documentType = "Resume / CV",
                purpose = "Direct application screening for Cybersecurity Trainee position.",
                isConsentGranted = true
            )
        )
    )
    val sharedDocuments: StateFlow<List<SharedApplicationDocument>> = _sharedDocuments.asStateFlow()

    private val _contentAppeals = MutableStateFlow<List<ContentAppeal>>(
        listOf(
            ContentAppeal(
                id = "app_01",
                organizationId = "org_persistent",
                organizationName = "Persistent Systems Ltd",
                targetId = "opp_persistent_01",
                appealType = AppealType.CONTENT_REJECTION,
                reason = "Our entry-level cloud listing had an outdated application link which has now been updated to official career portal.",
                supportingEvidence = "Link verified with DNS CNAME records careers.persistent.com",
                status = AppealStatus.UNDER_REVIEW
            )
        )
    )
    val contentAppeals: StateFlow<List<ContentAppeal>> = _contentAppeals.asStateFlow()

    private val _securityEvents = MutableStateFlow<List<SecurityEvent>>(
        listOf(
            SecurityEvent(
                id = "sec_01",
                eventType = "CONNECTOR_SYNC",
                actorUserId = "system_scheduler",
                actorRole = "SYSTEM",
                targetResource = "conn_official_careers",
                severity = SecuritySeverity.INFO,
                details = "Synchronized 14 listings from TCS, Persistent, and Infosys official portals."
            ),
            SecurityEvent(
                id = "sec_02",
                eventType = "RESTRICTION_ENFORCED",
                actorUserId = "auto_guard",
                actorRole = "SYSTEM",
                targetResource = "fake_opp_99",
                severity = SecuritySeverity.HIGH,
                details = "Listing automatically restricted: detected payment demand signal ('security deposit')."
            )
        )
    )
    val securityEvents: StateFlow<List<SecurityEvent>> = _securityEvents.asStateFlow()

    init {
        scope.launch {
            syncInitialOpportunities()
        }
    }

    suspend fun syncInitialOpportunities() {
        val directOpportunities = listOf(
            UnifiedOpportunity(
                id = "opp_direct_tcs",
                type = OpportunityType.INTERNSHIP,
                title = "Cybersecurity & Cloud Security Intern",
                description = "6-month paid industrial internship on enterprise SIEM, cloud infrastructure hardening, and automated threat analysis.",
                source = "TCS Innovation Labs Pune",
                sourceAuthority = "Enterprise Recruiter Portal",
                verificationStatus = SourceVerificationStatus.VERIFIED,
                confidenceLevel = DataConfidence.HIGH,
                publishedAt = "2026-08-11",
                deadline = "2026-09-25",
                location = "Hinjawadi, Pune",
                district = "Pune",
                taluka = "Mulshi",
                requiredSkills = listOf("Network Security", "Linux Administration", "Python Programming"),
                eligibility = listOf("B.Sc CS / B.Tech (Final Year)", "Minimum 60% aggregate"),
                actionRequired = "Submit in-app application with consented resume",
                applicationUrl = "https://www.tcs.com/careers/india/entry-level",
                relevanceScore = 94,
                priorityScore = 88,
                urgencyScore = 65,
                priorityLevel = UnifiedPriorityLevel.CRITICAL,
                estimatedBenefit = "₹28,000 / Month",
                provenance = OpportunityProvenance(
                    sourceName = "Direct Verified Employer",
                    sourceType = OpportunitySourceType.DIRECT_PLATFORM_POST,
                    organizationName = "TCS Innovation Labs Pune",
                    trustLevel = OpportunityTrustLevel.DIRECT_VERIFIED,
                    sourceConfidence = 99,
                    applicationDestination = "In-App Direct Apply",
                    applicationDestinationType = ApplicationDestinationType.IN_APP_APPLICATION,
                    verificationExplanation = "Posted directly by authenticated TCS Campus Recruitment Manager."
                ),
                riskAssessment = OpportunityRiskAssessment(
                    opportunityId = "opp_direct_tcs",
                    riskLevel = OpportunityRiskLevel.SAFE,
                    riskScore = 0,
                    explanation = "Enterprise identity confirmed with corporate domain and GSTIN."
                )
            ),
            UnifiedOpportunity(
                id = "opp_direct_sppu_earn",
                type = OpportunityType.EARN_AND_LEARN,
                title = "SPPU Karmaveer Bhaurao Patil Earn & Learn Scheme",
                description = "Campus library digitization, technical lab assistance, and administrative record indexing for enrolled university students.",
                source = "Savitribai Phule Pune University",
                sourceAuthority = "SPPU Student Development Board",
                verificationStatus = SourceVerificationStatus.VERIFIED,
                confidenceLevel = DataConfidence.HIGH,
                publishedAt = "2026-08-01",
                deadline = "2026-10-15",
                location = "SPPU Campus, Pune",
                district = "Pune",
                taluka = "Pune City",
                requiredSkills = listOf("Basic Computer Literacy", "Data Entry", "Marathi Drafting"),
                eligibility = listOf("Enrolled regular student of SPPU or affiliated college", "Family income under ₹2,00,000/yr"),
                actionRequired = "Submit form through College Student Development Officer (SDO)",
                applicationUrl = "http://unipune.ac.in/earn-and-learn",
                relevanceScore = 91,
                priorityScore = 85,
                urgencyScore = 40,
                priorityLevel = UnifiedPriorityLevel.HIGH,
                estimatedBenefit = "₹75 / Hour (Up to ₹4,500 / Month)",
                provenance = OpportunityProvenance(
                    sourceName = "SPPU Board of Student Development",
                    sourceType = OpportunitySourceType.OFFICIAL_UNIVERSITY_SOURCE,
                    organizationName = "Savitribai Phule Pune University",
                    trustLevel = OpportunityTrustLevel.OFFICIAL_SOURCE,
                    sourceConfidence = 100,
                    applicationDestination = "College SDO Desk / SPPU Portal",
                    applicationDestinationType = ApplicationDestinationType.OFFICIAL_EXTERNAL_APPLICATION,
                    verificationExplanation = "Official state university statutory scheme."
                )
            ),
            UnifiedOpportunity(
                id = "opp_direct_lila_poonawalla",
                type = OpportunityType.SCHOLARSHIP,
                title = "Lila Poonawalla Foundation Merit-cum-Need Scholarship",
                description = "Financial assistance, career mentoring, and soft-skills workshop series for undergraduate women studying Science & Engineering.",
                source = "Lila Poonawalla Foundation",
                sourceAuthority = "Registered Public Charitable Trust (80G Certified)",
                verificationStatus = SourceVerificationStatus.VERIFIED,
                confidenceLevel = DataConfidence.HIGH,
                publishedAt = "2026-08-05",
                deadline = "2026-09-30",
                location = "Pune, Wardha, Amravati",
                district = "Pune",
                taluka = "Pune City",
                requiredSkills = emptyList(),
                eligibility = listOf("Female student in 1st/2nd year Degree", "Family annual income < ₹3,50,000", "Minimum 65% in 12th/Diploma"),
                actionRequired = "Apply on official trust portal with income and marksheet proofs",
                applicationUrl = "https://www.lilapoonawallafoundation.com",
                relevanceScore = 95,
                priorityScore = 92,
                urgencyScore = 70,
                priorityLevel = UnifiedPriorityLevel.CRITICAL,
                estimatedBenefit = "₹60,000 / Academic Year",
                provenance = OpportunityProvenance(
                    sourceName = "Lila Poonawalla Foundation",
                    sourceType = OpportunitySourceType.OFFICIAL_NGO_SOURCE,
                    organizationName = "Lila Poonawalla Foundation",
                    trustLevel = OpportunityTrustLevel.OFFICIAL_SOURCE,
                    sourceConfidence = 98,
                    applicationDestination = "Official Foundation Portal",
                    applicationDestinationType = ApplicationDestinationType.OFFICIAL_EXTERNAL_APPLICATION,
                    verificationExplanation = "Audited trust with 25+ years of verified philanthropic history."
                )
            )
        )

        val connectorDiscovered = discoveryEngine.runDiscoveryPipeline(directOpportunities)
        _allOpportunities.value = directOpportunities + connectorDiscovered
    }

    fun submitSafetyReport(
        reporterStudentId: String,
        targetType: String,
        targetId: String,
        targetName: String,
        reason: String,
        details: String
    ): StudentSafetyReport {
        val report = StudentSafetyReport(
            id = UUID.randomUUID().toString(),
            reporterStudentId = reporterStudentId,
            targetType = targetType,
            targetId = targetId,
            targetName = targetName,
            reason = reason,
            details = details,
            status = "SUBMITTED"
        )
        _studentSafetyReports.value = listOf(report) + _studentSafetyReports.value
        recordSecurityEvent("REPORT_SUBMITTED", reporterStudentId, "STUDENT", targetId, SecuritySeverity.MEDIUM, "Report submitted: $reason")
        return report
    }

    fun blockOrganization(studentId: String, orgId: String, orgName: String, reason: String) {
        val blocked = BlockedEntity(
            id = UUID.randomUUID().toString(),
            studentId = studentId,
            blockedOrganizationId = orgId,
            organizationName = orgName,
            reason = reason
        )
        _blockedOrganizations.value = _blockedOrganizations.value + blocked
        recordSecurityEvent("ORGANIZATION_BLOCKED", studentId, "STUDENT", orgId, SecuritySeverity.LOW, "Student blocked $orgName")
    }

    fun unblockOrganization(blockedId: String) {
        _blockedOrganizations.value = _blockedOrganizations.value.filter { it.id != blockedId }
    }

    fun revokeDocumentConsent(sharedDocId: String) {
        _sharedDocuments.value = _sharedDocuments.value.map {
            if (it.id == sharedDocId) it.copy(isConsentGranted = false, revokedAt = System.currentTimeMillis()) else it
        }
        recordSecurityEvent("DOCUMENT_CONSENT_REVOKED", "student", "STUDENT", sharedDocId, SecuritySeverity.INFO, "Consent revoked for document access.")
    }

    fun submitAppeal(
        orgId: String,
        orgName: String,
        targetId: String,
        appealType: AppealType,
        reason: String,
        evidence: String
    ): ContentAppeal {
        val appeal = ContentAppeal(
            id = UUID.randomUUID().toString(),
            organizationId = orgId,
            organizationName = orgName,
            targetId = targetId,
            appealType = appealType,
            reason = reason,
            supportingEvidence = evidence,
            status = AppealStatus.SUBMITTED
        )
        _contentAppeals.value = listOf(appeal) + _contentAppeals.value
        recordSecurityEvent("APPEAL_SUBMITTED", orgId, "ORGANIZATION", targetId, SecuritySeverity.MEDIUM, "Appeal submitted: $reason")
        return appeal
    }

    fun recordSecurityEvent(
        eventType: String,
        actorUserId: String,
        actorRole: String,
        targetResource: String,
        severity: SecuritySeverity,
        details: String
    ) {
        val event = SecurityEvent(
            id = UUID.randomUUID().toString(),
            eventType = eventType,
            actorUserId = actorUserId,
            actorRole = actorRole,
            targetResource = targetResource,
            severity = severity,
            details = details
        )
        _securityEvents.value = listOf(event) + _securityEvents.value.take(49)
    }

    fun searchOpportunities(
        query: String,
        selectedTrustLevels: Set<OpportunityTrustLevel> = emptySet(),
        selectedTypes: Set<OpportunityType> = emptySet(),
        maxRiskLevel: OpportunityRiskLevel = OpportunityRiskLevel.CAUTION,
        district: String? = null
    ): List<UnifiedOpportunity> {
        val q = query.trim().lowercase()
        return _allOpportunities.value.filter { opp ->
            val matchesQuery = q.isEmpty() ||
                    opp.title.lowercase().contains(q) ||
                    opp.source.lowercase().contains(q) ||
                    opp.description.lowercase().contains(q) ||
                    opp.requiredSkills.any { it.lowercase().contains(q) }

            val matchesTrust = selectedTrustLevels.isEmpty() || selectedTrustLevels.contains(opp.provenance.trustLevel)
            val matchesType = selectedTypes.isEmpty() || selectedTypes.contains(opp.type)
            val matchesDistrict = district.isNullOrBlank() || opp.district.equals(district, ignoreCase = true) || opp.location.contains(district, ignoreCase = true)
            val matchesRisk = opp.riskAssessment.riskLevel.ordinal <= maxRiskLevel.ordinal

            matchesQuery && matchesTrust && matchesType && matchesDistrict && matchesRisk
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: TrustedOpportunityRepository? = null

        fun getInstance(context: Context? = null): TrustedOpportunityRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = TrustedOpportunityRepository(context)
                INSTANCE = instance
                instance
            }
        }
    }
}
