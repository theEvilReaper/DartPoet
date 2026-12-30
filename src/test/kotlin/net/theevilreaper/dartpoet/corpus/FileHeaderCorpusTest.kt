package net.theevilreaper.dartpoet.corpus

import net.theevilreaper.dartpoet.DartFile
import net.theevilreaper.dartpoet.clazz.ClassSpec
import net.theevilreaper.dartpoet.directive.DirectiveFactory
import net.theevilreaper.dartpoet.verify.verifyDartOutput
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("Test the header of a file")
class FileHeaderCorpusTest {

    private val userClass = ClassSpec.builder("User").build()

    @Test
    fun `test header above the documentation and directives`() {
        val file = DartFile.builder("header_with_documentation")
            .header("GENERATED CODE - DO NOT MODIFY BY HAND")
            .header("ignore_for_file: type=lint")
            .doc("Contains the user.")
            .directive(DirectiveFactory.unnamedLib())
            .type(userClass)
            .build()

        file.verifyDartOutput(
            """
            |// GENERATED CODE - DO NOT MODIFY BY HAND
            |// ignore_for_file: type=lint
            |
            |/// Contains the user.
            |library;
            |
            |class User {}
            |
            """.trimMargin()
        )
    }

    @Test
    fun `test header keeps the text as it is`() {
        val longLine = "This line is much longer than the others, contains 100% plain text · and must never be wrapped, " +
                "because the second part would no longer be a comment"
        val file = DartFile.builder("header_with_long_text")
            .header("First\nSecond", "", longLine)
            .type(userClass)
            .build()

        file.verifyDartOutput(
            """
            |// First
            |// Second
            |//
            |// $longLine
            |
            |class User {}
            |
            """.trimMargin()
        )
    }

    @Test
    fun `test header is kept by the builder of a file`() {
        val file = DartFile.builder("header_to_builder")
            .header("GENERATED CODE")
            .type(userClass)
            .build()

        assertEquals(file.toString(), file.toBuilder().build().toString())
    }
}
