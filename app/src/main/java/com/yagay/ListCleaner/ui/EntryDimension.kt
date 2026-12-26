package com.yagay.ListCleaner.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.domain.ComponentCandidate
import com.yagay.ListCleaner.domain.ComponentRule
import com.yagay.ListCleaner.domain.DisplayMode
import com.yagay.ListCleaner.domain.EntryGroup
import com.yagay.ListCleaner.domain.IntentKind
import com.yagay.ListCleaner.domain.entryGroup
import com.yagay.ListCleaner.domain.isSelectableEntryKind
import com.yagay.ListCleaner.domain.supportsPriorityEditing
import com.yagay.ListCleaner.ui.AdaptiveAlertDialog
import com.yagay.ListCleaner.ui.AdaptiveIcon
import com.yagay.ListCleaner.ui.AdaptiveIconButton
import com.yagay.ListCleaner.ui.AdaptiveText
import com.yagay.ListCleaner.ui.AdaptiveTextButton
import com.yagay.ListCleaner.ui.AdaptiveTriStateCheckbox
import com.yagay.ListCleaner.ui.LockOpen

/**
 * Entry dimension of one app: the 33 intent kinds folded into 7 semantic groups.
 *
 * Every row leads with a readable label; the raw class name is a folded detail the
 * user can reveal. A class name that is not human-readable at all is presented as an
 * unidentified entry with a rename action instead of showing obfuscated text as a title.
 *
 * [selected] is the effective selection: it includes rules staged but not yet applied, so
 * checkboxes immediately read back what the user just ticked. [committed] is the applied
 * rule set and the only source of the display-mode filter: ticking a row stages a change
 * without moving the row or switching the view, and the row only enters or leaves the view
 * after the batch is confirmed and written.
 *
 * [disabledGroups] marks a whole category as ignored by the hook, so its rows cannot be
 * selected or locked. [lockedKeys] holds [ComponentRule.id] keys whose controls are disabled,
 * and [onLockToggle] writes the next locked state. Both callback parameters are optional:
 * omitting them never leaves a dead control behind.
 *
 * Rows are listed flat: the semantic group only drives the display-mode summary above the
 * list, and groups in [disabledGroups] render their rows disabled.
 *
 * [priorityApps], [appLabelOf] and [onSetPriority] enable the long-press rank picker on
 * rows whose kind supports priority editing: [priorityApps] returns the current ordered
 * package list for a kind, [appLabelOf] resolves a package to its display label, and
 * [onSetPriority] receives (kind, packageName, rankIndexOrNullForRemove).
 */
