package com.yagay.ListCleaner.ui

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yagay.ListCleaner.R

/** One App card on the tile or text-processing home tab. */
internal data class FeatureAppCardUi(
    val packageName: String,
    val appLabel: String,
    val appIcon: Bitmap?,
    val primaryStat: String,
    val secondaryStat: String,
    val secondaryTone: V2AppStatTone,
    val hiddenCount: Int = 0,
    val disabledCount: Int = 0,
    val locked: Boolean = false,
)

internal fun featureCardMatches(
    filter: UiFilter,
    card: FeatureAppCardUi,
    byDisabled: Boolean,
): Boolean = when (filter) {
    UiFilter.ALL -> true
    UiFilter.LOCKED -> card.locked
    UiFilter.SHOW_SELECTED -> if (byDisabled) card.disabledCount > 0 else card.hiddenCount > 0
    UiFilter.HIDE_SELECTED -> if (byDisabled) card.disabledCount == 0 else card.hiddenCount == 0
}

/**
 * Shared App-card home tab for the tile and text-processing surfaces. It keeps the same
 * visual grammar as the share-menu and component tabs: search, one filter row, a two-column
 * card grid from 600dp, and only Apps that actually declare the feature.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FeatureAppListScreen(
    titleRes: Int,
    tab: HomeTab,
    onTabChange: (HomeTab) -> Unit,
    cards: List<FeatureAppCardUi>,
    filter: UiFilter,
    onFilterChange: (UiFilter) -> Unit,
    query: String,
    onQueryChange: (String) -> Unit,
    searchHintRes: Int,
    emptyRes: Int,
    filterLabelOf: @Composable (UiFilter) -> String,
    byDisabled: Boolean,
    loading: Boolean,
    warning: String?,
    error: String?,
    onRefresh: () -> Unit,
    onOpenApp: (String) -> Unit,
    onLockToggle: (packageName: String, locked: Boolean) -> Unit,
    moduleHealth: ModuleHealth,
    pendingCount: Int,
    onApplyPending: () -> Unit,
    onDiscardPending: () -> Unit,
    onOpenDrawer: () -> Unit,
    drawerContent: @Composable ColumnScope.(closeDrawer: () -> Unit) -> Unit,
    gridState: LazyGridState = rememberLazyGridState(),
) {
    val colors = V2Theme.colors()
    var refreshing by remember { mutableStateOf(false) }
    LaunchedEffect(loading) { if (!loading) refreshing = false }

    val visible = cards.filter { card ->
        val needle = query.trim().lowercase()
        featureCardMatches(filter, card, byDisabled) &&
            (
                needle.isEmpty() ||
                    card.appLabel.lowercase().contains(needle) ||
                    card.packageName.lowercase().contains(needle)
                )
    }.sortedWith(compareBy({ it.appLabel.lowercase() }, { it.packageName }))

    V2Scaffold(
        title = stringResource(titleRes),
        moduleState = moduleHealth,
        pendingCount = pendingCount,
        onOpenDrawer = onOpenDrawer,
        onApplyPending = onApplyPending,
        onDiscardPending = onDiscardPending,
        drawerContent = drawerContent,
    ) { padding ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
            val columns = if (maxWidth >= 600.dp) 2 else 1
            PullToRefreshBox(
                isRefreshing = refreshing,
                onRefresh = {
                    refreshing = true
                    onRefresh()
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
                        HomeTabBar(selected = tab, onSelect = onTabChange)
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        ComponentSearchField(
                            query = query,
                            onQueryChange = onQueryChange,
                            hintRes = searchHintRes,
                        )
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                listOf(UiFilter.ALL, UiFilter.SHOW_SELECTED, UiFilter.HIDE_SELECTED, UiFilter.LOCKED)
                                    .forEach { candidate ->
                                        V2Chip(
                                            selected = filter == candidate,
                                            onClick = { onFilterChange(candidate) },
                                        ) {
                                            AdaptiveText(
                                                text = filterLabelOf(candidate),
                                                fontSize = V2Theme.Type.micro,
                                                fontWeight = if (filter == candidate) FontWeight.SemiBold else null,
                                                color = if (filter == candidate) colors.accent else colors.textSecondary,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                            }
                        }
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        AdaptiveText(
                            text = stringResource(R.string.v2_app_list_count, visible.size),
                            modifier = Modifier.padding(horizontal = 2.dp),
                            fontSize = V2Theme.Type.micro,
                            color = colors.textSecondary,
                            maxLines = 1,
                        )
                    }
                    if (!warning.isNullOrBlank()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            V2FeatureNotice(text = warning, error = false)
                        }
                    }
                    if (error != null) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            V2FeatureNotice(text = error, error = true)
                        }
                    }
                    if (loading && cards.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            V2FeatureStateCard {
                                AdaptiveCircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                                AdaptiveText(
                                    text = stringResource(R.string.v2_loading_title),
                                    fontSize = V2Theme.Type.body,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary,
                                )
                            }
                        }
                    } else if (cards.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            V2FeatureStateCard {
                                AdaptiveText(
                                    text = stringResource(emptyRes),
                                    fontSize = V2Theme.Type.body,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center,
                                )
                                V2GhostButton(onClick = onRefresh) {
                                    AdaptiveText(
                                        text = stringResource(R.string.v2_retry),
                                        fontSize = V2Theme.Type.caption,
                                        color = colors.textPrimary,
                                    )
                                }
                            }
                        }
                    } else if (visible.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            V2FeatureStateCard {
                                AdaptiveText(
                                    text = stringResource(R.string.v2_no_match_title),
                                    fontSize = V2Theme.Type.body,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary,
                                )
                                AdaptiveText(
                                    text = stringResource(R.string.v2_no_match_body),
                                    fontSize = V2Theme.Type.caption,
                                    color = colors.textSecondary,
                                    textAlign = TextAlign.Center,
                                )
                                V2GhostButton(onClick = {
                                    onQueryChange("")
                                    onFilterChange(UiFilter.ALL)
                                }) {
                                    AdaptiveText(
                                        text = stringResource(R.string.v2_no_match_clear),
                                        fontSize = V2Theme.Type.caption,
                                        color = colors.textPrimary,
                                    )
                                }
                            }
                        }
                    }
                    items(visible, key = { it.packageName }) { card ->
                        LibraryAppCard(
                            appLabel = card.appLabel,
                            packageName = card.packageName,
                            icon = card.appIcon,
                            stats = listOf(
                                V2AppStat(card.primaryStat),
                                V2AppStat(card.secondaryStat, card.secondaryTone),
                            ),
                            locked = card.locked,
                            onClick = { onOpenApp(card.packageName) },
                            onLockToggle = { onLockToggle(card.packageName, !card.locked) },
                        )
                    }
                    if (loading && cards.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = V2Theme.Spacing.sm),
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
}

@Composable
private fun V2FeatureNotice(text: String, error: Boolean) {
    val colors = V2Theme.colors()
    val tone = if (error) colors.down else colors.warn
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(V2Theme.Radius.panel),
        color = tone.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, tone.copy(alpha = 0.25f)),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        AdaptiveText(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            fontSize = V2Theme.Type.caption,
            color = tone,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun V2FeatureStateCard(content: @Composable ColumnScope.() -> Unit) {
    val colors = V2Theme.colors()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(V2Theme.Radius.card),
        color = colors.card,
        border = BorderStroke(1.dp, colors.border),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(V2Theme.Spacing.md),
            verticalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content,
        )
    }
}
