package com.parzival.ptask.presentation.widgets

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.parzival.ptask.data.TasksRepositoryImpl
import com.parzival.ptask.presentation.widgets.TaskWidgetKeys.taskIdParam

class CompleteTaskAction : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val taskId = parameters[taskIdParam] ?: return

        TasksRepositoryImpl.getInstance(context).completeTaskFromWidget(taskId)
    }
}