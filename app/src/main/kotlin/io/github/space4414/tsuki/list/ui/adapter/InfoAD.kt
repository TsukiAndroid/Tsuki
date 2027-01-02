package io.github.space4414.tsuki.list.ui.adapter

import androidx.compose.ui.platform.ViewCompositionStrategy
import com.hannesdorfmann.adapterdelegates4.dsl.adapterDelegateViewBinding
import io.github.space4414.tsuki.databinding.ItemInfoBinding
import io.github.space4414.tsuki.list.ui.model.InfoModel
import io.github.space4414.tsuki.list.ui.model.ListModel

fun infoAD() = adapterDelegateViewBinding<InfoModel, ListModel, ItemInfoBinding>(
    { layoutInflater, parent -> ItemInfoBinding.inflate(layoutInflater, parent, false) },
) {
    binding.composeView.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)

    bind {
        binding.composeView.setContent {
            ComposeInfoCard(item)
        }
    }
}
