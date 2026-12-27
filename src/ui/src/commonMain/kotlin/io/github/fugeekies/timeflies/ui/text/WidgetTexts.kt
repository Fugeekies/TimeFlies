package io.github.fugeekies.timeflies.ui.text

import io.github.fugeekies.timeflies.domain.model.Anniversary
import io.github.fugeekies.timeflies.domain.model.DailyShock
import io.github.fugeekies.timeflies.domain.model.SpecialDay
import io.github.fugeekies.timeflies.domain.rules.WidgetSheets
import io.github.fugeekies.timeflies.ui.resources.Res
import io.github.fugeekies.timeflies.ui.resources.kind_and_year
import io.github.fugeekies.timeflies.ui.resources.nothing_soon
import io.github.fugeekies.timeflies.ui.resources.widget_compact
import io.github.fugeekies.timeflies.ui.resources.widget_next
import io.github.fugeekies.timeflies.ui.resources.widget_open_app
import io.github.fugeekies.timeflies.ui.resources.years_count
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString

/**
 * One sheet of the Android widget (docs/UISpec/AndroidWidget.template.md, "Contenu").
 *
 * @property eyebrow "LUNDI 2 NOVEMBRE", the date of today.
 * @property years "15 ans", written by hand on the little Polaroïd.
 * @property detail "Sortie au cinéma · 2011".
 * @property userAge "Tu avais 20 ans.", or null without the birth month and year.
 * @property eventYear year of the event, for the decade colour of the frame.
 * @property compact the next two anniversaries of the day in one line each (4 × 3 and larger).
 */
data class WidgetSheet(
    val eyebrow: String,
    val years: String,
    val title: String,
    val detail: String,
    val userAge: String?,
    val eventYear: Int,
    val compact: List<String>,
)

/**
 * Everything the widget shows, computed once per update so the "next" button needs no new computation.
 *
 * @property sheets today's anniversaries, which the "next" button goes through ([WidgetSheets.of]); empty with a [message].
 * @property message "Ouvre TimeFlies pour commencer." before the first launch, or "Rien aujourd'hui. Profite, tu ne
 *   vieillis pas." when no anniversary is today: the widget never shows the next days (issue #51).
 * @property nextLabel spoken name of the "next" button.
 */
data class WidgetContent(val sheets: List<WidgetSheet>, val message: String?, val nextLabel: String, val specialDay: String? = null)

/** Texts of the Android widget, read outside of Compose: Glance has no access to the Compose resources. */
object WidgetTexts {
    suspend fun of(shock: DailyShock, onboardingDone: Boolean): WidgetContent {
        val nextLabel = getString(Res.string.widget_next)
        val specialDay = specialDayText(shock.specialDays)
        if (!onboardingDone) return WidgetContent(emptyList(), getString(Res.string.widget_open_app), nextLabel, specialDay)
        val sheets = WidgetSheets.of(shock)
        if (sheets.isEmpty()) return WidgetContent(emptyList(), getString(Res.string.nothing_soon), nextLabel, specialDay)
        val eyebrow = loadDateTexts().dayAndMonth(shock.today).uppercase()
        return WidgetContent(
            sheets = sheets.mapIndexed { index, anniversary ->
                WidgetSheet(
                    eyebrow = eyebrow,
                    years = years(anniversary),
                    title = anniversary.event.shownTitle,
                    detail = getString(Res.string.kind_and_year, getString(kindResource(anniversary.event.kind)), anniversary.eventDate.year),
                    userAge = ShockMessages.userAge(anniversary.userAge),
                    eventYear = anniversary.eventDate.year,
                    compact = WidgetSheets.following(shock, index).map { compact(it) },
                )
            },
            message = null,
            nextLabel = nextLabel,
            specialDay = specialDay,
        )
    }

    private suspend fun specialDayText(specialDays: List<SpecialDay>): String? =
        if (specialDays.isEmpty()) null else SpecialDayTexts.nameOutsideCompose(specialDays.first())

    private suspend fun years(anniversary: Anniversary) = getPluralString(Res.plurals.years_count, anniversary.years, anniversary.years)

    /** "20 ans · Matrix". */
    private suspend fun compact(anniversary: Anniversary): String =
        getString(Res.string.widget_compact, years(anniversary), anniversary.event.shownTitle)
}
