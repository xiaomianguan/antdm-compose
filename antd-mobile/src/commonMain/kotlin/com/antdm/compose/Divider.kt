package com.antdm.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme

enum class DividerOrientation { Horizontal, Vertical }
enum class DividerPosition { Center, Left, Right }
enum class DividerVariant { Solid, Dashed }

/**
 * Horizontal or vertical Ant Design Mobile divider with optional content.
 *
 * @param pattern `[dashLength, gap]` for a segmented dashed line; without it a dashed line uses
 *   a dash three times the stroke width and a gap twice the stroke width.
 * @param orientationMargin distance of the content from the start/end edge for left/right positions.
 * @param outerMargin spacing on either side of the rule along its cross axis.
 */
@Composable
fun Divider(
    modifier: Modifier = Modifier,
    orientation: DividerOrientation = DividerOrientation.Horizontal,
    position: DividerPosition = DividerPosition.Center,
    variant: DividerVariant = DividerVariant.Solid,
    content: String? = null,
    contentSlot: (@Composable () -> Unit)? = null,
    thickness: Dp? = null,
    color: Color? = null,
    pattern: Pair<Float, Float>? = null,
    innerPadding: Dp = 16.dp,
    orientationMargin: Dp? = null,
    contentStyle: TextStyle = TextStyle.Default,
    outerMargin: Dp = 16.dp,
) {
    val theme = AntTheme.current
    val t = thickness?.takeIf { it >= 0.1.dp } ?: 1.dp
    val c = color ?: theme.borderColorBase
    val horizontal = orientation == DividerOrientation.Horizontal
    val hasContent = content != null || contentSlot != null

    @Composable
    fun line(m: Modifier) = DividerLine(m, horizontal, variant, t, c, pattern)

    @Composable
    fun contentBox() {
        val pad = when {
            orientationMargin != null && position == DividerPosition.Left ->
                if (horizontal) Modifier.padding(start = orientationMargin, end = innerPadding)
                else Modifier.padding(top = orientationMargin, bottom = innerPadding)
            orientationMargin != null && position == DividerPosition.Right ->
                if (horizontal) Modifier.padding(start = innerPadding, end = orientationMargin)
                else Modifier.padding(top = innerPadding, bottom = orientationMargin)
            else -> if (horizontal) Modifier.padding(horizontal = innerPadding) else Modifier.padding(vertical = innerPadding)
        }
        Box(pad) {
            ProvideAntTextStyle(
                TextStyle(
                    color = theme.colorTextCaption,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
                ).merge(contentStyle),
            ) {
                if (contentSlot != null) contentSlot() else Text(content.orEmpty())
            }
        }
    }

    if (horizontal) {
        Row(modifier.fillMaxWidth().padding(vertical = outerMargin), verticalAlignment = Alignment.CenterVertically) {
            if (!hasContent) {
                line(Modifier.weight(1f))
            } else {
                when (position) {
                    DividerPosition.Left -> {
                        if (orientationMargin == null) line(Modifier.fillMaxWidth(0.1f))
                        contentBox()
                        line(Modifier.weight(1f))
                    }
                    DividerPosition.Right -> {
                        line(Modifier.weight(1f))
                        contentBox()
                        if (orientationMargin == null) line(Modifier.fillMaxWidth(0.1f))
                    }
                    DividerPosition.Center -> {
                        line(Modifier.weight(1f)); contentBox(); line(Modifier.weight(1f))
                    }
                }
            }
        }
    } else {
        val fontSize = currentTextStyle().fontSize
        val height = with(LocalDensity.current) { (fontSize * 0.9f).toDp() }
        val sized = if (hasContent) modifier.fillMaxHeight() else modifier.height(height)
        Column(sized.padding(horizontal = outerMargin), horizontalAlignment = Alignment.CenterHorizontally) {
            if (!hasContent) {
                line(Modifier.weight(1f))
            } else {
                when (position) {
                    DividerPosition.Left -> {
                        if (orientationMargin == null) line(Modifier.fillMaxHeight(0.1f))
                        contentBox(); line(Modifier.weight(1f))
                    }
                    DividerPosition.Right -> {
                        line(Modifier.weight(1f)); contentBox()
                        if (orientationMargin == null) line(Modifier.fillMaxHeight(0.1f))
                    }
                    DividerPosition.Center -> {
                        line(Modifier.weight(1f)); contentBox(); line(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DividerLine(
    modifier: Modifier,
    horizontal: Boolean,
    variant: DividerVariant,
    thickness: Dp,
    color: Color,
    pattern: Pair<Float, Float>?,
) {
    val sized = if (horizontal) modifier.height(thickness) else modifier.width(thickness)
    if (variant == DividerVariant.Solid) {
        Box(sized.background(color))
        return
    }
    if (pattern == null) {
        // The web border uses a 3:2 dash-to-gap ratio.
        Canvas(sized.clipToBounds()) {
            val w = thickness.toPx()
            val len = if (horizontal) size.width else size.height
            var p = 0f
            while (p < len) {
                val d = minOf(3 * w, len - p)
                if (horizontal) drawRect(color, Offset(p, 0f), Size(d, w)) else drawRect(color, Offset(0f, p), Size(w, d))
                p += 5 * w
            }
        }
        return
    }
    val l = maxOf(pattern.first, 1f)
    val g = maxOf(pattern.second, 1f) / 2f
    Canvas(sized.clipToBounds()) {
        val w = thickness.toPx()
        val lp = l.dp.toPx(); val gp = g.dp.toPx()
        val len = if (horizontal) size.width else size.height
        var p = 0f
        var i = 0
        while (p < len && i < 500) {
            if (i > 0) p += gp
            if (horizontal) drawRect(color, Offset(p, 0f), Size(lp, w)) else drawRect(color, Offset(0f, p), Size(w, lp))
            p += lp + gp
            i++
        }
    }
}
