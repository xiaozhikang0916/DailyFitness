package site.xiaozk.dailyfitness.utils

import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.time.temporal.ChronoField
import java.util.Locale
import kotlin.time.Instant
import kotlin.time.toJavaInstant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toJavaLocalDate

private fun dateFormatter(): DateTimeFormatter =
    DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
        .withLocale(Locale.getDefault())
        .withZone(ZoneId.systemDefault())

private fun dateTimeFormatter(): DateTimeFormatter =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.MEDIUM)
        .withLocale(Locale.getDefault())
        .withZone(ZoneId.systemDefault())

private fun dateWithWeekdayFormatter(): DateTimeFormatter =
    DateTimeFormatterBuilder()
        .appendLocalized(FormatStyle.MEDIUM, null)
        .appendLiteral(" ")
        .appendText(ChronoField.DAY_OF_WEEK, TextStyle.FULL)
        .toFormatter(Locale.getDefault())

actual fun formatDateMedium(date: LocalDate): String =
    dateFormatter().format(date.toJavaLocalDate())

actual fun formatDateMedium(instant: Instant): String =
    dateFormatter().format(instant.toJavaInstant())

actual fun formatDateTimeMedium(instant: Instant): String =
    dateTimeFormatter().format(instant.toJavaInstant())

actual fun formatDateMediumWithWeekday(date: LocalDate): String =
    dateWithWeekdayFormatter().format(date.toJavaLocalDate())
