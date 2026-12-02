package com.antdm.showcase.demos

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.*
import com.antdm.compose.locale.PaginationLocale
import com.antdm.compose.theme.AntTheme
import kotlinx.coroutines.delay

@Composable
fun PaginationDemo() {
    val locale = PaginationLocale("上一步", "下一步")
    var page by remember { mutableIntStateOf(1) }
    var simplePage by remember { mutableIntStateOf(1) }
    WingBlank {
        WhiteSpace(WhiteSpaceSize.Lg)
        Pagination(5, current = page, locale = locale, onChange = { page = it })
        WhiteSpace(WhiteSpaceSize.Lg)
        Pagination(5, current = simplePage, simple = true, locale = locale, onChange = { simplePage = it })
        WhiteSpace(WhiteSpaceSize.Lg)
        Pagination(5, current = 3, mode = PaginationMode.Number)
        WhiteSpace(WhiteSpaceSize.Lg)
        Pagination(5, current = 2, mode = PaginationMode.Pointer)
    }
}

@Composable
fun AccordionDemo() {
    var sections by remember { mutableStateOf(setOf(2, 0)) }
    Accordion(
        panels = listOf(
            AccordionPanel({ Text("Title 1") }) {
                List {
                    ListItem("Content 1")
                    ListItem("Content 2")
                    ListItem("Content 3")
                }
            },
            AccordionPanel({ Text("Title 2") }) { AccordionText("this is panel content2 or other") },
            AccordionPanel({ Text("Title 3") }) {
                AccordionText("Text text text text text text text text text text text text text text text")
            },
        ),
        modifier = Modifier.padding(top = 80.dp, bottom = 10.dp),
        activeSections = sections,
        onChange = { sections = it },
    )
}

@Composable
private fun AccordionText(text: String) {
    val theme = AntTheme.current
    DividerContent {
        Text(
            text,
            Modifier.padding(horizontal = theme.hSpacingMd, vertical = theme.vSpacingMd),
            style = TextStyle(color = theme.colorTextParagraph, fontSize = theme.fontSizeSubhead),
        )
    }
}

@Composable
private fun DividerContent(content: @Composable () -> Unit) {
    Column {
        content()
        Divider()
    }
}

@Composable
fun CollapseDemo() {
    Column(Modifier.verticalScroll(rememberScrollState())) {
        ListHeader("基础用法")
        Collapse(
            defaultActiveKeys = setOf("overview"),
            panels = listOf(
                CollapsePanel("overview", { Text("Overview") }) {
                    Text("Expand a panel to reveal its content. Multiple panels can stay open in the basic example.")
                },
                CollapsePanel("details", { Text("Details") }) { Text("Additional details about this section.") },
                CollapsePanel("more", { Text("More") }) { Text("More information about this section.") },
            ),
        )
        ListHeader("手风琴模式")
        Collapse(
            accordion = true,
            panels = listOf(
                CollapsePanel("1", { Text("第一项") }) { Text("手风琴模式只能同时展开一个") },
                CollapsePanel("2", { Text("第二项") }) { Text("手风琴模式只能同时展开一个") },
                CollapsePanel("3", { Text("第三项") }) { Text("手风琴模式只能同时展开一个") },
            ),
        )
        ListHeader("禁用")
        Collapse(panels = listOf(
            CollapsePanel("1", { Text("第一项") }) { Text("这里是第一项的内容") },
            CollapsePanel("2", { Text("第二项") }, disabled = true) { Text("这里是第二项的内容") },
            CollapsePanel("3", { Text("第三项") }, disabled = true) { Text("这里是第三项的内容") },
        ))
        ListHeader("自定义折叠图标")
        Collapse(
            defaultActiveKeys = setOf("1"),
            arrow = { active -> Icon(if (active) MobileIcon.MinusOutline else MobileIcon.AddOutline, size = 19.sp, color = AntTheme.current.colorIconBase) },
            panels = listOf(
                CollapsePanel("1", { Text("第一项") }) {
                    Text("你可以通过 Collapse 的 arrow 属性来控制全部面板的箭头")
                },
                CollapsePanel("2", { Text("第二项") }, staticArrow = { Icon(MobileIcon.ArrowDownCircleOutline, size = 19.sp, color = AntTheme.current.colorIconBase) }) {
                    Text("也可以通过 Collapse.Panel 的 arrow 属性来自定义单个面板的箭头")
                },
                CollapsePanel("3", { Text("第三项") }, arrow = { active ->
                    Icon(if (active) MobileIcon.CheckCircleOutline else MobileIcon.CloseCircleOutline, size = 19.sp, color = AntTheme.current.colorIconBase)
                }) {
                    Text("如果你给 arrow 属性传入的是是一个渲染函数，那么 Collapse 不会为你增加动画，arrow 属性的效果就完全交由你自己来控制了")
                },
            ),
        )
        ListHeader("动态内容")
        Collapse(
            accordion = true,
            panels = listOf(
                CollapsePanel("1", { Text("第一项") }) { DynamicCollapseContent() },
                CollapsePanel("2", { Text("第二项") }) { DynamicCollapseContent() },
            ),
        )
    }
}

@Composable
private fun DynamicCollapseContent() {
    var finished by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(1_000)
        finished = true
    }
    Box(Modifier.animateContentSize()) {
        if (finished) Result(title = "处理成功", status = ResultStatus.Success)
        else DotLoading(Modifier.semantics { contentDescription = "加载中" })
    }
}

@Composable
fun StepsDemo() {
    val basic = listOf("Finished", "In Progress", "Waiting").map { Step(it, "This is description") }
    val statuses = listOf(
        basic[0].copy(status = StepStatus.Finish),
        basic[1].copy(status = StepStatus.Process),
        basic[2].copy(status = StepStatus.Error),
        basic[2].copy(status = StepStatus.Wait),
    )
    val slots = basic.map { step ->
        step.copy(titleSlot = { Text("title:${step.title}") }, descriptionSlot = { Text("desc:${step.description}") })
    }
    val custom = basic.mapIndexed { index, step ->
        step.copy(
            title = listOf("Finished", "Progress", "Wait")[index],
            status = listOf(StepStatus.Finish, StepStatus.Process, StepStatus.Wait)[index],
        )
    }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        WingBlank(modifier = Modifier.padding(top = 60.dp)) {
            Steps(slots.map { it.copy(descriptionSlot = null, description = null) }, current = 1,
                size = StepsSize.Small, direction = StepsDirection.Horizontal)
        }
        WingBlank(modifier = Modifier.padding(top = 60.dp)) {
            Steps(slots, current = 1, size = StepsSize.Small)
        }
        WingBlank {
            Steps(statuses, size = StepsSize.Small)
            Steps(basic, current = 1)
            Steps(statuses)
            Steps(custom.dropLast(1) + custom.last().copy(icon = {
                Icon("down", size = 20.sp, color = Color.White)
            }), current = 1)
            Steps(custom.map { step ->
                step.copy(renderIcon = { state ->
                    when {
                        state.starting -> Icon("home")
                        state.waiting -> Icon("user")
                        state.error -> Icon("star")
                    }
                })
            }, current = 1)
        }
    }
}
