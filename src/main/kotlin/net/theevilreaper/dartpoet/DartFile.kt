package net.theevilreaper.dartpoet

import net.theevilreaper.dartpoet.annotation.AnnotationSpec
import net.theevilreaper.dartpoet.code.CodeBlock
import net.theevilreaper.dartpoet.code.CodeWriter
import net.theevilreaper.dartpoet.code.WriterHelper
import net.theevilreaper.dartpoet.code.buildCodeString
import net.theevilreaper.dartpoet.directive.impl.DartDirective
import net.theevilreaper.dartpoet.directive.impl.ExportDirective
import net.theevilreaper.dartpoet.directive.impl.LibraryDirective
import net.theevilreaper.dartpoet.directive.impl.PackageDirective
import net.theevilreaper.dartpoet.directive.impl.PartDirective
import net.theevilreaper.dartpoet.directive.impl.RelativeDirective
import net.theevilreaper.dartpoet.extension.ExtensionSpec
import net.theevilreaper.dartpoet.function.FunctionSpec
import net.theevilreaper.dartpoet.property.PropertySpec
import net.theevilreaper.dartpoet.spec.TypeSpec
import net.theevilreaper.dartpoet.util.*
import net.theevilreaper.dartpoet.property.consts.ConstantPropertySpec
import net.theevilreaper.dartpoet.util.DART_FILE_ENDING
import net.theevilreaper.dartpoet.util.isDartConventionFileName
import net.theevilreaper.dartpoet.util.toImmutableList
import java.io.IOException
import java.io.OutputStreamWriter
import java.lang.Appendable
import java.nio.file.Files
import java.nio.file.Path

