package com.mochyy.mochymusic.shared.model

import kotlinx.serialization.Serializable

@Serializable
data class TrackItem(
    val id: String,
    val title: String,
    val artists: String,
    val album: String? = null,
    val durationSeconds: Int? = null,
    val thumbnailUrl: String? = null,
)

enum class CollectionType {
    ALBUM,
    PLAYLIST,
}

@Serializable
data class CollectionItem(
    val id: String,
    val browseId: String,
    val title: String,
    val subtitle: String,
    val thumbnailUrl: String? = null,
    val type: CollectionType,
)

@Serializable
sealed class HomeCardItem {
    abstract val id: String
    abstract val title: String
    abstract val subtitle: String
    abstract val thumbnailUrl: String?

    @Serializable
    data class Song(val track: TrackItem) : HomeCardItem() {
        override val id: String get() = track.id
        override val title: String get() = track.title
        override val subtitle: String get() = track.artists
        override val thumbnailUrl: String? get() = track.thumbnailUrl
    }

    @Serializable
    data class Collection(val collection: CollectionItem) : HomeCardItem() {
        override val id: String get() = collection.id
        override val title: String get() = collection.title
        override val subtitle: String get() = collection.subtitle
        override val thumbnailUrl: String? get() = collection.thumbnailUrl
    }
}

@Serializable
data class HomeSectionItem(
    val title: String,
    val strapline: String? = null,
    val items: List<HomeCardItem>,
    val isTrackGrid: Boolean = false,
)

@Serializable
data class CollectionDetail(
    val title: String,
    val subtitle: String,
    val thumbnailUrl: String?,
    val tracks: List<TrackItem>,
)

@Serializable
data class ResolvedStream(
    val url: String,
    val userAgent: String,
    val mimeType: String,
)

@Serializable
data class LyricLine(
    val timeMs: Long,
    val text: String,
)

enum class PlayerStatus {
    IDLE,
    LOADING,
    PLAYING,
    PAUSED,
    ERROR,
}

@Serializable
data class PlaybackState(
    val currentTrack: TrackItem? = null,
    val status: PlayerStatus = PlayerStatus.IDLE,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val volume: Float = 0.85f,
    val errorMessage: String? = null,
)


data class CacheInfo(
    val bytes: Long = 0,
    val entries: Int = 0,
    val limitBytes: Long = 20L * 1024 * 1024,
    val homeSavedAt: Long? = null,
    val homeFromCache: Boolean = false,
    val offlineFallback: Boolean = false,
)

enum class QueueRepeat { OFF, ALL, ONE }
