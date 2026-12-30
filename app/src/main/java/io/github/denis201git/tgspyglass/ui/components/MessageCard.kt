package io.github.denis201git.tgspyglass.ui.components

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import io.github.denis201git.tgspyglass.data.AppNoticeManager
import io.github.denis201git.tgspyglass.data.AppScope
import io.github.denis201git.tgspyglass.data.AppSnackbarManager
import io.github.denis201git.tgspyglass.data.preferences.MediaSettings
import io.github.denis201git.tgspyglass.data.preferences.MessageStyle
import io.github.denis201git.tgspyglass.model.Media
import io.github.denis201git.tgspyglass.model.Message
import io.github.denis201git.tgspyglass.model.TextLink
import io.github.denis201git.tgspyglass.model.TextStyle
import io.github.denis201git.tgspyglass.navigation.LocalAppNavigation
import io.github.denis201git.tgspyglass.ui.localization.LocalStrings
import io.github.denis201git.tgspyglass.ui.theme.TimeFormat
import io.github.denis201git.tgspyglass.utils.formatMessageDate
import io.github.denis201git.tgspyglass.utils.handleTelegramLink
import io.github.denis201git.tgspyglass.utils.openExternalLink
import kotlinx.coroutines.launch
import java.util.Locale

private val LINK_REGEX = Regex(
    """(?:https?://|www\.|t\.me/|telegram\.me/)[^\s<>"']+""" +
        """|(?<![\w@./-])(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\.)+""" +
        """(?:com|org|net|io|ru|me|dev|app|ai|co|uk|de|fr|tv|info|biz|xyz|site|online|store|blog|tech|cloud|link|page|su)""" +
        """(?:/[^\s<>"']*)?"""
)

private val TRAILING_PUNCTUATION = setOf('.', ',', ';', ':', '!', '?', ')', ']', '}', '"', '\'')

private data class LinkRange(
    val start: Int,
    val end: Int,
    val url: String
)

@Composable
private fun linkify(
    text: String,
    links: List<TextLink>,
    formatting: List<TextStyle>,
    revealedSpoilers: Set<String>,
    onSpoilerClick: (String) -> Unit,
    onLinkClick: (String) -> Unit
): AnnotatedString {
    val linkColor = MaterialTheme.colorScheme.primary
    val codeBackground = MaterialTheme.colorScheme.surfaceVariant
    val quoteBackground = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    val spoilerBackground = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
    val linkRanges = remember(text, links) {
        buildLinkRanges(text, links)
    }
    val currentOnLinkClick by rememberUpdatedState(onLinkClick)
    val currentOnSpoilerClick by rememberUpdatedState(onSpoilerClick)
    return remember(
        text,
        linkRanges,
        formatting,
        revealedSpoilers,
        linkColor,
        codeBackground,
        quoteBackground,
        spoilerBackground
    ) {
        buildAnnotatedString {
            var lastIndex = 0
            linkRanges.forEach { range ->
                if (range.start < lastIndex) return@forEach
                append(text.substring(lastIndex, range.start))
                withLink(
                    LinkAnnotation.Clickable(
                        tag = "link:${range.start}:${range.end}:${range.url}",
                        styles = TextLinkStyles(
                            style = SpanStyle(
                                color = linkColor,
                                textDecoration = TextDecoration.Underline
                            )
                        ),
                        linkInteractionListener = { currentOnLinkClick(range.url) }
                    )
                ) {
                    append(text.substring(range.start, range.end))
                }
                lastIndex = range.end
            }
            append(text.substring(lastIndex))
            addFormattingSpans(
                text = text,
                formatting = formatting,
                codeBackground = codeBackground,
                quoteBackground = quoteBackground,
                spoilerBackground = spoilerBackground,
                revealedSpoilers = revealedSpoilers,
                onSpoilerClick = { key -> currentOnSpoilerClick(key) }
            )
        }
    }
}

private data class NormalizedFormattingRange(
    val start: Int,
    val end: Int,
    val type: String
)

private fun spoilerKey(range: NormalizedFormattingRange): String {
    return "${range.start}:${range.end}"
}

