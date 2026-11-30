package com.antdm.compose

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme
import kotlin.math.roundToInt

enum class InputStatus { Error, Warning }
enum class InputType { Text, Password, Number, Phone, Email }

/** Data handed to a `showCount.formatter`. */
data class InputCountInfo(val value: String, val count: Int, val maxLength: Int?)

/** Contextual status from a [FormItem] (validation feedback). */
internal val LocalFormItemStatus = androidx.compose.runtime.compositionLocalOf<InputStatus?> { null }
internal val LocalFormItemFeedback = androidx.compose.runtime.compositionLocalOf<(@Composable () -> Unit)?> { null }

/**
 * Port of RN `Input`.
 *
 * Controlled when [value] is non-null. Like RN, [maxLength] does not block typing: exceeding
 * it turns the input into the error status and the value is truncated on blur.
 */
@Composable
fun Input(
    modifier: Modifier = Modifier,
    value: String? = null,
    onChangeText: ((String) -> Unit)? = null,
    defaultValue: String = "",
    placeholder: String = "",
    allowClear: Boolean = false,
    clearIcon: (@Composable () -> Unit)? = null,
    disabled: Boolean = LocalAntDisabled.current,
    readOnly: Boolean = false,
    maxLength: Int? = null,
    prefix: (@Composable () -> Unit)? = null,
    suffix: (@Composable () -> Unit)? = null,
    showCount: Boolean = false,
    countFormatter: ((InputCountInfo) -> String)? = null,
    status: InputStatus? = null,
    type: InputType = InputType.Text,
    inputStyle: TextStyle = TextStyle.Default,
    inputModifier: Modifier = Modifier,
    selectTextOnFocus: Boolean = false,
    autoFocus: Boolean = false,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onSubmitEditing: ((String) -> Unit)? = null,
    keyboardOptions: KeyboardOptions? = null,
    styles: InputStyles = InputStyles(),
) = InputImpl(
    modifier, value, onChangeText, defaultValue, placeholder, allowClear, clearIcon, disabled, readOnly,
    maxLength, prefix, suffix, showCount, countFormatter, status, type, inputStyle, inputModifier,
    selectTextOnFocus, autoFocus, onFocus, onBlur, onSubmitEditing, keyboardOptions, styles,
    multiline = null,
)

/** Convenience: string prefix/suffix (RN renders them as text with the input's font size). */
@Composable
fun Input(
    prefix: String,
    suffix: String? = null,
    modifier: Modifier = Modifier,
    value: String? = null,
    onChangeText: ((String) -> Unit)? = null,
    placeholder: String = "",
    disabled: Boolean = LocalAntDisabled.current,
) = Input(
    modifier = modifier, value = value, onChangeText = onChangeText, placeholder = placeholder, disabled = disabled,
    prefix = { Text(prefix) }, suffix = suffix?.let { s -> { Text(s) } },
)

/** Style overrides used by components built on [Input] (e.g. [Stepper]). */
data class InputStyles(
    val containerWidth: Dp? = null,
    val inputBackground: Color? = null,
    val inputTextAlign: TextAlign? = null,
    val inputFontSize: androidx.compose.ui.unit.TextUnit? = null,
    val prefixMargin: Dp? = null,
    val suffixMargin: Dp? = null,
    val stretchAffixes: Boolean = false,
)

/** Autosize configuration of [TextArea] (RN `autoSize={{ minRows, maxRows }}`). */
data class AutoSize(val minRows: Int = 0, val maxRows: Int = 0)

internal class Multiline(val rows: Int, val autoSize: AutoSize?)

/**
 * Port of RN `Input.TextArea`: multiline input with fixed [rows] or [autoSize]; the clear icon
 * is pinned top-right and the count is right-aligned below the text.
 */
@Composable
fun TextArea(
    modifier: Modifier = Modifier,
    value: String? = null,
    onChangeText: ((String) -> Unit)? = null,
    defaultValue: String = "",
    placeholder: String = "",
    rows: Int = 2,
    autoSize: AutoSize? = null,
    allowClear: Boolean = false,
    disabled: Boolean = LocalAntDisabled.current,
    readOnly: Boolean = false,
    maxLength: Int? = null,
    showCount: Boolean = false,
    countFormatter: ((InputCountInfo) -> String)? = null,
    inputStyle: TextStyle = TextStyle.Default,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
) = InputImpl(
    modifier, value, onChangeText, defaultValue, placeholder, allowClear, null, disabled, readOnly,
    maxLength, null, null, showCount, countFormatter, null, InputType.Text, inputStyle, Modifier,
    false, false, onFocus, onBlur, null, null, InputStyles(),
    multiline = Multiline(rows, autoSize),
)