@Composable
fun EntryDimension(
    components: List<ComponentCandidate>,
    selected: Set<ComponentRule>,
    onToggle: (ComponentRule, Boolean) -> Unit,
    onRename: (ComponentRule) -> Unit,
    modifier: Modifier = Modifier,
    displayMode: DisplayMode = DisplayMode.HIDE_SELECTED,
    onDisplayModeChange: ((DisplayMode) -> Unit)? = null,
    disabledGroups: Set<EntryGroup> = emptySet(),
    lockedKeys: Set<String> = emptySet(),
    onLockToggle: ((ComponentRule, Boolean) -> Unit)? = null,
    committed: Set<ComponentRule> = selected,
    titles: Map<String, String> = emptyMap(),
    priorityApps: (IntentKind) -> List<String> = { emptyList() },
    appLabelOf: (String) -> String = { it },
    onSetPriority: ((IntentKind, String, Int?) -> Unit)? = null,
    onResetDefault: (() -> Unit)? = null,
) {
    val grouped = components
        .filter { it.rule.kind.isSelectableEntryKind() && it.rule.kind != IntentKind.PROCESS_TEXT }
        .groupBy { it.rule.kind.entryGroup() }
    // Two entries of one app often share a title (both resolve to the app label). Without a
    // qualifier the list shows several identical rows and the only difference is a truncated
    // class name, so a duplicate title is widened with the action it handles.
    val labelOf: (ComponentCandidate) -> String = { candidate ->
        titles[candidate.rule.id]?.takeIf { it.isNotBlank() } ?: candidate.readableLabel()
    }
    val duplicateTitles = components
        .filter { it.rule.kind.isSelectableEntryKind() && it.rule.kind != IntentKind.PROCESS_TEXT }
        .groupBy(labelOf)
        .filterValues { it.size > 1 }
        .keys
    val expandedClasses = rememberV2bExpandedKeys()
    val listState = rememberLazyListState()
    var priorityTarget by remember { mutableStateOf<PriorityRankTarget?>(null) }
    // The list view filter is independent from the space-wide cleanup mode: the default
    // lists every entry so any row can be ticked, while the cleanup mode only decides how
    // the ticked set is applied to system menus.
    var viewFilter by rememberSaveable { mutableStateOf(UiFilter.ALL) }
    var pendingMode by remember { mutableStateOf<DisplayMode?>(null) }
    if (grouped.isEmpty()) {
        V2bEmptyState(stringResource(R.string.v2b_entry_empty), modifier)
        return
    }

    val visibleGroups = EntryGroup.entries.mapNotNull { group ->
        val groupItems = grouped[group].orEmpty()
        val items = groupItems.filter { candidate ->
            val rule = candidate.rule
            // The view follows applied rules only: a staged tick stays in place until the
            // batch is confirmed, so the secondary confirmation is never bypassed.
            when (viewFilter) {
                UiFilter.ALL -> true
                UiFilter.SHOW_SELECTED -> rule in committed
                UiFilter.HIDE_SELECTED -> rule !in committed
                UiFilter.LOCKED -> rule.id in lockedKeys
            }
        }
        if (items.isEmpty()) null else group to items
    }
    val visibleEntries = visibleGroups.flatMap { it.second }
    val selectableTotal = grouped.values.sumOf { it.size }
    // View counts describe what the current view actually lists: applied hidden entries.
    val selectedTotal = grouped.values.sumOf { list -> list.count { it.rule in committed } }
    // Bulk selection only covers rows the user can actually toggle in the current view:
    // disabled groups and locked rows stay untouched and never count toward "all selected".
    val selectableVisibleEntries = visibleEntries.filter { candidate ->
        candidate.rule.kind.entryGroup() !in disabledGroups &&
            candidate.rule.id !in lockedKeys
    }
    val allVisibleSelected = selectableVisibleEntries.isNotEmpty() &&
        selectableVisibleEntries.all { it.rule in selected }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = V2Theme.Spacing.md,
            end = V2Theme.Spacing.md,
            top = 4.dp,
            bottom = 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        item(key = "v2g_entry_actions") {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                V2gEntryActionBar(
                    viewFilter = viewFilter,
                    onViewFilterChange = { viewFilter = it },
                    allVisibleSelected = allVisibleSelected,
                    selectAllEnabled = selectableVisibleEntries.isNotEmpty(),
                    onSelectAll = {
                        val hide = !allVisibleSelected
                        selectableVisibleEntries.forEach { candidate ->
                            if ((candidate.rule in selected) != hide) {
                                onToggle(candidate.rule, hide)
                            }
                        }
                    },
                    onResetDefault = onResetDefault,
                )
                if (onDisplayModeChange != null) {
                    V2gCleanupModeBar(
                        displayMode = displayMode,
                        onRequestModeChange = { pendingMode = it },
                        selectedCount = selectedTotal,
                        totalCount = selectableTotal,
                    )
                }
            }
        }
        if (visibleGroups.isEmpty()) {
            item(key = "v2g_filtered_empty") {
                V2bEmptyState(stringResource(R.string.v2g_entry_filtered_empty))
            }
        }
        // Entries are listed flat: a per-group card added a second layer for every action the
        // app registers, and the rows inside it are not interchangeable (share vs multi-share
        // vs open all reach the same component through different intents). The semantic group
        // is still reachable from the bulk bar above, which selects a whole group at once.
        items(visibleEntries, key = { it.rule.id }) { candidate ->
            val groupDisabled = candidate.rule.kind.entryGroup() in disabledGroups
            val locked = candidate.rule.id in lockedKeys
            val onLongClick: (() -> Unit)? = if (
                onSetPriority != null &&
                !groupDisabled &&
                !locked &&
                candidate.rule.kind.supportsPriorityEditing()
            ) {
                {
                    priorityTarget = PriorityRankTarget(
                        kind = candidate.rule.kind,
                        packageName = candidate.rule.packageName,
                    )
                }
            } else {
                null
            }
            V2bEntryRow(
                candidate = candidate,
                displayLabel = labelOf(candidate),
                disambiguate = labelOf(candidate) in duplicateTitles,
                checked = candidate.rule in selected,
                enabled = !groupDisabled,
                locked = locked,
                classExpanded = candidate.rule.id in expandedClasses.value,
                onCheckedChange = { onToggle(candidate.rule, it) },
                onToggleClass = {
                    expandedClasses.value =
                        expandedClasses.value.toggle(candidate.rule.id)
                },
                onRename = { onRename(candidate.rule) },
                onLockToggle = onLockToggle?.let { toggle ->
                    { toggle(candidate.rule, !locked) }
                },
                onLongClick = onLongClick,
            )
        }
    }

    val rankTarget = priorityTarget
    val setPriority = onSetPriority
    if (rankTarget != null && setPriority != null) {
        V2qPriorityRankDialog(
            kind = rankTarget.kind,
            packageName = rankTarget.packageName,
            current = priorityApps(rankTarget.kind),
            appLabelOf = appLabelOf,
            onDismiss = { priorityTarget = null },
            onPick = { rank ->
                priorityTarget = null
                setPriority(rankTarget.kind, rankTarget.packageName, rank)
            },
        )
    }

    pendingMode?.let { target ->
        AdaptiveAlertDialog(
            onDismissRequest = { pendingMode = null },
            title = {
                V2DialogHeader(
                    icon = Icons.Rounded.Tune,
                    tone = V2DialogTone.ACCENT,
                    title = stringResource(R.string.v2g_display_mode_confirm_title),
                    subtitle = stringResource(R.string.v2g_display_mode_confirm_message),
                )
            },
            confirmButton = {
                V2DialogFooter(
                    dismissLabel = stringResource(R.string.common_cancel),
                    onDismiss = { pendingMode = null },
                    confirmLabel = stringResource(R.string.common_ok),
                    onConfirm = {
                        pendingMode = null
                        onDisplayModeChange?.invoke(target)
                    },
                )
            },
        )
    }
}

