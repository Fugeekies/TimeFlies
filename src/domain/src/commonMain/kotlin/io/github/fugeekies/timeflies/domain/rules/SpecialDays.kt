package io.github.fugeekies.timeflies.domain.rules

import io.github.fugeekies.timeflies.domain.model.MonthDay
import io.github.fugeekies.timeflies.domain.model.SpecialDay
import kotlinx.datetime.LocalDate

/** International observances shown in the Today screen and platform surfaces. */
object SpecialDays {
    fun on(day: LocalDate): List<SpecialDay> =
        SpecialDay.entries.filter { it.monthDay == MonthDay.of(day) }
}
