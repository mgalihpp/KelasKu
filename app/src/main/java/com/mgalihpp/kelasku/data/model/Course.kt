package com.mgalihpp.kelasku.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.mgalihpp.kelasku.data.local.Converters

/**
 * Represents a course/mata kuliah
 */
@Entity(tableName = "courses")
@TypeConverters(Converters::class)
data class Course(
    @PrimaryKey
    val id: String,
    val name: String,
    val lecturer: String,
    val room: String,
    val credits: Int,
    val color: Long, // ARGB color for display
    val userId: String,
    val className: String = "", // e.g., "IF-B", "SI-2A" - kelas mahasiswa
    val semester: Int = 1, // Semester 1-14 (untuk mahasiswa dari berbagai tingkat)
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)

/**
 * Represents a schedule entry for a course
 */
@Entity(tableName = "course_schedules")
data class CourseSchedule(
    @PrimaryKey
    val id: String,
    val courseId: String,
    val dayOfWeek: Int, // 1 = Monday, 7 = Sunday
    val startTime: String, // "08:00"
    val endTime: String, // "09:40"
    val weekType: WeekType = WeekType.ALL,
    val isSynced: Boolean = false
)

/**
 * Week type for rotating schedules
 */
enum class WeekType {
    ALL,    // Every week
    ODD,    // Minggu ganjil
    EVEN    // Minggu genap
}

/**
 * Combined course with its schedules for display
 */
data class CourseWithSchedules(
    val course: Course,
    val schedules: List<CourseSchedule>
)
