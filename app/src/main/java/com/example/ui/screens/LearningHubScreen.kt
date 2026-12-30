package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IslamicLearningSeed
import com.example.model.DuaCatalogItem
import com.example.model.HadithCatalogItem
import com.example.model.IslamicBookChapter
import com.example.model.LearningStep
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmiriArabicFontFamily
import com.example.ui.theme.ChampagneGold

@Composable
fun LearningHubScreen(
    initialSubTab: Int,
    duas: List<DuaCatalogItem>,
    hadiths: List<HadithCatalogItem>,
    books: List<IslamicBookChapter>,
    favoriteIds: Set<String>,
    onToggleFavoriteItem: (id: String, type: String, title: String, subtitle: String) -> Unit,
    onPlaySurahFatiha: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember(initialSubTab) { mutableIntStateOf(initialSubTab.coerceIn(0, 3)) }
    val tabs = listOf("নামাজ শিক্ষা", "অজু ও গোসল", "দোয়া ও আমল", "হাদিস ও বই")
    var duaCategory by remember { mutableStateOf("সব") }
    var hadithBook by remember { mutableStateOf("সব") }
    var openBook by remember { mutableStateOf<IslamicBookChapter?>(null) }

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
            contentPadding = PaddingValues(top = 14.dp, bottom = 115.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    item { SectionHeader("পাঁচ ওয়াক্ত নামাজের নিয়ম ও রাকাত") }
                    items(IslamicLearningSeed.fiveWaqtSummary, key = { it.id }) { step ->
                        LearningStepCard(step)
                    }
                    item { SectionHeader("ধারাবাহিক নামাজ শিক্ষা (১০ ধাপ)") }
                    items(IslamicLearningSeed.prayerSteps, key = { it.id }) { step ->
                        LearningStepCard(
                            step = step,
                            onActionClick = if (step.id == "p_4") onPlaySurahFatiha else null,
                            actionLabel = if (step.id == "p_4") "সূরা ফাতিহা শুনুন" else null
                        )
                    }
                    item { SectionHeader("ফরজ, ওয়াজিব ও সাধারণ ভুল-ত্রুটি") }
                    items(IslamicLearningSeed.prayerRulesAndMistakes, key = { it.id }) { step ->
                        LearningStepCard(step)
                    }
                }
                1 -> {
                    item { SectionHeader("অজু, ফরজ গোসল ও তায়াম্মুম শিক্ষা") }
                    items(IslamicLearningSeed.wuduSteps, key = { it.id }) { step ->
                        LearningStepCard(step)
                    }
                }
                2 -> {
                    val cats = listOf("সব") + duas.map { it.category }.distinct()
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(cats) { cat ->
                                FilterChip(
                                    selected = duaCategory == cat,
                                    onClick = { duaCategory = cat },
                                    label = { Text(cat) }
                                )
                            }
                        }
                    }
                    val filteredDuas = if (duaCategory == "সব") duas else duas.filter { it.category == duaCategory }
                    items(filteredDuas, key = { "d_${it.id}_${it.title}" }) { dua ->
                        val favId = "dua_${dua.id}"
                        val isFav = favId in favoriteIds
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(dua.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                        Text("${dua.category} • ${dua.reference}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                                    }
                                    IconButton(onClick = {
                                        val shareText = "${dua.title}\n\n${dua.arabicText}\nউচ্চারণ: ${dua.pronunciationBn}\nঅর্থ: ${dua.meaningBn}\nসূত্র: ${dua.reference}"
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "দোয়া শেয়ার করুন"))
                                    }) {
                                        Icon(Icons.Rounded.Share, contentDescription = "শেয়ার করুন", modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText(dua.title, "${dua.arabicText}\n${dua.pronunciationBn}\n${dua.meaningBn}"))
                                        onShowMessage("দোয়া কপি হয়েছে")
                                    }) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "কপি করুন", modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { onToggleFavoriteItem(favId, "dua", dua.title, dua.reference) }) {
                                        Icon(
                                            if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = "ফেভারিট",
                                            tint = if (isFav) Color(0xFFB3261E) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = dua.arabicText,
                                    fontFamily = AmiriArabicFontFamily,
                                    fontSize = 23.sp,
                                    lineHeight = 38.sp,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(8.dp))
                                Text("উচ্চারণ: ${dua.pronunciationBn}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(4.dp))
                                Text("অর্থ: ${dua.meaningBn}", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                3 -> {
                    item {
                        SectionHeader("ইসলামিক বই পাঠাগার")
                        Spacer(Modifier.height(6.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(books, key = { it.id }) { book ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .width(230.dp)
                                        .clickable { openBook = book }
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = ChampagneGold)
                                        Spacer(Modifier.height(6.dp))
                                        Text(book.bookTitleBn, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), maxLines = 2)
                                        Text(book.authorBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f))
                                    }
                                }
                            }
                        }
                    }
                    val books = listOf("সব") + hadiths.map { it.bookName }.distinct()
                    item {
                        SectionHeader("নির্ভরযোগ্য হাদিস সমূহ")
                        Spacer(Modifier.height(4.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(books) { bk ->
                                FilterChip(
                                    selected = hadithBook == bk,
                                    onClick = { hadithBook = bk },
                                    label = { Text(bk) }
                                )
                            }
                        }
                    }
                    val filteredHadiths = if (hadithBook == "সব") hadiths else hadiths.filter { it.bookName == hadithBook }
                    items(filteredHadiths, key = { "h_${it.id}_${it.title}" }) { h ->
                        val favId = "hadith_${h.id}"
                        val isFav = favId in favoriteIds
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(h.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                        Text("${h.bookName} • ${h.reference}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                                    }
                                    IconButton(onClick = {
                                        val shareText = "${h.title} (${h.bookName})\n${h.narrator}\n${h.arabicText.orEmpty()}\n${h.translationBn}\nসূত্র: ${h.reference}"
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "হাদিস শেয়ার করুন"))
                                    }) {
                                        Icon(Icons.Rounded.Share, contentDescription = "শেয়ার করুন", modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { onToggleFavoriteItem(favId, "hadith", h.title, h.reference) }) {
                                        Icon(
                                            if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = "ফেভারিট",
                                            tint = if (isFav) Color(0xFFB3261E) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (h.narrator.isNotBlank()) {
                                    Text("বর্ণনাকারী: ${h.narrator}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                h.arabicText?.takeIf { it.isNotBlank() }?.let { ar ->
                                    Spacer(Modifier.height(8.dp))
                                    Text(ar, fontFamily = AmiriArabicFontFamily, fontSize = 22.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(h.translationBn, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            }
        }
    }

    openBook?.let { bk ->
        AlertDialog(
            onDismissRequest = { openBook = null },
            title = { Text(bk.bookTitleBn) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(bk.chapterTitleBn, style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                    Text(bk.contentBn, style = MaterialTheme.typography.bodyMedium)
                    Text("লেখক: ${bk.authorBn}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                TextButton(onClick = { openBook = null }) { Text("বন্ধ করুন") }
            }
        )
    }
}

@Composable
private fun LearningStepCard(
    step: LearningStep,
    onActionClick: (() -> Unit)? = null,
    actionLabel: String? = null
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("${step.stepNumber}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(step.titleBn, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                step.badge?.let { b ->
                    Surface(shape = RoundedCornerShape(100.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                        Text(b, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                }
            }
            step.arabicText?.let { ar ->
                Spacer(Modifier.height(10.dp))
                Text(ar, fontFamily = AmiriArabicFontFamily, fontSize = 22.sp, lineHeight = 36.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
            }
            step.pronunciationBn?.let { pr ->
                Spacer(Modifier.height(6.dp))
                Text("উচ্চারণ: $pr", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(6.dp))
            Text(step.detailBn, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            if (onActionClick != null && !actionLabel.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable(onClick = onActionClick)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(actionLabel, style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }
        }
    }
}
