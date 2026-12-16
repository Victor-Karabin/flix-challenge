package com.flix.data.timetable

import com.flix.model.timetable.TimetableFailure
import io.ktor.client.engine.darwin.DarwinHttpRequestException
import platform.Foundation.NSError
import platform.Foundation.NSURLErrorBadServerResponse
import platform.Foundation.NSURLErrorCannotFindHost
import platform.Foundation.NSURLErrorClientCertificateRequired
import platform.Foundation.NSURLErrorDomain
import platform.Foundation.NSURLErrorNetworkConnectionLost
import platform.Foundation.NSURLErrorNotConnectedToInternet
import platform.Foundation.NSURLErrorSecureConnectionFailed
import platform.Foundation.NSURLErrorServerCertificateUntrusted
import platform.Foundation.NSURLErrorTimedOut
import kotlin.test.Test
import kotlin.test.assertEquals

class PlatformFailureTest {
    private val classifier = FailureClassifier()

    private fun urlError(code: Long) = DarwinHttpRequestException(NSError.errorWithDomain(NSURLErrorDomain, code, null))

    @Test
    fun `not connected to internet is no connection`() {
        assertEquals(expected = TimetableFailure.NoConnection, actual = classifier.classify(urlError(NSURLErrorNotConnectedToInternet)))
    }

    @Test
    fun `cannot find host is no connection`() {
        assertEquals(expected = TimetableFailure.NoConnection, actual = classifier.classify(urlError(NSURLErrorCannotFindHost)))
    }

    @Test
    fun `connection lost is no connection`() {
        assertEquals(expected = TimetableFailure.NoConnection, actual = classifier.classify(urlError(NSURLErrorNetworkConnectionLost)))
    }

    @Test
    fun `url timed out is server failure`() {
        assertEquals(expected = TimetableFailure.Server, actual = classifier.classify(urlError(NSURLErrorTimedOut)))
    }

    @Test
    fun `bad server response is server failure`() {
        assertEquals(expected = TimetableFailure.Server, actual = classifier.classify(urlError(NSURLErrorBadServerResponse)))
    }

    @Test
    fun `secure connection failure is server failure`() {
        assertEquals(expected = TimetableFailure.Server, actual = classifier.classify(urlError(NSURLErrorSecureConnectionFailed)))
    }

    @Test
    fun `untrusted server certificate is server failure`() {
        assertEquals(expected = TimetableFailure.Server, actual = classifier.classify(urlError(NSURLErrorServerCertificateUntrusted)))
    }

    @Test
    fun `client certificate required is server failure`() {
        assertEquals(expected = TimetableFailure.Server, actual = classifier.classify(urlError(NSURLErrorClientCertificateRequired)))
    }

    @Test
    fun `code just outside the secure connection range is no connection`() {
        assertEquals(expected = TimetableFailure.NoConnection, actual = classifier.classify(urlError(NSURLErrorSecureConnectionFailed + 1)))
    }
}
