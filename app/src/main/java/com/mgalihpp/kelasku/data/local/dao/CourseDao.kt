package com.mgalihpp.kelasku.data.local.dao

import androidx.room.*
import com.mgalihpp.kelasku.data.model.Course
import com.mgalihpp.kelasku.data.model.CourseSchedule
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses WHERE userId = :userId ORDER BY name ASC")
    fun getCoursesByUser(userId: String): Flow<List<Course>>

    @Query("""
        SELECT * FROM courses 
        WHERE userId = :userId 
        AND className = :className 
        AND semester = :semester 
        ORDER BY name ASC
    """)
    fun getCoursesByUserAndClassSemester(
        userId: String, 
        className: String, 
        semester: Int
    ): Flow<List<Course>>

    @Query("SELECT * FROM courses WHERE id = :id")
    suspend fun getCourseById(id: String): Course?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: Course)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourses(courses: List<Course>)

    @Update
    suspend fun updateCourse(course: Course)

    @Delete
    suspend fun deleteCourse(course: Course)

    @Query("DELETE FROM courses WHERE id = :id")
    suspend fun deleteCourseById(id: String)

    @Query("SELECT * FROM courses WHERE isSynced = 0 AND userId = :userId")
    suspend fun getUnsyncedCourses(userId: String): List<Course>

    @Query("UPDATE courses SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
}

@Dao
interface CourseScheduleDao {
    @Query("SELECT * FROM course_schedules WHERE courseId = :courseId")
    fun getSchedulesByCourse(courseId: String): Flow<List<CourseSchedule>>

    @Query("SELECT * FROM course_schedules WHERE dayOfWeek = :dayOfWeek")
    fun getSchedulesByDay(dayOfWeek: Int): Flow<List<CourseSchedule>>

    @Query("""
        SELECT cs.* FROM course_schedules cs 
        INNER JOIN courses c ON cs.courseId = c.id 
        WHERE c.userId = :userId AND cs.dayOfWeek = :dayOfWeek
    """)
    fun getSchedulesByDayAndUser(dayOfWeek: Int, userId: String): Flow<List<CourseSchedule>>

    @Query("""
        SELECT cs.* FROM course_schedules cs 
        INNER JOIN courses c ON cs.courseId = c.id 
        WHERE c.userId = :userId 
        AND c.className = :className 
        AND c.semester = :semester 
        AND cs.dayOfWeek = :dayOfWeek
    """)
    fun getSchedulesByDayUserAndClassSemester(
        dayOfWeek: Int, 
        userId: String,
        className: String,
        semester: Int
    ): Flow<List<CourseSchedule>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: CourseSchedule)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedules(schedules: List<CourseSchedule>)

    @Delete
    suspend fun deleteSchedule(schedule: CourseSchedule)

    @Query("DELETE FROM course_schedules WHERE courseId = :courseId")
    suspend fun deleteSchedulesByCourse(courseId: String)
}
