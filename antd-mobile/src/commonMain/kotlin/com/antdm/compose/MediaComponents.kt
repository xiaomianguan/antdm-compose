package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme
import com.antdm.compose.internal.PlatformBack

enum class ImageUploadStatus { Uploading, Complete, Failed }

data class ImageUploadItem(
    val key: String,
    val uri: String?,
    val status: ImageUploadStatus = ImageUploadStatus.Complete,
)

/** Controlled preview grid. The caller supplies file picking and transport callbacks. */
@Composable
fun ImageUploader(
    items: kotlin.collections.List<ImageUploadItem>,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
    maxCount: Int = Int.MAX_VALUE,
    tileSize: Dp = 80.dp,
    onRemove: ((ImageUploadItem) -> Unit)? = null,
    onPreview: ((ImageUploadItem) -> Unit)? = null,
    addContent: (@Composable () -> Unit)? = null,
) = ImageUploader(items, onAdd, modifier, tileSize = tileSize, maxCount = maxCount, onRemove = onRemove, onPreview = onPreview, style = ImageUploaderStyle(), addContent = addContent)

data class ImageUploaderStyle(
    val columns: Int? = null,
    val gap: Dp = 12.dp,
    val showUpload: Boolean = true,
    val loadingText: String = "上传中",
    val failureText: String = "上传失败",
)

