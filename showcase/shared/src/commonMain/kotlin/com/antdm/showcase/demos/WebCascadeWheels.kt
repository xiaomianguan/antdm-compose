package com.antdm.showcase.demos

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.antdm.compose.Button
import com.antdm.compose.CascadePicker
import com.antdm.compose.CascadePickerView
import com.antdm.compose.PickerOption
import com.antdm.compose.Toast
import kotlinx.coroutines.delay

private fun wheelOption(label: String, vararg children: PickerOption<String>) =
    PickerOption(label, label, children.toList())

private val WheelProvinces = listOf(
    wheelOption("浙江", wheelOption("杭州"), wheelOption("宁波")),
    wheelOption("江苏", wheelOption("南京"), wheelOption("苏州")),
)
private val ExtendedWheelProvinces = listOf(
    wheelOption("浙江", wheelOption("杭州"), wheelOption("宁波", wheelOption("街道", wheelOption("小区1")))),
    wheelOption("江苏", wheelOption("南京"), wheelOption("苏州", wheelOption("街道", wheelOption("小区2")))),
)

@Composable
internal fun WebCascadePickerDemo() {
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("级联选择") {
            CascadePicker(ExtendedWheelProvinces, title = "级联选择",
                onConfirm = { Toast.show(it.values.joinToString(" / ")) }) { _, open ->
                Button("选择", onPress = open)
            }
        }
        WebExampleBlock("异步获取选项") { AsyncCascadeWheels(sheet = true) }
    }
}

@Composable
internal fun WebCascadePickerViewDemo() {
    var selected by remember { mutableStateOf(listOf("浙江", "杭州")) }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法", contentPadding = 0.dp) { CascadePickerView(WheelProvinces) }
        WebExampleBlock("自定义高度", contentPadding = 0.dp) {
            CascadePickerView(WheelProvinces, Modifier.height(136.dp))
        }
        WebExampleBlock("受控模式", contentPadding = 0.dp) {
            CascadePickerView(WheelProvinces, value = selected, onChange = { selected = it.values })
        }
        WebExampleBlock("异步获取选项", contentPadding = 0.dp) { AsyncCascadeWheels(sheet = false) }
    }
}

@Composable
private fun AsyncCascadeWheels(sheet: Boolean) {
    var visible by remember { mutableStateOf(false) }
    var selectedRoot by remember { mutableStateOf("A") }
    val children = remember { mutableStateMapOf<String, List<PickerOption<String>>>() }
    val branch = selectedRoot
    LaunchedEffect(branch, visible) {
        if ((!sheet || visible) && branch !in children) {
            delay(1000)
            children[branch] = (1..3).map { wheelOption("$branch$it") }
        }
    }
    val options = listOf("A", "B").map { label -> PickerOption(label, label, children[label].orEmpty()) }
    if (sheet) {
        CascadePicker(options, visible = visible, minimumColumns = 2,
            onVisibleChange = { visible = it },
            onSelect = { it.values.firstOrNull()?.let { root -> selectedRoot = root } },
            onConfirm = { Toast.show(it.values.joinToString(" / ")) },
        ) { _, open -> Button("选择", onPress = { selectedRoot = "A"; open() }) }
    } else {
        CascadePickerView(options, minimumColumns = 2,
            onChange = { it.values.firstOrNull()?.let { root -> selectedRoot = root } })
    }
}
