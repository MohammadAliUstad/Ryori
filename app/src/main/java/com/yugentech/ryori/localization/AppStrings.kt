package com.yugentech.ryori.localization

import android.content.Context
import androidx.annotation.StringRes

object AppStrings {
    private lateinit var app: Context

    fun init(context: Context) {
        app = context.applicationContext
    }

    val context: Context get() = AppLocale.localized(app)

    private val resources get() = context.resources

    fun get(@StringRes id: Int, vararg args: Any): String = resources.getString(id, *args)
}
