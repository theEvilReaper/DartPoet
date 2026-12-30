package net.theevilreaper.dartpoet

/**
 * The enum contains all modifiers that exist in the programming language dart.
 * @author theEvilReaper
 * @since 1.1.0
 */
enum class DartModifier(internal val identifier: String) {
    @Deprecated("Dart has no public modifier. Everything without the PRIVATE modifier is public")
    PUBLIC(""),
    PRIVATE("_"),
    STATIC("static"),
    LATE("late"),
    FINAL("final"),
    CONST("const"),
    MIXIN("mixin"),
    ABSTRACT("abstract"),
    CO_VARIANT("covariant"),
    SEALED("sealed"),
    BASE("base"),
    INTERFACE("interface"),
    EXTERNAL("external")
}
