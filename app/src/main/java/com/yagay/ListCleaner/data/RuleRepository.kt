package com.yagay.ListCleaner.data

import android.content.Context
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.domain.AndroidUid
import com.yagay.ListCleaner.domain.BrowserLinkConfig
import com.yagay.ListCleaner.domain.ComponentRule
import com.yagay.ListCleaner.domain.DisplayMode
import com.yagay.ListCleaner.domain.IntentKind
import com.yagay.ListCleaner.domain.isSelectableEntryKind
import com.yagay.ListCleaner.domain.ModuleConfig
import com.yagay.ListCleaner.domain.OpenTypeConfig
import com.yagay.ListCleaner.domain.PackageIdentity
import com.yagay.ListCleaner.domain.PriorityConfig
import com.yagay.ListCleaner.domain.RuleBackup
import com.yagay.ListCleaner.domain.MultiSpaceBackup
import com.yagay.ListCleaner.domain.SpaceBackupEntry
import com.yagay.ListCleaner.domain.VisibilityCompatConfig
import com.yagay.ListCleaner.domain.VisibilityScope
import com.yagay.ListCleaner.domain.UserSpaceRules
import com.yagay.ListCleaner.domain.LegacyDirectShareRuleCleanup
import com.yagay.ListCleaner.domain.toSpaceRules
import com.yagay.ListCleaner.domain.EntryGroup
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class BackupImportPreview(val total: Int, val added: Int, val removed: Int, val version: Int)

data class SpaceBackupPreview(
    val sourceUserId: Int,
    val sourceName: String,
    val rules: Int,
    val rootDisabledRecords: Int,
)

data class SpaceBackupInspection(
    val version: Int,
    val spaces: List<SpaceBackupPreview>,
    /** True for a legacy single-space [RuleBackup] archive (v1–14), false for [MultiSpaceBackup]. */
    val legacySingleSpace: Boolean = false,
)

/**
 * A portable archive without the multi-space discriminator is a legacy single-space [RuleBackup].
 * Malformed or non-string discriminators are treated as legacy so the caller keeps reporting the
 * same version/validation errors it always did.
 */
internal fun isLegacySingleSpaceArchive(root: JsonObject): Boolean =
    (root["format"] as? JsonPrimitive)?.contentOrNull != MultiSpaceBackup.FORMAT

