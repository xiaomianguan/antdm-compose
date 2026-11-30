package com.antdm.compose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.antdm.compose.internal.RnBackEasing
import com.antdm.compose.theme.AntTheme

/** Shape variant drawn by [CheckboxMark]: square check (Checkbox) or round dot (Radio). */
internal enum class MarkKind { Check, Radio }

/**
 * The 20×20 "wave" box shared by Checkbox and Radio, with the RN entrance animation
 * (300ms back-in-out: inner fill fades in, the check mark rotates 0→45° and scales 0→1).
 */
@Composable
internal fun CheckboxMark(
    checked: Boolean,
    disabled: Boolean,
    indeterminate: Boolean,
    kind: MarkKind,
    checkedColor: Color?,
) {
    val theme = AntTheme.current
    val anim = remember { Animatable(if (checked) 1f else 0f) }
    LaunchedEffect(checked) { anim.animateTo(if (checked) 1f else 0f, tween(300, easing = RnBackEasing)) }
    val v = anim.value
    val primary = checkedColor ?: theme.brandPrimary
    val round = kind == MarkKind.Radio
    val shape = if (round) CircleShape else RoundedCornerShape(2.dp)
    val borderColor = when {
        disabled -> theme.checkboxBorderDisabled
        checked -> primary
        else -> theme.checkboxBorder
    }
    Box(Modifier.size(20.dp).clip(if (round) CircleShape else RoundedCornerShape(0.dp)).padding(2.dp)) {
        Box(
            Modifier.fillMaxSize()
                .background(if (disabled) theme.checkboxFillDisabled else Color.Transparent, shape)
                .border(1.dp, borderColor, shape)
                .clip(shape),
        ) {
            // inner fill (checkbox only; the radio inner is 0×0)
            if (!round) {
                val fill = when {
                    indeterminate -> Color.Transparent
                    disabled -> theme.checkboxFillDisabled
                    else -> primary
                }
                Box(Modifier.fillMaxSize().background(fill.copy(alpha = fill.alpha * v.coerceIn(0f, 1f))))
            }
            Canvas(Modifier.fillMaxSize().padding(1.dp)) {
                val w = size.width; val h = size.height
                if (round) {
                    val s = v
                    if (s > 0f) {
                        val r = 4.dp.toPx()
                        scale(s, s, center) {
                            drawCircle(if (disabled) Color(0x33000000) else primary, r, center)
                        }
                    }
                    return@Canvas
                }
                if (indeterminate) {
                    val s = 1f - v
                    if (s > 0f) {
                        val side = 8.dp.toPx()
                        scale(s, s, center) {
                            drawRect(primary, Offset(center.x - side / 2, center.y - side / 2), androidx.compose.ui.geometry.Size(side, side))
                        }
                    }
                    return@Canvas
                }
                // RN: 6×9 box, right+bottom 2dp borders, bottom at 20% of the inner height.
                val bw = 6.dp.toPx(); val bh = 9.dp.toPx(); val stroke = 2.dp.toPx()
                val left = (w - bw) / 2f
                val bottom = h - h * 0.2f
                val top = bottom - bh
                val pivot = Offset(left + bw / 2, top + bh / 2)
                val color = if (disabled) theme.checkboxBorderDisabled else Color.White
                if (v != 0f) {
                    rotate(45f * v, pivot) {
                        scale(v, v, pivot) {
                            drawRect(color, Offset(left + bw - stroke, top), androidx.compose.ui.geometry.Size(stroke, bh))
                            drawRect(color, Offset(left, bottom - stroke), androidx.compose.ui.geometry.Size(bw, stroke))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Port of RN `Checkbox`. [checked] non-null → controlled. The optional label renders with
 * 8dp horizontal margins like upstream.
 */
@Composable
fun Checkbox(
    modifier: Modifier = Modifier,
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    disabled: Boolean = LocalAntDisabled.current,
    indeterminate: Boolean = false,
    checkedColor: Color? = null,
    onChange: ((Boolean) -> Unit)? = null,
    label: (@Composable () -> Unit)? = null,
) {
    var inner by remember { mutableStateOf(defaultChecked) }
    val isChecked = checked ?: inner
    CheckboxCore(
        modifier, isChecked, disabled, indeterminate, MarkKind.Check, checkedColor,
        onPress = {
            if (!disabled) {
                inner = !isChecked
                onChange?.invoke(!isChecked)
            }
        },
        label = label,
    )
}

@Composable
fun Checkbox(
    text: String,
    modifier: Modifier = Modifier,
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    disabled: Boolean = LocalAntDisabled.current,
    indeterminate: Boolean = false,
    checkedColor: Color? = null,
    onChange: ((Boolean) -> Unit)? = null,
) = Checkbox(modifier, checked, defaultChecked, disabled, indeterminate, checkedColor, onChange) { Text(text) }

@Composable
internal fun CheckboxCore(
    modifier: Modifier,
    checked: Boolean,
    disabled: Boolean,
    indeterminate: Boolean,
    kind: MarkKind,
    checkedColor: Color?,
    onPress: (() -> Unit)?,
    label: (@Composable () -> Unit)?,
) {
    val theme = AntTheme.current
    Row(
        modifier
            .semantics { role = if (kind == MarkKind.Radio) Role.RadioButton else Role.Checkbox }
            .let {
                if (onPress != null) it.clickable(remember { MutableInteractionSource() }, null, enabled = !disabled, onClick = onPress)
                else it
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CheckboxMark(checked, disabled, indeterminate, kind, checkedColor)
        if (label != null) {
            Box(Modifier.padding(horizontal = theme.hSpacingMd)) {
                CompositionLocalProvider(
                    LocalAntTextStyle provides TextStyle(color = if (disabled) theme.colorTextDisabled else theme.colorTextBase),
                ) { label() }
            }
        }
    }
}

/** RN `Checkbox.AgreeItem`: a checkbox whose checked state is red. */
@Composable
fun AgreeItem(
    modifier: Modifier = Modifier,
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    disabled: Boolean = LocalAntDisabled.current,
    onChange: ((Boolean) -> Unit)? = null,
    label: (@Composable () -> Unit)? = null,
) = Checkbox(modifier, checked, defaultChecked, disabled, false, Color.Red, onChange, label)

/**
 * RN `Checkbox.CheckboxItem`: a [ListItem] with the checkbox as thumb (or as extra when
 * [right]); pressing the row toggles it.
 */
@Composable
fun CheckboxItem(
    modifier: Modifier = Modifier,
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    disabled: Boolean = LocalAntDisabled.current,
    indeterminate: Boolean = false,
    right: Boolean = false,
    onChange: ((Boolean) -> Unit)? = null,
    onPress: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    var inner by remember { mutableStateOf(defaultChecked) }
    val isChecked = checked ?: inner
    val toggle = {
        if (!disabled) {
            inner = !isChecked
            onChange?.invoke(!isChecked)
        }
    }
    val mark: @Composable () -> Unit = {
        CheckboxCore(Modifier, isChecked, disabled, indeterminate, MarkKind.Check, null, onPress = { toggle() }, label = null)
    }
    ListItem(
        modifier = modifier,
        disabled = disabled,
        onPress = { toggle(); onPress?.invoke() },
        thumb = if (!right) mark else null,
        extra = if (right) mark else null,
        content = content,
    )
}

/** String label form; the label is single-line with 8dp margins (RN `checkbox_label`). */
@Composable
fun CheckboxItem(
    text: String,
    modifier: Modifier = Modifier,
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    disabled: Boolean = LocalAntDisabled.current,
    indeterminate: Boolean = false,
    right: Boolean = false,
    onChange: ((Boolean) -> Unit)? = null,
    onPress: (() -> Unit)? = null,
) = CheckboxItem(modifier, checked, defaultChecked, disabled, indeterminate, right, onChange, onPress) {
    ItemLabel(text, disabled)
}

@Composable
internal fun ItemLabel(text: String, disabled: Boolean) {
    val theme = AntTheme.current
    Text(
        text,
        Modifier.padding(horizontal = theme.hSpacingMd),
        style = TextStyle(color = if (disabled) theme.colorTextDisabled else theme.colorTextBase),
        maxLines = 1,
    )
}
