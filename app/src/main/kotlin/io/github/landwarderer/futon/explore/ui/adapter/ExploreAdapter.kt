package io.github.landwarderer.futon.explore.ui.adapter

import io.github.landwarderer.futon.core.ui.BaseListAdapter
import io.github.landwarderer.futon.core.ui.list.OnListItemClickListener
import io.github.landwarderer.futon.explore.ui.model.MangaSourceItem
import io.github.landwarderer.futon.list.ui.adapter.ListItemType
import io.github.landwarderer.futon.list.ui.adapter.emptyHintAD
import io.github.landwarderer.futon.list.ui.adapter.listHeaderAD
import io.github.landwarderer.futon.list.ui.adapter.loadingStateAD
import io.github.landwarderer.futon.list.ui.model.ListModel
import org.koitharu.kotatsu.parsers.model.Manga

class ExploreAdapter(
        listener: ExploreListEventListener,
        clickListener: OnListItemClickListener<MangaSourceItem>,
        mangaClickListener: OnListItemClickListener<Manga>,
        isGlassyButtons: Boolean = false,
        isThemeAdaptiveButtons: Boolean = false,
        isThemeAdaptiveButtonContent: Boolean = false,
        isTransparentButtons: Boolean = false,
        isMoonlight: Boolean = false,
) : BaseListAdapter<ListModel>() {

        init {
                if (isMoonlight) {
                        addDelegate(ListItemType.EXPLORE_BUTTONS, moonlightExploreButtonsAD(listener, isGlassyButtons, isThemeAdaptiveButtons, isThemeAdaptiveButtonContent, isTransparentButtons))
                } else {
                        addDelegate(ListItemType.EXPLORE_BUTTONS, exploreButtonsAD(listener, isGlassyButtons, isThemeAdaptiveButtons, isThemeAdaptiveButtonContent, isTransparentButtons))
                }
                addDelegate(
                        ListItemType.EXPLORE_SUGGESTION,
                        exploreRecommendationItemAD(mangaClickListener, isMoonlight),
                )
                addDelegate(ListItemType.HEADER, listHeaderAD(listener))
                if (isMoonlight) {
                        addDelegate(ListItemType.EXPLORE_SOURCE_LIST, moonlightExploreSourceListItemAD(clickListener))
                        addDelegate(ListItemType.EXPLORE_SOURCE_GRID, moonlightExploreSourceGridItemAD(clickListener))
                        addDelegate(ListItemType.INFO, moonlightExploreSourceGroupAD(listener))
                } else {
                        addDelegate(ListItemType.EXPLORE_SOURCE_LIST, exploreSourceListItemAD(clickListener))
                        addDelegate(ListItemType.EXPLORE_SOURCE_GRID, exploreSourceGridItemAD(clickListener))
                }
                addDelegate(ListItemType.HINT_EMPTY, emptyHintAD(listener))
                addDelegate(ListItemType.STATE_LOADING, loadingStateAD())
        }
}