@Composable
fun ImageUploader(
    items: kotlin.collections.List<ImageUploadItem>,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
    tileSize: Dp = 80.dp,
    maxCount: Int = Int.MAX_VALUE,
    onRemove: ((ImageUploadItem) -> Unit)? = null,
    onPreview: ((ImageUploadItem) -> Unit)? = null,
    style: ImageUploaderStyle,
    addContent: (@Composable () -> Unit)? = null,
) {
    val theme = AntTheme.current
    val shape = RoundedCornerShape(4.dp)
    BoxWithConstraints(modifier) {
        val columns = style.columns?.takeIf { it > 0 }
        val cell = if (columns != null && constraints.hasBoundedWidth) {
            ((maxWidth - style.gap * (columns - 1)) / columns).coerceAtLeast(0.dp)
        } else tileSize
        Space(wrap = true, horizontalGap = style.gap, verticalGap = style.gap) {
            items.forEach { item ->
                key(item.key) {
                    Box(
                        Modifier.size(cell).clip(shape).background(theme.fillGrey),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (item.uri != null) {
                            Image(
                                item.uri,
                                Modifier.matchParentSize().then(if (onPreview != null) Modifier.clickable(role = Role.Button) { onPreview(item) } else Modifier),
                                contentScale = ContentScale.Crop,
                            )
                        }
                        if (item.status != ImageUploadStatus.Complete) {
                            val loading = item.status == ImageUploadStatus.Uploading
                            Column(
                                Modifier.matchParentSize().background(Color(0xE0323233))
                                    .then(if (loading) Modifier else Modifier.border(1.dp, Color.Red, shape)),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                if (loading) SpinLoading(color = Color.White, size = 20.dp)
                                Text(if (loading) style.loadingText else style.failureText, Modifier.padding(4.dp),
                                    style = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp))
                            }
                        }
                        if (onRemove != null) {
                            Box(Modifier.align(Alignment.TopEnd).size(28.dp)
                                .clickable(role = Role.Button, onClickLabel = "Remove image") { onRemove(item) }) {
                                Box(Modifier.align(Alignment.TopEnd).size(14.dp)
                                    .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(bottomStart = 12.dp)),
                                    contentAlignment = Alignment.Center) {
                                    Icon(MobileIcon.CloseOutline, size = 8.sp, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
            if (style.showUpload && items.size < maxCount) {
                Box(
                    Modifier.size(cell).clip(shape)
                        .then(if (addContent == null) Modifier.background(theme.fillGrey) else Modifier)
                        .clickable(role = Role.Button, onClickLabel = "Add image", onClick = onAdd),
                    contentAlignment = Alignment.Center,
                ) {
                    if (addContent != null) addContent() else Icon(MobileIcon.AddOutline, size = 32.sp, color = theme.colorTextCaption)
                }
            }
        }
    }
}

/** Full-screen, swipeable media preview. Zoomed pages support panning. */
@Composable
fun ImageViewer(
    visible: Boolean,
    images: kotlin.collections.List<String>,
    onClose: () -> Unit,
    initialIndex: Int = 0,
    onIndexChange: ((Int) -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
) = ImageViewer(visible, images, onClose, initialIndex, onIndexChange, footer, ImageViewerOptions())

@Composable
fun ImageViewer(
    visible: Boolean,
    images: kotlin.collections.List<String>,
    onClose: () -> Unit,
    initialIndex: Int = 0,
    onIndexChange: ((Int) -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    options: ImageViewerOptions,
) {
    if (images.isEmpty()) return
    PlatformBack(enabled = visible, onBack = onClose)
    Mask(visible = visible, opacity = 0.75f, destroyOnClose = true, afterClose = options.afterClose) {
        Box(Modifier.fillMaxSize()) {
            val state = rememberCarouselState(initialIndex)
            var pageIndex by remember { mutableIntStateOf(initialIndex) }
            val index = pageIndex.coerceIn(images.indices)
            val close by rememberUpdatedState(onClose)
            Carousel(
                images.size,
                Modifier.fillMaxSize(),
                state = state,
                dots = false,
                afterChange = { next ->
                    if (next != pageIndex) {
                        pageIndex = next
                        onIndexChange?.invoke(next)
                    }
                },
            ) { page ->
                val media = options.renderMedia?.invoke(images[page], page)
                if (media == null) {
                    var zoom by remember(images[page]) { mutableFloatStateOf(1f) }
                    var offset by remember(images[page]) { mutableStateOf(Offset.Zero) }
                    var viewport by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
                    val transform = rememberTransformableState { _, scaleDelta, pan, _ ->
                        zoom = (zoom * scaleDelta).coerceIn(1f, options.maxZoom.coerceAtLeast(1f))
                        val xBound = viewport.width * (zoom - 1f) / 2f
                        val yBound = viewport.height * (zoom - 1f) / 2f
                        val next = offset + pan
                        offset = Offset(next.x.coerceIn(-xBound, xBound), next.y.coerceIn(-yBound, yBound))
                    }
                    Box(Modifier.fillMaxSize().clipToBounds()
                        .onSizeChanged { viewport = it }
                        .pointerInput(Unit) { detectTapGestures { close() } }
                        .transformable(transform, canPan = { zoom > 1f })) {
                        Image(
                            images[page],
                            Modifier.fillMaxSize().graphicsLayer {
                                scaleX = zoom
                                scaleY = zoom
                                translationX = offset.x
                                translationY = offset.y
                            },
                            contentScale = ContentScale.Fit,
                        )
                    }
                } else Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    media()
                }
            }
            if (images.size > 1) Text(
                "${index + 1} / ${images.size}",
                Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 12.dp),
                style = androidx.compose.ui.text.TextStyle(color = Color(0xFFEEEEEE), fontSize = 14.sp),
            )
            if (footer != null || options.renderFooter != null) {
                Box(Modifier.align(Alignment.BottomCenter).navigationBarsPadding()) {
                    if (options.renderFooter != null) options.renderFooter.invoke(images[index], index)
                    else footer?.invoke()
                }
            }
        }
    }
}

class ImageViewerOptions(
    val maxZoom: Float = 3f,
    val afterClose: (() -> Unit)? = null,
    val renderFooter: (@Composable (uri: String, index: Int) -> Unit)? = null,
    val renderMedia: ((uri: String, index: Int) -> (@Composable () -> Unit)?)? = null,
)

class ImageViewerHandle internal constructor(val close: () -> Unit)

fun showImageViewer(
    images: kotlin.collections.List<String>,
    initialIndex: Int = 0,
    options: ImageViewerOptions = ImageViewerOptions(),
): ImageViewerHandle {
    if (images.isEmpty()) return ImageViewerHandle {}
    val visible = mutableStateOf(true)
    var key = -1
    val handle = ImageViewerHandle { visible.value = false }
    key = Portal.add {
        ImageViewer(visible.value, images, handle.close, initialIndex, options = ImageViewerOptions(
            maxZoom = options.maxZoom,
            renderFooter = options.renderFooter,
            renderMedia = options.renderMedia,
            afterClose = { Portal.remove(key) },
        ))
        DisposableEffect(Unit) { onDispose { options.afterClose?.invoke() } }
        LaunchedEffect(visible.value) {
            if (!visible.value) {
                kotlinx.coroutines.delay(500)
                Portal.remove(key)
            }
        }
    }
    return handle
}
