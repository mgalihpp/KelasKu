package com.mgalihpp.kelasku.data.local.dao

import androidx.room.*
import com.mgalihpp.kelasku.data.model.SubTask
import com.mgalihpp.kelasku.data.model.Task
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE userId = :userId ORDER BY deadline ASC")
    fun getTasksByUser(userId: String): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE userId = :userId AND isCompleted = 0 ORDER BY deadline ASC")
    fun getPendingTasksByUser(userId: String): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE userId = :userId AND isCompleted = 1 ORDER BY completedAt DESC")
    fun getCompletedTasksByUser(userId: String): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE courseId = :courseId ORDER BY deadline ASC")
    fun getTasksByCourse(courseId: String): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskById(id: String): Task?

    @Query("""
        SELECT * FROM tasks 
        WHERE userId = :userId 
        AND isCompleted = 0 
        AND deadline BETWEEN :startTime AND :endTime 
        ORDER BY deadline ASC
    """)
    fun getTasksByDateRange(userId: String, startTime: Long, endTime: Long): Flow<List<Task>>

    @Query("""
        SELECT * FROM tasks 
        WHERE userId = :userId 
        AND isCompleted = 0 
        AND deadline < :time 
        ORDER BY deadline ASC
    """)
    fun getOverdueTasks(userId: String, time: Long): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<Task>)

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: String)

    @Query("UPDATE tasks SET isCompleted = :isCompleted, completedAt = :completedAt WHERE id = :id")
    suspend fun updateTaskCompletion(id: String, isCompleted: Boolean, completedAt: Long?)

    @Query("SELECT * FROM tasks WHERE isSynced = 0 AND userId = :userId")
    suspend fun getUnsyncedTasks(userId: String): List<Task>

    @Query("UPDATE tasks SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
}

@Dao
interface SubTaskDao {
    @Query("SELECT * FROM sub_tasks WHERE taskId = :taskId ORDER BY `order` ASC")
    fun getSubTasksByTask(taskId: String): Flow<List<SubTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubTask(subTask: SubTask)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubTasks(subTasks: List<SubTask>)

    @Update
    suspend fun updateSubTask(subTask: SubTask)

    @Delete
    suspend fun deleteSubTask(subTask: SubTask)

    @Query("DELETE FROM sub_tasks WHERE taskId = :taskId")
    suspend fun deleteSubTasksByTask(taskId: String)

    @Query("UPDATE sub_tasks SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun updateSubTaskCompletion(id: String, isCompleted: Boolean)
}
