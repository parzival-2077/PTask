package com.parzival.ptask.domain

class SwitchTaskStatusUseCase(
    private val repository: TasksRepository
) {
    suspend operator fun invoke(taskId: Int) {
        repository.switchTaskStatus(taskId)
    }
}