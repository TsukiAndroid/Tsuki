package io.github.space4414.tsuki.explore.ui.adapter

import android.view.View
import io.github.space4414.tsuki.list.ui.adapter.ListHeaderClickListener
import io.github.space4414.tsuki.list.ui.adapter.ListStateHolderListener

interface ExploreListEventListener : ListStateHolderListener, View.OnClickListener, ListHeaderClickListener
