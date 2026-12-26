package com.yagay.ListCleaner.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.domain.ComponentCandidate
import com.yagay.ListCleaner.domain.ComponentRule
import com.yagay.ListCleaner.ui.AdaptiveIcon
import com.yagay.ListCleaner.ui.AdaptiveIconButton
import com.yagay.ListCleaner.ui.AdaptiveText
import com.yagay.ListCleaner.ui.AdaptiveTriStateCheckbox
import com.yagay.ListCleaner.ui.LockOpen
import com.yagay.ListCleaner.ui.NoteAdd
import com.yagay.ListCleaner.ui.V2Chip
import com.yagay.ListCleaner.ui.V2Theme

/** Text-processing wording of the four shared view filters. */
@Composable
internal fun textFilterLabel(filter: UiFilter): String = stringResource(
    when (filter) {
        UiFilter.ALL -> R.string.v2_filter_all
        UiFilter.SHOW_SELECTED -> R.string.v2_filter_hidden
        UiFilter.HIDE_SELECTED -> R.string.v2_filter_visible
        UiFilter.LOCKED -> R.string.filter_locked
    }
)

/**
 * Text processing segment of one App's submenu: the PROCESS_TEXT entries the App registers
 * for the text selection menu.
 *
 * [selected] is the effective selection (committed plus staged), so a checkbox reads back
 * what the user just ticked; [committed] is the applied rule set and the only source of the
 * view filter, so ticking a row stages a change without moving it between views.
 *
 * Rows are listed flat and ordered by the host. The drag handle reports the move as
 * (fromVisible, toVisible) indices of the currently visible list and the host persists the
 * new order. A locked row renders its controls disabled and is excluded from bulk actions.
 * [busy] disables every write while a commit is in flight.
 */
