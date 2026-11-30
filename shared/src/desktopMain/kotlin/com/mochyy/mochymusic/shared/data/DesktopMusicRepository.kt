package com.mochyy.mochymusic.shared.data

import com.mochyy.mochymusic.shared.model.CollectionDetail
import com.mochyy.mochymusic.shared.model.CollectionItem
import com.mochyy.mochymusic.shared.model.CollectionType
import com.mochyy.mochymusic.shared.model.HomeCardItem
import com.mochyy.mochymusic.shared.model.HomeSectionItem
import com.mochyy.mochymusic.shared.model.LyricLine
import com.mochyy.mochymusic.shared.model.ResolvedStream
import com.mochyy.mochymusic.shared.model.TrackItem
import com.music.innertube.YouTube
import com.music.innertube.models.AlbumItem
import com.music.innertube.models.PlaylistItem
import com.music.innertube.models.SongItem
import com.music.innertube.models.WatchEndpoint
import com.music.innertube.models.YouTubeClient
import com.music.innertube.models.response.PlayerResponse
import com.music.lrclib.LrcLib
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import javax.imageio.ImageIO

@Serializable
private data class PlayHistoryEntry(
    val id: String,
    val title: String,
    val artists: String,
    val album: String? = null,
    val durationSeconds: Int? = null,
    val thumbnailUrl: String? = null,
    val playCount: Int = 1,
    val lastPlayedAt: Long = 0L,
)

class DesktopMusicRepository : MusicRepository {

