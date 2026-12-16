package io.github.landwarderer.futon.moonlight.ui

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.TextView
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.fragment.app.Fragment
import com.google.android.material.appbar.AppBarLayout
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.main.ui.owners.AppBarOwner

/**
 * Lets the Home banner extend behind the top bar, like in Kujaku.
 *
 * While Home is on screen it:
 *  - stops the fragment container from being pushed below the app bar,
 *    so the banner starts at the very top of the screen;
 *  - makes the search bar a see-through glass pill and the title white;
 *  - slides the top bar away together with the page while you scroll.
 *
 * Everything is put back exactly as it was when Home is left.
 */
class HomeTopBarController(private val fragment: Fragment) {

    private var appBar: AppBarLayout? = null
    private var host: View? = null
    private var searchBar: View? = null
    private var title: TextView? = null

    private var savedTint: ColorStateList? = null
    private var savedForeground: Drawable? = null
    private var savedTitleColors: ColorStateList? = null

    var isActive: Boolean = false
        private set

    val appBarHeight: Int
        get() = appBar?.height ?: 0

    fun attach() {
        if (isActive) return
        val bar = (fragment.activity as? AppBarOwner)?.appBar ?: return
        val container = fragment.view?.parent as? View ?: return
        val params = container.layoutParams as? CoordinatorLayout.LayoutParams ?: return

        appBar = bar
        host = container
        params.behavior = null
        container.layoutParams = params

        val density = fragment.resources.displayMetrics.density
        searchBar = bar.findViewById<View>(R.id.search_bar)?.also { sb ->
            savedTint = sb.backgroundTintList
            savedForeground = sb.foreground
            sb.backgroundTintList = ColorStateList.valueOf(0x33000000)
            sb.foreground = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = if (sb.height > 0) sb.height / 2f else 28f * density
                setColor(Color.TRANSPARENT)
                setStroke(density.toInt().coerceAtLeast(1), 0x66FFFFFF)
            }
        }
        title = bar.findViewById<TextView>(R.id.textView_app_title)?.also { tv ->
            savedTitleColors = tv.textColors
            tv.setTextColor(Color.WHITE)
        }
        isActive = true
    }

    fun detach() {
        if (!isActive) return
        host?.let { container ->
            (container.layoutParams as? CoordinatorLayout.LayoutParams)?.let { params ->
                params.behavior = AppBarLayout.ScrollingViewBehavior()
                container.layoutParams = params
            }
        }
        appBar?.let {
            it.translationY = 0f
            it.alpha = 1f
        }
        searchBar?.let { sb ->
            sb.backgroundTintList = savedTint
            sb.foreground = savedForeground
        }
        title?.let { tv -> savedTitleColors?.let { colors -> tv.setTextColor(colors) } }
        appBar = null
        host = null
        searchBar = null
        title = null
        isActive = false
    }

    /** Slide and fade the top bar out as the page scrolls. */
    fun onScroll(scrollY: Int) {
        val bar = appBar ?: return
        val height = bar.height
        if (height <= 0) return
        val offset = scrollY.coerceIn(0, height)
        bar.translationY = -offset.toFloat()
        bar.alpha = 1f - offset.toFloat() / height
    }
}
