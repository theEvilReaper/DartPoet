package net.theevilreaper.dartpoet.constructor.primary

import net.theevilreaper.dartpoet.code.CodeBlock
import net.theevilreaper.dartpoet.parameter.ParameterSpec

/**
 * The [PrimaryConstructorBuilder] allows the creation of a primary constructor, which is written in the header of a class or an enum.
 * The name of the type is not required because it is taken from the type which contains the constructor.
 * @param named the name of the constructor or null if the constructor is unnamed
 * @see PrimaryConstructorSpec
 * @since 2.9.0
 * @author theEvilReaper
 */
class PrimaryConstructorBuilder internal constructor(
    val named: String? = null
) {
    internal var isConst: Boolean = false
    internal val parameters: MutableList<ParameterSpec> = mutableListOf()
    internal val initializer: CodeBlock.Builder = CodeBlock.builder()
    internal val body: CodeBlock.Builder = CodeBlock.builder()

    /**
     * Set if the constructor is const, like `class const Point(final int x);`.
     * This has no effect on enums, because their constructors are always const.
     * @param const true for a const constructor
     * @return the given instance of an [PrimaryConstructorBuilder]
     */
    @JvmName("asConst")
    fun const(const: Boolean = true) = apply {
        this.isConst = const
    }

    /**
     * Add a [ParameterSpec] to the constructor.
     * Use [net.theevilreaper.dartpoet.parameter.ParameterBuilder.declaring] to also declare a field with the parameter.
     * @param parameter the parameter to add
     * @return the given instance of an [PrimaryConstructorBuilder]
     */
    fun parameter(parameter: ParameterSpec) = apply {
        this.parameters += parameter
    }

    /**
     * Add an array of [ParameterSpec] to the constructor.
     * @param parameters the parameters to add
     * @return the given instance of an [PrimaryConstructorBuilder]
     */
    fun parameters(vararg parameters: ParameterSpec) = apply {
        this.parameters += parameters
    }

    /**
     * Add a format string with arguments to the initializer list.
     * @param format the format for the block
     * @param args the arguments for the format
     * @return the given instance of an [PrimaryConstructorBuilder]
     */
    fun addCode(format: String, vararg args: Any?) = apply {
        this.initializer.add(format, *args)
    }

    /**
     * Add a [CodeBlock] to the initializer list.
     * @param codeBlock the block to add
     * @return the given instance of an [PrimaryConstructorBuilder]
     */
    fun addCode(codeBlock: CodeBlock) = apply {
        this.initializer.add(codeBlock)
    }

    /**
     * Add a format string with arguments to the body of the constructor.
     * @param format the format for the block
     * @param args the arguments for the format
     * @return the given instance of an [PrimaryConstructorBuilder]
     */
    fun addBody(format: String, vararg args: Any?) = apply {
        this.body.add(format, *args)
    }

    /**
     * Add a [CodeBlock] to the body of the constructor.
     * @param codeBlock the block to add
     * @return the given instance of an [PrimaryConstructorBuilder]
     */
    fun addBody(codeBlock: CodeBlock) = apply {
        this.body.add(codeBlock)
    }

    /**
     * Creates a new [PrimaryConstructorSpec] from the builder.
     * @return the created instance
     */
    fun build(): PrimaryConstructorSpec = PrimaryConstructorSpec(this)
}
