package com.parzival.ptask.presentation.widgets

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import com.parzival.ptask.data.TasksRepositoryImpl
import com.parzival.ptask.settings.SettingsRepository
import kotlinx.coroutines.flow.first

class TaskWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val tasksFlow = TasksRepositoryImpl.getInstance(context).getAllTasks()
        val settingsFlow = SettingsRepository(context).settings
        val initialTasks = tasksFlow.first()
        val initialSettings = settingsFlow.first()
        provideContent {
            val tasks by tasksFlow.collectAsState(initialTasks)
            val settings by settingsFlow.collectAsState(initialSettings)
            TaskWidgetContent(tasks, settings.widgetHighlight)
        }
    }
}

class TaskWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TaskWidget()
}