class DartFile internal constructor(
    builder: DartFileBuilder
) {
    internal val name: String = builder.name
    internal val indent: String = builder.indent
    internal val languageVersion: DartVersion? = builder.languageVersion
    internal val annotations: List<AnnotationSpec> = builder.annotationData.annotations.toImmutableList()
    internal val types: List<TypeSpec> = builder.specTypes.toImmutableList()
    internal val extensions: List<ExtensionSpec> = builder.extensionStack.toImmutableList()
    internal val docs: List<CodeBlock> = builder.docs.toImmutableList()
    internal val constants: Set<ConstantPropertySpec> = builder.constants.toImmutableSet()
    internal val properties: Set<PropertySpec> = builder.propertyStack.toImmutableSet()
    internal val functions: Set<FunctionSpec> = builder.functionStack.toImmutableSet()
    private val directives = builder.directives.toImmutableList()
    internal val dartImports =
        DirectiveOrdering.sortDirectives<DartDirective>(DartDirective::class, directives) { it.contains("dart:") }
    internal val packageImports =
        DirectiveOrdering.sortDirectives<DartDirective>(DartDirective::class, directives) { it.contains("package:") }
    internal val partImports = DirectiveOrdering.sortDirectives<PartDirective>(PartDirective::class, directives)
    internal val libImport = DirectiveOrdering.sortDirectives<LibraryDirective>(LibraryDirective::class, directives)
    internal val exportDirectives =
        DirectiveOrdering.sortDirectives<ExportDirective>(ExportDirective::class, directives)
    internal val relativeImports =
        DirectiveOrdering.sortDirectives(
            directives.filter { it is RelativeDirective || it is PackageDirective }
        )
    internal val typeDefs = builder.typeDefs.toImmutableList()
    internal val hasTypeDefs = typeDefs.isNotEmpty()

    init {
        check(name.trim().isNotEmpty()) { "The name of a file can't be empty or contain only spaces" }
        if (libImport.isNotEmpty()) {
            check(libImport.size == 1) { "Only one library directive is allowed" }
        }
        // Dart attaches metadata to the following declaration, so file annotations need a library directive
        check(annotations.isEmpty() || libImport.isNotEmpty()) {
            "File annotations require a library directive. Use DirectiveFactory.unnamedLib() to emit an unnamed `library;` directive."
        }

        // The features are checked while writing, so the file is written once to find problems early
        if (languageVersion != null) {
            write(StringBuilder())
        }
    }

    internal fun write(codeWriter: CodeWriter) {
        codeWriter.languageVersion = languageVersion
        WriterHelper.fileWriter.write(this, codeWriter)
        codeWriter.finishFile()
    }

    override fun toString() = buildCodeString { write(this) }

    /**
     * Writes the content from a [DartFile] to the given [Appendable].
     * @param out the [Appendable] where the content should be written
     * @throws IOException if the content can't be written
     */
    @Throws(IOException::class)
    fun write(out: Appendable) {
        val codeWriter = CodeWriter(
            out,
            indent = indent
        )
        write(codeWriter)
        codeWriter.close()
    }

    /**
     * Writes the content from a [DartFile] to the given [Path].
     *
     * [baseDir] is the directory that relative imports (`../`) must not escape. It defaults to
     * [path] itself, matching the previous behaviour where the write target was also the security
     * boundary. Pass an ancestor of [path] explicitly when the file is written into a subdirectory
     * of the actual project root but still needs to reference sibling directories via a relative
     * import, e.g.:
     *
     * ```kotlin
     * // lib/enchantment/armor_enchantment.dart importing lib/api/enchantment.dart
     * dartFile.write(libRoot.resolve("enchantment"), baseDir = libRoot)
     * ```
     *
     * @param path the path where the file should be written
     * @param baseDir the directory relative imports must stay within; defaults to [path]
     * @throws IOException if the file can't be written
     * @throws IllegalArgumentException if [path] is not located inside [baseDir]
     */
    @Throws(IOException::class)
    @JvmOverloads
    fun write(path: Path, baseDir: Path = path) {
        require(Files.notExists(path) || Files.isDirectory(path)) {
            "The given path $path exists but it is not a directory"
        }

        require(isDartConventionFileName(name)) {
            """
             The given name $name has some issues with the naming
             Please take a look at this page https://dart.dev/tools/linter-rules#file_names
            """.trimIndent()
        }

        val fileName: String = when(name.endsWith(DART_FILE_ENDING)) {
            true -> name
            false -> "$name$DART_FILE_ENDING"
        }

        PathValidation.validateFileName(fileName)

        val normalizedTargetDir = path.toAbsolutePath().normalize()
        val normalizedBaseDir = baseDir.toAbsolutePath().normalize()

        require(normalizedTargetDir.startsWith(normalizedBaseDir)) {
            "The write target '$normalizedTargetDir' must be located inside baseDir '$normalizedBaseDir'"
        }

        val pathToWrite = path.resolve(fileName).normalize()

        require(pathToWrite.startsWith(normalizedTargetDir)) {
            "Resolved file path '$pathToWrite' would be outside target directory '$path'"
        }

        if (relativeImports.isNotEmpty()) {
            PathValidation.validateRelativeImports(relativeImports, normalizedBaseDir, pathToWrite)
        }

        OutputStreamWriter(Files.newOutputStream(pathToWrite), Charsets.UTF_8)
            .use { writer -> write(writer) }
    }

    /**
     * Converts a [DartFile] to a [DartFileBuilder] instance.
     * @return the created [DartFileBuilder] instance
     */
    fun toBuilder(): DartFileBuilder {
        val builder = DartFileBuilder(this.name)
        builder.specTypes.addAll(this.types)
        builder.directives.addAll(this.directives)
        builder.annotationData.annotations.addAll(this.annotations)
        builder.extensionStack.addAll(this.extensions)
        builder.constants.addAll(this.constants)
        builder.propertyStack.addAll(this.properties)
        builder.functionStack.addAll(this.functions)
        builder.typeDefs.addAll(this.typeDefs)
        builder.docs.addAll(this.docs.toMutableList())
        builder.indent = this.indent
        builder.languageVersion = this.languageVersion
        return builder
    }

    /**
     * Creates a new instance of [DartFileBuilder] with the specified name.
     */
    companion object {

        /**
         * Creates a new instance from an [DartFileBuilder] to create class structures.
         * @param name the name that is used for the Dart file
         * @return the created instance from the [DartFileBuilder] instance
         */
        @JvmStatic
        fun builder(name: String): DartFileBuilder =  DartFileBuilder(name)
    }
}