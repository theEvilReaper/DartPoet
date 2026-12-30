package net.theevilreaper.dartpoet.constructor.primary

import net.theevilreaper.dartpoet.code.CodeBlock
import net.theevilreaper.dartpoet.code.CodeWriter
import net.theevilreaper.dartpoet.code.LanguageFeature
import net.theevilreaper.dartpoet.code.buildCodeString
import net.theevilreaper.dartpoet.code.emitConstructorCode
import net.theevilreaper.dartpoet.parameter.ParameterContext
import net.theevilreaper.dartpoet.parameter.ParameterDeclaration
import net.theevilreaper.dartpoet.parameter.ParameterSpec
import net.theevilreaper.dartpoet.util.ParameterHelper
import net.theevilreaper.dartpoet.util.escapeIfNecessary
import net.theevilreaper.dartpoet.util.parameter.ParameterData

/**
 * The [PrimaryConstructorSpec] represents a primary constructor, which is written in the header of a class or an enum.
 * It requires Dart 3.13 or newer.
 * More information can be found in the [documentation](https://dart.dev/language/primary-constructors) from dart.
 * @param builder the builder which contains the data
 * @since 2.9.0
 * @author theEvilReaper
 */
class PrimaryConstructorSpec internal constructor(
    builder: PrimaryConstructorBuilder
) : ParameterContext<ParameterSpec> by ParameterContext(builder.parameters) {
    internal val named: String? = builder.named
    internal val isConst: Boolean = builder.isConst
    internal val initializer: CodeBlock = builder.initializer.build()
    internal val body: CodeBlock = builder.body.build()

    /**
     * Returns true when the constructor has an initializer list or a body, which are written inside the class.
     */
    internal val hasCode: Boolean = initializer.isNotEmpty() || body.isNotEmpty()

    init {
        named?.escapeIfNecessary()
        val duplicates = parameters.groupBy { it.name }.filterValues { it.size > 1 }.keys
        check(duplicates.isEmpty()) {
            "A primary constructor can't have parameters with the same name: $duplicates"
        }
        if (isConst) {
            check(body.isEmpty()) { "A const primary constructor can't have a body" }
            val varParameters = parameters.filter { it.declaration == ParameterDeclaration.VAR }.map { it.name }
            check(varParameters.isEmpty()) {
                "A const primary constructor can't declare a var parameter: $varParameters"
            }
        }
    }

    /**
     * Writes the name and the parameters, which are part of the class header.
     * @param writer the [CodeWriter] to write to
     */
    internal fun writeHeader(writer: CodeWriter) {
        writer.requireFeature(LanguageFeature.PRIMARY_CONSTRUCTORS)
        if (named != null) {
            writer.emit(".")
            writer.emit(named)
        }
        ParameterHelper.writeParameters(ParameterData.of(this), writer)
    }

    /**
     * Writes the `this` part with the initializer list and the body, which is located inside the class.
     * @param writer the [CodeWriter] to write to
     */
    internal fun writeCode(writer: CodeWriter) {
        writer.emit("this")
        writer.emitConstructorCode(initializer, body)
    }

    /**
     * Returns the part of the constructor which is written in the class header.
     * @return the name and the parameters as string
     */
    override fun toString() = buildCodeString { writeHeader(this) }

    /**
     * Creates a new [PrimaryConstructorBuilder] with the data from the spec.
     * @return the created builder
     */
    fun toBuilder(): PrimaryConstructorBuilder {
        val builder = PrimaryConstructorBuilder(named)
        builder.isConst = isConst
        builder.parameters.addAll(parameters)
        if (initializer.isNotEmpty()) builder.initializer.add(initializer)
        if (body.isNotEmpty()) builder.body.add(body)
        return builder
    }

    /**
     * Contains the methods to create a new [PrimaryConstructorBuilder].
     */
    companion object {

        /**
         * Creates a builder for an unnamed primary constructor.
         * @return the created builder
         */
        @JvmStatic
        fun builder() = PrimaryConstructorBuilder()

        /**
         * Creates a builder for a named primary constructor, like `class Point.of(final int x);`.
         * @param name the name of the constructor
         * @return the created builder
         */
        @JvmStatic
        fun named(name: String) = PrimaryConstructorBuilder(name)
    }
}
