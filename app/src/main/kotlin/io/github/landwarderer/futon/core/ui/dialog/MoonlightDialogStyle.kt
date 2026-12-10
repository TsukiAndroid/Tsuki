package io.github.landwarderer.futon.core.ui.dialog

import android.content.res.ColorStateList
import androidx.appcompat.app.AlertDialog
import com.google.android.material.color.MaterialColors
import com.google.android.material.shape.MaterialShapeDrawable
import com.google.android.material.shape.ShapeAppearanceModel

/**
 * Applies the shared rounded Moonlight surface to an already-shown Material dialog.
 * Callers decide whether Moonlight is active so Classic dialogs remain untouched.
 */
fun AlertDialog.applyMoonlightDialogStyle(isMoonlight: Boolean): AlertDialog {
    if (!isMoonlight) return this

    val decorView = window?.decorView ?: return this
    val density = decorView.resources.displayMetrics.density
    val surfaceColor = MaterialColors.getColor(
        decorView,
        com.google.android.material.R.attr.colorSurfaceContainerHigh,
    )
    val outlineColor = MaterialColors.getColor(
        decorView,
        com.google.android.material.R.attr.colorOutlineVariant,
    )

    val background = MaterialShapeDrawable(
        ShapeAppearanceModel.builder()
            .setAllCornerSizes(28f * density)
            .build(),
    ).apply {
        fillColor = ColorStateList.valueOf(surfaceColor)
        setStroke((density).coerceAtLeast(1f), outlineColor)
    }

    window?.setBackgroundDrawable(background)
    return this
}
