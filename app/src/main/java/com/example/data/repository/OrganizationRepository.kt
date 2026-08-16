package com.example.data.repository

import com.example.data.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class OrganizationRepository {

    private val _organizations = MutableStateFlow<List<Organization>>(
        listOf(
            Organization(
                id = "org_fergusson",
                organizationName = "Fergusson College (Autonomous)",
                legalName = "Deccan Education Society's Fergusson College",
                organizationType = OrganizationType.COLLEGE,
                description = "Premier autonomous institution affiliated with SPPU offering UG & PG research programs, campus Earn & Learn positions, and department projects.",
                officialWebsite = "https://fergusson.edu",
                officialEmail = "principal@fergusson.edu",
                officialPhone = "+91 20 6765 6000",
                address = "FC Road, Shivajinagar",
                district = "Pune",
                city = "Pune",
                pincode = "411004",
                verificationStatus = OrganizationVerificationStatus.OFFICIALLY_VERIFIED,
                verificationLevel = VerificationLevel.GOVERNMENT_AFFILIATED,
                verificationSource = "Directorate of Higher Education, Pune Division",
                verifiedAt = "2026-01-10",
                linkedCollegeId = "col_1",
                activeOpportunityCount = 3,
                totalHiresCount = 148,
                studentRating = 4.9
            ),
            Organization(
                id = "org_coep",
                organizationName = "COEP Technological University",
                legalName = "COEP Technological University, Pune",
                organizationType = OrganizationType.UNIVERSITY,
                description = "Unitary Public University established in 1854. Focuses on advanced engineering, cybersecurity incubation, and state-funded technical hackathons.",
                officialWebsite = "https://coeptech.ac.in",
                officialEmail = "registrar@coeptech.ac.in",
                officialPhone = "+91 20 2550 7000",
                address = "Wellesely Road, Shivajinagar",
                district = "Pune",
                city = "Pune",
                pincode = "411005",
                verificationStatus = OrganizationVerificationStatus.OFFICIALLY_VERIFIED,
                verificationLevel = VerificationLevel.GOVERNMENT_AFFILIATED,
                verificationSource = "State Public University Act, Government of Maharashtra",
                verifiedAt = "2026-01-05",
                linkedCollegeId = "col_2",
                activeOpportunityCount = 4,
                totalHiresCount = 320,
                studentRating = 4.9
            ),
            Organization(
                id = "org_cybershield",
                organizationName = "CyberShield Solutions India",
                legalName = "CyberShield Defense Infotech Pvt Ltd",
                organizationType = OrganizationType.COMPANY,
                description = "Leading enterprise cybersecurity and SOC operations provider in Pune IT Corridor. Sponsors student internships, capture-the-flag competitions, and Linux security tracks.",
                officialWebsite = "https://cybershield.in",
                officialEmail = "campus@cybershield.in",
                officialPhone = "+91 20 4860 1200",
                address = "EON Free Zone, Kharadi",
                district = "Pune",
                city = "Pune",
                pincode = "411014",
                verificationStatus = OrganizationVerificationStatus.OFFICIALLY_VERIFIED,
                verificationLevel = VerificationLevel.PLATFORM_VERIFIED,
                verificationSource = "Ministry of Corporate Affairs (MCA) & Domain Audit",
                verifiedAt = "2026-02-01",
                activeOpportunityCount = 2,
                totalHiresCount = 56,
                studentRating = 4.8
            ),
            Organization(
                id = "org_lila_poonawalla",
                organizationName = "Lila Poonawalla Foundation (LPF)",
                legalName = "Lila Poonawalla Public Charitable Trust",
                organizationType = OrganizationType.SCHOLARSHIP_FOUNDATION,
                description = "Pioneering philanthropic foundation supporting female students across Pune, Amravati, and Wardha with full higher education scholarships and leadership workshops.",
                officialWebsite = "https://lilapoonawallafoundation.com",
                officialEmail = "scholarship@lilapoonawallafoundation.com",
                officialPhone = "+91 20 2729 0410",
                address = "Bhosale Nagar, Ganeshkhind Road",
                district = "Pune",
                city = "Pune",
                pincode = "411007",
                verificationStatus = OrganizationVerificationStatus.OFFICIALLY_VERIFIED,
                verificationLevel = VerificationLevel.OFFICIAL_SOURCE_VERIFIED,
                verificationSource = "Charity Commissioner Maharashtra Registration #F-14280",
                verifiedAt = "2026-01-20",
                activeOpportunityCount = 2,
                totalHiresCount = 1200,
                studentRating = 4.9
            ),
            Organization(
                id = "org_persistent_foundation",
                organizationName = "Persistent Foundation",
                legalName = "Persistent Systems CSR Trust",
                organizationType = OrganizationType.NGO,
                description = "Social development arm of Persistent Systems empowering underprivileged students in computer science, girls in tech, and healthcare initiatives.",
                officialWebsite = "https://persistentfoundation.org",
                officialEmail = "csr@persistent.com",
                officialPhone = "+91 20 6703 0000",
                address = "Bhageerath, Senapati Bapat Road",
                district = "Pune",
                city = "Pune",
                pincode = "411016",
                verificationStatus = OrganizationVerificationStatus.OFFICIALLY_VERIFIED,
                verificationLevel = VerificationLevel.PLATFORM_VERIFIED,
                verificationSource = "Charity Commissioner & MCA CSR Registry",
                verifiedAt = "2026-02-10",
                activeOpportunityCount = 1,
                totalHiresCount = 450,
                studentRating = 4.8
            ),
            Organization(
                id = "org_pmc_smartcity",
                organizationName = "Pune Smart City Development Corp",
                legalName = "Pune Municipal Corporation Special Purpose Vehicle",
                organizationType = OrganizationType.GOVERNMENT_BODY,
                description = "City administrative authority managing smart transit, GIS ward mapping, public Wi-Fi telemetry, and student weekend survey programs.",
                officialWebsite = "https://punesmartcity.in",
                officialEmail = "contact@punesmartcity.in",
                officialPhone = "+91 20 2550 1000",
                address = "PMC Main Building, Shivajinagar",
                district = "Pune",
                city = "Pune",
                pincode = "411005",
                verificationStatus = OrganizationVerificationStatus.OFFICIALLY_VERIFIED,
                verificationLevel = VerificationLevel.GOVERNMENT_AFFILIATED,
                verificationSource = "Urban Development Department, Govt of Maharashtra",
                verifiedAt = "2026-01-01",
                activeOpportunityCount = 2,
                totalHiresCount = 210,
                studentRating = 4.7
            )
        )
    )
    val organizations: StateFlow<List<Organization>> = _organizations.asStateFlow()

    private val _applicationsInbox = MutableStateFlow<List<OrganizationApplicationItem>>(
        listOf(
            OrganizationApplicationItem(
                id = "app_inbox_1",
                opportunityId = "opp_1",
                opportunityTitle = "Computer Lab & Network Assistant",
                opportunityType = OpportunityType.EARN_AND_LEARN,
                studentId = "stu_rahul_01",
                applicantName = "Rahul Shinde",
                applicantEmail = "rahul.shinde@student.unipune.ac.in",
                applicantPhone = "+91 98234 56789",
                educationSummary = "B.Sc. Computer Science (Semester 2) • Fergusson College",
                studentDistrict = "Pune",
                matchPercentage = 94,
                resumeTitle = "Rahul_Shinde_CS_Resume.pdf",
                resumeSummary = "Strong skills in Linux terminal, Python scripts, and TCP/IP network troubleshooting.",
                sharedVaultDocumentNames = listOf("MahaDBT Domicile Certificate", "Class 12 Marksheet"),
                applicationNotes = "Available for afternoon shifts (12 hrs/week). Previous lab volunteer experience.",
                status = ApplicationJourneyStatus.INTERVIEW,
                appliedAt = System.currentTimeMillis() - 172800000L
            ),
            OrganizationApplicationItem(
                id = "app_inbox_2",
                opportunityId = "opp_2",
                opportunityTitle = "Cybersecurity Operations Junior Intern",
                opportunityType = OpportunityType.INTERNSHIP,
                studentId = "stu_pooja_02",
                applicantName = "Pooja Patil",
                applicantEmail = "pooja.patil@engg.sppu.ac.in",
                applicantPhone = "+91 94220 11223",
                educationSummary = "B.Tech Computer Engineering (Year 3) • SPPU Campus",
                studentDistrict = "Pune",
                matchPercentage = 96,
                resumeTitle = "Pooja_Patil_SOC_Intern.pdf",
                resumeSummary = "Hands-on experience with Wireshark packet capture, Nmap, and TryHackMe top 10% ranking.",
                sharedVaultDocumentNames = listOf("Bonafide Certificate", "Income Certificate"),
                applicationNotes = "Seeking 3-month summer hybrid internship in network threat monitoring.",
                status = ApplicationJourneyStatus.UNDER_REVIEW,
                appliedAt = System.currentTimeMillis() - 86400000L
            ),
            OrganizationApplicationItem(
                id = "app_inbox_3",
                opportunityId = "opp_1",
                opportunityTitle = "Computer Lab & Network Assistant",
                opportunityType = OpportunityType.EARN_AND_LEARN,
                studentId = "stu_amit_03",
                applicantName = "Amit Deshmukh",
                applicantEmail = "amit.deshmukh@gmail.com",
                educationSummary = "BCA (Year 1) • Modern College, Pune",
                studentDistrict = "Pune",
                matchPercentage = 88,
                resumeTitle = "Amit_Deshmukh_Resume.pdf",
                resumeSummary = "PC hardware assembly, OS installation, and basic networking.",
                sharedVaultDocumentNames = listOf("College ID Card"),
                status = ApplicationJourneyStatus.SUBMITTED,
                appliedAt = System.currentTimeMillis() - 43200000L
            )
        )
    )
    val applicationsInbox: StateFlow<List<OrganizationApplicationItem>> = _applicationsInbox.asStateFlow()

    private val _teamMembers = MutableStateFlow<List<OrganizationMember>>(
        listOf(
            OrganizationMember(
                id = "mem_1",
                organizationId = "org_fergusson",
                userId = "user_prof_kulkarni",
                userName = "Dr. S. Kulkarni",
                userEmail = "hod.cs@fergusson.edu",
                role = OrganizationRole.OWNER,
                joinedAt = System.currentTimeMillis() - 8640000000L
            ),
            OrganizationMember(
                id = "mem_2",
                organizationId = "org_fergusson",
                userId = "user_lab_admin",
                userName = "Prof. Anjali More",
                userEmail = "labadmin.cs@fergusson.edu",
                role = OrganizationRole.RECRUITER,
                joinedAt = System.currentTimeMillis() - 4320000000L
            ),
            OrganizationMember(
                id = "mem_3",
                organizationId = "org_fergusson",
                userId = "user_placement_officer",
                userName = "Vijay Patil",
                userEmail = "placement@fergusson.edu",
                role = OrganizationRole.PUBLISHER,
                joinedAt = System.currentTimeMillis() - 2160000000L
            )
        )
    )
    val teamMembers: StateFlow<List<OrganizationMember>> = _teamMembers.asStateFlow()

    private val _auditLogs = MutableStateFlow<List<OrganizationAuditLog>>(
        listOf(
            OrganizationAuditLog(
                organizationId = "org_fergusson",
                actorUserId = "user_prof_kulkarni",
                actorName = "Dr. S. Kulkarni",
                actionType = "OPPORTUNITY_PUBLISHED",
                targetResource = "Computer Lab & Network Assistant",
                details = "Published 12 Earn & Learn vacancies for Semester 2 students.",
                timestamp = System.currentTimeMillis() - 259200000L
            ),
            OrganizationAuditLog(
                organizationId = "org_fergusson",
                actorUserId = "user_lab_admin",
                actorName = "Prof. Anjali More",
                actionType = "APPLICATION_STATUS_UPDATED",
                targetResource = "Application #app_inbox_1 (Rahul Shinde)",
                details = "Candidate status updated to INTERVIEW scheduled for 2026-08-28.",
                timestamp = System.currentTimeMillis() - 86400000L
            )
        )
    )
    val auditLogs: StateFlow<List<OrganizationAuditLog>> = _auditLogs.asStateFlow()

    private val _contentReports = MutableStateFlow<List<ContentReport>>(emptyList())
    val contentReports: StateFlow<List<ContentReport>> = _contentReports.asStateFlow()

    private val _drafts = MutableStateFlow<List<Opportunity>>(emptyList())
    val drafts: StateFlow<List<Opportunity>> = _drafts.asStateFlow()

    fun getOrganizations(): List<Organization> = _organizations.value

    fun getApplications(orgId: String? = null): List<OrganizationApplicationItem> {
        return if (orgId.isNullOrBlank()) {
            _applicationsInbox.value
        } else {
            _applicationsInbox.value.filter { it.organizationId == orgId || it.organizationId.isEmpty() }
        }
    }

    fun getMembers(orgId: String? = null): List<OrganizationMember> {
        return if (orgId.isNullOrBlank()) {
            _teamMembers.value
        } else {
            _teamMembers.value.filter { it.organizationId == orgId }
        }
    }

    fun getAuditLogs(orgId: String? = null): List<OrganizationAuditLog> {
        return if (orgId.isNullOrBlank()) {
            _auditLogs.value
        } else {
            _auditLogs.value.filter { it.organizationId == orgId }
        }
    }

    fun getDrafts(orgId: String? = null): List<Opportunity> {
        return _drafts.value
    }

    fun saveDraft(draft: Opportunity) {
        _drafts.value = listOf(draft) + _drafts.value
    }

    fun submitApplication(app: OrganizationApplicationItem) {
        _applicationsInbox.value = listOf(app) + _applicationsInbox.value
    }

    fun getOrganizationById(id: String): Organization? {
        return _organizations.value.find { it.id == id }
    }

    fun registerOrganization(newOrg: Organization) {
        registerNewOrganization(newOrg)
    }

    fun inviteMember(orgId: String, email: String, name: String, role: OrganizationRole) {
        inviteTeamMember(orgId, email, name, role)
    }

    fun removeMember(memberId: String, orgId: String = "") {
        removeTeamMember(memberId, orgId)
    }

    fun addAuditLog(
        orgId: String,
        actionType: String,
        details: String,
        actorUserId: String = "curr_user"
    ) {
        recordAuditLog(
            orgId = orgId,
            actorUserId = actorUserId,
            actorName = "Organization Admin",
            actionType = actionType,
            targetResource = "Opportunity",
            details = details
        )
    }

    fun updateApplicationStatus(appId: String, newStatus: ApplicationJourneyStatus) {
        val currentList = _applicationsInbox.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == appId }
        if (index != -1) {
            val updated = currentList[index].copy(
                status = newStatus,
                updatedAt = System.currentTimeMillis()
            )
            currentList[index] = updated
            _applicationsInbox.value = currentList

            // Log the action to audit logs
            recordAuditLog(
                orgId = updated.opportunityId,
                actorUserId = "curr_user",
                actorName = "Recruitment Desk",
                actionType = "APPLICATION_STATUS_CHANGE",
                targetResource = "Application #${updated.id} (${updated.applicantName})",
                details = "Status changed to ${newStatus.label}"
            )
        }
    }

    fun recordAuditLog(
        orgId: String,
        actorUserId: String,
        actorName: String,
        actionType: String,
        targetResource: String,
        details: String
    ) {
        val log = OrganizationAuditLog(
            organizationId = orgId,
            actorUserId = actorUserId,
            actorName = actorName,
            actionType = actionType,
            targetResource = targetResource,
            details = details,
            timestamp = System.currentTimeMillis()
        )
        _auditLogs.value = listOf(log) + _auditLogs.value
    }

    fun addAuditLog(
        orgId: String,
        actorUserId: String,
        actorName: String,
        actionType: String,
        targetResource: String,
        details: String
    ) {
        recordAuditLog(orgId, actorUserId, actorName, actionType, targetResource, details)
    }

    fun submitContentReport(report: ContentReport) {
        _contentReports.value = listOf(report) + _contentReports.value
    }

    fun registerNewOrganization(newOrg: Organization) {
        _organizations.value = listOf(newOrg) + _organizations.value
        recordAuditLog(
            orgId = newOrg.id,
            actorUserId = newOrg.organizationOwnerUserId,
            actorName = newOrg.organizationName,
            actionType = "ORGANIZATION_ONBOARDED",
            targetResource = newOrg.organizationName,
            details = "Organization profile submitted for platform verification."
        )
    }

    fun inviteTeamMember(orgId: String, email: String, name: String, role: OrganizationRole) {
        val newMember = OrganizationMember(
            organizationId = orgId,
            userId = "user_${UUID.randomUUID().toString().take(6)}",
            userName = name,
            userEmail = email,
            role = role,
            isInvited = true
        )
        _teamMembers.value = _teamMembers.value + newMember
        recordAuditLog(
            orgId = orgId,
            actorUserId = "curr_user",
            actorName = "Administrator",
            actionType = "TEAM_MEMBER_INVITED",
            targetResource = email,
            details = "Invited $name ($email) as ${role.title}"
        )
    }

    fun removeTeamMember(memberId: String, orgId: String) {
        _teamMembers.value = _teamMembers.value.filterNot { it.id == memberId }
        recordAuditLog(
            orgId = orgId,
            actorUserId = "curr_user",
            actorName = "Administrator",
            actionType = "TEAM_MEMBER_REMOVED",
            targetResource = memberId,
            details = "Removed team member access"
        )
    }
}
