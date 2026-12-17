package com.yagay.ListCleaner.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.net.Uri
import android.util.LruCache
import androidx.core.graphics.drawable.toBitmap
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.domain.ComponentCandidate
import com.yagay.ListCleaner.domain.ComponentIdentity
import com.yagay.ListCleaner.domain.ComponentRule
import com.yagay.ListCleaner.domain.IntentKind
import com.yagay.ListCleaner.domain.OpenPreset
import com.yagay.ListCleaner.domain.AppType
import com.yagay.ListCleaner.domain.listCleanerAppType
import com.yagay.ListCleaner.domain.CustomOpenDefinition
import com.yagay.ListCleaner.domain.intentKind
import com.yagay.ListCleaner.domain.FilterPolicy
import com.yagay.ListCleaner.domain.normalizeBrowserHost
import com.yagay.ListCleaner.domain.webTargetKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.Instant

/** Bounded cache for scans that depend on external system-manager state. */
internal object CandidateCachePolicy {
    const val MAX_AGE_MS = 30_000L

    fun canReuse(
        force: Boolean,
        invalidated: Boolean,
        fingerprint: String,
        cachedFingerprint: String?,
        nowElapsedMs: Long,
        lastCompletedElapsedMs: Long,
    ): Boolean =
        !force && !invalidated && cachedFingerprint != null &&
            fingerprint == cachedFingerprint &&
            nowElapsedMs >= lastCompletedElapsedMs &&
            nowElapsedMs - lastCompletedElapsedMs < MAX_AGE_MS
}

/** A scan with zero entries is only a verified empty list when every source completed. */
data class CandidateScanEvidence(
    val userId: Int,
    val observedAtMillis: Long = 0L,
    val candidateCount: Int = 0,
    val failedSources: Int = 0,
    val unavailableSources: Int = 0,
) {
    val isComplete: Boolean get() =
        observedAtMillis > 0 && failedSources == 0 && unavailableSources == 0
    val isVerifiedEmpty: Boolean get() = isComplete && candidateCount == 0
}

/** Evidence-based discovery, not a claim to enumerate every installed intent filter. */
class IntentCatalog(private val context: Context) {
    data class Snapshot(
        val userId: Int,
        val items: List<ComponentCandidate>,
        val evidence: CandidateScanEvidence = CandidateScanEvidence(userId),
    )
    private val mutableSnapshot = MutableStateFlow(Snapshot(android.os.Process.myUid() / 100000, emptyList()))
    val snapshot: StateFlow<Snapshot> = mutableSnapshot.asStateFlow()
    private val mutableCandidates = MutableStateFlow<List<ComponentCandidate>>(emptyList())
    val candidates: StateFlow<List<ComponentCandidate>> = mutableCandidates.asStateFlow()
    private val mutableRevision = MutableStateFlow(0L)
    val revision: StateFlow<Long> = mutableRevision.asStateFlow()
    /**
     * Serializes scans. Enrichment, revision-driven and explicit refreshes all funnel into [scan],
     * and interleaving them would corrupt the fingerprint/`invalidated` bookkeeping that decides
     * whether a later scan may reuse the cached candidate list.
     */
    private val scanMutex = Mutex()
    private val specialEntryDiscovery = SpecialEntryDiscovery(context)
    private val proactiveShortcuts = UnifiedShortcutEngine.get(context)
    private val observedShortcutCache = ObservedEntryCache(context)
    suspend fun completeConfigured(
        items: List<ComponentCandidate>,
        selected: Set<ComponentRule>,
        userId: Int = android.os.Process.myUid() / 100000,
    ): List<ComponentCandidate> = withContext(Dispatchers.IO) {
        val known = items.mapTo(hashSetOf()) { it.rule.id }
        // A shortcut identity may be re-published with a different Activity class.
        // Both records still refer to the same package/kind/Shortcut ID token.
        // Keep persisted rules untouched; avoid manufacturing a second unavailable
        // row when the same logical shortcut is present in the current scan.
        fun shortcutIdentity(rule: ComponentRule): String? {
            val marker = when (rule.kind) {
                IntentKind.SHORTCUT_ITEM -> "#shortcut#"
                IntentKind.DIRECT_SHARE -> "#direct#"
                else -> return null
            }
            val token = rule.className.substringAfter(marker, "")
            if (token.length != 24 || !token.all { it in '0'..'9' || it in 'a'..'f' }) return null
            return "${rule.kind.name}|${rule.packageName}|$token"
        }
        val observedShortcuts = items.mapNotNullTo(hashSetOf()) {
            shortcutIdentity(it.rule)
        }
        val missing = selected.filter { rule ->
            rule.id !in known && shortcutIdentity(rule)?.let { it !in observedShortcuts } != false
        }
        if (missing.isEmpty()) return@withContext items

        val appInfoByPackage = missing.asSequence()
            .map { it.packageName }
            .distinct()
            .associateWith { packageName ->
                runCatching {
                    @Suppress("DEPRECATION")
                    if (userId == android.os.Process.myUid() / 100000) context.packageManager.getApplicationInfo(packageName, 0)
                    else ProfilePackageQuery(context, userId).packageInfo(packageName)?.applicationInfo
                }.getOrNull()
            }

        items + missing.map { rule ->
            val appInfo = appInfoByPackage[rule.packageName]
            ComponentCandidate(
                rule = rule,
                appLabel = appInfo?.let(::loadAppLabel) ?: rule.packageName,
                activityLabel = rule.className.substringAfterLast('.'),
                appIcon = loadAppIcon(rule.packageName) {
                    appInfo?.loadIcon(context.packageManager)
                        ?: context.packageManager.getApplicationIcon(rule.packageName)
                },
                appType = appInfo?.listCleanerAppType() ?: AppType.USER,
                evidence = listOf(context.getString(R.string.catalog_configured_waiting)),
                unavailable = true
            )
        }
    }

    private val appIconCache = LruCache<String, Bitmap>(192)
    private val appLabelCache = LruCache<String, String>(256)
    @Volatile private var cachedInputFingerprint: String? = null
    @Volatile private var lastCompletedScanElapsedMs: Long = 0L
    @Volatile private var invalidated = true
    @Volatile private var cacheHitsSinceLastScan = 0L
    @Volatile var lastReport: String = "Not scanned"
        private set
    @Volatile var lastFileReport: String = "No real-file probe"
        private set
    @Volatile var scanWarning: String? = null
        private set

