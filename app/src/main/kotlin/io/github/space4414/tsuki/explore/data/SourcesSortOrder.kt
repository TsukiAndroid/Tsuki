package io.github.space4414.tsuki.explore.data

import androidx.annotation.StringRes
import io.github.space4414.tsuki.R

enum class SourcesSortOrder(
	@StringRes val titleResId: Int,
) {
	ALPHABETIC(R.string.by_name),
	POPULARITY(R.string.popular),
	MANUAL(R.string.manual),
	LAST_USED(R.string.last_used),
}
