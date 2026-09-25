package com.parzival.ptask.data

import com.parzival.ptask.domain.TasksRepository
import com.parzival.ptask.domain.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

object TestTasksRepository : TasksRepository {
    private val testData = mutableListOf<Task>().apply {
        repeat(10) {
            add(Task(it, "Title $it", false, System.currentTimeMillis()))
        }
    }

    private val tasksListFlow = MutableStateFlow<List<Task>>(testData)

    override suspend fun addTask(
        title: String,
        isCompleted: Boolean,
        deadline: Long?,
        hasTime: Boolean
    ) {
        tasksListFlow.update { oldList ->
            val task = Task(
                id = oldList.size,
                title = title,
                isCompleted = isCompleted,
                deadline = deadline,
                hasTime = hasTime
            )
            oldList + task
        }
    }

    override suspend fun deleteTask(taskId: Int) {
        tasksListFlow.update { oldList->
            oldList.toMutableList().apply {
                removeIf { it.id == taskId }
            }
        }
    }

    override suspend fun editTask(task: Task) {
        tasksListFlow.update {oldList ->
            oldList.map {
                if (it.id == task.id) {
                    task
                } else {
                    it
                }
            }
        }
    }

    override fun getAllTasks(): Flow<List<Task>> {
        return tasksListFlow.asStateFlow()
    }

    override suspend fun getTask(taskId: Int): Task {
        return tasksListFlow.value.first{ it.id == taskId}
    }

    override suspend fun switchTaskStatus(taskId: Int) {
        tasksListFlow.update {oldList ->
            oldList.map {
                if (it.id == taskId) {
                    it.copy(isCompleted = !it.isCompleted)
                } else {
                    it
                }
            }
        }
    }
    override suspend fun deleteCompletedTasks() {
        tasksListFlow.update { oldList ->
            oldList.filterNot { it.isCompleted }
        }
    }


}