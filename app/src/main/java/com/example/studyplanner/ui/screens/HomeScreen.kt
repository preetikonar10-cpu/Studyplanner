package com.example.studyplanner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studyplanner.model.StudyPlannerUiState
import com.example.studyplanner.model.StudySession
import com.example.studyplanner.ui.theme.AccentOrange
import com.example.studyplanner.ui.theme.BgBlack
import com.example.studyplanner.ui.theme.BorderGrey
import com.example.studyplanner.ui.theme.CompletedGreen
import com.example.studyplanner.ui.theme.CountdownCardBg
import com.example.studyplanner.ui.theme.DividerGrey
import com.example.studyplanner.ui.theme.TextMuted
import com.example.studyplanner.ui.theme.TextWhite
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.Locale

@Composable
fun HomeScreen(
    uiState: StudyPlannerUiState,
    onDateSelected: (LocalDate) -> Unit,
    onToggleSessionCompleted: (Long) -> Unit,
    onAddSessionClick: () -> Unit
) {
    val weekStart = uiState.selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val weekDays = (0L..6L).map { weekStart.plusDays(it) }

    val headerDateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH)
    val examDateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH)
    val daysUntilExam = ChronoUnit.DAYS.between(uiState.selectedDate, uiState.examDate).coerceAtLeast(0)

    Scaffold(
        containerColor = BgBlack,
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgBlack)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Button(
                    onClick = onAddSessionClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentOrange,
                        contentColor = TextWhite
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Add Study Session",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Top Date & Greeting
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = uiState.selectedDate.format(headerDateFormatter).uppercase(Locale.ENGLISH),
                        color = TextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "Good morning",
                        color = TextWhite,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Exam Countdown Card (Warm Dark Brown)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CountdownCardBg)
                        .padding(horizontal = 22.dp, vertical = 20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Text(
                            text = daysUntilExam.toString(),
                            color = TextWhite,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "days until your ${uiState.examSubject} exam",
                                color = TextWhite,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = uiState.examDate.format(examDateFormatter),
                                color = Color(0xFFD6C2B2),
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // Horizontal Mon-Sun Week Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    weekDays.forEach { date ->
                        val isSelected = date == uiState.selectedDate
                        val dayLabel = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)

                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onDateSelected(date) }
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = dayLabel,
                                color = TextMuted,
                                fontSize = 13.sp
                            )
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) AccentOrange else Color.Transparent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = date.dayOfMonth.toString(),
                                    color = TextWhite,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Today's Goal Progress Bar
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${formatHours(uiState.completedMinutesToday)} of ${formatHours(uiState.totalMinutesToday)} hours completed",
                            color = TextWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Today's goal",
                            color = TextMuted,
                            fontSize = 14.sp
                        )
                    }
                    LinearProgressIndicator(
                        progress = { uiState.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = CompletedGreen,
                        trackColor = DividerGrey
                    )
                }
            }

            // Section Title
            item {
                Text(
                    text = "Today's sessions",
                    color = TextWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Session Rows
            val sessionsToday = uiState.sessionsForSelectedDate
            if (sessionsToday.isEmpty()) {
                item {
                    Text(
                        text = "No sessions planned for this day.",
                        color = TextMuted,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            } else {
                itemsIndexed(
                    items = sessionsToday,
                    key = { _, session -> session.id }
                ) { index, session ->
                    SessionRow(
                        session = session,
                        onToggleCompleted = { onToggleSessionCompleted(session.id) }
                    )
                    if (index < sessionsToday.lastIndex) {
                        HorizontalDivider(
                            color = DividerGrey,
                            thickness = 1.dp,
                            modifier = Modifier.padding(top = 14.dp)
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SessionRow(
    session: StudySession,
    onToggleCompleted: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleCompleted() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Green Square Checkbox
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (session.isCompleted) CompletedGreen else Color.Transparent)
                .border(
                    width = if (session.isCompleted) 0.dp else 1.5.dp,
                    color = if (session.isCompleted) CompletedGreen else BorderGrey,
                    shape = RoundedCornerShape(4.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (session.isCompleted) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Completed",
                    tint = TextWhite,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = "${session.subject.uppercase(Locale.ENGLISH)} · ${session.type.label}",
                color = AccentOrange,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
            Text(
                text = session.topic,
                color = if (session.isCompleted) TextMuted else TextWhite,
                fontSize = 19.sp,
                fontWeight = FontWeight.Medium,
                textDecoration = if (session.isCompleted) TextDecoration.LineThrough else TextDecoration.None
            )
            Text(
                text = session.formattedTimeRange(),
                color = TextMuted,
                fontSize = 13.sp
            )
        }

        Text(
            text = "${session.durationMinutes} min",
            color = TextMuted,
            fontSize = 14.sp
        )
    }
}

private fun formatHours(minutes: Int): String {
    return if (minutes % 60 == 0) {
        (minutes / 60).toString()
    } else {
        String.format(Locale.ENGLISH, "%.1f", minutes / 60f)
    }
}
