package com.antdm.showcase.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.antdm.compose.*
import kotlinx.coroutines.delay

/** components/input/demo/basic.tsx */
@Composable
fun InputDemo() {
    var value by remember { mutableStateOf("") }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        List(renderHeader = "基本用法") { ListItem { Input(placeholder = "请输入内容") } }
        List(renderHeader = "受控模式") {
            ListItem { Input(placeholder = "请输入内容", value = value, onChangeText = { value = it }) }
        }
        List(renderHeader = "带清除按钮") { ListItem { Input(allowClear = true, placeholder = "allowClear") } }
        List(renderHeader = "前缀和后缀") {
            ListItem { Input(prefix = { Text("前缀") }, suffix = { Text("后缀") }, placeholder = "prefix / suffix") }
        }
        List(renderHeader = "带字数提示") {
            ListItem { Input(showCount = true, placeholder = "showCount") }
            ListItem {
                Input(
                    maxLength = 5,
                    countFormatter = { "${it.count}/${it.maxLength}" },
                    placeholder = "showCount.formatter",
                )
            }
        }
        List(renderHeader = "TextArea") {
            ListItem {
                TextArea(rows = 4, maxLength = 100, showCount = true, allowClear = true, placeholder = "固定行数 row={4}")
            }
        }
        List(renderHeader = "根据内容自动调整高度") {
            ListItem { TextArea(autoSize = AutoSize(), placeholder = "autoSize={true}", onChangeText = { println(it) }) }
            ListItem { TextArea(autoSize = AutoSize(minRows = 2, maxRows = 6), placeholder = "autoSize={{ minRows: 2, maxRows: 6 }}") }
        }
    }
}

/** components/stepper/demo/basic.tsx */
@Composable
fun StepperDemo() {
    Column(Modifier.verticalScroll(rememberScrollState())) {
        List(renderHeader = "基础用法") {
            ListItem(extra = { Stepper(defaultValue = 1.0, onChange = { println(it) }) }) { Text("基础用法") }
            ListItem(extra = { Stepper(step = 10.0, defaultValue = 10.0) }) { Text("步长设置") }
            ListItem(extra = { Stepper(min = -5.0, max = 5.0) }) { Text("限制输入范围") }
            ListItem(extra = { Stepper(digits = 1) }) { Text("格式化到一位小数") }
            ListItem(
                extra = {
                    Stepper(
                        defaultValue = 93.0,
                        formatter = { v -> "$ ${fmtNum(v)}" },
                        parser = { t -> t.replace("$", "").trim().toDoubleOrNull() ?: Double.NaN },
                        onChange = { println(it) },
                    )
                },
            ) { Text("自定义格式") }
        }
        List(renderHeader = "状态/样式") {
            ListItem(extra = { Stepper(disabled = true) }) { Text("禁用状态") }
            ListItem(extra = { Stepper(readOnly = true) }) { Text("输入框只读状态") }
            ListItem(
                extra = { Stepper(onFocus = { Toast.info("获得焦点") }, onBlur = { Toast.info("失去焦点") }) },
            ) { Text("获得/失去焦点") }
            ListItem(extra = { Stepper(allowEmpty = true, min = 10.0, max = 20.0, onChange = { println(it) }) }) { Text("允许清空") }
            ListItem(extra = { Stepper(defaultValue = 10000.0, step = 10000.0) }) { Text("自定义样式") }
        }
        var value by remember { mutableStateOf("9999999999999999") }
        List(renderHeader = "stringMode") {
            ListItem {
                StringStepper(defaultValue = "0.000000000000002", step = "0.000000000000001", onChange = { println(it) }, width = null)
            }
            List(renderHeader = "stringMode control") {
                ListItem { StringStepper(value = value, step = "13579", onChange = { value = it ?: "" }, width = null) }
            }
        }
    }
}

internal fun fmtNum(v: Double): String = if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()

