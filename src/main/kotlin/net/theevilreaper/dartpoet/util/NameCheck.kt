package net.theevilreaper.dartpoet.util

/**
 * Checks that the name isn't empty and doesn't contain whitespaces.
 * @param description the name of the element which is used in the error message
 * @throws IllegalStateException if the name is invalid
 */
internal fun String.checkValidName(description: String) {
    check(isNotBlank() && !contains(" ")) { "The $description name can not be empty or contain whitespaces" }
}
