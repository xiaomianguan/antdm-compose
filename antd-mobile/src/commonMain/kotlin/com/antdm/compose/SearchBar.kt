package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import com.antdm.compose.locale.AntLocale
import com.antdm.compose.theme.AntTheme

/**
 * Port of RN `SearchBar`. Controlled when [value] is non-null, otherwise uncontrolled
 * starting from [defaultValue]. The cancel button shows while focused or when
 * [showCancelButton] is set.
 */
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
) {
    val theme = AntTheme.current
    val locale = AntLocale.current
    var inner by remember { mutableStateOf(defaultValue) }
    val current = value ?: inner
    var focused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(autoFocus) { if (autoFocus) focusRequester.requestFocus() }
    val sidePad: Dp = theme.hSpacingLg + theme.iconSizeXxs + theme.hSpacingSm
    val shape = RoundedCornerShape(theme.radiusMd)

    Box(modifier.fillMaxWidth().background(theme.fillBase).height(theme.searchBarHeight)) {
        Row(
            Modifier.fillMaxWidth().height(theme.searchBarHeight).padding(horizontal = theme.hSpacingMd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                value = current,
                onValueChange = { v ->
                    val nv = if (maxLength != null) v.take(maxLength) else v
                    if (value == null) inner = nv
                    onChange(nv)
                },
                enabled = !disabled,
                singleLine = true,
                textStyle = currentTextStyle(
                    TextStyle(color = theme.colorTextBase, fontSize = theme.fontSizeBase).merge(inputStyle),
                ),
                cursorBrush = SolidColor(theme.brandPrimary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmit(current) }, onDone = { onSubmit(current) }),
                modifier = Modifier
                    .weight(1f)
                    .height(theme.searchBarInputHeight)
                    .focusRequester(focusRequester)
                    .onFocusChanged {
                        if (it.isFocused != focused) {
                            focused = it.isFocused
                            if (it.isFocused) onFocus() else onBlur()
                        }
                    },
                decorationBox = { field ->
                    Box(
                        Modifier
                            .background(theme.fillGrey, shape)
                            .border(theme.borderWidthSm, theme.borderColorBase, shape)
                            .padding(start = sidePad, end = sidePad),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (current.isEmpty() && placeholder.isNotEmpty()) {
                            Text(
                                placeholder,
                                style = TextStyle(color = theme.colorTextPlaceholder, fontSize = theme.fontSizeBase),
                                maxLines = 1,
                            )
                        }
                        field()
                    }
                },
            )
            if (showCancelButton || focused) {
                Box(Modifier.height(theme.searchBarInputHeight), contentAlignment = Alignment.Center) {
                    Text(
                        cancelText ?: locale.searchBar.cancelText,
                        Modifier
                            .clickable(remember { MutableInteractionSource() }, null) { onCancel?.invoke(current) }
                            .padding(start = theme.hSpacingLg),
                        style = TextStyle(fontSize = theme.linkButtonFontSize, color = theme.colorLink),
                    )
                }
            }
        }
        Icon(
            "search",
            Modifier.offset(x = theme.hSpacingMd + theme.hSpacingMd, y = (theme.searchBarHeight - theme.iconSizeXxs) / 2),
            size = IconSize.Xxs.value,
            color = theme.colorIconBase,
        )
    }
}
