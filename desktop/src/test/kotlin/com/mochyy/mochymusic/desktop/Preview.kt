@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.ui.InternalComposeUiApi::class)

package com.mochyy.mochymusic.desktop

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.AnnotatedString
import com.mochyy.mochymusic.shared.data.CachedMusicRepository
import com.mochyy.mochymusic.shared.data.MusicRepository
import com.mochyy.mochymusic.shared.model.*
import com.mochyy.mochymusic.shared.player.AudioPlayer
import com.mochyy.mochymusic.shared.theme.MochySharedTheme
import com.mochyy.mochymusic.shared.ui.MochyApp
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import java.awt.Color
import java.awt.GradientPaint
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import javax.swing.SwingUtilities

// Offline fixtures are confined to this preview source set. The production app uses its live repository.
private class PreviewRepository(private val output: File) : MusicRepository {
    val tracks = listOf(
        "Weightless" to "Marconi Union", "Warm on a Cold Night" to "HONNE",
        "Awake" to "Tycho", "A Walk" to "Tycho", "Open Eye Signal" to "Jon Hopkins",
        "Sunset Lover" to "Petit Biscuit",
    ).mapIndexed { index, (title, artist) ->
        TrackItem("preview-$index", title, artist, durationSeconds = 240, thumbnailUrl = artwork(index).toURI().toString())
    }
    var slowTrack = false
    var failHome = false
    var homeRequests = 0
    override suspend fun loadHome(forceRefresh: Boolean): Result<List<HomeSectionItem>> {
        homeRequests++
        return if (failHome) Result.failure(IllegalStateException("Offline")) else Result.success(listOf(
            HomeSectionItem("A little more your speed", "ON REPEAT", tracks.map { HomeCardItem.Song(it) }),
            HomeSectionItem("Keep the good feeling going", "YOUR NEXT DISCOVERY", tracks.reversed().map { HomeCardItem.Song(it) }, true),
        ))
    }
    override suspend fun searchSongs(query: String): Result<List<TrackItem>> {
        delay(if (query == "slow") 900 else 80)
        return Result.success(tracks.filter { it.title.contains(query, true) || it.artists.contains(query, true) })
    }
    override suspend fun loadCollection(collection: CollectionItem) = Result.success(CollectionDetail(collection.title, collection.subtitle, collection.thumbnailUrl, tracks))
    override suspend fun resolveAudioStream(videoId: String): Result<ResolvedStream> {
        if (slowTrack && videoId == "preview-2") withContext(NonCancellable) { delay(900) }
        return Result.success(ResolvedStream("preview://silent", "", "audio/preview"))
    }
    override suspend fun fetchLyrics(track: TrackItem) = listOf(LyricLine(-1, "Instrumental"), LyricLine(-1, "Let the music do the talking."))
    override suspend fun extractCoverColorRgb(imageUrl: String?) = 0xFF627966.toInt()
    override suspend fun recordPlay(track: TrackItem) {}
    override suspend fun getRecentlyPlayed() = tracks

    private fun artwork(index: Int): File {
        val image = BufferedImage(600, 600, BufferedImage.TYPE_INT_RGB)
        val g = image.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        val palettes = listOf(0x889989 to 0x243A38, 0xD5A78A to 0x754C4A, 0xD6AA72 to 0x697F80, 0x989FB0 to 0x454B72, 0xAFBD9B to 0x365B54, 0xD79062 to 0x67485C)
        val (light, dark) = palettes[index]
        g.paint = GradientPaint(0f, 0f, Color(light), 600f, 600f, Color(dark))
        g.fillRect(0, 0, 600, 600)
        g.color = Color(244, 229, 193, 210)
        g.fillOval(210 - index * 14, 110 + index * 9, 210, 210)
        for (ridge in 0..5) {
            val path = java.awt.geom.Path2D.Float()
            path.moveTo(-20.0, 300.0 + ridge * 48)
            path.curveTo(160.0, 170.0 + ridge * 50, 350.0, 530.0 - ridge * 22, 620.0, 270.0 + ridge * 45)
            path.lineTo(620.0, 620.0); path.lineTo(-20.0, 620.0); path.closePath()
            g.color = Color(24 + ridge * 9, 48 + ridge * 8, 45 + ridge * 7, 150)
            g.fill(path)
        }
        g.color = Color(255, 255, 255, 110)
        g.font = java.awt.Font("SansSerif", java.awt.Font.PLAIN, 16)
        g.drawString("M O C H Y   /   S O U N D S C A P E S", 30, 555)
        g.dispose()
        return File(output, "artwork-$index.png").also { ImageIO.write(image, "png", it) }
    }
}

