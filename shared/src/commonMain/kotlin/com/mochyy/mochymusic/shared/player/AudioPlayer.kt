package com.mochyy.mochymusic.shared.player

import com.mochyy.mochymusic.shared.model.PlaybackState
import com.mochyy.mochymusic.shared.model.ResolvedStream
import com.mochyy.mochymusic.shared.model.TrackItem
import kotlinx.coroutines.flow.StateFlow

interface AudioPlayer {
    val state: StateFlow<PlaybackState>

    fun play(
        track: TrackItem,
        stream: ResolvedStream,
        onEnded: (() -> Unit)? = null,
    )

    fun setLoading(track: TrackItem)
    fun setError(track: TrackItem?, message: String)
    fun pause()
    fun resume()
    fun seekTo(positionMs: Long)
    fun setVolume(volume: Float)
    fun stop()
    fun release()
}
