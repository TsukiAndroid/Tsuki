package io.github.space4414.tsuki.list.ui.adapter

import com.hannesdorfmann.adapterdelegates4.dsl.adapterDelegate
import io.github.space4414.tsuki.R
import io.github.space4414.tsuki.list.ui.model.ListModel
import io.github.space4414.tsuki.list.ui.model.LoadingFooter

fun loadingFooterAD() = adapterDelegate<LoadingFooter, ListModel>(R.layout.item_loading_footer) {
}