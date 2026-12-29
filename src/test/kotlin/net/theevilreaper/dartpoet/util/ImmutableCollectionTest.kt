package net.theevilreaper.dartpoet.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("Test the immutable copies of collections")
class ImmutableCollectionTest {

    private val source = mutableListOf("c", "a", "b")

    @Test
    fun `test immutable list`() {
        val copy = source.toImmutableList()
        source.add("d")
        assertEquals(listOf("c", "a", "b"), copy)
        assertThrows<UnsupportedOperationException> { (copy as MutableList<String>).add("e") }
    }

    @Test
    fun `test immutable set`() {
        val copy = source.toImmutableSet()
        source.add("d")
        assertEquals(listOf("c", "a", "b"), copy.toList())
        assertThrows<UnsupportedOperationException> { (copy as MutableSet<String>).add("e") }
    }

    @Test
    fun `test empty collections`() {
        assertThrows<UnsupportedOperationException> { (emptyList<String>().toImmutableList() as MutableList<String>).add("a") }
        assertThrows<UnsupportedOperationException> { (emptySet<String>().toImmutableSet() as MutableSet<String>).add("a") }
    }
}
