package com.mgalihpp.kelasku.ui.screens.pomodoro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mgalihpp.kelasku.data.local.dao.PomodoroDao
import com.mgalihpp.kelasku.data.model.PomodoroSession
import com.mgalihpp.kelasku.data.model.PomodoroType
import com.mgalihpp.kelasku.data.repository.AuthRepository
import com.mgalihpp.kelasku.data.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

enum class SessionType {
    WORK,
    SHORT_BREAK,
    LONG_BREAK
}

data class PomodoroUiState(
    val sessionType: SessionType = SessionType.WORK,
    val remainingSeconds: Int = 25 * 60,
    val totalSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val completedSessions: Int = 0,
    val workDuration: Int = 25,
    val breakDuration: Int = 5,
    val longBreakDuration: Int = 15,
    val todayMinutes: Int = 0,
    val weekMinutes: Int = 0
)

@HiltViewModel
class PomodoroViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val pomodoroDao: PomodoroDao,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PomodoroUiState())
    val uiState: StateFlow<PomodoroUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var sessionStartTime: Long = 0

    private val userId: String
        get() = authRepository.currentUser?.id ?: ""

    init {
        loadPreferences()
        loadStats()
    }

    private fun loadPreferences() {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                val workDuration = prefs.pomodoroWorkDuration
                val breakDuration = prefs.pomodoroBreakDuration
                val longBreakDuration = prefs.pomodoroLongBreakDuration

                _uiState.update { state ->
                    if (!state.isRunning) {
                        val totalSeconds = when (state.sessionType) {
                            SessionType.WORK -> workDuration * 60
                            SessionType.SHORT_BREAK -> breakDuration * 60
                            SessionType.LONG_BREAK -> longBreakDuration * 60
                        }
                        state.copy(
                            workDuration = workDuration,
                            breakDuration = breakDuration,
                            longBreakDuration = longBreakDuration,
                            totalSeconds = totalSeconds,
                            remainingSeconds = totalSeconds
                        )
                    } else {
                        state.copy(
                            workDuration = workDuration,
                            breakDuration = breakDuration,
                            longBreakDuration = longBreakDuration
                        )
                    }
                }
            }
        }
    }

    private fun loadStats() {
        viewModelScope.launch {
            val today = Calendar.getInstance()
            val startOfToday = today.clone() as Calendar
            startOfToday.set(Calendar.HOUR_OF_DAY, 0)
            startOfToday.set(Calendar.MINUTE, 0)
            startOfToday.set(Calendar.SECOND, 0)

            val endOfToday = today.clone() as Calendar
            endOfToday.set(Calendar.HOUR_OF_DAY, 23)
            endOfToday.set(Calendar.MINUTE, 59)
            endOfToday.set(Calendar.SECOND, 59)

            val startOfWeek = today.clone() as Calendar
            startOfWeek.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            startOfWeek.set(Calendar.HOUR_OF_DAY, 0)
            startOfWeek.set(Calendar.MINUTE, 0)

            val todayMinutes = pomodoroDao.getTotalMinutesInRange(
                userId, startOfToday.timeInMillis, endOfToday.timeInMillis
            )
            val todaySessions = pomodoroDao.getSessionCountInRange(
                userId, startOfToday.timeInMillis, endOfToday.timeInMillis
            )
            val weekMinutes = pomodoroDao.getTotalMinutesInRange(
                userId, startOfWeek.timeInMillis, endOfToday.timeInMillis
            )

            _uiState.update {
                it.copy(
                    todayMinutes = todayMinutes,
                    weekMinutes = weekMinutes,
                    completedSessions = todaySessions
                )
            }
        }
    }

    fun startTimer() {
        if (_uiState.value.isRunning) return

        sessionStartTime = System.currentTimeMillis()
        _uiState.update { it.copy(isRunning = true) }

        timerJob = viewModelScope.launch {
            while (_uiState.value.remainingSeconds > 0 && _uiState.value.isRunning) {
                delay(1000)
                _uiState.update { it.copy(remainingSeconds = it.remainingSeconds - 1) }
            }

            if (_uiState.value.remainingSeconds <= 0) {
                onSessionComplete()
            }
        }
    }

    fun pauseTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(isRunning = false) }
    }

    fun resetTimer() {
        timerJob?.cancel()
        val state = _uiState.value
        val totalSeconds = when (state.sessionType) {
            SessionType.WORK -> state.workDuration * 60
            SessionType.SHORT_BREAK -> state.breakDuration * 60
            SessionType.LONG_BREAK -> state.longBreakDuration * 60
        }
        _uiState.update {
            it.copy(
                isRunning = false,
                remainingSeconds = totalSeconds,
                totalSeconds = totalSeconds
            )
        }
    }

    fun skipSession() {
        timerJob?.cancel()
        moveToNextSession()
    }

    fun setSessionType(type: SessionType) {
        // Only allow switching if timer is not running
        if (_uiState.value.isRunning) {
            // Stop the current timer first
            timerJob?.cancel()
            _uiState.update { it.copy(isRunning = false) }
        }

        val state = _uiState.value
        val totalSeconds = when (type) {
            SessionType.WORK -> state.workDuration * 60
            SessionType.SHORT_BREAK -> state.breakDuration * 60
            SessionType.LONG_BREAK -> state.longBreakDuration * 60
        }

        _uiState.update {
            it.copy(
                sessionType = type,
                remainingSeconds = totalSeconds,
                totalSeconds = totalSeconds
            )
        }
    }

    private fun onSessionComplete() {
        val state = _uiState.value

        // Save session if it was a work session
        if (state.sessionType == SessionType.WORK) {
            viewModelScope.launch {
                val session = PomodoroSession(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    startTime = sessionStartTime,
                    endTime = System.currentTimeMillis(),
                    duration = state.workDuration,
                    type = PomodoroType.WORK
                )
                pomodoroDao.insertSession(session)
                
                _uiState.update {
                    it.copy(
                        completedSessions = it.completedSessions + 1,
                        todayMinutes = it.todayMinutes + state.workDuration
                    )
                }
            }
        }

        moveToNextSession()
    }

    private fun moveToNextSession() {
        val state = _uiState.value
        val nextSessionType = when (state.sessionType) {
            SessionType.WORK -> {
                // After every 4 work sessions, take a long break
                if ((state.completedSessions + 1) % 4 == 0) {
                    SessionType.LONG_BREAK
                } else {
                    SessionType.SHORT_BREAK
                }
            }
            SessionType.SHORT_BREAK, SessionType.LONG_BREAK -> SessionType.WORK
        }

        val totalSeconds = when (nextSessionType) {
            SessionType.WORK -> state.workDuration * 60
            SessionType.SHORT_BREAK -> state.breakDuration * 60
            SessionType.LONG_BREAK -> state.longBreakDuration * 60
        }

        _uiState.update {
            it.copy(
                sessionType = nextSessionType,
                remainingSeconds = totalSeconds,
                totalSeconds = totalSeconds,
                isRunning = false
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
