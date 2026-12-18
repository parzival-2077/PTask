package com.parzival.ptask.data

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.room.withTransaction
import com.parzival.ptask.domain.Task
import com.parzival.ptask.domain.Subtask
import com.parzival.ptask.domain.TasksRepository
import com.parzival.ptask.presentation.widgets.TaskWidget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TasksRepositoryImpl private constructor(context: Context): TasksRepository {
    private val appContext = context.applicationContext
    private val tasksDatabase = TasksDatabase.getInstance(appContext)
    private val tasksDao = tasksDatabase.tasksDao()
    private val subtasksDao = tasksDatabase.subtasksDao()

    private suspend fun saveSubtasks(taskId: Int, items: List<Subtask>) {
        val existing = subtasksDao.idsForTask(taskId).toSet()
        val retained = items.map { it.id }.toSet()
        existing.filterNot { it in retained }.forEach { subtasksDao.delete(taskId, it) }
        items.forEachIndexed { index, item ->
            if (item.id in existing) {
                subtasksDao.update(taskId, item.id, item.title, item.isCompleted, index.toLong())
            } else {
                subtasksDao.insert(SubtaskDbModel(taskId = taskId, title = item.title,
                    isCompleted = item.isCompleted, sortOrder = index.toLong()))
            }
        }
    }

    override suspend fun toggleSubtask(id: Int) {
        subtasksDao.toggle(id)
        syncWidget()
    }


    private suspend fun syncWidget() {
        TaskWidget().updateAll(appContext)
    }

    suspend fun completeTaskFromWidget(taskId: Int) {
        tasksDao.completeTask(taskId)
        syncWidget()
    }


    override suspend fun addTask(
        title: String,
        isCompleted: Boolean,
        deadline: Long?,
        hasTime: Boolean,
        subtasks: List<Subtask>
    ) {
        tasksDatabase.withTransaction {
            val taskDbModel = TaskDbModel(
                0,
                title,
                isCompleted,
                deadline,
                hasTime,
                tasksDao.nextSortOrder()
            )

            val id = tasksDao.addTask(taskDbModel).toInt()
            saveSubtasks(id, subtasks)
        }

        syncWidget()
    }

    override suspend fun deleteTask(id: Int) {
        tasksDao.deleteTask(id)
        syncWidget()
    }

    override suspend fun deleteCompletedTasks() {
        tasksDao.deleteAllTasks()
        syncWidget()
    }

    override suspend fun editTask(task: Task) {
        tasksDatabase.withTransaction {
            tasksDao.updateTask(task.id, task.title, task.deadline, task.hasTime)
            saveSubtasks(task.id, task.subtasks)
        }
        syncWidget()
    }

    override fun getAllTasks(): Flow<List<Task>> {
        return tasksDao.getTasksWithSubtasks().map { rows -> rows.map { it.toEntity() } }
    }

    override suspend fun getTask(taskId: Int): Task {
        return tasksDao.getTaskWithSubtasks(taskId).toEntity()
    }

    override suspend fun switchTaskStatus(taskId: Int) {
        tasksDao.switchTaskStatus(taskId)
        syncWidget()
    }

    override suspend fun reorderTasks(ids: List<Int>) {
        tasksDatabase.withTransaction {
            val current = tasksDao.getActiveIds()
            val valid = ids.distinct().filter { it in current }
            val ordered = valid + current.filterNot { it in valid }

            ordered.forEachIndexed { index, id ->
                tasksDao.updateSortOrder(id, index.toLong())
            }
        }

        syncWidget()
    }


    companion object {
        @Volatile
        private var instance: TasksRepositoryImpl? = null
        private val LOCK = Any()

        fun getInstance(context: Context): TasksRepositoryImpl {
            return instance ?: synchronized(LOCK) {
                instance ?: TasksRepositoryImpl(context).also {
                    instance = it
                }
            }
        }
    }
}