package com.flix.shared

import com.flix.interactors.timetable.GetTimetableUseCase
import com.flix.model.timetable.TimetableResult
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.context.GlobalContext
import org.koin.core.context.loadKoinModules
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.koin.test.verify.verify
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class AppGraphTest {
    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun graphResolvesEveryDefinition() {
        module { includes(AppGraph.modules) }
            .verify()
    }

    @Test
    fun `timetable loads through the graph from the http engine`() = runTest {
        val engine = MockEngine {
            respond(content = EMPTY_RESPONSE, status = HttpStatusCode.OK, headers = JSON_HEADERS)
        }
        AppGraph.start(isDebug = true) {}
        loadKoinModules(module { single<HttpClientEngine> { engine } })

        val result = GlobalContext
            .get()
            .get<GetTimetableUseCase>()
            .invoke()

        assertIs<TimetableResult.Success>(result)
        assertEquals(expected = 1, actual = engine.requestHistory.size)
    }

    private companion object {
        const val EMPTY_RESPONSE =
            """{"rides": [], "station": {"id": "dcbaaee6-9603-11e6-9066-549f350fcb0c", "timezone": "Europe/Berlin"}}"""
        val JSON_HEADERS = headersOf(
            name = HttpHeaders.ContentType,
            value = ContentType.Application.Json.toString(),
        )
    }
}
