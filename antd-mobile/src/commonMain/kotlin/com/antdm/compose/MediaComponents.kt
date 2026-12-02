package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme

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
) {
    val theme = AntTheme.current
    val shape = RoundedCornerShape(4.dp)
    Space(modifier, wrap = true) {
        items.forEach { item ->
            key(item.key) {
                Box(
                    Modifier.size(tileSize).clip(shape).background(theme.fillGrey),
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
                        Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.45f)), contentAlignment = Alignment.Center) {
                            if (item.status == ImageUploadStatus.Uploading) DotLoading(color = Color.White)
                            else Text("Failed", style = androidx.compose.ui.text.TextStyle(color = Color.White))
                        }
                    }
                    if (onRemove != null) {
                        Icon(MobileIcon.CloseCircleFill, Modifier.align(Alignment.TopEnd)
                            .clickable(role = Role.Button, onClickLabel = "Remove image") { onRemove(item) }.padding(3.dp),
                            size = 18.sp, color = Color.White)
                    }
                }
            }
        }
        if (items.size < maxCount) {
            Box(
                Modifier.size(tileSize).clip(shape).background(theme.fillGrey)
                    .clickable(role = Role.Button, onClickLabel = "Add image", onClick = onAdd),
                contentAlignment = Alignment.Center,
            ) {
                if (addContent != null) addContent() else Icon(MobileIcon.AddOutline, color = theme.colorTextCaption)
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
) {
    if (images.isEmpty()) return
    Popup(visible, onClose, modifier = Modifier.fillMaxSize(), maskColor = Color.Black) {
        Box(Modifier.fillMaxSize().background(Color.Black).safeDrawingPadding()) {
            Carousel(
                images.size,
                Modifier.fillMaxSize(),
                state = rememberCarouselState(initialIndex),
                dots = images.size > 1,
                dotColor = Color.White.copy(alpha = 0.4f),
                dotActiveColor = Color.White,
                afterChange = onIndexChange,
            ) { index ->
                var scale by remember(images[index]) { mutableFloatStateOf(1f) }
                var offset by remember(images[index]) { mutableStateOf(Offset.Zero) }
                val transform = rememberTransformableState { zoom, pan, _ ->
                    scale = (scale * zoom).coerceIn(1f, 4f)
                    offset = if (scale == 1f) Offset.Zero else offset + pan
                }
                Box(Modifier.fillMaxSize().clipToBounds().transformable(transform, canPan = { scale > 1f })) {
                    Image(
                        images[index],
                        Modifier.fillMaxSize().graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                        },
                        contentScale = ContentScale.Fit,
                    )
                }
            }
            Icon(
                MobileIcon.CloseOutline,
                Modifier.align(Alignment.TopEnd).padding(8.dp).clickable(role = Role.Button, onClickLabel = "Close viewer", onClick = onClose).padding(8.dp),
                color = Color.White,
            )
            if (footer != null) Box(Modifier.align(Alignment.BottomCenter).padding(24.dp)) { footer() }
        }
    }
}
