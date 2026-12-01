package com.antdm.compose

import androidx.compose.animation.core.CubicBezierEasing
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
import com.antdm.compose.internal.rememberPressState
import com.antdm.compose.internal.rnPressable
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

    val border = 2.dp
    val itemHeight = 31.dp
    val handleSize = 27.dp
    val position by animateFloatAsState(
        if (isChecked) 1f else 0f, tween(200, easing = CssEase), label = "Switch handle",
    )
    val innerScale by animateFloatAsState(
        if (isChecked) 0f else 1f, tween(200, easing = CssEase), label = "Switch track",
    )
    val press = rememberPressState()
    val trackColor = if (isChecked) color ?: trackColorTrue ?: theme.brandPrimary
        else trackColorFalse ?: theme.switchUnchecked
    val shape = RoundedCornerShape(itemHeight)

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
            .alpha(if (disabled) 0.4f else 1f)
            .widthIn(min = 51.dp)
            .height(itemHeight)
            .background(trackColor, shape),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier.matchParentSize().padding(border).scale(innerScale)
                .background(theme.fillBase, shape),
        )
        Box(
            Modifier.fillMaxHeight().padding(
                start = if (isChecked) 8.dp else 34.dp,
                end = if (isChecked) 34.dp else 8.dp,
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
        BoxWithConstraints(Modifier.matchParentSize(), contentAlignment = Alignment.CenterStart) {
            Box(
                Modifier.offset(x = border + (maxWidth - handleSize - border * 2) * position)
                    .size(handleSize)
                    .shadow(3.dp, CircleShape)
                    .background((if (isChecked) thumbTintColor else thumbColor) ?: theme.colorTextBaseInverse, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (isLoading) Spinner(theme.colorTextCaption, 14.dp)
            }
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

private val CssEase = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)
