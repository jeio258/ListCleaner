package com.yagay.ListCleaner.ui

import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

/**
 * One place for the module's haptic vocabulary, so a toggle never feels the same as a
 * rejection and no screen has to invent its own mapping.
 *
 * The Compose haptic constants are plain values, not calls, so an unsupported gesture type
 * degrades to the platform default instead of throwing.
 */
internal fun HapticFeedback.v2Toggle() {
    performHapticFeedback(HapticFeedbackType.ToggleOn)
}