@Composable
internal fun TextDimension(
    entries: List<ComponentCandidate>,
    selected: Set<ComponentRule>,
    committed: Set<ComponentRule>,
    onToggle: (ComponentRule, Boolean) -> Unit,
    onRename: (ComponentRule) -> Unit,
    customTitleOf: (ComponentRule) -> String?,
    onMove: (fromVisible: Int, toVisible: Int) -> Unit,
    filter: UiFilter,
    onFilterChange: (UiFilter) -> Unit,
    modifier: Modifier = Modifier,
    lockedKeys: Set<String> = emptySet(),
    onLockToggle: ((ComponentRule, Boolean) -> Unit)? = null,
    onResetDefault: (() -> Unit)? = null,
    busy: Boolean = false,
    query: String = "",
    onQueryChange: ((String) -> Unit)? = null,
    @StringRes searchHintRes: Int = R.string.v2q_text_search_hint,
) {
    val expandedClasses = rememberV2bExpandedKeys()
    val labelOf: (ComponentCandidate) -> String = { candidate ->
        customTitleOf(candidate.rule).orEmpty().takeIf { it.isNotBlank() } ?: candidate.readableLabel()
    }
    val visible = entries.filter { candidate ->
        val rule = candidate.rule
        val locked = rule.id in lockedKeys
        val matchesFilter = when (filter) {
            UiFilter.ALL -> true
            UiFilter.SHOW_SELECTED -> rule in committed
            UiFilter.HIDE_SELECTED -> rule !in committed
            UiFilter.LOCKED -> locked
        }
        val needle = query.trim().lowercase()
        matchesFilter && (needle.isEmpty() || sequenceOf(
            labelOf(candidate),
            candidate.rule.className,
            candidate.rule.packageName,
            candidate.appLabel,
        ).any { it.lowercase().contains(needle) })
    }
    val hiddenCount = entries.count { it.rule in committed }
    val visibleEditable = visible.filter { it.rule.id !in lockedKeys }
    val allVisibleSelected = visibleEditable.isNotEmpty() &&
        visibleEditable.all { it.rule in selected }
    val selectAllEnabled = !busy && visibleEditable.isNotEmpty()

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (onQueryChange != null) {
            item(key = "v2q_text_search") {
                Box(Modifier.fillMaxWidth().padding(
                    start = V2Theme.Spacing.md,
                    end = V2Theme.Spacing.md,
                    top = 4.dp,
                )) {
                    ComponentSearchField(
                        query = query,
                        onQueryChange = onQueryChange,
                        hintRes = searchHintRes,
                    )
                }
            }
        }
        item(key = "v2q_text_toolbar") {
            Column(
                modifier = Modifier.fillMaxWidth().padding(
                    start = V2Theme.Spacing.md,
                    end = V2Theme.Spacing.md,
                    top = 4.dp,
                    bottom = 4.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TextActionRow(
                    filter = filter,
                    onFilterChange = onFilterChange,
                    allVisibleSelected = allVisibleSelected,
                    selectAllEnabled = selectAllEnabled,
                    onSelectAll = {
                        val hide = !allVisibleSelected
                        visibleEditable.forEach { candidate ->
                            if ((candidate.rule in selected) != hide) {
                                onToggle(candidate.rule, hide)
                            }
                        }
                    },
                    onResetDefault = onResetDefault?.takeIf { !busy },
                )
                AdaptiveText(
                    text = stringResource(R.string.v2q_text_count, visible.size, hiddenCount),
                    fontSize = V2Theme.Type.micro,
                    color = V2Theme.colors().textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (entries.isEmpty()) {
            item(key = "v2q_text_empty") {
                V2bEmptyState(stringResource(R.string.v2q_text_empty))
            }
        } else if (visible.isEmpty()) {
            item(key = "v2q_text_filtered_empty") {
                V2bEmptyState(stringResource(R.string.v2g_entry_filtered_empty))
            }
        }
        itemsIndexed(visible, key = { _, candidate -> candidate.rule.id }) { index, candidate ->
            val rule = candidate.rule
            val locked = rule.id in lockedKeys
            val hidden = rule in committed
            V2qTextRow(
                candidate = candidate,
                title = labelOf(candidate),
                checked = rule in selected,
                hidden = hidden,
                locked = locked,
                busy = busy,
                classExpanded = rule.id in expandedClasses.value,
                index = index,
                itemCount = visible.size,
                onMove = onMove,
                onCheckedChange = { onToggle(rule, it) },
                onToggleClass = {
                    expandedClasses.value = expandedClasses.value.toggle(rule.id)
                },
                onRename = { onRename(rule) },
                onLockToggle = onLockToggle?.let { toggle ->
                    { toggle(rule, !locked) }
                },
            )
        }
    }
}

/**
 * The whole action row: the four view filters, the two-state select-all action and the
 * optional reset-to-default chip, all in one horizontally scrolling row as designed.
 */
@Composable
private fun TextActionRow(
    filter: UiFilter,
    onFilterChange: (UiFilter) -> Unit,
    allVisibleSelected: Boolean,
    selectAllEnabled: Boolean,
    onSelectAll: () -> Unit,
    onResetDefault: (() -> Unit)?,
) {
    val colors = V2Theme.colors()
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextFilterChip(
            label = stringResource(R.string.v2_filter_all),
            selected = filter == UiFilter.ALL,
            onClick = { onFilterChange(UiFilter.ALL) },
        )
        TextFilterChip(
            label = stringResource(R.string.v2_filter_hidden),
            selected = filter == UiFilter.SHOW_SELECTED,
            onClick = { onFilterChange(UiFilter.SHOW_SELECTED) },
        )
        TextFilterChip(
            label = stringResource(R.string.v2_filter_visible),
            selected = filter == UiFilter.HIDE_SELECTED,
            onClick = { onFilterChange(UiFilter.HIDE_SELECTED) },
        )
        TextFilterChip(
            label = stringResource(R.string.filter_locked),
            selected = filter == UiFilter.LOCKED,
            onClick = { onFilterChange(UiFilter.LOCKED) },
        )
        V2Chip(
            selected = false,
            onClick = { if (selectAllEnabled) onSelectAll() },
        ) {
            AdaptiveText(
                text = stringResource(
                    if (allVisibleSelected) R.string.v2q_deselect_all else R.string.v2q_select_all
                ),
                fontSize = V2Theme.Type.micro,
                fontWeight = FontWeight.Medium,
                color = if (selectAllEnabled) colors.accent else colors.textSecondary,
                maxLines = 1,
            )
        }
        onResetDefault?.let { reset ->
            ResetDefaultAction(
                confirmRes = R.string.v2q_text_reset_confirm,
                onConfirm = reset,
            )
        }
    }
}

@Composable
private fun TextFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    V2Chip(selected = selected, onClick = onClick) {
        AdaptiveText(
            text = label,
            fontSize = V2Theme.Type.micro,
            fontWeight = if (selected) FontWeight.SemiBold else null,
            color = if (selected) V2Theme.colors().accent else V2Theme.colors().textSecondary,
            maxLines = 1,
        )
    }
}

/** One text processing entry row: drag handle, hide checkbox, labels, rename and lock. */
@Composable
private fun V2qTextRow(
    candidate: ComponentCandidate,
    title: String,
    checked: Boolean,
    hidden: Boolean,
    locked: Boolean,
    busy: Boolean,
    classExpanded: Boolean,
    index: Int,
    itemCount: Int,
    onMove: (from: Int, to: Int) -> Unit,
    onCheckedChange: (Boolean) -> Unit,
    onToggleClass: () -> Unit,
    onRename: () -> Unit,
    onLockToggle: (() -> Unit)?,
) {
    val colors = V2Theme.colors()
    val selectable = !locked && !busy
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = V2Theme.Spacing.md),
        shape = RoundedCornerShape(V2Theme.Radius.panel),
        color = colors.card,
        contentColor = colors.textPrimary,
        border = BorderStroke(1.dp, colors.border),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .heightIn(min = V2Theme.minTouchTarget)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ReorderHandle(
                index = index,
                itemCount = itemCount,
                enabled = !locked,
                onMove = onMove,
                contentDescriptionRes = R.string.v2q_text_drag_handle,
                tint = colors.textSecondary,
            )
            AdaptiveTriStateCheckbox(
                state = if (checked) ToggleableState.On else ToggleableState.Off,
                onClick = if (selectable) {
                    { onCheckedChange(!checked) }
                } else {
                    null
                },
                enabled = selectable,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    AdaptiveText(
                        text = title,
                        modifier = Modifier.weight(1f, fill = false),
                        fontSize = V2Theme.Type.body,
                        color = colors.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (hidden) {
                        V2bTag(
                            text = stringResource(R.string.v2q_text_hidden_tag),
                            warn = true,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    V2bTag(candidate.rule.kind.name)
                    V2bClassName(
                        className = candidate.rule.className,
                        expanded = classExpanded,
                        warn = false,
                        onToggle = onToggleClass,
                    )
                }
            }
            if (!hidden && !locked && !busy) {
                AdaptiveIconButton(
                    onClick = onRename,
                    modifier = Modifier.size(V2Theme.minTouchTarget),
                ) {
                    AdaptiveIcon(
                        Icons.Rounded.NoteAdd,
                        stringResource(R.string.v2q_text_rename),
                        Modifier.size(18.dp),
                        colors.textSecondary,
                    )
                }
            }
            if (onLockToggle != null) {
                TextLockButton(
                    locked = locked,
                    enabled = !busy,
                    onToggle = onLockToggle,
                )
            } else if (locked) {
                TextLockButton(locked = true, enabled = false, onToggle = null)
            }
        }
        if (classExpanded) {
            AdaptiveText(
                text = candidate.rule.className,
                modifier = Modifier.padding(start = 8.dp),
                fontSize = V2Theme.Type.micro,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    }
}

/** Per-entry lock toggle with a 44dp target; a locked entry renders the accent lock. */
@Composable
private fun TextLockButton(
    locked: Boolean,
    enabled: Boolean,
    onToggle: (() -> Unit)?,
) {
    val colors = V2Theme.colors()
    if (onToggle == null) {
        Box(
            modifier = Modifier.size(V2Theme.minTouchTarget),
            contentAlignment = Alignment.Center,
        ) {
            AdaptiveIcon(
                if (locked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                stringResource(if (locked) R.string.v2g_entry_locked else R.string.v2g_entry_unlock),
                Modifier.size(18.dp),
                if (locked) colors.accent else colors.textSecondary,
            )
        }
        return
    }
    AdaptiveIconButton(
        onClick = onToggle,
        modifier = Modifier.size(V2Theme.minTouchTarget),
        enabled = enabled,
    ) {
        AdaptiveIcon(
            if (locked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
            stringResource(if (locked) R.string.v2g_entry_unlock else R.string.v2g_entry_lock),
            Modifier.size(18.dp),
            if (locked) colors.accent else colors.textSecondary,
        )
    }
}
