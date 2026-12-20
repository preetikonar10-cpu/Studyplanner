package com.example.studyplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.studyplanner.model.StudyPlannerUiState
import com.example.studyplanner.ui.screens.AddSessionScreen
import com.example.studyplanner.ui.screens.HomeScreen
import com.example.studyplanner.ui.theme.StudyPlannerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val systemBarColor = 0xFF11100E.toInt()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(systemBarColor),
            navigationBarStyle = SystemBarStyle.dark(systemBarColor)
        )
        setContent {
            StudyPlannerTheme {
                var uiState by remember { mutableStateOf(StudyPlannerUiState()) }
                var showAddSession by remember { mutableStateOf(false) }

                if (showAddSession) {
                    BackHandler {
                        showAddSession = false
                    }
                    AddSessionScreen(
                        initialDate = uiState.selectedDate,
                        initialExamDate = uiState.examDate,
                        onBackClick = { showAddSession = false },
                        onSaveSession = { newSession, updatedExamDate ->
                            uiState = uiState.copy(
                                selectedDate = newSession.date,
                                examDate = updatedExamDate ?: uiState.examDate,
                                sessions = uiState.sessions + newSession
                            )
                            showAddSession = false
                        }
                    )
                } else {
                    HomeScreen(
                        uiState = uiState,
                        onDateSelected = { selectedDate ->
                            uiState = uiState.copy(selectedDate = selectedDate)
                        },
                        onToggleSessionCompleted = { sessionId ->
                            uiState = uiState.copy(
                                sessions = uiState.sessions.map { session ->
                                    if (session.id == sessionId) {
                                        session.copy(isCompleted = !session.isCompleted)
                                    } else {
                                        session
                                    }
                                }
                            )
                        },
                        onAddSessionClick = { showAddSession = true }
                    )
                }
            }
        }
    }
}
