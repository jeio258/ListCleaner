package com.yagay.ListCleaner.ui

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.ui.AdaptiveIcon
import com.yagay.ListCleaner.ui.AdaptiveText
import com.yagay.ListCleaner.ui.ChevronRight
import com.yagay.ListCleaner.ui.LockOpen

/**
 * One App card of the root list.
 *
 * [locked] is only ever true when the host can actually answer the lock question. [onLockToggle] is optional: without it a locked App only reads its lock icon,
 * and a lock control is never rendered when the host cannot write it.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppCard(
    appLabel: String,
    packageName: String,
    icon: Bitmap?,
    ruleCount: Int,
    semanticGroupCount: Int,
    hiddenCount: Int,
    locked: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLockToggle: (() -> Unit)? = null,
) {
    val colors = V2Theme.colors()
    Surface(
        modifier = modifier.fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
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
                    V2AppIcon(icon = icon, appLabel = appLabel)
                }
                Box(Modifier.weight(1f))
                if (onLockToggle != null) {
                    AppLockToggle(locked = locked, onToggle = onLockToggle)
                } else if (locked) {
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
                    text = appLabel,
                    fontSize = V2Theme.Type.body,
                    fontWeight = V2Theme.Type.emphasisWeight,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (UiPreferencesRuntime.current.showPackageNames) {
                    AdaptiveText(
                        text = packageName,
                        fontSize = V2Theme.Type.micro,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                AdaptiveText(
                    text = stringResource(
                        R.string.v2_app_card_stats,
                        ruleCount,
                        semanticGroupCount,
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
                    text = stringResource(R.string.v2_app_card_hidden, hiddenCount),
                    modifier = Modifier.weight(1f),
                    fontSize = V2Theme.Type.micro,
                    color = colors.textSecondary,
                    maxLines = 1,
                )
                AdaptiveIcon(
                    Icons.Rounded.ChevronRight,
                    stringResource(R.string.v2_app_card_open, appLabel),
                    Modifier.size(18.dp),
                    colors.textSecondary,
                )
            }
        }
    }
}

/** App-level lock control with its own 44dp target, independent of the card click. */
@Composable
private fun AppLockToggle(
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
private fun V2AppIcon(icon: Bitmap?, appLabel: String) {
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
