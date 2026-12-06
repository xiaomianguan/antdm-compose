package com.antdm.compose

import com.antdm.compose.theme.AntPalette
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import com.antdm.compose.locale.AntLocale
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

/** Navigation buttons; pass null to hide one (upstream `prevYearButton={null}` …). */
data class CalendarNavigation(
    val previousYear: (@Composable () -> Unit)? = { CalendarArrowIcon(CalendarArrowLeftDouble, false) },
    val previousMonth: (@Composable () -> Unit)? = { CalendarArrowIcon(CalendarArrowLeft, false) },
    val nextMonth: (@Composable () -> Unit)? = { CalendarArrowIcon(CalendarArrowLeft, true) },
    val nextYear: (@Composable () -> Unit)? = { CalendarArrowIcon(CalendarArrowLeftDouble, true) },
)

data class CalendarCellState(
    val date: LocalDate,
    val enabled: Boolean,
    val selected: Boolean,
    val rangeStart: Boolean,
    val rangeEnd: Boolean,
    val today: Boolean,
    /** False for the leading and trailing days of the adjacent months. */
    val inMonth: Boolean = true,
)

private const val ArrowPath = "M19.4833058,2.71985611 L3.53051139,17.0699744 C3.0173831,17.5315665 2.97522952,18.3220903 3.43630803,18.8357433 L3.43630796,18.8357432 C3.46601289,18.8688164 3.49745845,18.9002801 3.53051133,18.9300007 L19.4833057,33.2801611 C20.1234001,33.8559077 20.1759552,34.8420707 19.6007967,35.4827774 C19.0256382,36.1235263 18.0404824,36.1761351 17.400388,35.6003885 L1.44759367,21.2502703 L1.4475933,21.25027 C1.33208743,21.1463692 1.22220259,21.036372 1.11840792,20.920748 C-0.49302969,19.1256817 -0.345639536,16.3628317 1.4475933,14.7497465 L17.4003877,0.399628282 C18.0404821,-0.176160428 19.0256378,-0.123509422 19.6007963,0.517239417 C20.1759548,1.1579461 20.1233997,2.14410915 19.4833053,2.7198557 L19.4833058,2.71985611 Z"
private const val ArrowInnerPath = "M19.5305114,17.0699744 C19.0173831,17.5315665 18.9752295,18.3220903 19.436308,18.8357433 C19.4660129,18.8688164 19.4974585,18.9002801 19.5305113,18.9300007 L29.4833057,27.2801611 C30.1234001,27.8559077 30.1759552,28.8420707 29.6007967,29.4827774 C29.0256382,30.1235263 28.0404824,30.1761351 27.400388,29.6003885 L17.4475937,21.2502703 C17.3320874,21.1463692 17.2222026,21.036372 17.1184079,20.920748 C15.5069703,19.1256817 15.6543605,16.3628317 17.4475933,14.7497465 L27.4003877,6.39962828 C28.0404821,5.82383957 29.0256378,5.87649058 29.6007963,6.51723942 C30.1759548,7.1579461 30.1233997,8.14410915 29.4833053,8.7198557 L19.5305114,17.0699744 Z"

private fun arrowVector(name: String, dx: Float, paths: kotlin.collections.List<String>): ImageVector =
    ImageVector.Builder(name, 22.dp, 22.dp, 44f, 44f).apply {
        group(translationX = dx, translationY = 4f) {
            paths.forEach { addPath(PathParser().parsePathString(it).toNodes(), fill = SolidColor(Color.Black)) }
        }
    }.build()

/** Upstream `calendar/arrow-left.tsx`. */
val CalendarArrowLeft: ImageVector by lazy { arrowVector("CalendarArrowLeft", 12f, listOf(ArrowPath)) }

/** Upstream `calendar/arrow-left-double.tsx`. */
val CalendarArrowLeftDouble: ImageVector by lazy { arrowVector("CalendarArrowLeftDouble", 7f, listOf(ArrowPath, ArrowInnerPath)) }

