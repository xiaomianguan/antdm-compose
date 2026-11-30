package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.antdm.compose.internal.hairlineWidth
import com.antdm.compose.internal.sideBorders
import com.antdm.compose.theme.AntTheme

enum class InputItemType { Text, BankCard, Phone, Password, Number, Digit, Email, Url }
enum class InputItemLabelPosition { Left, Top }

/** Legacy labeled input with bank-card and phone-number formatting. */
@Composable
fun InputItem(
    modifier: Modifier = Modifier,
    label: String? = null,
    labelSlot: (@Composable () -> Unit)? = null,
    labelNumber: Int = 4,
    labelPosition: InputItemLabelPosition = InputItemLabelPosition.Left,
    type: InputItemType = InputItemType.Text,
    value: String? = null,
    defaultValue: String = "",
    placeholder: String = "",
    extra: String? = null,
    extraSlot: (@Composable () -> Unit)? = null,
    clear: Boolean = false,
    error: Boolean = false,
    editable: Boolean = true,
    disabled: Boolean = LocalAntDisabled.current,
    maxLength: Int? = null,
    last: Boolean = false,
    autoFocus: Boolean = false,
    focusRequester: FocusRequester? = null,
    textAlign: TextAlign = TextAlign.Start,
    inputStyle: TextStyle = TextStyle.Default,
    onChange: (String) -> Unit = {},
    onFocus: (String) -> Unit = {},
    onBlur: (String) -> Unit = {},
    onSubmit: (String) -> Unit = {},
    onExtraClick: (() -> Unit)? = null,
    onErrorClick: () -> Unit = {},
) {
    val theme = AntTheme.current
    var inner by rememberSaveable { mutableStateOf(defaultValue) }
    val text = value ?: inner
    val labelStyle = TextStyle(color = theme.colorTextBase, fontSize = theme.fontSizeHeading)
    val hasLabel = label != null || labelSlot != null
    val isVertical = hasLabel && labelPosition == InputItemLabelPosition.Top
    val keyboardType = when (type) {
        InputItemType.BankCard, InputItemType.Digit -> KeyboardType.Number
        InputItemType.Phone -> KeyboardType.Phone
        InputItemType.Password -> KeyboardType.Password
        InputItemType.Number -> KeyboardType.Decimal
        InputItemType.Email -> KeyboardType.Email
        InputItemType.Url -> KeyboardType.Uri
        InputItemType.Text -> KeyboardType.Text
    }
    val style = TextStyle(
        color = when {
            disabled -> theme.colorTextDisabled
            error -> Color(0xFFFF5500)
            else -> theme.colorTextBase
        },
        textAlign = textAlign,
    ).merge(inputStyle)
    val transformed = type == InputItemType.BankCard || type == InputItemType.Phone
    Column(
        modifier.fillMaxWidth().background(theme.fillBase).padding(start = theme.hSpacingLg)
            .sideBorders(theme.borderColorBase, bottom = if (last) 0.dp else hairlineWidth())
            .padding(end = theme.hSpacingLg),
    ) {
        if (isVertical) Box(Modifier.padding(top = theme.vSpacingSm)) {
            labelSlot?.invoke() ?: Text(label.orEmpty(), style = labelStyle)
        }
        Row(Modifier.fillMaxWidth().heightIn(min = theme.listItemHeight), verticalAlignment = Alignment.CenterVertically) {
            if (hasLabel && !isVertical) {
                Box(Modifier.padding(end = theme.hSpacingSm).width((theme.fontSizeHeading.value * labelNumber.coerceAtLeast(0) * 1.05f).dp)) {
                    labelSlot?.invoke() ?: Text(label.orEmpty(), style = labelStyle)
                }
            }
            InputImpl(
                modifier = Modifier.weight(1f), value = text, onChangeText = { next ->
                    if (value == null) inner = next
                    onChange(next)
                }, defaultValue = "", placeholder = placeholder,
                allowClear = clear, clearIcon = null, disabled = disabled, readOnly = !editable,
                maxLength = if (transformed) null else maxLength, prefix = null, suffix = null,
                showCount = false, countFormatter = null, status = null,
                type = if (type == InputItemType.Password) InputType.Password else InputType.Text,
                inputStyle = style, inputModifier = if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier,
                selectTextOnFocus = false, autoFocus = autoFocus,
                onFocus = { onFocus(text) }, onBlur = { onBlur(text) }, onSubmitEditing = onSubmit,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Done),
                styles = InputStyles(inputBackground = if (disabled) theme.fillDisabled else null), multiline = null,
                enforceMaxLength = true,
                transformInput = if (transformed) { field -> formatItemValue(field, type, maxLength) } else null,
            )
            if (!extra.isNullOrEmpty() || extraSlot != null) {
                Box(Modifier.padding(start = theme.hSpacingSm).let { m ->
                    if (onExtraClick != null) m.clickable(onClick = onExtraClick) else m
                }) {
                    extraSlot?.invoke() ?: Text(extra.orEmpty(), style = TextStyle(color = theme.colorTextCaption, fontSize = theme.fontSizeSubhead))
                }
            }
            if (error) {
                Icon("info-circle", Modifier.padding(start = theme.hSpacingSm).clickable(role = Role.Button, onClick = onErrorClick),
                    size = IconSize.Sm.value, color = theme.brandError)
            }
        }
    }
}

private fun formatItemValue(field: TextFieldValue, type: InputItemType, length: Int?): TextFieldValue {
    val limit = if (type == InputItemType.Phone) 11 else length?.takeIf { it > 0 } ?: Int.MAX_VALUE
    val digits = field.text.filter { it in '0'..'9' }.take(limit)
    val text = if (type == InputItemType.BankCard) digits.chunked(4).joinToString(" ") else {
        listOf(digits.take(3), digits.drop(3).take(4), digits.drop(7)).filter { it.isNotEmpty() }.joinToString(" ")
    }
    if (text == field.text) return field
    fun cursor(position: Int): Int {
        val target = field.text.take(position).count { it in '0'..'9' }
        if (target == 0) return 0
        var seen = 0
        text.forEachIndexed { index, char ->
            if (char != ' ' && ++seen == target) return index + 1
        }
        return text.length
    }
    return TextFieldValue(text, TextRange(cursor(field.selection.start), cursor(field.selection.end)))
}
