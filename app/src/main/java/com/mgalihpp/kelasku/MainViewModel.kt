package com.mgalihpp.kelasku

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mgalihpp.kelasku.data.repository.AuthRepository
import com.mgalihpp.kelasku.data.repository.AuthState
import com.mgalihpp.kelasku.data.repository.CourseRepository
import com.mgalihpp.kelasku.data.repository.PreferencesRepository
import com.mgalihpp.kelasku.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers

import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MainUiState(
    val isLoading: Boolean = true,
    val hasCompletedOnboarding: Boolean = false,
    val hasSelectedClass: Boolean = false,
    val selectedSemester: Int = 1,
    val selectedClassName: String = "",
    val authState: AuthState = AuthState.Loading
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val preferencesRepository: PreferencesRepository,
    private val courseRepository: CourseRepository,
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    val isDarkMode: StateFlow<Boolean?> = preferencesRepository.preferences
        .map { it.isDarkMode }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        loadPreferences()
        observeAuthState()
    }

    private fun loadPreferences() {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                _uiState.update { 
                    it.copy(
                        hasCompletedOnboarding = prefs.hasCompletedOnboarding,
                        hasSelectedClass = prefs.hasSelectedClass,
                        selectedSemester = prefs.selectedSemester,
                        selectedClassName = prefs.selectedClassName,
                        isLoading = false
                    ) 
                }
            }
        }
    }

    private fun observeAuthState() {
        viewModelScope.launch {
            authRepository.authState.collect { state ->
                _uiState.update { it.copy(authState = state) }
                
                if (state is AuthState.Authenticated) {
                    launch(Dispatchers.IO) {
                        try {
                            // First, push any local changes that happened while offline
                            courseRepository.syncToFirestore(state.user.id)
                            taskRepository.syncToFirestore(state.user.id)
                            
                            // Then fetch latest data from cloud
                            courseRepository.fetchFromFirestore(state.user.id)
                            taskRepository.fetchFromFirestore(state.user.id)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }
        }
    }
}
