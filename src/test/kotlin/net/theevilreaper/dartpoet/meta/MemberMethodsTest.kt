package net.theevilreaper.dartpoet.meta

import net.theevilreaper.dartpoet.clazz.ClassBuilder
import net.theevilreaper.dartpoet.clazz.ClassSpec
import net.theevilreaper.dartpoet.constructor.ConstructorSpec
import net.theevilreaper.dartpoet.enum.EnumBuilder
import net.theevilreaper.dartpoet.extension.ExtensionBuilder
import net.theevilreaper.dartpoet.extension.ExtensionSpec
import net.theevilreaper.dartpoet.extension.type.ExtensionTypeBuilder
import net.theevilreaper.dartpoet.extension.type.ExtensionTypeSpec
import net.theevilreaper.dartpoet.function.FunctionSpec
import net.theevilreaper.dartpoet.mixin.MixinBuilder
import net.theevilreaper.dartpoet.mixin.MixinSpec
import net.theevilreaper.dartpoet.operator.DartOperatorSpec
import net.theevilreaper.dartpoet.operator.UnaryOperator
import net.theevilreaper.dartpoet.parameter.ParameterSpec
import net.theevilreaper.dartpoet.property.PropertySpec
import net.theevilreaper.dartpoet.property.consts.ConstantPropertySpec
import net.theevilreaper.dartpoet.type.ClassName
import net.theevilreaper.dartpoet.type.INTEGER
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import java.util.stream.Stream

@DisplayName("Test the shared methods to add members")
class MemberMethodsTest {

    companion object {

        private val function = FunctionSpec.builder("run").addCode("run();").build()
        private val operator = DartOperatorSpec.builder(UnaryOperator.NEGATE)
            .returnType(INTEGER)
            .addCode("return 1;")
            .build()
        private val property = PropertySpec.builder("size", INTEGER).build()
        private val constant = ConstantPropertySpec.classConst("limit", INTEGER).initWith("%L", 1).build()

        private fun newClass() = ClassSpec.builder("Test")
        private fun newEnum() = EnumBuilder("Test")
        private fun newMixin() = MixinSpec.builder("Test")
        private fun newExtension() = ExtensionSpec.builder("Test", ClassName("Object"))
        private fun newExtensionType() =
            ExtensionTypeSpec.builder("Test", ParameterSpec.positional("value", INTEGER).build())

        @JvmStatic
        private fun functionBuilders(): Stream<FunctionMethods<*>> =
            Stream.of(newClass(), newEnum(), newMixin(), newExtension(), newExtensionType())

        @JvmStatic
        private fun propertyBuilders(): Stream<PropertyMethods<*>> =
            Stream.of(newClass(), newEnum(), newMixin(), newExtensionType())
    }

    @ParameterizedTest
    @MethodSource("functionBuilders")
    fun `test functions and operators`(builder: FunctionMethods<*>) {
        builder.function(function)
        builder.function { function }
        builder.functions(function, function)
        builder.functions(listOf(function, function))
        builder.operator(operator)
        builder.operator { operator }
        builder.operators(operator, operator)
        builder.operators(listOf(operator, operator))

        val (functions, operators) = when (builder) {
            is ClassBuilder -> builder.functionStack to builder.operatorStack
            is EnumBuilder -> builder.functions to builder.operators
            is MixinBuilder -> builder.functions to builder.operators
            is ExtensionBuilder -> builder.functionStack to builder.operatorStack
            is ExtensionTypeBuilder -> builder.functions to builder.operators
            else -> error("Unknown builder: $builder")
        }
        assertEquals(List(6) { function }, functions)
        assertEquals(List(6) { operator }, operators)
    }

    @ParameterizedTest
    @MethodSource("propertyBuilders")
    fun `test properties and constants`(builder: PropertyMethods<*>) {
        builder.property(property)
        builder.property { property }
        builder.properties(property, property)
        builder.properties(listOf(property, property))
        builder.constant(constant)
        builder.constant { constant }
        builder.constants(constant, constant)
        builder.constants(listOf(constant, constant))

        val (properties, constants) = when (builder) {
            is ClassBuilder -> builder.propertyStack to builder.constantStack
            is EnumBuilder -> builder.properties to builder.constants
            is MixinBuilder -> builder.properties to builder.constants
            is ExtensionTypeBuilder -> builder.properties to builder.constants
            else -> error("Unknown builder: $builder")
        }
        assertEquals(List(6) { property }, properties)
        assertEquals(setOf(constant), constants)
    }

    @Test
    fun `test class with multiple constructors`() {
        val spec = newClass()
            .constructors(
                ConstructorSpec.builder("Test").build(),
                ConstructorSpec.named("Test", "empty").build()
            )
            .build()
        assertEquals(2, spec.constructors.size)
    }
}