@Composable
internal fun InputImpl(
    modifier: Modifier,
    value: String?,
    onChangeText: ((String) -> Unit)?,
    defaultValue: String,
    placeholder: String,
    allowClear: Boolean,
    clearIcon: (@Composable () -> Unit)?,
    disabled: Boolean,
    readOnly: Boolean,
    maxLength: Int?,
    prefix: (@Composable () -> Unit)?,
    suffix: (@Composable () -> Unit)?,
    showCount: Boolean,
    countFormatter: ((InputCountInfo) -> String)?,
    status: InputStatus?,
    type: InputType,
    inputStyle: TextStyle,
    inputModifier: Modifier,
    selectTextOnFocus: Boolean,
    autoFocus: Boolean,
    onFocus: (() -> Unit)?,
    onBlur: (() -> Unit)?,
    onSubmitEditing: ((String) -> Unit)?,
    keyboardOptions: KeyboardOptions?,
    styles: InputStyles,
    multiline: Multiline?,
    enforceMaxLength: Boolean = false,
    transformInput: ((TextFieldValue) -> TextFieldValue)? = null,
) {
    val theme = AntTheme.current
    var inner by remember { mutableStateOf(TextFieldValue(defaultValue)) }
    val text = value ?: inner.text
    // Keep selection when controlled.
    val fieldValue = if (value != null && value != inner.text) {
        TextFieldValue(value, TextRange(value.length)).also { inner = it }
    } else inner
    var focused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    LaunchedEffect(autoFocus) { if (autoFocus) focusRequester.requestFocus() }

    val maxCfg = maxLength?.takeIf { it > 0 }
    val formStatus = LocalFormItemStatus.current
    val feedback = LocalFormItemFeedback.current
    val innerStatus = status ?: if (maxCfg != null && text.length > maxCfg) InputStatus.Error else null
    val statusColor = when (innerStatus ?: formStatus) {
        InputStatus.Error -> theme.brandError
        InputStatus.Warning -> theme.brandWarning
        null -> null
    }

    fun format(t: String) = if (type == InputType.Number) t.filter { it.isDigit() || it == '.' } else t
    fun push(t: String) {
        inner = TextFieldValue(t, TextRange(t.length))
        onChangeText?.invoke(t)
    }

    val fontSize = styles.inputFontSize ?: theme.fontSizeHeading
    val baseStyle = currentTextStyle(
        TextStyle(
            fontSize = fontSize,
            color = statusColor ?: theme.colorTextBase,
            textAlign = styles.inputTextAlign ?: TextAlign.Unspecified,
        ).merge(inputStyle),
    )
    val affixStyle = TextStyle(fontSize = theme.fontSizeHeading, color = statusColor ?: theme.colorTextBase)
    val editable = !disabled && !readOnly
    val isPassword = type == InputType.Password

    val density = LocalDensity.current
    var oneLineHeightPx by remember { mutableStateOf(0) }
    var contentHeightPx by remember { mutableStateOf(0) }

    val field: @Composable (Modifier) -> Unit = { m ->
        BasicTextField(
            value = fieldValue,
            onValueChange = { nv ->
                if (!editable) return@BasicTextField
                val next = transformInput?.invoke(nv) ?: nv.copy(text = format(nv.text))
                if (enforceMaxLength && maxCfg != null && next.text.length > maxCfg && next.text.length >= text.length) {
                    return@BasicTextField
                }
                inner = next
                if (next.text != text) onChangeText?.invoke(next.text)
            },
            enabled = !disabled,
            readOnly = readOnly,
            singleLine = multiline == null,
            textStyle = baseStyle,
            cursorBrush = SolidColor(theme.brandPrimary),
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = keyboardOptions ?: KeyboardOptions(
                keyboardType = when (type) {
                    InputType.Number -> KeyboardType.Decimal
                    InputType.Password -> KeyboardType.Password
                    InputType.Phone -> KeyboardType.Phone
                    InputType.Email -> KeyboardType.Email
                    InputType.Text -> KeyboardType.Text
                },
                imeAction = if (multiline == null) ImeAction.Done else ImeAction.Default,
            ),
            keyboardActions = KeyboardActions(onDone = {
                onSubmitEditing?.invoke(text)
                focusManager.clearFocus()
            }),
            onTextLayout = { r: TextLayoutResult ->
                if (multiline != null) {
                    val lh = if (r.lineCount > 0) r.getLineBottom(0).roundToInt() else 0
                    if (oneLineHeightPx == 0 && lh > 0) oneLineHeightPx = lh
                    contentHeightPx = r.size.height
                }
            },
            modifier = m
                .focusRequester(focusRequester)
                .onFocusChanged { st ->
                    if (st.isFocused != focused) {
                        focused = st.isFocused
                        if (st.isFocused) {
                            if (selectTextOnFocus) inner = inner.copy(selection = TextRange(0, inner.text.length))
                            onFocus?.invoke()
                        } else {
                            if (maxCfg != null && text.length > maxCfg) push(text.take(maxCfg))
                            onBlur?.invoke()
                        }
                    }
                }
                .then(inputModifier),
            decorationBox = { inner ->
                Box(
                    Modifier
                        .let { if (styles.inputBackground != null) it.background(styles.inputBackground) else it }
                        .padding(vertical = theme.prefixPadding),
                    contentAlignment = if (multiline != null) Alignment.TopStart else Alignment.CenterStart,
                ) {
                    if (text.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            placeholder,
                            Modifier.fillMaxWidth(),
                            style = baseStyle.copy(color = theme.colorTextPlaceholder),
                            maxLines = if (multiline == null) 1 else Int.MAX_VALUE,
                        )
                    }
                    inner()
                }
            },
        )
    }

    val showClear = editable && allowClear && text.isNotEmpty() && focused
    val clear: @Composable (Modifier) -> Unit = { m ->
        val interaction = remember { MutableInteractionSource() }
        val pressed by interaction.collectIsPressedAsState()
        val opacity by animateFloatAsState(if (pressed) 0.2f else 1f, tween(if (pressed) 0 else 250))
        Box(
            m.alpha(opacity).background(Color(0f, 0f, 0f, 0.2f), CircleShape)
                .clickable(interaction, null) { push("") }
                .padding(2.dp),
        ) { clearIcon?.invoke() ?: Icon("close", size = 13.sp, color = Color.White) }
    }
    val countText: String? = when {
        countFormatter != null -> countFormatter(InputCountInfo(text, text.length, maxCfg))
        showCount -> if (maxCfg != null) "${text.length} / $maxCfg" else "${text.length}"
        else -> null
    }

    if (multiline == null) {
        Row(
            modifier
                .let { if (styles.containerWidth != null) it.width(styles.containerWidth) else it.fillMaxWidth() }
                .heightIn(min = 24.dp)
                .let { if (styles.stretchAffixes) it.height(androidx.compose.foundation.layout.IntrinsicSize.Min) else it },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (prefix != null) {
                Box(
                    Modifier.padding(end = styles.prefixMargin ?: theme.prefixPadding)
                        .let { if (styles.stretchAffixes) it.fillMaxHeight() else it },
                    contentAlignment = Alignment.Center,
                ) { ProvideAntTextStyle(affixStyle) { prefix() } }
            }
            field(Modifier.weight(1f).heightIn(min = 24.dp).alpha(if (disabled && styles.containerWidth != null) 0.4f else 1f))
            if (showClear) clear(Modifier.padding(start = theme.prefixPadding))
            if (countText != null) {
                Text(
                    countText,
                    Modifier.padding(start = theme.prefixPadding),
                    style = TextStyle(fontSize = theme.fontSizeHeading, color = statusColor ?: theme.colorTextPlaceholder),
                )
            }
            if (suffix != null) {
                Box(
                    Modifier.padding(start = styles.suffixMargin ?: theme.prefixPadding)
                        .let { if (styles.stretchAffixes) it.fillMaxHeight() else it },
                    contentAlignment = Alignment.Center,
                ) { ProvideAntTextStyle(affixStyle) { suffix() } }
            }
            feedback?.invoke()
        }
    } else {
        // TextArea: height from rows / autoSize like the RN Android implementation.
        val padPx = with(density) { (theme.prefixPadding * 2).toPx() }
        val fallbackOne = padPx + with(density) { (theme.fontSizeHeading * 1.3f).toPx() }
        val lineStride = if (oneLineHeightPx > 0) oneLineHeightPx.toFloat() else fallbackOne - padPx
        fun rowsHeight(n: Int) = padPx + lineStride * n
        val heightPx = if (multiline.autoSize == null) {
            rowsHeight(multiline.rows)
        } else {
            val a = multiline.autoSize
            val minH = rowsHeight(if (a.minRows > 0) a.minRows else 1)
            val maxH = if (a.maxRows > 0) rowsHeight(a.maxRows) else null
            var h = maxOf(contentHeightPx + padPx, minH)
            if (maxH != null) h = minOf(h, maxH)
            h
        }
        Column(modifier.fillMaxWidth()) {
            Box {
                field(Modifier.fillMaxWidth().height(with(density) { heightPx.toDp() }))
                if (showClear) clear(Modifier.align(Alignment.TopEnd).offset(x = -theme.prefixPadding, y = theme.prefixPadding))
            }
            if (countText != null) {
                Text(
                    countText,
                    Modifier.align(Alignment.End),
                    style = TextStyle(
                        fontSize = theme.fontSizeHeading,
                        color = theme.colorTextPlaceholder,
                    ),
                )
            }
        }
    }
}
