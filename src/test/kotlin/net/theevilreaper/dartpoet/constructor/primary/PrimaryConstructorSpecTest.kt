package net.theevilreaper.dartpoet.constructor.primary

import net.theevilreaper.dartpoet.DartModifier
import net.theevilreaper.dartpoet.clazz.ClassBuilder
import net.theevilreaper.dartpoet.clazz.ClassSpec
import net.theevilreaper.dartpoet.constructor.ConstructorSpec
import net.theevilreaper.dartpoet.constructor.factory.FactorySpec
import net.theevilreaper.dartpoet.enum.EnumBuilder
import net.theevilreaper.dartpoet.enum.EnumEntrySpec
import net.theevilreaper.dartpoet.enum.EnumSpec
import net.theevilreaper.dartpoet.extension.type.ExtensionTypeSpec
import net.theevilreaper.dartpoet.function.FunctionSpec
import net.theevilreaper.dartpoet.function.typedef.TypeDef
import net.theevilreaper.dartpoet.operator.BinaryOperator
import net.theevilreaper.dartpoet.operator.DartOperatorSpec
import net.theevilreaper.dartpoet.parameter.ParameterDeclaration.FINAL
import net.theevilreaper.dartpoet.parameter.ParameterDeclaration.VAR
import net.theevilreaper.dartpoet.parameter.ParameterSpec
import net.theevilreaper.dartpoet.property.PropertySpec
import net.theevilreaper.dartpoet.type.ClassName
import net.theevilreaper.dartpoet.type.FunctionTypeName
import net.theevilreaper.dartpoet.type.INTEGER
import net.theevilreaper.dartpoet.type.VOID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.util.stream.Stream

@DisplayName("Test primary constructor spec creation")
class PrimaryConstructorSpecTest {

    private companion object {

        private val FINAL_X = ParameterSpec.positional("x", INTEGER).declaring(FINAL).build()

        private fun primary(): PrimaryConstructorSpec = PrimaryConstructorSpec.builder().parameter(FINAL_X).build()

        private fun point(): ClassBuilder = ClassSpec.builder("Point").primaryConstructor(primary())

        private fun enum(entry: String): EnumBuilder = EnumSpec.builder("Color").entry(EnumEntrySpec.builder(entry).build())

        private fun case(message: String, block: () -> Any): Arguments = Arguments.of(block, message)

        @JvmStatic
        private fun invalidSpecs(): Stream<Arguments> = Stream.of(
            case("A const primary constructor can't have a body") {
                PrimaryConstructorSpec.builder().const().addBody("init();").build()
            },
            case("A const primary constructor can't declare a var parameter: [x]") {
                PrimaryConstructorSpec.builder().const()
                    .parameter(ParameterSpec.positional("x", INTEGER).declaring(VAR).build()).build()
            },
            case("A primary constructor can't have parameters with the same name: [x]") {
                PrimaryConstructorSpec.builder().parameters(FINAL_X, FINAL_X).build()
            },
            case("The given name 'a b' is not a valid Dart identifier.") {
                PrimaryConstructorSpec.named("a b").build()
            },
            case("A super parameter can't declare a field") {
                ParameterSpec.positional("x").superParameter().declaring(FINAL).build()
            },
            case("A final parameter can't be covariant") {
                ParameterSpec.positional("x", INTEGER).coVariant(true).declaring(FINAL).build()
            },
            case("Only a class can have a primary constructor") {
                ClassSpec.anonymousClassBuilder().primaryConstructor(primary()).build()
            },
            case("The primary constructor of a mixin class can't have parameters or code") {
                point().modifier(DartModifier.MIXIN).build()
            },
            case("Other constructors must redirect to the primary constructor: [Point.zero]") {
                point().constructor(ConstructorSpec.named("Point", "zero").addCode("y = 0").build()).build()
            },
            case("The type already has a primary constructor with the same name") {
                point().constructor(ConstructorSpec.builder("Point").addCode("this(1)").build()).build()
            },
            case("The type already has a primary constructor with the same name") {
                point().constructor(FactorySpec.builder(ClassName("Point")).addCode("return Point(1);").build()).build()
            },
            case("The primary constructor of an enum can't have a body or var parameters") {
                enum("red").primaryConstructor(PrimaryConstructorSpec.builder().addBody("init();").build()).build()
            },
            case("The primary constructor of an enum can't have a body or var parameters") {
                enum("red").primaryConstructor(
                    PrimaryConstructorSpec.builder()
                        .parameter(ParameterSpec.optional("x", INTEGER).declaring(VAR).initializer("1").build()).build()
                ).build()
            },
            case("The arguments of these enum entries don't match the primary constructor: [red]") {
                enum("red").primaryConstructor(primary()).build()
            },
            case("Other constructors must redirect to the primary constructor: [Color.zero]") {
                enum("red").primaryConstructor(primary())
                    .constructor(ConstructorSpec.named("Color", "zero").addCode("y = 0").build()).build()
            },
            case("The primary constructor already declares these properties: [x]") {
                point().property(PropertySpec.builder("x", INTEGER).build()).build()
            },
        )

        private const val DECLARING_MESSAGE = "Only a primary constructor can have declaring parameters, but got: [x]"

        @JvmStatic
        private fun declaringOutsidePrimaryConstructor(): Stream<Arguments> = Stream.of(
            case(DECLARING_MESSAGE) { ConstructorSpec.builder("Point").parameter(FINAL_X).build() },
            case(DECLARING_MESSAGE) {
                FactorySpec.builder(ClassName("Point")).parameter(FINAL_X).addCode("return a;").build()
            },
            case(DECLARING_MESSAGE) { FunctionSpec.builder("run").returns(VOID).parameter(FINAL_X).build() },
            case(DECLARING_MESSAGE) {
                DartOperatorSpec.builder(BinaryOperator.PLUS).returnType(INTEGER).parameter(FINAL_X)
                    .addCode("return 1;").build()
            },
            case(DECLARING_MESSAGE) { TypeDef.function("Run").returns(VOID).parameter(FINAL_X).build() },
            case(DECLARING_MESSAGE) { FunctionTypeName.builder().parameter(FINAL_X).build() },
            case(DECLARING_MESSAGE) { ExtensionTypeSpec.builder("Id", FINAL_X).build() },
        )
    }

