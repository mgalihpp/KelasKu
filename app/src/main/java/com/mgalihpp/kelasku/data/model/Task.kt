package com.mgalihpp.kelasku.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.mgalihpp.kelasku.data.local.Converters

/**
 * Represents a task/tugas
 */
@Entity(tableName = "tasks")
@TypeConverters(Converters::class)
data class Task(
    @PrimaryKey
    val id: String,
    val courseId: String?, // null if not linked to a course
    val title: String,
    val description: String,
    val deadline: Long, // Unix timestamp
    val priority: Priority,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val userId: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)

/**
 * Sub-task for breaking down tasks
 */
@Entity(tableName = "sub_tasks")
data class SubTask(
    @PrimaryKey
    val id: String,
    val taskId: String,
    val title: String,
    val isCompleted: Boolean = false,
    val order: Int = 0
)

/**
 * Priority levels for tasks
 */
enum class Priority {
    LOW,
    MEDIUM,
    HIGH,
    URGENT
}

/**
 * Task with its sub-tasks for display
 */
data class TaskWithSubTasks(
    val task: Task,
    val subTasks: List<SubTask>,
    val courseName: String? = null
)
