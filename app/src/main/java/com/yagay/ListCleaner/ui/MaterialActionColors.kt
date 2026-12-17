package com.yagay.ListCleaner.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.dp
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.SwitchDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable

/**
 * Compatibility adapters intentionally delegate to native Material 3 colors.
 * Never override an indicator, disabled color or selected chip palette here.
 */
/** Single semantic palette for interactive controls. Change these values for a future theme. */
internal object UiColorRoles {
    val keys = setOf("buttonBackground", "buttonText", "buttonOutline",
        "selectedBackground", "selectedText", "categoryBackground",
        "filterBackground", "navigationBackground", "navigationText")
    @Composable
    fun resolve(key: String, default: Color): Color {
        val effectiveKey = if (LocalListCleanerDarkTheme.current) "dark_$key" else key
        val hex = UiPreferencesRuntime.current.colorOverrides[effectiveKey] ?: return default
        return androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor(hex))
    }
}

/**
 * Unified flat surfaces across existing screens. These are paint-only tokens:
 * callers retain their shape bounds, padding, position and click behaviour.
 */
internal object MaterialFlatPalette {
    // Unselected list and settings rows blend into the page; selected controls
    // retain the current Material theme highlight.
    @Composable fun surface(): Color = MaterialTheme.colorScheme.surface
    @Composable fun outline(): Color = MaterialTheme.colorScheme.outlineVariant.copy(
        alpha = if (LocalListCleanerDarkTheme.current) 0.42f else 0.30f
    )
}

internal object MaterialSelectionPalette {
    @Composable fun background(): Color = UiColorRoles.resolve("buttonBackground", MaterialTheme.colorScheme.surface)
    @Composable fun outline(): Color = UiColorRoles.resolve("buttonOutline", MaterialTheme.colorScheme.outline)
    @Composable fun text(): Color = UiColorRoles.resolve("buttonText", MaterialTheme.colorScheme.onSurfaceVariant)
    @Composable fun activeBackground(): Color = UiColorRoles.resolve("selectedBackground", MaterialTheme.colorScheme.secondaryContainer)
    @Composable fun title(): Color = MaterialTheme.colorScheme.onSurface
    @Composable fun categoryBackground(): Color = UiColorRoles.resolve("categoryBackground", background())
    @Composable fun filterBackground(): Color = UiColorRoles.resolve("filterBackground", background())
    @Composable fun navigationBackground(): Color = UiColorRoles.resolve("navigationBackground", activeBackground())
    @Composable fun navigationText(): Color = UiColorRoles.resolve("navigationText", MaterialTheme.colorScheme.primary)
}

internal object MaterialActionColors {
    @Composable fun filled() = ButtonDefaults.buttonColors()
    @Composable fun outlined() = ButtonDefaults.outlinedButtonColors()
    // Destructive actions use the semantic error palette, never an unrelated accent.
    @Composable fun dangerOutlined() = ButtonDefaults.outlinedButtonColors(
        contentColor = MaterialTheme.colorScheme.error
    )
    @Composable fun dangerOutlinedBorder() = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
    @Composable fun outlinedBorder(enabled: Boolean) = ButtonDefaults.outlinedButtonBorder(enabled)
    @Composable fun text() = ButtonDefaults.textButtonColors()
    @Composable fun icon() = IconButtonDefaults.iconButtonColors()
    /** Theme-driven, low-contrast inactive controls on continuous flat rows. */
    @Composable fun switch() = SwitchDefaults.colors(
        checkedTrackColor = MaterialTheme.colorScheme.primary,
        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
        checkedBorderColor = MaterialTheme.colorScheme.primary,
        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
        uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
        uncheckedBorderColor = MaterialTheme.colorScheme.outline
    )
    @Composable fun navigation() = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialSelectionPalette.navigationText(),
        selectedTextColor = MaterialSelectionPalette.navigationText(),
        indicatorColor = Color.Transparent,
        unselectedIconColor = MaterialSelectionPalette.text(),
        unselectedTextColor = MaterialSelectionPalette.text()
    )

}
