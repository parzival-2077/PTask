package com.parzival.ptask.domain

class ReorderTasksUseCase(
    private val repository: TasksRepository
) {
    suspend operator fun invoke(ids: List<Int>) =
        repository.reorderTasks(ids)
}