/** A 22dp navigation glyph in the link color; [flipped] mirrors it for the forward buttons. */
@Composable
fun CalendarArrowIcon(vector: ImageVector, flipped: Boolean) {
    Image(
        rememberVectorPainter(vector), null,
        Modifier.size(22.dp).graphicsLayer { if (flipped) rotationZ = 180f },
        colorFilter = ColorFilter.tint(AntTheme.current.brandPrimary),
    )
}

/**
 * Port of the web `Calendar`: a 6×7 month grid with locale weekday marks and title,
 * year/month navigation within [minPage]/[maxPage], and single or [range] selection.
 * Selection is enabled when [onChange] is set; tapping the selected day again clears it
 * when [allowClear] is true, and tapping an adjacent-month day jumps to that month.
 */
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
    minPage: LocalDate? = null,
    maxPage: LocalDate? = null,
    navigation: CalendarNavigation = CalendarNavigation(),
    cellHeight: Dp = 48.dp,
    allowClear: Boolean = true,
    controlled: Boolean = value != null,
    shouldDisableDate: ((LocalDate) -> Boolean)? = null,
    onPageChange: ((year: Int, month: Int) -> Unit)? = null,
    renderTop: ((LocalDate) -> String?)? = null,
    renderLabel: ((LocalDate) -> String?)? = null,
    renderDate: (@Composable (LocalDate) -> Unit)? = null,
    renderCell: (@Composable (CalendarCellState, @Composable () -> Unit) -> Unit)? = null,
    onChange: ((ClosedRange<LocalDate>?) -> Unit)? = null,
) {
    val firstPage = minPage?.monthStart()
    val lastPage = maxPage?.monthStart()
    val calendar = state ?: rememberCalendarState(initialDate)
    val month = calendar.month
    val today = currentCalendarDate()
    var inner by remember { mutableStateOf(defaultValue) }
    var intermediate by remember { mutableStateOf(false) }
    val selection = if (controlled) value else inner
    val theme = AntTheme.current
    val marks = AntLocale.current.calendar.marks(mondayFirst)
    val pageChange by rememberUpdatedState(onPageChange)
    var firstComposition by remember { mutableStateOf(true) }
    LaunchedEffect(month) {
        if (firstComposition) firstComposition = false else pageChange?.invoke(month.year, month.month.ordinal + 1)
    }
    fun change(next: ClosedRange<LocalDate>?) {
        if (!controlled) inner = next
        onChange?.invoke(next)
    }
    fun go(target: LocalDate, forward: Boolean, unit: DateTimeUnit.DateBased) {
        if (!forward && firstPage != null && target.isBefore(firstPage, unit)) return
        if (forward && lastPage != null && target.isAfter(lastPage, unit)) return
        calendar.jumpTo(target)
    }

    Column(modifier.fillMaxWidth().background(theme.fillBase)) {
        Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            CalendarArrow("Previous year", navigation.previousYear) { go(month.plus(-1, DateTimeUnit.YEAR), false, DateTimeUnit.YEAR) }
            CalendarArrow("Previous month", navigation.previousMonth) { go(month.plus(-1, DateTimeUnit.MONTH), false, DateTimeUnit.MONTH) }
            Text(
                AntLocale.current.calendar.title(month.year, month.month.ordinal + 1),
                Modifier.weight(1f),
                style = TextStyle(fontSize = 18.sp, textAlign = TextAlign.Center),
            )
            CalendarArrow("Next month", navigation.nextMonth) { go(month.plus(1, DateTimeUnit.MONTH), true, DateTimeUnit.MONTH) }
            CalendarArrow("Next year", navigation.nextYear) { go(month.plus(1, DateTimeUnit.YEAR), true, DateTimeUnit.YEAR) }
        }
        Row(
            Modifier.fillMaxWidth().height(45.dp).sideBorders(theme.borderColorBase, bottom = 1.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            marks.forEach { mark ->
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(mark, style = TextStyle(fontSize = 15.sp), maxLines = 1)
                }
            }
        }
        // Upstream starts at `current - isoWeekday` days (a full leading week when the 1st is a Sunday).
        var start = month.plus(-month.dayOfWeek.isoDayNumber, DateTimeUnit.DAY)
        if (mondayFirst) start = start.plus(1, DateTimeUnit.DAY)
        Column(Modifier.padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 4.dp)) {
            repeat(6) { week ->
                Row(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                    repeat(7) { day ->
                        val date = start.plus(week * 7 + day, DateTimeUnit.DAY)
                        val inMonth = date.year == month.year && date.month == month.month
                        val disabled = shouldDisableDate?.invoke(date)
                            ?: ((max != null && date > max) || (min != null && date < min))
                        val begin = selection?.start == date
                        val end = selection?.endInclusive == date
                        val selected = inMonth && selection?.contains(date) == true
                        val isToday = inMonth && date == today
                        val cellState = CalendarCellState(date, !disabled, selected, inMonth && begin, inMonth && end, isToday, inMonth)
                        val click = if (onChange != null) {
                            Modifier.clickable(
                                remember { MutableInteractionSource() }, null, enabled = !disabled, role = Role.Button,
                            ) {
                                if (!inMonth) calendar.jumpTo(date)
                                val clear = allowClear && selection != null && selection.start == date && selection.endInclusive == date
                                if (!range) {
                                    change(if (clear) null else date..date)
                                } else {
                                    when {
                                        selection == null -> { change(date..date); intermediate = true }
                                        clear -> { change(null); intermediate = false }
                                        intermediate -> {
                                            val another = selection.start
                                            change(if (another > date) date..another else another..date)
                                            intermediate = false
                                        }
                                        else -> { change(date..date); intermediate = true }
                                    }
                                }
                            }
                        } else Modifier
                        Box(Modifier.weight(1f).height(cellHeight).then(click)) {
                            val original: @Composable () -> Unit = {
                                val radiusStart = if (cellState.rangeStart) 4.dp else 0.dp
                                val radiusEnd = if (cellState.rangeEnd) 4.dp else 0.dp
                                Column(
                                    Modifier.fillMaxSize()
                                        .background(
                                            if (selected) theme.brandPrimary else Color.Transparent,
                                            RoundedCornerShape(radiusStart, radiusEnd, radiusEnd, radiusStart),
                                        )
                                        .padding(2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom,
                                ) {
                                    val color = when {
                                        disabled || !inMonth -> if (selected) CalendarLight else CalendarLight
                                        selected -> Color.White
                                        isToday -> theme.brandPrimary
                                        else -> theme.colorTextBase
                                    }
                                    renderTop?.invoke(date)?.let {
                                        Text(it, maxLines = 1, style = TextStyle(color = color, fontSize = 10.sp))
                                    }
                                    ProvideAntTextStyle(TextStyle(color = color, fontSize = 18.sp)) {
                                        if (renderDate == null) Text(date.day.toString()) else renderDate(date)
                                    }
                                    Box(Modifier.height(12.dp)) {
                                        renderLabel?.invoke(date)?.let {
                                            Text(
                                                it, maxLines = 1,
                                                style = TextStyle(
                                                    color = when {
                                                        disabled || !inMonth -> CalendarLight
                                                        selected -> Color.White
                                                        else -> CalendarWeak
                                                    },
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

private val CalendarLight = AntPalette.gray[5]
private val CalendarWeak = AntPalette.gray[6]

private fun LocalDate.isBefore(other: LocalDate, unit: DateTimeUnit.DateBased): Boolean =
    if (unit == DateTimeUnit.YEAR) year < other.year else (year * 12 + month.ordinal) < (other.year * 12 + other.month.ordinal)

private fun LocalDate.isAfter(other: LocalDate, unit: DateTimeUnit.DateBased): Boolean =
    if (unit == DateTimeUnit.YEAR) year > other.year else (year * 12 + month.ordinal) > (other.year * 12 + other.month.ordinal)

@Composable
private fun CalendarArrow(label: String, content: (@Composable () -> Unit)?, onClick: () -> Unit) {
    if (content == null) return
    Box(
        Modifier.clickable(remember { MutableInteractionSource() }, null, role = Role.Button, onClickLabel = label, onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Upstream buttons are links, so custom text inherits the link color.
        ProvideAntTextStyle(TextStyle(color = AntTheme.current.brandPrimary)) { content() }
    }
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
    confirmText: String? = null,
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
                    confirmText ?: AntLocale.current.calendar.confirm,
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
