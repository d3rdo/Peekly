package io.github.denis201git.tgspyglass.ui.components

import android.os.Build
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Size
import io.github.denis201git.tgspyglass.model.Media
import io.github.denis201git.tgspyglass.ui.localization.LocalStrings
import io.github.denis201git.tgspyglass.utils.downloadMedia
import io.github.denis201git.tgspyglass.utils.shareMedia
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun PhotoGalleryDialog(
    media: List<Media>,
    initialIndex: Int,
    onDismiss: () -> Unit
) {
    if (media.isEmpty()) return

    val context = LocalContext.current
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    var isSharing by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }
    var isDismissing by remember { mutableStateOf(false) }
    var isZoomed by remember { mutableStateOf(false) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val settleOffset = remember { Animatable(0f) }

    val density = LocalDensity.current
    val dismissThreshold = with(density) { 100.dp.toPx() }
    val maxVisualOffset = with(density) { 760.dp.toPx() }
    val exitDistance = with(density) { 960.dp.toPx() }

    val displayedOffset = if (isDragging) dragOffsetY else settleOffset.value
    val dragProgress = (abs(displayedOffset) / maxVisualOffset).coerceIn(0f, 1f)
    val contentScale = 1f - dragProgress * 0.16f
    val contentAlpha = (1f - dragProgress * 0.5f).coerceIn(0.4f, 1f)
    val scrimAlpha = (0.97f * (1f - dragProgress * 0.9f)).coerceIn(0.1f, 0.97f)
    val controlsAlpha = (1f - dragProgress * 4.2f).coerceIn(0f, 1f)

    val safeInitialPage = initialIndex.coerceIn(0, media.lastIndex)
    val pagerState = rememberPagerState(
        initialPage = safeInitialPage,
        pageCount = { media.size }
    )

    LaunchedEffect(pagerState.currentPage) {
        isZoomed = false
    }

    val dismissDragModifier = if (isZoomed) {
        Modifier
    } else {
        Modifier.pointerInput(
            dismissThreshold,
            maxVisualOffset,
            exitDistance,
            isDismissing
        ) {
            if (isDismissing) return@pointerInput
            detectVerticalDragGestures(
                onDragStart = {
                    if (!isDismissing) {
                        dragOffsetY = settleOffset.value
                        isDragging = true
                    }
                },
                onVerticalDrag = { change, dragAmount ->
                    if (!isDismissing) {
                        change.consume()
                        dragOffsetY = (dragOffsetY + dragAmount)
                            .coerceIn(-maxVisualOffset * 1.3f, maxVisualOffset * 1.3f)
                    }
                },
                onDragEnd = {
                    if (!isDismissing) {
                        val endOffset = dragOffsetY
                        scope.launch {
                            settleOffset.snapTo(endOffset)
                            isDragging = false
                            if (abs(endOffset) >= dismissThreshold) {
                                isDismissing = true
                                val target = if (endOffset < 0f) {
                                    -exitDistance
                                } else {
                                    exitDistance
                                }
                                settleOffset.animateTo(
                                    targetValue = target,
                                    animationSpec = tween(
                                        durationMillis = 190,
                                        easing = FastOutSlowInEasing
                                    )
                                )
                                onDismiss()
                            } else {
                                settleOffset.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.72f,
                                        stiffness = 360f
                                    )
                                )
                            }
                        }
                    }
                },
                onDragCancel = {
                    if (!isDismissing) {
                        val endOffset = dragOffsetY
                        scope.launch {
                            settleOffset.snapTo(endOffset)
                            isDragging = false
                            settleOffset.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = 0.72f,
                                    stiffness = 360f
                                )
                            )
                        }
                    }
                }
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = scrimAlpha))
                .then(dismissDragModifier)
        ) {
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = !isZoomed,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationY = displayedOffset
                        scaleX = contentScale
                        scaleY = contentScale
                        alpha = contentAlpha
                    },
                pageSpacing = 0.dp
            ) { page ->
                val item = media[page]
                val image = item.thumbUrl?.takeIf { it.isNotBlank() } ?: item.url

                ZoomablePhoto(
                    model = image,
                    isActive = pagerState.currentPage == page,
                    onZoomChanged = { zoomed ->
                        if (pagerState.currentPage == page) {
                            isZoomed = zoomed
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            val currentItem = media.getOrNull(pagerState.currentPage) ?: media.first()
            val actionUrl = currentItem.thumbUrl?.takeIf { it.isNotBlank() } ?: currentItem.url

            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(8.dp)
                    .graphicsLayer { alpha = controlsAlpha },
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (media.size > 1) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.52f),
                        contentColor = Color.White
                    ) {
                        Text(
                            text = "${pagerState.currentPage + 1} / ${media.size}",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = {
                        scope.launch {
                            val ok = downloadMedia(context, actionUrl, "photo")
                            val message = when {
                                !ok -> strings.downloadFailed
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> strings.downloadComplete
                                else -> strings.downloadStarted
                            }
                            Toast.makeText(
                                context,
                                message,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                ) {
                    Icon(
                        imageVector = AppIcons.Download(),
                        contentDescription = strings.download,
                        tint = Color.White
                    )
                }

                IconButton(
                    onClick = {
                        if (isSharing) return@IconButton
                        isSharing = true
                        scope.launch {
                            try {
                                val ok = shareMedia(context, actionUrl, "photo")
                                if (!ok) {
                                    Toast.makeText(
                                        context,
                                        strings.shareFailed,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            } finally {
                                isSharing = false
                            }
                        }
                    },
                    enabled = !isSharing
                ) {
                    Icon(
                        imageVector = AppIcons.Share(),
                        contentDescription = strings.share,
                        tint = Color.White
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = AppIcons.Close(),
                        contentDescription = strings.close,
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun ZoomablePhoto(
    model: String,
    isActive: Boolean,
    onZoomChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val request = remember(model) {
        ImageRequest.Builder(context)
            .data(model)
            .size(Size.ORIGINAL)
            .crossfade(false)
            .build()
    }
    var loadFailed by remember(model) { mutableStateOf(false) }
    var scale by remember(model) { mutableFloatStateOf(1f) }
    var offset by remember(model) { mutableStateOf(Offset.Zero) }
    var boxSize by remember(model) { mutableStateOf(IntSize.Zero) }
    val scope = rememberCoroutineScope()
    var animationJob by remember(model) { mutableStateOf<Job?>(null) }
    val currentIsActive by rememberUpdatedState(isActive)
    val currentOnZoomChanged by rememberUpdatedState(onZoomChanged)

    fun clampOffset(value: Offset, targetScale: Float, size: IntSize): Offset {
        val maxX = (size.width * (targetScale - 1f)) / 2f
        val maxY = (size.height * (targetScale - 1f)) / 2f
        return Offset(
            value.x.coerceIn(-maxX, maxX),
            value.y.coerceIn(-maxY, maxY)
        )
    }

    fun notifyZoom() {
        if (currentIsActive) {
            currentOnZoomChanged(scale > 1.01f)
        }
    }

    fun animateTo(targetScale: Float, targetOffset: Offset) {
        val size = boxSize
        if (size.width == 0 || size.height == 0) return
        animationJob?.cancel()
        val clampedTarget = clampOffset(targetOffset, targetScale, size)
        animationJob = scope.launch {
            val startScale = scale
            val startOffset = offset
            animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 220,
                    easing = FastOutSlowInEasing
                )
            ) { progress, _ ->
                scale = startScale + (targetScale - startScale) * progress
                offset = Offset(
                    startOffset.x + (clampedTarget.x - startOffset.x) * progress,
                    startOffset.y + (clampedTarget.y - startOffset.y) * progress
                )
            }
            scale = targetScale
            offset = clampedTarget
            notifyZoom()
        }
    }

    LaunchedEffect(isActive, model) {
        if (!isActive) {
            animationJob?.cancel()
            scale = 1f
            offset = Offset.Zero
        }
    }

    Box(
        modifier = modifier.onSizeChanged { boxSize = it },
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = request,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            onError = { loadFailed = true },
            onSuccess = { loadFailed = false },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                }
                .pointerInput(model) {
                    detectTapGestures(
                        onDoubleTap = { tap ->
                            val size = boxSize
                            if (size.width == 0 || size.height == 0) {
                                return@detectTapGestures
                            }
                            if (scale > 1.05f) {
                                animateTo(1f, Offset.Zero)
                            } else {
                                val targetScale = 2.5f
                                val center = Offset(
                                    size.width / 2f,
                                    size.height / 2f
                                )
                                val centroidOffset = tap - center
                                val k = targetScale / scale
                                val targetOffset = offset * k +
                                    centroidOffset * (1f - k)
                                animateTo(targetScale, targetOffset)
                            }
                        }
                    )
                }
                .pointerInput(model) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        var transformMode = scale > 1.001f
                        var consumedByOther = false
                        while (true) {
                            val event = awaitPointerEvent()
                            val pressed = event.changes.filter { it.pressed }
                            if (pressed.isEmpty()) break

                            if (!transformMode) {
                                if (event.changes.any { it.isConsumed }) {
                                    consumedByOther = true
                                }
                                if (consumedByOther) {
                                    continue
                                }
                                if (pressed.size >= 2 || scale > 1.001f) {
                                    animationJob?.cancel()
                                    transformMode = true
                                }
                            }

                            if (transformMode) {
                                val zoomChange = if (pressed.size >= 2) {
                                    event.calculateZoom()
                                } else {
                                    1f
                                }
                                val panChange = event.calculatePan()
                                val centroid = event.calculateCentroid(useCurrent = true)
                                val size = boxSize
                                if (size.width > 0 && size.height > 0) {
                                    val center = Offset(
                                        size.width / 2f,
                                        size.height / 2f
                                    )
                                    val newScale = (scale * zoomChange)
                                        .coerceIn(1f, 5f)
                                    val scaleChange = if (scale > 0f) {
                                        newScale / scale
                                    } else {
                                        1f
                                    }
                                    val centroidOffset = centroid - center
                                    val newOffset =
                                        (offset + panChange) * scaleChange +
                                            centroidOffset * (1f - scaleChange)
                                    scale = newScale
                                    offset = if (newScale <= 1.001f) {
                                        Offset.Zero
                                    } else {
                                        clampOffset(newOffset, newScale, size)
                                    }
                                    notifyZoom()
                                }
                                event.changes.forEach { change ->
                                    if (change.pressed) {
                                        change.consume()
                                    }
                                }
                            }
                        }

                        if (scale <= 1.001f) {
                            scale = 1f
                            offset = Offset.Zero
                            notifyZoom()
                        }
                    }
                }
        )
        if (loadFailed) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                Icon(
                    imageVector = AppIcons.File(),
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = strings.imageLoadFailed,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
        }
    }
}