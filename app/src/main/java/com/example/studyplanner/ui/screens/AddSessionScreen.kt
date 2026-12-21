package com.example.studyplanner.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studyplanner.model.SessionType
import com.example.studyplanner.model.StudySession
import com.example.studyplanner.model.firstYearSubjects
import com.example.studyplanner.ui.theme.AccentOrange
import com.example.studyplanner.ui.theme.BgBlack
import com.example.studyplanner.ui.theme.SelectedChipBg
import com.example.studyplanner.ui.theme.SurfaceDark
import com.example.studyplanner.ui.theme.TextMuted
import com.example.studyplanner.ui.theme.TextWhite
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSessionScreen(
    initialDate: LocalDate,
    initialExamDate: LocalDate?,
    onBackClick: () -> Unit,
    onSaveSession: (session: StudySession, updatedExamDate: LocalDate?) -> Unit
) {
    val context = LocalContext.current

    var selectedSubject by remember { mutableStateOf("") }
    var subjectMenuExpanded by remember { mutableStateOf(false) }
    var topic by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(initialDate) }
    var selectedTime by remember { mutableStateOf(LocalTime.of(18, 1)) }
    var selectedDuration by remember { mutableIntStateOf(60) }
    var selectedType by remember { mutableStateOf(SessionType.NEW_TOPIC) }
    var examDate by remember { mutableStateOf<LocalDate?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val dateFormatter = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH)
    val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)
    val durations = listOf(30, 45, 60)

    fun showDatePicker(current: LocalDate, onPicked: (LocalDate) -> Unit) {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                onPicked(LocalDate.of(year, month + 1, dayOfMonth))
            },
            current.year,
            current.monthValue - 1,
            current.dayOfMonth
        ).show()
    }

    fun showTimePicker(current: LocalTime, onPicked: (LocalTime) -> Unit) {
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                onPicked(LocalTime.of(hourOfDay, minute))
            },
            current.hour,
            current.minute,
            false
        ).show()
    }

    Scaffold(
        containerColor = BgBlack,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Add Study Session",
                        color = TextWhite,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Back",
                            tint = TextWhite
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgBlack)
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgBlack)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Button(
                    onClick = {
                        val trimmedTopic = topic.trim()

                        if (selectedSubject.isEmpty() || trimmedTopic.isEmpty()) {
                            errorMessage = "Please select a Subject and enter a Topic before saving."
                            return@Button
                        }

                        val newSession = StudySession(
                            id = System.currentTimeMillis(),
                            subject = selectedSubject,
                            topic = trimmedTopic,
                            date = selectedDate,
                            startTime = selectedTime,
                            durationMinutes = selectedDuration,
                            type = selectedType,
                            isCompleted = false
                        )
                        onSaveSession(newSession, examDate)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentOrange,
                        contentColor = TextWhite
                    )
                ) {
                    Text(
                        text = "Save to Plan",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Subject Dropdown Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FieldLabel("Subject")
                ExposedDropdownMenuBox(
                    expanded = subjectMenuExpanded,
                    onExpandedChange = { subjectMenuExpanded = !subjectMenuExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedSubject,
                        onValueChange = {},
                        readOnly = true,
                        placeholder = { Text(text = "Select a subject", color = TextMuted) },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectMenuExpanded)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceDark,
                            unfocusedContainerColor = SurfaceDark,
                            focusedBorderColor = AccentOrange,
                            unfocusedBorderColor = TextWhite.copy(alpha = 0.7f),
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedTrailingIconColor = AccentOrange,
                            unfocusedTrailingIconColor = TextMuted
                        )
                    )

                    ExposedDropdownMenu(
                        expanded = subjectMenuExpanded,
                        onDismissRequest = { subjectMenuExpanded = false },
                        containerColor = SurfaceDark
                    ) {
                        firstYearSubjects.forEach { subjectOption ->
                            val isSelected = subjectOption == selectedSubject
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = subjectOption,
                                        color = if (isSelected) AccentOrange else TextWhite,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    selectedSubject = subjectOption
                                    subjectMenuExpanded = false
                                    errorMessage = null
                                }
                            )
                        }
                    }
                }
            }

            // Topic Input
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FieldLabel("Topic or chapter")
                DarkOutlinedInput(
                    value = topic,
                    onValueChange = {
                        topic = it
                        errorMessage = null
                    },
                    placeholder = "e.g., Integration by Parts"
                )
            }

            // Date & Start Time Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FieldLabel("Date")
                    DarkPickerBox(
                        text = selectedDate.format(dateFormatter),
                        isPlaceholder = false,
                        onClick = { showDatePicker(selectedDate) { selectedDate = it } }
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FieldLabel("Start time")
                    DarkPickerBox(
                        text = selectedTime.format(timeFormatter),
                        isPlaceholder = false,
                        onClick = { showTimePicker(selectedTime) { selectedTime = it } }
                    )
                }
            }

            // Duration Pill Row
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FieldLabel("Duration")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    durations.forEach { minutes ->
                        DarkPillButton(
                            text = "$minutes min",
                            selected = selectedDuration == minutes,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedDuration = minutes }
                        )
                    }
                }
            }

            // Type Pill Row
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FieldLabel("Type")
                val labels = mapOf(
                    SessionType.NEW_TOPIC to "New topic",
                    SessionType.REVISION to "Revision",
                    SessionType.ASSIGNMENT to "Assignment"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SessionType.entries.forEach { type ->
                        DarkPillButton(
                            text = labels[type] ?: type.label,
                            selected = selectedType == type,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedType = type }
                        )
                    }
                }
            }

            // Optional Exam Date Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FieldLabel("Exam date (optional)")
                DarkPickerBox(
                    text = examDate?.format(dateFormatter) ?: "Select exam date",
                    isPlaceholder = examDate == null,
                    onClick = {
                        showDatePicker(examDate ?: initialExamDate ?: selectedDate) { examDate = it }
                    }
                )
                Text(
                    text = "This also sets the countdown on your Home screen.",
                    color = TextMuted,
                    fontSize = 13.sp
                )
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage ?: "",
                    color = Color(0xFFFF6B6B),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        color = TextWhite,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun DarkOutlinedInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(text = placeholder, color = TextMuted) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = SurfaceDark,
            unfocusedContainerColor = SurfaceDark,
            focusedBorderColor = AccentOrange,
            unfocusedBorderColor = TextWhite.copy(alpha = 0.7f),
            focusedTextColor = TextWhite,
            unfocusedTextColor = TextWhite,
            cursorColor = AccentOrange
        )
    )
}

@Composable
private fun DarkPickerBox(
    text: String,
    isPlaceholder: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, TextWhite.copy(alpha = 0.7f))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            color = if (isPlaceholder) TextMuted else TextWhite,
            fontSize = 16.sp
        )
    }
}

@Composable
private fun DarkPillButton(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        color = if (selected) SelectedChipBg else BgBlack,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) AccentOrange else TextWhite.copy(alpha = 0.8f)
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                color = if (selected) AccentOrange else TextWhite,
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            )
        }
    }
}
