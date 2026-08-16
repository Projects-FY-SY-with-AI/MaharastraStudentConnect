package com.example.data.local.daos

import androidx.room.*
import com.example.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface OrganizationDao {
    @Query("SELECT * FROM cached_organizations")
    fun getAllOrganizationsFlow(): Flow<List<OrganizationEntity>>

    @Query("SELECT * FROM cached_organizations WHERE id = :orgId")
    suspend fun getOrganizationById(orgId: String): OrganizationEntity?

    @Query("SELECT * FROM cached_organizations WHERE district = :district")
    suspend fun getOrganizationsByDistrict(district: String): List<OrganizationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrganizations(organizations: List<OrganizationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrganization(org: OrganizationEntity)
}

@Dao
interface OrganizationMemberDao {
    @Query("SELECT * FROM organization_members WHERE organizationId = :orgId")
    fun getMembersForOrganization(orgId: String): Flow<List<OrganizationMemberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: OrganizationMemberEntity)

    @Query("DELETE FROM organization_members WHERE id = :memberId AND organizationId = :orgId")
    suspend fun removeMember(memberId: String, orgId: String)
}

@Dao
interface OrganizationApplicationDao {
    @Query("SELECT * FROM organization_applications WHERE opportunityId = :opportunityId ORDER BY appliedAt DESC")
    fun getApplicationsForOpportunity(opportunityId: String): Flow<List<OrganizationApplicationEntity>>

    @Query("SELECT * FROM organization_applications ORDER BY appliedAt DESC")
    fun getAllApplications(): Flow<List<OrganizationApplicationEntity>>

    @Query("SELECT * FROM organization_applications WHERE id = :appId")
    suspend fun getApplicationById(appId: String): OrganizationApplicationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApplication(app: OrganizationApplicationEntity)

    @Query("UPDATE organization_applications SET status = :newStatus, updatedAt = :updatedAt WHERE id = :appId")
    suspend fun updateApplicationStatus(appId: String, newStatus: String, updatedAt: Long)
}

@Dao
interface OrganizationDraftDao {
    @Query("SELECT * FROM organization_drafts WHERE organizationId = :orgId ORDER BY lastSavedAt DESC")
    fun getDraftsForOrganization(orgId: String): Flow<List<OrganizationDraftEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDraft(draft: OrganizationDraftEntity)

    @Query("DELETE FROM organization_drafts WHERE draftId = :draftId")
    suspend fun deleteDraft(draftId: String)
}

@Dao
interface ContentReportDao {
    @Query("SELECT * FROM content_reports ORDER BY createdAt DESC")
    fun getAllReportsFlow(): Flow<List<ContentReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ContentReportEntity)

    @Query("UPDATE content_reports SET status = :newStatus, resolutionNotes = :notes WHERE id = :reportId")
    suspend fun updateReportStatus(reportId: String, newStatus: String, notes: String?)
}

@Dao
interface OrganizationAuditLogDao {
    @Query("SELECT * FROM organization_audit_logs WHERE organizationId = :orgId ORDER BY timestamp DESC")
    fun getLogsForOrganization(orgId: String): Flow<List<OrganizationAuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: OrganizationAuditLogEntity)
}
