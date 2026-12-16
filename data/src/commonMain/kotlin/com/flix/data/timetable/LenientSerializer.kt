package com.flix.data.timetable

import com.flix.common.Logging
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

internal abstract class LenientSerializer<T : Any>(private val delegate: KSerializer<T>) : KSerializer<T?> {
    private val logger = Logging.logger("Timetable")

    override val descriptor: SerialDescriptor = delegate.nullable.descriptor

    override fun deserialize(decoder: Decoder): T? {
        val json = decoder as? JsonDecoder ?: return delegate.nullable.deserialize(decoder)

        return decodeElement(json = json.json, element = json.decodeJsonElement())
    }

    protected open fun decodeElement(
        json: Json,
        element: JsonElement,
    ): T? = try {
        json.decodeFromJsonElement(deserializer = delegate, element = element)
    } catch (error: SerializationException) {
        skipped(error)
    } catch (error: IllegalArgumentException) {
        skipped(error)
    }

    private fun skipped(error: Exception): T? {
        logger.d { "Field of unexpected type read as missing: ${descriptor.serialName}, ${error::class.simpleName}" }

        return null
    }

    override fun serialize(
        encoder: Encoder,
        value: T?,
    ) = delegate.nullable.serialize(encoder = encoder, value = value)
}

internal object LenientString : LenientSerializer<String>(String.serializer()) {
    override fun decodeElement(
        json: Json,
        element: JsonElement,
    ): String? = (element as? JsonPrimitive)
        ?.takeIf { it.isString }
        ?.content
}

internal object LenientRide : LenientSerializer<RideDto>(RideDto.serializer())

internal object LenientRideStatus : LenientSerializer<RideStatusDto>(RideStatusDto.serializer())

internal object LenientDeviation : LenientSerializer<DeviationDto>(DeviationDto.serializer())

internal object LenientLine : LenientSerializer<LineDto>(LineDto.serializer())

internal object LenientStation : LenientSerializer<StationDto>(StationDto.serializer())
