package com.parzival.ptask.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import java.util.Calendar
import java.util.TimeZone
import com.parzival.ptask.R

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.graphics.Color
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AddBottomSheetTask(
    initialTitle: String = "",
    initialDeadline: Long? = null,
    initialHasTime: Boolean = false,
    onSave: (String, Long?, Boolean) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember(initialTitle) { mutableStateOf(initialTitle) }
    var deadline by remember(initialDeadline) { mutableStateOf(initialDeadline) }
    var hasTime by remember(initialHasTime) { mutableStateOf(initialHasTime) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val isEditing = initialTitle.isNotEmpty()
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isEditing) "Edit task" else "New task",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface
            )
            if (isEditing) {
                FilledIconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = colors.errorContainer,
                        contentColor = colors.onErrorContainer
                    )
                ) {
                    Icon(
                        painter = painterResource(R.drawable.delete_24dp),
                        contentDescription = "Delete task"
                    )
                }
            }
        }
        TextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Task name") },
            placeholder = { Text("Enter task name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences
            ),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceContainerHighest,
                unfocusedContainerColor = colors.surfaceContainerHigh,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            )
        )
        Text("Deadline", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DeadlineTile(
                modifier = Modifier.weight(1f),
                label = "Date",
                value = deadline?.let {
                    SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(it))
                } ?: "No date",
                icon = R.drawable.calendar_today,
                selected = deadline != null,
                onClick = { showDatePicker = true }
            )
            DeadlineTile(
                modifier = Modifier.weight(1f),
                label = "Time",
                value = deadline?.takeIf { hasTime }?.let {
                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(it))
                } ?: "No time",
                icon = R.drawable.time_24dp,
                selected = deadline != null && hasTime,
                onClick = { showTimePicker = true }
            )
        }
        if (deadline != null) {
            TextButton(
                onClick = { deadline = null; hasTime = false },
                modifier = Modifier.align(Alignment.End)
            ) { Text("Clear deadline", color = colors.error) }
        }
        Button(
            onClick = {
                onSave(title.trim().replaceFirstChar { it.titlecase() }, deadline, hasTime)
            },
            enabled = title.isNotBlank(),
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primary,
                contentColor = colors.onPrimary
            )
        ) {
            Icon(painterResource(R.drawable.check_24dp), contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (isEditing) "Save changes" else "Create task")
        }
    }
    if (showDatePicker) {
        TaskDatePickerDialog(
            initialTimestamp = deadline,
            hasTime = hasTime,
            onConfirm = { timestamp ->
                deadline = timestamp
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }
    if (showTimePicker) {
        TaskTimePickerDialog(
            initialTimestamp = deadline,
            hasTime = hasTime,
            onConfirm = { timestamp ->
                deadline = timestamp
                hasTime = true
                showTimePicker = false
            },
            onClear = {
                deadline = deadline?.let { timestamp ->
                    Calendar.getInstance().apply {
                        timeInMillis = timestamp
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                }
                hasTime = false
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false }
        )
    }
}

@Composable
private fun DeadlineTile(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    icon: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 104.dp),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) colors.secondaryContainer else colors.surfaceContainerHigh,
        contentColor = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(24.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(value, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskDatePickerDialog(
    initialTimestamp: Long?,
    hasTime: Boolean,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val local = remember(initialTimestamp) {
        Calendar.getInstance().apply {
            initialTimestamp?.let { timeInMillis = it }
        }
    }
    // DatePicker stores calendar dates at midnight UTC, not local midnight.
    val utc = TimeZone.getTimeZone("UTC")
    val initialDate = remember(local) {
        Calendar.getInstance(utc).apply {
            clear()
            set(local.get(Calendar.YEAR), local.get(Calendar.MONTH),
                local.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
    }
    val state = rememberDatePickerState(initialSelectedDateMillis = initialDate)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = state.selectedDateMillis != null,
                onClick = {
                    state.selectedDateMillis?.let { millis ->
                        val selected = Calendar.getInstance(utc).apply {
                            timeInMillis = millis
                        }
                        val result = Calendar.getInstance().apply {
                            clear()
                            set(
                                selected.get(Calendar.YEAR),
                                selected.get(Calendar.MONTH),
                                selected.get(Calendar.DAY_OF_MONTH),
                                if (hasTime) local.get(Calendar.HOUR_OF_DAY) else 0,
                                if (hasTime) local.get(Calendar.MINUTE) else 0,
                                0
                            )
                        }
                        onConfirm(result.timeInMillis)
                    }
                }
            ) { Text("Confirm") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    ) {
        DatePicker(state = state, showModeToggle = false, title = null, headline = null)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskTimePickerDialog(
    initialTimestamp: Long?,
    hasTime: Boolean,
    onConfirm: (Long) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    val now = remember { Calendar.getInstance() }
    val date = remember(initialTimestamp) {
        Calendar.getInstance().apply {
            initialTimestamp?.let { timeInMillis = it }
        }
    }
    val state = rememberTimePickerState(
        initialHour = if (hasTime) date.get(Calendar.HOUR_OF_DAY) else now.get(Calendar.HOUR_OF_DAY),
        initialMinute = if (hasTime) date.get(Calendar.MINUTE) else now.get(Calendar.MINUTE),
        is24Hour = true
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select time") },
        text = {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TimePicker(state = state)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val result = (date.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, state.hour)
                    set(Calendar.MINUTE, state.minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                onConfirm(result.timeInMillis)
            }) { Text("OK") }
        },
        dismissButton = {
            Row {
                if (hasTime) TextButton(onClick = onClear) { Text("Clear") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}


//package com.parzival.ptask.presentation.screen
//
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.offset
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.layout.width
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.foundation.text.KeyboardOptions
//import androidx.compose.material3.AlertDialog
//import androidx.compose.material3.Button
//import androidx.compose.material3.ButtonDefaults
//import androidx.compose.material3.Checkbox
//import androidx.compose.material3.DatePicker
//import androidx.compose.material3.DatePickerDialog
//import androidx.compose.material3.ExperimentalMaterial3Api
//import androidx.compose.material3.HorizontalDivider
//import androidx.compose.material3.Icon
//import androidx.compose.material3.IconButton
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.OutlinedButton
//import androidx.compose.material3.OutlinedTextField
//import androidx.compose.material3.Snackbar
//import androidx.compose.material3.Surface
//import androidx.compose.material3.Text
//import androidx.compose.material3.TextButton
//import androidx.compose.material3.TimePicker
//import androidx.compose.material3.rememberDatePickerState
//import androidx.compose.material3.rememberTimePickerState
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.input.KeyboardCapitalization
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import java.util.Calendar
//import com.parzival.ptask.R
//
//@Composable
//fun AddBottomSheetTask(
//    initialTitle: String = "",
//    initialDeadline: Long? = null,
//    initialHasTime: Boolean = false,
//    onSave: (String, Long?, Boolean) -> Unit,
//    onDelete:() -> Unit,
//    onDismiss: () -> Unit
//) {
//    var title by remember { mutableStateOf(initialTitle) }
//    var deadline by remember { mutableStateOf(initialDeadline) }
//    var hasTime by remember {mutableStateOf(initialHasTime)}
//    var showDateTimePicker by remember { mutableStateOf(false) }
//
//
//    Surface(
//        modifier = Modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
//        color = MaterialTheme.colorScheme.surface,
//        tonalElevation = 3.dp
//    ) {
//        Column(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(24.dp)
//        ) {
//            Row(
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.Top,
//                modifier = Modifier.fillMaxWidth()
//            ) {
//                Text(
//                    text = if (initialTitle.isNotEmpty()) "Edit Task" else "Create New Task",
//                    style = MaterialTheme.typography.headlineSmall,
//                    fontWeight = FontWeight.Bold,
//                    color = MaterialTheme.colorScheme.primary,
//
//                )
//                IconButton(
//                    onClick = { onDelete() },
//                    enabled = initialTitle.isNotEmpty(),
//                    modifier = Modifier
//                        .size(32.dp)
//                        .offset(y = (-1).dp)
//                ){
//                    Icon(
//                        painter = painterResource(R.drawable.delete_24dp),
//                        contentDescription = "Delete task"
//
//                    )
//                }
//            }
//            Text(
//                text = if(initialTitle.isNotEmpty()) "Make changes to your task" else "Add a new task to your list",
//                style = MaterialTheme.typography.bodyMedium,
//                color = MaterialTheme.colorScheme.onSurfaceVariant,
//                modifier = Modifier.padding(bottom = 24.dp)
//            )
//
//            OutlinedTextField(
//                value = title,
//                onValueChange = { title = it },
//                label = { Text("Task title") },
//                placeholder = { Text("Enter task name") },
//                modifier = Modifier.fillMaxWidth(),
//                shape = RoundedCornerShape(12.dp),
//                singleLine = true,
//                keyboardOptions = KeyboardOptions(
//                    capitalization = KeyboardCapitalization.Sentences
//                )
//            )
//
//            Spacer(modifier = Modifier.height(16.dp))
//
//            OutlinedButton(
//                onClick = { showDateTimePicker = true },
//                modifier = Modifier.fillMaxWidth(),
//                shape = RoundedCornerShape(12.dp)
//            ) {
//                Text(
//                    text = if (deadline != null)
//                        DateFormatter.formatTimestamp(deadline)
//                    else
//                        "Add deadline"
//                )
//            }
//            if (deadline != null) {
//                Spacer(modifier = Modifier.height(8.dp))
//                TextButton(
//                    onClick = { deadline = null
//                        hasTime = false },
//                    modifier = Modifier.fillMaxWidth()
//                ) {
//                    Text(
//                        text = "Clear deadline",
//                        color = MaterialTheme.colorScheme.error,
//                        fontSize = 12.sp
//                    )
//                }
//            }
//            Spacer(modifier = Modifier.height(24.dp))
//
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.spacedBy(12.dp)
//            ) {
//                OutlinedButton(
//                    onClick = onDismiss,
//                    modifier = Modifier.weight(1f),
//                    colors = ButtonDefaults.outlinedButtonColors(
//                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
//                    )
//                ) {
//                    Text(
//                        text = "Cancel",
//                        style = MaterialTheme.typography.labelLarge,
//                        modifier = Modifier.padding(4.dp)
//                    )
//                }
//
//                Button(
//                    onClick = { onSave(title, deadline, hasTime) },
//                    enabled = title.isNotBlank(),
//                    modifier = Modifier.weight(1f),
//                    shape = RoundedCornerShape(12.dp),
//                    colors = ButtonDefaults.buttonColors(
//                        containerColor = MaterialTheme.colorScheme.primary,
//                        contentColor = MaterialTheme.colorScheme.onPrimary
//                    )
//                ) {
//                    Text(
//                        text = if (initialTitle.isNotEmpty()) "Update" else "Create",
//                        style = MaterialTheme.typography.labelLarge,
//                        fontWeight = FontWeight.Medium,
//                        modifier = Modifier.padding(4.dp)
//                    )
//                }
//            }
//        }
//    }
//
//    if (showDateTimePicker) {
//        DateTimePickerDialog(
//            initialTimestamp = deadline,
//            initialHasTime = hasTime,
//            onConfirm = { selectedTimestamp, selectedHasTime ->
//                deadline = selectedTimestamp
//                hasTime = selectedHasTime
//                showDateTimePicker = false
//            },
//            onDismiss = { showDateTimePicker = false }
//        )
//    }
//
//}
//
//
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun DateTimePickerDialog(
//    initialTimestamp: Long?,
//    initialHasTime: Boolean,
//    onConfirm: (Long, Boolean) -> Unit,
//    onDismiss: () -> Unit
//) {
//    val calendar = remember {
//        Calendar.getInstance().apply {
//            initialTimestamp?.let { timeInMillis = it }
//        }
//    }
//
//    var hasTime by remember { mutableStateOf(initialHasTime) }
//
//    val datePickerState = rememberDatePickerState(
//        initialSelectedDateMillis = calendar.timeInMillis
//    )
//
//    val timePickerState = rememberTimePickerState(
//        initialHour = calendar.get(Calendar.HOUR_OF_DAY),
//        initialMinute = calendar.get(Calendar.MINUTE),
//        is24Hour = true
//    )
//
//    var showTimePicker by remember { mutableStateOf(false) }
//
//    if (showTimePicker) {
//        AlertDialog(
//            onDismissRequest = { showTimePicker = false },
//            title = { Text("Select time") },
//            text = {
//                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
//                    TimePicker(state = timePickerState)
//                }
//            },
//            confirmButton = {
//                TextButton(onClick = {
//                    hasTime = true
//                    showTimePicker = false
//                }) { Text("OK") }
//            },
//            dismissButton = {
//                Row {
//                    if (hasTime) {
//                        TextButton(onClick = {
//                            hasTime = false
//                            showTimePicker = false
//                        }) { Text("Clear") }
//                    }
//                    TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
//                }
//            }
//        )
//    } else {
//        DatePickerDialog(
//            onDismissRequest = onDismiss,
//            confirmButton = {
//                TextButton(onClick = {
//                    val dateMillis = datePickerState.selectedDateMillis
//                        ?: calendar.timeInMillis
//
//                    val result = Calendar.getInstance().apply {
//                        timeInMillis = dateMillis
//                        if (hasTime) {
//                            set(Calendar.HOUR_OF_DAY, timePickerState.hour)
//                            set(Calendar.MINUTE, timePickerState.minute)
//                        } else {
//                            set(Calendar.HOUR_OF_DAY, 0)
//                            set(Calendar.MINUTE, 0)
//                        }
//                        set(Calendar.SECOND, 0)
//                        set(Calendar.MILLISECOND, 0)
//                    }
//                    onConfirm(result.timeInMillis, hasTime)
//                }) { Text("Confirm") }
//            },
//            dismissButton = {
//                TextButton(onClick = onDismiss) { Text("Cancel") }
//            }
//        ) {
//            Column {
//                DatePicker(
//                    state = datePickerState,
//                    showModeToggle = false,
//                    title = null,
//                    headline = null
//                )
//                HorizontalDivider()
//                Row(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .clickable { showTimePicker = true }
//                        .padding(horizontal = 24.dp, vertical = 16.dp),
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    Icon(
//                        painter = painterResource(R.drawable.time_24dp),
//                        contentDescription = null,
//                        tint = MaterialTheme.colorScheme.onSurface
//                    )
//                    Spacer(Modifier.width(16.dp))
//                    Text(
//                        text = "Select time",
//                        style = MaterialTheme.typography.bodyLarge,
//                        fontWeight = FontWeight.Medium,
//                        color = MaterialTheme.colorScheme.onSurface
//                    )
//                    if (hasTime) {
//                        Spacer(Modifier.weight(1f))
//                        Text(
//                            text = "%02d:%02d".format(
//                                timePickerState.hour,
//                                timePickerState.minute
//                            ),
//                            style = MaterialTheme.typography.bodyMedium,
//                            color = MaterialTheme.colorScheme.onSurface
//                        )
//                    }
//                }
//            }
//        }
//    }
//}