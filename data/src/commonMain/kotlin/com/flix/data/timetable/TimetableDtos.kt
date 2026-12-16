package com.flix.data.timetable

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class DeparturesResponseDto(
    val rides: List<
        @Serializable(with = LenientRide::class)
        RideDto?,
    >? = null,
    @Serializable(with = LenientStation::class) val station: StationDto? = null,
)

@Serializable
internal data class RideDto(
    @Serializable(with = LenientString::class) val id: String? = null,
    @Serializable(with = LenientRideStatus::class) val status: RideStatusDto? = null,
    @Serializable(with = LenientLine::class) val line: LineDto? = null,
)

@Serializable
internal data class RideStatusDto(
    @SerialName("scheduled_timestamp") @Serializable(with = LenientString::class) val scheduledTimestamp: String? = null,
    @Serializable(with = LenientDeviation::class) val deviation: DeviationDto? = null,
)

@Serializable
internal data class DeviationDto(
    @SerialName("deviation_timestamp") @Serializable(with = LenientString::class) val deviationTimestamp: String? = null,
)

@Serializable
internal data class LineDto(
    @Serializable(with = LenientString::class) val code: String? = null,
    @Serializable(with = LenientString::class) val direction: String? = null,
)

@Serializable
internal data class StationDto(
    @Serializable(with = LenientString::class) val id: String? = null,
    @Serializable(with = LenientString::class) val name: String? = null,
    @Serializable(with = LenientString::class) val timezone: String? = null,
)
