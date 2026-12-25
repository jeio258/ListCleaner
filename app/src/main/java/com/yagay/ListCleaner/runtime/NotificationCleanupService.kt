package com.yagay.ListCleaner.runtime

import android.app.Notification
import android.content.Context
import android.content.SharedPreferences
import android.os.SystemClock
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.content.edit
import com.yagay.ListCleaner.data.ComponentRootCommand
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Explicit, user-authorized notification dismissal. Does NOT claim to hide notifications
 * while keeping them posted. Stores package/channel metadata only, never message text.
 */
data class ActiveNotificationRow(
    val key: String,
    val packageName: String,
    val channelId: String,
    val userId: Int,
    val protected: Boolean,
    val category: String? = null,
)

data class RegisteredChannelRow(
    val packageName: String,
    val channelId: String,
    val label: String,
    val importance: Int,
)

enum class ChannelInventoryStatus { COMPLETE, OBSERVED_ONLY, DISCONNECTED }
enum class NotificationScanStatus { DISCONNECTED, CONNECTED, FAILED }
data class NotificationScanState(val status: NotificationScanStatus, val active: Int, val observed: Int)


data class ChannelInventory(
    val items: List<RegisteredChannelRow>,
    val status: ChannelInventoryStatus,
)

/**
 * Bounded, de-duplicated observation history shared by the listener callback path
 * and its background persistence. Pure in-memory state: callers own thread safety,
 * persistence and privacy (package/channel metadata only, never message text).
 */
internal class NotificationObservationHistory(private val limit: Int = 4_000) {
    private val rows = LinkedHashMap<String, ActiveNotificationRow>()

    /** Records live observations; returns true when the visible history content changed. */
    fun record(observations: List<ActiveNotificationRow>): Boolean {
        var changed = false
        observations.forEach { row ->
            val previous = rows.put(key(row), row)
            if (previous == null || !sameObservation(previous, row)) changed = true
        }
        if (trim()) changed = true
        return changed
    }

    /** Restores persisted rows without replacing newer in-memory observations. */
    fun restore(stored: List<ActiveNotificationRow>) {
        stored.forEach { rows.putIfAbsent(key(it), it) }
        trim()
    }

    fun snapshot(): List<ActiveNotificationRow> = rows.values.toList()

    private fun trim(): Boolean {
        var trimmed = false
        while (rows.size > limit) {
            rows.remove(rows.keys.first())
            trimmed = true
        }
        return trimmed
    }

    /**
     * The map key already fixes user/package/channel/category, so only the
     * protection flag can change for an existing observation. Posted-notification
     * keys are unstable and must never be compared here.
     */
    private fun sameObservation(first: ActiveNotificationRow, second: ActiveNotificationRow): Boolean =
        first.protected == second.protected

    companion object {
        /** One identity per user/package/channel/category; posted-notification keys are unstable. */
        fun key(row: ActiveNotificationRow): String =
            "${row.userId}|${row.packageName}|${row.channelId}|${row.category.orEmpty()}"
    }
}

/** Retrieves all registered channels only where platform listener privileges permit it. */
object NotificationCleanupController {
    private const val HISTORY_PREF = "notification_observation"
    private const val HISTORY_KEY = "channels_v1"
    private const val HISTORY_LIMIT = 4_000

    /** Coalesces bursts of posted/removed callbacks into one background write. */
    private const val HISTORY_FLUSH_DELAY_MS = 1_200L

    /** RootNotificationChannelProbe accepts at most 128 arguments, i.e. 64 package/uid pairs. */
    const val PACKAGE_PROBE_BATCH = 64

    /** Registered channels change rarely; the cache only shortens repeated read-only probes. */
    private const val CHANNEL_CACHE_TTL_MS = 10 * 60 * 1000L

    /** RootNotificationChannelProbe rejects anything that is not a dotted package name. */
    private val PROBE_PACKAGE = Regex("[A-Za-z0-9_]+([.][A-Za-z0-9_]+)+")

    private val mutableRows = MutableStateFlow<List<ActiveNotificationRow>>(emptyList())
    val rows: StateFlow<List<ActiveNotificationRow>> = mutableRows.asStateFlow()
    private val mutableConnected = MutableStateFlow(false)
    val connected: StateFlow<Boolean> = mutableConnected.asStateFlow()
    private val mutableHistory = MutableStateFlow<List<ActiveNotificationRow>>(emptyList())
    val observedRows: StateFlow<List<ActiveNotificationRow>> = mutableHistory.asStateFlow()
    private val mutableScan = MutableStateFlow(NotificationScanState(NotificationScanStatus.DISCONNECTED, 0, 0))
    val scan: StateFlow<NotificationScanState> = mutableScan.asStateFlow()
    @Volatile private var listener: ListCleanerNotificationListener? = null

