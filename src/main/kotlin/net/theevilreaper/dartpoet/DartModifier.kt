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
    WITH("with"),
    ASYNC("async"),
    CONST("const"),
    EXTENSION("extension"),
    ENUM("enum"),
    MIXIN("mixin"),
    ABSTRACT("abstract"),
    FACTORY("factory"),
    CLASS("class"),
    ON("on"),
    TYPEDEF("typedef"),
    REQUIRED("required"),
    CO_VARIANT("covariant"),
    SEALED("sealed"),
    BASE("base"),
    INTERFACE("interface"),
    OPERATOR("operator"),
    EXTERNAL("external")
}
