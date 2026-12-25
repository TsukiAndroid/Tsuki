package io.github.landwarderer.futon.details.ui

import android.app.assist.AssistContent
import android.animation.ValueAnimator
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.InsetDrawable
import android.widget.ImageButton
import androidx.appcompat.widget.ActionMenuView
import androidx.appcompat.view.menu.ActionMenuItemView
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.drawable.DrawableCompat
import androidx.core.view.children
import com.google.android.material.appbar.MaterialToolbar
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Bitmap
import android.os.Bundle
import android.text.SpannedString
import android.view.Gravity
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.core.text.buildSpannedString
import androidx.core.text.inSpans
import androidx.core.text.method.LinkMovementMethodCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.core.view.updatePaddingRelative
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import androidx.transition.TransitionManager
import coil3.ImageLoader
import coil3.toBitmap
import coil3.request.ImageRequest
import coil3.request.allowRgb565
import coil3.request.crossfade
import coil3.request.lifecycle
import coil3.request.transformations
import coil3.size.Precision
import coil3.transform.RoundedCornersTransformation
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.color.MaterialColors
import com.google.android.material.chip.Chip
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.bookmarks.domain.Bookmark
import io.github.landwarderer.futon.core.image.CoilMemoryCacheKey
import io.github.landwarderer.futon.core.model.FavouriteCategory
import io.github.landwarderer.futon.core.model.LocalMangaSource
import io.github.landwarderer.futon.core.model.UnknownMangaSource
import io.github.landwarderer.futon.core.model.getSummary
import io.github.landwarderer.futon.core.model.getTitle
import io.github.landwarderer.futon.core.model.titleResId
import io.github.landwarderer.futon.core.nav.ReaderIntent
import io.github.landwarderer.futon.core.nav.router
import io.github.landwarderer.futon.core.os.AppShortcutManager
import io.github.landwarderer.futon.core.parser.favicon.faviconUri
import io.github.landwarderer.futon.core.prefs.AppSettings
import io.github.landwarderer.futon.core.prefs.UiInterface
import io.github.landwarderer.futon.core.ui.BaseActivity
import io.github.landwarderer.futon.core.ui.BaseListAdapter
import io.github.landwarderer.futon.core.ui.dialog.buildAlertDialog
import io.github.landwarderer.futon.core.ui.image.FaviconDrawable
import io.github.landwarderer.futon.core.ui.image.TextDrawable
import io.github.landwarderer.futon.core.ui.image.TextViewTarget
import io.github.landwarderer.futon.core.ui.list.OnListItemClickListener
import io.github.landwarderer.futon.core.ui.sheet.BottomSheetCollapseCallback
import io.github.landwarderer.futon.core.ui.util.GlassEffectHelper
import io.github.landwarderer.futon.core.ui.util.MenuInvalidator
import io.github.landwarderer.futon.core.ui.util.ReversibleActionObserver
import io.github.landwarderer.futon.core.ui.widgets.ChipsView
import io.github.landwarderer.futon.core.util.FileSize
import io.github.landwarderer.futon.core.util.LocaleUtils
import io.github.landwarderer.futon.core.util.ext.consume
import io.github.landwarderer.futon.core.util.ext.copyToClipboard
import io.github.landwarderer.futon.core.util.ext.drawableStart
import io.github.landwarderer.futon.core.util.ext.end
import io.github.landwarderer.futon.core.util.ext.enqueueWith
import io.github.landwarderer.futon.core.util.ext.getQuantityStringSafe
import io.github.landwarderer.futon.core.util.ext.isAnimationsEnabled
import io.github.landwarderer.futon.core.util.ext.isTextTruncated
import io.github.landwarderer.futon.core.util.ext.joinToStringWithLimit
import io.github.landwarderer.futon.core.util.ext.mangaSourceExtra
import io.github.landwarderer.futon.core.util.ext.observe
import io.github.landwarderer.futon.core.util.ext.observeEvent
import io.github.landwarderer.futon.core.util.ext.parentView
import io.github.landwarderer.futon.core.util.ext.setTooltipCompat
import io.github.landwarderer.futon.core.util.ext.start
import io.github.landwarderer.futon.core.util.ext.textAndVisible
import io.github.landwarderer.futon.core.util.ext.toUriOrNull
import io.github.landwarderer.futon.databinding.ActivityDetailsBinding
import io.github.landwarderer.futon.databinding.LayoutDetailsTableBinding
import io.github.landwarderer.futon.details.data.MangaDetails
import io.github.landwarderer.futon.details.data.ReadingTime
import io.github.landwarderer.futon.details.service.MangaPrefetchService
import io.github.landwarderer.futon.details.ui.model.ChapterListItem
import io.github.landwarderer.futon.details.ui.model.HistoryInfo
import io.github.landwarderer.futon.details.ui.scrobbling.ScrobblingItemDecoration
import io.github.landwarderer.futon.details.ui.scrobbling.ScrollingInfoAdapter
import io.github.landwarderer.futon.download.ui.worker.DownloadStartedObserver
import io.github.landwarderer.futon.list.domain.ReadingProgress
import io.github.landwarderer.futon.list.ui.adapter.ListItemType
import io.github.landwarderer.futon.list.ui.adapter.mangaGridItemAD
import io.github.landwarderer.futon.list.ui.model.ListModel
import io.github.landwarderer.futon.list.ui.model.MangaListModel
import io.github.landwarderer.futon.list.ui.size.StaticItemSizeResolver
import io.github.landwarderer.futon.main.ui.owners.BottomSheetOwner
import org.koitharu.kotatsu.parsers.model.ContentRating
import org.koitharu.kotatsu.parsers.model.Manga
import org.koitharu.kotatsu.parsers.model.MangaTag
import org.koitharu.kotatsu.parsers.util.ifNullOrEmpty
import org.koitharu.kotatsu.parsers.util.nullIfEmpty
import org.koitharu.kotatsu.parsers.util.toTitleCase
import io.github.landwarderer.futon.scrobbling.common.domain.model.ScrobblingInfo
import javax.inject.Inject
import kotlin.math.roundToInt
import com.google.android.material.R as materialR

