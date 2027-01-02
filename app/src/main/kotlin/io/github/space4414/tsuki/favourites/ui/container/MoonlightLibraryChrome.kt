package io.github.space4414.tsuki.favourites.ui.container

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.space4414.tsuki.R

@Composable
internal fun MoonlightLibraryHeader(
    mangaCount: Int,
    categoryCount: Int,
    onManage: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(start = 18.dp, top = 18.dp, end = 18.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = stringResource(R.string.moonlight_library_heading),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(R.string.moonlight_library_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            AnimatedContent(
                targetState = mangaCount to categoryCount,
                label = "library_summary",
            ) { (titles, shelves) ->
                Text(
                    text = stringResource(R.string.moonlight_library_summary, titles, shelves),
                    modifier = Modifier.weight(1f).padding(top = 10.dp, end = 8.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            OutlinedButton(onClick = onManage) {
                Text(stringResource(R.string.moonlight_library_manage))
            }
        }
    }
}

@Composable
internal fun MoonlightLibraryCategoryTabs(
    categories: List<FavouriteTabModel>,
    selectedIndex: Int,
    enabled: Boolean,
    onSelect: (Int) -> Unit,
    onHide: (Long) -> Unit,
    onEdit: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onManage: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        categories.forEachIndexed { index, category ->
            var menuExpanded by remember(category.id) { mutableStateOf(false) }
            val title = category.title ?: stringResource(R.string.all_favourites)
            val selected = index == selectedIndex
            val chipColor by animateColorAsState(
                targetValue = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                animationSpec = tween(durationMillis = 220),
                label = "library_category_color",
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = tween(durationMillis = 220),
                label = "library_category_content_color",
            )
            Surface(
                modifier = Modifier.animateContentSize(tween(220)),
                color = chipColor,
                shape = MaterialTheme.shapes.large,
                onClick = { if (enabled) onSelect(index) },
            ) {
                Row(modifier = Modifier.padding(start = 14.dp, end = 5.dp, top = 8.dp, bottom = 8.dp)) {
                    Text(
                        text = stringResource(R.string.moonlight_library_shelf_tab, title, category.mangaCount),
                        style = MaterialTheme.typography.labelLarge,
                        color = contentColor,
                        modifier = Modifier.padding(top = 5.dp, bottom = 5.dp),
                    )
                    androidx.compose.material3.TextButton(
                        onClick = { menuExpanded = true },
                        enabled = enabled,
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 7.dp, vertical = 0.dp),
                    ) { Text("⋮") }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        if (category.id == 0L) {
                            DropdownMenuItem(text = { Text(stringResource(R.string.manage)) }, onClick = { menuExpanded = false; onManage() })
                        } else {
                            DropdownMenuItem(text = { Text(stringResource(R.string.hide)) }, onClick = { menuExpanded = false; onHide(category.id) })
                            DropdownMenuItem(text = { Text(stringResource(R.string.edit_category)) }, onClick = { menuExpanded = false; onEdit(category.id) })
                            DropdownMenuItem(text = { Text(stringResource(R.string.remove_category)) }, onClick = { menuExpanded = false; onDelete(category.id) })
                        }
                    }
                }
            }
        }
    }
}
