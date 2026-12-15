package com.example.studyplanner2.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_sessions")
data class StudySession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String,
    val topic: String,
    val dateKey: String,        // "yyyy-MM-dd"
    val timeRange: String,      // "9:00 - 10:00 AM"
    val durationMinutes: Int,   // 30, 45, or 60
    val type: String,           // "NEW TOPIC", "REVISION", "ASSIGNMENT"
    val isCompleted: Boolean = false
)