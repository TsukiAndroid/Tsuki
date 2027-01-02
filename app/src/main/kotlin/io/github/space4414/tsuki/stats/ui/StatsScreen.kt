package io.github.space4414.tsuki.stats.ui

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import io.github.space4414.tsuki.R
import io.github.space4414.tsuki.core.model.FavouriteCategory
import io.github.space4414.tsuki.core.util.FutonColors
import io.github.space4414.tsuki.stats.domain.StatsPeriod
import io.github.space4414.tsuki.stats.domain.StatsRecord
import io.github.space4414.tsuki.stats.ui.views.PieChartView
import org.koitharu.kotatsu.parsers.model.Manga

@Composable
internal fun StatsScreen(
    records: List<StatsRecord>,
    categories: List<FavouriteCategory>,
    selectedCategories: Set<Long>,
    period: StatsPeriod,
    onPeriodSelected: (StatsPeriod) -> Unit,
    onCategoryChanged: (FavouriteCategory, Boolean) -> Unit,
    onMangaClick: (Manga) -> Unit,
) {
    var periodMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilterChip(
                    selected = true,
                    onClick = { periodMenu = true },
                    label = { Text(stringResource(period.titleResId)) },
                )
                DropdownMenu(expanded = periodMenu, onDismissRequest = { periodMenu = false }) {
                    StatsPeriod.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(stringResource(option.titleResId)) },
                            onClick = { onPeriodSelected(option); periodMenu = false },
                            trailingIcon = if (option == period) ({
                                Text("✓", color = MaterialTheme.colorScheme.primary)
                            }) else null,
                        )
                    }
                }
            }
        }
        if (categories.isNotEmpty()) {
            item {
                androidx.compose.foundation.lazy.LazyRow(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(categories, key = { it.id }) { category ->
                        FilterChip(
                            selected = category.id in selectedCategories,
                            onClick = { onCategoryChanged(category, category.id !in selectedCategories) },
                            label = { Text(category.title) },
                        )
                    }
                }
            }
        }
        if (records.isNotEmpty()) {
            item {
                AndroidView(
                    factory = { ctx ->
                        PieChartView(ctx).apply {
                            onSegmentClickListener = object : PieChartView.OnSegmentClickListener {
                                override fun onSegmentClick(view: PieChartView, segment: PieChartView.Segment) {
                                    (segment.tag as? Manga)?.let(onMangaClick)
                                }
                            }
                        }
                    },
                    update = { chart ->
                        val total = records.sumOf { it.duration }.coerceAtLeast(1L)
                        chart.setData(records.map { record ->
                            PieChartView.Segment(
                                value = (record.duration / 1000).toInt(),
                                label = record.manga?.title ?: context.getString(R.string.other_manga),
                                percent = (record.duration.toDouble() / total).toFloat(),
                                color = FutonColors.ofManga(context, record.manga),
                                tag = record.manga,
                            )
                        })
                    },
                    modifier = Modifier.fillMaxWidth().height(260.dp).padding(horizontal = 24.dp),
                )
            }
            items(records, key = { it.manga?.id ?: "other" }) { record ->
                StatsRecordCard(record, context) { record.manga?.let(onMangaClick) }
            }
        } else {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("◷", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
                        Text(stringResource(R.string.text_empty_holder_primary), fontWeight = FontWeight.SemiBold)
                        Text(
                            stringResource(R.string.empty_stats_text),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun StatsRecordCard(record: StatsRecord, context: Context, onClick: () -> Unit) {
    val clickable = record.manga != null
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            .then(if (clickable) Modifier.clickable(onClick = onClick) else Modifier),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            androidx.compose.foundation.layout.Box(
                Modifier.size(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                androidx.compose.foundation.layout.Box(
                    Modifier.size(10.dp).then(
                        Modifier.padding(0.dp)
                    ).background(Color(FutonColors.ofManga(context, record.manga)), MaterialTheme.shapes.small)
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    record.manga?.title ?: stringResource(R.string.other_manga),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    record.time.format(context.resources),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (clickable) Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
