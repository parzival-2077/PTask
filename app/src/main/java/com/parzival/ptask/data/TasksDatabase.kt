package com.parzival.ptask.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [TaskDbModel::class, SubtaskDbModel::class],
    version = 4,
    exportSchema = false
)
abstract class TasksDatabase : RoomDatabase() {
    abstract fun tasksDao(): TasksDao
    abstract fun subtasksDao(): SubtasksDao

    companion object {
        @Volatile
        private var instance: TasksDatabase? = null
        private val LOCK = Any()

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN hasTime INTEGER NOT NULL DEFAULT 1"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN sortOrder INTEGER NOT NULL DEFAULT 0"
                )

                db.query(
                    "SELECT id FROM tasks ORDER BY isCompleted ASC, deadline IS NULL, deadline ASC, id ASC"
                ).use { cursor ->
                    val ids = mutableListOf<Int>()

                    while (cursor.moveToNext()) {
                        ids.add(cursor.getInt(0))
                    }

                    ids.forEachIndexed { index, id ->
                        db.execSQL(
                            "UPDATE tasks SET sortOrder = ? WHERE id = ?",
                            arrayOf(index.toLong(), id)
                        )
                    }
                }
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS subtasks (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, taskId INTEGER NOT NULL, title TEXT NOT NULL, isCompleted INTEGER NOT NULL, sortOrder INTEGER NOT NULL, FOREIGN KEY(taskId) REFERENCES tasks(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_subtasks_taskId ON subtasks(taskId)")
            }
        }

        fun getInstance(context: Context): TasksDatabase {
            return instance ?: synchronized(LOCK) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TasksDatabase::class.java,
                    "tasks.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { instance = it }
            }
        }
    }
}