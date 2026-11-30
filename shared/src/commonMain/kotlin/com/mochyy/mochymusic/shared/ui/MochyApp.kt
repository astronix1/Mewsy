package com.mochyy.mochymusic.shared.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import mewsy.shared.generated.resources.Res
import mewsy.shared.generated.resources.mewsy_fork_credit
import org.jetbrains.compose.resources.stringResource
import coil3.compose.AsyncImage
import com.mochyy.mochymusic.shared.data.MusicRepository
import com.mochyy.mochymusic.shared.model.CacheInfo
import com.mochyy.mochymusic.shared.model.QueueRepeat
import com.mochyy.mochymusic.shared.model.CollectionDetail
import com.mochyy.mochymusic.shared.model.CollectionItem
import com.mochyy.mochymusic.shared.model.HomeCardItem
import com.mochyy.mochymusic.shared.model.HomeSectionItem
import com.mochyy.mochymusic.shared.model.LyricLine
import com.mochyy.mochymusic.shared.model.PlaybackState
import com.mochyy.mochymusic.shared.model.PlayerStatus
import com.mochyy.mochymusic.shared.model.TrackItem
import com.mochyy.mochymusic.shared.player.AudioPlayer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.min

private enum class NavSection(val label: String, val icon: ImageVector) {
    LISTEN_NOW("Listen Now", Icons.Default.Home),
    DISCOVER("Discover", Icons.Default.Explore),
    LIBRARY("Your library", Icons.Default.LibraryMusic),
    SETTINGS("Storage & experience", Icons.Default.Settings),
    SEARCH("Search", Icons.Default.Search),
    QUEUE("Up Next", Icons.AutoMirrored.Filled.QueueMusic),
    ABOUT("Credits", Icons.Default.Info),
}

private enum class RightPanelTab { LYRICS, QUEUE }

private val QuickMoods = listOf("All", "Chill", "Focus", "Workout", "Late Night", "Lo-Fi")

internal val BgCanvas = Color(0xFF101010)
internal val SidebarBg = Color(0xFF151515)
internal val CardBg = Color(0xFF1C1C1C)
internal val CardHoverBg = Color(0xFF292929)
internal val DockBg = Color(0xFF181818)
internal val Hairline = Color.White.copy(alpha = 0.07f)
internal val TextPrimary = Color(0xFFF5F5F5)
internal val Accent = Color(0xFFE5E5E5)
internal val TextMuted = Color(0xFFA5A5A5)

// Album-derived surfaces retain their depth without introducing colored UI accents.
private fun Color.neutralSurface(): Color {
    val gray = (red * 0.2126f + green * 0.7152f + blue * 0.0722f).coerceIn(0.12f, 0.35f)
    return Color(gray, gray, gray, alpha)
}

