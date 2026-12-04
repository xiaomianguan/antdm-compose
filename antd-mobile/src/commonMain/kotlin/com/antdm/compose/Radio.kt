package com.antdm.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme

internal class RadioGroupContext(val value: Any?, val disabled: Boolean, val onChange: (Any?) -> Unit)

internal val LocalRadioGroup = staticCompositionLocalOf<RadioGroupContext?> { null }

/** An option of [RadioGroup] (`options` prop). */
data class RadioOption(val label: String, val value: Any?, val disabled: Boolean = false)

/** Single-choice control. Provide [value] to participate in an enclosing [RadioGroup]. */
@Composable
fun Radio(
    modifier: Modifier = Modifier,
    value: Any? = null,
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    disabled: Boolean? = null,
    onChange: ((Boolean) -> Unit)? = null,
    block: Boolean = false,
    iconSize: Dp = 22.dp,
    fontSize: TextUnit = 17.sp,
    gap: Dp = 8.dp,
    icon: (@Composable (checked: Boolean) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    label: (@Composable () -> Unit)? = null,
) {
    val enclosingGroup = LocalRadioGroup.current
    val group = enclosingGroup?.takeIf { value != null }
    val isDisabled = (disabled ?: LocalAntDisabled.current) || group?.disabled == true
    var inner by remember { mutableStateOf(defaultChecked) }
    val isChecked = if (group != null) group.value == value else checked ?: inner
    val theme = AntTheme.current
    Row(
        modifier.then(if (block) Modifier.fillMaxWidth() else Modifier)
            .selectable(
                selected = isChecked,
                interactionSource = null,
                indication = null,
                enabled = !isDisabled,
                role = Role.RadioButton,
                onClick = {
                    onClick?.invoke()
                    if (!isChecked) {
                        if (group != null) group.onChange(value)
                        else if (checked == null) inner = true
                        onChange?.invoke(true)
                    }
                },
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon == null) {
            WebCheckboxMark(isChecked, isDisabled, indeterminate = false, color = null, size = iconSize)
        } else {
            Box(Modifier.size(iconSize), contentAlignment = Alignment.Center) { icon(isChecked) }
        }
        if (label != null) {
            Box(Modifier.padding(start = gap).alpha(if (isDisabled) 0.4f else 1f)) {
                ProvideAntTextStyle(
                    TextStyle(color = theme.colorTextBase, fontSize = fontSize, lineHeight = fontSize * 1.4f),
                    content = label,
                )
            }
        }
    }
}

@Composable
fun Radio(
    text: String,
    modifier: Modifier = Modifier,
    value: Any? = null,
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    disabled: Boolean? = null,
    onChange: ((Boolean) -> Unit)? = null,
    block: Boolean = false,
    iconSize: Dp = 22.dp,
    fontSize: TextUnit = 17.sp,
    gap: Dp = 8.dp,
    icon: (@Composable (checked: Boolean) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) = Radio(
    modifier, value, checked, defaultChecked, disabled, onChange,
    block, iconSize, fontSize, gap, icon, onClick,
) { Text(text) }

/**
 * RN `Radio.RadioItem`: a [ListItem] with the radio as extra (or thumb when [left]).
 */
@Composable
fun RadioItem(
    text: String,
    modifier: Modifier = Modifier,
    value: Any? = null,
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    disabled: Boolean? = null,
    left: Boolean = false,
    onChange: ((Boolean) -> Unit)? = null,
    onPress: (() -> Unit)? = null,
) = RadioItem(modifier, value, checked, defaultChecked, disabled, left, onChange, onPress) {
    val group = LocalRadioGroup.current
    ItemLabel(text, disabled ?: group?.disabled ?: LocalAntDisabled.current)
}

@Composable
fun RadioItem(
    modifier: Modifier = Modifier,
    value: Any? = null,
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    disabled: Boolean? = null,
    left: Boolean = false,
    onChange: ((Boolean) -> Unit)? = null,
    onPress: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val group = LocalRadioGroup.current
    val isDisabled = disabled ?: group?.disabled ?: LocalAntDisabled.current
    var inner by remember { mutableStateOf(checked ?: defaultChecked) }
    val isChecked = if (group != null) group.value == value else inner
    val press = {
        if (!isDisabled && !isChecked) {
            if (group != null) {
                onChange?.invoke(true); group.onChange(value)
            } else if (checked == null) {
                onChange?.invoke(true); inner = true
            }
        }
    }
    val mark: @Composable () -> Unit = {
        CheckboxCore(Modifier, isChecked, isDisabled, false, MarkKind.Radio, null, onPress = { press() }, label = null)
    }
    ListItem(
        modifier = modifier,
        disabled = isDisabled,
        onPress = { press(); onPress?.invoke() },
        thumb = if (left) mark else null,
        extra = if (!left) mark else null,
        content = content,
    )
}

/**
 * RN `Radio.Group`. Children [Radio]/[RadioItem]s are checked by `value`; [options] renders
 * a [RadioItem] per option. [value] non-null → controlled.
 */
@Composable
fun RadioGroup(
    modifier: Modifier = Modifier,
    value: Any? = null,
    defaultValue: Any? = null,
    onChange: ((Any?) -> Unit)? = null,
    options: kotlin.collections.List<RadioOption>? = null,
    disabled: Boolean = LocalAntDisabled.current,
    controlled: Boolean = value != null,
    content: @Composable () -> Unit = {},
) {
    var inner by remember { mutableStateOf(defaultValue) }
    val current = if (controlled) value else inner
    val ctx = RadioGroupContext(current, disabled) { v ->
        val last = current
        if (!controlled) inner = v
        if (v != last) onChange?.invoke(v)
    }
    CompositionLocalProvider(LocalRadioGroup provides ctx) {
        if (!options.isNullOrEmpty()) {
            Column(modifier.selectableGroup()) {
                options.forEach { o -> RadioItem(o.label, value = o.value, disabled = o.disabled || disabled) }
            }
        } else {
            Column(modifier.selectableGroup()) { content() }
        }
    }
}

/** String options (RN `options={['Apple', 'Pear']}`). */
@Composable
fun RadioGroup(
    options: kotlin.collections.List<String>,
    modifier: Modifier = Modifier,
    value: Any? = null,
    onChange: ((Any?) -> Unit)? = null,
    disabled: Boolean = LocalAntDisabled.current,
) = RadioGroup(modifier, value, null, onChange, options.map { RadioOption(it, it) }, disabled)
