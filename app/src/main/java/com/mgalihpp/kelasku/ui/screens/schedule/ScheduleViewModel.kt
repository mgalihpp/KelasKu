package com.mgalihpp.kelasku.ui.screens.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mgalihpp.kelasku.data.model.CourseWithSchedules
import com.mgalihpp.kelasku.data.repository.AuthRepository
import com.mgalihpp.kelasku.data.repository.CourseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ScheduleUiState(
    val coursesWithSchedules: List<CourseWithSchedules> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class ScheduleViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val courseRepository: CourseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    private val userId: String
        get() = authRepository.currentUser?.id ?: ""

    init {
        loadCourses()
    }

    private fun loadCourses() {
        viewModelScope.launch {
            courseRepository.getCoursesWithSchedules(userId).collect { courses ->
                _uiState.update { 
                    it.copy(coursesWithSchedules = courses, isLoading = false) 
                }
            }
        }
    }

    fun deleteCourse(courseId: String) {
        viewModelScope.launch {
            val course = courseRepository.getCourseById(courseId)
            course?.let {
                courseRepository.deleteCourse(it)
            }
        }
    }
}
