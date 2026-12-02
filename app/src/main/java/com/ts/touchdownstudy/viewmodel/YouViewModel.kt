package com.ts.touchdownstudy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ts.touchdownstudy.data.repository.StudyRepository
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
    val startedAt: String,
    val endedAt: String?,
    val minutesFormatted: String
)

data class YouUiState(
    val username: String? = null,
    val todayMinutesFormatted: String = "0m",
    val weekMinutesFormatted: String = "0m",
    val streakDays: Int = 0,
    val last7Days: List<DayStatDisplay> = emptyList(),
    val recentSessions: List<SessionDisplay> = emptyList(),
    val followUsername: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class YouViewModel @Inject constructor(
    private val repository: StudyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(YouUiState(username = repository.currentUsername))
    val uiState: StateFlow<YouUiState> = _uiState.asStateFlow()

    init {
        loadStats()
    }

    fun loadStats() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            try {
                val stats = repository.getUserStats()
                _uiState.update {
                    it.copy(
                        todayMinutesFormatted = repository.formatMinutesToHoursAndMins(stats.todayMinutes),
                        weekMinutesFormatted = repository.formatMinutesToHoursAndMins(stats.weekMinutes),
                        streakDays = stats.streakDays,
                        last7Days = stats.last7Days.map { d ->
                            DayStatDisplay(
                                day = d.day,
                                minutesFormatted = repository.formatMinutesToHoursAndMins(d.minutes)
                            )
                        },
                        recentSessions = stats.recentSessions.map { s ->
                            SessionDisplay(
                                id = s.id,
                                userId = s.userId,
                                subject = s.subject,
                                note = s.note,
                                status = s.status,
                                startedAt = s.startedAt,
                                endedAt = s.endedAt,
                                minutesFormatted = repository.formatMinutesToHoursAndMins(s.minutes)
                            )
                        },
                        isLoading = false
                    )
                }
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
                        errorMessage = e.localizedMessage ?: "Failed to unfollow user"
                    )
                }
            }
        }
    }
}
