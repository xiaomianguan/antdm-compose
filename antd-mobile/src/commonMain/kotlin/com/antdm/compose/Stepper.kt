package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.internal.MiniDecimal
import com.antdm.compose.internal.rememberPressState
import com.antdm.compose.internal.rnPressable
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Geometry and surface overrides for the stepper. */
data class StepperStyles(
    val height: Dp = 28.dp,
    val buttonWidth: Dp = height,
    val innerGap: Dp = 2.dp,
    val radius: Dp = 2.dp,
    val borderColor: Color? = null,
    val activeBorderColor: Color? = borderColor,
    val inputBackground: Color? = null,
)

/**
 * Port of RN `Stepper` (number mode). [value] non-null → controlled.
 * With [allowEmpty], clearing the input reports `null`.
 */
@Composable
fun Stepper(
    modifier: Modifier = Modifier,
    value: Double? = null,
    defaultValue: Double? = 0.0,
    onChange: ((Double?) -> Unit)? = null,
    min: Double? = null,
    max: Double? = null,
    step: Double = 1.0,
    digits: Int? = null,
    allowEmpty: Boolean = false,
    disabled: Boolean = LocalAntDisabled.current,
    readOnly: Boolean = false,
    formatter: ((Double) -> String)? = null,
    parser: ((String) -> Double)? = null,
    width: Dp? = 100.dp,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    controlled: Boolean = value != null,
    styles: StepperStyles = StepperStyles(),
) = StepperCore(
    modifier = modifier,
    controlledValue = if (controlled) value?.let { MiniDecimal.of(it) } else null,
    controlled = controlled,
    defaultValue = defaultValue?.let { MiniDecimal.of(it) },
    onChange = { onChange?.invoke(it?.toDouble()) },
    min = min?.let { MiniDecimal.of(it) },
    max = max?.let { MiniDecimal.of(it) },
    step = MiniDecimal.of(step),
    digits = digits,
    allowEmpty = allowEmpty,
    disabled = disabled,
    readOnly = readOnly,
    formatter = formatter?.let { f -> { d: MiniDecimal -> f(d.toDouble()) } },
    parser = parser?.let { p -> { t: String -> MiniDecimal.of(p(t)) } },
    toDisplay = { d -> d.toString() },
    width = width,
    onFocus = onFocus,
    onBlur = onBlur,
    styles = styles,
)

/** RN `Stepper stringMode`: arbitrary precision values carried as strings. */
@Composable
fun StringStepper(
    modifier: Modifier = Modifier,
    value: String? = null,
    defaultValue: String? = "0",
    onChange: ((String?) -> Unit)? = null,
    min: String? = null,
    max: String? = null,
    step: String = "1",
    digits: Int? = null,
    allowEmpty: Boolean = false,
    disabled: Boolean = LocalAntDisabled.current,
    readOnly: Boolean = false,
    width: Dp? = 100.dp,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    styles: StepperStyles = StepperStyles(),
) = StepperCore(
    modifier = modifier,
    controlledValue = value?.let { MiniDecimal.parse(it) },
    controlled = value != null,
    defaultValue = defaultValue?.let { MiniDecimal.parse(it) },
    onChange = { onChange?.invoke(it?.toString()) },
    min = min?.let { MiniDecimal.parse(it) },
    max = max?.let { MiniDecimal.parse(it) },
    step = MiniDecimal.parse(step) ?: MiniDecimal.of(1),
    digits = digits,
    allowEmpty = allowEmpty,
    disabled = disabled,
    readOnly = readOnly,
    formatter = null,
    parser = null,
    toDisplay = { it.toString() },
    width = width,
    onFocus = onFocus,
    onBlur = onBlur,
    styles = styles,
)

