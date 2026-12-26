package com.yagay.ListCleaner.ui

import com.yagay.ListCleaner.BuildConfig
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.ui.AdaptiveBackButton
import com.yagay.ListCleaner.ui.AdaptiveCircularProgressIndicator
import com.yagay.ListCleaner.ui.AdaptiveHorizontalDivider
import com.yagay.ListCleaner.ui.AdaptiveIcon
import com.yagay.ListCleaner.ui.AdaptiveSwitch
import com.yagay.ListCleaner.ui.AdaptiveText
import com.yagay.ListCleaner.ui.AdaptiveTextButton
import com.yagay.ListCleaner.ui.WarningAmber

/**
 * Diagnostics is a global status surface, not a dimension of any one object. It answers
 * three questions in order: is the module injected, does it agree with this build, and
 * are the counters moving.
 *
 * [onExport] receives `includeFullLogs`: `false` exports the summary package, `true`
 * exports the full package with unmasked rules, targets, process information and logs.
 * [onToggleRecording] is optional; when it is null the multi-space recorder is not
 * rendered at all, so the screen never shows a control that cannot act.
 *
 * [showTechnical] folds the version detail and runtime counters; without
 * [onShowTechnicalChange] the fold control is not rendered and the details stay visible.
 * [fileCheckStatus] and [checkingFile] report an actual-file inspection, whose trigger is
 * [onInspectFile]; without any of them the file-preview card is not rendered at all.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagnosticScreen(
    moduleVersion: Int?,
    hookCompat: Int,
    injected: Boolean,
    confirmed: Boolean,
    queryHits: Long,
    visibilityHits: Long,
    orderHits: Long,
    diagnosticMode: Boolean,
    onToggleDiagnostic: (Boolean) -> Unit,
    onExport: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
    recording: Boolean = false,
    onToggleRecording: (() -> Unit)? = null,
    showTechnical: Boolean = true,
    onShowTechnicalChange: ((Boolean) -> Unit)? = null,
    fileCheckStatus: String? = null,
    checkingFile: Boolean = false,
    onInspectFile: (() -> Unit)? = null,
    onCopySummary: (() -> Unit)? = null,
) {
    val romNotice = remember { romSpecificNotice() }
    // [moduleVersion] is the version code the injected module reported, [hookCompat] the hook
    // generation it must reach. The manager APK may be newer than the loaded hook, so the range
    // check mirrors RuntimeProtocol.hookCompatible instead of demanding equality. A null version
    // means no injected target reported one yet, and the line is then not rendered at all.
    val versionMatches = moduleVersion?.let {
        it >= hookCompat && it <= BuildConfig.VERSION_CODE
    }
    val technicalChange = onShowTechnicalChange
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        AdaptiveText(
                            stringResource(R.string.v2c_diagnostic_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        AdaptiveText(
                            stringResource(R.string.v2c_diagnostic_subtitle),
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
            ModuleStatusCard(
                injected = injected,
                confirmed = confirmed,
                versionMatches = versionMatches,
                moduleVersion = moduleVersion,
                hookCompat = hookCompat,
                showTechnical = showTechnical
            )
            if (!confirmed) {
                UnconfirmedWarningCard()
            }
            if (romNotice != null) {
                V2cCard {
                    V2cSectionTitle(stringResource(R.string.v2m_rom_section))
                    AdaptiveText(
                        text = stringResource(romNotice.titleRes),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    AdaptiveText(
                        text = stringResource(romNotice.detailRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (technicalChange != null) {
                V2cCard {
                    SwitchRow(
                        title = stringResource(R.string.v2h_diagnostic_technical),
                        supportingText = stringResource(R.string.v2h_diagnostic_technical_help),
                        checked = showTechnical,
                        onCheckedChange = technicalChange
                    )
                }
            }
            if (showTechnical) {
                MetricsCard(
                    queryHits = queryHits,
                    visibilityHits = visibilityHits,
                    orderHits = orderHits
                )
            }
            ActionsCard(
                diagnosticMode = diagnosticMode,
                onToggleDiagnostic = onToggleDiagnostic,
                recording = recording,
                onToggleRecording = onToggleRecording
            )
            FileInspectionCard(
                fileCheckStatus = fileCheckStatus,
                checkingFile = checkingFile,
                onInspectFile = onInspectFile
            )
            ExportCard(onExport = onExport, onCopySummary = onCopySummary)
            AdaptiveTextButton(onClick = onRefresh) {
                AdaptiveIcon(
                    Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(V2Theme.Sizes.iconSize)
                )
                AdaptiveText(
                    stringResource(R.string.v2c_diagnostic_refresh),
                    modifier = Modifier.padding(start = V2Theme.Spacing.xs)
                )
            }
        }
    }
}

@Composable
private fun ModuleStatusCard(
    injected: Boolean,
    confirmed: Boolean,
    versionMatches: Boolean?,
    moduleVersion: Int?,
    hookCompat: Int,
    showTechnical: Boolean
) {
    V2cCard {
        V2cSectionTitle(stringResource(R.string.v2c_diagnostic_module_section))
        StatusLine(
            ok = injected,
            text = stringResource(
                if (injected) R.string.v2c_diagnostic_injected
                else R.string.v2c_diagnostic_not_injected
            )
        )
        if (versionMatches != null) {
            StatusLine(
                ok = versionMatches,
                text = stringResource(
                    if (versionMatches) R.string.v2c_diagnostic_version_match
                    else R.string.v2c_diagnostic_version_mismatch
                )
            )
        }
        if (confirmed) {
            StatusLine(
                ok = true,
                text = stringResource(R.string.v2c_diagnostic_confirmed)
            )
        }
        if (showTechnical) {
            // A missing version is reported as unknown rather than substituted with hookCompat,
            // which would print a number the module never claimed.
            AdaptiveText(
                text = if (moduleVersion != null) {
                    stringResource(
                        R.string.v2c_diagnostic_version_detail,
                        moduleVersion,
                        hookCompat
                    )
                } else {
                    stringResource(R.string.v2m_version_unknown, hookCompat)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun UnconfirmedWarningCard() {
    V2cCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs)
        ) {
            AdaptiveIcon(
                Icons.Rounded.WarningAmber,
                contentDescription = null,
                modifier = Modifier.size(V2Theme.Sizes.iconSize),
                tint = V2Theme.colors().statusWarning
            )
            AdaptiveText(
                stringResource(R.string.v2c_diagnostic_unconfirmed_title),
                style = MaterialTheme.typography.titleSmall,
                color = V2Theme.colors().statusWarning
            )
        }
        AdaptiveText(
            stringResource(R.string.v2c_diagnostic_unconfirmed_body),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun MetricsCard(queryHits: Long, visibilityHits: Long, orderHits: Long) {
    val colors = V2Theme.colors()
    V2cCard {
        V2cSectionTitle(stringResource(R.string.v2c_diagnostic_metrics_section))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MetricTile(
                value = queryHits.toString(),
                label = stringResource(R.string.v2c_diagnostic_query_hits),
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                value = visibilityHits.toString(),
                label = stringResource(R.string.v2c_diagnostic_visibility_hits),
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                value = orderHits.toString(),
                label = stringResource(R.string.v2c_diagnostic_order_hits),
                modifier = Modifier.weight(1f),
            )
        }
        // Ordering and chooser work run outside system_server, so the counters cannot
        // be read as a liveness signal on their own.
        AdaptiveText(
            stringResource(R.string.v2c_diagnostic_metrics_note),
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
    }
}

@Composable
private fun MetricTile(value: String, label: String, modifier: Modifier = Modifier) {
    val colors = V2Theme.colors()
    Column(
        modifier = modifier
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(V2Theme.Radius.small))
            .background(colors.chipBackground)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        AdaptiveText(
            text = value,
            fontSize = 17.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = colors.textPrimary,
            maxLines = 1,
        )
        AdaptiveText(
            text = label,
            fontSize = 10.sp,
            color = colors.textSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 2,
        )
    }
}

@Composable
private fun ActionsCard(
    diagnosticMode: Boolean,
    onToggleDiagnostic: (Boolean) -> Unit,
    recording: Boolean,
    onToggleRecording: (() -> Unit)?
) {
    V2cCard {
        V2cSectionTitle(stringResource(R.string.v2c_diagnostic_actions_section))
        SwitchRow(
            title = stringResource(R.string.v2c_diagnostic_mode),
            supportingText = stringResource(R.string.v2c_diagnostic_mode_help),
            checked = diagnosticMode,
            onCheckedChange = onToggleDiagnostic
        )
        // The recorder is optional: without a callback the row is not rendered at all,
        // so this screen never shows a switch that cannot act.
        if (onToggleRecording != null) {
            AdaptiveHorizontalDivider()
            SwitchRow(
                title = stringResource(R.string.v2c_diagnostic_recording),
                supportingText = stringResource(
                    if (recording) R.string.v2c_diagnostic_recording_active
                    else R.string.v2c_diagnostic_recording_idle
                ),
                checked = recording,
                activeColor = V2Theme.colors().statusRecording,
                onCheckedChange = { onToggleRecording() }
            )
            // Without this the user cannot know where the recording ends up.
            AdaptiveText(
                stringResource(R.string.v2c_diagnostic_recording_export),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * File inspection needs a real file because resolver ordering can only be confirmed by
 * opening one. [checkingFile] blocks a duplicate request while the host is inspecting.
 */
