package com.yagay.ListCleaner.ui

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.ui.AdaptiveCircularProgressIndicator
import com.yagay.ListCleaner.ui.AdaptiveIcon
import com.yagay.ListCleaner.ui.AdaptiveIconButton
import com.yagay.ListCleaner.ui.AdaptiveText
import com.yagay.ListCleaner.ui.ChevronRight
import com.yagay.ListCleaner.ui.LockOpen

/**
 * One App card of the home component tab: only Apps that declare at least one non-tile
 * component reach this list, so every count on the card is about components, never about
 * share-menu rules.
 */
data class ComponentAppCardUi(
    val packageName: String,
    val appLabel: String,
    val appIcon: Bitmap?,
    val componentCount: Int,
    val kindCount: Int,
    val disabledCount: Int,
    val locked: Boolean,
)

/**
 * Home component tab: the App cards whose Apps declare components, with the component kind
 * filter and the component status filter above them.
 *
 * [kindFilter] is host-level: the host decides which Apps still declare a component of the
 * selected kind and passes the resulting cards in. This screen filters the cards it gets by
 * the status filter and by [query] only, so a kind with no App never needs a local scan.
 *
 * The options menu carries the single global action of this tab: restoring every component
 * of every App to the system default, confirmed in a dialog because it needs Root.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ComponentAppListScreen(
    cards: List<ComponentAppCardUi>,
    kindFilter: ComponentKindFilter,
    onKindFilterChange: (ComponentKindFilter) -> Unit,
    filter: UiFilter,
    onFilterChange: (UiFilter) -> Unit,
    query: String,
    onQueryChange: (String) -> Unit,
    onOpenApp: (packageName: String) -> Unit,
    onLockToggle: ((packageName: String, locked: Boolean) -> Unit)? = null,
    onResetDefault: (() -> Unit)? = null,
    onRefresh: (() -> Unit)? = null,
    loading: Boolean = false,
    error: String? = null,
    moduleHealth: ModuleHealth,
    pendingCount: Int,
    onApplyPending: () -> Unit,
    onDiscardPending: () -> Unit,
    onOpenDrawer: () -> Unit,
    drawerContent: @Composable ColumnScope.(closeDrawer: () -> Unit) -> Unit,
    tab: HomeTab,
    onTabChange: (HomeTab) -> Unit,
    gridState: LazyGridState = rememberLazyGridState(),
) {
    val colors = V2Theme.colors()
    val haptics = LocalHapticFeedback.current
    var refreshing by remember { mutableStateOf(false) }
    LaunchedEffect(loading) { if (!loading) refreshing = false }

    val visible = remember(cards, query, filter) {
        val needle = query.trim().lowercase()
        cards.filter { card ->
            filter.matchesAppGroup(card.disabledCount, card.locked) &&
                (
                    needle.isEmpty() ||
                        card.appLabel.lowercase().contains(needle) ||
                        card.packageName.lowercase().contains(needle)
                    )
        }
    }

    V2Scaffold(
        title = stringResource(R.string.v2q_home_tab_component),
        moduleState = moduleHealth,
        pendingCount = pendingCount,
        onOpenDrawer = onOpenDrawer,
        onApplyPending = onApplyPending,
        onDiscardPending = onDiscardPending,
        drawerContent = drawerContent,
    ) { padding ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
            val columns = if (maxWidth >= 600.dp) 2 else 1
            val grid: @Composable () -> Unit = {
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
                        ComponentAppSearchField(
                            query = query,
                            onQueryChange = onQueryChange,
                        )
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        ComponentChipRow {
                            ComponentKindFilter.entries.forEach { candidate ->
                                V2Chip(
                                    selected = candidate == kindFilter,
                                    onClick = { onKindFilterChange(candidate) },
                                ) {
                                    AdaptiveText(
                                        componentKindFilterLabel(candidate),
                                        fontSize = V2Theme.Type.caption,
                                        color = if (candidate == kindFilter) colors.accent
                                        else colors.textSecondary,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        ComponentStatusFilterRow(
                            filter = filter,
                            onFilterChange = onFilterChange,
                            visibleCount = visible.size,
                            onResetDefault = onResetDefault,
                        )
                    }
                    if (error != null) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            ComponentListError(
                                message = error,
                                onRetry = onRefresh,
                                partial = cards.isNotEmpty(),
                            )
                        }
                    } else if (loading && cards.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) { ComponentListLoading() }
                    } else if (cards.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            ComponentListEmpty(onRetry = onRefresh)
                        }
                    } else if (visible.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            ComponentListNoMatch(
                                onClear = {
                                    onQueryChange("")
                                    onFilterChange(UiFilter.ALL)
                                }
                            )
                        }
                    }
                    items(visible, key = { it.packageName }) { card ->
                        ComponentAppCard(
                            card = card,
                            onClick = { onOpenApp(card.packageName) },
                            onLockToggle = onLockToggle?.let { toggle ->
                                {
                                    haptics.v2Toggle()
                                    toggle(card.packageName, !card.locked)
                                }
                            },
                        )
                    }
                    if (loading && cards.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .padding(vertical = V2Theme.Spacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
                            ) {
                                AdaptiveCircularProgressIndicator(
                                    Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                )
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
            val refresh = onRefresh
            if (refresh != null) {
                PullToRefreshBox(
                    isRefreshing = refreshing,
                    onRefresh = {
                        refreshing = true
                        refresh()
                    },
                    modifier = Modifier.fillMaxSize(),
                ) { grid() }
            } else {
                grid()
            }
        }
    }
}

/** Inline filter field over the component App list. */
@Composable
private fun ComponentAppSearchField(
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
                                text = stringResource(R.string.v2q_list_filter_components),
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

/**
 * Component status chips with the options menu pinned at the right edge and the visible
 * card count under the row. The options menu holds the single global reset action.
 */
@Composable
private fun ComponentStatusFilterRow(
    filter: UiFilter,
    onFilterChange: (UiFilter) -> Unit,
    visibleCount: Int,
    onResetDefault: (() -> Unit)?,
) {
    val colors = V2Theme.colors()
    var optionsExpanded by remember { mutableStateOf(false) }
    val reset = onResetDefault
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
                listOf(
                    UiFilter.ALL,
                    UiFilter.SHOW_SELECTED,
                    UiFilter.HIDE_SELECTED,
                    UiFilter.LOCKED,
                ).forEach { candidate ->
                    V2Chip(
                        selected = filter == candidate,
                        onClick = { onFilterChange(candidate) },
                    ) {
                        AdaptiveText(
                            text = componentFilterLabel(candidate),
                            fontSize = V2Theme.Type.caption,
                            color = if (filter == candidate) colors.accent
                            else colors.textSecondary,
                            maxLines = 1,
                        )
                    }
                }
            }
            if (reset != null) {
                ResetDefaultAction(
                    confirmRes = R.string.v2q_comp_reset_confirm,
                    onConfirm = reset,
                    inOptionsMenu = true,
                )
            }
        }
        AdaptiveText(
            text = stringResource(R.string.v2_app_list_count, visibleCount),
            fontSize = V2Theme.Type.micro,
            color = colors.textSecondary,
            maxLines = 1,
        )
    }
}

