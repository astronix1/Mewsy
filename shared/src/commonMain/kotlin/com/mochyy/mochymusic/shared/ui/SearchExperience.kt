package com.mochyy.mochymusic.shared.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.shared.model.TrackItem
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

private data class SearchMood(val title: String, val detail: String, val query: String, val color: Color, val icon: ImageVector)
private val SearchMoods = listOf(
    SearchMood("Main character", "Your life, but louder", "feel good indie pop", Accent, Icons.Default.AutoAwesome),
    SearchMood("Brain on airplane mode", "Less noise. More focus.", "instrumental focus ambient", Accent, Icons.Default.Headphones),
    SearchMood("Kitchen dance party", "No good moves required", "funk disco dance", Accent, Icons.Default.GraphicEq),
    SearchMood("After midnight", "One more song, then sleep", "late night chill", Accent, Icons.Default.NightsStay),
    SearchMood("Soft landing", "Take a breath. Press play.", "soft acoustic chill", Accent, Icons.Default.WbSunny),
    SearchMood("Full send", "Find your extra gear", "high energy workout", Accent, Icons.Default.Bolt),
)

@Composable
internal fun SearchView(
    query: String,
    results: List<TrackItem>,
    loading: Boolean,
    error: String?,
    onExtractColor: suspend (String?) -> Int?,
    currentTrackId: String?,
    isPlaying: Boolean,
    recentSearches: List<String>,
    recentTracks: List<TrackItem>,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onClearHistory: () -> Unit,
    onPlayTrack: (List<TrackItem>, Int) -> Unit,
) {
    val font = MaterialTheme.typography.bodyLarge.fontFamily
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val roomy = maxWidth >= 900.dp
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 22.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.weight(1f).height(54.dp).clip(RoundedCornerShape(18.dp)).background(CardHoverBg)
                    .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(18.dp)).padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.Search, null, tint = Accent, modifier = Modifier.size(22.dp))
                    Box(Modifier.weight(1f)) {
                        if (query.isEmpty()) Text("Songs, artists, or whatever you're feeling…", color = TextMuted, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        BasicTextField(query, onQueryChange, modifier = Modifier.fillMaxWidth(), singleLine = true,
                            textStyle = TextStyle(fontFamily = font, fontSize = 15.sp, color = TextPrimary), cursorBrush = SolidColor(Accent),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onSearch(query) }))
                    }
                    if (query.isNotEmpty()) IconButton({ onQueryChange("") }, Modifier.size(30.dp)) {
                        Icon(Icons.Default.Close, "Clear search", tint = TextMuted, modifier = Modifier.size(17.dp))
                    } else Text("↵", color = TextMuted, fontSize = 18.sp)
                }
                BouncySearchChip("Surprise me", Icons.Default.Casino, Accent) { onSearch(SearchMoods.random().query) }
            }
            DesktopLazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(start = 28.dp, end = 28.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)) {
                if (query.isBlank()) {
                    item("intro") {
                        Column(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 6.dp)) {
                            Text("SEARCH", color = TextMuted, fontSize = 10.sp, letterSpacing = 0.12.em, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(10.dp))
                            Text("Search music", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                            Spacer(Modifier.height(10.dp))
                            Text("Search for a song or artist, or start with a mood below.", color = TextMuted, fontSize = 14.sp, lineHeight = 22.sp)
                        }
                    }
                    if (recentSearches.isNotEmpty()) item("recent-searches") {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            SearchSectionTitle("Pick up the thread", "RECENT SEARCHES")
                            TextButton(onClick = onClearHistory) { Text("Clear", color = TextMuted, fontSize = 12.sp) }
                        }
                        Spacer(Modifier.height(12.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(recentSearches) { term -> BouncySearchChip(term, Icons.Default.History) { onSearch(term) } }
                        }
                    }
                    item("moods-heading") { SearchSectionTitle("What's the vibe?", "PICK A MOOD. WE'LL FIND THE MUSIC.") }
                    items(SearchMoods.chunked(if (roomy) 3 else 2)) { moods ->
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            moods.forEach { mood -> SearchMoodCard(mood, Modifier.weight(1f)) { onSearch(mood.query) } }
                        }
                    }
                    item("artists") {
                        SearchSectionTitle("Start with someone you love", "AN ARTIST IS ALWAYS A GOOD IDEA")
                        Spacer(Modifier.height(16.dp))
                        val artists = (recentTracks.map { it.artists }.filter { it.isNotBlank() } + listOf("Daft Punk", "Arijit Singh", "Lana Del Rey", "The Weeknd", "Tycho")).distinct().take(8)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(artists) { artist -> BouncySearchChip(artist, Icons.Default.MusicNote) { onSearch(artist) } }
                        }
                    }
                    if (recentTracks.isNotEmpty()) {
                        item("replay-title") { SearchSectionTitle("Or go back to a good thing", "RECENTLY PLAYED") }
                        itemsIndexed(recentTracks.take(5), key = { _, song -> "recent-${song.id}" }) { index, song ->
                            DesktopTrackRow(index + 1, song, song.id == currentTrackId, song.id == currentTrackId && isPlaying) { onPlayTrack(recentTracks.take(5), index) }
                        }
                    }
                } else {
                    item("result-heading") {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(if (loading) "FINDING YOUR FREQUENCY" else "THE SEARCH IS ON", color = Accent, fontSize = 10.sp, letterSpacing = 0.13.em)
                                Spacer(Modifier.height(8.dp))
                                Text("Results for “$query”", style = MaterialTheme.typography.headlineMedium, color = TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                            if (results.isNotEmpty() && !loading) BouncySearchChip("Shuffle", Icons.Default.Shuffle) { onPlayTrack(results.shuffled(), 0) }
                        }
                    }
                    when {
                        loading -> item("loading") { TrackListShimmerSkeleton() }
                        error != null -> item("error") {
                            SearchMessage("We lost the signal.", "Your next favorite can wait a second. Let's try that again.", "Try again") { onSearch(query) }
                        }
                        results.isEmpty() -> item("no-results") {
                            SearchMessage("Nothing on this frequency. Yet.", "Try a different spelling, an artist, or a mood instead.", "Explore some moods") { onQueryChange("") }
                        }
                        else -> {
                            item("top-result") {
                                val top = results.first()
                                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(CardBg).border(1.dp, Hairline, RoundedCornerShape(20.dp)).padding(20.dp),
                                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                                    ArtworkBox(top.thumbnailUrl, 94.dp, 14.dp)
                                    Column(Modifier.weight(1f)) {
                                        Text("THIS MIGHT BE THE ONE", color = Accent, fontSize = 10.sp, letterSpacing = 0.10.em)
                                        Spacer(Modifier.height(8.dp))
                                        Text(top.title, color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(top.artists, color = TextMuted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    BouncySearchChip("Play", Icons.Default.PlayArrow, Accent) { onPlayTrack(results, 0) }
                                }
                            }
                            itemsIndexed(results, key = { index, song -> "result-${song.id}-$index" }) { index, song ->
                                DesktopTrackRow(index + 1, song, song.id == currentTrackId, song.id == currentTrackId && isPlaying) { onPlayTrack(results, index) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchSectionTitle(title: String, label: String) {
    Column {
        Text(label, color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.10.em)
        Spacer(Modifier.height(6.dp))
        Text(title, color = TextPrimary, fontSize = 21.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.025).em)
    }
}

@Composable
private fun BouncySearchChip(label: String, icon: ImageVector, color: Color = CardHoverBg, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.94f else if (hovered) 1.035f else 1f, spring(dampingRatio = 0.55f, stiffness = 450f))
    val bright = color == Accent
    Row(Modifier.graphicsLayer { scaleX = scale; scaleY = scale }.clip(CircleShape).background(color)
        .hoverable(source).pointerHoverIcon(PointerIcon.Hand).clickable(source, indication = null, onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        Icon(icon, null, tint = if (bright) BgCanvas else TextMuted, modifier = Modifier.size(17.dp))
        Text(label, color = if (bright) BgCanvas else TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
private fun SearchMoodCard(mood: SearchMood, modifier: Modifier, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val pressed by source.collectIsPressedAsState()
    val tilt by animateFloatAsState(if (hovered) -9f else 12f, spring(dampingRatio = 0.45f, stiffness = 220f))
    val lift by animateFloatAsState(if (pressed) 3f else if (hovered) -5f else 0f, spring())
    val bg by animateColorAsState(if (hovered) CardHoverBg else CardBg, tween(180))
    Box(modifier.height(158.dp).graphicsLayer { translationY = lift }.clip(RoundedCornerShape(20.dp))
        .background(Brush.linearGradient(listOf(bg, CardBg)))
        .border(1.dp, if (hovered) Accent.copy(alpha = 0.30f) else Hairline, RoundedCornerShape(20.dp))
        .hoverable(source).pointerHoverIcon(PointerIcon.Hand).clickable(source, indication = null, onClick = onClick).padding(18.dp)) {
        Icon(mood.icon, null, tint = mood.color.copy(alpha = 0.8f), modifier = Modifier.align(Alignment.TopEnd).size(42.dp).graphicsLayer { rotationZ = tilt })
        Column(Modifier.align(Alignment.BottomStart)) {
            Text(mood.title, color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
            Spacer(Modifier.height(7.dp))
            Text(mood.detail, color = TextMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun SearchMessage(title: String, detail: String, action: String, onAction: () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(CardBg).padding(36.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.Waves, null, tint = Accent, modifier = Modifier.size(42.dp))
        Spacer(Modifier.height(20.dp))
        Text(title, color = TextPrimary, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(10.dp))
        Text(detail, color = TextMuted, fontSize = 14.sp)
        Spacer(Modifier.height(22.dp))
        BouncySearchChip(action, Icons.AutoMirrored.Filled.ArrowForward, Accent, onAction)
    }
}
