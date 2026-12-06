package com.antdm.compose

import com.antdm.compose.theme.AntPalette
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.launch

/**
 * Ant Design Mobile switch with an animated track and handle.
 *
 * [onChange] may suspend: like a returned Promise, the switch shows a loading
 * spinner until it completes. [checked] non-null → controlled.
 */
@Composable
fun Switch(
    modifier: Modifier = Modifier,
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    disabled: Boolean = LocalAntDisabled.current,
    loading: Boolean? = null,
    color: Color? = null,
    trackColorTrue: Color? = null,
    trackColorFalse: Color? = null,
    thumbColor: Color? = null,
    thumbTintColor: Color? = null,
    checkedChildren: (@Composable () -> Unit)? = null,
    unCheckedChildren: (@Composable () -> Unit)? = null,
    width: Dp = 51.dp,
    height: Dp = 31.dp,
    borderWidth: Dp = 2.dp,
    beforeChange: (suspend (Boolean) -> Boolean)? = null,
    onChange: (suspend (Boolean) -> Unit)? = null,
) {
    val theme = AntTheme.current
    val haptics = LocalAntHaptics.current
    var innerChecked by remember { mutableStateOf(defaultChecked) }
    val isChecked = checked ?: innerChecked
    var innerLoading by remember { mutableStateOf(false) }
    val isLoading = loading == true || innerLoading
    val mergedDisabled = disabled || isLoading
    val scope = rememberCoroutineScope()

    val itemHeight = height.coerceAtLeast(1.dp)
    val border = borderWidth.coerceIn(0.dp, itemHeight / 2)
    val handleSize = itemHeight - border * 2
    val labelInset = itemHeight - border + 5.dp
    val position by animateFloatAsState(
        if (isChecked) 1f else 0f, tween(200, easing = CssEase), label = "Switch handle",
    )
    val innerScale by animateFloatAsState(
        if (isChecked) 0f else 1f, tween(200, easing = CssEase), label = "Switch track",
    )
    val trackColor = if (isChecked) color ?: trackColorTrue ?: theme.brandPrimary
        else trackColorFalse ?: theme.switchUnchecked
    val shape = RoundedCornerShape(31.dp)

    Box(
        modifier
            .toggleable(
                value = isChecked,
                interactionSource = null,
                indication = null,
                enabled = !mergedDisabled,
                role = Role.Switch,
            ) { next ->
                if (!innerLoading) {
                    if (beforeChange != null || onChange != null) {
                        innerLoading = true
                        scope.launch {
                            try {
                                if (beforeChange?.invoke(next) != false) {
                                    innerChecked = next
                                    onChange?.invoke(next)
                                    haptics?.invoke(HapticsComponent.Switch)
                                }
                            } finally {
                                innerLoading = false
                            }
                        }
                    } else {
                        innerChecked = next
                        haptics?.invoke(HapticsComponent.Switch)
                    }
                }
            }
            .alpha(if (mergedDisabled) 0.4f else 1f)
            .widthIn(min = width.coerceAtLeast(0.dp))
            .height(itemHeight)
            .clip(shape)
            .background(trackColor),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier.matchParentSize().padding(border).scale(innerScale)
                .background(theme.fillBase, CircleShape),
        )
        Box(
            Modifier.align(Alignment.Center).fillMaxHeight().padding(
                start = labelInset + (8.dp - labelInset) * position,
                end = 8.dp + (labelInset - 8.dp) * position,
            ),
            contentAlignment = Alignment.Center,
        ) {
            ProvideAntTextStyle(
                TextStyle(
                    color = if (isChecked) theme.colorTextBaseInverse else theme.colorTextCaption,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                ),
            ) {
                if (isChecked) checkedChildren?.invoke() else unCheckedChildren?.invoke()
            }
        }
        BoxWithConstraints(Modifier.matchParentSize(), contentAlignment = Alignment.TopStart) {
            val trackWidth = maxWidth
            Box(
                Modifier
                    .offset {
                        val left = border + (trackWidth - handleSize - border * 2) * position
                        IntOffset(left.roundToPx(), border.roundToPx())
                    }
                    .size(handleSize)
                    .dropShadow(CircleShape, Shadow(1.dp, color = Color.Black.copy(alpha = 0.20f)))
                    .dropShadow(
                        CircleShape,
                        Shadow(9.5.dp, color = Color.Black.copy(alpha = 0.08f), offset = DpOffset(0.dp, 2.dp)),
                    )
                    .dropShadow(
                        CircleShape,
                        Shadow(1.dp, color = Color.Black.copy(alpha = 0.10f), offset = DpOffset((-1).dp, 2.dp)),
                    )
                    .background((if (isChecked) thumbTintColor else thumbColor) ?: theme.colorTextBaseInverse, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (isLoading) SwitchLoadingIcon()
            }
        }
    }
}

/** Convenience for plain-text switch labels (web `checkedText="开"`). */
@Composable
fun Switch(
    checkedText: String,
    unCheckedText: String,
    modifier: Modifier = Modifier,
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    disabled: Boolean = LocalAntDisabled.current,
    onChange: (suspend (Boolean) -> Unit)? = null,
) = Switch(
    modifier = modifier, checked = checked, defaultChecked = defaultChecked, disabled = disabled, onChange = onChange,
    checkedChildren = { Text(checkedText) }, unCheckedChildren = { Text(unCheckedText) },
)

private val CssEase = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)

/** The Switch-specific 28-unit spinner artwork from the web component. */
@Composable
private fun SwitchLoadingIcon() {
    val path = remember { PathParser().parsePathString("M17.9996753,31.5 C10.5556724,31.5 4.5,25.4443275 4.5,18.0003247 C4.5,10.5563219 10.5556724,4.5 17.9996753,4.5 C18.5355492,4.5 18.9702974,4.93474816 18.9702974,5.47062208 C18.9702974,6.006496 18.5355492,6.44124416 17.9996753,6.44124416 C11.6261524,6.44124416 6.44124416,11.6267709 6.44124416,18.0002938 C6.44124416,24.3738167 11.6261524,29.5587249 17.9996753,29.5587249 C24.3731982,29.5587249 29.5587249,24.3738167 29.5587249,18.0002938 C29.5587249,14.7964616 28.2778291,11.8169616 25.9523687,9.61220279 C25.5637302,9.24317094 25.5473089,8.62893223 25.9157222,8.23967523 C26.2841356,7.84976878 26.8989928,7.83461537 27.2882498,8.20302872 C30.0042351,10.7787368 31.5,14.2580826 31.5,18.0002938 C31.5,25.4443275 25.4436781,31.5 17.9996753,31.5 Z").toPath() }
    val cycle = rememberInfiniteTransition(label = "Switch spinner")
    val angle by cycle.animateFloat(0f, 360f, infiniteRepeatable(tween(1000, easing = LinearEasing)), label = "Rotation")
    Canvas(Modifier.size(14.dp)) {
        rotate(angle) {
            scale(size.width / 28f, size.height / 28f, pivot = Offset.Zero) {
                translate(-4f, -4f) { drawPath(path, AntPalette.light.blue[5]) }
            }
        }
    }
}
