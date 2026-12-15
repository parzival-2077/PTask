package com.parzival.ptask.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TasksDao {
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, sortOrder ASC, id ASC")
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

    @Query("SELECT id FROM tasks WHERE isCompleted = 0 ORDER BY sortOrder, id")
    suspend fun getActiveIds(): List<Int>

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM tasks")
    suspend fun nextSortOrder(): Long

    @Query("UPDATE tasks SET sortOrder = :position WHERE id = :id AND isCompleted = 0")
    suspend fun updateSortOrder(id: Int, position: Long)

}