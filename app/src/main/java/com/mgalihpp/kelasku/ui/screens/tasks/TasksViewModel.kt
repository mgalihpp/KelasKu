package com.mgalihpp.kelasku.ui.screens.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mgalihpp.kelasku.data.model.Course
import com.mgalihpp.kelasku.data.model.Task
import com.mgalihpp.kelasku.data.model.TaskWithSubTasks
import com.mgalihpp.kelasku.data.model.SubTask
import com.mgalihpp.kelasku.data.repository.AuthRepository
import com.mgalihpp.kelasku.data.repository.CourseRepository
import com.mgalihpp.kelasku.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TasksUiState(
    val allTasks: List<TaskWithSubTasks> = emptyList(),
    val pendingTasks: List<TaskWithSubTasks> = emptyList(),
    val completedTasks: List<TaskWithSubTasks> = emptyList(),
    val overdueTasks: List<TaskWithSubTasks> = emptyList(),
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
            taskRepository.getTasksWithSubTasks(userId).collect { allTasks ->
                val now = System.currentTimeMillis()
                
                val pending = allTasks.filter { !it.task.isCompleted && it.task.deadline >= now }
                val overdue = allTasks.filter { !it.task.isCompleted && it.task.deadline < now }
                val completed = allTasks.filter { it.task.isCompleted }
                
                _uiState.update { 
                    it.copy(
                        allTasks = allTasks,
                        pendingTasks = pending,
                        overdueTasks = overdue,
                        completedTasks = completed,
                        isLoading = false
                    ) 
                }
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
    
    fun toggleSubTaskCompletion(subTaskId: String, isCompleted: Boolean) {
        viewModelScope.launch {
            taskRepository.toggleSubTaskCompletion(subTaskId, isCompleted)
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
