package com.mochyy.mochymusic.shared.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.shared.model.*

internal data class TrackActions(
    val likedIds: Set<String> = emptySet(),
    val onLike: (TrackItem) -> Unit = {},
    val onEnqueue: (TrackItem, Boolean) -> Unit = { _, _ -> },
)
internal val LocalTrackActions = staticCompositionLocalOf { TrackActions() }

@Composable
internal fun LikeButton(track: TrackItem) {
    val actions = LocalTrackActions.current
    val liked = track.id in actions.likedIds
    val scale by animateFloatAsState(if (liked) 1.12f else 1f, spring(dampingRatio = 0.5f))
    IconButton(onClick = { actions.onLike(track) }, modifier = Modifier.size(36.dp)) {
        Icon(if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            if (liked) "Unlike ${track.title}" else "Like ${track.title}",
            tint = if (liked) Accent else TextMuted,
            modifier = Modifier.size(18.dp).graphicsLayer { scaleX = scale; scaleY = scale })
    }
}

@Composable
internal fun TrackMenu(track: TrackItem) {
    val actions = LocalTrackActions.current
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Default.MoreHoriz, "Options for ${track.title}", tint = TextMuted, modifier = Modifier.size(19.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(text = { Text("Play next") }, onClick = { actions.onEnqueue(track, true); open = false }, leadingIcon = { Icon(Icons.Default.SkipNext, null) })
            DropdownMenuItem(text = { Text("Add to queue") }, onClick = { actions.onEnqueue(track, false); open = false }, leadingIcon = { Icon(Icons.Default.Add, null) })
            DropdownMenuItem(text = { Text(if (track.id in actions.likedIds) "Remove from liked songs" else "Save to liked songs") }, onClick = { actions.onLike(track); open = false }, leadingIcon = { Icon(Icons.Default.FavoriteBorder, null) })
        }
    }
}

@Composable
internal fun DesktopLazyColumn(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: LazyListScope.() -> Unit,
) {
    Box(modifier) {
        LazyColumn(Modifier.fillMaxSize(), state = state, contentPadding = contentPadding,
            verticalArrangement = verticalArrangement, content = content)
        VerticalScrollbar(rememberScrollbarAdapter(state), modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().padding(vertical = 8.dp).width(6.dp))
    }
}

