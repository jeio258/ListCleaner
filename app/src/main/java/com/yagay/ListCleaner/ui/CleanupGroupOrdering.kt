package com.yagay.ListCleaner.ui

private data class OrderedApp<T>(
    val item: T,
    val pinRank: Int?,
    val displayName: String,
    val packageName: String,
)

/**
 * One ordering contract for every app-group list: manually pinned apps first in the
 * exact order of [pinnedPackages], then the remaining apps by display name A to Z
 * (case-insensitive, tie-broken by package name). Selection state and rule count
 * never affect the order.
 */
internal fun <T> orderAppsByPinThenName(
    groups: List<T>,
    pinnedPackages: List<String>,
    packageOf: (T) -> String,
    displayNameOf: (T) -> String,
): List<T> {
    val pinRanks = HashMap<String, Int>()
    pinnedPackages.forEachIndexed { index, packageName ->
        if (packageName !in pinRanks) pinRanks[packageName] = index
    }
    return groups.map { group ->
        val packageName = packageOf(group)
        OrderedApp(
            item = group,
            pinRank = pinRanks[packageName],
            displayName = displayNameOf(group).lowercase(),
            packageName = packageName,
        )
    }.sortedWith(
        compareBy<OrderedApp<T>> { it.pinRank ?: Int.MAX_VALUE }
            .thenBy { it.displayName }
            .thenBy { it.packageName }
    ).map { it.item }
}
