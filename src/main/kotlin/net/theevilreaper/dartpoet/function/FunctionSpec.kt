package net.theevilreaper.dartpoet.function

import net.theevilreaper.dartpoet.DartModifier
import net.theevilreaper.dartpoet.annotation.AnnotationSpec
import net.theevilreaper.dartpoet.code.CodeBlock
import net.theevilreaper.dartpoet.code.CodeWriter
import net.theevilreaper.dartpoet.code.WriterHelper
import net.theevilreaper.dartpoet.code.writer.FunctionWriter
import net.theevilreaper.dartpoet.code.buildCodeString
import net.theevilreaper.dartpoet.function.body.FunctionBodyType
import net.theevilreaper.dartpoet.parameter.ParameterChecker
import net.theevilreaper.dartpoet.parameter.ParameterSpec
import net.theevilreaper.dartpoet.type.ClassName
import net.theevilreaper.dartpoet.type.DYNAMIC
import net.theevilreaper.dartpoet.type.OBJECT
import net.theevilreaper.dartpoet.type.ParameterizedTypeName
import net.theevilreaper.dartpoet.type.TypeName
import net.theevilreaper.dartpoet.type.TypeVariableName
import net.theevilreaper.dartpoet.type.asTypeName
import net.theevilreaper.dartpoet.util.*
import net.theevilreaper.dartpoet.parameter.ParameterContext
import net.theevilreaper.dartpoet.util.toImmutableList
import net.theevilreaper.dartpoet.util.toImmutableSet
import java.lang.reflect.Type
import kotlin.reflect.KClass

/**
 * The spec class contains all relevant information about a function in dart.
 * A [FunctionWriter] instance read the data from it to write the data into the function structure from dart.
 * @param builder the builder instance to retrieve the data from
 * @author theEvilReaper
 * @since 1.0.0
 * @version 1.0.0
 */
