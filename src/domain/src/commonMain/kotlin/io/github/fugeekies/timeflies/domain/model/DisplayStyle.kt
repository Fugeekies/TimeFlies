package io.github.fugeekies.timeflies.domain.model

/**
 * The display style of the whole app and of the widget (docs/design/design-system.md, § 1), chosen in Settings ›
 * Affichage. Polaroïd by default; VHS since milestone 14 (decision of 17/11/2026), Éphéméride since milestone 15,
 * Album since milestone 20 (decision of 27/12/2026).
 *
 * @property id the value written in `settings.json`, readable by hand.
 */
enum class DisplayStyle(val id: String) {
    POLAROID("polaroid"),
    VHS("vhs"),
    EPHEMERIS("ephemeride"),
    ALBUM("album");

    companion object {
        /** The style of [id], or null for an unknown value (a file edited by hand, or written by a newer version). */
        fun of(id: String): DisplayStyle? = entries.firstOrNull { it.id == id }
    }
}
