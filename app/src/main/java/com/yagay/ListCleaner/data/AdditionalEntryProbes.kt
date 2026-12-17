package com.yagay.ListCleaner.data

import android.content.Intent
import android.net.Uri

/**
 * Resolver entry probes that are distinct from ordinary VIEW/SHARE handling.
 *
 * Probe definitions are declarative, immutable and built once; [additionalEntryProbes] only
 * materializes them into Intents for the resolver, so a scan never re-derives the same table.
 */
internal data class AdditionalEntryProbe(
    val intent: Intent,
    val broad: Boolean,
    val label: String,
)

/**
 * One declarative resolver probe. [data] and [type] follow the Intent API: a probe that carries
 * both must be applied with setDataAndType, because setData()/setType() clear each other.
 */
internal data class EntryProbeDefinition(
    val action: String,
    val label: String,
    val data: String? = null,
    val type: String? = null,
    val categories: List<String> = emptyList(),
    val extras: Map<String, String> = emptyMap(),
    val broad: Boolean = false,
) {
    /** Normalized identity used to collapse accidental duplicates without dropping distinct probes. */
    val key: String
        get() = listOf(
            action,
            data.orEmpty(),
            type.orEmpty(),
            categories.sorted().joinToString(","),
            extras.entries.sortedBy { it.key }.joinToString(",") { "${it.key}=${it.value}" },
        ).joinToString("|")

    fun toProbe(): AdditionalEntryProbe {
        val intent = Intent(action)
        when {
            data != null && type != null -> intent.setDataAndType(Uri.parse(data), type)
            data != null -> intent.data = Uri.parse(data)
            type != null -> intent.type = type
        }
        categories.forEach(intent::addCategory)
        extras.forEach { (name, value) -> intent.putExtra(name, value) }
        return AdditionalEntryProbe(intent, broad, label)
    }
}

private const val PLACEHOLDER_AUTHORITY = "content://com.yagay.ListCleaner.placeholder"
private const val CREATE_DOCUMENT_TITLE = "ListCleaner-probe"

/** Distinct SENDTO schemes; each one is a separate resolver surface (mail/SMS/MMS). */
private val SEND_TO_PROBES = listOf(
    "mailto:test@example.com",
    "sms:123456789",
    "smsto:123456789",
    "mms:123456789",
    "mmsto:123456789",
).map { uri ->
    EntryProbeDefinition(
        action = Intent.ACTION_SENDTO,
        label = "SENDTO scheme=${uri.substringBefore(':')}",
        data = uri,
    )
}

private val ACTION_PROBES = listOf(
    EntryProbeDefinition(Intent.ACTION_DIAL, "DIAL scheme=tel", data = "tel:123456789"),
    EntryProbeDefinition("android.media.action.IMAGE_CAPTURE", "CAPTURE_IMAGE"),
    EntryProbeDefinition("android.media.action.VIDEO_CAPTURE", "CAPTURE_VIDEO"),
    EntryProbeDefinition("android.provider.MediaStore.RECORD_SOUND", "RECORD_AUDIO"),
)

private val EDIT_MIMES = listOf(
    "image/png",
    "image/jpeg",
    "text/plain",
    "application/pdf",
    "application/msword",
    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
)

private val PICK_MIMES = listOf(
    "vnd.android.cursor.dir/contact",
    "vnd.android.cursor.dir/phone_v2",
    "image/*",
    "video/*",
)

private val DOCUMENT_MIMES = listOf(
    "*/*",
    "image/*",
    "video/*",
    "audio/*",
    "text/plain",
    "application/pdf",
)

/** ACTION_EDIT and ACTION_PICK stay separate from the existing VIEW/GET_CONTENT rules. */
private val EDIT_PROBES = EDIT_MIMES.map { mime ->
    EntryProbeDefinition(
        action = Intent.ACTION_EDIT,
        label = "EDIT mime=$mime",
        data = "$PLACEHOLDER_AUTHORITY/edit",
        type = mime,
    )
}

private val PICK_PROBES = PICK_MIMES.map { mime ->
    EntryProbeDefinition(Intent.ACTION_PICK, "PICK mime=$mime", type = mime)
}

/**
 * Document-provider probes. The wildcard MIME stays a broad match exactly as before; the OPENABLE
 * category and the CREATE_DOCUMENT title extra are part of the probe identity, not cosmetic detail.
 */
private val DOCUMENT_PROBES = DOCUMENT_MIMES.flatMap { mime ->
    val openable = listOf(Intent.CATEGORY_OPENABLE)
    listOf(
        EntryProbeDefinition(
            action = Intent.ACTION_GET_CONTENT,
            label = "GET_CONTENT mime=$mime",
            type = mime,
            categories = openable,
            broad = mime == "*/*",
        ),
        EntryProbeDefinition(
            action = Intent.ACTION_OPEN_DOCUMENT,
            label = "OPEN_DOCUMENT mime=$mime",
            type = mime,
            categories = openable,
            broad = mime == "*/*",
        ),
        EntryProbeDefinition(
            action = Intent.ACTION_CREATE_DOCUMENT,
            label = "CREATE_DOCUMENT mime=$mime",
            type = mime,
            categories = openable,
            extras = mapOf(Intent.EXTRA_TITLE to CREATE_DOCUMENT_TITLE),
            broad = mime == "*/*",
        ),
    )
}

// HOME, Assistant and generic Browser role candidates are not sample resolver probes.
// Their Android role qualification is package-scoped and mirrored by SpecialEntryDiscovery.
internal val ENTRY_PROBE_DEFINITIONS: List<EntryProbeDefinition> =
    (SEND_TO_PROBES + ACTION_PROBES + EDIT_PROBES + PICK_PROBES + DOCUMENT_PROBES)
        .distinctBy(EntryProbeDefinition::key)

// Materialized on first use: the definitions are pure data, so the table can be inspected
// (diagnostics/tests) without allocating Android Intents.
private val ENTRY_PROBES: List<AdditionalEntryProbe> by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
    ENTRY_PROBE_DEFINITIONS.map(EntryProbeDefinition::toProbe)
}

internal fun additionalEntryProbes(): List<AdditionalEntryProbe> = ENTRY_PROBES
