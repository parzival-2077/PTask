package com.parzival.ptask.data

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.room.withTransaction
import com.parzival.ptask.domain.Task
import com.parzival.ptask.domain.TasksRepository
import com.parzival.ptask.presentation.widgets.syncTasksToWidget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class TasksRepositoryImpl private constructor(context: Context): TasksRepository {
    private val appContext = context.applicationContext
    private val tasksDatabase = TasksDatabase.getInstance(appContext)
    private val tasksDao = tasksDatabase.tasksDao()


    private val glanceManager = GlanceAppWidgetManager(appContext) //виджет

    private suspend fun syncWidget() { //обновление
        val tasks = tasksDao.getAllTasks().first().toEntities()
        glanceManager.syncTasksToWidget(appContext, tasks)
    }


    override suspend fun addTask(
        title: String,
        isCompleted: Boolean,
        deadline: Long?,
        hasTime: Boolean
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

            tasksDao.addTask(taskDbModel)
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
        tasksDao.updateTask(
            taskId = task.id,
            title = task.title,
            deadline = task.deadline,
            hasTime = task.hasTime
        )
        syncWidget()
    }

    override fun getAllTasks(): Flow<List<Task>> {
        return tasksDao.getAllTasks().map { it.toEntities() }
    }

    override suspend fun getTask(taskId: Int): Task {
        return tasksDao.getTask(taskId).toEntity()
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