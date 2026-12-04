package com.antdm.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex

/** Repeats an angled label over the measured content. Pointer input passes through the mark. */
@Composable
fun WaterMark(
    text: String,
    modifier: Modifier = Modifier,
    angle: Float = -22f,
    horizontalGap: Dp = 24.dp,
    verticalGap: Dp = 48.dp,
    color: Color = Color.Black.copy(alpha = 0.15f),
    content: @Composable () -> Unit,
) {
    Box(modifier) {
        content()
        WaterMark(
            lines = listOf(text), modifier = Modifier.matchParentSize(), angle = angle,
            gapX = horizontalGap, gapY = verticalGap, fullPage = false,
            textStyle = TextStyle(color = color),
        )
    }
}

/**
 * Repeats a fixed tile of text or an image. With [fullPage], the overlay covers the provider's
 * whole window. Otherwise, [modifier] determines the available region within the parent.
 */
@Composable
fun WaterMark(
    lines: List<String> = emptyList(),
    modifier: Modifier = Modifier,
    fullPage: Boolean = true,
    image: Painter? = null,
    tileWidth: Dp = 120.dp,
    tileHeight: Dp = 64.dp,
    imageWidth: Dp = 120.dp,
    imageHeight: Dp = 64.dp,
    gapX: Dp = 24.dp,
    gapY: Dp = 48.dp,
    angle: Float = -22f,
    textStyle: TextStyle = TextStyle.Default,
    zIndex: Float = 2000f,
) {
    if (image == null && lines.all(String::isEmpty)) return
    val style = TextStyle(fontSize = 14.sp, color = Color.Black.copy(alpha = 0.15f)).merge(textStyle)
    val measurer = rememberTextMeasurer()
    val labels = if (image == null) lines.map { measurer.measure(it, style = style, softWrap = false) } else emptyList()
    val density = LocalDensity.current
    val fontAdvance = with(density) { (if (style.fontSize.isSp) style.fontSize else 14.sp).toPx() }
    val overlay: @Composable () -> Unit = {
        Canvas(modifier.fillMaxSize().then(if (fullPage) Modifier else Modifier.zIndex(zIndex))) {
            val width = tileWidth.toPx()
            val height = tileHeight.toPx()
            val column = width + gapX.toPx()
            val row = height + gapY.toPx()
            if (!column.isFinite() || !row.isFinite() || column < 1f || row < 1f) return@Canvas
            clipRect {
                var y = 0f
                while (y < size.height) {
                    var x = 0f
                    while (x < size.width) {
                        val pivot = Offset(x + width / 2f, y + height / 2f)
                        clipRect(x, y, x + column, y + row) {
                            rotate(angle, pivot) {
                                if (image != null) {
                                    val dimensions = Size(imageWidth.toPx(), imageHeight.toPx())
                                    if (dimensions.width > 0f && dimensions.height > 0f) {
                                        translate(pivot.x - dimensions.width / 2, pivot.y - dimensions.height / 2) {
                                            with(image) { draw(dimensions) }
                                        }
                                    }
                                } else {
                                    labels.forEachIndexed { index, label ->
                                        drawText(
                                            label, topLeft = Offset(
                                                pivot.x - label.size.width / 2f,
                                                pivot.y - label.size.height / 2f + index * fontAdvance,
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                        x += column
                    }
                    y += row
                }
            }
        }
    }
    if (fullPage) LayeredPortal(zIndex, content = overlay) else overlay()
}
