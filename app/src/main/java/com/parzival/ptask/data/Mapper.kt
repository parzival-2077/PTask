package com.parzival.ptask.data

import com.parzival.ptask.domain.Task

fun Task.toDbModel(): TaskDbModel {
    return TaskDbModel(id, title, isCompleted, deadline, hasTime)
}

fun TaskDbModel.toEntity(): Task {
    return Task(id, title, isCompleted, deadline, hasTime)
}

fun List<TaskDbModel>.toEntities(): List<Task> {
    return this.map { it.toEntity() }
}