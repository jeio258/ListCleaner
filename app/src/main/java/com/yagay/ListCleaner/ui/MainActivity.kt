package com.yagay.ListCleaner.ui

import android.content.res.Configuration
import android.content.res.Resources
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.yagay.ListCleaner.BuildConfig
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.data.CleanupKind
import com.yagay.ListCleaner.domain.AppType
import com.yagay.ListCleaner.domain.AppTypeFilter
import com.yagay.ListCleaner.domain.ComponentCandidate
import com.yagay.ListCleaner.domain.ComponentRule
import com.yagay.ListCleaner.domain.IntentKind
import com.yagay.ListCleaner.domain.isSelectableEntryKind
import com.yagay.ListCleaner.ui.AppControlPanel
import com.yagay.ListCleaner.ui.AppGroup
import com.yagay.ListCleaner.ui.AppLabelUi
import com.yagay.ListCleaner.ui.AppListScreen
import com.yagay.ListCleaner.ui.AboutScreen
import com.yagay.ListCleaner.ui.AppearanceScreen
import com.yagay.ListCleaner.ui.BackupScreen
import com.yagay.ListCleaner.ui.ScopeScreen
import com.yagay.ListCleaner.ui.SettingsScreen
import com.yagay.ListCleaner.ui.SpaceScreen
import com.yagay.ListCleaner.ui.ComponentAppCardUi
import com.yagay.ListCleaner.ui.ComponentAppListScreen
import com.yagay.ListCleaner.ui.ComponentDimension
import com.yagay.ListCleaner.ui.ComponentKindFilter
import com.yagay.ListCleaner.ui.ComponentItemUi
import com.yagay.ListCleaner.ui.EntryRenameSpec
import com.yagay.ListCleaner.ui.FeatureAppCardUi
import com.yagay.ListCleaner.ui.FeatureAppListScreen
import com.yagay.ListCleaner.ui.UndoBar
import com.yagay.ListCleaner.ui.DiagnosticScreen
import com.yagay.ListCleaner.ui.Dimension
import com.yagay.ListCleaner.ui.HomeTab
import com.yagay.ListCleaner.ui.TextDimension
import com.yagay.ListCleaner.ui.ComponentRowUi
import com.yagay.ListCleaner.ui.ComponentListScreen
import com.yagay.ListCleaner.ui.LabelRenameDialog
import com.yagay.ListCleaner.ui.TileRenameSpec
import com.yagay.ListCleaner.ui.TextRenameSpec
import com.yagay.ListCleaner.ui.RootBatchProgress
import com.yagay.ListCleaner.ui.componentReadableLabel
import com.yagay.ListCleaner.ui.reorderVisibleIds
import com.yagay.ListCleaner.ui.componentRowMatches
import com.yagay.ListCleaner.ui.DrawerItemId
import com.yagay.ListCleaner.ui.EntryDimension
import com.yagay.ListCleaner.ui.GlobalDrawer
import com.yagay.ListCleaner.ui.ImpactItemUi
import com.yagay.ListCleaner.ui.ImpactPreviewDialog
import com.yagay.ListCleaner.ui.ModuleHealth
import com.yagay.ListCleaner.ui.NotificationScreen
import com.yagay.ListCleaner.ui.PriorityScreen
import com.yagay.ListCleaner.ui.rememberGlobalDrawerItems

/**
 * Single-activity host for the object-first UI.
 *
 * The activity owns only chrome (system bars, theme mode) and the navigation state of the
 * object-first tree: an app list, one app's control panel, and the global layers reached from
 * the drawer. There is no destination enum, no bottom navigation and no nested tab host.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val savedMode = UiAppearanceStore.readColorMode(this)
        val systemDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val initialDark = savedMode.usesDarkTheme(systemDark)
        val transparent = android.graphics.Color.TRANSPARENT
        val barStyle = if (initialDark) SystemBarStyle.dark(transparent)
            else SystemBarStyle.light(transparent, transparent)
        // The window background is chosen by the system night mode, but the app's own colour
        // setting can disagree with it. When they differ, any frame where Compose has not drawn
        // yet shows the wrong colour: with a light window and a dark app, applying a rule made
        // the whole content area flash the light window colour. Pin the window to the colour the
        // app is actually about to draw.
        window.setBackgroundDrawable(
            android.graphics.drawable.ColorDrawable(
                if (initialDark) 0xFF0F172A.toInt() else 0xFFF8FAFC.toInt()
            )
        )
        // Draw behind both bars on every supported Android version, including 3-button nav.
        enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
        UiPreferencesRuntime.apply(UiPreferencesStore.read(this))
        setContent {
            var colorMode by remember { mutableStateOf(savedMode) }
            val dark = colorMode.usesDarkTheme(isSystemInDarkTheme())
            SideEffect { syncSystemBars(dark) }
            ListCleanerUiTheme(colorMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                ) {
                    ObjectFirstHost(
                        colorMode = colorMode,
                        onColorModeChange = { selected ->
                            if (colorMode != selected) {
                                UiAppearanceStore.writeColorMode(this@MainActivity, selected)
                                colorMode = selected
                            }
                        },
                    )
                }
            }
        }
    }

    /** Update system bar contrast whenever the user switches day/night/system mode. */
    @Suppress("DEPRECATION")
    private fun syncSystemBars(dark: Boolean) {
        // Disable Android's grey 3-button navigation scrim: the app draws its own
        // opaque Material surface behind the transparent system navigation area.
        window.isNavigationBarContrastEnforced = false
        window.isStatusBarContrastEnforced = false
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarDividerColor = android.graphics.Color.TRANSPARENT
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
}

/** Global layer reached from the drawer. Only one can be open at a time. */
private enum class GlobalLayer { NONE, PRIORITY, DIAGNOSTIC, APPEARANCE, SPACES, BACKUP, ABOUT, SCOPE, NOTIFICATIONS, SETTINGS }

