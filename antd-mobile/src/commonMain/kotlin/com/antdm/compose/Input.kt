package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.internal.MiniDecimal
import com.antdm.compose.theme.AntTheme

enum class InputStatus { Error, Warning }
enum class InputType { Text, Password, Number, Phone, Email }

/** Data handed to a `showCount.formatter`. */
data class InputCountInfo(val value: String, val count: Int, val maxLength: Int?)

/** Contextual status from a [FormItem] (validation feedback). */
internal val LocalFormItemStatus = androidx.compose.runtime.compositionLocalOf<InputStatus?> { null }
internal val LocalFormItemFeedback = androidx.compose.runtime.compositionLocalOf<(@Composable () -> Unit)?> { null }

/**
 * A single-line Ant Design Mobile input.
 *
 * Controlled when [value] is non-null. [maxLength] limits user edits in text fields, in UTF-16
 * code units, after the keyboard has finished composing the text. [min] and [max] clamp
 * numeric values when the field loses focus.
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
    onlyShowClearWhenFocus: Boolean = true,
    onClear: (() -> Unit)? = null,
    min: Double? = null,
    max: Double? = null,
) = InputImpl(
    modifier, value, onChangeText, defaultValue, placeholder, allowClear, clearIcon, disabled, readOnly,
    maxLength, prefix, suffix, showCount, countFormatter, status, type, inputStyle, inputModifier,
    selectTextOnFocus, autoFocus, onFocus, onBlur, onSubmitEditing, keyboardOptions, styles,
    multiline = null,
    webSingleLine = true,
    onlyShowClearWhenFocus = onlyShowClearWhenFocus,
    onClear = onClear,
    min = min,
    max = max,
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
 * Ant Design Mobile multiline input with fixed [rows] or bounded [autoSize].
 * [maxLength] limits visible characters after IME composition finishes.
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
    webSingleLine: Boolean = false,
    onlyShowClearWhenFocus: Boolean = true,
    onClear: (() -> Unit)? = null,
    min: Double? = null,
    max: Double? = null,
) {
    val theme = AntTheme.current
    val numberField = webSingleLine && type == InputType.Number
    fun reported(text: String) = if (numberField) nativeNumberValue(text) else text
    var inner by remember { mutableStateOf(TextFieldValue(reported(defaultValue))) }
    // The IME can temporarily exceed the limit while composing a character.
    var beforeComposition by remember { mutableStateOf<TextFieldValue?>(null) }
    var focused by remember { mutableStateOf(false) }
    val reportedInner = reported(inner.text)
    val modelText = value?.let(::reported) ?: reportedInner
    // Keep selection and the visible numeric draft when the value reported to the caller agrees.
    val fieldValue = if (modelText != reportedInner || (numberField && !focused && inner.text != modelText)) {
        TextFieldValue(modelText, TextRange(modelText.length)).also { inner = it }
    } else inner
    val text = fieldValue.text
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    LaunchedEffect(autoFocus) { if (autoFocus) focusRequester.requestFocus() }
    LaunchedEffect(focused) {
        if (focused && selectTextOnFocus) {
            inner = inner.copy(selection = TextRange(0, inner.text.length))
        }
    }

    val maxCfg = maxLength?.takeIf { if (webSingleLine) it >= 0 else it > 0 }
    val textEditLimit = maxCfg?.takeIf { webSingleLine && type != InputType.Number }
    val formStatus = LocalFormItemStatus.current
    val feedback = LocalFormItemFeedback.current
    val innerStatus = status ?: if (!webSingleLine && multiline == null && maxCfg != null && text.length > maxCfg) {
        InputStatus.Error
    } else null
    val statusColor = when (innerStatus ?: formStatus) {
        InputStatus.Error -> theme.brandError
        InputStatus.Warning -> theme.brandWarning
        null -> null
    }

    fun format(t: String) = if (type == InputType.Number && !numberField) {
        t.filter { it.isDigit() || it == '.' }
    } else t
    fun push(t: String) {
        beforeComposition = null
        inner = TextFieldValue(t, TextRange(t.length))
        onChangeText?.invoke(t)
    }

    val fontSize = styles.inputFontSize ?: theme.fontSizeHeading
    val baseStyle = currentTextStyle(
        TextStyle(
            fontSize = fontSize,
            color = if (multiline != null && disabled) theme.colorTextDisabled else statusColor ?: theme.colorTextBase,
            textAlign = styles.inputTextAlign ?: TextAlign.Unspecified,
        ).merge(inputStyle),
    ).let { resolved ->
        if (multiline == null && !webSingleLine) resolved else resolved.copy(
            lineHeight = resolved.fontSize * 1.5f,
            lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
        )
    }
    val affixStyle = TextStyle(fontSize = theme.fontSizeHeading, color = statusColor ?: theme.colorTextBase)
    val editable = !disabled && !readOnly
    val isPassword = type == InputType.Password

    val autoSize = multiline?.autoSize
    val minLines = autoSize?.minRows?.coerceAtLeast(1) ?: multiline?.rows?.coerceAtLeast(1) ?: 1
    val maxLines = if (autoSize == null) minLines else {
        autoSize.maxRows.takeIf { it > 0 }?.coerceAtLeast(minLines) ?: Int.MAX_VALUE
    }

    val field: @Composable (Modifier) -> Unit = { m ->
        BasicTextField(
            value = fieldValue,
            onValueChange = { nv ->
                if (!editable || (numberField && nv.composition == null && !NumberDraft.matches(nv.text))) {
                    return@BasicTextField
                }
                var next = transformInput?.invoke(nv) ?: nv.copy(text = format(nv.text))
                if (multiline != null && maxCfg != null && next.composition == null && next.text.length > maxCfg) {
                    val boundaries = graphemeBoundaries(next.text)
                    if (maxCfg < boundaries.lastIndex) {
                        val end = boundaries[maxCfg]
                        next = next.copy(text = next.text.take(end))
                    }
                }
                if (textEditLimit != null) {
                    if (next.composition != null) {
                        if (beforeComposition == null) beforeComposition = fieldValue
                    } else {
                        next = next.limitTextEdit(beforeComposition ?: fieldValue, textEditLimit)
                        beforeComposition = null
                    }
                }
                if (enforceMaxLength && maxCfg != null && next.text.length > maxCfg && next.text.length >= text.length) {
                    return@BasicTextField
                }
                inner = next
                val nextValue = reported(next.text)
                if (nextValue != reported(text)) onChangeText?.invoke(nextValue)
            },
            enabled = !disabled,
            readOnly = readOnly,
            singleLine = multiline == null,
            minLines = minLines,
            maxLines = maxLines,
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
                onSubmitEditing?.invoke(reported(text))
                focusManager.clearFocus()
            }),
            modifier = m
                .focusRequester(focusRequester)
                .onFocusChanged { st ->
                    if (st.isFocused != focused) {
                        focused = st.isFocused
                        if (st.isFocused) {
                            onFocus?.invoke()
                        } else {
                            val original = beforeComposition
                            if (textEditLimit != null && original != null) {
                                val limited = inner.limitTextEdit(original, textEditLimit)
                                if (limited.text != text) push(limited.text)
                                beforeComposition = null
                            }
                            if (numberField) {
                                val number = reported(inner.text).toDoubleOrNull()
                                if (number == null) {
                                    inner = TextFieldValue("")
                                } else {
                                    val lowerBound = min?.takeIf { it.isFinite() } ?: Double.NEGATIVE_INFINITY
                                    val upperBound = max?.takeIf { it.isFinite() } ?: Double.POSITIVE_INFINITY
                                    val bounded = number.coerceAtLeast(lowerBound).coerceAtMost(upperBound)
                                    if (bounded != number) push(MiniDecimal.of(bounded).toString())
                                }
                            } else if (!webSingleLine && multiline == null && maxCfg != null && text.length > maxCfg) {
                                push(text.take(maxCfg))
                            }
                            onBlur?.invoke()
                        }
                    }
                }
                .then(inputModifier),
            decorationBox = { inner ->
                Box(
                    Modifier
                        .let { if (styles.inputBackground != null) it.background(styles.inputBackground) else it }
                        .padding(vertical = if (multiline == null && !webSingleLine) theme.prefixPadding else 0.dp),
                    contentAlignment = if (multiline != null) Alignment.TopStart else Alignment.CenterStart,
                ) {
                    if (text.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            placeholder,
                            Modifier.fillMaxWidth(),
                            style = baseStyle.copy(color = if (multiline == null && !webSingleLine) theme.colorTextPlaceholder else theme.colorIconBase),
                            maxLines = if (multiline == null) 1 else Int.MAX_VALUE,
                        )
                    }
                    inner()
                }
            },
        )
    }

    val showClear = editable && allowClear && reported(text).isNotEmpty() && (!onlyShowClearWhenFocus || focused)
    val clear: @Composable (Modifier) -> Unit = { m ->
        val interaction = remember { MutableInteractionSource() }
        val pressed by interaction.collectIsPressedAsState()
        Box(
            m.clickable(interaction, null, onClickLabel = "Clear") {
                push("")
                onClear?.invoke()
            }.padding(4.dp),
        ) {
            (clearIcon ?: LocalAntIcons.current.inputClear)?.invoke() ?: Icon(
                MobileIcon.CloseCircleFill,
                size = 15.sp,
                color = if (pressed) theme.colorTextCaption else theme.colorIconBase,
            )
        }
    }
    val count = if (multiline != null && (showCount || countFormatter != null)) {
        remember(text) { graphemeBoundaries(text).lastIndex }
    } else text.length
    val countText: String? = when {
        countFormatter != null -> countFormatter(InputCountInfo(text, count, if (multiline == null) maxCfg else maxLength))
        showCount && multiline != null -> maxLength?.let { "$count/$it" } ?: "$count"
        showCount -> if (maxCfg != null) "$count / $maxCfg" else "$count"
        else -> null
    }

    if (multiline == null) {
        Row(
            modifier
                .let { if (styles.containerWidth != null) it.width(styles.containerWidth) else it.fillMaxWidth() }
                .heightIn(min = 24.dp)
                .alpha(if (disabled && webSingleLine) 0.4f else 1f)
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
            field(
                Modifier.weight(1f).heightIn(min = 24.dp)
                    .let { if (styles.stretchAffixes) it.fillMaxHeight() else it }
                    .alpha(if (disabled && !webSingleLine && styles.containerWidth != null) 0.4f else 1f),
            )
            if (showClear) clear(Modifier.padding(start = if (webSingleLine) 8.dp else theme.prefixPadding))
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
        Column(modifier.fillMaxWidth()) {
            Box {
                field(Modifier.fillMaxWidth())
                if (showClear) clear(Modifier.align(Alignment.TopEnd))
            }
            if (countText != null) {
                Text(
                    countText,
                    Modifier.align(Alignment.End).padding(top = 8.dp),
                    style = TextStyle(
                        fontSize = theme.fontSizeHeading,
                        color = theme.colorTextCaption,
                    ),
                )
            }
        }
    }
}

private val NumberDraft = Regex("""[+-]?(?:(?:[0-9]+(?:\.[0-9]*)?|\.[0-9]+)(?:[eE][+-]?[0-9]*)?|\.)?""")

private fun nativeNumberValue(text: String): String = text.takeIf {
    !it.startsWith("+") && !it.endsWith(".") && NumberDraft.matches(it) && it.toDoubleOrNull()?.isFinite() == true
}.orEmpty()

/** Shortens the inserted text while keeping the unedited prefix and suffix. */
private fun TextFieldValue.limitTextEdit(previous: TextFieldValue, maxLength: Int): TextFieldValue {
    if (text.length <= maxLength || text.length < previous.text.length) return this
    val prefixLength = previous.text.commonPrefixWith(text).length
    val suffixLength = previous.text.drop(prefixLength).commonSuffixWith(text.drop(prefixLength)).length
    val insertedEnd = text.length - suffixLength
    var keptEnd = (maxLength - suffixLength).coerceIn(prefixLength, insertedEnd)
    if (keptEnd > prefixLength && keptEnd < insertedEnd && text[keptEnd - 1].isHighSurrogate() &&
        text[keptEnd].isLowSurrogate()
    ) {
        keptEnd--
    }
    fun adjustOffset(offset: Int) = when {
        offset <= keptEnd -> offset
        offset < insertedEnd -> keptEnd
        else -> offset - (insertedEnd - keptEnd)
    }
    return copy(
        text = text.removeRange(keptEnd, insertedEnd),
        selection = TextRange(adjustOffset(selection.start), adjustOffset(selection.end)),
    )
}
