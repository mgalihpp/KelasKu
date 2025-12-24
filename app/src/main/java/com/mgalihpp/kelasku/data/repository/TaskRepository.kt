package com.mgalihpp.kelasku.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.mgalihpp.kelasku.data.local.dao.SubTaskDao
import com.mgalihpp.kelasku.data.local.dao.TaskDao
import com.mgalihpp.kelasku.data.model.Priority
import com.mgalihpp.kelasku.data.model.SubTask
import com.mgalihpp.kelasku.data.model.Task
import com.mgalihpp.kelasku.data.model.TaskWithSubTasks
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepository @Inject constructor(
    private val taskDao: TaskDao,
    private val subTaskDao: SubTaskDao,
    private val firestore: FirebaseFirestore,
    private val courseRepository: CourseRepository
) {
    fun getTasksByUser(userId: String): Flow<List<Task>> {
        return taskDao.getTasksByUser(userId)
    }

    fun getPendingTasks(userId: String): Flow<List<Task>> {
        return taskDao.getPendingTasksByUser(userId)
    }

    fun getCompletedTasks(userId: String): Flow<List<Task>> {
        return taskDao.getCompletedTasksByUser(userId)
    }

    fun getTasksByCourse(courseId: String): Flow<List<Task>> {
        return taskDao.getTasksByCourse(courseId)
    }

    fun getTasksByDateRange(userId: String, startTime: Long, endTime: Long): Flow<List<Task>> {
        return taskDao.getTasksByDateRange(userId, startTime, endTime)
    }

    fun getOverdueTasks(userId: String): Flow<List<Task>> {
        return taskDao.getOverdueTasks(userId, System.currentTimeMillis())
    }

    fun getTasksWithSubTasks(userId: String): Flow<List<TaskWithSubTasks>> {
        return combine(
            taskDao.getTasksByUser(userId),
            courseRepository.getCoursesByUser(userId)
        ) { tasks, courses ->
            tasks.map { task ->
                val subTasks = subTaskDao.getSubTasksByTask(task.id).first()
                val courseName = task.courseId?.let { courseId ->
                    courses.find { it.id == courseId }?.name
                }
                TaskWithSubTasks(task, subTasks, courseName)
            }
        }
    }

    suspend fun getTaskById(id: String): Task? {
        return taskDao.getTaskById(id)
    }

    suspend fun createTask(
        title: String,
        description: String,
        deadline: Long,
        priority: Priority,
        courseId: String?,
        userId: String,
        subTaskTitles: List<String> = emptyList()
    ): Task {
        val taskId = UUID.randomUUID().toString()
        val task = Task(
            id = taskId,
            courseId = courseId,
            title = title,
            description = description,
            deadline = deadline,
            priority = priority,
            userId = userId
        )

        taskDao.insertTask(task)

        subTaskTitles.forEachIndexed { index, title ->
            val subTask = SubTask(
                id = UUID.randomUUID().toString(),
                taskId = taskId,
                title = title,
                order = index
            )
            subTaskDao.insertSubTask(subTask)
        }

        return task
    }

    suspend fun updateTask(task: Task) {
        taskDao.updateTask(task.copy(updatedAt = System.currentTimeMillis(), isSynced = false))
    }

    suspend fun deleteTask(task: Task) {
        subTaskDao.deleteSubTasksByTask(task.id)
        taskDao.deleteTask(task)
    }

    suspend fun toggleTaskCompletion(taskId: String, isCompleted: Boolean) {
        val completedAt = if (isCompleted) System.currentTimeMillis() else null
        taskDao.updateTaskCompletion(taskId, isCompleted, completedAt)
    }

    suspend fun addSubTask(taskId: String, title: String): SubTask {
        val subTask = SubTask(
            id = UUID.randomUUID().toString(),
            taskId = taskId,
            title = title
        )
        subTaskDao.insertSubTask(subTask)
        return subTask
    }

    suspend fun toggleSubTaskCompletion(subTaskId: String, isCompleted: Boolean) {
        subTaskDao.updateSubTaskCompletion(subTaskId, isCompleted)
    }

    suspend fun deleteSubTask(subTask: SubTask) {
        subTaskDao.deleteSubTask(subTask)
    }

    suspend fun syncToFirestore(userId: String) {
        val unsyncedTasks = taskDao.getUnsyncedTasks(userId)
        unsyncedTasks.forEach { task ->
            try {
                val subTasks = subTaskDao.getSubTasksByTask(task.id).first()
                
                firestore.collection("users")
                    .document(userId)
                    .collection("tasks")
                    .document(task.id)
                    .set(mapOf(
                        "courseId" to task.courseId,
                        "title" to task.title,
                        "description" to task.description,
                        "deadline" to task.deadline,
                        "priority" to task.priority.name,
                        "isCompleted" to task.isCompleted,
                        "completedAt" to task.completedAt,
                        "subTasks" to subTasks.map { s ->
                            mapOf(
                                "id" to s.id,
                                "title" to s.title,
                                "isCompleted" to s.isCompleted,
                                "order" to s.order
                            )
                        },
                        "createdAt" to task.createdAt,
                        "updatedAt" to task.updatedAt
                    ))
                    .await()

                taskDao.markAsSynced(task.id)
            } catch (e: Exception) {
                // Will retry on next sync
            }
        }
    }
}
