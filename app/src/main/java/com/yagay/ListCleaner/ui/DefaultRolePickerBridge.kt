package com.yagay.ListCleaner.ui

import com.yagay.ListCleaner.domain.IntentKind

/**
 * Resolves a real, system-registered PermissionController role picker.
 * Does not fabricate an Activity name, mutate role holders, or rely on an
 * ordinary app's visibility into protected system activities.
 */
internal object DefaultRolePickerBridge {
    internal fun roleName(kind: IntentKind): String = when (kind) {
        IntentKind.BROWSER -> "android.app.role.BROWSER"
        IntentKind.HOME -> "android.app.role.HOME"
        IntentKind.CALL_SCREENING -> "android.app.role.CALL_SCREENING"
        IntentKind.ASSISTANT -> "android.app.role.ASSISTANT"
        else -> error("Not a RoleController default-app picker: $kind")
    }

    internal fun discoverCommand(userId: Int): String =
        AssistantRolePickerBridge.discoverCommand(userId)

    internal fun systemPackageQueryCommand(userId: Int): String =
        AssistantRolePickerBridge.systemPackageQueryCommand(userId)

    internal fun systemPackages(output: String): Set<String> =
        AssistantRolePickerBridge.systemPackages(output)

    internal fun selectRegisteredComponent(
        output: String, installedSystemPackages: Set<String>,
    ): String? = AssistantRolePickerBridge.selectRegisteredComponent(
        output, installedSystemPackages,
    )

    internal fun launchCommand(
        userId: Int, component: String, kind: IntentKind,
    ): String = AssistantRolePickerBridge.launchCommand(userId, component, roleName(kind))

    /** am start -W can succeed after an OEM redirect. Check the *exact* component. */
    internal fun launchAccepted(output: String, component: String): Boolean =
        AssistantRolePickerBridge.launchAccepted(output, component)

    internal fun foregroundComponent(dumpsys: String): String? =
        AssistantRolePickerBridge.foregroundComponent(dumpsys)

    internal fun foregroundMatches(dumpsys: String, component: String): Boolean =
        AssistantRolePickerBridge.foregroundMatches(dumpsys, component)

    internal fun foregroundPackage(dumpsys: String): String? =
        AssistantRolePickerBridge.foregroundPackage(dumpsys)
}
