package com.yagay.ListCleaner.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Row height the drag handle uses as one swap step. It matches the minimum touch target of
 * every reorderable row, so dragging past one row moves the item exactly one position.
 */
private val DRAG_STEP = 56.dp

/**
 * Long-press drag handle shared by the tile list, the text-processing list and the priority
 * page. Dragging past one row height swaps the item with its neighbour and reports the move
 * as (from, to) indices; the caller persists the new order. The handle itself is a 44dp
 * target and never consumes the row's other controls.
 */
@Composable
internal fun Modifier.dragHandle(
    index: Int,
    itemCount: Int,
    enabled: Boolean = true,
    onMove: (from: Int, to: Int) -> Unit,
): Modifier {
    if (!enabled) return this.size(V2Theme.minTouchTarget)
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val stepPx = with(density) { DRAG_STEP.toPx() }
    // The gesture coroutine outlives recompositions: read the latest index, list size and
    // callback through updated state, otherwise a reorder would keep calling the first
    // composition's closure and every later move would be computed from a stale base.
    val latestIndex by rememberUpdatedState(index)
    val latestCount by rememberUpdatedState(itemCount)
    val latestOnMove by rememberUpdatedState(onMove)
    var currentIndex by remember { mutableStateOf(index) }
    return this
        .size(V2Theme.minTouchTarget)
        .pointerInput(Unit) {
            var accumulated = 0f
            detectDragGesturesAfterLongPress(
                onDragStart = {
                    accumulated = 0f
                    currentIndex = latestIndex
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                },
                onDrag = { change, dragAmount ->
                    change.consume()
                    accumulated += dragAmount.y
                    while (accumulated > stepPx && currentIndex < latestCount - 1) {
                        accumulated -= stepPx
                        latestOnMove(currentIndex, currentIndex + 1)
                        currentIndex += 1
                    }
                    while (accumulated < -stepPx && currentIndex > 0) {
                        accumulated += stepPx
                        latestOnMove(currentIndex, currentIndex - 1)
                        currentIndex -= 1
                    }
                },
                onDragEnd = { accumulated = 0f },
                onDragCancel = { accumulated = 0f },
            )
        }
}


/**
 * The single drag-handle rendering shared by the tile list, the text-processing list and the
 * priority page. The handle owns only the long-press drag gesture; the caller owns the move
 * persistence through [onMove].
 */
@Composable
internal fun ReorderHandle(
    index: Int,
    itemCount: Int,
    enabled: Boolean,
    onMove: (from: Int, to: Int) -> Unit,
    @StringRes contentDescriptionRes: Int,
    modifier: Modifier = Modifier,
    iconSize: Dp = V2Theme.Sizes.iconSize,
    tint: Color? = null,
) {
    Box(
        modifier = modifier.dragHandle(index, itemCount, enabled, onMove),
        contentAlignment = Alignment.Center,
    ) {
        AdaptiveIcon(
            Icons.Rounded.DragHandle,
            contentDescription = stringResource(contentDescriptionRes),
            modifier = Modifier.size(iconSize),
            tint = tint ?: MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Reorders the [visibleIds] inside the full saved order [full] by moving the entry at
 * [from] to [to] among the visible entries. Ids in [visibleIds] that are absent from [full]
 * are appended in their visible order, and ids of [full] outside [visibleIds] keep their
 * relative positions, so filtering never loses an unseen entry's slot.
 */
internal fun reorderVisibleIds(
    full: List<String>,
    visibleIds: List<String>,
    from: Int,
    to: Int,
): List<String> {
    if (from == to || from !in visibleIds.indices || to !in visibleIds.indices) return full
    val reordered = visibleIds.toMutableList().apply { add(to, removeAt(from)) }
    val visibleSet = visibleIds.toSet()
    val result = ArrayList<String>(full.size + visibleIds.size)
    var cursor = 0
    full.forEach { id ->
        if (id in visibleSet) {
            if (cursor < reordered.size) result.add(reordered[cursor++])
        } else {
            result.add(id)
        }
    }
    while (cursor < reordered.size) result.add(reordered[cursor++])
    return result.distinct()
}
