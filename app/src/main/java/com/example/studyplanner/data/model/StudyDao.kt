package com.example.studyplanner2.data.local

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.studyplanner2.data.model.ExamCountdown
import com.example.studyplanner2.data.model.StudySession

@Dao
interface StudyDao {
    @Query("SELECT * FROM study_sessions WHERE dateKey = :dateKey ORDER BY id ASC")
    fun getSessionsByDate(dateKey: String): LiveData<List<StudySession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: StudySession)

    @Update
    suspend fun updateSession(session: StudySession)

    @Query("SELECT * FROM exam_countdown WHERE id = 1")
    fun getExamCountdown(): LiveData<ExamCountdown?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveExamCountdown(countdown: ExamCountdown)
}