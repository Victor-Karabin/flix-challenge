package com.flix.data.timetable

import co.touchlab.kermit.Logger
import com.flix.boundary.timetable.StationConfig
import com.flix.model.timetable.Departure
import com.flix.model.timetable.DepartureId
import com.flix.model.timetable.DepartureTimes
import com.flix.model.timetable.Direction
import com.flix.model.timetable.LineCode
import com.flix.model.timetable.Station
import com.flix.model.timetable.StationId
import com.flix.model.timetable.Timetable
import com.flix.model.timetable.TimetableFailure
import com.flix.model.timetable.TimetableResult
import kotlinx.datetime.TimeZone
import kotlinx.serialization.json.Json
import kotlin.time.Instant

internal class TimetableMapper(
    private val stationConfig: StationConfig,
    private val json: Json,
    private val logger: Logger,
) {
    fun map(
        body: String,
        requested: StationId,
    ): TimetableResult {
        val response = decodeResponse(body)
        val rides = response?.rides

        if (response != null && rides == null) {
            logger.e { "Departures response has no rides array" }
        }
        if (response == null || rides == null) {
            return TimetableResult.Failure(TimetableFailure.UnexpectedData)
        }

        val departures = departuresOf(rides)
        val station = station(dto = response.station, requested = requested)
        val timetable = Timetable.of(station = station, departures = departures)

        logDroppedAndMissing(departures = departures, timetable = timetable)

        return TimetableResult.Success(timetable)
    }

    private fun decodeResponse(body: String): DeparturesResponseDto? = try {
        json.decodeFromString(deserializer = DeparturesResponseDto.serializer(), string = body)
    } catch (error: IllegalArgumentException) {
        logger.e { "Departures response could not be decoded: ${error::class.simpleName}" }
        null
    }

    private fun departuresOf(rides: List<RideDto?>): List<Departure> {
        var undecodable = 0
        var blank = 0

        val departures = rides.mapNotNull { ride ->
            val departure = ride?.toDeparture()
            when {
                ride == null -> undecodable++
                departure?.isBlank == true -> blank++
            }
            departure?.takeUnless { it.isBlank }
        }

        if (undecodable > 0 || blank > 0) {
            logger.w { "Rides dropped: undecodable=$undecodable, blank=$blank" }
        }

        return departures
    }

    private fun RideDto.toDeparture(): Departure = Departure(
        id = id
            .nonBlank()
            ?.let(::DepartureId),
        lineCode = line
            ?.code
            .nonBlank()
            ?.let(::LineCode),
        direction = line
            ?.direction
            .nonBlank()
            ?.let(::Direction),
        times = status?.toDepartureTimes(),
    )

    private fun RideStatusDto.toDepartureTimes(): DepartureTimes? {
        val scheduledAt = scheduledTimestamp
            .nonBlank()
            ?.let { instantOrNull(text = it, field = "Scheduled timestamp") }
        val estimatedAt = deviation
            ?.deviationTimestamp
            .nonBlank()
            ?.let { instantOrNull(text = it, field = "Deviation timestamp") }

        if (scheduledAt == null && estimatedAt != null) {
            logger.d { "Deviation timestamp dropped: no scheduled timestamp" }
        }

        return scheduledAt?.let { DepartureTimes(scheduledAt = it, estimatedAt = estimatedAt) }
    }

    private fun instantOrNull(
        text: String,
        field: String,
    ): Instant? = try {
        Instant.parse(text)
    } catch (error: IllegalArgumentException) {
        logger.d { "$field could not be parsed: ${error::class.simpleName}" }
        null
    }

    private fun station(
        dto: StationDto?,
        requested: StationId,
    ): Station {
        val responseId = dto?.id
        val isOtherStation = responseId != null && responseId != requested.value
        if (isOtherStation) {
            logger.w { "Response station $responseId differs from requested ${requested.value}" }
        }
        val timeZone = if (isOtherStation) stationConfig.defaultTimeZone else timeZoneOf(dto?.timezone)
        return Station(id = requested, name = dto?.name, timeZone = timeZone)
    }

    private fun timeZoneOf(raw: String?): TimeZone {
        val zone = raw
            .nonBlank()
            ?.let { id ->
                try {
                    TimeZone.of(id)
                } catch (error: IllegalArgumentException) {
                    logger.d { "Time zone could not be read: ${error::class.simpleName}" }
                    null
                }
            }
        if (zone == null) {
            logger.w { "Station time zone '$raw' is missing or unknown; using ${stationConfig.defaultTimeZone.id}" }
        }
        return zone ?: stationConfig.defaultTimeZone
    }

    private fun logDroppedAndMissing(
        departures: List<Departure>,
        timetable: Timetable,
    ) {
        val duplicates = Timetable.duplicatesIn(departures)
        if (duplicates.isNotEmpty()) {
            val ids = duplicates.mapNotNull { it.id?.value }
            logger.w { "Duplicate rides dropped: ids=$ids" }
        }

        val shown = timetable.departures
        val lineCode = shown.count { it.lineCode == null }
        val direction = shown.count { it.direction == null }
        val time = shown.count { it.times == null }
        if (lineCode + direction + time > 0) {
            logger.w { "Rides with missing fields: lineCode=$lineCode, direction=$direction, time=$time" }
        }
    }
}

private fun String?.nonBlank(): String? = this?.takeIf { it.isNotBlank() }

internal fun timetableJson(): Json = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    coerceInputValues = true
}
