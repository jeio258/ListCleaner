package com.yagay.ListCleaner.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.domain.AppType

/**
 * One row of a component list: the component itself plus, when the page spans Apps, the
 * owning App line. [kindTag] is the tag text, [hidden] marks a text-processing entry whose
 * resolver rule is hidden, and [showSwitch] hides the enable switch for pages whose state
 * is not the Android component enabled state (the text-processing page).
 */
data class ComponentRowUi(
    val item: ComponentItemUi,
    val appLabel: String = "",
    val packageName: String = item.packageName,
    val kindTag: String = item.kind.name,
    val hidden: Boolean = false,
    val showSwitch: Boolean = true,
)

/**
 * Whether one component row survives the active view filter and the search text. The
 * filter wording differs per page, the semantics do not: SHOW_SELECTED is the hidden or
 * disabled state, HIDE_SELECTED its complement, LOCKED the bulk lock.
 */
internal fun componentRowMatches(
    row: ComponentRowUi,
    filter: UiFilter,
    query: String,
): Boolean {
    val matchesFilter = when (filter) {
        UiFilter.ALL -> true
        UiFilter.SHOW_SELECTED -> row.hidden || !row.item.enabled
        UiFilter.HIDE_SELECTED -> !row.hidden && row.item.enabled
        UiFilter.LOCKED -> row.item.locked
    }
    if (!matchesFilter) return false
    if (query.isBlank()) return true
    return sequenceOf(
        row.item.label,
        row.item.owner,
        row.item.componentName,
        row.appLabel,
        row.packageName,
    ).any { it.contains(query, ignoreCase = true) }
}

/**
 * One component list page: the shared surface of the App component page, the global tile
 * page and the global text-processing page.
 *
 * The page owns the whole list contract: the search field, the view filter row with the
 * two-state select-all button and the optional reset action, the status strip, the staged
 * draft bar, the empty and filtered-empty states, the flat row list and the single batch
 * confirmation dialog. Callers only supply the rows and forward the writes; a caller that
 * omits a callback gets a read-only surface without a dead control.
 *
 * [onMove] receives indices into the currently visible list, not into [rows]: the host maps
 * them onto its full order list so filtering never reorders rows that are hidden right now.
 */
