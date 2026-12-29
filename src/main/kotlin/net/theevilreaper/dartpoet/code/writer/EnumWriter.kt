package net.theevilreaper.dartpoet.code.writer

import net.theevilreaper.dartpoet.DartModifier.PRIVATE
import net.theevilreaper.dartpoet.code.CodeWriter
import net.theevilreaper.dartpoet.code.DocumentationAppender
import net.theevilreaper.dartpoet.code.Writeable
import net.theevilreaper.dartpoet.code.emitAnnotations
import net.theevilreaper.dartpoet.code.emitEnumEntries
import net.theevilreaper.dartpoet.code.emitGenericTypeArguments
import net.theevilreaper.dartpoet.code.emitTypeBody
import net.theevilreaper.dartpoet.code.emitTypeClause
import net.theevilreaper.dartpoet.enum.EnumSpec
import net.theevilreaper.dartpoet.util.StringHelper

/**
 * The [EnumWriter] contains the logic to write an [EnumSpec] to a [CodeWriter].
 *
 * @version 1.0.0
 * @since 2.4.0
 * @author theEvilReaper
 */
internal class EnumWriter : Writeable<EnumSpec>, DocumentationAppender {

    /**
     * Writes the given [EnumSpec] to a [CodeWriter] instance.
     *
     * @param spec the [EnumSpec] which contains all data for the enum
     * @param writer the [CodeWriter] instance to append the generated code into
     */
    override fun write(spec: EnumSpec, writer: CodeWriter) {
        emitDocumentation(spec.docs, writer)
        spec.annotations.emitAnnotations(writer, inLineAnnotations = false)
        writeEnumHeader(spec, writer)
        writeGenericArguments(spec, writer)
        spec.primaryConstructor?.writeHeader(writer)
        writeInheritance(spec, writer)
        writeEnumBody(spec, writer)
    }

    private fun writeEnumHeader(spec: EnumSpec, writer: CodeWriter) {
        writer.emitCode("%L", "enum")
        writer.emitSpace()
        writer.emit(StringHelper.ensureVariableNameWithPrivateModifier(spec.name, spec.modifiers.contains(PRIVATE)))
    }

    private fun writeGenericArguments(spec: EnumSpec, writer: CodeWriter) {
        writer.emitGenericTypeArguments(spec.genericCasts)
    }

    private fun writeInheritance(spec: EnumSpec, writer: CodeWriter) {
        writer.emitTypeClause("with", spec.mixins)
        writer.emitTypeClause("implements", spec.interfaces)
    }

    private fun writeEnumBody(spec: EnumSpec, writer: CodeWriter) = writer.emitTypeBody(
        constants = spec.constants,
        properties = spec.properties,
        primaryConstructor = spec.primaryConstructor,
        constructors = spec.constructors,
        functions = spec.functions,
        operators = spec.operators,
        endsWithNewLine = spec.endsWithNewLine
    ) {
        writer.emitEnumEntries(spec.entries, endsWithSemicolon = !spec.hasNoContent)
    }
}
