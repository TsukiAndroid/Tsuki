package io.github.space4414.tsuki.explore.ui.adapter

import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.text.bold
import androidx.core.text.buildSpannedString
import com.hannesdorfmann.adapterdelegates4.dsl.adapterDelegateViewBinding
import io.github.space4414.tsuki.R
import io.github.space4414.tsuki.core.model.getSummary
import io.github.space4414.tsuki.core.model.getTitle
import io.github.space4414.tsuki.core.ui.BaseListAdapter
import io.github.space4414.tsuki.core.ui.list.AdapterDelegateClickListenerAdapter
import io.github.space4414.tsuki.core.ui.list.OnListItemClickListener
import io.github.space4414.tsuki.core.util.ext.drawableStart
import io.github.space4414.tsuki.core.util.ext.recyclerView
import io.github.space4414.tsuki.core.util.ext.setProgressIcon
import io.github.space4414.tsuki.core.util.ext.setTooltipCompat
import io.github.space4414.tsuki.core.util.ext.textAndVisible
import io.github.space4414.tsuki.databinding.ItemExploreButtonsBinding
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import io.github.space4414.tsuki.databinding.ItemExploreSourceGridBinding
import io.github.space4414.tsuki.databinding.ItemExploreSourceListBinding
import io.github.space4414.tsuki.databinding.ItemRecommendationBinding
import io.github.space4414.tsuki.explore.ui.model.ExploreButtons
import io.github.space4414.tsuki.explore.ui.model.ExploreSourceGroupItem
import io.github.space4414.tsuki.explore.ui.model.MangaSourceItem
import io.github.space4414.tsuki.explore.ui.model.RecommendationsItem
import io.github.space4414.tsuki.moonlight.ui.createBannerPageTransformer
import io.github.space4414.tsuki.list.ui.adapter.ListItemType
import io.github.space4414.tsuki.list.ui.model.ListModel
import io.github.space4414.tsuki.list.ui.model.MangaCompactListModel
import org.koitharu.kotatsu.parsers.model.Manga

fun exploreButtonsAD(
        clickListener: View.OnClickListener,
        isGlassy: Boolean = false,
        isThemeAdaptive: Boolean = false,
        isThemeAdaptiveContent: Boolean = false,
        isTransparent: Boolean = false,
) = adapterDelegateViewBinding<ExploreButtons, ListModel, ItemExploreButtonsBinding>(
        { layoutInflater, parent -> ItemExploreButtonsBinding.inflate(layoutInflater, parent, false) },
) {

        binding.buttonBookmarks.setOnClickListener(clickListener)
        binding.buttonDownloads.setOnClickListener(clickListener)
        binding.buttonLocal.setOnClickListener(clickListener)
        binding.buttonRandom.setOnClickListener(clickListener)

        when {
                else -> {
                        listOf(binding.buttonLocal, binding.buttonBookmarks, binding.buttonRandom, binding.buttonDownloads)
                                .forEach { button ->
                                        applyExploreButtonStyle(
                                                button,
                                                isGlassy,
                                                isThemeAdaptive,
                                                isThemeAdaptiveContent,
                                                isTransparent,
                                        )
                                }
                }
        }

        bind {
                if (item.isRandomLoading) {
                        binding.buttonRandom.setProgressIcon()
                } else {
                        binding.buttonRandom.setIconResource(R.drawable.ic_dice)
                }
                binding.buttonRandom.isClickable = !item.isRandomLoading
        }
}

private fun applyExploreButtonStyle(
        button: com.google.android.material.button.MaterialButton,
        glassy: Boolean,
        outlineAdaptive: Boolean,
        contentAdaptive: Boolean,
        transparent: Boolean,
) {
        val primary = com.google.android.material.color.MaterialColors.getColor(button, androidx.appcompat.R.attr.colorPrimary)
        val onSurface = com.google.android.material.color.MaterialColors.getColor(button, com.google.android.material.R.attr.colorOnSurface)
        if (!glassy && !outlineAdaptive && !contentAdaptive && !transparent) return
        val fill = when {
                transparent -> android.graphics.Color.TRANSPARENT
                glassy -> button.context.getColor(R.color.glass_panel_fill)
                else -> android.graphics.Color.TRANSPARENT
        }
        val outline = when {
                outlineAdaptive -> android.graphics.Color.argb(0xA0, android.graphics.Color.red(primary), android.graphics.Color.green(primary), android.graphics.Color.blue(primary))
                glassy -> button.context.getColor(R.color.glass_stroke)
                else -> android.graphics.Color.TRANSPARENT
        }
        val content = if (contentAdaptive) primary else if (glassy) android.graphics.Color.WHITE else onSurface
        button.backgroundTintList = android.content.res.ColorStateList.valueOf(fill)
        button.strokeColor = android.content.res.ColorStateList.valueOf(outline)
        button.strokeWidth = if (outlineAdaptive || glassy) button.resources.displayMetrics.density.toInt().coerceAtLeast(1) else 0
        if (contentAdaptive || glassy) {
                button.iconTint = android.content.res.ColorStateList.valueOf(content)
                button.setTextColor(content)
        }
}

