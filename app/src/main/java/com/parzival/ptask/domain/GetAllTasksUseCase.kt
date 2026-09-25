package com.parzival.ptask.domain

import kotlinx.coroutines.flow.Flow

class GetAllTasksUseCase(
    private val repository: TasksRepository
) {
    operator fun invoke(): Flow<List<Task>> {
        return repository.getAllTasks()
    }
}