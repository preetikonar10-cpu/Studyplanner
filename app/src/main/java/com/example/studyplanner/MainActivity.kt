package com.example.studyplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.studyplanner.ui.StudyViewModel
import com.example.studyplanner.ui.screens.AddSessionScreen
import com.example.studyplanner.ui.screens.HomeScreen
import com.example.studyplanner.ui.theme.StudyPlannerTheme

class MainActivity : ComponentActivity() {

    private val viewModel: StudyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val systemBarColor = 0xFF11100E.toInt()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(systemBarColor),
            navigationBarStyle = SystemBarStyle.dark(systemBarColor)
        )
        setContent {
            StudyPlannerTheme {
                val uiState by viewModel.uiState.collectAsState()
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
                            viewModel.saveSession(newSession, updatedExamDate)
                            showAddSession = false
                        }
                    )
                } else {
                    HomeScreen(
                        uiState = uiState,
                        onDateSelected = { selectedDate ->
                            viewModel.selectDate(selectedDate)
                        },
                        onToggleSessionCompleted = { sessionId ->
                            viewModel.toggleSessionCompleteById(sessionId)
                        },
                        onAddSessionClick = { showAddSession = true }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshForToday()
    }
}
