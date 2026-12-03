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
import androidx.compose.ui.unit.sp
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


@Composable
fun NoticeBarDemo() {
    val transparent = Color.Transparent
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("通告栏语义", background = transparent, contentPadding = 0.dp) {
            Space(vertical = true, block = true) {
                listOf("默认", "成功", "警告", "错误", "信息").zip(NoticeBarTone.entries).forEach { (text, tone) ->
                    NoticeBar(text, style = NoticeBarStyle(tone))
                }
            }
        }
        WebExampleBlock("可关闭", contentPadding = 0.dp) {
            NoticeBar("这条通知可以关闭", mode = NoticeBarMode.Closable, style = NoticeBarStyle(NoticeBarTone.Alert))
        }
        WebExampleBlock("超长滚动", contentPadding = 0.dp) {
            NoticeBar("Lorem ipsum dolor sit amet consectetur adipiscing elit sed do eiusmod tempor incididunt ut labore et dolore magna aliqua ut enim.",
                style = NoticeBarStyle(NoticeBarTone.Alert))
        }
        WebExampleBlock("多行展示", contentPadding = 0.dp) {
            NoticeBar("适用于当前页面内信息的通知，是一种较醒目的页面内通知方式",
                style = NoticeBarStyle(NoticeBarTone.Alert, wrap = true))
        }
        WebExampleBlock("自定义", background = transparent, contentPadding = 0.dp) {
            Space(vertical = true, block = true) {
                NoticeBar("自定义图标",
                    icon = { Icon(MobileIcon.CompassOutline, size = 18.sp, color = currentTextStyle().color) },
                    action = { Icon(MobileIcon.CloseCircleOutline, size = 18.sp, color = currentTextStyle().color) })
                NoticeBar("自定义右侧功能区", style = NoticeBarStyle(NoticeBarTone.Alert), action = {
                    Space(horizontalGap = 12.dp) { Text("查看详情"); Text("关闭") }
                })
                NoticeBar("圆角+全边框", Modifier.padding(horizontal = 12.dp),
                    style = NoticeBarStyle(NoticeBarTone.Info, NoticeBarShape.Neutral, NoticeBarBorder.All))
                NoticeBar("圆形+无边框", Modifier.padding(horizontal = 12.dp),
                    style = NoticeBarStyle(NoticeBarTone.Success, NoticeBarShape.Rounded, NoticeBarBorder.None))
            }
        }
    }
}
