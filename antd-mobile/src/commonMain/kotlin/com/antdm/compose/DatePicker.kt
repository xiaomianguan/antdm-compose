package com.antdm.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.antdm.compose.locale.AntLocale
import com.antdm.compose.locale.DateLabels
import com.antdm.compose.theme.AntTheme
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

enum class DatePrecision { Year, Month, Day, Hour, Minute, Second, Week, WeekDay, Quarter }

private val DateFields = listOf(DatePrecision.Year, DatePrecision.Month, DatePrecision.Day, DatePrecision.Hour, DatePrecision.Minute, DatePrecision.Second)
private val QuarterFields = listOf(DatePrecision.Year, DatePrecision.Quarter)
private val WeekFields = listOf(DatePrecision.Year, DatePrecision.Week, DatePrecision.WeekDay)
private val DefaultBounds by lazy {
    val now = currentLocalDateTime()
    fun yearOffset(offset: Int): LocalDateTime {
        val year = now.year + offset
        val month = now.month.ordinal + 1
        return LocalDateTime(LocalDate(year, month, minOf(now.day, daysInMonth(year, month))), now.time)
    }
    yearOffset(-10) to yearOffset(10)
}
private const val TillNowValue = Int.MIN_VALUE

typealias DatePickerFilter = (field: DatePrecision, number: Int, candidate: LocalDateTime) -> Boolean

/** Inline date and time wheels with inclusive bounds, ISO weeks and localized labels. */
@Composable
fun DatePickerView(
    modifier: Modifier = Modifier,
    value: LocalDateTime? = null,
    defaultValue: LocalDateTime? = null,
    precision: DatePrecision = DatePrecision.Day,
    minDate: LocalDateTime = DefaultBounds.first,
    maxDate: LocalDateTime = DefaultBounds.second,
    itemHeight: Dp = AntTheme.current.pickerItemHeight,
    itemStyle: TextStyle = TextStyle.Default,
    labels: DateLabels = AntLocale.current.datePickerView,
    filter: DatePickerFilter? = null,
    renderLabel: (@Composable (DatePrecision, Int) -> Unit)? = null,
    tillNow: Boolean = false,
    tillNowSelected: Boolean? = null,
    onTillNowChange: (Boolean) -> Unit = {},
    mouseWheel: Boolean = false,
    onChange: (LocalDateTime) -> Unit = {},
) {
    val model = rememberDateModel(precision, minDate, maxDate, labels, filter, tillNow)
    var inner by remember { mutableStateOf(defaultValue ?: currentLocalDateTime()) }
    var innerTillNow by remember { mutableStateOf(false) }
    val selectedTillNow = tillNow && (tillNowSelected ?: innerTillNow)
    PickerView(
        data = model.data,
        modifier = modifier,
        value = model.values(value ?: inner, selectedTillNow),
        cols = model.fields.size,
        itemHeight = itemHeight,
        itemStyle = itemStyle,
        renderLabel = model.renderer(renderLabel),
        mouseWheel = mouseWheel,
    ) { selection ->
        model.selectionDate(selection.values)?.let { next ->
            val selected = selection.values.first() == TillNowValue
            if (tillNowSelected == null) innerTillNow = selected
            if (selected != selectedTillNow) onTillNowChange(selected)
            if (value == null) inner = next
            onChange(next)
        }
    }
}

