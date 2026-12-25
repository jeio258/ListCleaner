package com.yagay.ListCleaner.ui

import android.app.Notification
import android.content.Context
import android.content.Intent
import android.provider.Settings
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.domain.SystemUiConfig
import com.yagay.ListCleaner.runtime.ActiveNotificationRow
import com.yagay.ListCleaner.runtime.ChannelInventory
import com.yagay.ListCleaner.runtime.NotificationCleanupController
import com.yagay.ListCleaner.runtime.NotificationScanStatus
import com.yagay.ListCleaner.ui.AdaptiveBackButton
import com.yagay.ListCleaner.ui.AdaptiveCheckbox
import com.yagay.ListCleaner.ui.AdaptiveIcon
import com.yagay.ListCleaner.ui.AdaptiveIconButton
import com.yagay.ListCleaner.ui.AdaptiveSwitch
import com.yagay.ListCleaner.ui.AdaptiveText
import kotlinx.coroutines.launch
import com.yagay.ListCleaner.ui.WarningAmber

/**
 * AOSP category keys that the shade filter actually matches, plus the fallback bucket
 * for missing or unknown categories. Must stay identical to SystemUiFilterModule.
 */
private val notificationCategoryKeys = listOf(
    Notification.CATEGORY_MESSAGE to R.string.v2e_category_message,
    Notification.CATEGORY_EMAIL to R.string.v2e_category_email,
    Notification.CATEGORY_CALL to R.string.v2e_category_call,
    Notification.CATEGORY_ALARM to R.string.v2e_category_alarm,
    Notification.CATEGORY_SERVICE to R.string.v2e_category_service,
    Notification.CATEGORY_PROGRESS to R.string.v2e_category_progress,
    Notification.CATEGORY_REMINDER to R.string.v2e_category_reminder,
    Notification.CATEGORY_EVENT to R.string.v2e_category_event,
    Notification.CATEGORY_SOCIAL to R.string.v2e_category_social,
    Notification.CATEGORY_TRANSPORT to R.string.v2e_category_transport,
    Notification.CATEGORY_PROMO to R.string.v2e_category_promo,
    Notification.CATEGORY_SYSTEM to R.string.v2e_category_system,
    "(other)" to R.string.v2e_category_other,
)

private data class NotificationChannelEntry(
    val packageName: String,
    val channelId: String,
    val label: String?,
)

private fun listenerGranted(context: Context): Boolean =
    context.packageName in NotificationManagerCompat.getEnabledListenerPackages(context)

