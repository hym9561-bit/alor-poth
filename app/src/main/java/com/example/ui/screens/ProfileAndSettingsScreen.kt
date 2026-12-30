package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.FavoriteItem
import com.example.model.HistoryEntry
import com.example.model.OfflineDownloadInfo
import com.example.model.UserPlaylist
import com.example.model.UserProfile
import com.example.model.WatchLaterItem
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IslamicGreenPrimary

@Composable
fun ProfileAndSettingsScreen(
    userProfile: UserProfile?,
    userEmail: String,
    isAdmin: Boolean,
    currentLanguage: String,
    currentThemeMode: String,
    azanAlertsEnabled: Boolean,
    favorites: List<FavoriteItem>,
    watchLater: List<WatchLaterItem>,
    history: List<HistoryEntry>,
    playlists: List<UserPlaylist>,
    downloads: List<OfflineDownloadInfo>,
    onBack: () -> Unit,
    onLanguageChange: (String) -> Unit,
    onThemeChange: (String) -> Unit,
    onAzanToggle: (Boolean) -> Unit,
    onDeleteDownload: (String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onPlayDownload: (OfflineDownloadInfo) -> Unit,
    onOpenFavorite: (FavoriteItem) -> Unit,
    onOpenWatchLater: (WatchLaterItem) -> Unit,
    onOpenHistory: (HistoryEntry) -> Unit,
    onOpenPlaylist: (UserPlaylist) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSignOut: () -> Unit
) {
    BackHandler { onBack() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 115.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "ফিরে যান")
                }
                Text("প্রোফাইল ও সেটিংস", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = IslamicGreenPrimary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = CircleShape, color = ChampagneGold.copy(alpha = 0.25f), modifier = Modifier.size(60.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(34.dp))
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(userProfile?.displayName ?: "সম্মানিত ব্যবহারকারী", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        Text(userEmail, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                        Text("কুইজ পয়েন্ট: ${userProfile?.quizPoints ?: 0L} • খেলা হয়েছে: ${userProfile?.quizPlayed ?: 0L}", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                    }
                }
            }
        }

        // Admin Panel Entry
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(1.dp, ChampagneGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenAdminPanel)
                    .testTag("open_admin_panel_btn")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = IslamicGreenPrimary, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("অ্যাডমিন প্যানেল (ড্যাশবোর্ড)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text(
                            if (isAdmin) "সূরা, গজল, ওয়াজ, কার্টুন, দোয়া ও হাদিস ম্যানেজ করুন"
                            else "কনটেন্ট ম্যানেজমেন্ট ও স্ট্যাটাস দেখুন",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        // Settings
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text("ভাষা / Language", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = currentLanguage == "bn", onClick = { onLanguageChange("bn") }, label = { Text("বাংলা") })
                        FilterChip(selected = currentLanguage == "en", onClick = { onLanguageChange("en") }, label = { Text("English") })
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text("থিম মোড", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = currentThemeMode == "light", onClick = { onThemeChange("light") }, label = { Text("Light") })
                        FilterChip(selected = currentThemeMode == "dark", onClick = { onThemeChange("dark") }, label = { Text("Dark") })
                        FilterChip(selected = currentThemeMode == "system", onClick = { onThemeChange("system") }, label = { Text("System") })
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("আজান নোটিফিকেশন", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                        Switch(checked = azanAlertsEnabled, onCheckedChange = onAzanToggle)
                    }
                }
            }
        }

        // Quick Stats
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatChipCard(Icons.Rounded.Favorite, "ফেভারিট", "${favorites.size}", Modifier.weight(1f))
                StatChipCard(Icons.Rounded.DownloadDone, "ডাউনলোড", "${downloads.size}", Modifier.weight(1f))
                StatChipCard(Icons.Rounded.Bookmark, "Watch Later", "${watchLater.size}", Modifier.weight(1f))
            }
        }

        if (downloads.isNotEmpty()) {
            item { SectionHeader("ডাউনলোড করা অডিও (${downloads.size})") }
            items(downloads, key = { "dl_${it.id}" }) { dl ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPlayDownload(dl) }
                ) {
                    Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "চালু করুন", tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dl.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                            Text("${dl.subtitle} • ${dl.sizeBytes / 1024} KB", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDeleteDownload(dl.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "মুছুন")
                        }
                    }
                }
            }
        }

        if (favorites.isNotEmpty()) {
            item { SectionHeader("পছন্দের তালিকা (${favorites.size})") }
            items(favorites.take(8), key = { "fv_${it.id}" }) { fav ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenFavorite(fav) }
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color(0xFFB3261E), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(fav.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                            Text(fav.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "খুলুন", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        if (watchLater.isNotEmpty()) {
            item { SectionHeader("পরে দেখুন (${watchLater.size})") }
            items(watchLater.take(8), key = { "wl_${it.id}" }) { wl ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenWatchLater(wl) }
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(wl.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                            Text(wl.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "চালু করুন", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        if (playlists.isNotEmpty()) {
            item { SectionHeader("ফেভারিট প্লেলিস্ট (${playlists.size})") }
            items(playlists, key = { "pp_${it.id}" }) { pl ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenPlaylist(pl) }
                ) {
                    Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pl.name, style = MaterialTheme.typography.titleSmall)
                            Text("${pl.itemIds.size}টি ট্র্যাক", style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { onDeletePlaylist(pl.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "মুছুন")
                        }
                    }
                }
            }
        }

        if (history.isNotEmpty()) {
            item { SectionHeader("সাম্প্রতিক হিস্টোরি (${history.size})") }
            items(history.take(6), key = { "hs_${it.id}" }) { h ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenHistory(h) }
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(h.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                            Text(h.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "চালু করুন", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = onSignOut,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sign_out_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("লগআউট করুন")
            }
        }
    }
}

@Composable
private fun StatChipCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
