package com.parzival.ptask.presentation.widgets

import com.parzival.ptask.domain.Task

fun List<Task>.serialize(): String =
    joinToString(";;") { task ->
        "${task.id}|${task.title.replace("|", " ")}|${task.isCompleted}|${task.deadline ?: 0L}|${task.hasTime}"
    }

fun String.deserializeTasks(): List<Task> {
    if (isBlank()) return emptyList()
    return split(";;").mapNotNull { line ->
        val parts = line.split("|")
        if (parts.size < 5) return@mapNotNull null
        Task(
            id = parts[0].toIntOrNull() ?: return@mapNotNull null,
            title = parts[1],
            isCompleted = parts[2].toBoolean(),
            deadline = parts[3].toLongOrNull()?.takeIf { it > 0 },
            hasTime = parts[4].toBoolean()
        )
    }
}