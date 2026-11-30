package com.antdm.compose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.internal.RnDefaultEasing
import com.antdm.compose.internal.rememberPressState
import com.antdm.compose.internal.rnPressable
import com.antdm.compose.theme.AntTheme
import com.antdm.compose.theme.hexAlpha
import kotlinx.coroutines.launch

/**
 * Port of RN `Switch` (antd's own animated switch, not the platform one).
 *
 * [onChange] may suspend: like a returned Promise in RN, the switch shows a loading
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
    onChange: (suspend (Boolean) -> Unit)? = null,
) {
    val theme = AntTheme.current
    val haptics = LocalAntHaptics.current
    var innerChecked by remember { mutableStateOf(defaultChecked) }
    val isChecked = checked ?: innerChecked
    var innerLoading by remember { mutableStateOf(false) }
    val isLoading = loading ?: innerLoading
    val mergedDisabled = disabled || isLoading
    val scope = rememberCoroutineScope()

    val padding = 11f
    val trackPadding = 5f
    val border = 2f
    val itemHeight = 31f

    val anim = remember { Animatable(if (isChecked) 1f else 0f) }
    val anim2 = remember { Animatable(0f) }
    LaunchedEffect(isChecked) {
        if (isChecked) {
            launch { anim.animateTo(1f, tween(200, easing = RnDefaultEasing)) }
            launch { anim2.animateTo(0f, tween(200, easing = RnDefaultEasing)) }
        } else {
            anim.animateTo(0f, tween(200, easing = RnDefaultEasing))
        }
    }
    val press = rememberPressState(
        onPressIn = { scope.launch { anim2.animateTo(1f, tween(200, easing = RnDefaultEasing)) } },
        onPressOut = { scope.launch { anim2.animateTo(0f, tween(200, easing = RnDefaultEasing)) } },
    )

    val custom = trackColorTrue != null || trackColorFalse != null || color != null
    val trackColor: Color = if (isChecked) color ?: trackColorTrue ?: theme.brandPrimary else trackColorFalse ?: theme.switchUnchecked
    val bg = when {
        custom -> trackColor
        isChecked && mergedDisabled -> theme.brandPrimary.hexAlpha(0x66)
        !isChecked && mergedDisabled -> theme.switchUncheckedDisabled
        isChecked -> theme.brandPrimary
        else -> theme.switchUnchecked
    }
    val trackAlpha = if (custom && mergedDisabled) 0.6f else 1f

    fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t
    val v = anim.value
    val handleSize = itemHeight - border * 2
    val handleWidth = lerp(handleSize, handleSize + trackPadding, anim2.value)
    val sideOffset = if (isChecked) lerp(padding, border, v) else lerp(border, padding, v)
    val marginLeft = lerp(itemHeight - border, border, v)
    val marginRight = lerp(border, itemHeight - border, v)
    val shape = RoundedCornerShape(31.dp)

    Box(
        modifier
            .semantics {
                role = Role.Switch
                toggleableState = ToggleableState(isChecked)
            }
            .rnPressable(press, enabled = !mergedDisabled) {
                val next = !isChecked
                innerChecked = next
                val cb = onChange
                if (cb != null) {
                    scope.launch {
                        innerLoading = true
                        try { cb(next) } finally { innerLoading = false }
                    }
                }
                haptics?.invoke(HapticsComponent.Switch)
            }
            .alpha(trackAlpha)
            .width(55.dp)
            .height(itemHeight.dp)
            .background(bg, shape),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier.fillMaxHeight().padding(start = marginLeft.dp, end = marginRight.dp),
            contentAlignment = Alignment.Center,
        ) {
            ProvideAntTextStyle(TextStyle(color = Color.White, fontSize = 12.sp, textAlign = TextAlign.Center)) {
                if (isChecked) checkedChildren?.invoke() else unCheckedChildren?.invoke()
            }
        }
        Box(
            Modifier
                .align(if (isChecked) Alignment.CenterEnd else Alignment.CenterStart)
                .offset(x = if (isChecked) (-sideOffset).dp else sideOffset.dp)
                .size(width = handleWidth.dp, height = handleSize.dp)
                .shadow(10.dp, CircleShape, ambientColor = Color(0, 35, 11), spotColor = Color(0, 35, 11))
                .background((if (isChecked) thumbTintColor else thumbColor) ?: Color.White, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (isLoading) Box(Modifier.alpha(0.4f)) { Spinner(trackColor, 18.dp) }
        }
    }
}

/** Convenience for plain-text switch labels (RN `checkedChildren="开"`). */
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
