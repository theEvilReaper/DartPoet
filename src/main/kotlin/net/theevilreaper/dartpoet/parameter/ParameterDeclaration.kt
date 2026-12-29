package net.theevilreaper.dartpoet.parameter

import net.theevilreaper.dartpoet.DartModifier

/**
 * Describes which kind of field a parameter of a primary constructor declares.
 * More information can be found in the [documentation](https://dart.dev/language/primary-constructors) from dart.
 * @param keyword the keyword which is written in front of the parameter
 * @since 2.9.0
 * @author theEvilReaper
 */
enum class ParameterDeclaration(internal val keyword: String) {

    /**
     * Declares a field which can't be changed, like `final int x`.
     */
    FINAL(DartModifier.FINAL.identifier),

    /**
     * Declares a field which can be changed, like `var int x`.
     */
    VAR("var")
}
