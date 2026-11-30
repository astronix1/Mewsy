package com.mochyy.mochymusic.shared.data

import com.mochyy.mochymusic.shared.model.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.encodeToJsonElement
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest

/** Bounded browsing cache. Audio stream URLs and audio bytes are deliberately never persisted. */
class CachedMusicRepository(
    private val upstream: MusicRepository,
    private val directory: File = File(System.getProperty("user.home"), ".mochy-music"),
    private val clock: () -> Long = System::currentTimeMillis,
    private val limitBytes: Long = 20L * 1024 * 1024,
    private val maxEntries: Int = 200,
) : MusicRepository by upstream {
    @Serializable
    private data class Entry(val savedAt: Long, val payload: JsonElement)
    private val json = Json { ignoreUnknownKeys = true }
    private val cacheDir = File(directory, "browse-cache")
    private val favoritesFile = File(directory, "favorites.json")
    private val lock = Any()
    private var generation = 0L
    private var homeFromCache = false
    private var offlineFallback = false

    private fun file(key: String): File {
        val hash = MessageDigest.getInstance("SHA-256").digest(key.toByteArray()).joinToString("") { "%02x".format(it) }
        return File(cacheDir, "$hash.json")
    }

    private fun read(key: String): Entry? = runCatching {
        val target = file(key)
        if (!target.isFile || target.length() > limitBytes) null else json.decodeFromString<Entry>(target.readText())
    }.getOrNull()

    private fun atomicWrite(target: File, text: String) {
        check(target.parentFile.isDirectory || target.parentFile.mkdirs()) { "Unable to create storage folder" }
        val temp = File.createTempFile("mewsy-", ".tmp", target.parentFile)
        try {
            temp.writeText(text)
            try {
                Files.move(temp.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            } catch (_: java.nio.file.AtomicMoveNotSupportedException) {
                Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
            }
        } finally { temp.delete() }
    }

    private fun trim() {
        val files = cacheDir.listFiles { f -> f.extension == "json" }?.sortedByDescending { it.lastModified() }.orEmpty()
        var bytes = 0L
        files.forEachIndexed { index, file ->
            bytes += file.length()
            if (index >= maxEntries || bytes > limitBytes) file.delete()
        }
    }

    private suspend inline fun <reified T> cached(
        key: String,
        ttl: Long,
        force: Boolean = false,
        crossinline shouldCache: (T) -> Boolean = { true },
        crossinline fetch: suspend () -> Result<T>,
    ): Result<T> = withContext(Dispatchers.IO) {
        val (saved, epoch) = synchronized(lock) { read(key) to generation }
        val previous = saved?.let { runCatching { json.decodeFromJsonElement<T>(it.payload) }.getOrNull() }
        if (!force && previous != null && saved != null && clock() - saved.savedAt in 0 until ttl) {
            synchronized(lock) { if (key == "home") { homeFromCache = true; offlineFallback = false } }
            return@withContext Result.success(previous)
        }
        val result = try { fetch() } catch (cancel: CancellationException) { throw cancel }
            catch (error: Exception) { Result.failure(error) }
        result.exceptionOrNull()?.let { if (it is CancellationException) throw it }
        if (result.isSuccess) {
            val value = result.getOrThrow()
            synchronized(lock) {
                if (epoch == generation) {
                    if (shouldCache(value)) runCatching {
                        atomicWrite(file(key), json.encodeToString(Entry(clock(), json.encodeToJsonElement(value))))
                        trim()
                    }
                    if (key == "home") { homeFromCache = false; offlineFallback = false }
                }
            }
            result
        } else if (previous != null) {
            synchronized(lock) { if (key == "home") { homeFromCache = true; offlineFallback = true } }
            Result.success(previous)
        } else result
    }

    override suspend fun cachedHome(): List<HomeSectionItem> = withContext(Dispatchers.IO) {
        synchronized(lock) { read("home")?.let { runCatching { json.decodeFromJsonElement<List<HomeSectionItem>>(it.payload) }.getOrNull() }.orEmpty() }
    }
    override suspend fun loadHome(forceRefresh: Boolean) = cached("home", 15 * 60_000L, forceRefresh, { it.isNotEmpty() }) {
        upstream.loadHome(forceRefresh).mapCatching { sections ->
            check(sections.isNotEmpty()) { "No recommendations returned. Try refreshing in a moment." }
            sections
        }
    }
    override suspend fun searchSongs(query: String) = cached("search:${query.trim().lowercase()}", 6 * 60 * 60_000L) { upstream.searchSongs(query) }
    override suspend fun loadCollection(collection: CollectionItem) = cached("collection:${collection.type}:${collection.browseId}", 24 * 60 * 60_000L) { upstream.loadCollection(collection) }
    override suspend fun fetchLyrics(track: TrackItem): List<LyricLine> = cached("lyrics:${track.id}", 30 * 24 * 60 * 60_000L, shouldCache = { it.isNotEmpty() }) {
        Result.success(upstream.fetchLyrics(track))
    }.getOrDefault(emptyList())

    private fun favorites(): List<TrackItem> = if (!favoritesFile.exists()) emptyList() else json.decodeFromString(favoritesFile.readText())
    override suspend fun getLikedSongs(): List<TrackItem> = withContext(Dispatchers.IO) { synchronized(lock) { favorites() } }
    override suspend fun setLiked(track: TrackItem, liked: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        synchronized(lock) {
            runCatching {
                val songs = favorites().filterNot { it.id == track.id }
                atomicWrite(favoritesFile, json.encodeToString(if (liked) listOf(track) + songs else songs))
            }
        }
    }
    override suspend fun cacheInfo(): CacheInfo = withContext(Dispatchers.IO) {
        synchronized(lock) {
            val files = cacheDir.listFiles { f -> f.extension == "json" }.orEmpty()
            CacheInfo(files.sumOf { it.length() }, files.size, limitBytes, read("home")?.savedAt, homeFromCache, offlineFallback)
        }
    }
    override suspend fun clearCache(): Result<Unit> = withContext(Dispatchers.IO) {
        synchronized(lock) {
            runCatching {
                generation++
                cacheDir.listFiles()?.filter { it.extension == "json" }?.forEach { check(it.delete()) { "Unable to remove cached item" } }
                homeFromCache = false
                offlineFallback = false
            }
        }
    }
}
