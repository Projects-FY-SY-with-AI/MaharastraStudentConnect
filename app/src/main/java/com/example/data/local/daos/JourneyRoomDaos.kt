package com.example.data.local.daos

import androidx.room.*
import com.example.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ApplicationJourneyDao {
    @Query("SELECT * FROM student_application_journeys WHERE studentId = :studentId ORDER BY updatedAt DESC")
    fun getAllJourneysForStudent(studentId: String): Flow<List<ApplicationJourneyEntity>>

    @Query("SELECT * FROM student_application_journeys WHERE studentId = :studentId AND isActionRequired = 1 ORDER BY updatedAt DESC")
    fun getNeedsActionJourneys(studentId: String): Flow<List<ApplicationJourneyEntity>>

    @Query("SELECT * FROM student_application_journeys WHERE id = :id LIMIT 1")
    suspend fun getJourneyById(id: String): ApplicationJourneyEntity?

    @Query("SELECT * FROM student_application_journeys WHERE studentId = :studentId AND opportunityId = :opportunityId LIMIT 1")
    suspend fun getJourneyByOpportunityId(studentId: String, opportunityId: String): ApplicationJourneyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJourney(journey: ApplicationJourneyEntity)

    @Query("UPDATE student_application_journeys SET status = :status, completionPercentage = :completionPct, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, completionPct: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM student_application_journeys WHERE id = :id")
    suspend fun deleteJourney(id: String)
}

@Dao
interface ApplicationRequirementDao {
    @Query("SELECT * FROM application_requirements WHERE applicationId = :applicationId")
    fun getRequirementsForApplication(applicationId: String): Flow<List<ApplicationRequirementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequirements(requirements: List<ApplicationRequirementEntity>)

    @Query("UPDATE application_requirements SET status = :status, matchingVaultDocumentId = :docId WHERE id = :id")
    suspend fun updateRequirementStatus(id: String, status: String, docId: String?)
}

@Dao
interface CalendarEventDao {
    @Query("SELECT * FROM student_calendar_events WHERE studentId = :studentId ORDER BY dateIso ASC")
    fun getCalendarEvents(studentId: String): Flow<List<CalendarEventEntity>>

    @Query("SELECT * FROM student_calendar_events WHERE studentId = :studentId AND dateIso = :dateIso")
    fun getEventsForDate(studentId: String, dateIso: String): Flow<List<CalendarEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEvents(events: List<CalendarEventEntity>)

    @Query("DELETE FROM student_calendar_events WHERE id = :id")
    suspend fun deleteEvent(id: String)
}

@Dao
interface StudentCareerProfileDao {
    @Query("SELECT * FROM student_career_profiles WHERE studentId = :studentId LIMIT 1")
    fun getCareerProfile(studentId: String): Flow<CareerProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCareerProfile(profile: CareerProfileEntity)

    @Query("SELECT * FROM student_skills WHERE studentId = :studentId ORDER BY addedAt DESC")
    fun getStudentSkills(studentId: String): Flow<List<StudentSkillEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkill(skill: StudentSkillEntity)

    @Query("DELETE FROM student_skills WHERE id = :skillId")
    suspend fun deleteSkill(skillId: String)
}

@Dao
interface ResumeProfileDao {
    @Query("SELECT * FROM student_resumes WHERE studentId = :studentId ORDER BY createdAt DESC")
    fun getResumesForStudent(studentId: String): Flow<List<StudentResumeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertResume(resume: StudentResumeEntity)

    @Query("DELETE FROM student_resumes WHERE id = :resumeId")
    suspend fun deleteResume(resumeId: String)
}

@Dao
interface ApplicationNoteDao {
    @Query("SELECT * FROM application_private_notes WHERE applicationId = :applicationId ORDER BY createdAt DESC")
    fun getNotesForApplication(applicationId: String): Flow<List<ApplicationPrivateNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: ApplicationPrivateNoteEntity)

    @Query("DELETE FROM application_private_notes WHERE id = :noteId")
    suspend fun deleteNote(noteId: String)
}
