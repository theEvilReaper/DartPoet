package net.theevilreaper.dartpoet.constructor.primary

import net.theevilreaper.dartpoet.DartModifier
import net.theevilreaper.dartpoet.code.CodeWriter
import net.theevilreaper.dartpoet.code.LanguageFeature
import net.theevilreaper.dartpoet.constructor.ConstructorBase
import net.theevilreaper.dartpoet.constructor.ConstructorBuilder
import net.theevilreaper.dartpoet.constructor.ConstructorSpec
import net.theevilreaper.dartpoet.parameter.ParameterBuilder
import net.theevilreaper.dartpoet.parameter.ParameterDeclaration
import net.theevilreaper.dartpoet.parameter.ParameterSpec
import net.theevilreaper.dartpoet.property.PropertySpec
import net.theevilreaper.dartpoet.type.DYNAMIC

/**
 * Contains the members of a type which depend on its primary constructor.
 * If the language version doesn't support primary constructors, the constructor is replaced by normal fields and a
 * normal constructor. Both variants have the same meaning in Dart.
 *
 * @param primaryConstructor the primary constructor to write, or `null` if there is none or if it was replaced
 * @param properties the properties to write
 * @param constructors the constructors to write
 * @author theEvilReaper
 * @since 2.9.0
 */
internal class PrimaryConstructorMembers private constructor(
    val primaryConstructor: PrimaryConstructorSpec?,
    val properties: Set<PropertySpec>,
    val constructors: Set<ConstructorBase>
) {

    companion object {

        /**
         * Creates the members for the language version of the given writer.
         * @param writer the writer which knows the language version
         * @param typeName the name of the type which contains the constructor
         * @param primaryConstructor the primary constructor of the type
         * @param isConst whether the constructor is const
         * @param properties the properties of the type
         * @param constructors the other constructors of the type
         * @return the created members
         * @throws IllegalStateException if the primary constructor can't be replaced for an older version
         */
        fun of(
            writer: CodeWriter,
            typeName: String,
            primaryConstructor: PrimaryConstructorSpec?,
            isConst: Boolean,
            properties: Set<PropertySpec>,
            constructors: Set<ConstructorBase>
        ): PrimaryConstructorMembers {
            if (primaryConstructor == null || writer.supports(LanguageFeature.PRIMARY_CONSTRUCTORS)) {
                return PrimaryConstructorMembers(primaryConstructor, properties, constructors)
            }

            // Only a primary constructor allows fields to use its parameters
            if (properties.any { it.usesParameterOf(primaryConstructor) }) {
                writer.requireFeature(LanguageFeature.PRIMARY_CONSTRUCTORS)
            }

            val fields = primaryConstructor.parameters.filter { it.declaration != null }.map { it.toProperty() }
            val constructor = primaryConstructor.toConstructor(typeName, isConst)
            return PrimaryConstructorMembers(null, fields.toSet() + properties, setOf(constructor) + constructors)
        }

        private fun PropertySpec.usesParameterOf(primaryConstructor: PrimaryConstructorSpec): Boolean {
            if (DartModifier.STATIC in modifiers || DartModifier.LATE in modifiers) return false
            val names = Regex("\\w+").findAll(initBlock.toString()).map { it.value }.toSet()
            return primaryConstructor.parameters.any { it.name in names }
        }

        private fun ParameterSpec.toProperty(): PropertySpec {
            val builder = PropertySpec.builder(name, typeName ?: DYNAMIC)
                .annotations(*annotations.toTypedArray())
            if (isNullable) builder.nullable()
            if (coVariant) builder.modifier(DartModifier.CO_VARIANT)
            if (declaration == ParameterDeclaration.FINAL) builder.modifier(DartModifier.FINAL)
            return builder.build()
        }

        /**
         * Replaces a parameter which declares a field, like `final int x`, with `this.x`.
         */
        private fun ParameterSpec.toFieldParameter(): ParameterSpec {
            if (declaration == null) return this
            val builder = ParameterBuilder(name, type, typeName = null)
                .annotations(*annotations.toTypedArray())
            builder.initializer = initializer
            return builder.build()
        }

        private fun PrimaryConstructorSpec.toConstructor(typeName: String, isConst: Boolean): ConstructorSpec {
            val builder = ConstructorBuilder(typeName, named)
                .parameters(*parameters.map { it.toFieldParameter() }.toTypedArray())
                .addCode(initializer)
                .addBody(body)
            if (isConst) builder.modifier(DartModifier.CONST)
            return builder.build()
        }
    }
}
