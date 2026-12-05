package com.antdm.showcase.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.*
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDateTime

@Composable
fun InputDemo() {
    var value by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var formPasswordVisible by remember { mutableStateOf(false) }
    val theme = AntTheme.current
    Column(
        Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).imePadding().verticalScroll(rememberScrollState()),
    ) {
        WebExampleBlock("基础用法") {
            Input(placeholder = "请输入内容", value = value, onChangeText = { value = it })
        }
        WebExampleBlock("带清除按钮") {
            Input(allowClear = true, placeholder = "请输入内容")
        }
        WebExampleBlock("输入内容右对齐") {
            Input(
                placeholder = "请输入验证码",
                inputStyle = TextStyle(textAlign = TextAlign.End),
                allowClear = true,
            )
        }
        WebExampleBlock("只读状态") { Input(value = "只读模式的输入框", readOnly = true) }
        WebExampleBlock("禁用状态") { Input(value = "被禁用的输入框", disabled = true) }
        WebExampleBlock("查看密码") {
            Input(
                placeholder = "请输入密码",
                type = if (passwordVisible) InputType.Text else InputType.Password,
                styles = InputStyles(suffixMargin = 8.dp),
                suffix = { PasswordVisibility(passwordVisible) { passwordVisible = !passwordVisible } },
            )
        }
        WebExampleBlock("配合列表使用-水平布局", contentPadding = 0.dp) {
            CredentialInputs(FormLayout.Horizontal)
        }
        WebExampleBlock("配合列表使用-竖直布局", contentPadding = 0.dp) {
            CredentialInputs(FormLayout.Vertical)
        }
        WebExampleBlock("带辅助操作", contentPadding = 0.dp) {
            Form(layout = FormLayout.Horizontal) {
                FormItem(label = "短信验证码", extra = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(width = 1.dp, height = 22.dp).background(theme.fillDivider))
                        Text(
                            "发送验证码",
                            Modifier.clickable(role = Role.Button) { Toast.show("点击了发送验证码") }
                                .padding(start = 12.dp),
                            style = TextStyle(fontSize = 17.sp, lineHeight = 22.sp, color = theme.brandPrimary),
                        )
                    }
                }) {
                    Input(placeholder = "请输入验证码", allowClear = true)
                }
            }
        }
        WebExampleBlock("带密码可见", contentPadding = 0.dp) {
            Form(layout = FormLayout.Horizontal) {
                FormItem(label = "用户名", name = "username") { field ->
                    Input(placeholder = "请输入用户名", allowClear = true, value = field.value as? String ?: "", onChangeText = field::change)
                }
                FormItem(label = "密码", name = "password", extra = {
                    PasswordVisibility(formPasswordVisible) { formPasswordVisible = !formPasswordVisible }
                }) { field ->
                    Input(
                        placeholder = "请输入密码",
                        allowClear = true,
                        type = if (formPasswordVisible) InputType.Text else InputType.Password,
                        value = field.value as? String ?: "",
                        onChangeText = field::change,
                    )
                }
            }
        }
    }
}

@Composable
private fun CredentialInputs(layout: FormLayout) {
    Form(layout = layout) {
        FormItem(label = "用户名", name = "username") { field ->
            Input(placeholder = "请输入用户名", allowClear = true, value = field.value as? String ?: "", onChangeText = field::change)
        }
        FormItem(label = "密码", name = "password") { field ->
            Input(
                placeholder = "请输入密码", allowClear = true, type = InputType.Password,
                value = field.value as? String ?: "", onChangeText = field::change,
            )
        }
    }
}

@Composable
private fun PasswordVisibility(visible: Boolean, onClick: () -> Unit) {
    val label = if (visible) "隐藏密码" else "显示密码"
    Box(
        Modifier.clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label }
            .padding(4.dp),
    ) {
        Icon(if (visible) MobileIcon.EyeOutline else MobileIcon.EyeInvisibleOutline, size = 15.sp)
    }
}