    // Process-wide, listener-independent IO for observation history and channel probing.
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val persistMutex = Mutex()

    // Observation history: in-memory snapshot is the source of truth; the file is a
    // debounced copy. `history` itself is guarded by synchronizing on the instance.
    private val history = NotificationObservationHistory(HISTORY_LIMIT)
    private val historyRevision = AtomicLong()
    private val persistedRevision = AtomicLong()
    @Volatile private var historyPreferences: SharedPreferences? = null
    private val loadLock = Any()
    @Volatile private var historyLoadJob: Job? = null

    /**
     * Debounced history writer. A pending flush already covers every later
     * observation (it always writes the newest snapshot), so repeated callbacks
     * do not queue more work. An immediate flush cancels the pending debounce and
     * writes at once; `persistHistory` still skips no-op writes by revision.
     */
    private val flushLock = Any()
    private var flushJob: Job? = null

    private fun requestHistoryFlush(immediate: Boolean) {
        synchronized(flushLock) {
            if (immediate) {
                flushJob?.cancel()
                flushJob = null
                ioScope.launch { persistHistorySafely() }
                return
            }
            if (flushJob?.isActive == true) return
            flushJob = ioScope.launch {
                delay(HISTORY_FLUSH_DELAY_MS)
                // Clear before writing so an observation arriving during the write
                // schedules the next flush instead of being silently merged away.
                synchronized(flushLock) { flushJob = null }
                persistHistorySafely()
            }
        }
    }

    internal fun attach(value: ListCleanerNotificationListener) {
        listener = value
        historyPreferences = value.applicationContext.getSharedPreferences(
            HISTORY_PREF, Context.MODE_PRIVATE
        )
        startHistoryLoad()
        mutableConnected.value = true
        refresh(value)
    }

    internal fun detach(value: ListCleanerNotificationListener) {
        if (listener !== value) return
        listener = null
        mutableConnected.value = false
        mutableRows.value = emptyList()
        mutableScan.value = mutableScan.value.copy(status = NotificationScanStatus.DISCONNECTED, active = 0)
        // Persist the final in-memory snapshot before the listener goes away.
        requestHistoryFlush(immediate = true)
    }

    internal fun refresh(value: ListCleanerNotificationListener) {
        if (listener !== value) return
        val snapshot = runCatching { value.activeNotifications?.toList() }.getOrNull()
        if (snapshot == null) {
            mutableScan.value = mutableScan.value.copy(status = NotificationScanStatus.FAILED)
            return
        }
        mutableRows.value = snapshot.mapNotNull(::toRow).sortedWith(
            compareBy(ActiveNotificationRow::packageName, ActiveNotificationRow::channelId,
                ActiveNotificationRow::key)
        )
        recordObservation(mutableRows.value)
        // The callback thread only updates the in-memory snapshot; serializing the
        // whole history is coalesced onto the background writer below.
        requestHistoryFlush(immediate = false)
    }

    private fun toRow(item: StatusBarNotification): ActiveNotificationRow? {
        val notification = item.notification ?: return null
        return ActiveNotificationRow(
            key = item.key,
            packageName = item.packageName,
            channelId = notification.channelId ?: "(default)",
            userId = item.userId,
            protected = NotificationCleanupPolicy.protected(notification.flags, notification.category),
            category = notification.category,
        )
    }

    private fun recordObservation(current: List<ActiveNotificationRow>) {
        val observedCount = synchronized(history) {
            if (history.record(current)) historyRevision.incrementAndGet()
            // Publish under the same lock as the snapshot so a concurrent restore
            // cannot replace newer observations with an older snapshot.
            val snapshot = history.snapshot()
            mutableHistory.value = snapshot
            snapshot.size
        }
        mutableScan.value = NotificationScanState(
            NotificationScanStatus.CONNECTED, current.size, observedCount)
    }

    /** Loads the persisted history off the main thread; no state is published before parsing. */
    private fun startHistoryLoad() {
        val preferences = historyPreferences ?: return
        synchronized(loadLock) {
            if (historyLoadJob != null) return
            historyLoadJob = ioScope.launch {
                val stored = runCatching { decodeHistory(preferences) }.getOrDefault(emptyList())
                if (stored.isEmpty()) return@launch
                val restoredCount = synchronized(history) {
                    history.restore(stored)
                    // Publish inside the lock so a concurrent live observation is
                    // never replaced by an older restored snapshot.
                    val snapshot = history.snapshot()
                    mutableHistory.value = snapshot
                    snapshot.size
                }
                mutableScan.value = mutableScan.value.copy(observed = restoredCount)
            }
        }
    }

