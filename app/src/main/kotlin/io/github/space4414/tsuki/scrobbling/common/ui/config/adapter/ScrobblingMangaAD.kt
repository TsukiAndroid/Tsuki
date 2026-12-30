package io.github.space4414.tsuki.scrobbling.common.ui.config.adapter

import com.hannesdorfmann.adapterdelegates4.dsl.adapterDelegateViewBinding
import io.github.space4414.tsuki.core.ui.list.AdapterDelegateClickListenerAdapter
import io.github.space4414.tsuki.core.ui.list.OnListItemClickListener
import io.github.landwarderer.futon.databinding.ItemScrobblingMangaBinding
import io.github.space4414.tsuki.list.ui.model.ListModel
import io.github.space4414.tsuki.scrobbling.common.domain.model.ScrobblingInfo

fun scrobblingMangaAD(
	clickListener: OnListItemClickListener<ScrobblingInfo>,
) = adapterDelegateViewBinding<ScrobblingInfo, ListModel, ItemScrobblingMangaBinding>(
	{ layoutInflater, parent -> ItemScrobblingMangaBinding.inflate(layoutInflater, parent, false) },
) {

	AdapterDelegateClickListenerAdapter(this, clickListener).attach(itemView)

	bind {
		binding.imageViewCover.setImageAsync(item.coverUrl, null)
		binding.textViewTitle.text = item.title
		binding.ratingBar.rating = item.rating * binding.ratingBar.numStars
	}
}
