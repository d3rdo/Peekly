package io.github.denis201git.tgspyglass.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.denis201git.tgspyglass.data.AppNoticeManager
import io.github.denis201git.tgspyglass.data.AppSnackbarManager
import io.github.denis201git.tgspyglass.data.ChannelImportManager
import io.github.denis201git.tgspyglass.data.ChannelImportProgress
import io.github.denis201git.tgspyglass.data.ChannelImportReason
import io.github.denis201git.tgspyglass.data.ChannelImportStage
import io.github.denis201git.tgspyglass.data.ChannelImportState
import io.github.denis201git.tgspyglass.data.ChannelImportStatus
import io.github.denis201git.tgspyglass.data.ChannelInputItem
import io.github.denis201git.tgspyglass.data.ChannelInputParseResult
import io.github.denis201git.tgspyglass.data.ParserState
import io.github.denis201git.tgspyglass.data.parseChannelInput
import io.github.denis201git.tgspyglass.ui.localization.AppStrings
import io.github.denis201git.tgspyglass.ui.localization.LocalStrings
import io.github.denis201git.tgspyglass.ui.theme.LocalAppExtraColors
import io.github.denis201git.tgspyglass.utils.formatImportSummary
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun AddChannelDialog(
    existingChannelIds: Set<String> = emptySet(),
    targetFolderId: Long? = null,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    var channelInput by rememberSaveable { mutableStateOf("") }
    var showCancelConfirm by remember { mutableStateOf(false) }
    val cardAppearance = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        cardAppearance.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 260,
                easing = FastOutSlowInEasing
            )
        )
    }

    val importState = ChannelImportManager.state
    val parsed = remember(channelInput, existingChannelIds) {
        parseChannelInput(channelInput, existingChannelIds)
    }
    val singlePending = parsed.items.size == 1 &&
        parsed.pendingItems.size == 1 &&
        !parsed.exceededLimit

    fun showBatchSummaryNotice(state: ChannelImportState) {
        if (!state.isBatch) return
        val message = if (state.isCancelled) {
            strings.importCancelled
        } else {
            formatImportSummary(state.summary, strings)
        }
        AppNoticeManager.show(message, 2600L)
    }

    fun requestDismiss() {
        val state = ChannelImportManager.state
        if (state?.isRunning == true) {
            showCancelConfirm = true
            return
        }

        if (state != null) {
            if (state.isFinished) {
                showBatchSummaryNotice(state)
            }
            ChannelImportManager.clear()
        }

        channelInput = ""
        onDismiss()
    }

    BackHandler(enabled = true) {
        requestDismiss()
    }

    fun submit() {
        if (parsed.pendingItems.isEmpty() || parsed.exceededLimit) return

        if (ParserState.isBusy || ChannelImportManager.state?.isRunning == true) {
            scope.launch {
                AppSnackbarManager.show(strings.parserBusy, isError = true)
            }
            return
        }

        if (ChannelImportManager.start(parsed, targetFolderId)) {
            focusManager.clearFocus()
        } else {
            scope.launch {
                AppSnackbarManager.show(strings.parserBusy, isError = true)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.5f))
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = { requestDismiss() }
                )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .graphicsLayer {
                        val progress = cardAppearance.value
                        alpha = progress
                        translationY = (1f - progress) * 120.dp.toPx()
                        scaleX = 0.96f + 0.04f * progress
                        scaleY = scaleX
                    },
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (importState?.isBatch == true) {
                            strings.importChannelsTitle
                        } else {
                            strings.addChannel
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    IconButton(onClick = { requestDismiss() }) {
                        Icon(
                            imageVector = AppIcons.Close(),
                            contentDescription = strings.close
                        )
                    }
                }

                HorizontalDivider()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (importState != null) {
                        ImportProgressContent(
                            state = importState,
                            strings = strings,
                            existingChannelIds = existingChannelIds,
                            onCancelRequest = { showCancelConfirm = true },
                            onClose = { requestDismiss() }
                        )
                    } else {
                        OutlinedTextField(
                            value = channelInput,
                            onValueChange = {
                                channelInput = it
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.small,
                            minLines = 3,
                            maxLines = 6,
                            label = { Text(strings.channelsInputLabel) },
                            placeholder = { Text("@durov @telegram") },
                            supportingText = { Text(strings.channelsInputHint) }
                        )

                        if (channelInput.isNotBlank() && !singlePending) {
                            InputPreview(
                                parsed = parsed,
                                strings = strings
                            )
                        }

                        if (parsed.pendingItems.isNotEmpty() && !parsed.exceededLimit) {
                            ImportWarning(
                                message = strings.importDoNotClose
                            )
                        }

                        Button(
                            onClick = { submit() },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = parsed.pendingItems.isNotEmpty() &&
                                !parsed.exceededLimit
                        ) {
                            val pendingCount = parsed.pendingItems.size
                            val label = if (pendingCount > 1) {
                                strings.addChannelsCount.replace(
                                    "%d",
                                    pendingCount.toString()
                                )
                            } else {
                                strings.add
                            }
                            Text(label)
                        }
                    }
                }
            }
        }
    }

    if (showCancelConfirm) {
        AlertDialog(
            onDismissRequest = { showCancelConfirm = false },
            title = {
                Text(
                    text = strings.importCancelTitle,
                    fontWeight = FontWeight.Bold
                )
            },
            text = { Text(strings.importCancelMessage) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelConfirm = false
                        ChannelImportManager.cancel()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(strings.importCancel)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelConfirm = false }) {
                    Text(strings.importContinue)
                }
            }
        )
    }
}