/** components/switch/demo/basic.tsx */
@Composable
fun SwitchDemo() {
    var disabled by remember { mutableStateOf(true) }
    var checked by remember { mutableStateOf(false) }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        List(renderHeader = "基本") { ListItem(extra = { Switch() }) { Text("最简单的用法") } }
        List(renderHeader = "不可用") {
            ListItem(extra = { Switch(disabled = disabled) }) { Text("Switch 失效状态") }
            WhiteSpace()
            WingBlank { Button("Toggle disabled", onPress = { disabled = !disabled }, type = ButtonType.Primary, modifier = Modifier.fillMaxWidth()) }
        }
        List(renderHeader = "文字和图标") {
            ListItem(extra = { Switch("开", "关", defaultChecked = true) })
            ListItem(extra = { Switch("1", "0") })
            ListItem(
                extra = {
                    Switch(
                        checkedChildren = { Icon("check", color = Color.White) },
                        unCheckedChildren = { Icon("close", color = Color.White) },
                        defaultChecked = true,
                    )
                },
            )
        }
        List(renderHeader = "加载中") {
            ListItem(extra = { Switch(checked = true, loading = true) }) { Text("标识开关操作仍在执行中") }
            ListItem(extra = { Switch(loading = true) })
        }
        List(renderHeader = "颜色") {
            ListItem(extra = { Switch(checked = true, color = Color.Red) }) { Text("color=\"red\"") }
        }
        List(renderHeader = "异步") {
            ListItem(extra = { Switch(checked = checked, onChange = { v -> delay(1000); checked = v }) }) { Text("onChange 返回 Promise") }
        }
    }
}

/** components/checkbox/demo/basic.tsx */
@Composable
fun CheckboxDemo() {
    var checked by remember { mutableStateOf(true) }
    var disabled by remember { mutableStateOf(false) }
    var checkboxItem1 by remember { mutableStateOf(true) }
    val label = "${if (checked) "Checked" else "Unchecked"}-${if (disabled) "Disabled" else "Enabled"}"
    Column(Modifier.verticalScroll(rememberScrollState())) {
        List(renderHeader = "基本用法") {
            ListItem(thumb = { Checkbox("Checkbox", onChange = { println("checked = $it") }) })
        }
        List(renderHeader = "不可用") {
            ListItem(thumb = { Checkbox(defaultChecked = false, disabled = true) })
            ListItem(thumb = { Checkbox(defaultChecked = true, disabled = true) })
        }
        List(
            header = { ListHeader("受控的Checkbox") },
            footer = {
                Flex {
                    Box(Modifier.flexItem().padding(10.dp)) {
                        Button(if (!checked) "Check" else "Uncheck", onPress = { checked = !checked }, type = ButtonType.Primary, size = ButtonSize.Small, modifier = Modifier.fillMaxWidth())
                    }
                    Box(Modifier.flexItem().padding(10.dp)) {
                        Button(if (!disabled) "Disable" else "Enable", onPress = { disabled = !disabled }, type = ButtonType.Primary, size = ButtonSize.Small, modifier = Modifier.fillMaxWidth())
                    }
                }
            },
        ) {
            ListItem(thumb = { Checkbox(label, checked = checked, disabled = disabled, onChange = { checked = it }) })
        }
        List(renderHeader = "AgreeItem") {
            AgreeItem { Text("Agree agreement agreement agreement agreement agreement agreement agreement") }
        }
        List(renderHeader = "CheckboxItem") {
            CheckboxItem("Option 1", checked = checkboxItem1, onChange = { checkboxItem1 = it })
            CheckboxItem("Option 2")
            CheckboxItem("Option 3", disabled = true)
            CheckboxItem("More...", disabled = true, checked = true, right = true)
        }
        List(renderHeader = "全选\n在实现全选效果时，你可能会用到 indeterminate 属性。") {
            CheckboxGroupExample()
        }
    }
}

private val plainOptions = listOf("Apple", "Pear", "Orange")

@Composable
private fun CheckboxGroupExample() {
    val checkedList = remember { mutableStateListOf("Apple", "Orange") }
    var indeterminate by remember { mutableStateOf(true) }
    var checkAll by remember { mutableStateOf(false) }
    CheckboxItem("Check all", indeterminate = indeterminate, checked = checkAll, onChange = { c ->
        checkedList.clear(); if (c) checkedList.addAll(plainOptions)
        indeterminate = false
        checkAll = c
    })
    WingBlank {
        plainOptions.forEach { a ->
            CheckboxItem(a, checked = a in checkedList, onChange = { c ->
                if (c) { if (a !in checkedList) checkedList.add(a) } else checkedList.remove(a)
                indeterminate = checkedList.isNotEmpty() && checkedList.size < plainOptions.size
                checkAll = checkedList.size == plainOptions.size
            })
        }
    }
}

