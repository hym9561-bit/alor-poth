package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.QuranMetadata
import com.example.model.AyahDisplay
import com.example.model.PlayableTrack
import com.example.model.QariInfo
import com.example.model.SurahInfo
import com.example.model.UiState
import com.example.model.UserPlaylist
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.IslamicBannerImage
import com.example.ui.theme.AmiriArabicFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IslamicGreenDark
import com.example.ui.theme.IslamicGreenPrimary

@Composable
fun QuranScreen(
    selectedQari: QariInfo,
    selectedSurah: SurahInfo?,
    surahAyahsState: UiState<List<AyahDisplay>>,
    favoriteIds: Set<String>,
    downloadedIds: Set<String>,
    downloadingIds: Set<String>,
    customQuranTracks: List<PlayableTrack>,
    playlists: List<UserPlaylist>,
    onSelectQari: (QariInfo) -> Unit,
    onOpenSurah: (SurahInfo) -> Unit,
    onCloseSurah: () -> Unit,
    onPlaySurah: (SurahInfo) -> Unit,
    onPlayCustomTrack: (PlayableTrack, List<PlayableTrack>) -> Unit,
    onToggleFavorite: (SurahInfo) -> Unit,
    onDownloadSurah: (SurahInfo) -> Unit,
    onAddToPlaylist: (playlistId: String, itemId: String) -> Unit,
    onCreatePlaylist: (String) -> Unit
) {
    if (selectedSurah != null) {
        BackHandler { onCloseSurah() }
        SurahDetailReader(
            surah = selectedSurah,
            selectedQari = selectedQari,
            ayahsState = surahAyahsState,
            isFavorite = "surah_${selectedSurah.number}" in favoriteIds,
            isDownloaded = "surah_${selectedSurah.number}" in downloadedIds,
            isDownloading = "surah_${selectedSurah.number}" in downloadingIds,
            playlists = playlists,
            onBack = onCloseSurah,
            onRetry = { onOpenSurah(selectedSurah) },
            onSelectQari = onSelectQari,
            onPlay = { onPlaySurah(selectedSurah) },
            onToggleFavorite = { onToggleFavorite(selectedSurah) },
            onDownload = { onDownloadSurah(selectedSurah) },
            onAddToPlaylist = { plId -> onAddToPlaylist(plId, "surah_${selectedSurah.number}") },
            onCreatePlaylist = onCreatePlaylist
        )
        return
    }

    var search by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf("সব") }
    val filtered = remember(search, filterType) {
        val q = search.trim().lowercase()
        QuranMetadata.allSurahs.filter { s ->
            val matchType = when (filterType) {
                "মাক্কী" -> s.revelationTypeBn == "মাক্কী"
                "মাদানী" -> s.revelationTypeBn == "মাদানী"
                else -> true
            }
            val matchQuery = q.isEmpty() ||
                s.nameBn.lowercase().contains(q) ||
                s.nameEn.lowercase().contains(q) ||
                s.nameAr.contains(q) ||
                s.number.toString() == q
            matchType && matchQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .height(140.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                IslamicBannerImage(
                    drawableRes = R.drawable.img_quran_banner,
                    contentDescription = "পবিত্র কুরআন তিলাওয়াত",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.horizontalGradient(listOf(IslamicGreenDark.copy(alpha = 0.9f), IslamicGreenPrimary.copy(alpha = 0.45f))))
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(18.dp)
                ) {
                    Text("الْقُرْآنُ الْكَرِيمُ", fontFamily = AmiriArabicFontFamily, fontSize = 26.sp, color = ChampagneGold)
                    Text("পবিত্র কুরআন (১১৪টি সূরা)", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    Text("তিলাওয়াত, বাংলা উচ্চারণ, অনুবাদ ও অফলাইন ডাউনলোড", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.88f))
                }
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("সূরার নাম বা নম্বর খুঁজুন (যেমন: ইয়াসিন, 36)...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("quran_search_input")
            )
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listOf("সব", "মাক্কী", "মাদানী")) { type ->
                    FilterChip(
                        selected = filterType == type,
                        onClick = { filterType = type },
                        label = { Text(type) }
                    )
                }
            }
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("ক্বারি নির্বাচন:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(QuranMetadata.qaris, key = { it.id }) { qari ->
                        FilterChip(
                            selected = selectedQari.id == qari.id,
                            onClick = { onSelectQari(qari) },
                            label = { Text(qari.nameBn, maxLines = 1) }
                        )
                    }
                }
            }
        }

        if (customQuranTracks.isNotEmpty() && search.isBlank()) {
            item {
                Text(
                    text = "বিশেষ তিলাওয়াত (ক্লাউড কালেকশন)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = ChampagneGold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )
            }
            items(customQuranTracks, key = { "cq_${it.id}" }) { trk ->
                TrackListCard(
                    track = trk,
                    onClick = { onPlayCustomTrack(trk, customQuranTracks) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        items(filtered, key = { "s_${it.number}" }) { surah ->
            val trackId = "surah_${surah.number}"
            val isFav = trackId in favoriteIds
            val isDown = trackId in downloadedIds
            val isDowning = trackId in downloadingIds

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { onOpenSurah(surah) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                "${surah.number}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "সূরা ${surah.nameBn}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${surah.meaningBn} • ${surah.ayahCount} আয়াত • ${surah.revelationTypeBn}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = surah.nameAr,
                        fontFamily = AmiriArabicFontFamily,
                        fontSize = 20.sp,
                        color = ChampagneGold,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    IconButton(onClick = { onToggleFavorite(surah) }) {
                        Icon(
                            if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "ফেভারিট",
                            tint = if (isFav) Color(0xFFB3261E) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = { onPlaySurah(surah) }) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "চালু করুন", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(
                        enabled = !isDown && !isDowning,
                        onClick = { onDownloadSurah(surah) }
                    ) {
                        when {
                            isDowning -> CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            isDown -> Icon(Icons.Rounded.CheckCircle, contentDescription = "ডাউনলোডকৃত", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            else -> Icon(Icons.Rounded.Download, contentDescription = "ডাউনলোড", modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahDetailReader(
    surah: SurahInfo,
    selectedQari: QariInfo,
    ayahsState: UiState<List<AyahDisplay>>,
    isFavorite: Boolean,
    isDownloaded: Boolean,
    isDownloading: Boolean,
    playlists: List<UserPlaylist>,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onSelectQari: (QariInfo) -> Unit,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDownload: () -> Unit,
    onAddToPlaylist: (String) -> Unit,
    onCreatePlaylist: (String) -> Unit
) {
    val context = LocalContext.current
    var showPlaylistDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 115.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = IslamicGreenPrimary,
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "ফিরে যান", tint = Color.White)
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = {
                            val shareText = "সূরা ${surah.nameBn} (${surah.nameAr}) — ${surah.meaningBn}\nক্বারি: ${selectedQari.nameBn}\n${selectedQari.buildSurahUrl(surah.number)}"
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "সূরা শেয়ার করুন"))
                        }) {
                            Icon(Icons.Rounded.Share, contentDescription = "শেয়ার করুন", tint = Color.White)
                        }
                        IconButton(onClick = { showPlaylistDialog = true }) {
                            Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = "প্লেলিস্টে যুক্ত করুন", tint = Color.White)
                        }
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "ফেভারিট",
                                tint = if (isFavorite) Color(0xFFFFB4AB) else Color.White
                            )
                        }
                        IconButton(enabled = !isDownloaded && !isDownloading, onClick = onDownload) {
                            when {
                                isDownloading -> CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                                isDownloaded -> Icon(Icons.Rounded.CheckCircle, contentDescription = "ডাউনলোড সম্পন্ন", tint = ChampagneGold)
                                else -> Icon(Icons.Rounded.Download, contentDescription = "ডাউনলোড", tint = Color.White)
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(surah.nameAr, fontFamily = AmiriArabicFontFamily, fontSize = 34.sp, color = ChampagneGold)
                        Text("সূরা ${surah.nameBn} (${surah.nameEn})", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        Text("${surah.meaningBn} • ${surah.revelationTypeBn} • ${surah.ayahCount} আয়াত", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = ChampagneGold,
                            modifier = Modifier
                                .clickable(onClick = onPlay)
                                .testTag("surah_detail_play_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF1F1600))
                                Spacer(Modifier.width(6.dp))
                                Text("তিলাওয়াত শুনুন", style = MaterialTheme.typography.labelLarge, color = Color(0xFF1F1600))
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(QuranMetadata.qaris, key = { it.id }) { qari ->
                            FilterChip(
                                selected = selectedQari.id == qari.id,
                                onClick = { onSelectQari(qari) },
                                label = { Text(qari.nameBn, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        }

        when (ayahsState) {
            is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(10.dp))
                            Text("আয়াত, বাংলা উচ্চারণ ও অনুবাদ লোড হচ্ছে...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        EmptyStateCard(
                            icon = Icons.Rounded.Search,
                            title = "আয়াত লোড করা যায়নি",
                            subtitle = ayahsState.message
                        )
                        TextButton(onClick = onRetry) { Text("আবার চেষ্টা করুন") }
                    }
                }
            }
            is UiState.Success -> {
                items(ayahsState.data, key = { "ay_${surah.number}_${it.numberInSurah}" }) { ayah ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("${ayah.numberInSurah}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = ayah.arabic,
                                fontFamily = AmiriArabicFontFamily,
                                fontSize = 24.sp,
                                lineHeight = 42.sp,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (ayah.transliteration.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "উচ্চারণ: ${ayah.transliteration}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ChampagneGold
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = ayah.translationBn,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPlaylistDialog) {
        var newName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPlaylistDialog = false },
            title = { Text("প্লেলিস্টে যুক্ত করুন") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (playlists.isEmpty()) {
                        Text("এখনো কোনো প্লেলিস্ট তৈরি করা হয়নি।", style = MaterialTheme.typography.bodySmall)
                    } else {
                        playlists.forEach { pl ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clickable {
                                        onAddToPlaylist(pl.id)
                                        showPlaylistDialog = false
                                    }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                ) {
                                    Text(pl.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                    Text("${pl.itemIds.size}টি", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("নতুন প্লেলিস্টের নাম") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onCreatePlaylist(newName.trim())
                            newName = ""
                        }
                    }
                ) { Text("তৈরি করুন") }
            },
            dismissButton = {
                TextButton(onClick = { showPlaylistDialog = false }) { Text("বন্ধ করুন") }
            }
        )
    }
}
