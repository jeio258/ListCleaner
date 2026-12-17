package com.yagay.ListCleaner.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.ui.AdaptiveBackButton
import com.yagay.ListCleaner.ui.AdaptiveFilterChip
import com.yagay.ListCleaner.ui.AdaptiveOutlinedTextField
import com.yagay.ListCleaner.ui.AdaptiveSwitch
import com.yagay.ListCleaner.ui.AdaptiveText
import com.yagay.ListCleaner.ui.UiAccent
import com.yagay.ListCleaner.ui.UiAppearanceStore
import com.yagay.ListCleaner.ui.UiColorMode
import com.yagay.ListCleaner.ui.UiDensity
import com.yagay.ListCleaner.ui.UiPreferencesRuntime
import com.yagay.ListCleaner.ui.UiPreferencesStore
import com.yagay.ListCleaner.ui.isHexColor

private fun colorModeLabelRes(mode: UiColorMode): Int = when (mode) {
    UiColorMode.SYSTEM -> R.string.ui_color_mode_system
    UiColorMode.LIGHT -> R.string.ui_color_mode_light
    UiColorMode.DARK -> R.string.ui_color_mode_dark
}

private fun accentLabelRes(accent: UiAccent): Int = when (accent) {
    UiAccent.DYNAMIC -> R.string.settings_color_dynamic
    UiAccent.BLUE -> R.string.settings_color_blue
    UiAccent.GREEN -> R.string.settings_color_green
    UiAccent.PURPLE -> R.string.settings_color_purple
    UiAccent.CUSTOM -> R.string.settings_color_custom
}

private fun densityLabelRes(density: UiDensity): Int = when (density) {
    UiDensity.COMPACT -> R.string.settings_density_compact
    UiDensity.STANDARD -> R.string.settings_density_standard
    UiDensity.COMFORTABLE -> R.string.settings_density_comfortable
}

/**
 * Appearance only: colour mode, accent, density and list display. Writes never touch
 * rules, locks or priority ordering; [onColorModeChange] lets the host update the live
 * system bars and theme immediately, while the choice is persisted either way.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AppearanceScreen(
    onBack: () -> Unit,
    onColorModeChange: (UiColorMode) -> Unit = {},
) {
    val context = LocalContext.current
    val prefs = UiPreferencesRuntime.current
    var colorMode by remember { mutableStateOf(UiAppearanceStore.readColorMode(context)) }
    var hexText by remember(prefs.customAccentHex) { mutableStateOf(prefs.customAccentHex) }
    val hexValid = isHexColor(hexText)

    fun updatePrefs(change: (com.yagay.ListCleaner.ui.UiPreferences) -> com.yagay.ListCleaner.ui.UiPreferences) {
        UiPreferencesStore.write(context, change(UiPreferencesRuntime.current))
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        AdaptiveText(
                            stringResource(R.string.v2c_drawer_item_appearance_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        AdaptiveText(
                            stringResource(R.string.v2d_appearance_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = { AdaptiveBackButton(onClick = onBack) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(V2Theme.Spacing.md),
            verticalArrangement = Arrangement.spacedBy(V2Theme.Spacing.sm)
        ) {
            V2cCard {
                V2cSectionTitle(stringResource(R.string.ui_color_mode_title))
                OptionChips(
                    options = UiColorMode.entries,
                    selected = colorMode,
                    labelRes = ::colorModeLabelRes,
                    onSelect = { mode ->
                        UiAppearanceStore.writeColorMode(context, mode)
                        colorMode = mode
                        onColorModeChange(mode)
                    },
                )
                AdaptiveText(
                    stringResource(R.string.ui_color_mode_help),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            V2cCard {
                V2cSectionTitle(stringResource(R.string.settings_theme_color))
                OptionChips(
                    options = UiAccent.entries,
                    selected = prefs.accent,
                    labelRes = ::accentLabelRes,
                    onSelect = { accent -> updatePrefs { it.copy(accent = accent) } },
                )
                if (prefs.accent == UiAccent.CUSTOM) {
                    AdaptiveOutlinedTextField(
                        value = hexText,
                        onValueChange = { input ->
                            hexText = input
                            if (isHexColor(input)) {
                                updatePrefs { it.copy(customAccentHex = input) }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = hexText.isNotEmpty() && !hexValid,
                        label = { AdaptiveText(stringResource(R.string.settings_custom_color_hex)) },
                        supportingText = {
                            AdaptiveText(
                                stringResource(
                                    if (hexText.isNotEmpty() && !hexValid) R.string.v2d_appearance_hex_invalid
                                    else R.string.settings_custom_color_hint
                                )
                            )
                        },
                    )
                }
            }

            V2cCard {
                V2cSectionTitle(stringResource(R.string.settings_density))
                OptionChips(
                    options = UiDensity.entries,
                    selected = prefs.density,
                    labelRes = ::densityLabelRes,
                    onSelect = { density -> updatePrefs { it.copy(density = density) } },
                )
            }

            V2cCard {
                V2cSectionTitle(stringResource(R.string.v2d_appearance_list_section))
                ToggleRow(
                    title = stringResource(R.string.v2d_appearance_show_icons),
                    checked = prefs.showAppIcons,
                    onCheckedChange = { show -> updatePrefs { it.copy(showAppIcons = show) } },
                )
                ToggleRow(
                    title = stringResource(R.string.v2d_appearance_show_packages),
                    checked = prefs.showPackageNames,
                    onCheckedChange = { show -> updatePrefs { it.copy(showPackageNames = show) } },
                )
            }
        }
    }
}

@Composable
internal fun <T> OptionChips(
    options: List<T>,
    selected: T,
    labelRes: (T) -> Int,
    onSelect: (T) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
    ) {
        options.forEach { option ->
            AdaptiveFilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                label = { AdaptiveText(stringResource(labelRes(option))) },
            )
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = V2Theme.Sizes.rowHeight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
    ) {
        AdaptiveText(
            title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
        )
        AdaptiveSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
