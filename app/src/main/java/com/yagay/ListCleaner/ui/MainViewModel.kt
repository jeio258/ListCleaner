package com.yagay.ListCleaner.ui

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yagay.ListCleaner.ListCleanerApp
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.RuntimeStatus
import com.yagay.ListCleaner.data.CleanupKind
import com.yagay.ListCleaner.data.RootComponent
import com.yagay.ListCleaner.data.RuleRepository
import com.yagay.ListCleaner.domain.ComponentCandidate
import com.yagay.ListCleaner.domain.ComponentRule
import com.yagay.ListCleaner.domain.DisplayMode
import com.yagay.ListCleaner.domain.DirectShareTypeConfig
import com.yagay.ListCleaner.domain.IntentKind
import com.yagay.ListCleaner.domain.OpenPreset
import com.yagay.ListCleaner.domain.OpenTypeConfig
import com.yagay.ListCleaner.domain.PriorityConfig
import com.yagay.ListCleaner.domain.matchesOpenPreset
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainState(
    val module: ModuleStatus = ModuleStatus(),
    val syncStatus: String = "",
    val loading: Boolean = true,
    val error: String? = null,
    val candidates: List<ComponentCandidate> = emptyList(),
    val selected: Set<ComponentRule> = emptySet(),
    val displayMode: DisplayMode = DisplayMode.HIDE_SELECTED,
    val modeOverrides: Map<IntentKind, DisplayMode> = emptyMap(),
    val disabledEntryGroups: Set<com.yagay.ListCleaner.domain.EntryGroup> = emptySet(),
    val disabledEntryKinds: Set<com.yagay.ListCleaner.domain.IntentKind> = emptySet(),
    val filter: IntentKind? = null,
    val query: String = "",
    val diagnosticMode: Boolean = false,
    val priorities: PriorityConfig = PriorityConfig(),
    val openTypes: OpenTypeConfig = OpenTypeConfig(),
    val openTypesExplicit: OpenTypeConfig = OpenTypeConfig(),
    val directShareTypes: DirectShareTypeConfig = DirectShareTypeConfig(),
    val hiddenFromApps: Set<String> = emptySet(),
    val groups: List<AppGroup> = emptyList(),
    val expandedAppKey: String? = null,
    val runtime: RuntimeStatus = RuntimeStatus()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ListCleanerApp
    val spaces = app.spaces.spaces
    val selectedSpace = app.spaces.selected
    val spaceScanState = app.spaces.scanState
    private val installedPackages = app.spaces.installedPackages

    fun selectSpace(userId: Int) {
        if (rootComponents.busy.value || !app.spaces.select(userId)) return
        val switched = adoptSpace(userId)
        viewModelScope.launch {
            completeSpaceSelection(userId, confirmRuntime = switched, forceCatalog = true)
        }
    }

    /**
     * Synchronous half of a space selection: every editor and lock store must already point at
     * the new space before the next user input can issue a space-checked write.
     */
    private fun adoptSpace(userId: Int): Boolean {
        val switched = app.rules.activeUser.value != userId
        candidateController.clearForSpaceChange()
        app.rules.switchSpace(userId)
        bulkLocks.notifySpaceChanged()
        rootComponents.switchSpace(userId)
        // The previous space's search must not leak into the new one.
        closeSearchInput()
        setFilter(null)
        return switched
    }

    /**
     * Asynchronous half of a space selection. Only a real switch waits for an immediate runtime
     * confirmation, and only when a session can receive it; the debounced revision sync that the
     * switch already scheduled then hits the fast return. The startup selection never forces a
     * full catalog rescan and never synchronizes before a session exists.
     */
    private suspend fun completeSpaceSelection(
        userId: Int,
        confirmRuntime: Boolean,
        forceCatalog: Boolean,
    ) {
        app.spaces.refreshInstalledPackages(userId)
        if (confirmRuntime && app.currentSession() != null) app.synchronize()
        refresh(forceCatalog = forceCatalog)
    }

    private val bulkLocks = BulkLockStore(app)
    private val rootComponents = RootComponentsController(app, viewModelScope)
    private val moduleRuntime = ModuleRuntimeController(app, viewModelScope)
    private val candidateController = CandidateController(app, viewModelScope)
    private val priorityEditor = PriorityEditorController(
        rules = app.rules,
        bulkLocks = bulkLocks,
        canEdit = ::canEdit,
    )
    private val diagnostics by lazy(LazyThreadSafetyMode.NONE) {
        DiagnosticController(
            app = app,
            scope = viewModelScope,
            stateProvider = { state.value },
            rootScanProvider = { rootComponents.scan.value },
            rootLastOperationProvider = { rootComponents.lastOperation },
        )
    }

    val componentScan = rootComponents.scan
    val componentBusy = rootComponents.busy
    val componentMessage = rootComponents.message
    internal val componentBatchProgress = rootComponents.batchProgress
    fun cancelComponentBatch() = rootComponents.cancelBatch()
    val componentRootNotice = rootComponents.rootNotice
    val bulkLockRevision: StateFlow<Long> = bulkLocks.revision


    val fileCheckStatus: StateFlow<String?> get() = diagnostics.fileCheckStatus
    val checkingFile: StateFlow<Boolean> get() = diagnostics.checkingFile
    val collectingDiagnostics: StateFlow<Boolean> get() = diagnostics.collectingDiagnostics
    val exportMessage: StateFlow<String?> get() = diagnostics.exportMessage

    fun dismissComponentRootNotice() = rootComponents.dismissRootNotice()
    fun refreshComponents() = rootComponents.refresh()
    fun lastScanDetails(): String = app.catalog.lastReport.takeLast(8_000)

    fun ensureComponentsFresh() = rootComponents.refreshIfStale()
    fun inspectFile(uri: Uri) = diagnostics.inspectFile(uri)
    fun exportDiagnostics(uri: Uri) = diagnostics.exportDiagnostics(uri)
    fun clearExportMessage() = diagnostics.clearExportMessage()

    private fun componentScopes(kind: CleanupKind?, item: RootComponent): List<String> =
        if (kind != null) {
            listOf(componentBulkLockScope(kind))
        } else {
            listOf(componentBulkLockScope(null), componentBulkLockScope(item.kind)).distinct()
        }

    internal fun isComponentBulkProtected(kind: CleanupKind?, item: RootComponent): Boolean =
        componentScopes(kind, item).any { scope ->
            bulkLocks.isProtected(scope, componentBulkLockAppId(item), item.id)
        }

    internal fun setComponentAppLocked(
        kind: CleanupKind?,
        appId: String,
        items: Collection<RootComponent>,
        locked: Boolean
    ) {
        val distinct = items.distinctBy { it.id }
        if (kind != null) {
            bulkLocks.setAppLocked(componentBulkLockScope(kind), appId, distinct.map { it.id }, locked)
            return
        }
        bulkLocks.setAppLocked(componentBulkLockScope(null), appId, distinct.map { it.id }, false)
        distinct.groupBy { it.kind }.forEach { (entryKind, scopedItems) ->
            bulkLocks.setAppLocked(
                componentBulkLockScope(entryKind),
                appId,
                scopedItems.map { it.id },
                locked
            )
        }
    }

    internal fun setComponentItemLocked(kind: CleanupKind?, item: RootComponent, locked: Boolean) {
        if (kind != null) {
            bulkLocks.setItemLocked(componentBulkLockScope(kind), item.id, locked)
            return
        }
        bulkLocks.setItemLocked(componentBulkLockScope(null), item.id, false)
        bulkLocks.setItemLocked(componentBulkLockScope(item.kind), item.id, locked)
    }

    fun changeComponentsDesired(kind: CleanupKind?, desired: Map<RootComponent, Boolean>) {
        val editable = desired.filter { (item, _) -> !isComponentBulkProtected(kind, item) }
        if (editable.isNotEmpty()) rootComponents.changeDesired(editable)
    }

    private val candidates = candidateController.candidates
    private val loading = candidateController.loading
    private val error = candidateController.error

    private val entryContext = MutableStateFlow(EntryContext())
    private val filter = entryContext.map { it.kind }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        null,
    )
    private val query = MutableStateFlow("")
    @OptIn(kotlinx.coroutines.FlowPreview::class)
    private val debouncedQuery = query.debounce(120).distinctUntilChanged()
    private val moduleStatus: StateFlow<ModuleStatus> = moduleRuntime.status
    private val expandedAppKey = MutableStateFlow<String?>(null)

    private data class PreparedCandidates(
        val candidates: List<ComponentCandidate>,
        val selected: Set<ComponentRule>,
        val groups: List<AppGroup>
    )

    private data class ListContent(
        val candidates: List<ComponentCandidate>,
        val filter: IntentKind?,
        val groups: List<AppGroup>,
        val selected: Set<ComponentRule> = emptySet(),
        )

    private data class RuntimeInputs(
        val module: ModuleStatus,
        val loading: Boolean,
        val error: String?,
        val content: ListContent,
        val runtime: RuntimeStatus,
    )

    private data class RuleInputs(
        val displayMode: DisplayMode,
        val modeOverrides: Map<IntentKind, DisplayMode> = emptyMap(),
        val priorities: PriorityConfig,
        val disabledEntryGroups: Set<com.yagay.ListCleaner.domain.EntryGroup> = emptySet(),
    val disabledEntryKinds: Set<com.yagay.ListCleaner.domain.IntentKind> = emptySet(),
        val diagnosticMode: Boolean,
        val hiddenFromApps: Set<String>,
        val openTypes: OpenTypeConfig,
        val directShareTypes: DirectShareTypeConfig = DirectShareTypeConfig(),
    )

    private data class ShellInputs(
        val syncStatus: String,
        val expandedAppKey: String?,
    )

    private val preparedCandidates = combine(
        candidates, app.rules.rules, app.rules.activeUser, installedPackages
    ) { scanned, selected, userId, installed ->
        val scopedCandidates = scanned
        val items = retainConfiguredCandidates(
            scopedCandidates,
            selected,
            app.getString(R.string.candidate_configured_not_observed)
        )
        PreparedCandidates(items, selected, baseAppGroups(items))
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        PreparedCandidates(emptyList(), emptySet(), emptyList())
    )

    private val grouped = combine(
        preparedCandidates, filter, debouncedQuery, UiPreferencesRuntime.flow
    ) { prepared, kind, text, preferences ->
        // Candidate visibility is never filtered at this layer. The V2 app list owns its own
        // app-level filter (V2AppFilter) and the entry dimension owns its display mode, both
        // visible to the user; a hidden candidate filter emptied the whole list with no control
        // to clear it.
        ListContent(
            prepared.candidates,
            kind,
            filterAppGroups(
                prepared.groups, prepared.selected, kind, text, UiFilter.ALL,
                preferences,
            ),
            prepared.selected,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        ListContent(emptyList(), null, emptyList())
    )

    private val runtimeInputs = combine(moduleStatus, loading, error, grouped, app.runtime) {
            module, isLoading, currentError, content, runtime ->
        RuntimeInputs(module, isLoading, currentError, content, runtime)
    }

    private val ruleInputs = combine(
        app.rules.displayMode,
        app.rules.priorities,
        app.rules.diagnosticMode,
        app.rules.hiddenFromApps,
        app.rules.openTypes,
    ) { displayMode, priorities, diagnosticMode, hiddenFromApps, openTypes ->
        RuleInputs(
            displayMode = displayMode,
            priorities = priorities,
            diagnosticMode = diagnosticMode,
            hiddenFromApps = hiddenFromApps,
            openTypes = openTypes,
        )
    }.combine(app.rules.directShareTypes) { input, types ->
        input.copy(directShareTypes = types)
    }.combine(app.rules.modeOverrides) { input, overrides ->
        input.copy(modeOverrides = overrides)
    }.combine(app.rules.disabledEntryGroups) { input, disabled ->
        input.copy(disabledEntryGroups = disabled)
    }.combine(app.rules.disabledEntryKinds) { input, kinds ->
        input.copy(disabledEntryKinds = kinds)
    }

    private val shellInputs = combine(
        app.syncStatus,
        expandedAppKey,
    ) { syncStatus, expanded ->
        ShellInputs(syncStatus, expanded)
    }

    val state: StateFlow<MainState> = combine(runtimeInputs, ruleInputs, shellInputs, query) {
            runtime, rules, shell, queryText ->
        val content = runtime.content
        MainState(
            module = runtime.module,
            loading = runtime.loading,
            error = runtime.error,
            candidates = content.candidates,
            selected = content.selected,
            runtime = runtime.runtime,
            displayMode = rules.displayMode,
            modeOverrides = rules.modeOverrides,
            disabledEntryGroups = rules.disabledEntryGroups,
            disabledEntryKinds = rules.disabledEntryKinds,
            filter = content.filter,
            query = queryText,
            priorities = rules.priorities,
            groups = content.groups,
            diagnosticMode = rules.diagnosticMode,
            syncStatus = shell.syncStatus,
            expandedAppKey = shell.expandedAppKey,
            hiddenFromApps = rules.hiddenFromApps,
            openTypes = effectiveOpenTypes(rules.openTypes, content.selected, rules.priorities),
            openTypesExplicit = rules.openTypes,
            directShareTypes = rules.directShareTypes,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MainState())

    init {
        // The session collector must not scan before the restored space is adopted, otherwise the
        // first scan would target user 0 and be discarded immediately afterwards.
        val spaceReady = CompletableDeferred<Unit>()
        viewModelScope.launch {
            try {
                app.spaces.refresh()
                val initialUserId = app.spaces.selected.value
                adoptSpace(initialUserId)
                spaceReady.complete(Unit)
                // The restored space is part of the same persisted configuration, so the session
                // binding performs the first transfer; startup adds no runtime confirmation of its own.
                completeSpaceSelection(initialUserId, confirmRuntime = false, forceCatalog = false)
            } finally {
                // Never strand the session collector if space discovery fails.
                spaceReady.complete(Unit)
            }
        }
        viewModelScope.launch {
            spaceReady.await()
            var detectedGeneration = Long.MIN_VALUE
            app.serviceSession.collectLatest { session ->
                // null is either the pre-bind state or a disconnect: there is nothing to refresh
                // and reading status would only publish a misleading disconnected frame.
                if (session == null) return@collectLatest
                // One binding generation triggers exactly one full detection and candidate
                // refresh; a repeated value of the same generation is not a new event.
                if (session.generation == detectedGeneration) return@collectLatest
                detectedGeneration = session.generation
                // A new binding generation is the only event that must re-run the full scope
                // detection; ordinary resumes use the lightweight status read instead. The
                // immediate configuration transfer is owned by ListCleanerApp's session
                // collector, so this path only reads status and refreshes candidates.
                val status = moduleRuntime.detect(sync = false)
                refresh()
                if (status.outdated) {
                    Log.i(TAG, "Older hook generation is still running; waiting for user action or reboot")
                }
            }
        }
    }

    fun setDiagnosticMode(enabled: Boolean) {
        // Diagnostic mode is a rule field: its revision schedules the runtime sync on its own.
        app.rules.setDiagnosticMode(enabled)
    }

    val systemUi: StateFlow<com.yagay.ListCleaner.domain.SystemUiConfig>
        get() = app.rules.systemUi

    /** Space-checked SystemUI edit; repository validates identity and writes under one lock. */
    fun setSystemUiForSpace(
        userId: Int,
        value: com.yagay.ListCleaner.domain.SystemUiConfig,
    ): Boolean {
        if (!canEdit() || selectedSpace.value != userId) return false
        return runCatching {
            app.rules.setSystemUiForSpace(userId, value)
        }.getOrDefault(false)
    }

    /** One Entry + LSPosed Modes transaction; the rule revision schedules the runtime sync. */
    fun applyModesForSpace(
        userId: Int,
        disabledKinds: Set<IntentKind>?,
    ): Boolean {
        if (!canEdit() || selectedSpace.value != userId) return false
        return runCatching {
            app.rules.applyModesForSpace(userId, disabledKinds)
        }.getOrDefault(false)
    }

    fun setSystemUi(value: com.yagay.ListCleaner.domain.SystemUiConfig): Boolean {
        if (!canEdit()) return false
        return runCatching {
            app.rules.setSystemUi(value)
            true
        }.getOrDefault(false)
    }

    fun setHiddenFromApps(packages: Set<String>) {
        app.rules.setHiddenFromApps(packages)
    }

    /** Candidate refresh only: scope detection and config sync are separate responsibilities. */
    fun refresh(forceCatalog: Boolean = false, manualProactive: Boolean = false) {
        candidateController.refresh(forceCatalog, manualProactive)
    }

    /** Explicit "re-check": full scope detection plus a runtime synchronization. */
    fun refreshModuleStatus() {
        moduleRuntime.refreshDetection()
    }

    fun resolveRecovery(restore: Boolean) {
        viewModelScope.launch {
            // Recovery persists the chosen configuration and publishes the resulting runtime
            // status itself; only the candidate catalog needs a follow-up refresh here.
            app.resolveRecovery(restore)
            refresh()
        }
    }

    private fun canEdit(): Boolean = app.rules.hasLocalConfiguration().also {
        if (!it) candidateController.showError(app.getString(R.string.editing_requires_recovery))
    }

    fun toggle(rule: ComponentRule) { if (canEdit()) app.rules.toggle(rule) }

    fun selectRules(rules: Collection<ComponentRule>, filter: IntentKind?, preset: OpenPreset?) =
        mutateRules(rules, filter, preset, SelectionOperation.SELECT)

    fun deselectRules(rules: Collection<ComponentRule>, filter: IntentKind?, preset: OpenPreset?) =
        mutateRules(rules, filter, preset, SelectionOperation.DESELECT)

    private fun mutateRules(
        rules: Collection<ComponentRule>,
        filter: IntentKind?,
        preset: OpenPreset?,
        operation: SelectionOperation,
    ) {
        if (!canEdit() || rules.isEmpty()) return
        val editable = rules.distinct().filterNot { isRuleBulkProtected(filter, preset, it) }
        if (editable.isEmpty()) return
        when (operation) {
            SelectionOperation.SELECT -> app.rules.setSelected(editable, true)
            SelectionOperation.DESELECT -> app.rules.setSelected(editable, false)
            SelectionOperation.INVERT -> app.rules.invertSelected(editable)
        }
    }

    private enum class SelectionOperation { SELECT, DESELECT, INVERT }

    private fun ruleScopes(filter: IntentKind?, preset: OpenPreset?, rule: ComponentRule): List<String> {
        if (filter != null) return listOf(ruleBulkLockScope(filter, preset))

        val scopes = linkedSetOf(ruleBulkLockScope(null, null), ruleBulkLockScope(rule.kind, null))
        if (rule.kind == IntentKind.OPEN) {
            // Indexed lookup plus a memo: this runs for every rule on every recomposition that
            // touches the groups, and each OPEN rule would otherwise re-run the evidence regexes
            // once per configured preset.
            val candidate = candidateById()[rule.id]
            if (candidate != null) {
                val openTypes = app.rules.openTypes.value
                openPresetsFor(candidate, openTypes).forEach { typedPreset ->
                    scopes += ruleBulkLockScope(IntentKind.OPEN, typedPreset)
                }
            }
        }
        return scopes.toList()
    }

    internal fun ruleBulkLockState(
        filter: IntentKind?,
        preset: OpenPreset?,
        appId: String,
        rules: Collection<ComponentRule>
    ): BulkLockState {
        val distinct = rules.distinctBy { it.id }
        if (distinct.isEmpty()) return BulkLockState.NONE
        val protectedCount = distinct.count { rule ->
            ruleScopes(filter, preset, rule).any { scope -> bulkLocks.isProtected(scope, appId, rule.id) }
        }
        return when {
            protectedCount == 0 -> BulkLockState.NONE
            protectedCount == distinct.size -> BulkLockState.FULL
            else -> BulkLockState.PARTIAL
        }
    }

    /**
     * Candidate lookup by rule id, rebuilt only when the candidate list itself changes.
     * [ruleScopes] runs for every rule on every recomposition that touches the groups, so a
     * linear scan per rule would make that pass quadratic in the candidate count.
     */
    /** Preset matches of one candidate, keyed by the candidate and the open-type config. */
    private var openPresetMemoFor: Pair<List<ComponentCandidate>, Any>? = null
    private var openPresetMemo: Map<String, List<OpenPreset>> = emptyMap()
    private fun openPresetsFor(
        candidate: ComponentCandidate,
        openTypes: OpenTypeConfig,
    ): List<OpenPreset> {
        val key = candidates.value to (openTypes.rules to openTypes.customDefinitions)
        if (openPresetMemoFor != key) {
            openPresetMemoFor = key
            openPresetMemo = emptyMap()
        }
        return openPresetMemo[candidate.rule.id] ?: run {
            val matched = openTypes.configuredPresets().filter { preset ->
                candidate.matchesOpenPreset(preset, openTypes.customDefinitions)
            }
            openPresetMemo = openPresetMemo + (candidate.rule.id to matched)
            matched
        }
    }

    private var indexedCandidatesFor: List<ComponentCandidate>? = null
    private var indexedCandidates: Map<String, ComponentCandidate> = emptyMap()
    private fun candidateById(): Map<String, ComponentCandidate> {
        val current = candidates.value
        if (indexedCandidatesFor !== current) {
            indexedCandidatesFor = current
            indexedCandidates = current.associateBy { it.rule.id }
        }
        return indexedCandidates
    }

    internal fun isRuleBulkProtected(filter: IntentKind?, preset: OpenPreset?, rule: ComponentRule): Boolean =
        ruleScopes(filter, preset, rule).any { scope -> bulkLocks.isProtected(scope, rule.packageName, rule.id) }

    internal fun setRuleAppLocked(
        filter: IntentKind?,
        preset: OpenPreset?,
        appId: String,
        rules: Collection<ComponentRule>,
        locked: Boolean
    ) {
        val distinct = rules.distinctBy { it.id }
        if (filter != null) {
            bulkLocks.setAppLocked(ruleBulkLockScope(filter, preset), appId, distinct.map { it.id }, locked)
            return
        }
        val ids = distinct.map { it.id }
        if (!locked) {
            distinct.flatMap { ruleScopes(null, null, it) }.distinct().forEach { scope ->
                bulkLocks.setAppLocked(scope, appId, ids, false)
            }
            return
        }

        bulkLocks.setAppLocked(ruleBulkLockScope(null, null), appId, ids, false)
        distinct.groupBy { it.kind }.forEach { (kind, scopedRules) ->
            bulkLocks.setAppLocked(ruleBulkLockScope(kind, null), appId, scopedRules.map { it.id }, true)
        }
    }

    internal fun setRuleItemLocked(filter: IntentKind?, preset: OpenPreset?, rule: ComponentRule, locked: Boolean) {
        if (filter != null) {
            bulkLocks.setItemLocked(ruleBulkLockScope(filter, preset), rule.id, locked)
            return
        }
        if (!locked) {
            ruleScopes(null, null, rule).forEach { scope -> bulkLocks.setItemLocked(scope, rule.id, false) }
            return
        }
        bulkLocks.setItemLocked(ruleBulkLockScope(null, null), rule.id, false)
        bulkLocks.setItemLocked(ruleBulkLockScope(rule.kind, null), rule.id, true)
    }

    fun setDisabledEntryKinds(kinds: Set<com.yagay.ListCleaner.domain.IntentKind>) {
        if (canEdit()) app.rules.setDisabledEntryKinds(kinds)
    }
    fun setDisabledEntryGroups(groups: Set<com.yagay.ListCleaner.domain.EntryGroup>) {
        if (canEdit()) app.rules.setDisabledEntryGroups(groups)
    }
    fun setDisplayMode(value: DisplayMode) { if (canEdit()) app.rules.setDisplayMode(value) }
    fun setKindDisplayMode(kind: IntentKind, value: DisplayMode?) {
        if (canEdit()) app.rules.setKindDisplayMode(kind, value)
    }
    fun setFilter(value: IntentKind?) { entryContext.update { it.withKind(value) } }

    /**
     * Clear the live search input without touching the per-page memory. Navigation and other
     * implicit dismissals use this so returning to a page restores what the user typed there.
     */
    fun closeSearchInput() {
        query.value = ""
    }
    /** Preserve the existing rule JSON format while adding optional manager-only preferences. */
    private fun backupExtras(content: String): Pair<org.json.JSONObject?, List<String>?> {
        val backup = org.json.JSONObject(content)
        val appearance = if (backup.has("uiPreferences")) {
            require(backup.opt("uiPreferences") is org.json.JSONObject)
            backup.getJSONObject("uiPreferences").also(UiPreferencesStore::validateSnapshot)
        } else null
        val locks = if (backup.has("bulkActionLocks")) {
            val array = backup.optJSONArray("bulkActionLocks")
                ?: throw IllegalArgumentException("Invalid bulk-action locks")
            require(array.length() <= 20_000)
            List(array.length()) { index -> array.getString(index) }
                .also(bulkLocks::validateSnapshot)
        } else null
        return appearance to locks
    }

    fun inspectSpaceBackup(content: String): com.yagay.ListCleaner.data.SpaceBackupInspection {
        require(content.length <= MAX_BACKUP_CHARS)
        return app.rules.inspectSpaces(content)
    }

    fun exportSpacesJson(userIds: Set<Int>, includeRootReference: Boolean = true): String {
        require(userIds.isNotEmpty())
        val detected = app.spaces.spaces.value
        require(userIds.all { id -> detected.any { it.userId == id } }) {
            "An Android user was removed during backup"
        }
        val names = detected.associate { it.userId to it.title }
        val rootKeys = if (includeRootReference)
            com.yagay.ListCleaner.data.PersistentComponentStore(app).disabledKeys() else emptySet()
        return app.rules.exportSpaces(userIds, names, rootKeys)
    }

    fun importMappedSpaces(content: String, targets: Map<Int, Int>) {
        require(content.length <= MAX_BACKUP_CHARS)
        require(targets.values.all { id -> app.spaces.spaces.value.any { it.userId == id } }) {
            "Target Android user is no longer available"
        }
        app.rules.importSpaces(content, targets)
        // The backup never imports executable Root actions or overwrites global UI preferences.
        // A restore must reach the hooked process immediately, not only after the debounce.
        if (app.currentSession() != null) viewModelScope.launch { app.synchronize() }
        refresh(forceCatalog = true)
    }

    fun previewImportJson(content: String): com.yagay.ListCleaner.data.BackupImportPreview {
        require(content.length <= MAX_BACKUP_CHARS)
        backupExtras(content)
        return app.rules.previewImportJson(content)
    }

    fun exportJson(): String {
        val backup = org.json.JSONObject(app.rules.exportJson())
        backup.put("uiPreferences", UiPreferencesStore.exportSnapshot(app))
        backup.put("bulkActionLocks", org.json.JSONArray().apply {
            bulkLocks.exportSnapshot().sorted().forEach { put(it) }
        })
        return backup.toString(2).also { require(it.length <= MAX_BACKUP_CHARS) }
    }

    fun importJson(content: String) {
        require(content.length <= MAX_BACKUP_CHARS)
        val (appearance, locks) = backupExtras(content)
        app.rules.previewImportJson(content)
        // The legacy backup spans three stores. Keep a full checkpoint so a failure
        // in a later store does not leave rules, appearance and locks half-imported.
        val rulesBefore = app.rules.createSpaceCheckpoint()
        val appearanceBefore = UiPreferencesStore.exportSnapshot(app)
        val locksBefore = bulkLocks.exportSnapshot()
        try {
            app.rules.importJson(content)
            if (appearance != null) UiPreferencesStore.importSnapshot(app, appearance)
            if (locks != null) bulkLocks.restoreSnapshot(locks)
            else bulkLocks.reloadFromDisk()
        } catch (failure: Exception) {
            // Attempt every rollback even when an earlier rollback fails, and expose
            // the original failure with any rollback errors attached.
            listOf<() -> Unit>(
                { app.rules.restoreSpaceCheckpoint(rulesBefore) },
                { UiPreferencesStore.importSnapshot(app, appearanceBefore) },
                { bulkLocks.restoreSnapshot(locksBefore) },
            ).forEach { rollback ->
                try {
                    rollback()
                } catch (rollbackFailure: Exception) {
                    failure.addSuppressed(rollbackFailure)
                }
            }
            throw failure
        }
    }
    fun setComponentTitle(ruleId: String, title: String?) {
        if (canEdit()) app.rules.setComponentTitle(ruleId, title)
    }

    fun setComponentOrder(kind: IntentKind, order: List<String>) {
        if (canEdit()) app.rules.setComponentOrder(kind, order)
    }

    fun applyPriorityDraft(kind: IntentKind, expected: List<String>, desired: List<String>, lockScope: String): Boolean =
        priorityEditor.applyKindDraft(kind, expected, desired, lockScope)

    fun requestScope() = moduleRuntime.requestScope()

    companion object {
        const val MAX_BACKUP_CHARS = RuleRepository.MAX_BACKUP_CHARS
        private const val TAG = "ListCleaner.ViewModel"
    }
}