/** Identifies the row whose long-press opened the priority rank picker. */
private data class PriorityRankTarget(val kind: IntentKind, val packageName: String)

/** View filter wording of the entry list: hidden entries are the applied selected rules. */
@Composable
private fun entryFilterLabel(filter: UiFilter): String = stringResource(
    when (filter) {
        UiFilter.ALL -> R.string.v2_filter_all
        UiFilter.SHOW_SELECTED -> R.string.v2_filter_hidden
        UiFilter.HIDE_SELECTED -> R.string.v2_filter_visible
        UiFilter.LOCKED -> R.string.filter_locked
    }
)

/**
 * Per-app entry actions: the view filter chips, the two-state select-all action and the
 * reset chip share one horizontal row. The view filter only changes which rows are listed;
 * it never changes the space-wide cleanup mode.
 */
@Composable
private fun V2gEntryActionBar(
    viewFilter: UiFilter,
    onViewFilterChange: (UiFilter) -> Unit,
    allVisibleSelected: Boolean,
    selectAllEnabled: Boolean,
    onSelectAll: () -> Unit,
    onResetDefault: (() -> Unit)?,
) {
    val colors = V2Theme.colors()
    val trailing: @Composable () -> Unit = {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AdaptiveTextButton(
                onClick = onSelectAll,
                modifier = Modifier.heightIn(min = V2Theme.minTouchTarget),
                enabled = selectAllEnabled,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
            ) {
                AdaptiveText(
                    text = stringResource(
                        if (allVisibleSelected) R.string.v2q_deselect_all
                        else R.string.v2q_select_all
                    ),
                    fontSize = V2Theme.Type.micro,
                    fontWeight = FontWeight.Medium,
                    color = if (selectAllEnabled) colors.accent else colors.textSecondary,
                    maxLines = 1,
                )
            }
            onResetDefault?.let { reset ->
                ResetDefaultAction(
                    confirmRes = R.string.v2q_entry_reset_confirm,
                    onConfirm = reset,
                )
            }
        }
    }
    ComponentFilterRow(
        filter = viewFilter,
        onFilterChange = onViewFilterChange,
        trailing = trailing,
        labelOf = { entryFilterLabel(it) },
    )
}

/**
 * Space-wide cleanup mode. The three modes are named by their effect on system menus:
 * Hide selected hides the ticked entries, Show selected only shows just the ticked entries
 * and Show all hides nothing. Changing it is confirmed because it applies to every app of
 * the current Android user space.
 */
