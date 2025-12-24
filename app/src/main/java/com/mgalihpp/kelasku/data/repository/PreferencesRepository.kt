package com.mgalihpp.kelasku.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

data class UserPreferences(
    val hasCompletedOnboarding: Boolean = false,
    val isDarkMode: Boolean? = null, // null = follow system
    val pomodoroWorkDuration: Int = 25,
    val pomodoroBreakDuration: Int = 5,
    val pomodoroLongBreakDuration: Int = 15,
    val notificationsEnabled: Boolean = true,
    val reminderBefore1Day: Boolean = true,
    val reminderBefore1Hour: Boolean = true,
    // Class and Semester selection
    val hasSelectedClass: Boolean = false,
    val selectedClassName: String = "",
    val selectedSemester: Int = 1
)

@Singleton
class PreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val DARK_MODE = stringPreferencesKey("dark_mode") // "true", "false", or "system"
        val POMODORO_WORK = intPreferencesKey("pomodoro_work")
        val POMODORO_BREAK = intPreferencesKey("pomodoro_break")
        val POMODORO_LONG_BREAK = intPreferencesKey("pomodoro_long_break")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val REMINDER_1_DAY = booleanPreferencesKey("reminder_1_day")
        val REMINDER_1_HOUR = booleanPreferencesKey("reminder_1_hour")
        // Class and Semester
        val HAS_SELECTED_CLASS = booleanPreferencesKey("has_selected_class")
        val SELECTED_CLASS_NAME = stringPreferencesKey("selected_class_name")
        val SELECTED_SEMESTER = intPreferencesKey("selected_semester")
    }

    val preferences: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserPreferences(
                hasCompletedOnboarding = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                isDarkMode = when (prefs[Keys.DARK_MODE]) {
                    "true" -> true
                    "false" -> false
                    else -> null
                },
                pomodoroWorkDuration = prefs[Keys.POMODORO_WORK] ?: 25,
                pomodoroBreakDuration = prefs[Keys.POMODORO_BREAK] ?: 5,
                pomodoroLongBreakDuration = prefs[Keys.POMODORO_LONG_BREAK] ?: 15,
                notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
                reminderBefore1Day = prefs[Keys.REMINDER_1_DAY] ?: true,
                reminderBefore1Hour = prefs[Keys.REMINDER_1_HOUR] ?: true,
                hasSelectedClass = prefs[Keys.HAS_SELECTED_CLASS] ?: false,
                selectedClassName = prefs[Keys.SELECTED_CLASS_NAME] ?: "",
                selectedSemester = prefs[Keys.SELECTED_SEMESTER] ?: 1
            )
        }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun setDarkMode(isDarkMode: Boolean?) {
        dataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = when (isDarkMode) {
                true -> "true"
                false -> "false"
                null -> "system"
            }
        }
    }

    suspend fun setPomodoroSettings(work: Int, break_: Int, longBreak: Int) {
        dataStore.edit { prefs ->
            prefs[Keys.POMODORO_WORK] = work
            prefs[Keys.POMODORO_BREAK] = break_
            prefs[Keys.POMODORO_LONG_BREAK] = longBreak
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun setReminderSettings(before1Day: Boolean, before1Hour: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.REMINDER_1_DAY] = before1Day
            prefs[Keys.REMINDER_1_HOUR] = before1Hour
        }
    }

    suspend fun setClassAndSemester(className: String, semester: Int) {
        dataStore.edit { prefs ->
            prefs[Keys.HAS_SELECTED_CLASS] = true
            prefs[Keys.SELECTED_CLASS_NAME] = className
            prefs[Keys.SELECTED_SEMESTER] = semester
        }
    }

    suspend fun updateSemester(semester: Int) {
        dataStore.edit { prefs ->
            prefs[Keys.SELECTED_SEMESTER] = semester
        }
    }
}