    private fun decodeHistory(preferences: SharedPreferences): List<ActiveNotificationRow> {
        val encoded = preferences.getString(HISTORY_KEY, null) ?: return emptyList()
        val array = runCatching { JSONArray(encoded) }.getOrNull() ?: return emptyList()
        val stored = ArrayList<ActiveNotificationRow>(array.length())
        for (index in 0 until minOf(array.length(), HISTORY_LIMIT)) {
            val item = array.optJSONObject(index) ?: continue
            val pkg = item.optString("pkg")
            val channel = item.optString("channel")
            if (pkg.isBlank() || channel.isBlank()) continue
            stored += ActiveNotificationRow(
                key = "observed:$index", packageName = pkg,
                channelId = channel, userId = item.optInt("user", 0),
                protected = item.optBoolean("protected", false),
                category = item.optString("category").ifEmpty { null },
            )
        }
        return stored
    }

    private suspend fun persistHistorySafely() {
        try {
            persistHistory()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            // Keep the last good file; a later observation retries the write.
        }
    }

    private suspend fun persistHistory() {
        val preferences = historyPreferences ?: return
        // Never overwrite the file with a snapshot taken before the restore finished.
        historyLoadJob?.join()
        val revision = historyRevision.get()
        if (revision <= persistedRevision.get()) return
        val encoded = synchronized(history) { encodeHistory(history.snapshot()) }
        persistMutex.withLock {
            if (revision <= persistedRevision.get()) return@withLock
            preferences.edit { putString(HISTORY_KEY, encoded) }
            persistedRevision.set(revision)
        }
    }

    /** Privacy boundary: package/channel metadata only, never notification text. */
    private fun encodeHistory(rows: List<ActiveNotificationRow>): String {
        val array = JSONArray()
        rows.forEach { row ->
            array.put(JSONObject().apply {
                put("pkg", row.packageName)
                put("channel", row.channelId)
                put("user", row.userId)
                put("protected", row.protected)
                put("category", row.category.orEmpty())
            })
        }
        return array.toString()
    }

    // ---- Read-only Root caches (UID listing + registered channel inventory) ----

    /** Root probe is read-only. Failure is not proof of an empty channel registry. */
    private class CachedPackageUids(val uids: Map<String, Int>, val capturedAt: Long)
    private class CachedChannels(val inventory: ChannelInventory, val capturedAt: Long)

    private val cacheLock = Any()
    private val packageUidsByUser = mutableMapOf<Int, CachedPackageUids>()
    private val channelsByUser = mutableMapOf<Int, MutableMap<String, CachedChannels>>()
    /** Last time an unknown package forced a re-listing, so a truly absent package
     * cannot trigger one Root listing per batch. */
    private val packageUidsRelistedAt = mutableMapOf<Int, Long>()

    private fun fresh(capturedAt: Long, now: Long): Boolean = now - capturedAt <= CHANNEL_CACHE_TTL_MS

    /**
     * Explicit refresh entry: drops the cached Root UID listing and registered
     * channel inventory for [userId]. The next scan must re-probe instead of
     * reusing earlier results. Cached data is never a claim of a complete scan.
     */
    fun invalidateChannelScanCache(userId: Int) {
        synchronized(cacheLock) {
            packageUidsByUser.remove(userId)
            channelsByUser.remove(userId)
            packageUidsRelistedAt.remove(userId)
        }
    }

    /** Freshly cached COMPLETE inventories so a screen can render before re-probing. */
    fun cachedChannelInventories(packages: List<String>, userId: Int): Map<String, ChannelInventory> {
        if (packages.isEmpty()) return emptyMap()
        val now = SystemClock.elapsedRealtime()
        synchronized(cacheLock) {
            val bucket = channelsByUser[userId] ?: return emptyMap()
            bucket.values.removeAll { !fresh(it.capturedAt, now) }
            return packages.distinct().mapNotNull { pkg -> bucket[pkg]?.let { pkg to it.inventory } }.toMap()
        }
    }