/** components/radio/demo/basic.tsx */
@Composable
fun RadioDemo() {
    var disabled by remember { mutableStateOf(false) }
    var part1 by remember { mutableStateOf(1) }
    var part2 by remember { mutableStateOf<Any?>(1) }
    var part3 by remember { mutableStateOf<Any?>(1) }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        List(renderHeader = "基本用法") { ListItem(thumb = { Radio("Radio") }) }
        List(
            header = { ListHeader("不可用") },
            footer = { Button("Toggle disabled", onPress = { disabled = !disabled }, type = ButtonType.Primary, modifier = Modifier.fillMaxWidth()) },
        ) {
            ListItem {
                Flex {
                    Radio("Disabled", defaultChecked = false, disabled = disabled)
                    WingBlank()
                    Radio("Disabled", disabled = disabled)
                }
            }
        }
        List(renderHeader = "RadioItem") {
            RadioItem("Use Ant Design Component", checked = part1 == 1, onChange = { if (it) part1 = 1 })
            RadioItem("Use Ant Design Component", checked = part1 == 2, onChange = { if (it) part1 = 2 })
        }
        List(renderHeader = "单选组合 RadioGroup\n一组互斥的 Radio 配合使用") {
            RadioGroup(value = part2, onChange = { part2 = it }) {
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceAround) {
                    Radio("A", value = 1); Radio("B", value = 2); Radio("C", value = 3); Radio("D", value = 4)
                }
            }
        }
        List(renderHeader = "Radio.Group 垂直\n垂直的 Radio.Group，配合更多输入框选项") {
            RadioGroup(value = part3, onChange = { part3 = it }) {
                RadioItem("Option A", value = 1)
                RadioItem("Option B", value = 2)
                RadioItem("Option C", value = 3)
                RadioItem("More...", value = 4, left = true)
            }
        }
        List(renderHeader = "Radio.Group 组合 - 配置方式\n可通过配置 options 参数来渲染单选框。") {
            var v1 by remember { mutableStateOf<Any?>("Apple") }
            var v2 by remember { mutableStateOf<Any?>("Apple") }
            var v3 by remember { mutableStateOf<Any?>("Apple") }
            List(renderHeader = "PlainOptions") { RadioGroup(listOf("Apple", "Pear", "Orange"), value = v1, onChange = { v1 = it }) }
            List(renderHeader = "Options") {
                RadioGroup(value = v2, onChange = { v2 = it }, options = listOf(RadioOption("Apple", "Apple"), RadioOption("Pear", "Pear"), RadioOption("Orange", "Orange")))
            }
            List(renderHeader = "OptionsWithDisabled") {
                RadioGroup(value = v3, onChange = { v3 = it }, options = listOf(RadioOption("Apple", "Apple"), RadioOption("Pear", "Pear"), RadioOption("Orange", "Orange", disabled = true)))
            }
        }
    }
}

@Composable
fun TextareaItemDemo() {
    var value by remember { mutableStateOf("默认带value") }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        List(renderHeader = "基本") {
            TextareaItem(rows = 4, placeholder = "固定行数")
            TextareaItem(rows = 4, placeholder = "多行带计数", count = 100)
            TextareaItem(rows = 4, placeholder = "高度自适应", autoHeight = true, modifier = Modifier.padding(vertical = 5.dp))
            TextareaItem(value = value, onChange = { value = it })
            TextareaItem(value = "不可编辑 editable = {false}", editable = false)
            TextareaItem(clear = false, placeholder = "不显示清除按钮")
            TextareaItem(error = true, defaultValue = "报错样式 error={true}", onErrorClick = { Toast.fail("Error message") })
        }
    }
}

