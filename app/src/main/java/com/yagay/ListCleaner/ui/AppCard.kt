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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yagay.ListCleaner.R

/** Semantic tone of one compact statistic pill on an app card. */
internal enum class V2AppStatTone { NEUTRAL, ACCENT, WARN, OK }

internal data class V2AppStat(val text: String, val tone: V2AppStatTone = V2AppStatTone.NEUTRAL)

/**
 * One shared app card used by all four home tabs. Identity lives on the first row, the
 * lock action is independent of opening the card, and compact statistic pills carry the
 * counts instead of a second column of plain text.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LibraryAppCard(
    appLabel: String,
    packageName: String,
    icon: Bitmap?,
    stats: List<V2AppStat>,
    locked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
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
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (UiPreferencesRuntime.current.showAppIcons) {
                    V2AppIcon(icon = icon, appLabel = appLabel)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    AdaptiveText(
                        text = appLabel,
                        fontSize = V2Theme.Type.body,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (UiPreferencesRuntime.current.showPackageNames) {
                        AdaptiveText(
                            text = packageName,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                AppLockControl(locked = locked, onLockToggle = onLockToggle)
            }
            if (stats.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    stats.forEach { stat -> V2AppStatPill(stat) }
                }
            }
        }
    }
}

@Composable
private fun V2AppStatPill(stat: V2AppStat) {
    val colors = V2Theme.colors()
    val (background, foreground) = when (stat.tone) {
        V2AppStatTone.NEUTRAL -> colors.chipBackground to colors.textSecondary
        V2AppStatTone.ACCENT -> colors.accentSoft to colors.accent
        V2AppStatTone.WARN -> colors.warn.copy(alpha = 0.13f) to colors.warn
        V2AppStatTone.OK -> colors.ok.copy(alpha = 0.12f) to colors.ok
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(V2Theme.Radius.tag))
            .background(background)
            .padding(horizontal = 7.dp, vertical = 4.dp),
    ) {
        AdaptiveText(
            text = stat.text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = foreground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun AppLockControl(
    locked: Boolean,
    onLockToggle: (() -> Unit)?,
) {
    val colors = V2Theme.colors()
    if (onLockToggle != null) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(V2Theme.Radius.small))
                .background(if (locked) colors.accentSoft else colors.chipBackground)
                .clickable(role = Role.Button, onClick = onLockToggle),
            contentAlignment = Alignment.Center,
        ) {
            AdaptiveIcon(
                if (locked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                stringResource(if (locked) R.string.v2g_app_unlock else R.string.v2g_app_lock),
                Modifier.size(18.dp),
                if (locked) colors.accent else colors.textSecondary,
            )
        }
    } else if (locked) {
        AdaptiveIcon(
            Icons.Rounded.Lock,
            stringResource(R.string.v2_app_card_locked),
            Modifier.size(28.dp),
            colors.accent,
        )
    }
}

/**
 * One App card of the root share-menu list.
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
    LibraryAppCard(
        appLabel = appLabel,
        packageName = packageName,
        icon = icon,
        stats = listOf(
            V2AppStat(stringResource(R.string.v2_app_card_stats, ruleCount, semanticGroupCount)),
            V2AppStat(
                stringResource(R.string.v2_app_card_hidden, hiddenCount),
                if (hiddenCount > 0) V2AppStatTone.ACCENT else V2AppStatTone.OK,
            ),
        ),
        locked = locked,
        onClick = onClick,
        modifier = modifier,
        onLongClick = onLongClick,
        onLockToggle = onLockToggle,
    )
}

@Composable
private fun V2AppIcon(icon: Bitmap?, appLabel: String) {
    val colors = V2Theme.colors()
    Box(
        modifier = Modifier.size(38.dp)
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
                fontWeight = FontWeight.Bold,
                color = colors.textSecondary,
                maxLines = 1,
            )
        }
    }
}
