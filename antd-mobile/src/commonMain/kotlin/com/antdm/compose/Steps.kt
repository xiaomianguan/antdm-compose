package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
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

/** Progress through a sequence of steps. [current] is zero-based. */
@Composable
fun Steps(
    steps: kotlin.collections.List<Step>,
    modifier: Modifier = Modifier,
    current: Int? = null,
    size: StepsSize = StepsSize.Large,
    direction: StepsDirection = StepsDirection.Vertical,
    finishIcon: String = "check",
) {
    val theme = AntTheme.current
    val small = size == StepsSize.Small
    val headSize = if (small) 18.dp else 24.dp
    val lineWidth = theme.borderWidthLg

    @Composable
    fun item(step: Step, index: Int) {
        val status = when {
            (current != null && index < current) || step.status == StepStatus.Finish -> StepStatus.Finish
            index == current || step.status == StepStatus.Process -> StepStatus.Process
            (current != null && index > current) || step.status == StepStatus.Wait -> StepStatus.Wait
            else -> step.status
        }
        val statusColor = when (status) {
            StepStatus.Wait -> theme.colorTextPlaceholder
            StepStatus.Error -> theme.brandError
            else -> theme.brandPrimary
        }
        val firstTail = when (status) {
            StepStatus.Finish, StepStatus.Process -> theme.brandPrimary
            else -> theme.colorTextPlaceholder
        }
        val secondTail = when {
            steps.getOrNull(index + 1)?.status == StepStatus.Error -> theme.brandError
            status == StepStatus.Finish -> theme.brandPrimary
            else -> theme.colorTextPlaceholder
        }
        val last = index == steps.lastIndex
        val state = StepIconState(
            starting = current != null && index <= current || step.status == StepStatus.Finish || step.status == StepStatus.Process,
            waiting = current != null && index > current || step.status == StepStatus.Wait,
            error = step.status == StepStatus.Error,
        )

        @Composable
        fun head() {
            Box(
                Modifier.size(headSize).background(if (small || status == null) theme.fillBase else statusColor, CircleShape)
                    .border(lineWidth, statusColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                val iconSize = if (small) 14.sp else 20.sp
                when {
                    step.renderIcon != null -> step.renderIcon.invoke(state)
                    state.starting -> Icon(finishIcon, size = iconSize)
                    state.waiting && step.icon != null -> step.icon.invoke()
                    state.waiting -> Icon("ellipsis", size = iconSize)
                    state.error -> Icon("close", size = iconSize)
                }
            }
        }

        @Composable
        fun caption(modifier: Modifier) {
            Column(modifier) {
                if (step.titleSlot != null) {
                    step.titleSlot.invoke()
                } else {
                    Text(
                        step.title.orEmpty(), Modifier.padding(bottom = theme.vSpacingMd),
                        style = TextStyle(
                            color = theme.colorTextBase, fontWeight = FontWeight.Bold,
                            fontSize = if (small) theme.fontSizeCaption else theme.fontSizeHeading,
                        ),
                    )
                }
                step.descriptionSlot?.invoke() ?: Text(
                    step.description.orEmpty(),
                    style = TextStyle(color = theme.colorTextBase, fontSize = if (small) theme.fontSizeCaptionSm else theme.fontSizeSubhead),
                )
            }
        }

        if (direction == StepsDirection.Horizontal) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    head()
                    if (!last) {
                        Box(Modifier.width(50.dp).height(lineWidth).background(firstTail))
                        Box(Modifier.width(50.dp).height(lineWidth).background(secondTail))
                    }
                }
                caption(Modifier.padding(top = theme.vSpacingMd))
            }
        } else {
            Row(Modifier.height(IntrinsicSize.Min)) {
                Column(Modifier.width(headSize).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                    head()
                    val top = if (last) Color.Transparent else firstTail
                    val bottom = if (last) Color.Transparent else secondTail
                    val tail = if (small) Modifier.weight(1f) else Modifier.height(30.dp)
                    Box(tail.width(lineWidth).background(top))
                    Box(tail.width(lineWidth).background(bottom))
                }
                caption(Modifier.padding(start = if (small) theme.hSpacingMd else theme.hSpacingLg))
            }
        }
    }

    if (direction == StepsDirection.Horizontal) {
        Row(modifier) { steps.forEachIndexed { index, step -> item(step, index) } }
    } else {
        Column(modifier) { steps.forEachIndexed { index, step -> item(step, index) } }
    }
}
