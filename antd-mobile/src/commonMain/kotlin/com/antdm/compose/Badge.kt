package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.antdm.compose.theme.AntTheme

enum class BadgeSize { Small, Large }

/**
 * Port of RN `Badge`. [text] may be a number (capped by [overflowCount] as `99+`) or a string.
 * [dot] shows a small dot instead; [corner] renders a rotated corner ribbon.
 */
@Composable
fun Badge(
    modifier: Modifier = Modifier,
    text: Any? = null,
    size: BadgeSize = BadgeSize.Small,
    overflowCount: Int = 99,
    dot: Boolean = false,
    corner: Boolean = false,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val theme = AntTheme.current
    val grid = 4.dp
    var label: String? = when (text) {
        null -> null
        is Number -> if (text.toDouble() > overflowCount) "$overflowCount+" else text.toString()
        else -> text.toString()
    }
    if (dot) label = ""
    val show = !label.isNullOrEmpty() || dot
    val textStyle = TextStyle(color = theme.colorTextBaseInverse, textAlign = TextAlign.Center)

    Box(modifier) {
        Box(if (corner) Modifier.clipToBounds() else Modifier) {
            content()
            if (show) {
                Box(Modifier.matchParentSize()) {
                    when {
                        dot -> {
                            val s = if (size == BadgeSize.Large) grid * 4 else grid * 2
                            Box(
                                Modifier.align(Alignment.TopEnd)
                                    .wrapContentSize(unbounded = true, align = Alignment.TopEnd)
                                    .offset(x = grid, y = -grid)
                                    .size(s)
                                    .background(theme.brandImportant, CircleShape),
                            )
                        }
                        corner -> {
                            val large = size == BadgeSize.Large
                            Box(
                                Modifier.align(Alignment.TopStart)
                                    .wrapContentSize(unbounded = true, align = Alignment.TopStart)
                                    .offset(y = if (large) grid * 3 else grid * 2)
                                    .rotate(45f)
                                    .width(if (large) grid * 26 else grid * 18)
                                    .background(theme.brandImportant),
                            ) {
                                Text(label!!, Modifier.align(Alignment.Center), style = textStyle)
                            }
                        }
                        else -> Box(
                            Modifier.align(Alignment.TopEnd)
                                .wrapContentSize(unbounded = true, align = Alignment.TopEnd)
                                .offset(x = 15.dp, y = (-10).dp)
                                .background(theme.brandImportant, RoundedCornerShape(theme.radiusSm * 4))
                                .padding(vertical = grid * 0.5f, horizontal = grid * 2),
                        ) {
                            Text(label!!, style = textStyle)
                        }
                    }
                }
            }
        }
    }
}
