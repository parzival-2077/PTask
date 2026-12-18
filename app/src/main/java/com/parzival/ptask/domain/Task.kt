package com.parzival.ptask.domain

data class Task (
    val id: Int,
    val title: String,
    val isCompleted: Boolean,
    val deadline: Long? = null,
    val hasTime: Boolean = true,
    val subtasks: List<Subtask> = emptyList()
)