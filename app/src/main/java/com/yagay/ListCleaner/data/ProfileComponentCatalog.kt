package com.yagay.ListCleaner.data

import android.content.ComponentName
import android.content.Context
import android.content.pm.ComponentInfo
import android.content.pm.PackageManager
import android.content.pm.LauncherApps
import android.appwidget.AppWidgetManager
import android.os.UserHandle
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.util.Log
import androidx.core.graphics.drawable.toBitmap
import com.yagay.ListCleaner.R
import com.yagay.ListCleaner.domain.AppType
import com.yagay.ListCleaner.domain.ComponentStatePolicy
import com.yagay.ListCleaner.domain.ControlsProviderEligibility
import com.yagay.ListCleaner.domain.PackageIdentity
import com.yagay.ListCleaner.domain.listCleanerAppType
import kotlinx.coroutines.delay

/** Per-package component overrides for one Android user, read from `dumpsys package`. */
internal data class UserPackageState(
    val appState: Int,
    val enabled: Set<String>,
    val disabled: Set<String>,
)

/**
 * Pure parsing of bounded `dumpsys package` text so batched reads stay verifiable in unit tests.
 * A missing segment means "unknown", never "no override".
 */
internal object ProfilePackageStateParser {
    private val userLine = Regex("(?m)^\\s*User\\s+([0-9]+):")
    private val installed = Regex("\\binstalled=true\\b")
    private val appStateValue = Regex("\\benabled=([0-4])\\b")
    private val componentValue = Regex("[A-Za-z0-9_.$/]+")
    private const val ENABLED_HEADER = "enabledComponents:"
    private const val DISABLED_HEADER = "disabledComponents:"

    fun markers(index: Int): Pair<String, String> =
        "__LC_STATE_START_${index}__" to "__LC_STATE_END_${index}__"

    /** The wanted user's state block, or null when it is absent or unreadable. */
    fun parse(output: String, userId: Int): UserPackageState? {
        val headers = userLine.findAll(output).toList()
        val headerIndex = headers.indexOfFirst { it.groupValues[1] == userId.toString() }
        if (headerIndex < 0) return null
        val begin = headers[headerIndex].range.last + 1
        val end = headers.getOrNull(headerIndex + 1)?.range?.first ?: output.length
        val section = output.substring(begin, end)
        if (!installed.containsMatchIn(section)) return null
        val appState = appStateValue.find(section)?.groupValues?.get(1)?.toIntOrNull()
            ?: return null
        val enabled = linkedSetOf<String>()
        val disabled = linkedSetOf<String>()
        var destination: MutableSet<String>? = null
        section.lineSequence().forEach { line ->
            val value = line.trim()
            destination = when (value) {
                ENABLED_HEADER -> enabled
                DISABLED_HEADER -> disabled
                else -> if (line.startsWith("      ") || line.startsWith("\t")) destination else null
            }
            if (value != ENABLED_HEADER && value != DISABLED_HEADER &&
                componentValue.matches(value)) {
                destination?.add(value)
            }
        }
        return UserPackageState(appState, enabled, disabled)
    }

    /**
     * Split a batched script output into per-package sections.
     * An entry is null when its markers are missing, which requires a single-package retry.
     */
    fun splitBatch(output: String, count: Int): List<String?> = (0 until count).map { index ->
        val (start, end) = markers(index)
        if (start !in output || end !in output) null
        else output.substringAfter(start).substringBefore(end)
    }
}

/**
 * Cross-user component discovery does not use the manager app's own PackageManager context.
 * Only Android's root-accessible package shell is allowed to query a different user.
 * All operations are re-discovered and verified for the same User ID.
 */
class ProfileComponentCatalog(private val context: Context) {
    private val pm = context.packageManager
    private val componentLine = Regex("^([A-Za-z_][A-Za-z0-9_.]*)/([A-Za-z_.$][A-Za-z0-9_.$]*)$")

    private fun shell(script: String): String? = runCatching {
        ComponentRootCommand.runReadOnly(script).takeIf {
            it.exitCode == 0 && !it.timedOut && !it.output.contains("[output truncated]") &&
                !it.output.contains("[output incomplete]")
        }?.output
    }.getOrNull()

