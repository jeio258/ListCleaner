package com.yagay.ListCleaner.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.data.CleanupKind
import com.yagay.ListCleaner.domain.AppType
import com.yagay.ListCleaner.domain.AppTypeFilter

/**
 * One static component of the app.
 *
 * [enabled] is the Android component state the switch writes. The multi-selection
 * checkbox writes a key into the caller's draft instead, so the two never share a
 * binding. [overrideState], [stateReadable] and [applicationEnabled] are the structured
 * facts the state-source and blocked-reason labels are derived from.
 */
data class ComponentItemUi(
    val key: String,
    val kind: CleanupKind,
    val label: String,
    val packageName: String,
    val enabled: Boolean,
    val available: Boolean,
    val locked: Boolean = false,
    val blocked: String? = null,
    val overrideState: Int? = null,
    val owner: String = "",
    val componentName: String = "",
    val appType: AppType = AppType.USER,
    val stateReadable: Boolean = true,
    val applicationEnabled: Boolean = true,
)

/**
 * Readable title of one component row. The platform label of a component is usually just
 * the app label, which repeats on every row of the same app; in that case the component's
 * own class name is the only field that actually says what the row is. A label that carries
 * no letters or digits (for example the system egg tile ships "????") is not a name either.
 */
internal fun componentReadableLabel(
    label: String,
    owner: String,
    packageName: String,
    componentName: String,
): String {
    val raw = label.trim()
    val short = componentName.substringAfterLast('/').substringAfterLast('.')
        .ifBlank { componentName }
    val readable = raw.any { it.isLetterOrDigit() }
    return if (!readable || raw == owner || raw == packageName) short else raw
}

/** Which kind the component dimension lists. ALL keeps every non-tile kind visible. */
enum class ComponentKindFilter(val kind: CleanupKind?) {
    ALL(null),
    LAUNCHER(CleanupKind.LAUNCHER),
    SHORTCUT(CleanupKind.SHORTCUT),
    WIDGET(CleanupKind.WIDGET),
    CONTROLS(CleanupKind.CONTROLS),
    AUTHENTICATOR(CleanupKind.AUTHENTICATOR)
}

/**
 * Component page of one App: its non-tile components as a flat list, rendered through the
 * shared [ComponentListScreen]. Quick Settings tiles have their own global page, so a tile
 * row is never listed here. The enable switch writes Android state immediately through
 * [onToggle]; the selection checkbox only stages a key in [selectedKeys] through [onSelect]
 * and the caller commits the whole draft once through [onApplyDesired].
 */
@Composable
internal fun ComponentDimension(
    items: List<ComponentItemUi>,
    onToggle: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    selectedKeys: Set<String> = emptySet(),
    onSelect: ((String, Boolean) -> Unit)? = null,
    onApplyDesired: (() -> Unit)? = null,
    onDiscardDesired: (() -> Unit)? = null,
    appType: AppTypeFilter = AppTypeFilter.ALL,
    onLockItem: ((String, Boolean) -> Unit)? = null,
    busy: Boolean = false,
    progress: RootBatchProgress? = null,
    message: String? = null,
    warning: String? = null,
    onCancelBatch: (() -> Unit)? = null,
    rootNotice: String? = null,
    onDismissRootNotice: (() -> Unit)? = null,
    onResetDefault: (() -> Unit)? = null,
) {
    // The page owns its view state: it is scoped to one App and dies with the page.
    var kindFilter by rememberSaveable { mutableStateOf(ComponentKindFilter.ALL) }
    var filter by rememberSaveable { mutableStateOf(UiFilter.ALL) }
    var query by rememberSaveable { mutableStateOf("") }
    // Tiles have their own global page, so this list never contains a tile row.
    val dimensionItems = remember(items, appType) {
        items.filter { it.kind != CleanupKind.TILE && appType.matches(it.appType) }
    }
    val rows = remember(dimensionItems, kindFilter) {
        dimensionItems
            .filter { kindFilter.kind == null || it.kind == kindFilter.kind }
            .map { item -> ComponentRowUi(item = item) }
    }
    ComponentListScreen(
        rows = rows,
        filter = filter,
        onFilterChange = { filter = it },
        query = query,
        onQueryChange = { query = it },
        searchHintRes = R.string.v2b_component_search_hint,
        emptyRes = R.string.v2b_component_empty,
        hasData = dimensionItems.isNotEmpty(),
        onClearFilters = { kindFilter = ComponentKindFilter.ALL },
        chips = {
            ComponentChipRow {
                ComponentKindFilter.entries.forEach { candidate ->
                    V2Chip(
                        selected = candidate == kindFilter,
                        onClick = { kindFilter = candidate },
                    ) {
                        AdaptiveText(
                            componentKindFilterLabel(candidate),
                            fontSize = V2Theme.Type.micro,
                            color = if (candidate == kindFilter) V2Theme.colors().accent
                            else V2Theme.colors().textSecondary,
                            maxLines = 1,
                        )
                    }
                }
            }
        },
        selectedKeys = selectedKeys,
        onSelect = onSelect,
        onApplyDesired = onApplyDesired,
        onDiscardDesired = onDiscardDesired,
        onToggle = onToggle,
        onLockItem = onLockItem,
        onResetDefault = onResetDefault,
        resetConfirmRes = R.string.v2q_comp_app_reset_confirm,
        busy = busy,
        progress = progress,
        message = message,
        warning = warning,
        onCancelBatch = onCancelBatch,
        rootNotice = rootNotice,
        onDismissRootNotice = onDismissRootNotice,
        modifier = modifier,
    )
}

