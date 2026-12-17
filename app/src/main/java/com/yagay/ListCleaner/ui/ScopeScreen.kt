package com.yagay.ListCleaner.ui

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.yagay.ListCleaner.BuildConfig
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.domain.RuntimeProtocol
import com.yagay.ListCleaner.ui.AdaptiveBackButton
import com.yagay.ListCleaner.ui.AdaptiveHorizontalDivider
import com.yagay.ListCleaner.ui.AdaptiveIcon
import com.yagay.ListCleaner.ui.AdaptiveOutlinedButton
import com.yagay.ListCleaner.ui.AdaptiveText
import com.yagay.ListCleaner.ui.ModuleStatus
import com.yagay.ListCleaner.ui.RunningTargetStatus
import com.yagay.ListCleaner.ui.WarningAmber

/**
 * LSPosed scope management surface: authorized and missing scope, detected host warnings,
 * running target generations and the explicit re-check/request actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScopeScreen(
    module: ModuleStatus,
    onRefresh: () -> Unit,
    onRequestScope: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        AdaptiveText(
                            stringResource(R.string.v2f_scope_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        AdaptiveText(
                            stringResource(R.string.v2f_scope_subtitle),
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
            GrantedScopeCard(module)
            if (module.scopeKnown && module.missingScope.isNotEmpty()) {
                PartialScopeWarningCard(module.missingScope.size)
            }
            RecommendedScopeCard(module)
            RunningTargetsCard(module.runningTargets)
            if (module.detection.warnings.isNotEmpty()) {
                DetectionWarningsCard(module.detection.warnings)
            }
            ScopeActionsCard(
                module = module,
                onRefresh = onRefresh,
                onRequestScope = onRequestScope
            )
        }
    }
}

@Composable
private fun GrantedScopeCard(module: ModuleStatus) {
    V2cCard {
        V2cSectionTitle(stringResource(R.string.v2f_scope_granted_section))
        when {
            !module.scopeKnown -> AdaptiveText(
                stringResource(R.string.v2f_scope_grant_unknown),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            module.grantedScope.isEmpty() -> AdaptiveText(
                stringResource(R.string.v2f_scope_none_granted),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            else -> V2CollapsibleGroup(
                key = "scope-granted",
                title = stringResource(R.string.v2f_scope_granted_expand),
                count = module.grantedScope.size,
            ) {
                module.grantedScope.sorted().forEach { packageName ->
                    AdaptiveText(packageName, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun PartialScopeWarningCard(missingCount: Int) {
    V2cCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                stringResource(R.string.v2f_scope_partial_warning, missingCount),
                style = MaterialTheme.typography.bodySmall,
                color = V2Theme.colors().statusWarning
            )
        }
    }
}

@Composable
private fun RecommendedScopeCard(module: ModuleStatus) {
    val recommended = module.detection.recommended.sorted()
    val manualHosts = module.detection.hosts
        .filter { it.requiresManualScope }
        .sortedBy { it.packageName }
    val hasAndroidOrSystemHost = module.detection.hosts.any {
        it.packageName == "android" || it.packageName == "system"
    }
    V2cCard {
        V2cSectionTitle(stringResource(R.string.v2f_scope_recommended_section))
        if (recommended.isEmpty()) {
            AdaptiveText(
                stringResource(R.string.v2f_scope_no_recommended_host),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            V2CollapsibleGroup(
                key = "scope-recommended",
                title = stringResource(R.string.v2f_scope_recommended_expand),
                count = recommended.size,
            ) {
                recommended.forEach { packageName ->
                    AdaptiveText(packageName, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        if (module.scopeKnown) {
            if (module.missingScope.isEmpty()) {
                if (recommended.isNotEmpty()) {
                    AdaptiveText(
                        stringResource(R.string.v2f_scope_all_granted),
                        style = MaterialTheme.typography.bodySmall,
                        color = V2Theme.colors().statusOk
                    )
                }
            } else {
                AdaptiveHorizontalDivider()
                V2cSectionTitle(stringResource(R.string.v2f_scope_missing_section))
                V2CollapsibleGroup(
                    key = "scope-missing",
                    title = stringResource(R.string.v2f_scope_missing_section),
                    count = module.missingScope.size,
                    initiallyExpanded = true,
                ) {
                    module.missingScope.sorted().forEach { packageName ->
                        AdaptiveText(
                            packageName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = V2Theme.colors().statusWarning
                        )
                    }
                }
                AdaptiveText(
                    stringResource(R.string.v2f_scope_missing_hint, module.missingScope.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            AdaptiveText(
                stringResource(R.string.v2f_scope_missing_unknown),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        manualHosts.forEach { host ->
            AdaptiveHorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs)
            ) {
                AdaptiveIcon(
                    Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    modifier = Modifier.size(V2Theme.Sizes.iconSize),
                    tint = V2Theme.colors().statusWarning
                )
                AdaptiveText(
                    stringResource(
                        R.string.v2f_scope_manual_host_warning,
                        host.packageName,
                        host.processName
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = V2Theme.colors().statusWarning,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (hasAndroidOrSystemHost) {
            AdaptiveHorizontalDivider()
            AdaptiveText(
                stringResource(R.string.v2f_scope_android_system_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RunningTargetsCard(targets: List<RunningTargetStatus>) {
    V2cCard {
        V2cSectionTitle(stringResource(R.string.v2f_scope_running_section))
        if (targets.isEmpty()) {
            AdaptiveText(
                stringResource(R.string.v2f_scope_no_running_targets),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            targets.forEach { target ->
                val status = targetRuntimeStatus(
                    target.state,
                    target.version,
                    BuildConfig.HOOK_COMPAT_VERSION_CODE.toLong(),
                    BuildConfig.VERSION_CODE.toLong()
                )
                val stateLabel = targetStateLabel(status)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs)
                ) {
                    V2cStatusDot(targetStateColor(status))
                    Column(Modifier.weight(1f)) {
                        AdaptiveText(
                            target.processName,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        AdaptiveText(
                            stringResource(
                                R.string.v2f_scope_target_details,
                                stateLabel,
                                target.version
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetectionWarningsCard(warnings: List<String>) {
    V2cCard {
        V2cSectionTitle(stringResource(R.string.v2f_scope_warnings_section))
        warnings.forEach { warning ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs)
            ) {
                AdaptiveIcon(
                    Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    modifier = Modifier.size(V2Theme.Sizes.iconSize),
                    tint = MaterialTheme.colorScheme.error
                )
                AdaptiveText(
                    warning,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ScopeActionsCard(
    module: ModuleStatus,
    onRefresh: () -> Unit,
    onRequestScope: () -> Unit,
) {
    val canRequest = module.connected &&
        module.scopeKnown &&
        !module.requesting &&
        module.missingScope.isNotEmpty()
    val requestLabel = when {
        module.requesting -> stringResource(R.string.v2f_scope_requesting)
        !module.connected -> stringResource(R.string.v2f_scope_not_connected)
        !module.scopeKnown -> stringResource(R.string.v2f_scope_scope_unknown)
        module.detection.recommended.isEmpty() -> stringResource(R.string.v2f_scope_no_recommended)
        module.missingScope.isEmpty() -> stringResource(R.string.v2f_scope_recommended_granted)
        else -> stringResource(R.string.v2f_scope_request_missing, module.missingScope.size)
    }
    V2cCard {
        V2cSectionTitle(stringResource(R.string.v2f_scope_actions_section))
        AdaptiveOutlinedButton(
            onClick = onRefresh,
            modifier = Modifier.fillMaxWidth(),
            enabled = !module.requesting
        ) {
            AdaptiveIcon(
                Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(V2Theme.Sizes.iconSize),
                tint = V2Theme.colors().textSecondary
            )
            AdaptiveText(
                stringResource(R.string.v2f_scope_recheck),
                modifier = Modifier.padding(start = V2Theme.Spacing.xs),
                fontSize = V2Theme.Type.body,
                color = V2Theme.colors().textSecondary
            )
        }
        RequestScopeButton(
            label = requestLabel,
            enabled = canRequest,
            onClick = onRequestScope
        )
        if (module.requesting) {
            AdaptiveText(
                stringResource(R.string.v2f_scope_requesting_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        module.error?.let { error ->
            AdaptiveText(
                error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
            AdaptiveText(
                stringResource(R.string.v2f_scope_request_failed),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        module.message?.let { message ->
            AdaptiveText(
                message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RequestScopeButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = V2Theme.colors()
    if (enabled) {
        V2PrimaryButton(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            AdaptiveText(
                label,
                fontSize = V2Theme.Type.body,
                fontWeight = V2Theme.Type.emphasisWeight,
                color = colors.onAccent
            )
        }
    } else {
        V2GhostButton(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            enabled = false
        ) {
            AdaptiveText(
                label,
                fontSize = V2Theme.Type.body,
                color = colors.textSecondary
            )
        }
    }
}

/**
 * User-facing state of one running target. The libxposed state alone is not a verdict: STALE only
 * means the manager APK changed, so it stays [COMPATIBLE] while the loaded hook generation is
 * still within the compatible range. Only a target outside that range needs a reload.
 */
