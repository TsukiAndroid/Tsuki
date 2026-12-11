package io.github.landwarderer.futon.core.ui

import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.appbar.CollapsingToolbarLayout
import com.google.android.material.color.MaterialColors
import com.google.android.material.R as materialR

/**
 * Gives secondary Moonlight destinations the same quiet, elevated app-bar surface
 * without changing the Classic toolbar or its scrolling behavior.
 */
fun AppBarLayout.applyMoonlightAppBarStyle(
    isMoonlight: Boolean,
    collapsingToolbar: CollapsingToolbarLayout?,
    toolbar: com.google.android.material.appbar.MaterialToolbar,
) {
    if (!isMoonlight) return

    val surface = MaterialColors.getColor(this, materialR.attr.colorSurfaceContainerLow)
    val onSurface = MaterialColors.getColor(this, materialR.attr.colorOnSurface)
    setBackgroundColor(surface)
    collapsingToolbar?.setContentScrimColor(surface)
    collapsingToolbar?.setStatusBarScrimColor(surface)
    toolbar.setTitleTextColor(onSurface)
    toolbar.navigationIcon?.mutate()?.setTint(onSurface)
}
