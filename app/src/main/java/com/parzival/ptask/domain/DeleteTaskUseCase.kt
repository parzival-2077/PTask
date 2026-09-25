package com.parzival.ptask.domain

class DeleteTaskUseCase(
    private val repository: TasksRepository
) {
    suspend operator fun invoke(id: Int) {
        repository.deleteTask(id)
    }
}