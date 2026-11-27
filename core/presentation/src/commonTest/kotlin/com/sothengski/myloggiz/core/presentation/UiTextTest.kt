package com.sothengski.myloggiz.core.presentation

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEqualTo
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class UiTextTest {

    @Test
    fun `dynamic strings come back verbatim and are never formatted or trimmed`() = runTest {
        listOf(
            "",
            "   ",
            "Weekend checklist",
            "%s %d {0}",
            "👨‍👩‍👧‍👦 family 👍🏽",
            "é vs é",
            "مرحبا",
            "line one\nline two",
        ).forEach { value ->
            assertThat(UiText.DynamicString(value).asStringAsync(), name = "value=\"$value\"")
                .isEqualTo(value)
        }
    }

    @Test
    fun `dynamic strings with the same value are equal so state updates dedupe`() {
        assertThat(UiText.DynamicString("Ideas")).isEqualTo(UiText.DynamicString("Ideas"))
        assertThat(UiText.DynamicString("Ideas")).isNotEqualTo(UiText.DynamicString("ideas"))
    }

    @Test
    fun `ui text arguments are resolved and other arguments are kept as they are`() = runTest {
        val args: Array<Any> = arrayOf(UiText.DynamicString("Ideas.md"), 3, "plain")
        assertThat(args.resolvedAsync().toList()).isEqualTo(listOf<Any>("Ideas.md", 3, "plain"))
    }
}
