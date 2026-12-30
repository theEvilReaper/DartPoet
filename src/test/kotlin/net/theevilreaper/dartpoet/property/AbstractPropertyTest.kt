package net.theevilreaper.dartpoet.property

import net.theevilreaper.dartpoet.DartModifier
import net.theevilreaper.dartpoet.type.INTEGER
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

@DisplayName("Test the rules for abstract properties")
class AbstractPropertyTest {

    private val property = PropertySpec.builder("size", INTEGER)
        .modifier(DartModifier.ABSTRACT)
        .build()

    @ParameterizedTest
    @EnumSource(value = DartModifier::class, names = ["STATIC", "LATE", "CONST", "EXTERNAL"])
    fun `test abstract property with an invalid modifier`(modifier: DartModifier) {
        val builder = PropertySpec.builder("size", INTEGER)
            .modifier(DartModifier.ABSTRACT)
            .modifier(modifier)
        // A const property without a value has its own error
        if (modifier == DartModifier.CONST) builder.initWith("%L", 1)
        val exception = assertThrows<IllegalArgumentException> { builder.build() }
        assertEquals("An abstract property can't be static, late, const or external", exception.message)
    }

    @Test
    fun `test abstract property with an initializer`() {
        val builder = property.toBuilder()
            .initWith("%L", 1)
        val exception = assertThrows<IllegalArgumentException> { builder.build() }
        assertEquals("An abstract property can't have an initializer", exception.message)
    }
}