@Composable
private fun StepperCore(
    modifier: Modifier,
    controlledValue: MiniDecimal?,
    controlled: Boolean,
    defaultValue: MiniDecimal?,
    onChange: (MiniDecimal?) -> Unit,
    min: MiniDecimal?,
    max: MiniDecimal?,
    step: MiniDecimal,
    digits: Int?,
    allowEmpty: Boolean,
    disabled: Boolean,
    readOnly: Boolean,
    formatter: ((MiniDecimal) -> String)?,
    parser: ((String) -> MiniDecimal)?,
    toDisplay: (MiniDecimal) -> String,
    width: Dp?,
    onFocus: (() -> Unit)?,
    onBlur: (() -> Unit)?,
    styles: StepperStyles,
) {
    val theme = AntTheme.current
    val haptics = LocalAntHaptics.current
    var innerValue by remember { mutableStateOf(defaultValue) }
    val merged: MiniDecimal? = if (controlled) controlledValue else innerValue

    fun fixed(v: MiniDecimal): String = if (digits != null) v.toFixed(digits) else toDisplay(v)
    fun format(v: MiniDecimal?): String = if (v == null) "" else formatter?.invoke(v) ?: fixed(v)

    fun setMerged(v: MiniDecimal?) {
        if (!controlled) innerValue = v
        if (v != merged) onChange(v)
    }

    fun setWithCheck(next: MiniDecimal) {
        var t = next
        if (min != null && t <= min) t = min
        if (max != null && max <= t) t = max
        if (digits != null) t = MiniDecimal.parse(t.toFixed(digits)) ?: t
        setMerged(t)
    }

    val plusDisabled = disabled || (merged != null && max != null && merged >= max)
    val minusDisabled = disabled || (merged != null && min != null && merged <= min)
    val latestMerged by rememberUpdatedState(merged)
    val latestPlusDisabled by rememberUpdatedState(plusDisabled)
    val latestMinusDisabled by rememberUpdatedState(minusDisabled)

    fun stepBy(plus: Boolean) {
        if ((plus && latestPlusDisabled) || (!plus && latestMinusDisabled)) return
        haptics?.invoke(HapticsComponent.Stepper)
        val s = if (plus) step else step.negate()
        setWithCheck((latestMerged ?: MiniDecimal.ZERO) + s)
    }

    var focused by remember { mutableStateOf(false) }
    var inputText by remember { mutableStateOf(format(merged)) }
    LaunchedEffect(focused, merged, digits) { if (!focused) inputText = format(merged) }

    fun parse(t: String): MiniDecimal? {
        if (t.isEmpty()) return null
        if (parser != null) return runCatching { parser(t) }.getOrNull()
        return MiniDecimal.parse(t)
    }

    val scope = rememberCoroutineScope()
    var repeatJob by remember { mutableStateOf<Job?>(null) }
    fun longPress(plus: Boolean) {
        repeatJob?.cancel()
        repeatJob = scope.launch {
            var time = 1000L
            while (true) {
                stepBy(plus)
                delay(maxOf(time, 100L))
                time -= 400
            }
        }
    }

    @Composable
    fun StepButton(isDisabled: Boolean, plus: Boolean) {
        val press = rememberPressState(onPressOut = { repeatJob?.cancel() })
        Box(
            Modifier
                .width(styles.buttonWidth)
                .fillMaxHeight()
                .background(if (press.pressed && !isDisabled) theme.fillTap else theme.fillGrey)
                .rnPressable(press, enabled = !isDisabled, onLongPress = { longPress(plus) }) { stepBy(plus) },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (plus) MobileIcon.AddOutline else MobileIcon.MinusOutline,
                Modifier.semantics { contentDescription = if (plus) "Increase" else "Decrease" },
                size = 15.sp,
                color = if (isDisabled) theme.colorTextDisabled else theme.brandPrimary,
            )
        }
    }

    val shape = RoundedCornerShape(styles.radius)
    val border = if (focused) styles.activeBorderColor else styles.borderColor
    InputImpl(
        modifier = modifier.height(styles.height).clip(shape)
            .then(if (border == null) Modifier else Modifier.border(1.dp, border, shape)),
        value = inputText,
        onChangeText = { v ->
            if (disabled) return@InputImpl
            inputText = v
            val parsed = parse(v)
            if (parsed == null) {
                if (allowEmpty) setMerged(null) else setMerged(defaultValue)
            } else setWithCheck(parsed)
        },
        defaultValue = "",
        placeholder = "",
        allowClear = false,
        clearIcon = null,
        disabled = disabled,
        readOnly = readOnly,
        maxLength = null,
        prefix = { StepButton(minusDisabled, plus = false) },
        suffix = { StepButton(plusDisabled, plus = true) },
        showCount = false,
        countFormatter = null,
        status = null,
        type = InputType.Text,
        inputStyle = TextStyle.Default,
        inputModifier = Modifier,
        selectTextOnFocus = true,
        autoFocus = false,
        onFocus = {
            focused = true
            inputText = merged?.let { toDisplay(it) } ?: ""
            onFocus?.invoke()
        },
        onBlur = { focused = false; onBlur?.invoke() },
        onSubmitEditing = null,
        keyboardOptions = null,
        styles = InputStyles(
            containerWidth = width,
            inputBackground = styles.inputBackground ?: theme.fillGrey,
            inputTextAlign = TextAlign.Center,
            inputFontSize = theme.fontSizeBase,
            prefixMargin = styles.innerGap,
            suffixMargin = styles.innerGap,
            stretchAffixes = true,
        ),
        multiline = null,
    )
}
