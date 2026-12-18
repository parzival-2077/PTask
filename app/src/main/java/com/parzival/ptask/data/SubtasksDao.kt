package com.parzival.ptask.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface SubtasksDao {
    @Query("SELECT id FROM subtasks WHERE taskId = :taskId")
    suspend fun idsForTask(taskId: Int): List<Int>

    @Query("DELETE FROM subtasks WHERE taskId = :taskId AND id = :id")
    suspend fun delete(taskId: Int, id: Int)

    @Insert
    suspend fun insert(item: SubtaskDbModel): Long

    @Query("UPDATE subtasks SET title = :title, isCompleted = :completed, sortOrder = :sortOrder WHERE taskId = :taskId AND id = :id")
    suspend fun update(taskId: Int, id: Int, title: String, completed: Boolean, sortOrder: Long)

    @Query("UPDATE subtasks SET isCompleted = NOT isCompleted WHERE id = :id")
    suspend fun toggle(id: Int)
}
