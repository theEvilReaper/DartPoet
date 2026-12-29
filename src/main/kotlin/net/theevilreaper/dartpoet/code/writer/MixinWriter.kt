package net.theevilreaper.dartpoet.code.writer

import net.theevilreaper.dartpoet.DartModifier.PRIVATE
import net.theevilreaper.dartpoet.code.CodeWriter
import net.theevilreaper.dartpoet.code.DocumentationAppender
import net.theevilreaper.dartpoet.code.Writeable
import net.theevilreaper.dartpoet.code.emitAnnotations
import net.theevilreaper.dartpoet.code.emitEmptyTypeBody
import net.theevilreaper.dartpoet.code.emitGenericTypeArguments
import net.theevilreaper.dartpoet.code.emitTypeBody
import net.theevilreaper.dartpoet.code.emitTypeClause
import net.theevilreaper.dartpoet.mixin.MixinSpec
import net.theevilreaper.dartpoet.util.StringHelper

/**
 * The [MixinWriter] contains the logic to write a [MixinSpec] to a [CodeWriter].
 *
 * @author theEvilReaper
 * @since 2.4.0
 */
internal class MixinWriter : Writeable<MixinSpec>, DocumentationAppender {

    override fun write(spec: MixinSpec, writer: CodeWriter) {
        emitDocumentation(spec.docs, writer)
        spec.annotations.emitAnnotations(writer, inLineAnnotations = false)
        writeMixinHeader(spec, writer)
        writeGenericArguments(spec, writer)
        writeInheritance(spec, writer)

        if (spec.hasNoContent) {
            writer.emitEmptyTypeBody(spec.endsWithNewLine)
            return
        }

        writeMixinBody(spec, writer)
    }

    private fun writeMixinHeader(spec: MixinSpec, writer: CodeWriter) {
        val prefix = if (spec.isBase) "base mixin" else "mixin"
        writer.emitCode("%L", prefix)
        writer.emitSpace()
        writer.emit(StringHelper.ensureVariableNameWithPrivateModifier(spec.name, spec.modifiers.contains(PRIVATE)))
    }

    private fun writeGenericArguments(spec: MixinSpec, writer: CodeWriter) {
        writer.emitGenericTypeArguments(spec.genericCasts)
    }

    private fun writeInheritance(spec: MixinSpec, writer: CodeWriter) {
        writer.emitTypeClause("on", spec.onTypes)
        writer.emitTypeClause("implements", spec.interfaces)
    }

    private fun writeMixinBody(spec: MixinSpec, writer: CodeWriter) = writer.emitTypeBody(
        constants = spec.constants,
        typeDefs = spec.typeDefs,
        properties = spec.properties,
        functions = spec.functions,
        operators = spec.operators,
        endsWithNewLine = spec.endsWithNewLine
    )
}
