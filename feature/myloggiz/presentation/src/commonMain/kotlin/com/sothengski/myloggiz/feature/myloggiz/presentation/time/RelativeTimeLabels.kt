package com.sothengski.myloggiz.feature.myloggiz.presentation.time

import androidx.compose.runtime.Composable
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.edited_ago
import com.sothengski.myloggiz.core.designsystem.generated.resources.edited_just_now
import com.sothengski.myloggiz.core.designsystem.generated.resources.edited_on_weekday
import com.sothengski.myloggiz.core.designsystem.generated.resources.edited_yesterday
import com.sothengski.myloggiz.core.designsystem.generated.resources.month_apr
import com.sothengski.myloggiz.core.designsystem.generated.resources.month_aug
import com.sothengski.myloggiz.core.designsystem.generated.resources.month_dec
import com.sothengski.myloggiz.core.designsystem.generated.resources.month_feb
import com.sothengski.myloggiz.core.designsystem.generated.resources.month_jan
import com.sothengski.myloggiz.core.designsystem.generated.resources.month_jul
import com.sothengski.myloggiz.core.designsystem.generated.resources.month_jun
import com.sothengski.myloggiz.core.designsystem.generated.resources.month_mar
import com.sothengski.myloggiz.core.designsystem.generated.resources.month_may
import com.sothengski.myloggiz.core.designsystem.generated.resources.month_nov
import com.sothengski.myloggiz.core.designsystem.generated.resources.month_oct
import com.sothengski.myloggiz.core.designsystem.generated.resources.month_sep
import com.sothengski.myloggiz.core.designsystem.generated.resources.time_date
import com.sothengski.myloggiz.core.designsystem.generated.resources.time_hours_ago
import com.sothengski.myloggiz.core.designsystem.generated.resources.time_just_now
import com.sothengski.myloggiz.core.designsystem.generated.resources.time_minutes_ago
import com.sothengski.myloggiz.core.designsystem.generated.resources.time_yesterday
import com.sothengski.myloggiz.core.designsystem.generated.resources.weekday_friday
import com.sothengski.myloggiz.core.designsystem.generated.resources.weekday_monday
import com.sothengski.myloggiz.core.designsystem.generated.resources.weekday_saturday
import com.sothengski.myloggiz.core.designsystem.generated.resources.weekday_sunday
import com.sothengski.myloggiz.core.designsystem.generated.resources.weekday_thursday
import com.sothengski.myloggiz.core.designsystem.generated.resources.weekday_tuesday
import com.sothengski.myloggiz.core.designsystem.generated.resources.weekday_wednesday
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.Month
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** The short form on note cards and pinned tiles: "Just now", "12 min ago", "Tuesday", "Nov 2". */
@Composable
fun RelativeTime.listLabel(): String = when (this) {
    RelativeTime.JustNow -> stringResource(Res.string.time_just_now)
    is RelativeTime.Minutes -> stringResource(Res.string.time_minutes_ago, minutes)
    is RelativeTime.Hours -> stringResource(Res.string.time_hours_ago, hours)
    RelativeTime.Yesterday -> stringResource(Res.string.time_yesterday)
    is RelativeTime.Weekday -> stringResource(day.nameResource)
    is RelativeTime.Date -> stringResource(Res.string.time_date, stringResource(month.shortNameResource), day)
}

/**
 * The NoteMeta form (prototype `editedLabel()`): "Edited just now", "Edited
 * yesterday", "Edited on Tuesday", otherwise "Edited " + the list label.
 */
@Composable
fun RelativeTime.editedLabel(): String = when (this) {
    RelativeTime.JustNow -> stringResource(Res.string.edited_just_now)
    RelativeTime.Yesterday -> stringResource(Res.string.edited_yesterday)
    is RelativeTime.Weekday -> stringResource(Res.string.edited_on_weekday, stringResource(day.nameResource))
    else -> stringResource(Res.string.edited_ago, listLabel())
}

private val DayOfWeek.nameResource: StringResource
    get() = when (this) {
        DayOfWeek.MONDAY -> Res.string.weekday_monday
        DayOfWeek.TUESDAY -> Res.string.weekday_tuesday
        DayOfWeek.WEDNESDAY -> Res.string.weekday_wednesday
        DayOfWeek.THURSDAY -> Res.string.weekday_thursday
        DayOfWeek.FRIDAY -> Res.string.weekday_friday
        DayOfWeek.SATURDAY -> Res.string.weekday_saturday
        DayOfWeek.SUNDAY -> Res.string.weekday_sunday
    }

private val Month.shortNameResource: StringResource
    get() = when (this) {
        Month.JANUARY -> Res.string.month_jan
        Month.FEBRUARY -> Res.string.month_feb
        Month.MARCH -> Res.string.month_mar
        Month.APRIL -> Res.string.month_apr
        Month.MAY -> Res.string.month_may
        Month.JUNE -> Res.string.month_jun
        Month.JULY -> Res.string.month_jul
        Month.AUGUST -> Res.string.month_aug
        Month.SEPTEMBER -> Res.string.month_sep
        Month.OCTOBER -> Res.string.month_oct
        Month.NOVEMBER -> Res.string.month_nov
        Month.DECEMBER -> Res.string.month_dec
    }
