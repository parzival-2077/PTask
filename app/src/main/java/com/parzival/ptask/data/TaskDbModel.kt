package com.parzival.ptask.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "tasks")
data class TaskDbModel(
    @PrimaryKey(autoGenerate = true) // авто генерация id
    val id: Int,
    val title: String,
    val isCompleted: Boolean,
    val deadline: Long? = null,
    val hasTime: Boolean = true,
    @ColumnInfo(defaultValue = "0")
    val sortOrder: Long = 0
)