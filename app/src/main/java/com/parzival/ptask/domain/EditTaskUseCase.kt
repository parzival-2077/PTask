package com.parzival.ptask.domain

class EditTaskUseCase(
    private val repository: TasksRepository
) {
    suspend operator fun invoke(task: Task) {
        repository.editTask(task)
    }
}