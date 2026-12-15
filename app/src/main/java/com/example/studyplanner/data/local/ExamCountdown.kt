package com.example.studyplanner2.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exam_countdown")
data class ExamCountdown(
    @PrimaryKey val id: Int = 1,
    val subject: String,
    val examDateMillis: Long,
    val formattedDate: String   // "Sunday, 13 December"
)