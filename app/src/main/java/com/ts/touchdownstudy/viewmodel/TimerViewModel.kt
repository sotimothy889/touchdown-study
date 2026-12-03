package com.ts.touchdownstudy.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ts.touchdownstudy.data.repository.StudyRepository
import com.ts.touchdownstudy.model.SeatUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SeatDisplayItem(
    val id: Int,
    val username: String,
    val status: String,
    val subject: String?,
    val note: String?,
    val startedAt: Long?,
    val minutesTodayFormatted: String
)

data class TimerUiState(
    val me: SeatUser? = null,
    val seats: List<SeatDisplayItem> = emptyList(),
    val studyingCount: Int = 0,
    val followingCount: Int = 0,
    val extraStudying: Int = 0,
    val isSessionActive: Boolean = false,
    val isStarting: Boolean = false, // New boolean field added to uiState as requested
    val activeSessionId: Int? = null,
    val elapsedSeconds: Int = 0,
    val subjectInput: String = "",
    val noteInput: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class TimerViewModel @Inject constructor(
    private val repository: StudyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimerUiState())
    val uiState: StateFlow<TimerUiState> = _uiState.asStateFlow()

    private var pollJob: Job? = null
    private var timerJob: Job? = null

    init {
        loadTable()
        startPolling()
    }

    fun loadTable() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val table = repository.getTable()
                val activeId = repository.activeSessionId
                val isStudying = table.me.status == "studying" || activeId != null
                val seatDisplays = table.seats.map { seat ->
                    SeatDisplayItem(
                        id = seat.id,
                        username = seat.username,
                        status = seat.status,
                        subject = seat.subject,
                        note = seat.note,
                        startedAt = seat.startedAt,
                        minutesTodayFormatted = repository.formatMinutesToHoursAndMins(seat.minutesToday)
                    )
                }
                _uiState.update {
                    it.copy(
                        me = table.me,
                        seats = seatDisplays,
                        studyingCount = table.studyingCount,
                        followingCount = table.followingCount,
                        extraStudying = table.extraStudying,
//                        isSessionActive = isStudying,
                        activeSessionId = activeId,
                        isLoading = false
                    )
                }
                if (isStudying && timerJob == null) {
                    startTicker()
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Failed to load table"
                    )
                }
            }
        }
    }

    private fun startPolling() {
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            while (true) {
                delay(30000L) // Re-fetch about every 30 seconds
                try {
                    val table = repository.getTable()
                    val seatDisplays = table.seats.map { seat ->
                        SeatDisplayItem(
                            id = seat.id,
                            username = seat.username,
                            status = seat.status,
                            subject = seat.subject,
                            note = seat.note,
                            startedAt = seat.startedAt,
                            minutesTodayFormatted = repository.formatMinutesToHoursAndMins(seat.minutesToday)
                        )
                    }
                    _uiState.update {
                        it.copy(
                            me = table.me,
                            seats = seatDisplays,
                            studyingCount = table.studyingCount,
                            followingCount = table.followingCount,
                            extraStudying = table.extraStudying
                        )
                    }
                } catch (e: Exception) {
                    // Ignore background poll errors
                }
            }
        }
    }

    fun onSubjectChanged(subject: String) {
        if (subject.length <= 30) {
            _uiState.update { it.copy(subjectInput = subject) }
        }
    }

    fun onNoteChanged(note: String) {
        if (note.length <= 60) {
            _uiState.update { it.copy(noteInput = note) }
        }
    }

    fun startSession() {

        Log.d("here", "starting session")

        val subject = uiState.value.subjectInput.takeIf { it.isNotBlank() }
        val note = uiState.value.noteInput.takeIf { it.isNotBlank() }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, isStarting = true) }
            try {
                val session = repository.startSession(subject, note)
                _uiState.update {
                    it.copy(
                        isSessionActive = true,
                        activeSessionId = session.id,
                        elapsedSeconds = 0,
                        isLoading = false,
                        isStarting = false
                    )
                }
                startTicker()
                loadTable()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isStarting = false,
                        errorMessage = e.localizedMessage ?: "Failed to start session"
                    )
                }
            }
        }
    }

    fun endSession() {

        Log.d("here", "going to load table")
        val sessionId = uiState.value.activeSessionId ?: run {
            viewModelScope.launch {
                stopTicker()
                _uiState.update {
                    it.copy(
                        isSessionActive = false,
                        activeSessionId = null,
                        elapsedSeconds = 0,
                        subjectInput = "",
                        noteInput = "",
                        isLoading = false
                    )
                }
                loadTable()
            }
            return
        }

        Log.d("here", "going to call api")
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {

                Log.d("try", "try")
                repository.endSession(sessionId)
                stopTicker()
                Log.d("here", "here")
                _uiState.update {
                    it.copy(
                        isSessionActive = false,
                        activeSessionId = null,
                        elapsedSeconds = 0,
                        subjectInput = "",
                        noteInput = "",
                        isLoading = false
                    )
                }
                loadTable()
            } catch (e: Exception) {

                Log.d("here", "errored")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Failed to end session"
                    )
                }
            }
        }
    }

    private fun startTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.isSessionActive) {
                delay(1000L)
                _uiState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
            }
        }
    }

    private fun stopTicker() {
        timerJob?.cancel()
        timerJob = null
    }

    override fun onCleared() {
        super.onCleared()
        pollJob?.cancel()
        stopTicker()
    }
}
