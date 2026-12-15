package com.flix.model.timetable

import kotlin.test.Test
import kotlin.test.assertFailsWith

class ValueObjectsTest {
    @Test
    fun `blank identifiers and texts are rejected`() {
        assertFailsWith<IllegalArgumentException> { StationId(" ") }
        assertFailsWith<IllegalArgumentException> { DepartureId("") }
        assertFailsWith<IllegalArgumentException> { LineCode("") }
        assertFailsWith<IllegalArgumentException> { Direction(" ") }
    }
}
