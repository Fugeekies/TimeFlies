package io.github.fugeekies.timeflies.domain.rules

import io.github.fugeekies.timeflies.domain.model.Anniversary
import io.github.fugeekies.timeflies.domain.model.DailyShock

/**
 * What the Android widget goes through (docs/UISpec/AndroidWidget.template.md, "Interaction"): only today's
 * anniversaries (issue #51); the "next" button shows the following one, in the usual order, then comes back to the first.
 */
object WidgetSheets {
    /**
     * Today's anniversaries, in display order: the main one, then "Aussi aujourd'hui". Empty when there is none
     * today, even if one comes in the next days.
     */
    fun of(shock: DailyShock): List<Anniversary> {
        val main = shock.main ?: return emptyList()
        if (shock.mainInDays != 0) return emptyList()
        return listOf(main) + shock.alsoToday
    }

    /** The [count] anniversaries of the day after sheet [index] (4 × 3 and larger), so the compact lines follow the "next" button. */
    fun following(shock: DailyShock, index: Int, count: Int = 2): List<Anniversary> {
        val sheets = of(shock)
        if (sheets.isEmpty()) return emptyList()
        return sheets.drop(index.coerceIn(sheets.indices) + 1).take(count)
    }

    /** The sheet after [index], back to the first after the last. */
    fun next(index: Int, size: Int): Int = if (size <= 1) 0 else (index + 1).mod(size)
}
