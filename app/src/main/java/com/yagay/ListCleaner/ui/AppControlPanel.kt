package com.yagay.ListCleaner.ui

import android.content.res.Resources
import android.graphics.Bitmap
import android.os.Process
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.domain.AndroidUid
import com.yagay.ListCleaner.domain.IntentKind
import com.yagay.ListCleaner.ui.AdaptiveBackButton
import com.yagay.ListCleaner.ui.AdaptiveButton
import com.yagay.ListCleaner.ui.AdaptiveHorizontalDivider
import com.yagay.ListCleaner.ui.AdaptiveIcon
import com.yagay.ListCleaner.ui.AdaptiveText
import com.yagay.ListCleaner.ui.SystemEffectPreview
import com.yagay.ListCleaner.ui.SystemEntryProbe
import com.yagay.ListCleaner.ui.SystemPreviewRoute
import com.yagay.ListCleaner.ui.SystemProbeRequest
import com.yagay.ListCleaner.ui.SystemProbeResult
import com.yagay.ListCleaner.ui.systemPreviewRoute
import com.yagay.ListCleaner.ui.titleRes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.yagay.ListCleaner.ui.Apps

/** App submenu segments (share menu / text processing) plus the standalone component page. */
enum class Dimension { ENTRY, COMPONENT, TILE, TEXT }

/**
 * One app's control panel: identity header, dimension switch, the current dimension
 * body and the selection summary of that dimension only.
 *
 * Switching a dimension never rebuilds the other two: each one keeps its own saveable
 * state (scroll position, expanded semantic groups, in-progress multi-selection).
 *
 * [entryTestKinds] enables the real system page test for those entry kinds at the top of
 * the entry dimension, bound to [entryTestUserId]. An empty list renders no test control
 * at all, so a caller that cannot supply a trustworthy user never shows a dead button.
 */
@Composable
fun AppControlPanel(
    packageName: String,
    appLabel: String,
    appIcon: Bitmap?,
    selectedDimension: Dimension,
    onDimensionChange: ((Dimension) -> Unit)?,
    submenuDimensions: List<Dimension> = listOf(Dimension.ENTRY, Dimension.TEXT),
    entryContent: @Composable () -> Unit,
    componentContent: @Composable () -> Unit,
    textContent: @Composable () -> Unit,
    tileContent: @Composable () -> Unit = {},
    onBack: () -> Unit,
    selectedCount: Int = 0,
    batchActionLabel: String? = null,
    onBatchAction: (() -> Unit)? = null,
    entryTestKinds: List<IntentKind> = emptyList(),
    entryTestUserId: Int = AndroidUid.userId(Process.myUid()),
) {
    val dimensionStates = rememberSaveableStateHolder()
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        V2bAppIdentityHeader(appLabel, packageName, appIcon, onBack)
        if (submenuDimensions.isNotEmpty()) {
            V2bDimensionSwitch(
                selected = selectedDimension,
                onSelect = onDimensionChange ?: {},
                dimensions = submenuDimensions,
                interactive = onDimensionChange != null,
                modifier = Modifier.padding(
                    horizontal = V2Theme.Spacing.md,
                    vertical = 8.dp,
                ),
            )
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (selectedDimension) {
                Dimension.ENTRY -> dimensionStates.SaveableStateProvider(Dimension.ENTRY.name) {
                    Column(Modifier.fillMaxSize()) {
                        SystemPageTestCard(entryTestKinds, entryTestUserId)
                        Box(Modifier.weight(1f).fillMaxWidth()) { entryContent() }
                    }
                }
                Dimension.COMPONENT -> dimensionStates.SaveableStateProvider(Dimension.COMPONENT.name) {
                    componentContent()
                }
                Dimension.TILE -> dimensionStates.SaveableStateProvider(Dimension.TILE.name) {
                    tileContent()
                }
                Dimension.TEXT -> dimensionStates.SaveableStateProvider(Dimension.TEXT.name) {
                    textContent()
                }
            }
        }
        if (selectedDimension == Dimension.ENTRY || selectedDimension == Dimension.TEXT) {
            V2bDimensionBottomBar(selectedCount, batchActionLabel, onBatchAction)
        }
    }
}