    private fun installedPackages(userId: Int): Set<String>? =
        shell("pm list packages --user $userId")?.lineSequence()
            ?.map { it.trim().removePrefix("package:") }
            ?.filter(PackageIdentity::valid)?.toSet()

    private fun query(userId: Int, kind: CleanupKind): Set<ComponentName>? {
        val command = when (kind) {
            CleanupKind.LAUNCHER, CleanupKind.SHORTCUT -> "query-activities"
            CleanupKind.TILE, CleanupKind.CONTROLS, CleanupKind.AUTHENTICATOR -> "query-services"
            CleanupKind.WIDGET -> "query-receivers"
        }
        val intent = when (kind) {
            CleanupKind.LAUNCHER -> "-a android.intent.action.MAIN -c android.intent.category.LAUNCHER"
            CleanupKind.TILE -> "-a android.service.quicksettings.action.QS_TILE"
            CleanupKind.CONTROLS -> "-a android.service.controls.ControlsProviderService"
            CleanupKind.AUTHENTICATOR -> "-a android.accounts.AccountAuthenticator"
            CleanupKind.SHORTCUT -> "-a android.intent.action.CREATE_SHORTCUT"
            CleanupKind.WIDGET -> "-a android.appwidget.action.APPWIDGET_UPDATE"
        }
        val output = shell("cmd package $command --brief --components --query-flags 512 --user $userId $intent")
            ?: return null
        val shellItems = output.lineSequence().mapNotNull { raw ->
            val match = componentLine.matchEntire(raw.trim()) ?: return@mapNotNull null
            val packageName = match.groupValues[1]
            val className = match.groupValues[2].let {
                if (it.startsWith(".")) packageName + it else it
            }
            if (!ComponentStatePolicy.valid(packageName, className, userId)) null
            else ComponentName(packageName, className)
        }.toSet()
        // Match the local profile's richer discovery where cross-profile API
        // permissions allow it. Never substitute the current user's components.
        val targetHandle = UserHandle.getUserHandleForUid(userId * 100000 + 10000)
        val platformItems = when (kind) {
            CleanupKind.SHORTCUT -> runCatching {
                context.getSystemService(LauncherApps::class.java)
                    ?.getShortcutConfigActivityList(null, targetHandle)
                    ?.map { it.componentName }.orEmpty()
            }.getOrDefault(emptyList())
            CleanupKind.WIDGET -> runCatching {
                AppWidgetManager.getInstance(context)
                    .getInstalledProvidersForProfile(targetHandle)
                    .mapNotNull { it.provider }
            }.getOrDefault(emptyList())
            else -> emptyList()
        }
        return (shellItems + platformItems.filter {
            ComponentStatePolicy.valid(it.packageName, it.className, userId)
        }).toSet()
    }

    private fun readPackageState(userId: Int, packageName: String): UserPackageState? {
        if (!PackageIdentity.valid(packageName)) return null
        // Whitelisted package names contain no shell metacharacters.
        // Return only this user's state block; full dumpsys output often exceeds the bounded
        // 16 KiB command reader and would otherwise silently omit late user profiles.
        val output = shell(stateCommand(userId, packageName)) ?: return null
        return ProfilePackageStateParser.parse(output, userId)
    }

    /** Bounded `dumpsys package` filter; the awk script stops after the wanted user block. */
    private fun stateCommand(userId: Int, packageName: String): String =
        "dumpsys package ${quote(packageName)} | awk -v wanted='$userId' " +
            "'/^[[:space:]]*User [0-9]+:/ { " +
            "if (active) exit; active = (\$2 == wanted \":\"); } active { print; }'"

