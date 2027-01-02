package io.github.space4414.tsuki.scrobbling.common.ui.config.adapter

import androidx.compose.ui.platform.ViewCompositionStrategy
import com.hannesdorfmann.adapterdelegates4.dsl.adapterDelegateViewBinding
import io.github.space4414.tsuki.R
import io.github.space4414.tsuki.databinding.ItemHeaderBinding
import io.github.space4414.tsuki.list.ui.adapter.ComposeListHeader
import io.github.space4414.tsuki.list.ui.model.ListHeader
import io.github.space4414.tsuki.list.ui.model.ListModel
import io.github.space4414.tsuki.scrobbling.common.domain.model.ScrobblingStatus

fun scrobblingHeaderAD() = adapterDelegateViewBinding<ScrobblingStatus, ListModel, ItemHeaderBinding>(
	{ inflater, parent -> ItemHeaderBinding.inflate(inflater, parent, false) },
) {
	binding.composeView.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
	val strings = context.resources.getStringArray(R.array.scrobbling_statuses)

	bind {
		val title = strings.getOrNull(item.ordinal).orEmpty()
		binding.composeView.setContent {
			ComposeListHeader(ListHeader(title), onClick = null)
		}
	}
}
