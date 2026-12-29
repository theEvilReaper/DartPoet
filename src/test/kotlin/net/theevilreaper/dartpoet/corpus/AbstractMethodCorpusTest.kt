package net.theevilreaper.dartpoet.corpus

import net.theevilreaper.dartpoet.DartModifier
import net.theevilreaper.dartpoet.clazz.ClassSpec
import net.theevilreaper.dartpoet.function.FunctionSpec
import net.theevilreaper.dartpoet.function.MethodAccessorType
import net.theevilreaper.dartpoet.mixin.MixinSpec
import net.theevilreaper.dartpoet.parameter.ParameterSpec
import net.theevilreaper.dartpoet.type.INTEGER
import net.theevilreaper.dartpoet.verify.verifyDartOutput
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("Test abstract methods")
class AbstractMethodCorpusTest {

    private val drawFunction = FunctionSpec.builder("draw")
        .modifier(DartModifier.ABSTRACT)
        .build()

    @Test
    fun `test class with abstract method, getter and setter`() {
        val sizeGetter = FunctionSpec.builder("size")
            .modifier(DartModifier.ABSTRACT)
            .accessorType(MethodAccessorType.GETTER)
            .returns(INTEGER)
            .build()
        val sizeSetter = FunctionSpec.builder("size")
            .modifier(DartModifier.ABSTRACT)
            .accessorType(MethodAccessorType.SETTER)
            .parameter(ParameterSpec.positional("value", INTEGER).build())
            .build()
        val shape = ClassSpec.abstractClass("Shape")
            .function(drawFunction)
            .function(sizeGetter)
            .function(sizeSetter)
            .build()
        shape.verifyDartOutput(
            """
            abstract class Shape {
              void draw();

              int get size;

              set size(int value);
            }
            """.trimIndent()
        )
    }

    @Test
    fun `test mixin with abstract method`() {
        val drawable = MixinSpec.builder("Drawable")
            .function(drawFunction)
            .build()
        drawable.verifyDartOutput(
            """
            mixin Drawable {
              void draw();
            }
            """.trimIndent()
        )
    }
}
