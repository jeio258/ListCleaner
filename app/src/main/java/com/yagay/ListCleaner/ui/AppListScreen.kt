package com.yagay.ListCleaner.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.domain.ComponentRule
import com.yagay.ListCleaner.domain.entryGroup
import com.yagay.ListCleaner.ui.AdaptiveCircularProgressIndicator
import com.yagay.ListCleaner.ui.AdaptiveDropdownMenuItem
import com.yagay.ListCleaner.ui.AdaptiveIcon
import com.yagay.ListCleaner.ui.AdaptiveIconButton
import com.yagay.ListCleaner.ui.AdaptiveText
import com.yagay.ListCleaner.ui.AppGroup
import com.yagay.ListCleaner.ui.FlatPopupMenu

/**
 * The one filter contract of every cleanup list. The app list applies it to whole App
 * groups, the dimension lists apply it per row; the persisted default filter is the same
 * enum, so no translation layer exists between settings and the list that renders them.
 */
internal fun UiFilter.matchesAppGroup(hiddenCount: Int, locked: Boolean): Boolean = when (this) {
    UiFilter.ALL -> true
    UiFilter.HIDE_SELECTED -> hiddenCount == 0
    UiFilter.SHOW_SELECTED -> hiddenCount > 0
    UiFilter.LOCKED -> locked
}

