package net.theevilreaper.dartpoet.parameter

import org.jetbrains.annotations.ApiStatus.Internal

/**
 * The [ParameterChecker] provides a set of functions to check the validity of parameters.
 * @since 1.0.0
 * @version 1.0.0
 * @author theEvilReaper
 */
@Internal
internal object ParameterChecker {

    /**
     * Checks if the given parameters are valid for a function.
     * @param parameters the parameters to check
     */
    fun checkRequiredPositional(parameters: List<ParameterSpec>) {
        if (parameters.isEmpty()) return
        parameters.forEach {
            require(!it.hasInitializer) {
                "Required parameters must not have an initializer"
            }
        }
    }

    /**
     * Checks that none of the given parameters declares a field.
     * Dart only allows declaring parameters in a primary constructor.
     * @param parameters the parameters to check
     */
    fun checkNoDeclaringParameters(parameters: List<ParameterSpec>) {
        val declaring = parameters.filter { it.declaration != null }.map { it.name }
        check(declaring.isEmpty()) {
            "Only a primary constructor can have declaring parameters, but got: $declaring"
        }
    }

    /**
     * Checks if the given parameters are valid for a function.
     * @param parameters the parameters to check
     */
    fun checkOptionalParameters(parameters: List<ParameterSpec>) {
        if (parameters.isEmpty()) return
        parameters.forEach {
            require((it.isNullable || it.hasInitializer)) {
                "Optional parameters must be nullable or have an initializer"
            }
        }
    }
}