package com.yagay.ListCleaner.ui

/**
 * Pure protocol for the system role picker shared by Assistant and the other default-app roles.
 *
 * AOSP Settings routes its "Default digital assistant app" preference to
 * PermissionController's exported DefaultAppActivity (MANAGE_DEFAULT_APP).
 * Discover the *registered* Activity as Root/shell: normal app-side
 * PackageManager visibility is not an authority for privileged Activities.
 *
 * No role changes or package mutations are performed by these commands.
 */
internal object AssistantRolePickerBridge {
    private const val ACTION = "android.intent.action.MANAGE_DEFAULT_APP"
    private const val CATEGORY = "android.intent.category.DEFAULT"
    private const val ROLE_EXTRA = "android.intent.extra.ROLE_NAME"
    private const val ROLE = "android.app.role.ASSISTANT"
    private val componentPattern =
        Regex("""([A-Za-z_][A-Za-z0-9_.]+)/([A-Za-z_.$][A-Za-z0-9_.$]*)""")

    internal fun discoverCommand(userId: Int): String {
        require(userId >= 0)
        return "cmd package query-activities --brief --components --user $userId" +
            " -a $ACTION -c $CATEGORY"
    }

    internal fun systemPackageQueryCommand(userId: Int): String {
        require(userId >= 0)
        return "cmd package list packages -s --user $userId"
    }

    internal fun systemPackages(output: String): Set<String> =
        output.lineSequence().mapNotNull {
            it.trim().takeIf { line -> line.startsWith("package:") }
                ?.removePrefix("package:")
                ?.takeIf { pkg -> pkg.matches(Regex("[A-Za-z_][A-Za-z0-9_.]*")) }
        }.toSet()

    /**
     * Accept only registered PermissionController role UI Activities belonging
     * to a package verified by the OS as a system application. This prevents
     * both an unrelated Settings resolver and a third-party spoofed handler.
     */
    internal fun selectRegisteredComponent(
        output: String, installedSystemPackages: Set<String>
    ): String? {
        return componentPattern.findAll(output).map { it.groupValues[1] to it.groupValues[2] }
            .firstOrNull { (pkg, activity) ->
                pkg in installedSystemPackages &&
                    pkg.contains("permission", ignoreCase = true) &&
                    activity.substringAfterLast('.').equals("DefaultAppActivity",
                        ignoreCase = true)
            }?.let { (pkg, activity) -> "$pkg/$activity" }
    }

    internal fun launchCommand(
        userId: Int, component: String, roleName: String = ROLE,
    ): String {
        require(userId >= 0)
        val normalized = normalizeComponent(component)
        require(normalized != null)
        val pkg = normalized.substringBefore('/')
        require(pkg.contains("permission", ignoreCase = true))
        require(normalized.substringAfter('/').substringAfterLast('.')
            .equals("DefaultAppActivity", ignoreCase = true))
        require(roleName in setOf(
            "android.app.role.ASSISTANT", "android.app.role.BROWSER",
            "android.app.role.HOME", "android.app.role.CALL_SCREENING",
        ))
        return "am start -W --user $userId -n $component" +
            " -a $ACTION -c $CATEGORY --es $ROLE_EXTRA $roleName"
    }

    /** Expands a short activity name (`pkg/.Class`) into its exact component identity. */
    internal fun normalizeComponent(component: String): String? {
        val match = componentPattern.matchEntire(component) ?: return null
        val pkg = match.groupValues[1]
        val cls = match.groupValues[2]
        return "$pkg/" + if (cls.startsWith('.')) pkg + cls else cls
    }

    internal fun launchAccepted(output: String, component: String): Boolean {
        if (!output.contains("Status: ok", ignoreCase = true)) return false
        if (listOf("Error:", "Error type", "Permission Denial", "SecurityException",
                "Status: timeout", "Status: canceled", "Status: error").any {
                output.contains(it, ignoreCase = true)
            }) return false
        // Activity manager can normalize short class names into fully-qualified names.
        val expected = normalizeComponent(component) ?: return false
        return output.lineSequence()
            .filter { it.trim().startsWith("Activity: ") }
            .mapNotNull { line ->
                componentPattern.find(line.substringAfter("Activity: "))?.value
            }
            .any { normalizeComponent(it) == expected }
    }

    /**
     * A successful am start -W is not proof that the requested UI survived an
     * OEM redirect. The resumed Activity must still match the requested component.
     */
    internal fun foregroundComponent(dumpsys: String): String? {
        val lines = dumpsys.lineSequence().filter {
            it.contains("topResumedActivity=") || it.contains("mResumedActivity:") ||
                it.contains("ResumedActivity:")
        }
        // Prefer the top-resumed Activity; only use old Android field names
        // when the modern field is unavailable.
        val preferred = lines.firstOrNull { it.contains("topResumedActivity=") }
            ?: lines.firstOrNull()
        return preferred?.let { componentPattern.find(it)?.value }
    }

    internal fun foregroundPackage(dumpsys: String): String? =
        foregroundComponent(dumpsys)?.substringBefore('/')

    internal fun foregroundMatches(dumpsys: String, component: String): Boolean {
        val expected = normalizeComponent(component) ?: return false
        val actual = normalizeComponent(foregroundComponent(dumpsys).orEmpty()) ?: return false
        return actual == expected
    }
}
