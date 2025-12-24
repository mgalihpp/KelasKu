package com.mgalihpp.kelasku.data.local.dao

import androidx.room.*
import com.mgalihpp.kelasku.data.model.PomodoroSession
import kotlinx.coroutines.flow.Flow

@Dao
interface PomodoroDao {
    @Query("SELECT * FROM pomodoro_sessions WHERE userId = :userId ORDER BY startTime DESC")
    fun getSessionsByUser(userId: String): Flow<List<PomodoroSession>>

    @Query("""
        SELECT * FROM pomodoro_sessions 
        WHERE userId = :userId 
        AND startTime BETWEEN :startTime AND :endTime 
        ORDER BY startTime DESC
    """)
    fun getSessionsByDateRange(userId: String, startTime: Long, endTime: Long): Flow<List<PomodoroSession>>

    @Query("""
        SELECT COALESCE(SUM(duration), 0) FROM pomodoro_sessions 
        WHERE userId = :userId 
        AND type = 'WORK'
        AND startTime BETWEEN :startTime AND :endTime
    """)
    suspend fun getTotalMinutesInRange(userId: String, startTime: Long, endTime: Long): Int

    @Query("""
        SELECT COUNT(*) FROM pomodoro_sessions 
        WHERE userId = :userId 
        AND type = 'WORK'
        AND startTime BETWEEN :startTime AND :endTime
    """)
    suspend fun getSessionCountInRange(userId: String, startTime: Long, endTime: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: PomodoroSession)

    @Delete
    suspend fun deleteSession(session: PomodoroSession)

    @Query("DELETE FROM pomodoro_sessions WHERE userId = :userId")
    suspend fun deleteAllSessions(userId: String)
}
