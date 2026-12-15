package com.flix.data.timetable

import co.touchlab.kermit.Logger
import com.flix.boundary.timetable.TimetableSource
import com.flix.common.AppDispatchers
import com.flix.model.timetable.StationId
import com.flix.model.timetable.TimeWindow
import com.flix.model.timetable.TimetableFailure
import com.flix.model.timetable.TimetableResult
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.TimeSource

internal class KtorTimetableSource(
    private val client: HttpClient,
    private val api: ApiConfig,
    private val mapper: TimetableMapper,
    private val failures: FailureClassifier,
    private val redactor: LogRedactor,
    private val dispatchers: AppDispatchers,
    private val logger: Logger,
) : TimetableSource {
    init {
        if (api.apiKey.isBlank()) {
            logger.e { "API key is missing: set flix.apiKey in local.properties or FLIX_API_KEY" }
        }
    }

    @Suppress("TooGenericExceptionCaught")
    override suspend fun fetch(
        stationId: StationId,
        window: TimeWindow,
    ): TimetableResult = withContext(dispatchers.io) {
        val started = TimeSource.Monotonic.markNow()

        try {
            val response = client.get("gis/v2/timetable/${stationId.value}/departures") {
                parameter(key = "from", value = ApiTimestamp.format(window.from))
                parameter(key = "to", value = ApiTimestamp.format(window.to))
                parameter(key = "apiKey", value = api.apiKey)
            }
            val status = response.status.value

            if (!response.status.isSuccess()) {
                logger.e { "Departures request failed: station=${stationId.value}, status=$status" }
                return@withContext TimetableResult.Failure(TimetableFailure.Server)
            }

            val result = mapper.map(body = response.bodyAsText(), requested = stationId)

            if (result is TimetableResult.Success) {
                val took = started.elapsedNow().inWholeMilliseconds
                logger.i {
                    "Departures loaded: station=${stationId.value}, status=$status, " +
                        "shown=${result.timetable.departures.size}, took=${took}ms"
                }
            }

            result
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            val failure = failures.classify(error)

            logger.e {
                "Departures request failed: station=${stationId.value}, failure=$failure, " +
                    "${error::class.simpleName}: ${redactor.redact(error.message)}"
            }

            TimetableResult.Failure(failure)
        }
    }
}

internal fun timetableHttpClient(
    engine: HttpClientEngine,
    api: ApiConfig,
): HttpClient = HttpClient(engine) {
    expectSuccess = false

    install(HttpTimeout) {
        connectTimeoutMillis = CONNECT_TIMEOUT_MILLIS
        socketTimeoutMillis = SOCKET_TIMEOUT_MILLIS
        requestTimeoutMillis = REQUEST_TIMEOUT_MILLIS
    }

    defaultRequest {
        url(api.host)

        header(
            key = HttpHeaders.Accept,
            value = ContentType.Application.Json.toString(),
        )
    }
}

private const val CONNECT_TIMEOUT_MILLIS = 10_000L
private const val SOCKET_TIMEOUT_MILLIS = 10_000L
private const val REQUEST_TIMEOUT_MILLIS = 15_000L
