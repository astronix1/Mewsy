package com.mochyy.mochymusic.desktop

import com.mochyy.mochymusic.shared.data.DesktopMusicRepository
import com.mochyy.mochymusic.shared.player.DesktopAudioPlayer
import com.mochyy.mochymusic.shared.model.PlayerStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.system.exitProcess

/** Opt-in network check; never prints signed stream URLs or credentials. Audio is muted. */
fun main() {
    var player: DesktopAudioPlayer? = null
    try {
        runBlocking {
            val repository = DesktopMusicRepository()
            val tracks = withTimeout(45_000) { repository.searchSongs("Tycho Awake").getOrThrow() }
            check(tracks.isNotEmpty()) { "Live search returned no songs" }
            println("LIVE SEARCH PASSED: ${tracks.size} songs returned")
            val stream = withTimeout(60_000) { repository.resolveAudioStream(tracks.first().id).getOrThrow() }
            check(stream.url.startsWith("https://"))
            println("LIVE STREAM RESOLUTION PASSED: ${stream.mimeType}")
            val audio = DesktopAudioPlayer().also { player = it }
            audio.setVolume(0f)
            audio.setLoading(tracks.first())
            audio.play(tracks.first(), stream)
            withTimeout(45_000) {
                while (audio.state.value.positionMs < 500) {
                    check(audio.state.value.status != PlayerStatus.ERROR) { audio.state.value.errorMessage.orEmpty() }
                    delay(100)
                }
            }
            audio.pause()
            println("LIVE AUDIO PLAYBACK PASSED: remote audio decoded and playback position advanced (muted)")
        }
    } catch (error: Throwable) {
        System.err.println("LIVE CHECK FAILED: ${error.javaClass.simpleName}: ${error.message}")
        player?.release()
        exitProcess(1)
    }
    player?.release()
    exitProcess(0)
}
