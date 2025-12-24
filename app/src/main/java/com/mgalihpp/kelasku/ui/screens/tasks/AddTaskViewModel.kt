package com.mgalihpp.kelasku.ui.screens.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mgalihpp.kelasku.data.model.Course
import com.mgalihpp.kelasku.data.model.Priority
import com.mgalihpp.kelasku.data.repository.AuthRepository
import com.mgalihpp.kelasku.data.repository.CourseRepository
import com.mgalihpp.kelasku.data.repository.PreferencesRepository
import com.mgalihpp.kelasku.data.repository.TaskRepository
import com.mgalihpp.kelasku.service.TaskScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class AddTaskUiState(
    val title: String = "",
    val description: String = "",
    val courseId: String? = null,
    val deadline: Long = getDefaultDeadline(),
    val priority: Priority = Priority.MEDIUM,
    val subTasks: List<String> = emptyList(),
    val courses: List<Course> = emptyList(),
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val isEdit: Boolean = false,
    val taskId: String? = null
)

private fun getDefaultDeadline(): Long {
    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_MONTH, 7) // Default: 1 week from now
    calendar.set(Calendar.HOUR_OF_DAY, 23)
    calendar.set(Calendar.MINUTE, 59)
    return calendar.timeInMillis
}

@HiltViewModel
class AddTaskViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val taskRepository: TaskRepository,
    private val courseRepository: CourseRepository,
    private val preferencesRepository: PreferencesRepository,
    private val taskScheduler: TaskScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTaskUiState())
    val uiState: StateFlow<AddTaskUiState> = _uiState.asStateFlow()

    private val userId: String
        get() = authRepository.currentUser?.id ?: ""

    init {
        loadCourses()
    }

    private fun loadCourses() {
        viewModelScope.launch {
            val selectedSemester = preferencesRepository.preferences.first().selectedSemester
            courseRepository.getCoursesByUser(userId).collect { courses ->
                // Filter courses by selected semester
                val filteredCourses = courses.filter { it.semester == selectedSemester }
                _uiState.update { it.copy(courses = filteredCourses) }
            }
        }
    }

    fun loadTask(taskId: String) {
        viewModelScope.launch {
            val task = taskRepository.getTaskById(taskId)
            task?.let { t ->
                val subTasks = taskRepository.getSubTasks(taskId).map { it.title }
                _uiState.update {
                    it.copy(
                        title = t.title,
                        description = t.description,
                        courseId = t.courseId,
                        deadline = t.deadline,
                        priority = t.priority,
                        subTasks = subTasks,
                        isEdit = true,
                        taskId = taskId
                    )
                }
            }
        }
    }

    fun updateTitle(title: String) {
        _uiState.update { it.copy(title = title) }
    }

    fun updateDescription(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun updateCourseId(courseId: String?) {
        _uiState.update { it.copy(courseId = courseId) }
    }

    fun updateDeadline(deadline: Long) {
        _uiState.update { it.copy(deadline = deadline) }
    }

    fun updatePriority(priority: Priority) {
        _uiState.update { it.copy(priority = priority) }
    }

    fun addSubTask() {
        _uiState.update { it.copy(subTasks = it.subTasks + "") }
    }

    fun updateSubTask(index: Int, value: String) {
        _uiState.update { state ->
            state.copy(
                subTasks = state.subTasks.mapIndexed { i, s ->
                    if (i == index) value else s
                }
            )
        }
    }

    fun removeSubTask(index: Int) {
        _uiState.update { state ->
            state.copy(subTasks = state.subTasks.filterIndexed { i, _ -> i != index })
        }
    }

    fun saveTask() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val state = _uiState.value
            val subTaskTitles = state.subTasks.filter { it.isNotBlank() }

            if (state.isEdit && state.taskId != null) {
                // Update existing task
                val existingTask = taskRepository.getTaskById(state.taskId)
                existingTask?.let { task ->
                    val updatedTask = task.copy(
                        title = state.title,
                        description = state.description,
                        courseId = state.courseId,
                        deadline = state.deadline,
                        priority = state.priority
                    )
                    
                    taskRepository.updateTask(updatedTask)

                    // Update schedule
                    taskScheduler.cancel(task) // Cancel old
                    taskScheduler.schedule(updatedTask) // Schedule new
                    
                    // Update sub-tasks
                    taskRepository.replaceSubTasks(task.id, subTaskTitles)
                }
            } else {
                // Create new task
                val newTask = taskRepository.createTask(
                    title = state.title,
                    description = state.description,
                    deadline = state.deadline,
                    priority = state.priority,
                    courseId = state.courseId,
                    userId = userId,
                    subTaskTitles = subTaskTitles
                )
                
                // Schedule notification
                taskScheduler.schedule(newTask)
            }

            _uiState.update { it.copy(isLoading = false, isSaved = true) }
        }
    }

    fun deleteTask() {
        viewModelScope.launch {
            _uiState.value.taskId?.let { id ->
                val task = taskRepository.getTaskById(id)
                task?.let {
                    taskScheduler.cancel(it)
                    taskRepository.deleteTask(it)
                    _uiState.update { it.copy(isSaved = true) }
                }
            }
        }
    }
}
