package net.theevilreaper.dartpoet.property

import net.theevilreaper.dartpoet.DartModifier
import net.theevilreaper.dartpoet.annotation.AnnotationSpec
import net.theevilreaper.dartpoet.code.CodeBlock
import net.theevilreaper.dartpoet.code.CodeWriter
import net.theevilreaper.dartpoet.code.WriterHelper
import net.theevilreaper.dartpoet.code.writer.PropertyWriter
import net.theevilreaper.dartpoet.code.buildCodeString
import net.theevilreaper.dartpoet.type.ClassName
import net.theevilreaper.dartpoet.type.TypeName
import net.theevilreaper.dartpoet.type.asTypeName
import net.theevilreaper.dartpoet.util.ALLOWED_CONST_MODIFIERS
import net.theevilreaper.dartpoet.util.NON_ABSTRACT_PROPERTY_MODIFIERS
import net.theevilreaper.dartpoet.util.toImmutableList
import net.theevilreaper.dartpoet.util.toImmutableSet
import net.theevilreaper.dartpoet.util.ALLOWED_PROPERTY_MODIFIERS
import net.theevilreaper.dartpoet.util.hasAllowedModifiers
import kotlin.reflect.KClass

/**
 * The property spec class contains all variables which are comes from the [PropertyBuilder].
 * Some values are checked for certain conditions to avoid errors during the generation.
 * @param builder the builder instance to retrieve the data from
 * @author theEvilReaper
 * @since 1.0.0
 */
