package com.yagay.ListCleaner.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.ui.AdaptiveAlertDialog
import com.yagay.ListCleaner.ui.AdaptiveBackButton
import com.yagay.ListCleaner.ui.AdaptiveText
import com.yagay.ListCleaner.ui.AdaptiveTextButton
import com.yagay.ListCleaner.ui.UiAppearanceStore
import com.yagay.ListCleaner.ui.UiColorMode
import com.yagay.ListCleaner.ui.UiFilter
import com.yagay.ListCleaner.ui.UiPreferences
import com.yagay.ListCleaner.ui.UiPreferencesRuntime
import com.yagay.ListCleaner.ui.UiPreferencesStore
import com.yagay.ListCleaner.ui.UiProactiveScanMode
import com.yagay.ListCleaner.ui.UiScanMode

private fun scanModeLabelRes(mode: UiScanMode): Int = when (mode) {
    UiScanMode.SMART -> R.string.settings_scan_smart
    UiScanMode.MANUAL -> R.string.settings_scan_manual
    UiScanMode.EVERY_ENTRY -> R.string.settings_scan_always
}

private fun proactiveModeLabelRes(mode: UiProactiveScanMode): Int = when (mode) {
    UiProactiveScanMode.ON_SCAN -> R.string.lc_proactive_mode_on_scan
    UiProactiveScanMode.MANUAL_ONLY -> R.string.lc_proactive_mode_manual
    UiProactiveScanMode.OFF -> R.string.lc_proactive_mode_off
}

private fun filterLabelRes(filter: UiFilter): Int = when (filter) {
    UiFilter.ALL -> R.string.settings_filter_all
    UiFilter.HIDE_SELECTED -> R.string.settings_filter_unselected
    UiFilter.SHOW_SELECTED -> R.string.settings_filter_selected
    UiFilter.LOCKED -> R.string.settings_filter_locked
}


/**
 * Scan and list defaults: how often component discovery runs and what the list looks like
 * when it first opens. Writes never touch rules, locks or priority ordering.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsScreen(
    onBack: () -> Unit,
    onScanNow: () -> Unit = {},
    onResetAppearance: () -> Unit = {},
) {
    val context = LocalContext.current
    val prefs = UiPreferencesRuntime.current
    var showResetDialog by remember { mutableStateOf(false) }

    fun update(change: (UiPreferences) -> UiPreferences) {
        UiPreferencesStore.write(context, change(UiPreferencesRuntime.current))
    }

    if (showResetDialog) {
        AdaptiveAlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = {
                V2DialogHeader(
                    icon = Icons.Rounded.Refresh,
                    tone = V2DialogTone.ACCENT,
                    title = stringResource(R.string.settings_reset_title),
                    subtitle = stringResource(R.string.settings_reset_description),
                )
            },
            confirmButton = {
                V2DialogFooter(
                    dismissLabel = stringResource(R.string.common_cancel),
                    onDismiss = { showResetDialog = false },
                    confirmLabel = stringResource(R.string.common_ok),
                    onConfirm = {
                        showResetDialog = false
                        UiPreferencesStore.reset(context)
                        UiAppearanceStore.writeColorMode(context, UiColorMode.SYSTEM)
                        onResetAppearance()
                    },
                )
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
                            stringResource(R.string.v2c_drawer_item_settings_title),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        AdaptiveText(
                            stringResource(R.string.v2d_settings_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = { AdaptiveBackButton(onClick = onBack) },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = V2Theme.Spacing.md, vertical = V2Theme.Spacing.xs),
            verticalArrangement = Arrangement.spacedBy(V2Theme.Spacing.sm),
        ) {
            V2cCard {
                V2cSectionTitle(stringResource(R.string.settings_scan_mode))
                OptionChips(
                    options = UiScanMode.entries,
                    selected = prefs.scanMode,
                    labelRes = ::scanModeLabelRes,
                    onSelect = { mode -> update { it.copy(scanMode = mode) } },
                )
                AdaptiveText(
                    stringResource(R.string.settings_scan_help),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            V2cCard {
                V2cSectionTitle(stringResource(R.string.lc_proactive_scan_title))
                OptionChips(
                    options = UiProactiveScanMode.entries,
                    selected = prefs.proactiveScanMode,
                    labelRes = ::proactiveModeLabelRes,
                    onSelect = { mode -> update { it.copy(proactiveScanMode = mode) } },
                )
                AdaptiveSwitchRow(
                    title = stringResource(R.string.lc_proactive_direct_share),
                    checked = prefs.proactiveDirectShare,
                    onCheckedChange = { on -> update { it.copy(proactiveDirectShare = on) } },
                )
                AdaptiveSwitchRow(
                    title = stringResource(R.string.lc_proactive_shortcuts),
                    checked = prefs.proactiveShortcutItems,
                    onCheckedChange = { on -> update { it.copy(proactiveShortcutItems = on) } },
                )
                AdaptiveSwitchRow(
                    title = stringResource(R.string.lc_app_link_enrichment),
                    checked = prefs.appLinkEnrichment,
                    onCheckedChange = { on -> update { it.copy(appLinkEnrichment = on) } },
                )
                V2PrimaryButton(
                    onClick = onScanNow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AdaptiveText(stringResource(R.string.lc_scan_all_now))
                }
            }

            V2cCard {
                V2cSectionTitle(stringResource(R.string.settings_defaults_help))
                OptionChips(
                    options = UiFilter.entries,
                    selected = prefs.defaultFilter,
                    labelRes = ::filterLabelRes,
                    onSelect = { filter -> update { it.copy(defaultFilter = filter) } },
                )
                AdaptiveSwitchRow(
                    title = stringResource(R.string.settings_remember_filters),
                    checked = prefs.rememberFilters,
                    onCheckedChange = { on -> update { it.copy(rememberFilters = on) } },
                )
            }

            V2cCard {
                V2cSectionTitle(stringResource(R.string.settings_reset_title))
                AdaptiveText(
                    stringResource(R.string.settings_reset_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                V2GhostButton(
                    onClick = { showResetDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AdaptiveText(
                        text = stringResource(R.string.settings_reset_title),
                        fontSize = V2Theme.Type.caption,
                        color = V2Theme.colors().textPrimary,
                    )
                }
            }
        }
    }
}
