package io.github.landwarderer.futon.moonlight.ui

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import dagger.hilt.android.AndroidEntryPoint
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.core.nav.router
import io.github.landwarderer.futon.main.ui.MainActivity
import io.github.landwarderer.futon.main.ui.MainViewModel
import kotlinx.coroutines.launch

/**
 * First Moonlight dashboard slice. It reuses the main ViewModel and existing
 * destinations instead of duplicating history or reader business logic.
 */
@AndroidEntryPoint
class MoonlightHomeFragment : Fragment(R.layout.fragment_moonlight_home) {

        private val mainViewModel by activityViewModels<MainViewModel>()

        override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
                super.onViewCreated(view, savedInstanceState)

                val continueCard = view.findViewById<View>(R.id.card_continue_reading)
                continueCard.setOnClickListener {
                        mainViewModel.openLastReader()
                }

                viewLifecycleOwner.lifecycleScope.launch {
                        viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                                mainViewModel.isResumeEnabled.collect { isEnabled ->
                                        continueCard.isVisible = isEnabled
                                }
                        }
                }

                view.findViewById<View>(R.id.card_explore).setOnClickListener {
                        (activity as? MainActivity)?.selectMoonlightDestination(R.id.nav_explore)
                }
                view.findViewById<View>(R.id.card_favourites).setOnClickListener {
                        (activity as? MainActivity)?.selectMoonlightDestination(R.id.nav_favorites)
                }
                view.findViewById<View>(R.id.card_history).setOnClickListener {
                        (activity as? MainActivity)?.selectMoonlightDestination(R.id.nav_history)
                }
                view.findViewById<View>(R.id.card_bookmarks).setOnClickListener {
                        router.openBookmarks()
                }
                view.findViewById<View>(R.id.card_downloads).setOnClickListener {
                        router.openDownloads()
                }
        }
}
