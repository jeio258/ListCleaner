package com.yagay.ListCleaner.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Design 1 palette. Light and dark are two complete value sets, so the new UI never
 * depends on the legacy appearance layer to decide how a colour resolves.
 */
internal data class V2Colors(
    val primary: Color,
    val primaryVariant: Color,
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val background: Color,
    val card: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val chipBackground: Color,
    val drawer: Color,
    val ok: Color,
    val warn: Color,
    val down: Color,
    val recording: Color,
) {
    /**
     * Status lines, dots and badges read the same per-mode palette as module health,
     * so a status colour can never stay a light-mode literal on a dark surface.
     */
    val statusOk: Color get() = ok
    val statusWarning: Color get() = warn
    val statusRecording: Color get() = recording
}

private val V2LightColors = V2Colors(
    primary = Color(0xFF1E293B),
    primaryVariant = Color(0xFF334155),
    accent = Color(0xFFF97316),
    onAccent = Color(0xFF1A1005),
    accentSoft = Color(0x24F97316),
    background = Color(0xFFF8FAFC),
    card = Color(0xFFFFFFFF),
    border = Color(0xFFE2E8F0),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF64748B),
    chipBackground = Color(0xFFF1F5F9),
    drawer = Color(0xFFFFFFFF),
    ok = Color(0xFF16A34A),
    warn = Color(0xFFD97706),
    down = Color(0xFFDC2626),
    recording = Color(0xFFE53935),
)

private val V2DarkColors = V2Colors(
    primary = Color(0xFF334155),
    primaryVariant = Color(0xFF475569),
    accent = Color(0xFFF97316),
    onAccent = Color(0xFF1A1005),
    accentSoft = Color(0x24F97316),
    background = Color(0xFF0F172A),
    card = Color(0xFF1E293B),
    border = Color(0xFF334155),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3B8),
    chipBackground = Color(0xFF172033),
    drawer = Color(0xFF16202F),
    ok = Color(0xFF4ADE80),
    warn = Color(0xFFFBBF24),
    down = Color(0xFFF87171),
    // An active recording is an ongoing state: it stays red and never reads as a warning.
    recording = Color(0xFFEF5350),
)

internal val LocalV2Colors = staticCompositionLocalOf { V2LightColors }

/** The only geometry, size, spacing, type and palette contract for the new UI. */
internal object V2Theme {
    /**
     * Spec floor for every interactive element: the one 44dp touch-target token both
     * dimension families used to declare separately. Icon buttons keep Material's larger
     * 48dp minimum because [com.yagay.ListCleaner.ui.AdaptiveIconButton] owns that target.
     */
    val minTouchTarget: Dp = 44.dp

    /**
     * The undo window is part of the product contract, not a per-call choice.
     */
    const val undoWindowMillis = 8_000

    @Composable
    fun colors(): V2Colors = LocalV2Colors.current

    object Radius {
        val card: Dp = 16.dp
        /** Bordered group card shared by the dimension, drawer and overlay surfaces. */
        val panel: Dp = 14.dp
        val control: Dp = 12.dp
        val small: Dp = 10.dp
        /** Inline tag and compact rename chip. */
        val tag: Dp = 6.dp
        val chip: Dp = 999.dp
        /** App-owned modal surface; matches the dialog redesign token. */
        val dialog: Dp = 26.dp
    }

    /**
     * Fixed component sizes. Unlike [Spacing] they do not scale with the density preference,
     * because a row, an icon and a drawer width have one readable size at every density.
     */
    object Sizes {
        val rowHeight: Dp = 56.dp
        val iconSize: Dp = 20.dp
        val chevronSize: Dp = 18.dp
        val statusDotSize: Dp = 8.dp
        val drawerWidth: Dp = 320.dp
    }

    /**
     * Density multiplier from the appearance setting. Read through composition state, so
     * switching the compact / standard / comfortable density re-measures the list without a restart.
     */
    val densityScale: Float
        get() = (when (UiPreferencesRuntime.current.density) {
            UiDensity.COMPACT -> 0.85f
            UiDensity.STANDARD -> 1f
            UiDensity.COMFORTABLE -> 1.15f
        }) * (UiPreferencesRuntime.current.layoutSpacingPercent / 100f)

    object Spacing {
        val xxs: Dp get() = (4f * V2Theme.densityScale).dp
        val xs: Dp get() = (8f * V2Theme.densityScale).dp
        val sm: Dp get() = (12f * V2Theme.densityScale).dp
        val md: Dp get() = (16f * V2Theme.densityScale).dp
        val lg: Dp get() = (24f * V2Theme.densityScale).dp
    }

    object Type {
        val title: TextUnit = 20.sp
        val body: TextUnit = 15.sp
        val caption: TextUnit = 13.sp
        val micro: TextUnit = 11.sp
        val titleWeight: FontWeight = FontWeight.SemiBold
        val emphasisWeight: FontWeight = FontWeight.SemiBold
    }
}


/**
 * Resolve the palette for the active mode and accent. The accent roles come from the same
 * [ColorScheme] the Material controls use, so day/night and the appearance accent reach
 * every V2 surface instead of being stuck on the light palette.
 */
internal fun v2ColorsFor(dark: Boolean, scheme: ColorScheme): V2Colors {
    val base = if (dark) V2DarkColors else V2LightColors
    return base.copy(
        accent = scheme.primary,
        onAccent = scheme.onPrimary,
        accentSoft = scheme.primaryContainer,
    )
}

/** Accent-filled action. Every v2 surface uses this instead of a forked button palette. */
@Composable
internal fun V2PrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = V2Theme.colors()
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 42.dp),
        enabled = enabled,
        shape = RoundedCornerShape(V2Theme.Radius.small),
        color = colors.accent,
        contentColor = colors.onAccent,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            content = content,
        )
    }
}

/** Destructive filled action; uses the semantic error role, never the accent. */
@Composable
internal fun V2DangerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 42.dp),
        enabled = enabled,
        shape = RoundedCornerShape(V2Theme.Radius.small),
        color = MaterialTheme.colorScheme.error,
        contentColor = MaterialTheme.colorScheme.onError,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            content = content,
        )
    }
}

/** Secondary action: outlined, never accent-filled. */
@Composable
internal fun V2GhostButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = V2Theme.colors()
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 42.dp),
        enabled = enabled,
        shape = RoundedCornerShape(V2Theme.Radius.small),
        color = Color.Transparent,
        contentColor = colors.textSecondary,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            content = content,
        )
    }
}

/** Filter and sort chip; the selected state is the only accent-tinted chip. */
@Composable
internal fun V2Chip(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: @Composable () -> Unit,
) {
    val colors = V2Theme.colors()
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 34.dp),
        shape = RoundedCornerShape(V2Theme.Radius.chip),
        color = if (selected) colors.accentSoft else colors.chipBackground,
        contentColor = if (selected) colors.accent else colors.textSecondary,
        border = BorderStroke(1.dp, if (selected) colors.accent else colors.border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) { label() }
    }
}
