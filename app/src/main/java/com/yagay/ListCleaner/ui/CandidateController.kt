package com.yagay.ListCleaner.ui

import android.util.Log
import com.yagay.ListCleaner.ListCleanerApp
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.data.BrowserLinkDiscovery
import com.yagay.ListCleaner.data.BrowserLinkDiscoveryResult
import com.yagay.ListCleaner.data.ObservedEntryCache
import com.yagay.ListCleaner.data.ProactiveScanOptions
import com.yagay.ListCleaner.data.ProactiveTrigger
import com.yagay.ListCleaner.domain.AuthorityCandidatePolicy
import com.yagay.ListCleaner.domain.ComponentCandidate
import com.yagay.ListCleaner.domain.ComponentRule
import com.yagay.ListCleaner.domain.normalizeLogicalCandidates
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Owns fast catalog scans and the slower enrichment sources independently from UI navigation state.
 *
 * Publication contract: the local `catalog.scan` result is published first and never waits for
 * Direct Share polling or App-Link discovery. Enrichment sources publish through the same
 * generation/user check and are merged by re-running the single catalog entry point, so
 * classification, evidence and configured-rule completion rules are applied exactly once.
 */
internal class CandidateController(
    private val app: ListCleanerApp,
    private val scope: CoroutineScope,
) {
    private val browserLinkDiscovery = BrowserLinkDiscovery()
    private val observedEntryCache = ObservedEntryCache(app)
    private val mutableCandidates = MutableStateFlow<List<ComponentCandidate>>(emptyList())
    val candidates: StateFlow<List<ComponentCandidate>> = mutableCandidates.asStateFlow()

    private val mutableBrowserHosts = MutableStateFlow<Set<String>>(emptySet())
    val browserHosts: StateFlow<Set<String>> = mutableBrowserHosts.asStateFlow()

    private val mutableLoading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = mutableLoading.asStateFlow()

    private val mutableError = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = mutableError.asStateFlow()

    private var refreshJob: Job? = null
    private var browserRefreshJob: Job? = null
    private var browserDiscoveryJob: Deferred<BrowserLinkDiscoveryResult>? = null
    private var directShareJob: Job? = null
    private var generation = 0L
    private var renderedUserId: Int? = null
    private var directShareWarning: String? = null
    /** Number of background sources currently allowed to publish; guarded by the main dispatcher. */
    private var activeEnrichmentSources = 0
    /** Bumped when a profile switch discards every in-flight source's accounting. */
    private var enrichmentEpoch = 0L
    private var directShareRunning = false
    /** A refresh requested while an enrichment source was running, replayed once it finishes. */
    private var deferredRefresh = false
    /** Catalog revision already consumed by the scan that just ran; avoids a self-triggered rescan. */
    private var consumedCatalogRevision = -1L

    private fun isCurrent(requestGeneration: Long, requestUserId: Int): Boolean =
        CandidateScanPublicationPolicy.isCurrent(
            requestGeneration = requestGeneration,
            activeGeneration = generation,
            requestUserId = requestUserId,
            activeUserId = app.rules.activeUser.value,
            displayedUserId = renderedUserId,
        )

    init {
        scope.launch {
            var firstRevision = true
            app.catalog.revision.collectLatest { revision ->
                if (firstRevision) {
                    firstRevision = false
                    return@collectLatest
                }
                // A refresh consumes its own invalidation before scanning; only external
                // invalidations (Direct Share merge, package changes, runtime reconciliation)
                // need a follow-up scan. This keeps one full scan per real observation change.
                if (revision == consumedCatalogRevision) return@collectLatest
                delay(REVISION_DEBOUNCE_MS)
                // Re-read after the debounce: a refresh may have consumed this revision (and
                // invalidated again) while the collector was waiting.
                if (app.catalog.revision.value == consumedCatalogRevision) return@collectLatest
                // Let an in-flight scan finish and publish, then merge the new observation.
                // Cancelling it here would throw away completed manager work on every merge.
                refreshJob?.join()
                refresh()
            }
        }
    }

    fun showError(message: String?) {
        mutableError.value = message
    }

    fun clearForSpaceChange() {
        generation++
        refreshJob?.cancel()
        browserRefreshJob?.cancel()
        browserDiscoveryJob?.cancel()
        directShareJob?.cancel()
        browserDiscoveryJob = null
        directShareJob = null
        // Superseded sources must not report completion into the new generation's accounting.
        enrichmentEpoch++
        activeEnrichmentSources = 0
        directShareRunning = false
        deferredRefresh = false
        mutableCandidates.value = emptyList()
        mutableBrowserHosts.value = emptySet()
        renderedUserId = null
        directShareWarning = null
        consumedCatalogRevision = -1L
        mutableLoading.value = true
        mutableError.value = null
    }

    fun refresh(forceCatalog: Boolean = false, manualProactive: Boolean = false) {
        val userId = app.rules.activeUser.value
        // A base scan already published and only background sources are still running. Restarting
        // the pipeline would duplicate root/dumpsys and Direct Share polling, and bumping the
        // generation would discard the result the running source is about to publish. The request
        // is replayed by the finishing source so no observation change is dropped.
        if (!forceCatalog && !manualProactive && renderedUserId == userId && enrichmentPending()) {
            deferredRefresh = true
            return
        }
        // This refresh supersedes any request that was coalesced into the previous one.
        deferredRefresh = false
        val requestGeneration = ++generation
        // Keep the last known candidates visible during same-profile rescans, and
        // retain them if a transient scan fails. Never carry them to another profile.
        if (renderedUserId != userId) {
            mutableCandidates.value = emptyList()
            mutableBrowserHosts.value = emptySet()
            renderedUserId = userId
        }
        refreshJob?.cancel()
        browserRefreshJob?.cancel()
        // A Direct Share warning describes one attempt of this refresh only.
        directShareWarning = null
        // Explicit UI refresh or initial full scan asks system_server to enumerate *unfiltered*
        // Sharing Shortcuts by MIME type. This does not launch the Sharesheet, start target apps,
        // or modify existing cleanup rules. It runs beside the local scan and reports through the
        // catalog revision collector; a failure only keeps the previous observations.
        startDirectShareScanIfRequested(userId, requestGeneration, forceCatalog, manualProactive)
        refreshJob = scope.launch {
            mutableLoading.value = true
            mutableError.value = null
            try {
                // Pull runtime authority observations before catalog discovery. When the observed
                // cache changes, invalidate the catalog so an old empty special-entry result cannot
                // mask newly observed Role/Settings/NFC/manager candidates.
                val observedBefore = observedEntryCache.revisionToken()
                app.synchronizeObservedEntries(userId)
                if (observedEntryCache.revisionToken() != observedBefore) app.catalog.invalidate()
                if (!isCurrent(requestGeneration, userId)) return@launch
                consumedCatalogRevision = app.catalog.revision.value

                val configured = configuredRules()
                val previouslyConfigured = completeLogical(mutableCandidates.value, configured, userId)
                if (!isCurrent(requestGeneration, userId)) return@launch
                mutableCandidates.value = previouslyConfigured

                val cachedBrowserDiscovery = if (userId == app.spaces.currentUserId) {
                    browserLinkDiscovery.snapshot()
                } else BrowserLinkDiscoveryResult()
                if (!isCurrent(requestGeneration, userId)) return@launch
                mutableBrowserHosts.value = cachedBrowserDiscovery.hosts

                // The proactive Direct Share enumeration was started in parallel with this scan
                // (see startDirectShareScan). Its result arrives through the catalog revision
                // collector, so the base candidates below never wait for the runtime polling.
                val proactive = proactiveOptions()
                val baseResult = app.catalog.scan(
                    app.rules.openTypes.value.customDefinitions,
                    app.rules.browserLinks.value.hosts + cachedBrowserDiscovery.hosts,
                    browserDiscovery = cachedBrowserDiscovery,
                    force = forceCatalog,
                    userId = userId,
                    proactiveOptions = proactive,
                    manualProactive = manualProactive,
                )
                if (!isCurrent(requestGeneration, userId)) return@launch
                val resolvedBase = completeLogical(baseResult, configuredRules(), userId)
                if (!isCurrent(requestGeneration, userId)) return@launch
                mutableCandidates.value = resolvedBase
                mutableError.value = combinedScanWarning(directShareWarning)
                mutableLoading.value = false

                // User-requested scans still perform deep link enrichment even when auto discovery is disabled.
                if (userId != app.spaces.currentUserId) return@launch
                if (!UiPreferencesRuntime.current.appLinkEnrichment && !forceCatalog) return@launch
                val attemptEpoch = beginEnrichment()
                browserRefreshJob = scope.launch {
                    try {
                        enrichBrowserLinks(
                            userId = userId,
                            requestGeneration = requestGeneration,
                            cachedDiscovery = cachedBrowserDiscovery,
                            forceDiscovery = forceCatalog,
                            proactive = proactive,
                        )
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (failure: Exception) {
                        Log.w(TAG, "Background App Link enrichment failed", failure)
                    } finally {
                        endEnrichment(attemptEpoch)
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                Log.e(TAG, "Candidate scan failed", failure)
                if (isCurrent(requestGeneration, userId)) mutableError.value = app.getString(R.string.scan_failed)
            } finally {
                if (isCurrent(requestGeneration, userId)) mutableLoading.value = false
            }
        }
    }

    /** Apply the proactive scan mode to Direct Share before the base scan starts. */
    private fun startDirectShareScanIfRequested(
        userId: Int,
        requestGeneration: Long,
        forceCatalog: Boolean,
        manualProactive: Boolean,
    ) {
        val preferences = UiPreferencesRuntime.current
        val requested = preferences.proactiveDirectShare && when (preferences.proactiveScanMode) {
            UiProactiveScanMode.ON_SCAN -> forceCatalog || manualProactive
            UiProactiveScanMode.MANUAL_ONLY -> manualProactive
            UiProactiveScanMode.OFF -> false
        }
        if (requested) startDirectShareScan(userId, requestGeneration)
    }

    /**
     * Direct Share enumeration polls the module runtime for up to eight seconds. It runs beside the
     * base scan, keeps the previous candidates untouched on failure, and publishes successful
     * observations through [ListCleanerApp.requestDirectShareScan]'s catalog invalidation, which
     * the revision collector above turns into one merged rescan.
     */
    private fun startDirectShareScan(userId: Int, requestGeneration: Long) {
        // One enumeration at a time: a UI refresh must not restart the runtime polling.
        if (directShareRunning) return
        directShareRunning = true
        val attemptEpoch = beginEnrichment()
        directShareJob = scope.launch {
            try {
                val merged = runCatching { app.requestDirectShareScan(userId) }.getOrElse { failure ->
                    Log.w(TAG, "Direct Share active scan failed", failure)
                    false
                }
                if (merged) {
                    Log.i(TAG, "Direct Share observations merged user=$userId; awaiting catalog refresh")
                    return@launch
                }
                Log.w(TAG, "Direct Share active scan unavailable user=$userId; preserving observations")
                if (!isCurrent(requestGeneration, userId)) return@launch
                directShareWarning = app.getString(R.string.direct_share_scan_unavailable)
                // Never overwrite a scan failure that the base path already published.
                if (!mutableLoading.value) mutableError.value = combinedScanWarning(directShareWarning)
            } finally {
                // Released before the deferred refresh replay so it can start a new enumeration.
                if (attemptEpoch == enrichmentEpoch) directShareRunning = false
                endEnrichment(attemptEpoch)
            }
        }
    }

    /** Register a background source and return the epoch its completion must still belong to. */
    private fun beginEnrichment(): Long {
        activeEnrichmentSources++
        return enrichmentEpoch
    }

    /**
     * A source finished publishing. The epoch (not a boolean flag) keeps overlapping generations
     * correct: a cancelled predecessor cannot clear the state of the successor that replaced it.
     */
    private fun endEnrichment(epoch: Long) {
        if (epoch != enrichmentEpoch) return
        if (activeEnrichmentSources > 0) activeEnrichmentSources--
        if (!deferredRefresh || enrichmentPending()) return
        deferredRefresh = false
        scope.launch { refresh() }
    }

    /** True while a background source that publishes through the catalog entry point is running. */
    private fun enrichmentPending(): Boolean = activeEnrichmentSources > 0

    /**
     * App-Link discovery is shared between refreshes so a new generation reuses the in-flight
     * root/dumpsys work instead of cancelling and restarting it.
     */
    private fun requestBrowserDiscovery(force: Boolean): Deferred<BrowserLinkDiscoveryResult> {
        browserDiscoveryJob?.takeIf { it.isActive }?.let { return it }
        return scope.async { browserLinkDiscovery.discoverDetailed(force) }.also {
            browserDiscoveryJob = it
        }
    }

    private suspend fun enrichBrowserLinks(
        userId: Int,
        requestGeneration: Long,
        cachedDiscovery: BrowserLinkDiscoveryResult,
        forceDiscovery: Boolean,
        proactive: ProactiveScanOptions,
    ) {
        val discovery = requestBrowserDiscovery(forceDiscovery).await()
        if (!isCurrent(requestGeneration, userId)) return
        mutableBrowserHosts.value = discovery.hosts
        if (!forceDiscovery && discovery == cachedDiscovery) return
        val enriched = app.catalog.scan(
            app.rules.openTypes.value.customDefinitions,
            app.rules.browserLinks.value.hosts + discovery.hosts,
            browserDiscovery = discovery,
            force = true,
            userId = userId,
            proactiveOptions = proactive,
            manualProactive = false,
        )
        if (!isCurrent(requestGeneration, userId)) return
        val resolved = completeLogical(enriched, configuredRules(), userId)
        if (!isCurrent(requestGeneration, userId)) return
        mutableCandidates.value = resolved
        mutableError.value = combinedScanWarning(directShareWarning)
    }

    private fun proactiveOptions(): ProactiveScanOptions =
        UiPreferencesRuntime.current.let { prefs ->
            ProactiveScanOptions(
                trigger = when (prefs.proactiveScanMode) {
                    UiProactiveScanMode.ON_SCAN -> ProactiveTrigger.ON_SCAN
                    UiProactiveScanMode.MANUAL_ONLY -> ProactiveTrigger.MANUAL_ONLY
                    UiProactiveScanMode.OFF -> ProactiveTrigger.OFF
                },
                includeDirectShare = prefs.proactiveDirectShare,
                includeShortcutItems = prefs.proactiveShortcutItems,
                cacheMinutes = prefs.proactiveCacheMinutes,
            )
        }

    private fun combinedScanWarning(extraWarning: String?): String? =
        listOfNotNull(app.catalog.scanWarning?.takeIf { it.isNotBlank() }, extraWarning)
            .joinToString("\n").ifBlank { null }

    private suspend fun completeLogical(
        items: List<ComponentCandidate>,
        configured: Set<ComponentRule>,
        userId: Int,
    ): List<ComponentCandidate> = app.catalog.completeConfigured(
        normalizeLogicalCandidates(AuthorityCandidatePolicy.normalize(items)),
        configured,
        userId = userId,
    )

    private fun configuredRules(): Set<ComponentRule> = buildSet {
        addAll(app.rules.rules.value)
        app.rules.openTypes.value.rules.values.flatten().mapNotNullTo(this, ComponentRule::fromId)
        app.rules.browserLinks.value.rules.values.flatten().mapNotNullTo(this, ComponentRule::fromId)
    }

    private companion object {
        const val TAG = "ListCleaner.Candidates"

        /** Coalesce bursts of catalog invalidations into one rescan. */
        const val REVISION_DEBOUNCE_MS = 250L
    }
}
