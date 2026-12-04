package com.ts.touchdownstudy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ts.touchdownstudy.data.repository.StudyRepository
import com.ts.touchdownstudy.model.UserStatsResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DayStatDisplay(
    val day: String,
    val minutesFormatted: String
)

data class SessionDisplay(
    val id: Int,
    val userId: Int,
    val subject: String?,
    val note: String?,
    val status: String,
    val startedAtFormatted: String,
    val endedAtFormatted: String?,
    val minutesFormatted: String
)

data class YouUiState(
    val username: String? = null,
    val todayMinutesFormatted: String = "0m",
    val weekMinutesFormatted: String = "0m",
    val streakDaysFormatted: String = "0d",
    val chartModel: StudyRepository.ChartModel = StudyRepository.ChartModel(emptyList(), emptyList()),
    val recentSessions: List<SessionDisplay> = emptyList(),
    val selectedThemeIndex: Int = 0,
    val followUsername: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class YouViewModel @Inject constructor(
    private val repository: StudyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        YouUiState(
            username = repository.currentUsername,
            selectedThemeIndex = repository.selectedThemeIndex
        )
    )
    val uiState: StateFlow<YouUiState> = _uiState.asStateFlow()

    init {
        loadStats()
    }

    fun setThemeIndex(index: Int) {
        repository.setThemeIndex(index)
        _uiState.update { it.copy(selectedThemeIndex = index) }
    }

    fun loadStats() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            try {
                val stats = fetchUserStats()
                val processedState = processStats(stats)
                _uiState.update { processedState }
            } catch (e: Exception) {
                handleStatsError(e)
            }
        }
    }

    private suspend fun fetchUserStats(): UserStatsResponse {
        return repository.getUserStats()
    }

    private fun processStats(stats: UserStatsResponse): YouUiState {
        val chartModel = repository.calculateChartData(stats.last7Days)
        val recentSessions = stats.recentSessions.map { s ->
            SessionDisplay(
                id = s.id,
                userId = s.userId,
                subject = s.subject,
                note = s.note,
                status = s.status,
                startedAtFormatted = repository.parseTimestampToString(s.startedAt),
                endedAtFormatted = repository.parseTimestampToString(s.endedAt),
                minutesFormatted = repository.formatMinutesToHoursAndMins(s.minutes)
            )
        }
        return _uiState.value.copy(
            todayMinutesFormatted = repository.formatMinutesToHoursAndMins(stats.todayMinutes),
            weekMinutesFormatted = repository.formatMinutesToHoursAndMins(stats.weekMinutes),
            streakDaysFormatted = "${stats.streakDays}d",
            chartModel = chartModel,
            recentSessions = recentSessions,
            isLoading = false
        )
    }

    private fun handleStatsError(e: Exception) {
        _uiState.update {
            it.copy(
                isLoading = false,
                errorMessage = e.localizedMessage ?: "Failed to load stats"
            )
        }
    }

    fun onFollowUsernameChanged(username: String) {
        _uiState.update { it.copy(followUsername = username, errorMessage = null, successMessage = null) }
    }

    fun followUser() {
        val target = uiState.value.followUsername.trim()
        if (target.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Enter a username to follow") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            try {
                val res = repository.followUser(target)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        followUsername = "",
                        successMessage = "Successfully followed ${res.username}!"
                    )
                }
                loadStats()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Failed to follow user"
                    )
                }
            }
        }
    }

    fun unfollowUser() {
        val target = uiState.value.followUsername.trim()
        if (target.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Enter a username to unfollow") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            try {
                val res = repository.unfollowUser(target)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        followUsername = "",
                        successMessage = "Successfully unfollowed ${res.username}."
                    )
                }
                loadStats()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Failed to load stats"
                    )
                }
            }
        }
    }
}