    /**
     * Read many packages with one bounded root invocation per batch instead of one per package.
     * Marker-delimited sections keep the output small; if a batch is truncated, times out or loses
     * a marker, only that batch falls back to single-package reads so a failure is never mistaken
     * for "no override".
     */
    private fun readPackageStates(
        userId: Int,
        packageNames: List<String>
    ): Map<String, UserPackageState?> {
        val states = mutableMapOf<String, UserPackageState?>()
        packageNames.filter(PackageIdentity::valid).distinct()
            .chunked(STATE_BATCH_SIZE).forEach { batch ->
                val script = buildString {
                    batch.forEachIndexed { index, name ->
                        val (start, end) = ProfilePackageStateParser.markers(index)
                        append("printf '\\n$start\\n'; ")
                        append(stateCommand(userId, name))
                        append("; printf '\\n$end\\n'; ")
                    }
                }
                val sections = shell(script)?.let {
                    ProfilePackageStateParser.splitBatch(it, batch.size)
                }
                batch.forEachIndexed { index, name ->
                    val section = sections?.getOrNull(index)?.takeIf { it.isNotBlank() }
                    states[name] = if (section != null) {
                        ProfilePackageStateParser.parse(section, userId)
                    } else {
                        // Missing markers or an empty body mean the batch lost this package's
                        // output; only a single-package read can tell "no override" from failure.
                        readPackageState(userId, name)
                    }
                }
            }
        return states
    }

    /** Only validated package identities reach the shell; single quotes are escaped. */
    private fun quote(value: String): String {
        require(PackageIdentity.valid(value))
        return "'" + value.replace("'", "'\\''") + "'"
    }

    private fun appEnabled(state: UserPackageState?, info: ComponentInfo?): Boolean? =
        if (state == null || info == null) null else ComponentStatePolicy.enabled(state.appState, info.applicationInfo.enabled)

    private fun stateFor(component: ComponentName, state: UserPackageState): Int {
        val names = setOf(component.className, component.shortClassName,
            component.flattenToShortString(), component.flattenToString())
        return when {
            state.disabled.any { it in names } -> PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            state.enabled.any { it in names } -> PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            else -> PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
        }
    }

    private fun manifestInfo(kind: CleanupKind, component: ComponentName, query: ProfilePackageQuery): ComponentInfo? {
        val pkg = query.packageInfo(component.packageName) ?: return null
        return when (kind) {
            CleanupKind.LAUNCHER, CleanupKind.SHORTCUT -> pkg.activities?.firstOrNull { it.name == component.className }
            CleanupKind.TILE, CleanupKind.CONTROLS, CleanupKind.AUTHENTICATOR -> pkg.services?.firstOrNull { it.name == component.className }
            CleanupKind.WIDGET -> pkg.receivers?.firstOrNull { it.name == component.className }
        }
    }

    fun scan(userId: Int): RootComponentScan {
        require(userId in 0..21474)
        val installed = installedPackages(userId)
            ?: return RootComponentScan(warning = context.getString(R.string.root_scan_failed))
        val metadata = ProfilePackageQuery(context, userId)
        val errors = mutableListOf<String>()
        val resolvedByKind = CleanupKind.entries.map { kind ->
            val resolved = query(userId, kind)
            if (resolved == null) errors += kind.name
            kind to resolved.orEmpty()
        }
        // One bounded root invocation per batch of candidate packages instead of one per package.
        val packageStates = readPackageStates(
            userId,
            resolvedByKind.asSequence().flatMap { (_, components) -> components.asSequence() }
                .map { it.packageName }.filter { it in installed }.toList(),
        )
        // Labels, icons and app types are per package; resolve each package once per scan.
        val presentations = mutableMapOf<String, ProfilePackagePresentation>()
        fun presentation(packageName: String, info: ComponentInfo?): ProfilePackagePresentation {
            if (info == null) return ProfilePackagePresentation(packageName, null, AppType.USER)
            return presentations.getOrPut(packageName) {
                val application = info.applicationInfo
                ProfilePackagePresentation(
                    owner = runCatching { application?.loadLabel(pm)?.toString() ?: packageName }
                        .getOrDefault(packageName),
                    icon = runCatching { application?.loadIcon(pm)?.toBitmap(96, 96) }.getOrNull(),
                    appType = application?.listCleanerAppType() ?: AppType.USER,
                )
            }
        }
        val items = resolvedByKind.flatMap { (kind, components) ->
            components.asSequence().filter { it.packageName in installed }.map { component ->
                val state = packageStates[component.packageName]
                val info = manifestInfo(kind, component, metadata)
                val override = state?.let { stateFor(component, it) }
                val enabled = if (info == null) null else override?.let { ComponentStatePolicy.enabled(it, info.enabled) }
                val blocked = when {
                    component.packageName in setOf(context.packageName, "android", "com.android.systemui") ->
                        context.getString(R.string.root_component_protected)
                    info == null -> context.getString(R.string.root_state_read_failed)
                    kind == CleanupKind.TILE && (info !is ServiceInfo ||
                        !info.exported || info.permission != "android.permission.BIND_QUICK_SETTINGS_TILE") ->
                        context.getString(R.string.root_state_read_failed)
                    kind == CleanupKind.CONTROLS && (info !is ServiceInfo ||
                        !ControlsProviderEligibility.accepts(info.permission, info.exported)) ->
                        context.getString(R.string.root_state_read_failed)
                    kind == CleanupKind.AUTHENTICATOR && (info !is ServiceInfo ||
                        info.metaData?.containsKey("android.accounts.AccountAuthenticator") != true) ->
                        context.getString(R.string.root_state_read_failed)
                    kind == CleanupKind.WIDGET && (info.metaData?.getInt("android.appwidget.provider", 0) ?: 0) == 0 ->
                        context.getString(R.string.root_state_read_failed)
                    override == null || appEnabled(state, info) != true ->
                        context.getString(R.string.root_state_read_failed)
                    else -> null
                }
                val app = presentation(component.packageName, info)
                RootComponent(
                    kind = kind, component = component, user = userId,
                    label = runCatching { info?.loadLabel(pm)?.toString() ?: component.shortClassName }
                        .getOrDefault(component.shortClassName),
                    owner = app.owner,
                    icon = app.icon,
                    appType = app.appType,
                    overrideState = override, enabled = enabled,
                    applicationEnabled = appEnabled(state, info), blocked = blocked,
                    discoverySources = setOf(ComponentDiscoverySource.PACKAGE_MANAGER)
                )
            }.toList()
        }.sortedWith(compareBy({ it.owner.lowercase() }, { it.label.lowercase() }, { it.id }))
        return RootComponentScan(items, errors.joinToString(), System.currentTimeMillis())
    }

