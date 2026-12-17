package com.yagay.ListCleaner.domain

/**
 * One derivation of a share-type key from a MIME type, shared by the manager UI and by the
 * resolver hook. The observed-MIME inventory helpers that fed the retired share-type picker
 * are gone with that screen; the key contract they used is what both remaining callers need.
 */
private val validShareMime = Regex("""^(?:\*/\*|[a-z0-9!#$&^_.+-]+/(?:[a-z0-9!#$&^_.+-]+|\*))$""")

fun validShareTypeKey(key: String): Boolean =
    key == "universal" ||
        (key.startsWith("preset:") &&
            runCatching { OpenPreset.valueOf(key.removePrefix("preset:")) }
                .getOrNull()?.let { it != OpenPreset.BROWSER } == true) ||
        (key.startsWith("mime:") &&
            key.removePrefix("mime:").let { it.length <= 127 && validShareMime.matches(it) })

fun shareTypeKeyForMime(
    mimeType: String?,
    customDefinitions: Map<OpenPreset, CustomOpenDefinition> = CustomOpenRegistry.snapshot(),
): String? {
    val mime = mimeType?.substringBefore(';')?.trim()?.lowercase()
        ?.takeIf { it.isNotEmpty() && it.length <= 127 && validShareMime.matches(it) }
        ?: return null
    if (mime == "*/*") return "universal"
    val preset = matchOpenPreset(IntentKind.OPEN, mime, null, customDefinitions = customDefinitions)
    return if (preset != null && preset != OpenPreset.BROWSER) "preset:${preset.name}"
        else "mime:$mime"
}