/** components/stepper/demo/basic.tsx */
internal fun fmtNum(v: Double): String = if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()

@Composable
fun SwitchDemo() {
    var checked by remember { mutableStateOf(false) }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法") { Switch() }
        WebExampleBlock("有默认值") { Switch(defaultChecked = true) }
        WebExampleBlock("文字和图标") {
            Space(wrap = true, align = SpaceAlign.Center) {
                Switch("开", "关")
                Switch(
                    checkedChildren = { Icon(MobileIcon.CheckOutline, size = 18.sp, color = Color.White) },
                    unCheckedChildren = { Icon(MobileIcon.CloseOutline, size = 18.sp, color = AntTheme.current.colorTextCaption) },
                )
                Switch("1", "0")
            }
        }
        WebExampleBlock("自定义样式") {
            Switch(defaultChecked = true, color = Color(0xFF00B578), width = 60.dp, height = 36.dp)
        }
        WebExampleBlock("禁用状态") {
            Space {
                Switch(disabled = true)
                Switch(disabled = true, defaultChecked = true)
            }
        }
        WebExampleBlock("加载状态") { Switch(loading = true) }
        WebExampleBlock("异步") {
            Switch(checked = checked, onChange = { next ->
                delay(1000)
                checked = next
            })
        }
    }
}

@Composable
fun CheckboxDemo() {
    val fruits = listOf("Apple", "Orange", "Banana")
    val translated = listOf("苹果", "橘子", "香蕉")
    var selected by remember { mutableStateOf(setOf("Apple")) }
    var groupSelection by remember { mutableStateOf(emptySet<String>()) }
    val theme = AntTheme.current
    Column(Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法") {
            Space(vertical = true) {
                Checkbox()
                Checkbox("有描述的复选框")
            }
        }
        WebExampleBlock("默认选中") { Checkbox("默认选中", defaultChecked = true) }
        WebExampleBlock("占满整行宽度") {
            Space(vertical = true, block = true) {
                Checkbox("块级元素", block = true)
                Checkbox("非块级元素")
            }
        }
        WebExampleBlock("全选和半选") {
            Space(vertical = true) {
                Checkbox(
                    "半选",
                    checked = selected.size == fruits.size,
                    indeterminate = selected.isNotEmpty() && selected.size < fruits.size,
                    onChange = { selected = if (it) fruits.toSet() else emptySet() },
                )
                CheckboxGroup(value = selected, onChange = { selected = it }) {
                    Space(vertical = true) {
                        for (fruit in fruits) Item(fruit, fruit)
                    }
                }
            }
        }
        WebExampleBlock("自定义图标") {
            Checkbox("自定义图标", icon = { checked, _ ->
                Icon(
                    if (checked) MobileIcon.SmileFill else MobileIcon.SmileOutline,
                    size = 22.sp,
                    color = if (checked) theme.brandPrimary else theme.colorTextCaption,
                )
            })
        }
        WebExampleBlock("自定义大小") {
            Checkbox("小号的复选框", iconSize = 18.dp, fontSize = 14.sp, gap = 6.dp)
        }
        WebExampleBlock("禁用状态") { Checkbox("禁用状态", defaultChecked = true, disabled = true) }
        WebExampleBlock("复选框组") {
            CheckboxGroup(value = groupSelection, onChange = { groupSelection = it }) {
                Space(vertical = true) {
                    for (fruit in translated) Item(fruit, fruit)
                }
            }
        }
        WebExampleBlock("复选框组禁用") {
            CheckboxGroup(defaultValue = translated.drop(1).toSet(), disabled = true) {
                Space(vertical = true) {
                    for (fruit in translated) Item(fruit, fruit)
                }
            }
        }
        WebExampleBlock("配合 List 使用", contentPadding = 0.dp) {
            List { for (fruit in fruits) CheckboxItem { Text(fruit) } }
        }
    }
}