private fun AnnotatedString.Builder.addFormattingSpans(
    text: String,
    formatting: List<TextStyle>,
    codeBackground: Color,
    quoteBackground: Color,
    spoilerBackground: Color,
    revealedSpoilers: Set<String>,
    onSpoilerClick: (String) -> Unit
) {
    if (text.isEmpty() || formatting.isEmpty()) return

    val boundaries = sortedSetOf(0, text.length)
    val ranges = formatting.mapNotNull { style ->
        val start = style.start.coerceIn(0, text.length)
        val end = (style.start + style.length).coerceIn(start, text.length)
        if (start >= end) {
            null
        } else {
            boundaries.add(start)
            boundaries.add(end)
            NormalizedFormattingRange(start, end, style.type)
        }
    }

    if (ranges.isEmpty()) return

    val points = boundaries.toList()
    for (index in 0 until points.lastIndex) {
        val start = points[index]
        val end = points[index + 1]
        if (start >= end) continue

        val activeRanges = ranges.filter { it.start <= start && it.end >= end }
        val activeTypes = activeRanges.map { it.type }.toSet()
        val hasHiddenSpoiler = activeRanges.any {
            it.type == "spoiler" && spoilerKey(it) !in revealedSpoilers
        }
        val effectiveTypes = if (hasHiddenSpoiler) {
            activeTypes
        } else {
            activeTypes - "spoiler"
        }

        val style = formattingSpanStyle(
            activeTypes = effectiveTypes,
            codeBackground = codeBackground,
            quoteBackground = quoteBackground,
            spoilerBackground = spoilerBackground
        )

        if (style != null) {
            addStyle(style, start, end)
        }
    }

    ranges
        .filter { it.type == "spoiler" }
        .forEach { range ->
            val key = spoilerKey(range)
            addLink(
                LinkAnnotation.Clickable(
                    tag = "spoiler:$key",
                    styles = TextLinkStyles(style = SpanStyle()),
                    linkInteractionListener = { onSpoilerClick(key) }
                ),
                range.start,
                range.end
            )
        }
}

private fun formattingSpanStyle(
    activeTypes: Set<String>,
    codeBackground: Color,
    quoteBackground: Color,
    spoilerBackground: Color
): SpanStyle? {
    var style = SpanStyle()
    var hasStyle = false

    fun apply(part: SpanStyle) {
        style = style.merge(part)
        hasStyle = true
    }

    if ("bold" in activeTypes) {
        apply(SpanStyle(fontWeight = FontWeight.Bold))
    }
    if ("italic" in activeTypes) {
        apply(SpanStyle(fontStyle = FontStyle.Italic))
    }

    val decorations = buildList {
        if ("underline" in activeTypes) add(TextDecoration.Underline)
        if ("strikethrough" in activeTypes) add(TextDecoration.LineThrough)
    }
    if (decorations.isNotEmpty()) {
        apply(SpanStyle(textDecoration = TextDecoration.combine(decorations)))
    }

    if ("blockquote" in activeTypes) {
        apply(SpanStyle(background = quoteBackground))
    }

    if ("code" in activeTypes || "pre" in activeTypes) {
        apply(
            SpanStyle(
                fontFamily = FontFamily.Monospace,
                background = codeBackground
            )
        )
    }

    if ("spoiler" in activeTypes) {
        apply(
            SpanStyle(
                color = Color.Transparent,
                background = spoilerBackground
            )
        )
    }

    return if (hasStyle) style else null
}

private fun buildLinkRanges(
    text: String,
    links: List<TextLink>
): List<LinkRange> {
    val ranges = mutableListOf<LinkRange>()

    links.forEach { link ->
        val start = link.start.coerceIn(0, text.length)
        val end = (link.start + link.length).coerceIn(start, text.length)
        if (start < end && link.url.isNotBlank()) {
            ranges += LinkRange(start, end, link.url)
        }
    }

    LINK_REGEX.findAll(text).forEach { match ->
        val raw = match.value.trimEnd { it in TRAILING_PUNCTUATION }
        if (raw.isEmpty()) return@forEach
        val start = match.range.first
        val end = start + raw.length
        if (ranges.any { start < it.end && end > it.start }) return@forEach
        val url =
            if (raw.startsWith("http://") || raw.startsWith("https://")) raw
            else "https://$raw"
        ranges += LinkRange(start, end, url)
    }

    return ranges.sortedBy { it.start }
}

private fun messageClipboardText(message: Message): String {
    val mediaLinks = message.media.mapNotNull { media ->
        when (media.type) {
            "photo" -> media.thumbUrl?.takeIf { it.isNotBlank() }
                ?: media.url.takeIf { it.isNotBlank() }
            "video" -> media.url.takeIf { it.isNotBlank() }
                ?: media.thumbUrl?.takeIf { it.isNotBlank() }
            "file", "document", "link_preview" -> media.url.takeIf { it.isNotBlank() }
            else -> null
        }
    }.distinct()

    return buildList {
        if (message.text.isNotBlank()) {
            add(message.text.trim())
        }
        if (mediaLinks.isNotEmpty()) {
            add(mediaLinks.joinToString("\n"))
        }
    }.joinToString("\n\n")
}