class RuleRepository(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(LOCAL_PREFS, Context.MODE_PRIVATE)
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }
    // v13 discriminator and version MUST be present, even though their Kotlin fields have defaults.
    private val portableBackupJson = Json { prettyPrint = true; ignoreUnknownKeys = true; encodeDefaults = true }
    // SharedPreferences returns a stable string until a write. Validate a given snapshot only
    // once so repeated runtime handshakes do not decode megabytes of JSON. Declared before
    // [initialConfig] because the construction path seeds it with the value it already decoded.
    private var validatedLocalJson: String? = null
    private var validatedLocalResult: Boolean = false
    private var localSnapshotKey: LocalSnapshotKey? = null
    private var localSnapshotCache: ModuleConfig? = null
    private var remoteSnapshotEpoch = 0L
    private var remoteSnapshotCache: RemoteSnapshotCache? = null
    private val initialConfig = prepareInitialConfig(loadInitialConfig())
    /** Each Android user has independent rules; 0 is always the legacy-compatible base. */
    private val storedSpaces = mutableMapOf<Int, UserSpaceRules>().apply {
        put(0, initialConfig.toSpaceRules())
        putAll(initialConfig.userSpaces)
    }
    private var activeUserId = 0
    private val mutableActiveUser = MutableStateFlow(0)
    val activeUser: StateFlow<Int> = mutableActiveUser.asStateFlow()
    private val derivedVisibility = mutableMapOf<Int, Map<VisibilityScope, Set<String>>>()
    val selectedUserId: Int get() = activeUserId

    @Synchronized fun switchSpace(userId: Int) {
        require(userId in 0..99999)
        if (userId == activeUserId) return
        storedSpaces[activeUserId] = localSnapshot().toSpaceRules()
        derivedVisibility[activeUserId] = mutableVisibilityFullPackages.value
        activeUserId = userId
        val next = storedSpaces[userId] ?: UserSpaceRules()
        mutableRules.value = next.rules.mapNotNull { ComponentRule.fromId(it.id) }.toSet()
        mutableMode.value = next.mode
        mutableModeOverrides.value = next.modeOverrides
        mutableDisabledEntryGroups.value = next.disabledEntryGroups
        mutableDisabledEntryKinds.value = next.disabledEntryKinds
        mutablePriorities.value = next.priorities
        mutableOpenTypes.value = next.openTypes
        mutableDirectShareTypes.value = next.directShareTypes
        mutableBrowserLinks.value = next.browserLinks
        mutableDiagnostic.value = next.diagnostic
        mutableHiddenFromApps.value = next.hiddenFromApps
        mutableSystemUi.value = next.systemUi
        mutableVisibilityScopes.value = next.visibilityCompat.scopes
        mutableVisibilityFullPackages.value = derivedVisibility[userId].orEmpty()
        remoteSnapshotEpoch++
        // A switch only re-orders per-user settings that every edit already persisted, so it must
        // not write: a write here would materialize a local configuration and silently skip the
        // pending remote-recovery decision on a fresh install. The revision bump is what triggers
        // the unified runtime synchronization.
        // Publish the user identity after all per-user StateFlows are loaded.
        mutableActiveUser.value = userId
        mutableRevision.value++
    }

    private val mutableRules = MutableStateFlow(initialConfig.rules.mapNotNull { ComponentRule.fromId(it.id) }.toSet())
    private val mutableMode = MutableStateFlow(initialConfig.mode)
    private val mutableModeOverrides = MutableStateFlow(initialConfig.modeOverrides)
    private val mutableDisabledEntryGroups = MutableStateFlow(initialConfig.disabledEntryGroups)
    private val mutableDisabledEntryKinds = MutableStateFlow(initialConfig.disabledEntryKinds)
    private val mutablePriorities = MutableStateFlow(initialConfig.priorities)
    private val mutableOpenTypes = MutableStateFlow(initialConfig.openTypes)
    private val mutableDirectShareTypes = MutableStateFlow(initialConfig.directShareTypes)
    private val mutableBrowserLinks = MutableStateFlow(initialConfig.browserLinks)
    private val mutableDiagnostic = MutableStateFlow(initialConfig.diagnostic)
    private val mutableHiddenFromApps = MutableStateFlow(initialConfig.hiddenFromApps)
    private val mutableSystemUi = MutableStateFlow(initialConfig.systemUi)
    private val mutableVisibilityScopes = MutableStateFlow(initialConfig.visibilityCompat.scopes)
    private val mutableVisibilityFullPackages = MutableStateFlow<Map<VisibilityScope, Set<String>>>(emptyMap())

    val openTypes: StateFlow<OpenTypeConfig> = mutableOpenTypes.asStateFlow()
    val directShareTypes: StateFlow<com.yagay.ListCleaner.domain.DirectShareTypeConfig> = mutableDirectShareTypes.asStateFlow()
    val browserLinks: StateFlow<BrowserLinkConfig> = mutableBrowserLinks.asStateFlow()
    val hiddenFromApps: StateFlow<Set<String>> = mutableHiddenFromApps.asStateFlow()
    val systemUi: StateFlow<com.yagay.ListCleaner.domain.SystemUiConfig> =
        mutableSystemUi.asStateFlow()
    val visibilityScopes: StateFlow<Set<VisibilityScope>> = mutableVisibilityScopes.asStateFlow()
    val rules: StateFlow<Set<ComponentRule>> = mutableRules.asStateFlow()
    val displayMode: StateFlow<DisplayMode> = mutableMode.asStateFlow()
    val modeOverrides: StateFlow<Map<IntentKind, DisplayMode>> = mutableModeOverrides.asStateFlow()
    val disabledEntryGroups: StateFlow<Set<EntryGroup>> = mutableDisabledEntryGroups.asStateFlow()
    val disabledEntryKinds: StateFlow<Set<IntentKind>> = mutableDisabledEntryKinds.asStateFlow()
    val priorities: StateFlow<PriorityConfig> = mutablePriorities.asStateFlow()
    val diagnosticMode: StateFlow<Boolean> = mutableDiagnostic.asStateFlow()
    private val mutableRevision = MutableStateFlow(0L)
    val revision: StateFlow<Long> = mutableRevision.asStateFlow()
    init {
        if (!prefs.contains(KEY_LOCAL_CONFIG) && hasLegacyLocalConfiguration()) {
            persistLocalSnapshot()
        }
    }

    private fun hasLegacyLocalConfiguration(): Boolean =
        prefs.contains(KEY_INITIALIZED) || prefs.contains(KEY_RULES) || prefs.contains(KEY_DISPLAY_MODE) ||
            prefs.contains(KEY_BLACKLIST) || prefs.contains(KEY_PRIORITIES) ||
            prefs.contains(KEY_HIDDEN_FROM_APPS) || prefs.contains(KEY_OPEN_TYPES) ||
            prefs.contains(KEY_BROWSER_LINKS) || prefs.contains(KEY_VISIBILITY_SCOPES) ||
            prefs.contains(KEY_TILES) || prefs.contains(KEY_DEFAULT_OPEN)

    /** Result of the one construction-time read, so the stored JSON is never decoded twice. */
    private class InitialLoad(
        val config: ModuleConfig,
        val storedJson: String?,
        val storedJsonValid: Boolean,
    )

    /**
     * One-time upgrade of data written by earlier versions, applied as a single non-blocking
     * write: startup must never fsync on the main thread, and both migration markers land in the
     * same file transaction as the configuration they describe. Re-running an interrupted
     * migration is idempotent, so an asynchronous write is safe.
     */
    private fun prepareInitialConfig(load: InitialLoad): ModuleConfig {
        // Remember what construction already decoded: the stored JSON is either the configuration
        // validated above or a corrupt value that must keep being reported as corrupt.
        load.storedJson?.let { stored ->
            validatedLocalJson = stored
            validatedLocalResult = load.storedJsonValid
        }
        val hideSelectedDefaultApplied = prefs.getBoolean(KEY_PROFILE_DEFAULT_V1, false)
        val directShareCleanupApplied = prefs.getBoolean(KEY_DIRECT_SHARE_LEGACY_CLEANUP_V1, false)
        val storedJsonCorrupt = load.storedJson != null && !load.storedJsonValid
        val canonical = load.config.copy(
            rules = load.config.rules.mapNotNull { ComponentRule.fromId(it.id) }.toSet(),
            userSpaces = load.config.userSpaces.mapValues { (_, space) ->
                space.copy(rules = space.rules.mapNotNull { ComponentRule.fromId(it.id) }.toSet())
            }
        )
        if (hideSelectedDefaultApplied && directShareCleanupApplied) return canonical
        if (storedJsonCorrupt) {
            // A corrupt snapshot must never be overwritten here: recovery still has to report it.
            // Both markers stay unset, so the one-time migrations run against whatever valid
            // configuration a later recovery or edit persists.
            return canonical
        }
        // One-time upgrade of the old implicit SHOW_ALL profile default.
        // Leave explicit SHOW_SELECTED choices intact.
        val upgraded = if (hideSelectedDefaultApplied) canonical else canonical.copy(
            mode = if (canonical.mode == DisplayMode.SHOW_ALL) DisplayMode.HIDE_SELECTED else canonical.mode,
            userSpaces = canonical.userSpaces.mapValues { (_, space) ->
                if (space.mode == DisplayMode.SHOW_ALL) space.copy(mode = DisplayMode.HIDE_SELECTED) else space
            }
        )
        // The first start of this version retires every previously selected Direct Share rule
        // across user spaces. Later newly selected Direct Share targets must survive restarts.
        val migrated = if (directShareCleanupApplied) upgraded
        else LegacyDirectShareRuleCleanup.remove(upgraded).validated()
        val encoded = json.encodeToString(ModuleConfig.serializer(), migrated)
        prefs.edit()
            .putString(KEY_LOCAL_CONFIG, encoded)
            .putBoolean(KEY_PROFILE_DEFAULT_V1, true)
            .putBoolean(KEY_DIRECT_SHARE_LEGACY_CLEANUP_V1, true)
            .apply()
        validatedLocalJson = encoded
        validatedLocalResult = true
        return migrated
    }

    private fun loadInitialConfig(): InitialLoad {
        prefs.getString(KEY_LOCAL_CONFIG, null)?.let { encoded ->
            if (encoded.length <= MAX_BACKUP_CHARS) {
                runCatching {
                    json.decodeFromString(ModuleConfig.serializer(), encoded)
                        .copy(managerAppId = -1, rootDisabledComponents = null)
                        .validated()
                }.getOrNull()?.let { return InitialLoad(it, encoded, storedJsonValid = true) }
            }
            // Corrupt or oversized: keep the raw value so construction is not repeated and the
            // corruption stays visible to recovery.
            return loadLegacyConfig(encoded)
        }
        return loadLegacyConfig(null)
    }

    private fun loadLegacyConfig(storedJson: String?): InitialLoad {
        val legacyRules = prefs.getStringSet(KEY_RULES, emptySet()).orEmpty()
            .mapNotNull(ComponentRule::fromId).toSet()
        val legacyMode = DisplayMode.fromStored(
            prefs.getString(KEY_DISPLAY_MODE, null),
            prefs.getBoolean(KEY_BLACKLIST, true),
        )
        val legacyPriorities = runCatching {
            json.decodeFromString(PriorityConfig.serializer(), prefs.getString(KEY_PRIORITIES, null) ?: "{}")
                .validated()
        }.getOrDefault(PriorityConfig())
        val legacyOpenTypes = runCatching {
            json.decodeFromString(OpenTypeConfig.serializer(), prefs.getString(KEY_OPEN_TYPES, null) ?: "{}")
                .validated()
        }.getOrDefault(OpenTypeConfig())
        val legacyBrowserLinks = runCatching {
            json.decodeFromString(BrowserLinkConfig.serializer(), prefs.getString(KEY_BROWSER_LINKS, null) ?: "{}")
                .validated()
        }.getOrDefault(BrowserLinkConfig())
        val legacyHidden = sanitizeHiddenAppsForLoad(
            prefs.getStringSet(KEY_HIDDEN_FROM_APPS, emptySet()).orEmpty()
        )
        val legacyScopes = prefs.getStringSet(KEY_VISIBILITY_SCOPES, emptySet()).orEmpty()
            .mapNotNull { name -> runCatching { VisibilityScope.valueOf(name) }.getOrNull() }
            .toSet()
        return InitialLoad(
            ModuleConfig(
                rules = legacyRules,
                mode = legacyMode,
                priorities = legacyPriorities,
                diagnostic = prefs.getBoolean(KEY_DIAGNOSTIC, false),
                hiddenFromApps = legacyHidden,
                openTypes = legacyOpenTypes,
                browserLinks = legacyBrowserLinks,
                visibilityCompat = VisibilityCompatConfig(scopes = legacyScopes),
            ).validated(),
            storedJson = storedJson,
            storedJsonValid = false,
        )
    }

    /**
     * A corrupt local JSON value must not masquerade as a valid configuration: doing so
     * can cause an empty legacy fallback to overwrite recoverable remote rules.
     */
    @Synchronized
    private fun validStoredSnapshot(): Boolean {
        val encoded = prefs.getString(KEY_LOCAL_CONFIG, null) ?: return false
        if (encoded === validatedLocalJson || encoded == validatedLocalJson) {
            return validatedLocalResult
        }
        val valid = encoded.length <= MAX_BACKUP_CHARS && runCatching {
            json.decodeFromString(ModuleConfig.serializer(), encoded).validated()
        }.isSuccess
        validatedLocalJson = encoded
        validatedLocalResult = valid
        return valid
    }

    fun hasCorruptLocalConfiguration(): Boolean =
        prefs.contains(KEY_LOCAL_CONFIG) && !validStoredSnapshot()

    fun hasLocalConfiguration(): Boolean =
        if (prefs.contains(KEY_LOCAL_CONFIG)) validStoredSnapshot()
        else hasLegacyLocalConfiguration()

    @Synchronized fun markInitialized() {
        persistLocalSnapshot()
    }

    @Synchronized fun restoreRemote(config: ModuleConfig) {
        // Recovery must preserve the selected Android profile. Resetting activeUserId to 0
        // while the UI still displays user 10 makes the next edit silently modify user 0.
        val verified = config.validated()
        val restored = mutableMapOf(0 to verified.toSpaceRules()).apply {
            putAll(verified.userSpaces)
        }
        replaceSpaceSettings(restored, restored.keys, replaceAll = true)
    }

    /**
     * Publish every space atomically, never just the one currently displayed in the UI.
     * The validated result is cached per local snapshot instance and per space/visibility
     * epoch so one synchronize pass does not rebuild and re-validate the same config twice.
     */
    @Synchronized fun remoteSnapshot(): ModuleConfig {
        val local = localSnapshot()
        remoteSnapshotCache?.let { cached ->
            if (cached.epoch == remoteSnapshotEpoch && cached.userId == activeUserId &&
                cached.local === local) return cached.config
        }
        val active = local.copy(
            visibilityCompat = VisibilityCompatConfig(
                scopes = mutableVisibilityScopes.value.toSet(),
                fullPackages = mutableVisibilityFullPackages.value.mapValues { it.value.toSet() }
            )
        ).toSpaceRules()
        val all = storedSpaces.toMutableMap()
        all[activeUserId] = active
        val scoped = all.mapValues { (userId, space) ->
            val full = if (userId == activeUserId) mutableVisibilityFullPackages.value
                       else derivedVisibility[userId].orEmpty()
            space.copy(visibilityCompat = VisibilityCompatConfig(
                scopes = space.visibilityCompat.scopes,
                fullPackages = full,
            ))
        }
        val primary = (scoped[0] ?: UserSpaceRules()).toModuleConfig()
        val config = primary.copy(
            managerAppId = AndroidUid.appId(android.os.Process.myUid()),
            userSpaces = scoped.filterKeys { it != 0 },
        ).validated()
        remoteSnapshotCache = RemoteSnapshotCache(remoteSnapshotEpoch, activeUserId, local, config)
        return config
    }

    private class RemoteSnapshotCache(
        val epoch: Long,
        val userId: Int,
        val local: ModuleConfig,
        val config: ModuleConfig,
    )

    /** Every observable field that [localSnapshot] folds into one validated config. */
    private data class LocalSnapshotKey(
        val rules: Set<ComponentRule>,
        val mode: DisplayMode,
        val modeOverrides: Map<IntentKind, DisplayMode>,
        val disabledEntryGroups: Set<EntryGroup>,
        val disabledEntryKinds: Set<IntentKind>,
        val priorities: PriorityConfig,
        val diagnostic: Boolean,
        val hiddenFromApps: Set<String>,
        val systemUi: com.yagay.ListCleaner.domain.SystemUiConfig,
        val openTypes: OpenTypeConfig,
        val directShareTypes: com.yagay.ListCleaner.domain.DirectShareTypeConfig,
        val browserLinks: BrowserLinkConfig,
        val visibilityScopes: Set<VisibilityScope>,
    )

    /**
     * One validated snapshot per observable state. Repeated reads (space switch, persistence,
     * runtime handshakes) reuse it instead of re-running the full legacy migration chain.
     */
    private fun localSnapshot(): ModuleConfig {
        val key = LocalSnapshotKey(
            mutableRules.value,
            mutableMode.value,
            mutableModeOverrides.value,
            mutableDisabledEntryGroups.value,
            mutableDisabledEntryKinds.value,
            mutablePriorities.value,
            mutableDiagnostic.value,
            mutableHiddenFromApps.value,
            mutableSystemUi.value,
            mutableOpenTypes.value,
            mutableDirectShareTypes.value,
            mutableBrowserLinks.value,
            mutableVisibilityScopes.value,
        )
        if (key == localSnapshotKey) localSnapshotCache?.let { return it }
        val computed = ModuleConfig(
            rules = key.rules.toSet(),
            mode = key.mode,
            modeOverrides = key.modeOverrides,
            disabledEntryGroups = key.disabledEntryGroups,
            disabledEntryKinds = key.disabledEntryKinds,
            priorities = key.priorities,
            diagnostic = key.diagnostic,
            hiddenFromApps = key.hiddenFromApps.toSet(),
            systemUi = key.systemUi,
            openTypes = key.openTypes,
            directShareTypes = key.directShareTypes,
            browserLinks = key.browserLinks,
            visibilityCompat = VisibilityCompatConfig(scopes = key.visibilityScopes.toSet()),
        ).validated()
        localSnapshotKey = key
        localSnapshotCache = computed
        return computed
    }

    private fun persistPrepared(config: ModuleConfig, durable: Boolean = false) {
        val local = config.copy(
            managerAppId = -1,
            rootDisabledComponents = null,
            visibilityCompat = VisibilityCompatConfig(scopes = config.visibilityCompat.scopes.toSet()),
            userSpaces = emptyMap(),
        ).validated()
        val previous = storedSpaces[activeUserId]
        try {
            storedSpaces[activeUserId] = local.toSpaceRules()
            remoteSnapshotEpoch++
            val primary = (storedSpaces[0] ?: UserSpaceRules()).toModuleConfig()
                .copy(userSpaces = storedSpaces.filterKeys { it != 0 }).validated()
            val encoded = json.encodeToString(ModuleConfig.serializer(), primary)
            val edit = prefs.edit()
                .putString(KEY_LOCAL_CONFIG, encoded)
                .putBoolean(KEY_INITIALIZED, true)
                .remove(KEY_TILES)
                .remove(KEY_DEFAULT_OPEN)
            if (durable) {
                check(edit.commit()) { "Failed to commit Modes configuration" }
            } else {
                edit.apply()
            }
            validatedLocalJson = encoded
            validatedLocalResult = true
        } catch (failure: Exception) {
            // Failed validation or durable disk persistence must not silently
            // leave a different in-memory user-space snapshot behind.
            if (previous == null) storedSpaces.remove(activeUserId)
            else storedSpaces[activeUserId] = previous
            throw failure
        }
    }

    private fun persistLocalSnapshot() = persistPrepared(localSnapshot())

    /**
     * Apply all Modes changes for one user in a single local snapshot.
     * Null means unchanged, never "clear". Keeping the user check inside the
     * synchronized repository lock prevents a space switch between validation
     * and the write. Existing surface selections and priorities are preserved.
     */
    @Synchronized fun applyModesForSpace(
        userId: Int,
        disabledKinds: Set<IntentKind>?,
    ): Boolean {
        if (userId != activeUserId) return false
        val current = localSnapshot()
        val next = current.withModeDisables(disabledKinds)
        if (next == current) return true
        persistPrepared(next, durable = true)
        mutableDisabledEntryKinds.value = next.disabledEntryKinds
        mutableDisabledEntryGroups.value = next.disabledEntryGroups
        mutableSystemUi.value = next.systemUi
        mutableRevision.value++
        return true
    }

    /** Space-checked replacement for asynchronous UI edits of SystemUI policies. */
    @Synchronized fun setSystemUiForSpace(
        userId: Int,
        value: com.yagay.ListCleaner.domain.SystemUiConfig,
    ): Boolean {
        if (userId != activeUserId) return false
        setSystemUi(value)
        return true
    }

    @Synchronized fun setSystemUi(value: com.yagay.ListCleaner.domain.SystemUiConfig) {
        val validated = value.validated()
        if (validated == mutableSystemUi.value) return
        mutableSystemUi.value = validated
        persistLocalSnapshot()
        mutableRevision.value++
    }

    @Synchronized fun setHiddenFromApps(packages: Set<String>) {
        val valid = normalizeHiddenApps(packages)
        if (valid == mutableHiddenFromApps.value) return
        mutableHiddenFromApps.value = valid
        persistLocalSnapshot()
        mutableRevision.value++
    }

    /** Derived from the current candidate catalog. Not backed up; rebuilt after scans/rule changes. */
    @Synchronized fun setVisibilityFullPackages(userId: Int, packages: Map<VisibilityScope, Set<String>>) {
        // Catalog discovery is asynchronous. A result started in the previous profile may
        // arrive after switching; never publish it into the newly selected user's policy.
        if (userId != activeUserId) return
        val next = VisibilityCompatConfig(fullPackages = packages).validated().fullPackages
            .mapValues { it.value.toSet() }
        if (next == mutableVisibilityFullPackages.value) return
        mutableVisibilityFullPackages.value = next
        derivedVisibility[activeUserId] = next
        remoteSnapshotEpoch++
        mutableRevision.value++
    }

    @Synchronized fun setDiagnosticMode(enabled: Boolean) {
        if (mutableDiagnostic.value == enabled) return
        mutableDiagnostic.value = enabled
        persistLocalSnapshot()
        mutableRevision.value++
    }

    @Synchronized fun setPriority(kind: IntentKind, packages: List<String>) {
        val next = mutablePriorities.value.copy(apps = mutablePriorities.value.apps.toMutableMap().apply {
            if (packages.isEmpty()) remove(kind) else put(kind, packages.toList())
        }).validated()
        if (next == mutablePriorities.value) return
        mutablePriorities.value = next
        persistLocalSnapshot()
        mutableRevision.value++
    }

    @Synchronized fun setComponentOrder(kind: IntentKind, order: List<String>) {
        val next = mutablePriorities.value.copy(
            componentOrder = mutablePriorities.value.componentOrder.toMutableMap().apply {
                if (order.isEmpty()) remove(kind) else put(kind, order.toList())
            }
        ).validated()
        if (next == mutablePriorities.value) return
        mutablePriorities.value = next
        persistLocalSnapshot()
        mutableRevision.value++
    }

    @Synchronized fun setComponentTitle(ruleId: String, title: String?) {
        val parsed = requireNotNull(ComponentRule.fromId(ruleId)) {
            appContext.getString(R.string.repo_invalid_component_id)
        }
        require(parsed.id == ruleId) { appContext.getString(R.string.repo_component_id_not_normalized) }
        val trimmed = title?.trim().orEmpty()
        val titles = mutablePriorities.value.titles.toMutableMap().apply {
            if (trimmed.isEmpty()) remove(ruleId) else put(ruleId, trimmed)
        }
        val next = mutablePriorities.value.copy(titles = titles).validated()
        if (next == mutablePriorities.value) return
        mutablePriorities.value = next
        persistLocalSnapshot()
        mutableRevision.value++
    }

    @Synchronized fun toggle(rule: ComponentRule) {
        require(rule.isValid()) { appContext.getString(R.string.repo_invalid_component_rule) }
        val canonical = requireNotNull(ComponentRule.fromId(rule.id))
        updateRules(mutableRules.value.toMutableSet().apply { if (!add(canonical)) remove(canonical) }.toSet())
    }

    @Synchronized fun setSelected(rules: Collection<ComponentRule>, selected: Boolean) {
        val valid = rules.filter(ComponentRule::isValid).mapNotNull { ComponentRule.fromId(it.id) }
        val next = mutableRules.value.toMutableSet().apply {
            if (selected) addAll(valid) else removeAll(valid.toSet())
        }.toSet()
        updateRules(next)
    }

    @Synchronized fun invertSelected(rules: Collection<ComponentRule>) {
        val valid = rules.filter(ComponentRule::isValid).mapNotNull { ComponentRule.fromId(it.id) }.distinct()
        if (valid.isEmpty()) return
        updateRules(mutableRules.value.toMutableSet().apply {
            valid.forEach { rule -> if (!add(rule)) remove(rule) }
        }.toSet())
    }

    @Synchronized fun setDisabledEntryKinds(kinds: Set<IntentKind>) {
        require(kinds.all { it.isSelectableEntryKind() })
        if (kinds == mutableDisabledEntryKinds.value && mutableDisabledEntryGroups.value.isEmpty()) return
        mutableDisabledEntryKinds.value = kinds.toSet()
        mutableDisabledEntryGroups.value = emptySet() // migrate legacy grouped disablement
        persistLocalSnapshot()
        mutableRevision.value++
    }

    @Synchronized fun setDisabledEntryGroups(groups: Set<EntryGroup>) {
        if (groups == mutableDisabledEntryGroups.value) return
        mutableDisabledEntryGroups.value = groups.toSet()
        persistLocalSnapshot()
        mutableRevision.value++
    }

    @Synchronized fun setKindDisplayMode(kind: IntentKind, value: DisplayMode?) {
        require(kind.isSelectableEntryKind())
        val next = mutableModeOverrides.value.toMutableMap().apply {
            if (value == null) remove(kind) else put(kind, value)
        }.toMap()
        if (next == mutableModeOverrides.value) return
        mutableModeOverrides.value = next
        persistLocalSnapshot()
        mutableRevision.value++
    }

    @Synchronized fun setDisplayMode(value: DisplayMode) {
        if (mutableMode.value == value) return
        mutableMode.value = value
        persistLocalSnapshot()
        mutableRevision.value++
    }

    @Synchronized fun replace(
        rules: Set<ComponentRule>, blacklist: Boolean, priorities: PriorityConfig = PriorityConfig(),
        displayMode: DisplayMode = DisplayMode.fromStored(null, blacklist), openTypes: OpenTypeConfig = OpenTypeConfig()
    ) {
        applyConfig(
            ModuleConfig(
                rules = rules,
                mode = displayMode,
                priorities = priorities,
                diagnostic = mutableDiagnostic.value,
                hiddenFromApps = mutableHiddenFromApps.value,
                openTypes = openTypes,
                browserLinks = mutableBrowserLinks.value,
                visibilityCompat = VisibilityCompatConfig(scopes = mutableVisibilityScopes.value)
            ),
            blacklist
        )
    }

    /** Snapshot includes unswitched edits, but never derives settings from another profile. */
    @Synchronized private fun allSpaceSettings(): Map<Int, UserSpaceRules> =
        storedSpaces.toMutableMap().apply { put(activeUserId, localSnapshot().toSpaceRules()) }.toMap()

    /** Select any subset of spaces; names are informational and not trusted during restore. */
    @Synchronized fun exportSpaces(
        userIds: Set<Int>,
        names: Map<Int, String>,
        rootDisabledKeys: Set<String> = emptySet(),
    ): String {
        require(userIds.isNotEmpty() && userIds.size <= 16)
        val available = allSpaceSettings()
        val entries = userIds.sorted().map { userId ->
            require(userId in 0..99999)
            val settings = available[userId] ?: UserSpaceRules()
            SpaceBackupEntry(
                sourceUserId = userId,
                sourceName = names[userId]?.trim()?.take(100)?.takeIf { it.isNotBlank() }
                    ?: "User $userId",
                settings = settings.validated(),
                rootDisabledComponents = rootDisabledKeys.filterTo(linkedSetOf()) {
                    it.startsWith("$userId|")
                },
            )
        }
        val encoded = portableBackupJson.encodeToString(MultiSpaceBackup.serializer(),
            MultiSpaceBackup(spaces = entries).validated())
        require(encoded.length <= MAX_BACKUP_CHARS) { appContext.getString(R.string.repo_backup_too_large) }
        return encoded
    }

    /**
     * Legacy (v1–v12) archives contain exactly one set of resolver rules. Treat it as one
     * source entry that can be explicitly mapped to *any* target Android user.
     */
    @Synchronized private fun decodePortableBackup(content: String): MultiSpaceBackup {
        require(content.length <= MAX_BACKUP_CHARS) { appContext.getString(R.string.repo_backup_too_large) }
        val root = json.parseToJsonElement(content).jsonObject
        if (!isLegacySingleSpaceArchive(root)) {
            return json.decodeFromString(MultiSpaceBackup.serializer(), content).validated()
        }
        val old = json.decodeFromString(RuleBackup.serializer(), content)
        require(old.version in 1..14) {
            appContext.getString(R.string.repo_backup_unsupported_version, old.version)
        }
        if (old.version >= 3) requireNotNull(old.displayMode) {
            appContext.getString(R.string.repo_backup_missing_display_mode)
        }
        require(old.rules.all(ComponentRule::isValid)) {
            appContext.getString(R.string.repo_backup_invalid_component)
        }
        val settings = UserSpaceRules(
            rules = old.rules,
            mode = old.displayMode ?: DisplayMode.fromStored(null, old.blacklist),
            modeOverrides = old.modeOverrides,
            priorities = if (old.version == 1) PriorityConfig() else old.priorities,
            diagnostic = false,
            hiddenFromApps = if (old.version >= 5) old.hiddenFromApps else emptySet(),
            openTypes = if (old.version >= 7) old.openTypes else OpenTypeConfig(),
            directShareTypes = if (old.version >= 13) old.directShareTypes else com.yagay.ListCleaner.domain.DirectShareTypeConfig(),
            browserLinks = if (old.version >= 10) old.browserLinks else BrowserLinkConfig(),
            systemUi = old.systemUi.validated(),
            visibilityCompat = VisibilityCompatConfig(
                scopes = if (old.version >= 9) old.visibilityScopes else emptySet()
            ),
        ).validated()
        return MultiSpaceBackup(spaces = listOf(
            SpaceBackupEntry(sourceUserId = 0, sourceName = appContext.getString(R.string.backup_spaces_legacy_source),
                settings = settings)
        )).validated()
    }

    fun inspectSpaces(content: String): SpaceBackupInspection {
        val root = json.parseToJsonElement(content).jsonObject
        val version = root["version"]?.jsonPrimitive?.content?.toIntOrNull() ?: 1
        val legacySingleSpace = isLegacySingleSpaceArchive(root)
        val parsed = decodePortableBackup(content)
        return SpaceBackupInspection(
            version = version,
            spaces = parsed.spaces.map {
                SpaceBackupPreview(it.sourceUserId, it.sourceName, it.settings.rules.size,
                    it.rootDisabledComponents.size)
            },
            legacySingleSpace = legacySingleSpace,
        )
    }

    /** Source IDs are never assumed to be equal to target IDs on another phone. */
    @Synchronized fun importSpaces(content: String, mappings: Map<Int, Int>) {
        val configs = decodePortableBackup(content).mapped(mappings)
        val next = allSpaceSettings().toMutableMap().apply { putAll(configs) }
        replaceSpaceSettings(next, mappings.values.toSet())
    }

    /** Used for one-tap undo: stores every profile, including profiles absent from the UI. */
    @Synchronized fun createSpaceCheckpoint(): String {
        val all = allSpaceSettings()
        val config = (all[0] ?: UserSpaceRules()).toModuleConfig()
            .copy(userSpaces = all.filterKeys { it != 0 }).validated()
        return json.encodeToString(ModuleConfig.serializer(), config)
    }

    @Synchronized fun restoreSpaceCheckpoint(checkpoint: String) {
        require(checkpoint.length <= MAX_BACKUP_CHARS)
        val saved = json.decodeFromString(ModuleConfig.serializer(), checkpoint).validated()
        val all = mutableMapOf(0 to saved.toSpaceRules()).apply { putAll(saved.userSpaces) }
        replaceSpaceSettings(all, all.keys, replaceAll = true)
    }

    private fun replaceSpaceSettings(
        requested: Map<Int, UserSpaceRules>,
        modified: Set<Int>,
        replaceAll: Boolean = false,
    ) {
        require(requested.containsKey(0) && requested.keys.all { it in 0..99999 })
        val clean = requested.mapValues { (_, value) ->
            value.copy(visibilityCompat = VisibilityCompatConfig(
                scopes = value.visibilityCompat.scopes
            )).validated()
        }
        val primary = requireNotNull(clean[0]).toModuleConfig()
            .copy(userSpaces = clean.filterKeys { it != 0 }).validated()
        val encoded = json.encodeToString(ModuleConfig.serializer(), primary)
        require(encoded.length <= MAX_BACKUP_CHARS) { appContext.getString(R.string.repo_backup_too_large) }
        // Commit once before publishing new state to UI/Hook. If persistence fails, do not mutate
        // any in-memory space or start a partial user-by-user import.
        check(prefs.edit().putString(KEY_LOCAL_CONFIG, encoded)
            .putBoolean(KEY_INITIALIZED, true).commit()) { "Space backup could not be committed" }
        storedSpaces.clear()
        storedSpaces.putAll(clean)
        remoteSnapshotEpoch++
        if (replaceAll) derivedVisibility.clear()
        else modified.forEach(derivedVisibility::remove)
        validatedLocalJson = encoded
        validatedLocalResult = true
        val active = storedSpaces[activeUserId] ?: UserSpaceRules()
        mutableRules.value = active.rules
        mutableMode.value = active.mode
        mutableModeOverrides.value = active.modeOverrides
        mutableDisabledEntryGroups.value = active.disabledEntryGroups
        mutableDisabledEntryKinds.value = active.disabledEntryKinds
        mutablePriorities.value = active.priorities
        mutableOpenTypes.value = active.openTypes
        mutableDirectShareTypes.value = active.directShareTypes
        mutableBrowserLinks.value = active.browserLinks
        mutableDiagnostic.value = active.diagnostic
        mutableHiddenFromApps.value = active.hiddenFromApps
        mutableSystemUi.value = active.systemUi
        mutableVisibilityScopes.value = active.visibilityCompat.scopes
        mutableVisibilityFullPackages.value = emptyMap()
        mutableRevision.value++
    }

    @Synchronized fun exportJson(): String = json.encodeToString(
        RuleBackup.serializer(),
        RuleBackup(
            version = 14,
            blacklist = mutableMode.value != DisplayMode.SHOW_SELECTED,
            rules = mutableRules.value,
            priorities = mutablePriorities.value,
            displayMode = mutableMode.value,
            modeOverrides = mutableModeOverrides.value,
            hiddenFromApps = mutableHiddenFromApps.value,
            openTypes = mutableOpenTypes.value,
            directShareTypes = mutableDirectShareTypes.value,
            browserLinks = mutableBrowserLinks.value,
            systemUi = mutableSystemUi.value,
            visibilityScopes = mutableVisibilityScopes.value
        )
    )

    @Synchronized fun previewImportJson(content: String): BackupImportPreview {
        require(content.length <= MAX_BACKUP_CHARS) { appContext.getString(R.string.repo_backup_too_large) }
        val backup = json.decodeFromString(RuleBackup.serializer(), content)
        require(backup.version in 1..14) {
            appContext.getString(R.string.repo_backup_unsupported_version, backup.version)
        }
        if (backup.version >= 3) requireNotNull(backup.displayMode) {
            appContext.getString(R.string.repo_backup_missing_display_mode)
        }
        require(backup.rules.all(ComponentRule::isValid)) {
            appContext.getString(R.string.repo_backup_invalid_component)
        }
        val incoming = backup.rules.mapNotNull { ComponentRule.fromId(it.id) }.toSet()
        val existing = mutableRules.value
        return BackupImportPreview(incoming.size, (incoming - existing).size, (existing - incoming).size, backup.version)
    }

    @Synchronized fun importJson(content: String) {
        require(content.length <= MAX_BACKUP_CHARS) { appContext.getString(R.string.repo_backup_too_large) }
        val backup = json.decodeFromString(RuleBackup.serializer(), content)
        require(backup.version in 1..14) {
            appContext.getString(R.string.repo_backup_unsupported_version, backup.version)
        }
        val displayMode = if (backup.version >= 3) requireNotNull(backup.displayMode) {
            appContext.getString(R.string.repo_backup_missing_display_mode)
        } else DisplayMode.fromStored(null, backup.blacklist)
        applyConfig(
            ModuleConfig(
                rules = backup.rules,
                mode = displayMode,
                modeOverrides = backup.modeOverrides,
                priorities = if (backup.version == 1) PriorityConfig() else backup.priorities,
                diagnostic = mutableDiagnostic.value,
                hiddenFromApps = if (backup.version >= 5) backup.hiddenFromApps else emptySet(),
                openTypes = if (backup.version >= 7) backup.openTypes else OpenTypeConfig(),
                directShareTypes = if (backup.version >= 13) backup.directShareTypes else com.yagay.ListCleaner.domain.DirectShareTypeConfig(),
                browserLinks = if (backup.version >= 10) backup.browserLinks else BrowserLinkConfig(),
                systemUi = backup.systemUi.validated(),
                visibilityCompat = VisibilityCompatConfig(
                    scopes = if (backup.version >= 9) backup.visibilityScopes else emptySet()
                )
            ),
            backup.blacklist
        )
    }

    private fun applyConfig(config: ModuleConfig, legacyBlacklist: Boolean) {
        require(config.rules.size <= MAX_RULES) { appContext.getString(R.string.repo_backup_too_many_rules) }
        require(config.rules.all(ComponentRule::isValid)) { appContext.getString(R.string.repo_backup_invalid_component) }

        val canonicalRules = config.rules.mapNotNull { ComponentRule.fromId(it.id) }.toSet()
        val prepared = config.copy(
            rules = canonicalRules,
            priorities = config.priorities.validated(),
            hiddenFromApps = normalizeHiddenApps(config.hiddenFromApps),
            openTypes = config.openTypes.validated(),
            directShareTypes = config.directShareTypes.validated(),
            browserLinks = config.browserLinks.validated(),
            visibilityCompat = VisibilityCompatConfig(scopes = config.visibilityCompat.scopes.toSet()),
            managerAppId = -1,
            rootDisabledComponents = null,
        ).validated()

        persistPrepared(prepared)
        prefs.edit().putBoolean(KEY_BLACKLIST, legacyBlacklist).apply()

        mutableRules.value = prepared.rules
        mutableMode.value = prepared.mode
        mutableModeOverrides.value = prepared.modeOverrides
        mutableDisabledEntryGroups.value = prepared.disabledEntryGroups
        mutableDisabledEntryKinds.value = prepared.disabledEntryKinds
        mutablePriorities.value = prepared.priorities
        mutableOpenTypes.value = prepared.openTypes
        mutableDirectShareTypes.value = prepared.directShareTypes
        mutableBrowserLinks.value = prepared.browserLinks
        mutableDiagnostic.value = prepared.diagnostic
        mutableHiddenFromApps.value = prepared.hiddenFromApps
        mutableSystemUi.value = prepared.systemUi
        mutableVisibilityScopes.value = prepared.visibilityCompat.scopes
        mutableVisibilityFullPackages.value = emptyMap()
        remoteSnapshotEpoch++
        mutableRevision.value++
    }

    private fun normalizeHiddenApps(packages: Set<String>): Set<String> {
        val self = "com.yagay.ListCleaner"
        val valid = packages.asSequence()
            .map(String::trim)
            .filter { it != "android" && it != self && PackageIdentity.valid(it) }
            .take(MAX_HIDDEN_APPS + 1)
            .toSet()
        require(valid.size <= MAX_HIDDEN_APPS) { appContext.getString(R.string.repo_hidden_apps_too_many) }
        return valid
    }

    private fun sanitizeHiddenAppsForLoad(packages: Iterable<String>): Set<String> {
        val self = "com.yagay.ListCleaner"
        return packages.asSequence()
            .map(String::trim)
            .filter { it != "android" && it != self && PackageIdentity.valid(it) }
            .take(MAX_HIDDEN_APPS)
            .toSet()
    }

    private fun updateRules(next: Set<ComponentRule>) {
        // Older launcher shortcuts contained their activity in className. Normalize
        // both existing and staged rules by stable ID before comparing or storing.
        val canonical = next.mapNotNull { ComponentRule.fromId(it.id) }.toSet()
        require(canonical.size <= MAX_RULES) { appContext.getString(R.string.repo_too_many_rules) }
        if (canonical == mutableRules.value) return
        mutableRules.value = canonical
        persistLocalSnapshot()
        mutableRevision.value++
    }

    companion object {
        private const val KEY_DIRECT_SHARE_LEGACY_CLEANUP_V1 = "direct_share_legacy_rules_purged_v1"
        private const val KEY_PROFILE_DEFAULT_V1 = "profile_hide_selected_default_v1"
        const val REMOTE_PREFS = "rules"
        const val KEY_RULES = "components"
        const val KEY_BLACKLIST = "blacklist"
        const val KEY_DISPLAY_MODE = "display_mode"
        const val KEY_PRIORITIES = "priority_apps"
        const val KEY_DIAGNOSTIC = "diagnostic_mode"
        const val KEY_CONFIG = "config_v1"
        const val KEY_TILES = "tile_config"
        const val KEY_DEFAULT_OPEN = "default_open"
        const val KEY_HIDDEN_FROM_APPS = "hidden_from_apps"
        const val KEY_OPEN_TYPES = "open_type_config"
        const val KEY_BROWSER_LINKS = "browser_link_config"
        const val KEY_VISIBILITY_SCOPES = "visibility_scopes"
        val SYNCED_KEYS = setOf(
            KEY_RULES, KEY_BLACKLIST, KEY_DISPLAY_MODE, KEY_PRIORITIES, KEY_DIAGNOSTIC,
            KEY_HIDDEN_FROM_APPS, KEY_OPEN_TYPES, KEY_BROWSER_LINKS, KEY_VISIBILITY_SCOPES
        )
        private const val LOCAL_PREFS = "rules_local"
        private const val KEY_LOCAL_CONFIG = "config_v2"
        private const val KEY_INITIALIZED = "configuration_initialized"
        private const val MAX_RULES = 20_000
        private const val MAX_HIDDEN_APPS = 2_000
        const val MAX_BACKUP_CHARS = 2_000_000
    }
}
