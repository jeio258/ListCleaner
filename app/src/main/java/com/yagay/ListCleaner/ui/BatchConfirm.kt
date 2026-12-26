package com.yagay.ListCleaner.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yagay.ListCleaner.R

/**
 * One bulk staging confirmation, shared by every component surface.
 *
 * [action] is the desired *disabled* state written to the draft: true stages "disabled"
 * (the row's checkbox becomes checked) and false stages "enabled" (the checkbox clears).
 * [count] is the number of rows the action would actually change, [skipped] the visible
 * rows it leaves alone (unavailable, locked or already in the target state) and
 * [systemAppCount] the distinct system apps among the affected rows when disabling.
 */
internal data class BatchConfirmUi(
    val action: Boolean,
    val count: Int,
    val skipped: Int,
    val systemAppCount: Int,
)

/** One visible row considered by a bulk action, independent of its backing model. */
internal data class BatchTarget(
    val key: String,
    val available: Boolean,
    val locked: Boolean,
    val systemApp: Boolean,
    val packageName: String,
    val stagedDisabled: Boolean,
)

/** The dialog state plus the keys the confirmed action must write. */
internal data class BatchPlan(
    val ui: BatchConfirmUi,
    val eligibleKeys: List<String>,
)

/**
 * Derives the confirmation summary and eligible keys for [action] over [targets].
 * Only available, unlocked rows whose staged state differs from [action] are eligible.
 */
internal fun planBatch(action: Boolean, targets: List<BatchTarget>): BatchPlan {
    val eligible = targets
        .filter { it.available && !it.locked && it.stagedDisabled != action }
        .distinctBy { it.key }
    val systemAppCount = if (!action) {
        0
    } else {
        eligible.asSequence()
            .filter { it.systemApp }
            .map { it.packageName }
            .distinct()
            .count()
    }
    return BatchPlan(
        ui = BatchConfirmUi(
            action = action,
            count = eligible.size,
            skipped = targets.size - eligible.size,
            systemAppCount = systemAppCount,
        ),
        eligibleKeys = eligible.map { it.key },
    )
}

/** Whether every selectable visible row already carries the staged state. */
internal fun allEligibleSelected(eligibleCount: Int, selectedCount: Int): Boolean =
    eligibleCount > 0 && selectedCount >= eligibleCount

/**
 * The single confirmation layer for staging bulk component changes. Applying the staged
 * draft happens later from the pending bar and is never confirmed a second time.
 */
@Composable
internal fun BatchConfirmDialog(
    ui: BatchConfirmUi,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val colors = V2Theme.colors()
    val actionLabel = stringResource(
        if (ui.action) R.string.v2b_component_batch_action_disable
        else R.string.v2b_component_batch_action_enable
    )
    AdaptiveAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            V2DialogHeader(
                icon = Icons.Rounded.Layers,
                tone = if (ui.systemAppCount > 0) V2DialogTone.WARN else V2DialogTone.ACCENT,
                title = stringResource(R.string.v2b_component_batch_title),
                subtitle = stringResource(
                    R.string.v2b_component_batch_body,
                    actionLabel,
                    ui.count,
                    ui.skipped,
                ),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                V2DialogStatRow(
                    stats = buildList {
                        add(ui.count.toString() to stringResource(R.string.v2b_component_batch_count_label))
                        add(ui.skipped.toString() to stringResource(R.string.v2b_component_batch_skipped_label))
                        if (ui.systemAppCount > 0) {
                            add(ui.systemAppCount.toString() to stringResource(R.string.v2b_component_batch_system_label))
                        }
                    },
                )
                if (ui.systemAppCount > 0) {
                    V2DialogWarningCard(
                        text = stringResource(
                            R.string.v2b_component_batch_system_warning,
                            ui.systemAppCount,
                            stringResource(R.string.lc_system_app_warning_root),
                        ),
                    )
                }
                AdaptiveText(
                    text = stringResource(R.string.v2b_component_pending_count, ui.count),
                    fontSize = V2Theme.Type.micro,
                    color = colors.textSecondary,
                )
            }
        },
        confirmButton = {
            V2DialogFooter(
                dismissLabel = stringResource(R.string.common_cancel),
                onDismiss = onDismiss,
                confirmLabel = stringResource(R.string.v2b_component_batch_stage),
                onConfirm = onConfirm,
                confirmEnabled = ui.count > 0,
            )
        },
    )
}

/** Shared pending bar: the second and final layer that applies staged component changes. */
@Composable
internal fun ComponentPendingBarShared(
    count: Int,
    onApply: () -> Unit,
    onDiscard: () -> Unit,
) {
    val colors = V2Theme.colors()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colors.card,
        contentColor = colors.textPrimary,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column {
            AdaptiveHorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth().padding(
                    horizontal = V2Theme.Spacing.md,
                    vertical = 6.dp,
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AdaptiveText(
                    stringResource(R.string.v2b_component_pending_count, count),
                    modifier = Modifier.weight(1f),
                    fontSize = V2Theme.Type.caption,
                    color = colors.accent,
                    maxLines = 2,
                )
                AdaptiveTextButton(onClick = onDiscard) {
                    AdaptiveText(
                        stringResource(R.string.v2b_component_pending_discard),
                        fontSize = V2Theme.Type.micro,
                    )
                }
                V2PrimaryButton(onClick = onApply) {
                    AdaptiveText(
                        stringResource(R.string.v2b_component_pending_apply),
                        fontSize = V2Theme.Type.micro,
                        fontWeight = FontWeight.Medium,
                        color = colors.onAccent,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
