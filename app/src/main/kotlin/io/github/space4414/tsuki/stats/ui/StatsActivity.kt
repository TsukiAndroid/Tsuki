package io.github.space4414.tsuki.stats.ui

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.graphics.Insets
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import io.github.space4414.tsuki.R
import io.github.space4414.tsuki.core.nav.router
import io.github.space4414.tsuki.core.ui.BaseActivity
import io.github.space4414.tsuki.compose.theme.TsukiComposeTheme
import io.github.space4414.tsuki.databinding.ActivityStatsBinding
import io.github.space4414.tsuki.moonlog.ui.MoonlogActivity
import kotlinx.coroutines.launch
import org.koitharu.kotatsu.parsers.model.Manga

@AndroidEntryPoint
class StatsActivity : BaseActivity<ActivityStatsBinding>() {

    private val viewModel: StatsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(ActivityStatsBinding.inflate(layoutInflater))
        setDisplayHomeAsUp(isEnabled = true, showUpAsClose = false)

        viewBinding.composeView.setContent {
            val records by viewModel.readingStats.collectAsState()
            val categories by viewModel.favoriteCategories.collectAsState(initial = emptyList())
            val selectedCategories by viewModel.selectedCategories.collectAsState()
            val period by viewModel.period.collectAsState()
            TsukiComposeTheme {
                StatsScreen(
                    records = records,
                    categories = categories,
                    selectedCategories = selectedCategories,
                    period = period,
                    onPeriodSelected = { viewModel.period.value = it },
                    onCategoryChanged = viewModel::setCategoryChecked,
                    onMangaClick = ::openMangaStats,
                )
            }
        }

        viewModel.isLoading.observe(this) {
            viewBinding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
        }
    }

    override fun onApplyWindowInsets(v: View, insets: WindowInsetsCompat): WindowInsetsCompat {
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        viewBinding.appbar.updatePadding(left = bars.left, top = bars.top, right = bars.right)
        viewBinding.composeView.updatePadding(
            left = bars.left,
            right = bars.right,
            bottom = bars.bottom,
        )
        return WindowInsetsCompat.Builder(insets)
            .setInsets(WindowInsetsCompat.Type.systemBars(), Insets.NONE)
            .build()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.opt_stats, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_moonlog -> {
                startActivity(Intent(this, MoonlogActivity::class.java))
                true
            }
            R.id.action_clear -> {
                showClearConfirmDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun openMangaStats(manga: Manga) {
        router.showStatisticSheet(manga)
    }

    private fun showClearConfirmDialog() {
        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setMessage(R.string.clear_stats_confirm)
            .setTitle(R.string.clear_stats)
            .setIcon(R.drawable.ic_delete_all)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.clear) { _, _ ->
                viewModel.clearStats()
                Snackbar.make(viewBinding.composeView, R.string.stats_cleared, Snackbar.LENGTH_LONG).show()
            }
            .show()
    }
}
