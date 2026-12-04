package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.antdm.compose.theme.AntTheme

enum class BadgeSize { Small, Large }

/** Displays a standalone badge or anchors it to the upper-right edge of [content]. */
@Composable
fun Badge(
    modifier: Modifier = Modifier,
    text: Any? = null,
    size: BadgeSize = BadgeSize.Small,
    overflowCount: Int? = null,
    dot: Boolean = false,
    corner: Boolean = false,
    color: Color = AntTheme.current.brandError,
    bordered: Boolean = false,
    right: Dp = 0.dp,
    top: Dp = 0.dp,
    rightFraction: Float = 0f,
    topFraction: Float = 0f,
    labelContent: (@Composable () -> Unit)? = null,
    content: (@Composable BoxScope.() -> Unit)? = null,
) {
    val label = when (text) {
        null -> ""
        is Number -> if (overflowCount != null && text.toDouble() > overflowCount) "$overflowCount+" else text.toString()
        else -> text.toString()
    }
    val foreground = AntTheme.current.colorTextBaseInverse
    val style = TextStyle(color = foreground, fontSize = 9.sp, lineHeight = 12.sp, textAlign = TextAlign.Center)
    val visible = dot || label.isNotEmpty() || labelContent != null
    val borderWidth = if (bordered) 1.dp else 0.dp

    if (content == null) {
        if (visible) BadgeMark(modifier, label, size, dot, color, borderWidth, style, labelContent)
        return
    }
    val ribbon = corner && !dot
    if (!visible || ribbon) {
        Box(if (ribbon) modifier.clipToBounds() else modifier) {
            content()
            if (visible) {
                val large = size == BadgeSize.Large
                Box(
                    Modifier.wrapContentSize(unbounded = true, align = Alignment.TopStart)
                        .offset(y = if (large) 12.dp else 8.dp)
                        .rotate(45f)
                        .width(if (large) 104.dp else 72.dp)
                        .background(color),
                    contentAlignment = Alignment.Center,
                ) {
                    ProvideAntTextStyle(style) {
                        if (labelContent != null) labelContent() else Text(label)
                    }
                }
            }
        }
        return
    }
    Layout(
        modifier = modifier,
        content = {
            Box(content = content)
            BadgeMark(Modifier, label, size, dot, color, borderWidth, style, labelContent)
        },
    ) { measurables, constraints ->
        val anchor = measurables[0].measure(constraints)
        val mark = measurables[1].measure(Constraints())
        layout(anchor.width, anchor.height) {
            val x = anchor.width - right.roundToPx() - (anchor.width * rightFraction).roundToInt()
            val y = top.roundToPx() + (anchor.height * topFraction).roundToInt()
            anchor.place(0, 0)
            mark.place(x - mark.width / 2, y - mark.height / 2)
        }
    }
}

@Composable
private fun BadgeMark(
    modifier: Modifier,
    label: String,
    size: BadgeSize,
    dot: Boolean,
    color: Color,
    borderWidth: Dp,
    style: TextStyle,
    labelContent: (@Composable () -> Unit)?,
) {
    val background = modifier.background(color, CircleShape)
    val frame = if (borderWidth > 0.dp) {
        background.border(borderWidth, AntTheme.current.colorTextBaseInverse, CircleShape).padding(borderWidth)
    } else background
    if (dot) {
        Box(frame.size(if (size == BadgeSize.Large) 16.dp else 10.dp))
    } else {
        Box(
            frame.defaultMinSize(minWidth = 8.dp, minHeight = 14.dp).padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            ProvideAntTextStyle(style) {
                if (labelContent != null) labelContent()
                else Text(label, maxLines = 1, softWrap = false)
            }
        }
    }
}
