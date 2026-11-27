package com.sothengski.myloggiz.feature.myloggiz.presentation.time

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class RelativeTimeTest {

    private val utc = TimeZone.UTC

    /** Thursday 26 Nov 2026, 15:00 UTC. */
    private val now = LocalDateTime(2026, 11, 26, 15, 0).toInstant(utc)

    private fun ago(elapsed: Duration, zone: TimeZone = utc, at: Instant = now) =
        RelativeTime.between(then = at - elapsed, now = at, zone = zone)

    @Test
    fun `under half a minute and the future read just now`() {
        assertThat(ago(Duration.ZERO)).isEqualTo(RelativeTime.JustNow)
        assertThat(ago(29_999.milliseconds)).isEqualTo(RelativeTime.JustNow)
        assertThat(ago(-5.days)).isEqualTo(RelativeTime.JustNow)
    }

    @Test
    fun `minutes round to the nearest whole minute as in the prototype`() {
        assertThat(ago(30.seconds)).isEqualTo(RelativeTime.Minutes(1))
        assertThat(ago(12.minutes + 29.seconds)).isEqualTo(RelativeTime.Minutes(12))
        assertThat(ago(12.minutes + 30.seconds)).isEqualTo(RelativeTime.Minutes(13))
        assertThat(ago(59.minutes + 29.seconds)).isEqualTo(RelativeTime.Minutes(59))
    }

    @Test
    fun `the minute rounding carries into hours`() {
        assertThat(ago(59.minutes + 30.seconds)).isEqualTo(RelativeTime.Hours(1))
        assertThat(ago(3.hours + 59.minutes)).isEqualTo(RelativeTime.Hours(3))
        assertThat(ago(23.hours + 59.minutes)).isEqualTo(RelativeTime.Hours(23))
    }

    @Test
    fun `yesterday means 24 to 48 hours ago by the clock not the calendar`() {
        assertThat(ago(24.hours)).isEqualTo(RelativeTime.Yesterday)
        assertThat(ago(47.hours + 59.minutes)).isEqualTo(RelativeTime.Yesterday)
        // 16 h ago is the previous calendar day at 23:00 but still reads in hours.
        assertThat(ago(16.hours)).isEqualTo(RelativeTime.Hours(16))
    }

    @Test
    fun `within a week the weekday of the edit is shown`() {
        assertThat(ago(48.hours)).isEqualTo(RelativeTime.Weekday(DayOfWeek.TUESDAY))
        assertThat(ago(6.days + 23.hours)).isEqualTo(RelativeTime.Weekday(DayOfWeek.THURSDAY))
    }

    @Test
    fun `a week or more shows the month and day without a year`() {
        assertThat(ago(7.days)).isEqualTo(RelativeTime.Date(Month.NOVEMBER, 19))
        assertThat(ago(400.days)).isEqualTo(RelativeTime.Date(Month.OCTOBER, 22))
    }

    @Test
    fun `the weekday and date follow the time zone`() {
        // 3 days before 02:00 UTC Monday 23 Nov is Friday 23:00 in New York.
        val mondayEarlyUtc = LocalDateTime(2026, 11, 23, 2, 0).toInstant(utc)
        val newYork = TimeZone.of("America/New_York")
        assertThat(ago(3.days, utc, mondayEarlyUtc)).isEqualTo(RelativeTime.Weekday(DayOfWeek.FRIDAY))
        assertThat(ago(3.days, newYork, mondayEarlyUtc)).isEqualTo(RelativeTime.Weekday(DayOfWeek.THURSDAY))
        val kolkata = TimeZone.of("Asia/Kolkata")
        assertThat(ago(10.days, kolkata, LocalDateTime(2026, 1, 10, 20, 0).toInstant(utc)))
            .isEqualTo(RelativeTime.Date(Month.JANUARY, 1))
    }

    @Test
    fun `a daylight saving change does not shift the weekday`() {
        // US clocks went back on Sunday 1 Nov 2026; an edit at noon that Sunday.
        val newYork = TimeZone.of("America/New_York")
        val sundayNoon = LocalDateTime(2026, 11, 1, 12, 0).toInstant(newYork)
        val later = sundayNoon + 3.days
        assertThat(RelativeTime.between(sundayNoon, later, newYork)).isEqualTo(RelativeTime.Weekday(DayOfWeek.SUNDAY))
    }

    @Test
    fun `dates across new year show the old month and day`() {
        val newYear = LocalDateTime(2027, 1, 5, 9, 0).toInstant(utc)
        assertThat(ago(10.days, at = newYear)).isEqualTo(RelativeTime.Date(Month.DECEMBER, 26))
    }
}
