package com.parzival.ptask.presentation.screen

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import java.util.Calendar
import java.util.concurrent.TimeUnit


enum class DeadlineUrgency {
    NONE,     // дедлайна нет или он далеко
    SOON,     // 3-4 дня
    URGENT,   // 1-2 дня
    OVERDUE   // просрочено
}

fun getDeadlineUrgency(deadline: Long?): DeadlineUrgency {
    if (deadline == null || deadline <= 0) return DeadlineUrgency.NONE

    val now = Calendar.getInstance()
    val deadlineCal = Calendar.getInstance().apply { timeInMillis = deadline }

    // Сравниваем по календарным дням (без учёта времени)
    val today = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val deadlineDay = Calendar.getInstance().apply {
        timeInMillis = deadline
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val diffDays = TimeUnit.MILLISECONDS.toDays(deadlineDay - today).toInt()

    return when {
        diffDays < 0 -> DeadlineUrgency.OVERDUE
        diffDays <= 2 -> DeadlineUrgency.URGENT
        diffDays <= 4 -> DeadlineUrgency.SOON
        else -> DeadlineUrgency.NONE
    }
}

@Composable
fun deadlineColor(urgency: DeadlineUrgency, isCompleted: Boolean): Color {
    if (isCompleted) return MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
    return when (urgency) {
        DeadlineUrgency.OVERDUE -> MaterialTheme.colorScheme.error
        DeadlineUrgency.URGENT -> if (isSystemInDarkTheme()) Color(0xFFEF9A9A) else Color(0xFFD32F2F) // красный
        DeadlineUrgency.SOON -> if (isSystemInDarkTheme()) Color(0xFFFFD54F) else Color(0xFFF9A825)     // жёлтый/янтарный
        DeadlineUrgency.NONE -> MaterialTheme.colorScheme.onSurfaceVariant
    }
}

fun deadlineColorDay(urgency: DeadlineUrgency): Color = when (urgency) {
    DeadlineUrgency.OVERDUE -> Color(0xFFB3261E)
    DeadlineUrgency.URGENT  -> Color(0xFFD32F2F)
    DeadlineUrgency.SOON    -> Color(0xFFF9A825)
    DeadlineUrgency.NONE    -> Color(0xFF666666)
}

fun deadlineColorNight(urgency: DeadlineUrgency): Color = when (urgency) {
    DeadlineUrgency.OVERDUE -> Color(0xFFF2B8B5)
    DeadlineUrgency.URGENT  -> Color(0xFFEF9A9A)
    DeadlineUrgency.SOON    -> Color(0xFFFFD54F)
    DeadlineUrgency.NONE    -> Color(0xFFBBBBBB)
}