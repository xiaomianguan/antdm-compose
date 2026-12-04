package com.antdm.compose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.antdm.compose.theme.AntTheme

enum class ProgressPosition { Normal, Fixed }

/**
 * Port of RN `Progress`: a 4dp bar filling [percent]% of the track. `Fixed` pins it to the top of
 * the parent; [unfilled] = false hides the track; [appearTransition] animates from 0 on mount.
 */
@Composable
fun Progress(
    percent: Float = 0f,
    modifier: Modifier = Modifier,
    position: ProgressPosition = ProgressPosition.Normal,
    unfilled: Boolean = true,
    appearTransition: Boolean = false,
    barColor: Color? = null,
    barHeight: Dp = 4.dp,
    trackColor: Color? = null,
) {
    val theme = AntTheme.current
    val fraction = (if (percent > 0f) minOf(percent, 100f) else 0f) / 100f
    val anim = remember { Animatable(if (appearTransition) 0f else fraction) }
    val hasAppeared = remember { mutableStateOf(false) }
    LaunchedEffect(fraction, appearTransition) {
        if (appearTransition && !hasAppeared.value) {
            hasAppeared.value = true
            anim.animateTo(fraction, tween(1000))
        } else {
            anim.snapTo(fraction)
        }
    }
    BoxWithConstraints(
        modifier
            .let { if (position == ProgressPosition.Fixed) it.zIndex(1f) else it }
            .fillMaxWidth()
            .background(if (unfilled) trackColor ?: theme.borderColorBase else Color.Transparent),
    ) {
        Box(
            Modifier
                .width(maxWidth * anim.value)
                .height(barHeight)
                .background(barColor ?: theme.brandPrimary),
        )
    }
}

/** Web ProgressBar with an animated fill and optional percentage label. */
@Composable
fun ProgressBar(
    percent: Float,
    modifier: Modifier = Modifier,
    rounded: Boolean = true,
    showText: Boolean = false,
    trackWidth: Dp = 8.dp,
    trackColor: Color = AntTheme.current.borderColorBase,
    fillColor: Color = AntTheme.current.brandPrimary,
    textWidth: Dp = 40.dp,
    fillBrush: Brush? = null,
    text: ((Float) -> String)? = null,
) {
    val value = if (percent.isNaN()) 0f else percent.coerceIn(0f, 100f)
    val ratio by animateFloatAsState(
        value / 100f,
        tween(300, easing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)),
        label = "ProgressBar fill",
    )
    val shape = if (rounded) RoundedCornerShape(trackWidth) else RectangleShape
    Row(
        modifier.fillMaxWidth().semantics { progressBarRangeInfo = ProgressBarRangeInfo(value, 0f..100f) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.weight(1f).height(trackWidth).clip(shape).background(trackColor)) {
            val fill = if (fillBrush == null) Modifier.background(fillColor, shape) else Modifier.background(fillBrush, shape)
            Box(Modifier.fillMaxWidth(ratio).height(trackWidth).then(fill))
        }
        if (showText || text != null) {
            val label = if (value % 1f == 0f) value.toInt().toString() else value.toString()
            Text(
                text?.invoke(value) ?: "$label%",
                modifier = Modifier.width(textWidth + 8.dp).padding(start = 8.dp),
                style = TextStyle(color = AntTheme.current.colorTextCaption),
                maxLines = 1,
            )
        }
    }
}