    private fun cacheChannelInventories(userId: Int, inventories: Map<String, ChannelInventory>) {
        if (inventories.isEmpty()) return
        val now = SystemClock.elapsedRealtime()
        synchronized(cacheLock) {
            val bucket = channelsByUser.getOrPut(userId) { mutableMapOf() }
            bucket.values.removeAll { !fresh(it.capturedAt, now) }
            inventories.forEach { (pkg, inventory) ->
                // Observed-only or disconnected inventories are not cached: they are
                // fallbacks, not a complete registry result.
                if (inventory.status == ChannelInventoryStatus.COMPLETE) {
                    bucket[pkg] = CachedChannels(inventory, now)
                }
            }
        }
    }

    /**
     * One Root listing per user, reused until it expires or a refresh invalidates it.
     * [relistMissing] additionally re-lists when a requested package is unknown, at
     * most once per TTL: a package that is genuinely absent must not re-run Root for
     * every batch of the same scan.
     */
    private fun packageUids(userId: Int, relistMissing: Boolean = false): Map<String, Int>? {
        if (userId !in 0..9999) return null
        val now = SystemClock.elapsedRealtime()
        if (!relistMissing) {
            synchronized(cacheLock) {
                packageUidsByUser[userId]?.takeIf { fresh(it.capturedAt, now) }
                    ?.let { return it.uids }
            }
        } else {
            synchronized(cacheLock) {
                val relisted = packageUidsRelistedAt[userId]
                if (relisted != null && fresh(relisted, now)) {
                    packageUidsByUser[userId]?.takeIf { fresh(it.capturedAt, now) }
                        ?.let { return it.uids }
                }
            }
        }
        val listed = listPackageUids(userId) ?: return null
        synchronized(cacheLock) {
            packageUidsByUser[userId] = CachedPackageUids(listed, now)
            if (relistMissing) packageUidsRelistedAt[userId] = now
        }
        return listed
    }

    private fun listPackageUids(userId: Int): Map<String, Int>? {
        val result = runCatching {
            ComponentRootCommand.runReadOnly("cmd package list packages --user $userId -U")
        }.getOrNull() ?: return null
        if (result.exitCode != 0 || result.timedOut) return null
        val parsed = mutableMapOf<String, Int>()
        val entry = Regex("^package:([^\\s]+)\\s+uid:(\\d+)")
        result.output.lineSequence().forEach { line ->
            val match = entry.find(line.trim()) ?: return@forEach
            val uid = match.groupValues[2].toIntOrNull() ?: return@forEach
            parsed[match.groupValues[1]] = uid
        }
        return parsed.ifEmpty { null }
    }

    /**
     * Resolves registered channels for [packages]. Cached COMPLETE inventories are
     * reused within the TTL; [invalidateChannelScanCache] is the explicit refresh
     * entry that forces the next call to re-probe. A fallback result (observed or
     * disconnected) is never cached and never presented as a complete scan.
     */
    suspend fun channelsForPackages(
        packages: List<String>,
        userId: Int,
        appContext: Context? = null,
    ): Map<String, ChannelInventory> =
        withContext(Dispatchers.IO) {
            val requested = packages.distinct()
            val cached = cachedChannelInventories(requested, userId)
            val missing = requested.filter { it !in cached }
            val probed = if (missing.isEmpty()) emptyMap() else {
                // A root channel inventory must NOT depend on notification listener
                // access. The UI provides its own application context; the listener
                // is only an optional fallback for callers without a context.
                val apk = (appContext ?: listener?.applicationContext)?.applicationInfo?.sourceDir
                if (apk != null && apk.startsWith("/") && !apk.contains("'") && !apk.contains("\\n")) {
                    probeChannelInventories(missing, userId, apk)
                } else emptyMap()
            }
            val resolved = requested.associateWith { pkg ->
                cached[pkg] ?: probed[pkg] ?: channelsForPackageFallback(pkg, userId)
            }
            // Cache only newly resolved complete registries; cached entries keep
            // their original timestamp so the TTL still expires.
            cacheChannelInventories(userId, resolved.filterKeys { it !in cached })
            resolved
        }

