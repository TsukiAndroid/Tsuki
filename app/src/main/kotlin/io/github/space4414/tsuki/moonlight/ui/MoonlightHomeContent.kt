package io.github.space4414.tsuki.moonlight.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import io.github.space4414.tsuki.R
import io.github.space4414.tsuki.image.ui.CoverImageView
import org.koitharu.kotatsu.parsers.model.Manga

/** Compose quick actions for the Moonlight dashboard. Navigation remains owned by the Fragment. */
@Composable
internal fun MoonlightHomeQuickActions(
    onProfile: () -> Unit,
    onUpdates: () -> Unit,
    onBookmarks: () -> Unit,
    onDownloads: () -> Unit,
    onHistory: () -> Unit,
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 0.dp, end = 8.dp, bottom = 22.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { AssistChip(onClick = onProfile, label = { Text(stringResource(R.string.profile_chip)) }, leadingIcon = { Text("✦") }) }
        item { AssistChip(onClick = onUpdates, label = { Text(stringResource(R.string.updates)) }, leadingIcon = { Text("↻") }) }
        item { AssistChip(onClick = onBookmarks, label = { Text(stringResource(R.string.bookmarks)) }, leadingIcon = { Text("▣") }) }
        item { AssistChip(onClick = onDownloads, label = { Text(stringResource(R.string.downloads)) }, leadingIcon = { Text("↓") }) }
        item { AssistChip(onClick = onHistory, label = { Text(stringResource(R.string.history)) }, leadingIcon = { Text("◷") }) }
    }
}

/** Recent manga shelf rendered with Compose while reusing Tsuki's established cover loader. */
@Composable
internal fun MoonlightRecentMangaShelf(
    manga: List<Manga>,
    compact: Boolean,
    onMangaClick: (Manga) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 22.dp)) {
        MoonlightSectionHeader(titleRes = R.string.home_recent_manga)
        LazyRow(
            contentPadding = PaddingValues(end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(manga, key = { it.id }) { item ->
                val cardWidth = if (compact) 104.dp else 118.dp
                val coverHeight = if (compact) 148.dp else 172.dp
                Column(
                    modifier = Modifier
                        .width(cardWidth)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onMangaClick(item) },
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    ) {
                        Box(modifier = Modifier.width(cardWidth).height(coverHeight)) {
                            AndroidView(
                                modifier = Modifier.matchParentSize(),
                                factory = { context -> CoverImageView(context) },
                                update = { it.setImageAsync(item.coverUrl, item) },
                            )
                        }
                    }
                    Text(
                        text = item.title,
                        modifier = Modifier.padding(horizontal = 2.dp),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}


/** Updates, recommendations and library shelves share one Compose card implementation. */
@Composable
internal fun MoonlightMangaShelf(
    titleRes: Int,
    items: List<ShelfItem>,
    onAction: (() -> Unit)? = null,
    onMangaClick: (Manga) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
        MoonlightSectionHeader(titleRes = titleRes, onAction = onAction)
        LazyRow(
            contentPadding = PaddingValues(end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(items, key = { it.manga.id }) { shelfItem ->
                val manga = shelfItem.manga
                Column(
                    modifier = Modifier
                        .width(118.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onMangaClick(manga) },
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    ) {
                        Box(modifier = Modifier.width(118.dp).height(172.dp)) {
                            AndroidView(
                                modifier = Modifier.matchParentSize(),
                                factory = { context -> CoverImageView(context) },
                                update = { it.setImageAsync(manga.coverUrl, manga) },
                            )
                            shelfItem.badge?.let { badge ->
                                Surface(
                                    modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                ) {
                                    Text(
                                        text = badge,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = manga.title,
                        modifier = Modifier.padding(horizontal = 2.dp),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    shelfItem.subtitle?.takeIf(String::isNotBlank)?.let { subtitle ->
                        Text(
                            text = subtitle,
                            modifier = Modifier.padding(horizontal = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
