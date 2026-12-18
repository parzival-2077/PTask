package com.parzival.ptask.presentation.screen

import android.R.attr.translationY
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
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
import com.parzival.ptask.domain.Subtask
import androidx.compose.material3.Checkbox
import androidx.compose.material3.IconButton

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.zIndex
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AddBottomSheetTask(
    initialTitle: String = "",
    initialDeadline: Long? = null,
    initialHasTime: Boolean = false,
    initialSubtasks: List<Subtask> = emptyList(),
    onSave: (String, Long?, Boolean, List<Subtask>) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember(initialTitle) { mutableStateOf(initialTitle) }
    var deadline by remember(initialDeadline) { mutableStateOf(initialDeadline) }
    var hasTime by remember(initialHasTime) { mutableStateOf(initialHasTime) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var subtasks by remember(initialSubtasks) { mutableStateOf(initialSubtasks) }
    var newSubtask by remember { mutableStateOf("") }
    var nextDraftId by remember { mutableStateOf(-1) }
    val isEditing = initialTitle.isNotEmpty()
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 24.dp),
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
        Text(
            text = "Subtasks",
            style = MaterialTheme.typography.titleMedium
        )
        subtasks.forEach { item ->
            key(item.id) {
                SubtaskEditorRow(
                    item = item,
                    onTitleChange = { value ->
                        subtasks =
                            subtasks.map { if (it.id == item.id) it.copy(title = value) else it }
                    },
                    onCheckedChange = { checked ->
                        subtasks =
                            subtasks.map { if (it.id == item.id) it.copy(isCompleted = checked) else it }
                    },
                    onDelete = { subtasks = subtasks.filterNot { it.id == item.id } },
                    onMove = { direction ->
                        val from = subtasks.indexOfFirst { it.id == item.id }
                        val to = from + direction
                        if (from >= 0 && to in subtasks.indices) {
                            subtasks = subtasks.toMutableList().apply { add(to, removeAt(from)) }
                            true
                        } else false
                    }
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextField(
                value = newSubtask,
                onValueChange = {newSubtask = it},
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                label = { Text("Add subtask") },
                placeholder = { Text("Enter text subtask") },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
            )
//            TextField(
//                value = newSubtask,
//                onValueChange = { newSubtask = it },
//                modifier = Modifier.weight(1f),
//                singleLine = true,
//                placeholder = { Text("Add subtask") },
//                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
//            )
            IconButton(
                enabled = newSubtask.isNotBlank(),
                onClick = {
                    subtasks = subtasks + Subtask(
                        id = nextDraftId--,
                        title = newSubtask.trim().replaceFirstChar { it.titlecase() })
                    newSubtask = ""
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.add_24dp),
                    contentDescription = "Add subtask"
                )
            }
        }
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
                val items = subtasks.filter { it.title.isNotBlank() }.map {
                    it.copy(
                        title = it.title.trim().replaceFirstChar { c -> c.titlecase() })
                }
                val pending = newSubtask.trim()
                onSave(
                    title.trim().replaceFirstChar { it.titlecase() }, deadline, hasTime,
                    if (pending.isEmpty()) items else items + Subtask(title = pending.replaceFirstChar { it.titlecase() })
                )
            },
            enabled = title.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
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
private fun SubtaskEditorRow(
    item: Subtask,
    onTitleChange: (String) -> Unit,
    onCheckedChange: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onMove: (Int) -> Boolean
) {
    val latestMove by rememberUpdatedState(onMove)

    var rowHeight by remember {
        mutableStateOf(0)
    }

    var isDragging by remember {
        mutableStateOf(false)
    }

    var dragOffset by remember {
        mutableStateOf(0f)
    }

    val scale by animateFloatAsState(
        targetValue = if (isDragging) 1.03f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "SubtaskScale"
    )

    val animatedOffset by animateFloatAsState(
        targetValue = if (isDragging) dragOffset else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "SubtaskOffset"
    )

    val colors = MaterialTheme.colorScheme

    val shape = RoundedCornerShape(24.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged {
                rowHeight = it.height
            }
            .zIndex(if (isDragging) 10f else 0f)
            .graphicsLayer {
                translationY = if (isDragging) {
                    dragOffset
                } else {
                    animatedOffset
                }

                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (isDragging) 8.dp else 0.dp,
                shape = shape
            )
            .clip(shape)
            .background(
                if (isDragging) {
                    colors.secondaryContainer
                } else {
                    Color.Transparent
                }
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(48.dp)
                .toggleable(
                    value = item.isCompleted,
                    role = Role.Checkbox,
                    onValueChange = onCheckedChange
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(
                    if (item.isCompleted) {
                        R.drawable.check_24dp
                    } else {
                        R.drawable.circle_24dp
                    }
                ),
                contentDescription = null,
                tint = if (item.isCompleted) {
                    colors.primary
                } else {
                    colors.onSurfaceVariant
                },
                modifier = Modifier.size(24.dp)
            )
        }

        // Название подзадачи

        TextField(
            value = item.title,
            onValueChange = onTitleChange,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(24.dp),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )

        // Удаление подзадачи

        IconButton(onClick = onDelete) {
            Icon(
                painter = painterResource(
                    R.drawable.delete_24dp
                ),
                contentDescription = "Delete subtask"
            )
        }

        // Перетаскивание подзадачи

        Box(
            modifier = Modifier
                .size(40.dp)
                .semantics {
                    customActions = listOf(
                        CustomAccessibilityAction(
                            "Move subtask up"
                        ) {
                            latestMove(-1)
                        },
                        CustomAccessibilityAction(
                            "Move subtask down"
                        ) {
                            latestMove(1)
                        }
                    )
                }
                .pointerInput(item.id) {

                    detectDragGestures(
                        onDragStart = {
                            isDragging = true
                            dragOffset = 0f
                        },
                        onDragEnd = {
                            isDragging = false
                            dragOffset = 0f
                        },
                        onDragCancel = {
                            isDragging = false
                            dragOffset = 0f
                        }
                    ) { change, amount ->

                        change.consume()

                        dragOffset += amount.y

                        val step = (
                                rowHeight.toFloat() +
                                        16.dp.toPx()
                                ).coerceAtLeast(
                                48.dp.toPx()
                            )

                        val threshold = step / 2f

                        if (dragOffset > threshold) {

                            if (latestMove(1)) {
                                dragOffset -= step
                            } else {
                                dragOffset = threshold
                            }

                        } else if (dragOffset < -threshold) {

                            if (latestMove(-1)) {
                                dragOffset += step
                            } else {
                                dragOffset = -threshold
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(
                    R.drawable.drag_indicator_24dp
                ),
                contentDescription = "Drag to reorder subtask",
                tint = if (isDragging) {
                    colors.onSecondaryContainer
                } else {
                    colors.onSurfaceVariant
                }
            )
        }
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
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium
            )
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

    val utc = TimeZone.getTimeZone("UTC")
    val initialDate = remember(local) {
        Calendar.getInstance(utc).apply {
            clear()
            set(
                local.get(Calendar.YEAR), local.get(Calendar.MONTH),
                local.get(Calendar.DAY_OF_MONTH)
            )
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
                if (hasTime) {
                    TextButton(onClick = onClear) { Text("Clear") }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}
