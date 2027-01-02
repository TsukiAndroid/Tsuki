package io.github.space4414.tsuki.announcements.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.space4414.tsuki.R
import io.github.space4414.tsuki.announcements.data.Announcement

@Composable
internal fun AnnouncementsScreen(
    announcements: List<Announcement>,
    refreshIntervalMinutes: Int,
    onRefreshIntervalChanged: (Int) -> Unit,
    onOpenLink: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().nestedScroll(rememberNestedScrollInteropConnection()),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            RefreshFrequencyCard(
                refreshIntervalMinutes = refreshIntervalMinutes,
                onRefreshIntervalChanged = onRefreshIntervalChanged,
            )
        }
        if (announcements.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.announcements_empty_state),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(announcements) { announcement ->
                AnnouncementCard(announcement, onOpenLink)
            }
        }
    }
}

@Composable
private fun RefreshFrequencyCard(
    refreshIntervalMinutes: Int,
    onRefreshIntervalChanged: (Int) -> Unit,
) {
    var interval by remember(refreshIntervalMinutes) {
        mutableFloatStateOf(refreshIntervalMinutes.toFloat())
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.announcements_check_frequency),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(R.string.announcements_check_frequency_summary),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val minutes = interval.toInt().coerceAtLeast(1)
            val frequency = when {
                minutes < 60 -> stringResource(R.string.announcements_frequency_minutes, minutes)
                minutes % 60 == 0 -> stringResource(R.string.announcements_frequency_hours, minutes / 60)
                else -> stringResource(
                    R.string.announcements_frequency_hours_minutes,
                    minutes / 60,
                    minutes % 60,
                )
            }
            Text(
                text = frequency,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Slider(
                value = interval,
                onValueChange = { interval = it },
                onValueChangeFinished = { onRefreshIntervalChanged(interval.toInt().coerceAtLeast(1)) },
                valueRange = 1f..AnnouncementRefreshLimit.maxMinutes.toFloat(),
            )
        }
    }
}

@Composable
private fun AnnouncementCard(
    announcement: Announcement,
    onOpenLink: (String) -> Unit,
) {
    val link = announcement.url?.takeIf { url ->
        runCatching { android.net.Uri.parse(url).scheme == "https" }.getOrDefault(false)
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (link != null) Modifier.clickable { onOpenLink(link) } else Modifier),
        shape = MaterialTheme.shapes.extraLarge,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Text(
                text = announcement.category.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = announcement.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = announcement.body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (announcement.publishedAt.isNotBlank()) {
                Text(
                    text = announcement.publishedAt.take(10),
                    modifier = Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private object AnnouncementRefreshLimit {
    val maxMinutes: Int = io.github.space4414.tsuki.announcements.data.AnnouncementRepository.MAX_REFRESH_INTERVAL_MINUTES
}
