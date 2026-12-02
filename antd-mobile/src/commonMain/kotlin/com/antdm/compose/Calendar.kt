package com.antdm.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antdm.compose.internal.sideBorders
import com.antdm.compose.theme.AntTheme
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

internal fun currentCalendarDate() = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

internal fun LocalDate.monthStart() = LocalDate(year, month, 1)

@Stable
class CalendarState internal constructor(initialDate: LocalDate) {
    var month by mutableStateOf(initialDate.monthStart())
        private set

    internal var jumpRevision by mutableIntStateOf(0)
        private set

    fun jumpToToday() = jumpTo(currentCalendarDate())

    fun jumpTo(date: LocalDate) {
        month = date.monthStart()
        jumpRevision++
    }
}

@Composable
fun rememberCalendarState(initialDate: LocalDate = currentCalendarDate()): CalendarState =
    remember { CalendarState(initialDate) }

data class CalendarNavigation(
    val previousYear: (@Composable () -> Unit)? = { Text("‹‹") },
    val previousMonth: (@Composable () -> Unit)? = { Icon(MobileIcon.LeftOutline, size = 22.sp) },
    val nextMonth: (@Composable () -> Unit)? = { Icon(MobileIcon.RightOutline, size = 22.sp) },
    val nextYear: (@Composable () -> Unit)? = { Text("››") },
)

data class CalendarCellState(
    val date: LocalDate,
    val enabled: Boolean,
    val selected: Boolean,
    val rangeStart: Boolean,
    val rangeEnd: Boolean,
    val today: Boolean,
)

