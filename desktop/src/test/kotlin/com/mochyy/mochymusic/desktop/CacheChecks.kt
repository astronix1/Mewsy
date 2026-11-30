package com.mochyy.mochymusic.desktop

import com.mochyy.mochymusic.shared.data.CachedMusicRepository
import com.mochyy.mochymusic.shared.data.MusicRepository
import com.mochyy.mochymusic.shared.model.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.nio.file.Files

internal suspend fun runCacheChecks() = coroutineScope {
    val folder = Files.createTempDirectory("mochy-cache-check-").toFile()
    var now = 1_000_000L
    val song = TrackItem("song", "A song", "An artist")
    val source = object : MusicRepository {
        var homeCalls = 0
        var searchCalls = 0
        var fail = false
        var cancel = false
        var gate: CompletableDeferred<Unit>? = null
        var entered: CompletableDeferred<Unit>? = null
        override suspend fun loadHome(forceRefresh: Boolean): Result<List<HomeSectionItem>> {
            homeCalls++
            entered?.complete(Unit)
            gate?.await()
            if (cancel) return Result.failure(CancellationException("cancelled"))
            return if (fail) Result.failure(IllegalStateException("offline"))
            else Result.success(listOf(HomeSectionItem("Home", items = listOf(HomeCardItem.Song(song)))))
        }
        override suspend fun searchSongs(query: String): Result<List<TrackItem>> { searchCalls++; return Result.success(listOf(song)) }
        override suspend fun loadCollection(collection: CollectionItem) = Result.success(CollectionDetail(collection.title, "", null, listOf(song)))
        override suspend fun resolveAudioStream(videoId: String) = Result.success(ResolvedStream("https://example.invalid/ephemeral-token", "", "audio/mp4"))
        override suspend fun fetchLyrics(track: TrackItem) = listOf(LyricLine(0, "A lyric"))
        override suspend fun extractCoverColorRgb(imageUrl: String?): Int? = null
        override suspend fun recordPlay(track: TrackItem) {}
        override suspend fun getRecentlyPlayed() = listOf(song)
    }
    val repo = CachedMusicRepository(source, folder, { now })
    check(repo.loadHome().isSuccess)
    check(repo.loadHome().isSuccess && source.homeCalls == 1) { "Fresh cache should avoid network" }
    check(repo.cacheInfo().homeFromCache)
    val restarted = CachedMusicRepository(source, folder, { now })
    check(restarted.cachedHome().first().items.first().title == song.title) { "Home cache must survive restart" }
    check(restarted.loadHome().isSuccess && source.homeCalls == 1)
    check(repo.loadHome(true).isSuccess && source.homeCalls == 2) { "Refresh should bypass TTL" }
    now += 16 * 60_000L
    source.fail = true
    check(repo.loadHome().isSuccess && repo.cacheInfo().offlineFallback) { "Expired data should remain available offline" }
    source.cancel = true
    check(runCatching { repo.loadHome(true) }.exceptionOrNull() is CancellationException) { "Cancellation must not become cached success" }
    source.cancel = false
    source.fail = false
    repo.searchSongs(" Tycho ")
    repo.searchSongs("tycho")
    check(source.searchCalls == 1) { "Equivalent searches should share cache" }
    check(repo.setLiked(song, true).isSuccess)
    check(repo.setLiked(song, true).isSuccess && restarted.getLikedSongs().size == 1) { "Favorites should persist without duplicates" }
    repo.resolveAudioStream("song")
    check(folder.walkTopDown().filter { it.isFile }.none { it.readText().contains("ephemeral-token") }) { "Stream tokens must never be persisted" }
    check(repo.clearCache().isSuccess && repo.cacheInfo().entries == 0)
    check(restarted.getLikedSongs() == listOf(song)) { "Clearing cache must preserve favorites" }
    source.gate = CompletableDeferred()
    source.entered = CompletableDeferred()
    val pending = async { repo.loadHome(true) }
    source.entered!!.await()
    repo.clearCache()
    source.gate!!.complete(Unit)
    pending.await()
    check(repo.cacheInfo().entries == 0) { "In-flight writes must not repopulate cleared cache" }
    source.gate = null
    source.entered = null
    repo.loadHome(true)
    folder.resolve("browse-cache").listFiles()!!.first().writeText("corrupt json")
    val before = source.homeCalls
    check(repo.loadHome().isSuccess && source.homeCalls == before + 1) { "Corrupt cache should recover through network" }
    val bounded = CachedMusicRepository(source, folder.resolve("bounded"), { now }, limitBytes = 2_000, maxEntries = 3)
    repeat(12) { bounded.searchSongs("query-$it") }
    check(bounded.cacheInfo().entries <= 3 && bounded.cacheInfo().bytes <= 2_000) { "Cache must stay bounded" }
    folder.resolve("favorites.json").writeText("invalid")
    check(repo.setLiked(song, false).isFailure && folder.resolve("favorites.json").readText() == "invalid") { "Unreadable favorites must not be overwritten" }
    folder.deleteRecursively()
    println("CACHE CHECKS PASSED: disk persistence, TTL, forced refresh, offline fallback, cancellation, normalization, favorites, safe clear, in-flight invalidation, corrupt cache recovery, size limits, no stream persistence.")
}
