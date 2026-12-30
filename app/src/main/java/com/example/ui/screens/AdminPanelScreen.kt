package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.BOOTSTRAPPED_ADMIN_EMAIL
import com.example.model.BookCatalogItem
import com.example.model.ContentCategory
import com.example.model.DuaCatalogItem
import com.example.model.HadithCatalogItem
import com.example.model.MediaCatalogItem
import com.example.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IslamicGreenPrimary

@Composable
fun AdminPanelScreen(
    isAdmin: Boolean,
    isSyncingSeed: Boolean,
    mediaItems: List<MediaCatalogItem>,
    duas: List<DuaCatalogItem>,
    hadiths: List<HadithCatalogItem>,
    books: List<BookCatalogItem>,
    categories: List<ContentCategory>,
    users: List<UserProfile>,
    onBack: () -> Unit,
    onSeedCatalog: () -> Unit,
    onSaveMedia: (MediaCatalogItem, String?) -> Unit,
    onDeleteMedia: (String) -> Unit,
    onSaveDua: (DuaCatalogItem, String?) -> Unit,
    onDeleteDua: (String) -> Unit,
    onSaveHadith: (HadithCatalogItem, String?) -> Unit,
    onDeleteHadith: (String) -> Unit,
    onSaveBook: (BookCatalogItem, String?) -> Unit,
    onDeleteBook: (String) -> Unit,
    onSaveCategory: (ContentCategory, String?) -> Unit,
    onDeleteCategory: (String) -> Unit
) {
    BackHandler { onBack() }
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("মিডিয়া", "দোয়া", "হাদিস", "বই", "ক্যাটাগরি", "ইউজার")

    var showMediaDialog by remember { mutableStateOf(false) }
    var editingMedia by remember { mutableStateOf<MediaCatalogItem?>(null) }

    var showDuaDialog by remember { mutableStateOf(false) }
    var editingDua by remember { mutableStateOf<DuaCatalogItem?>(null) }

    var showHadithDialog by remember { mutableStateOf(false) }
    var editingHadith by remember { mutableStateOf<HadithCatalogItem?>(null) }

    var showBookDialog by remember { mutableStateOf(false) }
    var editingBook by remember { mutableStateOf<BookCatalogItem?>(null) }

    var showCatDialog by remember { mutableStateOf(false) }
    var editingCat by remember { mutableStateOf<ContentCategory?>(null) }

    Scaffold(
        floatingActionButton = {
            if (isAdmin && selectedTab in 0..4) {
                FloatingActionButton(
                    onClick = {
                        when (selectedTab) {
                            0 -> { editingMedia = null; showMediaDialog = true }
                            1 -> { editingDua = null; showDuaDialog = true }
                            2 -> { editingHadith = null; showHadithDialog = true }
                            3 -> { editingBook = null; showBookDialog = true }
                            4 -> { editingCat = null; showCatDialog = true }
                        }
                    },
                    containerColor = IslamicGreenPrimary,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "নতুন যোগ করুন")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "ফিরে যান")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("অ্যাডমিন ড্যাশবোর্ড", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    Text("মিডিয়া: ${mediaItems.size} • দোয়া: ${duas.size} • হাদিস: ${hadiths.size} • বই: ${books.size}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                }
            }

            if (!isAdmin) {
                Column(modifier = Modifier.padding(16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Rounded.Lock,
                        title = "অ্যাডমিন অনুমতি প্রয়োজন",
                        subtitle = "কনটেন্ট যুক্ত, এডিট ও ডিলিট করতে কেবল ভেরিফায়েড অ্যাডমিন অ্যাকাউন্ট ($BOOTSTRAPPED_ADMIN_EMAIL) দিয়ে সাইন-ইন করুন।"
                    )
                }
                return@Column
            }

            ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
                tabs.forEachIndexed { idx, label ->
                    Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(label) })
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedButton(
                        onClick = onSeedCatalog,
                        enabled = !isSyncingSeed,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isSyncingSeed) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Firestore-এ সিঙ্ক হচ্ছে...")
                        } else {
                            Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("প্রাথমিক কনটেন্ট Firestore-এ সিঙ্ক করুন")
                        }
                    }
                }

                when (selectedTab) {
                    0 -> {
                        if (mediaItems.isEmpty()) {
                            item {
                                EmptyStateCard(Icons.Rounded.Add, "কোনো কাস্টম মিডিয়া নেই", "নিচের + বাটনে ক্লিক করে সূরা, গজল, ওয়াজ, কার্টুন বা ভিডিও URL যুক্ত করুন।")
                            }
                        } else {
                            items(mediaItems, key = { it.id }) { m ->
                                AdminItemCard(
                                    title = m.title,
                                    subtitle = "${m.mediaType} • ${m.category} • ${m.artistOrSpeaker}",
                                    onEdit = { editingMedia = m; showMediaDialog = true },
                                    onDelete = { onDeleteMedia(m.id) }
                                )
                            }
                        }
                    }
                    1 -> {
                        if (duas.isEmpty()) {
                            item { EmptyStateCard(Icons.Rounded.Add, "কোনো কাস্টম দোয়া নেই", "+ বাটনে ট্যাপ করে নতুন দোয়া যুক্ত করুন।") }
                        } else {
                            items(duas, key = { it.id }) { d ->
                                AdminItemCard(d.title, "${d.category} • ${d.reference}", { editingDua = d; showDuaDialog = true }, { onDeleteDua(d.id) })
                            }
                        }
                    }
                    2 -> {
                        if (hadiths.isEmpty()) {
                            item { EmptyStateCard(Icons.Rounded.Add, "কোনো কাস্টম হাদিস নেই", "+ বাটনে ট্যাপ করে নতুন হাদিস যুক্ত করুন।") }
                        } else {
                            items(hadiths, key = { it.id }) { h ->
                                AdminItemCard(h.title, "${h.bookName} • ${h.reference}", { editingHadith = h; showHadithDialog = true }, { onDeleteHadith(h.id) })
                            }
                        }
                    }
                    3 -> {
                        if (books.isEmpty()) {
                            item { EmptyStateCard(Icons.Rounded.Add, "কোনো কাস্টম বই নেই", "+ বাটনে ট্যাপ করে নতুন ইসলামিক বই ও অধ্যায় যুক্ত করুন।") }
                        } else {
                            items(books, key = { it.id }) { bk ->
                                AdminItemCard(bk.bookTitleBn, "${bk.authorBn} • ${bk.chapterTitleBn}", { editingBook = bk; showBookDialog = true }, { onDeleteBook(bk.id) })
                            }
                        }
                    }
                    4 -> {
                        if (categories.isEmpty()) {
                            item { EmptyStateCard(Icons.Rounded.Add, "কোনো কাস্টম ক্যাটাগরি নেই", "+ বাটনে ট্যাপ করে নতুন ক্যাটাগরি তৈরি করুন।") }
                        } else {
                            items(categories, key = { it.id }) { c ->
                                AdminItemCard(c.nameBn, "${c.nameEn} • ${c.sectionType}", { editingCat = c; showCatDialog = true }, { onDeleteCategory(c.id) })
                            }
                        }
                    }
                    5 -> {
                        items(users, key = { it.id.ifBlank { it.userId } }) { u ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(u.displayName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text("${u.email} • কুইজ পয়েন্ট: ${u.quizPoints}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMediaDialog) {
        val m = editingMedia
        var title by remember { mutableStateOf(m?.title ?: "") }
        var subtitle by remember { mutableStateOf(m?.subtitle ?: "") }
        var category by remember { mutableStateOf(m?.category ?: "বাংলা গজল") }
        var mediaType by remember { mutableStateOf(m?.mediaType ?: "gojol") }
        var artist by remember { mutableStateOf(m?.artistOrSpeaker ?: "") }
        var url by remember { mutableStateOf(m?.mediaUrl ?: "") }
        var published by remember { mutableStateOf(m?.published ?: true) }
        AlertDialog(
            onDismissRequest = { showMediaDialog = false },
            title = { Text(if (m == null) "নতুন মিডিয়া যুক্ত করুন" else "মিডিয়া এডিট করুন") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("শিরোনাম") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(subtitle, { subtitle = it }, label = { Text("সংক্ষিপ্ত বিবরণ") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(artist, { artist = it }, label = { Text("শিল্পী / বক্তা / ক্বারি") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(category, { category = it }, label = { Text("ক্যাটাগরি") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("কনটেন্ট টাইপ নির্বাচন করুন", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val mediaTypeOptions = listOf(
                        "quran" to "কুরআন",
                        "gojol" to "গজল",
                        "nasheed" to "নাশিদ",
                        "hamd" to "হামদ",
                        "naat" to "নাত",
                        "waz" to "ওয়াজ",
                        "kids" to "কিডস",
                        "video" to "ভিডিও",
                        "short" to "শর্টস"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(mediaTypeOptions) { (key, label) ->
                            FilterChip(
                                selected = mediaType == key,
                                onClick = { mediaType = key },
                                label = { Text(label) }
                            )
                        }
                    }
                    OutlinedTextField(url, { url = it }, label = { Text("HTTPS অডিও/ভিডিও URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    if (url.isNotBlank() && !url.startsWith("https://")) {
                        Text("নিরাপত্তার জন্য অবশ্যই https:// লিংক দিন", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("প্রকাশিত (Published)", modifier = Modifier.weight(1f))
                        Switch(checked = published, onCheckedChange = { published = it })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && artist.isNotBlank() && url.startsWith("https://")) {
                        val safeType = if (mediaType in listOf("quran", "gojol", "nasheed", "hamd", "naat", "waz", "kids", "video", "short")) mediaType else "gojol"
                        onSaveMedia(MediaCatalogItem(title = title.trim(), subtitle = subtitle.trim(), category = category.trim(), mediaType = safeType, artistOrSpeaker = artist.trim(), mediaUrl = url.trim(), published = published), m?.id)
                        showMediaDialog = false
                    }
                }) { Text("সংরক্ষণ") }
            },
            dismissButton = { TextButton(onClick = { showMediaDialog = false }) { Text("বাতিল") } }
        )
    }

    if (showDuaDialog) {
        val d = editingDua
        var title by remember { mutableStateOf(d?.title ?: "") }
        var category by remember { mutableStateOf(d?.category ?: "সকাল-সন্ধ্যা") }
        var arabic by remember { mutableStateOf(d?.arabicText ?: "") }
        var pron by remember { mutableStateOf(d?.pronunciationBn ?: "") }
        var mean by remember { mutableStateOf(d?.meaningBn ?: "") }
        var ref by remember { mutableStateOf(d?.reference ?: "") }
        AlertDialog(
            onDismissRequest = { showDuaDialog = false },
            title = { Text(if (d == null) "নতুন দোয়া যুক্ত করুন" else "দোয়া এডিট করুন") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("শিরোনাম") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(category, { category = it }, label = { Text("ক্যাটাগরি") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(arabic, { arabic = it }, label = { Text("আরবি দোয়া") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(pron, { pron = it }, label = { Text("বাংলা উচ্চারণ") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(mean, { mean = it }, label = { Text("বাংলা অর্থ") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(ref, { ref = it }, label = { Text("রেফারেন্স") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && arabic.isNotBlank() && pron.isNotBlank() && mean.isNotBlank()) {
                        onSaveDua(DuaCatalogItem(title = title, category = category, arabicText = arabic, pronunciationBn = pron, meaningBn = mean, reference = ref, published = true), d?.id)
                        showDuaDialog = false
                    }
                }) { Text("সংরক্ষণ") }
            },
            dismissButton = { TextButton(onClick = { showDuaDialog = false }) { Text("বাতিল") } }
        )
    }

    if (showHadithDialog) {
        val h = editingHadith
        var title by remember { mutableStateOf(h?.title ?: "") }
        var book by remember { mutableStateOf(h?.bookName ?: "সহিহ বুখারি") }
        var narrator by remember { mutableStateOf(h?.narrator ?: "") }
        var arabic by remember { mutableStateOf(h?.arabicText ?: "") }
        var trans by remember { mutableStateOf(h?.translationBn ?: "") }
        var ref by remember { mutableStateOf(h?.reference ?: "") }
        AlertDialog(
            onDismissRequest = { showHadithDialog = false },
            title = { Text(if (h == null) "নতুন হাদিস যুক্ত করুন" else "হাদিস এডিট করুন") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("শিরোনাম") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(book, { book = it }, label = { Text("গ্রন্থের নাম") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(narrator, { narrator = it }, label = { Text("বর্ণনাকারী") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(arabic, { arabic = it }, label = { Text("আরবি (ঐচ্ছিক)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(trans, { trans = it }, label = { Text("বাংলা অনুবাদ") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(ref, { ref = it }, label = { Text("রেফারেন্স") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && book.isNotBlank() && trans.isNotBlank()) {
                        onSaveHadith(HadithCatalogItem(title = title, bookName = book, narrator = narrator, arabicText = arabic.ifBlank { null }, translationBn = trans, reference = ref, published = true), h?.id)
                        showHadithDialog = false
                    }
                }) { Text("সংরক্ষণ") }
            },
            dismissButton = { TextButton(onClick = { showHadithDialog = false }) { Text("বাতিল") } }
        )
    }

    if (showBookDialog) {
        val bk = editingBook
        var bookTitle by remember { mutableStateOf(bk?.bookTitleBn ?: "") }
        var author by remember { mutableStateOf(bk?.authorBn ?: "") }
        var chapter by remember { mutableStateOf(bk?.chapterTitleBn ?: "") }
        var content by remember { mutableStateOf(bk?.contentBn ?: "") }
        var category by remember { mutableStateOf(bk?.categoryBn ?: "সীরাত") }
        AlertDialog(
            onDismissRequest = { showBookDialog = false },
            title = { Text(if (bk == null) "নতুন ইসলামিক বই যুক্ত করুন" else "বই এডিট করুন") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(bookTitle, { bookTitle = it }, label = { Text("বইয়ের নাম") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(author, { author = it }, label = { Text("লেখকের নাম") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(chapter, { chapter = it }, label = { Text("অধ্যায়ের শিরোনাম") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(category, { category = it }, label = { Text("বিভাগ") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(content, { content = it }, label = { Text("অধ্যায়ের বিবরণ/বিষয়বস্তু") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (bookTitle.isNotBlank() && author.isNotBlank() && content.isNotBlank()) {
                        onSaveBook(
                            BookCatalogItem(
                                bookTitleBn = bookTitle.trim(),
                                authorBn = author.trim(),
                                chapterTitleBn = chapter.trim().ifBlank { "ভূমিকা" },
                                contentBn = content.trim(),
                                categoryBn = category.trim().ifBlank { "ইসলামিক বই" },
                                published = true
                            ),
                            bk?.id
                        )
                        showBookDialog = false
                    }
                }) { Text("সংরক্ষণ") }
            },
            dismissButton = { TextButton(onClick = { showBookDialog = false }) { Text("বাতিল") } }
        )
    }

    if (showCatDialog) {
        val c = editingCat
        var nameBn by remember { mutableStateOf(c?.nameBn ?: "") }
        var nameEn by remember { mutableStateOf(c?.nameEn ?: "") }
        var section by remember { mutableStateOf(c?.sectionType ?: "gojol") }
        AlertDialog(
            onDismissRequest = { showCatDialog = false },
            title = { Text(if (c == null) "নতুন ক্যাটাগরি" else "ক্যাটাগরি এডিট") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(nameBn, { nameBn = it }, label = { Text("বাংলা নাম") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(nameEn, { nameEn = it }, label = { Text("ইংরেজি নাম") }, modifier = Modifier.fillMaxWidth())
                    Text("সেকশন নির্বাচন করুন", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val secOptions = listOf(
                        "quran" to "কুরআন",
                        "gojol" to "গজল",
                        "waz" to "ওয়াজ",
                        "kids" to "কিডস",
                        "video" to "ভিডিও",
                        "dua" to "দোয়া",
                        "hadith" to "হাদিস"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(secOptions) { (key, label) ->
                            FilterChip(
                                selected = section == key,
                                onClick = { section = key },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (nameBn.isNotBlank() && nameEn.isNotBlank()) {
                        val safe = if (section in listOf("quran", "gojol", "waz", "kids", "video", "dua", "hadith")) section else "gojol"
                        onSaveCategory(ContentCategory(nameBn = nameBn.trim(), nameEn = nameEn.trim(), sectionType = safe, sortOrder = 0L, published = true), c?.id)
                        showCatDialog = false
                    }
                }) { Text("সংরক্ষণ") }
            },
            dismissButton = { TextButton(onClick = { showCatDialog = false }) { Text("বাতিল") } }
        )
    }
}

@Composable
private fun AdminItemCard(title: String, subtitle: String, onEdit: () -> Unit, onDelete: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            IconButton(onClick = onEdit) { Icon(Icons.Rounded.Edit, contentDescription = "এডিট", tint = MaterialTheme.colorScheme.primary) }
            IconButton(onClick = onDelete) { Icon(Icons.Rounded.Delete, contentDescription = "ডিলিট", tint = MaterialTheme.colorScheme.error) }
        }
    }
}
