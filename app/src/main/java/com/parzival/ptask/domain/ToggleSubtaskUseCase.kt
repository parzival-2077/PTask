package com.parzival.ptask.domain

class ToggleSubtaskUseCase(private val repository: TasksRepository) {
    suspend operator fun invoke(id: Int) = repository.toggleSubtask(id)
}
