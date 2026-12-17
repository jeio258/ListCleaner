package com.yagay.ListCleaner.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.domain.IntentKind
import com.yagay.ListCleaner.domain.supportsPriorityEditing
import com.yagay.ListCleaner.ui.AdaptiveAlertDialog
import com.yagay.ListCleaner.ui.AdaptiveBackButton
import com.yagay.ListCleaner.ui.AdaptiveHorizontalDivider
import com.yagay.ListCleaner.ui.AdaptiveIcon
import com.yagay.ListCleaner.ui.AdaptiveIconButton
import com.yagay.ListCleaner.ui.AdaptiveText
import com.yagay.ListCleaner.ui.AdaptiveTextButton
import com.yagay.ListCleaner.ui.ArrowDownward
import com.yagay.ListCleaner.ui.ArrowUpward
import com.yagay.ListCleaner.ui.DragHandle
import com.yagay.ListCleaner.ui.V2Chip
import com.yagay.ListCleaner.ui.V2Theme

/** One app row as the priority editor needs it: identity plus a readable label. */
data class AppLabelUi(val packageName: String, val label: String)

/** Every category whose ordering route is supported by the runtime. */
internal fun supportedPriorityKinds(): List<IntentKind> =
    IntentKind.entries.filter { it.supportsPriorityEditing() }

/** Target index for one adjacent move, or null when the move would leave the list. */
internal fun priorityMoveTarget(index: Int, size: Int, delta: Int): Int? {
    val target = index + delta
    return if (index in 0 until size && target in 0 until size) target else null
}

