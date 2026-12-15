package com.flix.data.timetable

import com.flix.model.timetable.TimetableFailure
import com.flix.model.timetable.TimetableResult
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TimetableFailureTest {
    private val server = TimetableResult.Failure(TimetableFailure.Server)
    private val unexpectedData = TimetableResult.Failure(TimetableFailure.UnexpectedData)

    private suspend fun TestScope.fetchWith(handler: MockRequestHandler): TimetableResult = SourceHarness(scope = this, handler = handler)
        .source
        .fetch(stationId = TEST_STATION_ID, window = TEST_WINDOW)

    @Test
    fun `malformed json is unexpected data`() = runTest {
        assertEquals(expected = unexpectedData, actual = fetchWith(jsonResponse("""{"rides": [""")))
    }

    @Test
    fun `html body is unexpected data`() = runTest {
        val result = fetchWith {
            respond(
                content = "<html><body>Maintenance</body></html>",
                status = HttpStatusCode.OK,
                headers = headersOf(
                    name = HttpHeaders.ContentType,
                    value = ContentType.Text.Html.toString(),
                ),
            )
        }

        assertEquals(expected = unexpectedData, actual = result)
    }

    @Test
    fun `empty body is unexpected data`() = runTest {
        assertEquals(expected = unexpectedData, actual = fetchWith(jsonResponse("")))
    }

    @Test
    fun `non-2xx status is server failure`() = runTest {
        listOf(HttpStatusCode.Unauthorized, HttpStatusCode.NotFound, HttpStatusCode.TooManyRequests, HttpStatusCode.InternalServerError)
            .forEach { status ->
                assertEquals(expected = server, actual = fetchWith(jsonResponse(body = "{}", status = status)), message = status.toString())
            }
    }

    @Test
    fun `request timeout is server failure`() = runTest {
        val result = fetchWith { request ->
            throw HttpRequestTimeoutException(
                url = request.url.toString(),
                timeoutMillis = 15_000,
            )
        }

        assertEquals(expected = server, actual = result)
    }

    @Test
    fun `connect timeout is server failure`() = runTest {
        assertEquals(expected = server, actual = fetchWith { throw ConnectTimeoutException("Connect timeout has expired") })
    }

    @Test
    fun `socket timeout is server failure`() = runTest {
        assertEquals(expected = server, actual = fetchWith { throw SocketTimeoutException("Socket timeout has expired") })
    }

    @Test
    fun `cancellation is rethrown not mapped`() = runTest {
        assertFailsWith<CancellationException> {
            fetchWith { throw CancellationException("screen left") }
        }
    }

    @Test
    fun `unknown exception is unexpected data`() = runTest {
        val result = fetchWith { throw IllegalStateException("engine broke") }

        assertEquals(expected = unexpectedData, actual = result)
    }
}
