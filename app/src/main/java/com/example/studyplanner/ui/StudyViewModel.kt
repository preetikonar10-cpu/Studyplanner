package com.example.studyplanner.ui

import android.app.Application
import androidx.lifecycle.*
import com.example.studyplanner.data.local.AppDatabase
import com.example.studyplanner.data.model.ExamCountdown
import com.example.studyplanner.data.model.StudySession
import com.example.studyplanner.data.repository.StudyRepository
import com.example.studyplanner.model.SessionType
import com.example.studyplanner.model.StudyPlannerUiState
import com.example.studyplanner.model.StudySession as UiStudySession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class StudyViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: StudyRepository
    private val selectedDateKey = MutableLiveData<String>()
    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private var lastKnownToday: LocalDate = LocalDate.now()

    val examCountdown: LiveData<ExamCountdown?>
    val sessionsForSelectedDate: LiveData<List<StudySession>>
    val uiState: StateFlow<StudyPlannerUiState>

    private val isoTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)
    private val examDateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH)
    private val zoneId = ZoneId.systemDefault()

    init {
        val dao = AppDatabase.getDatabase(application).studyDao()
        repository = StudyRepository(dao)
        examCountdown = repository.examCountdown
        sessionsForSelectedDate = selectedDateKey.switchMap { date ->
            repository.getSessionsForDate(date)
        }

        uiState = combine(
            _selectedDate,
            repository.allSessionsFlow,
            repository.allCountdownsFlow
        ) { selectedDate, roomSessions, countdowns ->
            val today = LocalDate.now()
            val upcomingCountdown = countdowns
                .mapNotNull { countdown ->
                    val examLocalDate = millisToLocalDate(countdown.examDateMillis)
                    if (!today.isAfter(examLocalDate)) countdown to examLocalDate else null
                }
                .minByOrNull { (_, examLocalDate) -> examLocalDate }

            StudyPlannerUiState(
                selectedDate = selectedDate,
                examSubject = upcomingCountdown?.first?.subject,
                examDate = upcomingCountdown?.second,
                sessions = roomSessions.map { it.toUiModel() }
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StudyPlannerUiState(selectedDate = _selectedDate.value)
        )

        refreshForToday()
    }

    fun refreshForToday() {
        val today = LocalDate.now()
        if (today != lastKnownToday) {
            lastKnownToday = today
            _selectedDate.value = today
        }
        viewModelScope.launch {
            cleanupExpiredExams(today)
        }
    }

    private suspend fun cleanupExpiredExams(today: LocalDate) {
        val countdowns = repository.getAllCountdownsOnce()
        for (countdown in countdowns) {
            val examDate = millisToLocalDate(countdown.examDateMillis)
            if (today.isAfter(examDate)) {
                repository.clearSubjectAndCountdown(countdown.subject, countdown.id)
            }
        }
    }

    fun selectDate(dateKey: String) {
        selectedDateKey.value = dateKey
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        selectedDateKey.value = date.toString()
    }

    fun saveSession(session: UiStudySession, updatedExamDate: LocalDate?) = viewModelScope.launch {
        repository.addSession(
            StudySession(
                id = 0,
                subject = session.subject,
                topic = session.topic,
                dateKey = session.date.toString(),
                timeRange = session.startTime.format(isoTimeFormatter),
                durationMinutes = session.durationMinutes,
                type = session.type.name,
                isCompleted = session.isCompleted
            )
        )

        if (updatedExamDate != null) {
            val normalizedKey = session.subject.trim().lowercase(Locale.ENGLISH)
            val countdownId = normalizedKey.hashCode().let { if (it == 0) 1 else it }
            repository.saveCountdown(
                ExamCountdown(
                    id = countdownId,
                    subject = session.subject.trim(),
                    examDateMillis = localDateToMillis(updatedExamDate),
                    formattedDate = updatedExamDate.format(examDateFormatter)
                )
            )
        }

        _selectedDate.value = session.date
        selectedDateKey.value = session.date.toString()
    }

    fun insertSession(session: StudySession) = viewModelScope.launch {
        repository.addSession(session)
    }

    fun toggleSessionComplete(session: StudySession) = viewModelScope.launch {
        repository.updateSession(session.copy(isCompleted = !session.isCompleted))
    }

    fun toggleSessionCompleteById(sessionId: Long) = viewModelScope.launch {
        val existing = repository.getSessionById(sessionId.toInt()) ?: return@launch
        repository.updateSession(existing.copy(isCompleted = !existing.isCompleted))
    }

    fun updateCountdown(countdown: ExamCountdown) = viewModelScope.launch {
        repository.saveCountdown(countdown)
    }

    private fun StudySession.toUiModel(): UiStudySession {
        val parsedDate = runCatching { LocalDate.parse(dateKey) }.getOrDefault(LocalDate.now())
        val parsedTime = parseStartTime(timeRange)
        val parsedType = SessionType.entries.find {
            it.name.equals(type, ignoreCase = true) || it.label.equals(type, ignoreCase = true)
        } ?: SessionType.NEW_TOPIC

        return UiStudySession(
            id = id.toLong(),
            subject = subject,
            topic = topic,
            date = parsedDate,
            startTime = parsedTime,
            durationMinutes = durationMinutes,
            type = parsedType,
            isCompleted = isCompleted
        )
    }

    private fun parseStartTime(raw: String): LocalTime {
        runCatching { return LocalTime.parse(raw, isoTimeFormatter) }
        val startPart = raw.substringBefore("-").trim()
        val fallbackPatterns = listOf("h:mm a", "h:mm")
        for (pattern in fallbackPatterns) {
            runCatching {
                return LocalTime.parse(startPart, DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH))
            }
        }
        return LocalTime.of(9, 0)
    }

    private fun localDateToMillis(date: LocalDate): Long =
        date.atStartOfDay(zoneId).toInstant().toEpochMilli()

    private fun millisToLocalDate(millis: Long): LocalDate =
        Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
}