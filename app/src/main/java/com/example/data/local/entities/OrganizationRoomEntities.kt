package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_organizations")
data class OrganizationEntity(
    @PrimaryKey val id: String,
    val organizationName: String,
    val legalName: String,
    val organizationType: String,
    val description: String,
    val logoUrl: String?,
    val officialWebsite: String,
    val officialEmail: String,
    val officialPhone: String,
    val address: String,
    val state: String,
    val district: String,
    val city: String,
    val pincode: String,
    val verificationStatus: String,
    val verificationLevel: String,
    val verificationSource: String?,
    val verifiedAt: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val accountStatus: String,
    val dataQualityStatus: String,
    val lastActivityAt: Long,
    val organizationOwnerUserId: String,
    val linkedCollegeId: String?,
    val allowedCapabilitiesJson: String,
    val activeOpportunityCount: Int,
    val studentRating: Double
)

@Entity(tableName = "organization_members")
data class OrganizationMemberEntity(
    @PrimaryKey val id: String,
    val organizationId: String,
    val userId: String,
    val userName: String,
    val userEmail: String,
    val role: String,
    val joinedAt: Long,
    val isInvited: Boolean,
    val invitedBy: String?
)

@Entity(tableName = "organization_applications")
data class OrganizationApplicationEntity(
    @PrimaryKey val id: String,
    val opportunityId: String,
    val opportunityTitle: String,
    val opportunityType: String,
    val studentId: String,
    val applicantName: String,
    val applicantEmail: String,
    val applicantPhone: String?,
    val educationSummary: String,
    val studentDistrict: String,
    val matchPercentage: Int,
    val resumeTitle: String?,
    val resumeSummary: String?,
    val sharedVaultDocumentNamesJson: String,
    val applicationNotes: String?,
    val status: String,
    val appliedAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "organization_drafts")
data class OrganizationDraftEntity(
    @PrimaryKey val draftId: String,
    val organizationId: String,
    val opportunityType: String,
    val title: String,
    val description: String,
    val rawJsonData: String,
    val lastSavedAt: Long,
    val syncStatus: String = "LOCAL_DRAFT" // LOCAL_DRAFT, PENDING_SYNC, SYNCED
)

@Entity(tableName = "content_reports")
data class ContentReportEntity(
    @PrimaryKey val id: String,
    val targetOpportunityId: String,
    val targetOpportunityTitle: String,
    val targetOrganizationId: String,
    val targetOrganizationName: String,
    val reporterStudentIdAnon: String,
    val category: String,
    val description: String,
    val status: String,
    val createdAt: Long,
    val resolutionNotes: String?
)

@Entity(tableName = "organization_audit_logs")
data class OrganizationAuditLogEntity(
    @PrimaryKey val id: String,
    val organizationId: String,
    val actorUserId: String,
    val actorName: String,
    val actionType: String,
    val targetResource: String,
    val details: String,
    val timestamp: Long
)
