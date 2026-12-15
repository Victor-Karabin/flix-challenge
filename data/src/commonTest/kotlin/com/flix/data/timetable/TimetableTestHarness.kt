package com.flix.data.timetable

import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import co.touchlab.kermit.TestConfig
import co.touchlab.kermit.TestLogWriter
import com.flix.boundary.timetable.StationConfig
import com.flix.common.AppDispatchers
import com.flix.data.timetable.fixtures.SPEC_EXAMPLE_RESPONSE
import com.flix.model.timetable.StationId
import com.flix.model.timetable.TimeWindow
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockEngineConfig
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.datetime.TimeZone
import kotlin.test.assertNotNull
import kotlin.time.Instant

internal const val TEST_API_KEY = "test-key-7f3a"
internal const val TEST_HOST = "https://timetable.test/"
internal val TEST_STATION_ID = StationId("dcbaaee6-9603-11e6-9066-549f350fcb0c")
internal val TEST_DEFAULT_ZONE = TimeZone.of("America/New_York")
internal val TEST_WINDOW = TimeWindow(
    from = Instant.parse("2026-03-05T14:11:51.485Z"),
    to = Instant.parse("2026-03-05T16:11:51.485Z"),
)

internal object TestStationConfig : StationConfig {
    override val stationId: StationId = TEST_STATION_ID
    override val defaultTimeZone: TimeZone = TEST_DEFAULT_ZONE
}

internal class LogCapture {
    val writer = TestLogWriter(Severity.Verbose)
    val logger = Logger(config = TestConfig(minSeverity = Severity.Verbose, logWriterList = listOf(writer)), tag = "Timetable")

    val entries: List<TestLogWriter.LogEntry> get() = writer.logs

    fun messages(severity: Severity): List<String> = entries
        .filter { it.severity == severity }
        .map { it.message }
}

internal fun jsonResponse(
    body: String = SPEC_EXAMPLE_RESPONSE,
    status: HttpStatusCode = HttpStatusCode.OK,
): MockRequestHandler = {
    respond(
        content = body,
        status = status,
        headers = headersOf(
            name = HttpHeaders.ContentType,
            value = ContentType.Application.Json.toString(),
        ),
    )
}

internal class SourceHarness(
    scope: TestScope,
    apiKey: String = TEST_API_KEY,
    handler: MockRequestHandler = jsonResponse(),
) {
    val logs = LogCapture()
    val engine = MockEngine(
        MockEngineConfig()
            .apply {
                dispatcher = StandardTestDispatcher(scope.testScheduler)
                addHandler(handler)
            },
    )
    private val api = ApiConfig(host = TEST_HOST, apiKey = apiKey)
    val source = KtorTimetableSource(
        client = timetableHttpClient(engine = engine, api = api),
        api = api,
        mapper = TimetableMapper(stationConfig = TestStationConfig, json = timetableJson(), logger = logs.logger),
        failures = FailureClassifier(),
        redactor = LogRedactor(apiKey),
        dispatchers = AppDispatchers(StandardTestDispatcher(scope.testScheduler)),
        logger = logs.logger,
    )

    fun lastRequest(): HttpRequestData = assertNotNull(
        actual = engine.requestHistory.lastOrNull(),
        message = "no request was sent",
    )
}
