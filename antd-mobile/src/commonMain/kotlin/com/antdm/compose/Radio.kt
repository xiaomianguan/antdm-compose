package com.antdm.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier

internal class RadioGroupContext(val value: Any?, val disabled: Boolean, val onChange: (Any?) -> Unit)

internal val LocalRadioGroup = staticCompositionLocalOf<RadioGroupContext?> { null }

/** An option of [RadioGroup] (`options` prop). */
data class RadioOption(val label: String, val value: Any?, val disabled: Boolean = false)

/**
 * Port of RN `Radio`. Inside a [RadioGroup] the [value] decides the checked state; standalone
 * it behaves like upstream: uncontrolled radios can only become checked, and a `checked`
 * prop is read once as the initial state.
 */
@Composable
fun Radio(
    modifier: Modifier = Modifier,
    value: Any? = null,
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    disabled: Boolean? = null,
    onChange: ((Boolean) -> Unit)? = null,
    label: (@Composable () -> Unit)? = null,
) {
    val group = LocalRadioGroup.current
    val isDisabled = disabled ?: group?.disabled ?: LocalAntDisabled.current
    var inner by remember { mutableStateOf(checked ?: defaultChecked) }
    val isChecked = if (group != null) group.value == value else inner
    CheckboxCore(
        modifier, isChecked, isDisabled, false, MarkKind.Radio, null,
        onPress = {
            if (isDisabled) return@CheckboxCore
            val next = !isChecked
            if (!next) return@CheckboxCore
            if (group != null) {
                onChange?.invoke(true)
                group.onChange(value)
            } else if (checked == null) {
                onChange?.invoke(true)
                inner = true
            }
        },
        label = label,
    )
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
) = Radio(modifier, value, checked, defaultChecked, disabled, onChange) { Text(text) }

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
            Column(modifier) {
                options.forEach { o -> RadioItem(o.label, value = o.value, disabled = o.disabled || disabled) }
            }
        } else {
            Column(modifier) { content() }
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
