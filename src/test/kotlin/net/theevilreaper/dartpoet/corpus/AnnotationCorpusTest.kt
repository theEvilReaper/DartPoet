package net.theevilreaper.dartpoet.corpus

import net.theevilreaper.dartpoet.annotation.AnnotationSpec
import net.theevilreaper.dartpoet.constructor.factory.FactorySpec
import net.theevilreaper.dartpoet.function.FunctionSpec
import net.theevilreaper.dartpoet.operator.BinaryOperator
import net.theevilreaper.dartpoet.operator.DartOperatorSpec
import net.theevilreaper.dartpoet.parameter.ParameterSpec
import net.theevilreaper.dartpoet.property.PropertySpec
import net.theevilreaper.dartpoet.type.ClassName
import net.theevilreaper.dartpoet.type.DEPRECATED
import net.theevilreaper.dartpoet.type.INTEGER
import net.theevilreaper.dartpoet.type.VOID
import net.theevilreaper.dartpoet.verify.GENERATED_SOURCE
import net.theevilreaper.dartpoet.verify.verifyDartOutput
import net.theevilreaper.dartpoet.verify.verifyDartOutputIn
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("Test declarations with more than one annotation")
class AnnotationCorpusTest {

    private companion object {
        val INLINE: AnnotationSpec = AnnotationSpec.builder("pragma").content("%C", "vm:prefer-inline").build()

        val POINT = """
            |class Point {
            |  Point._();
            |$GENERATED_SOURCE
            |}
            """.trimMargin()
    }

    @Test
    fun `test function writes each annotation on its own line`() {
        val function = FunctionSpec.builder("run")
            .returns(VOID)
            .annotations(DEPRECATED, INLINE)
            .addCode("print('run');")
            .build()
        function.verifyDartOutput(
            """
            @deprecated
            @pragma('vm:prefer-inline')
            void run() {
              print('run');
            }
            """.trimIndent()
        )
    }

    @Test
    fun `test factory writes each annotation on its own line`() {
        val factory = FactorySpec.builder(ClassName("Point"))
            .annotations(DEPRECATED, INLINE)
            .addCode("return Point._();")
            .build()
        factory.verifyDartOutputIn(
            POINT,
            """
            @deprecated
            @pragma('vm:prefer-inline')
            factory Point() {
              return Point._();
            }
            """.trimIndent()
        )
    }

    @Test
    fun `test operator writes each annotation on its own line`() {
        val operator = DartOperatorSpec.builder(BinaryOperator.PLUS)
            .returnType(ClassName("Point"))
            .parameter(ParameterSpec.positional("other", ClassName("Point")).build())
            .annotations(DEPRECATED, INLINE)
            .addCode("return other;")
            .build()
        operator.verifyDartOutputIn(
            POINT,
            """
            @deprecated
            @pragma('vm:prefer-inline')
            Point operator +(Point other) {
              return other;
            }
            """.trimIndent()
        )
    }

    @Test
    fun `test property writes each annotation on its own line`() {
        val property = PropertySpec.builder("count", INTEGER)
            .annotations(DEPRECATED, INLINE)
            .initWith("0")
            .build()
        property.verifyDartOutput(
            """
            @deprecated
            @pragma('vm:prefer-inline')
            int count = 0;
            """.trimIndent()
        )
    }

    @Test
    fun `test parameter separates annotations with a space`() {
        val function = FunctionSpec.builder("run")
            .returns(VOID)
            .parameter(ParameterSpec.positional("count", INTEGER).annotations(DEPRECATED, INLINE).build())
            .addCode("print(count);")
            .build()
        function.verifyDartOutput(
            """
            void run(@deprecated @pragma('vm:prefer-inline') int count) {
              print(count);
            }
            """.trimIndent()
        )
    }
}
