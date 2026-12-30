package net.theevilreaper.dartpoet.corpus

import net.theevilreaper.dartpoet.clazz.ClassSpec
import net.theevilreaper.dartpoet.function.FunctionSpec
import net.theevilreaper.dartpoet.function.typedef.TypeDef
import net.theevilreaper.dartpoet.parameter.ParameterSpec
import net.theevilreaper.dartpoet.property.PropertySpec
import net.theevilreaper.dartpoet.type.FunctionTypeName
import net.theevilreaper.dartpoet.type.INTEGER
import net.theevilreaper.dartpoet.type.VOID
import net.theevilreaper.dartpoet.verify.verifyDartOutput
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("Test nullable and optional parameters")
class NullableParameterCorpusTest {

    private val nullableInteger = INTEGER.copy(nullable = true)

    @Test
    fun `test parameter with a type which is already nullable`() {
        val sizeParameter = ParameterSpec.positional("size", nullableInteger)
            .nullable(true)
            .build()
        val resizeFunction = FunctionSpec.builder("resize")
            .parameter(sizeParameter)
            .addCode("print(size);")
            .build()
        resizeFunction.verifyDartOutput(
            """
            void resize(int? size) {
              print(size);
            }
            """.trimIndent()
        )
    }

    @Test
    fun `test function type with optional parameters`() {
        val callbackType = FunctionTypeName.builder()
            .returns(VOID)
            .parameter(ParameterSpec.optional("size", nullableInteger).build())
            .parameter(ParameterSpec.optional("count", INTEGER).build())
            .nullable()
            .build()
        val button = ClassSpec.builder("Button")
            .property(PropertySpec.builder("callback", callbackType).build())
            .build()
        button.verifyDartOutput(
            """
            class Button {
              void Function([int? size, int count])? callback;
            }
            """.trimIndent()
        )
    }

    @Test
    fun `test typedef with optional parameters`() {
        val callback = TypeDef.function("Callback")
            .returns(VOID)
            .parameter(ParameterSpec.optional("size", nullableInteger).build())
            .parameter(ParameterSpec.optional("count", INTEGER).build())
            .build()
        callback.verifyDartOutput("typedef Callback = void Function([int? size, int count]);")
    }
}
