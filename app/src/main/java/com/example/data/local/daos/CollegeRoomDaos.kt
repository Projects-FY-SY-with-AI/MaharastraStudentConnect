package com.example.data.local.daos

import androidx.room.*
import com.example.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CollegeDao {
    @Query("SELECT * FROM cached_colleges")
    fun getAllCollegesFlow(): Flow<List<CollegeEntity>>

    @Query("SELECT * FROM cached_colleges WHERE id = :collegeId")
    suspend fun getCollegeById(collegeId: String): CollegeEntity?

    @Query("SELECT * FROM cached_colleges WHERE district = :district")
    suspend fun getCollegesByDistrict(district: String): List<CollegeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertColleges(colleges: List<CollegeEntity>)
}

@Dao
interface CollegeShortlistDao {
    @Query("SELECT * FROM student_college_shortlists WHERE studentId = :studentId ORDER BY addedAt DESC")
    fun getShortlistsForStudent(studentId: String): Flow<List<CollegeShortlistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShortlistItem(item: CollegeShortlistEntity)

    @Query("DELETE FROM student_college_shortlists WHERE studentId = :studentId AND collegeId = :collegeId")
    suspend fun removeShortlistItem(studentId: String, collegeId: String)

    @Query("DELETE FROM student_college_shortlists WHERE studentId = :studentId")
    suspend fun clearUserShortlists(studentId: String)
}

@Dao
interface CollegeResearchChecklistDao {
    @Query("SELECT * FROM student_college_research_checklists WHERE studentId = :studentId AND collegeId = :collegeId")
    suspend fun getChecklist(studentId: String, collegeId: String): CollegeResearchChecklistEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveChecklist(checklist: CollegeResearchChecklistEntity)

    @Query("DELETE FROM student_college_research_checklists WHERE studentId = :studentId")
    suspend fun clearUserChecklists(studentId: String)
}

@Dao
interface CollegeNoteDao {
    @Query("SELECT * FROM student_college_notes WHERE studentId = :studentId AND collegeId = :collegeId ORDER BY createdAt DESC")
    fun getNotesForCollege(studentId: String, collegeId: String): Flow<List<CollegeStudentNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: CollegeStudentNoteEntity)

    @Query("DELETE FROM student_college_notes WHERE id = :noteId AND studentId = :studentId")
    suspend fun deleteNote(noteId: String, studentId: String)

    @Query("DELETE FROM student_college_notes WHERE studentId = :studentId")
    suspend fun clearUserNotes(studentId: String)
}
