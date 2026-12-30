package io.github.denis201git.tgspyglass.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import io.github.denis201git.tgspyglass.model.Channel
import io.github.denis201git.tgspyglass.ui.localization.LocalStrings
import io.github.denis201git.tgspyglass.ui.theme.TimeFormat
import io.github.denis201git.tgspyglass.utils.formatCompactChannelMetadata
import io.github.denis201git.tgspyglass.utils.formatPostDateTime
import io.github.denis201git.tgspyglass.utils.formatRelativeDate
import java.util.Locale

@Composable
fun ChannelCard(
    channel: Channel,
    onClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onDeleteClick: () -> Unit,
    showBackground: Boolean = true,
    locale: Locale = Locale.ENGLISH,
    timeFormat: TimeFormat = TimeFormat.HOUR_24,
    compact: Boolean = false,
    showAvatar: Boolean = true
) {
    val strings = LocalStrings.current
    val title = channel.name.ifBlank { channel.telegramId }
    val username = channel.username
    val preview = remember(channel.lastMessage, strings.noMessages) {
        channel.lastMessage.ifBlank { strings.noMessages }
    }
    val refreshedAt = remember(
        channel.lastRefreshTime,
        strings.yesterday,
        locale,
        timeFormat
    ) {
        formatRelativeDate(
            channel.lastRefreshTime,
            strings.yesterday,
            locale,
            timeFormat
        )
    }
    val lastPostAt = remember(channel.lastUpdate, locale, timeFormat) {
        formatPostDateTime(
            channel.lastUpdate,
            locale,
            timeFormat
        )
    }
    val compactMetadata = remember(
        lastPostAt,
        refreshedAt,
        strings.lastUpdated,
        compact
    ) {
        if (compact) {
            formatCompactChannelMetadata(
                lastPostAt = lastPostAt,
                refreshedAt = refreshedAt,
                lastUpdatedLabel = strings.lastUpdated
            )
        } else {
            ""
        }
    }

    val outerHorizontalPadding = if (compact) 6.dp else 8.dp
    val outerVerticalPadding = if (compact) 0.dp else 1.dp
    val innerHorizontalPadding = if (compact) 10.dp else 12.dp
    val innerVerticalPadding = if (compact) 6.dp else 10.dp
    val avatarSize = if (compact) 36.dp else 52.dp
    val avatarSpacing = if (compact) 8.dp else 12.dp
    // titleMedium has leading above the glyphs; shift the avatar down so its
    // top edge lines up with the visible top of the channel title.
    val avatarTopPadding = (
        MaterialTheme.typography.titleMedium.fontSize.value / 16f * 5f
    ).coerceAtLeast(0f).dp

    val titleColor = MaterialTheme.colorScheme.onSurface
    val usernameColor = MaterialTheme.colorScheme.onSurfaceVariant
    val titleText = remember(title, username, titleColor, usernameColor) {
        buildAnnotatedString {
            withStyle(
                SpanStyle(
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
            ) {
                append(title)
            }
            if (username.isNotBlank()) {
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Normal,
                        color = usernameColor
                    )
                ) {
                    append(" (")
                    append(username)
                    append(")")
                }
            }
        }
    }

    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (showBackground) {
                MaterialTheme.colorScheme.surfaceContainerHigh
            } else {
                Color.Transparent
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = outerHorizontalPadding,
                vertical = outerVerticalPadding
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = innerHorizontalPadding,
                    vertical = innerVerticalPadding
                ),
            verticalAlignment = Alignment.Top
        ) {
            if (showAvatar) {
                ChannelAvatar(
                    avatarUrl = channel.avatarUrl,
                    name = title,
                    size = avatarSize,
                    modifier = Modifier.padding(top = avatarTopPadding)
                )
                Spacer(modifier = Modifier.width(avatarSpacing))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = preview,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = if (compact) 1 else 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = if (compact) 2.dp else 6.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (compact) {
                        if (compactMetadata.isNotBlank()) {
                            Text(
                                text = compactMetadata,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    } else {
                        Column(modifier = Modifier.weight(1f)) {
                            if (lastPostAt.isNotBlank()) {
                                Text(
                                    text = lastPostAt,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (refreshedAt.isNotBlank()) {
                                Text(
                                    text = "${strings.lastUpdated}: $refreshedAt",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    CardActionButton(
                        icon = AppIcons.Refresh(),
                        contentDescription = strings.refresh,
                        compact = compact,
                        onClick = onRefreshClick
                    )
                    CardActionButton(
                        icon = AppIcons.Delete(),
                        contentDescription = strings.delete,
                        compact = compact,
                        onClick = onDeleteClick
                    )
                }
            }
        }
    }
}

@Composable
private fun CardActionButton(
    icon: ImageVector,
    contentDescription: String,
    compact: Boolean,
    onClick: () -> Unit
) {
    if (compact) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    } else {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