fun exploreRecommendationItemAD(
        itemClickListener: OnListItemClickListener<Manga>,
        isMoonlight: Boolean = false,
) = adapterDelegateViewBinding<RecommendationsItem, ListModel, ItemRecommendationBinding>(
        { layoutInflater, parent -> ItemRecommendationBinding.inflate(layoutInflater, parent, false) },
) {

        val adapter = BaseListAdapter<MangaCompactListModel>()
        if (isMoonlight) {
                adapter.addDelegate(ListItemType.MANGA_LIST, moonlightRecommendationMangaItemAD(itemClickListener))
        } else {
                adapter.addDelegate(ListItemType.MANGA_LIST, recommendationMangaItemAD(itemClickListener))
        }
        binding.pager.adapter = adapter
        if (isMoonlight) {
                binding.pager.layoutParams = binding.pager.layoutParams.apply {
                        height = context.resources.getDimensionPixelSize(R.dimen.moonlight_recommendation_item_height)
                }
                binding.pager.setPageTransformer(
                        createBannerPageTransformer(R.id.imageView_cover, (12 * context.resources.displayMetrics.density).toInt()),
                )
        }
        binding.pager.recyclerView?.isNestedScrollingEnabled = false
        binding.dots.bindToViewPager(binding.pager)

        bind {
                adapter.items = item.manga
        }
}


fun moonlightRecommendationMangaItemAD(
        itemClickListener: OnListItemClickListener<Manga>,
) = adapterDelegateViewBinding<MangaCompactListModel, MangaCompactListModel, androidx.viewbinding.ViewBinding>(
        { _, parent -> createMoonlightRecommendationComposeView(parent) },
) {
        val composeView = itemView as ComposeView
        itemView.setOnClickListener { v ->
                itemClickListener.onItemClick(item.manga, v)
        }
        bind {
                val manga = item.manga
                val subtitle = item.subtitle
                composeView.setContent {
                        io.github.space4414.tsuki.explore.ui.MoonlightRecommendationMangaCard(
                                manga = manga,
                                subtitle = subtitle,
                        )
                }
        }
}

private fun createMoonlightRecommendationComposeView(parent: ViewGroup): androidx.viewbinding.ViewBinding {
        val composeView = ComposeView(parent.context).apply {
                layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        parent.context.resources.getDimensionPixelSize(R.dimen.moonlight_recommendation_item_height),
                )
                setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindowOrReleasedFromPool)
        }
        return object : androidx.viewbinding.ViewBinding {
                override fun getRoot(): View = composeView
        }
}

fun recommendationMangaItemAD(
        itemClickListener: OnListItemClickListener<Manga>,
) = adapterDelegateViewBinding<MangaCompactListModel, MangaCompactListModel, androidx.viewbinding.ViewBinding>(
        { _, parent -> createRecommendationComposeView(parent) },
) {
        val composeView = itemView as ComposeView
        itemView.setOnClickListener { v ->
                itemClickListener.onItemClick(item.manga, v)
        }
        bind {
                val manga = item.manga
                val subtitle = item.subtitle
                composeView.setContent {
                        io.github.space4414.tsuki.explore.ui.RecommendationMangaRow(
                                manga = manga,
                                subtitle = subtitle,
                        )
                }
        }
}

private fun createRecommendationComposeView(parent: ViewGroup): androidx.viewbinding.ViewBinding {
        val composeView = ComposeView(parent.context).apply {
                layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                )
                setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindowOrReleasedFromPool)
        }
        return object : androidx.viewbinding.ViewBinding {
                override fun getRoot(): View = composeView
        }
}


fun exploreSourceListItemAD(
        listener: OnListItemClickListener<MangaSourceItem>,
) = adapterDelegateViewBinding<MangaSourceItem, ListModel, ItemExploreSourceListBinding>(
        { layoutInflater, parent ->
                ItemExploreSourceListBinding.inflate(
                        layoutInflater,
                        parent,
                        false,
                )
        },
        on = { item, _, _ -> item is MangaSourceItem && !item.isGrid },
) {

        AdapterDelegateClickListenerAdapter(this, listener).attach(itemView)
        val iconPinned = ContextCompat.getDrawable(context, R.drawable.ic_pin_small)

        bind {
                binding.textViewTitle.text = item.source.getTitle(context)
                binding.textViewTitle.drawableStart = if (item.source.isPinned) iconPinned else null
                binding.textViewSubtitle.text = item.source.getSummary(context)
                binding.imageViewIcon.setImageAsync(item.source)
        }
}