@Composable
fun RadioDemo() {
    val theme = AntTheme.current
    val clickArea = Modifier.background(Color(0xFFF5F5F5), RoundedCornerShape(2.dp))
    val smile: @Composable (Boolean) -> Unit = { checked ->
        Icon(
            if (checked) MobileIcon.SmileFill else MobileIcon.SmileOutline,
            size = 22.sp,
            color = if (checked) theme.brandPrimary else theme.colorTextCaption,
        )
    }
    Column(Modifier.fillMaxSize().background(Color(0xFFFAFBFC)).verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法") {
            Space(vertical = true) {
                Radio()
                Radio("有描述的单选框")
            }
        }
        WebExampleBlock("选项组") {
            RadioGroup(defaultValue = 1) {
                Space(vertical = true) {
                    Radio("第一项", value = 1)
                    Radio("第二项", value = 2)
                    Radio("第三项", value = 3)
                }
            }
        }
        WebExampleBlock("占满整行宽度") {
            Space(vertical = true, block = true) {
                RadioGroup(Modifier.fillMaxWidth()) {
                    Space(vertical = true, block = true) {
                        Radio("块级元素", modifier = clickArea, value = 1, block = true)
                        Radio("非块级元素", modifier = clickArea, value = 2)
                    }
                }
                Text(
                    "单选框的块级元素会占满整行，而非块级元素不会。灰色的背景标识了元素所占据的空间和可点击的区域。",
                    style = TextStyle(fontSize = 14.sp, lineHeight = 19.6.sp, color = theme.colorTextCaption),
                )
            }
        }
        WebExampleBlock("禁用状态") {
            RadioGroup(defaultValue = 2) {
                Space(vertical = true) {
                    Radio("第一项", value = 1, disabled = true)
                    Radio("第二项", value = 2)
                    Radio("第三项", value = 3)
                }
            }
        }
        WebExampleBlock("自定义大小") {
            RadioGroup(defaultValue = 1) {
                Space(vertical = true) {
                    Radio("小", value = "small", iconSize = 18.dp, fontSize = 14.sp, gap = 6.dp)
                    Radio("中", value = "middle", iconSize = 22.dp, fontSize = 16.sp)
                    Radio("大", value = "large", iconSize = 28.dp, fontSize = 20.sp, gap = 10.dp)
                }
            }
        }
        WebExampleBlock("自定义图标") {
            var value by remember { mutableStateOf<Any?>(null) }
            RadioGroup(value = value, controlled = true, onChange = { value = it }) {
                Space(vertical = true) {
                    Radio("单选框一", value = "radio1", icon = smile)
                    Radio("单选框二", value = "radio2", icon = smile)
                }
            }
        }
    }
}

