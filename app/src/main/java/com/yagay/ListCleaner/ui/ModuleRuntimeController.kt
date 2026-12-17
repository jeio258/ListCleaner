package com.yagay.ListCleaner.ui

import android.util.Log
import com.yagay.ListCleaner.BuildConfig
import com.yagay.ListCleaner.ListCleanerApp
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.data.ResolverScopeDetector
import com.yagay.ListCleaner.data.ScopeDetection
import com.yagay.ListCleaner.domain.RuntimeProtocol
import com.yagay.ListCleaner.runtime.ServiceSession
import io.github.libxposed.service.XposedService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class RunningTargetStatus(val processName: String, val state: String, val version: Long)

data class ModuleStatus(
    // Suppress misleading "LSPosed disconnected" on the first uninitialized frame.
    val checked: Boolean = false,
    val connected: Boolean = false,
    val apiVersion: Int? = null,
    val grantedScope: Set<String> = emptySet(),
    val runningTargets: List<RunningTargetStatus> = emptyList(),
    val detection: ScopeDetection = ScopeDetection(),
    val scopeKnown: Boolean = false,
    val requesting: Boolean = false,
    val message: String? = null,
    val error: String? = null
) {
    val missingScope: Set<String> get() = detection.recommended - grantedScope
    val outdated: Boolean get() = runningTargets.any {
        !RuntimeProtocol.hookCompatible(
            it.state,
            it.version,
            BuildConfig.HOOK_COMPAT_VERSION_CODE,
            BuildConfig.VERSION_CODE.toLong()
        )
    }
}

