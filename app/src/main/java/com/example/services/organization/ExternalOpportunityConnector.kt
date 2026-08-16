package com.example.services.organization

import com.example.data.models.*
import java.util.UUID

enum class ConnectorHealthStatus(val label: String, val colorHex: String) {
    HEALTHY("Healthy & In-Sync", "#2E7D32"),
    DEGRADED("Degraded (High Latency)", "#F57C00"),
    STALE("Stale Data (>7 Days)", "#E65100"),
    FAILING("Failing (Backoff Active)", "#D32F2F"),
    DISABLED("Disabled / Suspended", "#757575")
}

data class ConnectorSyncReport(
    val connectorId: String,
    val itemsDiscovered: Int,
    val itemsNormalized: Int,
    val itemsDeduplicated: Int,
    val itemsPublished: Int,
    val durationMs: Long,
    val success: Boolean,
    val errorMessage: String? = null
)

interface ExternalOpportunityConnector {
    val connectorId: String
    val sourceName: String
    val sourceType: OpportunitySourceType
    val defaultTrustLevel: OpportunityTrustLevel
    val authority: String
    val supportedCategories: List<OpportunityType>
    val supportedRegions: List<String>
    val syncFrequencyMinutes: Int
    val rateLimitRequestsPerMin: Int
    val termsComplianceStatus: String

    var healthStatus: ConnectorHealthStatus
    var lastSuccessfulSync: Long
    var lastFailure: Long?
    var consecutiveFailures: Int
    var averageLatencyMs: Long

    suspend fun discoverRawOpportunities(): List<RawExternalOpportunityPayload>
}

data class RawExternalOpportunityPayload(
    val rawId: String,
    val title: String,
    val organizationName: String,
    val description: String,
    val categoryString: String,
    val location: String,
    val district: String? = "Pune",
    val stipendOrSalary: String? = null,
    val deadlineDate: String? = null,
    val canonicalUrl: String,
    val applicationUrl: String,
    val rawRequirements: List<String> = emptyList(),
    val rawSkills: List<String> = emptyList(),
    val sourcePublishedDate: String? = null,
    val officialVerificationRef: String? = null
)

class OfficialCareerSiteConnector : ExternalOpportunityConnector {
    override val connectorId: String = "conn_official_careers"
    override val sourceName: String = "Verified Enterprise Career Portals"
    override val sourceType: OpportunitySourceType = OpportunitySourceType.OFFICIAL_COMPANY_SOURCE
    override val defaultTrustLevel: OpportunityTrustLevel = OpportunityTrustLevel.OFFICIAL_SOURCE
    override val authority: String = "Direct Enterprise ATS / Careers Page"
    override val supportedCategories: List<OpportunityType> = listOf(OpportunityType.JOB, OpportunityType.INTERNSHIP)
    override val supportedRegions: List<String> = listOf("Pune", "Mumbai", "Nagpur", "Nashik", "Chhatrapati Sambhajinagar", "Remote")
    override val syncFrequencyMinutes: Int = 180
    override val rateLimitRequestsPerMin: Int = 30
    override val termsComplianceStatus: String = "Compliant (Permitted Open Indexing / Approved Outbound Link)"

    override var healthStatus: ConnectorHealthStatus = ConnectorHealthStatus.HEALTHY
    override var lastSuccessfulSync: Long = System.currentTimeMillis() - 7200000L
    override var lastFailure: Long? = null
    override var consecutiveFailures: Int = 0
    override var averageLatencyMs: Long = 240L

