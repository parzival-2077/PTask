
package com.parzival.ptask.presentation.screen

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.parzival.ptask.R
import com.parzival.ptask.domain.Task
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(
    modifier: Modifier = Modifier,
    initialTaskId: Int? = null,
    openAddTask: Boolean = false
) {
    val context = LocalContext.current
    val viewModel: TaskViewModel = viewModel(
        factory = TaskViewModelFactory(context)
    )
    val state by viewModel.state.collectAsState()
    var showBottomSheet by remember { mutableStateOf(openAddTask) }
    var taskToEdit by remember { mutableStateOf<Task?>(null) }
    var isCompletedExpanded by remember { mutableStateOf(false) }
    var showDeleteCompletedDialog by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    val reorder = remember(listState) {
        TaskReorderState(listState)
    }

    val activeIds = state.activeTasks.map { it.id }
    val latestIds by rememberUpdatedState(activeIds)

    val byId = state.activeTasks.associateBy { it.id }

    val displayedTasks = reorder.order
        ?.mapNotNull { byId[it] }
        ?.takeIf { it.size == state.activeTasks.size }
        ?: state.activeTasks

    LaunchedEffect(activeIds) {
        reorder.reconcile(activeIds)
    }

    val density = LocalDensity.current

    LaunchedEffect(reorder.draggedId) {
        if (reorder.draggedId != null) {
            val edge = with(density) { 72.dp.toPx() }
            val speed = with(density) { 12.dp.toPx() }

            while (reorder.draggedId != null) {
                val delta = reorder.scrollDelta(edge, speed)

                if (delta != 0f) {
                    listState.scrollBy(delta)
                }

                reorder.moveIfNeeded()

                delay(16)
            }
        }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "PTask",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(
                        onClick = { showDeleteCompletedDialog = true },
                        enabled = state.completedTasks.isNotEmpty()

                    ) {
                        Icon(
                            painter = painterResource(R.drawable.delete_24dp),
                            contentDescription = "Trash"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    taskToEdit = null
                    showBottomSheet = true
                },
                expanded = !listState.isScrollInProgress && reorder.draggedId == null,
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.add_24dp),
                        contentDescription = "Add task",
                        modifier = Modifier.size(24.dp)
                    )
                },
                text = { Text("New task") },
                shape = RoundedCornerShape(24.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    ) {paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (state.activeTasks.isEmpty() && state.completedTasks.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.check_circle_24dp),
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "No tasks yet",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Tap + to add your first task",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    userScrollEnabled = reorder.draggedId == null,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    item {
                        ActiveHeader(
                            title = "Active tasks",
                            count = state.activeTasks.size
                        )
                    }
                    items(displayedTasks, key = { it.id }) { task ->

                        val dragging = reorder.draggedId == task.id

                        TaskCard(
                            modifier = Modifier
                                .zIndex(if (dragging) 1f else 0f)
                                .then(
                                    if (dragging) Modifier
                                    else Modifier.animateItem()
                                )
                                .graphicsLayer {
                                    translationY = reorder.translation(task.id)
                                },

                            task = task,
                            isDragging = dragging,

                            dragHandle = Modifier.pointerInput(task.id) {
                                detectDragGestures(
                                    onDragStart = {
                                        reorder.start(
                                            task.id,
                                            reorder.order ?: latestIds
                                        )
                                    },

                                    onDragEnd = {
                                        reorder.finish()?.let {
                                            viewModel.processCommand(
                                                TaskCommand.ReorderTasks(it)
                                            )
                                        }
                                    },

                                    onDragCancel = {
                                        reorder.cancel()
                                    },

                                    onDrag = { change, amount ->
                                        change.consume()
                                        reorder.drag(amount.y)
                                    }
                                )
                            },

                            onTaskClick = {
                                taskToEdit = task
                                showBottomSheet = true
                            },

                            onCheckboxClick = {
                                viewModel.processCommand(
                                    TaskCommand.SwitchTaskStatus(task.id)
                                )
                            }
                        )
                    }
                    if (state.completedTasks.isNotEmpty()) {
                        item {
                            CompletedHeader(
                                title = "Completed",
                                count = state.completedTasks.size,
                                isExpanded = isCompletedExpanded,
                                onToggle = { isCompletedExpanded = !isCompletedExpanded }
                            )
                        }

                        if (isCompletedExpanded) {
                            items(state.completedTasks) { task ->
                                TaskCard(
                                    task = task,
                                    onTaskClick = {
                                        taskToEdit = task
                                        showBottomSheet = true
                                    },
                                    onCheckboxClick = {
                                        viewModel.processCommand(TaskCommand.SwitchTaskStatus(task.id))
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showBottomSheet = false
                taskToEdit = null
            },
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            AddBottomSheetTask(
                initialTitle = taskToEdit?.title ?: "",
                initialDeadline = taskToEdit?.deadline,
                initialHasTime = taskToEdit?.hasTime ?: false,
                onSave = { title, deadline, hasTime ->
                    if (taskToEdit != null) {
                        val editedTask = taskToEdit!!.copy(
                            title = title,
                            deadline = deadline,
                            hasTime = hasTime
                        )
                        viewModel.processCommand(TaskCommand.EditTask(editedTask))
                    } else {
                        viewModel.processCommand(TaskCommand.AddTask(title, deadline, hasTime))
                    }
                    showBottomSheet = false
                    taskToEdit = null
                },
                onDelete = {
                    taskToEdit?.let { task ->
                        viewModel.processCommand(TaskCommand.DeletedTask(task.id))
                        showBottomSheet = false
                        taskToEdit = null
                    }
                },
                onDismiss = {
                    showBottomSheet = false
                    taskToEdit = null
                }
            )
        }
    }

    if (showDeleteCompletedDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteCompletedDialog = false },
            title = { Text("Delete completed tasks?") },
            text = {
                Text(
                    "${state.completedTasks.size} " +
                            "tasks will be deleted. " +
                            "This action cannot be undone."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.processCommand(TaskCommand.DeleteCompletedTasks)
                    showDeleteCompletedDialog = false
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteCompletedDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    LaunchedEffect(initialTaskId, state.activeTasks, state.completedTasks) {
        if (initialTaskId != null && taskToEdit == null) {
            val task = (state.activeTasks + state.completedTasks)
                .firstOrNull { it.id == initialTaskId }
            if (task != null) {
                taskToEdit = task
                showBottomSheet = true
            }
        }
    }
}



@Composable
fun ActiveHeader(
    title: String,
    count: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun CompletedHeader(
    title: String,
    count: Int,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
        }

        Icon(
            painter = if (isExpanded) painterResource(R.drawable.keyboard_arrow_up_24dp) else painterResource(R.drawable.keyboard_arrow_down_24dp),
            contentDescription = if (isExpanded) "Collapse" else "Expand",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun TaskCard(
    modifier: Modifier = Modifier,
    task: Task,
    onTaskClick: (Task) -> Unit,
    onCheckboxClick: () -> Unit,
    isDragging: Boolean = false,
    dragHandle: Modifier? = null
) {
    val scale by animateFloatAsState(
        targetValue = if (isDragging) 1.03f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "TaskScale"
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (isDragging) 32.dp else 20.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy),
        label = "TaskShape"
    )
    Card(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ),
        shape = RoundedCornerShape(cornerRadius),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isDragging) 6.dp else 0.dp,
            pressedElevation = 0.dp
        ),
        onClick = { onTaskClick(task) },
        colors = if (isDragging) {
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.secondaryContainer
            )
        } else {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onCheckboxClick() },
                contentAlignment = Alignment.Center
            ) {
                if (task.isCompleted) {
                    Icon(
                        painter = painterResource(R.drawable.check_24dp),
                        contentDescription = "Completed",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.circle_24dp),
                        contentDescription = "Not completed",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (task.isCompleted) FontWeight.Normal else FontWeight.Medium,
                    color = if (task.isCompleted)
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else
                        MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2
                )

                task.deadline?.let { deadline ->
                    val urgency = getDeadlineUrgency(deadline)
                    val color = deadlineColor(urgency, task.isCompleted)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            modifier = Modifier.size(14.dp),
                            painter = painterResource(R.drawable.time_24dp),
                            contentDescription = "Calendar",
                            tint = color
                        )
                        Text(
                            modifier = Modifier.padding(top = 2.dp),
                            text = DateFormatter.formatTimestamp(deadline, task.hasTime),
                            style = MaterialTheme.typography.bodySmall,
                            color = color

                        )
                    }
                }
            }

            if (dragHandle != null) {
                Box(
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(48.dp)
                        .then(dragHandle),

                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.drag_indicator_24dp),
                        contentDescription = "Drag to reorder task",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

        }
    }
}

