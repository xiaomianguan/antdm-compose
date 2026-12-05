package com.antdm.compose

import androidx.compose.foundation.layout.offset

import androidx.compose.foundation.layout.wrapContentSize

import androidx.compose.ui.platform.LocalDensity

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.locale.AntLocale
import com.antdm.compose.locale.FormLocale
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class FormLayout { Horizontal, Vertical }
enum class RequiredMark { Required, Optional, Hidden, TextRequired }

data class FormRule(
    val required: Boolean = false,
    val pattern: Regex? = null,
    val minLength: Int? = null,
    val maxLength: Int? = null,
    val whitespace: Boolean = false,
    val warningOnly: Boolean = false,
    val message: String? = null,
    val validator: (suspend (value: Any?, values: Map<String, Any?>) -> String?)? = null,
)

data class FormFieldErrors(val errors: kotlin.collections.List<String>, val warnings: kotlin.collections.List<String>)

data class FormSubmission(
    val values: Map<String, Any?>,
    val fields: Map<String, FormFieldErrors>,
    val outOfDate: Boolean = false,
) {
    val isValid: Boolean get() = !outOfDate && fields.values.none { it.errors.isNotEmpty() }
}

internal data class FieldSpec(
    val label: String,
    val rules: kotlin.collections.List<FormRule>,
    val locale: FormLocale,
)

@Stable
class FormState(initialValues: Map<String, Any?> = emptyMap()) {
    internal val fields = mutableStateMapOf<String, FieldSpec>()
    private var initial = initialValues.toMap()
    private val data = mutableStateMapOf<String, Any?>().apply { putAll(initial) }
    private val touched = mutableStateMapOf<String, Boolean>()
    private val versions = mutableStateMapOf<String, Int>()
    private val tickets = mutableMapOf<String, Int>()
    private val results = mutableStateMapOf<String, FormFieldErrors>()
    private val validating = mutableStateMapOf<String, Boolean>()
    private var generation = 0
    private var submitCurrent: (() -> Unit)? = null

    fun getFieldValue(name: String): Any? = data[name]
    fun getFieldsValue(): Map<String, Any?> = data.toMap()
    fun getFieldErrors(name: String): FormFieldErrors? = results[name]
    fun isFieldTouched(name: String): Boolean = touched[name] == true
    fun isFieldValidating(name: String): Boolean = validating[name] == true

    fun setFieldValue(name: String, value: Any?) = update(name, value, touch = false)
    fun setFieldsValue(values: Map<String, Any?>) { values.forEach { (name, value) -> setFieldValue(name, value) } }

    internal fun change(name: String, value: Any?) = update(name, value, touch = true)
    internal fun revision(name: String): Int = versions[name] ?: 0
    internal fun setInitialValues(values: Map<String, Any?>) {
        if (initial == values) return
        if (initial.isEmpty()) values.forEach { (name, value) ->
            if (!data.containsKey(name)) update(name, value, touch = false)
        }
        initial = values.toMap()
    }

    private fun update(name: String, value: Any?, touch: Boolean) {
        if (touch) touched[name] = true
        if (data.containsKey(name) && data[name] == value) return
        data[name] = value
        invalidate(name)
    }

    private fun invalidate(name: String) {
        generation++
        versions[name] = revision(name) + 1
        tickets[name] = (tickets[name] ?: 0) + 1
        results.remove(name)
        validating.remove(name)
    }

    fun resetFields(names: Collection<String>? = null) {
        (names ?: (data.keys + initial.keys + fields.keys)).toList().forEach { name ->
            if (initial.containsKey(name)) data[name] = initial[name] else data.remove(name)
            touched.remove(name)
            invalidate(name)
        }
    }

    fun submit() { checkNotNull(submitCurrent) { "FormState must be attached to a Form" }.invoke() }

    internal fun attach(submit: () -> Unit): () -> Unit {
        submitCurrent = submit
        return { if (submitCurrent === submit) submitCurrent = null }
    }

