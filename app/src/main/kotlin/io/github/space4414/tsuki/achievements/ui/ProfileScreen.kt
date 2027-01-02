package io.github.space4414.tsuki.achievements.ui

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.space4414.tsuki.R
import io.github.space4414.tsuki.achievements.domain.AchievementCategory
import io.github.space4414.tsuki.achievements.domain.AchievementProgress
import java.util.Locale
import kotlin.math.roundToInt

@Composable
internal fun ProfileScreen(
    state: ProfileState,
    onEditName: (String) -> Unit,
    onChangePhoto: () -> Unit,
) {
    val grouped = state.snapshot.items.groupBy { it.achievement.category }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ProfileHeader(state, onEditName, onChangePhoto, Modifier.padding(horizontal = 16.dp, vertical = 12.dp))
        }
        AchievementCategory.entries.forEach { category ->
            val achievements = grouped[category].orEmpty().sortedWith(
                compareByDescending<AchievementProgress> { it.isUnlocked }
                    .thenBy { it.achievement.isHidden && !it.isUnlocked }
                    .thenByDescending { if (it.isUnlocked) 0f else it.fraction },
            )
            if (achievements.isNotEmpty()) {
                item(key = "category-${category.name}") {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(stringResource(category.titleRes), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            stringResource(R.string.profile_section_count, achievements.count { it.isUnlocked }, achievements.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(achievements, key = { it.achievement.id }) { progress ->
                    AchievementCard(progress, Modifier.padding(horizontal = 16.dp))
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun ProfileHeader(
    state: ProfileState,
    onEditName: (String) -> Unit,
    onChangePhoto: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val level = state.snapshot.level
    val stats = state.snapshot.stats
    val rankTitles = listOf(
        R.string.profile_rank_0, R.string.profile_rank_1, R.string.profile_rank_2,
        R.string.profile_rank_3, R.string.profile_rank_4, R.string.profile_rank_5,
    )
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                if (state.avatar != null) {
                    androidx.compose.foundation.Image(
                        bitmap = state.avatar.asImageBitmap(),
                        contentDescription = stringResource(R.string.profile_change_photo),
                        modifier = Modifier.size(68.dp).clip(CircleShape).clickable(onClick = onChangePhoto),
                    )
                } else {
                    Text(
                        text = "☾",
                        modifier = Modifier.size(68.dp).clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable(onClick = onChangePhoto)
                            .padding(top = 12.dp),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        state.name.ifBlank { stringResource(R.string.profile_default_name) },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onEditName(state.name) },
                    )
                    Text(
                        stringResource(R.string.profile_level_format, level.level) + " · " +
                            stringResource(rankTitles[level.rankIndex.coerceIn(rankTitles.indices)]),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    stringResource(R.string.profile_edit_name),
                    modifier = Modifier.clickable { onEditName(state.name) }.padding(6.dp),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            LinearProgressIndicator(
                progress = level.progress.coerceIn(0f, 1f),
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
            )
            Text(
                stringResource(R.string.profile_xp_format, level.xpIntoLevel.toInt(), level.xpForLevel.toInt()),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                ProfileStat(stringResource(R.string.profile_stat_chapters), formatCount(stats.chapters))
                ProfileStat(stringResource(R.string.profile_stat_hours), if (stats.minutes < 600) String.format(Locale.getDefault(), "%.1f", stats.minutes / 60f) else (stats.minutes / 60).toString())
                ProfileStat(stringResource(R.string.profile_stat_streak), stats.currentStreak.toString(), stringResource(R.string.profile_stat_best_streak, stats.bestStreak))
                ProfileStat(stringResource(R.string.profile_stat_library), formatCount(stats.library))
            }
        }
    }
}

@Composable
private fun ProfileStat(label: String, value: String, detail: String? = null) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (detail != null) Text(detail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AchievementCard(progress: AchievementProgress, modifier: Modifier = Modifier) {
    val achievement = progress.achievement
    val unlocked = progress.isUnlocked
    val concealed = achievement.isHidden && !unlocked
    val context = androidx.compose.ui.platform.LocalContext.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                if (concealed) "❔" else achievement.emoji,
                modifier = Modifier.size(46.dp).clip(CircleShape)
                    .background(if (unlocked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                    .padding(top = 9.dp),
                style = MaterialTheme.typography.titleLarge,
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    if (concealed) stringResource(R.string.profile_hidden_title) else stringResource(achievement.titleRes),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    if (concealed) stringResource(R.string.profile_hidden_desc) else stringResource(achievement.descriptionRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!unlocked && !concealed) {
                    LinearProgressIndicator(progress = progress.fraction.coerceIn(0f, 1f), modifier = Modifier.fillMaxWidth())
                }
                val status = when {
                    unlocked -> stringResource(
                        R.string.profile_unlocked_on,
                        DateUtils.formatDateTime(
                            context,
                            progress.unlockedAt ?: System.currentTimeMillis(),
                            DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_ABBREV_MONTH or DateUtils.FORMAT_SHOW_YEAR,
                        ),
                    )
                    concealed -> ""
                    else -> stringResource(R.string.profile_progress_format, progress.shownValue, achievement.target)
                }
                if (status.isNotEmpty()) {
                    Text(status, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private fun formatCount(value: Int): String = when {
    value >= 10_000 -> String.format(Locale.getDefault(), "%.1fk", value / 1000f)
    else -> value.toString()
}
