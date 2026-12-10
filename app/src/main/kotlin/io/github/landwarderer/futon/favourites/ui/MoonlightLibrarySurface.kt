package io.github.landwarderer.futon.favourites.ui

import android.content.res.ColorStateList
import android.view.View
import androidx.core.graphics.ColorUtils
import com.google.android.material.color.MaterialColors
import com.google.android.material.shape.MaterialShapeDrawable
import com.google.android.material.shape.ShapeAppearanceModel
import android.graphics.drawable.RippleDrawable
import com.google.android.material.R as materialR

/**
 * A compact, theme-aware surface used by Moonlight's Library management UI.
 * Classic keeps its original list-selector backgrounds.
 */
fun View.applyMoonlightLibrarySurface() {
    val density = resources.displayMetrics.density
    val surface = MaterialColors.getColor(this, materialR.attr.colorSurfaceContainerHigh, "colorSurfaceContainerHigh")
    val outline = MaterialColors.getColor(this, materialR.attr.colorOutlineVariant, "colorOutlineVariant")
    val primary = MaterialColors.getColor(this, materialR.attr.colorPrimary, "colorPrimary")
    val shape = MaterialShapeDrawable(
        ShapeAppearanceModel.builder()
            .setAllCornerSizes(18f * density)
            .build(),
    ).apply {
        fillColor = ColorStateList.valueOf(surface)
        strokeColor = ColorStateList.valueOf(outline)
        strokeWidth = density
    }
    background = RippleDrawable(
        ColorStateList.valueOf(ColorUtils.setAlphaComponent(primary, 28)),
        shape,
        null,
    )
}
