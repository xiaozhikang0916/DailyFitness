package site.xiaozk.dailyfitness.utils

import kotlin.time.Instant
import kotlinx.datetime.LocalDate

/** Locale-aware medium date, e.g. `Sep 9, 2026` / `2026年9月9日`. */
expect fun formatDateMedium(date: LocalDate): String

/** Locale-aware medium date for an instant in the current time zone. */
expect fun formatDateMedium(instant: Instant): String

/** Locale-aware medium date-time for an instant in the current time zone. */
expect fun formatDateTimeMedium(instant: Instant): String

/** Locale-aware medium date followed by the full weekday name. */
expect fun formatDateMediumWithWeekday(date: LocalDate): String
