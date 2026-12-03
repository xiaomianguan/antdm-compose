package com.antdm.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.antdm.compose.theme.AntTheme
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.round
import kotlin.math.roundToInt

@Composable
fun Slider(
    modifier: Modifier = Modifier,
    value: Float? = null,
    min: Float = 0f,
    max: Float = 100f,
    defaultValue: Float = min,
    step: Float = 1f,
    marks: Map<Float, String> = emptyMap(),
    ticks: Boolean = false,
    disabled: Boolean = LocalAntDisabled.current,
    disabledStep: Boolean = false,
    tapToSeek: Boolean = true,
    popover: Boolean = false,
    residentPopover: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
    renderPopover: (@Composable (Float) -> Unit)? = null,
    fillColor: Color = AntTheme.current.brandPrimary,
    onChange: (Float) -> Unit = {},
    onAfterChange: (Float) -> Unit = {},
    onSlidingStart: (Float) -> Unit = {},
    onSlidingComplete: (Float) -> Unit = {},
) {
    SliderTrack(
        modifier, value?.let { min to it }, min to defaultValue, false, min, max, step, marks, ticks,
        disabled, disabledStep, tapToSeek, popover, residentPopover, icon, renderPopover, fillColor,
        { onChange(it.second) }, { value, _ -> onAfterChange(value.second) },
        { value, _ -> onSlidingStart(value.second) }, { value, _ -> onSlidingComplete(value.second) },
    )
}

/** Two-thumb form of [Slider]. The returned pair is ordered from low to high. */
@Composable
fun RangeSlider(
    modifier: Modifier = Modifier,
    value: Pair<Float, Float>? = null,
    min: Float = 0f,
    max: Float = 100f,
    defaultValue: Pair<Float, Float> = min to min,
    step: Float = 1f,
    marks: Map<Float, String> = emptyMap(),
    ticks: Boolean = false,
    disabled: Boolean = LocalAntDisabled.current,
    disabledStep: Boolean = false,
    tapToSeek: Boolean = true,
    popover: Boolean = false,
    residentPopover: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
    renderPopover: (@Composable (Float) -> Unit)? = null,
    fillColor: Color = AntTheme.current.brandPrimary,
    onChange: (Pair<Float, Float>) -> Unit = {},
    onAfterChange: (Pair<Float, Float>, Int) -> Unit = { _, _ -> },
    onSlidingStart: (Pair<Float, Float>, Int) -> Unit = { _, _ -> },
    onSlidingComplete: (Pair<Float, Float>, Int) -> Unit = { _, _ -> },
) {
    SliderTrack(
        modifier, value, defaultValue, true, min, max, step, marks, ticks, disabled, disabledStep,
        tapToSeek, popover, residentPopover, icon, renderPopover, fillColor, onChange, onAfterChange,
        onSlidingStart, onSlidingComplete,
    )
}

