package io.github.denis201git.tgspyglass.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.denis201git.tgspyglass.data.AppSnackbarManager
import io.github.denis201git.tgspyglass.data.ChannelImportManager
import io.github.denis201git.tgspyglass.data.ChannelRepository
import io.github.denis201git.tgspyglass.data.ChannelUpdater
import io.github.denis201git.tgspyglass.data.FolderRepository
import io.github.denis201git.tgspyglass.data.buildFolderTabOrder
import io.github.denis201git.tgspyglass.data.filterChannelsByFolder
import io.github.denis201git.tgspyglass.data.ParserState
import io.github.denis201git.tgspyglass.model.Channel
import io.github.denis201git.tgspyglass.model.Folder
import io.github.denis201git.tgspyglass.ui.components.AddChannelDialog
import io.github.denis201git.tgspyglass.ui.components.AppDivider
import io.github.denis201git.tgspyglass.ui.components.AppIcons
import io.github.denis201git.tgspyglass.ui.components.ChannelCard
import io.github.denis201git.tgspyglass.ui.components.FolderNameDialog
import io.github.denis201git.tgspyglass.ui.localization.LocalStrings
import io.github.denis201git.tgspyglass.viewmodel.ThemeViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChannelsScreen(
    onChannelClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
) {
    val strings = LocalStrings.current

    var channelToDelete by remember { mutableStateOf<String?>(null) }
    var selectedFolderId by rememberSaveable { mutableStateOf<Long?>(null) }
    var selectionInitialized by rememberSaveable { mutableStateOf(false) }
    var lastMainTabKey by rememberSaveable { mutableStateOf<String?>(null) }
    var showCreateFolderDialog by rememberSaveable { mutableStateOf(false) }
    var showAddChannelDialog by rememberSaveable { mutableStateOf(false) }
    var hasPlayedReveal by rememberSaveable { mutableStateOf(false) }

    val appearanceViewModel: ThemeViewModel = viewModel()
    val channelCardBackground by appearanceViewModel.channelCardBackground.collectAsState()
    val channelDividers by appearanceViewModel.channelDividers.collectAsState()
    val dividerOpacity by appearanceViewModel.dividerOpacity.collectAsState()
    val dividerWidth by appearanceViewModel.dividerWidth.collectAsState()
    val dividerShape by appearanceViewModel.dividerShape.collectAsState()
    val timeFormat by appearanceViewModel.timeFormat.collectAsState()
    val compactChannelCards by appearanceViewModel.compactChannelCards.collectAsState()
    val showChannelAvatars by appearanceViewModel.showChannelAvatars.collectAsState()
    val allFolderOrder by appearanceViewModel.allFolderOrder.collectAsState()

    val foldersState by remember {
        FolderRepository.observeFolders()
    }.collectAsState(initial = null)
    val foldersLoaded = foldersState != null
    val folders = foldersState.orEmpty()
    val tabOrder = remember(folders, allFolderOrder, foldersLoaded) {
        if (foldersLoaded) {
            buildFolderTabOrder(folders, allFolderOrder)
        } else {
            emptyList()
        }
    }
    val activeFolderId = when {
        !foldersLoaded -> null
        selectionInitialized -> selectedFolderId
        else -> tabOrder.firstOrNull()
    }

    LaunchedEffect(foldersState, tabOrder) {
        val loaded = foldersState ?: return@LaunchedEffect
        val firstTab = tabOrder.firstOrNull()
        val firstTabKey = firstTab?.toString() ?: "all"
        if (!selectionInitialized) {
            selectedFolderId = firstTab
            selectionInitialized = true
            lastMainTabKey = firstTabKey
        } else {
            val mainChanged = lastMainTabKey != null && lastMainTabKey != firstTabKey
            val selectedMissing = selectedFolderId != null &&
                loaded.none { it.id == selectedFolderId }
            if (mainChanged || selectedMissing) {
                selectedFolderId = firstTab
            }
            lastMainTabKey = firstTabKey
        }
    }

    val allChannelsState by remember {
        ChannelRepository.observeChannels()
    }.collectAsState(initial = null)
    val channelsLoaded = allChannelsState != null
    val allChannels = allChannelsState.orEmpty()
    val existingChannelIds = remember(allChannels) {
        allChannels.map { it.telegramId }.toSet()
    }
    val contentReady = foldersLoaded && channelsLoaded
    val channels = remember(allChannels, activeFolderId, contentReady) {
        if (contentReady) {
            filterChannelsByFolder(allChannels, activeFolderId)
        } else {
            emptyList()
        }
    }

    // First-launch reveal: wait for both Room flows, then fade/slide the tabs
    // and the channel list in together. The flag is saveable so returning from
    // Settings or a channel (or rotating) does not replay the animation.
    val reveal = remember {
        Animatable(if (hasPlayedReveal) 1f else 0f)
    }
    LaunchedEffect(contentReady) {
        if (contentReady && !hasPlayedReveal) {
            hasPlayedReveal = true
            reveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 260,
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    val scope = rememberCoroutineScope()

    var isRefreshing by remember { mutableStateOf(false) }

    fun refreshAll() {
        if (ParserState.isBusy || isRefreshing) {
            if (ParserState.isBusy) {
                scope.launch {
                    AppSnackbarManager.show(
                        strings.parserBusy,
                        isError = true
                    )
                }
            }
            return
        }

        scope.launch {
            isRefreshing = true
            ParserState.lock()
            try {
                ChannelUpdater.updateAllChannels()
            } finally {
                ParserState.unlock()
                isRefreshing = false
            }
        }
    }

    fun refreshChannel(channelId: String) {
        if (ParserState.isBusy) {
            scope.launch {
                AppSnackbarManager.show(
                    strings.parserBusy,
                    isError = true
                )
            }
            return
        }

        scope.launch {
            ParserState.lock()
            try {
                ChannelUpdater.updateChannel(channelId)
            } finally {
                ParserState.unlock()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    TopAppBar(
                        title = {
                            Text(
                                text = strings.channels,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            // Keep the TopAppBar container transparent: Material3
                            // animates its container color separately from the
                            // animated app color scheme, which desynchronized the
                            // header during theme transitions. The parent Column
                            // paints the background directly from the scheme.
                            containerColor = Color.Transparent,
                            scrolledContainerColor = Color.Transparent,
                            titleContentColor = MaterialTheme.colorScheme.onBackground,
                            navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                            actionIconContentColor = MaterialTheme.colorScheme.onBackground
                        ),
                        actions = {
                            IconButton(onClick = onSettingsClick) {
                                Icon(
                                    imageVector = AppIcons.Settings(),
                                    contentDescription = strings.settings
                                )
                            }
                        }
                    )

                    if (contentReady) {
                        Box(
                            modifier = Modifier.graphicsLayer {
                                alpha = reveal.value
                                translationY = (1f - reveal.value) * 6.dp.toPx()
                            }
                        ) {
                            FolderTabs(
                                tabOrder = tabOrder,
                                folders = folders,
                                selectedFolderId = activeFolderId,
                                strings = strings,
                                onSelectFolder = {
                                    selectedFolderId = it
                                    selectionInitialized = true
                                },
                                onCreateFolder = { showCreateFolderDialog = true }
                            )
                        }
                    } else {
                        Spacer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                        )
                    }
                }
            },
            floatingActionButton = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    FloatingActionButton(
                        onClick = { refreshAll() },
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(
                            imageVector = AppIcons.Refresh(),
                            contentDescription = strings.refresh
                        )
                    }

                    FloatingActionButton(
                        onClick = {
                            if (ParserState.isBusy) {
                                scope.launch {
                                    AppSnackbarManager.show(
                                        strings.parserBusy,
                                        isError = true
                                    )
                                }
                                return@FloatingActionButton
                            }

                            showAddChannelDialog = true
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = MaterialTheme.shapes.large
                    ) {
                        Icon(
                            imageVector = AppIcons.Add(),
                            contentDescription = strings.addChannel
                        )
                    }
                }
            }
        ) { innerPadding ->
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { refreshAll() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = reveal.value
                            translationY = (1f - reveal.value) * 14.dp.toPx()
                        },
                    contentPadding = PaddingValues(bottom = 168.dp)
                ) {
                    if (!contentReady) {
                        // Wait for Room (folders + channels) so the configured
                        // main tab and first cards are revealed together
                        // instead of flashing "All" or an empty list.
                    } else if (channels.isEmpty() && activeFolderId != null) {
                        item(key = "empty-folder") {
                            Box(
                                modifier = Modifier
                                    .fillParentMaxSize()
                                    .padding(horizontal = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = AppIcons.Folder(),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(42.dp)
                                    )
                                    Text(
                                        text = strings.folderEmptyTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = strings.folderEmptyMessage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = channels,
                            key = { _, channel -> channel.telegramId }
                        ) { index, channel ->
                            ChannelCard(
                                channel = channel,
                                onClick = {
                                    onChannelClick(channel.telegramId)
                                },
                                onRefreshClick = {
                                    refreshChannel(channel.telegramId)
                                },
                                onDeleteClick = {
                                    channelToDelete = channel.telegramId
                                },
                                showBackground = channelCardBackground,
                                locale = strings.locale,
                                timeFormat = timeFormat,
                                compact = compactChannelCards,
                                showAvatar = showChannelAvatars
                            )

                            if (channelDividers && index < channels.lastIndex) {
                                AppDivider(
                                    modifier = Modifier.padding(
                                        horizontal = 16.dp,
                                        vertical = 0.dp
                                    ),
                                    opacityPercent = dividerOpacity,
                                    widthPercent = dividerWidth,
                                    shape = dividerShape,
                                    wavyHeight = if (compactChannelCards) 4.dp else 6.dp
                                )
                            }
                        }
                    }
                }
            }
        }

        val importSessionActive = ChannelImportManager.state != null
        AnimatedVisibility(
            visible = showAddChannelDialog || importSessionActive,
            enter = fadeIn(animationSpec = tween(220)),
            exit = fadeOut(animationSpec = tween(180)),
            modifier = Modifier.fillMaxSize()
        ) {
            AddChannelDialog(
                existingChannelIds = existingChannelIds,
                targetFolderId = activeFolderId,
                onDismiss = {
                    showAddChannelDialog = false
                }
            )
        }

        if (showCreateFolderDialog) {
            FolderNameDialog(
                title = strings.createFolder,
                confirmLabel = strings.create,
                onDismiss = { showCreateFolderDialog = false },
                onSubmit = { FolderRepository.createFolder(it) }
            )
        }

        if (channelToDelete != null) {
            AlertDialog(
                onDismissRequest = {
                    channelToDelete = null
                },
                title = {
                    Text(
                        text = strings.deleteChannelTitle,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(strings.deleteChannelMessage)
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val channelId = channelToDelete
                            if (channelId != null) {
                                scope.launch {
                                    ChannelRepository.deleteChannel(channelId)
                                }
                            }
                            channelToDelete = null
                        }
                    ) {
                        Text(strings.delete)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            channelToDelete = null
                        }
                    ) {
                        Text(strings.cancel)
                    }
                }
            )
        }
    }
}

@Composable
private fun FolderTabs(
    tabOrder: List<Long?>,
    folders: List<Folder>,
    selectedFolderId: Long?,
    strings: io.github.denis201git.tgspyglass.ui.localization.AppStrings,
    onSelectFolder: (Long?) -> Unit,
    onCreateFolder: () -> Unit
) {
    val foldersById = remember(folders) { folders.associateBy { it.id } }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabOrder.forEach { folderId ->
            if (folderId == null) {
                FolderTabPill(
                    label = strings.allFolders,
                    selected = selectedFolderId == null,
                    onClick = { onSelectFolder(null) }
                )
            } else {
                foldersById[folderId]?.let { folder ->
                    FolderTabPill(
                        label = folder.name,
                        selected = selectedFolderId == folder.id,
                        onClick = { onSelectFolder(folder.id) }
                    )
                }
            }
        }
        Surface(
            onClick = onCreateFolder,
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = AppIcons.Add(),
                    contentDescription = strings.createFolder,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun FolderTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        contentColor = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .widthIn(max = 180.dp)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}
