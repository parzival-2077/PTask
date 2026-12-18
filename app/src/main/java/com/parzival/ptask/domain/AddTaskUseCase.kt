package com.parzival.ptask.domain

class AddTaskUseCase (
    private val repository: TasksRepository
){
    suspend operator fun invoke(
        title: String,
        deadline: Long?,
        hasTime: Boolean,
        subtasks: List<Subtask> = emptyList()
    ) {
        repository.addTask(
            title = title.trim().replaceFirstChar {
                it.titlecase()
            },
            isCompleted = false,
            deadline = deadline,
            hasTime = hasTime,
            subtasks = subtasks
        )
    }
}