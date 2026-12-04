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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.triStateToggleable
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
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

/** Checkbox with optional controlled state, full-width activation and state-aware artwork. */
@Composable
fun Checkbox(
    modifier: Modifier = Modifier,
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    disabled: Boolean = LocalAntDisabled.current,
    indeterminate: Boolean = false,
    checkedColor: Color? = null,
    onChange: ((Boolean) -> Unit)? = null,
    block: Boolean = false,
    iconSize: Dp = 22.dp,
    fontSize: TextUnit = 17.sp,
    gap: Dp = 8.dp,
    icon: (@Composable (checked: Boolean, indeterminate: Boolean) -> Unit)? = null,
    label: (@Composable () -> Unit)? = null,
) {
    var inner by remember { mutableStateOf(defaultChecked) }
    val isChecked = checked ?: inner
    val state = when {
        indeterminate -> ToggleableState.Indeterminate
        isChecked -> ToggleableState.On
        else -> ToggleableState.Off
    }
    val theme = AntTheme.current
    Row(
        modifier.then(if (block) Modifier.fillMaxWidth() else Modifier)
            .triStateToggleable(
                state = state,
                interactionSource = null,
                indication = null,
                enabled = !disabled,
                role = Role.Checkbox,
                onClick = {
                    val next = !isChecked
                    if (checked == null) inner = next
                    onChange?.invoke(next)
                },
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon == null) {
            WebCheckboxMark(isChecked, disabled, indeterminate, checkedColor, iconSize)
        } else {
            Box(Modifier.size(iconSize), contentAlignment = Alignment.Center) { icon(isChecked, indeterminate) }
        }
        if (label != null) {
            Box(Modifier.padding(start = gap).alpha(if (disabled) 0.4f else 1f)) {
                ProvideAntTextStyle(TextStyle(color = theme.colorTextBase, fontSize = fontSize, lineHeight = fontSize * 1.4f)) {
                    label()
                }
            }
        }
    }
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
    block: Boolean = false,
    iconSize: Dp = 22.dp,
    fontSize: TextUnit = 17.sp,
    gap: Dp = 8.dp,
    icon: (@Composable (checked: Boolean, indeterminate: Boolean) -> Unit)? = null,
) = Checkbox(
    modifier, checked, defaultChecked, disabled, indeterminate, checkedColor, onChange,
    block, iconSize, fontSize, gap, icon,
) { Text(text) }

/** Shared selection for checkbox items arranged by the caller. */
class CheckboxGroupScope<T : Any> internal constructor(
    private val selection: Set<T>,
    private val disabled: Boolean,
    private val update: (T, Boolean) -> Unit,
) {
    @Composable
    fun Item(
        value: T,
        text: String,
        modifier: Modifier = Modifier,
        disabled: Boolean = LocalAntDisabled.current,
        block: Boolean = false,
    ) {
        Checkbox(
            text, modifier,
            checked = value in selection,
            disabled = this.disabled || disabled,
            block = block,
            onChange = { update(value, it) },
        )
    }
}

/** A controlled or uncontrolled group of independently selectable values. */
@Composable
fun <T : Any> CheckboxGroup(
    value: Set<T>? = null,
    defaultValue: Set<T> = emptySet(),
    disabled: Boolean = LocalAntDisabled.current,
    onChange: (Set<T>) -> Unit = {},
    content: @Composable CheckboxGroupScope<T>.() -> Unit,
) {
    var inner by remember { mutableStateOf(defaultValue.toSet()) }
    CheckboxGroupScope(value ?: inner, disabled) { item, checked ->
        val current = value ?: inner
        val next = if (checked) current + item else current - item
        if (next != current) {
            if (value == null) inner = next
            onChange(next)
        }
    }.content()
}

private const val WebCheckPath = "M31.5541766,15 L28.0892433,15 L28.0892434,15 C27.971052,15 27.8576674,15.044522 27.7740471,15.1239792 L18.2724722,24.1625319 L13.2248725,19.3630279 L13.2248725,19.3630279 C13.1417074,19.2834412 13.0287551,19.2384807 12.9107898,19.2380079 L9.44474455,19.2380079 L9.44474454,19.2380079 C9.19869815,19.2384085 8.99957935,19.4284738 9,19.66253 C9,19.7747587 9.04719253,19.8823283 9.13066188,19.9616418 L17.0907466,27.5338228 C17.4170809,27.8442545 17.8447695,28 18.2713393,28 L18.2980697,28 C18.7168464,27.993643 19.133396,27.8378975 19.4530492,27.5338228 L31.8693384,15.7236361 L31.8693384,15.7236361 C32.0434167,15.5582251 32.0435739,15.2898919 31.8696892,15.1242941 C31.7860402,15.0446329 31.6725052,15 31.5541421,15 L31.5541766,15 Z"

@Composable
internal fun WebCheckboxMark(checked: Boolean, disabled: Boolean, indeterminate: Boolean, color: Color?, size: Dp) {
    val theme = AntTheme.current
    val primary = color ?: theme.brandPrimary
    val border = if (checked && !disabled) primary else theme.colorIconBase
    val fill = when {
        disabled -> theme.fillGrey
        indeterminate -> theme.fillBase
        checked -> primary
        else -> Color.Transparent
    }
    val glyph = when {
        disabled -> theme.colorIconBase
        indeterminate -> primary
        else -> theme.colorTextBaseInverse
    }
    val check = remember { PathParser().parsePathString(WebCheckPath).toPath() }
    val circle = Modifier.size(size).background(fill, CircleShape)
    val outline = if (fill == border) circle else circle.border(1.dp, border, CircleShape)
    Canvas(outline.padding(1.dp)) {
        if (indeterminate) drawCircle(glyph, radius = this.size.minDimension * 11f / 40f)
        else if (checked) scale(this.size.width / 40f, this.size.height / 40f, Offset.Zero) { drawPath(check, glyph) }
    }
}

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
) = Checkbox(modifier, checked, defaultChecked, disabled, false, Color.Red, onChange, label = label)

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
        Checkbox(checked = isChecked, disabled = disabled, indeterminate = indeterminate, onChange = { toggle() })
    }
    ListItem(
        modifier = modifier,
        disabled = disabled,
        onPress = { toggle(); onPress?.invoke() },
        arrow = null,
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
