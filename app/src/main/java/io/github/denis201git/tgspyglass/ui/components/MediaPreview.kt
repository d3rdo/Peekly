package io.github.denis201git.tgspyglass.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import io.github.denis201git.tgspyglass.data.preferences.MediaSettings
import io.github.denis201git.tgspyglass.model.Media
import io.github.denis201git.tgspyglass.ui.localization.LocalStrings
import io.github.denis201git.tgspyglass.ui.theme.LocalAppExtraColors

@Composable
fun MediaGallery(
    media: List<Media>,
    mediaSettings: MediaSettings,
    onMediaClick: (Media) -> Unit,
    onPhotoClick: (List<Media>, Int) -> Unit
) {
    val visible = remember(media, mediaSettings) {
        media.filter { mediaSettings.isEnabled(it.type) }
    }
    if (visible.isEmpty()) return

    val visual = remember(visible) { visible.filter { it.type == "photo" || it.type == "video" } }
    val attachments = remember(visible) {
        visible.filter { it.type != "photo" && it.type != "video" }
    }

    if (visual.isNotEmpty()) {
        VisualMediaGrid(
            media = visual,
            onMediaClick = onMediaClick,
            onPhotoClick = onPhotoClick
        )
    }

    attachments.forEach { item ->
        when (item.type) {
            "file", "document" -> FilePreview(
                media = item,
                onClick = { onMediaClick(item) }
            )
            "link_preview" -> LinkPreview(
                media = item,
                onClick = { onMediaClick(item) }
            )
        }
    }
}

@Composable
private fun VisualMediaGrid(
    media: List<Media>,
    onMediaClick: (Media) -> Unit,
    onPhotoClick: (List<Media>, Int) -> Unit
) {
    val columns = when {
        media.size == 1 -> 1
        media.size == 2 -> 2
        else -> 3
    }
    val single = columns == 1
    val tileRatio = if (single) 4f / 3f else 1f
    val gap = 3.dp

    val photos = remember(media) { media.filter { it.type == "photo" } }
    val rows = remember(media, columns) { media.chunked(columns) }
    var visualIndex = 0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .clip(MaterialTheme.shapes.medium),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                rowItems.forEach { item ->
                    val currentIndex = visualIndex++
                    MediaTile(
                        media = item,
                        onClick = {
                            if (item.type == "photo") {
                                val photoIndex = media
                                    .take(currentIndex + 1)
                                    .count { it.type == "photo" } - 1
                                if (photoIndex >= 0) {
                                    onPhotoClick(photos, photoIndex)
                                }
                            } else {
                                onMediaClick(item)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(tileRatio)
                    )
                }

                repeat(columns - rowItems.size) {
                    Spacer(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(tileRatio)
                    )
                }
            }
        }
    }
}

@Composable
private fun MediaTile(
    media: Media,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val extraColors = LocalAppExtraColors.current
    val isUnsupportedVideo = media.type == "video" && media.notSupported
    val image = media.thumbUrl?.takeIf { it.isNotBlank() }
    var imageFailed by remember(image) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .then(
                if (isUnsupportedVideo) {
                    Modifier
                } else {
                    Modifier.clickable(onClick = onClick)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!image.isNullOrBlank() && !imageFailed) {
            AsyncImage(
                model = image,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                onError = { imageFailed = true },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = if (media.type == "video") {
                    AppIcons.Play()
                } else {
                    AppIcons.File()
                },
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(28.dp)
            )
        }

        if (media.type == "video") {
            if (isUnsupportedVideo) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(extraColors.mediaScrim.copy(alpha = 0.52f))
                )

                Text(
                    text = strings.mediaTooBig,
                    style = MaterialTheme.typography.labelSmall,
                    color = extraColors.onMedia,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(horizontal = 10.dp)
                        .clip(MaterialTheme.shapes.extraSmall)
                        .background(extraColors.mediaScrim.copy(alpha = 0.72f))
                        .padding(horizontal = 7.dp, vertical = 4.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(extraColors.mediaScrim.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AppIcons.Play(),
                        contentDescription = strings.play,
                        tint = extraColors.onMedia,
                        modifier = Modifier.size(22.dp)
                    )
                }

                if (!media.duration.isNullOrBlank()) {
                    Text(
                        text = media.duration,
                        style = MaterialTheme.typography.labelSmall,
                        color = extraColors.onMedia,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(5.dp)
                            .clip(MaterialTheme.shapes.extraSmall)
                            .background(extraColors.mediaScrim.copy(alpha = 0.62f))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FilePreview(
    media: Media,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = AppIcons.File(),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )

        Column(
            modifier = Modifier.padding(start = 12.dp)
        ) {
            Text(
                text = media.title?.takeIf { it.isNotBlank() } ?: media.url,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (!media.description.isNullOrBlank()) {
                Text(
                    text = media.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun LinkPreview(
    media: Media,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
    ) {
        if (!media.thumbUrl.isNullOrBlank()) {
            AsyncImage(
                model = media.thumbUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 220.dp)
            )
        }

        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            if (!media.title.isNullOrBlank()) {
                Text(
                    text = media.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (!media.description.isNullOrBlank()) {
                Text(
                    text = media.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Text(
                text = media.url,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 6.dp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
