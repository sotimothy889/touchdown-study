package com.ts.touchdownstudy.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ts.touchdownstudy.ui.components.StartSessionFormCard
import com.ts.touchdownstudy.ui.components.TableSeatsDisplay
import com.ts.touchdownstudy.ui.components.TimerDisplay
import com.ts.touchdownstudy.viewmodel.TimerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerScreen(
    viewModel: TimerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.loadTable()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Touchdown Study") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Center of table summary card
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (uiState.studyingCount > 1) {
                            "${uiState.studyingCount} others locked in"
                        } else if (uiState.studyingCount == 1) {
                            "${uiState.seats[0].username} is also locked in"
                        } else {
                            "Be the first to lock in"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Table seats section taking the middle weight space
            TableSeatsDisplay(
                followingCount = uiState.followingCount,
                seats = uiState.seats,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            // AnimatedContent (StartSessionFormCard / TimerDisplay) with fade transition for smooth height handling
            AnimatedContent(
                targetState = uiState.isSessionActive,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                modifier = Modifier.fillMaxWidth()
            ) { isSessionActive ->
                if (isSessionActive) {
                    TimerDisplay(
                        elapsedSeconds = uiState.elapsedSeconds,
                        onEndSession = viewModel::endSession,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    StartSessionFormCard(
                        subjectInput = uiState.subjectInput,
                        noteInput = uiState.noteInput,
                        onSubjectChanged = viewModel::onSubjectChanged,
                        onNoteChanged = viewModel::onNoteChanged,
                        onStartSession = viewModel::startSession,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
