package io.github.space4414.tsuki.bookmarks.ui.adapter

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import io.github.space4414.tsuki.bookmarks.domain.Bookmark
import io.github.space4414.tsuki.compose.theme.TsukiComposeTheme
import io.github.space4414.tsuki.image.ui.CoverImageView
import io.github.space4414.tsuki.image.ui.setImageAsync

@Composable
internal fun BookmarkCard(item: Bookmark) {
    val context = LocalContext.current
    TsukiComposeTheme {
        Card(
            modifier = Modifier
                .fillMaxSize()
                .aspectRatio(0.68f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Box(Modifier.fillMaxSize()) {
                AndroidView(
                    factory = { CoverImageView(it) },
                    update = { it.setImageAsync(item) },
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
                )
                CircularProgressIndicator(
                    progress = { item.percent.coerceIn(0f, 1f) },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    strokeWidth = 3.dp,
                )
            }
        }
    }
}