private class PreviewPlayer : AudioPlayer {
    override val state = MutableStateFlow(PlaybackState())
    override fun play(track: TrackItem, stream: ResolvedStream, onEnded: (() -> Unit)?) {
        state.value = state.value.copy(currentTrack = track, status = PlayerStatus.PLAYING, positionMs = 72_000, durationMs = 240_000)
    }
    override fun setLoading(track: TrackItem) { state.value = state.value.copy(currentTrack = track, status = PlayerStatus.LOADING) }
    override fun setError(track: TrackItem?, message: String) { state.value = state.value.copy(status = PlayerStatus.ERROR, errorMessage = message) }
    override fun pause() { state.value = state.value.copy(status = PlayerStatus.PAUSED) }
    override fun resume() { state.value = state.value.copy(status = PlayerStatus.PLAYING) }
    override fun seekTo(positionMs: Long) { state.value = state.value.copy(positionMs = positionMs) }
    override fun setVolume(volume: Float) { state.value = state.value.copy(volume = volume) }
    override fun stop() { state.value = PlaybackState() }
    override fun release() {}
}

private suspend fun <T> onUi(block: () -> T): T = suspendCancellableCoroutine { continuation ->
    SwingUtilities.invokeLater { runCatching(block).fold({ continuation.resumeWith(Result.success(it)) }, { continuation.resumeWith(Result.failure(it)) }) }
}
private fun SemanticsNode.descendants(): List<SemanticsNode> = listOf(this) + children.flatMap { it.descendants() }
private fun ImageComposeScene.nodes() = semanticsOwners.flatMap { it.rootSemanticsNode.descendants() }
private fun SemanticsNode.matches(label: String) = config.getOrNull(SemanticsProperties.Text)?.any { it.text == label } == true ||
    config.getOrNull(SemanticsProperties.ContentDescription)?.contains(label) == true

