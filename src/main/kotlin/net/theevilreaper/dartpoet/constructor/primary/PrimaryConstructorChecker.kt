package net.theevilreaper.dartpoet.constructor.primary

import net.theevilreaper.dartpoet.constructor.ConstructorBase
import net.theevilreaper.dartpoet.constructor.ConstructorSpec
import net.theevilreaper.dartpoet.constructor.factory.FactorySpec
import net.theevilreaper.dartpoet.property.PropertySpec
import net.theevilreaper.dartpoet.util.StringHelper

/**
 * Checks that a primary constructor fits to the other members of the type which contains it.
 * @since 2.9.0
 * @author theEvilReaper
 */
internal object PrimaryConstructorChecker {

    // Matches the initializer of a redirecting constructor, like `this(1)` or `this.named(1)`
    private val REDIRECT = Regex("""^\s*this(\.\w+)?\(""")

    /**
     * Checks the primary constructor against the other constructors and the properties of the type.
     * @param primary the primary constructor to check
     * @param constructors the other constructors of the type
     * @param properties the properties of the type
     */
    fun check(primary: PrimaryConstructorSpec, constructors: Set<ConstructorBase>, properties: Set<PropertySpec>) {
        val names = constructors.map { if (it is FactorySpec) it.named else (it as ConstructorSpec).named }
        check(names.none { it.orEmpty() == primary.named.orEmpty() }) {
            "The class already has a primary constructor with the same name"
        }

        val notRedirecting = constructors.filterIsInstance<ConstructorSpec>()
            .filterNot { REDIRECT.containsMatchIn(it.initializer.toString()) }
            .map { if (it.isNamed) "${it.name}.${it.named}" else it.name }
        check(notRedirecting.isEmpty()) {
            "Other constructors must redirect to the primary constructor: $notRedirecting"
        }

        val fields = primary.parameters.filter { it.declaration != null }.map { it.name }
        val duplicates = fields intersect properties
            .map { StringHelper.ensureVariableNameWithPrivateModifier(it.name, it.isPrivate) }.toSet()
        check(duplicates.isEmpty()) {
            "The primary constructor already declares these properties: $duplicates"
        }
    }
}
