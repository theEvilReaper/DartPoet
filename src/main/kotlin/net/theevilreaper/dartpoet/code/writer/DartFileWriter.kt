package net.theevilreaper.dartpoet.code.writer

import net.theevilreaper.dartpoet.DartFile
import net.theevilreaper.dartpoet.code.*
import net.theevilreaper.dartpoet.directive.Directive
import net.theevilreaper.dartpoet.extension.ExtensionSpec
import net.theevilreaper.dartpoet.spec.TypeSpec
import net.theevilreaper.dartpoet.util.NEW_LINE

internal class DartFileWriter : Writeable<DartFile>, DocumentationAppender {

    override fun write(spec: DartFile, writer: CodeWriter) {
        emitHeader(spec.header, writer)
        emitDocumentation(spec.docs, writer)
        spec.annotations.forEach {
            it.write(writer, inline = false)
            writer.emit(NEW_LINE)
        }
        emitDirectives(writer, spec.libImport)
        emitDirectives(writer, spec.dartImports)
        emitDirectives(writer, spec.packageImports)
        emitDirectives(writer, spec.relativeImports)
        emitDirectives(writer, spec.exportDirectives)
        emitDirectives(writer, spec.partImports)

        val hasTypeDefs = spec.hasTypeDefs
        val hasProperties = spec.properties.isNotEmpty()
        val hasFunctions = spec.functions.isNotEmpty()
        val hasTypes = spec.types.isNotEmpty()
        val hasExtensions = spec.extensions.isNotEmpty()

        spec.constants.emitConstants(writer)
        emitSectionSeparator(writer, spec.constants.isNotEmpty(), hasTypeDefs || hasProperties || hasFunctions || hasTypes || hasExtensions)

        if (hasTypeDefs) {
            spec.typeDefs.emitTypeDefs(writer)
            emitSectionSeparator(writer, hasContent = true, hasMoreContent = hasProperties || hasFunctions || hasTypes || hasExtensions)
        }

        spec.properties.emitProperties(writer)
        emitSectionSeparator(writer, hasProperties, hasFunctions || hasTypes || hasExtensions)

        spec.functions.emitFunctions(writer)

        if (hasFunctions) {
            // Unlike the sections above, emitFunctions() never ends with its own trailing
            // newline, so one is always needed here to close its last line, plus a second
            // only when more content follows to open a blank-line separator.
            writer.emit(NEW_LINE)
            emitSectionSeparator(writer, hasContent = true, hasMoreContent = hasTypes || hasExtensions)
        }

        // Type and extension declarations are separated by a blank line, like dart format does
        (spec.types + spec.extensions).forEachIndexed { index, declaration ->
            if (index > 0) writer.emit("$NEW_LINE$NEW_LINE")
            when (declaration) {
                is TypeSpec -> declaration.write(writer)
                is ExtensionSpec -> declaration.write(writer)
            }
        }
    }

    /**
     * Emits the given lines as comments, followed by a blank line.
     * @param header the lines to write
     * @param writer the [CodeWriter] instance to append the lines
     */
    private fun emitHeader(header: List<String>, writer: CodeWriter) {
        if (header.isEmpty()) return
        header.forEach { writer.emit("// $it".trimEnd() + NEW_LINE, nonWrapping = true) }
        writer.emit(NEW_LINE)
    }

    /**
     * Emit a given [List] of [Directive] implementations to a [CodeWriter].
     * @param codeWriter the [CodeWriter] instance to append the directives
     * @param directives the [List] of [Directive] implementations
     */
    private fun emitDirectives(codeWriter: CodeWriter, directives: List<Directive>) {
        if (directives.isEmpty()) return
        directives.writeImports(codeWriter)
        codeWriter.emit(NEW_LINE)
    }

    /**
     * Emits a blank-line separator between two top level sections, but only when [hasContent]
     * is true and [hasMoreContent] indicates a later section is non-empty - so a section never
     * leaves a dangling blank line when it turns out to be the last content in the file.
     */
    private fun emitSectionSeparator(writer: CodeWriter, hasContent: Boolean, hasMoreContent: Boolean) {
        if (hasContent && hasMoreContent) {
            writer.emit(NEW_LINE)
        }
    }
}