class PropertySpec internal constructor(
    builder: PropertyBuilder
) {
    internal var name = builder.name
    internal var type = builder.type
    internal val nullable = builder.nullable
    internal var annotations: Set<AnnotationSpec> = builder.specData.annotations.toImmutableSet()
    internal var initBlock: CodeBlock = builder.initBlock.build()
    internal var isPrivate = builder.specData.modifiers.contains(DartModifier.PRIVATE)
    internal var isConst = builder.specData.modifiers.contains(DartModifier.CONST)
    internal val docs = builder.docs.toImmutableList()
    internal var modifiers: Set<DartModifier> = builder.specData.modifiers
        .also {
            if (it.isNotEmpty()) {
                hasAllowedModifiers(it, ALLOWED_PROPERTY_MODIFIERS, "property")
                if (type == null) {
                    hasAllowedModifiers(it, ALLOWED_CONST_MODIFIERS + DartModifier.PRIVATE, "const property")
                    it.addAll(ALLOWED_CONST_MODIFIERS)
                }
            }
        }.filter { it != DartModifier.PRIVATE && it != DartModifier.PUBLIC }
        // Dart requires that abstract is the first modifier
        .sortedByDescending { it == DartModifier.ABSTRACT }
        .toImmutableSet()
    internal val isAbstract: Boolean = DartModifier.ABSTRACT in modifiers
    internal val hasModifiers: Boolean = modifiers.isNotEmpty()
    internal val canEmitNullable: Boolean = nullable && type != null && !type!!.isNullable

    init {
        require(name.trim().isNotEmpty()) { "The name of a property can't be empty" }
        require(!(builder.type == null && !isConst)) { "Only a const property can have no type" }
        check(!(builder. type == null && nullable)) { "A nullable property needs a type" }
        require(!(isConst && this.initBlock.isEmpty())) { "A const variable needs an init block" }
        require(!modifiers.contains(DartModifier.EXTERNAL) || this.initBlock.isEmpty()) { "An external property can't have an initializer" }
        require(!modifiers.contains(DartModifier.EXTERNAL) || !isConst) { "An external property can't be const" }
        if (isAbstract) {
            require(modifiers.none { it in NON_ABSTRACT_PROPERTY_MODIFIERS }) {
                "An abstract property can't be static, late, const or external"
            }
            require(this.initBlock.isEmpty()) { "An abstract property can't have an initializer" }
        }
    }

    /**
     * Trigger the write process from the [PropertyWriter] to write the spec into dart code.
     * @param codeWriter the [CodeWriter] to apply the content from the spec
     */
    internal fun write(codeWriter: CodeWriter) {
        WriterHelper.propertyWriter.write(this, codeWriter)
    }

    /**
     * Returns a textual representation of the spec class.
     * It calls the [write] method to get the representation
     * @return the created representation
     */
    override fun toString() = buildCodeString { write(this) }

    /**
     * Creates a new [PropertyBuilder] reference from an existing [PropertySpec] object.
     * @return the created [PropertyBuilder] instance
     */
    fun toBuilder(): PropertyBuilder {
        val builder = PropertyBuilder(this.name, this.type)
        val updatedModifiers = if (isPrivate) modifiers + DartModifier.PRIVATE else modifiers
        builder.specData.modifiers.addAll(updatedModifiers)
        builder.specData.annotations.addAll(this.annotations)
        builder.initBlock.add(this.initBlock)
        builder.docs.addAll(this.docs)
        builder.nullable = nullable
        return builder
    }

    /**
     * The companion object contains some helper methods to create a new instance from the [PropertyBuilder].
     */
    companion object {

        /**
         * Create a [PropertyBuilder] with the specified property name, [ClassName] type, and optional modifiers.
         *
         * @param name the name of the property
         * @param type the [ClassName] representing the type of the property
         * @param modifiers an array of modifiers to apply to the property. Defaults to an empty array if not provided
         * @return a [PropertyBuilder] instance configured with the specified parameters
         */
        @JvmStatic
        fun builder(
            name: String,
            type: ClassName,
            vararg modifiers: DartModifier = emptyArray()
        ): PropertyBuilder {
            return PropertyBuilder(name, type).modifiers(*modifiers)
        }

        /**
         * Create a [PropertyBuilder] with the specified property name, [TypeName] type, and optional modifiers.
         *
         * @param name the name of the property
         * @param type the [TypeName] representing the type of the property
         * @param modifiers an array of modifiers to apply to the property. Defaults to an empty array if not provided
         * @return a [PropertyBuilder] instance configured with the specified parameters
         */
        @JvmStatic
        fun builder(
            name: String,
            type: TypeName,
            vararg modifiers: DartModifier = emptyArray()
        ): PropertyBuilder {
            return PropertyBuilder(name, type).modifiers(*modifiers)
        }

        /**
         * Create a [PropertyBuilder] with the specified property name, [KClass] type, and optional modifiers.
         *
         * @param name the name of the property
         * @param type the [KClass] representing the type of the property
         * @param modifiers an array of modifiers to apply to the property. Defaults to an empty array if not provided
         * @return a [PropertyBuilder] instance configured with the specified parameters
         */
        @JvmStatic
        fun builder(
            name: String,
            type: KClass<*>,
            vararg modifiers: DartModifier = emptyArray()
        ): PropertyBuilder {
            return PropertyBuilder(name, type.asTypeName()).modifiers(*modifiers)
        }

        /**
         * Create a [PropertyBuilder] with only the property name.
         *
         * @param name the name of the property
         * @return a [PropertyBuilder] instance configured with the specified parameters
         */
        @JvmStatic
        fun constBuilder(name: String): PropertyBuilder =
            PropertyBuilder(name).modifiers(*ALLOWED_CONST_MODIFIERS.toTypedArray())

        /**
         * Create a [PropertyBuilder] with only the property name and a given type.
         *
         * @param name the name of the property
         * @param type the [TypeName] representing the type of the property
         * @return a [PropertyBuilder] instance
         */
        @JvmStatic
        fun constBuilder(name: String, type: TypeName): PropertyBuilder =
            PropertyBuilder(name, type).modifiers(*ALLOWED_CONST_MODIFIERS.toTypedArray())

        /**
         * Create a [PropertyBuilder] with only the property name and a given type.
         *
         * @param name the name of the property
         * @param type the [KClass] representing the type of the property
         * @return a [PropertyBuilder] instance
         */
        @JvmStatic
        fun constBuilder(name: String, type: KClass<*>): PropertyBuilder =
            PropertyBuilder(name, type.asTypeName()).modifiers(*ALLOWED_CONST_MODIFIERS.toTypedArray())
    }
}
