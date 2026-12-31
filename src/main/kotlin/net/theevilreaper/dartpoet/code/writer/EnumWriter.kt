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
import net.theevilreaper.dartpoet.constructor.primary.PrimaryConstructorMembers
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
        val typeName = StringHelper.ensureVariableNameWithPrivateModifier(spec.name, spec.modifiers.contains(PRIVATE))
        val members = PrimaryConstructorMembers.of(
            writer,
            typeName,
            spec.primaryConstructor,
            isConst = true,
            spec.properties,
            spec.constructors
        )

        emitDocumentation(spec.docs, writer)
        spec.annotations.emitAnnotations(writer, inLineAnnotations = false)
        writeEnumHeader(typeName, writer)
        writeGenericArguments(spec, writer)
        members.primaryConstructor?.writeHeader(writer)
        writeInheritance(spec, writer)
        writeEnumBody(spec, members, writer)
    }

    private fun writeEnumHeader(typeName: String, writer: CodeWriter) {
        writer.emitCode("%L", "enum")
        writer.emitSpace()
        writer.emit(typeName)
    }

    private fun writeGenericArguments(spec: EnumSpec, writer: CodeWriter) {
        writer.emitGenericTypeArguments(spec.genericCasts)
    }

    private fun writeInheritance(spec: EnumSpec, writer: CodeWriter) {
        writer.emitTypeClause("with", spec.mixins)
        writer.emitTypeClause("implements", spec.interfaces)
    }

    private fun writeEnumBody(
        spec: EnumSpec,
        members: PrimaryConstructorMembers,
        writer: CodeWriter
    ) = writer.emitTypeBody(
        constants = spec.constants,
        properties = members.properties,
        primaryConstructor = members.primaryConstructor,
        constructors = members.constructors,
        functions = spec.functions,
        operators = spec.operators,
        endsWithNewLine = spec.endsWithNewLine
    ) {
        writer.emitEnumEntries(spec.entries, endsWithSemicolon = !spec.hasNoContent || members.constructors.isNotEmpty())
    }
}
