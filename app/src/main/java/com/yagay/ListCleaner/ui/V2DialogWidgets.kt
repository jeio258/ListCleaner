package com.yagay.ListCleaner.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Semantic tone of a shared app-owned dialog. */
internal enum class V2DialogTone { ACCENT, INFO, WARN, DANGER }

@Composable
private fun toneColors(tone: V2DialogTone): Pair<Color, Color> {
    val colors = V2Theme.colors()
    return when (tone) {
        V2DialogTone.ACCENT -> colors.accent to colors.accentSoft
        V2DialogTone.INFO -> colors.textSecondary to colors.chipBackground
        V2DialogTone.WARN -> colors.warn to colors.warn.copy(alpha = 0.14f)
        V2DialogTone.DANGER -> colors.down to colors.down.copy(alpha = 0.12f)
    }
}

/**
 * Shared dialog heading: an icon tile, a strong title and an optional supporting line.
 * Every result, prompt and destructive confirmation uses the same structure so dialogs
 * read as one family instead of unrelated Material alerts.
 */
@Composable
internal fun V2DialogHeader(
    icon: ImageVector,
    tone: V2DialogTone,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val colors = V2Theme.colors()
    val (foreground, background) = toneColors(tone)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier.size(42.dp)
                .clip(RoundedCornerShape(V2Theme.Radius.control))
                .background(background),
            contentAlignment = Alignment.Center,
        ) {
            AdaptiveIcon(icon, contentDescription = null, modifier = Modifier.size(22.dp), tint = foreground)
        }
        Column(Modifier.weight(1f)) {
            AdaptiveText(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                AdaptiveText(
                    text = subtitle,
                    modifier = Modifier.padding(top = 2.dp),
                    fontSize = 12.sp,
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** One compact metric tile inside a confirmation dialog. */
@Composable
internal fun V2DialogStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = V2Theme.colors()
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(V2Theme.Radius.small))
            .background(colors.chipBackground)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        AdaptiveText(
            text = value,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            maxLines = 1,
        )
        AdaptiveText(
            text = label,
            fontSize = 10.sp,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Equal-width stat tiles; one or two entries still divide the full row evenly. */
@Composable
internal fun V2DialogStatRow(
    stats: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
) {
    if (stats.isEmpty()) return
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        stats.forEach { (value, label) ->
            V2DialogStat(
                value = value,
                label = label,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** Inset bordered list shared by selection and impact dialogs. */
@Composable
internal fun V2DialogList(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = V2Theme.colors()
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(V2Theme.Radius.control),
        color = colors.card,
        border = BorderStroke(1.dp, colors.border),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(content = content)
    }
}

@Composable
internal fun V2DialogListRow(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = V2Theme.colors()
    Row(
        modifier = modifier.fillMaxWidth()
            .heightIn(min = 44.dp)
            .background(if (selected) colors.accentSoft else Color.Transparent)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        content = content,
    )
}

/** Compact numeric tile used at the start of a menu-like selection row. */
@Composable
internal fun V2DialogIndexBadge(
    text: String,
    selected: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val colors = V2Theme.colors()
    Box(
        modifier = modifier
            .size(24.dp)
            .clip(RoundedCornerShape(V2Theme.Radius.tag))
            .background(if (selected) colors.accent else colors.chipBackground),
        contentAlignment = Alignment.Center,
    ) {
        AdaptiveText(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
            color = if (selected) colors.onAccent else colors.textSecondary,
            maxLines = 1,
        )
    }
}

/** Warm warning card embedded in batch confirmation dialogs. */
@Composable
internal fun V2DialogWarningCard(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = V2Theme.colors()
    Row(
        modifier = modifier.fillMaxWidth()
            .clip(RoundedCornerShape(V2Theme.Radius.small))
            .background(colors.warn.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        AdaptiveIcon(
            androidx.compose.material.icons.Icons.Rounded.WarningAmber,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = colors.warn,
        )
        AdaptiveText(
            text = text,
            modifier = Modifier.weight(1f),
            fontSize = 11.sp,
            color = colors.warn,
            lineHeight = 16.sp,
        )
    }
}

/** Full-width footer buttons shared by custom dialog bodies. */
@Composable
internal fun V2DialogFooter(
    dismissLabel: String,
    onDismiss: () -> Unit,
    confirmLabel: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    confirmEnabled: Boolean = true,
    danger: Boolean = false,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        V2GhostButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
            AdaptiveText(
                text = dismissLabel,
                fontSize = V2Theme.Type.caption,
                fontWeight = FontWeight.Medium,
                color = V2Theme.colors().textSecondary,
                maxLines = 1,
            )
        }
        if (danger) {
            V2DangerButton(
                onClick = onConfirm,
                enabled = confirmEnabled,
                modifier = Modifier.weight(1f),
            ) {
                AdaptiveText(
                    text = confirmLabel,
                    fontSize = V2Theme.Type.caption,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onError,
                    maxLines = 1,
                )
            }
        } else {
            V2PrimaryButton(
                onClick = onConfirm,
                enabled = confirmEnabled,
                modifier = Modifier.weight(1f),
            ) {
                AdaptiveText(
                    text = confirmLabel,
                    fontSize = V2Theme.Type.caption,
                    fontWeight = FontWeight.SemiBold,
                    color = V2Theme.colors().onAccent,
                    maxLines = 1,
                )
            }
        }
    }
}

