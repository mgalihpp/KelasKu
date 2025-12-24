package com.mgalihpp.kelasku.ui.screens.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mgalihpp.kelasku.data.model.WeekType
import com.mgalihpp.kelasku.data.repository.AuthRepository
import com.mgalihpp.kelasku.data.repository.CourseRepository
import com.mgalihpp.kelasku.data.repository.PreferencesRepository
import com.mgalihpp.kelasku.data.repository.ScheduleInput
import com.mgalihpp.kelasku.ui.theme.CourseColors
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

import androidx.compose.ui.graphics.toArgb

data class AddCourseUiState(
    val name: String = "",
    val lecturer: String = "",
    val room: String = "",
    val credits: Int = 0,
    val color: Long = (CourseColors.first().toArgb().toLong() and 0xFFFFFFFFL),
    val className: String = "", // e.g., "IF-B", "SI-2A"
    val semester: Int = 1, // Semester 1-14
    val schedules: List<ScheduleInputState> = listOf(ScheduleInputState()),
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val isEdit: Boolean = false,
    val courseId: String? = null
)

@HiltViewModel
class AddCourseViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val courseRepository: CourseRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddCourseUiState())
    val uiState: StateFlow<AddCourseUiState> = _uiState.asStateFlow()

    private val userId: String
        get() = authRepository.currentUser?.id ?: ""

    init {
        loadDefaultClassAndSemester()
    }

    private fun loadDefaultClassAndSemester() {
        viewModelScope.launch {
            preferencesRepository.preferences.first().let { prefs ->
                _uiState.update {
                    it.copy(
                        className = prefs.selectedClassName,
                        semester = prefs.selectedSemester
                    )
                }
            }
        }
    }

    fun loadCourse(courseId: String) {
        viewModelScope.launch {
            val course = courseRepository.getCourseById(courseId)
            course?.let { c ->
                courseRepository.getCoursesWithSchedules(userId).first()
                    .find { it.course.id == courseId }
                    ?.let { cws ->
                        _uiState.update {
                            it.copy(
                                name = c.name,
                                lecturer = c.lecturer,
                                room = c.room,
                                credits = c.credits,
                                color = c.color,
                                className = c.className,
                                semester = c.semester,
                                schedules = cws.schedules.map { s ->
                                    ScheduleInputState(
                                        dayOfWeek = s.dayOfWeek,
                                        startTime = s.startTime,
                                        endTime = s.endTime,
                                        weekType = s.weekType
                                    )
                                }.ifEmpty { listOf(ScheduleInputState()) },
                                isEdit = true,
                                courseId = courseId
                            )
                        }
                    }
            }
        }
    }

    fun updateName(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    fun updateLecturer(lecturer: String) {
        _uiState.update { it.copy(lecturer = lecturer) }
    }

    fun updateRoom(room: String) {
        _uiState.update { it.copy(room = room) }
    }

    fun updateCredits(credits: Int) {
        _uiState.update { it.copy(credits = credits) }
    }

    fun updateColor(color: Long) {
        _uiState.update { it.copy(color = color) }
    }

    fun updateClassName(className: String) {
        _uiState.update { it.copy(className = className) }
    }

    fun updateSemester(semester: Int) {
        _uiState.update { it.copy(semester = semester.coerceIn(1, 14)) }
    }

    fun addSchedule() {
        _uiState.update { 
            it.copy(schedules = it.schedules + ScheduleInputState()) 
        }
    }

    fun removeSchedule(index: Int) {
        _uiState.update { 
            it.copy(schedules = it.schedules.filterIndexed { i, _ -> i != index })
        }
    }

    fun updateScheduleDay(index: Int, day: Int) {
        _uiState.update { state ->
            state.copy(
                schedules = state.schedules.mapIndexed { i, s ->
                    if (i == index) s.copy(dayOfWeek = day) else s
                }
            )
        }
    }

    fun updateScheduleStartTime(index: Int, time: String) {
        _uiState.update { state ->
            state.copy(
                schedules = state.schedules.mapIndexed { i, s ->
                    if (i == index) s.copy(startTime = time) else s
                }
            )
        }
    }

    fun updateScheduleEndTime(index: Int, time: String) {
        _uiState.update { state ->
            state.copy(
                schedules = state.schedules.mapIndexed { i, s ->
                    if (i == index) s.copy(endTime = time) else s
                }
            )
        }
    }

    fun updateScheduleWeekType(index: Int, weekType: WeekType) {
        _uiState.update { state ->
            state.copy(
                schedules = state.schedules.mapIndexed { i, s ->
                    if (i == index) s.copy(weekType = weekType) else s
                }
            )
        }
    }

    fun saveCourse() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val state = _uiState.value
            val scheduleInputs = state.schedules
                .filter { it.startTime.isNotBlank() && it.endTime.isNotBlank() }
                .map { 
                    ScheduleInput(
                        dayOfWeek = it.dayOfWeek,
                        startTime = it.startTime,
                        endTime = it.endTime,
                        weekType = it.weekType
                    )
                }

            if (state.isEdit && state.courseId != null) {
                // Update existing course
                val existingCourse = courseRepository.getCourseById(state.courseId)
                existingCourse?.let {
                    courseRepository.updateCourse(
                        it.copy(
                            name = state.name,
                            lecturer = state.lecturer,
                            room = state.room,
                            credits = state.credits,
                            color = state.color,
                            className = state.className,
                            semester = state.semester
                        )
                    )
                    courseRepository.updateSchedules(state.courseId, scheduleInputs)
                }
            } else {
                // Create new course
                courseRepository.createCourse(
                    name = state.name,
                    lecturer = state.lecturer,
                    room = state.room,
                    credits = state.credits,
                    color = state.color,
                    userId = userId,
                    schedules = scheduleInputs,
                    className = state.className,
                    semester = state.semester
                )
            }

            _uiState.update { it.copy(isLoading = false, isSaved = true) }
        }
    }

    fun deleteCourse() {
        viewModelScope.launch {
            _uiState.value.courseId?.let { id ->
                val course = courseRepository.getCourseById(id)
                course?.let {
                    courseRepository.deleteCourse(it)
                    _uiState.update { it.copy(isSaved = true) }
                }
            }
        }
    }
}