@Composable
private fun ObjectFirstHost(
    colorMode: UiColorMode,
    onColorModeChange: (UiColorMode) -> Unit,
    vm: MainViewModel = viewModel(),
) {
    val state by vm.state.collectAsState()
    val spaces by vm.spaces.collectAsState()
    val selectedSpace by vm.selectedSpace.collectAsState()
    val spaceScanState by vm.spaceScanState.collectAsState()
    val componentScan by vm.componentScan.collectAsState()
    val systemUi by vm.systemUi.collectAsState()
    val context = LocalContext.current
    val resources = LocalResources.current
    val systemDark = isSystemInDarkTheme()

    // The object tree: null means the app list, otherwise the opened package. Share,
    // component, tile and text subpages each keep their own entry so Back always returns
    // to the tab the user came from.
    var openedPackage by rememberSaveable { mutableStateOf<String?>(null) }
    var openedTilePackage by rememberSaveable { mutableStateOf<String?>(null) }
    var openedTextPackage by rememberSaveable { mutableStateOf<String?>(null) }
    var dimension by rememberSaveable { mutableStateOf(Dimension.ENTRY) }
    // The opened App came from the home component tab: it shows the standalone component page
    // without the submenu switch instead of the share-menu / text-processing submenu.
    var openedComponentPage by rememberSaveable { mutableStateOf(false) }
    var homeTab by rememberSaveable { mutableStateOf(HomeTab.SHARE_MENU) }
    var componentQuery by rememberSaveable { mutableStateOf("") }
    var componentFilter by rememberSaveable {
        mutableStateOf(UiPreferencesStore.initialFilter(context, "components"))
    }
    var componentKindFilter by rememberSaveable { mutableStateOf(ComponentKindFilter.ALL) }
    var tileQuery by rememberSaveable { mutableStateOf("") }
    var textQuery by rememberSaveable { mutableStateOf("") }
    var tileFilter by rememberSaveable {
        mutableStateOf(UiPreferencesStore.initialFilter(context, "lists_tiles"))
    }
    var textFilter by rememberSaveable {
        mutableStateOf(UiPreferencesStore.initialFilter(context, "lists_text"))
    }
    var renamingEntry by remember { mutableStateOf<ComponentRule?>(null) }
    var renamingText by remember { mutableStateOf<ComponentRule?>(null) }
    var globalLayer by rememberSaveable { mutableStateOf(GlobalLayer.NONE) }
    var impactOpen by rememberSaveable { mutableStateOf(false) }
    var priorityKind by rememberSaveable { mutableStateOf(IntentKind.SHARE) }
    // Priority draft: null follows the persisted order, a value (including empty) is the
    // user's staged order. An empty list cannot double as "not loaded yet", or resetting the
    // order would be refilled from the saved list on the very next recomposition.
    var priorityDraft by remember { mutableStateOf<List<String>?>(null) }
    // Remembers the app list scroll position, query and filter while an app panel or a
    // global layer replaces the list, so returning lands on the same row.
    val appListStateHolder = rememberSaveableStateHolder()

    // Pending rule changes staged across objects; applied in one confirmed batch.
    var pending by remember { mutableStateOf<Map<ComponentRule, Boolean>>(emptyMap()) }

    // Staged component mutations for the opened app: key -> desired disabled.
    var componentDraft by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    // Which tile the rename dialog is editing, if any.
    var renamingTile by remember { mutableStateOf<com.yagay.ListCleaner.data.RootComponent?>(null) }
    // Backup content staged between inspect and import.
    var pendingBackupContent by remember { mutableStateOf<String?>(null) }
    var diagnosticRecording by remember { mutableStateOf(false) }
    var undoSnapshot by remember { mutableStateOf<Set<ComponentRule>?>(null) }
    var undoMessage by remember { mutableStateOf("") }
    var showTechnical by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val diagnosticExport = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { uri -> uri?.let { vm.exportDiagnostics(it) } }
    // Backup export needs the user-picked document, so the selection is remembered until the
    // system file picker returns. Without this launcher the export action had nowhere to
    // write the JSON and did nothing at all.
    var backupExportSelection by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var backupExportIncludeRoot by remember { mutableStateOf(true) }
    val backupExport = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val exported = runCatching {
                    withContext(Dispatchers.IO) {
                        val output = context.contentResolver.openOutputStream(uri)
                            ?: error("Unable to create backup file")
                        output.bufferedWriter().use { writer ->
                            writer.write(
                                vm.exportSpacesJson(backupExportSelection, backupExportIncludeRoot)
                            )
                        }
                    }
                }.isSuccess
                android.widget.Toast.makeText(
                    context,
                    resources.getString(
                        if (exported) R.string.backup_exported else R.string.backup_export_failed
                    ),
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    val fileCheck = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { vm.inspectFile(it) }
    }
    LaunchedEffect(context) { diagnosticRecording = RootLogRecorder.isRecording(context) }

    val componentBusy by vm.componentBusy.collectAsState()
    val componentMessage by vm.componentMessage.collectAsState()
    val componentBatchProgress by vm.componentBatchProgress.collectAsState()
    val componentRootNotice by vm.componentRootNotice.collectAsState()
    val bulkLockRevision by vm.bulkLockRevision.collectAsState()
    val fileCheckStatus by vm.fileCheckStatus.collectAsState()
    val checkingFile by vm.checkingFile.collectAsState()
    val lockedComponentKeys = remember(componentScan, bulkLockRevision) {
        componentScan.items.filter { vm.isComponentBulkProtected(null, it) }.map { it.id }.toSet()
    }

    // The component and tile tabs read the Root component scan; trigger the lazy refresh
    // when either tab becomes visible so they never open on an empty stale scan.
    LaunchedEffect(homeTab) {
        if (homeTab != HomeTab.SHARE_MENU) vm.ensureComponentsFresh()
    }

    val moduleHealth = remember(state.module, state.runtime.ready) {
        when {
            !state.module.checked -> ModuleHealth.WARN
            !state.module.connected -> ModuleHealth.DOWN
            !state.runtime.ready -> ModuleHealth.WARN
            else -> ModuleHealth.OK
        }
    }

    val activeOpenedPackage = openedPackage ?: openedTilePackage ?: openedTextPackage
    val openedGroup = remember(activeOpenedPackage, state.groups, componentScan) {
        activeOpenedPackage?.let { pkg ->
            state.groups.firstOrNull { it.packageName == pkg } ?: run {
                // An App opened from the component or tile tab may declare no share-menu
                // entries, so it is absent from the candidate groups. Build its identity
                // from the component scan.
                val component = componentScan.items.firstOrNull { it.component.packageName == pkg }
                    ?: return@let null
                AppGroup(
                    packageName = pkg,
                    appLabel = component.owner.ifBlank { pkg },
                    appIcon = component.icon,
                    appType = component.appType,
                    components = emptyList(),
                )
            }
        }
    }

    // What the user sees as selected: the committed rules plus the staged delta. A row staged in
    // this batch must read back as checked immediately, and the bottom bar must count the same set
    // the boxes show, otherwise tapping a row changes nothing on screen.
    val effectiveSelected = state.selected + pending.filterValues { it }.keys -
        pending.filterValues { !it }.keys

    val currentSpaceTitle = spaces.firstOrNull { it.userId == selectedSpace }
        ?.let { resources.getString(R.string.space_menu_item, it.title, it.userId) }
        ?: resources.getString(R.string.space_user_title, selectedSpace)

    val lockedRuleKeys = remember(state.groups, bulkLockRevision) {
        state.groups.flatMap { g -> g.components.map { it.rule } }
            .filter { vm.isRuleBulkProtected(null, null, it) }
            .map { it.id }.toSet()
    }

    fun shareComponentsOf(group: AppGroup): List<ComponentCandidate> = group.components.filter {
        it.rule.kind.isSelectableEntryKind() && it.rule.kind != IntentKind.PROCESS_TEXT
    }

    val shareGroups = remember(state.groups) {
        state.groups.mapNotNull { group ->
            val share = group.components.filter {
                it.rule.kind.isSelectableEntryKind() && it.rule.kind != IntentKind.PROCESS_TEXT
            }
            if (share.isEmpty()) null else group.copy(components = share)
        }
    }

    fun closeOpenedObject() {
        openedPackage = null
        openedTilePackage = null
        openedTextPackage = null
        openedComponentPage = false
        pending = emptyMap()
        componentDraft = emptyMap()
    }

    // Back stack, outermost registered first so the innermost enabled handler wins.
    // 1) an opened app returns to the app list, 2) a global layer returns to the app list,
    // 3) an impact preview returns to where it was opened.
    BackHandler(enabled = openedGroup != null && globalLayer == GlobalLayer.NONE && !impactOpen) {
        closeOpenedObject()
    }
    BackHandler(enabled = globalLayer != GlobalLayer.NONE && !impactOpen) {
        globalLayer = GlobalLayer.NONE
    }
    BackHandler(enabled = impactOpen) { impactOpen = false }

    fun stageRules(rules: Collection<ComponentRule>, hide: Boolean) {
        if (rules.isEmpty()) return
        // Staging is a toggle against the committed state, not an append. Ticking a row that is
        // already hidden, then unticking it back to where it started, must leave nothing pending:
        // otherwise the preview dialog keeps offering a change that no longer exists.
        val committed = state.selected
        pending = buildMap {
            putAll(pending)
            rules.forEach { rule ->
                if (rule in committed == hide) remove(rule) else put(rule, hide)
            }
        }
    }

    fun applyPending() {
        if (pending.isEmpty()) return
        val before = state.selected
        val hide = pending.filterValues { it }.keys
        val show = pending.filterValues { !it }.keys
        // Close the preview and drop the staged map before writing the rules. The repository
        // write publishes a new rules revision synchronously, which rebuilds the grouped list;
        // doing that while the dialog and the pending map were still live made the whole content
        // area drop out of composition for the duration of the rebuild.
        impactOpen = false
        pending = emptyMap()
        undoSnapshot = before
        undoMessage = resources.getString(R.string.v2_undo_applied, hide.size + show.size)
        if (hide.isNotEmpty()) vm.selectRules(hide, null, null)
        if (show.isNotEmpty()) vm.deselectRules(show, null, null)
    }

    val priorityOrder = remember(priorityKind, state.priorities) {
        state.priorities.apps[priorityKind].orEmpty()
    }
    val priorityEffective = priorityDraft ?: priorityOrder
    val priorityConfigured = priorityEffective.map { pkg ->
        AppLabelUi(pkg, state.groups.firstOrNull { it.packageName == pkg }?.appLabel ?: pkg)
    }
    val priorityHasPending = priorityDraft != null && priorityDraft != priorityOrder

    when {
        globalLayer == GlobalLayer.PRIORITY -> PriorityScreen(
            kind = priorityKind,
            selectedApps = priorityConfigured,
            hasPending = priorityHasPending,
            onMove = { from, to ->
                priorityDraft = priorityEffective.toMutableList().apply {
                    if (from in indices && to in indices) add(to, removeAt(from))
                }
            },
            onRemove = { pkg -> priorityDraft = priorityEffective - pkg },
            onKindChange = {
                priorityKind = it
                priorityDraft = null
            },
            onBack = { globalLayer = GlobalLayer.NONE },
            onApply = {
                val ok = vm.applyPriorityDraft(
                    priorityKind, priorityOrder, priorityEffective, priorityBulkLockScope(priorityKind, null),
                )
                if (ok) priorityDraft = null
                ok
            },
            onDiscard = { priorityDraft = null },
            onReload = { priorityDraft = null },
            onResetDefault = {
                // Reset clears the whole category and persists immediately; staging an empty
                // draft alone left the button doing nothing whenever the category was empty.
                // The draft controller rejects the write when a locked App would move.
                val ok = vm.applyPriorityDraft(
                    priorityKind, priorityOrder, emptyList(),
                    priorityBulkLockScope(priorityKind, null),
                )
                priorityDraft = null
                if (!ok) priorityDraft = null
            },
        )

        globalLayer == GlobalLayer.DIAGNOSTIC -> DiagnosticScreen(
            moduleVersion = state.module.runningTargets
                .maxOfOrNull { it.version }
                ?.toInt(),
            hookCompat = BuildConfig.HOOK_COMPAT_VERSION_CODE.toInt(),
            injected = state.module.connected,
            confirmed = state.runtime.ready,
            queryHits = state.runtime.queryHits,
            visibilityHits = state.runtime.visibilityHits,
            orderHits = state.runtime.orderingHits,
            diagnosticMode = state.diagnosticMode,
            onToggleDiagnostic = { vm.setDiagnosticMode(it) },
            onExport = { full ->
                vm.lastScanDetails()
                diagnosticExport.launch(
                    if (full) "ListCleaner-diagnostics-full.zip" else "ListCleaner-diagnostics.zip"
                )
            },
            onRefresh = { vm.refreshModuleStatus() },
            onCopySummary = {
                val summary = buildString {
                    appendLine("ListCleaner ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                    appendLine("hookCompat=${BuildConfig.HOOK_COMPAT_VERSION_CODE}")
                    appendLine("moduleVersion=${state.module.apiVersion ?: "unknown"}")
                    appendLine("injected=${state.module.connected}")
                    appendLine("confirmed=${state.runtime.ready}")
                    appendLine("queryHits=${state.runtime.queryHits}")
                    appendLine("visibilityHits=${state.runtime.visibilityHits}")
                    appendLine("orderHits=${state.runtime.orderingHits}")
                    appendLine("selectedRules=${state.selected.size}")
                    appendLine("space=$selectedSpace")
                    state.module.error?.let { appendLine("moduleError=$it") }
                }
                val clip = android.content.ClipboardManager::class.java
                val manager = context.getSystemService(clip) as? android.content.ClipboardManager
                if (manager != null) {
                    manager.setPrimaryClip(android.content.ClipData.newPlainText("ListCleaner", summary))
                    android.widget.Toast.makeText(
                        context,
                        resources.getString(R.string.v2m_copy_summary_done),
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                } else {
                    android.widget.Toast.makeText(
                        context,
                        resources.getString(R.string.v2m_copy_summary_failed),
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onBack = { globalLayer = GlobalLayer.NONE },
            recording = diagnosticRecording,
            onToggleRecording = {
                scope.launch {
                    if (diagnosticRecording) RootLogRecorder.stop(context)
                    else RootLogRecorder.start(context)
                    diagnosticRecording = RootLogRecorder.isRecording(context)
                }
            },
            showTechnical = showTechnical,
            onShowTechnicalChange = { showTechnical = it },
            fileCheckStatus = fileCheckStatus,
            checkingFile = checkingFile,
            onInspectFile = { fileCheck.launch(arrayOf("*/*")) },
        )

        globalLayer == GlobalLayer.SETTINGS -> SettingsScreen(
            onBack = { globalLayer = GlobalLayer.NONE },
            onScanNow = { vm.refreshComponents() },
            onResetAppearance = { onColorModeChange(UiColorMode.SYSTEM) },
        )

        globalLayer == GlobalLayer.APPEARANCE -> AppearanceScreen(
            onBack = { globalLayer = GlobalLayer.NONE },
            onColorModeChange = onColorModeChange,
        )

        globalLayer == GlobalLayer.SPACES -> SpaceScreen(
            currentUserId = selectedSpace,
            spaces = spaces,
            scanState = spaceScanState,
            onSelect = { vm.selectSpace(it) },
            onBack = { globalLayer = GlobalLayer.NONE },
        )

        globalLayer == GlobalLayer.BACKUP -> BackupScreen(
            selectedSpace = selectedSpace,
            spaces = spaces,
            onExport = { ids, includeRoot ->
                backupExportSelection = ids
                backupExportIncludeRoot = includeRoot
                backupExport.launch("ListCleaner-spaces-backup.json")
            },
            onInspect = { content ->
                pendingBackupContent = content
                vm.inspectSpaceBackup(content)
            },
            onImport = { mapping ->
                val content = pendingBackupContent
                if (content != null) {
                    scope.launch {
                        val restored = runCatching {
                            withContext(Dispatchers.IO) { vm.importMappedSpaces(content, mapping) }
                        }.isSuccess
                        if (restored) pendingBackupContent = null
                        android.widget.Toast.makeText(
                            context,
                            resources.getString(
                                if (restored) R.string.backup_restored
                                else R.string.backup_restore_failed
                            ),
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            },
            onBack = { globalLayer = GlobalLayer.NONE },
        )

        globalLayer == GlobalLayer.ABOUT -> AboutScreen(onBack = { globalLayer = GlobalLayer.NONE })

        globalLayer == GlobalLayer.NOTIFICATIONS -> NotificationScreen(
            filters = systemUi,
            onChange = { vm.setSystemUiForSpace(selectedSpace, it) },
            onBack = { globalLayer = GlobalLayer.NONE },
        )

        globalLayer == GlobalLayer.SCOPE -> ScopeScreen(
            module = state.module,
            onRefresh = { vm.refreshModuleStatus() },
            onRequestScope = { vm.requestScope() },
            onBack = { globalLayer = GlobalLayer.NONE },
        )

        openedGroup != null -> {
            val shareComponents = shareComponentsOf(openedGroup)
            val textEntries = remember(
                openedGroup.packageName,
                openedGroup.components,
                state.priorities.componentOrder,
            ) {
                val order = state.priorities.componentOrder[IntentKind.PROCESS_TEXT].orEmpty()
                val mine = openedGroup.components.filter { it.rule.kind == IntentKind.PROCESS_TEXT }
                val rank = order.withIndex().associate { it.value to it.index }
                mine.sortedWith(
                    compareBy({ rank[it.rule.id] ?: Int.MAX_VALUE }, { it.readableLabel().lowercase() })
                )
            }
            val availableDimensions = buildList {
                if (shareComponents.isNotEmpty()) add(Dimension.ENTRY)
                if (textEntries.isNotEmpty()) add(Dimension.TEXT)
            }
            val activeDimension = when {
                openedTilePackage != null -> Dimension.TILE
                openedTextPackage != null -> Dimension.TEXT
                openedComponentPage -> Dimension.COMPONENT
                dimension in availableDimensions -> dimension
                else -> availableDimensions.firstOrNull() ?: Dimension.ENTRY
            }
            val submenuDimensions = when {
                openedTilePackage != null -> listOf(Dimension.TILE)
                openedTextPackage != null -> listOf(Dimension.TEXT)
                openedComponentPage -> listOf(Dimension.COMPONENT)
                else -> availableDimensions
            }
            val interactiveSwitch = !openedComponentPage && openedTilePackage == null &&
                openedTextPackage == null && availableDimensions.size > 1
            val activeRules = when (activeDimension) {
                Dimension.ENTRY -> shareComponents.map { it.rule }
                Dimension.TEXT -> textEntries.map { it.rule }
                else -> emptyList()
            }
            val tileRowsForApp = remember(
                componentScan,
                lockedComponentKeys,
                systemUi.tileOrder,
                systemUi.tileLabels,
                openedGroup.packageName,
            ) {
                tileRows(
                    componentScan,
                    lockedComponentKeys,
                    systemUi.tileOrder,
                    systemUi.tileLabels,
                )
                    .filter { it.item.packageName == openedGroup.packageName }
                    .map { it.copy(appLabel = "", packageName = "") }
            }
            key(openedGroup.packageName) {
            AppControlPanel(
                packageName = openedGroup.packageName,
                appLabel = openedGroup.appLabel,
                appIcon = openedGroup.appIcon,
                selectedDimension = activeDimension,
                onDimensionChange = if (interactiveSwitch) ({ next -> dimension = next }) else null,
                submenuDimensions = submenuDimensions,
                entryTestKinds = shareComponents
                    .map { it.rule.kind }
                    .distinct(),
                entryTestUserId = selectedSpace,
                entryContent = {
                    EntryDimension(
                        components = shareComponents,
                        selected = effectiveSelected,
                        onToggle = { rule, hide -> stageRules(listOf(rule), hide) },
                        onRename = { rule -> renamingEntry = rule },
                        displayMode = state.displayMode,
                        onDisplayModeChange = { vm.setDisplayMode(it) },
                        disabledGroups = state.disabledEntryGroups,
                        lockedKeys = lockedRuleKeys,
                        onLockToggle = { rule, locked -> vm.setRuleItemLocked(null, null, rule, locked) },
                        committed = state.selected,
                        titles = state.priorities.titles,
                        priorityApps = { kind -> state.priorities.apps[kind].orEmpty() },
                        appLabelOf = { pkg ->
                            state.groups.firstOrNull { it.packageName == pkg }?.appLabel ?: pkg
                        },
                        onSetPriority = { kind, pkg, rank ->
                            val current = state.priorities.apps[kind].orEmpty()
                            val desired = if (rank == null) {
                                current - pkg
                            } else {
                                (current - pkg).toMutableList().apply {
                                    add(rank.coerceIn(0, size), pkg)
                                }
                            }
                            if (desired != current) {
                                vm.applyPriorityDraft(
                                    kind, current, desired, priorityBulkLockScope(kind, null),
                                )
                            }
                        },
                        onResetDefault = {
                            val rules = shareComponents
                                .map { it.rule }
                                .filter { it in state.selected }
                            if (rules.isNotEmpty()) {
                                undoSnapshot = state.selected
                                undoMessage = resources.getString(R.string.v2_undo_applied, rules.size)
                                vm.deselectRules(rules, null, null)
                            }
                        },
                    )
                },
                componentContent = {
                    // Components belong to the opened app: the panel keeps its object scope.
                    LaunchedEffect(openedGroup.packageName) { vm.ensureComponentsFresh() }
                    val items = componentItems(componentScan, openedGroup.packageName, lockedComponentKeys)
                    ComponentDimension(
                        items = items,
                        modifier = Modifier.fillMaxSize(),
                        onToggle = { id, enable ->
                            componentDraft = componentDraft - id
                            componentScan.byId(id)?.let {
                                vm.changeComponentsDesired(null, mapOf(it to enable))
                            }
                        },
                        selectedKeys = componentDraft.filterValues { it }.keys
                            .intersect(componentScan.items
                                .filter { it.component.packageName == openedGroup.packageName && it.kind != CleanupKind.TILE }
                                .map { it.id }.toSet()),
                        onSelect = { key, disabled ->
                            componentDraft = componentDraft + (key to disabled)
                        },
                        onApplyDesired = {
                            val desired = componentDraft.mapNotNull { (key, disabled) ->
                                componentScan.byId(key)
                                    ?.takeIf {
                                        it.kind != CleanupKind.TILE &&
                                            it.component.packageName == openedGroup.packageName
                                    }
                                    ?.let { it to !disabled }
                            }.toMap()
                            if (desired.isNotEmpty()) vm.changeComponentsDesired(null, desired)
                            componentDraft = emptyMap()
                        },
                        onDiscardDesired = { componentDraft = emptyMap() },
                        appType = if (openedGroup.appType == AppType.SYSTEM) AppTypeFilter.SYSTEM
                        else AppTypeFilter.USER,
                        onLockItem = { key, locked ->
                            componentScan.byId(key)?.let {
                                vm.setComponentItemLocked(null, it, locked)
                            }
                        },
                        busy = componentBusy,
                        progress = componentBatchProgress,
                        message = componentMessage,
                        warning = componentScan.warning.takeIf { it.isNotBlank() },
                        onCancelBatch = { vm.cancelComponentBatch() },
                        rootNotice = componentRootNotice,
                        onDismissRootNotice = { vm.dismissComponentRootNotice() },
                        onResetDefault = {
                            val desired = componentScan.items
                                .filter {
                                    it.component.packageName == openedGroup.packageName &&
                                        it.kind != CleanupKind.TILE &&
                                        it.enabled == false &&
                                        it.blocked == null &&
                                        !vm.isComponentBulkProtected(null, it)
                                }
                                .associateWith { true }
                            if (desired.isNotEmpty()) vm.changeComponentsDesired(null, desired)
                        },
                    )
                },
                tileContent = {
                    LaunchedEffect(openedGroup.packageName) { vm.ensureComponentsFresh() }
                    val appTileIds = remember(tileRowsForApp) { tileRowsForApp.map { it.item.key }.toSet() }
                    ComponentListScreen(
                        rows = tileRowsForApp,
                        filter = tileFilter,
                        onFilterChange = {
                            tileFilter = it
                            UiPreferencesStore.rememberFilter(context, it, "lists_tiles")
                        },
                        query = tileQuery,
                        onQueryChange = { tileQuery = it },
                        searchHintRes = R.string.v2q_tile_app_search_hint,
                        emptyRes = R.string.v2q_tile_app_empty,
                        selectedKeys = componentDraft.filterValues { it }.keys.intersect(appTileIds),
                        onSelect = { key, disabled ->
                            componentDraft = componentDraft + (key to disabled)
                        },
                        onApplyDesired = {
                            val desired = componentDraft.mapNotNull { (key, disabled) ->
                                componentScan.byId(key)
                                    ?.takeIf {
                                        it.kind == CleanupKind.TILE &&
                                            it.component.packageName == openedGroup.packageName
                                    }
                                    ?.let { it to !disabled }
                            }.toMap()
                            if (desired.isNotEmpty()) vm.changeComponentsDesired(null, desired)
                            componentDraft = emptyMap()
                        },
                        onDiscardDesired = { componentDraft = emptyMap() },
                        onToggle = { id, enable ->
                            componentDraft = componentDraft - id
                            componentScan.byId(id)?.let {
                                vm.changeComponentsDesired(null, mapOf(it to enable))
                            }
                        },
                        onRename = { key -> componentScan.byId(key)?.let { renamingTile = it } },
                        renameRes = R.string.v2q_tile_rename,
                        dragRes = R.string.v2q_tile_drag_handle,
                        onMove = { fromVisible, toVisible ->
                            val visible = tileRowsForApp
                                .filter { componentRowMatches(it, tileFilter, tileQuery) }
                                .map { it.item.componentName }
                            val current = systemUi.tileOrder
                            val full = (current + tileRowsForApp.map { it.item.componentName }).distinct()
                            val next = reorderVisibleIds(full, visible, fromVisible, toVisible)
                            if (next != current) {
                                vm.setSystemUiForSpace(selectedSpace, systemUi.withTileOrder(next))
                            }
                        },
                        onLockItem = { key, locked ->
                            componentScan.byId(key)?.let {
                                vm.setComponentItemLocked(null, it, locked)
                            }
                        },
                        busy = componentBusy,
                        progress = componentBatchProgress,
                        message = componentMessage,
                        warning = componentScan.warning.takeIf { it.isNotBlank() },
                        onCancelBatch = { vm.cancelComponentBatch() },
                        rootNotice = componentRootNotice,
                        onDismissRootNotice = { vm.dismissComponentRootNotice() },
                        modifier = Modifier.fillMaxSize(),
                    )
                },
                textContent = {
                    TextDimension(
                        entries = textEntries,
                        selected = effectiveSelected,
                        committed = state.selected,
                        onToggle = { rule, hide -> stageRules(listOf(rule), hide) },
                        onRename = { rule -> renamingText = rule },
                        customTitleOf = { rule -> state.priorities.titles[ruleId(rule)] },
                        onMove = { fromVisible, toVisible ->
                            val needle = textQuery.trim().lowercase()
                            val visible = textEntries
                                .filter { candidate ->
                                    val rule = candidate.rule
                                    val matchesFilter = when (textFilter) {
                                        UiFilter.ALL -> true
                                        UiFilter.SHOW_SELECTED -> rule in state.selected
                                        UiFilter.HIDE_SELECTED -> rule !in state.selected
                                        UiFilter.LOCKED -> rule.id in lockedRuleKeys
                                    }
                                    val label = state.priorities.titles[ruleId(rule)]
                                        ?.takeIf { it.isNotBlank() } ?: candidate.readableLabel()
                                    matchesFilter && (needle.isEmpty() || sequenceOf(
                                        label,
                                        rule.className,
                                        rule.packageName,
                                        candidate.appLabel,
                                    ).any { it.lowercase().contains(needle) })
                                }
                                .map { it.rule.id }
                            val base = state.priorities.componentOrder[IntentKind.PROCESS_TEXT].orEmpty()
                                .let { saved ->
                                    (saved + textEntries.map { it.rule.id }).distinct()
                                }
                            vm.setComponentOrder(
                                IntentKind.PROCESS_TEXT,
                                reorderVisibleIds(base, visible, fromVisible, toVisible),
                            )
                        },
                        filter = textFilter,
                        onFilterChange = {
                            textFilter = it
                            UiPreferencesStore.rememberFilter(context, it, "lists_text")
                        },
                        lockedKeys = lockedRuleKeys,
                        onLockToggle = { rule, locked -> vm.setRuleItemLocked(null, null, rule, locked) },
                        query = textQuery,
                        onQueryChange = { textQuery = it },
                        searchHintRes = if (openedTextPackage != null) R.string.v2q_text_app_search_hint
                            else R.string.v2q_text_search_hint,
                        onResetDefault = {
                            val ids = textEntries.map { it.rule.id }
                            val hidden = textEntries.map { it.rule }.filter { it in state.selected }
                            if (hidden.isNotEmpty()) {
                                undoSnapshot = state.selected
                                undoMessage = resources.getString(R.string.v2_undo_applied, hidden.size)
                                vm.deselectRules(hidden, null, null)
                            }
                            val remainingOrder = state.priorities.componentOrder[IntentKind.PROCESS_TEXT]
                                .orEmpty().filterNot { it in ids }
                            vm.setComponentOrder(IntentKind.PROCESS_TEXT, remainingOrder)
                            ids.forEach { vm.setComponentTitle(it, null) }
                        },
                        busy = false,
                        modifier = Modifier.fillMaxSize(),
                    )
                },
                onBack = { closeOpenedObject() },
                selectedCount = activeRules.count { it in effectiveSelected },
                batchActionLabel = if (pending.isEmpty()) null
                    else resources.getString(R.string.v2_apply_pending, pending.size),
                onBatchAction = if (pending.isEmpty()) null else ({ impactOpen = true }),
            )
            }
        }

        else -> {
            val drawer: @Composable ColumnScope.(closeDrawer: () -> Unit) -> Unit = { closeDrawer ->
                val drawerItems = rememberGlobalDrawerItems()
                GlobalDrawer(
                    currentSpace = currentSpaceTitle,
                    items = drawerItems,
                    onSelect = { item ->
                        when (item.id) {
                            DrawerItemId.PRIORITY -> {
                                priorityDraft = null
                                globalLayer = GlobalLayer.PRIORITY
                            }
                            DrawerItemId.DIAGNOSTIC -> globalLayer = GlobalLayer.DIAGNOSTIC
                            DrawerItemId.APPEARANCE -> globalLayer = GlobalLayer.APPEARANCE
                            DrawerItemId.SPACES -> globalLayer = GlobalLayer.SPACES
                            DrawerItemId.BACKUP -> globalLayer = GlobalLayer.BACKUP
                            DrawerItemId.ABOUT -> globalLayer = GlobalLayer.ABOUT
                            DrawerItemId.SCOPE -> globalLayer = GlobalLayer.SCOPE
                            DrawerItemId.NOTIFICATIONS -> globalLayer = GlobalLayer.NOTIFICATIONS
                            DrawerItemId.SETTINGS -> globalLayer = GlobalLayer.SETTINGS
                            else -> Unit
                        }
                        closeDrawer()
                    },
                )
            }
            appListStateHolder.SaveableStateProvider("home_${homeTab.name}") {
                when (homeTab) {
                    HomeTab.SHARE_MENU -> AppListScreen(
                        groups = shareGroups,
                        selected = state.selected,
                        loading = state.loading,
                        error = state.error,
                        moduleHealth = moduleHealth,
                        pendingCount = pending.size,
                        onOpenApp = { pkg ->
                            openedPackage = pkg
                            openedTilePackage = null
                            openedTextPackage = null
                            openedComponentPage = false
                            dimension = Dimension.ENTRY
                            pending = emptyMap()
                            textQuery = ""
                        },
                        onRetry = { vm.refresh(forceCatalog = true) },
                        onApplyPending = { impactOpen = true },
                        onDiscardPending = { pending = emptyMap() },
                        onOpenDrawer = {},
                        showLockFilter = true,
                        tab = homeTab,
                        onTabChange = { homeTab = it },
                        appLocked = { pkg ->
                            val rules = shareGroups.firstOrNull { it.packageName == pkg }
                                ?.components?.map { it.rule }.orEmpty()
                            vm.ruleBulkLockState(null, null, pkg, rules) != BulkLockState.NONE
                        },
                        onLockToggle = { pkg, locked ->
                            val rules = shareGroups.firstOrNull { it.packageName == pkg }
                                ?.components?.map { it.rule }.orEmpty()
                            vm.setRuleAppLocked(null, null, pkg, rules, locked)
                        },
                        onRestoreAllHidden = { rules ->
                            if (rules.isNotEmpty()) {
                                undoSnapshot = state.selected
                                undoMessage = resources.getString(R.string.v2_undo_applied, rules.size)
                                vm.deselectRules(rules, null, null)
                            }
                        },
                        drawerContent = drawer,
                    )

                    HomeTab.COMPONENT -> ComponentAppListScreen(
                        cards = componentAppCards(
                            state.groups,
                            componentScan,
                            componentKindFilter,
                            lockedComponentKeys,
                        ),
                        kindFilter = componentKindFilter,
                        onKindFilterChange = { componentKindFilter = it },
                        filter = componentFilter,
                        onFilterChange = {
                            componentFilter = it
                            UiPreferencesStore.rememberFilter(context, it, "components")
                        },
                        query = componentQuery,
                        onQueryChange = { componentQuery = it },
                        onOpenApp = { pkg ->
                            openedPackage = pkg
                            openedTilePackage = null
                            openedTextPackage = null
                            openedComponentPage = true
                            dimension = Dimension.COMPONENT
                            componentDraft = emptyMap()
                            pending = emptyMap()
                        },
                        onLockToggle = { pkg, locked ->
                            val items = componentScan.items.filter {
                                it.kind != CleanupKind.TILE && it.component.packageName == pkg
                            }
                            vm.setComponentAppLocked(null, pkg, items, locked)
                        },
                        onResetDefault = {
                            val desired = componentScan.items
                                .filter {
                                    it.kind != CleanupKind.TILE && it.enabled == false &&
                                        it.blocked == null && !vm.isComponentBulkProtected(null, it)
                                }
                                .associateWith { true }
                            if (desired.isNotEmpty()) vm.changeComponentsDesired(null, desired)
                        },
                        onRefresh = { vm.refreshComponents() },
                        loading = componentBusy || componentScan.observedAt == 0L,
                        moduleHealth = moduleHealth,
                        pendingCount = pending.size,
                        onApplyPending = { impactOpen = true },
                        onDiscardPending = { pending = emptyMap() },
                        onOpenDrawer = {},
                        drawerContent = drawer,
                        tab = homeTab,
                        onTabChange = { homeTab = it },
                    )

                    HomeTab.TEXT -> FeatureAppListScreen(
                        titleRes = R.string.v2q_home_tab_text,
                        tab = homeTab,
                        onTabChange = { homeTab = it },
                        cards = textFeatureCards(
                            state.groups,
                            state.selected,
                            lockedRuleKeys,
                            resources,
                        ),
                        filter = textFilter,
                        onFilterChange = {
                            textFilter = it
                            UiPreferencesStore.rememberFilter(context, it, "lists_text")
                        },
                        query = textQuery,
                        onQueryChange = { textQuery = it },
                        searchHintRes = R.string.v2q_text_search_hint,
                        emptyRes = R.string.v2q_text_global_empty,
                        filterLabelOf = { textFilterLabel(it) },
                        byDisabled = false,
                        loading = state.loading,
                        warning = null,
                        error = state.error,
                        onRefresh = { vm.refresh(forceCatalog = true) },
                        onOpenApp = { pkg ->
                            openedTextPackage = pkg
                            openedPackage = null
                            openedTilePackage = null
                            openedComponentPage = false
                            textQuery = ""
                            pending = emptyMap()
                            componentDraft = emptyMap()
                        },
                        onLockToggle = { pkg, locked ->
                            val rules = state.groups.firstOrNull { it.packageName == pkg }
                                ?.components
                                ?.filter { it.rule.kind == IntentKind.PROCESS_TEXT }
                                ?.map { it.rule }
                                .orEmpty()
                            vm.setRuleAppLocked(null, null, pkg, rules, locked)
                        },
                        moduleHealth = moduleHealth,
                        pendingCount = pending.size,
                        onApplyPending = { impactOpen = true },
                        onDiscardPending = { pending = emptyMap() },
                        onOpenDrawer = {},
                        drawerContent = drawer,
                    )

                    HomeTab.TILE -> FeatureAppListScreen(
                        titleRes = R.string.v2q_home_tab_tile,
                        tab = homeTab,
                        onTabChange = { homeTab = it },
                        cards = tileFeatureCards(
                            componentScan,
                            lockedComponentKeys,
                            resources,
                        ),
                        filter = tileFilter,
                        onFilterChange = {
                            tileFilter = it
                            UiPreferencesStore.rememberFilter(context, it, "lists_tiles")
                        },
                        query = tileQuery,
                        onQueryChange = { tileQuery = it },
                        searchHintRes = R.string.v2q_tile_search_hint,
                        emptyRes = R.string.v2q_tile_empty,
                        filterLabelOf = { componentFilterLabel(it) },
                        byDisabled = true,
                        loading = componentBusy || componentScan.observedAt == 0L,
                        warning = componentScan.warning.takeIf { it.isNotBlank() },
                        error = null,
                        onRefresh = { vm.refreshComponents() },
                        onOpenApp = { pkg ->
                            openedTilePackage = pkg
                            openedPackage = null
                            openedTextPackage = null
                            openedComponentPage = false
                            tileQuery = ""
                            pending = emptyMap()
                            componentDraft = emptyMap()
                        },
                        onLockToggle = { pkg, locked ->
                            val items = componentScan.items.filter {
                                it.kind == CleanupKind.TILE && it.component.packageName == pkg
                            }
                            vm.setComponentAppLocked(null, pkg, items, locked)
                        },
                        moduleHealth = moduleHealth,
                        pendingCount = pending.size,
                        onApplyPending = { impactOpen = true },
                        onDiscardPending = { pending = emptyMap() },
                        onOpenDrawer = {},
                        drawerContent = drawer,
                    )
                }
            }
        }
    }

    renamingTile?.let { tile ->
        LabelRenameDialog(
            spec = TileRenameSpec,
            itemLabel = tile.label,
            componentName = tile.component.flattenToShortString(),
            currentName = systemUi.tileLabels[tile.component.flattenToString()],
            onSave = { label ->
                vm.setSystemUiForSpace(
                    selectedSpace,
                    systemUi.withTileLabel(tile.component.flattenToString(), label),
                )
                renamingTile = null
            },
            onDismiss = { renamingTile = null },
        )
    }

    renamingEntry?.let { rule ->
        LabelRenameDialog(
            spec = EntryRenameSpec,
            itemLabel = state.groups.flatMap { it.components }
                .firstOrNull { it.rule == rule }?.readableLabel()
                ?: rule.className.substringAfterLast('.'),
            componentName = rule.className,
            currentName = state.priorities.titles[ruleId(rule)],
            onSave = { label ->
                vm.setComponentTitle(ruleId(rule), label)
                renamingEntry = null
            },
            onDismiss = { renamingEntry = null },
        )
    }

    renamingText?.let { rule ->
        LabelRenameDialog(
            spec = TextRenameSpec,
            itemLabel = state.groups.flatMap { it.components }
                .firstOrNull { it.rule == rule }?.readableLabel()
                ?: rule.className.substringAfterLast('.'),
            componentName = rule.className,
            currentName = state.priorities.titles[ruleId(rule)],
            onSave = { label ->
                vm.setComponentTitle(ruleId(rule), label)
                renamingText = null
            },
            onDismiss = { renamingText = null },
        )
    }

    // Surface's content is a Box with propagateMinConstraints, so a sibling emitted here is
    // stretched to the full screen. The undo bar must stay a bottom strip, so it is anchored
    // inside a Box that owns the placement instead of inheriting the minimum constraints.
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        UndoBar(
            visible = undoSnapshot != null,
            message = undoMessage,
            onUndo = {
                val before = undoSnapshot ?: return@UndoBar
                val current = state.selected
                val toHide = before - current
                val toShow = current - before
                if (toHide.isNotEmpty()) vm.selectRules(toHide, null, null)
                if (toShow.isNotEmpty()) vm.deselectRules(toShow, null, null)
                undoSnapshot = null
            },
            onExpired = { undoSnapshot = null },
        )
    }

    if (impactOpen) {
        ImpactPreviewDialog(
            appCount = pending.keys.map { it.packageName }.distinct().size,
            ruleCount = pending.size,
            items = pending.keys.groupBy { it.packageName }
                .map { (pkg, rules) ->
                    ImpactItemUi(
                        appLabel = state.groups.firstOrNull { it.packageName == pkg }?.appLabel ?: pkg,
                        count = rules.size,
                    )
                },
            onConfirm = { applyPending() },
            onCancel = { impactOpen = false },
        )
    }
}

/** App cards for the home text-processing tab: only Apps with at least one PROCESS_TEXT entry. */
private fun textFeatureCards(
    groups: List<AppGroup>,
    selected: Set<ComponentRule>,
    lockedKeys: Set<String>,
    resources: Resources,
): List<FeatureAppCardUi> = groups.mapNotNull { group ->
    val entries = group.components.filter { it.rule.kind == IntentKind.PROCESS_TEXT }
    if (entries.isEmpty()) return@mapNotNull null
    val hidden = entries.count { it.rule in selected }
    FeatureAppCardUi(
        packageName = group.packageName,
        appLabel = group.appLabel,
        appIcon = group.appIcon,
        primaryStat = resources.getString(R.string.v2q_text_card_stats, entries.size),
        secondaryStat = resources.getString(R.string.v2q_text_card_hidden, hidden),
        secondaryTone = if (hidden > 0) V2AppStatTone.ACCENT else V2AppStatTone.OK,
        hiddenCount = hidden,
        locked = entries.any { it.rule.id in lockedKeys },
    )
}.sortedWith(compareBy({ it.appLabel.lowercase() }, { it.packageName }))

/**
 * Builds the App cards of the home component tab: only Apps that declare at least one
 * non-tile component (matching the active kind filter) are listed, with component counts.
 */
private fun componentAppCards(
    groups: List<AppGroup>,
    scan: com.yagay.ListCleaner.data.RootComponentScan,
    kindFilter: ComponentKindFilter,
    lockedKeys: Set<String>,
): List<ComponentAppCardUi> {
    val byPackage = scan.items
        .filter { it.kind != CleanupKind.TILE }
        .groupBy { it.component.packageName }
    val labels = groups.associate { it.packageName to it.appLabel }
    val icons = groups.associate { it.packageName to it.appIcon }
    return byPackage.mapNotNull { (pkg, items) ->
        val matching = if (kindFilter.kind == null) items
        else items.filter { it.kind == kindFilter.kind }
        if (matching.isEmpty()) return@mapNotNull null
        ComponentAppCardUi(
            packageName = pkg,
            appLabel = labels[pkg] ?: items.first().owner.ifBlank { pkg },
            appIcon = icons[pkg],
            componentCount = matching.size,
            kindCount = matching.map { it.kind }.distinct().size,
            disabledCount = matching.count { it.enabled == false },
            locked = items.any { it.id in lockedKeys },
        )
    }
}

/**
 * Tile rows of the current space, ordered by the saved tile order. Filtering, search and
 * the view chips are applied by [ComponentListScreen].
 */
private fun tileRows(
    scan: com.yagay.ListCleaner.data.RootComponentScan,
    lockedKeys: Set<String>,
    tileOrder: List<String>,
    tileLabels: Map<String, String>,
): List<ComponentRowUi> {
    val rank = tileOrder.withIndex().associate { it.value to it.index }
    return scan.items
        .filter { it.kind == CleanupKind.TILE }
        .sortedWith(
            compareBy(
                { rank[it.component.flattenToString()] ?: Int.MAX_VALUE },
                { it.owner.lowercase() },
                { it.label.lowercase() },
                { it.id },
            )
        )
        .map { item ->
            val flattened = item.component.flattenToString()
            ComponentRowUi(
                item = ComponentItemUi(
                    key = item.id,
                    kind = item.kind,
                    label = tileLabels[flattened]?.takeIf { it.isNotBlank() }
                        ?: componentReadableLabel(
                            label = item.label,
                            owner = item.owner,
                            packageName = item.component.packageName,
                            componentName = flattened,
                        ),
                    packageName = item.component.packageName,
                    enabled = item.enabled ?: true,
                    available = item.blocked == null,
                    locked = item.id in lockedKeys,
                    blocked = item.blocked,
                    overrideState = item.overrideState,
                    owner = item.owner,
                    componentName = flattened,
                    appType = item.appType,
                    stateReadable = item.overrideState != null && item.enabled != null,
                    applicationEnabled = item.applicationEnabled != false,
                ),
                appLabel = item.owner.ifBlank { item.component.packageName },
                packageName = item.component.packageName,
            )
        }
}

/** App cards for the home tile tab: only Apps that register at least one TileService. */
private fun tileFeatureCards(
    scan: com.yagay.ListCleaner.data.RootComponentScan,
    lockedKeys: Set<String>,
    resources: Resources,
): List<FeatureAppCardUi> = scan.items
    .filter { it.kind == CleanupKind.TILE }
    .groupBy { it.component.packageName }
    .map { (packageName, items) ->
        val disabled = items.count { it.enabled == false }
        val first = items.first()
        FeatureAppCardUi(
            packageName = packageName,
            appLabel = first.owner.ifBlank { packageName },
            appIcon = first.icon,
            primaryStat = resources.getString(R.string.v2q_tile_card_stats, items.size),
            secondaryStat = resources.getString(R.string.v2q_tile_card_disabled, disabled),
            secondaryTone = if (disabled > 0) V2AppStatTone.WARN else V2AppStatTone.OK,
            disabledCount = disabled,
            locked = items.any { it.id in lockedKeys },
        )
    }
    .sortedWith(compareBy({ it.appLabel.lowercase() }, { it.packageName }))

private fun ruleId(rule: ComponentRule): String = "${rule.kind}|${rule.packageName}|${rule.className}"

private fun com.yagay.ListCleaner.data.RootComponentScan.byId(id: String) =
    items.firstOrNull { it.id == id }

private fun componentItems(
    scan: com.yagay.ListCleaner.data.RootComponentScan,
    packageName: String,
    lockedKeys: Set<String>,
): List<ComponentItemUi> = scan.items
    .filter { it.component.packageName == packageName }
    .map { item ->
        ComponentItemUi(
            key = item.id,
            kind = item.kind,
            label = componentReadableLabel(
                label = item.label,
                owner = item.owner,
                packageName = item.component.packageName,
                componentName = item.component.flattenToShortString(),
            ),
            packageName = item.component.packageName,
            enabled = item.enabled ?: true,
            available = item.blocked == null,
            locked = item.id in lockedKeys,
            blocked = item.blocked,
            overrideState = item.overrideState,
            owner = item.owner,
            componentName = item.component.flattenToShortString(),
            appType = item.appType,
            stateReadable = item.overrideState != null && item.enabled != null,
            applicationEnabled = item.applicationEnabled != false,
        )
    }

