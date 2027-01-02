package io.github.space4414.tsuki.favourites.ui.container

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewStub
import androidx.appcompat.view.ActionMode
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle
import kotlinx.coroutines.launch
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint
import io.github.space4414.tsuki.R
import io.github.space4414.tsuki.core.nav.router
import io.github.space4414.tsuki.core.prefs.AppSettings
import io.github.space4414.tsuki.core.prefs.UiInterface
import io.github.space4414.tsuki.compose.theme.TsukiComposeTheme
import io.github.space4414.tsuki.core.ui.BaseFragment
import io.github.space4414.tsuki.core.ui.util.ActionModeListener
import io.github.space4414.tsuki.core.ui.util.RecyclerViewOwner
import io.github.space4414.tsuki.core.ui.util.ReversibleActionObserver
import io.github.space4414.tsuki.core.util.ext.addMenuProvider
import io.github.space4414.tsuki.core.util.ext.findCurrentPagerFragment
import io.github.space4414.tsuki.core.util.ext.observe
import io.github.space4414.tsuki.core.util.ext.observeEvent
import io.github.space4414.tsuki.core.util.ext.recyclerView
import io.github.space4414.tsuki.core.util.ext.setTextAndVisible
import io.github.space4414.tsuki.databinding.FragmentFavouritesContainerBinding
import io.github.space4414.tsuki.databinding.ItemEmptyStateBinding
import io.github.space4414.tsuki.list.ui.adapter.ComposeEmptyState
import io.github.space4414.tsuki.list.ui.model.EmptyState
import javax.inject.Inject

