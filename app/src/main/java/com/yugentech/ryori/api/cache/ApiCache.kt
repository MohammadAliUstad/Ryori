package com.yugentech.ryori.api.cache

import android.util.LruCache
import com.yugentech.ryori.data.local.ApiCacheDao
import com.yugentech.ryori.data.local.ApiCacheEntity
import kotlinx.coroutines.flow.Flow
import kotlin.time.Duration

class ApiCache(private val dao: ApiCacheDao) {
    data class Entry(val body: String, val savedAtMillis: Long) {
        fun isFresh(ttl: Duration, now: Long = System.currentTimeMillis()): Boolean =
            now - savedAtMillis < ttl.inWholeMilliseconds
    }

    private val memory = LruCache<String, Entry>(MEMORY_ENTRIES)

    val sizeBytes: Flow<Long> = dao.sizeBytes()

    suspend fun get(key: String): Entry? {
        memory.get(key)?.let { return it }
        return runCatching { dao.get(key) }
            .getOrNull()
            ?.let { Entry(it.body, it.savedAtMillis) }
            ?.also { memory.put(key, it) }
    }

    suspend fun put(key: String, body: String) {
        val entry = Entry(body, System.currentTimeMillis())
        memory.put(key, entry)
        runCatching { dao.put(ApiCacheEntity(key = key, body = body, savedAtMillis = entry.savedAtMillis)) }
    }

    suspend fun clear() {
        memory.evictAll()
        runCatching { dao.clear() }
    }

    private companion object {
        const val MEMORY_ENTRIES = 256
    }
}
