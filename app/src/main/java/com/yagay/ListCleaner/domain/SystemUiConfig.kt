package com.yagay.ListCleaner.domain

import kotlinx.serialization.Serializable

/**
 * Per-user SystemUI presentation rules that are not entry or component rules: notification
 * channel/category/app hiding, and the Quick Settings tile order and labels.
 *
 * The former "surface" concept (hiding apps from the notification shade or the Settings app
 * list) was retired: its switching data has no reader left, so only the rules a runtime hook
 * actually consumes remain here.
 */
@Serializable
data class SystemUiConfig(
    /** Whole apps whose notifications are hidden from the shade. */
    val hiddenNotificationApps: Set<String> = emptySet(),
    /** Master switch for notification filtering. */
    val notificationFilterEnabled: Boolean = true,
    /** Specific shade channels, keyed by package and AOSP channel ID. */
    val hiddenNotificationChannels: Set<String> = emptySet(),
    val lockedNotificationChannels: Set<String> = emptySet(),
    /** Persistent AOSP category rules; (other) matches missing/unknown categories. */
    val hiddenNotificationCategories: Set<String> = emptySet(),
    /** Actual SystemUI CustomTile labels, scoped to this Android user. */
    val tileLabels: Map<String, String> = emptyMap(),
    /** Preferred order in the add-tile chooser; never changes already-added QS tiles. */
    val tileOrder: List<String> = emptyList(),
) {
    fun validated(): SystemUiConfig {
        require(hiddenNotificationChannels.size <= 4000)
        require(lockedNotificationChannels.size <= 4000)
        require(lockedNotificationChannels.all { key ->
            val pkg = key.substringBefore('|', "")
            val id = key.substringAfter('|', "")
            PackageIdentity.valid(pkg) && id.isNotEmpty() && id.length <= 512 && id.none(Char::isISOControl)
        })
        require(tileOrder.size <= 2000)
        require(tileOrder.size == tileOrder.distinct().size)
        require(tileOrder.all(::validTileComponent))
        require(tileLabels.size <= 2000)
        require(tileLabels.all { (component, label) ->
            validTileComponent(component) && label.length in 1..64 &&
                label == label.trim() && label.none(Char::isISOControl)
        })
        require(hiddenNotificationCategories.size <= 32)
        require(hiddenNotificationCategories.all { it.length in 1..64 && it.none(Char::isISOControl) })
        require(hiddenNotificationChannels.all { key ->
            val pkg = key.substringBefore('|', "")
            val channelId = key.substringAfter('|', "")
            PackageIdentity.valid(pkg) && channelId.isNotEmpty() &&
                channelId.length <= 512 && channelId.none(Char::isISOControl)
        })
        require(hiddenNotificationApps.size <= 2000 && hiddenNotificationApps.all(PackageIdentity::valid))
        return this
    }

    private fun validTileComponent(component: String): Boolean {
        val pkg = component.substringBefore('/', "")
        val clazz = component.substringAfter('/', "")
        return PackageIdentity.valid(pkg) && component.count { it == '/' } == 1 &&
            clazz.length in 3..240 && clazz.contains('.') &&
            clazz.all { it.isLetterOrDigit() || it == '_' || it == '.' || it == '$' }
    }

    /** Saves explicit component-level order for SystemUI add-tile suggestions. */
    fun withTileOrder(components: List<String>): SystemUiConfig =
        copy(tileOrder = components.distinct()).validated()

    /** Null or blank restores original SystemUI label. */
    fun withTileLabel(component: String, label: String?): SystemUiConfig {
        val next = label?.trim().orEmpty()
        val updated = if (next.isEmpty()) tileLabels - component
            else tileLabels + (component to next)
        return copy(tileLabels = updated).validated()
    }

    fun withNotificationApps(apps: Set<String>): SystemUiConfig =
        copy(hiddenNotificationApps = apps.toSet()).validated()

    fun withNotificationFilterEnabled(enabled: Boolean): SystemUiConfig =
        copy(notificationFilterEnabled = enabled)

    fun withNotificationCategoryHidden(category: String, hidden: Boolean): SystemUiConfig =
        copy(hiddenNotificationCategories = if (hidden) hiddenNotificationCategories + category
            else hiddenNotificationCategories - category).validated()

    fun isChannelLocked(pkg: String, id: String): Boolean = "$pkg|$id" in lockedNotificationChannels

    fun withChannelLocked(pkg: String, id: String, locked: Boolean): SystemUiConfig {
        val key = "$pkg|$id"
        return copy(lockedNotificationChannels = if (locked)
            lockedNotificationChannels + key else lockedNotificationChannels - key).validated()
    }

    fun isChannelHidden(pkg: String, id: String): Boolean =
        "$pkg|$id" in hiddenNotificationChannels

    fun withChannelHidden(pkg: String, id: String, hide: Boolean): SystemUiConfig {
        val key = "$pkg|$id"
        if (key in lockedNotificationChannels) return this
        return copy(hiddenNotificationChannels = if (hide)
            hiddenNotificationChannels + key else hiddenNotificationChannels - key).validated()
    }
}
