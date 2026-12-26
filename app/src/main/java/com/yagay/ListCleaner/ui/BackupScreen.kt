package com.yagay.ListCleaner.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.data.BackupTooLargeException
import com.yagay.ListCleaner.data.SpaceBackupInspection
import com.yagay.ListCleaner.data.readBackupText
import com.yagay.ListCleaner.data.UserSpace
import com.yagay.ListCleaner.ui.AdaptiveBackButton
import com.yagay.ListCleaner.ui.AdaptiveCheckbox
import com.yagay.ListCleaner.ui.AdaptiveCircularProgressIndicator
import com.yagay.ListCleaner.ui.AdaptiveHorizontalDivider
import com.yagay.ListCleaner.ui.AdaptiveSwitch
import com.yagay.ListCleaner.ui.AdaptiveText
import com.yagay.ListCleaner.ui.AdaptiveTextButton
import com.yagay.ListCleaner.ui.MaterialFullScreenDialog
import com.yagay.ListCleaner.ui.defaultSpaceImportMapping
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Cross-space JSON backup. Export reports the chosen spaces and Root-reference option to
 * [onExport]. Import reads the picked file, asks [onInspect] for the archive inspection
 * (which also lets the host retain the content for [onImport]) and builds the source-to-
 * target mapping preview with [defaultSpaceImportMapping].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupScreen(
    selectedSpace: Int,
    spaces: List<UserSpace>,
    onExport: (Set<Int>, Boolean) -> Unit,
    onInspect: (String) -> SpaceBackupInspection,
    onImport: (Map<Int, Int>) -> Unit,
    onBack: () -> Unit,
    canUndo: Boolean = false,
    onUndo: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    var exportIds by remember { mutableStateOf(listOf(selectedSpace)) }
    var includeRoot by remember { mutableStateOf(true) }
    var inspection by remember { mutableStateOf<SpaceBackupInspection?>(null) }
    var mapping by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var targetSource by remember { mutableStateOf<Int?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val selectedExport = exportIds.filter { id -> spaces.any { it.userId == id } }.toSet()

    val openBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            busy = true
            error = null
            val readFailed = resources.getString(R.string.backup_read_failed)
            val tooLarge = resources.getString(R.string.backup_too_large)
            scope.launch {
                val outcome = runCatching {
                    withContext(Dispatchers.IO) { readBackupText(context, uri) }
                }
                outcome.fold(
                    onSuccess = { content ->
                        runCatching { onInspect(content) }.fold(
                            onSuccess = { found ->
                                inspection = found
                                mapping = defaultSpaceImportMapping(found, selectedSpace)
                            },
                            onFailure = {
                                inspection = null
                                mapping = emptyMap()
                                error = readFailed
                            },
                        )
                    },
                    onFailure = { failure ->
                        inspection = null
                        mapping = emptyMap()
                        error = if (failure is BackupTooLargeException) tooLarge else readFailed
                    },
                )
                busy = false
            }
        }
    }

    val found = inspection
    val duplicateTargets = mapping.values.size != mapping.values.distinct().size
    targetSource?.let { source ->
        val preview = found?.spaces?.firstOrNull { it.sourceUserId == source }
        TargetPickerDialog(
            sourceName = preview?.sourceName ?: stringResource(R.string.space_user_title, source),
            spaces = spaces,
            currentTarget = mapping[source],
            onPick = { target ->
                mapping = if (target == null) mapping - source else mapping + (source to target)
                targetSource = null
            },
            onDismiss = { targetSource = null },
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        AdaptiveText(
                            stringResource(R.string.v2c_drawer_item_backup_title),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        AdaptiveText(
                            stringResource(R.string.v2d_backup_subtitle),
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
                .padding(V2Theme.Spacing.md),
            verticalArrangement = Arrangement.spacedBy(V2Theme.Spacing.sm),
        ) {
            V2cCard {
                V2cSectionTitle(stringResource(R.string.v2d_backup_export_section))
                AdaptiveText(
                    stringResource(R.string.backup_spaces_export_help),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                spaces.forEach { space ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = V2Theme.minTouchTarget),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
                    ) {
                        AdaptiveCheckbox(
                            checked = space.userId in selectedExport,
                            onCheckedChange = { checked ->
                                exportIds = if (checked) (exportIds + space.userId).distinct()
                                else exportIds - space.userId
                            },
                        )
                        AdaptiveText(
                            stringResource(
                                R.string.backup_spaces_space_label,
                                space.title,
                                space.userId,
                            ),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                AdaptiveHorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
                ) {
                    AdaptiveText(
                        stringResource(R.string.lc_backup_include_root_reference),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    AdaptiveSwitch(
                        checked = includeRoot,
                        onCheckedChange = { includeRoot = it },
                    )
                }
                val colors = V2Theme.colors()
                V2PrimaryButton(
                    onClick = { onExport(selectedExport, includeRoot) },
                    enabled = selectedExport.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AdaptiveText(
                        text = stringResource(R.string.v2d_backup_export_action),
                        fontSize = V2Theme.Type.caption,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                        color = colors.onAccent,
                    )
                }
            }

            V2cCard {
                V2cSectionTitle(stringResource(R.string.v2d_backup_import_section))
                V2GhostButton(
                    onClick = {
                        error = null
                        openBackup.launch(arrayOf("*/*"))
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AdaptiveText(
                        text = stringResource(R.string.v2d_backup_import_action),
                        fontSize = V2Theme.Type.caption,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (busy) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
                    ) {
                        AdaptiveCircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                        )
                        AdaptiveText(
                            stringResource(R.string.v2d_backup_busy),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                error?.let { message ->
                    AdaptiveText(
                        message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                if (found != null) {
                    AdaptiveHorizontalDivider()
                    AdaptiveText(
                        stringResource(R.string.backup_spaces_import_title),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    AdaptiveText(
                        stringResource(
                            R.string.v2d_backup_inspection_summary,
                            found.version,
                            found.spaces.size,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    if (found.legacySingleSpace) {
                        AdaptiveText(
                            stringResource(R.string.backup_spaces_legacy_source),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    AdaptiveText(
                        stringResource(R.string.backup_spaces_import_help),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    found.spaces.forEach { preview ->
                        val target = mapping[preview.sourceUserId]
                        val targetSpace = target?.let { id -> spaces.firstOrNull { it.userId == id } }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            AdaptiveText(
                                stringResource(
                                    R.string.backup_spaces_source_label,
                                    preview.sourceName,
                                    preview.sourceUserId,
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            AdaptiveText(
                                stringResource(
                                    R.string.backup_spaces_rule_counts,
                                    preview.rules,
                                    preview.rootDisabledRecords,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            AdaptiveTextButton(
                                onClick = { targetSource = preview.sourceUserId },
                            ) {
                                AdaptiveText(
                                    if (targetSpace != null) {
                                        stringResource(
                                            R.string.v2d_backup_target_selected,
                                            stringResource(
                                                R.string.backup_spaces_space_label,
                                                targetSpace.title,
                                                targetSpace.userId,
                                            ),
                                        )
                                    } else {
                                        stringResource(R.string.backup_spaces_skip)
                                    }
                                )
                            }
                        }
                        AdaptiveHorizontalDivider()
                    }
                    if (duplicateTargets) {
                        AdaptiveText(
                            stringResource(R.string.v2d_backup_mapping_invalid),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    AdaptiveText(
                        stringResource(R.string.backup_spaces_import_warning),
                        style = MaterialTheme.typography.bodySmall,
                        color = V2Theme.colors().statusWarning,
                    )
                    V2PrimaryButton(
                        onClick = { onImport(mapping) },
                        enabled = mapping.isNotEmpty() && !duplicateTargets,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        AdaptiveText(
                            text = stringResource(R.string.backup_spaces_import_count, mapping.size),
                            fontSize = V2Theme.Type.caption,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                            color = V2Theme.colors().onAccent,
                        )
                    }
                }
            }

            if (canUndo) {
                onUndo?.let { undo ->
                    V2cCard {
                        AdaptiveText(
                            stringResource(R.string.v2d_backup_undo_available),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        AdaptiveTextButton(onClick = undo) {
                            AdaptiveText(stringResource(R.string.backup_undo))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TargetPickerDialog(
    sourceName: String,
    spaces: List<UserSpace>,
    currentTarget: Int?,
    onPick: (Int?) -> Unit,
    onDismiss: () -> Unit,
) {
    MaterialFullScreenDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                AdaptiveText(stringResource(R.string.backup_spaces_choose_target))
                AdaptiveText(
                    sourceName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(vertical = V2Theme.Spacing.xs),
        ) {
            item(key = "skip") {
                Surface(
                    onClick = { onPick(null) },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    AdaptiveText(
                        stringResource(R.string.backup_spaces_skip),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = V2Theme.Sizes.rowHeight)
                            .padding(
                                horizontal = V2Theme.Spacing.md,
                                vertical = V2Theme.Spacing.xs,
                            ),
                        style = if (currentTarget == null) MaterialTheme.typography.titleSmall
                        else MaterialTheme.typography.bodyLarge,
                        color = if (currentTarget == null) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface,
                    )
                }
                AdaptiveHorizontalDivider(
                    modifier = Modifier.padding(horizontal = V2Theme.Spacing.md)
                )
            }
            items(spaces, key = { it.userId }) { space ->
                Surface(
                    onClick = { onPick(space.userId) },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    AdaptiveText(
                        stringResource(
                            R.string.backup_spaces_space_label,
                            space.title,
                            space.userId,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = V2Theme.Sizes.rowHeight)
                            .padding(
                                horizontal = V2Theme.Spacing.md,
                                vertical = V2Theme.Spacing.xs,
                            ),
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                AdaptiveHorizontalDivider(
                    modifier = Modifier.padding(horizontal = V2Theme.Spacing.md)
                )
            }
        }
    }
}