@Composable
fun TextAreaDemo() {
    var value by remember { mutableStateOf("") }
    val placeholder = "请输入内容"
    val poem = "北极星垂地，\n东山月满川。"
    Column(Modifier.verticalScroll(rememberScrollState()).imePadding()) {
        WebExampleBlock("基本的输入框组件") {
            TextArea(placeholder = placeholder, value = value, onChangeText = { value = it })
        }
        WebExampleBlock("指定行数") { TextArea(placeholder = placeholder, rows = 5) }
        WebExampleBlock("根据内容自动调整高度") {
            TextArea(placeholder = placeholder, autoSize = AutoSize(minRows = 3, maxRows = 5))
        }
        WebExampleBlock("字数统计") { TextArea(defaultValue = poem, showCount = true) }
        WebExampleBlock("字数限制") {
            TextArea(defaultValue = poem, showCount = true, maxLength = 30)
        }
        WebExampleBlock("禁用状态") { TextArea(placeholder = placeholder, value = poem, disabled = true) }
        WebExampleBlock("只读状态") { TextArea(placeholder = placeholder, value = poem, readOnly = true) }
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
    // Upstream documentation order (demo1, demo3, demo5, demo2, validate-only, demo6, normalize,
    // demo4, use-watch, subscribe, array). The address form is an extra example.
    val examples = listOf("布局", "卡片分组", "标识", "联动", "静默校验", "焦点", "值转换", "自定义", "监听", "订阅", "数组", "地址")
    var current by remember { mutableStateOf(examples[0]) }
    Column(Modifier.fillMaxSize().imePadding()) {
        listOf(examples.take(6), examples.drop(6)).forEach { row ->
            Segmented(row.map { SegmentedOption(it) }, Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                value = current, block = true, onChange = { current = it })
        }
        key(current) {
            when (current) {
                "布局" -> MixedLayoutFormExample()
                "卡片分组" -> GroupedCardFormExample()
                "标识" -> RequiredMarksFormExample()
                "联动" -> LinkedFormExample()
                "静默校验" -> SilentValidationFormExample()
                "焦点" -> FocusReferenceFormExample()
                "值转换" -> NormalizedFormExample()
                "自定义" -> CustomFieldFormExample()
                "监听" -> LoginFormExample(subscribe = false)
                "订阅" -> LoginFormExample(subscribe = true)
                "数组" -> ContactArrayFormExample()
                else -> AddressFormDemo()
            }
        }
    }
}

@Composable
private fun LoginFormExample(subscribe: Boolean) {
    val state = rememberFormState(mapOf("loginMethod" to "mobile", "account" to if (subscribe) "18812341234" else "123"))
    val watchedMethod = if (subscribe) null else FormWatch(state, "loginMethod")
    val watchedAccount = if (subscribe) null else FormWatch(state, "account")
    val theme = AntTheme.current
    Column(Modifier.verticalScroll(rememberScrollState())) {
        Form(state = state, renderHeader = "登录") {
            FormItem(name = "loginMethod", label = "登录方式") { field ->
                RadioGroup(value = field.value, onChange = field::change) {
                    Space {
                        Radio("手机号", value = "mobile")
                        Radio("邮箱", value = "email")
                    }
                }
            }
            if (subscribe) FormSubscribe(setOf("loginMethod")) { LoginAccountField(it["loginMethod"]) }
            else LoginAccountField(watchedMethod)
        }
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            val summary: @Composable (Any?, Any?) -> Unit = { method, account ->
                Text("你将使用 ${if (method == "email") "邮箱" else "手机号"} $account 登录",
                    Modifier.padding(bottom = 24.dp), style = TextStyle(fontSize = 15.sp, color = theme.colorTextCaption))
            }
            if (subscribe) FormSubscribe(setOf("loginMethod", "account"), state) {
                summary(it["loginMethod"], it["account"])
            } else summary(watchedMethod, watchedAccount)
            Button("提交", type = ButtonType.Primary, size = ButtonSize.Large, block = true, onPress = state::submit)
        }
    }
}

@Composable
private fun LoginAccountField(method: Any?) {
    val label = if (method == "email") "邮箱" else "手机号"
    FormItem(name = "account", label = label) { field ->
        Input(value = field.value as? String ?: "", onChangeText = field::change, placeholder = "请输入$label")
    }
}

@Composable
private fun SilentValidationFormExample() {
    val state = rememberFormState()
    val values = state.getFieldsValue()
    var enabled by remember { mutableStateOf(false) }
    LaunchedEffect(values) { enabled = state.validateFields(validateOnly = true).isValid }
    Column {
        Form(state = state, renderHeader = "静默校验") {
            FormItem(name = "name", label = "姓名", validateOnChange = false,
                rules = listOf(FormRule(required = true, message = "姓名不能为空"))) { field ->
                Input(value = field.value as? String ?: "", onChangeText = field::change, placeholder = "请输入姓名")
            }
            FormItem(name = "email", label = "邮箱", validateOnChange = false, rules = listOf(
                FormRule(required = true, message = "邮箱不能为空"),
                FormRule(pattern = Regex("^[^@ ]+@[^@ ]+\\.[^@ ]+$"), message = "请输入正确的邮箱格式"),
            )) { field ->
                Input(value = field.value as? String ?: "", onChangeText = field::change, placeholder = "请输入邮箱")
            }
        }
        Button("提交", modifier = Modifier.padding(12.dp), disabled = !enabled, type = ButtonType.Primary,
            size = ButtonSize.Large, block = true, onPress = state::submit)
    }
}

