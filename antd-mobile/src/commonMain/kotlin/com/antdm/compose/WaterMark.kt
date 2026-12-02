package com.antdm.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Repeats an angled label over content. The overlay has no pointer handlers. */
@Composable
fun WaterMark(
    text: String,
    modifier: Modifier = Modifier,
    angle: Float = -22f,
    horizontalGap: Dp = 64.dp,
    verticalGap: Dp = 48.dp,
    color: Color = Color.Black.copy(alpha = 0.15f),
    content: @Composable () -> Unit,
) {
    val measurer = rememberTextMeasurer()
    val label = measurer.measure(text, style = TextStyle(color = color, fontSize = 14.sp))
    Box(modifier) {
        content()
        if (text.isNotEmpty()) Canvas(Modifier.matchParentSize()) {
            val xStride = (label.size.width + horizontalGap.toPx()).coerceAtLeast(1f)
            val yStride = (label.size.height + verticalGap.toPx()).coerceAtLeast(1f)
            var y = 0f
            var staggered = false
            while (y < size.height) {
                var x = if (staggered) -xStride / 2 else 0f
                while (x < size.width) {
                    val topLeft = Offset(x, y)
                    val pivot = topLeft + Offset(label.size.width / 2f, label.size.height / 2f)
                    rotate(angle, pivot) { drawText(label, topLeft = topLeft) }
                    x += xStride
                }
                staggered = !staggered
                y += yStride
            }
        }
    }
}