internal enum class TargetRuntimeStatus {
    COMPATIBLE,
    OUTDATED,
    RELOADING,
    FAILED,
    UNKNOWN
}

/**
 * Maps a running target onto [TargetRuntimeStatus] with the same compatibility rule the runtime
 * uses ([RuntimeProtocol.hookCompatible]), so the screen never reports a working hook as failed.
 */
internal fun targetRuntimeStatus(
    state: String,
    loadedVersion: Long,
    requiredHookVersion: Long,
    installedVersion: Long
): TargetRuntimeStatus = when (state) {
    "UP_TO_DATE",
    "STALE" -> if (
        RuntimeProtocol.hookCompatible(state, loadedVersion, requiredHookVersion, installedVersion)
    ) {
        TargetRuntimeStatus.COMPATIBLE
    } else {
        TargetRuntimeStatus.OUTDATED
    }

    "RELOADING" -> TargetRuntimeStatus.RELOADING
    "FAILED" -> TargetRuntimeStatus.FAILED
    else -> TargetRuntimeStatus.UNKNOWN
}

@Composable
private fun targetStateLabel(status: TargetRuntimeStatus): String = when (status) {
    TargetRuntimeStatus.COMPATIBLE -> stringResource(R.string.v2f_scope_target_compatible)
    TargetRuntimeStatus.OUTDATED -> stringResource(R.string.v2f_scope_target_outdated)
    TargetRuntimeStatus.RELOADING -> stringResource(R.string.v2f_scope_target_reloading)
    TargetRuntimeStatus.FAILED -> stringResource(R.string.v2f_scope_target_failed)
    TargetRuntimeStatus.UNKNOWN -> stringResource(R.string.v2f_scope_target_unknown)
}

@Composable
private fun targetStateColor(status: TargetRuntimeStatus): Color = when (status) {
    TargetRuntimeStatus.COMPATIBLE -> V2Theme.colors().statusOk
    TargetRuntimeStatus.RELOADING -> MaterialTheme.colorScheme.primary
    TargetRuntimeStatus.FAILED -> MaterialTheme.colorScheme.error
    TargetRuntimeStatus.OUTDATED,
    TargetRuntimeStatus.UNKNOWN -> V2Theme.colors().statusWarning
}
