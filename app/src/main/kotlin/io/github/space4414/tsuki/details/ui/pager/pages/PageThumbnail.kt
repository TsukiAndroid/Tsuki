package io.github.space4414.tsuki.details.ui.pager.pages

import io.github.space4414.tsuki.list.ui.model.ListModel
import io.github.space4414.tsuki.reader.ui.pager.ReaderPage

data class PageThumbnail(
	val isCurrent: Boolean,
	val page: ReaderPage,
) : ListModel {

	val number
		get() = page.index + 1

	override fun areItemsTheSame(other: ListModel): Boolean {
		return other is PageThumbnail && page == other.page
	}
}
