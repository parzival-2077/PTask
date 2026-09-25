package com.parzival.ptask.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TasksDao {
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, deadline IS NULL, deadline ASC")
    fun getAllTasks(): Flow<List<TaskDbModel>>

    @Query("SELECT * FROM tasks WHERE id == :taskId")
    suspend fun getTask(taskId: Int): TaskDbModel

    @Query("DELETE FROM tasks WHERE id == :taskId")
    suspend fun deleteTask(taskId: Int)

    @Query("UPDATE tasks SET isCompleted = NOT isCompleted WHERE id = :taskId")
    suspend fun switchTaskStatus(taskId: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addTask(taskDbModel: TaskDbModel)

    @Query("UPDATE tasks SET title = :title, deadline = :deadline, hasTime = :hasTime WHERE id = :taskId")
    suspend fun updateTask(taskId: Int, title: String, deadline: Long?, hasTime: Boolean)

    @Query("DELETE FROM tasks WHERE isCompleted = 1")
    suspend fun deleteAllTasks()

    @Query("DELETE FROM tasks WHERE isCompleted = 1")
    suspend fun deleteCompletedTasks()

}