@Composable
private fun V2bAppIdentityHeader(
    appLabel: String,
    packageName: String,
    appIcon: Bitmap?,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().statusBarsPadding()
            .padding(start = 4.dp, end = V2Theme.Spacing.md, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AdaptiveBackButton(onClick = onBack)
        V2bAppAvatar(appIcon, appLabel)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            AdaptiveText(
                appLabel,
                fontSize = V2Theme.Type.title,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            AdaptiveText(
                packageName,
                fontSize = V2Theme.Type.micro,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun V2bAppAvatar(appIcon: Bitmap?, appLabel: String, size: Dp = 40.dp) {
    Box(
        modifier = Modifier.size(size)
            .clip(RoundedCornerShape(V2Theme.Radius.control))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        val description = stringResource(R.string.v2b_app_icon, appLabel)
        if (appIcon == null) {
            AdaptiveIcon(
                Icons.Rounded.Apps,
                contentDescription = description,
                modifier = Modifier.size(size * 0.55f),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Image(
                bitmap = appIcon.asImageBitmap(),
                contentDescription = description,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

@Composable
private fun V2bDimensionSwitch(
    selected: Dimension,
    onSelect: (Dimension) -> Unit,
    dimensions: List<Dimension>,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
) {
    Row(
        modifier = modifier.fillMaxWidth()
            .clip(RoundedCornerShape(V2Theme.Radius.control))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        dimensions.forEach { dimension ->
            val active = dimension == selected
            val segmentModifier = Modifier.weight(1f)
                .heightIn(min = 38.dp)
                .semantics { this.selected = active }
            val content: @Composable () -> Unit = {
                Box(contentAlignment = Alignment.Center) {
                    AdaptiveText(
                        stringResource(dimension.labelRes()),
                        modifier = Modifier.padding(horizontal = 4.dp),
                        fontSize = V2Theme.Type.caption,
                        fontWeight = if (active) FontWeight.SemiBold else null,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (interactive) {
                Surface(
                    onClick = { onSelect(dimension) },
                    modifier = segmentModifier,
                    shape = RoundedCornerShape(9.dp),
                    color = if (active) MaterialTheme.colorScheme.surface else Color.Transparent,
                    contentColor = if (active) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    content = content,
                )
            } else {
                Surface(
                    modifier = segmentModifier,
                    shape = RoundedCornerShape(9.dp),
                    color = if (active) MaterialTheme.colorScheme.surface else Color.Transparent,
                    contentColor = if (active) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    content = content,
                )
            }
        }
    }
}

private fun Dimension.labelRes(): Int = when (this) {
    Dimension.ENTRY -> R.string.v2b_dimension_entry
    Dimension.COMPONENT -> R.string.v2b_dimension_component
    Dimension.TILE -> R.string.v2b_dimension_tile
    Dimension.TEXT -> R.string.v2b_dimension_text
}

@Composable
private fun V2bDimensionBottomBar(
    selectedCount: Int,
    batchActionLabel: String?,
    onBatchAction: (() -> Unit)?,
) {
    val colors = V2Theme.colors()
    Surface(
        color = colors.card,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column {
            AdaptiveHorizontalDivider(thickness = 0.5.dp)
            Row(
                modifier = Modifier.fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(
                        horizontal = V2Theme.Spacing.md,
                        vertical = 8.dp,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AdaptiveText(
                    stringResource(R.string.v2b_panel_selection_count, selectedCount),
                    modifier = Modifier.weight(1f),
                    fontSize = V2Theme.Type.caption,
                    color = if (selectedCount > 0) colors.accent else colors.textSecondary,
                    maxLines = 1,
                )
                // The action exists exactly when there are staged changes, so it must be
                // tappable then. Gating it on the selection count made "apply" dead whenever
                // the user staged a removal: the count drops to zero while the change still waits.
                if (batchActionLabel != null && onBatchAction != null) {
                    V2PrimaryButton(onClick = onBatchAction) {
                        AdaptiveText(
                            batchActionLabel,
                            fontSize = V2Theme.Type.caption,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onAccent,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Remembers which groups or rows are expanded. Stored as a saveable list so a
 * configuration change and a dimension switch both keep the user's expand state.
 */
@Composable
internal fun rememberV2bExpandedKeys(): MutableState<Set<String>> =
    rememberSaveable(
        saver = listSaver<MutableState<Set<String>>, String>(
            save = { it.value.toList() },
            restore = { mutableStateOf(it.toSet()) },
        ),
    ) { mutableStateOf(emptySet<String>()) }

/** Rounded card that holds one semantic group of the current dimension. */
@Composable
internal fun V2bGroupCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(V2Theme.Radius.panel),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(content = content)
    }
}

/**
 * One empty-state treatment for the three dimensions.
 */
@Composable
internal fun V2bEmptyState(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth().padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        AdaptiveText(
            text,
            fontSize = V2Theme.Type.caption,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * One compact monospace tag: the kind, the state or a lock marker of a component row.
 * [warn] paints the accent tint used for states that need attention.
 */
@Composable
internal fun V2bTag(
    text: String,
    modifier: Modifier = Modifier,
    warn: Boolean = false,
) {
    val background = if (warn) V2Theme.colors().accent.copy(alpha = 0.12f)
    else MaterialTheme.colorScheme.surfaceVariant
    val foreground = if (warn) V2Theme.colors().accent else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = background,
        contentColor = foreground,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        AdaptiveText(
            text,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
            fontSize = V2Theme.Type.micro,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * A launch only counts as "the user visited the system page" when the app actually went to
 * the background afterwards. Without that handshake a launch that failed inside
 * [SystemEffectPreview] (it reports through a Toast, not an exception) would be recorded
 * as a successful visit on the next unrelated resume.
 */
private const val SYSTEM_PAGE_TEST_RETURN_WINDOW_MILLIS = 5 * 60_000L

/**
 * Real system page test for the entry dimension: builds the genuine Intent for one entry
 * kind, opens the Android page, and reads back what this device returned once the user is
 * back. A kind Android cannot show a page for is reported instead of being launched.
 */
@Composable
private fun SystemPageTestCard(kinds: List<IntentKind>, userId: Int) {
    if (kinds.isEmpty()) return
    val context = LocalContext.current
    val resources = LocalResources.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    var pendingKind by remember { mutableStateOf<IntentKind?>(null) }
    var launchedAt by remember { mutableStateOf(0L) }
    var leftApp by remember { mutableStateOf(false) }
    var running by remember { mutableStateOf<IntentKind?>(null) }
    var results by remember { mutableStateOf<Map<IntentKind, String>>(emptyMap()) }

    DisposableEffect(lifecycleOwner, userId, resources) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> if (pendingKind != null) leftApp = true
                Lifecycle.Event.ON_RESUME -> {
                    val kind = pendingKind ?: return@LifecycleEventObserver
                    val fresh = System.currentTimeMillis() - launchedAt in
                        0..SYSTEM_PAGE_TEST_RETURN_WINDOW_MILLIS
                    val returned = leftApp
                    // Drop the pending marker in every case, so one visit is recorded once.
                    pendingKind = null
                    leftApp = false
                    if (!returned || !fresh) return@LifecycleEventObserver
                    running = kind
                    scope.launch {
                        val probe = withContext(Dispatchers.IO) {
                            runCatching {
                                SystemEntryProbe.query(
                                    context.applicationContext,
                                    SystemProbeRequest(entryKind = kind, userId = userId),
                                )
                            }.getOrNull()
                        }
                        results = results + (kind to describeSystemPageTest(resources, kind, probe))
                        running = null
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val ownUser = AndroidUid.userId(Process.myUid())
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = V2Theme.Spacing.md, vertical = 4.dp),
    ) {
        V2bGroupCard {
            Column(
                modifier = Modifier.padding(V2Theme.Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AdaptiveText(
                    stringResource(R.string.v2j_system_test_title),
                    fontSize = V2Theme.Type.caption,
                    fontWeight = FontWeight.SemiBold,
                )
                AdaptiveText(
                    stringResource(R.string.v2j_system_test_help),
                    fontSize = V2Theme.Type.micro,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    kinds.forEach { kind ->
                        V2Chip(
                            selected = pendingKind == kind || running == kind,
                            onClick = {
                                results = results - kind
                                when {
                                    userId != ownUser -> results = results + (kind to
                                        resources.getString(R.string.system_preview_other_space))
                                    systemPreviewRoute(kind) == SystemPreviewRoute.UNAVAILABLE ->
                                        results = results + (kind to
                                            resources.getString(R.string.v2j_system_test_unsupported))
                                    else -> {
                                        pendingKind = kind
                                        launchedAt = System.currentTimeMillis()
                                        leftApp = false
                                        SystemEffectPreview.launch(context, kind, userId)
                                    }
                                }
                            },
                        ) {
                            AdaptiveText(
                                stringResource(
                                    R.string.v2j_system_test_action,
                                    stringResource(kind.titleRes()),
                                ),
                                fontSize = V2Theme.Type.micro,
                                maxLines = 1,
                            )
                        }
                    }
                }
                val active = running ?: pendingKind
                if (active != null) {
                    AdaptiveText(
                        stringResource(R.string.v2j_system_test_running),
                        fontSize = V2Theme.Type.micro,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                results.forEach { (kind, message) ->
                    AdaptiveText(
                        "${resources.getString(kind.titleRes())} · $message",
                        fontSize = V2Theme.Type.micro,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/**
 * A probe that ran but was refused, denied or crashed must say so: an empty item count
 * alone would read as "this system page shows nothing" instead of "no answer".
 */
private fun describeSystemPageTest(
    resources: Resources,
    kind: IntentKind,
    probe: SystemProbeResult?,
): String {
    if (probe == null) {
        return resources.getString(R.string.v2j_system_test_failed,
            resources.getString(kind.titleRes()))
    }
    if (probe.failure) {
        return resources.getString(
            R.string.v2j_system_test_failed,
            resources.getString(probe.explanationRes),
        )
    }
    if (!probe.supported) {
        return resources.getString(R.string.v2j_system_test_unsupported)
    }
    return resources.getString(
        R.string.v2j_system_test_result,
        resources.getString(probe.sourceRes),
        probe.items.size,
        resources.getString(probe.explanationRes),
    )
}