@Composable
fun MochyApp(
    repository: MusicRepository,
    player: AudioPlayer,
    startOnSearch: Boolean = false,
) {
    val scope = rememberCoroutineScope()
    val playbackState by player.state.collectAsState()

    var selectedNav by remember { mutableStateOf(if (startOnSearch) NavSection.SEARCH else NavSection.LISTEN_NOW) }
    var selectedMood by remember { mutableStateOf("All") }
    var rightPanelOpen by remember { mutableStateOf(false) }
    var rightPanelTab by remember { mutableStateOf(RightPanelTab.LYRICS) }
    var immersiveStageOpen by remember { mutableStateOf(false) }

    var homeSections by remember { mutableStateOf<List<HomeSectionItem>>(emptyList()) }
    var homeLoading by remember { mutableStateOf(true) }
    var homeError by remember { mutableStateOf<String?>(null) }
    var heroAccentColor by remember { mutableStateOf(Color(0xFF2A2A2A)) }

    var activeCollection by remember { mutableStateOf<CollectionItem?>(null) }
    var collectionDetail by remember { mutableStateOf<CollectionDetail?>(null) }
    var collectionLoading by remember { mutableStateOf(false) }
    var collectionError by remember { mutableStateOf<String?>(null) }
    var collectionJob by remember { mutableStateOf<Job?>(null) }
    var collectionRequest by remember { mutableStateOf(0) }
    var likedSongs by remember { mutableStateOf<List<TrackItem>>(emptyList()) }
    var recentSongs by remember { mutableStateOf<List<TrackItem>>(emptyList()) }
    val likesLock = remember { Mutex() }
    var cacheInfo by remember { mutableStateOf(CacheInfo()) }
    var clearingCache by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    var refreshingHome by remember { mutableStateOf(false) }
    var homeJob by remember { mutableStateOf<Job?>(null) }

    val appFocus = remember { FocusRequester() }
    val searchFocus = remember { FocusRequester() }
    var searchJob by remember { mutableStateOf<Job?>(null) }
    var searchRequest by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var recentSearches by remember { mutableStateOf<List<String>>(emptyList()) }
    var searchResults by remember { mutableStateOf<List<TrackItem>>(emptyList()) }
    var searchLoading by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }

    var queue by remember { mutableStateOf<List<TrackItem>>(emptyList()) }
    var currentQueueIndex by remember { mutableStateOf(-1) }
    var lyrics by remember { mutableStateOf<List<LyricLine>>(emptyList()) }
    var lyricsLoading by remember { mutableStateOf(false) }
    var trackAccent by remember { mutableStateOf(Color(0xFF2B2B2B)) }
    var mutedBeforeVolume by remember { mutableStateOf(0.85f) }
    var repeatMode by remember { mutableStateOf(QueueRepeat.OFF) }
    var playbackJob by remember { mutableStateOf<Job?>(null) }
    var playbackRequest by remember { mutableStateOf(0) }
    var recordedRequest by remember { mutableStateOf(-1) }

    fun playTrackAt(list: List<TrackItem>, index: Int) {
        if (index !in list.indices) return
        playbackJob?.cancel()
        val request = ++playbackRequest
        val track = list[index]
        queue = list
        currentQueueIndex = index
        lyrics = emptyList()
        lyricsLoading = true
        player.setLoading(track)
        playbackJob = scope.launch {
            launch {
                try {
                    val result = repository.fetchLyrics(track)
                    if (request == playbackRequest) lyrics = result
                } catch (cancel: CancellationException) { throw cancel }
                catch (_: Exception) { /* Lyrics must not prevent playback. */ }
                finally { if (request == playbackRequest) lyricsLoading = false }
            }
            launch {
                val rgb = repository.extractCoverColorRgb(track.thumbnailUrl)
                if (request == playbackRequest) trackAccent = if (rgb != null) Color(rgb).neutralSurface() else Color(0xFF2B2B2B)
            }
            try {
                val result = repository.resolveAudioStream(track.id)
                if (request == playbackRequest) result.onSuccess { stream ->
                    player.play(track, stream) {
                        scope.launch {
                            if (request == playbackRequest) {
                                val nextIdx = when {
                                    repeatMode == QueueRepeat.ONE -> currentQueueIndex
                                    currentQueueIndex < queue.lastIndex -> currentQueueIndex + 1
                                    repeatMode == QueueRepeat.ALL -> 0
                                    else -> -1
                                }
                                if (nextIdx in queue.indices) playTrackAt(queue, nextIdx)
                            }
                        }
                    }
                }.onFailure { error ->
                    if (error is CancellationException) throw error
                    player.setError(track, error.message ?: "Unable to stream this track")
                }
            } catch (cancel: CancellationException) { throw cancel }
            catch (error: Exception) {
                if (request == playbackRequest) player.setError(track, error.message ?: "Unable to stream this track")
            }
        }
    }

    fun togglePlayback() {
        when (playbackState.status) {
            PlayerStatus.PLAYING -> player.pause()
            PlayerStatus.PAUSED -> player.resume()
            PlayerStatus.ERROR, PlayerStatus.IDLE -> if (currentQueueIndex in queue.indices) playTrackAt(queue, currentQueueIndex)
            PlayerStatus.LOADING -> Unit
        }
    }

    fun shuffleUpcoming() {
        if (currentQueueIndex in queue.indices) {
            queue = queue.take(currentQueueIndex + 1) + queue.drop(currentQueueIndex + 1).shuffled()
            notice = "Upcoming songs shuffled"
        }
    }

    fun openCollection(collection: CollectionItem) {
        collectionJob?.cancel()
        val request = ++collectionRequest
        activeCollection = collection
        collectionDetail = null
        collectionError = null
        collectionLoading = true
        collectionJob = scope.launch {
            try {
                val result = repository.loadCollection(collection)
                if (request == collectionRequest) result.onSuccess { collectionDetail = it }
                    .onFailure { collectionError = it.message ?: "Unable to load collection" }
            } catch (cancel: CancellationException) { throw cancel }
            catch (error: Exception) { if (request == collectionRequest) collectionError = error.message }
            finally { if (request == collectionRequest) collectionLoading = false }
        }
    }

    fun changeSearchQuery(value: String) {
        searchJob?.cancel()
        searchRequest++
        searchQuery = value
        searchResults = emptyList()
        searchError = null
        searchLoading = value.isNotBlank()
        selectedNav = NavSection.SEARCH
        activeCollection = null
    }

    fun triggerSearch(q: String = searchQuery) {
        val trimmed = q.trim()
        searchJob?.cancel()
        val request = ++searchRequest
        activeCollection = null
        selectedNav = NavSection.SEARCH
        searchResults = emptyList()
        searchError = null
        if (trimmed.isEmpty()) {
            searchLoading = false
            return
        }
        searchLoading = true
        searchJob = scope.launch {
            val result = repository.searchSongs(trimmed)
            if (request == searchRequest) {
                result.onSuccess {
                    searchResults = it
                    if (it.isNotEmpty()) recentSearches = (listOf(trimmed) + recentSearches.filterNot { old ->
                        old.equals(trimmed, true) || trimmed.startsWith(old, true) || old.startsWith(trimmed, true)
                    }).take(6)
                }
                    .onFailure { searchError = it.message ?: "Search failed" }
                searchLoading = false
            }
        }
    }

    fun refreshHome(force: Boolean = false) {
        homeJob?.cancel()
        homeJob = scope.launch {
            refreshingHome = true
            if (homeSections.isEmpty()) {
                val saved = repository.cachedHome()
                if (saved.isNotEmpty()) { homeSections = saved; homeLoading = false }
            }
            repository.loadHome(force)
                .onSuccess { sections -> homeSections = sections; homeError = null }
                .onFailure { error ->
                    if (error is CancellationException) throw error
                    homeError = error.message ?: "Failed to load home feed"
                    if (homeSections.isNotEmpty()) notice = "Couldn't refresh. Your saved recommendations are still here."
                }
            cacheInfo = repository.cacheInfo()
            homeLoading = false
            refreshingHome = false
            val firstCover = homeSections.firstOrNull()?.items?.firstOrNull()?.thumbnailUrl
            repository.extractCoverColorRgb(firstCover)?.let { heroAccentColor = Color(it).neutralSurface() }
        }
    }

    val trackActions = TrackActions(likedSongs.mapTo(mutableSetOf()) { it.id }, onLike = { track ->
        scope.launch {
            likesLock.withLock {
                val liked = likedSongs.none { it.id == track.id }
                repository.setLiked(track, liked).onSuccess {
                    likedSongs = if (liked) listOf(track) + likedSongs else likedSongs.filterNot { it.id == track.id }
                    notice = if (liked) "Saved to liked songs" else "Removed from liked songs"
                }.onFailure { notice = "Couldn't save your library: ${it.message}" }
            }
        }
    }, onEnqueue = { track, next ->
        if (queue.isEmpty()) { queue = listOf(track); currentQueueIndex = -1 }
        else {
            val insertAt = if (next) (currentQueueIndex + 1).coerceIn(0, queue.size) else queue.size
            queue = queue.toMutableList().apply { add(insertAt, track) }
        }
        notice = if (next) "${track.title} will play next" else "Added ${track.title} to queue"
    })

    LaunchedEffect(notice) { if (notice != null) { delay(4000); notice = null } }
    LaunchedEffect(selectedNav) {
        if (selectedNav == NavSection.SETTINGS) cacheInfo = repository.cacheInfo()
        if (selectedNav == NavSection.LIBRARY) recentSongs = repository.getRecentlyPlayed()
    }
    LaunchedEffect(playbackState.status, playbackRequest) {
        val track = playbackState.currentTrack
        if (playbackState.status == PlayerStatus.PLAYING && track != null && recordedRequest != playbackRequest) {
            recordedRequest = playbackRequest
            repository.recordPlay(track)
            recentSongs = repository.getRecentlyPlayed()
        }
    }

    // Debounced live search as the user types
    LaunchedEffect(searchQuery, selectedNav) {
        val trimmed = searchQuery.trim()
        if (trimmed.isNotEmpty() && selectedNav == NavSection.SEARCH) {
            delay(380)
            triggerSearch(trimmed)
        }
    }

    LaunchedEffect(Unit) {
        appFocus.requestFocus()
        refreshHome()
        try { likedSongs = repository.getLikedSongs() }
        catch (_: Exception) { notice = "Your saved library couldn't be read. It has not been changed." }
        recentSongs = repository.getRecentlyPlayed()
    }

    DisposableEffect(Unit) {
        onDispose { player.release() }
    }

    CompositionLocalProvider(LocalTrackActions provides trackActions) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCanvas)
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && event.key == Key.F && (event.isCtrlPressed || event.isMetaPressed)) {
                    searchFocus.requestFocus()
                    true
                } else if (event.type == KeyEventType.KeyDown && event.key == Key.Escape && (immersiveStageOpen || rightPanelOpen)) {
                    immersiveStageOpen = false
                    rightPanelOpen = false
                    true
                } else {
                    false
                }
            }
            .focusRequester(appFocus)
            .focusable(),
    ) {
        val compact = maxWidth < 1200.dp
        val inspector: @Composable () -> Unit = {
            RightInspectorPanel(
                tab = rightPanelTab,
                onSelectTab = { rightPanelTab = it },
                track = playbackState.currentTrack,
                accentColor = trackAccent,
                lyrics = lyrics,
                lyricsLoading = lyricsLoading,
                positionMs = playbackState.positionMs,
                queue = queue,
                currentQueueIndex = currentQueueIndex,
                isPlaying = playbackState.status == PlayerStatus.PLAYING,
                onSeek = { player.seekTo(it) },
                onSelectQueueTrack = { idx -> playTrackAt(queue, idx) },
                onClose = { rightPanelOpen = false },
            )
        }
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                DesktopSidebar(
                    selectedNav = selectedNav,
                    searchQuery = searchQuery,
                    searchFocus = searchFocus,
                    onQueryChange = { changeSearchQuery(it) },
                    onSearch = { triggerSearch() },
                    onClearSearch = {
                        searchQuery = ""
                        triggerSearch("")
                    },
                    onSelectNav = {
                        activeCollection = null
                        selectedNav = it
                        if (it == NavSection.SEARCH) searchFocus.requestFocus()
                    },
                )

                VerticalDivider(color = Hairline, thickness = 1.dp)

                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(BgCanvas)) {
                    AnimatedContent(
                        targetState = Pair(activeCollection, selectedNav),
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInVertically(tween(280)) { it / 30 }) togetherWith fadeOut(tween(120))
                        },
                    ) { (collection, nav) ->
                        if (collection != null) {
                            CollectionDetailView(
                                collection = collection,
                                detail = collectionDetail,
                                loading = collectionLoading,
                                error = collectionError,
                                onRetry = { openCollection(collection) },
                                onExtractColor = { url -> repository.extractCoverColorRgb(url) },
                                currentTrackId = playbackState.currentTrack?.id,
                                isPlaying = playbackState.status == PlayerStatus.PLAYING,
                                onBack = { activeCollection = null },
                                onPlayTrack = { tracks, idx -> playTrackAt(tracks, idx) },
                            )
                        } else {
                            when (nav) {
                                NavSection.LISTEN_NOW -> ListenNowView(
                                    sections = homeSections,
                                    loading = homeLoading,
                                    error = homeError,
                                    heroAccent = heroAccentColor,
                                    selectedMood = selectedMood,
                                    onSelectMood = { mood ->
                                        selectedMood = mood
                                        if (mood != "All") {
                                            searchQuery = "$mood music"
                                            selectedNav = NavSection.SEARCH
                                        }
                                    },
                                    onRefresh = { refreshHome(true) },
                                    refreshing = refreshingHome,
                                    cacheInfo = cacheInfo,
                                    onExtractColor = { url -> repository.extractCoverColorRgb(url) },
                                    currentTrackId = playbackState.currentTrack?.id,
                                    isPlaying = playbackState.status == PlayerStatus.PLAYING,
                                    onPlayTrack = { tracks, idx -> playTrackAt(tracks, idx) },
                                    onOpenCollection = { openCollection(it) },
                                )

                                NavSection.SEARCH -> SearchView(
                                    query = searchQuery,
                                    results = searchResults,
                                    loading = searchLoading,
                                    error = searchError,
                                    onExtractColor = { url -> repository.extractCoverColorRgb(url) },
                                    currentTrackId = playbackState.currentTrack?.id,
                                    isPlaying = playbackState.status == PlayerStatus.PLAYING,
                                    recentSearches = recentSearches,
                                    recentTracks = recentSongs,
                                    onQueryChange = { changeSearchQuery(it) },
                                    onSearch = { query ->
                                        if (searchQuery == query) triggerSearch(query) else changeSearchQuery(query)
                                    },
                                    onClearHistory = { recentSearches = emptyList() },
                                    onPlayTrack = { tracks, idx -> playTrackAt(tracks, idx) },
                                )

                                NavSection.QUEUE -> QueueView(
                                    queue = queue,
                                    currentIndex = currentQueueIndex,
                                    accentColor = trackAccent,
                                    isPlaying = playbackState.status == PlayerStatus.PLAYING,
                                    onSelectTrack = { idx -> playTrackAt(queue, idx) },
                                    onShuffleQueue = { shuffleUpcoming() },
                                    onClearUpcoming = {
                                        queue = if (currentQueueIndex >= 0) queue.take(currentQueueIndex + 1) else emptyList()
                                        notice = "Upcoming songs cleared"
                                    },
                                    onRemove = { index ->
                                        if (index != currentQueueIndex) {
                                            queue = queue.toMutableList().apply { removeAt(index) }
                                            if (index < currentQueueIndex) currentQueueIndex--
                                        }
                                    },
                                    onMove = { index, direction ->
                                        val target = index + direction
                                        if (index > currentQueueIndex && target > currentQueueIndex && target in queue.indices) {
                                            queue = queue.toMutableList().apply { add(target, removeAt(index)) }
                                        }
                                    },
                                )

                                NavSection.DISCOVER -> DiscoverView { query -> searchQuery = query; selectedNav = NavSection.SEARCH }
                                NavSection.LIBRARY -> LibraryView(likedSongs, recentSongs, playbackState.currentTrack?.id,
                                    playbackState.status == PlayerStatus.PLAYING, { tracks, index -> playTrackAt(tracks, index) },
                                    { selectedNav = NavSection.DISCOVER })
                                NavSection.SETTINGS -> StorageView(cacheInfo, clearingCache) {
                                    scope.launch {
                                        clearingCache = true
                                        repository.clearCache().onSuccess { notice = "Browsing cache cleared. Your library is safe." }
                                            .onFailure { notice = "Couldn't clear cache: ${it.message}" }
                                        cacheInfo = repository.cacheInfo()
                                        clearingCache = false
                                    }
                                }
                                NavSection.ABOUT -> AboutView(accentColor = trackAccent)
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = rightPanelOpen && !compact,
                    enter = expandHorizontally(
                        expandFrom = Alignment.End,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    ) + fadeIn(tween(200)),
                    exit = shrinkHorizontally(
                        shrinkTowards = Alignment.End,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    ) + fadeOut(tween(150)),
                ) {
                    Row(modifier = Modifier.fillMaxHeight()) {
                        VerticalDivider(color = Hairline, thickness = 1.dp)
                        inspector()
                    }
                }
            }

            DesktopPlaybackDock(
                state = playbackState,
                accentColor = trackAccent,
                canGoPrevious = currentQueueIndex > 0,
                canGoNext = currentQueueIndex in 0 until queue.lastIndex,
                rightPanelOpen = rightPanelOpen,
                repeatMode = repeatMode,
                onCycleRepeat = { repeatMode = QueueRepeat.entries[(repeatMode.ordinal + 1) % QueueRepeat.entries.size] },
                onShuffle = { shuffleUpcoming() },
                onToggleRightPanel = { rightPanelOpen = !rightPanelOpen },
                onOpenStage = { if (playbackState.currentTrack != null) immersiveStageOpen = true },
                onBrowse = { selectedNav = NavSection.SEARCH; activeCollection = null },
                onTogglePlayPause = {
                    togglePlayback()
                },
                onPrevious = { if (currentQueueIndex > 0) playTrackAt(queue, currentQueueIndex - 1) },
                onNext = { if (currentQueueIndex + 1 in queue.indices) playTrackAt(queue, currentQueueIndex + 1) },
                onSeek = { player.seekTo(it) },
                onVolumeChange = { player.setVolume(it) },
                onToggleMute = {
                    if (playbackState.volume > 0f) {
                        mutedBeforeVolume = playbackState.volume
                        player.setVolume(0f)
                    } else {
                        player.setVolume(mutedBeforeVolume.coerceAtLeast(0.2f))
                    }
                },
            )
        }

        AnimatedVisibility(visible = notice != null, enter = fadeIn() + slideInVertically { it / 2 }, exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 140.dp)) {
            Row(Modifier.widthIn(max = 600.dp).clip(RoundedCornerShape(14.dp)).background(CardHoverBg)
                .border(1.dp, Hairline, RoundedCornerShape(14.dp)).padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(notice.orEmpty(), color = TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f, fill = false))
                IconButton(onClick = { notice = null }, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.Close, "Dismiss message", tint = TextMuted, modifier = Modifier.size(16.dp)) }
            }
        }
        if (rightPanelOpen && compact) {
            Box(Modifier.fillMaxSize().padding(bottom = 125.dp).background(Color.Black.copy(alpha = 0.55f))
                .clickable { rightPanelOpen = false })
            Box(Modifier.align(Alignment.TopEnd).fillMaxHeight().padding(bottom = 125.dp)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}) {
                inspector()
            }
        }

        AnimatedVisibility(
            visible = immersiveStageOpen && playbackState.currentTrack != null,
            enter = slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
            ) + fadeIn(tween(260)),
            exit = slideOutVertically(
                targetOffsetY = { it / 2 },
                animationSpec = tween(220),
            ) + fadeOut(tween(200)),
        ) {
            ImmersiveStageOverlay(
                state = playbackState,
                accentColor = trackAccent,
                lyrics = lyrics,
                lyricsLoading = lyricsLoading,
                canGoPrevious = currentQueueIndex > 0,
                canGoNext = currentQueueIndex in 0 until queue.lastIndex,
                onClose = { immersiveStageOpen = false },
                onTogglePlayPause = {
                    togglePlayback()
                },
                onPrevious = { if (currentQueueIndex > 0) playTrackAt(queue, currentQueueIndex - 1) },
                onNext = { if (currentQueueIndex + 1 in queue.indices) playTrackAt(queue, currentQueueIndex + 1) },
                onSeek = { player.seekTo(it) },
            )
        }
    }
}
}

