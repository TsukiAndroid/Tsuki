package io.github.space4414.tsuki.stats.ui.sheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import io.github.space4414.tsuki.core.nav.router
import io.github.space4414.tsuki.core.ui.sheet.BaseAdaptiveSheet
import io.github.space4414.tsuki.core.util.FutonColors
import io.github.space4414.tsuki.core.util.ext.consume
import io.github.space4414.tsuki.databinding.SheetStatsMangaBinding
import org.koitharu.kotatsu.parsers.util.format

@AndroidEntryPoint
class MangaStatsSheet : BaseAdaptiveSheet<SheetStatsMangaBinding>() {

    private val viewModel: MangaStatsViewModel by viewModels()

    override fun onCreateViewBinding(inflater: LayoutInflater, container: ViewGroup?): SheetStatsMangaBinding {
        return SheetStatsMangaBinding.inflate(inflater, container, false)
    }

    override fun onViewBindingCreated(binding: SheetStatsMangaBinding, savedInstanceState: Bundle?) {
        super.onViewBindingCreated(binding, savedInstanceState)
        binding.composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed,
        )
        binding.composeView.setContent {
            val stats by viewModel.stats.collectAsState()
            val startDate by viewModel.startDate.collectAsState()
            val totalPages by viewModel.totalPagesRead.collectAsState()
            MangaStatsScreen(
                title = viewModel.manga.title,
                dailyPages = List(stats.size) { stats[it] },
                startDate = startDate?.format(binding.root.context)?.toString(),
                totalPages = getString(io.github.space4414.tsuki.R.string.pages_read_s, totalPages.format()),
                barColor = Color(FutonColors.ofManga(binding.root.context, viewModel.manga)),
                onOpenDetails = { router.openDetails(viewModel.manga) },
            )
        }
    }

    override fun onApplyWindowInsets(v: View, insets: WindowInsetsCompat): WindowInsetsCompat {
        val typeMask = WindowInsetsCompat.Type.systemBars()
        viewBinding?.composeView?.updatePadding(
            bottom = insets.getInsets(typeMask).bottom,
        )
        return insets.consume(v, typeMask, bottom = true)
    }
}