@Composable
fun InputItemDemo() {
    val requester = remember { FocusRequester() }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        List(renderHeader = "基本") {
            InputItem(label = "输入框", clear = true, error = true, extra = "元", placeholder = "有标签")
            InputItem(label = "输入框", value = "不可编辑", editable = false, extraSlot = { Text("元") }, placeholder = "不可编辑")
            InputItem(label = "输入框", value = "disabled", disabled = true, extraSlot = { Text("元") }, placeholder = "disabled")
            InputItem(clear = true, placeholder = "无标签")
            InputItem(label = "标题", defaultValue = "xx", clear = true, placeholder = "自动获取光标", autoFocus = true)
            InputItem(label = "标题", clear = true, placeholder = "点击下方按钮该输入框会获取光标", focusRequester = requester)
            ListItem {
                Button("点击获取光标", onPress = { requester.requestFocus() }, type = ButtonType.Primary)
            }
        }
        List(renderHeader = "固定标签字数") {
            InputItem(label = "姓名", labelNumber = 2, clear = true, placeholder = "两个字标签")
            InputItem(label = "校验码", labelNumber = 3, clear = true, placeholder = "三个字标签")
            InputItem(label = "四字标签", clear = true, placeholder = "四个字标签（默认）")
        }
        List(renderHeader = "格式") {
            InputItem(label = "文本输入", clear = true, error = true, placeholder = "text")
            InputItem(label = "银行卡", clear = true, type = InputItemType.BankCard, placeholder = "bankCard")
            InputItem(label = "手机号", clear = true, type = InputItemType.Phone, placeholder = "phone")
            InputItem(label = "密码", clear = true, type = InputItemType.Password, placeholder = "password")
            InputItem(label = "数字", clear = true, type = InputItemType.Number, placeholder = "number")
        }
    }
}

@Composable
fun FormDemo() {
    val initial = mapOf("doorNumber" to "", "username" to "", "phoneNumber" to "", "isDefault" to false)
    val state = rememberFormState(initial)
    val district = PickerData.Cascading(districtOptions())
    var pickingAddress by remember { mutableStateOf(false) }
    val phoneRules = remember { listOf(FormRule(pattern = Regex("^1[3456789]\\d{9}$")), FormRule(required = true)) }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        Form(
            state = state, renderHeader = "水平布局菜单",
            onFinish = { println("Success: $it") },
            onFinishFailed = { println("Failed: ${it.fields}") },
        ) {
            FormItem(
                name = "address", label = "地址", rules = listOf(FormRule(required = true, message = "地址不能为空")),
                arrow = ListArrow.Horizontal, onPress = { pickingAddress = true },
            ) { field ->
                val selection = field.value as? DemoAddress
                Input(value = selection?.labels.orEmpty(), onFocus = { pickingAddress = true }, readOnly = true, placeholder = "省/市/区")
                Picker(
                    district, value = selection?.codes.orEmpty(), cols = 3,
                    visible = pickingAddress, onVisibleChange = { pickingAddress = it },
                    onChange = { picked -> field.change(DemoAddress(picked.values, picked.items.joinToString(",") { it.label })) },
                )
            }
            FormItem(
                name = "username", label = "收货人", extra = {
                    FormItem(name = "gender", noStyle = true) { field ->
                        RadioGroup(value = field.value, controlled = true, onChange = field::change) {
                            Row {
                                Radio("先生", value = 1)
                                Radio("女士", value = 2)
                            }
                        }
                    }
                },
            ) { field ->
                Input(value = field.value as? String ?: "", onChangeText = field::change, placeholder = "请输入收货人姓名")
            }
            FormItem(name = "phoneNumber", label = "手机号", hasFeedback = true, rules = phoneRules, validateDebounceMillis = 500) { field ->
                Input(value = field.value as? String ?: "", onChangeText = field::change, type = InputType.Number, placeholder = "请输入手机号")
            }
            FormItem(name = "isDefault", label = "设为默认") { field ->
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    Switch(checked = field.value as? Boolean ?: false, onChange = { field.change(it) })
                }
            }
            FormItem {
                Row {
                    Button("重置", onPress = { state.resetFields() }, modifier = Modifier.padding(end = 10.dp).weight(1f))
                    Button("保存", onPress = state::submit, modifier = Modifier.weight(1f), type = ButtonType.Primary)
                }
            }
        }
        Form(layout = FormLayout.Vertical, renderHeader = "垂直布局菜单") {
            FormItem(label = "问题描述") {
                TextArea(placeholder = "请填写10个字以上的问题描述，以便我们提供更好的服务。", maxLength = 200, showCount = true, rows = 6)
            }
            FormItem(name = "phone", label = "联系电话", help = "如您选择填写联系方式，该信息将同步至开发者") { field ->
                Input(value = field.value as? String ?: "", onChangeText = field::change, type = InputType.Number,
                    placeholder = "选填，请填写您的手机号码")
            }
        }
    }
}

private data class DemoAddress(val codes: kotlin.collections.List<String>, val labels: String)
