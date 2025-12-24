package com.mgalihpp.kelasku.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.mgalihpp.kelasku.data.model.Task
import com.mgalihpp.kelasku.data.model.CourseSchedule
import com.mgalihpp.kelasku.data.model.Course
import java.util.Calendar
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

interface TaskScheduler {
    fun schedule(task: Task)

    fun cancel(task: Task)
    fun scheduleClass(course: Course, schedule: CourseSchedule)
    fun cancelClass(course: Course, schedule: CourseSchedule)
}

@Singleton
class AndroidTaskScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) : TaskScheduler {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    override fun schedule(task: Task) {
        // Schedule for 1 day before
        scheduleNotification(
            task.id + "_H-1", 
            task.deadline - 24 * 60 * 60 * 1000, 
            "H-1 Deadline: ${task.title}", 
            "Besok adalah deadline tugas ini!"
        )
        
        // Schedule for 1 hour before
        scheduleNotification(
            task.id + "_H-1h", 
            task.deadline - 60 * 60 * 1000, 
            "1 Jam Lagi: ${task.title}", 
            "Segera kumpulkan tugasmu!"
        )
    }

    private fun scheduleNotification(id: String, triggerTime: Long, title: String, message: String) {
        if (triggerTime < System.currentTimeMillis()) return

        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra("TASK_ID", id) // Can be composite ID
            putExtra("TITLE", title)
            putExtra("MESSAGE", message)
        }

        // Use stable ID hashcode for requestCode so we can cancel it later
        val requestCode = id.hashCode()

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
             if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun cancel(task: Task) {
        cancelAlarm(task.id + "_H-1")
        cancelAlarm(task.id + "_H-1h")
    }
    
    private fun cancelAlarm(id: String) {
        val intent = Intent(context, NotificationReceiver::class.java)
        val requestCode = id.hashCode()
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    override fun scheduleClass(course: Course, schedule: CourseSchedule) {
        // Calculate next occurrence
        val calendar = Calendar.getInstance()
        val currentDay = calendar.get(Calendar.DAY_OF_WEEK) // Sunday = 1, Monday = 2
        
        // Convert our day (1=Mon) to Calendar day (2=Mon)
        // Our: 1=Mon, 7=Sun
        // Cal: 2=Mon, 1=Sun
        val targetDay = if (schedule.dayOfWeek == 7) Calendar.SUNDAY else schedule.dayOfWeek + 1
        
        var daysUntil = targetDay - currentDay
        if (daysUntil <= 0) daysUntil += 7
        
        // If today is the day, check if time has passed
        val (hour, minute) = schedule.startTime.split(":").map { it.toInt() }
        
        calendar.add(Calendar.DAY_OF_YEAR, daysUntil)
        calendar.set(Calendar.HOUR_OF_DAY, hour)
        calendar.set(Calendar.MINUTE, minute)
        calendar.set(Calendar.SECOND, 0)
        
        // Schedule 30 minutes before
        val triggerTime = calendar.timeInMillis - 30 * 60 * 1000
        
        scheduleNotification(
            course.id + schedule.id, 
            triggerTime, 
            "Kelas Segera Dimulai", 
            "${course.name} di ${course.room} mulai jam ${schedule.startTime}"
        )
    }

    override fun cancelClass(course: Course, schedule: CourseSchedule) {
         cancelAlarm(course.id + schedule.id)
    }
}
