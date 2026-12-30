package net.theevilreaper.dartpoet.constructor

import net.theevilreaper.dartpoet.DartModifier
import net.theevilreaper.dartpoet.code.CodeBlock
import net.theevilreaper.dartpoet.code.CodeWriter
import net.theevilreaper.dartpoet.code.WriterHelper
import net.theevilreaper.dartpoet.code.buildCodeString
import net.theevilreaper.dartpoet.code.writer.ConstructorWriter
import net.theevilreaper.dartpoet.util.toImmutableList
import net.theevilreaper.dartpoet.util.toImmutableSet
import net.theevilreaper.dartpoet.parameter.ParameterChecker
import net.theevilreaper.dartpoet.parameter.ParameterContext
import net.theevilreaper.dartpoet.parameter.ParameterSpec
import net.theevilreaper.dartpoet.util.ALLOWED_CONSTRUCTOR_MODIFIERS
import net.theevilreaper.dartpoet.util.hasAllowedModifiers

/**
 * The [ConstructorSpec] holds all information about a constructor in Dart.
 * This class is the result of the [ConstructorBuilder] usage when the [ConstructorBuilder.build] method is used.
 * It does some specific checks to prevent invalid data at the point of creation
 * @param builder a reference from a [ConstructorBuilder] to get the data from it
 * @author theEvilReaper
 * @version 1.0.0
 * @since 1.0.0
 */
class ConstructorSpec internal constructor(
    builder: ConstructorBuilder
) : ConstructorBase, ParameterContext<ParameterSpec> by ParameterContext(builder.parameters) {
    internal val name = builder.name
    internal val named = builder.named
    internal val isNamed = named.orEmpty().trim().isNotEmpty()
    internal val isLambda = builder.lambda
    internal val initializer: CodeBlock = builder.initializer.build()
    internal val body: CodeBlock = builder.body.build()
    internal val annotations = builder.annotationData.annotations.toImmutableSet()
    internal val modifiers = builder.modifierData.modifiers.toImmutableSet()

    internal val docs = builder.docs.toImmutableList()

    init {
        hasAllowedModifiers(modifiers, ALLOWED_CONSTRUCTOR_MODIFIERS, "constructor")
        ParameterChecker.checkNoDeclaringParameters(parameters)
        check(!isLambda) {
            "A generative constructor can't use the arrow syntax. Use a factory constructor instead"
        }
        if (modifiers.contains(DartModifier.EXTERNAL)) {
            check(initializer.isEmpty()) { "An external constructor can't have an initializer" }
            check(body.isEmpty()) { "An external constructor can't have a body" }
            check(!modifiers.contains(DartModifier.CONST)) { "An external constructor can't be const" }
        }
        check(body.isEmpty() || !modifiers.contains(DartModifier.CONST)) { "A const constructor can't have a body" }
    }

    /**
     * Calls the [ConstructorWriter] to write the given data with the structure of an constructor into a [CodeWriter]
     * @param codeWriter the instance to a [CodeWriter] to append the data
     */
    internal fun write(codeWriter: CodeWriter) {
        WriterHelper.constructorWriter.write(this, codeWriter)
    }

    /**
     * Creates a textual representation of the [ConstructorSpec] with the given data
     * @return the [String] representation
     */
    override fun toString() = buildCodeString { write(this) }

    /**
     * Creates a new [ConstructorBuilder] reference from an existing [ConstructorSpec] object.
     * @return the created [ConstructorBuilder] instance
     */
    fun toBuilder(): ConstructorBuilder {
        val builder = ConstructorBuilder(this.name, this.named)
        builder.lambda = this.isLambda
        builder.annotationData.annotations.addAll(this.annotations)
        builder.modifierData.modifiers.addAll(this.modifiers)
        builder.parameters.addAll(this.parameters)

        if (this.initializer.isNotEmpty()) {
            builder.initializer.add(this.initializer)
        }

        if (this.body.isNotEmpty()) {
            builder.body.add(this.body)
        }

        builder.docs.addAll(this.docs)
        return builder
    }

    /**
     * The companion object contains some methods to create new instances for the [ConstructorSpec] creation over a [ConstructorBuilder].
     * @since 1.0.0
     * @author theEvilReaper
     */
    companion object {

        /**
         * Creates a new instance from the [ConstructorBuilder] with the given string for the name.
         * @param name the name for the constructor
         * @return the created instance of the [ConstructorBuilder]
         */
        @JvmStatic
        fun builder(name: String) = ConstructorBuilder(name)

        /**
         * Creates a new instance from the [ConstructorBuilder] to create a named constructor variant.
         * @param name the name for the constructor
         * @param methodName the methodName as [String] for the named constructor
         * @return the created instance of the [ConstructorBuilder]
         */
        @JvmStatic
        fun named(name: String, methodName: String) = ConstructorBuilder(name, methodName)
    }
}
