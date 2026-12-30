package net.theevilreaper.dartpoet.code.writer

import net.theevilreaper.dartpoet.DartModifier.*
import net.theevilreaper.dartpoet.clazz.ClassType
import net.theevilreaper.dartpoet.clazz.ClassSpec
import net.theevilreaper.dartpoet.code.*
import net.theevilreaper.dartpoet.code.emitAnnotations
import net.theevilreaper.dartpoet.constructor.primary.PrimaryConstructorMembers
import net.theevilreaper.dartpoet.util.*
import net.theevilreaper.dartpoet.util.EMPTY_STRING
import net.theevilreaper.dartpoet.util.NEW_LINE

/**
 * The [ClassWriter] contains the logic to write a [ClassSpec] to a [CodeWriter].
 * It handles every [ClassType] variant. Each variant has its own header, body and closing shape.
 * @version 1.0.0
 * @since 1.0.0
 * @author theEvilReaper
 */
internal class ClassWriter : Writeable<ClassSpec>, DocumentationAppender {

    /**
     * Writes the given [ClassSpec] to a [CodeWriter] instance.
     * Dispatches to the matching shape for the spec's [ClassSpec.classType]: anonymous class, empty body or full body.
     * @param spec the [ClassSpec] which contains all data for the class
     * @param writer the [CodeWriter] instance to append the generated code into
     */
    override fun write(spec: ClassSpec, writer: CodeWriter) {
        if (spec.isAnonymous) {
            writeAnonymousClass(spec, writer)
            return
        }

        val typeName = StringHelper.ensureVariableNameWithPrivateModifier(spec.name, spec.modifiers.contains(PRIVATE))
        val members = PrimaryConstructorMembers.of(
            writer,
            typeName,
            spec.primaryConstructor,
            isConst = spec.primaryConstructor?.isConst == true,
            spec.properties,
            spec.constructors
        )

        emitDocumentation(spec.docs, writer)
        spec.annotations.emitAnnotations(writer, inLineAnnotations = false)
        writeClassHeader(spec, members, typeName, writer)

        writeGenericArguments(spec, writer)
        members.primaryConstructor?.writeHeader(writer)
        writeInheritance(spec, writer)

        if (spec.hasNoContent && members.constructors.isEmpty()) {
            writer.emitEmptyTypeBody(spec.endsWithNewLine, useSemicolon = members.primaryConstructor != null)
            return
        }

        writeClassBody(spec, members, writer)
    }

    /**
     * Writes the full `{ ... }` body of a class.
     * Includes enum entries, constants, properties, constructors and functions.
     * @param spec the [ClassSpec] which contains the body content
     * @param members the members which depend on the primary constructor
     * @param writer the [CodeWriter] to write the body to
     */
    private fun writeClassBody(
        spec: ClassSpec,
        members: PrimaryConstructorMembers,
        writer: CodeWriter
    ) = writer.emitTypeBody(
        constants = spec.constantStack,
        typeDefs = spec.typeDefs,
        properties = members.properties,
        primaryConstructor = members.primaryConstructor,
        constructors = members.constructors,
        functions = spec.functions,
        operators = spec.operators,
        endsWithNewLine = spec.endsWithNewLine
    ) {
        if (spec.isEnum) {
            writer.emitEnumEntries(spec.enumPropertyStack, endsWithSemicolon = !spec.hasNoContent)
        }
    }

    /**
     * Writes the generic arguments for the class header of a class in dart.
     * @param spec the [ClassSpec] which contains the generic arguments
     * @param writer the [CodeWriter] to write the generic arguments
     */
    private fun writeGenericArguments(spec: ClassSpec, writer: CodeWriter) {
        writer.emitGenericTypeArguments(spec.genericCasts)
    }

    /**
     * The method contains the logic to write an anonymous class declaration for a [ClassSpec].
     * @param spec the [ClassSpec] which contains all data for a class
     * @param writer the [CodeWriter] to write the class declaration
     */
    private fun writeAnonymousClass(spec: ClassSpec, writer: CodeWriter) {
        spec.typeDefs.emitTypeDefs(writer)
        spec.functions.emitFunctions(writer)

        if (spec.endsWithNewLine) {
            writer.emit(NEW_LINE)
        }
    }

    /**
     * The method contains the logic to write the dart class declaration for a [ClassSpec].
     * @param spec the [ClassSpec] which contains all data for a class
     * @param members the members which depend on the primary constructor
     * @param typeName the name of the class
     * @param writer the [CodeWriter] to write the class declaration
     */
    private fun writeClassHeader(
        spec: ClassSpec,
        members: PrimaryConstructorMembers,
        typeName: String,
        writer: CodeWriter
    ) {
        val exclusiveModifier = when (spec.classType) {
            ClassType.CLASS, ClassType.ABSTRACT -> StringHelper.createModifierString(spec.modifiers.filter { it in EXCLUSIVE_CLASS_MODIFIERS })
            else -> EMPTY_STRING
        }

        val mixinModifier = if (spec.isMixinClass) "${MIXIN.identifier} " else EMPTY_STRING

        val headerPrefix = when (spec.classType) {
            ClassType.ABSTRACT -> "${ABSTRACT.identifier} $exclusiveModifier$mixinModifier${CLASS.identifier}"
            ClassType.CLASS -> "$exclusiveModifier$mixinModifier${CLASS.identifier}"
            else -> "$exclusiveModifier${spec.classType.keyword}"
        }

        writer.emitCode("%L", headerPrefix)
        writer.emitSpace()
        if (members.primaryConstructor?.isConst == true) {
            writer.emit(CONST.identifier)
            writer.emitSpace()
        }
        writer.emit(typeName)
    }

    /**
     * Writes the `extends`, `with` and `implements` clauses of a class header in that order.
     * Skips any clause the [spec] doesn't declare.
     * @param spec the [ClassSpec] which contains the super class, mixins and interfaces
     * @param writer the [CodeWriter] to write the inheritance clauses to
     */
    private fun writeInheritance(spec: ClassSpec, writer: CodeWriter) {
        if (spec.superClass != null) {
            writer.emitSpace()
            writer.emitCode("%L", "extends")
            writer.emitSpace()
            writer.emitCode("%T", spec.superClass)
        }
        writer.emitTypeClause("with", spec.mixins)
        writer.emitTypeClause("implements", spec.interfaces)
    }
}
