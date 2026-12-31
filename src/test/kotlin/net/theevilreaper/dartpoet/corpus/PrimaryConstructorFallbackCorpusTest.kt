package net.theevilreaper.dartpoet.corpus

import net.theevilreaper.dartpoet.DartFile
import net.theevilreaper.dartpoet.DartModifier
import net.theevilreaper.dartpoet.DartVersion
import net.theevilreaper.dartpoet.clazz.ClassSpec
import net.theevilreaper.dartpoet.constructor.ConstructorSpec
import net.theevilreaper.dartpoet.constructor.primary.PrimaryConstructorSpec
import net.theevilreaper.dartpoet.enum.EnumEntrySpec
import net.theevilreaper.dartpoet.enum.EnumSpec
import net.theevilreaper.dartpoet.enum.parameter.EnumParameterSpec
import net.theevilreaper.dartpoet.parameter.ParameterDeclaration
import net.theevilreaper.dartpoet.parameter.ParameterSpec
import net.theevilreaper.dartpoet.property.PropertySpec
import net.theevilreaper.dartpoet.spec.TypeSpec
import net.theevilreaper.dartpoet.type.ClassName
import net.theevilreaper.dartpoet.type.INTEGER
import net.theevilreaper.dartpoet.type.STRING
import net.theevilreaper.dartpoet.verify.GENERATED_SOURCE
import net.theevilreaper.dartpoet.verify.verifyDartOutputIn
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("Test primary constructors which are written for older dart versions")
class PrimaryConstructorFallbackCorpusTest {

    private val finalX = ParameterSpec.positional("x", INTEGER)
        .declaring(ParameterDeclaration.FINAL)
        .build()

    @Test
    fun `test class with fields, initializer and body`() {
        val label = ParameterSpec.named("label", STRING)
            .nullable(true)
            .declaring(ParameterDeclaration.VAR)
            .build()
        val weight = ParameterSpec.named("weight", ClassName("num"))
            .coVariant(true)
            .declaring(ParameterDeclaration.VAR)
            .initializer("%L", 1)
            .build()
        val primaryConstructor = PrimaryConstructorSpec.builder()
            .parameters(finalX, label, weight)
            .addCode("assert(x > 0)")
            .addBody("print(x);")
            .build()
        val zeroConstructor = ConstructorSpec.named("Point", "zero")
            .addCode("this(0)")
            .build()
        val point = ClassSpec.builder("Point")
            .primaryConstructor(primaryConstructor)
            .property(PropertySpec.builder("count", INTEGER).initWith("%L", 0).build())
            .constructor(zeroConstructor)
            .build()
        verifyOldVersion(
            point,
            """
            class Point {
              final int x;
              String? label;
              covariant num weight;
              int count = 0;

              Point(this.x, {this.label, this.weight = 1}) : assert(x > 0) {
                print(x);
              }

              Point.zero() : this(0);
            }
            """.trimIndent()
        )
    }

    @Test
    fun `test const class with a named constructor`() {
        val point = ClassSpec.builder("Point")
            .modifier(DartModifier.PRIVATE)
            .primaryConstructor(PrimaryConstructorSpec.named("of").const().parameter(finalX).build())
            .build()
        verifyOldVersion(
            point,
            """
            class _Point {
              final int x;

              const _Point.of(this.x);
            }
            """.trimIndent()
        )
    }

    @Test
    fun `test empty class`() {
        val empty = ClassSpec.builder("Empty")
            .primaryConstructor(PrimaryConstructorSpec.builder().build())
            .build()
        verifyOldVersion(
            empty,
            """
            class Empty {
              Empty();
            }
            """.trimIndent()
        )
    }

    @Test
    fun `test enum`() {
        val hex = ParameterSpec.optional("hex", INTEGER)
            .declaring(ParameterDeclaration.FINAL)
            .initializer("%L", 0)
            .build()
        val color = EnumSpec.builder("Color")
            .entry(EnumEntrySpec.builder("red").build())
            .entry(EnumEntrySpec.builder("blue").parameter(EnumParameterSpec.positional("%L", 2)).build())
            .primaryConstructor(PrimaryConstructorSpec.builder().parameter(hex).build())
            .build()
        verifyOldVersion(
            color,
            """
            enum Color {
              red,
              blue(2);

              final int hex;

              const Color([this.hex = 0]);
            }
            """.trimIndent()
        )
    }

    private fun verifyOldVersion(type: TypeSpec, expected: String) {
        val file = DartFile.builder("test")
            .languageVersion(DartVersion(3, 12))
            .type(type)
            .build()
        file.verifyDartOutputIn("// @dart=3.12\n\n$GENERATED_SOURCE", "$expected\n")
    }
}
