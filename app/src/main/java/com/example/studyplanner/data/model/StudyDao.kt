package com.example.studyplanner.data.local

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.studyplanner.data.model.ExamCountdown
import com.example.studyplanner.data.model.StudySession
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {
    @Query("SELECT * FROM study_sessions WHERE dateKey = :dateKey ORDER BY id ASC")
    fun getSessionsByDate(dateKey: String): LiveData<List<StudySession>>

    @Query("SELECT * FROM study_sessions ORDER BY dateKey ASC, id ASC")
    fun getAllSessionsFlow(): Flow<List<StudySession>>

    @Query("SELECT * FROM study_sessions WHERE id = :id LIMIT 1")
    suspend fun getSessionById(id: Int): StudySession?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: StudySession)

    @Update
    suspend fun updateSession(session: StudySession)

    @Query("DELETE FROM study_sessions WHERE LOWER(TRIM(subject)) = LOWER(TRIM(:subject))")
    suspend fun deleteSessionsBySubject(subject: String)

    @Query("SELECT * FROM exam_countdown WHERE id = 1")
    fun getExamCountdown(): LiveData<ExamCountdown?>

    @Query("SELECT * FROM exam_countdown ORDER BY examDateMillis ASC")
    fun getAllCountdownsFlow(): Flow<List<ExamCountdown>>

    @Query("SELECT * FROM exam_countdown")
    suspend fun getAllCountdownsOnce(): List<ExamCountdown>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveExamCountdown(countdown: ExamCountdown)

    @Query("DELETE FROM exam_countdown WHERE id = :id")
    suspend fun deleteCountdownById(id: Int)
}