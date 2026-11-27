package com.sothengski.myloggiz.core.files

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.prop
import com.sothengski.myloggiz.core.domain.Result
import kotlin.test.Test

class ToPickedTest {

    @Test
    fun `read bytes become a picked file with the name`() {
        val result = Result.Success(byteArrayOf(1, 2)).toPicked("Ideas.md")
        assertThat(result).isInstanceOf<Result.Success<PickedFile>>().prop(Result.Success<PickedFile>::data).given { file ->
            assertThat(file.name).isEqualTo("Ideas.md")
            assertThat(file.bytes.toList()).isEqualTo(listOf<Byte>(1, 2))
        }
    }

    @Test
    fun `a read error keeps its reason and gains the file name`() {
        assertThat(Result.Error(FileError.TOO_LARGE).toPicked("Recipes.md"))
            .isEqualTo(Result.Error(PickError(FileError.TOO_LARGE, "Recipes.md")))
        assertThat(Result.Error(FileError.READ_FAILED).toPicked(""))
            .isEqualTo(Result.Error(PickError(FileError.READ_FAILED, "")))
    }
}
