package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val BOOTSTRAPPED_ADMIN_EMAIL = "hym9561@gmail.com"

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

// --- FIRESTORE MODELS (Strict parity with firestore.rules) ---

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val language: String = "bn",
    val themeMode: String = "light",
    val quizPoints: Long = 0L,
    val quizPlayed: Long = 0L,
    val azanAlertsEnabled: Boolean = true,
    val role: String = "user",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemId: String = "",
    val itemType: String = "audio",
    val title: String = "",
    val subtitle: String = "",
    val mediaUrl: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserPlaylist(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val itemIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HistoryEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemId: String = "",
    val itemType: String = "audio",
    val title: String = "",
    val subtitle: String = "",
    @ServerTimestamp val watchedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WatchLaterItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val mediaUrl: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizScore(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "",
    val score: Long = 0L,
    val totalQuestions: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MediaCatalogItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val arabicTitle: String? = null,
    val category: String = "",
    val mediaType: String = "gojol",
    val artistOrSpeaker: String = "",
    val mediaUrl: String = "",
    val thumbnailUrl: String? = null,
    val durationText: String? = null,
    val description: String? = null,
    val featured: Boolean = false,
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DuaCatalogItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "",
    val arabicText: String = "",
    val pronunciationBn: String = "",
    val meaningBn: String = "",
    val reference: String = "",
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HadithCatalogItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val bookName: String = "",
    val narrator: String = "",
    val arabicText: String? = null,
    val translationBn: String = "",
    val reference: String = "",
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ContentCategory(
    @DocumentId val id: String = "",
    val nameBn: String = "",
    val nameEn: String = "",
    val sectionType: String = "gojol",
    val sortOrder: Long = 0L,
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookCatalogItem(
    @DocumentId val id: String = "",
    val bookTitleBn: String = "",
    val authorBn: String = "",
    val chapterTitleBn: String = "",
    val contentBn: String = "",
    val categoryBn: String = "ইসলামিক বই",
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// --- DOMAIN MODELS FOR RICH BUNDLED & API DATA ---

data class QariInfo(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val serverBaseUrl: String,
    val usePaddedThreeDigits: Boolean = true
) {
    fun buildSurahUrl(surahNumber: Int): String {
        return if (usePaddedThreeDigits) {
            val padded = surahNumber.toString().padStart(3, '0')
            "$serverBaseUrl/$padded.mp3"
        } else {
            "$serverBaseUrl/$surahNumber.mp3"
        }
    }
}

data class SurahInfo(
    val number: Int,
    val nameBn: String,
    val nameAr: String,
    val nameEn: String,
    val meaningBn: String,
    val ayahCount: Int,
    val revelationTypeBn: String
)

data class AyahDisplay(
    val numberInSurah: Int,
    val arabic: String,
    val transliteration: String,
    val translationBn: String
)

data class PlayableTrack(
    val id: String,
    val title: String,
    val subtitle: String,
    val artist: String,
    val mediaUrl: String,
    val mediaType: String, // surah, gojol, nasheed, hamd, naat, waz, kids, video, short
    val category: String = "",
    val arabicTitle: String? = null,
    val durationText: String? = null,
    val description: String? = null
)

data class LearningStep(
    val id: String,
    val stepNumber: Int,
    val titleBn: String,
    val titleEn: String,
    val arabicText: String? = null,
    val pronunciationBn: String? = null,
    val detailBn: String,
    val detailEn: String,
    val badge: String? = null,
    val videoTrackId: String? = null
)

data class IslamicBookChapter(
    val id: String,
    val bookTitleBn: String,
    val authorBn: String,
    val chapterTitleBn: String,
    val contentBn: String,
    val categoryBn: String
)

data class QuizQuestion(
    val id: String,
    val categoryBn: String,
    val questionBn: String,
    val optionsBn: List<String>,
    val correctIndex: Int,
    val explanationBn: String
)

data class PrayerSchedule(
    val locationLabel: String,
    val latitude: Double,
    val longitude: Double,
    val dateText: String,
    val hijriDateBn: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val sehriEnd: String,
    val iftar: String,
    val nextPrayerNameBn: String,
    val nextPrayerTime: String,
    val sourceLabel: String
)

data class OfflineDownloadInfo(
    val id: String,
    val title: String,
    val subtitle: String,
    val fileName: String,
    val sizeBytes: Long
)
