package io.github.fugeekies.timeflies.desktop.screenshots

import io.github.fugeekies.timeflies.domain.model.AppLanguage
import io.github.fugeekies.timeflies.domain.model.DisplayStyle
import io.github.fugeekies.timeflies.domain.model.PersonalEvent
import kotlinx.datetime.LocalDate
import java.io.File

/**
 * Phone screenshots of the Play Store listing (docs/play-store.md): the same real screens as the presentation page,
 * in each language of the interface and in the 9:16 format Google asks for (1080 x 1920).
 *
 * `./gradlew :desktopApp:playScreenshots` writes them to src/desktopApp/build/play-store/<language>/, out of Git.
 */
fun main(args: Array<String>) {
    val phone = Frame(432, 768, 2.5f)
    for (texts in LISTING_TEXTS) {
        val output = File(args.single()).resolve(texts.language.tag).apply { mkdirs() }
        session(output, phone, DisplayStyle.POLAROID, language = texts.language) {
            capture("1-today.png")
            tap(texts.event, substring = true)
            tap(texts.addAge)
            tap(texts.ok)
            capture("2-how-old.png")
            tap(texts.equivalences)
            capture("3-equivalences.png")
        }
        val wedding = PersonalEvent("sample", texts.wedding, LocalDate(2016, 12, 5))
        session(output, phone, DisplayStyle.POLAROID, listOf(wedding), texts.language) { capture("4-my-events.png") }
        session(output, phone, DisplayStyle.VHS, language = texts.language) { capture("5-vhs.png") }
        session(output, phone, DisplayStyle.EPHEMERIS, language = texts.language) { capture("6-calendar.png") }
        session(output, phone, DisplayStyle.ALBUM, language = texts.language) { capture("7-album.png") }
    }
}

/** What [main] taps, as written on the screens in [language], and the sample personal event. */
private class ListingTexts(
    val language: AppLanguage,
    val event: String,
    val addAge: String,
    val ok: String,
    val equivalences: String,
    val wedding: String,
)

private val LISTING_TEXTS = listOf(
    ListingTexts(AppLanguage.FRENCH, "Harry Potter à l'école", "Ajouter un âge", "OK", "Équivalences", "Notre mariage"),
    ListingTexts(AppLanguage.ENGLISH, "Harry Potter and the Philosopher", "Add an age", "OK", "Equivalences", "Our wedding"),
    ListingTexts(AppLanguage.GERMAN, "Harry Potter und der Stein", "Alter hinzufügen", "OK", "Entsprechungen", "Unsere Hochzeit"),
    ListingTexts(AppLanguage.ITALIAN, "Harry Potter e la pietra", "Aggiungi un'età", "OK", "Equivalenze", "Il nostro matrimonio"),
    ListingTexts(AppLanguage.SPANISH, "Harry Potter y la piedra", "Añadir una edad", "Aceptar", "Equivalencias", "Nuestra boda"),
)
