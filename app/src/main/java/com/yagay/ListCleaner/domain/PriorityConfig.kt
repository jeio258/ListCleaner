package com.yagay.ListCleaner.domain

import kotlinx.serialization.Serializable

@Serializable
data class PriorityConfig(
    val apps: Map<IntentKind, List<String>> = emptyMap(),
    val titles: Map<String, String> = emptyMap(),
    val componentOrder: Map<IntentKind, List<String>> = emptyMap(),
) {
    fun validated(): PriorityConfig {
        val cleanApps = apps.filterKeys { it.isSelectableEntryKind() }
        val cleanTitles = titles.filterKeys { !it.startsWith("${IntentKind.LAUNCHER_SHORTCUT.name}|") }
        require(cleanApps.values.all { packages ->
            packages.size <= 200 && packages.distinct().size == packages.size &&
                packages.all { it.isNotBlank() && it.length <= 255 && '|' !in it }
        }) { "invalid_priority_config" }
        require(cleanTitles.size <= 2_000 && cleanTitles.all { (key, value) ->
            val parsed = ComponentRule.fromId(key)
            parsed != null && parsed.id == key && value.isNotBlank() && value.length <= 64 &&
                value.none { it.isISOControl() }
        }) { "invalid_component_title_config" }
        val cleanComponentOrder = componentOrder
            .filterKeys { it.isSelectableEntryKind() }
            .mapNotNull { (kind, ids) ->
                val cleaned = ids.asSequence()
                    .filter { id ->
                        val parsed = ComponentRule.fromId(id)
                        parsed != null && parsed.id == id && parsed.kind == kind
                    }
                    .distinct()
                    .toList()
                if (cleaned.isEmpty()) null else kind to cleaned
            }
            .toMap()
        require(cleanComponentOrder.values.all { it.size <= 2_000 }) {
            "invalid_component_order_config"
        }
        return if (cleanApps == apps && cleanTitles == titles && cleanComponentOrder == componentOrder) this else copy(
            apps = cleanApps,
            titles = cleanTitles,
            componentOrder = cleanComponentOrder,
        )
    }
}

/** Stable promotion only: never inject targets or move targets between user/profile slots. */
fun <T> prioritizeApps(
    candidates: List<T>, packages: List<String>, packageOf: (T) -> String, profileOf: (T) -> Int
): List<T> {
    if (packages.isEmpty() || candidates.size < 2) return candidates
    val ranks = packages.withIndex().associate { it.value to it.index }
    val result = candidates.toMutableList()
    candidates.indices.groupBy { profileOf(candidates[it]) }.values.forEach { positions ->
        val ordered = positions.map { candidates[it] }.sortedBy { ranks[packageOf(it)] ?: Int.MAX_VALUE }
        positions.forEachIndexed { index, position -> result[position] = ordered[index] }
    }
    return result
}
