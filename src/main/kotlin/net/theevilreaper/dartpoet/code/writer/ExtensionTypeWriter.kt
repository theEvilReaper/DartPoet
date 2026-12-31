package net.theevilreaper.dartpoet.code.writer

import net.theevilreaper.dartpoet.DartModifier.CONST
import net.theevilreaper.dartpoet.DartModifier.PRIVATE
import net.theevilreaper.dartpoet.code.CodeWriter
import net.theevilreaper.dartpoet.code.DocumentationAppender
import net.theevilreaper.dartpoet.code.LanguageFeature
import net.theevilreaper.dartpoet.code.Writeable
import net.theevilreaper.dartpoet.code.emitAnnotations
import net.theevilreaper.dartpoet.code.emitEmptyTypeBody
import net.theevilreaper.dartpoet.code.emitTypeBody
import net.theevilreaper.dartpoet.code.emitTypeClause
import net.theevilreaper.dartpoet.extension.type.ExtensionTypeSpec
import net.theevilreaper.dartpoet.type.TypeVariableName
import net.theevilreaper.dartpoet.util.COMMA_SEPARATOR
import net.theevilreaper.dartpoet.util.GREATER_THAN_SIGN
import net.theevilreaper.dartpoet.util.LESS_THAN_SIGN
import net.theevilreaper.dartpoet.util.StringHelper

/**
 * The [ExtensionTypeWriter] contains the logic to write an [ExtensionTypeSpec] to a [CodeWriter].
 * More information about extension types can be found in the [wiki](https://dart.dev/language/extension-types) from dart.
 *
 * @author theEvilReaper
 * @since 2.5.0
 */
internal class ExtensionTypeWriter : Writeable<ExtensionTypeSpec>, DocumentationAppender {

    override fun write(spec: ExtensionTypeSpec, writer: CodeWriter) {
        writer.requireFeature(LanguageFeature.EXTENSION_TYPES)
        emitDocumentation(spec.docs, writer)
        spec.annotations.emitAnnotations(writer, inLineAnnotations = false)
        writeHeader(spec, writer)
        writeGenericArguments(spec, writer)
        writeConstructorName(spec, writer)
        writeRepresentation(spec, writer)
        writeInheritance(spec, writer)

        if (spec.hasNoContent) {
            writer.emitEmptyTypeBody(spec.endsWithNewLine)
            return
        }

        writeBody(spec, writer)
    }

    private fun writeHeader(spec: ExtensionTypeSpec, writer: CodeWriter) {
        writer.emit("extension type")
        writer.emitSpace()

        if (spec.isConst) {
            writer.emit(CONST.identifier)
            writer.emitSpace()
        }

        writer.emit(StringHelper.ensureVariableNameWithPrivateModifier(spec.name, spec.modifiers.contains(PRIVATE)))
    }

    private fun writeGenericArguments(spec: ExtensionTypeSpec, writer: CodeWriter) {
        if (spec.genericCasts.isEmpty()) return
        val joinedGenerics = StringHelper.concatData(
            spec.genericCasts,
            prefix = LESS_THAN_SIGN,
            separator = COMMA_SEPARATOR,
            postfix = GREATER_THAN_SIGN
        ) { TypeVariableName.renderDeclaration(it) }
        writer.emitCode("%L", joinedGenerics)
    }

    private fun writeConstructorName(spec: ExtensionTypeSpec, writer: CodeWriter) {
        if (spec.constructorName == null) return
        writer.emit(".")
        writer.emit(spec.constructorName)
    }

    private fun writeRepresentation(spec: ExtensionTypeSpec, writer: CodeWriter) {
        writer.emit("(")
        spec.representationParameter.write(writer, writeInitializer = false)
        writer.emit(")")
    }

    private fun writeInheritance(spec: ExtensionTypeSpec, writer: CodeWriter) {
        writer.emitTypeClause("implements", spec.interfaces)
    }

    private fun writeBody(spec: ExtensionTypeSpec, writer: CodeWriter) = writer.emitTypeBody(
        constants = spec.constants,
        properties = spec.properties,
        functions = spec.functions,
        operators = spec.operators,
        endsWithNewLine = spec.endsWithNewLine
    )
}