fun main(args: Array<String>) = runBlocking {
    val output = File(args.firstOrNull() ?: "previews").absoluteFile.apply { mkdirs() }
    runCacheChecks()
    val fixture = PreviewRepository(output)
    val dataFolder = java.nio.file.Files.createTempDirectory("mochy-preview-").toFile()
    val repository = CachedMusicRepository(fixture, dataFolder)
    val player = PreviewPlayer()
    suspend fun create(width: Int, height: Int) = onUi { ImageComposeScene(width, height) { MochySharedTheme { MochyApp(repository, player) } } }
    suspend fun settle(scene: ImageComposeScene, frames: Int = 35) {
        repeat(frames) { onUi { scene.render(System.nanoTime()).close() }; delay(20) }
    }
    suspend fun snapshot(scene: ImageComposeScene, name: String) {
        settle(scene)
        onUi { scene.render(System.nanoTime()).use { image -> image.encodeToData()!!.use { File(output, "$name.png").writeBytes(it.bytes) } } }
    }
    suspend fun click(scene: ImageComposeScene, label: String, frames: Int = 35) {
        onUi {
            val node = scene.nodes().firstOrNull { it.matches(label) } ?: error("Missing UI element: $label")
            val center = node.boundsInRoot.center
            scene.sendPointerEvent(PointerEventType.Press, center)
            scene.sendPointerEvent(PointerEventType.Release, center)
        }
        settle(scene, frames)
    }
    suspend fun search(scene: ImageComposeScene, query: String) {
        onUi {
            val field = scene.nodes().first { it.config.getOrNull(SemanticsActions.SetText) != null }
            check(field.config[SemanticsActions.SetText].action!!.invoke(AnnotatedString(query)))
        }
    }
    val scene = create(1440, 960)
    settle(scene)
    onUi {
        scene.sendKeyEvent(KeyEvent(Key.F, KeyEventType.KeyDown, isCtrlPressed = true))
    }
    settle(scene)
    onUi {
        check(scene.nodes().any { it.config.getOrNull(SemanticsActions.SetText) != null && it.config.getOrNull(SemanticsProperties.Focused) == true }) {
            "Ctrl+F did not focus search"
        }
    }
    click(scene, "Play now")
    check(player.state.value.status == PlayerStatus.PLAYING) { "Hero play did not start playback" }
    snapshot(scene, "mochy-desktop-preview")
    click(scene, "Pause")
    check(player.state.value.status == PlayerStatus.PAUSED)
    click(scene, "Play")
    click(scene, "Mute")
    check(player.state.value.volume == 0f)
    click(scene, "Unmute")
    check(player.state.value.volume > 0f)
    click(scene, "Like Weightless")
    check(repository.getLikedSongs().any { it.title == "Weightless" })
    click(scene, "Your library")
    snapshot(scene, "mochy-library-preview")
    click(scene, "Discover")
    snapshot(scene, "mochy-discover-preview")
    click(scene, "Deep focus")
    settle(scene)
    onUi { check(scene.nodes().any { it.matches("Results for \"instrumental focus\"") }) }
    click(scene, "Listen Now")
    click(scene, "Toggle Panel")
    snapshot(scene, "mochy-lyrics-preview")
    click(scene, "Close listening panel")
    search(scene, "slow")
    settle(scene, 22)
    search(scene, "Tycho")
    settle(scene, 70)
    onUi { check(scene.nodes().any { it.matches("Awake") }) { "New search results were lost" } }
    fixture.slowTrack = true
    click(scene, "Awake", frames = 1)
    click(scene, "A Walk", frames = 1)
    settle(scene, 70)
    check(player.state.value.currentTrack?.title == "A Walk") { "An older request took over playback" }
    fixture.slowTrack = false
    snapshot(scene, "mochy-search-preview")
    search(scene, "no-such-song")
    settle(scene)
    onUi { check(scene.nodes().any { it.matches("No songs found for \"no-such-song\". Try another song or artist.") }) }
    click(scene, "Clear")
    onUi { check(scene.nodes().any { it.matches("Find your next favorite. Search for a song or artist in the sidebar.") }) }
    click(scene, "Storage & experience")
    snapshot(scene, "mochy-storage-preview")
    click(scene, "Clear browsing cache")
    check(repository.cacheInfo().entries == 0)
    check(repository.getLikedSongs().any { it.title == "Weightless" })
    click(scene, "Listen Now")
    click(scene, "Play now")
    click(scene, "Up Next")
    click(scene, "Move Awake up")
    onUi {
        val titles = scene.nodes().flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty().map { text -> text.text } }
        check(titles.indexOf("Awake") < titles.indexOf("Warm on a Cold Night")) { "Queue move did not reorder tracks: $titles" }
    }
    click(scene, "Remove A Walk from queue")
    onUi { check(scene.nodes().none { it.matches("Remove A Walk from queue") }) }
    click(scene, "Options for Awake")
    click(scene, "Play next")
    snapshot(scene, "mochy-queue-preview")
    val playingId = player.state.value.currentTrack?.id
    click(scene, "Shuffle Queue")
    check(player.state.value.currentTrack?.id == playingId) { "Shuffling interrupted current track" }
    click(scene, "Repeat: off")
    click(scene, "Repeat: all")
    click(scene, "Repeat: one")
    click(scene, "Clear upcoming")
    onUi { check(scene.nodes().any { it.matches("Queue (1)") }); scene.close() }
    val compact = create(960, 720)
    settle(compact)
    snapshot(compact, "mochy-compact-preview")
    click(compact, "Toggle Panel")
    snapshot(compact, "mochy-compact-panel-preview")
    onUi {
        compact.sendKeyEvent(KeyEvent(Key.Escape, KeyEventType.KeyDown))
    }
    settle(compact)
    onUi {
        check(compact.nodes().none { it.matches("Close listening panel") }) { "Escape did not dismiss panel" }
        compact.close()
    }
    repository.clearCache()
    fixture.failHome = true
    val offline = create(1280, 840)
    settle(offline)
    snapshot(offline, "mochy-offline-preview")
    fixture.failHome = false
    click(offline, "Try again")
    onUi { check(offline.nodes().any { it.matches("THE SPOTLIGHT") }) { "Retry did not restore feed" }; offline.close() }
    dataFolder.deleteRecursively()
    println("PREVIEW CHECKS PASSED: rapid request switching, queue menus, reorder, remove, favorites, library, discovery, cache controls, repeat, non-interrupting shuffle, clear upcoming, Ctrl+F, Escape, hero playback, pause/resume, mute/unmute, panel open/close, latest search, empty search, clear, compact layouts, retry.")
    println("Preview images: ${output.absolutePath}")
}