class FunctionSpec internal constructor(
    builder: FunctionBuilder
) : ParameterContext<ParameterSpec> by ParameterContext(builder.parameters) {
    internal val name = builder.name
    internal val returnType: TypeName = builder.returnType
    internal val type: FunctionType = builder.type
    internal val methodAccessorType: MethodAccessorType? = builder.methodAccessorType
    internal val body: CodeBlock = builder.body.build()
    internal val isAsync: Boolean = builder.async
    internal val bodyType: FunctionBodyType = builder.bodyType
    internal val annotation: Set<AnnotationSpec> = builder.specData.annotations.toImmutableSet()
    internal val modifiers: Set<DartModifier> = builder.specData.modifiers.also {
        hasAllowedModifiers(it, ALLOWED_FUNCTION_MODIFIERS, "function")
    }.filter { it != DartModifier.PRIVATE && it != DartModifier.PUBLIC }.toImmutableSet()

    internal val isPrivate = builder.specData.modifiers.contains(DartModifier.PRIVATE)
    internal val genericCasts: List<TypeName> = builder.genericCasts.toImmutableList()
    internal val genericDeclaration by lazy { TypeVariableName.renderDeclarationList(genericCasts) }
    internal val docs = builder.docs.toImmutableList()

    internal val hasMethodAccessorType = methodAccessorType != null
    internal val hasSetterAccessor = hasMethodAccessorType && methodAccessorType == MethodAccessorType.SETTER

    init {
        ParameterChecker.checkNoDeclaringParameters(parameters)
        require(name.trim().isNotEmpty()) { "The name of a function can't be empty" }
        require(body.isEmpty() || !modifiers.contains(DartModifier.ABSTRACT)) { "An abstract method can't have a body" }
        require(body.isEmpty() || !modifiers.contains(DartModifier.EXTERNAL)) { "An external function can't have a body" }
        require(!(modifiers.contains(DartModifier.ABSTRACT) && modifiers.contains(DartModifier.EXTERNAL))) {
            "A function can't be both abstract and external"
        }
        require(!(type == FunctionType.SHORTEN && body.isEmpty())) { "Lambda can only be used with a body" }
        require(!(requiredParameters.isNotEmpty() && parametersWithDefaults.isNotEmpty())) { "A function can't have required and optional parameters" }

        if (bodyType != FunctionBodyType.NONE) {
            require(body.isNotEmpty()) {
                "A function with the ${bodyType.keyword} modifier must have a body"
            }
            require(methodAccessorType != MethodAccessorType.SETTER) {
                "A setter can't use the ${bodyType.keyword} modifier"
            }
        }

        if (bodyType.isGenerator) {
            require(type != FunctionType.SHORTEN) {
                "A generator function (${bodyType.keyword}) can't use the arrow syntax"
            }
            val expected = bodyType.expectedReturnType!!
            val rawName = returnType.rawTypeName()
            require(rawName == expected || rawName == OBJECT.name || returnType == DYNAMIC) {
                "A function with the ${bodyType.keyword} modifier must return $expected<T>, Object or dynamic, but was $returnType"
            }
        }
    }

    /**
     * Returns the name of the type without its type arguments, or null if the type has no plain name.
     */
    private fun TypeName.rawTypeName(): String? = when (this) {
        is ParameterizedTypeName -> rawTypeName
        is ClassName -> name
        else -> null
    }

    /**
     * Calls a [FunctionWriter] to append the content from a spec object to a [CodeWriter].
     * @param codeWriter the writer instance
     */
    internal fun write(codeWriter: CodeWriter) {
        WriterHelper.functionWriter.write(this, codeWriter)
    }

    /**
     * Creates a textual representation from the spec object.
     * @return the spec object as string
     */
    override fun toString() = buildCodeString { write(this) }

    /**
     * Creates a new [FunctionBuilder] reference from an existing [FunctionSpec] object.
     * @return the created [FunctionBuilder] instance
     */
    fun toBuilder(): FunctionBuilder {
        val builder = FunctionBuilder(this.name, this.returnType)
        builder.annotations(*this.annotation.toTypedArray())
        val updatedModifiers = if (isPrivate) modifiers + DartModifier.PRIVATE else modifiers
        builder.modifiers(*updatedModifiers.toTypedArray())
        builder.parameters.addAll(this.parameters)
        builder.type = this.type
        builder.async = this.isAsync
        builder.bodyType = this.bodyType
        builder.genericCasts.addAll(this.genericCasts)
        builder.methodAccessorType = this.methodAccessorType
        builder.body.formatParts.addAll(this.body.formatParts)
        builder.body.args.addAll(this.body.args)
        builder.docs.addAll(this.docs)
        return builder
    }

    /**
     * The companion object contains several factory methods to create a new instance of [FunctionSpec].
     * @since 1.0.0
     * @version 1.0.0
     * @see FunctionBuilder
     * @author theEvilReaper
     */
    companion object {

        /**
         * Creates a new instance of [FunctionBuilder] with the specified name.
         * The return type of the function is set to [Void] by default.
         * If you want to change the type use the [FunctionBuilder.returns] method.
         * @param name the name for the function
         * @return the created [FunctionBuilder] instance
         */
        @JvmStatic
        fun builder(name: String) = FunctionBuilder(name)

        /**
         * Creates a new instance of [FunctionBuilder] with the specified name and return type.
         * @param name the name for the function
         * @param returnType the return type of the function as [TypeName]
         * @return the created [FunctionBuilder] instance
         */
        @JvmStatic
        fun builder(name: String, returnType: TypeName) = FunctionBuilder(name, returnType)

        /**
         * Creates a new instance of [FunctionBuilder] with the specified name and return type.
         * @param name the name for the function
         * @param returnType the return type of the function as [ClassName]
         * @return the created [FunctionBuilder] instance
         */
        @JvmStatic
        fun builder(name: String, returnType: ClassName) = FunctionBuilder(name, returnType)

        /**
         * Creates a new instance of [FunctionBuilder] with the specified name and return type.
         * @param name the name for the function
         * @param returnType the return type of the function as [KClass]
         * @return the created [FunctionBuilder] instance
         */
        @JvmStatic
        fun builder(name: String, returnType: KClass<*>) = FunctionBuilder(name, returnType.asTypeName())

        /**
         * Creates a new instance of [FunctionBuilder] with the specified name and return type.
         * @param name the name for the function
         * @param returnType the return type of the function as [Type]
         * @return the created [FunctionBuilder] instance
         */
        @JvmStatic
        fun builder(name: String, returnType: Type) = FunctionBuilder(name, returnType.asTypeName())
    }
}