/**
 * One App card of the component tab. The layout mirrors [AppCard]; only the wording is
 * component-specific, because a component is not a rule and a kind is not a semantic group.
 * Long-press does nothing here: there is no pin menu on this tab.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ComponentAppCard(
    card: ComponentAppCardUi,
    onClick: () -> Unit,
    onLockToggle: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = V2Theme.colors()
    Surface(
        modifier = modifier.fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = {}),
        shape = RoundedCornerShape(V2Theme.Radius.card),
        color = colors.card,
        contentColor = colors.textPrimary,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Column(
            modifier = Modifier.padding(V2Theme.Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (UiPreferencesRuntime.current.showAppIcons) {
                    ComponentAppIcon(icon = card.appIcon, appLabel = card.appLabel)
                }
                Box(Modifier.weight(1f))
                if (onLockToggle != null) {
                    ComponentAppLockToggle(locked = card.locked, onToggle = onLockToggle)
                } else if (card.locked) {
                    AdaptiveIcon(
                        Icons.Rounded.Lock,
                        stringResource(R.string.v2_app_card_locked),
                        Modifier.size(16.dp),
                        colors.accent,
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                AdaptiveText(
                    text = card.appLabel,
                    fontSize = V2Theme.Type.body,
                    fontWeight = V2Theme.Type.emphasisWeight,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (UiPreferencesRuntime.current.showPackageNames) {
                    AdaptiveText(
                        text = card.packageName,
                        fontSize = V2Theme.Type.micro,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                AdaptiveText(
                    text = stringResource(
                        R.string.v2q_comp_card_stats,
                        card.componentCount,
                        card.kindCount,
                    ),
                    fontSize = V2Theme.Type.micro,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(top = V2Theme.Spacing.xxs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AdaptiveText(
                    text = stringResource(
                        R.string.v2q_comp_card_disabled,
                        card.disabledCount,
                    ),
                    modifier = Modifier.weight(1f),
                    fontSize = V2Theme.Type.micro,
                    color = colors.textSecondary,
                    maxLines = 1,
                )
                AdaptiveIcon(
                    Icons.Rounded.ChevronRight,
                    stringResource(R.string.v2_app_card_open, card.appLabel),
                    Modifier.size(18.dp),
                    colors.textSecondary,
                )
            }
        }
    }
}

/** App-level lock control with its own 44dp target, independent of the card click. */
@Composable
private fun ComponentAppLockToggle(
    locked: Boolean,
    onToggle: () -> Unit,
) {
    val colors = V2Theme.colors()
    Box(
        modifier = Modifier
            .size(V2Theme.minTouchTarget)
            .clickable(role = Role.Button, onClick = onToggle),
        contentAlignment = Alignment.Center,
    ) {
        AdaptiveIcon(
            if (locked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
            stringResource(if (locked) R.string.v2g_app_unlock else R.string.v2g_app_lock),
            Modifier.size(18.dp),
            if (locked) colors.accent else colors.textSecondary,
        )
    }
}

@Composable
private fun ComponentAppIcon(icon: Bitmap?, appLabel: String) {
    val colors = V2Theme.colors()
    Box(
        modifier = Modifier.size(36.dp)
            .clip(RoundedCornerShape(V2Theme.Radius.small))
            .background(colors.chipBackground),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            Image(
                bitmap = icon.asImageBitmap(),
                contentDescription = stringResource(R.string.app_icon_description, appLabel),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        } else {
            AdaptiveText(
                text = appLabel.trim().take(1).ifBlank { "?" },
                fontSize = V2Theme.Type.body,
                fontWeight = V2Theme.Type.emphasisWeight,
                color = colors.textSecondary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ComponentListError(
    message: String,
    onRetry: (() -> Unit)?,
    partial: Boolean,
) {
    val colors = V2Theme.colors()
    ComponentStateCard {
        AdaptiveText(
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
        if (onRetry != null) {
            V2GhostButton(onClick = onRetry) {
                AdaptiveText(
                    text = stringResource(R.string.v2_retry),
                    fontSize = V2Theme.Type.caption,
                    color = colors.textPrimary,
                )
            }
        }
    }
}

@Composable
private fun ComponentListLoading() {
    val colors = V2Theme.colors()
    ComponentStateCard {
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
private fun ComponentListEmpty(onRetry: (() -> Unit)?) {
    val colors = V2Theme.colors()
    ComponentStateCard {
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
        if (onRetry != null) {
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
}

@Composable
private fun ComponentListNoMatch(onClear: () -> Unit) {
    val colors = V2Theme.colors()
    ComponentStateCard {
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

/** One frame for empty, loading, error and no-match, matching the App list states. */
@Composable
private fun ComponentStateCard(content: @Composable ColumnScope.() -> Unit) {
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
