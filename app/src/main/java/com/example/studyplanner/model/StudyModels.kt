package com.example.studyplanner.model

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

val firstYearSubjects: List<String> = listOf(
    "Engineering Mathematics I",
    "Engineering Mathematics II",
    "Engineering Physics I",
    "Engineering Physics II",
    "Engineering Chemistry I",
    "Engineering Chemistry II",
    "Engineering Mechanics",
    "Basic Electrical Engineering",
    "C Programming",
    "Python Programming",
    "Engineering Graphics",
    "Professional Communication & Ethics"
)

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
    val selectedDate: LocalDate = LocalDate.now(),
    val examSubject: String? = null,
    val examDate: LocalDate? = null,
    val sessions: List<StudySession> = emptyList()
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
