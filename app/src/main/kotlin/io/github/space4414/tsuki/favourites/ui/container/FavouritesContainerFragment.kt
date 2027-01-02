package io.github.space4414.tsuki.favourites.ui.container

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewStub
import androidx.appcompat.view.ActionMode
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint
import io.github.space4414.tsuki.R
import io.github.space4414.tsuki.core.nav.router
import io.github.space4414.tsuki.core.prefs.AppSettings
import io.github.space4414.tsuki.core.prefs.UiInterface
import io.github.space4414.tsuki.core.ui.BaseFragment
import io.github.space4414.tsuki.core.ui.util.ActionModeListener
import io.github.space4414.tsuki.core.ui.util.RecyclerViewOwner
import io.github.space4414.tsuki.core.ui.util.ReversibleActionObserver
import io.github.space4414.tsuki.core.util.ext.addMenuProvider
import io.github.space4414.tsuki.core.util.ext.findCurrentPagerFragment
import io.github.space4414.tsuki.core.util.ext.observe
import io.github.space4414.tsuki.core.util.ext.observeEvent
import io.github.space4414.tsuki.core.util.ext.recyclerView
import io.github.space4414.tsuki.core.util.ext.setTabsEnabled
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
		binding.moonlightLibraryHeader.isVisible = settings.uiInterface == UiInterface.MOONLIGHT
		val pagerAdapter = FavouritesContainerAdapter(this)
		binding.pager.adapter = pagerAdapter
		binding.pager.offscreenPageLimit = 1
		binding.pager.recyclerView?.isNestedScrollingEnabled = false
		TabLayoutMediator(
			binding.tabs,
			binding.pager,
			FavouritesTabConfigurationStrategy(pagerAdapter, viewModel, router, settings.uiInterface == UiInterface.MOONLIGHT),
		).attach()
		binding.stubEmpty.setOnInflateListener(this)
		actionModeDelegate.addListener(this)
		binding.buttonManageLibrary.setOnClickListener { router.openFavoriteCategories() }
		viewModel.libraryCounts.observe(viewLifecycleOwner) { counts ->
			viewBinding?.textLibrarySummary?.text = getString(
				R.string.moonlight_library_summary,
				counts.first,
				counts.second,
			)
		}
		viewModel.categories.observe(viewLifecycleOwner, pagerAdapter)
		viewModel.isEmpty.observe(viewLifecycleOwner, ::onEmptyStateChanged)
		addMenuProvider(FavouritesContainerMenuProvider(router))
		viewModel.onActionDone.observeEvent(viewLifecycleOwner, ReversibleActionObserver(binding.pager))
	}

	override fun onDestroyView() {
		actionModeDelegate.removeListener(this)
		super.onDestroyView()
	}

	override fun onApplyWindowInsets(v: View, insets: WindowInsetsCompat): WindowInsetsCompat = insets

	override fun onActionModeStarted(mode: ActionMode) {
		viewBinding?.run {
			pager.isUserInputEnabled = false
			tabs.setTabsEnabled(false)
		}
	}

	override fun onActionModeFinished(mode: ActionMode) {
		viewBinding?.run {
			pager.isUserInputEnabled = true
			tabs.setTabsEnabled(true)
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
			tabs.isGone = isEmpty
			stubEmpty.isVisible = isEmpty
		}
	}

	private fun findCurrentFragment(): Fragment? {
		return childFragmentManager.findCurrentPagerFragment(
			viewBinding?.pager ?: return null,
		)
	}
}
