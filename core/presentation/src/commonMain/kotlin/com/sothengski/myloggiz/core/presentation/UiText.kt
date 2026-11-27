package com.sothengski.myloggiz.core.presentation

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

/**
 * Text shown to the user that is either a Compose Multiplatform string
 * resource or an already-resolved dynamic value.
 *
 * Use [asString] inside composition and [asStringAsync] outside it
 * (for example when showing a snackbar from a ViewModel event).
 */
sealed interface UiText {
    data class DynamicString(val value: String) : UiText

    /**
     * A string resource formatted with [args]. An argument that is itself a
     * [UiText] is resolved first, so messages can embed other resources
     * (for example "Imported “Untitled”").
     */
    class Resource(
        val id: StringResource,
        val args: Array<Any> = emptyArray(),
    ) : UiText {
        override fun equals(other: Any?): Boolean =
            other is Resource && other.id == id && other.args.contentEquals(args)

        override fun hashCode(): Int = 31 * id.hashCode() + args.contentHashCode()

        override fun toString(): String = "Resource(${id.key}, ${args.contentToString()})"
    }

    @Composable
    fun asString(): String = when (this) {
        is DynamicString -> value
        is Resource -> stringResource(id, *args.map { if (it is UiText) it.asString() else it }.toTypedArray())
    }

    suspend fun asStringAsync(): String = when (this) {
        is DynamicString -> value
        is Resource -> getString(id, *args.resolvedAsync())
    }
}

/** [args] with every [UiText] replaced by its resolved text; other values are kept. */
internal suspend fun Array<Any>.resolvedAsync(): Array<Any> =
    map { if (it is UiText) it.asStringAsync() else it }.toTypedArray()
