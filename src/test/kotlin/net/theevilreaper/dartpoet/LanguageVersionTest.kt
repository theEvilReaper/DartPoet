package net.theevilreaper.dartpoet

import net.theevilreaper.dartpoet.clazz.ClassSpec
import net.theevilreaper.dartpoet.constructor.ConstructorSpec
import net.theevilreaper.dartpoet.constructor.primary.PrimaryConstructorSpec
import net.theevilreaper.dartpoet.extension.type.ExtensionTypeSpec
import net.theevilreaper.dartpoet.parameter.ParameterDeclaration
import net.theevilreaper.dartpoet.parameter.ParameterSpec
import net.theevilreaper.dartpoet.property.PropertySpec
import net.theevilreaper.dartpoet.spec.TypeSpec
import net.theevilreaper.dartpoet.type.INTEGER
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.util.stream.Stream

@DisplayName("Test the language version of a file")
class LanguageVersionTest {

    companion object {

        private val extensionType = ExtensionTypeSpec.builder("Id", ParameterSpec.positional("value", INTEGER).build())
            .build()

        private val privateNamedParameter = ClassSpec.builder("Point")
            .property(PropertySpec.builder("x", INTEGER).modifier(DartModifier.PRIVATE).build())
            .constructor(
                ConstructorSpec.builder("Point")
                    .parameter(ParameterSpec.required("_x").build())
                    .build()
            )
            .build()

        private val primaryClass = ClassSpec.builder("Point")
            .primaryConstructor(PrimaryConstructorSpec.builder().build())
            .build()

        private val fieldWithParameter = ClassSpec.builder("Point")
            .primaryConstructor(
                PrimaryConstructorSpec.builder()
                    .parameter(ParameterSpec.positional("raw", INTEGER).build())
                    .build()
            )
            .property(
                PropertySpec.builder("twice", INTEGER)
                    .initWith("raw * 2")
                    .build()
            )
            .build()

        private val privateDeclaration = ClassSpec.builder("Point")
            .primaryConstructor(
                PrimaryConstructorSpec.builder()
                    .parameter(ParameterSpec.required("_x", INTEGER).declaring(ParameterDeclaration.FINAL).build())
                    .build()
            )
            .build()

        @JvmStatic
        private fun features(): Stream<Arguments> = Stream.of(
            Arguments.of("Extension types", extensionType, DartVersion(3, 2), DartVersion(3, 3)),
            Arguments.of("Private named parameters", privateNamedParameter, DartVersion(3, 11), DartVersion(3, 12)),
            Arguments.of("Private named parameters", privateDeclaration, DartVersion(3, 11), DartVersion(3, 12)),
            Arguments.of("Primary constructors", fieldWithParameter, DartVersion(3, 12), DartVersion(3, 13)),
        )
    }

    @ParameterizedTest(name = "{0} require Dart {3}")
    @MethodSource("features")
    fun `test feature is checked against the version`(
        feature: String,
        type: TypeSpec,
        tooOld: DartVersion,
        required: DartVersion
    ) {
        val exception = assertThrows<IllegalStateException> {
            DartFile.builder("test").languageVersion(tooOld).type(type).build()
        }
        assertEquals("$feature require Dart $required, but the file uses Dart $tooOld", exception.message)

        assertDoesNotThrow {
            DartFile.builder("test").languageVersion(required).type(type).build()
        }
    }

    @Test
    fun `test a newer version does not change the output`() {
        val file = DartFile.builder("test").type(primaryClass).build()
        val fileWithVersion = file.toBuilder().languageVersion(DartVersion(3, 14)).build()
        assertEquals(file.toString(), fileWithVersion.toString())
    }

    @Test
    fun `test toBuilder keeps the version`() {
        val file = DartFile.builder("test").languageVersion(DartVersion(3, 2)).build()
        assertThrows<IllegalStateException> {
            file.toBuilder().type(extensionType).build()
        }
    }
}
