package com.antdm.compose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
