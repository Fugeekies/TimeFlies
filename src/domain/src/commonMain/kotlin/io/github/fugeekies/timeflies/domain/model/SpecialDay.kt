package io.github.fugeekies.timeflies.domain.model

/** A recurring international observance shown on its month and day. */
enum class SpecialDay(val monthDay: MonthDay) {
    INTERNATIONAL_WOMENS_DAY(MonthDay(3, 8)),
}