@Composable
private fun NormalizedFormExample() {
    val state = rememberFormState(mapOf("birthday" to "2021-01-01", "gender" to "男", "hobby" to "羽毛球"))
    val hobbies = remember { PickerData.Independent(listOf(listOf(PickerOption("羽毛球", "羽毛球"), PickerOption("乒乓球", "乒乓球")))) }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        Form(state = state, onFinish = { values ->
            val summary = values.entries.joinToString(",\n", prefix = "{\n", postfix = "\n}") { (key, value) ->
                "  \"$key\": \"$value\""
            }
            showAlertDialog { Text(summary) }
        }) {
            FormItem(name = "birthday", label = "生日") { field ->
                val date = (field.value as? String)?.let { LocalDateTime.parse("${it}T00:00") }
                DatePicker(value = date, onOk = { field.change(it.date.toString()) }) { value, open ->
                    Text(value, Modifier.fillMaxWidth().clickable(onClick = open))
                }
            }
            FormItem(name = "gender", label = "性别") { field ->
                val options = listOf(SelectorOption("男", "男"), SelectorOption("女", "女"))
                Selector(options, value = listOfNotNull(field.value as? String), onChange = { field.change(it.firstOrNull()) })
            }
            FormItem(name = "hobby", label = "爱好") { field ->
                Picker(hobbies, value = listOfNotNull(field.value as? String), onOk = { field.change(it.values.firstOrNull()) }) { value, open ->
                    Text(value, Modifier.fillMaxWidth().clickable(onClick = open))
                }
            }
        }
        Button("提交", modifier = Modifier.padding(12.dp), type = ButtonType.Primary, size = ButtonSize.Large,
            block = true, onPress = state::submit)
    }
}

private data class ContactDraft(val id: Int, val name: String = "", val address: String = "")

@Composable
private fun ContactArrayFormExample() {
    var nextId by remember { mutableIntStateOf(1) }
    val rows = remember { mutableStateListOf(ContactDraft(0)) }
    val state = rememberFormState(mapOf("contacts" to listOf(emptyMap<String, String>())))
    var submitted by remember { mutableStateOf(false) }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        Form(state = state, mode = ListMode.Card, onFinish = { println(it) }) {
            FormItem(name = "name", label = "客户名称") { field ->
                Input(value = field.value as? String ?: "", onChangeText = field::change, placeholder = "请输入客户名称")
            }
            FormItem(name = "contacts", noStyle = true, validateOnChange = false, rules = listOf(FormRule(
                validator = { _, _ -> if (rows.any { it.name.isBlank() }) "姓名不能为空" else null },
            ))) { field ->
                fun syncContacts() = field.change(rows.map { mapOf("name" to it.name, "address" to it.address) })
                rows.forEachIndexed { index, row ->
                    key(row.id) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("联系人${index + 1}")
                            Text("删除", Modifier.clickable { rows.removeAt(index); syncContacts() },
                                style = TextStyle(color = AntTheme.current.brandPrimary))
                        }
                        FormItem(label = "姓名", required = true, help = if (submitted && row.name.isBlank()) "姓名不能为空" else null) {
                            Input(value = row.name, placeholder = "请输入姓名", onChangeText = { name ->
                                rows[index] = rows[index].copy(name = name)
                                syncContacts()
                            })
                        }
                        FormItem(label = "地址") {
                            Input(value = row.address, placeholder = "请输入地址", onChangeText = { address ->
                                rows[index] = rows[index].copy(address = address)
                                syncContacts()
                            })
                        }
                    }
                }
                ListItem(onPress = { rows.add(ContactDraft(nextId++, name = "张三")); syncContacts() }) {
                    Space(align = SpaceAlign.Center) { Icon(MobileIcon.AddCircleOutline, size = 16.sp); Text("添加") }
                }
            }
        }
        Button("提交", modifier = Modifier.padding(12.dp), type = ButtonType.Primary, size = ButtonSize.Large,
            block = true, onPress = { submitted = true; state.submit() })
    }
}

