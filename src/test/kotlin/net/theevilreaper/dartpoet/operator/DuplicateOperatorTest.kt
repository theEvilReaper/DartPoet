package net.theevilreaper.dartpoet.operator

import net.theevilreaper.dartpoet.clazz.ClassSpec
import net.theevilreaper.dartpoet.parameter.ParameterSpec
import net.theevilreaper.dartpoet.type.INTEGER
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("Test duplicate operators")
class DuplicateOperatorTest {

    private val minus = DartOperatorSpec.builder(BinaryOperator.MINUS)
        .returnType(INTEGER)
        .parameter(ParameterSpec.positional("other", INTEGER).build())
        .addCode("return 1;")
        .build()

    private val negate = DartOperatorSpec.builder(UnaryOperator.NEGATE)
        .returnType(INTEGER)
        .addCode("return 1;")
        .build()

    @Test
    fun `test minus and negate can be used together`() {
        val spec = ClassSpec.builder("Number")
            .operators(minus, negate)
            .build()
        assertEquals(2, spec.operators.size)
    }

    @Test
    fun `test duplicate operator shows the symbol`() {
        val exception = assertThrows<IllegalStateException> {
            ClassSpec.builder("Number")
                .operators(minus, minus.toBuilder().build())
                .build()
        }
        assertEquals("Duplicate operator(s) found: [-]", exception.message)
    }
}