@Composable
private fun ImportWarning(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun InputPreview(
    parsed: ChannelInputParseResult,
    strings: AppStrings
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (parsed.exceededLimit) {
            Text(
                text = strings.importLimitExceeded,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (parsed.invalidItems.isNotEmpty()) {
            Text(
                text = "${strings.importInvalidTokens}: ${
                    parsed.invalidItems.joinToString(", ") { it.raw }
                }",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (parsed.skippedItems.isNotEmpty()) {
            Text(
                text = "${strings.importAlreadyAdded}: ${
                    parsed.skippedItems.joinToString(", ") { "@${it.username}" }
                }",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (parsed.pendingItems.isNotEmpty()) {
            Text(
                text = "${strings.importToAdd}: ${parsed.pendingItems.size}",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )
        } else if (!parsed.exceededLimit) {
            Text(
                text = strings.importNothingToAdd,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun ImportProgressContent(
    state: ChannelImportState,
    strings: AppStrings,
    existingChannelIds: Set<String>,
    onCancelRequest: () -> Unit,
    onClose: () -> Unit
) {
    var queueInput by rememberSaveable { mutableStateOf("") }
    var queueFeedback by remember { mutableStateOf<String?>(null) }
    var queueFeedbackIsError by remember { mutableStateOf(false) }

    val total = state.items.size
    val done = state.completedCount
    val overallProgress by animateFloatAsState(
        targetValue = state.overallProgress,
        animationSpec = tween(durationMillis = 220),
        label = "importOverallProgress"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$done / $total",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (state.isRunning) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        if (state.summary.added > 0) {
            Text(
                text = "${strings.importSummaryAdded}: ${state.summary.added}",
                style = MaterialTheme.typography.labelSmall,
                color = LocalAppExtraColors.current.success
            )
        }
    }

    LinearProgressIndicator(
        progress = { overallProgress.coerceIn(0f, 1f) },
        modifier = Modifier.fillMaxWidth()
    )

    if (state.isRunning) {
        ImportWarning(message = strings.importDoNotClose)

        state.currentItem?.let { current ->
            CurrentImportCard(
                item = current,
                strings = strings
            )
        }

        Text(
            text = strings.importQueueTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = queueInput,
                onValueChange = {
                    queueInput = it
                    queueFeedback = null
                },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                placeholder = {
                    Text(
                        text = strings.importQueueHint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
            FilledIconButton(
                onClick = {
                    val result = ChannelImportManager.enqueue(
                        rawInput = queueInput,
                        existingChannelIds = existingChannelIds
                    )
                    when {
                        result.limitReached -> {
                            queueFeedback = strings.importQueueLimit
                            queueFeedbackIsError = true
                        }
                        result.added > 0 -> {
                            queueInput = ""
                            queueFeedback = strings.importQueueAdded
                            queueFeedbackIsError = false
                        }
                        result.duplicates > 0 -> {
                            queueFeedback = strings.importQueueDuplicate
                            queueFeedbackIsError = true
                        }
                        else -> {
                            queueFeedback = strings.importQueueInvalid
                            queueFeedbackIsError = true
                        }
                    }
                },
                enabled = queueInput.isNotBlank()
            ) {
                Icon(
                    imageVector = AppIcons.Add(),
                    contentDescription = strings.importQueueAdd
                )
            }
        }

        queueFeedback?.let { feedback ->
            Text(
                text = feedback,
                style = MaterialTheme.typography.bodySmall,
                color = if (queueFeedbackIsError) {
                    MaterialTheme.colorScheme.error
                } else {
                    LocalAppExtraColors.current.success
                }
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 280.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        state.items.forEachIndexed { index, item ->
            ImportStatusRow(
                item = item,
                isCurrent = state.isRunning && state.currentIndex == index,
                canRemove = state.isRunning && item.status == ChannelImportStatus.PENDING,
                strings = strings,
                onRemove = { ChannelImportManager.removePending(item.queueId) }
            )
        }
    }

    if (state.isFinished) {
        Text(
            text = formatImportSummary(state.summary, strings),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (state.isCancelled) {
            Text(
                text = strings.importCancelled,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(strings.importDone)
        }
    } else {
        OutlinedButton(
            onClick = onCancelRequest,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(strings.importCancel)
        }
    }
}

@Composable
private fun CurrentImportCard(
    item: ChannelInputItem,
    strings: AppStrings
) {
    val progress = item.progress ?: ChannelImportProgress()
    val fraction = progress.fraction.coerceIn(0f, 1f)
    val percent = (fraction * 100f).roundToInt()
    val token = item.username?.let { "@$it" } ?: item.raw

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = token,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = progressDetail(progress, strings),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ImportStatusRow(
    item: ChannelInputItem,
    isCurrent: Boolean,
    canRemove: Boolean,
    strings: AppStrings,
    onRemove: () -> Unit
) {
    val extraColors = LocalAppExtraColors.current
    val statusColor = when (item.status) {
        ChannelImportStatus.ADDED -> extraColors.success
        ChannelImportStatus.ERROR -> MaterialTheme.colorScheme.error
        ChannelImportStatus.LOADING -> MaterialTheme.colorScheme.primary
        ChannelImportStatus.PENDING,
        ChannelImportStatus.SKIPPED -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val baseStatus = when (item.status) {
        ChannelImportStatus.PENDING -> strings.importStatusPending
        ChannelImportStatus.LOADING -> strings.importStatusLoading
        ChannelImportStatus.ADDED -> strings.importStatusAdded
        ChannelImportStatus.SKIPPED -> strings.importStatusSkipped
        ChannelImportStatus.ERROR -> strings.importStatusError
    }

    val reason = item.reason?.let { importReasonLabel(it, strings) }
    val statusText = if (reason != null) "$baseStatus · $reason" else baseStatus
    val tokenLabel = item.username?.let { "@$it" } ?: item.raw

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(18.dp),
            contentAlignment = Alignment.Center
        ) {
            if (item.status == ChannelImportStatus.LOADING) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(statusColor)
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tokenLabel,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall,
                color = statusColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (item.status == ChannelImportStatus.LOADING && item.progress != null) {
                val fraction = item.progress.fraction.coerceIn(0f, 1f)
                val percent = (fraction * 100f).roundToInt()
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
                Text(
                    text = "$percent% · ${progressDetail(item.progress, strings)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (canRemove) {
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = AppIcons.Close(),
                    contentDescription = strings.importRemoveFromQueue,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private fun progressDetail(
    progress: ChannelImportProgress,
    strings: AppStrings
): String {
    val stageLabel = when (progress.stage) {
        ChannelImportStage.FETCHING -> strings.importProgressFetching
        ChannelImportStage.SAVING -> strings.importProgressSaving
    }
    if (progress.stage == ChannelImportStage.FETCHING && progress.page > 0) {
        val pageInfo = strings.importPageInfo
            .replaceFirst("%d", progress.page.toString())
            .replaceFirst("%d", progress.messageCount.toString())
        return "$stageLabel · $pageInfo"
    }
    return stageLabel
}

private fun importReasonLabel(
    reason: ChannelImportReason,
    strings: AppStrings
): String = when (reason) {
    ChannelImportReason.INVALID_INPUT -> strings.importReasonInvalid
    ChannelImportReason.ALREADY_ADDED -> strings.importReasonAlreadyAdded
    ChannelImportReason.NOT_FOUND -> strings.importReasonNotFound
    ChannelImportReason.NETWORK -> strings.importReasonNetwork
    ChannelImportReason.EMPTY -> strings.importReasonEmpty
    ChannelImportReason.UNKNOWN -> strings.importReasonUnknown
}
