package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AlorPothRepository
import com.example.data.IslamicLearningSeed
import com.example.data.IslamicSeedData
import com.example.data.QuranApiService
import com.example.data.QuranMetadata
import com.example.model.AyahDisplay
import com.example.model.BookCatalogItem
import com.example.model.ContentCategory
import com.example.model.DuaCatalogItem
import com.example.model.FavoriteItem
import com.example.model.HadithCatalogItem
import com.example.model.HistoryEntry
import com.example.model.IslamicBookChapter
import com.example.model.MediaCatalogItem
import com.example.model.PlayableTrack
import com.example.model.PrayerSchedule
import com.example.model.QariInfo
import com.example.model.QuizScore
import com.example.model.SurahInfo
import com.example.model.UiState
import com.example.model.UserPlaylist
import com.example.model.UserProfile
import com.example.model.WatchLaterItem
import com.example.util.PrayerTimeCalculator
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlorPothViewModel(
    private val repository: AlorPothRepository,
    val currentUserId: String,
    private val apiService: QuranApiService = QuranApiService()
) : ViewModel() {

    val isAdmin: Boolean = repository.isCurrentUserAdmin()

    // Two-tier Flow error unwrapping helper
    private fun <T> Flow<T>.toUiStateFlow(initial: UiState<T> = UiState.Loading, tag: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w("AlorPothVM", "Error in $tag", root)
                emit(UiState.Error(root.message ?: "ডেটা লোড করা যায়নি"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = initial
            )

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiStateFlow(tag = "userProfile")

    val favorites: StateFlow<UiState<List<FavoriteItem>>> =
        repository.observeFavorites(currentUserId).toUiStateFlow(tag = "favorites")

    val playlists: StateFlow<UiState<List<UserPlaylist>>> =
        repository.observePlaylists(currentUserId).toUiStateFlow(tag = "playlists")

    val history: StateFlow<UiState<List<HistoryEntry>>> =
        repository.observeHistory(currentUserId).toUiStateFlow(tag = "history")

    val watchLater: StateFlow<UiState<List<WatchLaterItem>>> =
        repository.observeWatchLater(currentUserId).toUiStateFlow(tag = "watchLater")

    val quizScores: StateFlow<UiState<List<QuizScore>>> =
        repository.observeQuizScores(currentUserId).toUiStateFlow(tag = "quizScores")

    val mediaCatalog: StateFlow<UiState<List<MediaCatalogItem>>> =
        repository.observeMediaCatalog(currentUserId, includeDrafts = isAdmin).toUiStateFlow(tag = "mediaCatalog")

    val duasCatalog: StateFlow<UiState<List<DuaCatalogItem>>> =
        repository.observeDuasCatalog(currentUserId, includeDrafts = isAdmin).toUiStateFlow(tag = "duasCatalog")

    val hadithsCatalog: StateFlow<UiState<List<HadithCatalogItem>>> =
        repository.observeHadithsCatalog(currentUserId, includeDrafts = isAdmin).toUiStateFlow(tag = "hadithsCatalog")

    val categoriesCatalog: StateFlow<UiState<List<ContentCategory>>> =
        repository.observeCategoriesCatalog(currentUserId, includeDrafts = isAdmin).toUiStateFlow(tag = "categoriesCatalog")

    val booksCatalog: StateFlow<UiState<List<BookCatalogItem>>> =
        repository.observeBooksCatalog(currentUserId, includeDrafts = isAdmin).toUiStateFlow(tag = "booksCatalog")

    val adminUsers: StateFlow<UiState<List<UserProfile>>> =
        repository.observeAllUsersForAdmin(currentUserId).toUiStateFlow(tag = "adminUsers")

    private val _isSyncingSeed = MutableStateFlow(false)
    val isSyncingSeed: StateFlow<Boolean> = _isSyncingSeed.asStateFlow()

    // --- UI LOCAL STATE ---
    private val _selectedQari = MutableStateFlow(QuranMetadata.qaris.first())
    val selectedQari: StateFlow<QariInfo> = _selectedQari.asStateFlow()

    private val _selectedSurah = MutableStateFlow<SurahInfo?>(null)
    val selectedSurah: StateFlow<SurahInfo?> = _selectedSurah.asStateFlow()

    private val _surahAyahs = MutableStateFlow<UiState<List<AyahDisplay>>>(UiState.Success(emptyList()))
    val surahAyahs: StateFlow<UiState<List<AyahDisplay>>> = _surahAyahs.asStateFlow()

    private val _prayerSchedule = MutableStateFlow(PrayerTimeCalculator.calculate())
    val prayerSchedule: StateFlow<PrayerSchedule> = _prayerSchedule.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile()
            if (isAdmin) {
                repository.seedInitialCatalogToFirestore()
            }
        }
        refreshPrayerTimes(23.8103, 90.4125, "ঢাকা, বাংলাদেশ")
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun consumeMessage() {
        _snackbarMessage.value = null
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectQari(qari: QariInfo) {
        _selectedQari.value = qari
    }

    fun openSurah(surah: SurahInfo) {
        _selectedSurah.value = surah
        _surahAyahs.value = UiState.Loading
        viewModelScope.launch {
            val res = apiService.fetchSurahAyahs(surah.number)
            _surahAyahs.value = res.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = {
                    UiState.Error("ইন্টারনেট সংযোগ ছাড়া আয়াত লোড করা যায়নি। আপনি অডিও তিলাওয়াত শুনতে বা আবার চেষ্টা করতে পারেন।")
                }
            )
        }
    }

    fun closeSurah() {
        _selectedSurah.value = null
    }

    fun refreshPrayerTimes(lat: Double, lng: Double, label: String) {
        val offlineFallback = PrayerTimeCalculator.calculate(lat, lng, label)
        _prayerSchedule.value = offlineFallback
        viewModelScope.launch {
            val live = apiService.fetchPrayerTimings(lat, lng, label)
            live.onSuccess { schedule ->
                _prayerSchedule.value = schedule
            }
        }
    }

    fun buildSurahTrack(surah: SurahInfo, qari: QariInfo = _selectedQari.value): PlayableTrack {
        return PlayableTrack(
            id = "surah_${surah.number}",
            title = "সূরা ${surah.nameBn}",
            subtitle = "${surah.nameAr} • ${surah.ayahCount} আয়াত • ${surah.revelationTypeBn}",
            artist = qari.nameBn,
            mediaUrl = qari.buildSurahUrl(surah.number),
            mediaType = "surah",
            category = "কুরআন তিলাওয়াত",
            arabicTitle = surah.nameAr
        )
    }

    fun getAllSurahTracks(qari: QariInfo = _selectedQari.value): List<PlayableTrack> =
        QuranMetadata.allSurahs.map { buildSurahTrack(it, qari) }

    fun mergeGojolTracks(remote: List<MediaCatalogItem>): List<PlayableTrack> {
        val custom = remote
            .filter { it.published && it.mediaType in listOf("gojol", "nasheed", "hamd", "naat") }
            .map { it.toPlayableTrack() }
        return (custom + IslamicSeedData.gojolAndNasheedTracks).distinctBy { it.id }
    }

    fun mergeWazTracks(remote: List<MediaCatalogItem>): List<PlayableTrack> {
        val custom = remote.filter { it.published && it.mediaType == "waz" }.map { it.toPlayableTrack() }
        return (custom + IslamicSeedData.wazAndBayanTracks).distinctBy { it.id }
    }

    fun mergeKidsTracks(remote: List<MediaCatalogItem>): List<PlayableTrack> {
        val custom = remote.filter { it.published && it.mediaType == "kids" }.map { it.toPlayableTrack() }
        return (custom + IslamicSeedData.kidsCartoonTracks).distinctBy { it.id }
    }

    fun mergeVideoTracks(remote: List<MediaCatalogItem>): List<PlayableTrack> {
        val custom = remote
            .filter { it.published && it.mediaType in listOf("video", "short", "waz", "kids") }
            .map { it.toPlayableTrack() }
        return (custom + IslamicSeedData.videoLibraryTracks).distinctBy { it.id }
    }

    fun mergeCustomQuranTracks(remote: List<MediaCatalogItem>): List<PlayableTrack> {
        return remote.filter { it.published && it.mediaType == "quran" }.map { it.toPlayableTrack() }
    }

    fun mergeDuas(remote: List<DuaCatalogItem>): List<DuaCatalogItem> {
        val published = remote.filter { it.published }
        return (published + IslamicLearningSeed.seedDuas).distinctBy { it.id }
    }

    fun mergeHadiths(remote: List<HadithCatalogItem>): List<HadithCatalogItem> {
        val published = remote.filter { it.published }
        return (published + IslamicLearningSeed.seedHadiths).distinctBy { it.id }
    }

    fun mergeBooks(remote: List<BookCatalogItem>): List<IslamicBookChapter> {
        val cloudBooks = remote.filter { it.published }.map {
            IslamicBookChapter(
                id = it.id,
                bookTitleBn = it.bookTitleBn,
                authorBn = it.authorBn,
                chapterTitleBn = it.chapterTitleBn,
                contentBn = it.contentBn,
                categoryBn = it.categoryBn
            )
        }
        return (cloudBooks + IslamicLearningSeed.islamicBooks).distinctBy { it.id }
    }

    // --- USER MUTATIONS ---
    fun toggleFavorite(itemId: String, itemType: String, title: String, subtitle: String, mediaUrl: String? = null) {
        val currentList = (favorites.value as? UiState.Success)?.data.orEmpty()
        val exists = currentList.any { it.itemId == itemId || it.id == itemId }
        viewModelScope.launch {
            val res = repository.toggleFavorite(
                userId = currentUserId,
                itemId = itemId,
                itemType = itemType,
                title = title,
                subtitle = subtitle,
                mediaUrl = mediaUrl,
                currentlyFavorite = exists
            )
            res.onSuccess { added ->
                showMessage(if (added) "ফেভারিটে যুক্ত করা হয়েছে" else "ফেভারিট থেকে সরানো হয়েছে")
            }.onFailure {
                showMessage("ফেভারিট আপডেট করা যায়নি")
            }
        }
    }

    fun recordHistory(track: PlayableTrack) {
        val mappedType = when (track.mediaType) {
            "surah" -> "surah"
            "video", "short" -> "video"
            "kids" -> "kids"
            "waz" -> "waz"
            else -> "audio"
        }
        viewModelScope.launch {
            repository.recordHistory(currentUserId, track.id, mappedType, track.title, track.artist)
        }
    }

    fun toggleWatchLater(track: PlayableTrack) {
        val currentList = (watchLater.value as? UiState.Success)?.data.orEmpty()
        val saved = currentList.any { it.itemId == track.id }
        viewModelScope.launch {
            repository.toggleWatchLater(currentUserId, track.id, track.title, track.subtitle, track.mediaUrl, saved)
                .onSuccess { added ->
                    showMessage(if (added) "Watch Later-এ সংরক্ষিত হয়েছে" else "Watch Later থেকে সরানো হয়েছে")
                }
        }
    }

    fun createPlaylist(name: String) {
        viewModelScope.launch {
            repository.createPlaylist(currentUserId, name)
                .onSuccess { showMessage("প্লেলিস্ট তৈরি হয়েছে: $name") }
                .onFailure { showMessage("প্লেলিস্ট তৈরি করা যায়নি") }
        }
    }

    fun addTrackToPlaylist(playlistId: String, itemId: String) {
        viewModelScope.launch {
            repository.addItemToPlaylist(currentUserId, playlistId, itemId)
                .onSuccess { showMessage("প্লেলিস্টে যুক্ত হয়েছে") }
                .onFailure { showMessage("যুক্ত করা যায়নি") }
        }
    }

    fun removeTrackFromPlaylist(playlistId: String, itemId: String) {
        viewModelScope.launch {
            repository.removeItemFromPlaylist(currentUserId, playlistId, itemId)
                .onSuccess { showMessage("প্লেলিস্ট থেকে সরানো হয়েছে") }
                .onFailure { showMessage("সরানো যায়নি") }
        }
    }

    fun deletePlaylist(playlistId: String) {
        viewModelScope.launch {
            repository.deletePlaylist(currentUserId, playlistId)
                .onSuccess { showMessage("প্লেলিস্ট মুছে ফেলা হয়েছে") }
        }
    }

    fun saveQuizScore(category: String, correctCount: Int, total: Int) {
        viewModelScope.launch {
            repository.recordQuizScore(currentUserId, category, correctCount, total)
                .onSuccess { showMessage("কুইজ স্কোর সংরক্ষিত হয়েছে (+${correctCount * 10} পয়েন্ট)") }
        }
    }

    fun updatePreferences(language: String? = null, themeMode: String? = null, azanAlertsEnabled: Boolean? = null, displayName: String? = null) {
        viewModelScope.launch {
            repository.updateProfilePreferences(currentUserId, displayName, language, themeMode, azanAlertsEnabled)
                .onSuccess { showMessage("সেটিংস সংরক্ষিত হয়েছে") }
                .onFailure { showMessage("সেটিংস আপডেট ব্যর্থ হয়েছে") }
        }
    }

    // --- ADMIN ACTIONS ---
    fun saveMediaItem(item: MediaCatalogItem, existingId: String? = null) {
        viewModelScope.launch {
            repository.saveMediaItem(item, existingId)
                .onSuccess { showMessage(if (existingId == null) "নতুন কনটেন্ট যুক্ত হয়েছে" else "কনটেন্ট আপডেট হয়েছে") }
                .onFailure { showMessage("সংরক্ষণ ব্যর্থ: অ্যাডমিন অনুমতি প্রয়োজন") }
        }
    }

    fun deleteMediaItem(id: String) {
        viewModelScope.launch {
            repository.deleteCatalogDoc("mediaItems", id)
                .onSuccess { showMessage("কনটেন্ট মুছে ফেলা হয়েছে") }
                .onFailure { showMessage("মুছে ফেলা ব্যর্থ হয়েছে") }
        }
    }

    fun saveDuaItem(item: DuaCatalogItem, existingId: String? = null) {
        viewModelScope.launch {
            repository.saveDuaItem(item, existingId)
                .onSuccess { showMessage("দোয়া সংরক্ষিত হয়েছে") }
                .onFailure { showMessage("সংরক্ষণ ব্যর্থ হয়েছে") }
        }
    }

    fun deleteDuaItem(id: String) {
        viewModelScope.launch {
            repository.deleteCatalogDoc("duas", id)
                .onSuccess { showMessage("দোয়া মুছে ফেলা হয়েছে") }
        }
    }

    fun saveHadithItem(item: HadithCatalogItem, existingId: String? = null) {
        viewModelScope.launch {
            repository.saveHadithItem(item, existingId)
                .onSuccess { showMessage("হাদিস সংরক্ষিত হয়েছে") }
                .onFailure { showMessage("সংরক্ষণ ব্যর্থ হয়েছে") }
        }
    }

    fun deleteHadithItem(id: String) {
        viewModelScope.launch {
            repository.deleteCatalogDoc("hadiths", id)
                .onSuccess { showMessage("হাদিস মুছে ফেলা হয়েছে") }
        }
    }

    fun saveCategory(item: ContentCategory, existingId: String? = null) {
        viewModelScope.launch {
            repository.saveCategory(item, existingId)
                .onSuccess { showMessage("ক্যাটাগরি সংরক্ষিত হয়েছে") }
                .onFailure { showMessage("সংরক্ষণ ব্যর্থ হয়েছে") }
        }
    }

    fun deleteCategory(id: String) {
        viewModelScope.launch {
            repository.deleteCatalogDoc("categories", id)
                .onSuccess { showMessage("ক্যাটাগরি মুছে ফেলা হয়েছে") }
        }
    }

    fun saveBookItem(item: BookCatalogItem, existingId: String? = null) {
        viewModelScope.launch {
            repository.saveBookItem(item, existingId)
                .onSuccess { showMessage("বই সংরক্ষিত হয়েছে") }
                .onFailure { showMessage("সংরক্ষণ ব্যর্থ হয়েছে") }
        }
    }

    fun deleteBookItem(id: String) {
        viewModelScope.launch {
            repository.deleteCatalogDoc("books", id)
                .onSuccess { showMessage("বই মুছে ফেলা হয়েছে") }
        }
    }

    fun seedCatalogToFirestore() {
        if (_isSyncingSeed.value) return
        _isSyncingSeed.value = true
        viewModelScope.launch {
            repository.seedInitialCatalogToFirestore()
                .onSuccess { count ->
                    showMessage(if (count > 0) "Firestore-এ $count টি নতুন কনটেন্ট সিঙ্ক হয়েছে!" else "সব প্রাথমিক কনটেন্ট ইতিমধ্যে Firestore-এ সংরক্ষিত আছে।")
                }
                .onFailure {
                    showMessage("সিঙ্ক ব্যর্থ: অ্যাডমিন অনুমতি প্রয়োজন")
                }
            _isSyncingSeed.value = false
        }
    }

    private fun MediaCatalogItem.toPlayableTrack() = PlayableTrack(
        id = id.ifBlank { title.hashCode().toString() },
        title = title,
        subtitle = subtitle,
        artist = artistOrSpeaker,
        mediaUrl = mediaUrl,
        mediaType = mediaType,
        category = category,
        arabicTitle = arabicTitle,
        durationText = durationText,
        description = description
    )
}
