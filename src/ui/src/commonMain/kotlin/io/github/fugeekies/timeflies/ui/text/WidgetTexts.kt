package io.github.fugeekies.timeflies.ui.text

import io.github.fugeekies.timeflies.domain.model.Anniversary
import io.github.fugeekies.timeflies.domain.model.DailyShock
import io.github.fugeekies.timeflies.domain.model.EventType
import io.github.fugeekies.timeflies.domain.model.SpecialDay
import io.github.fugeekies.timeflies.domain.rules.WidgetSheets
import io.github.fugeekies.timeflies.ui.resources.Res
import io.github.fugeekies.timeflies.ui.resources.kind_and_year
import io.github.fugeekies.timeflies.ui.resources.nothing_soon
import io.github.fugeekies.timeflies.ui.resources.widget_compact
import io.github.fugeekies.timeflies.ui.resources.widget_next
import io.github.fugeekies.timeflies.ui.resources.widget_open_app
import io.github.fugeekies.timeflies.ui.resources.years_count
import io.github.fugeekies.timeflies.ui.resources.years_unit
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString

/**
 * One sheet of the Android widget (docs/design/screens/android-widget.md, "Contenu").
 *
 * @property eyebrow "LUNDI 2 NOVEMBRE", the date of today.
 * @property years "15 ans", on the VHS label and the calendar page, and what screen readers say.
 * @property detail "Sortie au cinéma · 2011".
 * @property userAge "Tu avais 20 ans.", or null without the birth month and year.
 * @property number "15", and [unit] "ans", smaller: the years written on the photo of the little Polaroïd.
 * @property type type of the event, for that photo.
 * @property compact the next two anniversaries of the day in one line each (4 × 3 and larger).
 */
data class WidgetSheet(
    val eyebrow: String,
    val years: String,
    val title: String,
    val detail: String,
    val userAge: String?,
    val number: String,
    val unit: String,
    val type: EventType,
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
                    number = anniversary.years.toString(),
                    unit = getPluralString(Res.plurals.years_unit, anniversary.years),
                    type = anniversary.event.type,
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
