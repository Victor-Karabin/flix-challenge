package com.flix.data.timetable

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LogRedactorTest {
    private val redactor = LogRedactor(TEST_API_KEY)

    @Test
    fun `api key value is replaced in the middle of a query`() {
        assertEquals(
            expected = "https://timetable.test/departures?from=a&apiKey=***&to=b",
            actual = redactor.redact("https://timetable.test/departures?from=a&apiKey=other-value&to=b"),
        )
    }

    @Test
    fun `api key value is replaced at the end of a url`() {
        assertEquals(
            expected = "Request timeout [url=https://timetable.test/departures?to=b&apiKey=***]",
            actual = redactor.redact("Request timeout [url=https://timetable.test/departures?to=b&apiKey=other-value]"),
        )
    }

    @Test
    fun `api key parameter name is matched ignoring case`() {
        assertEquals(expected = "GET /departures?APIKEY=*** failed", actual = redactor.redact("GET /departures?APIKEY=other-value failed"))
    }

    @Test
    fun `literal key is replaced anywhere`() {
        val redacted = redactor.redact("Exception for key $TEST_API_KEY in body")

        assertFalse(actual = TEST_API_KEY in redacted, message = redacted)
        assertTrue(actual = redacted.startsWith("Exception for key ") && redacted.endsWith(" in body"), message = redacted)
    }
}
