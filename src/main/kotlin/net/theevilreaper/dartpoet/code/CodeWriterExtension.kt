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
 * @param emitBlock the block that emits a single function
 */
internal fun Set<FunctionSpec>.emitFunctions(
    codeWriter: CodeWriter,
    emitBlock: (FunctionSpec) -> Unit = { it.write(codeWriter) },
) = emitBlankLineSeparated(codeWriter, emitBlock)

/**
 * Emits the operators of the set to a [CodeWriter] via [emitBlankLineSeparated].
 * @param codeWriter the writer to emit into
 * @param emitBlock the block that emits a single operator
 */
internal fun Set<DartOperatorSpec>.emitOperators(
    codeWriter: CodeWriter,
    emitBlock: (DartOperatorSpec) -> Unit = { it.write(codeWriter) },
) = emitBlankLineSeparated(codeWriter, emitBlock)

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

internal fun Set<ConstructorBase>.emitConstructors(
    codeWriter: CodeWriter,
    leadingNewLine: Boolean = false,
    emitBlock: (ConstructorBase) -> Unit = {
        if (it is ConstructorSpec) it.write(codeWriter)
        else if (it is FactorySpec) it.write(codeWriter)
    },
) = with(codeWriter) {
    if (isEmpty()) return@with
    if (leadingNewLine) emit(NEW_LINE)

    forEachIndexed { index, constructorBase ->
        if (index > 0) emit(NEW_LINE)
        emitBlock(constructorBase)
        emit(NEW_LINE)
    }
}

internal fun List<ParameterSpec>.emitParameters(
    codeWriter: CodeWriter,
    forceNewLines: Boolean = false,
    emitSpace: Boolean = true,
    emitBlock: (ParameterSpec) -> Unit = { it.write(codeWriter) },
) = with(codeWriter) {
    if (isEmpty()) return@with

    forEachIndexed { index, parameter ->
        if (index > 0 && forceNewLines) emit(NEW_LINE)
        emitBlock(parameter)

        val hasNext = index < size - 1
        if (hasNext) {
            emit(",")
            if (emitSpace) emit(SPACE)
        }
    }
}

internal fun <T : Directive> List<T>.writeImports(
    writer: CodeWriter,
    newLineAtBegin: Boolean = true,
    emitBlock: (T) -> String = { it.asString() },
) {
    if (isEmpty()) return
    if (newLineAtBegin) writer.emit(NEW_LINE)

    forEachIndexed { index, import ->
        if (index > 0) writer.emit(NEW_LINE)
        writer.emit(emitBlock(import))
    }

    writer.emit(NEW_LINE)
}

/**
 * Emits each element of the collection to a [CodeWriter]. Elements are separated by a single new line.
 * A trailing new line is emitted after the last element by default.
 * Set [alwaysEmitTrailingNewLine] to false to omit it when the collection has a single element and [forceNewLines] is false.
 * @param codeWriter the writer to emit into
 * @param forceNewLines forces a separating new line even for a single element
 * @param alwaysEmitTrailingNewLine whether the trailing new line is always emitted
 * @param emitBlock the block that emits a single element
 */
internal fun <T> Collection<T>.emitBlockElements(
    codeWriter: CodeWriter,
    forceNewLines: Boolean = false,
    alwaysEmitTrailingNewLine: Boolean = true,
    emitBlock: (T) -> Unit,
) = with(codeWriter) {
    if (isEmpty()) return@with
    val emitNewLines = size > 1 || forceNewLines

    forEachIndexed { index, element ->
        if (index > 0 && emitNewLines) emit(NEW_LINE)
        emitBlock(element)
    }

    if (alwaysEmitTrailingNewLine || emitNewLines) emit(NEW_LINE)
}

/**
 * Emits the constants of the set to a [CodeWriter] via [emitBlockElements].
 * @param codeWriter the writer to emit into
 * @param emitBlock the block that emits a single constant
 */
internal fun Set<ConstantPropertySpec>.emitConstants(
    codeWriter: CodeWriter,
    emitBlock: (ConstantPropertySpec) -> Unit = { it.write(codeWriter) },
) = emitBlockElements(codeWriter, emitBlock = emitBlock)

/**
 * Emits the type definitions of the list to a [CodeWriter] via [emitBlockElements].
 * @param codeWriter the writer to emit into
 * @param emitBlock the block that emits a single type definition
 */
internal fun List<AbstractTypeDef<*>>.emitTypeDefs(
    codeWriter: CodeWriter,
    emitBlock: (AbstractTypeDef<*>) -> Unit = { it.write(codeWriter) },
) = emitBlockElements(codeWriter, emitBlock = emitBlock)

/**
 * Emits the properties of the set to a [CodeWriter] via [emitBlockElements].
 * @param codeWriter the writer to emit into
 * @param forceNewLines forces a separating new line even for a single property
 * @param emitBlock the block that emits a single property
 */
internal fun Set<PropertySpec>.emitProperties(
    codeWriter: CodeWriter,
    forceNewLines: Boolean = false,
    emitBlock: (PropertySpec) -> Unit = { it.write(codeWriter) },
) = emitBlockElements(codeWriter, forceNewLines, emitBlock = emitBlock)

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
