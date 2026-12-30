package net.theevilreaper.dartpoet

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("Test the dart version")
class DartVersionTest {

    @Test
    fun `test versions are compared by their numbers`() {
        assertTrue(DartVersion(3, 9) < DartVersion(3, 10))
        assertTrue(DartVersion(3, 14) < DartVersion(4, 0))
        assertEquals(DartVersion(3, 13), DartVersion(3, 13))
    }

    @Test
    fun `test version as string`() {
        assertEquals("3.10", DartVersion(3, 10).toString())
    }

    @Test
    fun `test version which is not supported`() {
        val exception = assertThrows<IllegalArgumentException> { DartVersion(2, 19) }
        assertEquals("DartPoet requires Dart 3.0 or newer, but got: 2.19", exception.message)
    }
}
