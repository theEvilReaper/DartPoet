package net.theevilreaper.dartpoet.meta

import net.theevilreaper.dartpoet.function.FunctionSpec
import net.theevilreaper.dartpoet.operator.DartOperatorSpec

/**
 * Defines builder methods for declarations that can contain functions and operators.
 *
 * Only [functions] and [operators] with an [Iterable] have to be implemented, all other methods are based on them.
 *
 * @param T the concrete builder type for fluent method chaining
 * @author theEvilReaper
 * @since 2.9.0
 */
interface FunctionMethods<T> {

    /**
     * Adds a function.
     *
     * @param function the function to add
     * @return this builder instance
     */
    fun function(function: FunctionSpec): T = functions(listOf(function))

    /**
     * Adds a function which is created by the given function.
     *
     * @param function the function which creates the function
     * @return this builder instance
     */
    fun function(function: () -> FunctionSpec): T = functions(listOf(function()))

    /**
     * Adds multiple functions.
     *
     * @param functions the functions to add
     * @return this builder instance
     */
    fun functions(vararg functions: FunctionSpec): T = functions(functions.asList())

    /**
     * Adds multiple functions.
     *
     * @param functions the functions to add
     * @return this builder instance
     */
    fun functions(functions: Iterable<FunctionSpec>): T

    /**
     * Adds an operator.
     *
     * @param operator the operator to add
     * @return this builder instance
     */
    fun operator(operator: DartOperatorSpec): T = operators(listOf(operator))

    /**
     * Adds an operator which is created by the given function.
     *
     * @param operator the function which creates the operator
     * @return this builder instance
     */
    fun operator(operator: () -> DartOperatorSpec): T = operators(listOf(operator()))

    /**
     * Adds multiple operators.
     *
     * @param operators the operators to add
     * @return this builder instance
     */
    fun operators(vararg operators: DartOperatorSpec): T = operators(operators.asList())

    /**
     * Adds multiple operators.
     *
     * @param operators the operators to add
     * @return this builder instance
     */
    fun operators(operators: Iterable<DartOperatorSpec>): T
}
