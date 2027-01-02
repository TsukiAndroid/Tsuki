package io.github.space4414.tsuki.list.ui.adapter

import androidx.compose.ui.platform.ViewCompositionStrategy
import com.hannesdorfmann.adapterdelegates4.dsl.adapterDelegateViewBinding
import io.github.space4414.tsuki.databinding.ItemHeaderBinding
import io.github.space4414.tsuki.list.ui.model.ListHeader
import io.github.space4414.tsuki.list.ui.model.ListModel

fun listHeaderAD(
    listener: ListHeaderClickListener?,
) = adapterDelegateViewBinding<ListHeader, ListModel, ItemHeaderBinding>(
    { inflater, parent -> ItemHeaderBinding.inflate(inflater, parent, false) },
) {
    binding.composeView.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)

    bind {
        binding.composeView.setContent {
            ComposeListHeader(item) {
                listener?.onListHeaderClick(item, binding.root)
            }
        }
    }
}
