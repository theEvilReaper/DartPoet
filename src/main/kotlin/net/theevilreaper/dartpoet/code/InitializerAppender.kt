package net.theevilreaper.dartpoet.code

/**
 * An internal interface for writers which need to write an initializer, like ` = 10`.
 *
 * @author theEvilReaper
 * @since 1.0.0
 */
internal interface InitializerAppender {

    /**
     * Writes the initializer with a leading equals sign. Nothing is written if the initializer is empty.
     * @param initBlock the [CodeBlock] which contains the initializer
     * @param writer the [CodeWriter] instance to write the code
     */
    fun writeInitBlock(initBlock: CodeBlock, writer: CodeWriter) {
        if (initBlock.isEmpty()) return
        writer.emitSpace()
        writer.emit("=")
        writer.emitSpace()
        writer.emitCode(initBlock)
    }
}