/** Month calendar with independent date and page bounds and optional range selection. */
@Composable
fun Calendar(
    modifier: Modifier = Modifier,
    value: ClosedRange<LocalDate>? = null,
    defaultValue: ClosedRange<LocalDate>? = null,
    initialDate: LocalDate = value?.start ?: defaultValue?.start ?: currentCalendarDate(),
    min: LocalDate? = null,
    max: LocalDate? = null,
    range: Boolean = false,
    mondayFirst: Boolean = false,
    state: CalendarState? = null,
    minPage: LocalDate? = min,
    maxPage: LocalDate? = max,
    navigation: CalendarNavigation = CalendarNavigation(),
    cellHeight: Dp = 48.dp,
    renderTop: ((LocalDate) -> String?)? = null,
    renderLabel: ((LocalDate) -> String?)? = null,
    renderDate: (@Composable (LocalDate) -> Unit)? = null,
    renderCell: (@Composable (CalendarCellState, @Composable () -> Unit) -> Unit)? = null,
    onChange: ((ClosedRange<LocalDate>) -> Unit)? = null,
) {
    val firstPage = minPage?.monthStart()
    val lastPage = maxPage?.monthStart()
    require(firstPage == null || lastPage == null || firstPage <= lastPage)
    fun bounded(date: LocalDate): LocalDate = when {
        firstPage != null && date < firstPage -> firstPage
        lastPage != null && date > lastPage -> lastPage
        else -> date
    }

    val calendar = state ?: rememberCalendarState(initialDate)
    val month = bounded(calendar.month)
    val nextMonth = month.plus(1, DateTimeUnit.MONTH)
    val today = currentCalendarDate()
    var inner by remember { mutableStateOf(defaultValue) }
    var pending by remember { mutableStateOf<LocalDate?>(null) }
    val selection = pending?.let { it..it } ?: value ?: inner
    val theme = AntTheme.current
    val weekdays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    Column(modifier.fillMaxWidth().background(theme.fillBase)) {
        Row(
            Modifier.fillMaxWidth().padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val previousYear = month.plus(-1, DateTimeUnit.YEAR)
            val previousMonth = month.plus(-1, DateTimeUnit.MONTH)
            val nextYear = month.plus(1, DateTimeUnit.YEAR)
            CalendarArrow("Previous year", navigation.previousYear, firstPage == null || month > firstPage) {
                calendar.jumpTo(bounded(previousYear))
            }
            CalendarArrow("Previous month", navigation.previousMonth, firstPage == null || month > firstPage) {
                calendar.jumpTo(bounded(previousMonth))
            }
            Text(
                "${month.year} - ${month.month.ordinal + 1}",
                Modifier.weight(1f),
                style = TextStyle(fontSize = 18.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center),
            )
            CalendarArrow("Next month", navigation.nextMonth, lastPage == null || month < lastPage) {
                calendar.jumpTo(bounded(nextMonth))
            }
            CalendarArrow("Next year", navigation.nextYear, lastPage == null || month < lastPage) {
                calendar.jumpTo(bounded(nextYear))
            }
        }
        Row(
            Modifier.fillMaxWidth().height(45.dp).sideBorders(theme.borderColorBase, bottom = 1.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(7) { index ->
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(weekdays[(index + if (mondayFirst) 1 else 0) % 7], style = TextStyle(fontSize = 15.sp))
                }
            }
        }
        val offset = if (mondayFirst) month.dayOfWeek.isoDayNumber - 1 else month.dayOfWeek.isoDayNumber % 7
        val days = (nextMonth.toEpochDays() - month.toEpochDays()).toInt()
        Column(Modifier.padding(horizontal = 8.dp).padding(top = 8.dp, bottom = 4.dp)) {
            repeat((offset + days + 6) / 7) { week ->
                Row(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                    repeat(7) { day ->
                        val index = week * 7 + day - offset
                        val cell = Modifier.weight(1f).height(cellHeight)
                        if (index !in 0 until days) {
                            Spacer(cell)
                        } else {
                            val date = month.plus(index, DateTimeUnit.DAY)
                            val available = (min == null || date >= min) && (max == null || date <= max)
                            val selected = selection?.contains(date) == true
                            val start = date == selection?.start
                            val end = date == selection?.endInclusive
                            val cellState = CalendarCellState(date, available, selected, start, end, date == today)
                            val leftRadius = if (start || day == 0) 4.dp else 0.dp
                            val rightRadius = if (end || day == 6) 4.dp else 0.dp
                            val click = if (onChange != null) {
                                Modifier.clickable(enabled = available, role = Role.Button) {
                                    val anchor = pending
                                    if (range && anchor == null) {
                                        pending = date
                                    } else {
                                        val result = if (anchor == null || date >= anchor) (anchor ?: date)..date else date..anchor
                                        pending = null
                                        if (value == null) inner = result
                                        onChange(result)
                                    }
                                }
                            } else Modifier
                            Box(cell.then(click)) {
                                val original: @Composable () -> Unit = {
                                    Column(
                                        Modifier.fillMaxSize()
                                            .background(
                                                if (selected) theme.brandPrimary else Color.Transparent,
                                                RoundedCornerShape(leftRadius, rightRadius, rightRadius, leftRadius),
                                            )
                                            .padding(2.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom,
                                    ) {
                                        val color = when {
                                            !available -> theme.colorTextDisabled
                                            selected -> theme.colorTextBaseInverse
                                            cellState.today -> theme.brandPrimary
                                            else -> theme.colorTextBase
                                        }
                                        renderTop?.invoke(date)?.let {
                                            Text(it, maxLines = 1, style = TextStyle(color = color, fontSize = 10.sp))
                                        }
                                        if (renderDate == null) {
                                            Text((index + 1).toString(), style = TextStyle(color = color, fontSize = 18.sp))
                                        } else renderDate(date)
                                        Box(Modifier.height(12.dp)) {
                                            renderLabel?.invoke(date)?.let {
                                                Text(
                                                    it, maxLines = 1,
                                                    style = TextStyle(
                                                        color = if (selected) color else theme.colorTextCaption,
                                                        fontSize = 12.sp,
                                                        lineHeight = 12.sp,
                                                    ),
                                                )
                                            }
                                        }
                                    }
                                }
                                if (renderCell == null) original() else renderCell(cellState, original)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarArrow(
    label: String,
    content: (@Composable () -> Unit)?,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    if (content == null) return
    Box(
        Modifier.clickable(enabled = enabled, role = Role.Button, onClickLabel = label, onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
fun CalendarPicker(
    visible: Boolean,
    onClose: () -> Unit,
    onConfirm: (ClosedRange<LocalDate>) -> Unit,
    value: ClosedRange<LocalDate>? = null,
    range: Boolean = false,
    min: LocalDate? = null,
    max: LocalDate? = null,
    title: String? = null,
    confirmText: String = "Confirm",
    mondayFirst: Boolean = false,
    closeOnMaskClick: Boolean = true,
    state: CalendarState? = null,
    renderTop: ((LocalDate) -> String?)? = null,
    renderLabel: ((LocalDate) -> String?)? = null,
    renderDate: (@Composable (LocalDate) -> Unit)? = null,
    renderCell: (@Composable (CalendarCellState, @Composable () -> Unit) -> Unit)? = null,
    onConfirmSelection: ((ClosedRange<LocalDate>?) -> Unit)? = null,
    allowClear: Boolean = true,
    showTitle: Boolean = true,
    showTopLabel: Boolean = true,
    showBottomLabel: Boolean = true,
    shouldDisableDate: ((LocalDate) -> Boolean)? = null,
) {
    var draft by remember(value) { mutableStateOf(value) }
    LaunchedEffect(visible, value) { if (visible) draft = value }
    Popup(
        visible, onClose,
        modifier = Modifier.clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)),
        closeOnMaskClick = closeOnMaskClick,
        showCloseButton = true,
    ) {
        BoxWithConstraints {
            val bodyHeight = if (maxHeight == Dp.Infinity) 460.dp else maxHeight * 0.64f
            Column(Modifier.fillMaxWidth().navigationBarsPadding()) {
                CalendarPickerView(
                    value = draft, range = range, min = min, max = max, mondayFirst = mondayFirst,
                    state = state, renderTop = renderTop, renderLabel = renderLabel, renderDate = renderDate,
                    renderCell = renderCell, title = title, bodyHeight = bodyHeight,
                    onSelectionChange = { draft = it },
                    allowClear = allowClear, showTitle = showTitle,
                    showTopLabel = showTopLabel, showBottomLabel = showBottomLabel,
                    shouldDisableDate = shouldDisableDate,
                )
                Spacer(Modifier.fillMaxWidth().height(1.dp).background(AntTheme.current.borderColorBase))
                Button(
                    confirmText,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 16.dp),
                    block = true,
                    type = ButtonType.Primary,
                    onPress = {
                        draft?.let(onConfirm)
                        onConfirmSelection?.invoke(draft)
                        onClose()
                    },
                )
            }
        }
    }
}
