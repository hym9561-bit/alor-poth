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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.IslamicSeedData
import com.example.data.QuranMetadata
import com.example.model.PlayableTrack
import com.example.model.PrayerSchedule
import com.example.model.QariInfo
import com.example.model.SurahInfo
import com.example.ui.components.IslamicBannerImage
import com.example.ui.components.SectionHeader
import com.example.ui.components.SubtleGeometricPatternBackground
import com.example.ui.theme.AmiriArabicFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.IslamicGreenDark
import com.example.ui.theme.IslamicGreenPrimary
import com.example.util.LocalAppLanguage
import com.example.util.tr

@Composable
fun HomeScreen(
    prayerSchedule: PrayerSchedule,
    selectedQari: QariInfo,
    gojolTracks: List<PlayableTrack>,
    wazTracks: List<PlayableTrack>,
    kidsTracks: List<PlayableTrack>,
    videoTracks: List<PlayableTrack>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onPlayTrack: (PlayableTrack, List<PlayableTrack>) -> Unit,
    onOpenVideo: (PlayableTrack) -> Unit,
    onOpenSurah: (SurahInfo) -> Unit,
    onNavigateTab: (Int, Int) -> Unit,
    onOpenProfile: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val dailyQuote = remember {
        val dayIdx = (System.currentTimeMillis() / 86400000L).toInt() % IslamicSeedData.dailyQuotesBn.size
        IslamicSeedData.dailyQuotesBn[dayIdx]
    }
    val popularSurahs = remember {
        QuranMetadata.allSurahs.filter { it.number in QuranMetadata.popularSurahNumbers }
    }
    val filteredResults = remember(searchQuery, gojolTracks, wazTracks, kidsTracks) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else {
            val surahHits = QuranMetadata.allSurahs
                .filter { it.nameBn.lowercase().contains(q) || it.nameEn.lowercase().contains(q) || it.nameAr.contains(q) }
                .take(4)
                .map {
                    PlayableTrack(
                        id = "surah_${it.number}",
                        title = "সূরা ${it.nameBn}",
                        subtitle = "${it.nameAr} • ${it.meaningBn}",
                        artist = selectedQari.nameBn,
                        mediaUrl = selectedQari.buildSurahUrl(it.number),
                        mediaType = "surah",
                        category = "কুরআন"
                    )
                }
            val mediaHits = (gojolTracks + wazTracks + kidsTracks + videoTracks)
                .distinctBy { it.id }
                .filter { it.title.lowercase().contains(q) || it.category.lowercase().contains(q) || it.artist.lowercase().contains(q) }
                .take(6)
            surahHits + mediaHits
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        SubtleGeometricPatternBackground()
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top Branding Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 8.dp, top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        border = BorderStroke(1.dp, ChampagneGold),
                        modifier = Modifier.size(44.dp)
                    ) {
                        IslamicBannerImage(
                            drawableRes = R.drawable.ic_alorpoth_logo_fg,
                            contentDescription = "আলোর পথ লোগো",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = tr(lang, "আলোর পথ", "Alor Poth"),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.CloudDone,
                                        contentDescription = "ক্লাউড সিঙ্কড",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = tr(lang, "ক্লাউড সিঙ্কড", "Synced"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        Text(
                            text = prayerSchedule.hijriDateBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onOpenProfile, modifier = Modifier.testTag("home_profile_btn")) {
                        Icon(
                            Icons.Rounded.Settings,
                            contentDescription = tr(lang, "প্রোফাইল ও সেটিংস", "Profile & Settings"),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(tr(lang, "সূরা, গজল, ওয়াজ, কার্টুন বা দোয়া খুঁজুন...", "Search Surah, Gojol, Waz, Cartoon..."))
                    },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "মুছুন")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("home_search_input")
                )
            }

            // Live Search Results
            if (searchQuery.isNotBlank()) {
                item {
                    SectionHeader(tr(lang, "অনুসন্ধানের ফলাফল (${filteredResults.size})", "Search Results (${filteredResults.size})"))
                }
                if (filteredResults.isEmpty()) {
                    item {
                        Text(
                            text = tr(lang, "কোনো ফলাফল পাওয়া যায়নি", "No matching items found"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else {
                    items(filteredResults, key = { "sr_${it.id}" }) { track ->
                        TrackListCard(
                            track = track,
                            onClick = {
                                if (track.mediaType == "surah") {
                                    val num = track.id.removePrefix("surah_").toIntOrNull()
                                    val s = QuranMetadata.allSurahs.find { it.number == num }
                                    if (s != null) onOpenSurah(s) else onPlayTrack(track, filteredResults)
                                } else {
                                    onPlayTrack(track, filteredResults)
                                }
                            },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            // Hero Mosque Sunrise Banner + Daily Quote + Next Prayer Pill
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onNavigateTab(4, 0) }
                        .testTag("home_hero_banner")
                ) {
                    IslamicBannerImage(
                        drawableRes = R.drawable.img_hero_mosque,
                        contentDescription = "ইসলামিক ব্যানার",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(IslamicGreenDark.copy(alpha = 0.92f), IslamicGreenPrimary.copy(alpha = 0.55f), Color.Transparent)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = ChampagneGoldBright.copy(alpha = 0.92f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = Color(0xFF231800), modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "${prayerSchedule.nextPrayerNameBn} • ${prayerSchedule.nextPrayerTime}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF231800)
                                )
                            }
                        }

                        Column(modifier = Modifier.fillMaxWidth(0.78f)) {
                            Text(
                                text = tr(lang, "আজকের ইসলামিক বাণী", "Quote of the Day"),
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampagneGoldBright
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "“${dailyQuote.first}”",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 3
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "— ${dailyQuote.second}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // 8 Category Quick Icons Grid
            item {
                SectionHeader(tr(lang, "প্রধান বিভাগসমূহ", "Explore Sections"))
                Spacer(Modifier.height(6.dp))
                val cats = listOf(
                    CategoryTileData(tr(lang, "কুরআন", "Quran"), Icons.Rounded.MenuBook, IslamicGreenPrimary, 1, 0),
                    CategoryTileData(tr(lang, "গজল ও নাশিদ", "Gojol"), Icons.Rounded.MusicNote, Color(0xFF1F7A6E), 2, 0),
                    CategoryTileData(tr(lang, "ওয়াজ", "Waz"), Icons.Rounded.RecordVoiceOver, Color(0xFF9C721A), 2, 1),
                    CategoryTileData(tr(lang, "কিডস কার্টুন", "Kids"), Icons.Rounded.ChildCare, Color(0xFF2B7A9E), 2, 2),
                    CategoryTileData(tr(lang, "ভিডিও", "Videos"), Icons.Rounded.OndemandVideo, Color(0xFF0E5A4F), 2, 3),
                    CategoryTileData(tr(lang, "নামাজ শিক্ষা", "Prayer"), Icons.Rounded.Mosque, Color(0xFF0B5C3B), 3, 0),
                    CategoryTileData(tr(lang, "অজু ও দোয়া", "Wudu/Dua"), Icons.Rounded.WaterDrop, Color(0xFF1C6B74), 3, 2),
                    CategoryTileData(tr(lang, "কিবলা ও কুইজ", "Qibla/Quiz"), Icons.Rounded.Explore, Color(0xFF8C6513), 4, 1)
                )
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    cats.chunked(4).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { tile ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onNavigateTab(tile.tab, tile.subTab) }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = tile.tint.copy(alpha = 0.14f),
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(tile.icon, contentDescription = tile.label, tint = tile.tint, modifier = Modifier.size(22.dp))
                                            }
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = tile.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Popular Quran Recitation Carousel
            item {
                SectionHeader(
                    title = tr(lang, "জনপ্রিয় কুরআন তিলাওয়াত", "Popular Quran Recitations"),
                    actionLabel = tr(lang, "সব সূরা", "All 114"),
                    onAction = { onNavigateTab(1, 0) }
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(popularSurahs, key = { "pop_${it.number}" }) { surah ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .width(156.dp)
                                .clickable { onOpenSurah(surah) }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("${surah.number}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            val trk = PlayableTrack(
                                                id = "surah_${surah.number}",
                                                title = "সূরা ${surah.nameBn}",
                                                subtitle = "${surah.nameAr} • ${surah.ayahCount} আয়াত",
                                                artist = selectedQari.nameBn,
                                                mediaUrl = selectedQari.buildSurahUrl(surah.number),
                                                mediaType = "surah",
                                                category = "কুরআন",
                                                arabicTitle = surah.nameAr
                                            )
                                            onPlayTrack(trk, popularSurahs.map {
                                                PlayableTrack("surah_${it.number}", "সূরা ${it.nameBn}", it.nameAr, selectedQari.nameBn, selectedQari.buildSurahUrl(it.number), "surah", arabicTitle = it.nameAr)
                                            })
                                        }
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = "চালু করুন", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                Text(
                                    text = surah.nameAr,
                                    fontFamily = AmiriArabicFontFamily,
                                    fontSize = 22.sp,
                                    color = ChampagneGold,
                                    maxLines = 1
                                )
                                Text(
                                    text = surah.nameBn,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${surah.revelationTypeBn} • ${surah.ayahCount} আয়াত",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Popular Gojol & Nasheed
            item {
                SectionHeader(
                    title = tr(lang, "জনপ্রিয় গজল ও নাশিদ", "Popular Gojol & Nasheed"),
                    actionLabel = tr(lang, "আরও দেখুন", "See All"),
                    onAction = { onNavigateTab(2, 0) }
                )
            }
            items(gojolTracks.take(3), key = { "hg_${it.id}" }) { track ->
                TrackListCard(
                    track = track,
                    onClick = { onPlayTrack(track, gojolTracks) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Popular Waz & Bayan
            item {
                SectionHeader(
                    title = tr(lang, "জনপ্রিয় ইসলামিক ওয়াজ ও বয়ান", "Popular Islamic Waz"),
                    actionLabel = tr(lang, "সবগুলো", "All"),
                    onAction = { onNavigateTab(2, 1) }
                )
            }
            items(wazTracks.take(2), key = { "hw_${it.id}" }) { track ->
                TrackListCard(
                    track = track,
                    onClick = { onOpenVideo(track) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Popular Videos Preview
            if (videoTracks.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = tr(lang, "জনপ্রিয় ইসলামিক ভিডিও", "Popular Videos"),
                        actionLabel = tr(lang, "সব ভিডিও", "See All"),
                        onAction = { onNavigateTab(2, 3) }
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(videoTracks.take(5), key = { "hv_${it.id}" }) { track ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .width(210.dp)
                                    .clickable { onOpenVideo(track) }
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = IslamicGreenPrimary.copy(alpha = 0.12f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(74.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Rounded.OndemandVideo,
                                                contentDescription = track.title,
                                                tint = IslamicGreenPrimary,
                                                modifier = Modifier.size(34.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${track.artist} • ${track.durationText ?: track.category}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Kids Islamic Cartoon Banner
            item {
                SectionHeader(
                    title = tr(lang, "শিশুদের ইসলামিক কার্টুন", "Kids Islamic Zone"),
                    actionLabel = tr(lang, "দেখুন", "Open"),
                    onAction = { onNavigateTab(2, 2) }
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(144.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onNavigateTab(2, 2) }
                ) {
                    IslamicBannerImage(
                        drawableRes = R.drawable.img_kids_islamic,
                        contentDescription = "শিশুদের ইসলামিক কার্টুন",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(Color(0xD90A3A3A), Color.Transparent)))
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(18.dp)
                    ) {
                        Text("ছোটদের মজার ইসলামিক শিক্ষা", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        Text("নবীদের গল্প, নামাজ, অজু ও আদব-কায়দা", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                        Spacer(Modifier.height(8.dp))
                        Surface(shape = RoundedCornerShape(100.dp), color = ChampagneGoldBright) {
                            Text(
                                "শুরু করো",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF1F1600),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Daily Islamic Lesson
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onNavigateTab(3, 3) }
                ) {
                    Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.Top) {
                        Surface(
                            shape = CircleShape,
                            color = ChampagneGold,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = Color.White)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = IslamicSeedData.dailyLessonTitleBn,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = IslamicSeedData.dailyLessonBodyBn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class CategoryTileData(
    val label: String,
    val icon: ImageVector,
    val tint: Color,
    val tab: Int,
    val subTab: Int
)

@Composable
fun TrackListCard(
    track: PlayableTrack,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (track.mediaType in listOf("video", "short")) Icons.Rounded.OndemandVideo else Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${track.artist} • ${track.subtitle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (trailing != null) {
                trailing()
            } else {
                Icon(Icons.Rounded.PlayArrow, contentDescription = "চালু করুন", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            }
        }
    }
}
