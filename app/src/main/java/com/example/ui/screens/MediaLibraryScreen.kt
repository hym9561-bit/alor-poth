package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PlayableTrack
import com.example.model.UserPlaylist
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.IslamicBannerImage
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IslamicGreenDark

@Composable
fun MediaLibraryScreen(
    initialSubTab: Int,
    gojolTracks: List<PlayableTrack>,
    wazTracks: List<PlayableTrack>,
    kidsTracks: List<PlayableTrack>,
    videoTracks: List<PlayableTrack>,
    favoriteIds: Set<String>,
    watchLaterIds: Set<String>,
    playlists: List<UserPlaylist>,
    allTracks: List<PlayableTrack>,
    onPlayAudio: (PlayableTrack, List<PlayableTrack>) -> Unit,
    onOpenVideo: (PlayableTrack) -> Unit,
    onToggleFavorite: (PlayableTrack) -> Unit,
    onToggleWatchLater: (PlayableTrack) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onRemoveFromPlaylist: (playlistId: String, itemId: String) -> Unit
) {
    var selectedTab by remember(initialSubTab) { mutableIntStateOf(initialSubTab.coerceIn(0, 3)) }
    val tabs = listOf("গজল ও নাশিদ", "ওয়াজ ও বয়ান", "শিশুদের কার্টুন", "ভিডিও ও শর্টস")
    var categoryFilter by remember(selectedTab) { mutableStateOf("সব") }
    var search by remember { mutableStateOf("") }
    var showCreatePlaylist by remember { mutableStateOf(false) }
    var openPlaylistId by remember { mutableStateOf<String?>(null) }

    val activeList = when (selectedTab) {
        0 -> gojolTracks
        1 -> wazTracks
        2 -> kidsTracks
        else -> videoTracks
    }

    val categories = remember(activeList) {
        listOf("সব") + activeList.map { it.category }.filter { it.isNotBlank() }.distinct()
    }

    val filtered = remember(activeList, categoryFilter, search) {
        val q = search.trim().lowercase()
        activeList.filter { item ->
            val matchCat = categoryFilter == "সব" || item.category == categoryFilter
            val matchQ = q.isEmpty() || item.title.lowercase().contains(q) || item.artist.lowercase().contains(q) || item.subtitle.lowercase().contains(q)
            matchCat && matchQ
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 115.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Contextual header banner for Kids & Video sections
            if (selectedTab == 2) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(140.dp)
                            .clip(RoundedCornerShape(22.dp))
                    ) {
                        IslamicBannerImage(R.drawable.img_kids_islamic, "শিশুদের ইসলামিক কার্টুন", Modifier.fillMaxSize())
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.horizontalGradient(listOf(Color(0xD6083E3B), Color.Transparent)))
                        )
                        Column(modifier = Modifier.align(Alignment.CenterStart).padding(18.dp)) {
                            Text("শিশুদের ইসলামিক ভুবন", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            Text("নবীদের কাহিনি, সাহাবীদের গল্প, নামাজ ও অজুর শিক্ষা", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("আমার প্লেলিস্ট (${playlists.size})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                        Button(onClick = { showCreatePlaylist = true }) {
                            Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("নতুন প্লেলিস্ট")
                        }
                    }
                }
                if (playlists.isNotEmpty()) {
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(playlists, key = { it.id }) { pl ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier
                                        .width(175.dp)
                                        .clickable { openPlaylistId = pl.id }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(pl.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                            Text("${pl.itemIds.size}টি ট্র্যাক", style = MaterialTheme.typography.bodySmall)
                                        }
                                        IconButton(onClick = { onDeletePlaylist(pl.id) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "মুছুন", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("${tabs[selectedTab]} খুঁজুন...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = categoryFilter == cat,
                            onClick = { categoryFilter = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Search,
                        title = "কোনো কনটেন্ট পাওয়া যায়নি",
                        subtitle = "ভিন্ন ক্যাটাগরি নির্বাচন করুন বা অনুসন্ধানের শব্দ পরিবর্তন করুন।",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                items(filtered, key = { "${selectedTab}_${it.id}" }) { track ->
                    val isFav = track.id in favoriteIds
                    val isWL = track.id in watchLaterIds
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clickable {
                                if (selectedTab == 3) onOpenVideo(track) else onPlayAudio(track, filtered)
                            }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = IslamicGreenDark.copy(alpha = 0.1f),
                                    modifier = Modifier.size(54.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            if (selectedTab == 3) Icons.Rounded.OndemandVideo else Icons.Rounded.Headphones,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(track.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), maxLines = 2)
                                    Text("${track.artist} • ${track.category}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                                }
                                IconButton(onClick = { onToggleFavorite(track) }) {
                                    Icon(
                                        if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "ফেভারিট",
                                        tint = if (isFav) Color(0xFFB3261E) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (!track.description.isNullOrBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(track.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(100.dp),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.clickable { onPlayAudio(track, filtered) }
                                    ) {
                                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("অডিও", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                        }
                                    }
                                    if (selectedTab in listOf(1, 2, 3)) {
                                        Surface(
                                            shape = RoundedCornerShape(100.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            modifier = Modifier.clickable { onOpenVideo(track) }
                                        ) {
                                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Rounded.OndemandVideo, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("ভিডিও", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                            }
                                        }
                                    }
                                }
                                if (selectedTab == 3) {
                                    IconButton(onClick = { onToggleWatchLater(track) }) {
                                        Icon(
                                            if (isWL) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                            contentDescription = "Watch Later",
                                            tint = if (isWL) ChampagneGold else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else {
                                    track.durationText?.let { dur ->
                                        Text(dur, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreatePlaylist) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreatePlaylist = false },
            title = { Text("নতুন প্লেলিস্ট তৈরি করুন") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("প্লেলিস্টের নাম (যেমন: সকালের গজল)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (name.isNotBlank()) {
                            onCreatePlaylist(name.trim())
                            showCreatePlaylist = false
                        }
                    }
                ) { Text("তৈরি করুন") }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylist = false }) { Text("বাতিল") }
            }
        )
    }

    openPlaylistId?.let { plId ->
        val pl = playlists.find { it.id == plId }
        if (pl != null) {
            val tracksInPlaylist = remember(pl.itemIds, allTracks) {
                pl.itemIds.mapNotNull { id -> allTracks.find { it.id == id } }
            }
            AlertDialog(
                onDismissRequest = { openPlaylistId = null },
                title = { Text(pl.name) },
                text = {
                    if (tracksInPlaylist.isEmpty()) {
                        Text(
                            "এই প্লেলিস্টে এখনো কোনো ট্র্যাক যুক্ত করা হয়নি। অডিও প্লেয়ার বা সূরা পেজ থেকে ট্র্যাক যুক্ত করুন।",
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            tracksInPlaylist.forEach { trk ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onPlayAudio(trk, tracksInPlaylist)
                                            openPlaylistId = null
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(trk.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                            Text(trk.artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                        }
                                        IconButton(onClick = { onRemoveFromPlaylist(pl.id, trk.id) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "সরান", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    if (tracksInPlaylist.isNotEmpty()) {
                        Button(onClick = {
                            onPlayAudio(tracksInPlaylist.first(), tracksInPlaylist)
                            openPlaylistId = null
                        }) { Text("সব চালু করুন") }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { openPlaylistId = null }) { Text("বন্ধ করুন") }
                }
            )
        } else {
            openPlaylistId = null
        }
    }
}
