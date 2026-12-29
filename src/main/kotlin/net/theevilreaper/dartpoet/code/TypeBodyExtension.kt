package net.theevilreaper.dartpoet.code

import net.theevilreaper.dartpoet.constructor.ConstructorBase
import net.theevilreaper.dartpoet.constructor.primary.PrimaryConstructorSpec
import net.theevilreaper.dartpoet.enum.EnumEntrySpec
import net.theevilreaper.dartpoet.function.FunctionSpec
import net.theevilreaper.dartpoet.function.typedef.AbstractTypeDef
import net.theevilreaper.dartpoet.operator.DartOperatorSpec
import net.theevilreaper.dartpoet.property.PropertySpec
import net.theevilreaper.dartpoet.property.consts.ConstantPropertySpec
import net.theevilreaper.dartpoet.util.CURLY_CLOSE
import net.theevilreaper.dartpoet.util.CURLY_OPEN
import net.theevilreaper.dartpoet.util.NEW_LINE
import net.theevilreaper.dartpoet.util.SEMICOLON
import net.theevilreaper.dartpoet.util.SPACE

/**
 * Emits the `{ ... }` body which is shared by classes, enums, mixins and extension types.
 * The members are always written in the same order and each group is separated by a blank line.
 * @param constants the constants to emit
 * @param typeDefs the type definitions to emit
 * @param properties the properties to emit
 * @param primaryConstructor the primary constructor whose initializer list and body are emitted
 * @param constructors the constructors to emit
 * @param functions the functions to emit
 * @param operators the operators to emit
 * @param endsWithNewLine whether a new line is emitted after the body
 * @param emitLeadingContent emits content which must be written before all members, like the entries of an enum
 */
internal fun CodeWriter.emitTypeBody(
    constants: Set<ConstantPropertySpec>,
    typeDefs: List<AbstractTypeDef<*>> = emptyList(),
    properties: Set<PropertySpec>,
    primaryConstructor: PrimaryConstructorSpec? = null,
    constructors: Set<ConstructorBase> = emptySet(),
    functions: Set<FunctionSpec>,
    operators: Set<DartOperatorSpec>,
    endsWithNewLine: Boolean,
    emitLeadingContent: () -> Unit = {},
) {
    emitSpace()
    emit("$CURLY_OPEN$NEW_LINE")
    emit(NEW_LINE)
    indent()

    emitLeadingContent()

    constants.emitConstants(this)
    if (constants.isNotEmpty()) emit(NEW_LINE)

    typeDefs.emitTypeDefs(this)
    if (typeDefs.isNotEmpty()) emit(NEW_LINE)

    properties.emitProperties(this)
    if (properties.isNotEmpty()) emit(NEW_LINE)

    if (primaryConstructor?.hasCode == true) {
        primaryConstructor.writeCode(this)
        emit(NEW_LINE)
        emit(NEW_LINE)
    }

    constructors.emitConstructors(this)
    if (constructors.isNotEmpty()) emit(NEW_LINE)

    functions.emitFunctions(this)
    if (functions.isNotEmpty() && operators.isNotEmpty()) {
        emit(NEW_LINE)
        emit(NEW_LINE)
    }
    operators.emitOperators(this)

    unindent()
    if (functions.isNotEmpty() || operators.isNotEmpty()) emit(NEW_LINE)
    emit("$CURLY_CLOSE")

    if (endsWithNewLine) emit(NEW_LINE)
}

/**
 * Emits an empty `{}` body for a type without any members.
 * @param endsWithNewLine whether a new line is emitted after the body
 * @param useSemicolon whether a semicolon is written instead, which is allowed since Dart 3.13
 */
internal fun CodeWriter.emitEmptyTypeBody(endsWithNewLine: Boolean, useSemicolon: Boolean = false) {
    emit(if (useSemicolon) SEMICOLON else "$SPACE$CURLY_OPEN$CURLY_CLOSE")
    if (endsWithNewLine) emit(NEW_LINE)
}

/**
 * Emits the entries of an enum. The entries are separated by a comma and a new line.
 * @param entries the entries to emit
 * @param endsWithSemicolon whether the last entry is followed by a semicolon, which is required before other members
 */
internal fun CodeWriter.emitEnumEntries(entries: List<EnumEntrySpec>, endsWithSemicolon: Boolean) {
    entries.forEachIndexed { index, entry ->
        if (index > 0) emit(",$NEW_LINE")
        entry.write(this)
    }

    if (endsWithSemicolon) {
        emit(SEMICOLON)
        emit(NEW_LINE)
    }

    if (entries.isNotEmpty()) emit(NEW_LINE)
}
