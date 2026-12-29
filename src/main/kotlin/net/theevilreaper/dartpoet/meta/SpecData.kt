package net.theevilreaper.dartpoet.meta

import net.theevilreaper.dartpoet.DartModifier
import net.theevilreaper.dartpoet.annotation.AnnotationSpec

/**
 * The class is the implementation of the [SpecMethods] interface.
 * It combines [AnnotationData] and [ModifierData].
 * @author theEvilReaper
 * @since 1.0.0
 */
class SpecData private constructor(
    annotationData: AnnotationData,
    modifierData: ModifierData
) : SpecMethods<Unit>, AnnotationMethods<Unit> by annotationData, ModifierMethods<Unit> by modifierData {

    internal val modifiers: MutableSet<DartModifier> = modifierData.modifiers
    internal val annotations: MutableList<AnnotationSpec> = annotationData.annotations

    constructor(vararg modifiers: DartModifier) : this(AnnotationData(), ModifierData()) {
        this.modifiers += modifiers
    }
}