    suspend fun validateFields(names: Collection<String>? = null): FormSubmission = validateFields(names, validateOnly = false)

    /** Computes validation results without updating mounted fields' errors or loading indicators. */
    suspend fun validateFields(names: Collection<String>? = null, validateOnly: Boolean): FormSubmission {
        val snapshot = getFieldsValue()
        val currentGeneration = generation
        val spec = fields.toMap()
        val checked = (names ?: spec.keys).mapNotNull { name ->
            val field = spec[name] ?: return@mapNotNull null
            val result = if (validateOnly) evaluate(name, field, snapshot)
            else validate(name, field, snapshot, currentGeneration)
            name to result
        }.toMap()
        return FormSubmission(snapshot, checked.filterValues { it.errors.isNotEmpty() || it.warnings.isNotEmpty() }, generation != currentGeneration)
    }

    private suspend fun validate(
        name: String,
        spec: FieldSpec,
        values: Map<String, Any?>,
        currentGeneration: Int,
    ): FormFieldErrors {
        val ticket = (tickets[name] ?: 0) + 1
        tickets[name] = ticket
        validating[name] = true
        try {
            val result = evaluate(name, spec, values)
            if (tickets[name] == ticket && generation == currentGeneration) results[name] = result
            return result
        } finally {
            if (tickets[name] == ticket) validating.remove(name)
        }
    }
}

private suspend fun evaluate(name: String, spec: FieldSpec, values: Map<String, Any?>): FormFieldErrors {
    val errors = mutableListOf<String>()
    val warnings = mutableListOf<String>()
    for (rule in spec.rules) {
        val message = rule.messageFor(values[name], values, spec) ?: continue
        if (rule.warningOnly) warnings.add(message) else errors.add(message)
    }
    return FormFieldErrors(errors, warnings)
}

private suspend fun FormRule.messageFor(value: Any?, values: Map<String, Any?>, field: FieldSpec): String? {
    val text = value as? String
    val size = when (value) {
        is String -> value.length
        is Collection<*> -> value.size
        else -> null
    }
    val missing = value == null || size == 0
    val key = when {
        required && missing -> "required"
        missing -> null
        whitespace && text?.isBlank() == true -> "whitespace"
        pattern != null && !pattern.containsMatchIn(value.toString()) -> "pattern.mismatch"
        minLength != null && size != null && size < minLength -> "string.min"
        maxLength != null && size != null && size > maxLength -> "string.max"
        else -> null
    }
    if (key != null) {
        return message ?: (field.locale.validateMessages[key] ?: "Invalid value")
            .replace("\${label}", field.label)
            .replace("\${min}", minLength?.toString().orEmpty())
            .replace("\${max}", maxLength?.toString().orEmpty())
            .replace("\${pattern}", pattern?.pattern.orEmpty())
    }
    if (validator == null) return null
    return try {
        validator.invoke(value, values)?.let { message ?: it }
    } catch (canceled: CancellationException) {
        throw canceled
    } catch (failure: Exception) {
        message ?: failure.message ?: "Invalid value"
    }
}

@Composable
fun rememberFormState(initialValues: Map<String, Any?> = emptyMap()): FormState =
    remember { FormState(initialValues) }

private data class FormContext(
    val state: FormState,
    val layout: FormLayout,
    val requiredMark: RequiredMark,
    val labelWidth: Dp,
)
private val LocalForm = staticCompositionLocalOf<FormContext?> { null }

