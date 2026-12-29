package net.theevilreaper.dartpoet.corpus

import net.theevilreaper.dartpoet.clazz.ClassSpec
import net.theevilreaper.dartpoet.constructor.ConstructorSpec
import net.theevilreaper.dartpoet.constructor.primary.PrimaryConstructorSpec
import net.theevilreaper.dartpoet.enum.EnumEntrySpec
import net.theevilreaper.dartpoet.enum.EnumSpec
import net.theevilreaper.dartpoet.enum.parameter.EnumParameterSpec
import net.theevilreaper.dartpoet.function.FunctionSpec
import net.theevilreaper.dartpoet.parameter.ParameterDeclaration.FINAL
import net.theevilreaper.dartpoet.parameter.ParameterDeclaration.VAR
import net.theevilreaper.dartpoet.parameter.ParameterSpec
import net.theevilreaper.dartpoet.type.ClassName
import net.theevilreaper.dartpoet.type.DEPRECATED
import net.theevilreaper.dartpoet.type.INTEGER
import net.theevilreaper.dartpoet.type.STRING
import net.theevilreaper.dartpoet.type.VOID
import net.theevilreaper.dartpoet.verify.GENERATED_SOURCE
import net.theevilreaper.dartpoet.verify.verifyDartOutput
import net.theevilreaper.dartpoet.verify.verifyDartOutputIn
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("Test classes and enums with a primary constructor")
class PrimaryConstructorCorpusTest {

    @Test
    fun `test class with declaring parameters`() {
        val clazz = ClassSpec.builder("Point")
            .primaryConstructor(
                PrimaryConstructorSpec.builder()
                    .parameter(ParameterSpec.positional("x", INTEGER).declaring(FINAL).build())
                    .parameter(ParameterSpec.positional("y", INTEGER).declaring(VAR).build())
                    .build()
            )
            .build()
        clazz.verifyDartOutput("class Point(final int x, var int y);")
    }

    @Test
    fun `test const and named primary constructor of a generic class`() {
        val clazz = ClassSpec.builder("Box")
            .generic("T")
            .superClass(ClassName("Object"))
            .primaryConstructor(
                PrimaryConstructorSpec.named("of")
                    .const()
                    .parameters(
                        ParameterSpec.positional("value", ClassName("T")).declaring(FINAL).build(),
                        ParameterSpec.required("label", STRING).declaring(FINAL).annotation(DEPRECATED).build(),
                        ParameterSpec.named("size", INTEGER).declaring(FINAL).initializer("%L", 1).build(),
                    )
                    .build()
            )
            .build()
        clazz.verifyDartOutput(
            "class const Box<T>.of(final T value, {@deprecated required final String label, final int size = 1}) extends Object;"
        )
    }

    @Test
    fun `test primary constructor without a type on the declaring parameter`() {
        val clazz = ClassSpec.builder("Holder")
            .primaryConstructor(
                PrimaryConstructorSpec.builder()
                    .parameter(ParameterSpec.positional("value").declaring(FINAL).build())
                    .build()
            )
            .build()
        clazz.verifyDartOutput("class Holder(final value);")
    }

    @Test
    fun `test primary constructor with initializer, body and other members`() {
        val clazz = ClassSpec.builder("Circle")
            .primaryConstructor(
                PrimaryConstructorSpec.builder()
                    .parameter(ParameterSpec.positional("radius", INTEGER).declaring(FINAL).build())
                    .addCode("assert(radius > 0)")
                    .addBody("log();")
                    .build()
            )
            .constructor(ConstructorSpec.named("Circle", "unit").addCode("this(1)").build())
            .function(FunctionSpec.builder("log").returns(VOID).addCode("print(radius);").build())
            .build()
        clazz.verifyDartOutput(
            """
            class Circle(final int radius) {
              this : assert(radius > 0) {
                log();
              }

              Circle.unit() : this(1);

              void log() {
                print(radius);
              }
            }
            """.trimIndent()
        )
    }

    @Test
    fun `test primary constructor with a super parameter and an initializer`() {
        val clazz = ClassSpec.builder("Dog")
            .superClass(ClassName("Animal"))
            .primaryConstructor(
                PrimaryConstructorSpec.builder()
                    .parameter(ParameterSpec.positional("name").superParameter().build())
                    .parameter(ParameterSpec.positional("age", INTEGER).declaring(FINAL).build())
                    .addCode("assert(age >= 0)")
                    .build()
            )
            .build()
        clazz.verifyDartOutputIn(
            """
            |class Animal(final String name);
            |
            |$GENERATED_SOURCE
            """.trimMargin(),
            """
            class Dog(super.name, final int age) extends Animal {
              this : assert(age >= 0);
            }
            """.trimIndent()
        )
    }

    @Test
    fun `test enum with a primary constructor`() {
        val enum = EnumSpec.builder("Color")
            .entry(EnumEntrySpec.builder("red").parameter(EnumParameterSpec.positional("%L", 1)).build())
            .entry(EnumEntrySpec.builder("blue").parameter(EnumParameterSpec.positional("%L", 2)).build())
            .primaryConstructor(
                PrimaryConstructorSpec.builder()
                    .parameter(ParameterSpec.positional("hex", INTEGER).declaring(FINAL).build())
                    .build()
            )
            .build()
        enum.verifyDartOutput(
            """
            enum Color(final int hex) {
              red(1),
              blue(2)
            }
            """.trimIndent()
        )
    }

    @Test
    fun `test generic enum with initializer, optional parameter and other members`() {
        val enum = EnumSpec.builder("Size")
            .generic("T")
            .implements(ClassName("Sized"))
            .entry(EnumEntrySpec.builder("small").build())
            .entry(EnumEntrySpec.builder("big").parameter(EnumParameterSpec.positional("%L", 2)).build())
            .primaryConstructor(
                PrimaryConstructorSpec.builder()
                    .parameter(ParameterSpec.optional("width", INTEGER).declaring(FINAL).initializer("%L", 1).build())
                    .addCode("assert(width > 0)")
                    .build()
            )
            .function(FunctionSpec.builder("log").returns(VOID).addCode("print(width);").build())
            .build()
        enum.verifyDartOutputIn(
            """
            |abstract interface class Sized {}
            |
            |$GENERATED_SOURCE
            """.trimMargin(),
            """
            enum Size<T>([final int width = 1]) implements Sized {
              small,
              big(2);

              this : assert(width > 0);

              void log() {
                print(width);
              }
            }
            """.trimIndent()
        )
    }
}