@Composable
private fun DesktopSidebar(
    selectedNav: NavSection,
    searchQuery: String,
    searchFocus: FocusRequester,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClearSearch: () -> Unit,
    onSelectNav: (NavSection) -> Unit,
) {
    Column(
        modifier = Modifier
            .width(220.dp)
            .fillMaxHeight()
            .background(SidebarBg)
            .padding(horizontal = 16.dp, vertical = 28.dp),
    ) {
        MewsyBrand { onSelectNav(NavSection.LISTEN_NOW) }
        Spacer(Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .border(1.dp, Hairline, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp),
        ) {
            Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (searchQuery.isEmpty()) {
                    Text("Search music", fontSize = 12.sp, color = TextMuted)
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium),
                    cursorBrush = SolidColor(Color.White),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                    modifier = Modifier.fillMaxWidth().focusRequester(searchFocus),
                )
            }
            if (searchQuery.isNotEmpty()) {
                IconButton(onClick = onClearSearch, modifier = Modifier.size(20.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMuted, modifier = Modifier.size(13.dp))
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        Text(
            text = "DISCOVER",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.08.em,
            color = TextMuted,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        Spacer(Modifier.height(8.dp))

        listOf(NavSection.LISTEN_NOW, NavSection.DISCOVER, NavSection.SEARCH, NavSection.LIBRARY, NavSection.QUEUE).forEach { nav ->
            SidebarNavItem(
                nav = nav,
                selected = selectedNav == nav,
                onClick = { onSelectNav(nav) },
            )
            Spacer(Modifier.height(2.dp))
        }

        Spacer(Modifier.weight(1f))
        Text("Ctrl / ⌘ F to search", color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(10.dp))
        SidebarNavItem(NavSection.SETTINGS, selectedNav == NavSection.SETTINGS) { onSelectNav(NavSection.SETTINGS) }
        SidebarNavItem(
            nav = NavSection.ABOUT,
            selected = selectedNav == NavSection.ABOUT,
            onClick = { onSelectNav(NavSection.ABOUT) },
        )
    }
}

@Composable
private fun SidebarNavItem(
    nav: NavSection,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val bgColor by animateColorAsState(
        when {
            selected -> Accent.copy(alpha = 0.13f)
            hovered -> Color.White.copy(alpha = 0.06f)
            else -> Color.Transparent
        },
        tween(160),
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(9.dp))
            .background(bgColor)
            .hoverable(interactionSource)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 13.dp),
    ) {
        Icon(
            imageVector = nav.icon,
            contentDescription = nav.label,
            tint = if (selected) Accent else TextMuted,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = nav.label,
            fontSize = 13.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) Accent else TextMuted,
        )
    }
}

