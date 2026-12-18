package com.parzival.ptask

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.lifecycle.lifecycleScope
import androidx.core.view.WindowCompat
import androidx.glance.appwidget.updateAll
import com.parzival.ptask.settings.*
import com.parzival.ptask.presentation.widgets.TaskWidget
import kotlinx.coroutines.launch
import com.parzival.ptask.presentation.screen.TaskScreen
import com.parzival.ptask.presentation.ui.theme.PTaskTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val taskId = intent.getIntExtra("taskIdParam", intent.getIntExtra("task_id", -1))
        //val toggleComplete = intent.getBooleanExtra("toggle_complete", false)
        val openAddTask = intent.getBooleanExtra("open_add_task", false)

        setContent {
            val repository = remember { SettingsRepository(applicationContext) }
            val settings by repository.settings.collectAsState(initial = AppSettings())
            var showSettings by rememberSaveable { mutableStateOf(false) }
            var launchConsumed by rememberSaveable { mutableStateOf(false) }
            val stateHolder = rememberSaveableStateHolder()
            val dark = when (settings.theme) {
                AppTheme.SYSTEM -> isSystemInDarkTheme()
                AppTheme.LIGHT -> false
                AppTheme.DARK -> true
            }
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
            BackHandler(showSettings) { showSettings = false }
            PTaskTheme(darkTheme = dark, appColor = settings.color) {
                if (showSettings) {
                    SettingsScreen(settings, onChange = { transform ->
                        lifecycleScope.launch {
                            repository.update(transform)
                            TaskWidget().updateAll(applicationContext)
                        }
                    }, onBack = { showSettings = false })
                } else {
                    stateHolder.SaveableStateProvider("tasks") {
                        TaskScreen(initialTaskId = if (launchConsumed) null else taskId.takeIf { it >= 0 },
                            openAddTask = !launchConsumed && openAddTask,
                            onSettings = { launchConsumed = true; showSettings = true }, highlightMode = settings.highlight)
                    }
                }
            }
        }

    }
}