@Composable
fun MessageCard(
    message: Message,
    versionsCount: Int,
    mediaSettings: MediaSettings,
    messageStyle: MessageStyle = MessageStyle.BORDERLESS,
    isHighlighted: Boolean = false,
    currentChannelId: String = "",
    textAlign: TextAlign = TextAlign.Left,
    locale: Locale = Locale.ENGLISH,
    timeFormat: TimeFormat = TimeFormat.HOUR_24,
    onJumpToMessage: (Int) -> Boolean = { false },
    onPreviousVersion: (() -> Unit)? = null,
    onNextVersion: (() -> Unit)? = null
) {

    val context = LocalContext.current

    val strings = LocalStrings.current

    val scope = rememberCoroutineScope()

    val appNavigation = LocalAppNavigation.current
    val haptic = LocalHapticFeedback.current
    val messageInteraction = remember { MutableInteractionSource() }

    fun copyMessage() {
        val text = messageClipboardText(message)
        if (text.isBlank()) return

        val clipboard = context.getSystemService(
            Context.CLIPBOARD_SERVICE
        ) as android.content.ClipboardManager
        clipboard.setPrimaryClip(
            ClipData.newPlainText("Peekly", text)
        )
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        AppNoticeManager.show(strings.postCopied)
    }

    fun handleLink(url: String, forceExternal: Boolean = false) {
        if (url.isBlank()) return
        if (forceExternal) {
            openExternalLink(context, url)
            return
        }

        AppScope.scope.launch {
            val handled = handleTelegramLink(
                context = context,
                url = url,
                openChannel = { channelId, messageId ->
                    if (channelId.equals(currentChannelId, ignoreCase = true)) {
                        if (messageId != null && !onJumpToMessage(messageId)) {
                            AppScope.scope.launch {
                                AppSnackbarManager.show(
                                    message = strings.messageNotFound,
                                    isError = true
                                )
                            }
                        }
                    } else {
                        appNavigation.openChannel(channelId, messageId)
                    }
                },
                onMessageNotFound = {
                    AppScope.scope.launch {
                        AppSnackbarManager.show(
                            message = strings.messageNotFound,
                            isError = true
                        )
                    }
                }
            )
            if (!handled) {
                openExternalLink(context, url)
            }
        }
    }

    var revealedSpoilers by remember(message.id, message.version) {
        mutableStateOf(emptySet<String>())
    }

    var viewerPhotos by remember(message.id) {
        mutableStateOf<List<Media>>(emptyList())
    }

    var viewerPhotoIndex by remember(message.id) {
        mutableStateOf(0)
    }

    var viewerVideo by remember(message.id) {
        mutableStateOf<Media?>(null)
    }

    val openMedia: (Media) -> Unit = { media ->

        when (media.type) {

            "photo" -> {
                viewerPhotos = listOf(media)
                viewerPhotoIndex = 0
            }

            "video" -> {

                if (media.url.isBlank()) {

                    scope.launch {
                        AppSnackbarManager.show(strings.videoPlayerNotFound, isError = true)
                    }

                } else {

                    viewerVideo = media

                }

            }

            "file", "document" -> {
                openExternalLink(context, media.url.ifBlank { message.url })
            }

            else -> handleLink(media.url.ifBlank { message.url })

        }

    }

    val highlightAnimationSpec = remember {
        tween<androidx.compose.ui.graphics.Color>(durationMillis = 180)
    }

    // A single animated color covers both message styles: previously two
    // animateColorAsState animations ran for every card even though only one
    // container color is ever used.
    val containerColor by animateColorAsState(
        targetValue = when {
            isHighlighted -> MaterialTheme.colorScheme.primaryContainer
            messageStyle == MessageStyle.CLASSIC ->
                MaterialTheme.colorScheme.surfaceContainerHigh
            else -> Color.Transparent
        },
        animationSpec = highlightAnimationSpec,
        label = "messageHighlight"
    )

    val containerModifier = when (messageStyle) {

        MessageStyle.CLASSIC -> Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 8.dp,
                vertical = 2.dp
            )
            .clip(MaterialTheme.shapes.medium)
            .background(containerColor)
            .combinedClickable(
                interactionSource = messageInteraction,
                indication = null,
                onClick = {},
                onLongClick = { copyMessage() }
            )
            .padding(
                horizontal = 12.dp,
                vertical = 8.dp
            )

        MessageStyle.BORDERLESS -> Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 5.dp
            )
            .clip(MaterialTheme.shapes.medium)
            .background(containerColor)
            .combinedClickable(
                interactionSource = messageInteraction,
                indication = null,
                onClick = {},
                onLongClick = { copyMessage() }
            )
            .padding(
                horizontal = 8.dp,
                vertical = 8.dp
            )

    }

    Column(

        modifier = containerModifier

    ) {


        Text(
            text = message.author,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )


        if (message.notSupported) {
            val postUrl = message.url.ifBlank {
                "https://t.me/${message.channelTelegramId}/${message.messageId}"
            }
            Text(
                text = strings.openPostInTelegram,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                    .clickable { openExternalLink(context, postUrl) }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }

        message.forward?.let { forward ->
            Text(
                text = buildString {
                    append(strings.forwardedFrom)
                    if (forward.name.isNotBlank()) {
                        append(" ")
                        append(forward.name)
                    }
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .clickable(enabled = forward.url.isNotBlank()) {
                        handleLink(forward.url)
                    }
            )
        }

        message.reply?.let { reply ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                    .clickable { handleLink(reply.url) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = reply.author.ifBlank { strings.replyLabel },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (reply.text.isNotBlank()) {
                    Text(
                        text = reply.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
        ) {
            Text(
                text = linkify(
                    text = message.text,
                    links = message.links,
                    formatting = message.formatting,
                    revealedSpoilers = revealedSpoilers,
                    onSpoilerClick = { key ->
                        revealedSpoilers = if (key in revealedSpoilers) {
                            revealedSpoilers - key
                        } else {
                            revealedSpoilers + key
                        }
                    },
                    onLinkClick = { url -> handleLink(url) }
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = textAlign,
                modifier = Modifier.fillMaxWidth()
            )
        }

        MediaGallery(
            media = message.media,
            mediaSettings = mediaSettings,
            onMediaClick = openMedia,
            onPhotoClick = { photos, index ->
                viewerPhotos = photos
                viewerPhotoIndex = index
            }
        )

        if (viewerPhotos.isNotEmpty()) {
            PhotoGalleryDialog(
                media = viewerPhotos,
                initialIndex = viewerPhotoIndex,
                onDismiss = {
                    viewerPhotos = emptyList()
                    viewerPhotoIndex = 0
                }
            )
        }

        viewerVideo?.let { media ->

            VideoViewerDialog(
                media = media,
                onDismiss = {
                    viewerVideo = null
                }
            )

        }


        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
        ) {
            val metadata = remember(
                message.views,
                message.publishedAt,
                strings.yesterday,
                locale,
                timeFormat
            ) {
                buildList {
                    if (message.views.isNotBlank()) {
                        add(message.views)
                    }
                    add(
                        formatMessageDate(
                            message.publishedAt,
                            strings.yesterday,
                            locale,
                            timeFormat
                        )
                    )
                }.joinToString("  ·  ")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (message.views.isNotBlank()) {
                    Icon(
                        imageVector = AppIcons.Visibility(),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                }
                Text(
                    text = metadata,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (message.isDeleted) {
                    Icon(
                        imageVector = AppIcons.Delete(),
                        contentDescription = strings.deleted,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                }
            }

            if (versionsCount > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onPreviousVersion?.invoke() },
                        enabled = message.version > 1
                    ) {
                        Icon(
                            imageVector = AppIcons.KeyboardArrowLeft(),
                            contentDescription = strings.previousVersion,
                            tint = if (message.version > 1) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.outline
                            }
                        )
                    }

                    Text(
                        text = "${strings.version} ${message.version} / $versionsCount",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    IconButton(
                        onClick = { onNextVersion?.invoke() },
                        enabled = message.isEdited
                    ) {
                        Icon(
                            imageVector = AppIcons.KeyboardArrowRight(),
                            contentDescription = strings.nextVersion,
                            tint = if (message.isEdited) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.outline
                            }
                        )
                    }
                }
            }
        }

    }

}

private fun openLink(context: Context, url: String): Boolean {
    if (url.isBlank()) {
        return false
    }

    return try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, url.toUri())
        )
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}
