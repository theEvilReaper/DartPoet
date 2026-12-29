package net.theevilreaper.dartpoet.util

import net.theevilreaper.dartpoet.operator.DartOperatorSpec

/**
 * Checks that the collection doesn't contain the same element twice.
 * @param description the name of the elements which is used in the error message
 * @throws IllegalStateException if there are duplicates
 */
internal fun <T> Collection<T>.checkNoDuplicates(description: String) {
    val duplicates = groupingBy { it }.eachCount().filterValues { it > 1 }.keys
    check(duplicates.isEmpty()) { "Duplicate $description found: $duplicates" }
}

/**
 * Checks that no operator is defined twice.
 * The operators are compared and not their symbols, because the binary and the unary minus share the same symbol.
 * @throws IllegalStateException if there are duplicates
 */
internal fun Collection<DartOperatorSpec>.checkNoDuplicateOperators() {
    val duplicates = groupingBy { it.operator }.eachCount().filterValues { it > 1 }.keys
    check(duplicates.isEmpty()) { "Duplicate operator(s) found: ${duplicates.map { it.symbol }}" }
}
