package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.internal.hairlineWidth
import com.antdm.compose.internal.sideBorders
import com.antdm.compose.theme.AntTheme
import kotlin.math.roundToInt

/** Legacy TextareaItem, with an overlaid character count and error action. */
@Composable
fun TextareaItem(
    modifier: Modifier = Modifier,
    value: String? = null,
    defaultValue: String = "",
    placeholder: String = "",
    rows: Int = 1,
    count: Int = 0,
    maxLength: Int? = null,
    autoHeight: Boolean = false,
    clear: Boolean = true,
    editable: Boolean = true,
    disabled: Boolean = LocalAntDisabled.current,
    error: Boolean = false,
    last: Boolean = false,
    inputStyle: TextStyle = TextStyle.Default,
    onErrorClick: () -> Unit = {},
    onChange: (String) -> Unit = {},
) {
    val theme = AntTheme.current
    var inner by rememberSaveable { mutableStateOf(defaultValue) }
    val text = value ?: inner
    val limit = maxLength?.takeIf { it > 0 } ?: count.takeIf { it > 0 }
    val hasCount = rows > 1 && count > 0
    val fieldStyle = TextStyle(
        color = if (error) Color(0xFFFF5500) else theme.colorTextBase,
        lineHeight = (1.3f * theme.fontSizeHeading.value).roundToInt().sp,
    ).merge(inputStyle)
    val height = when {
        autoHeight -> 45.dp
        rows > 1 -> (rows * 24).dp
        else -> maxOf(45.dp, theme.listItemHeight)
    }
    fun changed(next: String) {
        if (value == null) inner = next
        onChange(next)
    }

    Box(
        modifier.fillMaxWidth().heightIn(min = height)
            .background(theme.fillBase)
            .sideBorders(theme.borderColorBase, bottom = if (last) 0.dp else hairlineWidth()),
    ) {
        val fieldModifier = Modifier.fillMaxWidth().padding(
            start = theme.hSpacingMd,
            end = if (error) theme.hSpacingLg * 3 else theme.hSpacingMd,
        )
        InputImpl(
            modifier = fieldModifier, value = text, onChangeText = ::changed, defaultValue = "",
            placeholder = placeholder, allowClear = clear, clearIcon = null,
            disabled = disabled, readOnly = !editable, maxLength = limit, prefix = null, suffix = null,
            showCount = false, countFormatter = null, status = null, type = InputType.Text,
            inputStyle = fieldStyle, inputModifier = Modifier,
            selectTextOnFocus = false, autoFocus = false, onFocus = null, onBlur = null,
            onSubmitEditing = null, keyboardOptions = null, styles = InputStyles(),
            multiline = if (rows > 1 || autoHeight) Multiline(rows, if (autoHeight) AutoSize() else null) else null,
            enforceMaxLength = true,
        )
        if (error) {
            Icon(
                "info-circle",
                Modifier.align(Alignment.TopEnd).padding(end = 18.dp, top = 12.dp)
                    .clickable(role = Role.Button, onClick = onErrorClick),
                color = theme.brandError,
            )
        }
        if (hasCount) {
            Text("${text.length} / $count", Modifier.align(Alignment.BottomEnd).padding(theme.hSpacingMd))
        }
    }
}
