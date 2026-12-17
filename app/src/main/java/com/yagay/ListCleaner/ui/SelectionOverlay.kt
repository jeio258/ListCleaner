package com.yagay.ListCleaner.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.yagay.ListCleaner.ui.AdaptiveAlertDialog
import com.yagay.ListCleaner.ui.AdaptiveHorizontalDivider
import com.yagay.ListCleaner.ui.AdaptiveText
import com.yagay.ListCleaner.ui.AdaptiveTextButton
import kotlinx.coroutines.delay

/** One app line of the impact preview: what the label reads and how many rules it owns. */
data class ImpactItemUi(val appLabel: String, val count: Int)

/**
 * Mandatory pre-execution checkpoint for any batch write. The title states the
 * conclusion instead of making the user count, and each app row is auditable.
 */
@Composable
fun ImpactPreviewDialog(
    appCount: Int,
    ruleCount: Int,
    items: List<ImpactItemUi>,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    AdaptiveAlertDialog(
        onDismissRequest = onCancel,
        title = {
            AdaptiveText(
                stringResource(R.string.v2c_impact_title, appCount, ruleCount),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs)) {
                AdaptiveText(
                    stringResource(R.string.v2c_impact_undo_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                // The dialog body already scrolls; a second vertical scroll here would
                // be measured with an infinite max height and fail at runtime.
                items.forEach { item ->
                    ImpactItemRow(item)
                    AdaptiveHorizontalDivider()
                }
            }
        },
        dismissButton = {
            AdaptiveTextButton(onClick = onCancel) {
                AdaptiveText(stringResource(R.string.v2c_impact_cancel))
            }
        },
        confirmButton = {
            AdaptiveTextButton(onClick = onConfirm) {
                // The action names the count so it is never a bare "OK".
                AdaptiveText(stringResource(R.string.v2c_impact_confirm, ruleCount))
            }
        }
    )
}

@Composable
private fun ImpactItemRow(item: ImpactItemUi) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = V2Theme.minTouchTarget)
            .padding(vertical = V2Theme.Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs)
    ) {
        AdaptiveText(
            item.appLabel,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        AdaptiveText(
            stringResource(R.string.v2c_impact_item_count, item.count),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * The undo window is a product contract, so it is owned here: the bar hides itself once
 * [V2Theme.undoWindowMillis] elapses, while [onUndo] only ever runs from an explicit
 * tap. Expiry must never be mistaken for the user pressing Undo.
 *
 * [onExpired] exists because two consecutive writes can carry the exact same message text
 * (for example "applied 1 rule change" twice). Without the host dropping its snapshot on
 * expiry, [visible] would stay true and the second window would never open, because the
 * countdown only restarts when [visible] or [message] changes. The host also needs it to
 * stop holding a stale snapshot after the window closed.
 */
@Composable
fun UndoBar(
    visible: Boolean,
    message: String,
    onUndo: () -> Unit,
    onExpired: () -> Unit = {}
) {
    var expired by remember(visible, message) { mutableStateOf(false) }
    LaunchedEffect(visible, message) {
        // A new message starts a new window; hiding the bar cancels the countdown so a
        // later re-show is never instantly expired.
        if (!visible) return@LaunchedEffect
        expired = false
        delay(V2Theme.undoWindowMillis.toLong())
        expired = true
        onExpired()
    }
    AnimatedVisibility(
        visible = visible && !expired,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.inverseSurface,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .heightIn(min = V2Theme.minTouchTarget + 12.dp)
                    .padding(horizontal = V2Theme.Spacing.md, vertical = V2Theme.Spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs)
            ) {
                AdaptiveText(
                    message,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.inverseOnSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                AdaptiveTextButton(onClick = onUndo) {
                    AdaptiveText(
                        stringResource(R.string.v2c_undo),
                        color = MaterialTheme.colorScheme.inversePrimary
                    )
                }
            }
        }
    }
}
