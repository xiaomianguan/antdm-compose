package com.antdm.showcase.demos

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.antdm.compose.*

@Composable
fun SliderDemo() {
    var disabledStep by remember { mutableStateOf(false) }
    var tapToSeek by remember { mutableStateOf(true) }
    val marks = mapOf(0f to "0", 40f to "40", 60f to "", 80f to "80", 100f to "100")
    fun label(value: Float) = value.toString().removeSuffix(".0")
    fun toast(value: String) {
        Toast.show(ToastOptions("当前选中值为：$value", position = ToastPosition.Top, stackable = false))
    }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        List {
            ListItem(extra = { Switch(checked = disabledStep, onChange = { disabledStep = it }) }) {
                Column {
                    Text("Disabled Step")
                    Brief("是否禁用步距；禁用后`onChange`将返回带有小数点的值")
                }
            }
            ListItem(extra = { Switch(checked = tapToSeek, onChange = { tapToSeek = it }) }) {
                Column {
                    Text("Tap To Seek")
                    Brief("是否允许点击滑块轨道来设置slider值")
                }
            }
        }
        List(renderHeader = "基础用法") {
            ListItem {
                Slider(max = 1f, disabledStep = disabledStep, tapToSeek = tapToSeek,
                    onChange = { toast(label(it)) }, onAfterChange = { toast(label(it)) })
            }
        }
        List(renderHeader = "显示刻度(ticks)并指定步距(step)") {
            ListItem { Slider(defaultValue = 40f, ticks = true, step = 10f, disabledStep = disabledStep, tapToSeek = tapToSeek) }
        }
        List(renderHeader = "传入刻度标记(marks)") {
            ListItem { Slider(marks = marks, ticks = true, disabledStep = disabledStep, tapToSeek = tapToSeek) }
        }
        List(renderHeader = "最大(max)/最小值(min)") {
            ListItem {
                Slider(min = 100f, max = 1000f, step = 100f, ticks = true, disabledStep = disabledStep,
                    tapToSeek = tapToSeek, onAfterChange = { toast(label(it)) })
            }
        }
        List(renderHeader = "双滑块(range)") {
            ListItem {
                RangeSlider(defaultValue = 60f to 40f, marks = marks, ticks = true, disabledStep = disabledStep,
                    tapToSeek = tapToSeek, onAfterChange = { pair, _ -> toast("[${label(pair.first)},${label(pair.second)}]") })
            }
        }
        List(renderHeader = "在拖动时显示悬浮提示") {
            ListItem { Slider(popover = true, disabledStep = disabledStep, tapToSeek = tapToSeek) }
        }
    }
}

private const val LongNotice = "Notice: I can be a React component, multiple React components, or just some text."

@Composable
fun NoticeBarDemo() {
    var play by remember { mutableStateOf(true) }
    var autoFill by remember { mutableStateOf(false) }
    var direction by remember { mutableStateOf(MarqueeDirection.Left) }
    var fps by remember { mutableStateOf(40f) }
    val directions = PickerData.Independent(listOf(MarqueeDirection.entries.map { PickerOption(it.name, it) }))
    Column(Modifier.padding(bottom = 40.dp).verticalScroll(rememberScrollState())) {
        List(renderHeader = "自定义颜色") {
            WhiteSpace()
            NoticeBar("默认")
            WhiteSpace()
            NoticeBar("错误", color = Color.White, backgroundColor = Color(0xFFF4333C))
            WhiteSpace()
            NoticeBar("信息", color = Color(0xFF108EE9), backgroundColor = Color(0xFFD0E4FF))
            WhiteSpace()
        }
        List(renderHeader = "可关闭") {
            NoticeBar("这条通知可以关闭", mode = NoticeBarMode.Closable)
        }
        List(renderHeader = "超长滚动") {
            WhiteSpace()
            NoticeBar(LongNotice, marquee = MarqueeOptions(loop = 0))
            WhiteSpace()
            NoticeBar("autoFill&spacing", marquee = MarqueeOptions(loop = 0, autoFill = true, trailingMillis = 0, spacing = 10.dp))
        }
        List(renderHeader = "自定义") {
            WhiteSpace()
            NoticeBar("mode=\"link\"", mode = NoticeBarMode.Link, onPress = { println("onPress") })
            WhiteSpace()
            NoticeBar("自定义图标", mode = NoticeBarMode.Closable, icon = { Icon("compass", color = Color(0xFFF4333C)) },
                action = { Icon("close-circle", color = Color(0xFFF4333C)) })
            WhiteSpace()
            NoticeBar("自定义右侧功能区 Closable demo for `action`.", mode = NoticeBarMode.Closable,
                marquee = MarqueeOptions(loop = 0, autoFill = true),
                action = { Text("不再提示", style = TextStyle(color = Color(0xFFA1A1A1))) })
            WhiteSpace()
        }
        List(renderHeader = "方向/播放/暂停控制") {
            WhiteSpace()
            NoticeBar(LongNotice, marquee = MarqueeOptions(play = play, autoFill = autoFill, direction = direction, fps = fps, loop = 0))
            WhiteSpace()
            ListItem(extra = { Switch(checked = play, onChange = { play = it }) }) { Text("Play") }
            ListItem(extra = { Switch(checked = autoFill, onChange = { autoFill = it }) }) { Text("AutoFill") }
            Picker(directions, value = listOf(direction), onChange = { direction = it.values.first() }) { extra, open ->
                ListItem("Direction", extra = extra, arrow = ListArrow.Horizontal, onPress = open)
            }
            ListItem {
                Column {
                    Brief("速度fps: ${fps.toInt()}")
                    Slider(defaultValue = 40f, ticks = true, step = 10f, popover = true, onAfterChange = { fps = it })
                }
            }
        }
    }
}
