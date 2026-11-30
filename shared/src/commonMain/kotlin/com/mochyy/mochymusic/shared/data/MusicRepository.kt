package com.mochyy.mochymusic.shared.data

import com.mochyy.mochymusic.shared.model.CacheInfo
import com.mochyy.mochymusic.shared.model.CollectionDetail
import com.mochyy.mochymusic.shared.model.CollectionItem
import com.mochyy.mochymusic.shared.model.HomeSectionItem
import com.mochyy.mochymusic.shared.model.LyricLine
import com.mochyy.mochymusic.shared.model.ResolvedStream
import com.mochyy.mochymusic.shared.model.TrackItem

interface MusicRepository {
    suspend fun loadHome(forceRefresh: Boolean = false): Result<List<HomeSectionItem>>
    suspend fun searchSongs(query: String): Result<List<TrackItem>>
    suspend fun loadCollection(collection: CollectionItem): Result<CollectionDetail>
    suspend fun resolveAudioStream(videoId: String): Result<ResolvedStream>
    suspend fun fetchLyrics(track: TrackItem): List<LyricLine>
    suspend fun extractCoverColorRgb(imageUrl: String?): Int?
    suspend fun recordPlay(track: TrackItem)
    suspend fun getRecentlyPlayed(): List<TrackItem>
    suspend fun cachedHome(): List<HomeSectionItem> = emptyList()
    suspend fun getLikedSongs(): List<TrackItem> = emptyList()
    suspend fun setLiked(track: TrackItem, liked: Boolean): Result<Unit> = Result.failure(UnsupportedOperationException("Favorites unavailable"))
    suspend fun cacheInfo(): CacheInfo = CacheInfo()
    suspend fun clearCache(): Result<Unit> = Result.success(Unit)
}

