package com.ts.touchdownstudy.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ts.touchdownstudy.ui.components.FollowUnfollowCard
import com.ts.touchdownstudy.ui.components.LastSevenDaysChart
import com.ts.touchdownstudy.ui.components.RecentSessionsList
import com.ts.touchdownstudy.ui.components.ThemePickerCard
import com.ts.touchdownstudy.ui.components.UserStatsDisplay
import com.ts.touchdownstudy.viewmodel.YouViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YouScreen(
    viewModel: YouViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.loadStats()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("You: ${uiState.username ?: ""}") }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading && uiState.todayMinutesFormatted == "0m") {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        UserStatsDisplay(
                            todayMinutes = uiState.todayMinutesFormatted,
                            weekMinutes = uiState.weekMinutesFormatted,
                            streakDays = uiState.streakDaysFormatted
                        )
                    }
                    item {
                        FollowUnfollowCard(
                            followUsername = uiState.followUsername,
                            onFollowUsernameChanged = viewModel::onFollowUsernameChanged,
                            onFollowClick = viewModel::followUser,
                            onUnfollowClick = viewModel::unfollowUser,
                            errorMessage = uiState.errorMessage,
                            successMessage = uiState.successMessage
                        )
                    }
                    item {
                        LastSevenDaysChart(chartModel = uiState.chartModel)
                    }
                    item {
                        RecentSessionsList(recentSessions = uiState.recentSessions)
                    }
                    item {
                        ThemePickerCard(
                            selectedIndex = uiState.selectedThemeIndex,
                            onThemeSelected = viewModel::setThemeIndex
                        )
                    }
                }
            }
        }
    }
}
