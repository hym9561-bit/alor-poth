package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOutUser
import com.example.data.AlorPothRepository
import com.example.media.AudioPlayerManager
import com.example.model.UiState
import com.example.ui.components.FullAudioPlayerSheet
import com.example.ui.components.FullScreenVideoPlayerOverlay
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearningHubScreen
import com.example.ui.screens.MediaLibraryScreen
import com.example.ui.screens.ProfileAndSettingsScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.ToolsAndQuizScreen
import com.example.ui.theme.AlorPothTheme
import com.example.util.AzanAlarmScheduler
import com.example.util.LocalAppLanguage
import com.example.util.tr
import com.example.viewmodel.AlorPothViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AzanAlarmScheduler.ensureChannel(this)
        setContent {
            AlorPothRoot()
        }
    }
}

private data class NavTab(
    val labelBn: String,
    val labelEn: String,
    val iconSelected: ImageVector,
    val iconUnselected: ImageVector
)

private val mainTabs = listOf(
    NavTab("হোম", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    NavTab("কুরআন", "Quran", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    NavTab("মিডিয়া", "Media", Icons.Rounded.PlayCircle, Icons.Outlined.PlayCircleOutline),
    NavTab("শিক্ষা", "Learn", Icons.Rounded.Mosque, Icons.Outlined.Mosque),
    NavTab("সময় ও কিবলা", "Tools", Icons.Rounded.Explore, Icons.Outlined.Explore)
)

@Composable
private fun AlorPothRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AlorPothTheme {
            AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
        }
    } else {
        key(user.uid) {
            AlorPothAuthenticatedApp(
                currentUserId = user.uid,
                userEmail = user.email ?: ""
            )
        }
    }
}