@Composable
private fun RequiredMarksFormExample() {
    val labels = listOf("星号" to RequiredMark.Required, "文字-必填" to RequiredMark.TextRequired,
        "文字-选填" to RequiredMark.Optional, "不展示必填标识" to RequiredMark.Hidden)
    Column(Modifier.verticalScroll(rememberScrollState())) {
        Text("三种必选填方式", Modifier.padding(16.dp), style = TextStyle(fontSize = 15.sp, color = Color(0xFF697B8C)))
        labels.forEach { (title, mark) ->
            Form(renderHeader = title, requiredMark = mark) {
                FormItem(name = "name", label = "姓名", rules = listOf(FormRule(required = true))) {
                    Input(placeholder = "请输入姓名", onChangeText = it::change)
                }
                FormItem(name = "address", label = "地址", help = "详情地址") {
                    Input(placeholder = "请输入地址", onChangeText = it::change)
                }
            }
        }
    }
}

@Composable
private fun GroupedCardFormExample() {
    val theme = AntTheme.current
    Column(Modifier.verticalScroll(rememberScrollState()).background(theme.fillBody)) {
        listOf(
            "卡片模式及分组" to listOf("手机号", "短信验证码"),
            "" to listOf("姓名", "邮箱地址", "所在城市"),
        ).forEach { (title, labels) ->
            Form(renderHeader = title.ifEmpty { null }, mode = ListMode.Card) {
                labels.forEach { label ->
                    FormItem(name = label, label = label) { Input(placeholder = "请输入", onChangeText = it::change) }
                }
            }
            WhiteSpace()
        }
        Form(renderHeader = "带辅助操作", mode = ListMode.Card) {
            FormItem(name = "code", label = "短信验证码", extra = {
                Text("发送验证码", style = TextStyle(color = theme.brandPrimary))
            }) { Input(placeholder = "请输入", onChangeText = it::change) }
        }
    }
}

private data class MobileFieldValue(val prefix: String = "86", val number: String = "")

@Composable
private fun CustomFieldFormExample() {
    val state = rememberFormState(mapOf("mobile" to MobileFieldValue()))
    val prefixes = remember { PickerData.Independent(listOf(listOf("86", "01", "02", "03").map { PickerOption(it, it) })) }
    val mobileRule = remember { FormRule(validator = { value, _ ->
        if ((value as? MobileFieldValue)?.number.isNullOrBlank()) "手机号不能为空!" else null
    }) }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        Form(state = state, layout = FormLayout.Vertical, renderHeader = "自定义表单控件") {
            FormItem(name = "name", label = "姓名", rules = listOf(FormRule(required = true, message = "姓名不能为空!"))) {
                Input(value = it.value as? String ?: "", onChangeText = it::change, placeholder = "请输入姓名")
            }
            FormItem(name = "mobile", label = "手机号", required = true, rules = listOf(mobileRule)) { field ->
                val mobile = field.value as? MobileFieldValue ?: MobileFieldValue()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Picker(prefixes, value = listOf(mobile.prefix), onOk = { choice ->
                        choice.values.firstOrNull()?.let { field.change(mobile.copy(prefix = it)) }
                    }) { _, open ->
                        Row(Modifier.clickable(onClick = open).padding(end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("+${mobile.prefix}")
                            Icon(MobileIcon.DownOutline, Modifier.padding(start = 4.dp), size = 14.sp)
                        }
                    }
                    Input(modifier = Modifier.weight(1f), value = mobile.number, type = InputType.Phone,
                        onChangeText = { field.change(mobile.copy(number = it)) }, placeholder = "请输入手机号")
                }
            }
        }
        Button("提交", modifier = Modifier.padding(12.dp), type = ButtonType.Primary, size = ButtonSize.Large,
            block = true, onPress = state::submit)
    }
}

