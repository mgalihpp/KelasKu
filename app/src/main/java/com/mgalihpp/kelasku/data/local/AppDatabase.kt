package com.mgalihpp.kelasku.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.mgalihpp.kelasku.data.local.dao.*
import com.mgalihpp.kelasku.data.model.*

@Database(
    entities = [
        Course::class,
        CourseSchedule::class,
        Task::class,
        SubTask::class,
        PomodoroSession::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun courseDao(): CourseDao
    abstract fun courseScheduleDao(): CourseScheduleDao
    abstract fun taskDao(): TaskDao
    abstract fun subTaskDao(): SubTaskDao
    abstract fun pomodoroDao(): PomodoroDao
}
