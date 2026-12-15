package com.flix.data.timetable

import co.touchlab.kermit.Severity
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class KtorTimetableSourceLoggingTest {
    private fun LogCapture.assertNoKeyAndNoThrowable() {
        assertTrue(actual = entries.none { TEST_API_KEY in it.message }, message = entries.toString())
        assertTrue(actual = entries.none { it.throwable != null }, message = entries.toString())
    }

    @Test
    fun `timeout log does not contain the api key`() = runTest {
        val harness = SourceHarness(scope = this, handler = { request ->
            throw HttpRequestTimeoutException(
                url = request.url.toString(),
                timeoutMillis = 15_000,
            )
        })

        harness.source.fetch(stationId = TEST_STATION_ID, window = TEST_WINDOW)

        assertTrue(
            actual = harness.logs
                .messages(Severity.Error)
                .isNotEmpty(),
            message = harness.logs.entries.toString(),
        )
        harness.logs.assertNoKeyAndNoThrowable()
    }

    @Test
    fun `server error log does not contain the api key`() = runTest {
        val body = """{"error": "bad key $TEST_API_KEY"}"""
        val harness = SourceHarness(scope = this, handler = jsonResponse(body = body, status = HttpStatusCode.Forbidden))

        harness.source.fetch(stationId = TEST_STATION_ID, window = TEST_WINDOW)

        assertTrue(
            actual = harness.logs
                .messages(Severity.Error)
                .any { "403" in it },
            message = harness.logs.entries.toString(),
        )
        harness.logs.assertNoKeyAndNoThrowable()
    }

    @Test
    fun `successful load is logged without the api key`() = runTest {
        val harness = SourceHarness(this)

        harness.source.fetch(stationId = TEST_STATION_ID, window = TEST_WINDOW)

        val loaded = harness.logs
            .messages(Severity.Info)
            .count { "Departures loaded" in it }
        assertEquals(
            expected = 1,
            actual = loaded,
            message = harness.logs.entries.toString(),
        )
        harness.logs.assertNoKeyAndNoThrowable()
    }

    @Test
    fun `empty key is logged as an error once`() = runTest {
        val harness = SourceHarness(scope = this, apiKey = "")

        harness.source.fetch(stationId = TEST_STATION_ID, window = TEST_WINDOW)
        harness.source.fetch(stationId = TEST_STATION_ID, window = TEST_WINDOW)

        assertEquals(
            expected = 1,
            actual = harness.logs.messages(Severity.Error).size,
            message = harness.logs.entries.toString(),
        )
    }
}