    @ParameterizedTest
    @MethodSource("invalidSpecs", "declaringOutsidePrimaryConstructor")
    fun `test invalid usage throws exception`(block: () -> Any, message: String) {
        val exception = assertThrows(RuntimeException::class.java) { block() }
        assertEquals(message, exception.message)
    }

    @Test
    fun `test class toBuilder keeps the primary constructor`() {
        val spec = point().build()
        assertEquals("class Point(final int x);", spec.toString())
        assertEquals(spec.toString(), spec.toBuilder().build().toString())
    }

    @Test
    fun `test primary constructor toBuilder keeps all data`() {
        val spec = PrimaryConstructorSpec.named("of")
            .parameter(FINAL_X)
            .addCode("assert(x > 0)")
            .addBody("init();")
            .build()
        val expected = "class Point.of(final int x) {\n  this : assert(x > 0) {\n    init();\n  }\n}"
        assertEquals(expected, ClassSpec.builder("Point").primaryConstructor(spec.toBuilder().build()).build().toString())
        val constSpec = PrimaryConstructorSpec.builder().const().parameter(FINAL_X).build().toBuilder().build()
        assertEquals("class const Point(final int x);", ClassSpec.builder("Point").primaryConstructor(constSpec).build().toString())
    }

    @Test
    fun `test toString returns the header part of the constructor`() {
        assertEquals("(final int x)", primary().toString())
        assertEquals(".of(final int x)", PrimaryConstructorSpec.named("of").parameter(FINAL_X).build().toString())
    }

    @Test
    fun `test parameter toBuilder keeps the declaration`() {
        assertEquals("final int x", FINAL_X.toBuilder().build().toString())
    }

    @Test
    fun `test enum toBuilder keeps the primary constructor`() {
        val spec = enum("red").primaryConstructor(PrimaryConstructorSpec.builder().build()).build()
        assertEquals("enum Color() {\n  red\n}", spec.toString())
        assertEquals(spec.toString(), spec.toBuilder().build().toString())
    }
}