@Composable
fun Form(
    modifier: Modifier = Modifier,
    initialValues: Map<String, Any?>? = null,
    state: FormState = rememberFormState(initialValues.orEmpty()),
    layout: FormLayout = FormLayout.Horizontal,
    requiredMark: RequiredMark = RequiredMark.Required,
    renderHeader: String? = null,
    renderFooter: String? = null,
    disabled: Boolean? = null,
    onFinish: (Map<String, Any?>) -> Unit = {},
    onFinishFailed: (FormSubmission) -> Unit = {},
    mode: ListMode = ListMode.Default,
    labelWidth: Dp = AntTheme.current.prefixWidth,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val finish by rememberUpdatedState(onFinish)
    val fail by rememberUpdatedState(onFinishFailed)
    SideEffect { if (initialValues != null) state.setInitialValues(initialValues) }
    DisposableEffect(state) {
        val detach = state.attach {
            scope.launch {
                val result = state.validateFields()
                if (result.isValid) finish(result.values) else fail(result)
            }
        }
        onDispose(detach)
    }
    CompositionLocalProvider(LocalForm provides FormContext(state, layout, requiredMark, labelWidth)) {
        DisabledProvider(disabled) {
            List(modifier = modifier, renderHeader = renderHeader, renderFooter = renderFooter, mode = mode) { content() }
        }
    }
}

/** Reads a field as Compose state, without requiring the caller to be inside a Form item. */
@Composable
fun FormWatch(state: FormState, name: String): Any? {
    val value by remember(state, name) { derivedStateOf { state.getFieldValue(name) } }
    return value
}

/** Renders a subtree from selected form fields. */
@Composable
fun FormSubscribe(
    names: Set<String>,
    state: FormState? = LocalForm.current?.state,
    content: @Composable (Map<String, Any?>) -> Unit,
) {
    val values by remember(state, names) {
        derivedStateOf { names.associateWith { state?.getFieldValue(it) } }
    }
    content(values)
}

@Stable
class FormField internal constructor(private val state: FormState?, private val name: String?) {
    val value: Any? get() = if (name != null) state?.getFieldValue(name) else null
    val errors: FormFieldErrors? get() = if (name != null) state?.getFieldErrors(name) else null
    fun change(value: Any?) { if (name != null) state?.change(name, value) }
}

