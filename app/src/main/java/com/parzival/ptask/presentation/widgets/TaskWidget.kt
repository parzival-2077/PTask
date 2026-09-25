package com.parzival.ptask.presentation.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.currentState
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.parzival.ptask.domain.Task
import com.parzival.ptask.presentation.widgets.TaskWidgetKeys.Prefs.tasksListPK
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll


class TaskWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val prefs = currentState<Preferences>()
            TaskWidgetContent(prefs)
        }
    }
}

class TaskWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TaskWidget()
}

suspend fun GlanceAppWidgetManager.syncTasksToWidget(context: Context, tasks: List<Task>) {
    val ids = getGlanceIds(TaskWidget::class.java)
    if (ids.isEmpty()) return

    val serialized = tasks.serialize()
    ids.forEach { glanceId ->
        updateAppWidgetState(context, glanceId) { prefs ->
            prefs[tasksListPK] = serialized
        }
    }
    TaskWidget().updateAll(context)
}