@Composable
private fun AlorPothAuthenticatedApp(
    currentUserId: String,
    userEmail: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: AlorPothViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                AlorPothViewModel(AlorPothRepository(db), currentUserId)
            }
        }
    )

    val audioManager = remember { AudioPlayerManager(context) }
    DisposableEffect(Unit) {
        onDispose { audioManager.release() }
    }

    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val profile = (profileState as? UiState.Success)?.data
    val appLang = profile?.language ?: "bn"
    val themeMode = profile?.themeMode ?: "light"
    val useDark = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    val favoritesState by viewModel.favorites.collectAsStateWithLifecycle()
    val favorites = (favoritesState as? UiState.Success)?.data.orEmpty()
    val favoriteIds = remember(favorites) { favorites.map { it.itemId }.toSet() }

    val playlistsState by viewModel.playlists.collectAsStateWithLifecycle()
    val playlists = (playlistsState as? UiState.Success)?.data.orEmpty()

    val historyState by viewModel.history.collectAsStateWithLifecycle()
    val history = (historyState as? UiState.Success)?.data.orEmpty()

    val watchLaterState by viewModel.watchLater.collectAsStateWithLifecycle()
    val watchLater = (watchLaterState as? UiState.Success)?.data.orEmpty()
    val watchLaterIds = remember(watchLater) { watchLater.map { it.itemId }.toSet() }

    val quizScoresState by viewModel.quizScores.collectAsStateWithLifecycle()
    val quizScores = (quizScoresState as? UiState.Success)?.data.orEmpty()

    val mediaCatalogState by viewModel.mediaCatalog.collectAsStateWithLifecycle()
    val remoteMedia = (mediaCatalogState as? UiState.Success)?.data.orEmpty()

    val duasCatalogState by viewModel.duasCatalog.collectAsStateWithLifecycle()
    val remoteDuas = (duasCatalogState as? UiState.Success)?.data.orEmpty()

    val hadithsCatalogState by viewModel.hadithsCatalog.collectAsStateWithLifecycle()
    val remoteHadiths = (hadithsCatalogState as? UiState.Success)?.data.orEmpty()

    val booksCatalogState by viewModel.booksCatalog.collectAsStateWithLifecycle()
    val remoteBooks = (booksCatalogState as? UiState.Success)?.data.orEmpty()

    val categoriesState by viewModel.categoriesCatalog.collectAsStateWithLifecycle()
    val remoteCategories = (categoriesState as? UiState.Success)?.data.orEmpty()

    val adminUsersState by viewModel.adminUsers.collectAsStateWithLifecycle()
    val adminUsers = (adminUsersState as? UiState.Success)?.data.orEmpty()

    val isSyncingSeed by viewModel.isSyncingSeed.collectAsStateWithLifecycle()

    val selectedQari by viewModel.selectedQari.collectAsStateWithLifecycle()
    val selectedSurah by viewModel.selectedSurah.collectAsStateWithLifecycle()
    val surahAyahsState by viewModel.surahAyahs.collectAsStateWithLifecycle()
    val prayerSchedule by viewModel.prayerSchedule.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val playerState by audioManager.state.collectAsStateWithLifecycle()

    val gojolTracks = remember(remoteMedia) { viewModel.mergeGojolTracks(remoteMedia) }
    val wazTracks = remember(remoteMedia) { viewModel.mergeWazTracks(remoteMedia) }
    val kidsTracks = remember(remoteMedia) { viewModel.mergeKidsTracks(remoteMedia) }
    val videoTracks = remember(remoteMedia) { viewModel.mergeVideoTracks(remoteMedia) }
    val customQuranTracks = remember(remoteMedia) { viewModel.mergeCustomQuranTracks(remoteMedia) }
    val allDuas = remember(remoteDuas) { viewModel.mergeDuas(remoteDuas) }
    val allHadiths = remember(remoteHadiths) { viewModel.mergeHadiths(remoteHadiths) }
    val allBooks = remember(remoteBooks) { viewModel.mergeBooks(remoteBooks) }
    val allSurahTracks = remember(selectedQari) { viewModel.getAllSurahTracks(selectedQari) }
    val allPlayableTracks = remember(allSurahTracks, customQuranTracks, gojolTracks, wazTracks, kidsTracks, videoTracks) {
        (allSurahTracks + customQuranTracks + gojolTracks + wazTracks + kidsTracks + videoTracks).distinctBy { it.id }
    }

    val downloadedIds = remember(playerState.downloads) { playerState.downloads.map { it.id }.toSet() }

    var activeTab by remember { mutableIntStateOf(0) }
    var mediaSubTab by remember { mutableIntStateOf(0) }
    var learnSubTab by remember { mutableIntStateOf(0) }
    var toolsSubTab by remember { mutableIntStateOf(0) }
    var overlayScreen by remember { mutableStateOf<String?>(null) } // "profile" or "admin"

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeMessage()
        }
    }

    val playTrackWithHistory: (com.example.model.PlayableTrack, List<com.example.model.PlayableTrack>) -> Unit = { track, queue ->
        if (track.mediaType in listOf("video", "short")) audioManager.openVideoPlayer(track) else audioManager.playTrack(track, queue)
        viewModel.recordHistory(track)
    }

    AlorPothTheme(darkTheme = useDark) {
        CompositionLocalProvider(LocalAppLanguage provides appLang) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 700.dp

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        if (!useRail && overlayScreen == null) {
                            Column {
                                MiniAudioPlayerBar(
                                    playerState = playerState,
                                    onOpenFull = { audioManager.setFullPlayerOpen(true) },
                                    onTogglePlay = { audioManager.togglePlayPause() },
                                    onNext = { audioManager.playNext() },
                                    onClose = { audioManager.stopAndClose() }
                                )
                                NavigationBar {
                                    mainTabs.forEachIndexed { idx, tab ->
                                        NavigationBarItem(
                                            selected = activeTab == idx,
                                            onClick = { activeTab = idx },
                                            icon = {
                                                Icon(
                                                    if (activeTab == idx) tab.iconSelected else tab.iconUnselected,
                                                    contentDescription = tr(appLang, tab.labelBn, tab.labelEn)
                                                )
                                            },
                                            label = { Text(tr(appLang, tab.labelBn, tab.labelEn), maxLines = 1) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { padding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {
                        if (useRail && overlayScreen == null) {
                            NavigationRail {
                                mainTabs.forEachIndexed { idx, tab ->
                                    NavigationRailItem(
                                        selected = activeTab == idx,
                                        onClick = { activeTab = idx },
                                        icon = {
                                            Icon(
                                                if (activeTab == idx) tab.iconSelected else tab.iconUnselected,
                                                contentDescription = tr(appLang, tab.labelBn, tab.labelEn)
                                            )
                                        },
                                        label = { Text(tr(appLang, tab.labelBn, tab.labelEn)) }
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            when (overlayScreen) {
                                "admin" -> AdminPanelScreen(
                                    isAdmin = viewModel.isAdmin,
                                    isSyncingSeed = isSyncingSeed,
                                    mediaItems = remoteMedia,
                                    duas = remoteDuas,
                                    hadiths = remoteHadiths,
                                    books = remoteBooks,
                                    categories = remoteCategories,
                                    users = adminUsers,
                                    onBack = { overlayScreen = "profile" },
                                    onSeedCatalog = { viewModel.seedCatalogToFirestore() },
                                    onSaveMedia = { item, id -> viewModel.saveMediaItem(item, id) },
                                    onDeleteMedia = { viewModel.deleteMediaItem(it) },
                                    onSaveDua = { item, id -> viewModel.saveDuaItem(item, id) },
                                    onDeleteDua = { viewModel.deleteDuaItem(it) },
                                    onSaveHadith = { item, id -> viewModel.saveHadithItem(item, id) },
                                    onDeleteHadith = { viewModel.deleteHadithItem(it) },
                                    onSaveBook = { item, id -> viewModel.saveBookItem(item, id) },
                                    onDeleteBook = { viewModel.deleteBookItem(it) },
                                    onSaveCategory = { item, id -> viewModel.saveCategory(item, id) },
                                    onDeleteCategory = { viewModel.deleteCategory(it) }
                                )
                                "profile" -> ProfileAndSettingsScreen(
                                    userProfile = profile,
                                    userEmail = userEmail,
                                    isAdmin = viewModel.isAdmin,
                                    currentLanguage = appLang,
                                    currentThemeMode = themeMode,
                                    azanAlertsEnabled = profile?.azanAlertsEnabled ?: true,
                                    favorites = favorites,
                                    watchLater = watchLater,
                                    history = history,
                                    playlists = playlists,
                                    downloads = playerState.downloads,
                                    onBack = { overlayScreen = null },
                                    onLanguageChange = { viewModel.updatePreferences(language = it) },
                                    onThemeChange = { viewModel.updatePreferences(themeMode = it) },
                                    onAzanToggle = { viewModel.updatePreferences(azanAlertsEnabled = it) },
                                    onDeleteDownload = { audioManager.deleteDownload(it) },
                                    onDeletePlaylist = { viewModel.deletePlaylist(it) },
                                    onPlayDownload = { dl ->
                                        audioManager.playOfflineDownload(dl)
                                    },
                                    onOpenFavorite = { fav ->
                                        when (fav.itemType) {
                                            "dua" -> {
                                                overlayScreen = null
                                                activeTab = 3
                                                learnSubTab = 2
                                            }
                                            "hadith" -> {
                                                overlayScreen = null
                                                activeTab = 3
                                                learnSubTab = 3
                                            }
                                            else -> {
                                                val match = allPlayableTracks.find { it.id == fav.itemId }
                                                if (match != null) {
                                                    if (match.mediaType in listOf("video", "short")) {
                                                        audioManager.openVideoPlayer(match)
                                                    } else {
                                                        playTrackWithHistory(match, allPlayableTracks)
                                                    }
                                                    overlayScreen = null
                                                } else if (!fav.mediaUrl.isNullOrBlank()) {
                                                    val fallbackUrl = fav.mediaUrl.orEmpty()
                                                    val fallback = com.example.model.PlayableTrack(
                                                        id = fav.itemId,
                                                        title = fav.title,
                                                        subtitle = fav.subtitle,
                                                        artist = fav.subtitle,
                                                        mediaUrl = fallbackUrl,
                                                        mediaType = if (fav.itemType == "surah") "surah" else fav.itemType
                                                    )
                                                    playTrackWithHistory(fallback, listOf(fallback))
                                                    overlayScreen = null
                                                } else {
                                                    viewModel.showMessage("আইটেমটি পাওয়া যায়নি")
                                                }
                                            }
                                        }
                                    },
                                    onOpenWatchLater = { wl ->
                                        val match = allPlayableTracks.find { it.id == wl.itemId }
                                            ?: wl.mediaUrl?.takeIf { it.isNotBlank() }?.let { url ->
                                                com.example.model.PlayableTrack(
                                                    id = wl.itemId,
                                                    title = wl.title,
                                                    subtitle = wl.subtitle,
                                                    artist = wl.subtitle,
                                                    mediaUrl = url,
                                                    mediaType = "video"
                                                )
                                            }
                                        if (match != null) {
                                            audioManager.openVideoPlayer(match)
                                            viewModel.recordHistory(match)
                                            overlayScreen = null
                                        } else {
                                            viewModel.showMessage("ভিডিও লিংক পাওয়া যায়নি")
                                        }
                                    },
                                    onOpenHistory = { h ->
                                        val match = allPlayableTracks.find { it.id == h.itemId }
                                        if (match != null) {
                                            if (match.mediaType in listOf("video", "short")) {
                                                audioManager.openVideoPlayer(match)
                                            } else {
                                                playTrackWithHistory(match, listOf(match))
                                            }
                                            overlayScreen = null
                                        } else {
                                            viewModel.showMessage("ট্র্যাকটি ক্যাটালগে পাওয়া যায়নি")
                                        }
                                    },
                                    onOpenPlaylist = { pl ->
                                        val tracks = pl.itemIds.mapNotNull { id -> allPlayableTracks.find { it.id == id } }
                                        if (tracks.isNotEmpty()) {
                                            playTrackWithHistory(tracks.first(), tracks)
                                            overlayScreen = null
                                        } else {
                                            overlayScreen = null
                                            activeTab = 2
                                            mediaSubTab = 0
                                            viewModel.showMessage("প্লেলিস্টটি খালি আছে")
                                        }
                                    },
                                    onOpenAdminPanel = { overlayScreen = "admin" },
                                    onSignOut = {
                                        audioManager.stopAndClose()
                                        signOutUser(credentialManager, scope)
                                    }
                                )
                                else -> when (activeTab) {
                                    0 -> HomeScreen(
                                        prayerSchedule = prayerSchedule,
                                        selectedQari = selectedQari,
                                        gojolTracks = gojolTracks,
                                        wazTracks = wazTracks,
                                        kidsTracks = kidsTracks,
                                        videoTracks = videoTracks,
                                        searchQuery = searchQuery,
                                        onSearchChange = { viewModel.updateSearchQuery(it) },
                                        onPlayTrack = playTrackWithHistory,
                                        onOpenVideo = { track ->
                                            audioManager.openVideoPlayer(track)
                                            viewModel.recordHistory(track)
                                        },
                                        onOpenSurah = { surah ->
                                            activeTab = 1
                                            viewModel.openSurah(surah)
                                        },
                                        onNavigateTab = { tab, sub ->
                                            activeTab = tab
                                            when (tab) {
                                                2 -> mediaSubTab = sub
                                                3 -> learnSubTab = sub
                                                4 -> toolsSubTab = sub
                                            }
                                        },
                                        onOpenProfile = { overlayScreen = "profile" }
                                    )
                                    1 -> QuranScreen(
                                        selectedQari = selectedQari,
                                        selectedSurah = selectedSurah,
                                        surahAyahsState = surahAyahsState,
                                        favoriteIds = favoriteIds,
                                        downloadedIds = downloadedIds,
                                        downloadingIds = playerState.downloadingIds,
                                        customQuranTracks = customQuranTracks,
                                        playlists = playlists,
                                        onSelectQari = { viewModel.selectQari(it) },
                                        onOpenSurah = { viewModel.openSurah(it) },
                                        onCloseSurah = { viewModel.closeSurah() },
                                        onPlaySurah = { surah ->
                                            val track = viewModel.buildSurahTrack(surah, selectedQari)
                                            playTrackWithHistory(track, allSurahTracks)
                                        },
                                        onPlayCustomTrack = playTrackWithHistory,
                                        onToggleFavorite = { surah ->
                                            val trk = viewModel.buildSurahTrack(surah, selectedQari)
                                            viewModel.toggleFavorite(trk.id, "surah", trk.title, trk.artist, trk.mediaUrl)
                                        },
                                        onDownloadSurah = { surah ->
                                            val trk = viewModel.buildSurahTrack(surah, selectedQari)
                                            audioManager.downloadTrack(trk) { _, msg -> viewModel.showMessage(msg) }
                                        },
                                        onAddToPlaylist = { plId, itemId -> viewModel.addTrackToPlaylist(plId, itemId) },
                                        onCreatePlaylist = { viewModel.createPlaylist(it) }
                                    )
                                    2 -> MediaLibraryScreen(
                                        initialSubTab = mediaSubTab,
                                        gojolTracks = gojolTracks,
                                        wazTracks = wazTracks,
                                        kidsTracks = kidsTracks,
                                        videoTracks = videoTracks,
                                        favoriteIds = favoriteIds,
                                        watchLaterIds = watchLaterIds,
                                        playlists = playlists,
                                        allTracks = allPlayableTracks,
                                        onPlayAudio = playTrackWithHistory,
                                        onOpenVideo = { track ->
                                            audioManager.openVideoPlayer(track)
                                            viewModel.recordHistory(track)
                                        },
                                        onToggleFavorite = { trk ->
                                            val fType = if (trk.mediaType in listOf("video", "short")) "video" else if (trk.mediaType == "kids") "kids" else "audio"
                                            viewModel.toggleFavorite(trk.id, fType, trk.title, trk.artist, trk.mediaUrl)
                                        },
                                        onToggleWatchLater = { viewModel.toggleWatchLater(it) },
                                        onCreatePlaylist = { viewModel.createPlaylist(it) },
                                        onDeletePlaylist = { viewModel.deletePlaylist(it) },
                                        onRemoveFromPlaylist = { plId, itemId -> viewModel.removeTrackFromPlaylist(plId, itemId) }
                                    )
                                    3 -> LearningHubScreen(
                                        initialSubTab = learnSubTab,
                                        duas = allDuas,
                                        hadiths = allHadiths,
                                        books = allBooks,
                                        favoriteIds = favoriteIds,
                                        onToggleFavoriteItem = { id, type, title, subtitle ->
                                            viewModel.toggleFavorite(id, type, title, subtitle)
                                        },
                                        onPlaySurahFatiha = {
                                            val fatiha = com.example.data.QuranMetadata.allSurahs.firstOrNull()
                                            if (fatiha != null) {
                                                val trk = viewModel.buildSurahTrack(fatiha, selectedQari)
                                                playTrackWithHistory(trk, allSurahTracks)
                                            }
                                        },
                                        onShowMessage = { viewModel.showMessage(it) }
                                    )
                                    4 -> ToolsAndQuizScreen(
                                        initialSubTab = toolsSubTab,
                                        prayerSchedule = prayerSchedule,
                                        azanAlertsEnabled = profile?.azanAlertsEnabled ?: true,
                                        quizPoints = profile?.quizPoints ?: 0L,
                                        quizScores = quizScores,
                                        onRefreshLocation = { lat, lng, lbl -> viewModel.refreshPrayerTimes(lat, lng, lbl) },
                                        onToggleAzanAlerts = { viewModel.updatePreferences(azanAlertsEnabled = it) },
                                        onSaveQuizScore = { cat, ok, tot -> viewModel.saveQuizScore(cat, ok, tot) },
                                        onShowMessage = { viewModel.showMessage(it) }
                                    )
                                }
                            }

                            if (useRail && overlayScreen == null) {
                                MiniAudioPlayerBar(
                                    playerState = playerState,
                                    onOpenFull = { audioManager.setFullPlayerOpen(true) },
                                    onTogglePlay = { audioManager.togglePlayPause() },
                                    onNext = { audioManager.playNext() },
                                    onClose = { audioManager.stopAndClose() },
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .windowInsetsPadding(WindowInsets.safeDrawing)
                                )
                            }
                        }
                    }
                }

                // Full Screen Modal Audio Player Sheet
                if (playerState.isFullPlayerOpen && playerState.currentTrack != null) {
                    val track = playerState.currentTrack!!
                    FullAudioPlayerSheet(
                        playerState = playerState,
                        isFavorite = track.id in favoriteIds,
                        isDownloaded = track.id in downloadedIds,
                        isDownloading = track.id in playerState.downloadingIds,
                        selectedQari = selectedQari,
                        playlists = playlists,
                        onDismiss = { audioManager.setFullPlayerOpen(false) },
                        onTogglePlay = { audioManager.togglePlayPause() },
                        onSeek = { audioManager.seekTo(it) },
                        onNext = { audioManager.playNext() },
                        onPrevious = { audioManager.playPrevious() },
                        onToggleRepeat = { audioManager.toggleRepeat() },
                        onToggleShuffle = { audioManager.toggleShuffle() },
                        onToggleFavorite = {
                            val type = if (track.mediaType == "surah") "surah" else if (track.mediaType == "kids") "kids" else "audio"
                            viewModel.toggleFavorite(track.id, type, track.title, track.artist, track.mediaUrl)
                        },
                        onDownload = {
                            audioManager.downloadTrack(track) { _, msg -> viewModel.showMessage(msg) }
                        },
                        onSelectQari = { newQari ->
                            viewModel.selectQari(newQari)
                            if (track.mediaType == "surah") {
                                val num = track.id.removePrefix("surah_").toIntOrNull()
                                val surah = com.example.data.QuranMetadata.allSurahs.find { it.number == num }
                                if (surah != null) {
                                    playTrackWithHistory(viewModel.buildSurahTrack(surah, newQari), viewModel.getAllSurahTracks(newQari))
                                }
                            }
                        },
                        onAddToPlaylist = { plId -> viewModel.addTrackToPlaylist(plId, track.id) },
                        onCreatePlaylist = { viewModel.createPlaylist(it) },
                        onSetPlaybackSpeed = { audioManager.setPlaybackSpeed(it) }
                    )
                }

                // Full Screen Video Player Overlay
                playerState.activeVideoTrack?.let { vTrack ->
                    FullScreenVideoPlayerOverlay(
                        track = vTrack,
                        isFavorite = vTrack.id in favoriteIds,
                        isWatchLater = vTrack.id in watchLaterIds,
                        onToggleFavorite = {
                            viewModel.toggleFavorite(vTrack.id, "video", vTrack.title, vTrack.artist, vTrack.mediaUrl)
                        },
                        onToggleWatchLater = { viewModel.toggleWatchLater(vTrack) },
                        onClose = { audioManager.openVideoPlayer(null) }
                    )
                }
            }
        }
    }
}
