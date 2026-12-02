package com.antdm.compose

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.internal.sideBorders
import com.antdm.compose.locale.AntLocale
import com.antdm.compose.theme.AntTheme
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.plus

/** A date selection surface with independently scrolling months and pinned weekday labels. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CalendarPickerView(
    modifier: Modifier = Modifier,
    value: ClosedRange<LocalDate>? = null,
    range: Boolean = false,
    min: LocalDate? = null,
    max: LocalDate? = null,
    mondayFirst: Boolean = false,
    state: CalendarState? = null,
    renderTop: ((LocalDate) -> String?)? = null,
    renderLabel: ((LocalDate) -> String?)? = null,
    renderDate: (@Composable (LocalDate) -> Unit)? = null,
    renderCell: (@Composable (CalendarCellState, @Composable () -> Unit) -> Unit)? = null,
    title: String? = null,
    showTitle: Boolean = true,
    bodyHeight: Dp = 460.dp,
    onSelectionChange: ((ClosedRange<LocalDate>?) -> Unit)? = null,
    allowClear: Boolean = true,
    showTopLabel: Boolean = true,
    showBottomLabel: Boolean = true,
    shouldDisableDate: ((LocalDate) -> Boolean)? = null,
    onChange: ((ClosedRange<LocalDate>) -> Unit)? = null,
) {
    val today = currentCalendarDate()
    val initialMonth = remember { (value?.start ?: today).monthStart() }
    val chinese = AntLocale.current.locale.startsWith("zh", ignoreCase = true)
    val theme = AntTheme.current
    var pending by remember { mutableStateOf<LocalDate?>(null) }
    val first = min ?: minOf(initialMonth, value?.start?.monthStart() ?: initialMonth, max?.monthStart() ?: initialMonth)
    val defaultLast = maxOf(initialMonth, first.monthStart()).plus(6, DateTimeUnit.MONTH)
    val last = max ?: maxOf(defaultLast, value?.endInclusive ?: defaultLast)
    require(first <= last) { "CalendarPickerView requires min to be on or before max" }
    val firstMonth = first.monthStart()
    val count = monthDistance(firstMonth, last.monthStart()) + 1
    val target = (state?.month ?: initialMonth).coerceIn(firstMonth, last.monthStart())
    val initialIndex = monthDistance(firstMonth, target) * 2
    val scroll = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    LaunchedEffect(initialIndex, state?.jumpRevision) { scroll.scrollToItem(initialIndex) }
    val weekdays = if (chinese) listOf("日", "一", "二", "三", "四", "五", "六")
        else listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    val selection = if (onSelectionChange == null) pending?.let { it..it } ?: value else value
    val selectable = onSelectionChange != null || onChange != null
    fun select(date: LocalDate) {
        val anchor = pending
        val repeat = selection?.start == date && selection.endInclusive == date
        val updated = when {
            repeat && allowClear && onSelectionChange != null -> null
            range && anchor != null -> minOf(anchor, date)..maxOf(anchor, date)
            else -> date..date
        }
        pending = if (range && anchor == null && updated != null) date else null
        onSelectionChange?.invoke(updated)
        if (updated != null && pending == null) onChange?.invoke(updated)
    }

    Column(modifier.fillMaxWidth().background(theme.fillBase)) {
        if (showTitle) {
            Text(
                title ?: if (chinese) "日期选择" else "Select a date",
                Modifier.fillMaxWidth().sideBorders(theme.borderColorBase, bottom = 1.dp).padding(12.dp),
                style = TextStyle(fontSize = 18.sp, textAlign = TextAlign.Center),
            )
        }
        Row(
            Modifier.fillMaxWidth().height(45.dp).sideBorders(theme.borderColorBase, bottom = 1.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(7) { index ->
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(weekdays[(index + if (mondayFirst) 1 else 0) % 7], style = TextStyle(fontSize = 14.sp))
                }
            }
        }
        LazyColumn(Modifier.fillMaxWidth().height(bodyHeight), state = scroll) {
            repeat(count) { index ->
                val month = firstMonth.plus(index, DateTimeUnit.MONTH)
                stickyHeader(key = "title-$month") {
                    Text(
                        if (chinese) "${month.year}年${month.month.ordinal + 1}月"
                        else "${month.year} - ${month.month.ordinal + 1}",
                        Modifier.fillMaxWidth().background(theme.fillBase).padding(horizontal = 20.dp, vertical = 8.dp),
                        style = TextStyle(fontSize = 18.sp),
                    )
                }
                item(key = "days-$month") {
                    val offset = (month.dayOfWeek.isoDayNumber - if (mondayFirst) 1 else 0) % 7
                    val days = (month.plus(1, DateTimeUnit.MONTH).toEpochDays() - month.toEpochDays()).toInt()
                    Column(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                        repeat((offset + days + 6) / 7) { week ->
                            Row(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                                repeat(7) { column ->
                                    val day = week * 7 + column - offset
                                    val cell = Modifier.weight(1f).height(55.dp)
                                    if (day !in 0 until days) {
                                        Spacer(cell)
                                    } else {
                                        val date = month.plus(day, DateTimeUnit.DAY)
                                        val status = CalendarCellState(
                                            date, shouldDisableDate?.invoke(date)?.not() ?: (date in first..last),
                                            selection?.contains(date) == true,
                                            selection?.start == date, selection?.endInclusive == date, date == today,
                                        )
                                        val click = if (selectable) {
                                            Modifier.clickable(enabled = status.enabled, role = Role.Button) { select(date) }
                                        } else Modifier
                                        Box(cell.then(click)) {
                                            val original: @Composable () -> Unit = {
                                                PickerDay(
                                                    status, range, chinese, renderTop, renderLabel, renderDate,
                                                    showTopLabel, showBottomLabel,
                                                )
                                            }
                                            if (renderCell == null) original() else renderCell(status, original)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun monthDistance(first: LocalDate, last: LocalDate): Int =
    (last.year - first.year) * 12 + last.month.ordinal - first.month.ordinal

@Composable
private fun PickerDay(
    day: CalendarCellState,
    range: Boolean,
    chinese: Boolean,
    renderTop: ((LocalDate) -> String?)?,
    renderLabel: ((LocalDate) -> String?)?,
    renderDate: (@Composable (LocalDate) -> Unit)?,
    showTopLabel: Boolean,
    showBottomLabel: Boolean,
) {
    val theme = AntTheme.current
    val start = if (day.rangeStart) 4.dp else 0.dp
    val end = if (day.rangeEnd) 4.dp else 0.dp
    val edge = day.rangeStart || day.rangeEnd
    val fill = when {
        edge -> theme.brandPrimary
        day.selected -> theme.brandPrimary.copy(alpha = 0.1f)
        else -> Color.Transparent
    }
    val foreground = when {
        !day.enabled -> theme.colorTextDisabled
        edge -> theme.colorTextBaseInverse
        day.today -> theme.brandPrimary
        else -> theme.colorTextBase
    }
    val labelColor = if (edge || !day.enabled) foreground else theme.colorTextCaption
    val top = renderTop?.invoke(day.date) ?: when {
        range && day.rangeStart && day.rangeEnd -> if (chinese) "开始/结束" else "Start/End"
        range && day.rangeStart -> if (chinese) "开始" else "Start"
        range && day.rangeEnd -> if (chinese) "结束" else "End"
        day.today && !day.selected -> if (chinese) "今日" else "Today"
        else -> ""
    }
    Column(
        Modifier.fillMaxSize().background(fill, RoundedCornerShape(start, end, end, start)).padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val caption = TextStyle(fontSize = 9.sp, lineHeight = 14.sp, color = labelColor)
        if (showTopLabel) Text(top, Modifier.height(14.dp), style = caption, maxLines = 1)
        if (renderDate == null) {
            Text(day.date.day.toString(), style = TextStyle(color = foreground, fontSize = 16.sp, lineHeight = 22.sp))
        } else renderDate(day.date)
        if (showBottomLabel) {
            Text(renderLabel?.invoke(day.date).orEmpty(), Modifier.height(14.dp), style = caption, maxLines = 1)
        }
    }
}
