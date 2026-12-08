package site.xiaozk.dailyfitness.utils

import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterMediumStyle
import platform.Foundation.NSDateFormatterNoStyle
import platform.Foundation.NSDateFormatterShortStyle

private fun instantToDate(instant: Instant): NSDate =
    NSDate(timeIntervalSinceReferenceDate = instant.toEpochMilliseconds() / 1000.0 - 978307200.0)

private fun dateToDate(date: LocalDate): NSDate =
    instantToDate(date.atStartOfDayIn(TimeZone.currentSystemDefault()))

private fun dateFormatter(): NSDateFormatter = NSDateFormatter().apply {
    dateStyle = NSDateFormatterMediumStyle
    timeStyle = NSDateFormatterNoStyle
}

actual fun formatDateMedium(date: LocalDate): String =
    dateFormatter().stringFromDate(dateToDate(date))

actual fun formatDateMedium(instant: Instant): String =
    dateFormatter().stringFromDate(instantToDate(instant))

actual fun formatDateTimeMedium(instant: Instant): String =
    NSDateFormatter().apply {
            dateStyle = NSDateFormatterMediumStyle
        timeStyle = NSDateFormatterShortStyle
    }.stringFromDate(instantToDate(instant))

actual fun formatDateMediumWithWeekday(date: LocalDate): String =
    NSDateFormatter().apply {
            dateFormat = "EEEE, MMM d, yyyy"
    }.stringFromDate(dateToDate(date))
