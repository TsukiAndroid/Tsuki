package io.github.space4414.tsuki.novel.ui.reader

import android.webkit.JavascriptInterface
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NovelReaderBridge(
	private val scope: CoroutineScope,
	private val onScroll: (percent: Float) -> Unit,
	private val onChapterProgressChanged: (chapterIndex: Int, percent: Float) -> Unit,
	private val onNearBottomReached: () -> Unit,
	private val onCenterTapped: () -> Unit,
	private val onPageChange: (currentPage: Int, totalPages: Int) -> Unit,
) {

	@JavascriptInterface
	fun onScrollProgress(percent: Float) {
		if (!percent.isFinite() || percent !in 0f..1f) return
		scope.launch(Dispatchers.Main) {
			onScroll(percent)
		}
	}

	@JavascriptInterface
	fun onChapterProgress(chapterIndex: Int, percent: Float) {
		if (chapterIndex !in 0..100_000 || !percent.isFinite() || percent !in 0f..1f) return
		scope.launch(Dispatchers.Main) {
			onChapterProgressChanged(chapterIndex, percent)
		}
	}

	@JavascriptInterface
	fun onNearBottom() {
		scope.launch(Dispatchers.Main) {
			onNearBottomReached()
		}
	}

	@JavascriptInterface
	fun onCenterTap() {
		scope.launch(Dispatchers.Main) {
			onCenterTapped()
		}
	}

	@JavascriptInterface
	fun onPageChanged(currentPage: Int, totalPages: Int) {
		if (totalPages !in 1..100_000 || currentPage !in 1..totalPages) return
		scope.launch(Dispatchers.Main) {
			onPageChange(currentPage, totalPages)
		}
	}

}
