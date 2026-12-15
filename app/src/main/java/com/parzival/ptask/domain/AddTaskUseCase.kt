package com.parzival.ptask.domain

class AddTaskUseCase (
    private val repository: TasksRepository
){
    suspend operator fun invoke(
        title: String,
        deadline: Long?,
        hasTime: Boolean
    ) {
        repository.addTask(
            title = title.trim().replaceFirstChar {
                it.titlecase()
            },
            isCompleted = false,
            deadline = deadline,
            hasTime = hasTime
        )
    }
}