/** Horizontally scrollable chip row shared by the component surfaces. */
@Composable
internal fun ComponentChipRow(content: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) { content() }
}

/**
 * Display filter chips with an optional trailing action pinned at the right edge. The
 * chips scroll on their own so the trailing action never scrolls out of reach.
 */
@Composable
internal fun ComponentFilterRow(
    filter: UiFilter,
    onFilterChange: (UiFilter) -> Unit,
    trailing: (@Composable () -> Unit)? = null,
    labelOf: @Composable (UiFilter) -> String = { componentFilterLabel(it) },
) {
    val colors = V2Theme.colors()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(UiFilter.ALL, UiFilter.SHOW_SELECTED, UiFilter.HIDE_SELECTED, UiFilter.LOCKED)
                .forEach { candidate ->
                    V2Chip(
                        selected = candidate == filter,
                        onClick = { onFilterChange(candidate) },
                    ) {
                        AdaptiveText(
                            labelOf(candidate),
                            fontSize = V2Theme.Type.micro,
                            color = if (candidate == filter) colors.accent
                            else colors.textSecondary,
                            maxLines = 1,
                        )
                    }
                }
        }
        trailing?.invoke()
    }
}

/** One two-state bulk button: selects every visible editable row, or clears them. */
@Composable
internal fun ComponentSelectAllButton(
    allSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = V2Theme.colors()
    AdaptiveTextButton(
        onClick = onClick,
        modifier = Modifier.heightIn(min = V2Theme.minTouchTarget),
        enabled = enabled,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
    ) {
        AdaptiveText(
            stringResource(
                if (allSelected) R.string.v2q_deselect_all else R.string.v2q_select_all
            ),
            fontSize = V2Theme.Type.micro,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
            color = if (enabled) colors.accent else colors.textSecondary,
            maxLines = 1,
        )
    }
}

/** Search field shared by every component list surface. */
@Composable
internal fun ComponentSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    @StringRes hintRes: Int = R.string.v2b_component_search_hint,
) {
    val colors = V2Theme.colors()
    AdaptiveOutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = {
            AdaptiveText(
                stringResource(hintRes),
                fontSize = V2Theme.Type.micro,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                AdaptiveIconButton(onClick = { onQueryChange("") }) {
                    AdaptiveIcon(
                        Icons.Rounded.Close,
                        stringResource(R.string.v2b_component_clear_search),
                        Modifier.size(18.dp),
                        colors.textSecondary,
                    )
                }
            }
        },
    )
}

