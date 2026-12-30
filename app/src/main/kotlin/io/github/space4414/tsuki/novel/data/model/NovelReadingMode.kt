package io.github.space4414.tsuki.novel.data.model

import androidx.annotation.StringRes
import io.github.space4414.tsuki.R

enum class NovelReadingMode(
	@StringRes val titleRes: Int,
) {
	CONTINUOUS_SCROLL(R.string.novel_scroll_continuous),
	PAGED(R.string.novel_scroll_paged),
}
