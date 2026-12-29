package net.theevilreaper.dartpoet.corpus

import net.theevilreaper.dartpoet.clazz.ClassSpec
import net.theevilreaper.dartpoet.constructor.ConstructorSpec
import net.theevilreaper.dartpoet.enum.EnumEntrySpec
import net.theevilreaper.dartpoet.enum.parameter.EnumParameterSpec
import net.theevilreaper.dartpoet.function.FunctionSpec
import net.theevilreaper.dartpoet.parameter.ParameterSpec
import net.theevilreaper.dartpoet.property.PropertySpec
import net.theevilreaper.dartpoet.type.ClassName
import net.theevilreaper.dartpoet.type.INTEGER
import net.theevilreaper.dartpoet.verify.GENERATED_SOURCE
import net.theevilreaper.dartpoet.verify.verifyDartOutput
import net.theevilreaper.dartpoet.verify.verifyDartOutputIn
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("Test named parameters without a default value")
class NamedParameterCorpusTest {

    @Test
    fun `test abstract class with named parameters`() {
        val shape = ClassSpec.abstractClass("Shape")
            .property(PropertySpec.builder("size", INTEGER).nullable().build())
            .constructor(ConstructorSpec.builder("Shape").parameter(ParameterSpec.named("size").build()).build())
            .function(
                FunctionSpec.builder("scale")
                    .parameters(
                        ParameterSpec.positional("factor", INTEGER).build(),
                        ParameterSpec.required("min", INTEGER).build(),
                        ParameterSpec.named("max", INTEGER).build()
                    )
                    .build()
            )
            .build()
        shape.verifyDartOutput(
            """
            abstract class Shape {
              int? size;

              Shape({this.size});

              void scale(int factor, {required int min, int max});
            }
            """.trimIndent()
        )
    }

    @Test
    fun `test named super parameter`() {
        val circle = ClassSpec.builder("Circle")
            .superClass(ClassName("Shape"))
            .constructor(
                ConstructorSpec.builder("Circle").parameter(ParameterSpec.named("size").superParameter().build()).build()
            )
            .build()
        circle.verifyDartOutputIn(
            """
            |class Shape {
            |  Shape({int? size});
            |}
            |
            |$GENERATED_SOURCE
            """.trimMargin(),
            """
            class Circle extends Shape {
              Circle({super.size});
            }
            """.trimIndent()
        )
    }

    @Test
    fun `test enum entry keeps the order of named arguments`() {
        val entry = EnumEntrySpec.builder("red")
            .parameter(EnumParameterSpec.named("hex: %L", 1))
            .parameter(EnumParameterSpec.positional("%L", 2))
            .build()
        assertEquals("red(hex: 1, 2)", entry.toString())
    }
}
