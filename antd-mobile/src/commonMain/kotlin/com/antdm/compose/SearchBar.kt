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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.rememberUpdatedState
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import com.antdm.compose.locale.AntLocale
import com.antdm.compose.theme.AntTheme

/** Imperative actions for a mounted search field. */
@Stable
class SearchBarState internal constructor() {
    internal var actions: SearchBarActions? = null

    fun focus() { actions?.focus?.invoke() }
    fun blur() { actions?.blur?.invoke() }
    fun clear() { actions?.clear?.invoke() }
}

internal class SearchBarActions(
    val focus: () -> Unit,
    val blur: () -> Unit,
    val clear: () -> Unit,
)

@Composable
fun rememberSearchBarState(): SearchBarState = remember { SearchBarState() }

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
    state: SearchBarState? = null,
    backgroundColor: Color = AntTheme.current.fillGrey,
    height: Dp = AntTheme.current.searchBarHeight,
    radius: Dp = 6.dp,
    startPadding: Dp = 8.dp,
    placeholderColor: Color = AntTheme.current.colorTextPlaceholder,
    searchIcon: (@Composable () -> Unit)? = LocalAntIcons.current.searchBarIcon ?: {
        Icon(MobileIcon.SearchOutline, size = 16.sp, color = AntTheme.current.colorIconBase)
    },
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
    val clearField by rememberUpdatedState<() -> Unit>({ if (current.isNotEmpty()) clear() })
    val fieldEnabled by rememberUpdatedState(!disabled)
    DisposableEffect(state, focusRequester, focusManager) {
        val actions = SearchBarActions(
            focus = { if (fieldEnabled) focusRequester.requestFocus() },
            blur = { focusManager.clearFocus() },
            clear = { clearField() },
        )
        state?.actions = actions
        onDispose { if (state?.actions === actions) state.actions = null }
    }

    val inputHeight = if (height == theme.searchBarHeight) theme.searchBarInputHeight else height
    val shape = RoundedCornerShape(radius)
    Row(
        modifier.fillMaxWidth().height(height),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = current,
            onValueChange = { update(if (maxLength != null) it.take(maxLength.coerceAtLeast(0)) else it) },
            enabled = !disabled,
            singleLine = true,
            textStyle = currentTextStyle(
                TextStyle(color = theme.colorTextBase, fontSize = theme.searchBarFontSize, lineHeight = 19.sp).merge(inputStyle),
            ),
            cursorBrush = SolidColor(theme.brandPrimary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { submit() }, onDone = { submit() }),
            modifier = Modifier.weight(1f).height(inputHeight)
                .focusRequester(focusRequester)
                .onFocusChanged {
                    if (it.isFocused != focused) {
                        focused = it.isFocused
                        if (focused) onFocus() else onBlur()
                    }
                },
            decorationBox = { field ->
                Row(
                    Modifier.fillMaxWidth().height(inputHeight)
                        .background(if (focused) theme.fillBase else backgroundColor, shape)
                        .border(1.dp, if (focused) theme.brandPrimary else Color.Transparent, shape)
                        .padding(start = startPadding + 1.dp, end = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    searchIcon?.invoke()
                    Box(Modifier.weight(1f).padding(start = if (searchIcon != null) 4.dp else 8.dp), contentAlignment = Alignment.CenterStart) {
                        if (current.isEmpty() && placeholder.isNotEmpty()) {
                            Text(
                                placeholder,
                                style = TextStyle(
                                    color = if (focused) theme.colorIconBase else placeholderColor,
                                    fontSize = theme.searchBarFontSize,
                                    lineHeight = 19.sp,
                                ),
                                maxLines = 1,
                            )
                        }
                        field()
                    }
                    if (clearable && !disabled && current.isNotEmpty() && (focused || !onlyShowClearWhenFocus)) {
                        Icon(
                            MobileIcon.CloseCircleFill,
                            Modifier.padding(start = 8.dp)
                                .clickable(role = Role.Button, onClickLabel = "Clear", onClick = { clear() })
                                .padding(4.dp),
                            size = 15.sp,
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
                textStyle = TextStyle(fontSize = 17.sp, lineHeight = 23.8.sp),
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
