package com.example.data.local.daos

import androidx.room.*
import com.example.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DistrictIntelligenceDao {
    @Query("SELECT * FROM district_intelligence_snapshots WHERE districtName = :districtName")
    suspend fun getDistrictSnapshot(districtName: String): DistrictIntelligenceSnapshotEntity?

    @Query("SELECT * FROM district_intelligence_snapshots")
    fun getAllDistrictSnapshots(): Flow<List<DistrictIntelligenceSnapshotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDistrictSnapshot(snapshot: DistrictIntelligenceSnapshotEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllDistrictSnapshots(snapshots: List<DistrictIntelligenceSnapshotEntity>)

    @Query("DELETE FROM district_intelligence_snapshots")
    suspend fun clearDistrictSnapshots()
}

@Dao
interface SkillDemandDao {
    @Query("SELECT * FROM skill_demand_snapshots WHERE skillName = :skillName")
    suspend fun getSkillDemand(skillName: String): SkillDemandSnapshotEntity?

    @Query("SELECT * FROM skill_demand_snapshots")
    fun getAllSkillDemands(): Flow<List<SkillDemandSnapshotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkillDemand(demand: SkillDemandSnapshotEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSkillDemands(demands: List<SkillDemandSnapshotEntity>)

    @Query("DELETE FROM skill_demand_snapshots")
    suspend fun clearSkillDemands()
}

@Dao
interface CareerTrendDao {
    @Query("SELECT * FROM career_trend_snapshots WHERE careerDomain = :domain")
    suspend fun getCareerTrend(domain: String): CareerTrendSnapshotEntity?

    @Query("SELECT * FROM career_trend_snapshots")
    fun getAllCareerTrends(): Flow<List<CareerTrendSnapshotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCareerTrend(trend: CareerTrendSnapshotEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllCareerTrends(trends: List<CareerTrendSnapshotEntity>)
}

@Dao
interface CareerActionPlanDao {
    @Query("SELECT * FROM career_action_plans WHERE studentId = :studentId")
    suspend fun getActionPlan(studentId: String): CareerActionPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActionPlan(plan: CareerActionPlanEntity)

    @Query("DELETE FROM career_action_plans WHERE studentId = :studentId")
    suspend fun deleteActionPlan(studentId: String)
}

@Dao
interface StudentReadinessSnapshotDao {
    @Query("SELECT * FROM student_readiness_snapshots WHERE studentId = :studentId")
    suspend fun getReadinessSnapshot(studentId: String): StudentReadinessSnapshotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadinessSnapshot(snapshot: StudentReadinessSnapshotEntity)
}

@Dao
interface IntelligenceMetadataDao {
    @Query("SELECT * FROM intelligence_metadata WHERE `key` = :key")
    suspend fun getMetadata(key: String): IntelligenceMetadataEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setMetadata(metadata: IntelligenceMetadataEntity)
}

@Dao
interface StudentIntelligencePreferencesDao {
    @Query("SELECT * FROM student_intelligence_preferences WHERE studentId = :studentId")
    suspend fun getPreferences(studentId: String): StudentIntelligencePreferencesEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePreferences(preferences: StudentIntelligencePreferencesEntity)
}
