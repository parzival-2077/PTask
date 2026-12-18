package com.parzival.ptask.presentation.screen

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.parzival.ptask.data.TasksRepositoryImpl
import com.parzival.ptask.domain.AddTaskUseCase
import com.parzival.ptask.domain.DeleteCompletedTasksUseCase
import com.parzival.ptask.domain.DeleteTaskUseCase
import com.parzival.ptask.domain.EditTaskUseCase
import com.parzival.ptask.domain.GetAllTasksUseCase
import com.parzival.ptask.domain.ReorderTasksUseCase
import com.parzival.ptask.domain.SwitchTaskStatusUseCase
import com.parzival.ptask.domain.Task
import com.parzival.ptask.domain.Subtask
import com.parzival.ptask.domain.ToggleSubtaskUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TaskViewModel(context: Context) : ViewModel() {
    private val appContext = context.applicationContext
    private val repository = TasksRepositoryImpl.getInstance(appContext)
    private val getAllTasksUseCase = GetAllTasksUseCase(repository)
    private val switchTaskStatusUseCase = SwitchTaskStatusUseCase(repository)
    private val addTaskUseCase = AddTaskUseCase(repository)
    private val editTaskUseCase = EditTaskUseCase(repository)
    private val deleteCompletedTasksUseCase = DeleteCompletedTasksUseCase(repository)
    private val toggleSubtaskUseCase = ToggleSubtaskUseCase(repository)
    private val reorderTasksUseCase = ReorderTasksUseCase(repository)

    private val deletedTaskUseCase = DeleteTaskUseCase(repository)
    private val query = MutableStateFlow("")
    private val _state = MutableStateFlow(TaskScreenState())
    val state = _state.asStateFlow()

    init {
        query
            .onEach { input ->
                _state.update { it.copy(query = input) }
            }
            .flatMapLatest { getAllTasksUseCase() }
            .onEach { tasks ->
                val activeTasks = tasks.filter { !it.isCompleted }
                val completedTasks = tasks.filter { it.isCompleted }
                _state.update {
                    it.copy(
                        activeTasks = activeTasks,
                        completedTasks = completedTasks
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun processCommand(command: TaskCommand) {
        viewModelScope.launch {
            when (command) {
                is TaskCommand.SwitchTaskStatus -> {
                    switchTaskStatusUseCase(command.taskId)
                }
                is TaskCommand.AddTask -> {
                    addTaskUseCase(command.title, command.deadline, command.hasTime, command.subtasks)
                }
                is TaskCommand.EditTask -> {
                    editTaskUseCase(command.task)
                }
                is TaskCommand.DeleteCompletedTasks -> {
                    deleteCompletedTasksUseCase()
                }
                is TaskCommand.DeletedTask -> {
                    deletedTaskUseCase(command.taskId)
                }
                is TaskCommand.ToggleSubtask -> toggleSubtaskUseCase(command.id)
                is TaskCommand.ReorderTasks ->
                    reorderTasksUseCase(command.ids)

            }
        }
    }

}

sealed interface TaskCommand {
    data class SwitchTaskStatus(val taskId: Int) : TaskCommand
    data class AddTask(val title: String, val deadline: Long?, val hasTime: Boolean, val subtasks: List<Subtask> = emptyList()) : TaskCommand
    data class EditTask(val task: Task) : TaskCommand
    data object DeleteCompletedTasks : TaskCommand
    data class DeletedTask(val taskId: Int): TaskCommand
    data class ToggleSubtask(val id: Int) : TaskCommand
    data class ReorderTasks(val ids: List<Int>) : TaskCommand
}

data class TaskScreenState(
    val query: String = "",
    val activeTasks: List<Task> = listOf(),
    val completedTasks: List<Task> = listOf()
)