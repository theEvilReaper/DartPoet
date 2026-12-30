package net.theevilreaper.dartpoet.corpus

import net.theevilreaper.dartpoet.DartModifier
import net.theevilreaper.dartpoet.clazz.ClassSpec
import net.theevilreaper.dartpoet.mixin.MixinSpec
import net.theevilreaper.dartpoet.property.PropertySpec
import net.theevilreaper.dartpoet.type.INTEGER
import net.theevilreaper.dartpoet.type.STRING
import net.theevilreaper.dartpoet.verify.verifyDartOutput
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("Test abstract fields")
class AbstractFieldCorpusTest {

    private val sizeField = PropertySpec.builder("size", INTEGER)
        .modifier(DartModifier.ABSTRACT)
        .build()

    @Test
    fun `test class with abstract fields`() {
        val idField = PropertySpec.builder("id", INTEGER)
            .modifier(DartModifier.FINAL)
            .modifier(DartModifier.ABSTRACT)
            .build()
        val weightField = PropertySpec.builder("weight", INTEGER)
            .modifier(DartModifier.CO_VARIANT)
            .modifier(DartModifier.ABSTRACT)
            .build()
        val labelField = PropertySpec.builder("label", STRING)
            .modifier(DartModifier.ABSTRACT)
            .nullable()
            .build()
        val shape = ClassSpec.abstractClass("Shape")
            .properties(sizeField, idField, weightField, labelField)
            .build()
        shape.verifyDartOutput(
            """
            abstract class Shape {
              abstract int size;
              abstract final int id;
              abstract covariant int weight;
              abstract String? label;
            }
            """.trimIndent()
        )
    }

    @Test
    fun `test mixin with abstract field`() {
        val sized = MixinSpec.builder("Sized")
            .property(sizeField)
            .build()
        sized.verifyDartOutput(
            """
            mixin Sized {
              abstract int size;
            }
            """.trimIndent()
        )
    }
}