    suspend fun change(target: RootComponent, enable: Boolean): String {
        val userId = target.user
        require(userId in 0..21474)
        val component = target.component
        require(ComponentStatePolicy.valid(component.packageName, component.className, userId))
        val allowed = query(userId, target.kind) ?: error(context.getString(R.string.root_scan_failed))
        check(component in allowed && component.packageName in (installedPackages(userId) ?: emptySet())) {
            context.getString(R.string.root_component_missing)
        }
        val before = readPackageState(userId, component.packageName)
            ?: error(context.getString(R.string.root_state_read_failed))
        val info = manifestInfo(target.kind, component, ProfilePackageQuery(context, userId))
        check(target.blocked == null && info != null &&
            component.packageName !in setOf(context.packageName, "android", "com.android.systemui")) {
            context.getString(R.string.root_state_read_failed)
        }
        check(appEnabled(before, info) == true && stateFor(component, before) == target.overrideState) {
            context.getString(R.string.root_component_changed)
        }
        val result = ComponentRootCommand.run(ComponentStatePolicy.command(
            component.packageName, component.className, userId, enable
        ))
        check(result.exitCode == 0 && !result.timedOut) {
            context.getString(R.string.root_command_incomplete)
        }
        val expected = if (enable) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                       else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        var observed: Int? = null
        repeat(5) {
            if (observed != expected) {
                observed = readPackageState(userId, component.packageName)?.let { stateFor(component, it) }
                if (observed != expected) delay(100)
            }
        }
        Log.i("ListCleaner.ProfileRoot", "component=${target.id} expected=$expected observed=$observed")
        check(observed == expected) {
            context.getString(R.string.root_operation_unconfirmed, result.exitCode,
                observed?.toString() ?: context.getString(R.string.common_unknown))
        }
        return context.getString(if (enable) R.string.root_verified_enabled else R.string.root_verified_disabled)
    }

    /** Per-package presentation shared by every component of the same application. */
    private data class ProfilePackagePresentation(
        val owner: String,
        val icon: Bitmap?,
        val appType: AppType,
    )

    private companion object {
        /**
         * Same batch bound as [ProfilePackageQuery]'s batched probes: enough to collapse the
         * per-package Root round trips while keeping one invocation inside the 25 s / 1 MiB
         * bounded read budget on slow devices.
         */
        const val STATE_BATCH_SIZE = 12
    }
}

