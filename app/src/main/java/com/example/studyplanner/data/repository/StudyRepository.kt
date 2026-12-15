package com.example.studyplanner2.data.repository

import androidx.lifecycle.LiveData
import com.example.studyplanner2.data.local.StudyDao
import com.example.studyplanner2.data.model.ExamCountdown
import com.example.studyplanner2.data.model.StudySession

class StudyRepository(private val dao: StudyDao) {
    val examCountdown: LiveData<ExamCountdown?> = dao.getExamCountdown()

    fun getSessionsForDate(dateKey: String): LiveData<List<StudySession>> =
        dao.getSessionsByDate(dateKey)

    suspend fun addSession(session: StudySession) = dao.insertSession(session)

    suspend fun updateSession(session: StudySession) = dao.updateSession(session)

    suspend fun saveCountdown(countdown: ExamCountdown) = dao.saveExamCountdown(countdown)
}