/**
 * Notification management screen: listener permission, posted notifications grouped by
 * package, shade category/channel/app rules. It renders [filters] and writes every rule
 * change through [onChange], so the host keeps ownership of persistence.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    filters: SystemUiConfig,
    onChange: (SystemUiConfig) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val rows by NotificationCleanupController.rows.collectAsStateWithLifecycle()
    val connected by NotificationCleanupController.connected.collectAsStateWithLifecycle()
    val scan by NotificationCleanupController.scan.collectAsStateWithLifecycle()
    var granted by remember { mutableStateOf(listenerGranted(context)) }
    var selectedKeys by remember { mutableStateOf(setOf<String>()) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var channelInventories by remember { mutableStateOf<Map<String, ChannelInventory>>(emptyMap()) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) granted = listenerGranted(context)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val userId = rows.firstOrNull()?.userId ?: 0
    val activeKeys = rows.map { it.key }.toSet()
    LaunchedEffect(activeKeys) {
        selectedKeys = selectedKeys intersect activeKeys
    }

    val knownPackages = (rows.map { it.packageName } +
        filters.hiddenNotificationApps).distinct().sorted()

    LaunchedEffect(knownPackages) {
        if (knownPackages.isNotEmpty()) {
            val cached = NotificationCleanupController.cachedChannelInventories(knownPackages, userId)
            if (cached.isNotEmpty()) channelInventories = channelInventories + cached
        }
    }

    val channelEntries = buildChannelEntries(rows, channelInventories, filters)
    val groupedRows = rows.groupBy { it.packageName }.toSortedMap()
    val protectedCount = rows.count { it.protected }

    fun refresh() {
        errorMessage = null
        if (!NotificationCleanupController.rescan()) {
            statusMessage = resources.getString(R.string.v2e_refresh_failed)
            return
        }
        statusMessage = null
        if (knownPackages.isEmpty()) return
        val packages = knownPackages
        val targetUser = userId
        scope.launch {
            val scanned = NotificationCleanupController.channelsForPackages(
                packages, targetUser, context.applicationContext,
            )
            channelInventories = channelInventories + scanned
        }
    }

    fun dismissSelected() {
        val dismissed = NotificationCleanupController.dismiss(selectedKeys)
        selectedKeys = emptySet()
        statusMessage = if (dismissed > 0) {
            resources.getString(R.string.v2e_dismiss_result, dismissed)
        } else {
            resources.getString(R.string.v2e_dismiss_none)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        AdaptiveText(
                            stringResource(R.string.v2e_title),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        AdaptiveText(
                            stringResource(R.string.v2e_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = { AdaptiveBackButton(onClick = onBack) },
                actions = {
                    AdaptiveIconButton(onClick = { refresh() }) {
                        AdaptiveIcon(
                            Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.v2e_refresh_action),
                            modifier = Modifier.size(V2Theme.Sizes.iconSize),
                        )
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(V2Theme.Spacing.md),
            verticalArrangement = Arrangement.spacedBy(V2Theme.Spacing.sm),
        ) {
            if (!granted) {
                item(key = "permission") {
                    V2cCard {
                        V2cSectionTitle(stringResource(R.string.v2e_permission_title))
                        AdaptiveText(
                            stringResource(R.string.v2e_permission_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        V2PrimaryButton(
                            onClick = {
                                val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                val opened = runCatching {
                                    context.startActivity(intent)
                                }.isSuccess
                                if (!opened) {
                                    errorMessage = resources.getString(R.string.v2e_permission_failed)
                                }
                            }
                        ) {
                            AdaptiveText(stringResource(R.string.v2e_permission_action))
                        }
                    }
                }
            }
            if (granted && !connected) {
                item(key = "disconnected") {
                    V2cCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
                        ) {
                            AdaptiveIcon(
                                Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = V2Theme.colors().statusWarning,
                                modifier = Modifier.size(V2Theme.Sizes.iconSize),
                            )
                            AdaptiveText(
                                stringResource(R.string.v2e_disconnected_title),
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleSmall,
                                color = V2Theme.colors().statusWarning,
                            )
                        }
                        AdaptiveText(
                            stringResource(R.string.v2e_disconnected_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            errorMessage?.let { message ->
                item(key = "error") {
                    V2cCard {
                        AdaptiveText(
                            message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
            if (scan.status == NotificationScanStatus.FAILED) {
                item(key = "scan_failed") {
                    AdaptiveText(
                        stringResource(R.string.v2e_scan_failed),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            statusMessage?.let { message ->
                item(key = "status") {
                    V2cCard {
                        AdaptiveText(
                            message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item(key = "active") {
                V2cCard {
                    V2cSectionTitle(stringResource(R.string.v2e_active_section))
                    AdaptiveText(
                        stringResource(R.string.v2e_active_count, rows.size, protectedCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    AdaptiveText(
                        stringResource(R.string.v2e_protected_help),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (rows.isEmpty()) {
                        AdaptiveText(
                            stringResource(
                                if (!granted || !connected) R.string.v2e_active_empty_disconnected
                                else R.string.v2e_active_empty
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        groupedRows.forEach { (packageName, packageRows) ->
                            V2CollapsibleGroup(
                                key = "active:$packageName",
                                title = packageName,
                                count = packageRows.size,
                            ) {
                            packageRows.forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                        .heightIn(min = V2Theme.minTouchTarget),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
                                ) {
                                    AdaptiveCheckbox(
                                        checked = row.key in selectedKeys,
                                        onCheckedChange = { checked ->
                                            selectedKeys = if (checked) selectedKeys + row.key
                                            else selectedKeys - row.key
                                        },
                                        enabled = !row.protected,
                                    )
                                    Column(Modifier.weight(1f)) {
                                        AdaptiveText(
                                            row.channelId,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        AdaptiveText(
                                            stringResource(
                                                R.string.v2e_row_meta,
                                                row.category ?: stringResource(R.string.v2e_category_other),
                                                row.userId,
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    if (row.protected) {
                                        AdaptiveText(
                                            stringResource(R.string.v2e_protected),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
                        ) {
                            AdaptiveText(
                                stringResource(R.string.v2e_selected_count, selectedKeys.size),
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            V2PrimaryButton(
                                onClick = { dismissSelected() },
                                enabled = connected && selectedKeys.isNotEmpty(),
                            ) {
                                AdaptiveText(stringResource(R.string.v2e_dismiss_action))
                            }
                        }
                    }
                }
            }

            item(key = "categories") {
                V2cCard {
                    V2cSectionTitle(stringResource(R.string.v2e_category_section))
                    AdaptiveText(
                        stringResource(R.string.v2e_category_help),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    V2CollapsibleGroup(
                        key = "notif-categories",
                        title = stringResource(R.string.v2e_category_expand),
                        count = notificationCategoryKeys.size,
                    ) {
                        notificationCategoryKeys.forEach { (categoryKey, labelRes) ->
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .heightIn(min = V2Theme.minTouchTarget),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
                            ) {
                                AdaptiveText(
                                    stringResource(labelRes),
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                AdaptiveCheckbox(
                                    checked = categoryKey in filters.hiddenNotificationCategories,
                                    onCheckedChange = { hidden ->
                                        onChange(filters.withNotificationCategoryHidden(categoryKey, hidden))
                                    },
                                )
                            }
                        }
                    }
                }
            }

            item(key = "channels") {
                V2cCard {
                    V2cSectionTitle(stringResource(R.string.v2e_channel_section))
                    AdaptiveText(
                        stringResource(R.string.v2e_channel_help),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (channelEntries.isEmpty()) {
                        AdaptiveText(
                            stringResource(R.string.v2e_channel_empty),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        channelEntries.groupBy { it.packageName }.forEach { (packageName, entries) ->
                            V2CollapsibleGroup(
                                key = "channel:$packageName",
                                title = packageName,
                                count = entries.size,
                            ) {
                                entries.forEach { entry ->
                                    ChannelRuleRow(
                                        entry = entry,
                                        filters = filters,
                                        onChange = onChange,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "apps") {
                V2cCard {
                    V2cSectionTitle(stringResource(R.string.v2e_app_section))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
                    ) {
                        AdaptiveText(
                            stringResource(R.string.v2e_app_master_switch),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        val masterLabel = stringResource(R.string.v2e_app_master_switch)
                        AdaptiveSwitch(
                            checked = filters.notificationFilterEnabled,
                            onCheckedChange = { enabled ->
                                onChange(filters.withNotificationFilterEnabled(enabled))
                            },
                            modifier = Modifier.semantics { contentDescription = masterLabel },
                        )
                    }
                    AdaptiveText(
                        stringResource(R.string.v2e_app_help),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (knownPackages.isEmpty()) {
                        AdaptiveText(
                            stringResource(R.string.v2e_app_empty),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        V2CollapsibleGroup(
                            key = "notif-apps",
                            title = stringResource(R.string.v2e_app_section),
                            count = knownPackages.size,
                        ) {
                        knownPackages.forEach { packageName ->
                            val hidden = packageName in filters.hiddenNotificationApps
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .heightIn(min = V2Theme.minTouchTarget),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
                            ) {
                                AdaptiveText(
                                    packageName,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                val appLabel = stringResource(R.string.v2e_app_hide_switch, packageName)
                                AdaptiveSwitch(
                                    checked = hidden,
                                    onCheckedChange = { hide ->
                                        val current = filters.hiddenNotificationApps
                                        val next = if (hide) current + packageName
                                        else current - packageName
                                        onChange(filters.withNotificationApps(next))
                                    },
                                    modifier = Modifier.semantics { contentDescription = appLabel },
                                )
                            }
                        }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChannelRuleRow(
    entry: NotificationChannelEntry,
    filters: SystemUiConfig,
    onChange: (SystemUiConfig) -> Unit,
) {
    val hidden = filters.isChannelHidden(entry.packageName, entry.channelId)
    val locked = filters.isChannelLocked(entry.packageName, entry.channelId)
    val hideLabel = stringResource(R.string.v2e_channel_hide_switch, entry.packageName, entry.channelId)
    val lockLabel = stringResource(R.string.v2e_channel_lock_switch, entry.packageName, entry.channelId)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xxs),
    ) {
        AdaptiveText(
            entry.label ?: entry.channelId,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        AdaptiveText(
            if (entry.label != null && entry.label != entry.channelId) {
                "${entry.packageName} · ${entry.channelId}"
            } else {
                entry.packageName
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
        ) {
            AdaptiveText(
                stringResource(R.string.v2e_channel_hide),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AdaptiveSwitch(
                checked = hidden,
                onCheckedChange = { hide ->
                    onChange(filters.withChannelHidden(entry.packageName, entry.channelId, hide))
                },
                enabled = !locked,
                modifier = Modifier.semantics { contentDescription = hideLabel },
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(V2Theme.Spacing.xs),
        ) {
            AdaptiveText(
                stringResource(R.string.v2e_channel_lock),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AdaptiveSwitch(
                checked = locked,
                onCheckedChange = { lock ->
                    onChange(filters.withChannelLocked(entry.packageName, entry.channelId, lock))
                },
                modifier = Modifier.semantics { contentDescription = lockLabel },
            )
        }
    }
}

private fun buildChannelEntries(
    rows: List<ActiveNotificationRow>,
    inventories: Map<String, ChannelInventory>,
    filters: SystemUiConfig,
): List<NotificationChannelEntry> {
    val seen = LinkedHashMap<String, NotificationChannelEntry>()
    fun add(packageName: String, channelId: String) {
        val key = "$packageName|$channelId"
        if (key in seen) return
        val label = inventories[packageName]?.items
            ?.firstOrNull { it.channelId == channelId }?.label
        seen[key] = NotificationChannelEntry(packageName, channelId, label)
    }
    rows.forEach { add(it.packageName, it.channelId) }
    inventories.forEach { (packageName, inventory) ->
        inventory.items.forEach { add(packageName, it.channelId) }
    }
    (filters.hiddenNotificationChannels + filters.lockedNotificationChannels).forEach { key ->
        val packageName = key.substringBefore('|', "")
        val channelId = key.substringAfter('|', "")
        if (packageName.isNotEmpty() && channelId.isNotEmpty()) add(packageName, channelId)
    }
    return seen.values.sortedWith(compareBy({ it.packageName }, { it.channelId }))
}
