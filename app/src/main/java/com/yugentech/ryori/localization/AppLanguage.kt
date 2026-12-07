package com.yugentech.ryori.localization

import androidx.annotation.StringRes
import com.yugentech.ryori.R

enum class AppLanguage(
    val tag: String,
    val nativeName: String,
    @param:StringRes val displayName: Int
) {
    English("en", "English", R.string.language_name_english),
    Spanish("es", "Español", R.string.language_name_spanish),
    Portuguese("pt-BR", "Português", R.string.language_name_portuguese),
    French("fr", "Français", R.string.language_name_french),
    German("de", "Deutsch", R.string.language_name_german),
    Hindi("hi", "हिन्दी", R.string.language_name_hindi),
    Japanese("ja", "日本語", R.string.language_name_japanese),
    Korean("ko", "한국어", R.string.language_name_korean),
    Chinese("zh-CN", "中文", R.string.language_name_chinese),
    Russian("ru", "Русский", R.string.language_name_russian);

    companion object {
        fun fromTag(tag: String?): AppLanguage? {
            if (tag.isNullOrBlank()) return null
            entries.firstOrNull { it.tag.equals(tag, ignoreCase = true) }?.let { return it }
            val language = tag.substringBefore('-').substringBefore('_')
            return entries.firstOrNull { it.tag.substringBefore('-').equals(language, ignoreCase = true) }
        }
    }
}
