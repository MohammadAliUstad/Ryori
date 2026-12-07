package com.yugentech.ryori.api.cache

import com.yugentech.ryori.api.error.HttpStatusException
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.URLBuilder
import io.ktor.http.isSuccess
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

object CachePolicy {
    val STATIC: Duration = 7.days
    val LISTS: Duration = 1.days
    val SEARCH: Duration = 1.hours
    val NONE: Duration = Duration.ZERO
}

class CachedApi(
    private val client: HttpClient,
    private val cache: ApiCache,
    private val json: Json
) {
    suspend fun <T> get(
        url: String,
        params: Map<String, String>,
        ttl: Duration,
        deserializer: DeserializationStrategy<T>
    ): T {
        if (ttl <= Duration.ZERO) return json.decodeFromString(deserializer, fetch(url, params))

        val key = cacheKey(url, params)
        val cached = cache.get(key)
        if (cached != null && cached.isFresh(ttl)) {
            runCatching { return json.decodeFromString(deserializer, cached.body) }
        }

        return try {
            val body = fetch(url, params)
            val decoded = json.decodeFromString(deserializer, body)
            cache.put(key, body)
            decoded
        } catch (e: Exception) {
            val fallback = cached?.let { runCatching { json.decodeFromString(deserializer, it.body) }.getOrNull() }
            fallback ?: throw e
        }
    }

    suspend inline fun <reified T> get(
        url: String,
        params: Map<String, String> = emptyMap(),
        ttl: Duration
    ): T = get(url, params, ttl, serializer<T>())

    suspend fun clear() = cache.clear()

    val sizeBytes: Flow<Long> get() = cache.sizeBytes

    private suspend fun fetch(url: String, params: Map<String, String>): String {
        repeat(RETRIES) { attempt ->
            try {
                return fetchOnce(url, params)
            } catch (e: HttpStatusException) {
                if (e.status != 429 && e.status < 500) throw e
                delay(RETRY_DELAY_MILLIS * (attempt + 1))
            }
        }
        return fetchOnce(url, params)
    }

    private suspend fun fetchOnce(url: String, params: Map<String, String>): String {
        val response = client.get(url) {
            params.forEach { (name, value) -> parameter(name, value) }
        }
        if (!response.status.isSuccess()) throw HttpStatusException(response.status.value, url)
        return response.bodyAsText()
    }

    private companion object {
        const val RETRIES = 2
        const val RETRY_DELAY_MILLIS = 600L
    }

    private fun cacheKey(url: String, params: Map<String, String>): String =
        URLBuilder(url).apply {
            params.toSortedMap().forEach { (name, value) -> parameters.append(name, value) }
        }.buildString()
}