/**
 * Root page: one card per App, the only entry point of the new navigation tree.
 *
 * [appLocked] and [appDimensionCount] are host queries. Their defaults are honest: an App counts
 * only the semantic entry groups actually present in [groups], and no App is reported as locked,
 * so no lock affordance is rendered until the host can answer.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AppListScreen(
    groups: List<AppGroup>,
    selected: Set<ComponentRule>,
    loading: Boolean,
    error: String?,
    moduleHealth: ModuleHealth,
    pendingCount: Int,
    onOpenApp: (packageName: String) -> Unit,
    onRetry: () -> Unit,
    onApplyPending: () -> Unit,
    onDiscardPending: () -> Unit,
    onOpenDrawer: () -> Unit,
    drawerContent: @Composable ColumnScope.(closeDrawer: () -> Unit) -> Unit,
    appLocked: (packageName: String) -> Boolean = { false },
    appDimensionCount: (packageName: String) -> Int = { packageName ->
        groups.firstOrNull { it.packageName == packageName }
            ?.components
            ?.map { it.rule.kind.entryGroup() }
            ?.distinct()
            ?.size ?: 0
    },
    showLockFilter: Boolean = false,
    onLockToggle: ((packageName: String, locked: Boolean) -> Unit)? = null,
    onRestoreAllHidden: ((List<ComponentRule>) -> Unit)? = null,
    gridState: LazyGridState = rememberLazyGridState(),
    tab: HomeTab = HomeTab.SHARE_MENU,
    onTabChange: (HomeTab) -> Unit = {},
) {
    val colors = V2Theme.colors()
    val context = androidx.compose.ui.platform.LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    // The default filter setting seeds this visible chip row instead of an invisible
    // candidate filter, so the active filter is always on screen and can be cleared here.
    var filter by rememberSaveable {
        mutableStateOf(UiPreferencesStore.initialFilter(context, "rules"))
    }
    var menuPackage by remember { mutableStateOf<String?>(null) }
    var refreshing by remember { mutableStateOf(false) }
    LaunchedEffect(loading) { if (!loading) refreshing = false }
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current

    val pinnedApps = UiPreferencesRuntime.current.pinnedApps
    val visible = remember(groups, selected, query, filter, showLockFilter, appLocked, pinnedApps) {
        val needle = query.trim().lowercase()
        val filtered = groups.filter { group ->
            val hiddenCount = group.components.count { it.rule in selected }
            // The locked filter only exists when the host answers lock queries.
            if (filter == UiFilter.LOCKED && !showLockFilter) return@filter false
            filter.matchesAppGroup(hiddenCount, appLocked(group.packageName)) &&
                (
                    needle.isEmpty() ||
                        group.appLabel.lowercase().contains(needle) ||
                        group.packageName.lowercase().contains(needle)
                    )
        }
        // One fixed order: pinned Apps lead in pin order, the rest sort by name A-Z.
        orderAppsByPinThenName(
            filtered,
            pinnedApps,
            packageOf = { it.packageName },
            displayNameOf = { it.appLabel },
        )
    }

    V2Scaffold(
        title = stringResource(R.string.v2q_home_tab_share),
        moduleState = moduleHealth,
        pendingCount = pendingCount,
        onOpenDrawer = onOpenDrawer,
        onApplyPending = onApplyPending,
        onDiscardPending = onDiscardPending,
        drawerContent = drawerContent,
    ) { padding ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
            val columns = if (maxWidth >= 600.dp) 2 else 1
            androidx.compose.material3.pulltorefresh.PullToRefreshBox(
                isRefreshing = refreshing,
                onRefresh = {
                    refreshing = true
                    onRetry()
                },
                modifier = Modifier.fillMaxSize(),
            ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                state = gridState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = V2Theme.Spacing.md,
                    end = V2Theme.Spacing.md,
                    top = V2Theme.Spacing.sm,
                    bottom = V2Theme.Spacing.md,
                ),
                horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(V2Theme.Spacing.sm),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    HomeTabBar(
                        selected = tab,
                        onSelect = onTabChange,
                    )
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    AppSearchField(
                        query = query,
                        onQueryChange = { query = it },
                    )
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    FilterRow(
                        filter = filter,
                        onFilterChange = {
                            filter = it
                            UiPreferencesStore.rememberFilter(context, it, "rules")
                        },
                        showLockFilter = showLockFilter,
                        visibleCount = visible.size,
                        selectedRules = selected,
                        onRestoreAllHidden = onRestoreAllHidden,
                    )
                }
                if (error != null) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        AppListError(
                            message = error,
                            onRetry = onRetry,
                            partial = groups.isNotEmpty(),
                        )
                    }
                } else if (loading && groups.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) { AppListLoading() }
                } else if (groups.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        AppListEmpty(onRetry = onRetry)
                    }
                } else if (visible.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        AppListNoMatch(
                            onClear = {
                                query = ""
                                filter = UiFilter.ALL
                            }
                        )
                    }
                }
                items(visible, key = { it.packageName }) { group ->
                    val hiddenCount = group.components.count { it.rule in selected }
                    AppCard(
                        appLabel = group.appLabel,
                        packageName = group.packageName,
                        icon = group.appIcon,
                        ruleCount = group.components.size,
                        semanticGroupCount = appDimensionCount(group.packageName),
                        hiddenCount = hiddenCount,
                        locked = appLocked(group.packageName),
                        onClick = { onOpenApp(group.packageName) },
                        onLongClick = { menuPackage = group.packageName },
                        onLockToggle = onLockToggle?.let { toggle ->
                            {
                                val next = !appLocked(group.packageName)
                                haptics.v2Toggle()
                                toggle(group.packageName, next)
                            }
                        },
                    )
                }
                if (loading && groups.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .padding(vertical = V2Theme.Spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
                        ) {
                            AdaptiveCircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            AdaptiveText(
                                text = stringResource(R.string.v2_app_list_refreshing),
                                fontSize = V2Theme.Type.micro,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            }
            }
        }
    }

    val menuGroup = menuPackage?.let { pkg -> groups.firstOrNull { it.packageName == pkg } }
    if (menuGroup != null) {
        val packageName = menuGroup.packageName
        val pinned = packageName in UiPreferencesRuntime.current.pinnedApps
        AppActionsDialog(
            appLabel = menuGroup.appLabel,
            pinned = pinned,
            onTogglePin = {
                val prefs = UiPreferencesRuntime.current
                val nextPins = if (packageName in prefs.pinnedApps) {
                    prefs.pinnedApps.filterNot { it == packageName }
                } else {
                    prefs.pinnedApps + packageName
                }
                val updated = prefs.copy(pinnedApps = nextPins)
                UiPreferencesStore.write(context, updated)
                UiPreferencesRuntime.apply(updated)
                menuPackage = null
            },
            onDismiss = { menuPackage = null },
        )
    }
}

/** Inline filter field over the App list. */
@Composable
private fun AppSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    val colors = V2Theme.colors()
    val textStyle = TextStyle(fontSize = V2Theme.Type.body, color = colors.textPrimary)
    Surface(
        modifier = Modifier.fillMaxWidth().heightIn(min = V2Theme.minTouchTarget),
        shape = RoundedCornerShape(V2Theme.Radius.control),
        color = colors.chipBackground,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = V2Theme.Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
        ) {
            AdaptiveIcon(
                Icons.Rounded.Tune,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = colors.textSecondary,
            )
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = textStyle,
                    cursorBrush = SolidColor(colors.accent),
                    decorationBox = { inner ->
                        if (query.isEmpty()) {
                            AdaptiveText(
                                text = stringResource(R.string.v2_search_placeholder),
                                fontSize = V2Theme.Type.body,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        inner()
                    },
                )
            }
            if (query.isNotEmpty()) {
                AdaptiveIconButton(onClick = { onQueryChange("") }) {
                    AdaptiveIcon(
                        Icons.Rounded.Close,
                        stringResource(R.string.clear_search),
                        Modifier.size(18.dp),
                        colors.textSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterRow(
    filter: UiFilter,
    onFilterChange: (UiFilter) -> Unit,
    showLockFilter: Boolean,
    visibleCount: Int,
    selectedRules: Set<ComponentRule>,
    onRestoreAllHidden: ((List<ComponentRule>) -> Unit)?,
) {
    val colors = V2Theme.colors()
    var optionsExpanded by remember { mutableStateOf(false) }
    var confirmingRestore by rememberSaveable { mutableStateOf(false) }
    val options = buildList {
        add(UiFilter.ALL to R.string.v2_filter_all)
        add(UiFilter.SHOW_SELECTED to R.string.v2_filter_hidden)
        add(UiFilter.HIDE_SELECTED to R.string.v2_filter_visible)
        if (showLockFilter) add(UiFilter.LOCKED to R.string.filter_locked)
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xxs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
        ) {
            Row(
                modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
            ) {
                options.forEach { (value, labelRes) ->
                    V2Chip(
                        selected = filter == value,
                        onClick = { onFilterChange(value) },
                    ) {
                        AdaptiveText(
                            text = stringResource(labelRes),
                            fontSize = V2Theme.Type.caption,
                            color = if (filter == value) colors.accent else colors.textSecondary,
                            maxLines = 1,
                        )
                    }
                }
            }
            if (onRestoreAllHidden != null) {
                val canRestore = selectedRules.isNotEmpty()
                Box {
                    AdaptiveIconButton(onClick = { optionsExpanded = true }) {
                        AdaptiveIcon(
                            Icons.Rounded.Tune,
                            contentDescription = stringResource(R.string.v2q_list_options),
                            modifier = Modifier.size(18.dp),
                            tint = colors.textSecondary,
                        )
                    }
                    FlatPopupMenu(
                        expanded = optionsExpanded,
                        onDismissRequest = { optionsExpanded = false },
                    ) {
                        AdaptiveDropdownMenuItem(
                            text = {
                                AdaptiveText(
                                    text = stringResource(R.string.v2k_danger_restore_title),
                                    fontSize = V2Theme.Type.caption,
                                    color = if (canRestore) colors.down else colors.textSecondary,
                                    maxLines = 1,
                                )
                            },
                            enabled = canRestore,
                            onClick = {
                                optionsExpanded = false
                                confirmingRestore = true
                            },
                        )
                    }
                }
            }
        }
        AdaptiveText(
            text = stringResource(R.string.v2_app_list_count, visibleCount),
            fontSize = V2Theme.Type.micro,
            color = colors.textSecondary,
            maxLines = 1,
        )
    }

    if (onRestoreAllHidden != null && confirmingRestore) {
        val restoreAll = onRestoreAllHidden
        AdaptiveAlertDialog(
            onDismissRequest = { confirmingRestore = false },
            title = {
                V2DialogHeader(
                    icon = Icons.Rounded.WarningAmber,
                    tone = V2DialogTone.WARN,
                    title = stringResource(R.string.v2k_danger_confirm_title),
                    subtitle = stringResource(R.string.v2k_danger_confirm_body, selectedRules.size),
                )
            },
            text = {
                V2DialogStatRow(
                    stats = listOf(
                        selectedRules.size.toString() to stringResource(R.string.v2c_impact_stat_rules_label),
                        selectedRules.map { it.packageName }.distinct().size.toString() to
                            stringResource(R.string.v2c_impact_stat_apps_label),
                    ),
                )
            },
            confirmButton = {
                V2DialogFooter(
                    dismissLabel = stringResource(R.string.common_cancel),
                    onDismiss = { confirmingRestore = false },
                    confirmLabel = stringResource(
                        R.string.v2k_danger_confirm_action,
                        selectedRules.size,
                    ),
                    onConfirm = {
                        confirmingRestore = false
                        restoreAll(selectedRules.toList())
                    },
                    confirmEnabled = selectedRules.isNotEmpty(),
                    danger = true,
                )
            },
        )
    }
}

@Composable
private fun AppActionsDialog(
    appLabel: String,
    pinned: Boolean,
    onTogglePin: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = V2Theme.colors()
    AdaptiveAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            V2DialogHeader(
                icon = Icons.Rounded.Apps,
                tone = V2DialogTone.INFO,
                title = appLabel,
            )
        },
        text = {
            V2DialogList {
                AppActionRow(
                    label = stringResource(
                        if (pinned) R.string.v2q_list_unpin else R.string.v2q_list_pin
                    ),
                    onClick = onTogglePin,
                )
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

@Composable
private fun AppActionRow(
    label: String,
    onClick: () -> Unit,
) {
    val colors = V2Theme.colors()
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(V2Theme.Radius.small),
        color = colors.chipBackground,
        contentColor = colors.textPrimary,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = V2Theme.minTouchTarget)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AdaptiveIcon(
                Icons.Rounded.Apps,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = colors.textSecondary,
            )
            AdaptiveText(
                text = label,
                fontSize = V2Theme.Type.caption,
                fontWeight = V2Theme.Type.emphasisWeight,
                color = colors.textPrimary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun AppListError(
    message: String,
    onRetry: () -> Unit,
    partial: Boolean,
) {
    val colors = V2Theme.colors()
    V2StateCard {
        AdaptiveText(
            // A partial scan still lists every App it could resolve, so telling the user the
            // Apps "could not be listed" contradicts the cards rendered right below.
            text = stringResource(
                if (partial) R.string.v2_error_title_partial else R.string.v2_error_title
            ),
            fontSize = V2Theme.Type.body,
            fontWeight = V2Theme.Type.emphasisWeight,
            color = colors.down,
        )
        AdaptiveText(
            text = message,
            fontSize = V2Theme.Type.caption,
            color = colors.textSecondary,
        )
        V2GhostButton(onClick = onRetry) {
            AdaptiveText(
                text = stringResource(R.string.v2_retry),
                fontSize = V2Theme.Type.caption,
                color = colors.textPrimary,
            )
        }
    }
}

@Composable
private fun AppListLoading() {
    val colors = V2Theme.colors()
    V2StateCard {
        AdaptiveCircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
        AdaptiveText(
            text = stringResource(R.string.v2_loading_title),
            fontSize = V2Theme.Type.body,
            fontWeight = V2Theme.Type.emphasisWeight,
            color = colors.textPrimary,
        )
        AdaptiveText(
            text = stringResource(R.string.v2_loading_body),
            fontSize = V2Theme.Type.caption,
            color = colors.textSecondary,
        )
    }
}

@Composable
private fun AppListEmpty(onRetry: () -> Unit) {
    val colors = V2Theme.colors()
    V2StateCard {
        AdaptiveText(
            text = stringResource(R.string.v2_empty_title),
            fontSize = V2Theme.Type.body,
            fontWeight = V2Theme.Type.emphasisWeight,
            color = colors.textPrimary,
        )
        AdaptiveText(
            text = stringResource(R.string.v2_empty_body),
            fontSize = V2Theme.Type.caption,
            color = colors.textSecondary,
        )
        V2PrimaryButton(onClick = onRetry) {
            AdaptiveText(
                text = stringResource(R.string.v2_empty_action),
                fontSize = V2Theme.Type.caption,
                fontWeight = V2Theme.Type.emphasisWeight,
                color = colors.onAccent,
            )
        }
    }
}

@Composable
private fun AppListNoMatch(onClear: () -> Unit) {
    val colors = V2Theme.colors()
    V2StateCard {
        AdaptiveText(
            text = stringResource(R.string.v2_no_match_title),
            fontSize = V2Theme.Type.body,
            fontWeight = V2Theme.Type.emphasisWeight,
            color = colors.textPrimary,
        )
        AdaptiveText(
            text = stringResource(R.string.v2_no_match_body),
            fontSize = V2Theme.Type.caption,
            color = colors.textSecondary,
        )
        V2GhostButton(onClick = onClear) {
            AdaptiveText(
                text = stringResource(R.string.v2_no_match_clear),
                fontSize = V2Theme.Type.caption,
                color = colors.textPrimary,
            )
        }
    }
}

/** One frame for empty, loading, error and no-match: same card, same exit path. */
@Composable
private fun V2StateCard(content: @Composable ColumnScope.() -> Unit) {
    val colors = V2Theme.colors()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(V2Theme.Radius.card),
        color = colors.card,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Column(
            modifier = Modifier.padding(V2Theme.Spacing.md),
            verticalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
            horizontalAlignment = Alignment.Start,
            content = content,
        )
    }
}