@AndroidEntryPoint
class DetailsActivity :
        BaseActivity<ActivityDetailsBinding>(),
        View.OnClickListener,
        View.OnLayoutChangeListener,
        ViewTreeObserver.OnDrawListener,
        ChipsView.OnChipClickListener,
        OnListItemClickListener<Bookmark>,
        SwipeRefreshLayout.OnRefreshListener,
        AuthorSpan.OnAuthorClickListener,
        BottomSheetOwner {

        @Inject
        lateinit var shortcutManager: AppShortcutManager

        @Inject
        lateinit var coil: ImageLoader

        @Inject
        lateinit var settings: AppSettings

        private val viewModel: DetailsViewModel by viewModels()
        private lateinit var menuProvider: DetailsMenuProvider
        private lateinit var infoBinding: LayoutDetailsTableBinding

        private var backgroundAnimator: ValueAnimator? = null

        override val bottomSheet: View?
                get() = viewBinding.containerBottomSheet

        override fun onCreate(savedInstanceState: Bundle?) {
                super.onCreate(savedInstanceState)
                setContentView(ActivityDetailsBinding.inflate(layoutInflater))
                infoBinding = LayoutDetailsTableBinding.bind(viewBinding.root)
                applyMoonlightDetailsStyle()
                setDisplayHomeAsUp(isEnabled = true, showUpAsClose = false)
                supportActionBar?.setDisplayShowTitleEnabled(false)
                viewBinding.chipFavorite.setOnClickListener(this)
                infoBinding.textViewLocal.setOnClickListener(this)
                infoBinding.textViewSource.setOnClickListener(this)
                viewBinding.imageViewCover.setOnClickListener(this)
                viewBinding.textViewTitle.setOnClickListener(this)
                viewBinding.buttonDescriptionMore.setOnClickListener(this)
                viewBinding.buttonScrobblingMore.setOnClickListener(this)
                viewBinding.buttonRelatedMore.setOnClickListener(this)
                viewBinding.textViewDescription.addOnLayoutChangeListener(this)
                viewBinding.swipeRefreshLayout.setOnRefreshListener(this)
                viewBinding.textViewDescription.viewTreeObserver.addOnDrawListener(this)
                infoBinding.textViewAuthor.movementMethod = LinkMovementMethodCompat.getInstance()
                viewBinding.textViewDescription.movementMethod = LinkMovementMethodCompat.getInstance()
                viewBinding.chipsTags.onChipClickListener = this
                TitleScrollCoordinator(viewBinding.textViewTitle).attach(viewBinding.scrollView)
                if (settings.isDescriptionExpanded) {
                        viewBinding.textViewDescription.maxLines = Int.MAX_VALUE - 1
                }
                // Apply user-defined cover background transparency
                // Moonlight needs the cover at full opacity; its dedicated scrim below
                // controls text contrast without washing out the image itself.
                val alphaFraction = if (settings.uiInterface == UiInterface.MOONLIGHT) {
                        1f
                } else {
                        settings.coverBackgroundAlpha / 100f
                }
                viewBinding.imageViewBlurBackground?.alpha = alphaFraction
                applyDetailsBackgroundBrightness()
                viewBinding.containerBottomSheet?.let { sheet ->
                        sheet.setOnClickListener(this)
                        sheet.addOnLayoutChangeListener(this)
                        onBackPressedDispatcher.addCallback(BottomSheetCollapseCallback(sheet))
                        BottomSheetBehavior.from(sheet).addBottomSheetCallback(
                                DetailsBottomSheetCallback(viewBinding.swipeRefreshLayout, checkNotNull(viewBinding.navbarDim)),
                        )
                }

                val appRouter = router
                viewModel.mangaDetails.filterNotNull().observe(this, ::onMangaUpdated)
                // Register before observing coverUrl because LiveData may emit immediately.
                // Derive a restrained accent from the actual cover image.
                viewBinding.imageViewCover.addImageRequestListener(object : ImageRequest.Listener {
                        override fun onSuccess(request: ImageRequest, result: coil3.request.SuccessResult) {
                                if (settings.uiInterface != UiInterface.MOONLIGHT || request.data != viewModel.coverUrl.value) return
                                lifecycleScope.launch(Dispatchers.Default) {
                                        val accent = extractCoverAccent(result.image.toBitmap())
                                        withContext(Dispatchers.Main) {
                                                if (!isFinishing && request.data == viewModel.coverUrl.value) applyCoverAccent(accent)
                                        }
                                }
                        }
                })
                viewModel.coverUrl.observe(this, ::loadCover)
                viewModel.onMangaRemoved.observeEvent(this, ::onMangaRemoved)
                viewModel.onError
                        .filterNot { appRouter.isChapterPagesSheetShown() }
                        .observeEvent(this, DetailsErrorObserver(this, viewModel, exceptionResolver))
                viewModel.onActionDone
                        .filterNot { appRouter.isChapterPagesSheetShown() }
                        .observeEvent(this, ReversibleActionObserver(viewBinding.scrollView))
                combine(viewModel.historyInfo, viewModel.isLoading, ::Pair).observe(this) {
                        onHistoryChanged(it.first, it.second)
                }
                viewModel.isLoading.observe(this, ::onLoadingStateChanged)
                viewModel.scrobblingInfo.observe(this, ::onScrobblingInfoChanged)
                viewModel.localSize.observe(this, ::onLocalSizeChanged)
                viewModel.relatedManga.observe(this, ::onRelatedMangaChanged)
                viewModel.favouriteCategories.observe(this, ::onFavoritesChanged)
                val menuInvalidator = MenuInvalidator(this)
                viewModel.isStatsAvailable.observe(this, menuInvalidator)
                viewModel.remoteManga.observe(this, menuInvalidator)
                viewModel.tags.observe(this, ::onTagsChanged)
                viewModel.chapters.observe(this, PrefetchObserver(this))
                viewModel.onDownloadStarted
                        .filterNot { appRouter.isChapterPagesSheetShown() }
                        .observeEvent(this, DownloadStartedObserver(viewBinding.scrollView))
                menuProvider = DetailsMenuProvider(
                        activity = this,
                        viewModel = viewModel,
                        snackbarHost = viewBinding.scrollView,
                        appShortcutManager = shortcutManager,
                )
                addMenuProvider(menuProvider)
        }

        override fun onResume() {
                super.onResume()
                startBackgroundAnimation()
        }

        override fun onPause() {
                stopBackgroundAnimation()
                super.onPause()
        }

        /**
         * Recreates the slow Ken Burns-style movement used by Kujaku's detail banner.
         * The image remains a normal CoverImageView, so Coil loading, source metadata,
         * blur handling, and existing transparency settings stay unchanged.
         */
        private fun startBackgroundAnimation() {
                val background = viewBinding.imageViewBlurBackground ?: return
                if (!settings.homeBannerAnimations) return

                background.post {
                        if (!lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) || !settings.homeBannerAnimations || background.width == 0 || background.height == 0) {
                                return@post
                        }
                        backgroundAnimator?.cancel()
                        background.scaleX = 1f
                        background.scaleY = 1f
                        background.translationX = 0f
                        background.translationY = 0f

                        val maxPanX = background.width * 0.025f
                        val maxPanY = background.height * 0.015f
                        backgroundAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
                                duration = settings.detailsBackgroundAnimationSpeedSeconds.coerceIn(4, 30) * 1_000L
                                interpolator = AccelerateDecelerateInterpolator()
                                repeatCount = ValueAnimator.INFINITE
                                repeatMode = ValueAnimator.REVERSE
                                addUpdateListener { animator ->
                                        val progress = animator.animatedValue as Float
                                        val scale = 1f + (0.10f * progress)
                                        background.scaleX = scale
                                        background.scaleY = scale
                                        background.translationX = -maxPanX * progress
                                        background.translationY = maxPanY * progress
                                }
                                start()
                        }
                }
        }

        private fun stopBackgroundAnimation() {
                backgroundAnimator?.cancel()
                backgroundAnimator = null
                viewBinding.imageViewBlurBackground?.apply {
                        scaleX = 1f
                        scaleY = 1f
                        translationX = 0f
                        translationY = 0f
                }
        }

        /**
         * Give the existing details panels Moonlight surfaces without changing
         * the chapter layout, cover treatment, or any Classic presentation.
         */
        /**
         * The background and its scrims are siblings declared after the AppBarLayout,
         * so they otherwise draw over the toolbar. Keep it above the background and
         * give its navigation/action icons the same round glass treatment as Home.
         */
        private fun styleMoonlightDetailsToolbar() {
                val toolbar = findViewById<MaterialToolbar>(R.id.toolbar) ?: return
                val density = resources.displayMetrics.density
                // Match the navigation button's touch target and diameter across
                // every toolbar action (back, share, download and overflow).
                val buttonSize = (48f * density).roundToInt()
                val buttonMargin = (2f * density).roundToInt()
                val primary = MaterialColors.getColor(toolbar, androidx.appcompat.R.attr.colorPrimary)
                val content = MaterialColors.getColor(toolbar, com.google.android.material.R.attr.colorOnSurface)
                // Keep toolbar actions floating directly over the animated cover.
                // Their touch targets remain 48dp, but no circular glass chip is drawn.

                // Keep the animated cover visible continuously behind the status bar,
                // toolbar and its floating glass actions. The app bar must not paint
                // its own opaque theme surface over the background.
                viewBinding.appbar.setBackgroundColor(Color.TRANSPARENT)
                toolbar.setBackgroundColor(Color.TRANSPARENT)
                viewBinding.root.findViewById<View>(R.id.appbar)?.setBackgroundColor(Color.TRANSPARENT)
                toolbar.setTitleTextColor(content)
                toolbar.setNavigationIconTint(content)
                toolbar.navigationIcon?.mutate()?.let { DrawableCompat.setTint(it, content) }
                toolbar.overflowIcon?.mutate()?.let { DrawableCompat.setTint(it, content) }

                fun styleButton(button: View, imageButton: ImageButton? = null) {
                        button.background = null
                        button.minimumWidth = 0
                        button.minimumHeight = 0
                        button.setPadding(0, 0, 0, 0)
                        button.layoutParams = button.layoutParams.apply {
                                width = buttonSize
                                height = buttonSize
                        }
                        (button.layoutParams as? ViewGroup.MarginLayoutParams)?.let { params ->
                                params.marginStart = buttonMargin
                                params.marginEnd = buttonMargin
                                button.layoutParams = params
                        }
                        imageButton?.apply {
                                imageTintList = ColorStateList.valueOf(content)
                                setPadding(0, 0, 0, 0)
                                scaleType = android.widget.ImageView.ScaleType.CENTER
                        }
                }

                fun styleActions() {
                        toolbar.children.forEach { child ->
                                when (child) {
                                        is ImageButton -> styleButton(child, child)
                                        is ActionMenuView -> child.children.forEach { action ->
                                                // AppCompat can recreate action-item views after the
                                                // toolbar first lays out. Reapply the circle to each
                                                // actual menu item, not just the first layout pass.
                                                styleButton(action, action as? ImageButton)
                                                if (action is ActionMenuItemView) {
                                                        // ActionMenuItemView carries default horizontal insets
                                                        // intended for a rectangular toolbar. Remove them so
                                                        // its glyph sits at the true centre of the circular
                                                        // 48dp touch target, matching the navigation button.
                                                        action.gravity = android.view.Gravity.CENTER
                                                        action.textAlignment = View.TEXT_ALIGNMENT_CENTER
                                                        action.setPadding(0, 0, 0, 0)
                                                        action.compoundDrawablePadding = 0
                                                        val icon = action.compoundDrawablesRelative[0]
                                                        if (icon != null) {
                                                                // Menu icons are start-aligned by TextView even when
                                                                // the menu item itself is centred. Give the drawable
                                                                // a full 48dp slot with equal side insets so its
                                                                // visible 24dp glyph is centred in the circle.
                                                                if (icon !is InsetDrawable) {
                                                                        val iconSize = (24f * density).roundToInt()
                                                                        icon.setBounds(0, 0, iconSize, iconSize)
                                                                        val inset = (12f * density).roundToInt()
                                                                        action.setCompoundDrawablesRelative(
                                                                                InsetDrawable(icon, inset, 0, inset, 0),
                                                                                null, null, null,
                                                                        )
                                                                }
                                                                DrawableCompat.setTint(icon, content)
                                                        }
                                                }
                                        }
                                }
                        }
                }
                toolbar.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
                        styleActions()
                }
                toolbar.post {
                        viewBinding.appbar.background = android.graphics.drawable.ColorDrawable(Color.TRANSPARENT)
                        viewBinding.appbar.bringToFront()
                        viewBinding.appbar.elevation = 0f
                        toolbar.elevation = 0f
                        styleActions()
                        // Menu items may be attached one frame after the toolbar itself.
                        toolbar.post { styleActions() }
                }
        }

        private fun applyMoonlightDetailsStyle() {
                if (settings.uiInterface != UiInterface.MOONLIGHT) return

                // The old 40% cover opacity plus a 40% black scrim hid almost all
                // cover detail. Keep the image vivid and use a lighter scrim instead.
                viewBinding.root.findViewById<View>(R.id.view_details_background_scrim)?.alpha = 0.18f
                viewBinding.root.findViewById<View>(R.id.view_details_background_gradient)?.alpha = 0.72f
                styleMoonlightDetailsToolbar()

                val density = resources.displayMetrics.density
                val surfaceColor = MaterialColors.getColor(
                        viewBinding.root,
                        materialR.attr.colorSurfaceContainerHigh,
                )
                val outlineColor = MaterialColors.getColor(
                        viewBinding.root,
                        materialR.attr.colorOutlineVariant,
                )
                val primaryColor = MaterialColors.getColor(
                        viewBinding.root,
                        androidx.appcompat.R.attr.colorPrimary,
                )

                // The chapter sheet is a FragmentContainerView, not a MaterialCardView.
                // Give it an opaque rounded surface so the animated image cannot peek
                // through its rounded top corners as pale square fragments.
                viewBinding.containerBottomSheet?.apply {
                        // Use the same opaque surface all the way into the two
                        // upper corners. This prevents the animated cover from showing
                        // through as differently coloured wedges around the sheet.
                        background = android.graphics.drawable.ColorDrawable(surfaceColor)
                        clipToOutline = false
                }

                listOfNotNull(
                        infoBinding.cardDetails,
                        viewBinding.cardChapters,
                        viewBinding.containerBottomSheet as? com.google.android.material.card.MaterialCardView,
                ).forEach { card ->
                        card.setCardBackgroundColor(surfaceColor)
                        card.setStrokeColor(outlineColor)
                        card.strokeWidth = density.roundToInt()
                        card.radius = 20f * density
                        card.cardElevation = 0f
                }
                infoBinding.progress.setIndicatorColor(primaryColor)
                val onSurfaceColor = MaterialColors.getColor(viewBinding.root, materialR.attr.colorOnSurface)
                val onSurfaceVariantColor = MaterialColors.getColor(viewBinding.root, materialR.attr.colorOnSurfaceVariant)
                viewBinding.textViewTitle.setTextColor(onSurfaceColor)
                viewBinding.textViewSubtitle.setTextColor(onSurfaceVariantColor)

                // Keep the favourite control visually connected to the new surface palette.
                viewBinding.chipFavorite.setTextColor(primaryColor)
                viewBinding.chipFavorite.chipBackgroundColor = android.content.res.ColorStateList.valueOf(surfaceColor)
                viewBinding.chipFavorite.chipStrokeColor = android.content.res.ColorStateList.valueOf(outlineColor)
                viewBinding.chipFavorite.chipStrokeWidth = density

                // Metadata labels use the quieter tone; their live values remain high-contrast.
                val metadataLabels = intArrayOf(
                        R.id.textView_source_label,
                        R.id.textView_author_label,
                        R.id.textView_translation_label,
                        R.id.textView_rating_label,
                        R.id.textView_state_label,
                        R.id.textView_chapters_label,
                        R.id.textView_local_label,
                        R.id.textView_progress_label,
                )
                metadataLabels.forEach { id ->
                        viewBinding.root.findViewById<android.widget.TextView>(id)?.setTextColor(onSurfaceVariantColor)
                }
                val metadataValues = intArrayOf(
                        R.id.textView_source,
                        R.id.textView_author,
                        R.id.textView_translation,
                        R.id.textView_state,
                        R.id.textView_chapters,
                        R.id.textView_local,
                        R.id.textView_progress,
                )
                metadataValues.forEach { id ->
                        viewBinding.root.findViewById<android.widget.TextView>(id)?.setTextColor(onSurfaceColor)
                }

                listOf(
                        R.id.textView_description_title,
                        R.id.textView_scrobbling_title,
                        R.id.textView_related_title,
                ).forEach { id ->
                        viewBinding.root.findViewById<android.widget.TextView>(id)?.setTextColor(onSurfaceColor)
                }
                listOf(
                        R.id.button_description_more,
                        R.id.button_scrobbling_more,
                        R.id.button_related_more,
                ).forEach { id ->
                        viewBinding.root.findViewById<android.widget.Button>(id)?.setTextColor(primaryColor)
                }
        }

        override fun onProvideAssistContent(outContent: AssistContent) {
                super.onProvideAssistContent(outContent)
                viewModel.getMangaOrNull()?.publicUrl?.toUriOrNull()?.let { outContent.webUri = it }
        }

        override fun isNsfwContent(): Flow<Boolean> = viewModel.manga.map { it?.contentRating == ContentRating.ADULT }

        override fun onClick(v: View) {
                when (v.id) {
                        R.id.textView_source -> {
                                val manga = viewModel.getMangaOrNull() ?: return
                                router.openList(manga.source, null, null)
                        }

                        R.id.textView_local -> {
                                val manga = viewModel.getMangaOrNull() ?: return
                                router.showLocalInfoDialog(manga)
                        }

                        R.id.chip_favorite -> {
                                val manga = viewModel.getMangaOrNull() ?: return
                                router.showFavoriteDialog(manga)
                        }

                        R.id.imageView_cover -> {
                                val manga = viewModel.getMangaOrNull() ?: return
                                router.openImage(
                                        url = viewModel.coverUrl.value ?: return,
                                        source = manga.source,
                                        preview = CoilMemoryCacheKey.from(viewBinding.imageViewCover),
                                        anchor = v,
                                )
                        }

                        R.id.button_description_more -> {
                                val tv = viewBinding.textViewDescription
                val defaultMaxLines = resources.getInteger(R.integer.details_description_lines)

                if (tv.context.isAnimationsEnabled) {
                                        tv.parentView?.let {
                                                TransitionManager.beginDelayedTransition(it)
                                        }
                                }
                                if (tv.maxLines in 1 until Integer.MAX_VALUE) {
                                        tv.maxLines = Integer.MAX_VALUE
                                } else {
                                        tv.maxLines = defaultMaxLines
                                }

                val btn = viewBinding.buttonDescriptionMore
                if (tv.maxLines == defaultMaxLines) {
                    btn.setText(R.string.more)
                } else {
                    btn.setText(R.string.collapse)
                }
                        }

                        R.id.button_scrobbling_more -> {
                                router.showScrobblingSelectorSheet(
                                        manga = viewModel.getMangaOrNull() ?: return,
                                        scrobblerService = viewModel.scrobblingInfo.value.firstOrNull()?.scrobbler,
                                )
                        }

                        R.id.button_related_more -> {
                                val manga = viewModel.getMangaOrNull() ?: return
                                router.openRelated(manga)
                        }

                        R.id.textView_title -> {
                                val title = viewModel.getMangaOrNull()?.title?.nullIfEmpty() ?: return
                                buildAlertDialog(this) {
                                        setMessage(title)
                                        setNegativeButton(R.string.close, null)
                                        setPositiveButton(androidx.preference.R.string.copy) { _, _ ->
                                                copyToClipboard(getString(R.string.content_type_manga), title)
                                        }
                                }.show()
                        }
                }
        }

        override fun onAuthorClick(author: String) {
                router.showAuthorDialog(author, viewModel.getMangaOrNull()?.source ?: return)
        }

        override fun onChipClick(chip: Chip, data: Any?) {
                val tag = data as? MangaTag ?: return
                router.showTagDialog(tag)
        }

        override fun onItemClick(item: Bookmark, view: View) {
                router.openReader(ReaderIntent.Builder(view.context).bookmark(item).incognito().build())
                Toast.makeText(view.context, R.string.incognito_mode, Toast.LENGTH_SHORT).show()
        }

        override fun onRefresh() {
                viewModel.reload()
        }

        override fun onDraw() {
                viewBinding.run {
                        buttonDescriptionMore.isVisible = textViewDescription.maxLines == Int.MAX_VALUE ||
                                textViewDescription.isTextTruncated
                }
        }

        override fun onLayoutChange(
                v: View?,
                left: Int,
                top: Int,
                right: Int,
                bottom: Int,
                oldLeft: Int,
                oldTop: Int,
                oldRight: Int,
                oldBottom: Int
        ) {
                with(viewBinding) {
                        containerBottomSheet?.let { sheet ->
                                val peekHeight = BottomSheetBehavior.from(sheet).peekHeight
                                if (scrollView.paddingBottom != peekHeight) {
                                        scrollView.updatePadding(bottom = peekHeight)
                                }
                        }
                }
        }

        override fun onApplyWindowInsets(v: View, insets: WindowInsetsCompat): WindowInsetsCompat {
                val typeMask = WindowInsetsCompat.Type.systemBars()
                val barsInsets = insets.getInsets(typeMask)
                if (viewBinding.cardChapters != null) {
                        // landscape
                        viewBinding.cardChapters?.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                                topMargin = barsInsets.top + resources.getDimensionPixelOffset(R.dimen.grid_spacing_outer)
                                marginEnd = barsInsets.end(v) + resources.getDimensionPixelOffset(R.dimen.side_card_offset)
                                bottomMargin = barsInsets.bottom + resources.getDimensionPixelOffset(R.dimen.side_card_offset)
                        }
                        viewBinding.scrollView.updatePaddingRelative(
                                bottom = barsInsets.bottom,
                                start = barsInsets.start(v),
                        )
                        viewBinding.appbar.updatePaddingRelative(
                                start = barsInsets.start(v),
                        )
                        return insets.consume(v, typeMask, bottom = true, end = true)
                } else {
                        viewBinding.navbarDim?.updateLayoutParams {
                                height = barsInsets.bottom
                        }
                        return insets
                }
        }

        private fun onFavoritesChanged(categories: Set<FavouriteCategory>) {
                val chip = viewBinding.chipFavorite
                chip.setChipIconResource(if (categories.isEmpty()) R.drawable.ic_heart_outline else R.drawable.ic_heart)
                chip.text = if (categories.isEmpty()) {
                        getString(R.string.add_to_favourites)
                } else {
                        categories.joinToStringWithLimit(this, FAV_LABEL_LIMIT) { it.title }
                }
        }

        private fun onLocalSizeChanged(size: Long) {
                if (size == 0L) {
                        infoBinding.textViewLocal.isVisible = false
                        infoBinding.textViewLocalLabel.isVisible = false
                } else {
                        infoBinding.textViewLocal.text = FileSize.BYTES.format(this, size)
                        infoBinding.textViewLocal.isVisible = true
                        infoBinding.textViewLocalLabel.isVisible = true
                }
        }

        private fun onRelatedMangaChanged(related: List<MangaListModel>) {
                if (related.isEmpty()) {
                        viewBinding.groupRelated.isVisible = false
                        return
                }
                val rv = viewBinding.recyclerViewRelated

                @Suppress("UNCHECKED_CAST")
                val adapter = (rv.adapter as? BaseListAdapter<ListModel>) ?: BaseListAdapter<ListModel>()
                        .addDelegate(
                                ListItemType.MANGA_GRID,
                                mangaGridItemAD(
                                        sizeResolver = StaticItemSizeResolver(resources.getDimensionPixelSize(R.dimen.smaller_grid_width)),
                                ) { item, view ->
                                        router.openDetails(item.toMangaWithOverride())
                                },
                        ).also { rv.adapter = it }
                adapter.items = related
                viewBinding.groupRelated.isVisible = true
        }

        private fun onLoadingStateChanged(isLoading: Boolean) {
                viewBinding.swipeRefreshLayout.isRefreshing = isLoading
        }

        private fun onScrobblingInfoChanged(scrobblings: List<ScrobblingInfo>) {
                var adapter = viewBinding.recyclerViewScrobbling.adapter as? ScrollingInfoAdapter
                viewBinding.groupScrobbling.isGone = scrobblings.isEmpty()
                if (adapter != null) {
                        adapter.items = scrobblings
                } else {
                        adapter = ScrollingInfoAdapter(router)
                        adapter.items = scrobblings
                        viewBinding.recyclerViewScrobbling.adapter = adapter
                        viewBinding.recyclerViewScrobbling.addItemDecoration(ScrobblingItemDecoration())
                }
        }

        private fun onMangaUpdated(details: MangaDetails) {
                val manga = details.toManga()
                with(viewBinding) {
                        textViewTitle.text = manga.title
                        textViewSubtitle.textAndVisible = manga.altTitles.joinToString("\n")
                        textViewNsfw16.isVisible = manga.contentRating == ContentRating.SUGGESTIVE
                        textViewNsfw18.isVisible = manga.contentRating == ContentRating.ADULT
                        textViewDescription.text = details.description.ifNullOrEmpty { getString(R.string.no_description) }
                }
                with(infoBinding) {
                        val translation = details.getLocale()
                        infoBinding.textViewTranslation.textAndVisible = translation?.getDisplayLanguage(translation)
                                ?.toTitleCase(translation)
                        infoBinding.textViewTranslation.drawableStart = translation?.let {
                                LocaleUtils.getEmojiFlag(it)
                        }?.let {
                                TextDrawable.compound(infoBinding.textViewTranslation, it)
                        }
                        infoBinding.textViewTranslationLabel.isVisible = infoBinding.textViewTranslation.isVisible
                        textViewAuthor.textAndVisible = manga.getAuthorsString()
                        textViewAuthorLabel.isVisible = textViewAuthor.isVisible
                        if (manga.hasRating) {
                                ratingBarRating.rating = manga.rating * ratingBarRating.numStars
                                ratingBarRating.isVisible = true
                                textViewRatingLabel.isVisible = true
                        } else {
                                ratingBarRating.isVisible = false
                                textViewRatingLabel.isVisible = false
                        }
                        manga.state?.let { state ->
                                textViewState.textAndVisible = resources.getString(state.titleResId)
                                textViewStateLabel.isVisible = textViewState.isVisible
                        } ?: run {
                                textViewState.isVisible = false
                                textViewStateLabel.isVisible = false
                        }

                        if (manga.source == LocalMangaSource || manga.source == UnknownMangaSource) {
                                textViewSource.isVisible = false
                                textViewSourceLabel.isVisible = false
                        } else {
                                textViewSource.textAndVisible = manga.source.getTitle(this@DetailsActivity)
                                textViewSource.setTooltipCompat(manga.source.getSummary(this@DetailsActivity))
                                textViewSourceLabel.isVisible = textViewSource.isVisible == true
                        }
                        val faviconPlaceholderFactory = FaviconDrawable.Factory(R.style.FaviconDrawable_Chip)
                        ImageRequest.Builder(this@DetailsActivity)
                                .data(manga.source.faviconUri())
                                .lifecycle(this@DetailsActivity)
                                .crossfade(false)
                                .precision(Precision.EXACT)
                                .size(resources.getDimensionPixelSize(materialR.dimen.m3_chip_icon_size))
                                .target(TextViewTarget(textViewSource, Gravity.START))
                                .placeholder(faviconPlaceholderFactory)
                                .error(faviconPlaceholderFactory)
                                .fallback(faviconPlaceholderFactory)
                                .mangaSourceExtra(manga.source)
                                .transformations(RoundedCornersTransformation(resources.getDimension(R.dimen.chip_icon_corner)))
                                .allowRgb565(true)
                                .enqueueWith(coil)
                }
                title = manga.title
                invalidateOptionsMenu()
        }

        private fun onMangaRemoved(manga: Manga) {
                Toast.makeText(
                        this,
                        getString(R.string._s_deleted_from_local_storage, manga.title),
                        Toast.LENGTH_SHORT,
                ).show()
                finishAfterTransition()
        }

        private fun onHistoryChanged(info: HistoryInfo, isLoading: Boolean) = with(infoBinding) {
                textViewChapters.text = when {
                        isLoading -> getString(R.string.loading_)
                        info.currentChapter >= 0 -> getString(
                                R.string.chapter_d_of_d,
                                info.currentChapter + 1,
                                info.totalChapters,
                        ).withEstimatedTime(info.estimatedTime)

                        info.totalChapters == 0 -> getString(R.string.no_chapters)
                        info.totalChapters == -1 -> getString(R.string.error_occurred)
                        else -> resources.getQuantityStringSafe(R.plurals.chapters, info.totalChapters, info.totalChapters)
                                .withEstimatedTime(info.estimatedTime)
                }
                textViewProgress.textAndVisible = if (info.percent <= 0f) {
                        null
                } else {
                        val displayPercent = if (ReadingProgress.isCompleted(info.percent)) 100 else (info.percent * 100f).toInt()
                        getString(R.string.percent_string_pattern, displayPercent.toString())
                }

                progress.setProgressCompat(
                        (progress.max * info.percent.coerceIn(0f, 1f)).roundToInt(),
                        true,
                )
                textViewProgressLabel.isVisible = info.history != null
                textViewProgress.isVisible = info.history != null
                progress.isVisible = info.history != null
        }

        private fun onTagsChanged(tags: Collection<ChipsView.ChipModel>) {
                viewBinding.chipsTags.isVisible = tags.isNotEmpty()
                viewBinding.chipsTags.setChips(tags)
        }

        /**
         * Select a dominant saturated hue, ignoring near-black, near-white and
         * low-saturation pixels. The small sampling grid keeps this inexpensive.
         */
        private fun extractCoverAccent(bitmap: Bitmap): Int {
                val bins = 24
                val weights = FloatArray(bins)
                val hueSums = FloatArray(bins)
                val saturationSums = FloatArray(bins)
                val lightnessSums = FloatArray(bins)
                val hsl = FloatArray(3)
                val stepX = (bitmap.width / 64).coerceAtLeast(1)
                val stepY = (bitmap.height / 64).coerceAtLeast(1)
                for (y in 0 until bitmap.height step stepY) {
                        for (x in 0 until bitmap.width step stepX) {
                                ColorUtils.colorToHSL(bitmap.getPixel(x, y), hsl)
                                val saturation = hsl[1]
                                val lightness = hsl[2]
                                if (saturation < 0.22f || lightness < 0.16f || lightness > 0.86f) continue
                                val bin = ((hsl[0] / 360f) * bins).toInt().coerceIn(0, bins - 1)
                                val weight = saturation * (1f - kotlin.math.abs(lightness - 0.5f))
                                weights[bin] += weight
                                hueSums[bin] += hsl[0] * weight
                                saturationSums[bin] += saturation * weight
                                lightnessSums[bin] += lightness * weight
                        }
                }
                val best = weights.indices.maxByOrNull { weights[it] } ?: return MaterialColors.getColor(viewBinding.root, androidx.appcompat.R.attr.colorPrimary)
                val total = weights[best]
                if (total <= 0f) return MaterialColors.getColor(viewBinding.root, androidx.appcompat.R.attr.colorPrimary)
                return ColorUtils.HSLToColor(floatArrayOf(
                        hueSums[best] / total,
                        (saturationSums[best] / total).coerceIn(0.42f, 0.78f),
                        (lightnessSums[best] / total).coerceIn(0.42f, 0.66f),
                ))
        }

        /** Apply the cover hue only to small interactive accents, not large surfaces. */
        private fun applyCoverAccent(color: Int) {
                if (settings.uiInterface != UiInterface.MOONLIGHT) return
                infoBinding.progress.setIndicatorColor(color)
                viewBinding.chipFavorite.setTextColor(color)
                viewBinding.chipFavorite.chipIconTint = ColorStateList.valueOf(color)
                val surface = MaterialColors.getColor(viewBinding.root, materialR.attr.colorSurfaceContainerHigh)
                viewBinding.chipFavorite.chipBackgroundColor = ColorStateList.valueOf(ColorUtils.blendARGB(surface, color, 0.12f))
                listOf(R.id.button_description_more, R.id.button_scrobbling_more, R.id.button_related_more).forEach { id ->
                        viewBinding.root.findViewById<android.widget.Button>(id)?.setTextColor(color)
                }
        }

        private fun applyDetailsBackgroundBrightness() {
                val brightness = settings.detailsBackgroundBrightness.coerceIn(50, 200) / 100f
                // A small positive lift at higher values raises dark cover details too.
                // Pure scaling cannot brighten pixels that are already close to black.
                val lift = ((brightness - 1f) * 32f).coerceIn(-16f, 32f)
                val matrix = ColorMatrix(
                        floatArrayOf(
                                brightness, 0f, 0f, 0f, lift,
                                0f, brightness, 0f, 0f, lift,
                                0f, 0f, brightness, 0f, lift,
                                0f, 0f, 0f, 1f, 0f,
                        ),
                )
                viewBinding.imageViewBlurBackground?.colorFilter = ColorMatrixColorFilter(matrix)
        }

        private fun loadCover(imageUrl: String?) {
                viewBinding.imageViewCover.setImageAsync(imageUrl, viewModel.getMangaOrNull())
                val bgView = viewBinding.imageViewBlurBackground ?: return
                bgView.setBannerAsync(imageUrl, viewModel.getMangaOrNull(), settings.detailsBackgroundBlurIntensity)
                applyDetailsBackgroundBrightness()
        }

        private fun String.withEstimatedTime(time: ReadingTime?): String {
                if (time == null) {
                        return this
                }
                val timeFormatted = time.formatShort(resources)
                return getString(R.string.chapters_time_pattern, this, timeFormatted)
        }

        private fun Manga.getAuthorsString(): SpannedString? {
                if (authors.isEmpty()) {
                        return null
                }
                return buildSpannedString {
                        authors.forEach { a ->
                                if (a.isNotEmpty()) {
                                        if (isNotEmpty()) {
                                                append(", ")
                                        }
                                        inSpans(AuthorSpan(this@DetailsActivity)) {
                                                append(a)
                                        }
                                }
                        }
                }.nullIfEmpty()
        }

        private class PrefetchObserver(
                private val context: Context,
        ) : FlowCollector<List<ChapterListItem>?> {

                private var isCalled = false

                override suspend fun emit(value: List<ChapterListItem>?) {
                        if (value.isNullOrEmpty()) {
                                return
                        }
                        if (!isCalled) {
                                isCalled = true
                                val item = value.find { it.isCurrent } ?: value.first()
                                MangaPrefetchService.prefetchPages(context, item.chapter)
                        }
                }
        }

        companion object {

                private const val FAV_LABEL_LIMIT = 16
        }
}
