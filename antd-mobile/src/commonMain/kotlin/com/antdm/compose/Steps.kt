package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.theme.AntTheme

enum class StepStatus { Finish, Process, Wait, Error }
enum class StepsSize { Small, Large }
enum class StepsDirection { Vertical, Horizontal }

data class StepIconState(val starting: Boolean, val waiting: Boolean, val error: Boolean)

data class Step(
    val title: String? = null,
    val description: String? = null,
    val status: StepStatus? = null,
    val titleSlot: (@Composable () -> Unit)? = null,
    val descriptionSlot: (@Composable () -> Unit)? = null,
    val icon: (@Composable () -> Unit)? = null,
    val renderIcon: (@Composable (StepIconState) -> Unit)? = null,
)

/** Progress through a sequence of steps. Explicit step statuses override [current]. */
@Composable
fun Steps(
    steps: kotlin.collections.List<Step>,
    modifier: Modifier = Modifier,
    current: Int? = 0,
    size: StepsSize = StepsSize.Large,
    direction: StepsDirection = StepsDirection.Horizontal,
    finishIcon: String = "check",
    titleFontSize: TextUnit = if (size == StepsSize.Small) 12.sp else 13.sp,
    descriptionFontSize: TextUnit = if (size == StepsSize.Small) 11.sp else 12.sp,
    indicatorMargin: Dp = 0.dp,
    iconSize: TextUnit = if (size == StepsSize.Small) 14.sp else 18.sp,
) {
    val theme = AntTheme.current
    val horizontal = direction == StepsDirection.Horizontal
    val titleLine = titleFontSize * 1.5f
    val indicatorHeight = if (horizontal) 24.dp else with(LocalDensity.current) { titleLine.toDp() }

    @Composable
    fun item(step: Step, index: Int, modifier: Modifier = Modifier) {
        val status = step.status ?: when {
            current == null -> StepStatus.Wait
            index < current -> StepStatus.Finish
            index == current -> StepStatus.Process
            else -> StepStatus.Wait
        }
        val iconColor = when (status) {
            StepStatus.Wait -> theme.borderColorBase
            StepStatus.Error -> theme.brandError
            else -> theme.brandPrimary
        }
        val titleColor = when (status) {
            StepStatus.Wait -> theme.colorTextCaption
            StepStatus.Finish -> theme.colorTextBase
            else -> iconColor
        }
        val lineColor = if (status == StepStatus.Finish) theme.brandPrimary else theme.borderColorBase
        val last = index == steps.lastIndex
        val connector = if (last) Modifier else Modifier.drawBehind {
            val rtl = layoutDirection == LayoutDirection.Rtl
            val x = if (horizontal) this.size.width / 2 else if (rtl) this.size.width - 12.dp.toPx() else 12.dp.toPx()
            val y = indicatorHeight.toPx() / 2
            val end = if (horizontal) Offset(x + this.size.width * if (rtl) -1 else 1, y)
                else Offset(x, this.size.height + y)
            drawLine(lineColor, Offset(x, y), end, strokeWidth = 1.dp.toPx())
        }

        @Composable
        fun indicator(modifier: Modifier) {
            Box(modifier.height(indicatorHeight), contentAlignment = Alignment.Center) {
                ProvideAntTextStyle(TextStyle(color = iconColor, fontSize = iconSize)) {
                    when {
                        step.renderIcon != null -> step.renderIcon.invoke(StepIconState(
                            starting = status == StepStatus.Finish || status == StepStatus.Process,
                            waiting = status == StepStatus.Wait,
                            error = status == StepStatus.Error,
                        ))
                        step.icon != null -> step.icon.invoke()
                        status == StepStatus.Finish && finishIcon != "check" ->
                            Icon(finishIcon, size = iconSize, color = iconColor)
                        else -> Spacer(Modifier.size(8.dp).background(iconColor, CircleShape))
                    }
                }
            }
        }

        @Composable
        fun caption(modifier: Modifier) {
            val align = if (horizontal) TextAlign.Center else TextAlign.Start
            val titleStyle = TextStyle(
                color = titleColor, fontSize = titleFontSize, textAlign = align,
                lineHeight = if (horizontal) TextUnit.Unspecified else titleLine,
                lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
            )
            val descriptionStyle = TextStyle(color = theme.colorTextCaption, fontSize = descriptionFontSize, textAlign = align)
            Column(modifier, horizontalAlignment = if (horizontal) Alignment.CenterHorizontally else Alignment.Start) {
                ProvideAntTextStyle(titleStyle) {
                    if (step.titleSlot != null) step.titleSlot.invoke()
                    else if (step.title != null) Text(step.title)
                }
                if (step.descriptionSlot != null || step.description != null) {
                    Spacer(Modifier.height(4.dp))
                    ProvideAntTextStyle(descriptionStyle) {
                        if (step.descriptionSlot != null) step.descriptionSlot.invoke()
                        else Text(step.description.orEmpty())
                    }
                }
            }
        }

        if (horizontal) {
            Column(modifier.then(connector)) {
                indicator(Modifier.fillMaxWidth())
                caption(Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 2.dp))
            }
        } else {
            Row(modifier.fillMaxWidth().then(connector)) {
                indicator(Modifier.width(24.dp))
                Spacer(Modifier.width(indicatorMargin))
                caption(Modifier.weight(1f).padding(bottom = if (last) 0.dp else 24.dp))
            }
        }
    }

    if (horizontal) {
        Row(modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            steps.forEachIndexed { index, step -> item(step, index, Modifier.weight(1f)) }
        }
    } else {
        Column(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
            steps.forEachIndexed { index, step -> item(step, index) }
        }
    }
}
