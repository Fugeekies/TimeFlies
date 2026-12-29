package io.github.fugeekies.timeflies.domain.model

/**
 * Theme an event belongs to. Drives the theme filters of the Equivalences screen and the first folder of the event
 * base (assets/events/<family>/…, docs/domain/events-data.md).
 *
 * @property id the folder name: "series", "cinema", "games-tech"…
 */
enum class Family(val id: String) {
    SERIES_TV("series"),
    CINEMA("cinema"),
    MUSIC("music"),
    BOOKS("books"),
    SPORT("sport"),
    GAMES_TECH("games-tech"),
    HISTORY("history"),

    /**
     * The user's own events, added in Settings (decision of 19/11/2026): never in the base, not a theme of the filters,
     * no equivalence.
     */
    PERSONAL("personal"),
    ;

    companion object {
        /** The themes of the base: those of the filters of Equivalences, "Quel âge ?" and the first launch. */
        val THEMES: List<Family> = entries.filter { it != PERSONAL }

        fun fromId(id: String): Family? = entries.firstOrNull { it.id == id }
    }
}
