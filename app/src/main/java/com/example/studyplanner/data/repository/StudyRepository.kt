package com.example.studyplanner.data.repository

import androidx.lifecycle.LiveData
import com.example.studyplanner.data.local.StudyDao
import com.example.studyplanner.data.model.ExamCountdown
import com.example.studyplanner.data.model.StudySession
import kotlinx.coroutines.flow.Flow

class StudyRepository(private val dao: StudyDao) {
    val examCountdown: LiveData<ExamCountdown?> = dao.getExamCountdown()
    val allSessionsFlow: Flow<List<StudySession>> = dao.getAllSessionsFlow()
    val allCountdownsFlow: Flow<List<ExamCountdown>> = dao.getAllCountdownsFlow()

    fun getSessionsForDate(dateKey: String): LiveData<List<StudySession>> =
        dao.getSessionsByDate(dateKey)

    suspend fun getSessionById(id: Int): StudySession? = dao.getSessionById(id)

    suspend fun addSession(session: StudySession) = dao.insertSession(session)

    suspend fun updateSession(session: StudySession) = dao.updateSession(session)

    suspend fun saveCountdown(countdown: ExamCountdown) = dao.saveExamCountdown(countdown)

    suspend fun getAllCountdownsOnce(): List<ExamCountdown> = dao.getAllCountdownsOnce()

    suspend fun clearSubjectAndCountdown(subject: String, countdownId: Int) {
        dao.deleteSessionsBySubject(subject)
        dao.deleteCountdownById(countdownId)
    }
}