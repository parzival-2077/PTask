package com.parzival.ptask.data

import androidx.room.*
import com.parzival.ptask.domain.Subtask

@Entity(tableName = "subtasks", foreignKeys = [ForeignKey(entity = TaskDbModel::class,
    parentColumns = ["id"], childColumns = ["taskId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("taskId")])
data class SubtaskDbModel(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val taskId: Int, val title: String, val isCompleted: Boolean, val sortOrder: Long
)

data class TaskWithSubtasks(
    @Embedded val task: TaskDbModel,
    @Relation(parentColumn = "id", entityColumn = "taskId") val subtasks: List<SubtaskDbModel>
) {
    fun toEntity() = task.toEntity().copy(subtasks = subtasks.sortedWith(compareBy({ it.sortOrder }, { it.id }))
        .map { Subtask(it.id, it.title, it.isCompleted) })
}
