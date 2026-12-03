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
    var afterValue by remember { mutableStateOf(10f) }
    val marks = (0..100 step 20).associate { it.toFloat() to it.toString() }
    fun label(value: Float) = value.toString().removeSuffix(".0")
    fun toast(value: Float) { Toast.show("当前选中值为：${label(value)}") }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WebExampleBlock("基础用法") { Slider(onAfterChange = ::toast) }
        WebExampleBlock("显示刻度并指定步距") { Slider(ticks = true, step = 10f) }
        WebExampleBlock("传入刻度标记") { Slider(marks = marks, ticks = true) }
        WebExampleBlock("最大/最小值") { Slider(step = 100f, min = 100f, max = 1000f, ticks = true, onAfterChange = ::toast) }
        WebExampleBlock("默认值") { Slider(step = 20f, defaultValue = 40f) }
        WebExampleBlock("在拖动时显示悬浮提示") { Slider(step = 20f, defaultValue = 60f, popover = true) }
        WebExampleBlock("拖拽结束监听 (最终拖拽值${label(afterValue)})") {
            Slider(step = 20f, onAfterChange = { afterValue = it })
        }
        WebExampleBlock("双滑块") {
            RangeSlider(marks = marks, ticks = true, onAfterChange = { (low, high), _ ->
                Toast.show("当前选中值为：[${label(low)},${label(high)}]")
            })
        }
        WebExampleBlock("禁用状态") { Slider(marks = marks, ticks = true, disabled = true, value = 40f) }
        WebExampleBlock("自定义样式（通过 style）") {
            Slider(fillColor = Color(0xFF00B578), defaultValue = 40f, onAfterChange = ::toast)
        }
        WebExampleBlock("自定义样式（通过 className）") {
            Slider(fillColor = Color(0xFFFF8F1F), defaultValue = 40f, onAfterChange = ::toast)
        }
        WebExampleBlock("自定义滑块图标") {
            Slider(defaultValue = 40f, onAfterChange = ::toast, icon = {
                Icon(MobileIcon.HeartOutline, size = 16.sp, color = currentTextStyle().color)
            })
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
