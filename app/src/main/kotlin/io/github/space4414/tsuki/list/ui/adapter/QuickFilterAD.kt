package io.github.space4414.tsuki.list.ui.adapter

import com.hannesdorfmann.adapterdelegates4.dsl.adapterDelegateViewBinding
import io.github.space4414.tsuki.core.ui.widgets.ChipsView
import io.github.landwarderer.futon.databinding.ItemQuickFilterBinding
import io.github.space4414.tsuki.list.domain.ListFilterOption
import io.github.space4414.tsuki.list.ui.model.ListModel
import io.github.space4414.tsuki.list.ui.model.QuickFilter

fun quickFilterAD(
	listener: QuickFilterClickListener,
) = adapterDelegateViewBinding<QuickFilter, ListModel, ItemQuickFilterBinding>(
	{ layoutInflater, parent -> ItemQuickFilterBinding.inflate(layoutInflater, parent, false) }
) {

	binding.chipsTags.onChipClickListener = ChipsView.OnChipClickListener { chip, data ->
		if (data is ListFilterOption) {
			listener.onFilterOptionClick(data)
		}
	}

	bind {
		binding.chipsTags.setChips(item.items)
		binding.chipsTags.applyQuickFilterAppearance()
	}
}