    override suspend fun discoverRawOpportunities(): List<RawExternalOpportunityPayload> {
        return listOf(
            RawExternalOpportunityPayload(
                rawId = "tcs_cyber_intern_2026",
                title = "Cybersecurity Associate Trainee",
                organizationName = "Tata Consultancy Services (TCS Innovation Labs)",
                description = "Join our Pune Cyber Defense Centre for vulnerability assessment, penetration testing, and log analysis.",
                categoryString = "Internship",
                location = "Hinjawadi Phase 3, Pune",
                district = "Pune",
                stipendOrSalary = "₹28,000 / Month",
                deadlineDate = "2026-09-15",
                canonicalUrl = "https://www.tcs.com/careers/india/entry-level/cyber-trainee-pune",
                applicationUrl = "https://www.tcs.com/careers/india/entry-level/cyber-trainee-pune",
                rawRequirements = listOf("B.Sc CS / B.Tech (Final Year or 2025/2026 Graduate)", "Minimum 60% in aggregate"),
                rawSkills = listOf("Network Security", "Linux Administration", "Python", "OWASP Top 10"),
                sourcePublishedDate = "2026-08-10",
                officialVerificationRef = "CIN: L22210MH1995PLC084781"
            ),
            RawExternalOpportunityPayload(
                rawId = "persistent_cloud_trainee_2026",
                title = "Junior Cloud Infrastructure Engineer",
                organizationName = "Persistent Systems Ltd",
                description = "Work on hybrid AWS/Azure cloud environments, Terraform scripting, and CI/CD pipelines.",
                categoryString = "Full-Time Job",
                location = "Senapati Bapat Road, Pune",
                district = "Pune",
                stipendOrSalary = "₹4.8 - 6.5 LPA",
                deadlineDate = "2026-09-30",
                canonicalUrl = "https://careers.persistent.com/jobs/cloud-eng-pune-2026",
                applicationUrl = "https://careers.persistent.com/jobs/cloud-eng-pune-2026",
                rawRequirements = listOf("Graduate in Computer Science or IT", "Good understanding of Linux and Cloud basics"),
                rawSkills = listOf("Linux System Administration", "SQL & Relational Databases", "Docker & Containerization"),
                sourcePublishedDate = "2026-08-12",
                officialVerificationRef = "CIN: L72300PN1990PLC056696"
            )
        )
    }
}

class GovernmentEmploymentConnector : ExternalOpportunityConnector {
    override val connectorId: String = "conn_govt_employment"
    override val sourceName: String = "Maharashtra State Skill & Employment Portal (MSSDS / Rojgar)"
    override val sourceType: OpportunitySourceType = OpportunitySourceType.OFFICIAL_GOVERNMENT_SOURCE
    override val defaultTrustLevel: OpportunityTrustLevel = OpportunityTrustLevel.OFFICIAL_SOURCE
    override val authority: String = "Govt of Maharashtra Skill Development, Employment & Innovation Dept"
    override val supportedCategories: List<OpportunityType> = listOf(OpportunityType.GOVERNMENT_SCHEME, OpportunityType.EARN_AND_LEARN, OpportunityType.JOB)
    override val supportedRegions: List<String> = listOf("All 36 Districts of Maharashtra")
    override val syncFrequencyMinutes: Int = 360
    override val rateLimitRequestsPerMin: Int = 20
    override val termsComplianceStatus: String = "Official Open Data Gateway"

    override var healthStatus: ConnectorHealthStatus = ConnectorHealthStatus.HEALTHY
    override var lastSuccessfulSync: Long = System.currentTimeMillis() - 14400000L
    override var lastFailure: Long? = null
    override var consecutiveFailures: Int = 0
    override var averageLatencyMs: Long = 310L

    override suspend fun discoverRawOpportunities(): List<RawExternalOpportunityPayload> {
        return listOf(
            RawExternalOpportunityPayload(
                rawId = "maha_apprentice_pune_2026",
                title = "Maharashtra State Apprenticeship Scheme (Technical)",
                organizationName = "Directorate of Vocational Education & Training (DVET Maharashtra)",
                description = "Govt recognized technical on-the-job training with monthly direct benefit stipend for diploma and degree graduates.",
                categoryString = "Earn & Learn",
                location = "Shivajinagar, Pune & State-wide",
                district = "Pune",
                stipendOrSalary = "₹10,500 / Month + DBT Subvention",
                deadlineDate = "2026-10-10",
                canonicalUrl = "https://apprenticeship.mahaswayam.gov.in/pune-drive-2026",
                applicationUrl = "https://apprenticeship.mahaswayam.gov.in/pune-drive-2026",
                rawRequirements = listOf("Maharashtra Domicile Required", "Age 18-28 Years"),
                rawSkills = listOf("Linux System Administration", "SQL & Relational Databases"),
                sourcePublishedDate = "2026-08-01",
                officialVerificationRef = "DVET/MHA/APPR/2026-08"
            )
        )
    }
}

class UniversityCareerConnector : ExternalOpportunityConnector {
    override val connectorId: String = "conn_sppu_placement"
    override val sourceName: String = "SPPU Central Placement & Career Cell"
    override val sourceType: OpportunitySourceType = OpportunitySourceType.OFFICIAL_UNIVERSITY_SOURCE
    override val defaultTrustLevel: OpportunityTrustLevel = OpportunityTrustLevel.OFFICIAL_SOURCE
    override val authority: String = "Savitribai Phule Pune University"
    override val supportedCategories: List<OpportunityType> = listOf(OpportunityType.PLACEMENT, OpportunityType.INTERNSHIP, OpportunityType.COLLEGE_NOTICE)
    override val supportedRegions: List<String> = listOf("Pune", "Ahmednagar", "Nashik")
    override val syncFrequencyMinutes: Int = 240
    override val rateLimitRequestsPerMin: Int = 40
    override val termsComplianceStatus: String = "Authorized University Public Feed"

