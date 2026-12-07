package com.yugentech.ryori.di

import android.app.Application
import android.content.Context
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.yugentech.ryori.di.module.dataStoreModule
import com.yugentech.ryori.di.module.databaseModule
import com.yugentech.ryori.di.module.foodModule
import com.yugentech.ryori.di.module.themeModule
import com.yugentech.ryori.di.module.viewModelModule
import com.yugentech.ryori.localization.AppLocale
import com.yugentech.ryori.localization.AppStrings
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class RyoriApp : Application(), ImageLoaderFactory {
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(AppLocale.wrap(base))
    }

    override fun onCreate() {
        super.onCreate()
        AppStrings.init(this)

        startKoin {
            androidContext(this@RyoriApp)
            modules(
                dataStoreModule,
                databaseModule,
                foodModule,
                themeModule,
                viewModelModule
            )
        }
    }

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .crossfade(IMAGE_CROSSFADE_MILLIS)
            .build()

    private companion object {
        const val IMAGE_CROSSFADE_MILLIS = 400
    }
}