fun exploreSourceGridItemAD(
        listener: OnListItemClickListener<MangaSourceItem>,
) = adapterDelegateViewBinding<MangaSourceItem, ListModel, ItemExploreSourceGridBinding>(
        { layoutInflater, parent ->
                ItemExploreSourceGridBinding.inflate(
                        layoutInflater,
                        parent,
                        false,
                )
        },
        on = { item, _, _ -> item is MangaSourceItem && item.isGrid },
) {

        AdapterDelegateClickListenerAdapter(this, listener).attach(itemView)
        val iconPinned = ContextCompat.getDrawable(context, R.drawable.ic_pin_small)

        bind {
                val title = item.source.getTitle(context)
                val summary = item.source.getSummary(context)
                itemView.setTooltipCompat(
                        buildSpannedString {
                                bold {
                                        append(title)
                                }
                                if (summary != null) {
                                        appendLine()
                                        append(summary)
                                }
                        },
                )
                binding.textViewTitle.text = title
                binding.textViewTitle.drawableStart = if (item.source.isPinned) iconPinned else null
                binding.imageViewIcon.setImageAsync(item.source)
        }
}


/**
 * Compose-backed Moonlight source cards retain the existing adapter click,
 * long-click and context-click controller on the ComposeView root.
 */
fun moonlightExploreSourceListItemAD(
        listener: OnListItemClickListener<MangaSourceItem>,
) = adapterDelegateViewBinding<MangaSourceItem, ListModel, androidx.viewbinding.ViewBinding>(
        { _, parent -> createMoonlightSourceComposeView(parent) },
        on = { item, _, _ -> item is MangaSourceItem && !item.isGrid },
) {
        AdapterDelegateClickListenerAdapter(this, listener).attach(itemView)
        val composeView = itemView as ComposeView
        bind {
                val model = item
                composeView.setContent {
                        io.github.space4414.tsuki.explore.ui.MoonlightExploreSourceCard(model, isGrid = false)
                }
        }
}

fun moonlightExploreSourceGridItemAD(
        listener: OnListItemClickListener<MangaSourceItem>,
) = adapterDelegateViewBinding<MangaSourceItem, ListModel, androidx.viewbinding.ViewBinding>(
        { _, parent -> createMoonlightSourceComposeView(parent) },
        on = { item, _, _ -> item is MangaSourceItem && item.isGrid },
) {
        AdapterDelegateClickListenerAdapter(this, listener).attach(itemView)
        val composeView = itemView as ComposeView
        bind {
                val model = item
                composeView.setContent {
                        io.github.space4414.tsuki.explore.ui.MoonlightExploreSourceCard(model, isGrid = true)
                }
        }
}

private fun createMoonlightSourceComposeView(parent: ViewGroup): androidx.viewbinding.ViewBinding {
        val composeView = ComposeView(parent.context).apply {
                layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                )
                setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindowOrReleasedFromPool)
        }
        return object : androidx.viewbinding.ViewBinding {
                override fun getRoot(): View = composeView
        }
}

fun moonlightExploreButtonsAD(
        clickListener: View.OnClickListener,
) = adapterDelegateViewBinding<ExploreButtons, ListModel, androidx.viewbinding.ViewBinding>(
        { layoutInflater, parent ->
                val composeView = ComposeView(parent.context).apply {
                        layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                        )
                        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindowOrReleasedFromPool)
                }
                object : androidx.viewbinding.ViewBinding {
                        override fun getRoot(): View = composeView
                }
        },
) {
        val composeView = itemView as ComposeView
        bind {
                val loading = item.isRandomLoading
                composeView.setContent {
                        io.github.space4414.tsuki.explore.ui.MoonlightExploreQuickActions(
                                isRandomLoading = loading,
                                onAction = { id -> clickListener.onClick(View(context).apply { this.id = id }) },
                        )
                }
        }
}


fun moonlightExploreSourceGroupAD(
        listener: View.OnClickListener,
) = adapterDelegateViewBinding<ExploreSourceGroupItem, ListModel, androidx.viewbinding.ViewBinding>(
        { _, parent ->
                val composeView = ComposeView(parent.context).apply {
                        layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                        )
                        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindowOrReleasedFromPool)
                }
                object : androidx.viewbinding.ViewBinding {
                        override fun getRoot(): View = composeView
                }
        },
) {
        val composeView = itemView as ComposeView
        bind {
                val model = item
                composeView.setContent {
                        io.github.space4414.tsuki.explore.ui.MoonlightExploreSourceGroupCard(
                                titleRes = model.titleRes,
                                summary = model.summary,
                                iconRes = model.iconRes,
                                onClick = { listener.onClick(View(context).apply { id = model.actionId }) },
                        )
                }
        }
}
