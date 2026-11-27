package com.sothengski.myloggiz.feature.myloggiz.presentation.time

import androidx.compose.runtime.Immutable
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/**
 * How long ago a note was edited, in the Pocket time format (NoteCard README:
 * "Just now", "12 min ago", "3 h ago", "Yesterday", weekday within a week,
 * then "Nov 2"). Turn it into text with `listLabel()` or `editedLabel()`.
 */
@Immutable
sealed interface RelativeTime {
    data object JustNow : RelativeTime
    data class Minutes(val minutes: Int) : RelativeTime
    data class Hours(val hours: Int) : RelativeTime
    data object Yesterday : RelativeTime
    data class Weekday(val day: DayOfWeek) : RelativeTime
    data class Date(val month: Month, val day: Int) : RelativeTime

    companion object {
        /**
         * Port of the prototype's `ago()`: minutes are rounded to the nearest
         * whole minute; "Yesterday" means 24 to 48 hours ago (by hours, not by
         * calendar day); within a week the weekday is shown, after that the
         * month and day, with no year. A time in the future (a clock that moved
         * back) reads "Just now". Weekdays and dates use [zone].
         */
        fun between(then: Instant, now: Instant, zone: TimeZone): RelativeTime {
            val elapsedMillis = (now - then).inWholeMilliseconds
            val minutes = (elapsedMillis + HALF_MINUTE_MILLIS).floorDiv(MINUTE_MILLIS)
            if (minutes < 1) return JustNow
            if (minutes < 60) return Minutes(minutes.toInt())
            val hours = minutes / 60
            if (hours < 24) return Hours(hours.toInt())
            if (hours < 48) return Yesterday
            val date = then.toLocalDateTime(zone).date
            if (hours < 24 * 7) return Weekday(date.dayOfWeek)
            return Date(date.month, date.day)
        }

        private const val MINUTE_MILLIS = 60_000L
        private const val HALF_MINUTE_MILLIS = 30_000L
    }
}