@Composable
private fun ListenNowView(
    sections: List<HomeSectionItem>,
    loading: Boolean,
    error: String?,
    heroAccent: Color,
    selectedMood: String,
    onSelectMood: (String) -> Unit,
    onRefresh: () -> Unit,
    refreshing: Boolean,
    cacheInfo: CacheInfo,
    onExtractColor: suspend (String?) -> Int?,
    currentTrackId: String?,
    isPlaying: Boolean,
    onPlayTrack: (List<TrackItem>, Int) -> Unit,
    onOpenCollection: (CollectionItem) -> Unit,
) {
    val firstSongs = remember(sections) {
        sections.flatMap { it.items }.filterIsInstance<HomeCardItem.Song>().map { it.track }.distinctBy { it.id }.take(6)
    }
    var heroIndex by remember(firstSongs) { mutableStateOf(0) }
    var activeHeroAccent by remember(heroAccent) { mutableStateOf(heroAccent) }

    LaunchedEffect(heroIndex, firstSongs) {
        val track = firstSongs.getOrNull(heroIndex) ?: return@LaunchedEffect
        val rgb = onExtractColor(track.thumbnailUrl)
        if (rgb != null) activeHeroAccent = Color(rgb).neutralSurface()
    }

    val animAccent by animateColorAsState(activeHeroAccent, tween(900))
    val greeting = remember {
        val hour = java.time.LocalTime.now().hour
        when {
            hour < 12 -> "Good morning"
            hour < 18 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    when {
        loading && sections.isEmpty() -> HomeShimmerSkeleton()
        error != null && sections.isEmpty() -> FeedEmptyState("Let’s try that again", "Your recommendations couldn’t load. Check your connection and try again.", onRefresh)
        sections.isEmpty() -> FeedEmptyState("Your next favorite is out there", "Search for an artist or refresh to discover something new.", onRefresh)
        else -> DesktopLazyColumn(
            verticalArrangement = Arrangement.spacedBy(28.dp),
            contentPadding = PaddingValues(bottom = 36.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            if (firstSongs.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(Accent.copy(alpha = 0.04f), BgCanvas)))
                            .padding(horizontal = 28.dp, vertical = 22.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text("MADE FOR YOUR MOMENT", fontSize = 10.sp, letterSpacing = 0.14.em, color = Accent, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Text(greeting + ".", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                                Spacer(Modifier.height(7.dp))
                                Text(if (cacheInfo.offlineFallback) "Offline · showing saved recommendations" else if (cacheInfo.homeFromCache) "Your saved mix. Ready when you are." else "Find your rhythm. Stay a while.", fontSize = 13.sp, color = TextMuted)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.10f))
                                    .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                                    .pointerHoverIcon(PointerIcon.Hand)
                                    .clickable(enabled = !refreshing, onClick = onRefresh)
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Refresh Mix", tint = TextPrimary, modifier = Modifier.size(14.dp))
                                Text(if (refreshing) "Refreshing…" else "Refresh", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(QuickMoods) { mood ->
                                val selected = mood == selectedMood
                                val chipBg by animateColorAsState(if (selected) Accent else Color.White.copy(alpha = 0.04f), tween(180))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(chipBg)
                                        .pointerHoverIcon(PointerIcon.Hand)
                                        .clickable { onSelectMood(mood) }
                                        .padding(horizontal = 17.dp, vertical = 9.dp),
                                ) {
                                    Text(
                                        text = mood,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) Color.Black else TextPrimary,
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        FeaturedHeroCarousel(
                            tracks = firstSongs,
                            currentIndex = heroIndex,
                            accentColor = animAccent,
                            onSelectIndex = { heroIndex = it },
                            onPlayCurrent = { onPlayTrack(firstSongs, heroIndex) },
                            onShuffleAll = {
                                val shuffled = firstSongs.shuffled()
                                if (shuffled.isNotEmpty()) onPlayTrack(shuffled, 0)
                            },
                        )
                    }
                }
            }

            itemsIndexed(sections) { sectionIdx, section ->
                StaggeredReveal(delayMillis = min(sectionIdx, 5) * 65) {
                    Column {
                        Column(modifier = Modifier.padding(horizontal = 28.dp)) {
                            section.strapline?.takeIf { it.isNotBlank() }?.let { label ->
                                Text(
                                    text = label.uppercase(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.08.em,
                                    color = TextMuted,
                                )
                                Spacer(Modifier.height(2.dp))
                            }
                            Text(section.title, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                        }

                        Spacer(Modifier.height(12.dp))

                        if (section.isTrackGrid) {
                            val songs = section.items.filterIsInstance<HomeCardItem.Song>().map { it.track }
                            val rows = min(3, songs.size).coerceAtLeast(1)
                            val rowHeight = 62.dp
                            val rowSpacing = 8.dp
                            LazyHorizontalGrid(
                                rows = GridCells.Fixed(rows),
                                contentPadding = PaddingValues(horizontal = 28.dp),
                                horizontalArrangement = Arrangement.spacedBy(20.dp),
                                verticalArrangement = Arrangement.spacedBy(rowSpacing),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(rowHeight * rows + rowSpacing * (rows - 1)),
                            ) {
                                gridItemsIndexed(songs) { index, track ->
                                    DesktopSongTile(
                                        track = track,
                                        isCurrent = track.id == currentTrackId,
                                        isPlaying = track.id == currentTrackId && isPlaying,
                                        onClick = { onPlayTrack(songs, index) },
                                        modifier = Modifier.width(290.dp),
                                    )
                                }
                            }
                        } else {
                            val sectionSongs = section.items.filterIsInstance<HomeCardItem.Song>().map { it.track }
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 28.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                itemsIndexed(section.items) { _, item ->
                                    when (item) {
                                        is HomeCardItem.Song -> {
                                            val idx = sectionSongs.indexOfFirst { it.id == item.track.id }.coerceAtLeast(0)
                                            DesktopMediaCard(
                                                title = item.title,
                                                subtitle = item.subtitle,
                                                thumbnailUrl = item.thumbnailUrl,
                                                isCurrent = item.track.id == currentTrackId,
                                                onClick = { onPlayTrack(sectionSongs, idx) },
                                            )
                                        }
                                        is HomeCardItem.Collection -> {
                                            DesktopMediaCard(
                                                title = item.title,
                                                subtitle = item.subtitle,
                                                thumbnailUrl = item.thumbnailUrl,
                                                isCurrent = false,
                                                onClick = { onOpenCollection(item.collection) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StaggeredReveal(
    delayMillis: Int,
    content: @Composable () -> Unit,
) {
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(18f) }

    LaunchedEffect(Unit) {
        delay(delayMillis.toLong())
        launch { alpha.animateTo(1f, tween(340, easing = FastOutSlowInEasing)) }
        offsetY.animateTo(0f, spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow))
    }

    Box(
        modifier = Modifier.graphicsLayer {
            this.alpha = alpha.value
            this.translationY = offsetY.value
        },
    ) {
        content()
    }
}

@Composable
private fun FeaturedHeroCarousel(
    tracks: List<TrackItem>,
    currentIndex: Int,
    accentColor: Color,
    onSelectIndex: (Int) -> Unit,
    onPlayCurrent: () -> Unit,
    onShuffleAll: () -> Unit,
) {
    val track = tracks.getOrNull(currentIndex) ?: return
    BoxWithConstraints(
        Modifier.fillMaxWidth().height(284.dp).clip(RoundedCornerShape(24.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF343434), accentColor.copy(alpha = 0.55f), Color(0xFF303030))))
            .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(24.dp)),
    ) {
        val compactHero = maxWidth < 650.dp
        val artworkSize = if (compactHero) 170.dp else 228.dp
        Row(Modifier.fillMaxSize().padding(28.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Column(Modifier.weight(1f)) {
                Text("THE SPOTLIGHT", color = Accent, fontSize = 10.sp, letterSpacing = 0.18.em, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(18.dp))
                Text(track.title, color = TextPrimary, fontSize = if (compactHero) 27.sp else 38.sp,
                    lineHeight = 42.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(8.dp))
                Text(track.artists, color = TextPrimary.copy(alpha = 0.7f), fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.clip(CircleShape).background(Accent).pointerHoverIcon(PointerIcon.Hand)
                        .clickable(onClick = onPlayCurrent).padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = BgCanvas, modifier = Modifier.size(19.dp))
                        Text("Play now", color = BgCanvas, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onShuffleAll, modifier = Modifier.size(44.dp).border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)) {
                        Icon(Icons.Default.Shuffle, contentDescription = "Shuffle spotlight tracks", tint = TextPrimary, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Box(Modifier.graphicsLayer { rotationZ = 5f }.border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp))) {
                ArtworkBox(track.thumbnailUrl, artworkSize, 16.dp)
            }
        }
        if (tracks.size > 1) {
            Row(Modifier.align(Alignment.BottomEnd).padding(end = 22.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onSelectIndex((currentIndex - 1 + tracks.size) % tracks.size) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous spotlight", tint = TextPrimary, modifier = Modifier.size(18.dp))
                }
                Text("${currentIndex + 1} / ${tracks.size}", fontSize = 10.sp, color = TextPrimary)
                IconButton(onClick = { onSelectIndex((currentIndex + 1) % tracks.size) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next spotlight", tint = TextPrimary, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun FeedEmptyState(title: String, message: String, onRetry: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(48.dp), verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.MusicNote, null, tint = Accent, modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(20.dp))
        Text(title, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        Spacer(Modifier.height(12.dp))
        Text(message, color = TextMuted, fontSize = 14.sp)
        Spacer(Modifier.height(24.dp))
        Row(Modifier.clip(CircleShape).background(Accent).clickable(onClick = onRetry).padding(horizontal = 22.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Default.Refresh, null, tint = BgCanvas, modifier = Modifier.size(18.dp))
            Text("Try again", color = BgCanvas, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun HomeShimmerSkeleton() {
    val transition = rememberInfiniteTransition()
    val shift by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
    )
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF161616), Color(0xFF232323), Color(0xFF161616)),
        start = Offset(shift, 0f),
        end = Offset(shift + 300f, 300f),
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(26.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(196.dp).clip(RoundedCornerShape(18.dp)).background(shimmerBrush))
        Box(modifier = Modifier.width(180.dp).height(22.dp).clip(RoundedCornerShape(6.dp)).background(shimmerBrush))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(4) {
                Box(modifier = Modifier.size(172.dp, 210.dp).clip(RoundedCornerShape(14.dp)).background(shimmerBrush))
            }
        }
    }
}

@Composable
private fun FeaturedHeroBanner(
    track: TrackItem,
    accentColor: Color,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(196.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(CardBg)
            .border(1.dp, Color.White.copy(alpha = if (hovered) 0.18f else 0.08f), RoundedCornerShape(18.dp))
            .hoverable(interactionSource)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(onClick = onPlay),
    ) {
        if (!track.thumbnailUrl.isNullOrBlank()) {
            AsyncImage(
                model = track.thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().blur(55.dp),
                alpha = 0.28f,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(listOf(accentColor.copy(alpha = 0.36f), Color.Black.copy(alpha = 0.72f)))),
        )

        Row(
            modifier = Modifier.fillMaxSize().padding(22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            ArtworkBox(url = track.thumbnailUrl, size = 152.dp, radius = 14.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "FEATURED PICK",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.10.em,
                    color = Color.White.copy(alpha = 0.75f),
                )
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = track.artists,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable(onClick = onPlay)
                            .padding(horizontal = 18.dp, vertical = 9.dp),
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        Text("Play Now", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable(onClick = onShuffle)
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                    ) {
                        Icon(Icons.Default.Shuffle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text("Shuffle", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopSongTile(
    track: TrackItem,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.98f else 1f, spring(stiffness = Spring.StiffnessMedium))
    val bgColor by animateColorAsState(
        when {
            isCurrent -> Color.White.copy(alpha = 0.12f)
            hovered -> CardHoverBg
            else -> Color.Transparent
        },
        tween(150),
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .hoverable(interactionSource)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
    ) {
        Box {
            ArtworkBox(url = track.thumbnailUrl, size = 50.dp, radius = 8.dp)
            if (hovered || isCurrent) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.50f)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isCurrent) {
                        AnimatedPlayingBars(active = isPlaying)
                    } else {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = track.artists,
                fontSize = 12.sp,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        TrackMenu(track)
    }
}

@Composable
private fun DesktopMediaCard(
    title: String,
    subtitle: String,
    thumbnailUrl: String?,
    isCurrent: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.96f
            hovered -> 1.025f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
    )
    val bgColor by animateColorAsState(if (hovered || isCurrent) CardHoverBg else CardBg, tween(160))

    Column(
        modifier = Modifier
            .width(172.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.dp, if (hovered) Color.White.copy(alpha = 0.16f) else Hairline, RoundedCornerShape(14.dp))
            .hoverable(interactionSource)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(10.dp),
    ) {
        Box {
            ArtworkBox(url = thumbnailUrl, size = 152.dp, radius = 10.dp)
            androidx.compose.animation.AnimatedVisibility(
                visible = hovered || isCurrent,
                enter = fadeIn(tween(140)),
                exit = fadeOut(tween(140)),
                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            fontSize = 12.sp,
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AnimatedPlayingBars(active: Boolean) {
    val transition = rememberInfiniteTransition()
    val h1 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    )
    val h2 by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(340, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    )
    val h3 by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.height(14.dp),
    ) {
        listOf(
            if (active) h1 else 0.35f,
            if (active) h2 else 0.35f,
            if (active) h3 else 0.35f,
        ).forEach { frac ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight(frac)
                    .clip(CircleShape)
                    .background(Color.White),
            )
        }
    }
}

@Composable
private fun CollectionDetailView(
    collection: CollectionItem,
    detail: CollectionDetail?,
    loading: Boolean,
    error: String?,
    onRetry: () -> Unit,
    onExtractColor: suspend (String?) -> Int?,
    currentTrackId: String?,
    isPlaying: Boolean,
    onBack: () -> Unit,
    onPlayTrack: (List<TrackItem>, Int) -> Unit,
) {
    val coverUrl = detail?.thumbnailUrl ?: collection.thumbnailUrl
    var accent by remember(coverUrl) { mutableStateOf(Color(0xFF2B2B2B)) }
    LaunchedEffect(coverUrl) {
        onExtractColor(coverUrl)?.let { accent = Color(it).neutralSurface() }
    }
    val animAccent by animateColorAsState(accent, tween(800))

    DesktopLazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(animAccent.copy(alpha = 0.36f), BgCanvas)))
                    .padding(horizontal = 28.dp, vertical = 20.dp),
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .pointerHoverIcon(PointerIcon.Hand)
                            .clickable(onClick = onBack)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary, modifier = Modifier.size(16.dp))
                        Text("Back", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    }

                    Spacer(Modifier.height(18.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(CardBg.copy(alpha = 0.72f))
                            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(20.dp)),
                    ) {
                        if (!coverUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = coverUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize().blur(65.dp),
                                alpha = 0.28f,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            modifier = Modifier.padding(22.dp),
                        ) {
                            ArtworkBox(url = coverUrl, size = 164.dp, radius = 16.dp)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                Text(
                                    text = collection.type.name,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.10.em,
                                    color = Color.White.copy(alpha = 0.75f),
                                )
                                Text(detail?.title ?: collection.title, style = MaterialTheme.typography.headlineLarge, color = TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(detail?.subtitle?.ifBlank { collection.subtitle } ?: collection.subtitle, style = MaterialTheme.typography.bodyLarge, color = TextPrimary.copy(alpha = 0.75f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (detail != null && detail.tracks.isNotEmpty()) {
                                    Spacer(Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(Color.White)
                                                .pointerHoverIcon(PointerIcon.Hand)
                                                .clickable { onPlayTrack(detail.tracks, 0) }
                                                .padding(horizontal = 20.dp, vertical = 10.dp),
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                                            Text("Play All", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.14f))
                                                .pointerHoverIcon(PointerIcon.Hand)
                                                .clickable {
                                                    val shuffled = detail.tracks.shuffled()
                                                    if (shuffled.isNotEmpty()) onPlayTrack(shuffled, 0)
                                                }
                                                .padding(horizontal = 16.dp, vertical = 10.dp),
                                        ) {
                                            Icon(Icons.Default.Shuffle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Text("Shuffle", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        when {
            loading -> item { TrackListShimmerSkeleton() }
            error != null -> item {
                Column(Modifier.padding(28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Couldn't load this collection. Please try again.", color = TextMuted)
                    ActionPill("Retry collection", Icons.Default.Refresh, onClick = onRetry)
                }
            }
            detail == null || detail.tracks.isEmpty() -> item {
                Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                    Text("No tracks found.", color = TextMuted)
                }
            }
            else -> itemsIndexed(detail.tracks) { index, track ->
                StaggeredReveal(delayMillis = min(index, 10) * 25) {
                    Box(modifier = Modifier.padding(horizontal = 28.dp, vertical = 2.dp)) {
                        DesktopTrackRow(
                            index = index + 1,
                            track = track,
                            isCurrent = track.id == currentTrackId,
                            isPlaying = track.id == currentTrackId && isPlaying,
                            onClick = { onPlayTrack(detail.tracks, index) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QueueView(
    queue: List<TrackItem>,
    currentIndex: Int,
    accentColor: Color,
    isPlaying: Boolean,
    onSelectTrack: (Int) -> Unit,
    onShuffleQueue: () -> Unit,
    onClearUpcoming: () -> Unit,
    onRemove: (Int) -> Unit,
    onMove: (Int, Int) -> Unit,
) {
    val animAccent by animateColorAsState(accentColor, tween(700))

    DesktopLazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(animAccent.copy(alpha = 0.28f), BgCanvas)))
                    .padding(horizontal = 28.dp, vertical = 22.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("UP NEXT", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.10.em, color = TextMuted)
                        Spacer(Modifier.height(2.dp))
                        Text("Queue (${queue.size})", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                    }
                    if (queue.size > 1) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                                .pointerHoverIcon(PointerIcon.Hand)
                                .clickable(onClick = onShuffleQueue)
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                        ) {
                            Icon(Icons.Default.Shuffle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text("Shuffle Queue", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                    }
                }
            }
        }

        if (queue.size > currentIndex + 1) item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("${queue.size - currentIndex - 1} songs coming up", color = TextMuted, fontSize = 13.sp)
                ActionPill("Clear upcoming", Icons.Default.DeleteOutline, onClick = onClearUpcoming)
            }
        }
        if (queue.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().padding(64.dp), contentAlignment = Alignment.Center) {
                    Text("Queue is empty — pick any song to start playing.", color = TextMuted)
                }
            }
        } else {
            itemsIndexed(queue, key = { index, track -> "${track.id}:${queue.take(index).count { it.id == track.id }}" }) { index, track ->
                StaggeredReveal(delayMillis = min(index, 10) * 20) {
                    Row(modifier = Modifier.animateItem().padding(horizontal = 28.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) { DesktopTrackRow(
                            index = index + 1,
                            track = track,
                            isCurrent = index == currentIndex,
                            isPlaying = index == currentIndex && isPlaying,
                            onClick = { onSelectTrack(index) },
                        ) }
                        IconButton(onClick = { onMove(index, -1) }, enabled = index > currentIndex + 1, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Default.ArrowUpward, "Move ${track.title} up", tint = if (index > currentIndex + 1) TextMuted else TextMuted.copy(alpha = 0.2f), modifier = Modifier.size(16.dp))
                        }
                        IconButton(onClick = { onMove(index, 1) }, enabled = index > currentIndex && index < queue.lastIndex, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Default.ArrowDownward, "Move ${track.title} down", tint = if (index > currentIndex && index < queue.lastIndex) TextMuted else TextMuted.copy(alpha = 0.2f), modifier = Modifier.size(16.dp))
                        }
                        IconButton(onClick = { onRemove(index) }, enabled = index != currentIndex, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Default.Close, "Remove ${track.title} from queue", tint = if (index != currentIndex) TextMuted else TextMuted.copy(alpha = 0.2f), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun TrackListShimmerSkeleton() {
    val transition = rememberInfiniteTransition()
    val shift by transition.animateFloat(
        initialValue = -200f,
        targetValue = 800f,
        animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing), RepeatMode.Restart),
    )
    val brush = Brush.linearGradient(
        colors = listOf(Color(0xFF161616), Color(0xFF232323), Color(0xFF161616)),
        start = Offset(shift, 0f),
        end = Offset(shift + 260f, 120f),
    )
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        repeat(6) {
            Box(modifier = Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(10.dp)).background(brush))
        }
    }
}

@Composable
private fun AboutView(accentColor: Color) {
    val animAccent by animateColorAsState(accentColor, tween(700))

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(animAccent.copy(alpha = 0.28f), BgCanvas)))
                .padding(horizontal = 28.dp, vertical = 24.dp),
        ) {
            Text("Credits & Open Source", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(CardBg)
                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(18.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Mewsy", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Text(stringResource(Res.string.mewsy_fork_credit), fontSize = 14.sp, color = TextPrimary)
            Text("Mewsy", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text("Forked from Mochy Music by realidkroo (GPL-3.0).", fontSize = 14.sp, color = TextPrimary)
            Text("https://github.com/realidkroo/mochy-music", fontSize = 13.sp, color = TextMuted)
            Text(
                "Built with Kotlin Multiplatform & Compose Multiplatform, powered by InnerTube and LrcLib.",
                fontSize = 13.sp,
                color = TextMuted,
            )
            Spacer(Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Kotlin Multiplatform", "Compose Multiplatform", "GPL-3.0", "InnerTube", "LrcLib")) { badge ->
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Hairline, CircleShape)
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    ) {
                        Text(badge, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun RightInspectorPanel(
    tab: RightPanelTab,
    onSelectTab: (RightPanelTab) -> Unit,
    track: TrackItem?,
    accentColor: Color,
    lyrics: List<LyricLine>,
    lyricsLoading: Boolean,
    positionMs: Long,
    queue: List<TrackItem>,
    currentQueueIndex: Int,
    isPlaying: Boolean,
    onSeek: (Long) -> Unit,
    onSelectQueueTrack: (Int) -> Unit,
    onClose: () -> Unit,
) {
    val animAccent by animateColorAsState(accentColor, tween(700))

    Column(
        modifier = Modifier
            .width(320.dp)
            .fillMaxHeight()
            .background(SidebarBg)
            .background(Brush.verticalGradient(listOf(animAccent.copy(alpha = if (track != null) 0.16f else 0f), Color.Transparent)))
            .padding(16.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("YOUR LISTENING ROOM", fontSize = 10.sp, letterSpacing = 0.10.em, color = Accent, fontWeight = FontWeight.Bold)
            IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Close, "Close listening panel", tint = TextMuted, modifier = Modifier.size(17.dp))
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .padding(3.dp),
        ) {
            listOf(
                RightPanelTab.LYRICS to "Lyrics",
                RightPanelTab.QUEUE to "Up Next",
            ).forEach { (item, label) ->
                val selected = tab == item
                val pillBg by animateColorAsState(if (selected) Color.White.copy(alpha = 0.16f) else Color.Transparent, tween(160))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(pillBg)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable { onSelectTab(item) }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        fontSize = 12.5.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) TextPrimary else TextMuted,
                    )
                }
            }
        }

        if (track != null) {
            Spacer(Modifier.height(14.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(8.dp),
            ) {
                Crossfade(targetState = track.thumbnailUrl, animationSpec = tween(300)) { url ->
                    ArtworkBox(url = url, size = 36.dp, radius = 6.dp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(track.title, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(track.artists, fontSize = 11.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        when (tab) {
            RightPanelTab.LYRICS -> {
                if (track == null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Play a track to load synced lyrics.", fontSize = 13.sp, color = TextMuted)
                    }
                } else {
                    SyncedLyricsList(
                        lyrics = lyrics,
                        loading = lyricsLoading,
                        positionMs = positionMs,
                        fontSizeSp = 17,
                        onSeek = onSeek,
                    )
                }
            }

            RightPanelTab.QUEUE -> {
                if (queue.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Nothing queued yet.", fontSize = 13.sp, color = TextMuted)
                    }
                } else {
                    DesktopLazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        itemsIndexed(queue) { index, item ->
                            DesktopSongTile(
                                track = item,
                                isCurrent = index == currentQueueIndex,
                                isPlaying = index == currentQueueIndex && isPlaying,
                                onClick = { onSelectQueueTrack(index) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun DesktopTrackRow(
    index: Int,
    track: TrackItem,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val bgColor by animateColorAsState(
        when {
            isCurrent -> Color.White.copy(alpha = 0.11f)
            hovered -> CardHoverBg
            else -> Color.Transparent
        },
        tween(150),
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .hoverable(interactionSource)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Box(modifier = Modifier.width(26.dp), contentAlignment = Alignment.Center) {
            when {
                isCurrent -> AnimatedPlayingBars(active = isPlaying)
                hovered -> Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                else -> Text("$index", fontSize = 12.sp, color = TextMuted)
            }
        }
        ArtworkBox(url = track.thumbnailUrl, size = 44.dp, radius = 6.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                fontSize = 14.sp,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = listOfNotNull(track.artists, track.album).joinToString(" • "),
                fontSize = 12.sp,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        track.durationSeconds?.let { sec ->
            Text(formatTime(sec * 1000L), fontSize = 12.sp, color = TextMuted)
        }
        LikeButton(track)
        TrackMenu(track)
    }
}

@Composable
private fun DesktopPlaybackDock(
    state: PlaybackState,
    accentColor: Color,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    rightPanelOpen: Boolean,
    repeatMode: QueueRepeat,
    onCycleRepeat: () -> Unit,
    onShuffle: () -> Unit,
    onToggleRightPanel: () -> Unit,
    onOpenStage: () -> Unit,
    onBrowse: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleMute: () -> Unit,
) {
    val hasTrack = state.currentTrack != null
    val isPlaying = state.status == PlayerStatus.PLAYING
    val animAccent by animateColorAsState(accentColor, tween(650))
    val dockBorderBrush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (hasTrack) 0.14f else 0.08f),
            Color.White.copy(alpha = 0.03f),
        ),
    )

    val playInteraction = remember { MutableInteractionSource() }
    val playHovered by playInteraction.collectIsHoveredAsState()
    val playPressed by playInteraction.collectIsPressedAsState()
    val playScale by animateFloatAsState(
        targetValue = when {
            playPressed -> 0.90f
            playHovered && hasTrack -> 1.07f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 450f),
    )
    val playCorner by animateDpAsState(
        targetValue = if (isPlaying) 16.dp else 24.dp,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 360f),
    )
    val pulseTransition = rememberInfiniteTransition()
    val haloAlpha by pulseTransition.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.34f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    )

    val trackCardInteraction = remember { MutableInteractionSource() }
    val trackCardHovered by trackCardInteraction.collectIsHoveredAsState()
    val artScale by animateFloatAsState(
        targetValue = if (trackCardHovered && hasTrack) 1.05f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgCanvas)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        val compactDock = maxWidth < 1100.dp
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(DockBg)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            animAccent.copy(alpha = if (hasTrack) 0.24f else 0f),
                            DockBg.copy(alpha = 0.92f),
                            animAccent.copy(alpha = if (hasTrack) 0.09f else 0f),
                        ),
                    ),
                )
                .border(1.dp, dockBorderBrush, RoundedCornerShape(20.dp)),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
            ) {
                // Left: track card + like button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.width(if (compactDock) 228.dp else 280.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (trackCardHovered && hasTrack) Color.White.copy(alpha = 0.06f) else Color.Transparent,
                            )
                            .hoverable(trackCardInteraction)
                            .pointerHoverIcon(if (hasTrack) PointerIcon.Hand else PointerIcon.Default)
                            .clickable(
                                interactionSource = trackCardInteraction,
                                indication = null,
                                enabled = true,
                                onClick = if (hasTrack) onOpenStage else onBrowse,
                            )
                            .padding(5.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Crossfade(targetState = state.currentTrack?.thumbnailUrl, animationSpec = tween(350)) { url ->
                                PlayerRecord(url, isPlaying, Modifier.graphicsLayer {
                                    scaleX = artScale
                                    scaleY = artScale
                                })
                            }
                            androidx.compose.animation.AnimatedVisibility(
                                visible = trackCardHovered && hasTrack,
                                enter = fadeIn(tween(150)),
                                exit = fadeOut(tween(150)),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(30.dp))
                                        .background(Color.Black.copy(alpha = 0.52f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.OpenInFull,
                                        contentDescription = "Expand",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }

                        AnimatedContent(
                            targetState = state.currentTrack,
                            transitionSpec = {
                                (fadeIn(tween(240)) + slideInVertically(tween(240)) { it / 4 }) togetherWith
                                    (fadeOut(tween(160)) + slideOutVertically(tween(160)) { -it / 4 })
                            },
                            modifier = Modifier.weight(1f),
                        ) { track ->
                            Column {
                                Text(
                                    when {
                                        !hasTrack -> "THE FLOOR IS YOURS"
                                        isPlaying -> "NOW SPINNING"
                                        state.status == PlayerStatus.LOADING -> "TUNING IN…"
                                        state.status == PlayerStatus.ERROR -> "LET'S TRY AGAIN"
                                        else -> "TAKE YOUR TIME"
                                    },
                                    fontSize = 8.sp, letterSpacing = 0.14.em, color = Accent, fontWeight = FontWeight.Medium,
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    if (isPlaying) {
                                        AnimatedPlayingBars(active = true)
                                    }
                                    Text(
                                        text = track?.title ?: "Your next favorite awaits",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    text = state.errorMessage ?: track?.artists ?: "Click here to find your soundtrack",
                                    fontSize = 12.sp,
                                    color = if (state.status == PlayerStatus.ERROR) MaterialTheme.colorScheme.error else TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    state.currentTrack?.let { LikeButton(it) }
                }

                // Center: expressive transport + sleek progress bar
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DockIconButton(
                            onClick = onShuffle,
                            enabled = canGoNext,
                            icon = Icons.Default.Shuffle,
                            contentDescription = "Shuffle upcoming",
                            tint = if (canGoNext) TextMuted else TextMuted.copy(alpha = 0.3f),
                            iconSize = 17.dp,
                        )
                        DockIconButton(
                            onClick = onPrevious,
                            enabled = canGoPrevious,
                            icon = Icons.Default.SkipPrevious,
                            contentDescription = "Previous",
                            tint = if (canGoPrevious) TextPrimary else TextMuted.copy(alpha = 0.4f),
                            iconSize = 22.dp,
                        )

                        // Reserve the glow's full bounds in every state so the timeline never shifts.
                        Box(modifier = Modifier.size(60.dp), contentAlignment = Alignment.Center) {
                            if (isPlaying) {
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                listOf(Accent.copy(alpha = haloAlpha), Color.Transparent),
                                            ),
                                        ),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .graphicsLayer {
                                        scaleX = playScale
                                        scaleY = playScale
                                    }
                                    .clip(RoundedCornerShape(playCorner))
                                    .background(if (hasTrack) Accent else Accent.copy(alpha = 0.4f))
                                    .hoverable(playInteraction)
                                    .pointerHoverIcon(if (hasTrack) PointerIcon.Hand else PointerIcon.Default)
                                    .clickable(
                                        interactionSource = playInteraction,
                                        indication = null,
                                        enabled = hasTrack && state.status != PlayerStatus.LOADING,
                                        onClick = onTogglePlayPause,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                AnimatedContent(
                                    targetState = state.status,
                                    transitionSpec = {
                                        (scaleIn(spring(stiffness = 500f)) + fadeIn(tween(140))) togetherWith
                                            (scaleOut(tween(120)) + fadeOut(tween(120)))
                                    },
                                ) { status ->
                                    when (status) {
                                        PlayerStatus.LOADING -> CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(17.dp), strokeWidth = 2.dp)
                                        PlayerStatus.PLAYING -> Icon(Icons.Default.Pause, contentDescription = "Pause", tint = Color.Black, modifier = Modifier.size(21.dp))
                                        PlayerStatus.ERROR -> Icon(Icons.Default.Refresh, contentDescription = "Retry playback", tint = Color.Black, modifier = Modifier.size(20.dp))
                                        else -> Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.Black, modifier = Modifier.size(21.dp))
                                    }
                                }
                            }
                        }

                        DockIconButton(
                            onClick = onNext,
                            enabled = canGoNext,
                            icon = Icons.Default.SkipNext,
                            contentDescription = "Next",
                            tint = if (canGoNext) TextPrimary else TextMuted.copy(alpha = 0.4f),
                            iconSize = 22.dp,
                        )
                        DockIconButton(
                            onClick = onCycleRepeat,
                            enabled = true,
                            icon = if (repeatMode == QueueRepeat.ONE) Icons.Default.RepeatOne else Icons.Default.Repeat,
                            contentDescription = "Repeat: ${repeatMode.name.lowercase()}",
                            tint = if (repeatMode == QueueRepeat.OFF) TextMuted else Accent,
                            activeHighlight = repeatMode != QueueRepeat.OFF,
                            iconSize = 18.dp,
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(formatTime(state.positionMs), fontSize = 11.sp, fontWeight = FontWeight.Medium, color = TextMuted)
                        val progress = if (state.durationMs > 0L) (state.positionMs.toFloat() / state.durationMs).coerceIn(0f, 1f) else 0f
                        ThinSeekBar(
                            progress = progress,
                            enabled = state.durationMs > 0L,
                            onSeekFraction = { frac -> onSeek((frac * state.durationMs).toLong()) },
                            modifier = Modifier.weight(1f),
                        )
                        Text(formatTime(state.durationMs), fontSize = 11.sp, fontWeight = FontWeight.Medium, color = TextMuted)
                    }
                }

                // Right: volume + lyrics panel + stage
                Row(
                    modifier = Modifier.width(if (compactDock) 184.dp else 246.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                ) {
                    DockIconButton(
                        onClick = onToggleMute,
                        enabled = true,
                        icon = if (state.volume <= 0.01f) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (state.volume <= 0.01f) "Unmute" else "Mute",
                        tint = if (state.volume <= 0.01f) Accent else TextMuted,
                        iconSize = 18.dp,
                    )
                    ThinSeekBar(
                        progress = state.volume.coerceIn(0f, 1f),
                        enabled = true,
                        onSeekFraction = onVolumeChange,
                        modifier = Modifier.width(if (compactDock) 52.dp else 76.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    if (!compactDock) {
                        Row(Modifier.clip(CircleShape).background(if (rightPanelOpen) Accent.copy(alpha = 0.13f) else Color.White.copy(alpha = 0.04f))
                            .pointerHoverIcon(PointerIcon.Hand).clickable(onClick = onToggleRightPanel).padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Lyrics, "Toggle Panel", tint = if (rightPanelOpen) Accent else TextMuted, modifier = Modifier.size(16.dp))
                            Text("Lyrics", fontSize = 11.sp, color = if (rightPanelOpen) Accent else TextMuted)
                        }
                    } else {
                        DockIconButton(onToggleRightPanel, true, Icons.Default.Lyrics, "Toggle Panel",
                            if (rightPanelOpen) Accent else TextMuted, 18.dp, rightPanelOpen)
                    }
                    DockIconButton(
                        onClick = onOpenStage,
                        enabled = hasTrack,
                        icon = Icons.Default.OpenInFull,
                        contentDescription = "Immersive Mode",
                        tint = if (hasTrack) TextMuted else TextMuted.copy(alpha = 0.35f),
                        iconSize = 16.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun DockIconButton(
    onClick: () -> Unit,
    enabled: Boolean,
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    iconSize: Dp,
    activeHighlight: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed && enabled -> 0.86f
            hovered && enabled -> 1.12f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 480f),
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            activeHighlight -> Accent.copy(alpha = 0.14f)
            hovered && enabled -> Color.White.copy(alpha = 0.08f)
            else -> Color.Transparent
        },
        animationSpec = tween(150),
    )

    Box(
        modifier = Modifier
            .size(32.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(bgColor)
            .hoverable(interactionSource)
            .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
private fun ThinSeekBar(
    progress: Float,
    enabled: Boolean,
    onSeekFraction: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val seek by rememberUpdatedState(onSeekFraction)
    val clampedProgress = progress.coerceIn(0f, 1f)
    val currentProgress by rememberUpdatedState(clampedProgress)
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    var widthPx by remember { mutableStateOf(1f) }
    var dragging by remember { mutableStateOf(false) }

    val active = (hovered || dragging) && enabled
    val barHeight by animateDpAsState(if (active) 6.dp else 4.dp, spring(stiffness = 400f))
    val thumbSize by animateDpAsState(if (active) 12.dp else 0.dp, spring(dampingRatio = 0.7f, stiffness = 420f))

    BoxWithConstraints(
        modifier = modifier
            .height(22.dp)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(clampedProgress, 0f..1f)
                if (!enabled) disabled()
                setProgress { value -> if (enabled) { seek(value.coerceIn(0f, 1f)); true } else false }
            }
            .onPreviewKeyEvent { event ->
                if (enabled && event.type == KeyEventType.KeyDown && (event.key == Key.DirectionLeft || event.key == Key.DirectionRight)) {
                    seek((currentProgress + if (event.key == Key.DirectionRight) 0.05f else -0.05f).coerceIn(0f, 1f))
                    true
                } else false
            }
            .focusable(enabled)
            .hoverable(interactionSource)
            .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    seek((offset.x / widthPx).coerceIn(0f, 1f))
                }
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { dragging = true },
                    onDragEnd = { dragging = false },
                    onDragCancel = { dragging = false },
                ) { change, _ ->
                    change.consume()
                    seek((change.position.x / widthPx).coerceIn(0f, 1f))
                }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clampedProgress)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Accent, Color(0xFFFFFFFF)),
                        ),
                    ),
            )
        }

        if (thumbSize > 0.dp) {
            val thumbOffset = ((maxWidth - thumbSize).coerceAtLeast(0.dp)) * clampedProgress
            Box(
                modifier = Modifier
                    .padding(start = thumbOffset)
                    .size(thumbSize)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(2.dp, Accent, CircleShape),
            )
        }
    }
}

@Composable
private fun ImmersiveStageOverlay(
    state: PlaybackState,
    accentColor: Color,
    lyrics: List<LyricLine>,
    lyricsLoading: Boolean,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onClose: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit,
) {
    val track = state.currentTrack ?: return
    val animAccent by animateColorAsState(accentColor, tween(800))

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (!track.thumbnailUrl.isNullOrBlank()) {
            AsyncImage(
                model = track.thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().blur(100.dp),
                alpha = 0.30f,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(animAccent.copy(alpha = 0.35f), Color.Black.copy(alpha = 0.88f)),
                        radius = 1400f,
                    ),
                ),
        )

        Column(modifier = Modifier.fillMaxSize().padding(32.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(28.dp))
                }
                Text("NOW PLAYING", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.14.em, color = TextMuted)
                Spacer(Modifier.size(48.dp))
            }

            Row(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(56.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Crossfade(targetState = track.thumbnailUrl, animationSpec = tween(400)) { url ->
                        ArtworkBox(url = url, size = 340.dp, radius = 18.dp)
                    }
                    Spacer(Modifier.height(24.dp))
                    Text(track.title, style = MaterialTheme.typography.headlineMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(4.dp))
                    Text(track.artists, style = MaterialTheme.typography.bodyLarge, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(20.dp))
                    val progress = if (state.durationMs > 0L) (state.positionMs.toFloat() / state.durationMs).coerceIn(0f, 1f) else 0f
                    ThinSeekBar(
                        progress = progress,
                        enabled = state.durationMs > 0L,
                        onSeekFraction = { frac -> onSeek((frac * state.durationMs).toLong()) },
                        modifier = Modifier.width(340.dp),
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.width(340.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(formatTime(state.positionMs), fontSize = 11.sp, color = TextMuted)
                        Text(formatTime(state.durationMs), fontSize = 11.sp, color = TextMuted)
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        IconButton(onClick = onPrevious, enabled = canGoPrevious) {
                            Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .pointerHoverIcon(PointerIcon.Hand)
                                .clickable(enabled = state.status != PlayerStatus.LOADING, onClick = onTogglePlayPause),
                            contentAlignment = Alignment.Center,
                        ) {
                            when (state.status) {
                                PlayerStatus.LOADING -> CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                                PlayerStatus.PLAYING -> Icon(Icons.Default.Pause, contentDescription = "Pause", tint = Color.Black, modifier = Modifier.size(30.dp))
                                else -> Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.Black, modifier = Modifier.size(30.dp))
                            }
                        }
                        IconButton(onClick = onNext, enabled = canGoNext) {
                            Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight().padding(vertical = 24.dp)) {
                    SyncedLyricsList(
                        lyrics = lyrics,
                        loading = lyricsLoading,
                        positionMs = state.positionMs,
                        fontSizeSp = 24,
                        onSeek = onSeek,
                    )
                }
            }
        }
    }
}

@Composable
private fun SyncedLyricsList(
    lyrics: List<LyricLine>,
    loading: Boolean,
    positionMs: Long,
    fontSizeSp: Int,
    onSeek: (Long) -> Unit,
) {
    when {
        loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp)
        }
        lyrics.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No lyrics found for this track.", fontSize = 13.sp, color = TextMuted)
        }
        else -> {
            val listState = rememberLazyListState()
            val activeIndex = lyrics.indexOfLast { it.timeMs in 0..positionMs }

            LaunchedEffect(activeIndex) {
                if (activeIndex >= 0) {
                    listState.animateScrollToItem((activeIndex - 2).coerceAtLeast(0))
                }
            }

            DesktopLazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 48.dp),
            ) {
                itemsIndexed(lyrics) { index, line ->
                    val isActive = index == activeIndex
                    val alpha by animateFloatAsState(if (isActive) 1f else 0.34f, tween(240))
                    val scale by animateFloatAsState(if (isActive) 1.025f else 1f, spring(stiffness = Spring.StiffnessLow))
                    Text(
                        text = line.text,
                        fontSize = fontSizeSp.sp,
                        lineHeight = (fontSizeSp + 6).sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = alpha),
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .clip(RoundedCornerShape(8.dp))
                            .pointerHoverIcon(if (line.timeMs >= 0L) PointerIcon.Hand else PointerIcon.Default)
                            .clickable(enabled = line.timeMs >= 0L) { onSeek(line.timeMs) }
                            .padding(vertical = 2.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun ArtworkBox(
    url: String?,
    size: Dp,
    radius: Dp,
    modifier: Modifier = Modifier,
) {
    if (url.isNullOrBlank()) {
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(radius))
                .background(Color(0xFF202020)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color.Gray)
        }
    } else {
        AsyncImage(
            model = url,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(radius))
                .background(Color(0xFF202020)),
        )
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    val secStr = if (seconds < 10) "0$seconds" else "$seconds"
    return "$minutes:$secStr"
}