@AndroidEntryPoint
class FavouritesContainerFragment : BaseFragment<FragmentFavouritesContainerBinding>(),
	ActionModeListener,
	RecyclerViewOwner,
	ViewStub.OnInflateListener,
	View.OnClickListener {

	private val viewModel: FavouritesContainerViewModel by viewModels()

	private var categoryItems by mutableStateOf<List<FavouriteTabModel>>(emptyList())
	private var libraryMangaCount by mutableStateOf(0)
	private var libraryCategoryCount by mutableStateOf(0)
	private var selectedCategoryIndex by mutableStateOf(0)
	private var categoryTabsEnabled by mutableStateOf(true)
	private var isMoonlightLibrary = false
	private var pagerCallback: androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback? = null

	@Inject
	lateinit var settings: AppSettings

	override val recyclerView: RecyclerView?
		get() = (findCurrentFragment() as? RecyclerViewOwner)?.recyclerView

	override fun onCreateViewBinding(
		inflater: LayoutInflater,
		container: ViewGroup?,
	) = FragmentFavouritesContainerBinding.inflate(inflater, container, false)

	override fun onViewBindingCreated(binding: FragmentFavouritesContainerBinding, savedInstanceState: Bundle?) {
		super.onViewBindingCreated(binding, savedInstanceState)
		isMoonlightLibrary = settings.uiInterface == UiInterface.MOONLIGHT
		binding.moonlightLibraryHeader.isVisible = isMoonlightLibrary
		binding.composeCategoryTabs.isVisible = isMoonlightLibrary
		val pagerAdapter = FavouritesContainerAdapter(this)
		binding.pager.adapter = pagerAdapter
		binding.pager.offscreenPageLimit = 1
		binding.pager.recyclerView?.isNestedScrollingEnabled = false
		if (!isMoonlightLibrary) {
			TabLayoutMediator(
				binding.tabs,
				binding.pager,
				FavouritesTabConfigurationStrategy(pagerAdapter, viewModel, router, false),
			).attach()
		} else {
			binding.tabs.isVisible = false
			binding.moonlightLibraryHeader.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
			binding.moonlightLibraryHeader.setContent {
				TsukiComposeTheme {
					MoonlightLibraryHeader(libraryMangaCount, libraryCategoryCount) { router.openFavoriteCategories() }
				}
			}
			binding.composeCategoryTabs.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
			binding.composeCategoryTabs.setContent {
				TsukiComposeTheme {
					MoonlightLibraryCategoryTabs(
						categories = categoryItems,
						selectedIndex = selectedCategoryIndex,
						enabled = categoryTabsEnabled,
						onSelect = { index -> selectedCategoryIndex = index; binding.pager.setCurrentItem(index, true) },
						onHide = viewModel::hide,
						onEdit = router::openFavoriteCategoryEdit,
						onDelete = ::confirmDeleteCategory,
						onManage = { router.openFavoriteCategories() },
					)
				}
			}
			pagerCallback = object : androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
				override fun onPageSelected(position: Int) { selectedCategoryIndex = position }
			}.also(binding.pager::registerOnPageChangeCallback)
		}
		binding.stubEmpty.setOnInflateListener(this)
		actionModeDelegate.addListener(this)
		viewModel.libraryCounts.observe(viewLifecycleOwner) { counts ->
			libraryMangaCount = counts.first
			libraryCategoryCount = counts.second
		}
		viewModel.categories.observe(viewLifecycleOwner, pagerAdapter)
		viewModel.categories.observe(viewLifecycleOwner) { items ->
			categoryItems = items
			selectedCategoryIndex = selectedCategoryIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
		}
		viewModel.isEmpty.observe(viewLifecycleOwner, ::onEmptyStateChanged)
		addMenuProvider(FavouritesContainerMenuProvider(router))
		viewModel.onActionDone.observeEvent(viewLifecycleOwner, ReversibleActionObserver(binding.pager))
	}

	override fun onDestroyView() {
		actionModeDelegate.removeListener(this)
		pagerCallback?.let { viewBinding?.pager?.unregisterOnPageChangeCallback(it) }
		pagerCallback = null
		super.onDestroyView()
	}

	override fun onApplyWindowInsets(v: View, insets: WindowInsetsCompat): WindowInsetsCompat = insets

	override fun onActionModeStarted(mode: ActionMode) {
		viewBinding?.run {
			pager.isUserInputEnabled = false
			categoryTabsEnabled = false
		}
	}

	override fun onActionModeFinished(mode: ActionMode) {
		viewBinding?.run {
			pager.isUserInputEnabled = true
			categoryTabsEnabled = true
		}
	}

	override fun onInflate(stub: ViewStub?, inflated: View) {
		val stubBinding = ItemEmptyStateBinding.bind(inflated)
		stubBinding.composeView.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
		val isMoonlight = settings.uiInterface == UiInterface.MOONLIGHT
		stubBinding.composeView.setContent {
			ComposeEmptyState(
				item = EmptyState(
					icon = R.drawable.ic_empty_favourites,
					textPrimary = if (isMoonlight) R.string.moonlight_library_empty_title else R.string.text_empty_holder_primary,
					textSecondary = if (isMoonlight) R.string.moonlight_library_empty_summary else R.string.empty_favourite_categories,
					actionStringRes = if (isMoonlight) R.string.moonlight_library_manage else R.string.manage,
				),
			) {
				router.openFavoriteCategories()
			}
		}
	}

	override fun onClick(v: View) {
		when (v.id) {
			R.id.button_retry -> router.openFavoriteCategories()
		}
	}

	private fun onEmptyStateChanged(isEmpty: Boolean) {
		viewBinding?.run {
			pager.isGone = isEmpty
			if (isMoonlightLibrary) composeCategoryTabs.isGone = isEmpty else tabs.isGone = isEmpty
			stubEmpty.isVisible = isEmpty
		}
	}

	private fun confirmDeleteCategory(categoryId: Long) {
		MaterialAlertDialogBuilder(requireContext())
			.setTitle(R.string.remove_category)
			.setMessage(R.string.categories_delete_confirm)
			.setNegativeButton(android.R.string.cancel, null)
			.setPositiveButton(R.string.remove) { _, _ -> viewModel.deleteCategory(categoryId) }
			.show()
	}

	private fun findCurrentFragment(): Fragment? {
		return childFragmentManager.findCurrentPagerFragment(
			viewBinding?.pager ?: return null,
		)
	}
}
