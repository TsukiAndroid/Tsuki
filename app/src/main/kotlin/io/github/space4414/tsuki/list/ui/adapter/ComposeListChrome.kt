package io.github.space4414.tsuki.list.ui.adapter

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.space4414.tsuki.compose.theme.TsukiComposeTheme
import io.github.space4414.tsuki.list.ui.model.EmptyState
import io.github.space4414.tsuki.list.ui.model.InfoModel
import io.github.space4414.tsuki.list.ui.model.ListHeader

@Composable
internal fun ComposeListHeader(item: ListHeader, onClick: (() -> Unit)?) {
    TsukiComposeTheme {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = item.getText(androidx.compose.ui.platform.LocalContext.current)?.toString().orEmpty(),
                modifier = Modifier.weight(1f).padding(8.dp),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (item.buttonTextRes != 0) {
                TextButton(onClick = { onClick?.invoke() }) {
                    Text(stringResource(item.buttonTextRes))
                    if (!item.badge.isNullOrBlank()) {
                        Spacer(Modifier.size(5.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = item.badge.orEmpty(),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ComposeEmptyState(item: EmptyState, onAction: (() -> Unit)?) {
    TsukiComposeTheme {
        Column(
            modifier = Modifier.fillMaxWidth().heightIn(min = 300.dp).padding(horizontal = 28.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (item.icon != 0) {
                Image(
                    painter = painterResource(item.icon),
                    contentDescription = null,
                    modifier = Modifier.size(176.dp),
                )
            }
            Text(
                text = stringResource(item.textPrimary),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 18.dp),
            )
            if (item.textSecondary != 0) {
                Text(
                    text = stringResource(item.textSecondary),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
            if (item.actionStringRes != 0 && onAction != null) {
                TextButton(onClick = onAction, modifier = Modifier.padding(top = 8.dp)) {
                    Text(stringResource(item.actionStringRes))
                }
            }
        }
    }
}

@Composable
internal fun ComposeInfoCard(item: InfoModel) {
    TsukiComposeTheme {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.padding(start = 8.dp, top = 4.dp, bottom = 4.dp)
                    .size(width = 4.dp, height = 56.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp)),
            )
            Column(
                modifier = Modifier.weight(1f).padding(start = 12.dp, top = 10.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Image(painter = painterResource(item.icon), contentDescription = null, modifier = Modifier.size(20.dp))
                    Text(stringResource(item.title), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                }
                Text(stringResource(item.text), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