@Composable
internal fun ComponentListScreen(
    rows: List<ComponentRowUi>,
    filter: UiFilter,
    onFilterChange: (UiFilter) -> Unit,
    query: String,
    onQueryChange: (String) -> Unit,
    @StringRes searchHintRes: Int,
    @StringRes emptyRes: Int,
    modifier: Modifier = Modifier,
    filterLabelOf: @Composable (UiFilter) -> String = { componentFilterLabel(it) },
    countText: (@Composable (visibleCount: Int) -> String)? = null,
    chips: (@Composable () -> Unit)? = null,
    hasData: Boolean = rows.isNotEmpty(),
    onClearFilters: (() -> Unit)? = null,
    selectedKeys: Set<String> = emptySet(),
    onSelect: ((String, Boolean) -> Unit)? = null,
    onApplyDesired: (() -> Unit)? = null,
    onDiscardDesired: (() -> Unit)? = null,
    onToggle: ((String, Boolean) -> Unit)? = null,
    onRename: ((String) -> Unit)? = null,
    @StringRes renameRes: Int = R.string.v2b_action_rename,
    @StringRes dragRes: Int? = null,
    onMove: ((from: Int, to: Int) -> Unit)? = null,
    onLockItem: ((String, Boolean) -> Unit)? = null,
    onResetDefault: (() -> Unit)? = null,
    @StringRes resetConfirmRes: Int = R.string.v2q_reset_confirm_generic,
    resetInOptionsMenu: Boolean = false,
    busy: Boolean = false,
    progress: RootBatchProgress? = null,
    message: String? = null,
    warning: String? = null,
    onCancelBatch: (() -> Unit)? = null,
    rootNotice: String? = null,
    onDismissRootNotice: (() -> Unit)? = null,
) {
    val colors = V2Theme.colors()
    val selectable = onSelect != null
    val expandedClasses = rememberV2bExpandedKeys()
    var pendingBatch by remember { mutableStateOf<BatchPlan?>(null) }
    rootNotice?.let { notice ->
        if (onDismissRootNotice != null) {
            ComponentRootNoticeDialog(notice, onDismissRootNotice)
        }
    }

    val visible = remember(rows, filter, query) {
        rows.filter { componentRowMatches(it, filter, query) }
    }
    val visibleTargets = remember(visible, selectedKeys) {
        visible.map { row ->
            BatchTarget(
                key = row.item.key,
                available = row.item.available,
                locked = row.item.locked,
                systemApp = row.item.appType == AppType.SYSTEM,
                packageName = row.packageName,
                stagedDisabled = row.item.key in selectedKeys,
            )
        }
    }
    val visibleEditable = visibleTargets.filter { it.available && !it.locked }
    val allVisibleSelected = allEligibleSelected(
        eligibleCount = visibleEditable.size,
        selectedCount = visibleEditable.count { it.stagedDisabled },
    )
    val selectAllEnabled = selectable && !busy && visibleEditable.isNotEmpty()
    val trailing: @Composable () -> Unit = {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (selectable) {
                ComponentSelectAllButton(
                    allSelected = allVisibleSelected,
                    enabled = selectAllEnabled,
                    onClick = {
                        pendingBatch = planBatch(
                            action = !allVisibleSelected,
                            targets = visibleTargets,
                        )
                    },
                )
            }
            if (onResetDefault != null) {
                ResetDefaultAction(
                    confirmRes = resetConfirmRes,
                    onConfirm = onResetDefault,
                    inOptionsMenu = resetInOptionsMenu,
                )
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        ComponentStatusArea(
            busy = busy,
            progress = progress,
            onCancelBatch = onCancelBatch,
            warning = warning,
            message = message,
        )
        Column(
            modifier = Modifier.fillMaxWidth().padding(
                start = V2Theme.Spacing.md,
                end = V2Theme.Spacing.md,
                top = 4.dp,
                bottom = 8.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ComponentSearchField(query, onQueryChange, hintRes = searchHintRes)
            chips?.invoke()
            ComponentFilterRow(
                filter = filter,
                onFilterChange = onFilterChange,
                trailing = trailing,
                labelOf = filterLabelOf,
            )
            if (countText != null) {
                AdaptiveText(
                    text = countText(visible.size),
                    fontSize = V2Theme.Type.micro,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (selectedKeys.isNotEmpty() && onApplyDesired != null && onDiscardDesired != null) {
            ComponentPendingBarShared(
                count = selectedKeys.size,
                onApply = onApplyDesired,
                onDiscard = onDiscardDesired,
            )
        }
        if (!hasData) {
            V2bEmptyState(stringResource(emptyRes))
        } else if (visible.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                V2bEmptyState(stringResource(R.string.v2b_component_empty_filtered))
                V2GhostButton(onClick = {
                    onClearFilters?.invoke()
                    onFilterChange(UiFilter.ALL)
                    onQueryChange("")
                }) {
                    AdaptiveText(
                        stringResource(R.string.v2b_component_clear_filters),
                        fontSize = V2Theme.Type.micro,
                        color = colors.textSecondary,
                        maxLines = 1,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(
                    start = V2Theme.Spacing.md,
                    end = V2Theme.Spacing.md,
                    bottom = 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                itemsIndexed(
                    items = visible,
                    key = { _, row -> row.item.key },
                ) { index, row ->
                    ComponentRow(
                        row = row,
                        index = index,
                        itemCount = visible.size,
                        selectedKeys = selectedKeys,
                        selectable = selectable,
                        busy = busy,
                        classExpanded = row.item.key in expandedClasses.value,
                        onToggleClass = {
                            expandedClasses.value = expandedClasses.value.toggle(row.item.key)
                        },
                        onSelect = onSelect,
                        onToggle = onToggle,
                        onRename = onRename,
                        renameRes = renameRes,
                        dragRes = dragRes,
                        onMove = onMove,
                        onLockItem = onLockItem,
                    )
                }
            }
        }
    }

    pendingBatch?.let { plan ->
        BatchConfirmDialog(
            ui = plan.ui,
            onDismiss = { pendingBatch = null },
            onConfirm = {
                pendingBatch = null
                plan.eligibleKeys.forEach { key -> onSelect?.invoke(key, plan.ui.action) }
            },
        )
    }
}

/**
 * One component row, shared by every component list surface.
 *
 * The owning App line is rendered only when [ComponentRowUi.appLabel] is set. The drag
 * handle, the checkbox and the trailing controls sit on the name line so long component
 * class names keep the full row width; the tag line wraps instead of scrolling, so a state
 * label is never cut in half at any font scale.
 */
@Composable
private fun ComponentRow(
    row: ComponentRowUi,
    index: Int,
    itemCount: Int,
    selectedKeys: Set<String>,
    selectable: Boolean,
    busy: Boolean,
    classExpanded: Boolean,
    onToggleClass: () -> Unit,
    onSelect: ((String, Boolean) -> Unit)?,
    onToggle: ((String, Boolean) -> Unit)?,
    onRename: ((String) -> Unit)?,
    @StringRes renameRes: Int,
    @StringRes dragRes: Int?,
    onMove: ((from: Int, to: Int) -> Unit)?,
    onLockItem: ((String, Boolean) -> Unit)?,
) {
    val colors = V2Theme.colors()
    val item = row.item
    val locked = item.locked
    val checked = item.key in selectedKeys
    val selectableNow = selectable && item.available && !locked && !busy
    val canEdit = item.available && !locked && !busy
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(V2Theme.Radius.panel),
        color = colors.card,
        contentColor = colors.textPrimary,
        border = BorderStroke(1.dp, colors.border),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (row.appLabel.isNotBlank() || row.packageName.isNotBlank()) {
            AdaptiveText(
                text = listOf(row.appLabel, row.packageName)
                    .filter { it.isNotBlank() }
                    .joinToString(" · "),
                modifier = Modifier.padding(start = 8.dp, top = 2.dp),
                fontSize = V2Theme.Type.micro,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = V2Theme.minTouchTarget)
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (dragRes != null && onMove != null) {
                ReorderHandle(
                    index = index,
                    itemCount = itemCount,
                    enabled = !locked,
                    onMove = onMove,
                    contentDescriptionRes = dragRes,
                    iconSize = 18.dp,
                    tint = colors.textSecondary,
                )
            }
            if (selectable) {
                Box(
                    modifier = Modifier.heightIn(min = V2Theme.minTouchTarget),
                    contentAlignment = Alignment.Center,
                ) {
                    AdaptiveTriStateCheckbox(
                        state = if (checked) ToggleableState.On else ToggleableState.Off,
                        onClick = { onSelect?.invoke(item.key, !checked) },
                        enabled = selectableNow,
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    AdaptiveText(
                        text = item.label.ifBlank { item.packageName },
                        modifier = Modifier.weight(1f, fill = false),
                        fontSize = V2Theme.Type.body,
                        color = colors.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (row.hidden) {
                        V2bTag(
                            text = stringResource(R.string.v2q_text_hidden_tag),
                            warn = true,
                        )
                    }
                }
                ComponentTagLine(
                    row = row,
                    locked = locked,
                    showStateTag = onToggle != null,
                )
                if (item.componentName.isNotBlank()) {
                    V2bClassName(
                        className = item.componentName,
                        expanded = classExpanded,
                        warn = false,
                        onToggle = onToggleClass,
                    )
                }
                if (classExpanded && item.componentName.isNotBlank()) {
                    AdaptiveText(
                        item.componentName,
                        modifier = Modifier.padding(start = 2.dp),
                        fontSize = V2Theme.Type.micro,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (onToggle != null && row.showSwitch) {
                    AdaptiveSwitch(
                        checked = item.enabled,
                        onCheckedChange = if (canEdit) {
                            { enable -> onToggle(item.key, enable) }
                        } else null,
                        enabled = canEdit,
                    )
                }
                if (onRename != null || onLockItem != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onRename != null && canEdit) {
                            AdaptiveIconButton(
                                onClick = { onRename(item.key) },
                                modifier = Modifier.size(V2Theme.minTouchTarget),
                            ) {
                                AdaptiveIcon(
                                    Icons.Rounded.NoteAdd,
                                    stringResource(renameRes),
                                    Modifier.size(18.dp),
                                    colors.textSecondary,
                                )
                            }
                        }
                        if (onLockItem != null) {
                            AdaptiveIconButton(
                                onClick = { onLockItem(item.key, !locked) },
                                modifier = Modifier.size(V2Theme.minTouchTarget),
                            ) {
                                AdaptiveIcon(
                                    if (locked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                    stringResource(
                                        if (locked) R.string.v2b_component_unlock_item
                                        else R.string.v2b_component_lock_item
                                    ),
                                    Modifier.size(18.dp),
                                    if (locked) colors.accent else colors.textSecondary,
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

/**
 * The tag line of one component row: kind and state on the first line, the folded class
 * name on the next. The state tag only exists on pages that expose the Android enabled
 * state (tiles and components); the text page has no such state.
 */
@Composable
private fun ComponentTagLine(
    row: ComponentRowUi,
    locked: Boolean,
    showStateTag: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            V2bTag(row.kindTag)
            if (showStateTag) {
                if (row.item.blocked != null) {
                    V2bTag(componentBlockedLabel(row.item), warn = true)
                } else {
                    V2bTag(componentStateSourceLabel(row.item), warn = !row.item.enabled)
                }
            }
            if (locked) {
                V2bTag(stringResource(R.string.v2b_component_locked), warn = true)
            }
        }
    }
}
