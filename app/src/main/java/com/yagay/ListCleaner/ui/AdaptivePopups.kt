package com.yagay.ListCleaner.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties

/** One flat modal treatment for app-owned dialogs; native system dialogs are unaffected. */
/** Unified app-owned flat dialog, preserving platform focus and dismiss handling. */
@Composable
internal fun AdaptiveAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: @Composable (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
    properties: DialogProperties = DialogProperties()
) {
    val density = LocalDensity.current
    val containerSize = LocalWindowInfo.current.containerSize
    val maxDialogHeight = with(density) {
        (containerSize.height.toDp() - 48.dp).coerceAtLeast(200.dp)
    }
    Dialog(onDismissRequest = onDismissRequest, properties = properties) {
        Surface(
            modifier = modifier.fillMaxWidth().heightIn(max = maxDialogHeight),
            shape = RoundedCornerShape(V2Theme.Radius.dialog),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            border = BorderStroke(1.dp, V2Theme.colors().border)
        ) {
            Column {
                Column(
                    modifier = Modifier.weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                ) {
                    if (icon != null) {
                        Box(
                            Modifier.fillMaxWidth().padding(top = 20.dp),
                            contentAlignment = Alignment.Center
                        ) { icon() }
                    }
                    if (title != null) {
                        Box(Modifier.fillMaxWidth().padding(
                            start = 20.dp, end = 20.dp,
                            top = if (icon != null) 12.dp else 20.dp,
                            bottom = if (text != null) 8.dp else 4.dp,
                        )) { title() }
                    }
                    if (text != null) {
                        Box(Modifier.fillMaxWidth().padding(
                            start = 20.dp, end = 20.dp,
                            top = if (title != null) 2.dp else 18.dp,
                            bottom = 10.dp,
                        )) { text() }
                    }
                }
                FlatPopupFooter {
                    val dismiss = dismissButton
                    if (dismiss != null) {
                        Box(Modifier.weight(1f)) { dismiss() }
                        Box(Modifier.weight(1f)) { confirmButton() }
                    } else {
                        Box(Modifier.fillMaxWidth()) { confirmButton() }
                    }
                }
            }
        }
    }
}

/**
 * Common anchored Popup engine. Unlike DropdownMenu, it does not inject an
 * 8dp content gutter above and below the first/last item. Only the choices
 * scroll; header and footer remain outside the scroll viewport. The popup
 * is focusable and dismisses on Back or outside clicks.
 */
@Composable
internal fun FlatPopupMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset.Zero,
    scrollState: ScrollState = rememberScrollState(),
    menuWidth: Dp = 224.dp,
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    if (!expanded) return
    val density = LocalDensity.current
    val offsetX = with(density) { offset.x.roundToPx() }
    val offsetY = with(density) { offset.y.roundToPx() }
    val edgeInset = with(density) { 8.dp.roundToPx() }
    val containerSize = LocalWindowInfo.current.containerSize
    val popupMaxHeight = with(density) {
        (containerSize.height.toDp() - 24.dp).coerceAtLeast(96.dp)
    }
    // A fixed profile avoids fillMaxWidth rows expanding menus to the window.
    val actualMenuWidth = with(density) {
        minOf(menuWidth, (containerSize.width.toDp() - 16.dp).coerceAtLeast(120.dp))
    }
    val positionProvider = remember(offsetX, offsetY, edgeInset) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize
            ): IntOffset {
                val maxX = (windowSize.width - edgeInset - popupContentSize.width)
                    .coerceAtLeast(edgeInset)
                val x = (anchorBounds.left + offsetX).coerceIn(edgeInset, maxX)
                val below = anchorBounds.bottom + offsetY
                val above = anchorBounds.top - popupContentSize.height + offsetY
                val maxY = (windowSize.height - edgeInset - popupContentSize.height)
                    .coerceAtLeast(edgeInset)
                val y = when {
                    below + popupContentSize.height <= windowSize.height - edgeInset -> below
                    above >= edgeInset -> above
                    else -> below.coerceIn(edgeInset, maxY)
                }
                return IntOffset(x, y.coerceIn(edgeInset, maxY))
            }
        }
    }
    Popup(
        popupPositionProvider = positionProvider,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(
            focusable = true,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Surface(
            modifier = Modifier.width(actualMenuWidth)
                .then(modifier)
                .heightIn(max = popupMaxHeight),
            shape = RoundedCornerShape(V2Theme.Radius.panel),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            border = BorderStroke(1.dp, V2Theme.colors().border)
        ) {
            Column(Modifier.padding(vertical = 4.dp)) {
                header?.invoke()
                // The available height is measured AFTER header/footer, so no
                // footer height is ever included in the scrolling region.
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(scrollState),
                    content = content
                )
                footer?.invoke()
            }
        }
    }
}


/**
 * Flat footer with a single fixed 48dp minimum target height. No nested menu
 * padding, no TextButton minimum-size modifiers and no implicit vertical inset.
 * The row grows naturally for accessibility font scaling.
 */
@Composable
internal fun FlatPopupFooter(
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}


/** Flat menu row: the popup owns scroll, and options own a single 48dp target. */
@Composable
internal fun AdaptiveDropdownMenuItem(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.surface
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 1.dp),
        enabled = enabled,
        shape = RoundedCornerShape(V2Theme.Radius.small),
        color = containerColor,
        contentColor = if (enabled) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (leadingIcon != null) Box { leadingIcon() }
            Box(Modifier.weight(1f)) { text() }
            if (trailingIcon != null) Box { trailingIcon() }
        }
    }
}

