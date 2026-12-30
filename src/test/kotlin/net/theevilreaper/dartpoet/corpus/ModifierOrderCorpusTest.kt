package net.theevilreaper.dartpoet.corpus

import net.theevilreaper.dartpoet.DartModifier
import net.theevilreaper.dartpoet.clazz.ClassSpec
import net.theevilreaper.dartpoet.function.FunctionSpec
import net.theevilreaper.dartpoet.property.PropertySpec
import net.theevilreaper.dartpoet.type.INTEGER
import net.theevilreaper.dartpoet.verify.verifyDartOutput
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("Test the order of modifiers")
class ModifierOrderCorpusTest {

    @Test
    fun `test fields with modifiers in the wrong order`() {
        val idField = PropertySpec.builder("id", INTEGER)
            .modifiers(DartModifier.FINAL, DartModifier.LATE)
            .build()
        val countField = PropertySpec.builder("count", INTEGER)
            .modifiers(DartModifier.FINAL, DartModifier.LATE, DartModifier.STATIC)
            .build()
        val weightField = PropertySpec.builder("weight", INTEGER)
            .modifiers(DartModifier.LATE, DartModifier.CO_VARIANT)
            .build()
        val limitField = PropertySpec.builder("limit", INTEGER)
            .modifiers(DartModifier.CONST, DartModifier.STATIC)
            .initWith("%L", 1)
            .build()
        val handleField = PropertySpec.builder("handle", INTEGER)
            .modifiers(DartModifier.FINAL, DartModifier.STATIC, DartModifier.EXTERNAL)
            .build()
        val shape = ClassSpec.builder("Shape")
            .properties(idField, countField, weightField, limitField, handleField)
            .build()
        shape.verifyDartOutput(
            """
            class Shape {
              late final int id;
              static late final int count;
              covariant late int weight;
              static const int limit = 1;
              external static final int handle;
            }
            """.trimIndent()
        )
    }

    @Test
    fun `test method with modifiers in the wrong order`() {
        val drawFunction = FunctionSpec.builder("draw")
            .modifiers(DartModifier.STATIC, DartModifier.EXTERNAL)
            .build()
        val shape = ClassSpec.builder("Shape")
            .function(drawFunction)
            .build()
        shape.verifyDartOutput(
            """
            class Shape {
              external static void draw();
            }
            """.trimIndent()
        )
    }
}
