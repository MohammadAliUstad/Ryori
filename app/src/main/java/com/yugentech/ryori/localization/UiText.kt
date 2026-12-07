package com.yugentech.ryori.localization

import android.content.Context
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

sealed interface UiText {
    data class Raw(val value: String) : UiText

    class Res(@param:StringRes val id: Int, vararg val args: Any) : UiText {
        override fun equals(other: Any?) = other is Res && id == other.id && args.contentEquals(other.args)
        override fun hashCode() = 31 * id + args.contentHashCode()
    }

    class Plural(@param:PluralsRes val id: Int, val count: Int, vararg val args: Any) : UiText {
        override fun equals(other: Any?) =
            other is Plural && id == other.id && count == other.count && args.contentEquals(other.args)
        override fun hashCode() = 31 * (31 * id + count) + args.contentHashCode()
    }

    fun asString(context: Context): String = when (this) {
        is Raw -> value
        is Res -> context.getString(id, *resolve(args, context))
        is Plural -> context.resources.getQuantityString(id, count, *resolve(args, context))
    }

    companion object {
        private fun resolve(args: Array<out Any>, context: Context): Array<Any> =
            Array(args.size) { i -> (args[i] as? UiText)?.asString(context) ?: args[i] }
    }
}

@Composable
fun UiText.asString(): String = asString(LocalContext.current)
