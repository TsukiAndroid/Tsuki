package io.github.landwarderer.futon.core.prefs

import androidx.annotation.Keep

/**
 * Selects the app's presentation layer independently from the user's color theme.
 *
 * CLASSIC remains the default for existing and new installations.
 */
@Keep
enum class UiInterface {
        CLASSIC,
        MOONLIGHT,
}