/**
 * Configured priority list for one [kind]: ranks are assigned from an app's own panel,
 * while this screen reviews the saved order, removes apps and reorders them quickly.
 *
 * [selectedApps] is already in rank order. Moves and removals report the change to the
 * host, which owns the pending draft and passes [hasPending] back.
 *
 * [onBack] leaves directly; the host owns any pending confirmation. When a draft exists,
 * the apply bar calls [onApply] and a false result opens the conflict dialog instead of
 * silently dropping the rejected change. [onReload] reloads the latest saved order and
 * [onDiscard] drops the pending draft.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriorityScreen(
    kind: IntentKind,
    selectedApps: List<AppLabelUi>,
    hasPending: Boolean,
    onMove: (from: Int, to: Int) -> Unit,
    onRemove: (packageName: String) -> Unit,
    onKindChange: (IntentKind) -> Unit,
    onBack: () -> Unit,
    onApply: () -> Boolean,
    onDiscard: () -> Unit,
    onReload: () -> Unit,
    onResetDefault: (() -> Unit)? = null,
) {
    var conflict by remember { mutableStateOf(false) }
    val kinds = remember { supportedPriorityKinds() }

    BackHandler { onBack() }

    if (conflict) {
        AdaptiveAlertDialog(
            onDismissRequest = { conflict = false },
            title = {
                AdaptiveText(
                    stringResource(R.string.v2h_priority_conflict_title),
                    style = MaterialTheme.typography.titleMedium,
                )
            },
            text = {
                AdaptiveText(
                    stringResource(R.string.v2h_priority_conflict_body),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            dismissButton = {
                AdaptiveTextButton(onClick = { conflict = false }) {
                    AdaptiveText(stringResource(R.string.common_cancel))
                }
            },
            confirmButton = {
                AdaptiveTextButton(onClick = {
                    conflict = false
                    onReload()
                }) {
                    AdaptiveText(stringResource(R.string.v2h_priority_conflict_reload))
                }
            },
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        AdaptiveText(
                            stringResource(R.string.v2c_priority_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        AdaptiveText(
                            stringResource(R.string.v2c_priority_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = { AdaptiveBackButton(onClick = onBack) }
            )
        },
        bottomBar = {
            if (hasPending) {
                Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                    Column {
                        AdaptiveHorizontalDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = V2Theme.Spacing.md,
                                    vertical = V2Theme.Spacing.xs
                                ),
                            horizontalArrangement = Arrangement.spacedBy(
                                V2Theme.Spacing.sm,
                                Alignment.End
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AdaptiveTextButton(onClick = onDiscard) {
                                AdaptiveText(stringResource(R.string.v2_pending_discard))
                            }
                            AdaptiveTextButton(onClick = {
                                if (!onApply()) conflict = true
                            }) {
                                AdaptiveText(stringResource(R.string.v2_pending_apply))
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(
                        horizontal = V2Theme.Spacing.md,
                        vertical = V2Theme.Spacing.xs
                    ),
                horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                kinds.forEach { candidate ->
                    V2Chip(
                        selected = candidate == kind,
                        onClick = { if (candidate != kind) onKindChange(candidate) }
                    ) {
                        AdaptiveText(stringResource(candidate.titleRes()))
                    }
                }
                if (onResetDefault != null) {
                    ResetDefaultAction(
                        confirmRes = R.string.v2q_priority_reset_confirm,
                        onConfirm = onResetDefault,
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = V2Theme.Spacing.md,
                        end = V2Theme.Spacing.md,
                        top = V2Theme.Spacing.sm,
                        bottom = V2Theme.Spacing.xs
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AdaptiveText(
                    stringResource(R.string.v2c_priority_selected_header, selectedApps.size),
                    style = MaterialTheme.typography.titleSmall
                )
            }
            if (selectedApps.isEmpty()) {
                AdaptiveText(
                    stringResource(R.string.v2c_priority_empty),
                    modifier = Modifier.padding(
                        horizontal = V2Theme.Spacing.md,
                        vertical = V2Theme.Spacing.sm
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                AdaptiveText(
                    stringResource(R.string.v2q_priority_hint),
                    modifier = Modifier.padding(
                        horizontal = V2Theme.Spacing.md,
                        vertical = V2Theme.Spacing.xs
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                    itemsIndexed(
                        items = selectedApps,
                        key = { _, app -> app.packageName }
                    ) { index, app ->
                        val size = selectedApps.size
                        val upTarget = priorityMoveTarget(index, size, -1)
                        val downTarget = priorityMoveTarget(index, size, 1)
                        PriorityAppRow(
                            app = app,
                            rank = index + 1,
                            canMoveUp = upTarget != null,
                            canMoveDown = downTarget != null,
                            onMoveUp = { upTarget?.let { onMove(index, it) } },
                            onMoveDown = { downTarget?.let { onMove(index, it) } },
                            onRemove = { onRemove(app.packageName) },
                            dragModifier = Modifier.dragHandle(
                                index = index,
                                itemCount = selectedApps.size,
                                enabled = selectedApps.size > 1,
                                onMove = { from, to -> onMove(from, to) },
                            ),
                        )
                        AdaptiveHorizontalDivider(
                            modifier = Modifier.padding(horizontal = V2Theme.Spacing.md)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PriorityAppRow(
    app: AppLabelUi,
    rank: Int,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
    dragModifier: Modifier = Modifier,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = V2Theme.Sizes.rowHeight)
            .padding(horizontal = V2Theme.Spacing.xs, vertical = V2Theme.Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs)
    ) {
        Box(modifier = dragModifier, contentAlignment = Alignment.Center) {
            AdaptiveIcon(
                Icons.Rounded.DragHandle,
                contentDescription = stringResource(R.string.v2q_priority_drag_handle),
                modifier = Modifier.size(V2Theme.Sizes.iconSize),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        AdaptiveText(
            stringResource(R.string.v2c_priority_rank, rank),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Column(Modifier.weight(1f)) {
            AdaptiveText(
                app.label,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            AdaptiveText(
                app.packageName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        AdaptiveIconButton(onClick = onMoveUp, enabled = canMoveUp) {
            AdaptiveIcon(
                Icons.Rounded.ArrowUpward,
                contentDescription = stringResource(R.string.v2c_priority_move_up),
                modifier = Modifier.size(V2Theme.Sizes.iconSize)
            )
        }
        AdaptiveIconButton(onClick = onMoveDown, enabled = canMoveDown) {
            AdaptiveIcon(
                Icons.Rounded.ArrowDownward,
                contentDescription = stringResource(R.string.v2c_priority_move_down),
                modifier = Modifier.size(V2Theme.Sizes.iconSize)
            )
        }
        AdaptiveIconButton(onClick = onRemove) {
            AdaptiveIcon(
                Icons.Rounded.Close,
                contentDescription = stringResource(R.string.v2c_priority_remove),
                modifier = Modifier.size(V2Theme.Sizes.iconSize)
            )
        }
    }
}
