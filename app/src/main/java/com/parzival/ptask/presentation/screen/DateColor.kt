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

fun getDeadlineUrgency(deadline: Long?, nowMillis: Long = System.currentTimeMillis()): DeadlineUrgency {
    if (deadline == null || deadline <= 0) return DeadlineUrgency.NONE

    // Preserve the original calendar-day thresholds; compare normalized dates to avoid DST offsets.
    fun dayNumber(timestamp: Long): Long {
        val local = Calendar.getInstance().apply { timeInMillis = timestamp }
        val utc = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
        }
        return TimeUnit.MILLISECONDS.toDays(utc.timeInMillis)
    }
    val diffDays = dayNumber(deadline) - dayNumber(nowMillis)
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

data class DeadlineTone(val container: Color, val foreground: Color)
fun deadlineTone(urgency: DeadlineUrgency, dark: Boolean): DeadlineTone = when (urgency) {
    DeadlineUrgency.OVERDUE -> if (dark) DeadlineTone(Color(0xFF601410), Color(0xFFFFB4AB)) else DeadlineTone(Color(0xFFFFDAD6), Color(0xFF8C1D18))
    DeadlineUrgency.URGENT -> if (dark) DeadlineTone(Color(0xFF4F2727), Color(0xFFFFC1BD)) else DeadlineTone(Color(0xFFFFE1DF), Color(0xFF9B2521))
    DeadlineUrgency.SOON -> if (dark) DeadlineTone(Color(0xFF4A411B), Color(0xFFF4DC8D)) else DeadlineTone(Color(0xFFFFE8A3), Color(0xFF6D5300))
    DeadlineUrgency.NONE -> if (dark) DeadlineTone(Color(0xFF2B2B2B), Color(0xFFBBBBBB)) else DeadlineTone(Color(0xFFD4D4D4), Color(0xFF666666))
}