/** Popup date selector. The value is committed by the confirmation button. */
@Composable
fun DatePicker(
    value: LocalDateTime? = null,
    defaultValue: LocalDateTime? = null,
    precision: DatePrecision = DatePrecision.Day,
    minDate: LocalDateTime = DefaultBounds.first,
    maxDate: LocalDateTime = DefaultBounds.second,
    visible: Boolean? = null,
    title: String? = null,
    okText: String? = null,
    dismissText: String? = null,
    extra: String? = null,
    itemHeight: Dp = AntTheme.current.pickerItemHeight,
    wheelModifier: Modifier = Modifier,
    filter: DatePickerFilter? = null,
    renderLabel: (@Composable (DatePrecision, Int) -> Unit)? = null,
    format: (LocalDateTime) -> String = { it.date.toString() },
    onVisibleChange: (Boolean) -> Unit = {},
    onPickerChange: (LocalDateTime) -> Unit = {},
    onChange: (LocalDateTime) -> Unit = {},
    onOk: (LocalDateTime) -> Unit = {},
    onDismiss: () -> Unit = {},
    tillNow: Boolean = false,
    tillNowSelected: Boolean? = null,
    onTillNowChange: (Boolean) -> Unit = {},
    mouseWheel: Boolean = false,
    trigger: (@Composable (extra: String, open: () -> Unit) -> Unit)? = null,
) {
    val locale = AntLocale.current.datePicker
    val model = rememberDateModel(precision, minDate, maxDate, locale.labels, filter, tillNow)
    var inner by remember { mutableStateOf(defaultValue) }
    var innerTillNow by remember { mutableStateOf(false) }
    val selectedTillNow = tillNow && (tillNowSelected ?: innerTillNow)
    val committed = value ?: inner
    val now = remember { currentLocalDateTime() }
    Picker(
        data = model.data,
        value = model.values(committed ?: now, selectedTillNow),
        cols = model.fields.size,
        visible = visible,
        title = title,
        okText = okText ?: locale.okText,
        dismissText = dismissText ?: locale.dismissText,
        itemHeight = itemHeight,
        wheelModifier = wheelModifier,
        renderLabel = model.renderer(renderLabel),
        mouseWheel = mouseWheel,
        onVisibleChange = onVisibleChange,
        onPickerChange = { picked -> model.selectionDate(picked.values)?.let(onPickerChange) },
        onChange = { picked ->
            model.selectionDate(picked.values)?.let { date ->
                onOk(date)
                val selected = picked.values.first() == TillNowValue
                if (tillNowSelected == null) innerTillNow = selected
                if (selected != selectedTillNow) onTillNowChange(selected)
                if (value == null) inner = date
                onChange(date)
            }
        },
        onDismiss = onDismiss,
        trigger = trigger?.let { render ->
            { _, open ->
                val label = if (selectedTillNow) locale.labels.tillNow
                    else committed?.coerceIn(minDate, maxDate)?.let(format) ?: extra ?: locale.extra
                render(label, open)
            }
        },
    )
}

fun currentLocalDateTime(): LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())

@Composable
private fun rememberDateModel(
    precision: DatePrecision,
    minimum: LocalDateTime,
    maximum: LocalDateTime,
    labels: DateLabels,
    filter: DatePickerFilter?,
    tillNow: Boolean,
) = remember(precision, minimum, maximum, labels, filter, tillNow) {
    DateWheelModel(precision, minimum, maximum, labels, filter, tillNow)
}

