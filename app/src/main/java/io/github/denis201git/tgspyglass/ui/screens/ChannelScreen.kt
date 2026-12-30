package io.github.denis201git.tgspyglass.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import io.github.denis201git.tgspyglass.ui.components.AppIcons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import io.github.denis201git.tgspyglass.data.AppSnackbarManager
import io.github.denis201git.tgspyglass.data.ChannelRepository
import io.github.denis201git.tgspyglass.data.MessageRepository
import io.github.denis201git.tgspyglass.data.ParserState
import io.github.denis201git.tgspyglass.data.preferences.MediaSettings
import io.github.denis201git.tgspyglass.data.preferences.MessageStyle
import io.github.denis201git.tgspyglass.model.Channel
import io.github.denis201git.tgspyglass.model.Message
import io.github.denis201git.tgspyglass.ui.components.AppDivider
import io.github.denis201git.tgspyglass.ui.components.ChannelAvatar
import io.github.denis201git.tgspyglass.ui.components.EmptyMessages
import io.github.denis201git.tgspyglass.ui.components.MessageCard
import io.github.denis201git.tgspyglass.ui.localization.LocalStrings
import io.github.denis201git.tgspyglass.utils.ExportFormat
import io.github.denis201git.tgspyglass.utils.exportChannelHistory
import io.github.denis201git.tgspyglass.viewmodel.ChannelViewModel
import io.github.denis201git.tgspyglass.viewmodel.ChannelViewModelFactory
import io.github.denis201git.tgspyglass.viewmodel.MediaSettingsViewModel
import io.github.denis201git.tgspyglass.viewmodel.MessageStyleViewModel
import io.github.denis201git.tgspyglass.viewmodel.ThemeViewModel
import io.github.denis201git.tgspyglass.ui.theme.TextAlignmentOption
import io.github.denis201git.tgspyglass.ui.theme.TimeFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChannelScreen(
    channelId: String,
    targetMessageId: Int = -1,
    onBackClick: () -> Unit
) {

    val context = LocalContext.current
    val viewModel: ChannelViewModel = viewModel(
        factory = ChannelViewModelFactory(
            application = context.applicationContext as android.app.Application,
            channelId = channelId
        )
    )

    val lazyMessages = viewModel.messages.collectAsLazyPagingItems()
    val strings = LocalStrings.current

    val mediaSettingsViewModel: MediaSettingsViewModel = viewModel()
    val mediaSettings by mediaSettingsViewModel.settings.collectAsState()

    val messageStyleViewModel: MessageStyleViewModel = viewModel()
    val messageStyle by messageStyleViewModel.style.collectAsState()

    val appearanceViewModel: ThemeViewModel = viewModel()
    val messageDividers by appearanceViewModel.messageDividers.collectAsState()
    val dividerOpacity by appearanceViewModel.dividerOpacity.collectAsState()
    val dividerWidth by appearanceViewModel.dividerWidth.collectAsState()
    val dividerShape by appearanceViewModel.dividerShape.collectAsState()
    val textAlignmentOption by appearanceViewModel.textAlignment.collectAsState()
    val timeFormat by appearanceViewModel.timeFormat.collectAsState()
    val messageTextAlign = when (textAlignmentOption) {
        TextAlignmentOption.LEFT -> TextAlign.Left
        TextAlignmentOption.RIGHT -> TextAlign.Right
        TextAlignmentOption.CENTER -> TextAlign.Center
        TextAlignmentOption.JUSTIFY -> TextAlign.Justify
    }

    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var showExportDialog by remember { mutableStateOf(false) }
    var highlightedMessageId by remember { mutableStateOf<Int?>(null) }
    var pendingTargetMessageId by remember(channelId, targetMessageId) {
        mutableStateOf(targetMessageId.takeIf { it > 0 })
    }
    var channel by remember(channelId) {
        mutableStateOf<Channel?>(null)
    }

    LaunchedEffect(channelId) {
        channel = ChannelRepository.getChannel(channelId)
    }

    LaunchedEffect(pendingTargetMessageId, lazyMessages.itemCount) {
        val targetId = pendingTargetMessageId ?: return@LaunchedEffect
        val targetIndex = (0 until lazyMessages.itemCount).firstOrNull { index ->
            lazyMessages.peek(index)?.messageId == targetId
        } ?: return@LaunchedEffect

        pendingTargetMessageId = null
        listState.animateScrollToItem(targetIndex)
        highlightedMessageId = targetId
        delay(1600)
        if (highlightedMessageId == targetId) {
            highlightedMessageId = null
        }
    }

    fun jumpToMessage(messageId: Int): Boolean {
        val targetIndex = (0 until lazyMessages.itemCount).firstOrNull { index ->
            lazyMessages.peek(index)?.messageId == messageId
        } ?: return false

        scope.launch {
            listState.animateScrollToItem(targetIndex)
            highlightedMessageId = messageId
            delay(1600)
            if (highlightedMessageId == messageId) {
                highlightedMessageId = null
            }
        }
        return true
    }

    fun exportHistory(format: ExportFormat) {
        scope.launch {
            val exported = withContext(Dispatchers.IO) {
                exportChannelHistory(context, channelId, format)
            }
            AppSnackbarManager.show(
                message = if (exported) strings.exportSuccess else strings.exportFailed,
                isError = !exported
            )
        }
    }

    fun refreshChannel() {
        if (ParserState.isBusy) {
            scope.launch {
                AppSnackbarManager.show(
                    strings.parserBusy,
                    isError = true
                )
            }
            return
        }
        viewModel.refresh()
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
            ) {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    // Transparent container: the Box above paints the animated
                    // scheme background synchronously with the rest of the screen.
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground
                ),
                title = {
                    val currentChannel = channel
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (currentChannel != null) {
                            ChannelAvatar(
                                avatarUrl = currentChannel.avatarUrl,
                                name = currentChannel.name.ifBlank { channelId },
                                size = 36.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Column {
                            Text(
                                text = currentChannel?.name?.ifBlank { channelId } ?: channelId,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (currentChannel != null && currentChannel.name.isNotBlank()) {
                                Text(
                                    text = "@$channelId",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = AppIcons.ArrowBack(),
                            contentDescription = strings.back
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showExportDialog = true }) {
                        Icon(
                            imageVector = AppIcons.Export(),
                            contentDescription = strings.export
                        )
                    }
                    IconButton(onClick = { refreshChannel() }) {
                        Icon(
                            imageVector = AppIcons.Refresh(),
                            contentDescription = strings.refresh
                        )
                    }
                }
            )
            }
        }
    ) { innerPadding ->

        when {
            lazyMessages.loadState.refresh is LoadState.Loading &&
                    lazyMessages.itemCount == 0 -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            lazyMessages.loadState.refresh is LoadState.Error -> {
                val error = (lazyMessages.loadState.refresh as LoadState.Error).error

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = error.message ?: strings.error,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Button(
                            onClick = { lazyMessages.retry() },
                            modifier = Modifier.padding(top = 12.dp)
                        ) {
                            Text(text = strings.retry)
                        }
                    }
                }
            }

            lazyMessages.itemCount == 0 -> {
                EmptyMessages()
            }

            else -> {
                LazyColumn(
                    state = listState,
                    reverseLayout = true,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    items(
                        count = lazyMessages.itemCount,
                        key = lazyMessages.itemKey { it.id },
                        contentType = lazyMessages.itemContentType { "message" }
                    ) { index ->
                        val latestMessage = lazyMessages[index]
                        if (latestMessage != null) {
                            Column {
                                if (messageDividers && index < lazyMessages.itemCount - 1) {
                                    AppDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 0.dp),
                                        opacityPercent = dividerOpacity,
                                        widthPercent = dividerWidth,
                                        shape = dividerShape
                                    )
                                }

                                VersionedMessageCard(
                                    channelId = channelId,
                                    latestMessage = latestMessage,
                                    mediaSettings = mediaSettings,
                                    messageStyle = messageStyle,
                                    displayedVersion = viewModel.displayedVersions[latestMessage.messageId],
                                    isHighlighted = highlightedMessageId == latestMessage.messageId,
                                    currentChannelId = channelId,
                                    textAlign = messageTextAlign,
                                    locale = strings.locale,
                                    timeFormat = timeFormat,
                                    onJumpToMessage = { messageId -> jumpToMessage(messageId) },
                                    onVersionChange = { version ->
                                        viewModel.onVersionChange(
                                            latestMessage.messageId,
                                            version
                                        )
                                    }
                                )
                            }
                        }
                    }

                    if (lazyMessages.loadState.append is LoadState.Loading) {
                        item(key = "append-loading") {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }

                    if (lazyMessages.loadState.prepend is LoadState.Loading) {
                        item(key = "prepend-loading") {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = {
                Text(
                    text = strings.exportHistory,
                    fontWeight = FontWeight.Bold
                )
            },
            text = { Text(strings.exportChooseFormat) },
            confirmButton = {
                Row {
                    TextButton(
                        onClick = {
                            showExportDialog = false
                            exportHistory(ExportFormat.HTML)
                        }
                    ) {
                        Text(strings.exportHtml)
                    }
                    TextButton(
                        onClick = {
                            showExportDialog = false
                            exportHistory(ExportFormat.MARKDOWN)
                        }
                    ) {
                        Text(strings.exportMarkdown)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text(strings.close)
                }
            }
        )
    }
}

@Composable
private fun VersionedMessageCard(
    channelId: String,
    latestMessage: Message,
    mediaSettings: MediaSettings,
    messageStyle: MessageStyle,
    displayedVersion: Int?,
    isHighlighted: Boolean,
    currentChannelId: String,
    textAlign: TextAlign,
    locale: Locale,
    timeFormat: TimeFormat,
    onJumpToMessage: (Int) -> Boolean,
    onVersionChange: (Int) -> Unit
) {

    val versionsCount by remember(latestMessage.messageId, latestMessage.version) {
        flow {
            emit(
                MessageRepository.countVersions(
                    channelTelegramId = channelId,
                    messageId = latestMessage.messageId
                )
            )
        }
    }.collectAsState(initial = 1)

    val message by remember(displayedVersion, latestMessage.version) {
        flow {
            if (displayedVersion == null) {
                emit(latestMessage)
            } else {
                emit(
                    MessageRepository.getMessageVersion(
                        channelTelegramId = channelId,
                        messageId = latestMessage.messageId,
                        version = displayedVersion
                    ) ?: latestMessage
                )
            }
        }
    }.collectAsState(initial = latestMessage)

    MessageCard(
        message = message,
        versionsCount = versionsCount,
        mediaSettings = mediaSettings,
        messageStyle = messageStyle,
        isHighlighted = isHighlighted,
        currentChannelId = currentChannelId,
        textAlign = textAlign,
        locale = locale,
        timeFormat = timeFormat,
        onJumpToMessage = onJumpToMessage,
        onPreviousVersion = {
            if (message.version > 1) {
                onVersionChange(message.version - 1)
            }
        },
        onNextVersion = {
            if (message.isEdited) {
                onVersionChange(message.version + 1)
            }
        }
    )
}