@Composable
private fun FileInspectionCard(
    fileCheckStatus: String?,
    checkingFile: Boolean,
    onInspectFile: (() -> Unit)?
) {
    if (onInspectFile == null && !checkingFile && fileCheckStatus.isNullOrBlank()) return
    val inspect = onInspectFile
    V2cCard {
        V2cSectionTitle(stringResource(R.string.v2h_diagnostic_file_section))
        AdaptiveText(
            stringResource(R.string.v2h_diagnostic_file_help),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (inspect != null) {
            AdaptiveTextButton(
                onClick = inspect,
                enabled = !checkingFile,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (checkingFile) {
                    AdaptiveCircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                }
                AdaptiveText(
                    stringResource(
                        if (checkingFile) R.string.v2h_diagnostic_file_checking
                        else R.string.v2h_diagnostic_inspect_file
                    ),
                    modifier = Modifier.padding(
                        start = if (checkingFile) V2Theme.Spacing.xs else 0.dp
                    )
                )
            }
        } else if (checkingFile) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs)
            ) {
                AdaptiveCircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )
                AdaptiveText(
                    stringResource(R.string.v2h_diagnostic_file_checking),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        if (!fileCheckStatus.isNullOrBlank()) {
            AdaptiveText(
                fileCheckStatus,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ExportCard(
    onExport: (Boolean) -> Unit,
    onCopySummary: (() -> Unit)?,
) {
    val colors = V2Theme.colors()
    V2cCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            V2GhostButton(
                onClick = { onExport(false) },
                modifier = Modifier.weight(1f),
            ) {
                AdaptiveText(
                    stringResource(R.string.v2c_diagnostic_export_summary),
                    fontSize = V2Theme.Type.caption,
                    color = colors.textPrimary,
                    maxLines = 1,
                )
            }
            V2PrimaryButton(
                onClick = { onExport(true) },
                modifier = Modifier.weight(1f),
            ) {
                AdaptiveText(
                    stringResource(R.string.v2c_diagnostic_export_full),
                    fontSize = V2Theme.Type.caption,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                    color = colors.onAccent,
                    maxLines = 1,
                )
            }
        }
        if (onCopySummary != null) {
            V2GhostButton(
                onClick = onCopySummary,
                modifier = Modifier.fillMaxWidth()
            ) {
                AdaptiveText(
                    stringResource(R.string.v2m_copy_summary),
                    fontSize = V2Theme.Type.caption,
                    color = colors.textPrimary,
                )
            }
        }
        AdaptiveText(
            stringResource(R.string.v2c_diagnostic_export_full_warning),
            style = MaterialTheme.typography.bodySmall,
            color = colors.statusWarning
        )
    }
}

@Composable
private fun StatusLine(ok: Boolean, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs)
    ) {
        V2cStatusDot(if (ok) V2Theme.colors().statusOk else MaterialTheme.colorScheme.error)
        AdaptiveText(text, style = MaterialTheme.typography.bodyMedium)
    }
}

