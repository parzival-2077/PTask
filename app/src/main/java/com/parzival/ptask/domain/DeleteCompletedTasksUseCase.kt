package com.parzival.ptask.domain

class DeleteCompletedTasksUseCase (private val repository: TasksRepository) {
    suspend operator fun invoke() {
        repository.deleteCompletedTasks()
    }
}