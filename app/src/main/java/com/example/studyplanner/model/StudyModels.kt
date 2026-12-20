package com.example.studyplanner.model

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

enum class SessionType(val label: String) {
    NEW_TOPIC("NEW TOPIC"),
    REVISION("REVISION"),
    ASSIGNMENT("ASSIGNMENT")
}

data class StudySession(
    val id: Long,
    val subject: String,
    val topic: String,
    val date: LocalDate,
    val startTime: LocalTime,
    val durationMinutes: Int,
    val type: SessionType,
    val isCompleted: Boolean = false
) {
    fun formattedTimeRange(): String {
        val formatter = DateTimeFormatter.ofPattern("h:mm a")
        val endTime = startTime.plusMinutes(durationMinutes.toLong())
        val startText = startTime.format(formatter).replace(" AM", "").replace(" PM", "")
        return "$startText - ${endTime.format(formatter)}"
    }
}

data class StudyPlannerUiState(
    val selectedDate: LocalDate = LocalDate.of(2026, 12, 16),
    val examSubject: String = "Physics",
    val examDate: LocalDate = LocalDate.of(2026, 12, 22),
    val sessions: List<StudySession> = sampleSessions()
) {
    val sessionsForSelectedDate: List<StudySession>
        get() = sessions.filter { it.date == selectedDate }

    val totalMinutesToday: Int
        get() = sessionsForSelectedDate.sumOf { it.durationMinutes }

    val completedMinutesToday: Int
        get() = sessionsForSelectedDate.filter { it.isCompleted }.sumOf { it.durationMinutes }

    val progressFraction: Float
        get() = if (totalMinutesToday == 0) 0f
        else completedMinutesToday.toFloat() / totalMinutesToday.toFloat()
}

fun sampleSessions(): List<StudySession> {
    val defaultDate = LocalDate.of(2026, 12, 16)
    return listOf(
        StudySession(
            id = 1L,
            subject = "C Programming",
            topic = "Arrays",
            date = defaultDate,
            startTime = LocalTime.of(16, 54),
            durationMinutes = 60,
            type = SessionType.NEW_TOPIC,
            isCompleted = true
        ),
        StudySession(
            id = 2L,
            subject = "Physics",
            topic = "Electric",
            date = defaultDate,
            startTime = LocalTime.of(17, 14),
            durationMinutes = 60,
            type = SessionType.NEW_TOPIC,
            isCompleted = true
        )
    )
}
