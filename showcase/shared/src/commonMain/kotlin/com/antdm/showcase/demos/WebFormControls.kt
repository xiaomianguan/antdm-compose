package com.antdm.showcase.demos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import com.antdm.compose.Button
import com.antdm.compose.ButtonSize
import com.antdm.compose.ButtonType
import com.antdm.compose.DatePicker
import com.antdm.compose.Form
import com.antdm.compose.FormField
import com.antdm.compose.FormItem
import com.antdm.compose.FormLayout
import com.antdm.compose.FormRule
import com.antdm.compose.Input
import com.antdm.compose.Selector
import com.antdm.compose.SelectorOption
import com.antdm.compose.Slider
import com.antdm.compose.Stepper
import com.antdm.compose.Switch
import com.antdm.compose.Text
import com.antdm.compose.TextArea
import com.antdm.compose.rememberFormState
import com.antdm.compose.showAlertDialog
import kotlinx.datetime.LocalDateTime

@Composable
internal fun MixedLayoutFormExample() {
    val horizontal = rememberFormState()
    val vertical = rememberFormState(mapOf("stepper-demo" to 0.0))
    val nameRule = remember { listOf(FormRule(required = true, message = "姓名不能为空")) }
    val amountRule = remember { listOf(FormRule(validator = { value, _ ->
        val number = (value as? Number)?.toDouble()
        if (number != null && number in 1.0..5.0) null else "数量必须介于 1 和 5 之间"
    })) }
    val fruits = remember { listOf(SelectorOption("apple", "苹果"), SelectorOption("orange", "橘子"), SelectorOption("banana", "香蕉")) }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        Form(state = horizontal, layout = FormLayout.Horizontal, renderHeader = "水平布局表单") {
            FormItem(name = "name", label = "姓名", rules = nameRule) { DemoFormInput(it, "请输入姓名") }
            FormItem(name = "address", label = "地址", labelHelp = "详情地址") {
                TextArea(value = it.value as? String ?: "", onChangeText = it::change,
                    placeholder = "请输入地址", maxLength = 100, rows = 2, showCount = true)
            }
            FormItem(name = "amount", label = "数量") {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    Stepper(value = it.value as? Double, onChange = it::change)
                }
            }
            FormItem(name = "delivery", label = "送货上门") {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    Switch(checked = it.value as? Boolean ?: false, onChange = { value -> it.change(value) })
                }
            }
        }
        FormSubmit(horizontal::submit)
        Form(
            state = vertical,
            layout = FormLayout.Vertical,
            renderHeader = "竖直布局表单",
            onFinish = { values ->
                showAlertDialog { Text(values.entries.joinToString("\n") { "${it.key}: ${it.value}" }) }
            },
        ) {
            FormItem(name = "name", label = "姓名", rules = nameRule) { DemoFormInput(it, "请输入姓名") }
            FormItem(name = "address", label = "地址", labelHelp = "详情地址") { DemoFormInput(it, "请输入地址") }
            FormItem(name = "birthday", label = "生日") {
                DatePicker(value = it.value as? LocalDateTime, onOk = it::change) { value, open ->
                    Text(value, Modifier.fillMaxWidth().clickable(onClick = open))
                }
            }
            FormItem(name = "favoriteFruits", label = "喜爱的水果") {
                val selected = (it.value as? List<*>)?.filterIsInstance<String>().orEmpty()
                Selector(fruits, value = selected, columns = 3, multiple = true, onChange = it::change)
            }
            FormItem(name = "slider-demo", label = "滑块选择") {
                Slider(value = it.value as? Float ?: 0f, ticks = true, step = 10f, onChange = it::change)
            }
            FormItem(name = "stepper-demo", label = "数量", rules = amountRule) {
                Stepper(value = it.value as? Double ?: 0.0, onChange = it::change)
            }
            FormItem(name = "disabledField", label = "禁用") {
                Input(placeholder = "禁止输入", disabled = true)
            }
        }
        FormSubmit(vertical::submit)
    }
}

@Composable
private fun DemoFormInput(field: FormField, placeholder: String) {
    Input(value = field.value as? String ?: "", onChangeText = field::change, placeholder = placeholder)
}

@Composable
private fun FormSubmit(onPress: () -> Unit) {
    Button("提交", modifier = Modifier.padding(12.dp), type = ButtonType.Primary, size = ButtonSize.Large,
        block = true, onPress = onPress)
}

@Composable
internal fun FocusReferenceFormExample() {
    val focus = remember { FocusRequester() }
    val state = rememberFormState()
    Form(state = state, renderHeader = "收集子组件 Ref") {
        FormItem(name = "focusInput", label = "输入框引用") {
            Input(
                value = it.value as? String ?: "",
                onChangeText = it::change,
                inputModifier = Modifier.focusRequester(focus),
                placeholder = "请输入",
            )
        }
        FormItem { Button("聚焦输入框", onPress = { focus.requestFocus() }) }
    }
}
