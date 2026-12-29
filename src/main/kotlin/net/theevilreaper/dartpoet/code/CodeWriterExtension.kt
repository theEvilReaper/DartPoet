package net.theevilreaper.dartpoet.code

import net.theevilreaper.dartpoet.annotation.AnnotationSpec
import net.theevilreaper.dartpoet.constructor.ConstructorBase
import net.theevilreaper.dartpoet.constructor.ConstructorSpec
import net.theevilreaper.dartpoet.constructor.factory.FactorySpec
import net.theevilreaper.dartpoet.directive.Directive
import net.theevilreaper.dartpoet.function.FunctionSpec
import net.theevilreaper.dartpoet.function.typedef.AbstractTypeDef
import net.theevilreaper.dartpoet.operator.DartOperatorSpec
import net.theevilreaper.dartpoet.parameter.ParameterSpec
import net.theevilreaper.dartpoet.property.PropertySpec
import net.theevilreaper.dartpoet.property.consts.ConstantPropertySpec
import net.theevilreaper.dartpoet.type.TypeName
import net.theevilreaper.dartpoet.type.TypeVariableName
import net.theevilreaper.dartpoet.util.SEMICOLON
import net.theevilreaper.dartpoet.util.CURLY_OPEN
import net.theevilreaper.dartpoet.util.CURLY_CLOSE
import net.theevilreaper.dartpoet.util.COMMA_SEPARATOR
import net.theevilreaper.dartpoet.util.GREATER_THAN_SIGN
import net.theevilreaper.dartpoet.util.LESS_THAN_SIGN
import net.theevilreaper.dartpoet.util.NEW_LINE
import net.theevilreaper.dartpoet.util.SPACE
import net.theevilreaper.dartpoet.util.StringHelper

internal val SPECIAL_CHARACTERS = " \n·".toCharArray()
internal val UNSAFE_LINE_START = Regex("\\s*[-+].*")

/**
 * Emits each element of the collection to a [CodeWriter]. Elements are separated by a blank line.
 * No new line is emitted before the first element or after the last one.
 * @param codeWriter the writer to emit into
 * @param emitBlock the block that emits a single element
 */
internal fun <T> Collection<T>.emitBlankLineSeparated(
    codeWriter: CodeWriter,
    emitBlock: (T) -> Unit,
) = with(codeWriter) {
    if (isEmpty()) return@with
    val emitNewLines = size > 1

    forEachIndexed { index, element ->
        if (index > 0) emit(NEW_LINE)
        emitBlock(element)
        if (emitNewLines && index < size - 1) emit(NEW_LINE)
    }
}

/**
 * Emits the functions of the set to a [CodeWriter] via [emitBlankLineSeparated].
 * @param codeWriter the writer to emit into
 */
internal fun Set<FunctionSpec>.emitFunctions(codeWriter: CodeWriter) = emitBlankLineSeparated(codeWriter) { it.write(codeWriter) }

/**
 * Emits the operators of the set to a [CodeWriter] via [emitBlankLineSeparated].
 * @param codeWriter the writer to emit into
 */
internal fun Set<DartOperatorSpec>.emitOperators(codeWriter: CodeWriter) = emitBlankLineSeparated(codeWriter) { it.write(codeWriter) }

internal fun Set<AnnotationSpec>.emitAnnotations(
    codeWriter: CodeWriter,
    inLineAnnotations: Boolean = true,
    endWithNewLine: Boolean = true,
    emitBlock: (AnnotationSpec) -> Unit = { it.write(codeWriter) },
) = with(codeWriter) {
    if (isEmpty()) return@with

    forEachIndexed { index, annotation ->
        if (index > 0) emit(if (inLineAnnotations) SPACE else NEW_LINE)
        emitBlock(annotation)
    }

    emit(if (endWithNewLine) NEW_LINE else SPACE)
}

internal fun Set<ConstructorBase>.emitConstructors(codeWriter: CodeWriter) = with(codeWriter) {
    if (isEmpty()) return@with

    forEachIndexed { index, constructorBase ->
        if (index > 0) emit(NEW_LINE)
        when (constructorBase) {
            is ConstructorSpec -> constructorBase.write(codeWriter)
            is FactorySpec -> constructorBase.write(codeWriter)
        }
        emit(NEW_LINE)
    }
}

