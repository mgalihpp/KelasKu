package com.mgalihpp.kelasku.di

import android.content.Context
import androidx.room.Room
import com.mgalihpp.kelasku.data.local.AppDatabase
import com.mgalihpp.kelasku.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "kelasku_database"
        )
        .fallbackToDestructiveMigration() // Allow schema update for new className/semester fields
        .build()
    }

    @Provides
    fun provideCourseDao(database: AppDatabase): CourseDao = database.courseDao()

    @Provides
    fun provideCourseScheduleDao(database: AppDatabase): CourseScheduleDao = database.courseScheduleDao()

    @Provides
    fun provideTaskDao(database: AppDatabase): TaskDao = database.taskDao()

    @Provides
    fun provideSubTaskDao(database: AppDatabase): SubTaskDao = database.subTaskDao()

    @Provides
    fun providePomodoroDao(database: AppDatabase): PomodoroDao = database.pomodoroDao()
}
