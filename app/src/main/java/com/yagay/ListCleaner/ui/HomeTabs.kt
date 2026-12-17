package com.yagay.ListCleaner.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yagay.ListCleaner.R

/** The four top-level tabs of the home page. */
enum class HomeTab { SHARE_MENU, COMPONENT, TILE, TEXT }

@Composable
fun HomeTabBar(
    selected: HomeTab,
    onSelect: (HomeTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth()
            .clip(RoundedCornerShape(V2Theme.Radius.control))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        HomeTab.entries.forEach { tab ->
            val active = tab == selected
            Surface(
                onClick = { onSelect(tab) },
                modifier = Modifier.weight(1f)
                    .heightIn(min = V2Theme.minTouchTarget)
                    .semantics { this.selected = active },
                shape = RoundedCornerShape(9.dp),
                color = if (active) MaterialTheme.colorScheme.surface else Color.Transparent,
                contentColor = if (active) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AdaptiveText(
                        stringResource(tab.labelRes()),
                        modifier = Modifier.padding(horizontal = 4.dp),
                        fontSize = V2Theme.Type.caption,
                        fontWeight = if (active) FontWeight.SemiBold else null,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * The shared home-tab page: one scaffold, the four-tab bar and a caller-supplied content
 * slot. The tile and text-processing tabs both use it, so the page chrome exists once.
 */
@Composable
internal fun HomeTabPage(
    titleRes: Int,
    tab: HomeTab,
    onTabChange: (HomeTab) -> Unit,
    moduleHealth: ModuleHealth,
    pendingCount: Int,
    onApplyPending: () -> Unit,
    onDiscardPending: () -> Unit,
    onOpenDrawer: () -> Unit,
    drawerContent: @Composable ColumnScope.(closeDrawer: () -> Unit) -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    V2Scaffold(
        title = stringResource(titleRes),
        moduleState = moduleHealth,
        pendingCount = pendingCount,
        onOpenDrawer = onOpenDrawer,
        onApplyPending = onApplyPending,
        onDiscardPending = onDiscardPending,
        drawerContent = drawerContent,
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            HomeTabBar(
                selected = tab,
                onSelect = onTabChange,
                modifier = Modifier.padding(
                    horizontal = V2Theme.Spacing.md,
                    vertical = 4.dp,
                ),
            )
            content()
        }
    }
}

private fun HomeTab.labelRes(): Int = when (this) {
    HomeTab.SHARE_MENU -> R.string.v2q_home_tab_share
    HomeTab.COMPONENT -> R.string.v2q_home_tab_component
    HomeTab.TILE -> R.string.v2q_home_tab_tile
    HomeTab.TEXT -> R.string.v2q_home_tab_text
}