internal fun List<ParameterSpec>.emitParameters(
    codeWriter: CodeWriter,
    emitBlock: (ParameterSpec) -> Unit,
) = with(codeWriter) {
    if (isEmpty()) return@with

    forEachIndexed { index, parameter ->
        if (index > 0) emit(COMMA_SEPARATOR)
        emitBlock(parameter)
    }
}

internal fun <T : Directive> List<T>.writeImports(writer: CodeWriter) {
    if (isEmpty()) return

    forEachIndexed { index, import ->
        if (index > 0) writer.emit(NEW_LINE)
        writer.emit(import.asString())
    }

    writer.emit(NEW_LINE)
}

/**
 * Emits each element of the collection to a [CodeWriter]. Elements are separated by a single new line.
 * A trailing new line is emitted after the last element.
 * @param codeWriter the writer to emit into
 * @param emitBlock the block that emits a single element
 */
internal fun <T> Collection<T>.emitBlockElements(
    codeWriter: CodeWriter,
    emitBlock: (T) -> Unit,
) = with(codeWriter) {
    forEach {
        emitBlock(it)
        emit(NEW_LINE)
    }
}

/**
 * Emits the constants of the set to a [CodeWriter] via [emitBlockElements].
 * @param codeWriter the writer to emit into
 */
internal fun Set<ConstantPropertySpec>.emitConstants(codeWriter: CodeWriter) = emitBlockElements(codeWriter) { it.write(codeWriter) }

/**
 * Emits the type definitions of the list to a [CodeWriter] via [emitBlockElements].
 * @param codeWriter the writer to emit into
 */
internal fun List<AbstractTypeDef<*>>.emitTypeDefs(codeWriter: CodeWriter) = emitBlockElements(codeWriter) { it.write(codeWriter) }

/**
 * Emits the properties of the set to a [CodeWriter] via [emitBlockElements].
 * @param codeWriter the writer to emit into
 */
internal fun Set<PropertySpec>.emitProperties(codeWriter: CodeWriter) = emitBlockElements(codeWriter) { it.write(codeWriter) }

/**
 * Emits the generic type arguments declaration (e.g. `<T, R extends Object>`) to a [CodeWriter].
 * Nothing is emitted if [generics] is empty.
 * @param generics the generic type names to emit
 */
internal fun CodeWriter.emitGenericTypeArguments(generics: Collection<TypeName>) {
    if (generics.isEmpty()) return
    val joinedGenerics = StringHelper.concatData(
        generics,
        prefix = LESS_THAN_SIGN,
        separator = COMMA_SEPARATOR,
        postfix = GREATER_THAN_SIGN
    ) { TypeVariableName.renderDeclaration(it) }
    emitCode("%L", joinedGenerics)
}

/**
 * Emits a clause keyword followed by comma-separated type names with a leading space if [types] is not empty
 * (e.g. ` implements A, B` or ` with C, D` or ` on E, F`).
 * @param keyword the clause keyword ("implements", "with", "on")
 * @param types the type names to emit
 */
internal fun CodeWriter.emitTypeClause(keyword: String, types: Collection<TypeName>) {
    if (types.isEmpty()) return
    emitSpace()
    emitCode("%L", keyword)
    emitSpace()
    val joinedTypes = StringHelper.concatData(types, separator = COMMA_SEPARATOR) { it.toString() }
    emitCode("%L", joinedTypes)
}

/**
 * Emits the part of a constructor which follows the parameters. This is the initializer list, if there is one,
 * and then either the body in curly brackets or a semicolon.
 * @param initializer the content of the initializer list
 * @param body the statements of the body
 */
internal fun CodeWriter.emitConstructorCode(initializer: CodeBlock, body: CodeBlock) {
    if (initializer.isNotEmpty()) {
        emitSpace()
        emit(":")
        emitSpace()
        emitCode(initializer, ensureTrailingNewline = false)
    }

    if (body.isEmpty()) {
        emit(SEMICOLON)
        return
    }

    emitSpace()
    emit("$CURLY_OPEN$NEW_LINE")
    indent()
    emitCode(body, ensureTrailingNewline = false)
    unindent()
    emit("$NEW_LINE$CURLY_CLOSE")
}