@Composable
internal fun PageHeading(kicker: String, title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
        Text(kicker, color = Accent, fontSize = 10.sp, letterSpacing = 0.14.em, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(title, color = TextPrimary, style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Text(subtitle, color = TextMuted, fontSize = 13.sp, lineHeight = 20.sp)
    }
}

@Composable
internal fun ActionPill(label: String, icon: ImageVector, enabled: Boolean = true, onClick: () -> Unit) {
    Row(Modifier.clip(CircleShape).background(if (enabled) Accent else CardHoverBg)
        .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
        .clickable(enabled = enabled, onClick = onClick).padding(horizontal = 18.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, null, tint = if (enabled) BgCanvas else TextMuted, modifier = Modifier.size(18.dp))
        Text(label, color = if (enabled) BgCanvas else TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun LibraryView(
    liked: List<TrackItem>, recent: List<TrackItem>, currentTrackId: String?, isPlaying: Boolean,
    onPlay: (List<TrackItem>, Int) -> Unit, onDiscover: () -> Unit,
) {
    var tab by remember { mutableStateOf("Liked songs") }
    var filter by remember { mutableStateOf("") }
    val tracks = if (tab == "Liked songs") liked else recent
    val visible = remember(tracks, filter) { tracks.filter { "${it.title} ${it.artists}".contains(filter, ignoreCase = true) } }
    DesktopLazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { PageHeading("YOUR OWN LITTLE WORLD", "Your library", "The songs you love. The ones you always come back to.") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LibraryShelf("Liked songs", "${liked.size} saved favorites", Icons.Default.Favorite, Color(0xFF383838), tab == "Liked songs", Modifier.weight(1f)) { tab = "Liked songs" }
                LibraryShelf("Recently played", "${recent.size} songs in your history", Icons.Default.History, Color(0xFF333333), tab == "Recently played", Modifier.weight(1f)) { tab = "Recently played" }
            }
        }
        item {
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                AnimatedContent(tab) { Text(it, color = TextPrimary, style = MaterialTheme.typography.headlineSmall) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActionPill("Play all", Icons.Default.PlayArrow, visible.isNotEmpty()) { onPlay(visible, 0) }
                    IconButton(onClick = { onPlay(visible.shuffled(), 0) }, enabled = visible.isNotEmpty()) {
                        Icon(Icons.Default.Shuffle, "Shuffle library", tint = if (visible.isEmpty()) TextMuted else Accent)
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(CardBg).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Search, null, tint = TextMuted, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f)) {
                    if (filter.isEmpty()) Text("Filter your library", color = TextMuted, fontSize = 13.sp)
                    BasicTextField(filter, { filter = it }, singleLine = true, textStyle = TextStyle(color = TextPrimary, fontSize = 13.sp), cursorBrush = SolidColor(Accent), modifier = Modifier.fillMaxWidth())
                }
                if (filter.isNotEmpty()) IconButton({ filter = "" }, Modifier.size(24.dp)) { Icon(Icons.Default.Close, "Clear library filter", tint = TextMuted) }
            }
        }
        if (visible.isEmpty()) item {
            Column(Modifier.fillMaxWidth().padding(vertical = 36.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(if (tab == "Liked songs") Icons.Default.FavoriteBorder else Icons.Default.History, null, tint = Accent, modifier = Modifier.size(40.dp))
                Spacer(Modifier.height(16.dp))
                Text(if (filter.isNotBlank()) "No matches in your library" else if (tab == "Liked songs") "Keep the songs that stay with you" else "Your story starts with a song", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text(if (filter.isNotBlank()) "Try another title or artist." else "Tap a heart to save a song, or find something new to play.", color = TextMuted, fontSize = 13.sp)
                Spacer(Modifier.height(20.dp))
                ActionPill("Discover music", Icons.Default.Explore, onClick = onDiscover)
            }
        }
        itemsIndexed(visible, key = { _, track -> track.id }) { index, track ->
            DesktopTrackRow(index + 1, track, track.id == currentTrackId, track.id == currentTrackId && isPlaying) { onPlay(visible, index) }
        }
    }
}

@Composable
private fun LibraryShelf(title: String, subtitle: String, icon: ImageVector, color: Color, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val scale by animateFloatAsState(if (hovered) 1.015f else 1f, spring())
    Column(modifier.graphicsLayer { scaleX = scale; scaleY = scale }.clip(RoundedCornerShape(20.dp))
        .background(Brush.linearGradient(listOf(color, CardBg))).border(1.dp, if (selected) Accent.copy(alpha = 0.6f) else Hairline, RoundedCornerShape(20.dp))
        .hoverable(source).pointerHoverIcon(PointerIcon.Hand).clickable(onClick = onClick).padding(24.dp)) {
        Icon(icon, null, tint = Accent, modifier = Modifier.size(30.dp))
        Spacer(Modifier.height(26.dp))
        Text(title, color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(7.dp))
        Text(subtitle, color = TextMuted, fontSize = 12.sp)
    }
}

private data class DiscoveryMood(val title: String, val subtitle: String, val query: String, val color: Color, val icon: ImageVector)
private val DiscoveryMoods = listOf(
    DiscoveryMood("Deep focus", "Make room for your thoughts", "instrumental focus", Color(0xFF3B3B3B), Icons.Default.Headphones),
    DiscoveryMood("After hours", "For the long way home", "late night chill", Color(0xFF343434), Icons.Default.NightsStay),
    DiscoveryMood("Feel good", "A brighter kind of day", "feel good indie pop", Color(0xFF3F3F3F), Icons.Default.WbSunny),
    DiscoveryMood("Turn it up", "Find your next gear", "workout energy", Color(0xFF363636), Icons.Default.Bolt),
    DiscoveryMood("Slow mornings", "Ease into everything", "acoustic morning", Color(0xFF3B3B3B), Icons.Default.Coffee),
    DiscoveryMood("New favorites", "A little outside your usual", "new indie music", Color(0xFF333333), Icons.Default.AutoAwesome),
)

@Composable
internal fun DiscoverView(onSearch: (String) -> Unit) {
    DesktopLazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(28.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { PageHeading("FOLLOW YOUR CURIOSITY", "A sound for every side of you.", "Pick a mood. Find a new favorite. Let the next song surprise you.") }
        items(DiscoveryMoods.chunked(2)) { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                pair.forEach { mood ->
                    val interaction = remember { MutableInteractionSource() }
                    val hovered by interaction.collectIsHoveredAsState()
                    val shade by animateColorAsState(if (hovered) mood.color else mood.color.copy(alpha = 0.7f))
                    Box(Modifier.weight(1f).height(176.dp).clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(shade, CardBg)))
                        .border(1.dp, Hairline, RoundedCornerShape(20.dp)).hoverable(interaction)
                        .pointerHoverIcon(PointerIcon.Hand).clickable { onSearch(mood.query) }.padding(22.dp)) {
                        Icon(mood.icon, null, tint = Color.White.copy(alpha = 0.10f), modifier = Modifier.align(Alignment.TopEnd).size(104.dp).graphicsLayer { rotationZ = -14f })
                        Column(Modifier.align(Alignment.BottomStart)) {
                            Text(mood.title, color = TextPrimary, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text(mood.subtitle, color = TextPrimary.copy(alpha = 0.7f), fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        item {
            Text("Genres to get lost in", color = TextPrimary, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 12.dp))
            Spacer(Modifier.height(14.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(listOf("Indie", "Electronic", "Jazz", "Classical", "R&B", "Hindi", "Lo-Fi")) { genre ->
                    Row(Modifier.clip(CircleShape).background(CardHoverBg).clickable { onSearch("$genre music") }.padding(horizontal = 20.dp, vertical = 12.dp)) {
                        Text(genre, color = TextPrimary, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
internal fun StorageView(info: CacheInfo, clearing: Boolean, onClear: () -> Unit) {
    val used by animateFloatAsState((info.bytes.toFloat() / info.limitBytes.coerceAtLeast(1)).coerceIn(0f, 1f), spring())
    DesktopLazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(28.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        item { PageHeading("LESS WAITING. MORE LISTENING.", "Storage & experience", "A faster return to the music you love, with storage you can control.") }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(Color(0xFF303030), CardBg))).padding(28.dp)) {
                Icon(Icons.Default.Storage, null, tint = Accent, modifier = Modifier.size(32.dp))
                Spacer(Modifier.height(20.dp))
                Text(formatBytes(info.bytes), color = TextPrimary, fontSize = 38.sp, fontWeight = FontWeight.Bold)
                Text("of ${formatBytes(info.limitBytes)} browsing cache · ${info.entries} saved items", color = TextMuted, fontSize = 13.sp)
                Spacer(Modifier.height(24.dp))
                Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.09f))) {
                    Box(Modifier.fillMaxWidth(used).fillMaxHeight().background(Accent))
                }
                Spacer(Modifier.height(24.dp))
                ActionPill(if (clearing) "Clearing…" else "Clear browsing cache", Icons.Default.DeleteOutline, !clearing && info.entries > 0, onClear)
            }
        }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(CardBg).padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                StorageDetail(Icons.Default.FlashOn, "Ready when you come back", "Home recommendations, searches, collections and lyrics are saved locally. Older entries refresh automatically.")
                HorizontalDivider(color = Hairline)
                StorageDetail(Icons.Default.CloudOff, "Keep browsing when the connection drops", "Previously saved browsing results can still open. Playing music needs an internet connection; this cache does not download audio.")
                HorizontalDivider(color = Hairline)
                StorageDetail(Icons.Default.FavoriteBorder, "Your library stays yours", "Clearing the browsing cache keeps your liked songs and listening history.")
            }
        }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(CardBg).padding(24.dp)) {
                Text("Made for your keyboard", color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                Text("Ctrl / ⌘ F     Search music\nEscape          Close lyrics or immersive player", color = TextMuted, fontSize = 13.sp, lineHeight = 26.sp)
            }
        }
    }
}

@Composable
private fun StorageDetail(icon: ImageVector, title: String, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Icon(icon, null, tint = Accent, modifier = Modifier.size(23.dp))
        Column {
            Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(7.dp))
            Text(text, color = TextMuted, fontSize = 13.sp, lineHeight = 21.sp)
        }
    }
}

internal fun formatBytes(bytes: Long): String = when {
    bytes >= 1024 * 1024 -> "%.1f MB".format(bytes / (1024.0 * 1024.0))
    bytes >= 1024 -> "%.0f KB".format(bytes / 1024.0)
    else -> "$bytes B"
}
