package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import com.antdm.compose.locale.AntLocale
import com.antdm.compose.theme.AntTheme

/** Controlled when value is supplied, otherwise initialized from defaultValue. */
@Composable
fun SearchBar(
    modifier: Modifier = Modifier,
    value: String? = null,
    defaultValue: String = "",
    placeholder: String = "",
    onChange: (String) -> Unit = {},
    onSubmit: (String) -> Unit = {},
    onFocus: () -> Unit = {},
    onBlur: () -> Unit = {},
    onCancel: ((String) -> Unit)? = null,
    showCancelButton: Boolean = false,
    cancelText: String? = null,
    disabled: Boolean = false,
    autoFocus: Boolean = false,
    maxLength: Int? = null,
    inputStyle: TextStyle = TextStyle.Default,
    clearable: Boolean = true,
    clearOnCancel: Boolean = true,
    onlyShowClearWhenFocus: Boolean = false,
    onClear: () -> Unit = {},
    cancelButtonVisible: ((focused: Boolean, value: String) -> Boolean)? = null,
) {
    val theme = AntTheme.current
    val locale = AntLocale.current
    var inner by remember { mutableStateOf(defaultValue) }
    val current = value ?: inner
    var focused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(autoFocus) { if (autoFocus) focusRequester.requestFocus() }
    val focusManager = LocalFocusManager.current
    fun update(next: String) {
        if (next == current) return
        if (value == null) inner = next
        onChange(next)
    }
    fun clear() {
        update("")
        onClear()
    }
    fun submit() {
        focusManager.clearFocus()
        onSubmit(current)
    }
    val shape = RoundedCornerShape(6.dp)
    Row(
        modifier.fillMaxWidth().height(theme.searchBarHeight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = current,
            onValueChange = { update(if (maxLength != null) it.take(maxLength.coerceAtLeast(0)) else it) },
            enabled = !disabled,
            singleLine = true,
            textStyle = currentTextStyle(
                TextStyle(color = theme.colorTextBase, fontSize = theme.searchBarFontSize).merge(inputStyle),
            ),
            cursorBrush = SolidColor(theme.brandPrimary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { submit() }, onDone = { submit() }),
            modifier = Modifier.weight(1f).height(theme.searchBarInputHeight)
                .focusRequester(focusRequester)
                .onFocusChanged {
                    if (it.isFocused != focused) {
                        focused = it.isFocused
                        if (focused) onFocus() else onBlur()
                    }
                },
            decorationBox = { field ->
                Row(
                    Modifier.fillMaxWidth().height(theme.searchBarInputHeight)
                        .background(if (focused) theme.fillBase else theme.fillGrey, shape)
                        .border(1.dp, if (focused) theme.brandPrimary else Color.Transparent, shape)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon("search", size = 16.sp, color = theme.colorIconBase)
                    Box(Modifier.weight(1f).padding(start = 4.dp), contentAlignment = Alignment.CenterStart) {
                        if (current.isEmpty() && placeholder.isNotEmpty()) {
                            Text(
                                placeholder,
                                style = TextStyle(
                                    color = if (focused) theme.colorIconBase else theme.colorTextPlaceholder,
                                    fontSize = theme.searchBarFontSize,
                                ),
                                maxLines = 1,
                            )
                        }
                        field()
                    }
                    if (clearable && !disabled && current.isNotEmpty() && (focused || !onlyShowClearWhenFocus)) {
                        Icon(
                            "close-circle",
                            Modifier.clickable(role = Role.Button, onClickLabel = "Clear", onClick = { clear() }),
                            size = 16.sp,
                            color = theme.colorIconBase,
                        )
                    }
                }
            },
        )
        if (cancelButtonVisible?.invoke(focused, current) ?: (showCancelButton && focused)) {
            Button(
                cancelText ?: locale.searchBar.cancelText,
                modifier = Modifier.padding(start = 4.dp),
                size = ButtonSize.Small,
                fill = ButtonFill.None,
                onPress = {
                    if (clearOnCancel && current.isNotEmpty()) clear()
                    focusManager.clearFocus()
                    onCancel?.invoke(current)
                },
            )
        }
    }
}
