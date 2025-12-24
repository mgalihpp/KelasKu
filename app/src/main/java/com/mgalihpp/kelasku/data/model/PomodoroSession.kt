package com.mgalihpp.kelasku.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a Pomodoro session
 */
@Entity(tableName = "pomodoro_sessions")
data class PomodoroSession(
    @PrimaryKey
    val id: String,
    val userId: String,
    val taskId: String? = null, // Optional link to task
    val startTime: Long,
    val endTime: Long,
    val duration: Int, // in minutes
    val type: PomodoroType,
    val isCompleted: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

enum class PomodoroType {
    WORK,
    SHORT_BREAK,
    LONG_BREAK
}

/**
 * Statistics for Pomodoro sessions
 */
data class PomodoroStats(
    val totalMinutesToday: Int,
    val totalMinutesWeek: Int,
    val totalSessionsToday: Int,
    val totalSessionsWeek: Int,
    val averageMinutesPerDay: Float
)
