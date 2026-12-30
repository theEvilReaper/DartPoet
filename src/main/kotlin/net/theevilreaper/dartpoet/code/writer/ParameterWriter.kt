package net.theevilreaper.dartpoet.code.writer

import net.theevilreaper.dartpoet.DartModifier
import net.theevilreaper.dartpoet.code.*
import net.theevilreaper.dartpoet.code.emitAnnotations
import net.theevilreaper.dartpoet.parameter.ParameterSpec
import net.theevilreaper.dartpoet.parameter.ParameterType
import net.theevilreaper.dartpoet.util.EMPTY_STRING

/**
 * The ParameterWriter is used to write each parameter.
 * @author theEvilReaper
 * @version 1.0.0
 * @since 1.0.0
 */
internal class ParameterWriter : Writeable<ParameterSpec>, InitializerAppender<ParameterSpec> {

    /**
     * The method contains the main logic to write a [ParameterSpec] to code.
     * It should be noted that the writer doesn't check whether the spec contains errors.
     * This would be done when the spec is being created
     */
    override fun write(spec: ParameterSpec, writer: CodeWriter) = write(spec, writer, writeInitializer = true)

    /**
     * Writes a [ParameterSpec] to code, optionally suppressing its initializer.
     * A Dart function type (as used by [net.theevilreaper.dartpoet.function.typedef.function.FunctionTypeDefSpec])
     * can't declare default parameter values, unlike a real function or constructor declaration.
     * @param spec the [ParameterSpec] to write
     * @param writer the [CodeWriter] to write the parameter to
     * @param writeInitializer whether the parameter's initializer, if present, should be written
     */
    fun write(spec: ParameterSpec, writer: CodeWriter, writeInitializer: Boolean) {
        val isNamed = spec.type == ParameterType.NAMED || spec.type == ParameterType.REQUIRED
        if (isNamed && spec.name.startsWith(DartModifier.PRIVATE.identifier)) {
            writer.requireFeature(LanguageFeature.PRIVATE_NAMED_PARAMETERS)
        }

        spec.annotations.emitAnnotations(writer, endWithNewLine = false)

        if (spec.type == ParameterType.REQUIRED) {
            writer.emit(DartModifier.REQUIRED.identifier)
            writer.emitSpace()
        }

        if (spec.coVariant) {
            writer.emit(DartModifier.CO_VARIANT.identifier)
            writer.emitSpace()
        }

        if (spec.declaration != null) {
            writer.emit(spec.declaration.keyword)
            writer.emitSpace()
        }

        if (spec.typeName != null) {
            writer.emitCode("%T", spec.typeName)
        }
        val emitNullable = if (spec.isNullable && spec.typeName != null) "?·" else if (spec.typeName != null) "·" else EMPTY_STRING
        writer.emit(emitNullable)
        if (spec.hasNoTypeName && spec.declaration == null) {
            writer.emit(if (spec.isSuperParameter) "super." else "this.")
        }
        writer.emit(spec.name)

        if (writeInitializer) {
            writeInitBlock(spec, writer)
        }
    }

    /**
     * Writes the initializer block for the given [ParameterSpec].
     * @param spec the spec to write
     * @param writer the writer to append the data
     */
    override fun writeInitBlock(spec: ParameterSpec, writer: CodeWriter, isConstantContext: Boolean) {
        val initBlock = spec.initializer ?: CodeBlock.EMPTY
        if (initBlock.isEmpty()) return
        if (spec.isNamed && !spec.hasInitializer) return
        writer.emitSpace()
        writer.emit("=")
        writer.emitSpace()
        writer.emitCode(initBlock, isConstantContext)
    }
}