/** Busy / progress / warning / message strip shared by the component surfaces. */
@Composable
internal fun ComponentStatusArea(
    busy: Boolean,
    progress: RootBatchProgress?,
    onCancelBatch: (() -> Unit)?,
    warning: String?,
    message: String?,
) {
    val colors = V2Theme.colors()
    val hasContent = progress != null || busy ||
        !warning.isNullOrBlank() || !message.isNullOrBlank()
    if (!hasContent) return
    Column(
        modifier = Modifier.fillMaxWidth().padding(
            horizontal = V2Theme.Spacing.md,
            vertical = 4.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (progress != null) {
            AdaptiveLinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                progress = { progress.completed.toFloat() / progress.total.coerceAtLeast(1) },
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AdaptiveText(
                    stringResource(
                        R.string.v2b_component_batch_progress,
                        progress.completed,
                        progress.total,
                    ),
                    modifier = Modifier.weight(1f),
                    fontSize = V2Theme.Type.micro,
                    color = colors.textSecondary,
                    maxLines = 2,
                )
                if (onCancelBatch != null) {
                    AdaptiveTextButton(onClick = onCancelBatch) {
                        AdaptiveText(
                            stringResource(R.string.v2b_component_batch_stop),
                            fontSize = V2Theme.Type.micro,
                        )
                    }
                }
            }
        } else if (busy) {
            AdaptiveLinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        if (!warning.isNullOrBlank()) {
            AdaptiveText(
                warning,
                fontSize = V2Theme.Type.micro,
                color = colors.warn,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!message.isNullOrBlank()) {
            AdaptiveText(
                message,
                fontSize = V2Theme.Type.micro,
                color = colors.textSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Root authorization failure: the controller supplies the localized notice (which already
 * names the Root manager and the next step), so the dialog only has to present it.
 */
@Composable
internal fun ComponentRootNoticeDialog(notice: String, onDismiss: () -> Unit) {
    AdaptiveAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            V2DialogHeader(
                icon = Icons.Rounded.WarningAmber,
                tone = V2DialogTone.WARN,
                title = stringResource(R.string.v2b_component_root_title),
            )
        },
        text = {
            AdaptiveText(
                text = notice,
                fontSize = V2Theme.Type.caption,
                color = V2Theme.colors().textSecondary,
                lineHeight = 19.sp,
            )
        },
        confirmButton = {
            V2PrimaryButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                AdaptiveText(
                    text = stringResource(R.string.v2b_component_root_ack),
                    fontSize = V2Theme.Type.caption,
                    fontWeight = FontWeight.SemiBold,
                    color = V2Theme.colors().onAccent,
                )
            }
        },
    )
}

/** Default title for a kind, so callers need no kind-to-label mapping of their own. */
@StringRes
fun cleanupKindTitleRes(kind: CleanupKind): Int = kind.componentTitleRes()

@Composable
internal fun componentKindFilterLabel(filter: ComponentKindFilter): String =
    filter.kind?.let { stringResource(cleanupKindTitleRes(it)) }
        ?: stringResource(R.string.v2b_component_kind_all)

@Composable
internal fun componentFilterLabel(filter: UiFilter): String = stringResource(
    when (filter) {
        UiFilter.ALL -> R.string.v2b_component_filter_all
        UiFilter.SHOW_SELECTED -> R.string.v2b_component_filter_disabled
        UiFilter.HIDE_SELECTED -> R.string.v2b_component_filter_enabled
        UiFilter.LOCKED -> R.string.v2b_component_filter_locked
    }
)

@StringRes
private fun CleanupKind.componentTitleRes(): Int = when (this) {
    CleanupKind.LAUNCHER -> R.string.v2b_component_kind_launcher
    CleanupKind.TILE -> R.string.v2b_component_kind_tile
    CleanupKind.SHORTCUT -> R.string.v2b_component_kind_shortcut
    CleanupKind.WIDGET -> R.string.v2b_component_kind_widget
    CleanupKind.CONTROLS -> R.string.v2b_component_kind_controls
    CleanupKind.AUTHENTICATOR -> R.string.v2b_component_kind_authenticator
}

/** The Android setting a component's enabled state is derived from. */
@Composable
internal fun componentStateSourceLabel(item: ComponentItemUi): String = stringResource(
    when (item.overrideState) {
        0 -> if (item.enabled) R.string.v2b_component_source_default_enabled
        else R.string.v2b_component_source_default_disabled
        1 -> R.string.v2b_component_source_explicit_enabled
        2, 3, 4 -> R.string.v2b_component_source_disabled_unknown
        else -> R.string.v2b_component_source_unknown
    }
)

/**
 * Why a component cannot be changed. Derived from the scan's structured facts instead of
 * comparing localized text, so the reason stays correct in every locale.
 */
@Composable
internal fun componentBlockedLabel(item: ComponentItemUi): String = stringResource(
    when {
        !item.applicationEnabled -> R.string.v2b_component_blocked_owner_disabled
        !item.stateReadable -> R.string.v2b_component_blocked_read_failed
        else -> R.string.v2b_component_blocked_protected
    }
)
