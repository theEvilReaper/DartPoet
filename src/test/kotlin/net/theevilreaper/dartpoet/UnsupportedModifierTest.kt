package net.theevilreaper.dartpoet

import net.theevilreaper.dartpoet.clazz.ClassSpec
import net.theevilreaper.dartpoet.constructor.ConstructorSpec
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

@DisplayName("Test that modifiers which would be ignored are rejected")
class UnsupportedModifierTest {

    @ParameterizedTest
    @EnumSource(DartModifier::class, names = ["ABSTRACT", "STATIC", "CONST", "LATE", "ASYNC", "EXTERNAL"])
    fun `test class with unsupported modifier`(modifier: DartModifier) {
        val builder = ClassSpec.builder("User").modifier(modifier)
        val exception = assertThrows<IllegalArgumentException> { builder.build() }
        assertEquals(
            "These modifiers [$modifier] are not allowed in a class context. " +
                    "Allowed modifiers: [PUBLIC, PRIVATE, MIXIN, BASE, INTERFACE, FINAL, SEALED]",
            exception.message
        )
    }

    @ParameterizedTest
    @EnumSource(DartModifier::class, names = ["FACTORY", "PRIVATE", "STATIC", "ABSTRACT", "FINAL"])
    fun `test constructor with unsupported modifier`(modifier: DartModifier) {
        val builder = ConstructorSpec.builder("User").modifier(modifier)
        val exception = assertThrows<IllegalArgumentException> { builder.build() }
        assertEquals(
            "These modifiers [$modifier] are not allowed in a constructor context. " +
                    "Allowed modifiers: [PUBLIC, CONST, EXTERNAL]",
            exception.message
        )
    }

    @Test
    fun `test abstract class with abstract modifier`() {
        val abstractClass = ClassSpec.abstractClass("User")
            .modifier(DartModifier.ABSTRACT)
            .build()
        assertEquals("abstract class User {}", abstractClass.toString())
    }
}
