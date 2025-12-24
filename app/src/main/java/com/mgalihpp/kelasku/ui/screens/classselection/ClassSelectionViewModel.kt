package com.mgalihpp.kelasku.ui.screens.classselection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mgalihpp.kelasku.data.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ClassSelectionUiState(
    val className: String = "",
    val semester: Int = 1,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false
)

@HiltViewModel
class ClassSelectionViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClassSelectionUiState())
    val uiState: StateFlow<ClassSelectionUiState> = _uiState.asStateFlow()

    fun updateClassName(name: String) {
        _uiState.update { it.copy(className = name) }
    }

    fun updateSemester(semester: Int) {
        _uiState.update { it.copy(semester = semester) }
    }

    fun saveClassAndSemester() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            preferencesRepository.setClassAndSemester(
                className = _uiState.value.className,
                semester = _uiState.value.semester
            )
            _uiState.update { it.copy(isLoading = false, isSaved = true) }
        }
    }
}
