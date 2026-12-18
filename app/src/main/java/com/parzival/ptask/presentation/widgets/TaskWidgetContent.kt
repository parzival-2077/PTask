package com.parzival.ptask.presentation.widgets



import androidx.compose.runtime.Composable
import com.parzival.ptask.domain.Task
import com.parzival.ptask.settings.*
import com.parzival.ptask.presentation.screen.DeadlineUrgency
import com.parzival.ptask.presentation.screen.deadlineTone
import androidx.glance.appwidget.action.actionRunCallback
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.appWidgetBackground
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
import androidx.glance.text.TextStyle
import com.parzival.ptask.MainActivity
import com.parzival.ptask.R
import com.parzival.ptask.presentation.screen.DateFormatter
import com.parzival.ptask.presentation.screen.deadlineColorDay
import com.parzival.ptask.presentation.screen.deadlineColorNight
import com.parzival.ptask.presentation.screen.getDeadlineUrgency
import com.parzival.ptask.presentation.widgets.TaskWidgetKeys.taskIdParam

@Composable
fun TaskWidgetContent(allTasks: List<Task>, highlight: DeadlineHighlightMode) {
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
                modifier = GlanceModifier
                    .defaultWeight(),
//                    .clickable(
//                        onClick = actionStartActivity<MainActivity>(
//                            parameters = actionParametersOf(ActionParameters.Key<Boolean>("open_add_task") to false)
//                    )),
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
                    .background(
                        ColorProvider(
                            day = Color(0xFFFFFFFF),
                            night = Color(0xFF424242)
                        )
                    )
                    .clickable(
                        actionStartActivity<MainActivity>(
                            parameters = actionParametersOf(
                                ActionParameters.Key<Boolean>("open_add_task") to true
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.add_24dp),
                    contentDescription = "Add task",
                    modifier = GlanceModifier.size(24.dp),
                    colorFilter = androidx.glance.ColorFilter.tint(
                        ColorProvider(
                            day = Color(0xFF1C1B1F),
                            night = Color.White
                        )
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
                items(activeTasks, itemId = { it.id.toLong() }) { task ->
                    val subtasksCount = task.subtasks.count()
                    val urgency = getDeadlineUrgency(task.deadline)
                    val day = deadlineTone(urgency, false)
                    val night = deadlineTone(urgency, true)
                    val full = highlight == DeadlineHighlightMode.FULL_CARD && urgency != DeadlineUrgency.NONE
                    Box(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp)
                    ) {

                        Row(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .then(
                                    if (full) GlanceModifier.cornerRadius(8.dp).background(
                                        ColorProvider(
                                            day = day.container,
                                            night = night.container
                                        )
                                    ) else GlanceModifier
                                )
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                provider = ImageProvider(R.drawable.circle_24dp),
                                contentDescription = "Complete task",
                                modifier = GlanceModifier.size(18.dp).clickable(
                                    onClick = actionRunCallback<CompleteTaskAction>(
                                        parameters = actionParametersOf(taskIdParam to task.id)
                                    )
                                ),
                                colorFilter = androidx.glance.ColorFilter.tint(
                                    ColorProvider(
                                        day = Color(0xFF666666),
                                        night = Color(0xFFBBBBBB)
                                    )
                                )
                            )
                            Spacer(GlanceModifier.size(8.dp))
                            Column(
                                modifier = GlanceModifier.defaultWeight().clickable(
                                    actionStartActivity<MainActivity>(
                                        parameters = actionParametersOf(taskIdParam to task.id)
                                    )
                                )
                            ) {
                                Text(
                                    text = task.title,
                                    maxLines = 1,
                                    style = TextStyle(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp,
                                        color = ColorProvider(
                                            day = Color(0xFF1C1B1F),
                                            night = Color(0xFFE3E4E0)
                                        )
                                    )
                                )
                                task.deadline?.let { deadline ->
                                    val urgency = getDeadlineUrgency(deadline)
                                    Text(
                                        text = DateFormatter.formatTimestamp(
                                            deadline,
                                            task.hasTime
                                        ),
                                        maxLines = 1,
                                        style = TextStyle(
                                            fontSize = 12.sp,
                                            color = ColorProvider(
                                                day = when (highlight) {
                                                    DeadlineHighlightMode.NONE -> Color(0xFF666666)
                                                    DeadlineHighlightMode.DATE_ONLY -> deadlineColorDay(
                                                        urgency
                                                    )

                                                    DeadlineHighlightMode.FULL_CARD -> day.foreground
                                                },
                                                night = when (highlight) {
                                                    DeadlineHighlightMode.NONE -> Color(0xFFBBBBBB)
                                                    DeadlineHighlightMode.DATE_ONLY -> deadlineColorNight(
                                                        urgency
                                                    )

                                                    DeadlineHighlightMode.FULL_CARD -> night.foreground
                                                }
                                            )
                                        )
                                    )
                                }
                                if (task.subtasks.isNotEmpty()) {
                                    val completed = task.subtasks.count { it.isCompleted }
                                    val total = task.subtasks.size

                                    Text(
                                        text = "$completed/$total subtasks",
                                        style = TextStyle(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 10.sp,
                                            color = ColorProvider(
                                                day = Color(0xFF666666),
                                                night = Color(0xFFBBBBBB)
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
}
