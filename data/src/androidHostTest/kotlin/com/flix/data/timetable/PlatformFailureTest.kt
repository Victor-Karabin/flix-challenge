package com.flix.data.timetable

import com.flix.model.timetable.TimetableFailure
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.test.Test
import kotlin.test.assertEquals

class PlatformFailureTest {
    private val classifier = FailureClassifier()

    @Test
    fun `unknown host is no connection`() {
        assertEquals(expected = TimetableFailure.NoConnection, actual = classifier.classify(UnknownHostException("timetable.test")))
    }

    @Test
    fun `connect refused is no connection`() {
        assertEquals(expected = TimetableFailure.NoConnection, actual = classifier.classify(ConnectException("Connection refused")))
    }

    @Test
    fun `no route to host is no connection`() {
        assertEquals(expected = TimetableFailure.NoConnection, actual = classifier.classify(NoRouteToHostException("No route to host")))
    }

    @Test
    fun `java socket timeout is server failure`() {
        assertEquals(expected = TimetableFailure.Server, actual = classifier.classify(SocketTimeoutException("timeout")))
    }

    @Test
    fun `other io exception is no connection`() {
        assertEquals(expected = TimetableFailure.NoConnection, actual = classifier.classify(IOException("unexpected end of stream")))
    }
}
