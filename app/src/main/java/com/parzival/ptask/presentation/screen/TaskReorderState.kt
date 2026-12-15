package com.parzival.ptask.presentation.screen

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

internal class TaskReorderState(
    private val listState: LazyListState
) {
    var order by mutableStateOf<List<Int>?>(null)
        private set

    var draggedId by mutableStateOf<Int?>(null)
        private set

    private var center by mutableFloatStateOf(0f)
    private var originalOrder: List<Int> = emptyList()

    fun start(id: Int, ids: List<Int>) {
        if (draggedId != null || id !in ids) return

        val item = listState.layoutInfo.visibleItemsInfo
            .firstOrNull { it.key == id } ?: return

        originalOrder = ids
        order = ids
        center = item.offset + item.size / 2f
        draggedId = id
    }

    fun drag(delta: Float) {
        if (draggedId == null) return

        center += delta
        moveIfNeeded()
    }

    fun moveIfNeeded() {
        val id = draggedId ?: return
        val ids = order ?: return
        val from = ids.indexOf(id)

        val visible = listState.layoutInfo.visibleItemsInfo
        val item = visible.firstOrNull {
            it.key == id
        } ?: return

        if (item.index != from + 1) return

        val itemCenter = item.offset + item.size / 2f

        val candidates = visible.filter {
            (it.key as? Int)?.let { key ->
                key != id && key in ids
            } == true
        }

        val target = if (center > itemCenter) {
            candidates.lastOrNull {
                it.index > item.index &&
                        center >= it.offset + it.size / 2f
            }
        } else {
            candidates.firstOrNull {
                it.index < item.index &&
                        center <= it.offset + it.size / 2f
            }
        } ?: return

        val to = ids.indexOf(target.key as Int)

        order = ids.toMutableList().apply {
            add(to, removeAt(from))
        }
    }

    fun translation(id: Int): Float {
        if (draggedId != id) return 0f

        val item = listState.layoutInfo.visibleItemsInfo
            .firstOrNull { it.key == id } ?: return 0f

        return center - item.offset - item.size / 2f
    }

    fun scrollDelta(edge: Float, maxSpeed: Float): Float {
        if (draggedId == null) return 0f

        val info = listState.layoutInfo
        val first = info.viewportStartOffset.toFloat()
        val last = info.viewportEndOffset.toFloat()
        val ids = order ?: return 0f

        val lastActive = info.visibleItemsInfo
            .firstOrNull { it.key == ids.lastOrNull() }

        return when {
            center < first + edge ->
                -((first + edge - center) / edge)
                    .coerceIn(0f, 1f) * maxSpeed

            center > last - edge -> {
                val speed =
                    ((center - last + edge) / edge)
                        .coerceIn(0f, 1f) * maxSpeed

                if (lastActive == null) speed
                else speed.coerceAtMost(
                    (lastActive.offset + lastActive.size - last)
                        .coerceAtLeast(0f)
                )
            }

            else -> 0f
        }
    }

    fun finish(): List<Int>? {
        if (draggedId == null) return null

        draggedId = null
        val result = order

        if (result == originalOrder) {
            order = null
            return null
        }

        return result
    }

    fun cancel() {
        draggedId = null
        order = null
    }

    fun reconcile(ids: List<Int>) {
        val current = order ?: return

        if (current.toSet() != ids.toSet()) cancel()
        else if (draggedId == null && current == ids)
            order = null
    }
}