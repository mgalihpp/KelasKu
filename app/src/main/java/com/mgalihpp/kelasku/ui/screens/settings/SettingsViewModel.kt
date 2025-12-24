package com.mgalihpp.kelasku.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mgalihpp.kelasku.data.repository.AuthRepository
import com.mgalihpp.kelasku.data.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val isDarkMode: Boolean? = null,
    val notificationsEnabled: Boolean = true,
    val reminderBefore1Day: Boolean = true,
    val reminderBefore1Hour: Boolean = true,
    val pomodoroWork: Int = 25,
    val pomodoroBreak: Int = 5,
    val pomodoroLongBreak: Int = 15
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadUserInfo()
        loadPreferences()
    }

    private fun loadUserInfo() {
        authRepository.currentUser?.let { user ->
            _uiState.update {
                it.copy(
                    displayName = user.displayName,
                    email = user.email,
                    photoUrl = user.photoUrl
                )
            }
        }
    }

    private fun loadPreferences() {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                _uiState.update {
                    it.copy(
                        isDarkMode = prefs.isDarkMode,
                        notificationsEnabled = prefs.notificationsEnabled,
                        reminderBefore1Day = prefs.reminderBefore1Day,
                        reminderBefore1Hour = prefs.reminderBefore1Hour,
                        pomodoroWork = prefs.pomodoroWorkDuration,
                        pomodoroBreak = prefs.pomodoroBreakDuration,
                        pomodoroLongBreak = prefs.pomodoroLongBreakDuration
                    )
                }
            }
        }
    }

    fun setDarkMode(isDarkMode: Boolean?) {
        viewModelScope.launch {
            preferencesRepository.setDarkMode(isDarkMode)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setNotificationsEnabled(enabled)
        }
    }

    fun setReminder1Day(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setReminderSettings(
                enabled,
                _uiState.value.reminderBefore1Hour
            )
        }
    }

    fun setReminder1Hour(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setReminderSettings(
                _uiState.value.reminderBefore1Day,
                enabled
            )
        }
    }

    fun setPomodoroWork(minutes: Int) {
        viewModelScope.launch {
            preferencesRepository.setPomodoroSettings(
                minutes,
                _uiState.value.pomodoroBreak,
                _uiState.value.pomodoroLongBreak
            )
        }
    }

    fun setPomodoroBreak(minutes: Int) {
        viewModelScope.launch {
            preferencesRepository.setPomodoroSettings(
                _uiState.value.pomodoroWork,
                minutes,
                _uiState.value.pomodoroLongBreak
            )
        }
    }

    fun setPomodoroLongBreak(minutes: Int) {
        viewModelScope.launch {
            preferencesRepository.setPomodoroSettings(
                _uiState.value.pomodoroWork,
                _uiState.value.pomodoroBreak,
                minutes
            )
        }
    }

    fun signOut() {
        authRepository.signOut()
    }

    fun updateDisplayName(newName: String) {
        viewModelScope.launch {
            authRepository.updateProfile(newName)
            loadUserInfo() // Refresh UI
        }
    }
}
