package com.yugentech.ryori.di.module

import androidx.room.Room
import com.yugentech.ryori.data.local.RyoriDatabase
import com.yugentech.ryori.data.settings.SettingsRepository
import com.yugentech.ryori.data.stats.KitchenRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(androidContext(), RyoriDatabase::class.java, RyoriDatabase.NAME)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
    single { get<RyoriDatabase>().apiCacheDao() }
    single { get<RyoriDatabase>().recentRecipeDao() }
    single { get<RyoriDatabase>().kitchenStatsDao() }

    single { SettingsRepository(dataStore = get(named("settings"))) }
    single { KitchenRepository(recentDao = get(), statsDao = get()) }
}