    private data class Probe(val intent: Intent, val broad: Boolean, val label: String)
    private data class QueryResult(
        val candidates: List<ComponentCandidate>,
        val raw: Int,
        val flags: Int = 0,
        val memoized: Boolean = false,
    )

    /**
     * Normalized resolver query key. Equivalent probes (same action/data/type/categories/package)
     * must share one PackageManager query per scan; differing only in the diagnostic label does not
     * justify a second enumeration of every receiver.
     */
    private class QueryKey(intent: Intent, flags: Int) {
        private val token: String = buildString {
            append(flags).append('|')
            append(intent.action).append('|')
            append(intent.dataString).append('|')
            append(intent.type).append('|')
            append(intent.`package`).append('|')
            append(intent.component?.flattenToShortString()).append('|')
            append(intent.categories?.toSortedSet()?.joinToString(","))
        }
        override fun equals(other: Any?): Boolean = other is QueryKey && other.token == token
        override fun hashCode(): Int = token.hashCode()
        override fun toString(): String = token
    }

    /** Per-scan resolver result memoization; never survives a scan. */
    private class ResolverQueryMemo {
        private val results = HashMap<QueryKey, List<ResolveInfo>>()
        fun resolve(key: QueryKey, loader: () -> List<ResolveInfo>): Pair<List<ResolveInfo>, Boolean> {
            results[key]?.let { return it to true }
            val value = loader()
            results[key] = value
            return value to false
        }
        fun count(intent: Intent, flags: Int): Int? = results[QueryKey(intent, flags)]?.size
    }

    /**
     * Per-scan app metadata cache. Labels, app types and icon loaders are resolved once per package
     * for every probe hit; the 96x96 icon bitmap itself is decoded only when the merged winning
     * record is hydrated, so repeated probe hits never repeat the drawable rasterization.
     */
    private inner class ScanMetadata {
        inner class AppMeta(
            val appLabel: String,
            val appType: AppType,
            val iconLoader: () -> Drawable,
        )

        private val apps = HashMap<String, AppMeta?>()
        private val resolvedApps = HashMap<String, ApplicationInfo?>()
        private val activityLabels = HashMap<String, String>()

        /** Package metadata for probe and App-Link records; the icon stays undecoded here. */
        fun of(applicationInfo: ApplicationInfo?): AppMeta? {
            val info = applicationInfo ?: return null
            val packageName = info.packageName
            if (apps.containsKey(packageName)) return apps[packageName]
            val meta = AppMeta(
                appLabel = loadAppLabel(info),
                appType = info.listCleanerAppType(),
                iconLoader = {
                    runCatching { info.loadIcon(context.packageManager) }.getOrNull()
                        ?: context.packageManager.defaultActivityIcon
                },
            )
            apps[packageName] = meta
            return meta
        }

        fun activityLabel(info: ResolveInfo, activity: ActivityInfo): String {
            val key = activity.packageName + "/" + activity.name
            activityLabels[key]?.let { return it }
            return runCatching { info.loadLabel(context.packageManager).toString() }
                .getOrDefault(activity.name.substringAfterLast('.'))
                .also { activityLabels[key] = it }
        }

        private fun applicationInfo(packageName: String): ApplicationInfo? {
            if (resolvedApps.containsKey(packageName)) return resolvedApps[packageName]
            val info = runCatching {
                @Suppress("DEPRECATION")
                context.packageManager.getApplicationInfo(packageName, 0)
            }.getOrNull()
            resolvedApps[packageName] = info
            return info
        }

        /**
         * Complete a published candidate without redundant work. Records that already carry a
         * label and an icon only get the activity-label fallback; sources that publish no metadata
         * resolve it once per package for this scan. A package that this user cannot see (a work
         * profile entry) keeps its published values instead of receiving a foreign icon.
         */
        fun hydrate(candidate: ComponentCandidate): ComponentCandidate {
            val packageName = candidate.rule.packageName
            val needsLabel = candidate.appLabel.isBlank()
            val needsIcon = candidate.appIcon == null
            if (!needsLabel && !needsIcon) {
                return candidate.copy(
                    activityLabel = candidate.activityLabel.takeIf { it.isNotBlank() }
                        ?: candidate.rule.className.substringAfterLast('.'),
                )
            }
            val meta = apps[packageName] ?: of(applicationInfo(packageName))
            val resolvedIcon = candidate.appIcon
                ?: meta?.let { loadAppIcon(packageName, it.iconLoader) }
            return candidate.copy(
                appLabel = candidate.appLabel.takeIf { it.isNotBlank() }
                    ?: meta?.appLabel ?: packageName,
                activityLabel = candidate.activityLabel.takeIf { it.isNotBlank() }
                    ?: candidate.rule.className.substringAfterLast('.'),
                appIcon = resolvedIcon,
                appType = meta?.appType ?: candidate.appType,
            )
        }
    }

    /** Mark candidate discovery stale while keeping reusable app icons in memory. */
    fun invalidate(packageName: String? = null) {
        invalidated = true
        mutableRevision.value = mutableRevision.value + 1L
        packageName?.let {
            appIconCache.remove(it)
            appLabelCache.remove(it)
        }
    }

    suspend fun scan(
        customDefinitions: Map<OpenPreset, CustomOpenDefinition> = emptyMap(),
        browserHosts: Set<String> = emptySet(),
        browserDiscovery: BrowserLinkDiscoveryResult = BrowserLinkDiscoveryResult(),
        force: Boolean = false,
        userId: Int = android.os.Process.myUid() / 100000,
        proactiveOptions: ProactiveScanOptions = ProactiveScanOptions(),
        manualProactive: Boolean = false,
    ): List<ComponentCandidate> = scanMutex.withLock {
        withContext(Dispatchers.IO) {
            scanLocked(
                customDefinitions = customDefinitions,
                browserHosts = browserHosts,
                browserDiscovery = browserDiscovery,
                force = force,
                userId = userId,
                proactiveOptions = proactiveOptions,
                manualProactive = manualProactive,
            )
        }
    }

    /** Normalized inputs of one scan plus the fingerprint that decides whether a cached list is reusable. */
    private class ScanRequest(
        val customDefinitions: Map<OpenPreset, CustomOpenDefinition>,
        val browserDiscovery: BrowserLinkDiscoveryResult,
        val browserHosts: Set<String>,
        val proactiveOptions: ProactiveScanOptions,
        val manualProactive: Boolean,
        val userId: Int,
        val profile: ProfilePackageQuery?,
        val inputFingerprint: String,
    )

