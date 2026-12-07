package com.yugentech.ryori.di.module

import com.yugentech.ryori.api.cache.ApiCache
import com.yugentech.ryori.api.cache.CachedApi
import com.yugentech.ryori.api.repository.RecipeRepository
import com.yugentech.ryori.api.repository.RecipeRepositoryImpl
import com.yugentech.ryori.api.service.DrinkService
import com.yugentech.ryori.api.service.FoodService
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.serialization.json.Json
import org.koin.dsl.module

val foodModule = module {
    single {
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
    }
    single { HttpClient(OkHttp) }
    single { ApiCache(dao = get()) }
    single { CachedApi(client = get(), cache = get(), json = get()) }

    single { FoodService(api = get()) }
    single { DrinkService(api = get()) }
    single<RecipeRepository> {
        RecipeRepositoryImpl(foodService = get(), drinkService = get(), settings = get(), cache = get(), json = get())
    }
}
