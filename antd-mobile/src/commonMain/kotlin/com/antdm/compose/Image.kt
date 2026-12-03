package com.antdm.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import com.antdm.compose.theme.AntTheme
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.ScaleFactor
import androidx.compose.ui.platform.LocalDensity
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest

/** RN `<Image source={{ uri }} />` with the default `resizeMode="cover"`. */
@Composable
fun NetworkImage(
    uri: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    contentDescription: String? = null,
) {
    AsyncImage(model = uri, contentDescription = contentDescription, modifier = modifier, contentScale = contentScale)
}

/** Loads an image, or waits until some of its bounds enter the viewport when [lazy] is set. */
@Composable
fun Image(
    uri: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.FillBounds,
    contentDescription: String? = null,
    placeholder: Painter? = null,
    error: Painter? = null,
    lazy: Boolean = false,
    onLoad: (() -> Unit)? = null,
    onError: (() -> Unit)? = null,
) {
    var initialized by remember(lazy) { mutableStateOf(!lazy) }
    val theme = AntTheme.current
    val fallback = error ?: remember(theme.fillGrey, theme.colorTextCaption) {
        ImageStatusPainter(theme.fillGrey, theme.colorTextCaption, broken = true)
    }
    val loading = placeholder ?: remember(theme.fillGrey, theme.colorTextCaption) {
        ImageStatusPainter(theme.fillGrey, theme.colorTextCaption, broken = false)
    }
    val context = LocalPlatformContext.current
    val density = LocalDensity.current.density
    val usesNaturalSize = contentScale == ContentScale.None || contentScale == ContentScale.Inside
    val fit = remember(contentScale, density) {
        if (!usesNaturalSize) contentScale else object : ContentScale {
            override fun computeScaleFactor(srcSize: Size, dstSize: Size): ScaleFactor {
                val factor = if (contentScale == ContentScale.None) density else {
                    minOf(density, dstSize.width / srcSize.width, dstSize.height / srcSize.height)
                }
                return ScaleFactor(factor, factor)
            }
        }
    }
    val model = remember(uri, initialized, usesNaturalSize, context) {
        when {
            !initialized || uri == null -> null
            usesNaturalSize -> ImageRequest.Builder(context).data(uri).size(coil3.size.Size.ORIGINAL).build()
            else -> uri
        }
    }
    AsyncImage(
        model = model,
        modifier = modifier.defaultMinSize(24.dp, 24.dp).clipToBounds()
            .then(if (initialized) Modifier else Modifier.onGloballyPositioned { coordinates ->
                val visible = coordinates.boundsInWindow()
                if (visible.width > 0f && visible.height > 0f) initialized = true
            }),
        contentDescription = contentDescription,
        contentScale = fit,
        placeholder = loading,
        error = fallback,
        fallback = fallback,
        onSuccess = { onLoad?.invoke() },
        onError = { if (model != null) onError?.invoke() },
    )
}

private class ImageStatusPainter(
    private val surface: Color,
    private val tint: Color,
    broken: Boolean,
) : Painter() {
    private val path = if (broken) BrokenImagePath else WaitingImagePath
    override val intrinsicSize: Size = Size.Unspecified

    override fun DrawScope.onDraw() {
        drawRect(surface)
        val iconSize = minOf(24.dp.toPx(), size.minDimension)
        translate((size.width - iconSize) / 2f, (size.height - iconSize) / 2f) {
            scale(iconSize / 48, iconSize / 48, pivot = Offset.Zero) { drawPath(path, tint) }
        }
    }
}

private val WaitingImagePath by lazy { PathParser().parsePathString("M41.396 6.234c1.923 0 3.487 1.574 3.487 3.505v29.14c0 1.937-1.568 3.51-3.491 3.51H6.604c-1.923 0-3.487-1.573-3.487-3.51V9.745c0-1.936 1.564-3.51 3.487-3.51Zm0 2.847H6.604c-.355 0-.654.3-.654.658V34.9l5.989-8.707a2.373 2.373 0 0 1 1.801-1.005 2.405 2.405 0 0 1 1.933.752l4.182 4.525 7.58-11.005a2.374 2.374 0 0 1 1.96-1.01c.79 0 1.532.38 1.966 1.01L42.05 34.89V9.74a.664.664 0 0 0-.654-.658Zm-28.305 2.763a3.119 3.119 0 0 1 3.117 3.117 3.119 3.119 0 0 1-3.117 3.117 3.122 3.122 0 0 1-3.117-3.117 3.119 3.119 0 0 1 3.117-3.117Z").toPath() }

private val BrokenImagePath by lazy { PathParser().parsePathString("M19.233 6.233 17.42 9.08l-10.817.001a.665.665 0 0 0-.647.562l-.007.096V34.9l5.989-8.707a2.373 2.373 0 0 1 1.801-1.005 2.415 2.415 0 0 1 1.807.625l.126.127 4.182 4.525 2.267-3.292 5.461 7.841-4.065 7.375H6.604c-1.86 0-3.382-1.47-3.482-3.317l-.005-.192V9.744c0-1.872 1.461-3.405 3.296-3.505l.19-.005h12.63Zm22.163 0c1.86 0 3.382 1.472 3.482 3.314l.005.192v29.14a3.507 3.507 0 0 1-3.3 3.505l-.191.006H27.789l3.63-6.587.06-.119a1.87 1.87 0 0 0-.163-1.853l-6.928-9.949 3.047-4.422a2.374 2.374 0 0 1 1.96-1.01 2.4 2.4 0 0 1 1.86.87l.106.14L42.05 34.89V9.74a.664.664 0 0 0-.654-.658H21.855l1.812-2.848h17.73Zm-28.305 5.611c.794 0 1.52.298 2.07.788l-.843 1.325-.067.114a1.87 1.87 0 0 0 .11 1.959l.848 1.217c-.556.515-1.3.83-2.118.83a3.122 3.122 0 0 1-3.117-3.116 3.119 3.119 0 0 1 3.117-3.117Z").toPath() }