    override var healthStatus: ConnectorHealthStatus = ConnectorHealthStatus.HEALTHY
    override var lastSuccessfulSync: Long = System.currentTimeMillis() - 10800000L
    override var lastFailure: Long? = null
    override var consecutiveFailures: Int = 0
    override var averageLatencyMs: Long = 180L

    override suspend fun discoverRawOpportunities(): List<RawExternalOpportunityPayload> {
        return listOf(
            RawExternalOpportunityPayload(
                rawId = "sppu_pool_placement_2026",
                title = "SPPU Central Mega Placement Drive 2026",
                organizationName = "SPPU Training & Placement Cell",
                description = "Joint placement drive hosting 40+ leading IT, Manufacturing, and BFSI companies for affiliated college students.",
                categoryString = "Placement",
                location = "SPPU Main Campus, Ganeshkhind, Pune",
                district = "Pune",
                stipendOrSalary = "₹3.5 - 12 LPA CTC",
                deadlineDate = "2026-09-20",
                canonicalUrl = "http://unipune.ac.in/placement/drive2026.html",
                applicationUrl = "http://unipune.ac.in/placement/drive2026.html",
                rawRequirements = listOf("Current Final Year Students of SPPU Affiliated Colleges", "No active backlogs"),
                rawSkills = listOf("Python Programming", "SQL & Relational Databases", "Professional English & Technical Writing"),
                sourcePublishedDate = "2026-08-08",
                officialVerificationRef = "SPPU/TPC/CIRCULAR/2026/89"
            )
        )
    }
}

class ScholarshipFoundationConnector : ExternalOpportunityConnector {
    override val connectorId: String = "conn_scholarship_trusts"
    override val sourceName: String = "Verified Educational Foundations & CSR Trusts"
    override val sourceType: OpportunitySourceType = OpportunitySourceType.OFFICIAL_NGO_SOURCE
    override val defaultTrustLevel: OpportunityTrustLevel = OpportunityTrustLevel.OFFICIAL_SOURCE
    override val authority: String = "Ministry of Corporate Affairs CSR / Charity Commissioner Maharashtra"
    override val supportedCategories: List<OpportunityType> = listOf(OpportunityType.SCHOLARSHIP)
    override val supportedRegions: List<String> = listOf("Maharashtra")
    override val syncFrequencyMinutes: Int = 720
    override val rateLimitRequestsPerMin: Int = 15
    override val termsComplianceStatus: String = "Verified Trust & CSR Portal Index"

    override var healthStatus: ConnectorHealthStatus = ConnectorHealthStatus.HEALTHY
    override var lastSuccessfulSync: Long = System.currentTimeMillis() - 21600000L
    override var lastFailure: Long? = null
    override var consecutiveFailures: Int = 0
    override var averageLatencyMs: Long = 290L

    override suspend fun discoverRawOpportunities(): List<RawExternalOpportunityPayload> {
        return listOf(
            RawExternalOpportunityPayload(
                rawId = "lila_poonawalla_pg_2026",
                title = "Lila Poonawalla Foundation Post-Graduate Scholarship for Women",
                organizationName = "Lila Poonawalla Foundation",
                description = "Merit-cum-need financial grant and leadership training for meritorious female science and engineering students in Maharashtra.",
                categoryString = "Scholarship",
                location = "Pune, Amravati, Wardha, Nagpur",
                district = "Pune",
                stipendOrSalary = "Up to ₹60,000 / Year",
                deadlineDate = "2026-09-30",
                canonicalUrl = "https://www.lilapoonawallafoundation.com/scholarships-pune-2026",
                applicationUrl = "https://www.lilapoonawallafoundation.com/scholarships-pune-2026",
                rawRequirements = listOf("Female Students enrolled in PG or Final Year Degree", "Family income < ₹3,50,000/yr"),
                rawSkills = emptyList(),
                sourcePublishedDate = "2026-08-05",
                officialVerificationRef = "BPT Reg: E-1875(Pune) / 80G Certified"
            )
        )
    }
}