    /** Candidates and source diagnostics of the non-resolver entry sources. */
    private class SpecialResult(
        val candidates: List<ComponentCandidate>,
        val failures: List<String>,
        val unavailable: List<String>,
    )

    /**
     * Mutable bookkeeping owned by a single [scanLocked] run: the accumulating candidate list, the
     * scan report buffer and the per-phase failure/timing counters. Exactly one phase writes each
     * counter so the report lines and the final publication stay in a fixed order.
     */
    private inner class ScanSession(
        val request: ScanRequest,
        val special: SpecialResult,
        previousCacheHits: Long,
        /** `System.nanoTime()` of the moment the scan left the cache gate. */
        val startedAtNanos: Long,
    ) {
        val found = mutableListOf<ComponentCandidate>()
        val known = mutableSetOf<String>()
        val metadata = ScanMetadata()
        /** Per-scan resolver memoization; shared by the probe batch and the browser baseline. */
        val memo = ResolverQueryMemo()
        val report = StringBuilder(
            "startedAt=${Instant.now()}\nmanagerUid=${android.os.Process.myUid()}\n" +
                "customOpenTypes=${request.customDefinitions.size}\n" +
                "browserHosts=${request.browserHosts.joinToString(",")}\n" +
                "declaredDeepLinkHosts=${request.browserDiscovery.declaredHandlersByHost.size}\n" +
                "declaredPackageHosts=${request.browserDiscovery.packagesByHost.size}\n" +
                "cacheHitsSincePreviousScan=$previousCacheHits\n"
        )
        var failures: Int = special.failures.size
        var intentProbeFailures: Int = 0
        var shortcutFailures: Int = 0
        var memoHits: Int = 0
        var intentQueryMillis: Long = 0L
        var specialMillis: Long = 0L
        var batchMillis: Long = 0L
        /** Start mark of the shortcut phase, consumed by the `shortcutsMs` timing line. */
        var shortcutStartNanos: Long = 0L
    }

    /**
     * Orchestration only: cache gate, one call per discovery phase, then report and publication.
     * Each phase below owns its own state writes through [ScanSession].
     */
    private suspend fun scanLocked(
        customDefinitions: Map<OpenPreset, CustomOpenDefinition>,
        browserHosts: Set<String>,
        browserDiscovery: BrowserLinkDiscoveryResult,
        force: Boolean,
        userId: Int,
        proactiveOptions: ProactiveScanOptions,
        manualProactive: Boolean,
    ): List<ComponentCandidate> {
        val request = buildScanRequest(
            customDefinitions = customDefinitions,
            browserHosts = browserHosts,
            browserDiscovery = browserDiscovery,
            userId = userId,
            proactiveOptions = proactiveOptions,
            manualProactive = manualProactive,
        )
        val cached = mutableCandidates.value
        // Normal state/UI refreshes are frequent. If inputs have not changed and no package/runtime
        // invalidation was observed, return before expensive manager/AppOps discovery. Explicit user
        // refresh passes force=true and still performs a complete authority scan immediately.
        if (CandidateCachePolicy.canReuse(
                force, invalidated, request.inputFingerprint, cachedInputFingerprint,
                android.os.SystemClock.elapsedRealtime(), lastCompletedScanElapsedMs
            )) {
            cacheHitsSinceLastScan++
            return cached
        }

        val startedAtNanos = System.nanoTime()
        // A package/runtime invalidation that arrives while this scan runs must not be erased by
        // the completion write below, otherwise the next scan would reuse a snapshot that predates
        // the new observation (for example a Direct Share merge).
        val revisionAtScanStart = mutableRevision.value
        val special = discoverSpecialEntries(request.profile)
        val session = startScanSession(request, special, startedAtNanos)
        recordDeclaredDeepLinks(session)
        finishDiscoveryPhase(session)
        runProbeBatch(session)
        appendBrowserBaseline(session)
        scanProactiveShortcuts(session)
        scanLauncherShortcuts(session)
        val result = collectCatalogResult(session)
        finishScanReport(session, result)
        publishCatalogSnapshot(session, result, revisionAtScanStart)
        return result
    }

    /**
     * Normalizes the scan inputs and derives the cache fingerprint from them. Read-only: no
     * discovery, no report line, no state write.
     */
    private fun buildScanRequest(
        customDefinitions: Map<OpenPreset, CustomOpenDefinition>,
        browserHosts: Set<String>,
        browserDiscovery: BrowserLinkDiscoveryResult,
        userId: Int,
        proactiveOptions: ProactiveScanOptions,
        manualProactive: Boolean,
    ): ScanRequest {
        val profile = if (userId == android.os.Process.myUid() / 100000) null else ProfilePackageQuery(context, userId)
        val normalizedBrowserHosts = browserHosts.mapNotNull(::normalizeBrowserHost).toSortedSet()
        val discoveryFingerprint = browserDiscovery.declaredHandlersByHost.entries
            .sortedBy { it.key }
            .joinToString(";") { (host, handlers) ->
                host + "=" + handlers
                    .sortedWith(compareBy({ it.packageName }, { it.className }))
                    .joinToString(",") { it.packageName + "/" + it.className }
            }
        val packageFingerprint = browserDiscovery.packagesByHost.entries
            .sortedBy { it.key }
            .joinToString(";") { (host, packages) ->
                host + "=" + packages.sorted().joinToString(",")
            }
        val inputFingerprint = customDefinitions.entries
            .sortedBy { it.key.ordinal }
            .joinToString("|") { (preset, definition) -> "$preset=$definition" } +
            "|userId=$userId|proactive=$proactiveOptions|manual=$manualProactive|browserHosts=" + normalizedBrowserHosts.joinToString(",") +
            "|declaredHandlers=" + discoveryFingerprint +
            "|declaredPackages=" + packageFingerprint
        return ScanRequest(
            customDefinitions = customDefinitions,
            browserDiscovery = browserDiscovery,
            browserHosts = normalizedBrowserHosts,
            proactiveOptions = proactiveOptions,
            manualProactive = manualProactive,
            userId = userId,
            profile = profile,
            inputFingerprint = inputFingerprint,
        )
    }

