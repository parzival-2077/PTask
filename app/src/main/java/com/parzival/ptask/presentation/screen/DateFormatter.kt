package com.parzival.ptask.presentation.screen

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatter {
    private val dateTimeFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    private val dateOnlyFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

    fun formatTimestamp(timestamp: Long?, hasTime: Boolean = true): String {
        if (timestamp == null || timestamp <= 0) return "No deadline"
        return if (hasTime) {
            dateTimeFormat.format(Date(timestamp))
        } else {
            dateOnlyFormat.format(Date(timestamp))
        }
    }
}