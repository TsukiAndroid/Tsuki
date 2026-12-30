package io.github.space4414.tsuki.favourites.ui

import android.os.Bundle
import io.github.space4414.tsuki.core.nav.AppRouter
import io.github.space4414.tsuki.core.ui.FragmentContainerActivity
import io.github.space4414.tsuki.favourites.ui.list.FavouritesListFragment

class FavouritesActivity : FragmentContainerActivity(FavouritesListFragment::class.java) {

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		val categoryTitle = intent.getStringExtra(AppRouter.KEY_TITLE)
		if (categoryTitle != null) {
			title = categoryTitle
		}
	}
}