    /**
     * Runs the current-user or work-profile special-entry source. Source failures are returned as
     * names instead of thrown, so one broken source cannot abort the catalog; no other state is
     * touched.
     */
    private fun discoverSpecialEntries(profile: ProfilePackageQuery?): SpecialResult =
        if (profile == null) {
            runCatching { specialEntryDiscovery.scan() }.fold(
                onSuccess = {
                    SpecialResult(it, specialEntryDiscovery.scanFailures, specialEntryDiscovery.scanUnavailable)
                },
                onFailure = {
                    SpecialResult(emptyList(), listOf("current_user:${it.javaClass.simpleName}"), emptyList())
                },
            )
        } else {
            runCatching { ProfileEntryDiscovery(context, profile).scan() }.fold(
                onSuccess = { SpecialResult(it.candidates, it.failedSources, it.unavailableSources) },
                onFailure = {
                    SpecialResult(emptyList(), listOf("profile:${it.javaClass.simpleName}"), emptyList())
                },
            )
        }

    /**
     * Creates the scan buffer and seeds it with the special entries found before the cache gate
     * released. Side effects: resets [cacheHitsSinceLastScan] (its value is captured in the report
     * header) and appends the special-entry report line.
     */
    private fun startScanSession(
        request: ScanRequest,
        special: SpecialResult,
        startedAtNanos: Long,
    ): ScanSession {
        val previousCacheHits = cacheHitsSinceLastScan
        cacheHitsSinceLastScan = 0L
        val session = ScanSession(request, special, previousCacheHits, startedAtNanos)
        if (special.candidates.isNotEmpty()) {
            session.found += special.candidates
            special.candidates.forEach { session.known += it.rule.id }
            session.report.appendLine(
                "specialEntries candidates=${special.candidates.size} " +
                    "launcherShortcuts=${special.candidates.count { it.rule.kind == IntentKind.LAUNCHER_SHORTCUT }} " +
                    "documentProviders=${special.candidates.count { it.rule.kind == IntentKind.DOCUMENT_PROVIDER }}"
            )
        }
        return session
    }

    /**
     * Adds the package-resolver App-Link records. Side effects: registers their ids in
     * [ScanSession.known] and appends the declared-deep-link report line; nothing is added for a
     * selected profile, which cannot read another user's package manager.
     */
    private fun recordDeclaredDeepLinks(session: ScanSession) {
        val request = session.request
        val declared = if (request.profile == null)
            declaredDeepLinkCandidates(request.browserDiscovery.declaredHandlersByHost, session.metadata)
        else emptyList()
        if (declared.isEmpty()) return
        session.found += declared
        declared.forEach { session.known += it.rule.id }
        session.report.appendLine(
            "declaredDeepLinks candidates=${declared.size} " +
                "uniqueRules=${declared.map { it.rule.id }.distinct().size}"
        )
    }

    /**
     * Closes the discovery phase: reports recorded source failures and freezes its duration.
     * Side effects: clears [scanWarning] until the finished scan can raise its own warning and
     * stores [ScanSession.specialMillis].
     */
    private fun finishDiscoveryPhase(session: ScanSession) {
        if (session.special.failures.isNotEmpty()) {
            session.report.appendLine("specialScanFailures=${session.special.failures.joinToString(",")}")
        }
        if (session.special.unavailable.isNotEmpty()) {
            session.report.appendLine("specialScanUnavailable=${session.special.unavailable.joinToString(",")}")
        }
        scanWarning = null
        session.specialMillis = (System.nanoTime() - session.startedAtNanos) / 1_000_000
    }

    /**
     * Executes every resolver probe of this scan: profile prefetch, memoized queries and one report
     * line per probe. Side effects: appends candidates, increments [ScanSession.failures] /
     * [ScanSession.intentProbeFailures] / [ScanSession.memoHits] / [ScanSession.intentQueryMillis]
     * and stores [ScanSession.batchMillis]. Cancellation is rethrown unchanged.
     */
    private suspend fun runProbeBatch(session: ScanSession) {
        val request = session.request
        val allProbes = probes(request.customDefinitions, request.browserHosts) +
            appLinkFallbackProbes(request.browserDiscovery)
        val batchStartNanos = System.nanoTime()
        request.profile?.prefetch(allProbes.mapNotNull { probe ->
            probe.intent.intentKind()?.let { kind -> probe.intent to queryFlags(kind, true) }
        })
        session.batchMillis = (System.nanoTime() - batchStartNanos) / 1_000_000
        for (probe in allProbes) {
            currentCoroutineContext().ensureActive()
            val probeStartNanos = System.nanoTime()
            try {
                val result = query(probe, profile = request.profile, memo = session.memo, metadata = session.metadata)
                if (result.memoized) session.memoHits++
                val added = result.candidates.count { session.known.add(it.rule.id) }
                session.found += result.candidates
                session.report.appendLine(
                    "${probe.label} broad=${probe.broad} flags=0x${result.flags.toString(16)} " +
                        "raw=${result.raw} kept=${result.candidates.size} new=$added " +
                        "query=${if (result.memoized) "memoized" else "resolved"}"
                )
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                session.failures++
                session.intentProbeFailures++
                session.report.appendLine("${probe.label} ERROR=${failure.javaClass.name}")
            } finally {
                session.intentQueryMillis += (System.nanoTime() - probeStartNanos) / 1_000_000
            }
        }
        session.report.appendLine(
            "probeQueries total=${allProbes.size} memoized=${session.memoHits} " +
                "resolved=${allProbes.size - session.memoHits}"
        )
    }

