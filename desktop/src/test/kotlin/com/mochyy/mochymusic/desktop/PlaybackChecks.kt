package com.mochyy.mochymusic.desktop

import com.mochyy.mochymusic.shared.model.*
import com.mochyy.mochymusic.shared.player.DesktopAudioPlayer
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.*
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicInteger
import javax.sound.sampled.*
import kotlin.system.exitProcess

/** Tests JavaFX and the stream proxy using silent local audio, without external music services. */
fun main() {
    var player: DesktopAudioPlayer? = null
    var server: HttpServer? = null
    try {
        runBlocking {
            val format = AudioFormat(44_100f, 16, 1, true, false)
            val samples = ByteArray(44_100 * 2 * 4)
            val bytes = ByteArrayOutputStream().also { output ->
                AudioInputStream(ByteArrayInputStream(samples), format, samples.size / 2L).use {
                    AudioSystem.write(it, AudioFileFormat.Type.WAVE, output)
                }
            }.toByteArray()
            val requests = AtomicInteger()
            server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
                createContext("/sample.wav") { exchange ->
                    check(exchange.requestHeaders.getFirst("User-Agent") == "MochyPlaybackCheck")
                    requests.incrementAndGet()
                    val start = exchange.requestHeaders.getFirst("Range")?.substringAfter("bytes=")?.substringBefore('-')?.toIntOrNull() ?: 0
                    val safeStart = start.coerceIn(0, bytes.lastIndex)
                    val length = bytes.size - safeStart
                    exchange.responseHeaders.set("Content-Type", "audio/wav")
                    exchange.responseHeaders.set("Accept-Ranges", "bytes")
                    if (start > 0) exchange.responseHeaders.set("Content-Range", "bytes $safeStart-${bytes.lastIndex}/${bytes.size}")
                    exchange.responseHeaders.set("Content-Length", length.toString())
                    if (exchange.requestMethod == "HEAD") {
                        exchange.sendResponseHeaders(200, -1)
                        exchange.close()
                    } else {
                        exchange.sendResponseHeaders(if (start > 0) 206 else 200, length.toLong())
                        exchange.responseBody.use { it.write(bytes, safeStart, length) }
                    }
                }
                start()
            }
            val audio = DesktopAudioPlayer().also { player = it }
            val track = TrackItem("local-check", "Local silent playback check", "Mochy", durationSeconds = 4)
            val stream = ResolvedStream("http://127.0.0.1:${server!!.address.port}/sample.wav", "MochyPlaybackCheck", "audio/wav")
            suspend fun waitFor(description: String, condition: () -> Boolean) {
                println("Checking: $description")
                withTimeout(12_000) {
                    while (!condition()) {
                        check(audio.state.value.status != PlayerStatus.ERROR) { "$description: ${audio.state.value.errorMessage}" }
                        delay(50)
                    }
                }
            }
            audio.setLoading(track)
            audio.play(track, stream)
            waitFor("Audio ready") { audio.state.value.status == PlayerStatus.PLAYING }
            waitFor("Playback position advances") { audio.state.value.positionMs >= 250 }
            audio.pause()
            waitFor("Pause") { audio.state.value.status == PlayerStatus.PAUSED }
            audio.seekTo(1_500)
            waitFor("Seek") { audio.state.value.positionMs >= 1_400 }
            audio.setVolume(0.3f)
            check(audio.state.value.volume == 0.3f)
            audio.resume()
            waitFor("Resume") { audio.state.value.status == PlayerStatus.PLAYING }
            val replacement = track.copy(id = "replacement", title = "Replacement")
            audio.setLoading(track)
            audio.play(track, stream)
            audio.setLoading(replacement)
            audio.play(replacement, stream)
            waitFor("Switch track") { audio.state.value.currentTrack?.id == replacement.id && audio.state.value.status == PlayerStatus.PLAYING }
            delay(300)
            check(audio.state.value.currentTrack?.id == replacement.id)
            audio.stop()
            waitFor("Stop") { audio.state.value.status == PlayerStatus.IDLE }
            check(requests.get() > 0)
            println("NATIVE PLAYBACK CHECKS PASSED: stream proxy headers, audio readiness, advancing position, pause, seek, volume, resume, rapid track switch, stop.")
        }
    } catch (error: Throwable) {
        error.printStackTrace()
        player?.release()
        server?.stop(0)
        exitProcess(1)
    }
    player?.release()
    server?.stop(0)
    exitProcess(0)
}
