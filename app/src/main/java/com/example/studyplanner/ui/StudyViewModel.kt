package com.example.studyplanner2.ui

import android.app.Application
import androidx.lifecycle.*
import com.example.studyplanner2.data.local.AppDatabase
import com.example.studyplanner2.data.model.ExamCountdown
import com.example.studyplanner2.data.model.StudySession
import com.example.studyplanner2.data.repository.StudyRepository
import kotlinx.coroutines.launch

class StudyViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: StudyRepository
    private val selectedDateKey = MutableLiveData<String>()

    val examCountdown: LiveData<ExamCountdown?>
    val sessionsForSelectedDate: LiveData<List<StudySession>>

    init {
        val dao = AppDatabase.getDatabase(application).studyDao()
        repository = StudyRepository(dao)
        examCountdown = repository.examCountdown
        sessionsForSelectedDate = selectedDateKey.switchMap { date ->
            repository.getSessionsForDate(date)
        }
    }

    fun selectDate(dateKey: String) {
        selectedDateKey.value = dateKey
    }

    fun insertSession(session: StudySession) = viewModelScope.launch {
        repository.addSession(session)
    }

    fun toggleSessionComplete(session: StudySession) = viewModelScope.launch {
        repository.updateSession(session.copy(isCompleted = !session.isCompleted))
    }

    fun updateCountdown(countdown: ExamCountdown) = viewModelScope.launch {
        repository.saveCountdown(countdown)
    }
}