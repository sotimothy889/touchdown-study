package com.ts.touchdownstudy.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ts.touchdownstudy.ui.components.StartSessionFormCard
import com.ts.touchdownstudy.ui.components.TableSeatsDisplay
import com.ts.touchdownstudy.ui.components.TimerDisplay
import com.ts.touchdownstudy.viewmodel.TimerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerScreen(
    onLeaderboardClick: () -> Unit,
    onYouClick: () -> Unit,
    viewModel: TimerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Locked In Table") },
                actions = {
                    TextButton(onClick = onYouClick) {
                        Text("You")
                    }
                    TextButton(onClick = onLeaderboardClick) {
                        Text("Leaderboard")
                    }
                }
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
                        text = "${uiState.studyingCount} of ${uiState.followingCount} locked in",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (uiState.extraStudying > 0) {
                        Text(
                            text = "+${uiState.extraStudying} more",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Conditional active timer vs start session form
            if (uiState.isSessionActive) {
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

            // Table seats section refactored into TableSeatsDisplay component
            TableSeatsDisplay(
                followingCount = uiState.followingCount,
                seats = uiState.seats,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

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