@Composable
private fun LinkedFormExample() {
    val complex = rememberFormState(mapOf("b" to emptySet<String>()))
    val imperative = rememberFormState()
    val warning = rememberFormState()
    LaunchedEffect(imperative) { imperative.setFieldsValue(mapOf("a" to "antd mobile", "b" to setOf("2"))) }

    Column(Modifier.verticalScroll(rememberScrollState())) {
        Form(state = complex, renderHeader = "复杂逻辑", onFinish = { println(it) }) {
            FormItem(name = "a", label = "字段A") {
                Input(value = it.value as? String ?: "", onChangeText = it::change, placeholder = "请输入")
            }
            FormItem(name = "b", label = "字段B", required = true) { field ->
                FormChoiceGroup(field, disableThird = true)
            }
            FormSubscribe(setOf("b")) { values ->
                val selected = (values["b"] as? Set<*>).orEmpty()
                FormItem(label = "表单联动-字段B") {
                    Text(selected.joinToString(",", "[", "]") { "\"$it\"" })
                }
            }
            FormItem(name = "birthday", label = "带清除图标的时间选择器") { field ->
                val date = field.value as? LocalDateTime
                DatePicker(value = date, onOk = field::change) { value, open ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(value, Modifier.weight(1f).clickable(onClick = open))
                        if (date != null) {
                            Icon(MobileIcon.CloseCircleFill, Modifier.semantics { contentDescription = "清除日期" }
                                .clickable { field.change(null) }.padding(4.dp), size = 14.sp,
                                color = AntTheme.current.colorIconBase)
                        } else Icon(MobileIcon.RightOutline, Modifier.clickable(onClick = open), size = 14.sp)
                    }
                }
            }
        }
        Button("提交", modifier = Modifier.padding(12.dp), type = ButtonType.Primary, size = ButtonSize.Large,
            block = true, onPress = complex::submit)

        Form(state = imperative, renderHeader = "表单方法调用") {
            FormItem(name = "a", label = "字段A", rules = listOf(FormRule(required = true, message = "字段A不能为空"))) {
                Input(value = it.value as? String ?: "", onChangeText = it::change, placeholder = "请输入字段A")
            }
            FormItem(name = "b", label = "字段B", required = true) { field -> FormChoiceGroup(field) }
        }
        Button("重置", modifier = Modifier.padding(12.dp), type = ButtonType.Primary, size = ButtonSize.Large,
            block = true, onPress = { imperative.resetFields() })

        Form(state = warning, renderHeader = "非阻塞校验", onFinish = { println("Warning-only form submitted") }) {
            FormItem(name = "email", label = "邮箱", rules = listOf(
                FormRule(required = true),
                FormRule(minLength = 6),
                FormRule(pattern = Regex("^[^@ ]+@[^@ ]+\\.[^@ ]+$"), warningOnly = true, message = "请输入正确的邮箱格式"),
            )) {
                Input(value = it.value as? String ?: "", onChangeText = it::change, placeholder = "请输入邮箱")
            }
        }
        Button("提交", modifier = Modifier.padding(12.dp), type = ButtonType.Primary, size = ButtonSize.Large,
            block = true, onPress = warning::submit)
    }
}

@Composable
private fun FormChoiceGroup(field: FormField, disableThird: Boolean = false) {
    val selected = (field.value as? Set<*>)?.filterIsInstance<String>()?.toSet().orEmpty()
    CheckboxGroup(value = selected, onChange = field::change) {
        Space(vertical = true) {
            for (value in listOf("1", "2", "3")) Item(value, "选项$value", disabled = disableThird && value == "3")
        }
    }
}

@Composable
private fun AddressFormDemo() {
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