@Composable
private fun SliderTrack(
    modifier: Modifier,
    value: Pair<Float, Float>?,
    defaultValue: Pair<Float, Float>,
    range: Boolean,
    min: Float,
    max: Float,
    step: Float,
    marks: Map<Float, String>,
    ticks: Boolean,
    disabled: Boolean,
    disabledStep: Boolean,
    tapToSeek: Boolean,
    popover: Boolean,
    residentPopover: Boolean,
    icon: (@Composable () -> Unit)?,
    renderPopover: (@Composable (Float) -> Unit)?,
    fillColor: Color,
    onChange: (Pair<Float, Float>) -> Unit,
    onAfterChange: (Pair<Float, Float>, Int) -> Unit,
    onSlidingStart: (Pair<Float, Float>, Int) -> Unit,
    onSlidingComplete: (Pair<Float, Float>, Int) -> Unit,
) {
    require(min.isFinite() && max.isFinite() && min <= max)
    val theme = AntTheme.current
    val haptics = LocalAntHaptics.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val span = max - min
    val increment = step.takeIf { it.isFinite() && it > 0 } ?: 1f
    val stepCount = floor(span / increment).toInt().coerceAtMost(10_000)
    val points = remember(min, max, increment, marks, ticks) {
        when {
            marks.isNotEmpty() -> marks.keys.filter { it in min..max }.sorted()
            ticks -> (0..stepCount).map { index -> min + index * increment }
            else -> emptyList()
        }
    }
    fun normalize(position: Float): Float {
        val bounded = position.coerceIn(min, max)
        if (disabledStep) return bounded
        if (points.isNotEmpty()) return points.asReversed().minBy { abs(it - bounded) }
        return (min + round((bounded - min) / increment) * increment).coerceIn(min, max)
    }
    fun fraction(number: Float): Float {
        val startFraction = if (span == 0f) 0f else (number - min) / span
        return if (rtl) 1f - startFraction else startFraction
    }
    fun sorted(pair: Pair<Float, Float>) =
        minOf(pair.first, pair.second).coerceIn(min, max) to maxOf(pair.first, pair.second).coerceIn(min, max)

    var inner by remember { mutableStateOf(sorted(defaultValue)) }
    var draft by remember { mutableStateOf<Pair<Float, Float>?>(null) }
    var sliding by remember { mutableStateOf<Int?>(null) }
    val current = sorted(draft ?: value ?: inner)
    val currentRef by rememberUpdatedState(current)
    val controlled by rememberUpdatedState(value != null)
    val change by rememberUpdatedState(onChange)
    val start by rememberUpdatedState(onSlidingStart)
    val after by rememberUpdatedState(onAfterChange)
    val complete by rememberUpdatedState(onSlidingComplete)
    val feedback by rememberUpdatedState(haptics)
    fun setThumb(old: Pair<Float, Float>, index: Int, raw: Float): Pair<Float, Float> {
        val number = normalize(raw)
        val next = if (index == 0) minOf(number, old.second) to old.second
        else old.first to maxOf(number, old.first)
        if (next != old) {
            draft = next
            if (!controlled) inner = next
            change(next)
            feedback?.invoke(HapticsComponent.Slider)
        }
        return next
    }
    fun finish(next: Pair<Float, Float>, index: Int) {
        draft = null
        sliding = null
        val publicIndex = if (range) index else 0
        after(next, publicIndex)
        complete(next, publicIndex)
    }

    val fill = if (disabled) lerp(fillColor, Color.White, 0.6f) else fillColor
    Column(modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 5.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth().height(19.dp)) {
            val thumbWidth = 32.dp
            val thumbPx = with(LocalDensity.current) { thumbWidth.toPx() }
            val boxPx = with(LocalDensity.current) { maxWidth.toPx() }
            val trackPx = boxPx.coerceAtLeast(1f)
            val trackWidth = maxWidth
            fun localX(number: Float) = fraction(number) * trackPx
            fun raw(x: Float): Float {
                val coefficient = (x / trackPx).coerceIn(0f, 1f)
                return min + (if (rtl) 1 - coefficient else coefficient) * span
            }
            fun closest(x: Float, pair: Pair<Float, Float>): Int =
                if (range && abs(localX(pair.first) - x) < abs(localX(pair.second) - x)) 0 else 1

            val input = if (disabled || span == 0f) Modifier else Modifier
                .pointerInput(min, max, increment, points, disabledStep, range, rtl, tapToSeek, boxPx) {
                    if (tapToSeek) detectTapGestures { position ->
                        val old = currentRef
                        val index = closest(position.x, old)
                        start(old, if (range) index else 0)
                        finish(setThumb(old, index, raw(position.x)), index)
                    }
                }
                .pointerInput(min, max, increment, points, disabledStep, range, rtl, tapToSeek, boxPx) {
                    var selectedIndex: Int? = null
                    var last = currentRef
                    detectHorizontalDragGestures(
                        onDragStart = { position ->
                            last = currentRef
                            val index = closest(position.x, last)
                            val number = if (index == 0) last.first else last.second
                            if (tapToSeek || abs(localX(number) - position.x) <= thumbPx / 2) {
                                selectedIndex = index
                                sliding = index
                                start(last, if (range) index else 0)
                            }
                        },
                        onHorizontalDrag = { change, _ ->
                            selectedIndex?.let { index -> last = setThumb(last, index, raw(change.position.x)) }
                        },
                        onDragEnd = {
                            selectedIndex?.let { finish(last, it) }
                            selectedIndex = null
                        },
                        onDragCancel = {
                            draft = null
                            sliding = null
                            selectedIndex = null
                        },
                    )
                }

            Box(Modifier.fillMaxSize().then(input)) {
                Canvas(Modifier.fillMaxSize()) {
                    val y = size.height / 2
                    val trackStart = localX(min)
                    val trackEnd = localX(max)
                    fun segment(from: Float, to: Float, color: Color) {
                        drawLine(color, Offset(from, y), Offset(to, y), 3.dp.toPx(), StrokeCap.Round)
                    }
                    segment(trackStart, trackEnd, theme.fillGrey)
                    segment(localX(current.first), localX(current.second), fill)
                    if (ticks) points.forEach { point ->
                        drawCircle(
                            if (point >= current.first && point <= current.second) fill else theme.fillGrey,
                            radius = 3.5.dp.toPx(), center = Offset(localX(point), y),
                        )
                    }
                }
                val indices = if (range) 0..1 else 1..1
                indices.forEach { index ->
                    val number = if (index == 0) current.first else current.second
                    Box(
                        Modifier.align(Alignment.CenterStart).offset {
                            val start = (trackWidth.toPx() * if (rtl) 1f - fraction(number) else fraction(number)).roundToInt()
                            IntOffset(start - (thumbWidth / 2).roundToPx(), 0)
                        }.requiredSize(thumbWidth).semantics {
                            progressBarRangeInfo = ProgressBarRangeInfo(number, min..max, if (disabledStep) 0 else (stepCount - 1).coerceAtLeast(0))
                            if (disabled) disabled()
                            else setProgress { next ->
                                val old = currentRef
                                val updated = setThumb(old, index, next)
                                finish(updated, index)
                                updated != old
                            }
                        },
                        contentAlignment = Alignment.Center,
                    ) {
                        SliderThumb(fillColor, disabled, icon)
                        if ((popover || renderPopover != null) && (residentPopover || sliding == index)) {
                            val shift = with(LocalDensity.current) { 34.dp.roundToPx() }
                            Popup(alignment = Alignment.TopCenter, offset = IntOffset(0, -shift)) {
                                Box(Modifier.background(Color(0xE6000000), RoundedCornerShape(4.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                                    if (renderPopover != null) renderPopover(number)
                                    else Text(sliderLabel(number), style = TextStyle(color = Color.White))
                                }
                            }
                        }
                    }
                }
            }
        }
        if (marks.isNotEmpty()) {
            Layout(modifier = Modifier.padding(top = 10.dp), content = {
                points.forEach { point ->
                    Text(marks[point].orEmpty(), Modifier.alpha(if (disabled) 0.4f else 1f),
                        style = TextStyle(color = theme.colorTextBase, fontSize = 11.sp))
                }
            }) { children, constraints ->
                val width = constraints.maxWidth
                val track = width.toFloat()
                val boxes = children.map { it.measure(constraints.copy(minWidth = 0)) }
                layout(width, boxes.maxOfOrNull { it.height } ?: 0) {
                    boxes.forEachIndexed { index, box ->
                        val center = track * fraction(points[index])
                        box.place((center - box.width / 2).roundToInt(), 0)
                    }
                }
            }
        }
    }
}

@Composable
private fun SliderThumb(color: Color, disabled: Boolean, icon: (@Composable () -> Unit)?) {
    Box(
        Modifier.size(28.dp).dropShadow(
            CircleShape,
            Shadow(radius = 2.5.dp, color = Color.Black.copy(alpha = if (disabled) 0.06f else 0.12f),
                offset = DpOffset(0.dp, 2.dp)),
        ).background(Color.White, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.alpha(if (disabled) 0.4f else 1f), contentAlignment = Alignment.Center) {
            if (icon != null) ProvideAntTextStyle(TextStyle(color = color)) { icon() }
            else Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf(8.dp, 12.dp, 8.dp).forEach { height ->
                    Box(Modifier.width(2.dp).height(height).background(color, CircleShape))
                }
            }
        }
    }
}

private fun sliderLabel(number: Float): String = number.toString().removeSuffix(".0")
