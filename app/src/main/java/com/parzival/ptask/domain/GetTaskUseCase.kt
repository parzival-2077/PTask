package com.parzival.ptask.domain

class GetTaskUseCase (
    private val repository: TasksRepository
) {
    suspend operator fun invoke(taskId: Int): Task {
        return repository.getTask(taskId)
    }
}