@Composable
fun FormItem(
    name: String? = null,
    label: String? = null,
    modifier: Modifier = Modifier,
    rules: kotlin.collections.List<FormRule> = emptyList(),
    layout: FormLayout? = null,
    noStyle: Boolean = false,
    preserve: Boolean = true,
    required: Boolean = rules.any { it.required },
    hasFeedback: Boolean = false,
    validateOnChange: Boolean = true,
    validateDebounceMillis: Long = 0,
    dependencies: Set<String> = emptySet(),
    help: String? = null,
    extra: (@Composable () -> Unit)? = null,
    arrow: ListArrow? = null,
    onPress: (() -> Unit)? = null,
    labelHelp: String? = null,
    helpIcon: (@Composable () -> Unit)? = null,
    content: @Composable (FormField) -> Unit,
) {
    val context = LocalForm.current
    val state = context?.state
    val field = remember(state, name) { FormField(state, name) }
    val locale = AntLocale.current.form
    val spec = FieldSpec(label ?: name.orEmpty(), rules, locale)
    if (state != null && name != null) {
        val keep by rememberUpdatedState(preserve)
        DisposableEffect(state, name) {
            state.fields[name] = spec
            onDispose {
                state.fields.remove(name)
                if (!keep) state.resetFields(listOf(name))
            }
        }
        SideEffect { state.fields[name] = spec }
        val revision = state.revision(name)
        val depRevisions = dependencies.map(state::revision)
        LaunchedEffect(state, name, revision, depRevisions, validateOnChange, validateDebounceMillis) {
            if (validateOnChange && state.isFieldTouched(name) && rules.isNotEmpty()) {
                delay(validateDebounceMillis.coerceAtLeast(0))
                state.validateFields(listOf(name))
            }
        }
    }

    val theme = AntTheme.current
    val issues = field.errors
    val validating = name != null && state?.isFieldValidating(name) == true
    val status = when {
        issues?.errors?.isNotEmpty() == true -> InputStatus.Error
        issues?.warnings?.isNotEmpty() == true -> InputStatus.Warning
        else -> null
    }
    val feedback: (@Composable () -> Unit)? = if (!hasFeedback) null else when {
        validating -> { { ActivityIndicator() } }
        status == InputStatus.Error -> { { Icon("close-circle", size = 16.sp, color = theme.brandError) } }
        status == InputStatus.Warning -> { { Icon("exclamation-circle", size = 16.sp, color = theme.brandWarning) } }
        issues != null -> { { Icon("check-circle", size = 16.sp, color = theme.brandSuccess) } }
        else -> null
    }
    val fieldContent: @Composable () -> Unit = {
        CompositionLocalProvider(LocalFormItemStatus provides status, LocalFormItemFeedback provides feedback) { content(field) }
    }
    if (noStyle) {
        fieldContent()
        return
    }
    val position = layout ?: context?.layout ?: FormLayout.Horizontal
    val mark = context?.requiredMark ?: RequiredMark.Required
    val vertical = position == FormLayout.Vertical
    val labelContent: @Composable () -> Unit = {
        if (label != null) {
            val labelModifier = if (vertical) Modifier else {
                Modifier.width(context?.labelWidth ?: theme.prefixWidth).padding(end = 12.dp)
            }
            Row(labelModifier, verticalAlignment = Alignment.CenterVertically) {
                // Web `.adm-form-item-label`: text-secondary, line-height 1.5; vertical labels are 15px,
                // horizontal ones inherit the 17px list item size.
                val fontSize = if (vertical) 15.sp else theme.fontSizeHeading
                val labelStyle = TextStyle(
                    color = theme.colorTextParagraph,
                    fontSize = fontSize,
                    lineHeight = fontSize * 1.5f,
                    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
                )
                Box {
                    Text(label, style = labelStyle)
                    if (required && mark == RequiredMark.Required) {
                        // `.adm-form-item-required-asterisk`: absolutely positioned at left: -0.6em.
                        val shift = with(LocalDensity.current) { (fontSize * 0.6f).toDp() }
                        Text(
                            "*",
                            Modifier.align(Alignment.TopStart).wrapContentSize(unbounded = true).offset(x = -shift),
                            style = labelStyle.copy(color = theme.brandError),
                        )
                    }
                }
                if (labelHelp != null) {
                    Tooltip(labelHelp, mode = TooltipMode.Dark) { toggle ->
                        Box(Modifier.clickable(onClickLabel = "Help", onClick = toggle).padding(horizontal = 4.dp)) {
                            (helpIcon ?: LocalAntIcons.current.formHelp)?.invoke()
                                ?: Icon(MobileIcon.QuestionCircleOutline, size = 16.sp, color = theme.colorTextCaption)
                        }
                    }
                }
                val marker = when {
                    required && mark == RequiredMark.TextRequired -> locale.required
                    !required && mark == RequiredMark.Optional -> locale.optional
                    else -> null
                }
                if (marker != null) Text(marker, Modifier.padding(start = 4.dp),
                    style = labelStyle.copy(color = theme.colorTextCaption))
            }
        }
    }
    val control: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth()) {
            fieldContent()
            if (help != null) Brief(help)
            else {
                issues?.errors?.forEach { Text(it, style = TextStyle(color = theme.brandError, fontSize = theme.fontSizeCaptionSm)) }
                issues?.warnings?.forEach { Text(it, style = TextStyle(color = theme.brandWarning, fontSize = theme.fontSizeCaptionSm)) }
            }
        }
    }
    ListItem(modifier = modifier, wrap = true, onPress = onPress, extra = extra, arrow = arrow, startPadding = 16.dp) {
        if (vertical) {
            Column {
                labelContent()
                control()
            }
        } else {
            // Web horizontal items use `--align-items: stretch`: the label column and the field both
            // start at the item's top padding, so multi-line fields keep the label on their first line.
            Row(verticalAlignment = Alignment.Top) {
                labelContent()
                Box(Modifier.weight(1f)) { control() }
            }
        }
    }
}
