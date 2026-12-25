package com.yagay.ListCleaner.domain

import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import org.xmlpull.v1.XmlPullParser

/**
 * NFC Settings lists an HCE service only when its static XML metadata declares a payment
 * aid-group. Card emulation runtime observations may additionally confirm dynamic payment
 * registrations; this helper is the shared static-manifest contract used by both fallback
 * discovery and the system probe.
 */
internal object NfcPaymentAidGroup {
    private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
    private const val HOST_ACTION = "android.nfc.cardemulation.action.HOST_APDU_SERVICE"
    private const val HOST_METADATA = "android.nfc.cardemulation.host_apdu_service"
    private const val OFF_HOST_METADATA = "android.nfc.cardemulation.off_host_apdu_service"
    private const val PAYMENT_CATEGORY = "payment"

    fun hasPaymentCategory(
        pm: PackageManager,
        service: ServiceInfo,
        action: String,
    ): Boolean = runCatching {
        val metadataKey = if (action == HOST_ACTION) HOST_METADATA else OFF_HOST_METADATA
        service.loadXmlMetaData(pm, metadataKey)?.use { parser ->
            var type = parser.eventType
            while (type != XmlPullParser.END_DOCUMENT) {
                if (type == XmlPullParser.START_TAG && parser.name == "aid-group") {
                    val category = parser.getAttributeValue(ANDROID_NS, "category")
                        ?: parser.getAttributeValue(null, "category")
                    if (category == PAYMENT_CATEGORY) return@use true
                }
                type = parser.next()
            }
            false
        } ?: false
    }.getOrDefault(false)
}
