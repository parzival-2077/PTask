package com.parzival.ptask

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.parzival.ptask.presentation.screen.TaskScreen
import com.parzival.ptask.presentation.ui.theme.PTaskTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val taskId = intent.getIntExtra("task_id", -1)
        //val toggleComplete = intent.getBooleanExtra("toggle_complete", false)
        val openAddTask = intent.getBooleanExtra("open_add_task", false)

        setContent {
            PTaskTheme {
                TaskScreen(
                    initialTaskId = taskId.takeIf { it >= 0 },
                    openAddTask = openAddTask
                )
            }
        }

    }
}
