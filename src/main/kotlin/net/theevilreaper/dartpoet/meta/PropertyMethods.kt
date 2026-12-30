package net.theevilreaper.dartpoet.meta

import net.theevilreaper.dartpoet.property.PropertySpec
import net.theevilreaper.dartpoet.property.consts.ConstantPropertySpec

/**
 * Defines builder methods for declarations that can contain properties and constants.
 *
 * Only [properties] and [constants] with an [Iterable] have to be implemented, all other methods are based on them.
 *
 * @param T the concrete builder type for fluent method chaining
 * @author theEvilReaper
 * @since 2.9.0
 */
interface PropertyMethods<T> {

    /**
     * Adds a property.
     *
     * @param property the property to add
     * @return this builder instance
     */
    fun property(property: PropertySpec): T = properties(listOf(property))

    /**
     * Adds a property which is created by the given function.
     *
     * @param property the function which creates the property
     * @return this builder instance
     */
    fun property(property: () -> PropertySpec): T = properties(listOf(property()))

    /**
     * Adds multiple properties.
     *
     * @param properties the properties to add
     * @return this builder instance
     */
    fun properties(vararg properties: PropertySpec): T = properties(properties.asList())

    /**
     * Adds multiple properties.
     *
     * @param properties the properties to add
     * @return this builder instance
     */
    fun properties(properties: Iterable<PropertySpec>): T

    /**
     * Adds a constant.
     *
     * @param constant the constant to add
     * @return this builder instance
     */
    fun constant(constant: ConstantPropertySpec): T = constants(listOf(constant))

    /**
     * Adds a constant which is created by the given function.
     *
     * @param constant the function which creates the constant
     * @return this builder instance
     */
    fun constant(constant: () -> ConstantPropertySpec): T = constants(listOf(constant()))

    /**
     * Adds multiple constants.
     *
     * @param constants the constants to add
     * @return this builder instance
     */
    fun constants(vararg constants: ConstantPropertySpec): T = constants(constants.asList())

    /**
     * Adds multiple constants.
     *
     * @param constants the constants to add
     * @return this builder instance
     */
    fun constants(constants: Iterable<ConstantPropertySpec>): T
}
