package net.theevilreaper.dartpoet

/**
 * The [DartVersion] represents a language version of Dart, like `3.10`.
 *
 * @param major the major version
 * @param minor the minor version
 * @throws IllegalArgumentException if the version is older than Dart 3.0
 * @author theEvilReaper
 * @since 2.9.0
 */
data class DartVersion(
    val major: Int,
    val minor: Int
) : Comparable<DartVersion> {

    init {
        require(major >= 3 && minor >= 0) { "DartPoet requires Dart 3.0 or newer, but got: $this" }
    }

    override fun compareTo(other: DartVersion): Int = compareValuesBy(this, other, DartVersion::major, DartVersion::minor)

    override fun toString(): String = "$major.$minor"
}
