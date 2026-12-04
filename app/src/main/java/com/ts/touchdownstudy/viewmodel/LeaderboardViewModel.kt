package com.ts.touchdownstudy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ts.touchdownstudy.data.repository.StudyRepository
import com.ts.touchdownstudy.model.LeaderboardRankingItem
import com.ts.touchdownstudy.model.LeaderboardResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LeaderboardDisplayItem(
    val rank: Int,
    val id: Int,
    val username: String,
    val minutesFormatted: String
)

data class LeaderboardUiState(
    val period: String = "today", // "today" or "week"
    val rankings: List<LeaderboardDisplayItem> = emptyList(),
    val currentUserId: Int = -1,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class LeaderboardViewModel @Inject constructor(
    private val repository: StudyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LeaderboardUiState(currentUserId = repository.currentUserId))
    val uiState: StateFlow<LeaderboardUiState> = _uiState.asStateFlow()

    init {
        loadLeaderboard("today")
    }

    fun setPeriod(period: String) {
        loadLeaderboard(period)
    }

    fun loadLeaderboard(period: String = uiState.value.period) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, period = period) }
            try {
                val response = fetchLeaderboardResponse(period)
                val rankings = processLeaderboardRankings(response.rankings)
                _uiState.update {
                    it.copy(
                        period = response.period,
                        rankings = rankings,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                handleLeaderboardError(e)
            }
        }
    }

    private suspend fun fetchLeaderboardResponse(period: String): LeaderboardResponse {
        return repository.getLeaderboard(period)
    }

    private fun processLeaderboardRankings(rawRankings: List<LeaderboardRankingItem>): List<LeaderboardDisplayItem> {
        return rawRankings.map { item ->
            LeaderboardDisplayItem(
                rank = item.rank,
                id = item.id,
                username = item.username,
                minutesFormatted = repository.formatMinutesToHoursAndMins(item.minutes)
            )
        }
    }

    private fun handleLeaderboardError(e: Exception) {
        _uiState.update {
            it.copy(
                isLoading = false,
                errorMessage = e.localizedMessage ?: "Failed to load leaderboard"
            )
        }
    }
}
