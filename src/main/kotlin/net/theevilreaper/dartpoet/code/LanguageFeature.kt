package net.theevilreaper.dartpoet.code

import net.theevilreaper.dartpoet.DartVersion

/**
 * Contains the features which require a newer version than Dart 3.0.
 *
 * @param description the name of the feature which is used in the error message
 * @param requiredVersion the first version which supports the feature
 * @author theEvilReaper
 * @since 2.9.0
 */
internal enum class LanguageFeature(
    val description: String,
    val requiredVersion: DartVersion
) {
    EXTENSION_TYPES("Extension types", DartVersion(3, 3)),
    PRIVATE_NAMED_PARAMETERS("Private named parameters", DartVersion(3, 12)),
    PRIMARY_CONSTRUCTORS("Primary constructors", DartVersion(3, 13)),
}
