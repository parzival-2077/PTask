package com.parzival.ptask.domain

import kotlinx.coroutines.flow.Flow

interface TasksRepository {

    suspend fun addTask(title: String, isCompleted: Boolean, deadline: Long?, hasTime: Boolean)
    suspend fun deleteTask(id: Int)
    suspend fun editTask(task: Task)
    fun getAllTasks(): Flow<List<Task>>
    suspend fun getTask(taskId: Int): Task
    suspend fun switchTaskStatus(taskId: Int)
    suspend fun deleteCompletedTasks()
    suspend fun reorderTasks(ids: List<Int>)

}