@Composable
private fun V2gCleanupModeBar(
    displayMode: DisplayMode,
    onRequestModeChange: (DisplayMode) -> Unit,
    selectedCount: Int,
    totalCount: Int,
) {
    val colors = V2Theme.colors()
    val affectedCount = when (displayMode) {
        DisplayMode.HIDE_SELECTED, DisplayMode.SHOW_SELECTED -> selectedCount
        DisplayMode.SHOW_ALL -> totalCount
    }
    val hintRes = when (displayMode) {
        DisplayMode.HIDE_SELECTED -> R.string.v2g_display_hide_hint
        DisplayMode.SHOW_SELECTED -> R.string.v2g_display_show_hint
        DisplayMode.SHOW_ALL -> R.string.v2g_display_all_hint
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        AdaptiveText(
            text = stringResource(R.string.v2g_display_mode_label),
            fontSize = V2Theme.Type.micro,
            color = colors.textSecondary,
            maxLines = 1,
        )
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DisplayMode.entries.forEach { candidate ->
                V2Chip(
                    selected = candidate == displayMode,
                    onClick = { if (candidate != displayMode) onRequestModeChange(candidate) },
                ) {
                    AdaptiveText(
                        text = stringResource(candidate.displayModeLabelRes()),
                        fontSize = V2Theme.Type.micro,
                        color = if (candidate == displayMode) colors.accent else colors.textSecondary,
                        maxLines = 1,
                    )
                }
            }
        }
        AdaptiveText(
            text = stringResource(hintRes, affectedCount),
            fontSize = V2Theme.Type.micro,
            color = colors.textSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Rank picker opened by long-pressing an entry row whose kind supports priority editing. */
@Composable
private fun V2qPriorityRankDialog(
    kind: IntentKind,
    packageName: String,
    current: List<String>,
    appLabelOf: (String) -> String,
    onDismiss: () -> Unit,
    onPick: (Int?) -> Unit,
) {
    val colors = V2Theme.colors()
    AdaptiveAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            V2DialogHeader(
                icon = Icons.Rounded.Sort,
                tone = V2DialogTone.ACCENT,
                title = stringResource(kind.titleRes()),
                subtitle = appLabelOf(packageName),
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                V2DialogList {
                    for (index in 0..current.size) {
                        val label = if (index < current.size) {
                            stringResource(
                                R.string.v2q_priority_rank_taken,
                                index + 1,
                                appLabelOf(current[index]),
                            )
                        } else {
                            stringResource(R.string.v2q_priority_rank_free, index + 1)
                        }
                        Surface(
                            onClick = { onPick(index) },
                            color = androidx.compose.ui.graphics.Color.Transparent,
                            shape = RoundedCornerShape(V2Theme.Radius.small),
                        ) {
                            V2DialogListRow {
                                V2DialogIndexBadge((index + 1).toString().padStart(2, '0'))
                                AdaptiveText(
                                    text = label,
                                    modifier = Modifier.weight(1f),
                                    fontSize = V2Theme.Type.caption,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (index < current.size || packageName in current) {
                            AdaptiveHorizontalDivider(thickness = 0.5.dp, color = colors.border)
                        }
                    }
                    if (packageName in current) {
                        Surface(
                            onClick = { onPick(null) },
                            color = colors.down.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(V2Theme.Radius.small),
                        ) {
                            V2DialogListRow {
                                V2DialogIndexBadge("×", modifier = Modifier.size(24.dp))
                                AdaptiveText(
                                    text = stringResource(R.string.v2q_priority_remove),
                                    modifier = Modifier.weight(1f),
                                    fontSize = V2Theme.Type.caption,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.down,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            V2GhostButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                AdaptiveText(
                    text = stringResource(R.string.common_cancel),
                    fontSize = V2Theme.Type.caption,
                    color = colors.textSecondary,
                )
            }
        },
    )
}

@StringRes
private fun DisplayMode.displayModeLabelRes(): Int = when (this) {
    DisplayMode.HIDE_SELECTED -> R.string.v2g_display_hide_selected
    DisplayMode.SHOW_SELECTED -> R.string.v2g_display_show_selected
    DisplayMode.SHOW_ALL -> R.string.v2g_display_show_all
}

internal fun Set<String>.toggle(key: String): Set<String> =
    if (key in this) this - key else this + key

/**
 * A class name is only reported as unidentified when it carries non-ASCII characters:
 * a plain `ShareActivity` without a label is still readable enough to use as a title.
 */
internal fun ComponentCandidate.isUnidentifiedEntry(): Boolean {
    val className = rule.className
    if (className.none { it.code > 0x7F }) return false
    val label = activityLabel.trim()
    val simpleName = className.substringAfterLast('.')
    return label.isEmpty() || label == className || label == simpleName
}

/** Readable label first, class name last: the obfuscated form never becomes the title. */
internal fun ComponentCandidate.readableLabel(): String {
    val label = activityLabel.trim()
    if (label.isNotEmpty() && !isUnidentifiedEntry()) return label
    return rule.className.substringAfterLast('.').ifBlank { rule.className }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun V2bEntryRow(
    candidate: ComponentCandidate,
    displayLabel: String,
    disambiguate: Boolean,
    checked: Boolean,
    enabled: Boolean,
    locked: Boolean,
    classExpanded: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onToggleClass: () -> Unit,
    onRename: () -> Unit,
    onLockToggle: (() -> Unit)?,
    onLongClick: (() -> Unit)? = null,
) {
    val unidentified = candidate.isUnidentifiedEntry()
    val selectable = enabled && !locked
    val colors = V2Theme.colors()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(V2Theme.Radius.panel),
        color = if (unidentified) colors.accent.copy(alpha = 0.06f) else colors.card,
        contentColor = colors.textPrimary,
        border = BorderStroke(1.dp, colors.border),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .heightIn(min = V2Theme.minTouchTarget)
            .then(
                if (onLongClick != null) {
                    Modifier.combinedClickable(onClick = {}, onLongClick = onLongClick)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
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
                AdaptiveText(
                    if (unidentified) stringResource(R.string.v2b_entry_unidentified)
                    else if (disambiguate) {
                        // The app label alone repeats across rows. The only field that differs
                        // between them is the action kind, so name that in the title instead of
                        // printing the same label several times.
                        stringResource(
                            R.string.v2b_entry_title_qualified,
                            displayLabel,
                            stringResource(candidate.rule.kind.titleRes()),
                        )
                    } else displayLabel,
                    fontSize = V2Theme.Type.body,
                    fontWeight = if (unidentified) FontWeight.Medium else null,
                    color = if (unidentified) V2Theme.colors().accent
                    else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    V2bTag(candidate.rule.kind.name, warn = unidentified)
                    V2bClassName(
                        className = candidate.rule.className,
                        expanded = classExpanded,
                        warn = unidentified,
                        onToggle = onToggleClass,
                    )
                }
            }
            if (unidentified) V2bRenameAction(onRename)
            if (onLockToggle != null) {
                V2gEntryLockButton(
                    locked = locked,
                    enabled = enabled,
                    onToggle = onLockToggle,
                )
            } else if (locked) {
                V2gEntryLockButton(locked = true, enabled = false, onToggle = null)
            }
        }
        if (classExpanded) {
            AdaptiveText(
                candidate.rule.className,
                modifier = Modifier.padding(start = 48.dp),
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
private fun V2gEntryLockButton(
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

/** Folded class name: a truncated monospace tag that reveals the full name when tapped. */
@Composable
internal fun V2bClassName(
    className: String,
    expanded: Boolean,
    warn: Boolean,
    onToggle: () -> Unit,
) {
    Surface(
        onClick = onToggle,
        modifier = Modifier.widthIn(max = 132.dp).heightIn(min = 24.dp),
        shape = RoundedCornerShape(4.dp),
        color = if (warn) V2Theme.colors().accent.copy(alpha = 0.10f)
        else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (warn) V2Theme.colors().accent
        else MaterialTheme.colorScheme.onSurfaceVariant,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        AdaptiveText(
            className,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            fontSize = V2Theme.Type.micro,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            overflow = if (expanded) TextOverflow.Clip else TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun V2bRenameAction(onRename: () -> Unit) {
    Surface(
        onClick = onRename,
        modifier = Modifier.heightIn(min = V2Theme.minTouchTarget),
        shape = RoundedCornerShape(V2Theme.Radius.tag),
        color = V2Theme.colors().accent.copy(alpha = 0.12f),
        contentColor = V2Theme.colors().accent,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        AdaptiveText(
            stringResource(R.string.v2b_action_rename),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            fontSize = V2Theme.Type.micro,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}