    private fun probeChannelInventories(
        packages: List<String>,
        userId: Int,
        apk: String,
    ): Map<String, ChannelInventory> {
        val result = mutableMapOf<String, ChannelInventory>()
        val valid = packages.filter { it.matches(PROBE_PACKAGE) }
        if (valid.isEmpty()) return result
        var uids = packageUids(userId) ?: return result
        // A package missing from a warm listing may have been installed after the
        // cache was filled: re-list at most once per cache window, not per batch.
        if (valid.any { it !in uids }) uids = packageUids(userId, relistMissing = true) ?: uids
        for (batch in valid.chunked(PACKAGE_PROBE_BATCH)) {
            val pairs = batch.mapNotNull { pkg -> uids[pkg]?.let { uid -> "$pkg $uid" } }
            if (pairs.isEmpty()) continue
            val command = "CLASSPATH='$apk' app_process /system/bin " +
                "com.yagay.ListCleaner.runtime.RootNotificationChannelProbe " +
                pairs.joinToString(" ")
            val response = runCatching { ComponentRootCommand.runReadOnly(command) }.getOrNull()
            if (response == null || response.exitCode != 0 || response.timedOut) continue
            val line = response.output.lineSequence().firstOrNull {
                it.startsWith("LC_CHANNELS:")
            } ?: continue
            runCatching {
                val rows = JSONArray(line.removePrefix("LC_CHANNELS:"))
                for (i in 0 until rows.length()) {
                    val entry = rows.getJSONObject(i)
                    val pkg = entry.getString("pkg")
                    if (pkg !in batch) continue
                    val channels = entry.optJSONArray("channels") ?: continue
                    val items = (0 until minOf(channels.length(), 2000)).map { n ->
                        val ch = channels.getJSONObject(n)
                        RegisteredChannelRow(pkg, ch.getString("id"), ch.getString("name"),
                            ch.getInt("importance"))
                    }
                    result[pkg] = ChannelInventory(items, ChannelInventoryStatus.COMPLETE)
                }
            }
        }
        return result
    }

    /**
     * Listener-registry fallback, then historical observations. Callers already run
     * on Dispatchers.IO; a fallback result is never reported as a complete scan.
     */
    private fun channelsForPackageFallback(pkg: String, userId: Int): ChannelInventory {
        val current = listener
        val all = runCatching {
            val available = current ?: throw IllegalStateException("Listener disconnected")
            val handle = if (userId == android.os.Process.myUid() / 100000)
                android.os.Process.myUserHandle()
            else throw SecurityException("Cross-user registry is privileged")
            (available.getNotificationChannels(pkg, handle)
                ?: throw SecurityException("Channel registry not available"))
                .map { channel ->
                    RegisteredChannelRow(pkg, channel.id, channel.name?.toString() ?: channel.id,
                        channel.importance)
                }.distinctBy { it.channelId }.sortedBy { it.label.lowercase() }
        }.getOrNull()
        if (all != null) return ChannelInventory(all, ChannelInventoryStatus.COMPLETE)
        val observed = observedRows.value
            .filter { it.packageName == pkg && it.userId == userId }
            .map { RegisteredChannelRow(pkg, it.channelId, it.channelId, -1) }
            .distinctBy { it.channelId }.sortedBy { it.channelId }
        return ChannelInventory(
            observed,
            if (current == null) ChannelInventoryStatus.DISCONNECTED
            else ChannelInventoryStatus.OBSERVED_ONLY,
        )
    }

    /** User-requested rescan; does not claim access to channels never observed. */
    fun rescan(): Boolean {
        val current = listener ?: return false
        refresh(current)
        return mutableScan.value.status == NotificationScanStatus.CONNECTED
    }

    /** Never dismiss protected, changed or no-longer-active notifications. */
    fun dismiss(keys: Set<String>): Int {
        val current = listener ?: return 0
        if (keys.isEmpty()) return 0
        refresh(current)
        val allowed = mutableRows.value.asSequence()
            .filter { !it.protected && it.key in keys }
            .map { it.key }.distinct().toList()
        if (allowed.isEmpty()) return 0
        val ok = runCatching { current.cancelNotifications(allowed.toTypedArray()) }.isSuccess
        if (ok) refresh(current)
        return if (ok) allowed.size else 0
    }
}

class ListCleanerNotificationListener : NotificationListenerService() {
    override fun onListenerConnected() = NotificationCleanupController.attach(this)
    override fun onListenerDisconnected() = NotificationCleanupController.detach(this)
    override fun onNotificationPosted(sbn: StatusBarNotification?) = NotificationCleanupController.refresh(this)
    override fun onNotificationRemoved(sbn: StatusBarNotification?) = NotificationCleanupController.refresh(this)
    override fun onDestroy() {
        NotificationCleanupController.detach(this)
        super.onDestroy()
    }
}

/** Pure safety contract so preview and execution cannot classify protected rows differently. */
internal object NotificationCleanupPolicy {
    fun protected(flags: Int, category: String?): Boolean =
        category in setOf(
            Notification.CATEGORY_CALL, Notification.CATEGORY_ALARM, Notification.CATEGORY_SERVICE
        ) || (flags and (Notification.FLAG_ONGOING_EVENT or
            Notification.FLAG_FOREGROUND_SERVICE or Notification.FLAG_NO_CLEAR)) != 0
}