//package com.parzival.ptask.presentation.screen
//
//import androidx.compose.animation.animateContentSize
//import androidx.compose.animation.core.Spring
//import androidx.compose.animation.core.spring
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.gestures.detectDragGestures
//import androidx.compose.foundation.gestures.scrollBy
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.PaddingValues
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.layout.width
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.foundation.lazy.rememberLazyListState
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.AlertDialog
//import androidx.compose.material3.Card
//import androidx.compose.material3.CardDefaults
//import androidx.compose.material3.Icon
//import androidx.compose.material3.IconButton
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Scaffold
//import androidx.compose.material3.Text
//import androidx.compose.material3.TopAppBar
//import androidx.compose.material3.TopAppBarDefaults
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.collectAsState
//import androidx.compose.runtime.getValue
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.text.font.FontWeight
//import androidx.lifecycle.viewmodel.compose.viewModel
//import androidx.compose.material3.ExperimentalMaterial3Api
//import androidx.compose.material3.FloatingActionButton
//import androidx.compose.material3.LargeFloatingActionButton
//import androidx.compose.material3.ModalBottomSheet
//import androidx.compose.material3.SnackbarHostState
//import androidx.compose.material3.TextButton
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.rememberCoroutineScope
//import androidx.compose.runtime.rememberUpdatedState
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.graphics.graphicsLayer
//import androidx.compose.ui.input.pointer.pointerInput
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.platform.LocalDensity
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.text.style.TextDecoration
//import androidx.compose.ui.text.style.TextOverflow
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.util.fastCbrt
//import androidx.compose.ui.zIndex
//import com.parzival.ptask.R
//import com.parzival.ptask.domain.Task
//import kotlinx.coroutines.CoroutineScope
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.delay
//import kotlinx.coroutines.launch
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun TaskScreen(
//    modifier: Modifier = Modifier,
//    initialTaskId: Int? = null,
//    openAddTask: Boolean = false
//) {
//    val context = LocalContext.current
//    val viewModel: TaskViewModel = viewModel(
//        factory = TaskViewModelFactory(context)
//    )
//    val state by viewModel.state.collectAsState()
//    var showBottomSheet by remember { mutableStateOf(openAddTask) }
//    var taskToEdit by remember { mutableStateOf<Task?>(null) }
//    var isCompletedExpanded by remember { mutableStateOf(false) }
//    var showDeleteCompletedDialog by remember { mutableStateOf(false) }
//
//    val listState = rememberLazyListState()
//
//    val reorder = remember(listState) {
//        TaskReorderState(listState)
//    }
//
//    val activeIds = state.activeTasks.map { it.id }
//    val latestIds by rememberUpdatedState(activeIds)
//
//    val byId = state.activeTasks.associateBy { it.id }
//
//    val displayedTasks = reorder.order
//        ?.mapNotNull { byId[it] }
//        ?.takeIf { it.size == state.activeTasks.size }
//        ?: state.activeTasks
//
//    LaunchedEffect(activeIds) {
//        reorder.reconcile(activeIds)
//    }
//
//    val density = LocalDensity.current
//
//    LaunchedEffect(reorder.draggedId) {
//        if (reorder.draggedId != null) {
//            val edge = with(density) { 72.dp.toPx() }
//            val speed = with(density) { 12.dp.toPx() }
//
//            while (reorder.draggedId != null) {
//                val delta = reorder.scrollDelta(edge, speed)
//
//                if (delta != 0f) {
//                    listState.scrollBy(delta)
//                }
//
//                reorder.moveIfNeeded()
//
//                delay(16)
//            }
//        }
//    }
//
//
//    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = {
//                    Text(
//                       text = "PTask",
//                        style = MaterialTheme.typography.headlineLarge,
//                        fontWeight = FontWeight.Bold
//                    )
//                },
//                actions = {
//                    IconButton(
//                        onClick = { showDeleteCompletedDialog = true },
//                        enabled = state.completedTasks.isNotEmpty()
//
//                    ) {
//                        Icon(
//                            painter = painterResource(R.drawable.delete_24dp),
//                            contentDescription = "Trash"
//                        )
//                    }
//                },
//                colors = TopAppBarDefaults.topAppBarColors(
//                    containerColor = MaterialTheme.colorScheme.surface,
//                    scrolledContainerColor = MaterialTheme.colorScheme.surface
//                )
//            )
//        },
//        floatingActionButton = {
//            FloatingActionButton(
//                onClick = {
//                    taskToEdit = null
//                    showBottomSheet = true
//                },
//                containerColor = MaterialTheme.colorScheme.primaryContainer,
//                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
//            ) {
//                Icon(
//                    painter = painterResource(R.drawable.add_24dp),
//                    contentDescription = "Add task",
//                    modifier = Modifier.size(28.dp)
//                )
//            }
//        }
//    ) {paddingValues ->
//        Box(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(paddingValues)
//        ) {
//            if (state.activeTasks.isEmpty() && state.completedTasks.isEmpty()) {
//                Column(
//                    modifier = Modifier
//                        .fillMaxSize()
//                        .padding(32.dp),
//                    horizontalAlignment = Alignment.CenterHorizontally,
//                    verticalArrangement = Arrangement.Center
//                ) {
//                    Icon(
//                        painter = painterResource(R.drawable.check_circle_24dp),
//                        contentDescription = null,
//                        modifier = Modifier.size(80.dp),
//                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
//                    )
//                    Text(
//                        text = "No tasks yet",
//                        style = MaterialTheme.typography.headlineSmall,
//                        color = MaterialTheme.colorScheme.onSurfaceVariant
//                    )
//                    Text(
//                        text = "Tap + to add your first task",
//                        style = MaterialTheme.typography.bodyLarge,
//                        color = MaterialTheme.colorScheme.onSurfaceVariant
//                    )
//                }
//            } else {
//                LazyColumn(
//                    state = listState,
//                    userScrollEnabled = reorder.draggedId == null,
//                    modifier = Modifier.fillMaxSize(),
//                    contentPadding = PaddingValues(16.dp),
//                    verticalArrangement = Arrangement.spacedBy(16.dp)
//                ) {
//                    item {
//                        ActiveHeader(
//                            title = "Active task",
//                            count = state.activeTasks.size
//                        )
//                    }
//                    items(displayedTasks, key = { it.id }) { task ->
//
//                        val dragging = reorder.draggedId == task.id
//
//                        TaskCard(
//                            modifier = Modifier
//                                .zIndex(if (dragging) 1f else 0f)
//                                .then(
//                                    if (dragging) Modifier
//                                    else Modifier.animateItem()
//                                )
//                                .graphicsLayer {
//                                    translationY = reorder.translation(task.id)
//                                },
//
//                            task = task,
//                            isDragging = dragging,
//
//                            dragHandle = Modifier.pointerInput(task.id) {
//                                detectDragGestures(
//                                    onDragStart = {
//                                        reorder.start(
//                                            task.id,
//                                            reorder.order ?: latestIds
//                                        )
//                                    },
//
//                                    onDragEnd = {
//                                        reorder.finish()?.let {
//                                            viewModel.processCommand(
//                                                TaskCommand.ReorderTasks(it)
//                                            )
//                                        }
//                                    },
//
//                                    onDragCancel = {
//                                        reorder.cancel()
//                                    },
//
//                                    onDrag = { change, amount ->
//                                        change.consume()
//                                        reorder.drag(amount.y)
//                                    }
//                                )
//                            },
//
//                            onTaskClick = {
//                                taskToEdit = task
//                                showBottomSheet = true
//                            },
//
//                            onCheckboxClick = {
//                                viewModel.processCommand(
//                                    TaskCommand.SwitchTaskStatus(task.id)
//                                )
//                            }
//                        )
//                    }
//                    if (state.completedTasks.isNotEmpty()) {
//                        item {
//                            CompletedHeader(
//                                title = "Completed",
//                                count = state.completedTasks.size,
//                                isExpanded = isCompletedExpanded,
//                                onToggle = { isCompletedExpanded = !isCompletedExpanded }
//                            )
//                        }
//
//                        if (isCompletedExpanded) {
//                            items(state.completedTasks) { task ->
//                                TaskCard(
//                                    task = task,
//                                    onTaskClick = {
//                                        taskToEdit = task
//                                        showBottomSheet = true
//                                    },
//                                    onCheckboxClick = {
//                                        viewModel.processCommand(TaskCommand.SwitchTaskStatus(task.id))
//                                    }
//                                )
//                            }
//                        }
//                    }
//                }
//            }
//        }
//    }
//
//    if (showBottomSheet) {
//        ModalBottomSheet(
//            onDismissRequest = {
//                showBottomSheet = false
//                taskToEdit = null
//            },
//            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
//            containerColor = MaterialTheme.colorScheme.surface
//        ) {
//            AddBottomSheetTask(
//                initialTitle = taskToEdit?.title ?: "",
//                initialDeadline = taskToEdit?.deadline,
//                initialHasTime = taskToEdit?.hasTime ?: false,
//                onSave = { title, deadline, hasTime ->
//                    if (taskToEdit != null) {
//                        val editedTask = taskToEdit!!.copy(
//                            title = title,
//                            deadline = deadline,
//                            hasTime = hasTime
//                        )
//                        viewModel.processCommand(TaskCommand.EditTask(editedTask))
//                    } else {
//                        viewModel.processCommand(TaskCommand.AddTask(title, deadline, hasTime))
//                    }
//                    showBottomSheet = false
//                    taskToEdit = null
//                },
//                onDelete = {
//                    taskToEdit?.let { task ->
//                        viewModel.processCommand(TaskCommand.DeletedTask(task.id))
//                        showBottomSheet = false
//                        taskToEdit = null
//                    }
//                },
//                onDismiss = {
//                    showBottomSheet = false
//                    taskToEdit = null
//                }
//            )
//        }
//    }
//
//    if (showDeleteCompletedDialog) {
//        AlertDialog(
//            onDismissRequest = { showDeleteCompletedDialog = false },
//            title = { Text("Delete completed tasks?") },
//            text = {
//                Text(
//                    "${state.completedTasks.size} " +
//                            "tasks will be deleted. " +
//                            "This action cannot be undone."
//                )
//            },
//            confirmButton = {
//                TextButton(onClick = {
//                    viewModel.processCommand(TaskCommand.DeleteCompletedTasks)
//                    showDeleteCompletedDialog = false
//                }) {
//                    Text("Delete", color = MaterialTheme.colorScheme.error)
//                }
//            },
//            dismissButton = {
//                TextButton(onClick = { showDeleteCompletedDialog = false }) {
//                    Text("Cancel")
//                }
//            }
//        )
//    }
//
//    LaunchedEffect(initialTaskId, state.activeTasks, state.completedTasks) {
//        if (initialTaskId != null && taskToEdit == null) {
//            val task = (state.activeTasks + state.completedTasks)
//                .firstOrNull { it.id == initialTaskId }
//            if (task != null) {
//                taskToEdit = task
//                showBottomSheet = true
//            }
//        }
//    }
//}
//
//
//
//@Composable
//fun ActiveHeader(
//    title: String,
//    count: Int
//) {
//    Row(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(horizontal = 4.dp, vertical = 8.dp),
//        verticalAlignment = Alignment.CenterVertically,
//        horizontalArrangement = Arrangement.spacedBy(8.dp)
//    ) {
//        Text(
//            text = title,
//            style = MaterialTheme.typography.titleLarge,
//            fontWeight = FontWeight.Bold,
//            color = MaterialTheme.colorScheme.primary
//        )
//        Text(
//            text = "(${count})",
//            style = MaterialTheme.typography.titleLarge,
//            fontWeight = FontWeight.Bold,
//            color = MaterialTheme.colorScheme.onSurfaceVariant
//        )
//    }
//}
//
//@Composable
//fun CompletedHeader(
//    title: String,
//    count: Int,
//    isExpanded: Boolean,
//    onToggle: () -> Unit
//) {
//    Row(
//        modifier = Modifier
//            .fillMaxWidth()
//            .clickable { onToggle() }
//            .padding(horizontal = 4.dp, vertical = 8.dp),
//        verticalAlignment = Alignment.CenterVertically,
//        horizontalArrangement = Arrangement.SpaceBetween
//    ) {
//        Row(
//            verticalAlignment = Alignment.CenterVertically,
//            horizontalArrangement = Arrangement.spacedBy(8.dp)
//        ) {
//
//            Text(
//                text = title,
//                style = MaterialTheme.typography.titleLarge,
//                fontWeight = FontWeight.SemiBold,
//                color = MaterialTheme.colorScheme.onSurface
//            )
//            Text(
//                text = "(${count})",
//                style = MaterialTheme.typography.titleLarge,
//                color = MaterialTheme.colorScheme.onSurfaceVariant,
//                fontWeight = FontWeight.SemiBold
//            )
//        }
//
//        Icon(
//            painter = if (isExpanded) painterResource(R.drawable.keyboard_arrow_up_24dp) else painterResource(R.drawable.keyboard_arrow_down_24dp),
//            contentDescription = if (isExpanded) "Collapse" else "Expand",
//            tint = MaterialTheme.colorScheme.onSurfaceVariant,
//            modifier = Modifier.size(24.dp)
//        )
//    }
//}
//
//@Composable
//fun TaskCard(
//    modifier: Modifier = Modifier,
//    task: Task,
//    onTaskClick: (Task) -> Unit,
//    onCheckboxClick: () -> Unit,
//    isDragging: Boolean = false,
//    dragHandle: Modifier? = null
//) {
//    Card(
//        modifier = modifier
//            .fillMaxWidth()
//            .animateContentSize(
//                animationSpec = spring(
//                    dampingRatio = Spring.DampingRatioMediumBouncy,
//                    stiffness = Spring.StiffnessLow
//                )
//            ),
//        shape = MaterialTheme.shapes.medium,
//        elevation = CardDefaults.cardElevation(
//            defaultElevation = if (isDragging) 8.dp else 2.dp,
//            pressedElevation = 4.dp
//        ),
//        onClick = { onTaskClick(task) },
//        colors = if (isDragging) {
//            CardDefaults.cardColors(
//                containerColor =
//                    MaterialTheme.colorScheme.secondaryContainer
//            )
//        } else {
//            CardDefaults.cardColors()
//        }
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(20.dp),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Box(
//                modifier = Modifier
//                    .size(28.dp)
//                    .clickable { onCheckboxClick() },
//                contentAlignment = Alignment.Center
//            ) {
//                if (task.isCompleted) {
//                    Icon(
//                        painter = painterResource(R.drawable.check_24dp),
//                        contentDescription = "Completed",
//                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
//                        modifier = Modifier.size(24.dp)
//                    )
//                } else {
//                    Icon(
//                        painter = painterResource(R.drawable.circle_24dp),
//                        contentDescription = "Not completed",
//                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
//                        modifier = Modifier.size(24.dp)
//                    )
//                }
//            }
//
//            Spacer(modifier = Modifier.width(16.dp))
//
//            Column(
//                modifier = Modifier.weight(1f)
//            ) {
//                Text(
//                    text = task.title,
//                    style = MaterialTheme.typography.titleMedium,
//                    fontWeight = if (task.isCompleted) FontWeight.Normal else FontWeight.Medium,
//                    color = if (task.isCompleted)
//                        MaterialTheme.colorScheme.onSurfaceVariant
//                    else
//                        MaterialTheme.colorScheme.onSurface,
//                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
//                    overflow = TextOverflow.Ellipsis,
//                    maxLines = 2
//                )
//
//                task.deadline?.let { deadline ->
//                    val urgency = getDeadlineUrgency(deadline)
//                    val color = deadlineColor(urgency, task.isCompleted)
//                    Spacer(modifier = Modifier.height(8.dp))
//                    Row(
//                        verticalAlignment = Alignment.CenterVertically,
//                        horizontalArrangement = Arrangement.spacedBy(6.dp)
//                    ) {
//                        Icon(
//                            modifier = Modifier.size(14.dp),
//                            painter = painterResource(R.drawable.time_24dp),
//                            contentDescription = "Calendar",
//                            tint = color
//                        )
//                        Text(
//                            modifier = Modifier.padding(top = 2.dp),
//                            text = DateFormatter.formatTimestamp(deadline, task.hasTime),
//                            style = MaterialTheme.typography.bodySmall,
//                            color = color
//
//                        )
//                    }
//                }
//            }
//
//            if (dragHandle != null) {
//                Box(
//                    modifier = Modifier
//                        .padding(start = 8.dp)
//                        .size(48.dp)
//                        .then(dragHandle),
//
//                    contentAlignment = Alignment.Center
//                ) {
//                    Icon(
//                        painter = painterResource(R.drawable.drag_indicator_24dp),
//                        contentDescription = "Drag to reorder task",
//                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
//                        modifier = Modifier.size(24.dp)
//                    )
//                }
//            }
//
//        }
//    }
//}
