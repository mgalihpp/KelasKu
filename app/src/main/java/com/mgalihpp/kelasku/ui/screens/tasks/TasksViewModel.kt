package com.mgalihpp.kelasku.ui.screens.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mgalihpp.kelasku.data.model.Course
import com.mgalihpp.kelasku.data.model.Task
import com.mgalihpp.kelasku.data.repository.AuthRepository
import com.mgalihpp.kelasku.data.repository.CourseRepository
import com.mgalihpp.kelasku.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TasksUiState(
    val allTasks: List<Task> = emptyList(),
    val pendingTasks: List<Task> = emptyList(),
    val completedTasks: List<Task> = emptyList(),
    val overdueTasks: List<Task> = emptyList(),
    val courses: List<Course> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class TasksViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val taskRepository: TaskRepository,
    private val courseRepository: CourseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TasksUiState())
    val uiState: StateFlow<TasksUiState> = _uiState.asStateFlow()

    private val userId: String
        get() = authRepository.currentUser?.id ?: ""

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            taskRepository.getTasksByUser(userId).collect { tasks ->
                _uiState.update { 
                    it.copy(allTasks = tasks, isLoading = false) 
                }
            }
        }

        viewModelScope.launch {
            taskRepository.getPendingTasks(userId).collect { tasks ->
                val now = System.currentTimeMillis()
                val pending = tasks.filter { it.deadline >= now }
                val overdue = tasks.filter { it.deadline < now }
                _uiState.update { 
                    it.copy(pendingTasks = pending, overdueTasks = overdue) 
                }
            }
        }

        viewModelScope.launch {
            taskRepository.getCompletedTasks(userId).collect { tasks ->
                _uiState.update { it.copy(completedTasks = tasks) }
            }
        }

        viewModelScope.launch {
            courseRepository.getCoursesByUser(userId).collect { courses ->
                _uiState.update { it.copy(courses = courses) }
            }
        }
    }

    fun toggleTaskCompletion(taskId: String, isCompleted: Boolean) {
        viewModelScope.launch {
            taskRepository.toggleTaskCompletion(taskId, isCompleted)
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            val task = taskRepository.getTaskById(taskId)
            task?.let {
                taskRepository.deleteTask(it)
            }
        }
    }
}
