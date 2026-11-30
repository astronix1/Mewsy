package com.mochyy.mochymusic.shared.player

import com.mochyy.mochymusic.shared.model.PlaybackState
import com.mochyy.mochymusic.shared.model.PlayerStatus
import com.mochyy.mochymusic.shared.model.ResolvedStream
import com.mochyy.mochymusic.shared.model.TrackItem
import com.sun.net.httpserver.HttpServer
import javafx.application.Platform
import javafx.scene.media.Media
import javafx.scene.media.MediaPlayer
import javafx.util.Duration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

/**
 * Desktop audio player backed by JavaFX MediaPlayer fed through a local OkHttp stream proxy.
 * The local proxy ensures googlevideo.com receives the matching client User-Agent and Range headers.
 */
class DesktopAudioPlayer : AudioPlayer {

    private val _state = MutableStateFlow(PlaybackState())
    override val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var mediaPlayer: MediaPlayer? = null
    private var tickerJob: Job? = null
    private val generation = AtomicLong(0)
    private val released = AtomicBoolean(false)
    private val proxyExecutor = Executors.newCachedThreadPool { task -> Thread(task, "mewsy-stream").apply { isDaemon = true } }
    private data class ProxyStream(val path: String, val stream: ResolvedStream)

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val currentStream = AtomicReference<ProxyStream?>(null)
    private val proxyServer: HttpServer? = runCatching {
        HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 8).apply {
            executor = proxyExecutor
            createContext("/stream") { exchange ->
                val current = currentStream.get()
                if (current == null || exchange.requestURI.path != current.path) {
                    exchange.sendResponseHeaders(404, -1)
                    exchange.close()
                    return@createContext
                }

                val stream = current.stream
                val reqBuilder = Request.Builder()
                    .url(stream.url)
                    .header("User-Agent", stream.userAgent)
                    .header("Origin", "https://music.youtube.com")
                    .header("Referer", "https://music.youtube.com/")

                exchange.requestHeaders.getFirst("Range")?.let { range ->
                    reqBuilder.header("Range", range)
                }

                if (exchange.requestMethod.equals("HEAD", ignoreCase = true)) {
                    reqBuilder.head()
                } else {
                    reqBuilder.get()
                }

                runCatching {
                    httpClient.newCall(reqBuilder.build()).execute().use { upstream ->
                        val code = upstream.code
                        val contentType = upstream.header("Content-Type") ?: stream.mimeType
                        val contentLength = upstream.header("Content-Length")?.toLongOrNull() ?: -1L
                        val contentRange = upstream.header("Content-Range")
                        val acceptRanges = upstream.header("Accept-Ranges") ?: "bytes"

                        exchange.responseHeaders.set("Content-Type", contentType)
                        exchange.responseHeaders.set("Accept-Ranges", acceptRanges)
                        if (contentRange != null) {
                            exchange.responseHeaders.set("Content-Range", contentRange)
                        }

                        if (exchange.requestMethod.equals("HEAD", ignoreCase = true)) {
                            if (contentLength >= 0) exchange.responseHeaders.set("Content-Length", contentLength.toString())
                            exchange.sendResponseHeaders(code, -1)
                        } else {
                            val responseLen = if (contentLength >= 0) contentLength else 0L
                            exchange.sendResponseHeaders(code, responseLen)
                            upstream.body?.byteStream()?.use { bodyStream ->
                                val out = exchange.responseBody
                                val buf = ByteArray(16 * 1024)
                                while (true) {
                                    val read = bodyStream.read(buf)
                                    if (read == -1) break
                                    out.write(buf, 0, read)
                                }
                                out.flush()
                            }
                        }
                    }
                }.onFailure { err ->
                    System.err.println("[MewsyDesktop] Stream proxy error: ${err.message}")
                    runCatching { exchange.sendResponseHeaders(502, -1) }
                }
                runCatching { exchange.close() }
            }
            start()
        }
    }.onFailure {
        System.err.println("[MewsyDesktop] Failed to start local stream proxy: ${it.message}")
    }.getOrNull()

    init {
        ensureJavaFxInitialized()
    }

    override fun setLoading(track: TrackItem) {
        if (released.get()) return
        val request = generation.incrementAndGet()
        currentStream.set(null)
        tickerJob?.cancel()
        Platform.runLater { if (request == generation.get()) disposeCurrentPlayer() }
        _state.update {
            it.copy(
                currentTrack = track,
                status = PlayerStatus.LOADING,
                positionMs = 0L,
                durationMs = (track.durationSeconds ?: 0) * 1000L,
                errorMessage = null,
            )
        }
    }

    override fun setError(track: TrackItem?, message: String) {
        System.err.println("[MewsyDesktop] Player error: $message")
        _state.update {
            it.copy(
                currentTrack = track ?: it.currentTrack,
                status = PlayerStatus.ERROR,
                errorMessage = message,
            )
        }
    }

    override fun play(
        track: TrackItem,
        stream: ResolvedStream,
        onEnded: (() -> Unit)?,
    ) {
        if (released.get()) return
        val request = generation.incrementAndGet()
        val ext = when {
            stream.mimeType.contains("mp4") -> "m4a"
            stream.mimeType.contains("wav") -> "wav"
            else -> "mp3"
        }
        val path = "/stream/$request.$ext"
        currentStream.set(ProxyStream(path, stream))
        val playUrl = proxyServer?.let {
            "http://127.0.0.1:${it.address.port}$path"
        } ?: stream.url

        Platform.runLater {
            if (request != generation.get() || released.get()) return@runLater
            disposeCurrentPlayer()
            try {
                val media = Media(playUrl)
                media.setOnError {
                    if (request != generation.get()) return@setOnError
                    val msg = media.error?.message ?: "Unsupported media stream"
                    System.err.println("[MewsyDesktop] Media error: $msg")
                    _state.update { it.copy(status = PlayerStatus.ERROR, errorMessage = msg) }
                }

                val player = MediaPlayer(media)
                player.volume = _state.value.volume.toDouble()

                player.setOnReady {
                    if (request != generation.get()) return@setOnReady
                    val totalMs = media.duration?.toMillis()?.toLong()?.takeIf { it > 0 }
                        ?: ((track.durationSeconds ?: 0) * 1000L)
                    _state.update {
                        it.copy(
                            currentTrack = track,
                            status = PlayerStatus.PLAYING,
                            durationMs = totalMs,
                            errorMessage = null,
                        )
                    }
                    player.play()
                    startTicker()
                }

                player.setOnEndOfMedia {
                    if (request != generation.get()) return@setOnEndOfMedia
                    tickerJob?.cancel()
                    _state.update { it.copy(status = PlayerStatus.IDLE, positionMs = it.durationMs) }
                    onEnded?.invoke()
                }

                player.setOnError {
                    if (request != generation.get()) return@setOnError
                    val msg = player.error?.message ?: "Desktop audio playback error"
                    System.err.println("[MewsyDesktop] MediaPlayer error: $msg")
                    _state.update { it.copy(status = PlayerStatus.ERROR, errorMessage = msg) }
                }

                mediaPlayer = player
            } catch (t: Throwable) {
                if (request != generation.get()) return@runLater
                System.err.println("[MewsyDesktop] Playback exception: ${t.message}")
                _state.update {
                    it.copy(
                        currentTrack = track,
                        status = PlayerStatus.ERROR,
                        errorMessage = t.message ?: "Failed to initialize media playback",
                    )
                }
            }
        }
    }

    override fun pause() {
        val request = generation.get()
        Platform.runLater {
            if (request != generation.get() || _state.value.status != PlayerStatus.PLAYING) return@runLater
            mediaPlayer?.pause()
            _state.update { it.copy(status = PlayerStatus.PAUSED) }
        }
    }

    override fun resume() {
        val request = generation.get()
        Platform.runLater {
            if (request != generation.get() || _state.value.status != PlayerStatus.PAUSED) return@runLater
            mediaPlayer?.play()
            _state.update { it.copy(status = PlayerStatus.PLAYING) }
        }
    }

    override fun seekTo(positionMs: Long) {
        val request = generation.get()
        Platform.runLater {
            if (request != generation.get()) return@runLater
            val position = positionMs.coerceIn(0, _state.value.durationMs.coerceAtLeast(0))
            mediaPlayer?.seek(Duration.millis(position.toDouble()))
            _state.update { it.copy(positionMs = position) }
        }
    }

    override fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _state.update { it.copy(volume = clamped) }
        Platform.runLater {
            mediaPlayer?.volume = clamped.toDouble()
        }
    }

    override fun stop() {
        val request = generation.incrementAndGet()
        currentStream.set(null)
        Platform.runLater {
            if (request != generation.get()) return@runLater
            disposeCurrentPlayer()
            _state.update {
                it.copy(status = PlayerStatus.IDLE, positionMs = 0L)
            }
        }
    }

    override fun release() {
        if (!released.compareAndSet(false, true)) return
        generation.incrementAndGet()
        currentStream.set(null)
        tickerJob?.cancel()
        scope.cancel()
        runCatching { proxyServer?.stop(0) }
        proxyExecutor.shutdownNow()
        httpClient.dispatcher.cancelAll()
        httpClient.dispatcher.executorService.shutdown()
        httpClient.connectionPool.evictAll()
        Platform.runLater {
            disposeCurrentPlayer()
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (isActive) {
                delay(250)
                val player = mediaPlayer ?: continue
                if (_state.value.status == PlayerStatus.PLAYING) {
                    Platform.runLater {
                        if (mediaPlayer !== player || _state.value.status != PlayerStatus.PLAYING) return@runLater
                        val currentMs = player.currentTime?.toMillis()?.toLong() ?: 0L
                        val totalMs = player.totalDuration?.toMillis()?.toLong()?.takeIf { it > 0 }
                            ?: _state.value.durationMs
                        _state.update {
                            it.copy(positionMs = currentMs, durationMs = totalMs)
                        }
                    }
                }
            }
        }
    }

    private fun disposeCurrentPlayer() {
        tickerJob?.cancel()
        mediaPlayer?.let {
            runCatching {
                it.stop()
                it.dispose()
            }
        }
        mediaPlayer = null
    }

    companion object {
        private val fxStarted = AtomicBoolean(false)

        private fun ensureJavaFxInitialized() {
            if (fxStarted.compareAndSet(false, true)) {
                runCatching {
                    Platform.startup {}
                }
                Platform.setImplicitExit(false)
            }
        }
    }
}
