package com.antdm.compose

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme
import kotlin.math.abs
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
    allowClear: Boolean = true,
    allowHalf: Boolean = false,
    allowSwiping: Boolean = true,
    iconName: String = "star",
    filledIcon: Boolean = true,
    iconSize: Dp = 24.dp,
    color: Color = AntTheme.current.colorRateFull,
    emptyColor: Color = AntTheme.current.borderColorBase,
    animation: RateAnimation? = null,
    iconModifier: Modifier = Modifier,
    onRatingStart: (Float) -> Unit = {},
    onRatingEnd: (Float) -> Unit = {},
    character: (@Composable (Color) -> Unit)? = null,
    onChange: (Float) -> Unit = {},
) {
    if (count <= 0) return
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
        val amount = x / width * count
        val step = if (allowHalf) ceil(amount * 2) / 2 else ceil(amount)
        return step.coerceIn(0f, count.toFloat())
    }

    val gestures = if (readOnly) Modifier else Modifier.pointerInput(count, rtl, allowHalf, allowClear, allowSwiping) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            var dragged: Float? = null
            try {
                while (true) {
                    val event = awaitPointerEvent()
                    val pointer = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (pointer.isConsumed) break
                    val distance = pointer.position - down.position
                    if (!pointer.pressed) {
                        if (dragged == null && distance.getDistance() <= viewConfiguration.touchSlop) {
                            val tapped = ratingAt(pointer.position, size.width)
                            reportStart(tapped)
                            val next = if (allowClear && tapped == latestRating) 0f else tapped
                            change(next)
                            interacting = hasAnimation
                            releaseCount++
                            reportEnd(next)
                            pointer.consume()
                        }
                        break
                    }
                    if (dragged == null && abs(distance.y) > viewConfiguration.touchSlop && abs(distance.y) > abs(distance.x)) break
                    if (allowSwiping && (dragged != null || abs(distance.x) > viewConfiguration.touchSlop)) {
                        val next = ratingAt(pointer.position, size.width)
                        if (dragged == null) {
                            reportStart(next)
                            interacting = hasAnimation
                            activeGesture = hasAnimation
                        }
                        if (next != dragged) change(next)
                        dragged = next
                        pointer.consume()
                    }
                }
            } finally {
                dragged?.let {
                    activeGesture = false
                    releaseCount++
                    reportEnd(it)
                }
            }
        }
    }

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
                modifier = iconModifier.padding(iconSize / 8),
                character = character,
                allowHalf = allowHalf,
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
    character: (@Composable (Color) -> Unit)?,
    allowHalf: Boolean,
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
    val colorEasing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)
    val fullColor by animateColorAsState(
        if (fraction >= 1f) color else emptyColor, tween(300, easing = colorEasing), label = "Rate full color",
    )
    val halfColor by animateColorAsState(
        if (fraction >= 0.5f) color else emptyColor, tween(300, easing = colorEasing), label = "Rate half color",
    )
    Box(
        modifier.height(size).graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        },
        contentAlignment = Alignment.Center,
    ) {
        @Composable
        fun glyph(tint: Color) {
            when {
                character != null -> ProvideAntTextStyle(
                    TextStyle(
                        color = tint,
                        fontSize = size.value.sp,
                        lineHeight = size.value.sp,
                        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
                    ),
                ) { character(tint) }
                name == "star" && fill -> RateStar(size, tint)
                fill -> IconFill(name, size = size.value.sp, color = tint)
                else -> IconOutline(name, size = size.value.sp, color = tint)
            }
        }
        glyph(fullColor)
        if (allowHalf) {
            Box(Modifier.matchParentSize().drawWithContent {
                if (rtl) clipRect(left = this.size.width / 2) { this@drawWithContent.drawContent() }
                else clipRect(right = this.size.width / 2) { this@drawWithContent.drawContent() }
            }, contentAlignment = Alignment.Center) {
                glyph(halfColor)
            }
        }
    }
}

@Composable
private fun RateStar(dimension: Dp, tint: Color) {
    val path = remember {
        PathParser().parsePathString("m21 34-10.52 5.53a2 2 0 0 1-2.902-2.108l2.01-11.714-8.511-8.296a2 2 0 0 1 1.108-3.411l11.762-1.71 5.26-10.657a2 2 0 0 1 3.586 0l5.26 10.658L39.815 14a2 2 0 0 1 1.108 3.411l-8.51 8.296 2.009 11.714a2 2 0 0 1-2.902 2.109L21 34Z").toPath()
    }
    Canvas(Modifier.size(dimension * 1.05f, dimension)) {
        scale(size.width / 42f, size.height / 40f, pivot = Offset.Zero) { drawPath(path, tint) }
    }
}

private val RateElasticEasing = Easing { t ->
    1f - (1f - t).pow(3) * sin((1f - t) * 3.1415927f * 2.5f)
}
