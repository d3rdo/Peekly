package io.github.denis201git.tgspyglass.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import io.github.denis201git.tgspyglass.model.Channel
import io.github.denis201git.tgspyglass.ui.localization.AppStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.floor

private val ChannelOrderRowHeight = 56.dp
private val ChannelOrderDragHandleSize = 48.dp
private val ChannelOrderAutoScrollEdge = 56.dp
private val ChannelOrderAutoScrollStep = 12.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChannelOrderSheet(
    channels: List<Channel>,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onReorder: (List<String>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val currentOnReorder by rememberUpdatedState(onReorder)

    val ordered = remember {
        mutableStateListOf<Channel>().apply { addAll(channels) }
    }
    var initialOrder by remember {
        mutableStateOf(channels.map { it.telegramId })
    }
    val rowHeightPx = with(density) { ChannelOrderRowHeight.toPx() }
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragPointerY by remember { mutableFloatStateOf(0f) }
    var dragStartIndex by remember { mutableStateOf(0) }
    var dragDistanceY by remember { mutableFloatStateOf(0f) }
    var hasPendingReorder by remember { mutableStateOf(false) }

    var settlingId by remember { mutableStateOf<String?>(null) }
    var settlingStart by remember { mutableFloatStateOf(0f) }
    val settleProgress = remember { Animatable(1f) }

    fun restoreOrder(ids: List<String>) {
        val byId = ordered.associateBy { it.telegramId }
        val restored = ids.mapNotNull { byId[it] } +
            ordered.filter { it.telegramId !in ids }
        ordered.clear()
        ordered.addAll(restored)
    }

    fun updateTargetFromDrag() {
        val activeId = draggingId ?: return
        val currentIndex = ordered.indexOfFirst { it.telegramId == activeId }
        if (currentIndex < 0) return

        // Logical position is derived from the accumulated drag distance
        // (finger movement + autoscroll) relative to the start slot. This is
        // independent of LazyColumn re-anchoring while items are reordered.
        val rowsMoved = floor(dragDistanceY / rowHeightPx).toInt()
        val targetIndex = (dragStartIndex + rowsMoved)
            .coerceIn(0, ordered.lastIndex)
        if (targetIndex != currentIndex) {
            val anchorIndex = listState.firstVisibleItemIndex
            val anchorOffset = listState.firstVisibleItemScrollOffset
            val moved = ordered.removeAt(currentIndex)
            ordered.add(targetIndex, moved)
            // LazyColumn normally keeps the first visible item key anchored,
            // which would scroll the viewport when the first row is dragged.
            // Restore the logical viewport position instead.
            listState.requestScrollToItem(anchorIndex, anchorOffset)
        }
    }

    fun startDrag(channelId: String) {
        val info = listState.layoutInfo.visibleItemsInfo
            .firstOrNull { it.key == channelId } ?: return
        val startIndex = ordered.indexOfFirst { it.telegramId == channelId }
        if (startIndex < 0) return
        settlingId = null
        initialOrder = ordered.map { it.telegramId }
        draggingId = channelId
        dragStartIndex = startIndex
        dragDistanceY = 0f
        dragPointerY = info.offset + info.size / 2f
    }

    fun finishDrag(save: Boolean) {
        val activeId = draggingId ?: return
        val currentIndex = ordered.indexOfFirst { it.telegramId == activeId }
        val translation = if (currentIndex >= 0) {
            dragDistanceY - (currentIndex - dragStartIndex) * rowHeightPx
        } else {
            0f
        }
        draggingId = null
        dragPointerY = 0f
        dragDistanceY = 0f

        if (save) {
            if (abs(translation) > 0.5f && currentIndex >= 0) {
                settlingId = activeId
                settlingStart = translation
                scope.launch {
                    settleProgress.snapTo(0f)
                    settleProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = 140,
                            easing = FastOutSlowInEasing
                        )
                    )
                    if (settlingId == activeId) {
                        settlingId = null
                    }
                }
            }
            val newOrder = ordered.map { it.telegramId }
            if (newOrder != initialOrder) {
                hasPendingReorder = true
                initialOrder = newOrder
                currentOnReorder(newOrder)
            }
        } else {
            restoreOrder(initialOrder)
        }
    }

    LaunchedEffect(channels, draggingId) {
        if (draggingId != null) return@LaunchedEffect
        val newIds = channels.map { it.telegramId }
        if (hasPendingReorder) {
            // Wait for Room to publish the order we just saved instead of
            // briefly snapping back to the previous emission.
            if (newIds == ordered.map { it.telegramId }) {
                hasPendingReorder = false
                if (channels != ordered.toList()) {
                    ordered.clear()
                    ordered.addAll(channels)
                }
                initialOrder = newIds
            }
        } else {
            if (channels != ordered.toList()) {
                ordered.clear()
                ordered.addAll(channels)
            }
            initialOrder = newIds
        }
    }

    LaunchedEffect(draggingId) {
        if (draggingId == null) return@LaunchedEffect
        val edgeThreshold = with(density) { ChannelOrderAutoScrollEdge.toPx() }
        val scrollStep = with(density) { ChannelOrderAutoScrollStep.toPx() }
        while (isActive) {
            val info = listState.layoutInfo
            val visible = info.visibleItemsInfo
            if (visible.isNotEmpty()) {
                val top = info.viewportStartOffset.toFloat()
                val bottom = info.viewportEndOffset.toFloat()
                val delta = when {
                    dragPointerY < top + edgeThreshold -> -scrollStep
                    dragPointerY > bottom - edgeThreshold -> scrollStep
                    else -> 0f
                }
                if (delta != 0f) {
                    val consumed = listState.scrollBy(delta)
                    if (consumed != 0f) {
                        dragDistanceY += consumed
                        updateTargetFromDrag()
                    }
                }
            }
            delay(16L)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        scrimColor = Color.Black.copy(alpha = 0.45f),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .padding(bottom = 12.dp)
        ) {
            Text(
                text = strings.channelOrder,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = 4.dp
                )
            )
            Text(
                text = strings.channelOrderHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = 8.dp
                )
            )

            if (ordered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.channelOrderEmpty,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    state = listState
                ) {
                    itemsIndexed(
                        items = ordered,
                        key = { _, channel -> channel.telegramId }
                    ) { index, channel ->
                        val isDragging = draggingId == channel.telegramId
                        val isSettling = settlingId == channel.telegramId

                        val placementModifier = if (isDragging) {
                            Modifier.zIndex(1f)
                        } else {
                            Modifier.animateItem(
                                fadeInSpec = null,
                                fadeOutSpec = null,
                                placementSpec = tween(
                                    durationMillis = 180,
                                    easing = FastOutSlowInEasing
                                )
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(ChannelOrderRowHeight)
                                .then(placementModifier)
                                .graphicsLayer {
                                    translationY = when {
                                        isDragging ->
                                            dragDistanceY -
                                                (index - dragStartIndex) * rowHeightPx
                                        isSettling ->
                                            settlingStart * (1f - settleProgress.value)
                                        else -> 0f
                                    }
                                    shadowElevation = if (isDragging) {
                                        with(density) { 6.dp.toPx() }
                                    } else {
                                        0f
                                    }
                                    scaleX = if (isDragging) 1.01f else 1f
                                    scaleY = if (isDragging) 1.01f else 1f
                                }
                                .background(
                                    color = if (isDragging) {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    } else {
                                        Color.Transparent
                                    },
                                    shape = MaterialTheme.shapes.small
                                )
                                .padding(start = 16.dp, end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = channel.name.ifBlank { channel.telegramId },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .size(ChannelOrderDragHandleSize)
                                    .clip(MaterialTheme.shapes.small)
                                    .pointerInput(channel.telegramId) {
                                        detectDragGestures(
                                            onDragStart = {
                                                startDrag(channel.telegramId)
                                            },
                                            onDragEnd = {
                                                finishDrag(save = true)
                                            },
                                            onDragCancel = {
                                                finishDrag(save = false)
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                if (draggingId == channel.telegramId) {
                                                    dragPointerY += dragAmount.y
                                                    dragDistanceY += dragAmount.y
                                                    updateTargetFromDrag()
                                                }
                                            }
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = AppIcons.DragHandle(),
                                    contentDescription = strings.channelOrderDragHandle,
                                    tint = if (isDragging) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
