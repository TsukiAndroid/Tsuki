package io.github.space4414.tsuki.tracker.domain

import io.github.space4414.tsuki.core.prefs.AppSettings
import io.github.space4414.tsuki.favourites.domain.FavouritesRepository
import io.github.space4414.tsuki.list.domain.ListFilterOption
import io.github.space4414.tsuki.list.domain.MangaListQuickFilter
import javax.inject.Inject

class UpdatesListQuickFilter @Inject constructor(
	private val favouritesRepository: FavouritesRepository,
	settings: AppSettings,
) : MangaListQuickFilter(settings) {

	override suspend fun getAvailableFilterOptions(): List<ListFilterOption> =
		favouritesRepository.getMostUpdatedCategories(
			limit = 4,
		).map {
			ListFilterOption.Favorite(it)
		}
}
