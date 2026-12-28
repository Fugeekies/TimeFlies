package io.github.fugeekies.timeflies.domain.rules

import io.github.fugeekies.timeflies.domain.model.Event
import io.github.fugeekies.timeflies.domain.model.Region
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlin.math.abs

/** Pairing rules of the equivalences (docs/domain/events-data.md, "Règles d'appariement des équivalences"). */
object Equivalences {
    /** A candidate must be less than this many years from the target date (decision of 13/11/2026). */
    const val TOLERANCE_YEARS = 2

    /**
     * The target date for an event of [eventDate] in the life of the person born on [fromBirth]: the day the person
     * born on [toBirth] had the same age, `eventDate + (toBirth − fromBirth)`, to the day.
     */
    fun targetDate(eventDate: LocalDate, fromBirth: LocalDate, toBirth: LocalDate): LocalDate =
        eventDate.plus(fromBirth.daysUntil(toBirth), DateTimeUnit.DAY)

    /** An event counts from 1 year old (decision of 13/11/2026): younger ones are neither paired nor shown. */
    fun isOldEnough(date: LocalDate, today: LocalDate): Boolean = date <= latestOldEnough(today)

    /** The most recent date an event may have on [today] to be shown: a year ago, to the day. */
    fun latestOldEnough(today: LocalDate): LocalDate = today.minus(1, DateTimeUnit.YEAR)

    /** The start of the date ranges that mean "since the beginning". */
    val EARLIEST: LocalDate = LocalDate(1, 1, 1)

    /** First and last dates a candidate may have around [target]. */
    fun window(target: LocalDate): ClosedRange<LocalDate> =
        target.minus(TOLERANCE_YEARS, DateTimeUnit.YEAR)..target.plus(TOLERANCE_YEARS, DateTimeUnit.YEAR)

    /**
     * The equivalent of [event] among [candidates] (same type, any order) for [target]: within the tolerance, the
     * closest to the target, then the highest importance, never the event itself nor an event less than a year old.
     * Null when the target is in the future or when no candidate fits. Ties left after that go to the earliest date,
     * then the smallest id, so the result never depends on the order of [candidates].
     */
    fun bestMatch(event: Event, target: LocalDate, candidates: List<Event>, region: Region, today: LocalDate): Event? {
        if (target > today) return null
        val window = window(target)
        return candidates
            .asSequence()
            .filter { it.id != event.id && it.type == event.type }
            .filter { it.dateFor(region) in window && isOldEnough(it.dateFor(region), today) }
            .minWithOrNull(ranking(target, region))
    }

    /**
     * The equivalent of [event] among [sortedCandidates], sorted by regional date. Checks only the nearest date
     * groups, stopping once a farther candidate cannot outrank the best match found so far.
     */
    fun bestMatchSorted(
        event: Event,
        target: LocalDate,
        sortedCandidates: List<Event>,
        region: Region,
        today: LocalDate,
    ): Event? {
        if (target > today) return null
        val window = window(target)
        val start = lowerBound(sortedCandidates, window.start, region)
        val end = upperBound(sortedCandidates, window.endInclusive, region)
        var left = lowerBound(sortedCandidates, target, region) - 1
        var right = left + 1
        var best: Event? = null
        var bestDistance = Int.MAX_VALUE
        val ranking = ranking(target, region)

        while (left >= start || right < end) {
            val leftDate = sortedCandidates.getOrNull(left)?.dateFor(region)
            val rightDate = sortedCandidates.getOrNull(right)?.dateFor(region)
            val leftDistance = leftDate?.let { abs(it.daysUntil(target)) } ?: Int.MAX_VALUE
            val rightDistance = rightDate?.let { abs(it.daysUntil(target)) } ?: Int.MAX_VALUE
            val nextDistance = minOf(leftDistance, rightDistance)
            if (nextDistance > bestDistance) break

            if (leftDistance == nextDistance) {
                while (left >= start && sortedCandidates[left].dateFor(region) == leftDate) {
                    val candidate = sortedCandidates[left--]
                    if (candidate.id != event.id && candidate.type == event.type &&
                        isOldEnough(candidate.dateFor(region), today) &&
                        (best == null || ranking.compare(candidate, best) < 0)
                    ) {
                        best = candidate
                        bestDistance = nextDistance
                    }
                }
            }
            if (rightDistance == nextDistance) {
                while (right < end && sortedCandidates[right].dateFor(region) == rightDate) {
                    val candidate = sortedCandidates[right++]
                    if (candidate.id != event.id && candidate.type == event.type &&
                        isOldEnough(candidate.dateFor(region), today) &&
                        (best == null || ranking.compare(candidate, best) < 0)
                    ) {
                        best = candidate
                        bestDistance = nextDistance
                    }
                }
            }
        }
        return best
    }

    /** Order of the candidates for [target]: the closest first, then the highest importance, the earliest date, the smallest id. */
    fun ranking(target: LocalDate, region: Region): Comparator<Event> =
        compareBy<Event> { abs(it.dateFor(region).daysUntil(target)) }
            .thenByDescending { it.importance }
            .thenBy { it.dateFor(region) }
            .thenBy { it.id }

    private fun lowerBound(sorted: List<Event>, date: LocalDate, region: Region): Int {
        var low = 0
        var high = sorted.size
        while (low < high) {
            val mid = (low + high) ushr 1
            if (sorted[mid].dateFor(region) < date) low = mid + 1 else high = mid
        }
        return low
    }

    private fun upperBound(sorted: List<Event>, date: LocalDate, region: Region): Int {
        var low = 0
        var high = sorted.size
        while (low < high) {
            val mid = (low + high) ushr 1
            if (sorted[mid].dateFor(region) <= date) low = mid + 1 else high = mid
        }
        return low
    }
}
