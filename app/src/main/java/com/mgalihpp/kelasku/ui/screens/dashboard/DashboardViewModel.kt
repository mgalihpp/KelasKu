package com.mgalihpp.kelasku.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mgalihpp.kelasku.data.local.dao.PomodoroDao
import com.mgalihpp.kelasku.data.model.Course
import com.mgalihpp.kelasku.data.model.CourseSchedule
import com.mgalihpp.kelasku.data.model.Task
import com.mgalihpp.kelasku.data.repository.AuthRepository
import com.mgalihpp.kelasku.data.repository.CourseRepository
import com.mgalihpp.kelasku.data.repository.PreferencesRepository
import com.mgalihpp.kelasku.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

data class DashboardUiState(
    val userName: String = "Mahasiswa",
    val photoUrl: String? = null,
    val selectedClassName: String = "",
    val selectedSemester: Int = 1,
    val courses: List<Course> = emptyList(),
    val todaySchedules: List<CourseSchedule> = emptyList(),
    val pendingTasks: List<Task> = emptyList(),
    val overdueTasks: List<Task> = emptyList(),
    val pomodoroMinutesToday: Int = 0,
    val pomodoroMinutesWeek: Int = 0,
    val isLoading: Boolean = true
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val courseRepository: CourseRepository,
    private val taskRepository: TaskRepository,
    private val pomodoroDao: PomodoroDao,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val userId: String
        get() = authRepository.currentUser?.id ?: ""

    init {
        loadData()
    }

    private fun loadData() {
        // ... (calendar setup code omitted for brevity)
        val today = Calendar.getInstance()
        val dayOfWeek = when (today.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }

        // Get start and end of today
        val startOfToday = today.clone() as Calendar
        startOfToday.set(Calendar.HOUR_OF_DAY, 0)
        startOfToday.set(Calendar.MINUTE, 0)
        startOfToday.set(Calendar.SECOND, 0)
        startOfToday.set(Calendar.MILLISECOND, 0)

        val endOfToday = today.clone() as Calendar
        endOfToday.set(Calendar.HOUR_OF_DAY, 23)
        endOfToday.set(Calendar.MINUTE, 59)
        endOfToday.set(Calendar.SECOND, 59)

        // Get start of week
        val startOfWeek = today.clone() as Calendar
        startOfWeek.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        startOfWeek.set(Calendar.HOUR_OF_DAY, 0)
        startOfWeek.set(Calendar.MINUTE, 0)
        startOfWeek.set(Calendar.SECOND, 0)

        viewModelScope.launch {
            // Set user name and photo
            val currentUser = authRepository.currentUser
            _uiState.update { 
                it.copy(
                    userName = currentUser?.displayName ?: "Mahasiswa",
                    photoUrl = currentUser?.photoUrl
                ) 
            }
        }

        viewModelScope.launch {
            // Combine preferences with courses - filter by selected class and semester
            preferencesRepository.preferences.flatMapLatest { prefs ->
                _uiState.update { 
                    it.copy(
                        selectedClassName = prefs.selectedClassName,
                        selectedSemester = prefs.selectedSemester
                    )
                }
                
                // Use filtered query if class/semester is set, otherwise show all
                if (prefs.selectedClassName.isNotEmpty()) {
                    courseRepository.getCoursesByUserAndClassSemester(
                        userId, 
                        prefs.selectedClassName, 
                        prefs.selectedSemester
                    )
                } else {
                    courseRepository.getCoursesByUser(userId)
                }
            }.collect { courses ->
                _uiState.update { it.copy(courses = courses) }
            }
        }

        viewModelScope.launch {
            // Combine preferences with schedules - filter by selected class and semester
            preferencesRepository.preferences.flatMapLatest { prefs ->
                // Use filtered query if class/semester is set, otherwise show all
                if (prefs.selectedClassName.isNotEmpty()) {
                    courseRepository.getSchedulesByDayAndClassSemester(
                        dayOfWeek, 
                        userId,
                        prefs.selectedClassName,
                        prefs.selectedSemester
                    )
                } else {
                    courseRepository.getSchedulesByDay(dayOfWeek, userId)
                }
            }.collect { schedules ->
                // Sort by start time
                val sorted = schedules.sortedBy { it.startTime }
                _uiState.update { it.copy(todaySchedules = sorted) }
            }
        }

        viewModelScope.launch {
            // Combine preferences with tasks - filter by courses in selected class/semester
            combine(
                preferencesRepository.preferences,
                courseRepository.getCoursesByUser(userId)
            ) { prefs, allCourses ->
                // Get course IDs for selected class/semester
                val relevantCourseIds = if (prefs.selectedClassName.isNotEmpty()) {
                    allCourses
                        .filter { it.className == prefs.selectedClassName && it.semester == prefs.selectedSemester }
                        .map { it.id }
                        .toSet()
                } else {
                    allCourses.map { it.id }.toSet()
                }
                relevantCourseIds
            }.flatMapLatest { relevantCourseIds ->
                // Load pending tasks (next 7 days)
                val endOfNextWeek = (today.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, 7)
                }
                taskRepository.getTasksByDateRange(
                    userId, 
                    System.currentTimeMillis(), 
                    endOfNextWeek.timeInMillis
                ).map { tasks ->
                    // Filter tasks: show tasks from relevant courses OR tasks without courseId (general tasks)
                    tasks.filter { task ->
                        task.courseId == null || task.courseId in relevantCourseIds
                    }
                }
            }.collect { tasks ->
                _uiState.update { it.copy(pendingTasks = tasks, isLoading = false) }
            }
        }

        viewModelScope.launch {
            // Combine preferences with overdue tasks - filter by courses in selected class/semester
            combine(
                preferencesRepository.preferences,
                courseRepository.getCoursesByUser(userId)
            ) { prefs, allCourses ->
                // Get course IDs for selected class/semester
                val relevantCourseIds = if (prefs.selectedClassName.isNotEmpty()) {
                    allCourses
                        .filter { it.className == prefs.selectedClassName && it.semester == prefs.selectedSemester }
                        .map { it.id }
                        .toSet()
                } else {
                    allCourses.map { it.id }.toSet()
                }
                relevantCourseIds
            }.flatMapLatest { relevantCourseIds ->
                taskRepository.getOverdueTasks(userId).map { tasks ->
                    // Filter tasks: show tasks from relevant courses OR tasks without courseId (general tasks)
                    tasks.filter { task ->
                        task.courseId == null || task.courseId in relevantCourseIds
                    }
                }
            }.collect { tasks ->
                _uiState.update { it.copy(overdueTasks = tasks) }
            }
        }

        viewModelScope.launch {
            // Load pomodoro stats
            val todayMinutes = pomodoroDao.getTotalMinutesInRange(
                userId,
                startOfToday.timeInMillis,
                endOfToday.timeInMillis
            )
            val weekMinutes = pomodoroDao.getTotalMinutesInRange(
                userId,
                startOfWeek.timeInMillis,
                endOfToday.timeInMillis
            )
            _uiState.update { 
                it.copy(
                    pomodoroMinutesToday = todayMinutes,
                    pomodoroMinutesWeek = weekMinutes
                ) 
            }
        }
    }

    fun toggleTaskCompletion(taskId: String, isCompleted: Boolean) {
        viewModelScope.launch {
            taskRepository.toggleTaskCompletion(taskId, isCompleted)
        }
    }

    fun updateClassAndSemester(className: String, semester: Int) {
        viewModelScope.launch {
            preferencesRepository.setClassAndSemester(className, semester)
            // No need to call loadData() - the reactive flows will automatically update
        }
    }
}
