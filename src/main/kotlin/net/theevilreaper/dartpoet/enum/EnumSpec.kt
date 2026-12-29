package net.theevilreaper.dartpoet.enum

import net.theevilreaper.dartpoet.DartModifier
import net.theevilreaper.dartpoet.annotation.AnnotationSpec
import net.theevilreaper.dartpoet.code.CodeBlock
import net.theevilreaper.dartpoet.code.CodeWriter
import net.theevilreaper.dartpoet.code.WriterHelper
import net.theevilreaper.dartpoet.code.buildCodeString
import net.theevilreaper.dartpoet.constructor.ConstructorBase
import net.theevilreaper.dartpoet.constructor.primary.PrimaryConstructorChecker
import net.theevilreaper.dartpoet.constructor.primary.PrimaryConstructorSpec
import net.theevilreaper.dartpoet.function.FunctionSpec
import net.theevilreaper.dartpoet.operator.DartOperatorSpec
import net.theevilreaper.dartpoet.parameter.ParameterDeclaration
import net.theevilreaper.dartpoet.property.PropertySpec
import net.theevilreaper.dartpoet.property.consts.ConstantPropertySpec
import net.theevilreaper.dartpoet.spec.TypeSpec
import net.theevilreaper.dartpoet.type.TypeName
import net.theevilreaper.dartpoet.util.toImmutableList
import net.theevilreaper.dartpoet.util.toImmutableSet

/**
 * An [EnumSpec] represents an enum declaration in Dart.
 * It implements [TypeSpec] so it can be used anywhere a top-level type declaration is expected.
 *
 * @author theEvilReaper
 * @since 2.4.0
 */
class EnumSpec internal constructor(
    builder: EnumBuilder
) : TypeSpec {
    override val name: String = builder.name
    val entries: List<EnumEntrySpec> = builder.entries.toImmutableList()
    val mixins: List<TypeName> = builder.mixins.toImmutableList()
    val interfaces: List<TypeName> = builder.interfaces.toImmutableList()
    val genericCasts: Set<TypeName> = builder.genericCasts.toImmutableSet()
    val properties: Set<PropertySpec> = builder.properties.toImmutableSet()
    internal val primaryConstructor: PrimaryConstructorSpec? = builder.primaryConstructor
    val constructors: Set<ConstructorBase> = builder.constructors.toImmutableSet()
    val functions: Set<FunctionSpec> = builder.functions.toImmutableSet()
    val operators: Set<DartOperatorSpec> = builder.operators.toImmutableSet()
    val constants: Set<ConstantPropertySpec> = builder.constants.toImmutableSet()
    val annotations: Set<AnnotationSpec> = builder.classMetaData.annotations.toImmutableSet()
    val modifiers: Set<DartModifier> = builder.classMetaData.modifiers.toImmutableSet()
    val endsWithNewLine: Boolean = builder.endWithNewLine
    internal val docs: List<CodeBlock> = builder.docs.toImmutableList()

    internal val hasNoContent: Boolean
        get() = properties.isEmpty() && constructors.isEmpty() && functions.isEmpty() && operators.isEmpty() && constants.isEmpty() && primaryConstructor?.hasCode != true

    init {
        check(name.isNotBlank() && !name.contains(" ")) { "The enum name can not be empty or contain whitespaces" }
        check(entries.isNotEmpty()) { "An enum requires at least one enum entry" }

        check(entries.size == entries.distinctBy { it.name }.size) {
            "Duplicate enum entry name(s) found: ${entries.groupingBy { it.name }.eachCount().filterValues { it > 1 }.keys}"
        }

        val invalidModifiers = modifiers.filter { it != DartModifier.PUBLIC && it != DartModifier.PRIVATE }
        check(invalidModifiers.isEmpty()) {
            "Enums only support PUBLIC or PRIVATE modifiers, but got: $invalidModifiers"
        }

        if (primaryConstructor != null) {
            checkPrimaryConstructor(primaryConstructor)
        } else {
            val propertiesSize = properties.size
            entries.forEach {
                if (propertiesSize > 0 || it.parameters.isNotEmpty()) {
                    check(it.parameters.size == propertiesSize) {
                        "The entries from the enum property must have the same size"
                    }
                }
            }
        }

        check(mixins.size == mixins.distinct().size) {
            "Duplicate mixin type(s) found: ${mixins.groupingBy { it }.eachCount().filterValues { it > 1 }.keys}"
        }

        check(interfaces.size == interfaces.distinct().size) {
            "Duplicate interface type(s) found: ${interfaces.groupingBy { it }.eachCount().filterValues { it > 1 }.keys}"
        }

        check(operators.size == operators.distinctBy { it.operator }.size) {
            "Duplicate operator(s) found: ${operators.groupingBy { it.operator }.eachCount().filterValues { it > 1 }.map { it.key.symbol }}"
        }
    }

    /**
     * Checks that the primary constructor fits to the entries and the other members of the enum.
     * @param primary the primary constructor to check
     */
    private fun checkPrimaryConstructor(primary: PrimaryConstructorSpec) {
        check(primary.body.isEmpty() && primary.parameters.none { it.declaration == ParameterDeclaration.VAR }) {
            "The primary constructor of an enum can't have a body or var parameters"
        }
        PrimaryConstructorChecker.check(primary, constructors, properties)

        // With more than one constructor it is not known which one is used by an entry
        if (constructors.isNotEmpty()) return
        val allowedArguments = primary.normalParameters.size + primary.requiredParameters.size..primary.parameters.size
        val invalidEntries = entries.filter { it.parameters.size !in allowedArguments }.map { it.name }
        check(invalidEntries.isEmpty()) {
            "The arguments of these enum entries don't match the primary constructor: $invalidEntries"
        }
    }

    override fun write(codeWriter: CodeWriter) {
        WriterHelper.enumWriter.write(this, codeWriter)
    }

    override fun toString(): String = buildCodeString { write(this) }

    fun toBuilder(): EnumBuilder {
        val builder = EnumBuilder(this.name)
        builder.entries.addAll(this.entries)
        builder.mixins.addAll(this.mixins)
        builder.interfaces.addAll(this.interfaces)
        builder.genericCasts.addAll(this.genericCasts)
        builder.properties.addAll(this.properties)
        builder.primaryConstructor = this.primaryConstructor
        builder.constructors.addAll(this.constructors)
        builder.functions.addAll(this.functions)
        builder.operators.addAll(this.operators)
        builder.constants.addAll(this.constants)
        builder.classMetaData.annotations.addAll(this.annotations)
        builder.classMetaData.modifiers.addAll(this.modifiers)
        builder.endWithNewLine = this.endsWithNewLine
        builder.docs.addAll(this.docs)
        return builder
    }

    companion object {
        @JvmStatic
        fun builder(name: String) = EnumBuilder(name)

        @JvmStatic
        fun builder(name: String, vararg modifiers: DartModifier) = EnumBuilder(name, *modifiers)
    }
}