    /**
     * Diagnostic browser baseline for the current user only. No candidate is added: it reuses the
     * already executed BROWSABLE catalog probe count from [ScanSession.memo] and keeps only the
     * cheap single-component resolveActivity call, so no second http/https enumeration happens.
     */
    private fun appendBrowserBaseline(session: ScanSession) {
        if (session.request.profile != null) return
        val baselineFlags = queryFlags(IntentKind.BROWSER, discovery = true)
        for (scheme in BROWSER_SCHEMES) {
            val probeIntent = Intent(Intent.ACTION_VIEW, Uri.parse("$scheme://$EXAMPLE_HOST/"))
                .addCategory(Intent.CATEGORY_BROWSABLE)
            val resolved = runCatching {
                @Suppress("DEPRECATION")
                context.packageManager.resolveActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse("$scheme://$EXAMPLE_HOST"))
                        .addCategory(Intent.CATEGORY_BROWSABLE),
                    PackageManager.MATCH_DEFAULT_ONLY,
                )?.activityInfo
            }.getOrNull()
            session.report.appendLine(
                "browserBaseline scheme=$scheme flags=0x${baselineFlags.toString(16)} " +
                    "count=${session.memo.count(probeIntent, baselineFlags) ?: "unavailable"} " +
                    "resolved=${resolved?.packageName}/${resolved?.name} source=catalogProbe"
            )
        }
    }

    /**
     * Proactive Root/Shell shortcut sweep over the shortcut-sharing packages already found. Side
     * effects: appends usable candidates, counts an environment status the shell cannot answer as a
     * failure (and as a shortcut failure) and records [ScanSession.shortcutStartNanos]. Cancellation
     * is checked before the root round trip.
     */
    private suspend fun scanProactiveShortcuts(session: ScanSession) {
        val request = session.request
        currentCoroutineContext().ensureActive()
        val sharePackages = session.found.asSequence()
            .filter { it.rule.kind in setOf(IntentKind.SHARE, IntentKind.SHARE_MULTIPLE,
                IntentKind.SEND_TO, IntentKind.DIRECT_SHARE) }
            .map { it.rule.packageName }.distinct().toList()
        val activeKinds = request.proactiveOptions.requestedKinds
        val allowed = request.proactiveOptions.mayQuery(request.manualProactive)
        session.shortcutStartNanos = System.nanoTime()
        if (allowed) {
            val snapshot = proactiveShortcuts.scanCached(
                request.userId, sharePackages, activeKinds,
                request.proactiveOptions.cacheMillis, request.manualProactive
            )
            val active = snapshot.current
            if (active.status in setOf("root_unavailable", "query_failed",
                    "unsupported_or_locked", "invalid_user", "package_listing_failed",
                    "package_listing_empty")) {
                session.failures++
                session.shortcutFailures++
            }
            session.report.appendLine("proactiveShortcuts source=${active.source} status=${active.status} " +
                "kinds=${activeKinds.joinToString(",")} count=${active.candidates.size} " +
                "queriedPackages=${active.queriedPackages}")
            if (snapshot.usable != null) session.found += snapshot.usable.candidates
        } else {
            session.report.appendLine("proactiveShortcuts status=disabled_or_manual " +
                "mode=${request.proactiveOptions.trigger} kinds=${activeKinds.joinToString(",")}")
        }
    }

    /**
     * Launcher Shortcut Host observations for the selected user, acting as an observation rather
     * than an opt-in proactive Root scan. Side effects: appends candidates (deduplicated by rule id)
     * and one report line. Cancellation is checked before the observation read.
     */
    private suspend fun scanLauncherShortcuts(session: ScanSession) {
        val request = session.request
        currentCoroutineContext().ensureActive()
        // A Launcher Shortcut Host snapshot is an observation, not an opt-in
        // proactive Root scan. Also consume it for a selected work/secondary
        // profile: SpecialEntryDiscovery runs only for the current process user.
        val now = System.currentTimeMillis()
        val launcherShortcuts = observedShortcutCache.snapshot().asSequence()
            .filter { it.userId == request.userId &&
                it.kind == IntentKind.SHORTCUT_ITEM.name &&
                now - it.observedAt in 0..600_000L }
            .mapNotNull { record ->
                val rule = ComponentRule(
                    IntentKind.SHORTCUT_ITEM, record.packageName, record.syntheticClass)
                    if (!rule.isValid()) return@mapNotNull null
                val app = if (request.profile == null) runCatching {
                    context.packageManager.getApplicationInfo(record.packageName, 0)
                }.getOrNull() else null
                val owner = app?.let { runCatching {
                    it.loadLabel(context.packageManager).toString()
                }.getOrNull() } ?: record.packageName
                ComponentCandidate(
                    rule = rule,
                    appLabel = owner,
                    activityLabel = record.label.ifBlank { owner },
                    appType = app?.listCleanerAppType() ?: AppType.USER,
                    evidence = listOf(
                        "ACTIVE_SHORTCUT_CANDIDATE source=LAUNCHER_HOST userId=${request.userId}",
                        "publishedShortcut=true launcherPopupVisibility=unverified",
                    ),
                )
            }.distinctBy { it.rule.id }.toList()
        if (launcherShortcuts.isNotEmpty()) session.found += launcherShortcuts
        session.report.appendLine("launcherShortcutHost userId=${request.userId} current=${launcherShortcuts.size}")
    }

    /**
     * Merges, hydrates and unifies the discovered records into the publishable catalog. `merge`
     * already applies the single catalog ordering contract, and Documents UI unification preserves
     * it, so no second sort is needed. Read-only for the session.
     */
    private fun collectCatalogResult(session: ScanSession): List<ComponentCandidate> =
        com.yagay.ListCleaner.domain.unifyDocumentsUiCandidates(
            merge(session.found).map(session.metadata::hydrate)
        )

    /**
     * Completes the report with the timing/summary prelude and resolves the user-facing warning.
     * Side effects: overwrites [lastReport] and [scanWarning].
     */
    private fun finishScanReport(session: ScanSession, result: List<ComponentCandidate>) {
        val userId = session.request.userId
        session.report.insert(0, "scanTiming userId=$userId specialMs=${session.specialMillis} " +
            "batchMs=${session.batchMillis} intentQueriesMs=${session.intentQueryMillis} " +
            "shortcutsMs=${(System.nanoTime() - session.shortcutStartNanos) / 1_000_000} " +
            "totalMs=${(System.nanoTime() - session.startedAtNanos) / 1_000_000}\n")
        session.report.insert(0, "scanSummary userId=$userId specialFailures=${session.special.failures.size} " +
            "intentProbeFailures=${session.intentProbeFailures} " +
            "shortcutFailures=${session.shortcutFailures} " +
            "unavailableSources=${session.special.unavailable.size} totalFailures=${session.failures}\n")
        session.report.appendLine("finishedAt=${Instant.now()} unique=${result.size} failures=${session.failures}")
        lastReport = session.report.toString()
        // Only a real failure earns a user-facing warning. A source that this device, Android
        // version or shell API cannot answer at all is a permanent property of the environment:
        // retrying cannot change it, so a warning would be a dead end the user can never clear.
        // The unavailability stays in the scan report for bug reports, not on the screen.
        scanWarning = when {
            session.failures > 0 -> context.getString(R.string.catalog_partial_scan_failed, session.failures)
            else -> null
        }
    }

    /**
     * Publishes the completed scan. Side effects: writes both state flows, caches the fingerprint
     * and elapsed timestamp that allow reuse, and recomputes [invalidated]. Cancellation is checked
     * first so a superseded refresh/profile scan cannot publish an outdated catalog snapshot.
     */
    private suspend fun publishCatalogSnapshot(
        session: ScanSession,
        result: List<ComponentCandidate>,
        revisionAtScanStart: Long,
    ) {
        val request = session.request
        // A cancelled scan from a previous refresh/profile must not publish an
        // outdated catalog snapshot after a newer request has begun.
        currentCoroutineContext().ensureActive()
        mutableCandidates.value = result
        mutableSnapshot.value = Snapshot(request.userId, result, CandidateScanEvidence(
            userId = request.userId,
            observedAtMillis = System.currentTimeMillis(),
            candidateCount = result.size,
            failedSources = session.failures,
            unavailableSources = session.special.unavailable.size,
        ))
        cachedInputFingerprint = request.inputFingerprint
        lastCompletedScanElapsedMs = android.os.SystemClock.elapsedRealtime()
        // An incomplete scan must be retried; caching a partial scan as complete can turn a
        // transient Shell/PackageManager failure into a persistent zero. A source that this
        // device or Android version cannot answer at all is different: retrying it would fail
        // identically every time, so it is recorded as unavailable without invalidating the
        // cache and without raising a warning the user cannot act on.
        invalidated = session.failures > 0 || mutableRevision.value != revisionAtScanStart
    }

    /**
     * Real-file probe. It returns full candidate records (label/icon/type hydrated) and never
     * mutates the management catalog snapshot.
     */
    suspend fun inspectFile(uri: Uri): List<ComponentCandidate> = withContext(Dispatchers.IO) {
        try {
            val mime = context.contentResolver.getType(uri)
            val intent = Intent(Intent.ACTION_VIEW).setDataAndType(uri, mime)
            require(intent.intentKind() == IntentKind.OPEN) { context.getString(R.string.catalog_file_type_unconfirmed) }
            val label = "REAL_FILE scheme=${uri.scheme} mime=$mime"
            val metadata = ScanMetadata()
            val result = query(Probe(intent, false, label), discovery = false, metadata = metadata)
            val candidates = merge(result.candidates).map(metadata::hydrate)
            lastFileReport = buildString {
                appendLine("at=${Instant.now()} $label flags=0x${result.flags.toString(16)} raw=${result.raw} kept=${candidates.size}")
                appendLine("Diagnostic only; not merged into the management catalog. Maximum 5000 component details.")
                candidates.take(5_000).forEach {
                    appendLine("${it.rule.id} restricted=${it.restricted}")
                    it.evidence.forEach { reason -> appendLine("  $reason") }
                }
            }
            candidates
        } catch (failure: Exception) {
            lastFileReport = "at=${Instant.now()} scheme=${uri.scheme} error=${failure.javaClass.name}"
            throw failure
        }
    }

    @Suppress("DEPRECATION")
    private fun query(
        probe: Probe,
        discovery: Boolean = true,
        profile: ProfilePackageQuery? = null,
        memo: ResolverQueryMemo = ResolverQueryMemo(),
        metadata: ScanMetadata = ScanMetadata(),
    ): QueryResult {
        val intentKind = probe.intent.intentKind() ?: return QueryResult(emptyList(), 0)
        val flags = queryFlags(intentKind, discovery)
        check(flags and (PackageManager.MATCH_DISABLED_COMPONENTS or PackageManager.MATCH_DISABLED_UNTIL_USED_COMPONENTS) == 0)
        val (raw, memoized) = memo.resolve(QueryKey(probe.intent, flags)) {
            profile?.query(probe.intent, flags)
                ?: context.packageManager.queryIntentActivities(probe.intent, flags)
        }
        val managerUid = android.os.Process.myUid()
        val candidates = raw.mapNotNull { info ->
            val activity = info.activityInfo ?: return@mapNotNull null
            // Shell reconstructs ResolveInfo without resolved IntentFilter metadata.
            // webTargetKind() would incorrectly label every cross-user browser as DEEP_LINK.
            // Keep those web handlers as provisional BROWSER candidates until a role
            // observation or explicit IntentFilter evidence can classify them.
            val kind = if (intentKind == IntentKind.BROWSER && profile == null)
                info.webTargetKind() else intentKind
            val canonicalClass = ComponentIdentity.canonicalClassName(activity.packageName, activity.name, activity.targetActivity)
            val rule = ComponentRule(kind, activity.packageName, canonicalClass)
            if (!rule.isValid()) return@mapNotNull null
            val targetUid = if (profile == null) activity.applicationInfo?.uid ?: -1 else -1
            val restricted = FilterPolicy.catalogRestricted(activity.exported, targetUid, managerUid)
            val facts = buildList {
                add("SYSTEM_STATE activityEnabled=${activity.enabled} appEnabled=${activity.applicationInfo?.enabled}")
                add("exported=${activity.exported} targetUid=$targetUid managerUid=$managerUid")
                if (activity.targetActivity?.isNotBlank() == true) {
                    add("activityAlias=${activity.name} targetActivity=${activity.targetActivity} canonical=$canonicalClass")
                }
                if (restricted) add("RESTRICTED non-exported foreign component; excluded from ordinary catalog")
                if (profile != null && intentKind == IntentKind.BROWSER)
                    add("PROFILE_WEB_HANDLER roleEligibility=unverified filterUnavailable=true")
                activity.permission?.takeIf { it.isNotBlank() }?.let { permission ->
                    val granted = runCatching {
                        context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
                    }.getOrNull()
                    add("permission=$permission managerGranted=${granted ?: "unknown"}; source-app permission not inferred")
                }
            }
            val meta = metadata.of(activity.applicationInfo)
            // Labels/app types are package-cached for the whole scan. The icon stays null here and
            // is decoded once for the merged winning record in ScanMetadata.hydrate().
            ComponentCandidate(
                rule = rule,
                appLabel = meta?.appLabel ?: activity.packageName,
                activityLabel = metadata.activityLabel(info, activity),
                appType = meta?.appType ?: AppType.USER,
                evidence = listOf(probe.label + " flags=0x${flags.toString(16)}") + facts,
                restricted = restricted,
                broadMatch = probe.broad,
                browserHosts = if (kind == IntentKind.DEEP_LINK) {
                    setOfNotNull(normalizeBrowserHost(probe.intent.data?.host))
                } else emptySet()
            )
        }
        return QueryResult(candidates, raw.size, flags, memoized)
    }

    @Suppress("DEPRECATION")
    private fun declaredDeepLinkCandidates(
        handlersByHost: Map<String, Set<DeclaredDeepLinkHandler>>,
        metadata: ScanMetadata,
    ): List<ComponentCandidate> {
        if (handlersByHost.isEmpty()) return emptyList()
        val managerUid = android.os.Process.myUid()
        val result = mutableListOf<ComponentCandidate>()

        handlersByHost.toSortedMap().forEach { (rawHost, handlers) ->
            val host = normalizeBrowserHost(rawHost) ?: return@forEach
            handlers.forEach handlerLoop@ { handler ->
                val component = ComponentName(handler.packageName, handler.className)
                val activity = runCatching {
                    context.packageManager.getActivityInfo(component, 0)
                }.getOrNull() ?: return@handlerLoop
                val applicationInfo = activity.applicationInfo ?: return@handlerLoop

                if (!activity.enabled || !applicationInfo.enabled) return@handlerLoop

                val canonicalClass = ComponentIdentity.canonicalClassName(
                    activity.packageName,
                    activity.name,
                    activity.targetActivity
                )
                val rule = ComponentRule(
                    IntentKind.DEEP_LINK,
                    activity.packageName,
                    canonicalClass
                )
                if (!rule.isValid()) return@handlerLoop

                val targetUid = applicationInfo.uid
                val restricted = FilterPolicy.catalogRestricted(
                    activity.exported,
                    targetUid,
                    managerUid
                )
                val evidence = buildList {
                    add("DECLARED_APP_LINK host=$host source=package_resolver")
                    add(
                        "SYSTEM_STATE activityEnabled=${activity.enabled} " +
                            "appEnabled=${applicationInfo.enabled}"
                    )
                    add(
                        "exported=${activity.exported} targetUid=$targetUid " +
                            "managerUid=$managerUid"
                    )
                    if (activity.targetActivity?.isNotBlank() == true) {
                        add(
                            "activityAlias=${activity.name} " +
                                "targetActivity=${activity.targetActivity} canonical=$canonicalClass"
                        )
                    }
                    if (restricted) {
                        add("RESTRICTED non-exported foreign component; excluded from ordinary catalog")
                    }
                }

                val meta = metadata.of(applicationInfo)
                result += ComponentCandidate(
                    rule = rule,
                    appLabel = meta?.appLabel ?: activity.packageName,
                    activityLabel = runCatching {
                        activity.loadLabel(context.packageManager).toString()
                    }.getOrDefault(activity.name.substringAfterLast('.')),
                    appType = meta?.appType ?: AppType.USER,
                    evidence = evidence,
                    restricted = restricted,
                    broadMatch = false,
                    browserHosts = setOf(host)
                )
            }
        }
        return result
    }

    private fun appLinkFallbackProbes(
        discovery: BrowserLinkDiscoveryResult
    ): List<Probe> {
        if (discovery.packagesByHost.isEmpty()) return emptyList()

        val declaredPackagesByHost = discovery.declaredHandlersByHost
            .mapValues { (_, handlers) -> handlers.mapTo(hashSetOf()) { it.packageName } }

        return buildList {
            var pairCount = 0
            discovery.packagesByHost.toSortedMap().forEach hostLoop@ { (rawHost, packages) ->
                val host = normalizeBrowserHost(rawHost) ?: return@hostLoop
                packages.sorted().forEach packageLoop@ { packageName ->
                    if (pairCount >= MAX_APP_LINK_FALLBACK_PAIRS) return@packageLoop
                    if (packageName in declaredPackagesByHost[host].orEmpty()) return@packageLoop
                    pairCount++

                    APP_LINK_FALLBACK_PATHS.forEach { path ->
                        val uri = Uri.parse("https://$host$path")
                        add(
                            Probe(
                                Intent(Intent.ACTION_VIEW, uri)
                                    .addCategory(Intent.CATEGORY_BROWSABLE)
                                    .setPackage(packageName),
                                false,
                                "APP_LINK_FALLBACK host=$host package=$packageName path=$path"
                            )
                        )
                    }
                }
            }
        }
    }

    private fun loadAppLabel(applicationInfo: ApplicationInfo): String {
        val packageName = applicationInfo.packageName
        appLabelCache.get(packageName)?.let { return it }
        return runCatching {
            applicationInfo.loadLabel(context.packageManager).toString()
        }.getOrDefault(packageName).also { appLabelCache.put(packageName, it) }
    }

    private fun loadAppIcon(packageName: String, loader: () -> Drawable): Bitmap? {
        appIconCache.get(packageName)?.let { return it }
        return runCatching { loader().toBitmap(width = 96, height = 96) }.getOrNull()
            ?.also { appIconCache.put(packageName, it) }
    }

    private fun probes(
        customDefinitions: Map<OpenPreset, CustomOpenDefinition>,
        browserHosts: Set<String>
    ): List<Probe> = buildList {
        for ((mime, file) in FILE_TYPES) {
            for (action in SHARE_ACTIONS) {
                add(Probe(Intent(action).setType(mime), false, "${action.substringAfterLast('.')} mime=$mime"))
            }
            for (scheme in FILE_VIEW_SCHEMES) {
                val uri = when (scheme) {
                    "content" -> "content://com.yagay.ListCleaner.placeholder/$file"
                    "file" -> "file:///storage/emulated/0/Download/$file"
                    else -> "https://$EXAMPLE_HOST/$file"
                }
                add(Probe(Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(uri), mime), false, "VIEW scheme=$scheme mime=$mime sample=$file"))
            }
        }

        customDefinitions.toSortedMap(compareBy { it.ordinal }).forEach { (preset, definition) ->
            val fallbackExt = definition.extensions.firstOrNull() ?: "custom"
            definition.mimeTypes.take(24).forEachIndexed { index, mime ->
                val sample = "custom-$index.$fallbackExt"
                for (action in SHARE_ACTIONS) {
                    add(Probe(
                        Intent(action).setType(mime), false,
                        "CUSTOM preset=${preset.name} ${action.substringAfterLast('.')} mime=$mime"
                    ))
                }
                for (scheme in CONTENT_FILE_SCHEMES) {
                    val uri = if (scheme == "content") {
                        "content://com.yagay.ListCleaner.placeholder/$sample"
                    } else {
                        "file:///storage/emulated/0/Download/$sample"
                    }
                    add(Probe(
                        Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(uri), mime),
                        false,
                        "CUSTOM preset=${preset.name} VIEW scheme=$scheme mime=$mime sample=$sample"
                    ))
                }
            }
            definition.extensions.take(48).forEach { ext ->
                val sample = "custom.$ext"
                val uri = "content://com.yagay.ListCleaner.placeholder/$sample"
                add(Probe(
                    Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(uri), "application/octet-stream"),
                    false,
                    "CUSTOM preset=${preset.name} VIEW scheme=content mime=application/octet-stream sample=$sample"
                ))
            }
        }

        val webHosts = linkedSetOf(EXAMPLE_HOST).apply { addAll(browserHosts) }
        for (host in webHosts) {
            for (scheme in BROWSER_SCHEMES) {
                add(Probe(
                    Intent(Intent.ACTION_VIEW, Uri.parse("$scheme://$host/"))
                        .addCategory(Intent.CATEGORY_BROWSABLE),
                    false,
                    "BROWSER scheme=$scheme host=$host path=/"
                ))
            }
        }
        listOf(
            "magnet" to "magnet:?xt=urn:btih:0123456789abcdef0123456789abcdef01234567",
            "geo" to "geo:0,0?q=London",
            "mailto" to "mailto:test@example.com",
            "tel" to "tel:123456789",
            "sms" to "sms:123456789",
            "smsto" to "smsto:123456789"
        ).forEach { (scheme, value) ->
            add(Probe(Intent(Intent.ACTION_VIEW, Uri.parse(value)), false, "VIEW scheme=$scheme"))
        }
        additionalEntryProbes().forEach { entry ->
            add(Probe(entry.intent, entry.broad, entry.label))
        }
        add(Probe(Intent(Intent.ACTION_PROCESS_TEXT).setType("text/plain"), false, "PROCESS_TEXT mime=text/plain"))
        for (mime in BROAD_MIME_TYPES) {
            for (action in SHARE_ACTIONS) {
                add(Probe(Intent(action).setType(mime), true, "BROAD ${action.substringAfterLast('.')} mime=$mime"))
            }
            for (scheme in CONTENT_FILE_SCHEMES) {
                val uri = if (scheme == "content") "content://com.yagay.ListCleaner.placeholder/item" else "file:///item"
                add(Probe(
                    Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(uri), mime),
                    true,
                    "BROAD VIEW scheme=$scheme mime=$mime"
                ))
            }
        }
    }

    companion object {
        fun queryFlags(kind: IntentKind, discovery: Boolean): Int =
            (if (discovery) PackageManager.MATCH_ALL else 0) or
                (if (kind == IntentKind.PROCESS_TEXT) 0 else PackageManager.MATCH_DEFAULT_ONLY) or
                (if (kind == IntentKind.BROWSER || kind == IntentKind.DEEP_LINK) PackageManager.GET_RESOLVED_FILTER else 0)

        fun merge(items: List<ComponentCandidate>): List<ComponentCandidate> =
            items.groupBy { it.rule.id }.values.map { matches ->
                val first = matches.firstOrNull { it.isCatalogCandidate } ?: matches.first()
                first.copy(
                    evidence = matches.flatMap { it.evidence }.distinct()
                        .sortedBy { !it.startsWith("REAL_FILE ") }.take(256),
                    restricted = matches.all { it.restricted },
                    unavailable = matches.all { it.unavailable },
                    broadMatch = matches.all { it.broadMatch },
                    browserHosts = matches.flatMap { it.browserHosts }.toSet()
                )
            }.sortedWith(CANDIDATE_ORDER)

        /** Single catalog ordering contract shared by every publication path. */
        private val CANDIDATE_ORDER = compareBy<ComponentCandidate>(
            { it.rule.kind.ordinal }, { it.appLabel.lowercase() }, { it.rule.id },
        )

        private val BROWSER_SCHEMES = listOf("http", "https")
        private const val EXAMPLE_HOST = "example.com"
        private val SHARE_ACTIONS = listOf(Intent.ACTION_SEND, Intent.ACTION_SEND_MULTIPLE)
        private val FILE_VIEW_SCHEMES = listOf("content", "file", "https")
        private val CONTENT_FILE_SCHEMES = listOf("content", "file")
        private val BROAD_MIME_TYPES = listOf("*/*", "image/*", "video/*", "audio/*")

        private const val MAX_APP_LINK_FALLBACK_PAIRS = 256
        private val APP_LINK_FALLBACK_PATHS = listOf(
            "/",
            "/a",
            "/a/b",
            "/a/b/issues/1",
            "/issues/1",
            "/pull/1"
        )

        private val FILE_TYPES = listOf(
            "text/plain" to "sample.txt", "text/html" to "sample.html",
            "image/jpeg" to "sample.jpg", "image/png" to "sample.png",
            "video/mp4" to "sample.mp4", "audio/mpeg" to "sample.mp3",
            "application/pdf" to "sample.pdf", "application/epub+zip" to "sample.epub",
            "application/vnd.android.package-archive" to "sample.apk", "application/x-bittorrent" to "sample.torrent",
            "text/markdown" to "sample.md", "text/csv" to "sample.csv", "application/json" to "sample.json",
            "application/xml" to "sample.xml", "image/svg+xml" to "sample.svg", "image/gif" to "sample.gif",
            "application/zip" to "sample.zip", "application/vnd.rar" to "sample.rar",
            "application/msword" to "sample.doc", "application/vnd.openxmlformats-officedocument.wordprocessingml.document" to "sample.docx",
            "application/vnd.ms-excel" to "sample.xls", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" to "sample.xlsx",
            "application/vnd.ms-powerpoint" to "sample.ppt", "application/vnd.openxmlformats-officedocument.presentationml.presentation" to "sample.pptx",
            // Additional concrete probes make the unified list a more complete
            // union than the old per-type UI; wildcard-only queries miss many
            // MIME-specific receivers on Android.
            "image/webp" to "sample.webp", "image/avif" to "sample.avif",
            "image/heic" to "sample.heic", "image/tiff" to "sample.tif",
            "image/bmp" to "sample.bmp",
            "video/webm" to "sample.webm", "video/quicktime" to "sample.mov",
            "video/x-matroska" to "sample.mkv", "video/3gpp" to "sample.3gp",
            "audio/ogg" to "sample.ogg", "audio/flac" to "sample.flac",
            "audio/wav" to "sample.wav", "audio/mp4" to "sample.m4a",
            "application/vnd.oasis.opendocument.text" to "sample.odt",
            "application/vnd.oasis.opendocument.spreadsheet" to "sample.ods",
            "application/vnd.oasis.opendocument.presentation" to "sample.odp",
            "application/rtf" to "sample.rtf",
            "application/x-7z-compressed" to "sample.7z",
            "application/x-rar-compressed" to "sample.rar",
            "application/gzip" to "sample.gz", "application/x-tar" to "sample.tar",
            "application/x-zip-compressed" to "sample.zip",
            "text/calendar" to "sample.ics", "text/vcard" to "sample.vcf",
            "application/yaml" to "sample.yaml", "application/octet-stream" to "sample.bin"
        )
    }
}

