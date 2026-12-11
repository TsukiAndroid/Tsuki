package io.github.landwarderer.futon.core.prefs

import androidx.annotation.Keep

/**
 * Selects the app presentation independently from the user's color theme.
 *
 * Classic is the safe default for all existing and new installations.
 */
@Keep
enum class UiInterface {
        CLASSIC,
        MOONLIGHT,
}