/** Owns LSPosed service/session state, scope requests and hook-generation restart checks. */
internal class ModuleRuntimeController(
    private val app: ListCleanerApp,
    private val scope: CoroutineScope
) {
    private val scopeDetector = ResolverScopeDetector(app)
    private var statusGeneration = 0L
    private var scopeGeneration = 0L
    private var scopeRequestInFlight = false
    private val detectionMutex = Mutex()

    @Volatile
    private var cachedDetection: ScopeDetection? = null

    private val mutableStatus = MutableStateFlow(ModuleStatus())
    val status: StateFlow<ModuleStatus> = mutableStatus.asStateFlow()


    /**
     * Read the service state and (optionally) the Resolver scope detection.
     *
     * [refreshDetection] is reserved for a new session binding and explicit "re-check"
     * requests: it re-probes every Resolver host and therefore must not run on every resume.
     */
    suspend fun readStatus(
        session: ServiceSession? = app.currentSession(),
        refreshDetection: Boolean = false
    ): ModuleStatus {
        val generation = ++statusGeneration
        val status = withContext(Dispatchers.IO) {
            val detection = scopeDetection(refreshDetection)
            var result = ModuleStatus(connected = session != null, detection = detection)
            val service = session?.service
            if (service != null) {
                try {
                    result = result.copy(
                        apiVersion = service.apiVersion,
                        grantedScope = service.scope.toSet(),
                        scopeKnown = true
                    )
                    result = if ((result.apiVersion ?: 0) >= 102) {
                        result.copy(runningTargets = service.runningTargets.map {
                            RunningTargetStatus(it.processName, it.state.name, it.loadedVersionCode)
                        })
                    } else result.copy(error = app.getString(R.string.module_target_detection_unsupported))
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    Log.e(TAG, "Module status read failed", failure)
                    result = result.copy(error = app.getString(R.string.module_status_read_failed))
                }
            }
            result
        }
        if (generation == statusGeneration && app.isCurrent(session)) {
            mutableStatus.value = status.copy(
                checked = true,
                requesting = scopeRequestInFlight
            )
        }
        // Any completed read (full or lightweight) restarts the resume throttle window.
        return status
    }

    /**
     * Resolver probes are expensive and shared by every status reader. Serialize them so a
     * resume and a session binding cannot probe the same hosts concurrently; a lightweight read
     * reuses the cached result whenever one exists.
     */
    private suspend fun scopeDetection(refresh: Boolean): ScopeDetection = detectionMutex.withLock {
        if (!refresh) cachedDetection?.let { return@withLock it }
        scopeDetector.detect().also { cachedDetection = it }
    }

    /**
     * Complete check: re-detect the Resolver scope, read the service state and (optionally)
     * transfer the configuration. Used by explicit "re-check", Scope requests and the first
     * session binding.
     */
    suspend fun detect(sync: Boolean = true): ModuleStatus {
        val status = readStatus(refreshDetection = true)
        if (sync) app.synchronize()
        return status
    }

    /** Fire-and-forget [detect] for UI callbacks that only need the side effects. */
    fun refreshDetection(sync: Boolean = true) {
        scope.launch { detect(sync) }
    }

    fun requestScope() {
        if (scopeRequestInFlight) return
        val generation = ++scopeGeneration
        scopeRequestInFlight = true
        mutableStatus.value = mutableStatus.value.copy(requesting = true, message = null)
        scope.launch {
            val session = app.currentSession()
            fun current(): Boolean = generation == scopeGeneration && app.isCurrent(session)
            try {
                val active = session ?: error(app.getString(R.string.scope_lsposed_not_connected))
                val service = active.service
                // A Scope request is an explicit check: re-detect hosts before recommending.
                val currentStatus = readStatus(active, refreshDetection = true)
                check(current()) { app.getString(R.string.scope_service_changed_retry) }
                check(currentStatus.scopeKnown) { currentStatus.error ?: app.getString(R.string.scope_granted_read_failed) }
                check(currentStatus.detection.recommended.isNotEmpty()) { app.getString(R.string.scope_no_auto_host) }
                val missing = currentStatus.missingScope.toList()
                if (missing.isEmpty()) {
                    if (current()) {
                        mutableStatus.value = currentStatus.copy(
                            requesting = true,
                            message = app.getString(R.string.scope_all_recommended_granted)
                        )
                    }
                    return@launch
                }
                val approved = withTimeoutOrNull(120_000) {
                    suspendCancellableCoroutine<List<String>> { continuation ->
                        service.requestScope(missing, object : XposedService.OnScopeEventListener {
                            override fun onScopeRequestApproved(approved: List<String>) {
                                if (continuation.isActive) continuation.resume(approved)
                            }

                            override fun onScopeRequestFailed(message: String) {
                                if (continuation.isActive) continuation.resumeWithException(IllegalStateException(message))
                            }
                        })
                    }
                }
                check(current()) { app.getString(R.string.scope_service_changed_result) }
                // Confirming a granted Scope requires re-probing the Resolver hosts; reusing the
                // pre-request cache would always report the old "still missing" result.
                val refreshed = readStatus(active, refreshDetection = true)
                val message = when {
                    approved == null -> app.getString(R.string.scope_request_timeout)
                    !refreshed.scopeKnown -> app.getString(R.string.scope_result_unverified)
                    refreshed.missingScope.isNotEmpty() -> app.getString(
                        R.string.scope_still_missing,
                        refreshed.missingScope.joinToString()
                    )
                    else -> app.getString(R.string.scope_granted_confirmed)
                }
                if (current()) mutableStatus.value = refreshed.copy(message = message, requesting = true)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                Log.e(TAG, "Scope request failed", failure)
                if (current()) {
                    mutableStatus.value = mutableStatus.value.copy(error = app.getString(R.string.scope_request_failed))
                }
            } finally {
                if (generation == scopeGeneration) {
                    scopeRequestInFlight = false
                    if (app.isCurrent(session)) {
                        mutableStatus.value = mutableStatus.value.copy(requesting = false)
                    } else {
                        readStatus()
                    }
                }
            }
        }
    }

    private companion object {
        const val TAG = "ListCleaner.ModuleRuntime"
        /** Minimum interval between lifecycle-driven status reads. */
    }
}
