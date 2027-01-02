package io.github.space4414.tsuki.list.ui.adapter

import androidx.compose.ui.platform.ViewCompositionStrategy
import com.hannesdorfmann.adapterdelegates4.dsl.adapterDelegateViewBinding
import io.github.space4414.tsuki.databinding.ItemEmptyStateBinding
import io.github.space4414.tsuki.list.ui.model.EmptyState
import io.github.space4414.tsuki.list.ui.model.ListModel

fun emptyStateListAD(
    listener: ListStateHolderListener?,
) = adapterDelegateViewBinding<EmptyState, ListModel, ItemEmptyStateBinding>(
    { inflater, parent -> ItemEmptyStateBinding.inflate(inflater, parent, false) },
) {
    binding.composeView.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)

    bind {
        binding.composeView.setContent {
            ComposeEmptyState(item) {
                listener?.onEmptyActionClick()
            }
        }
    }
}