    private val colorCache = ConcurrentHashMap<String, Int>()
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = false }
    private val historyFile: File by lazy {
        val dir = File(System.getProperty("user.home"), ".mochy-music")
        if (!dir.exists()) dir.mkdirs()
        File(dir, "history.json")
    }
    private val historyLock = Any()

    override suspend fun recordPlay(track: TrackItem) = withContext(Dispatchers.IO) {
        synchronized(historyLock) {
            val current = readHistoryInternal().toMutableList()
            val now = System.currentTimeMillis()
            val existingIdx = current.indexOfFirst { it.id == track.id }
            if (existingIdx >= 0) {
                val old = current[existingIdx]
                current[existingIdx] = old.copy(
                    title = track.title,
                    artists = track.artists,
                    album = track.album ?: old.album,
                    durationSeconds = track.durationSeconds ?: old.durationSeconds,
                    thumbnailUrl = track.thumbnailUrl ?: old.thumbnailUrl,
                    playCount = old.playCount + 1,
                    lastPlayedAt = now,
                )
            } else {
                current.add(
                    PlayHistoryEntry(
                        id = track.id,
                        title = track.title,
                        artists = track.artists,
                        album = track.album,
                        durationSeconds = track.durationSeconds,
                        thumbnailUrl = track.thumbnailUrl,
                        playCount = 1,
                        lastPlayedAt = now,
                    ),
                )
            }
            val trimmed = current.sortedByDescending { it.lastPlayedAt }.take(100)
            runCatching {
                historyFile.writeText(json.encodeToString(trimmed))
            }
        }
        Unit
    }

    override suspend fun getRecentlyPlayed(): List<TrackItem> = withContext(Dispatchers.IO) {
        synchronized(historyLock) {
            readHistoryInternal()
                .sortedByDescending { it.lastPlayedAt }
                .map { it.toTrackItem() }
        }
    }

    override suspend fun loadHome(forceRefresh: Boolean): Result<List<HomeSectionItem>> = withContext(Dispatchers.IO) {
        runCatching {
            coroutineScope {
                val history = synchronized(historyLock) { readHistoryInternal() }
                val homeDeferred = async { YouTube.home() }

                val personalizedSections = mutableListOf<HomeSectionItem>()

                if (history.isNotEmpty()) {
                    val recentTracks = history.sortedByDescending { it.lastPlayedAt }.take(12).map { it.toTrackItem() }
                    personalizedSections.add(
                        HomeSectionItem(
                            title = "Jump Back In",
                            strapline = "Recently Played",
                            items = recentTracks.map { HomeCardItem.Song(it) },
                            isTrackGrid = recentTracks.size >= 3,
                        ),
                    )

                    // Pick top-played / most-recent seed for personalized YouTube Music radio + related shelves
                    val seed = history
                        .sortedWith(compareByDescending<PlayHistoryEntry> { it.playCount }.thenByDescending { it.lastPlayedAt })
                        .firstOrNull()

                    if (seed != null) {
                        val nextResult = YouTube.next(WatchEndpoint(videoId = seed.id)).getOrNull()
                        val radioTracks = nextResult?.items.orEmpty()
                            .filter { it.id != seed.id }
                            .distinctBy { it.id }
                            .take(15)
                            .map { it.toTrackItem() }

                        if (radioTracks.isNotEmpty()) {
                            personalizedSections.add(
                                HomeSectionItem(
                                    title = "Because you listened to ${seed.title}",
                                    strapline = "Personalized Mix",
                                    items = radioTracks.map { HomeCardItem.Song(it) },
                                    isTrackGrid = radioTracks.size >= 6,
                                ),
                            )
                        }

                        val relatedEndpoint = nextResult?.relatedEndpoint
                        if (relatedEndpoint != null) {
                            val related = YouTube.related(relatedEndpoint).getOrNull()
                            val relatedCollections = (
                                related?.albums.orEmpty().map { it.toCollectionItem() } +
                                    related?.playlists.orEmpty().map { it.toCollectionItem() }
                                ).distinctBy { it.id }.take(12)

                            if (relatedCollections.isNotEmpty()) {
                                personalizedSections.add(
                                    HomeSectionItem(
                                        title = "Recommended for you",
                                        strapline = "Albums & Playlists",
                                        items = relatedCollections.map { HomeCardItem.Collection(it) },
                                        isTrackGrid = false,
                                    ),
                                )
                            }
                        }
                    }
                }

                val ytHome = homeDeferred.await().getOrNull()?.sections.orEmpty().mapIndexedNotNull { index, section ->
                    val mapped = section.items.mapNotNull { item ->
                        when (item) {
                            is SongItem -> HomeCardItem.Song(item.toTrackItem())
                            is AlbumItem -> HomeCardItem.Collection(item.toCollectionItem())
                            is PlaylistItem -> HomeCardItem.Collection(item.toCollectionItem())
                            else -> null
                        }
                    }
                    if (mapped.isEmpty()) {
                        null
                    } else {
                        val mostlySongs = mapped.count { it is HomeCardItem.Song } >= (mapped.size * 2) / 3
                        HomeSectionItem(
                            title = section.title,
                            strapline = section.label,
                            items = mapped,
                            isTrackGrid = (index == 0 || mostlySongs) && mapped.all { it is HomeCardItem.Song },
                        )
                    }
                }

                val seenTitles = personalizedSections.mapTo(HashSet()) { it.title.lowercase() }
                personalizedSections + ytHome.filter { it.title.lowercase() !in seenTitles }
            }
        }
    }

    override suspend fun searchSongs(query: String): Result<List<TrackItem>> = withContext(Dispatchers.IO) {
        YouTube.search(query, YouTube.SearchFilter.FILTER_SONG).map { result ->
            result.items.filterIsInstance<SongItem>().map { it.toTrackItem() }
        }
    }

    override suspend fun loadCollection(collection: CollectionItem): Result<CollectionDetail> = withContext(Dispatchers.IO) {
        when (collection.type) {
            CollectionType.ALBUM -> YouTube.album(collection.browseId).map { page ->
                CollectionDetail(
                    title = page.album.title,
                    subtitle = page.album.artists?.joinToString(", ") { it.name }.orEmpty(),
                    thumbnailUrl = page.album.thumbnail,
                    tracks = page.songs.map { it.toTrackItem() },
                )
            }
            CollectionType.PLAYLIST -> YouTube.playlist(collection.browseId).map { page ->
                CollectionDetail(
                    title = page.playlist.title,
                    subtitle = page.playlist.author?.name ?: collection.subtitle,
                    thumbnailUrl = page.playlist.thumbnail ?: collection.thumbnailUrl,
                    tracks = page.songs.map { it.toTrackItem() },
                )
            }
        }
    }

    override suspend fun resolveAudioStream(videoId: String): Result<ResolvedStream> = withContext(Dispatchers.IO) {
        val clients = listOf(
            YouTubeClient.ANDROID_VR_NO_AUTH,
            YouTubeClient.VISIONOS,
            YouTubeClient.IOS,
            YouTubeClient.IPADOS,
            YouTubeClient.ANDROID_CREATOR,
            YouTubeClient.WEB_REMIX,
        )

        var lastError: Throwable? = null
        for (client in clients) {
            val response = YouTube.player(videoId = videoId, client = client)
                .getOrElse {
                    lastError = it
                    continue
                }

            pickBestAudioFormat(response, client.userAgent)?.let { stream ->
                return@withContext Result.success(stream)
            }

            val newPipeResult = YouTube.newPipePlayer(videoId, response)
            if (newPipeResult != null) {
                pickBestAudioFormat(newPipeResult, client.userAgent)?.let { stream ->
                    return@withContext Result.success(stream)
                }
            }
        }

        Result.failure(lastError ?: IllegalStateException("No playable audio stream found for $videoId"))
    }

    private fun pickBestAudioFormat(
        response: PlayerResponse,
        userAgent: String,
    ): ResolvedStream? {
        val allFormats = (response.streamingData?.adaptiveFormats.orEmpty() +
            response.streamingData?.formats.orEmpty())
            .filter { it.mimeType.startsWith("audio/") && !it.url.isNullOrBlank() }
            .sortedWith(
                compareByDescending<PlayerResponse.StreamingData.Format> {
                    it.mimeType.contains("mp4", ignoreCase = true)
                }.thenByDescending { it.bitrate },
            )

        val chosen = allFormats.firstOrNull() ?: return null
        val url = chosen.url?.takeIf(String::isNotBlank) ?: return null
        return ResolvedStream(
            url = url,
            userAgent = userAgent,
            mimeType = chosen.mimeType.substringBefore(";").trim().ifBlank { "audio/mp4" },
        )
    }

    override suspend fun fetchLyrics(track: TrackItem): List<LyricLine> = withContext(Dispatchers.IO) {
        val raw = LrcLib.getLyrics(
            title = track.title,
            artist = track.artists,
            duration = track.durationSeconds ?: -1,
            album = track.album,
        ).getOrNull() ?: return@withContext emptyList()

        parseLrc(raw)
    }

    override suspend fun extractCoverColorRgb(imageUrl: String?): Int? {
        if (imageUrl.isNullOrBlank()) return null
        colorCache[imageUrl]?.let { return it }

        return withContext(Dispatchers.IO) {
            runCatching {
                val connection = URI.create(imageUrl).toURL().openConnection().apply {
                    connectTimeout = 5_000
                    readTimeout = 5_000
                }
                val img = connection.getInputStream().use { ImageIO.read(it) } ?: return@runCatching null
                var rSum = 0L
                var gSum = 0L
                var bSum = 0L
                var count = 0L
                val stepX = (img.width / 16).coerceAtLeast(1)
                val stepY = (img.height / 16).coerceAtLeast(1)
                for (y in 0 until img.height step stepY) {
                    for (x in 0 until img.width step stepX) {
                        val rgb = img.getRGB(x, y)
                        val r = (rgb shr 16) and 0xFF
                        val g = (rgb shr 8) and 0xFF
                        val b = rgb and 0xFF
                        val maxC = maxOf(r, g, b)
                        val minC = minOf(r, g, b)
                        val weight = if (maxC - minC > 28 && maxC > 40) 4L else 1L
                        rSum += r * weight
                        gSum += g * weight
                        bSum += b * weight
                        count += weight
                    }
                }
                if (count == 0L) return@runCatching null
                val r = (rSum / count).toInt().coerceIn(0, 255)
                val g = (gSum / count).toInt().coerceIn(0, 255)
                val b = (bSum / count).toInt().coerceIn(0, 255)
                val argb = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
                if (colorCache.size >= 128) colorCache.clear()
                colorCache[imageUrl] = argb
                argb
            }.getOrNull()
        }
    }

    private fun readHistoryInternal(): List<PlayHistoryEntry> {
        if (!historyFile.exists()) return emptyList()
        return runCatching {
            json.decodeFromString<List<PlayHistoryEntry>>(historyFile.readText())
        }.getOrDefault(emptyList())
    }

    private fun PlayHistoryEntry.toTrackItem(): TrackItem = TrackItem(
        id = id,
        title = title,
        artists = artists,
        album = album,
        durationSeconds = durationSeconds,
        thumbnailUrl = thumbnailUrl,
    )

    private fun SongItem.toTrackItem(): TrackItem = TrackItem(
        id = id,
        title = title,
        artists = artists.joinToString(", ") { it.name }.ifBlank { "Unknown Artist" },
        album = album?.name,
        durationSeconds = duration,
        thumbnailUrl = thumbnail,
    )

    private fun AlbumItem.toCollectionItem(): CollectionItem = CollectionItem(
        id = id,
        browseId = browseId,
        title = title,
        subtitle = artists?.joinToString(", ") { it.name }.orEmpty().ifBlank { "Album" },
        thumbnailUrl = thumbnail,
        type = CollectionType.ALBUM,
    )

    private fun PlaylistItem.toCollectionItem(): CollectionItem = CollectionItem(
        id = id,
        browseId = id,
        title = title,
        subtitle = author?.name ?: "Playlist",
        thumbnailUrl = thumbnail,
        type = CollectionType.PLAYLIST,
    )

    private fun parseLrc(raw: String): List<LyricLine> {
        val tagRegex = Regex("""\[(\d{1,2}):(\d{2})(?:\.(\d{1,3}))?]""")
        return raw.lines().mapNotNull { line ->
            val match = tagRegex.find(line)
            if (match != null) {
                val min = match.groupValues[1].toLongOrNull() ?: 0L
                val sec = match.groupValues[2].toLongOrNull() ?: 0L
                val fracRaw = match.groupValues[3]
                val ms = when (fracRaw.length) {
                    1 -> (fracRaw.toLongOrNull() ?: 0L) * 100L
                    2 -> (fracRaw.toLongOrNull() ?: 0L) * 10L
                    3 -> fracRaw.toLongOrNull() ?: 0L
                    else -> 0L
                }
                val text = line.substring(match.range.last + 1).trim()
                if (text.isEmpty()) null else LyricLine(timeMs = min * 60_000L + sec * 1_000L + ms, text = text)
            } else {
                val plain = line.trim()
                if (plain.isEmpty()) null else LyricLine(timeMs = -1L, text = plain)
            }
        }
    }
}