private class DateWheelModel(
    precision: DatePrecision,
    private val minimum: LocalDateTime,
    private val maximum: LocalDateTime,
    private val labels: DateLabels,
    private val filter: DatePickerFilter?,
    private val tillNow: Boolean,
) {
    init {
        require(minimum <= maximum) { "Minimum date must be on or before the maximum date" }
    }

    private val usesWeeks = precision == DatePrecision.Week || precision == DatePrecision.WeekDay
    private val usesQuarters = precision == DatePrecision.Quarter
    val fields = when {
        usesWeeks -> WeekFields.takeWhile { it != precision } + precision
        usesQuarters -> QuarterFields
        else -> DateFields.takeWhile { it != precision } + precision
    }
    private val minValues = values(minimum)
    private val maxValues = values(maximum)

    val data: PickerData<Int> = DependentPickerData(preserveColumnCount = tillNow) { prefix ->
        if (prefix.firstOrNull() == TillNowValue) return@DependentPickerData emptyList()
        val index = prefix.size
        val field = fields[index]
        val natural = when (field) {
            DatePrecision.Year -> minValues[0]..maxValues[0]
            DatePrecision.Month -> 1..12
            DatePrecision.Quarter -> 1..4
            DatePrecision.Day -> 1..daysInMonth(prefix[0], prefix[1])
            DatePrecision.Week -> 1..(weekStart(prefix[0] + 1).toEpochDays() - weekStart(prefix[0]).toEpochDays()).toInt() / 7
            DatePrecision.WeekDay -> 1..7
            DatePrecision.Hour -> 0..23
            DatePrecision.Minute, DatePrecision.Second -> 0..59
        }
        val lower = if (prefix == minValues.take(index)) maxOf(minValues[index], natural.first) else natural.first
        val upper = if (prefix == maxValues.take(index)) minOf(maxValues[index], natural.last) else natural.last
        buildList {
            (lower..upper).forEach { number ->
                if (filter == null || filter.invoke(field, number, date(prefix + number))) {
                    add(PickerOption(label(field, number), number))
                }
            }
            if (index == 0 && tillNow) add(PickerOption(labels.tillNow, TillNowValue))
        }
    }

    fun values(date: LocalDateTime, selectedTillNow: Boolean = false): kotlin.collections.List<Int> {
        if (selectedTillNow) return listOf(TillNowValue)
        val clamped = date.coerceIn(minimum, maximum)
        val all = if (usesWeeks) {
            val weekday = clamped.date.dayOfWeek.isoDayNumber
            val weekYear = clamped.date.plus(4 - weekday, DateTimeUnit.DAY).year
            val weekNumber = ((clamped.date.toEpochDays() - weekStart(weekYear).toEpochDays()) / 7 + 1).toInt()
            listOf(weekYear, weekNumber, weekday)
        } else if (usesQuarters) {
            listOf(clamped.year, clamped.month.ordinal / 3 + 1)
        } else {
            listOf(clamped.year, clamped.month.ordinal + 1, clamped.day, clamped.hour, clamped.minute, clamped.second)
        }
        return all.take(fields.size)
    }

    fun selectionDate(values: kotlin.collections.List<Int>): LocalDateTime? = when {
        values.firstOrNull() == TillNowValue -> currentLocalDateTime()
        values.size == fields.size -> date(values)
        else -> null
    }

    fun renderer(render: (@Composable (DatePrecision, Int) -> Unit)?):
        (@Composable (PickerOption<Int>, Int, Int) -> Unit)? = render?.let {
            { item, _, column ->
                if (item.value == TillNowValue) Text(item.label) else render(fields[column], item.value)
            }
        }

    private fun date(values: kotlin.collections.List<Int>): LocalDateTime {
        val year = values.first()
        if (usesWeeks) {
            val week = values.getOrElse(1) { 1 }
            val day = values.getOrElse(2) { 1 }
            return LocalDateTime(weekStart(year).plus((week - 1) * 7 + day - 1, DateTimeUnit.DAY), LocalTime(0, 0))
                .coerceIn(minimum, maximum)
        }
        if (usesQuarters) {
            val current = currentLocalDateTime()
            val quarter = values.getOrElse(1) { 1 }
            val month = (quarter - 1) * 3 + current.month.ordinal % 3 + 1
            val dayInYear = minOf(current.day, daysInMonth(year, current.month.ordinal + 1))
            val day = minOf(dayInYear, daysInMonth(year, month))
            return LocalDateTime(year, month, day, 0, 0).coerceIn(minimum, maximum)
        }
        return LocalDateTime(
            year, values.getOrElse(1) { 1 }, values.getOrElse(2) { 1 },
            values.getOrElse(3) { 0 }, values.getOrElse(4) { 0 }, values.getOrElse(5) { 0 },
        ).coerceIn(minimum, maximum)
    }

    private fun label(field: DatePrecision, number: Int): String = when (field) {
        DatePrecision.Year -> "$number${labels.year}"
        DatePrecision.Month -> "$number${labels.month}"
        DatePrecision.Day -> "$number${labels.day}"
        DatePrecision.Hour -> "${number.toString().padStart(2, '0')}${labels.hour}"
        DatePrecision.Minute -> "${number.toString().padStart(2, '0')}${labels.minute}"
        DatePrecision.Second -> "${number.toString().padStart(2, '0')}${labels.second}"
        DatePrecision.Quarter, DatePrecision.Week -> "$number"
        DatePrecision.WeekDay -> "$number"
    }
}

private fun weekStart(year: Int): LocalDate {
    val januaryFourth = LocalDate(year, 1, 4)
    return januaryFourth.plus(1 - januaryFourth.dayOfWeek.isoDayNumber, DateTimeUnit.DAY)
}

private fun daysInMonth(year: Int, month: Int): Int {
    val next = if (month == 12) LocalDate(year + 1, 1, 1) else LocalDate(year, month + 1, 1)
    return next.plus(-1, DateTimeUnit.DAY).day
}
