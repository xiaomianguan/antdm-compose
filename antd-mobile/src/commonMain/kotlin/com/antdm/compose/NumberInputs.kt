package com.antdm.compose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.repeatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme
import com.antdm.compose.internal.sideBorders
import kotlin.math.abs
import kotlin.math.round
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

/** A custom key and its spoken label, which defaults to the displayed character. */
data class NumberKeyboardKey(val value: Char, val label: String = value.toString())

/** Numeric keypad for caller-managed input. Its host controls visibility. */
@Composable
fun NumberKeyboard(
    onInput: (Char) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    extraKey: Char? = null,
    onClose: (() -> Unit)? = null,
    confirmText: String? = null,
    title: String? = null,
    customKeys: List<NumberKeyboardKey> = emptyList(),
    randomOrder: Boolean = false,
    showCloseButton: Boolean = onClose != null,
    onConfirm: (() -> Unit)? = null,
    closeOnConfirm: Boolean = true,
) {
    val theme = AntTheme.current
    val hasConfirmation = !confirmText.isNullOrEmpty()
    val digits = remember(randomOrder) {
        val keys = ('1'..'9').map { NumberKeyboardKey(it) }
        if (randomOrder) keys.shuffled() else keys
    }
    val delete = @Composable { mod: Modifier ->
        val interactions = remember { MutableInteractionSource() }
        val deleteLatest by rememberUpdatedState(onDelete)
        LaunchedEffect(interactions) {
            interactions.interactions.collectLatest { interaction ->
                if (interaction is PressInteraction.Press) {
                    delay(700)
                    while (true) {
                        deleteLatest()
                        delay(150)
                    }
                }
            }
        }
        NumberKeyboardCell(mod, hasConfirmation, "Delete", onDelete, interactions) {
            Icon(MobileIcon.TextDeletionOutline, size = 22.sp, color = theme.colorTextBase)
        }
    }
    val inputKey = @Composable { key: NumberKeyboardKey?, mod: Modifier, white: Boolean ->
        NumberKeyboardCell(mod, white, key?.label, key?.let { { onInput(it.value) } }) {
            if (key != null) Text(key.value.toString(), style = TextStyle(fontSize = 22.sp))
        }
    }
    val first = customKeys.firstOrNull() ?: extraKey?.let { NumberKeyboardKey(it) }
    val second = customKeys.getOrNull(1)
    val zero = remember { NumberKeyboardKey('0') }
    Column(modifier.fillMaxWidth().background(theme.fillGrey)) {
        if (title != null || showCloseButton) {
            Row(
                Modifier.fillMaxWidth().height(34.dp).background(theme.fillBase)
                    .sideBorders(theme.borderColorBase, top = 1.dp).padding(horizontal = 12.dp),
                horizontalArrangement = if (title == null) Arrangement.Center else Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (title != null) Text(title, style = TextStyle(color = theme.colorTextCaption, fontSize = 13.sp))
                if (showCloseButton) {
                    Icon(
                        MobileIcon.DownOutline,
                        modifier = Modifier.semantics { contentDescription = "Close" }
                            .clickable(enabled = onClose != null, role = Role.Button) {
                            onClose?.invoke()
                        }.padding(horizontal = if (title == null) 12.dp else 0.dp),
                        size = 16.sp,
                        color = theme.colorTextCaption,
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth()) {
            Column(Modifier.weight(if (hasConfirmation) 3f else 1f)) {
                digits.chunked(3).forEach { row ->
                    Row(Modifier.fillMaxWidth()) {
                        row.forEachIndexed { index, key ->
                            inputKey(key, Modifier.weight(1f).numberKeyboardDivider(index != 2), true)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth()) {
                    if (hasConfirmation) {
                        if (second != null) inputKey(second, Modifier.weight(1f).numberKeyboardDivider(true), true)
                        inputKey(zero, Modifier.weight(if (second == null) 2f else 1f).numberKeyboardDivider(true), true)
                        inputKey(first, Modifier.weight(1f), first != null)
                    } else {
                        inputKey(first, Modifier.weight(1f).numberKeyboardDivider(true), false)
                        inputKey(zero, Modifier.weight(1f).numberKeyboardDivider(true), true)
                        if (second == null) delete(Modifier.weight(1f))
                        else inputKey(second, Modifier.weight(1f), false)
                    }
                }
            }
            if (hasConfirmation) {
                Column(Modifier.weight(1f)) {
                    delete(Modifier.fillMaxWidth().sideBorders(theme.borderColorBase, start = 1.dp))
                    Box(
                        Modifier.fillMaxWidth().height(144.dp).background(theme.brandPrimary)
                            .clickable(role = Role.Button) {
                                onConfirm?.invoke()
                                if (closeOnConfirm) onClose?.invoke()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(confirmText.orEmpty(), style = TextStyle(color = theme.colorTextBaseInverse, fontSize = 16.sp))
                    }
                }
            }
        }
    }
}

@Composable
private fun Modifier.numberKeyboardDivider(visible: Boolean): Modifier =
    if (visible) sideBorders(AntTheme.current.borderColorBase, end = 1.dp) else this

@Composable
private fun NumberKeyboardCell(
    modifier: Modifier,
    white: Boolean = true,
    description: String? = null,
    action: (() -> Unit)? = null,
    interactions: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val theme = AntTheme.current
    val source = interactions ?: remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    Box(
        modifier.height(48.dp)
            .background(if (pressed) theme.fillTap else if (white) theme.fillBase else theme.fillGrey)
            .then(if (description == null) Modifier else Modifier.semantics { contentDescription = description })
            .sideBorders(theme.borderColorBase, top = 1.dp)
            .then(if (action == null) Modifier else Modifier.clickable(
                interactionSource = source,
                indication = null,
                role = Role.Button,
                onClickLabel = description,
                onClick = action,
            )),
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** Fixed-length passcode cells. Provide a keypad or other input separately. */
/** Displays a fixed-length passcode. Supply [onChange] to use the system numeric keyboard. */
@Composable
fun PasscodeInput(
    value: String,
    modifier: Modifier = Modifier,
    length: Int = 6,
    masked: Boolean = true,
    error: Boolean = false,
    onPress: (() -> Unit)? = null,
    onChange: ((String) -> Unit)? = null,
    separated: Boolean = false,
    direction: LayoutDirection = LayoutDirection.Ltr,
    cellSize: Dp = 40.dp,
    cellGap: Dp = 6.dp,
    focused: Boolean = false,
) {
    val count = length.coerceAtLeast(0)
    if (count == 0) return
    val text = value.take(count)
    var nativeFocused by remember { mutableStateOf(false) }
    val active = nativeFocused || focused
    val shake = remember { Animatable(0f) }
    LaunchedEffect(error) {
        shake.snapTo(0f)
        if (error) {
            shake.animateTo(0f, repeatable(iterations = 3, animation = keyframes {
                durationMillis = 100
                0f at 0
                -4f at 10
                5f at 20
                -1f at 30
                8f at 40
                0f at 50
                -8f at 60
                1f at 70
                -5f at 80
                4f at 90
                0f at 100
            }))
        }
    }
    val animated = modifier.graphicsLayer { translationX = shake.value.dp.toPx() }
    if (onChange != null) {
        BasicTextField(
            value = text,
            onValueChange = { onChange(it.filter { char -> char in '0'..'9' }.take(count)) },
            modifier = animated.onFocusChanged { nativeFocused = it.isFocused },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = if (masked) KeyboardType.NumberPassword else KeyboardType.Number),
            visualTransformation = if (masked) PasswordVisualTransformation() else VisualTransformation.None,
            decorationBox = { editor ->
                Box {
                    PasscodeCells(text, count, masked, error, active, separated, direction, cellSize, cellGap)
                    Box(Modifier.matchParentSize().alpha(0f)) { editor() }
                }
            },
        )
    } else {
        PasscodeCells(
            text, count, masked, error, active, separated, direction, cellSize, cellGap,
            if (onPress == null) animated else animated.clickable(role = Role.Button, onClick = onPress),
        )
    }
}

@Composable
private fun PasscodeCells(
    value: String,
    count: Int,
    masked: Boolean,
    error: Boolean,
    focused: Boolean,
    separated: Boolean,
    direction: LayoutDirection,
    cellSize: Dp,
    cellGap: Dp,
    modifier: Modifier = Modifier,
) {
    val theme = AntTheme.current
    val shape = RoundedCornerShape(8.dp)
    val border = when {
        error -> theme.brandError
        focused -> theme.brandPrimary
        else -> theme.borderColorBase
    }
    val caretIndex = value.length.takeIf { focused && it < count }
    val caretAlpha = if (caretIndex != null) {
        val transition = rememberInfiniteTransition(label = "Passcode caret")
        val opacity by transition.animateFloat(
            initialValue = 1f, targetValue = 1f,
            animationSpec = infiniteRepeatable(keyframes {
                durationMillis = 1_000
                1f at 0
                1f at 600
                0f at 800
                1f at 1_000
            }),
            label = "Opacity",
        )
        opacity
    } else 0f
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        Row(
            modifier.then(if (separated) Modifier else Modifier.clip(shape).border(1.dp, border, shape)),
            horizontalArrangement = Arrangement.spacedBy(if (separated) cellGap else 0.dp),
        ) {
            repeat(count) { index ->
                val cell = if (separated) {
                    Modifier.clip(shape).border(1.dp, if (error || index == caretIndex) border else theme.borderColorBase, shape)
                } else if (index < count - 1) Modifier.sideBorders(theme.borderColorBase, end = 1.dp)
                else Modifier
                Box(
                    Modifier.size(cellSize).background(theme.fillBase).then(cell),
                    contentAlignment = Alignment.Center,
                ) {
                    val character = value.getOrNull(index)
                    when {
                        character != null && masked -> Box(Modifier.size(10.dp).background(theme.colorTextBase, CircleShape))
                        character != null -> Text(character.toString(), style = TextStyle(fontSize = 18.sp))
                        index == caretIndex -> Box(Modifier.size(2.dp, 20.dp).alpha(caretAlpha).background(theme.brandPrimary))
                    }
                }
            }
        }
    }
}

/**
 * Displays text edited by an app-provided keypad. Set [focused] while the keypad is open.
 * [caretPosition] is the insertion offset in [value]. Supply [onCaretMove] to handle taps
 * that move the caret, and update the offset when editing the value.
 */
@Composable
fun VirtualInput(
    value: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    disabled: Boolean = LocalAntDisabled.current,
    onPress: () -> Unit,
    onClear: (() -> Unit)? = null,
    focused: Boolean = false,
    caretPosition: Int = value.length,
    onCaretMove: ((Int) -> Unit)? = null,
    textAlign: TextAlign = TextAlign.Left,
    fontSize: TextUnit = 17.sp,
    caretWidth: Dp = 2.dp,
    caretColor: Color = AntTheme.current.brandPrimary,
) {
    val theme = AntTheme.current
    val position = caretPosition.coerceIn(0, value.length)
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val scroll = rememberScrollState()
    val active = focused && !disabled
    val press by rememberUpdatedState(onPress)
    val moveCaret by rememberUpdatedState(onCaretMove)
    val currentValue by rememberUpdatedState(value)
    val currentPosition by rememberUpdatedState(position)
    var dragging by remember { mutableStateOf(false) }
    var viewportWidth by remember { mutableIntStateOf(0) }
    val blink = if (active) {
        rememberInfiniteTransition(label = "Virtual input caret").animateFloat(
            initialValue = 1f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(keyframes {
                durationMillis = 1000
                1f at 600
                0f at 800
            }),
            label = "Caret opacity",
        )
    } else null
    val caretPixels = with(LocalDensity.current) { caretWidth.roundToPx() }
    LaunchedEffect(layout, position, viewportWidth, active) {
        val result = layout ?: return@LaunchedEffect
        if (result.layoutInput.text.text != value.ifEmpty { placeholder }) return@LaunchedEffect
        val x = result.getCursorRect(position).left.toInt()
        when {
            x < scroll.value -> scroll.scrollTo(x)
            x + caretPixels > scroll.value + viewportWidth ->
                scroll.scrollTo(x + caretPixels - viewportWidth)
        }
    }

    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        BoxWithConstraints(
            Modifier.weight(1f)
                .onSizeChanged { viewportWidth = it.width }
                .semantics(mergeDescendants = true) {
                    if (disabled) disabled()
                    else onClick {
                        moveCaret?.invoke(currentValue.length)
                        press()
                        true
                    }
                },
        ) {
            val width = maxWidth
            Text(
                value.ifEmpty { placeholder },
                Modifier.horizontalScroll(scroll)
                    .widthIn(min = width)
                    .then(if (disabled) Modifier else Modifier.pointerInput(Unit) {
                        detectTapGestures { point ->
                            val currentLayout = layout
                            val offset = if (currentValue.isEmpty() || currentLayout == null) {
                                currentValue.length
                            } else {
                                currentLayout.getOffsetForPosition(point).coerceIn(0, currentValue.length)
                            }
                            moveCaret?.invoke(offset)
                            press()
                        }
                    })
                    .then(if (!active || onCaretMove == null) Modifier else Modifier.pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val result = layout ?: return@awaitEachGesture
                            if (currentValue.isEmpty() || result.layoutInput.text.text != currentValue) {
                                return@awaitEachGesture
                            }
                            val start = result.getCursorRect(currentPosition).left
                            if (abs(down.position.x - start) >= 20.dp.toPx()) return@awaitEachGesture
                            fun move(x: Float) {
                                val offset = result.getOffsetForPosition(Offset(start + x - down.position.x, 0f))
                                moveCaret?.invoke(offset.coerceIn(0, currentValue.length))
                            }
                            val drag = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ ->
                                change.consume()
                            } ?: return@awaitEachGesture
                            dragging = true
                            try {
                                move(drag.position.x)
                                horizontalDrag(drag.id) {
                                    move(it.position.x)
                                    it.consume()
                                }
                            } finally {
                                dragging = false
                            }
                        }
                    })
                    .drawWithContent {
                        drawContent()
                        val result = layout
                        if (blink != null && result != null &&
                            result.layoutInput.text.text == value.ifEmpty { placeholder }
                        ) {
                            val cursorX = when {
                                value.isNotEmpty() -> result.getCursorRect(position).left
                                textAlign == TextAlign.Right -> size.width
                                textAlign == TextAlign.Center -> size.width / 2f
                                else -> 0f
                            }
                            val x = round(cursorX).coerceIn(0f, (size.width - caretPixels).coerceAtLeast(0f))
                            val top = round(fontSize.toPx() * 0.065f)
                            val bottom = round(fontSize.toPx() * 1.3f)
                            drawRect(
                                caretColor,
                                topLeft = Offset(x, top),
                                size = Size(caretPixels.toFloat(), bottom - top),
                                alpha = if (dragging) 1f else blink.value,
                            )
                        }
                    }
                    .padding(end = if (value.isEmpty()) 0.dp else caretWidth),
                style = TextStyle(
                    fontSize = fontSize,
                    lineHeight = fontSize * 1.5f,
                    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
                    letterSpacing = if (value.isEmpty()) 0.sp else 1.sp,
                    textAlign = textAlign,
                    color = when {
                        value.isEmpty() -> theme.colorIconBase
                        disabled -> theme.colorTextDisabled
                        else -> theme.colorTextBase
                    },
                ),
                maxLines = 1,
                overflow = TextOverflow.Clip,
                softWrap = false,
                onTextLayout = { layout = it },
            )
        }
        if (active && onClear != null && value.isNotEmpty()) {
            Spacer(Modifier.width(8.dp))
            Icon(
                MobileIcon.CloseCircleFill,
                Modifier.clickable(role = Role.Button, onClickLabel = "Clear", onClick = onClear)
                    .padding(3.dp),
                size = 15.sp,
                color = theme.colorIconBase,
            )
        }
    }
}