/**
 * [activeColor] is used only while the switch is on: an active recording must read as
 * an ongoing state, not as an ordinary enabled preference.
 */
@Composable
private fun SwitchRow(
    title: String,
    supportingText: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    activeColor: Color? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs)
    ) {
        Column(Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs)
            ) {
                if (activeColor != null && checked) {
                    V2cStatusDot(activeColor)
                }
                AdaptiveText(
                    title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (activeColor != null && checked) activeColor
                        else Color.Unspecified
                )
            }
            AdaptiveText(
                supportingText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        AdaptiveSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

/**
 * A ROM is worth calling out only when the module already knows a concrete deviation for it.
 * Unknown manufacturers return null instead of a generic "your ROM may differ" banner.
 */
private data class RomNotice(val titleRes: Int, val detailRes: Int)

private fun romSpecificNotice(): RomNotice? {
    val manufacturer = android.os.Build.MANUFACTURER.orEmpty().lowercase()
    val brand = android.os.Build.BRAND.orEmpty().lowercase()
    return when {
        // The launcher's OverviewComponentObserver crashed at boot on MIUI when resolveActivity
        // returned null; the module already tolerates that, and the user should know why.
        manufacturer == "xiaomi" || brand == "xiaomi" || brand == "redmi" || brand == "poco" ->
            RomNotice(R.string.v2m_rom_miui_title, R.string.v2m_rom_miui_detail)
        // ColorOS routes the downloaded-apps page through a private fragment that only this
        // launcher command can reach.
        com.yagay.ListCleaner.ui.OplusAccessibilityDownloadedRoute
            .supportsManufacturer(manufacturer) ->
            RomNotice(R.string.v2m_rom_oplus_title, R.string.v2m_rom_oplus_detail)
        else -> null
    }
}
