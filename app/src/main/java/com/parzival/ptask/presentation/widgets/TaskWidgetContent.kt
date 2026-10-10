package com.parzival.ptask.presentation.widgets


import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.components.CircleIconButton
import androidx.glance.appwidget.components.FilledButton
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.parzival.ptask.MainActivity
import com.parzival.ptask.R
import com.parzival.ptask.presentation.screen.DateFormatter
import com.parzival.ptask.presentation.screen.deadlineColor
import com.parzival.ptask.presentation.screen.deadlineColorDay
import com.parzival.ptask.presentation.screen.deadlineColorNight
import com.parzival.ptask.presentation.screen.getDeadlineUrgency
import com.parzival.ptask.presentation.widgets.TaskWidgetKeys.Prefs.tasksListPK
import com.parzival.ptask.presentation.widgets.TaskWidgetKeys.taskIdParam

@Composable
fun TaskWidgetContent(prefs: Preferences) {
    val tasksRaw = prefs[tasksListPK].orEmpty()
    val allTasks = tasksRaw.deserializeTasks()
    val activeTasks = allTasks.filter { !it.isCompleted }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(day = Color(0xFFD4D4D4), night = Color(0xFF2B2B2B)))
            .appWidgetBackground()
            .cornerRadius(24.dp)
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PTask",
                modifier = GlanceModifier.defaultWeight(),
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = ColorProvider(day = Color(0xFF1C1B1F), night = Color.White)
                )
            )
            Box(
                modifier = GlanceModifier
                    .height(32.dp)
                    .width(48.dp)
                    .cornerRadius(16.dp)
                    .background(MaterialTheme.colorScheme.onSecondary)
                    .clickable(
                        actionStartActivity<MainActivity>(
                            parameters = actionParametersOf(
                                ActionParameters.Key<Boolean>("open_add_task") to true
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+",
                    style = TextStyle(
                        fontSize = 22.sp,
                        textAlign = TextAlign.Center
                    )
                )
            }

        }

        Spacer(GlanceModifier.height(8.dp))

        if (activeTasks.isEmpty()) {
            Column(
                modifier = GlanceModifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(GlanceModifier.height(32.dp))
                Image(
                    modifier = GlanceModifier.size(32.dp),
                    provider = ImageProvider(R.drawable.check_circle_24dp),
                    contentDescription = null,
                    colorFilter = androidx.glance.ColorFilter.tint(ColorProvider(day = Color(0xFF666666), night = Color(0xFFBBBBBB)))
                )
                Spacer(GlanceModifier.size(4.dp))
                Text(
                    text = "No tasks yet",
                    style = TextStyle(
                        fontSize = 14.sp,
                        color = ColorProvider(day = Color(0xFF666666), night = Color(0xFFBBBBBB))
                    )
                )
            }
        } else {
            LazyColumn(
                modifier = GlanceModifier.fillMaxSize()
            ) {
                items(activeTasks) { task ->
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                            .clickable(
                                actionStartActivity<MainActivity>(
                                    parameters = actionParametersOf(taskIdParam to task.id)
                                )
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            provider = ImageProvider(R.drawable.circle_24dp),
                            contentDescription = null,
                            modifier = GlanceModifier.size(18.dp),
                            colorFilter = androidx.glance.ColorFilter.tint(
                                ColorProvider(day = Color(0xFF666666), night = Color(0xFFBBBBBB))
                            )
                        )
                        Spacer(GlanceModifier.size(8.dp))
                        Column {
                            Text(
                                text = task.title,
                                maxLines = 1,
                                style = TextStyle(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = ColorProvider(day = Color(0xFF1C1B1F), night = Color(0xFFE3E4E0))
                                )
                            )
                            task.deadline?.let { deadline ->
                                val urgency = getDeadlineUrgency(deadline)
                                Text(
                                    text = DateFormatter.formatTimestamp(deadline, task.hasTime),
                                    maxLines = 1,
                                    style = TextStyle(
                                        fontSize = 12.sp,
                                        color = ColorProvider(
                                            day = deadlineColorDay(urgency),
                                            night = deadlineColorNight(urgency)
                                        )
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
