package com.mgalihpp.kelasku.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.mgalihpp.kelasku.data.local.dao.CourseDao
import com.mgalihpp.kelasku.data.local.dao.CourseScheduleDao
import com.mgalihpp.kelasku.data.model.Course
import com.mgalihpp.kelasku.data.model.CourseSchedule
import com.mgalihpp.kelasku.data.model.CourseWithSchedules
import com.mgalihpp.kelasku.data.model.WeekType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CourseRepository @Inject constructor(
    private val courseDao: CourseDao,
    private val scheduleDao: CourseScheduleDao,
    private val firestore: FirebaseFirestore
) {
    fun getCoursesByUser(userId: String): Flow<List<Course>> {
        return courseDao.getCoursesByUser(userId)
    }

    fun getCoursesByUserAndClassSemester(
        userId: String,
        className: String,
        semester: Int
    ): Flow<List<Course>> {
        return courseDao.getCoursesByUserAndClassSemester(userId, className, semester)
    }

    fun getCoursesWithSchedules(userId: String): Flow<List<CourseWithSchedules>> {
        return combine(
            courseDao.getCoursesByUser(userId),
            getAllSchedulesForUser(userId)
        ) { courses, allSchedules ->
            courses.map { course ->
                CourseWithSchedules(
                    course = course,
                    schedules = allSchedules.filter { it.courseId == course.id }
                )
            }
        }
    }

    private fun getAllSchedulesForUser(userId: String): Flow<List<CourseSchedule>> {
        return courseDao.getCoursesByUser(userId).flatMapLatest { courses ->
            val courseIds = courses.map { it.id }.toSet()
            // Combine all days into one flow using merge
            combine(
                scheduleDao.getSchedulesByDay(1),
                scheduleDao.getSchedulesByDay(2),
                scheduleDao.getSchedulesByDay(3),
                scheduleDao.getSchedulesByDay(4),
                scheduleDao.getSchedulesByDay(5)
            ) { mon, tue, wed, thu, fri ->
                (mon + tue + wed + thu + fri).filter { it.courseId in courseIds }
            }.combine(
                combine(
                    scheduleDao.getSchedulesByDay(6),
                    scheduleDao.getSchedulesByDay(7)
                ) { sat, sun -> sat + sun }
            ) { weekdays, weekend ->
                (weekdays + weekend)
            }
        }
    }

    fun getSchedulesByDay(dayOfWeek: Int, userId: String): Flow<List<CourseSchedule>> {
        return scheduleDao.getSchedulesByDayAndUser(dayOfWeek, userId)
    }

    fun getSchedulesByDayAndClassSemester(
        dayOfWeek: Int,
        userId: String,
        className: String,
        semester: Int
    ): Flow<List<CourseSchedule>> {
        return scheduleDao.getSchedulesByDayUserAndClassSemester(dayOfWeek, userId, className, semester)
    }

    suspend fun getCourseById(id: String): Course? {
        return courseDao.getCourseById(id)
    }

    suspend fun createCourse(
        name: String,
        lecturer: String,
        room: String,
        credits: Int,
        color: Long,
        userId: String,
        schedules: List<ScheduleInput>,
        className: String = "",
        semester: Int = 1
    ): Course {
        val courseId = UUID.randomUUID().toString()
        val course = Course(
            id = courseId,
            name = name,
            lecturer = lecturer,
            room = room,
            credits = credits,
            color = color,
            userId = userId,
            className = className,
            semester = semester
        )

        courseDao.insertCourse(course)

        schedules.forEach { input ->
            val schedule = CourseSchedule(
                id = UUID.randomUUID().toString(),
                courseId = courseId,
                dayOfWeek = input.dayOfWeek,
                startTime = input.startTime,
                endTime = input.endTime,
                weekType = input.weekType
            )
            scheduleDao.insertSchedule(schedule)
        }

        return course
    }

    suspend fun updateCourse(course: Course) {
        courseDao.updateCourse(course.copy(updatedAt = System.currentTimeMillis(), isSynced = false))
    }

    suspend fun updateSchedules(courseId: String, schedules: List<ScheduleInput>) {
        scheduleDao.deleteSchedulesByCourse(courseId)
        schedules.forEach { input ->
            val schedule = CourseSchedule(
                id = UUID.randomUUID().toString(),
                courseId = courseId,
                dayOfWeek = input.dayOfWeek,
                startTime = input.startTime,
                endTime = input.endTime,
                weekType = input.weekType
            )
            scheduleDao.insertSchedule(schedule)
        }
    }

    suspend fun deleteCourse(course: Course) {
        scheduleDao.deleteSchedulesByCourse(course.id)
        courseDao.deleteCourse(course)
    }

    suspend fun syncToFirestore(userId: String) {
        val unsyncedCourses = courseDao.getUnsyncedCourses(userId)
        unsyncedCourses.forEach { course ->
            try {
                val schedulesFlow = scheduleDao.getSchedulesByCourse(course.id)
                val schedules = schedulesFlow.first()
                
                firestore.collection("users")
                    .document(userId)
                    .collection("courses")
                    .document(course.id)
                    .set(mapOf(
                        "name" to course.name,
                        "lecturer" to course.lecturer,
                        "room" to course.room,
                        "credits" to course.credits,
                        "color" to course.color,
                        "schedules" to schedules.map { s ->
                            mapOf(
                                "id" to s.id,
                                "dayOfWeek" to s.dayOfWeek,
                                "startTime" to s.startTime,
                                "endTime" to s.endTime,
                                "weekType" to s.weekType.name
                            )
                        },
                        "createdAt" to course.createdAt,
                        "updatedAt" to course.updatedAt
                    ))
                    .await()

                courseDao.markAsSynced(course.id)
            } catch (e: Exception) {
                // Will retry on next sync
            }
        }
    }
}

data class ScheduleInput(
    val dayOfWeek: Int,
    val startTime: String,
    val endTime: String,
    val weekType: WeekType = WeekType.ALL
)
