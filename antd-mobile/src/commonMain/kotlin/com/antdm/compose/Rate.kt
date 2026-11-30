package com.antdm.compose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme
import kotlin.math.ceil
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay

data class RateAnimation(
    val durationMillis: Int = 300,
    val scale: Float = 1.2f,
    val releaseDelayMillis: Long = 300,
    val easing: Easing = RateElasticEasing,
)

/** Ant Design's star rating, with half steps, swipe selection and custom glyphs. */
@Composable
fun Rate(
    modifier: Modifier = Modifier,
    value: Float? = null,
    defaultValue: Float = 0f,
    count: Int = 5,
    readOnly: Boolean = LocalAntDisabled.current,
    allowClear: Boolean = false,
    allowHalf: Boolean = false,
    allowSwiping: Boolean = false,
    iconName: String = "star",
    filledIcon: Boolean = true,
    iconSize: Dp = AntTheme.current.rateIconSize,
    color: Color = AntTheme.current.colorRateFull,
    emptyColor: Color = AntTheme.current.colorRateEmpty,
    animation: RateAnimation? = null,
    iconModifier: Modifier = Modifier,
    onRatingStart: (Float) -> Unit = {},
    onRatingEnd: (Float) -> Unit = {},
    onChange: (Float) -> Unit = {},
) {
    if (count <= 0) return
    val theme = AntTheme.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    var inner by remember { mutableFloatStateOf(defaultValue) }
    val rating = (value ?: inner).coerceIn(0f, count.toFloat())
    val latestRating by rememberUpdatedState(rating)
    val reportStart by rememberUpdatedState(onRatingStart)
    val reportEnd by rememberUpdatedState(onRatingEnd)
    val change by rememberUpdatedState<(Float) -> Unit> { next ->
        val previous = value ?: inner
        if (previous != next) {
            if (value == null) inner = next
            onChange(next)
        }
    }
    val hasAnimation by rememberUpdatedState(animation != null)
    var interacting by remember { mutableStateOf(false) }
    var releaseCount by remember { mutableIntStateOf(0) }
    var activeGesture by remember { mutableStateOf(false) }
    LaunchedEffect(releaseCount, animation, activeGesture) {
        if (!activeGesture && releaseCount > 0 && animation != null) {
            delay(animation.releaseDelayMillis.coerceAtLeast(0))
            interacting = false
        }
    }

    fun ratingAt(position: Offset, width: Int): Float {
        if (width <= 0) return latestRating
        val x = if (rtl) width - position.x else position.x
        val halfRating = ((x / width) * count * 2 + 0.2f).roundToInt() / 2f
        val step = if (allowHalf) halfRating else ceil(halfRating)
        return step.coerceIn(0f, count.toFloat())
    }

    val gestures = if (readOnly) Modifier else Modifier
        .pointerInput(count, rtl, allowHalf, allowClear, allowSwiping) {
            detectTapGestures(onPress = {
                if (!allowSwiping && hasAnimation) {
                    activeGesture = true
                    interacting = true
                    val released = tryAwaitRelease()
                    if (!released) releaseCount++
                    activeGesture = false
                }
            }) { position ->
                val tapped = ratingAt(position, size.width)
                reportStart(tapped)
                val next = if (allowClear && tapped == latestRating) 0f else tapped
                change(next)
                interacting = hasAnimation
                releaseCount++
                reportEnd(next)
            }
        }
        .then(if (allowSwiping && !readOnly) {
            Modifier.pointerInput(count, rtl, allowHalf) {
                var dragged = -1f
                detectHorizontalDragGestures(
                    onDragStart = { position ->
                        dragged = ratingAt(position, size.width)
                        reportStart(dragged)
                        interacting = hasAnimation
                        activeGesture = hasAnimation
                        change(dragged)
                    },
                    onHorizontalDrag = { pointer, _ ->
                        val next = ratingAt(pointer.position, size.width)
                        if (next != dragged) {
                            dragged = next
                            change(next)
                        }
                    },
                    onDragEnd = { activeGesture = false; releaseCount++; reportEnd(dragged) },
                    onDragCancel = { activeGesture = false; releaseCount++; reportEnd(dragged) },
                )
            }
        } else Modifier)

    Row(modifier.then(gestures).clearAndSetSemantics {
        progressBarRangeInfo = ProgressBarRangeInfo(rating, 0f..count.toFloat(), count * (if (allowHalf) 2 else 1) - 1)
        if (!readOnly) setProgress { requested ->
            val factor = if (allowHalf) 2f else 1f
            val next = ((requested * factor).roundToInt() / factor).coerceIn(0f, count.toFloat())
            if (next == rating) false else {
                reportStart(next)
                change(next)
                interacting = hasAnimation
                releaseCount++
                reportEnd(next)
                true
            }
        }
    }) {
        repeat(count) { index ->
            RateGlyph(
                name = iconName,
                size = iconSize,
                color = color,
                emptyColor = emptyColor,
                fill = filledIcon,
                fraction = (rating - index).coerceIn(0f, 1f),
                animation = animation,
                animate = interacting && rating - index >= 0.5f,
                modifier = iconModifier.padding(horizontal = theme.hSpacingMd),
            )
        }
    }
}

@Composable
private fun RateGlyph(
    name: String,
    size: Dp,
    color: Color,
    emptyColor: Color,
    fill: Boolean,
    fraction: Float,
    animation: RateAnimation?,
    animate: Boolean,
    modifier: Modifier,
) {
    val scale = remember { Animatable(1f) }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    LaunchedEffect(animation, animate) {
        if (animation == null) {
            scale.snapTo(1f)
        } else {
            scale.animateTo(
                if (animate) animation.scale else 1f,
                tween(animation.durationMillis.coerceAtLeast(0), easing = animation.easing),
            )
        }
    }
    Box(
        modifier.size(size).graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        },
        contentAlignment = Alignment.Center,
    ) {
        @Composable
        fun glyph(tint: Color, glyphModifier: Modifier = Modifier) {
            if (fill) IconFill(name, glyphModifier, size.value.sp, tint)
            else IconOutline(name, glyphModifier, size.value.sp, tint)
        }
        glyph(emptyColor)
        if (fraction > 0f) {
            glyph(color, Modifier.drawWithContent {
                val edge = this.size.width * fraction
                if (rtl) clipRect(left = this.size.width - edge) { this@drawWithContent.drawContent() }
                else clipRect(right = edge) { this@drawWithContent.drawContent() }
            })
        }
    }
}

private val RateElasticEasing = Easing { t ->
    1f - (1f - t).pow(3) * sin((1f - t) * 3.1415927f * 2.5f)
}
