package com.flix.model.timetable

import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

class Timetable private constructor(
    val station: Station,
    val departures: ImmutableList<Departure>,
) {
    override fun equals(other: Any?): Boolean =
        this === other || (other is Timetable && station == other.station && departures == other.departures)

    override fun hashCode(): Int = 31 * station.hashCode() + departures.hashCode()

    override fun toString(): String = "Timetable(station=$station, departures=$departures)"

    companion object {
        fun of(
            station: Station,
            departures: List<Departure>,
        ): Timetable {
            val unique = partition(departures).first
            val ordered = unique.sortedWith(compareBy(nullsLast()) { it.times?.departsAt(station.timeZone) })
            return Timetable(station = station, departures = ordered.toImmutableList())
        }

        fun duplicatesIn(departures: List<Departure>): List<Departure> = partition(departures).second

        private fun partition(departures: List<Departure>): Pair<List<Departure>, List<Departure>> {
            val seen = mutableSetOf<DepartureId>()
            return departures.partition { departure ->
                departure.id?.let(seen::add) ?: true
            }
        }
    }
}
