package com.yagay.ListCleaner.ui

import androidx.compose.foundation.background
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.DrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.ui.AdaptiveIcon
import com.yagay.ListCleaner.ui.AdaptiveIconButton
import com.yagay.ListCleaner.ui.AdaptiveText
import kotlinx.coroutines.launch

/** Module injection state, rendered as the persistent top-bar dot. */
enum class ModuleHealth { OK, WARN, DOWN }

/**
 * The only page frame of the new UI: top bar, left drawer and the cross-app pending bar.
 *
 * The drawer is owned here so that every page gets the same open/close, scrim and back
 * behaviour. [onOpenDrawer] is a notification hook fired in addition to opening the
 * drawer, for hosts that refresh drawer data on open.
 */
@Composable
fun V2Scaffold(
    title: String,
    moduleState: ModuleHealth,
    pendingCount: Int,
    onOpenDrawer: () -> Unit,
    onApplyPending: () -> Unit,
    onDiscardPending: () -> Unit,
    drawerContent: @Composable ColumnScope.(closeDrawer: () -> Unit) -> Unit,
    content: @Composable (PaddingValues) -> Unit,
) {
    val colors = V2Theme.colors()
    // Deliberately not saveable: the app list is wrapped in a SaveableStateHolder so its
    // scroll/filter survive opening an app, and restoring an Open drawer state along with
    // them made the drawer appear again after returning from a drawer layer.
    val drawerState = remember { DrawerState(DrawerValue.Closed) { true } }
    val scope = rememberCoroutineScope()
    // Material3 1.4 ModalNavigationDrawer only consumes back through the predictive-back
    // API (which this app does not opt into), so the legacy back key needs this handler.
    BackHandler(enabled = drawerState.isOpen) { scope.launch { drawerState.close() } }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            // ModalNavigationDrawer needs its sheet composed to keep the drawer anchors stable:
            // removing the sheet when the close animation settled made the drawer snap back open.
            ModalDrawerSheet(
                drawerContainerColor = colors.drawer,
                drawerContentColor = colors.textPrimary,
                drawerShape = RoundedCornerShape(topEnd = V2Theme.Radius.card, bottomEnd = V2Theme.Radius.card),
            ) { drawerContent { scope.launch { drawerState.close() } } }
        },
    ) {
        Scaffold(
            containerColor = colors.background,
            topBar = {
                V2TopBar(
                    title = title,
                    moduleState = moduleState,
                    onOpenDrawer = {
                        onOpenDrawer()
                        scope.launch { drawerState.open() }
                    },
                )
            },
            bottomBar = {
                if (pendingCount > 0) {
                    V2PendingBar(
                        pendingCount = pendingCount,
                        onApplyPending = onApplyPending,
                        onDiscardPending = onDiscardPending,
                    )
                }
            },
            content = content,
        )
    }
}

@Composable
private fun V2TopBar(
    title: String,
    moduleState: ModuleHealth,
    onOpenDrawer: () -> Unit,
) {
    val colors = V2Theme.colors()
    Surface(color = colors.background, contentColor = colors.textPrimary) {
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 56.dp)
                .padding(horizontal = V2Theme.Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xxs),
        ) {
            AdaptiveIconButton(onClick = onOpenDrawer) {
                AdaptiveIcon(
                    Icons.AutoMirrored.Rounded.List,
                    stringResource(R.string.v2_open_drawer),
                    Modifier.size(24.dp),
                    colors.textPrimary,
                )
            }
            AdaptiveText(
                text = title,
                modifier = Modifier.weight(1f),
                fontSize = V2Theme.Type.title,
                fontWeight = V2Theme.Type.titleWeight,
                color = colors.textPrimary,
                maxLines = 1,
            )
            ModuleHealthDot(moduleState)
        }
    }
}

/** Colour is never the only signal: the dot carries the same meaning as its description. */
@Composable
private fun ModuleHealthDot(moduleState: ModuleHealth) {
    val colors = V2Theme.colors()
    val color: Color = when (moduleState) {
        ModuleHealth.OK -> colors.ok
        ModuleHealth.WARN -> colors.warn
        ModuleHealth.DOWN -> colors.down
    }
    val description = stringResource(
        when (moduleState) {
            ModuleHealth.OK -> R.string.v2_module_health_ok
            ModuleHealth.WARN -> R.string.v2_module_health_warn
            ModuleHealth.DOWN -> R.string.v2_module_health_down
        }
    )
    Box(
        modifier = Modifier.size(V2Theme.minTouchTarget)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.size(26.dp).background(
                color.copy(alpha = 0.13f),
                RoundedCornerShape(V2Theme.Radius.small),
            ),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(8.dp).background(color, CircleShape))
        }
    }
}

/** Cross-app pending bar. It is only composed when there is something to commit. */
@Composable
private fun V2PendingBar(
    pendingCount: Int,
    onApplyPending: () -> Unit,
    onDiscardPending: () -> Unit,
) {
    val colors = V2Theme.colors()
    Surface(
        color = colors.card,
        contentColor = colors.textPrimary,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column {
            AdaptiveHorizontalDivider(thickness = 0.5.dp)
            Row(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                    .padding(horizontal = V2Theme.Spacing.md, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AdaptiveText(
                    text = stringResource(R.string.v2_pending_count, pendingCount),
                    modifier = Modifier.weight(1f),
                    fontSize = V2Theme.Type.caption,
                    fontWeight = V2Theme.Type.emphasisWeight,
                    color = colors.accent,
                    maxLines = 2,
                )
                V2GhostButton(onClick = onDiscardPending) {
                    AdaptiveText(
                        text = stringResource(R.string.v2_pending_discard),
                        fontSize = V2Theme.Type.caption,
                        color = colors.textSecondary,
                    )
                }
                V2PrimaryButton(onClick = onApplyPending) {
                    AdaptiveText(
                        text = stringResource(R.string.v2_pending_apply),
                        fontSize = V2Theme.Type.caption,
                        fontWeight = V2Theme.Type.emphasisWeight,
                        color = colors.onAccent,
                    )
                }
            }
        }
    }
}
