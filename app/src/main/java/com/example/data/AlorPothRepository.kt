package com.example.data

import com.example.model.BOOTSTRAPPED_ADMIN_EMAIL
import com.example.model.BookCatalogItem
import com.example.model.ContentCategory
import com.example.model.DuaCatalogItem
import com.example.model.FavoriteItem
import com.example.model.HadithCatalogItem
import com.example.model.HistoryEntry
import com.example.model.MediaCatalogItem
import com.example.model.QuizScore
import com.example.model.UserPlaylist
import com.example.model.UserProfile
import com.example.model.WatchLaterItem
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AlorPothRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun isCurrentUserAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email == BOOTSTRAPPED_ADMIN_EMAIL
    }

    private fun <T> Flow<T>.logFirestoreErrors(uid: String, op: OperationType, path: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exceptionToLog, op, path)
            }
            throw error
        }

    // --- USER PROFILE ---
    suspend fun ensureUserProfile(): Result<Unit> {
        var path = "users/unknown"
        return try {
            val user = auth.currentUser ?: error("Not signed in")
            val uid = user.uid
            path = "users/$uid"
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to (user.displayName?.takeIf { it.isNotBlank() }?.take(100) ?: "সম্মানিত পাঠক"),
                    "email" to (user.email?.takeIf { it.isNotBlank() }?.take(200) ?: "user@alorpoth.app"),
                    "photoUrl" to user.photoUrl?.toString()?.take(500),
                    "language" to "bn",
                    "themeMode" to "light",
                    "quizPoints" to 0L,
                    "quizPlayed" to 0L,
                    "azanAlertsEnabled" to true,
                    "role" to "user",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(userId, OperationType.GET, path)
        )
    }

    suspend fun updateProfilePreferences(
        userId: String,
        displayName: String? = null,
        language: String? = null,
        themeMode: String? = null,
        azanAlertsEnabled: Boolean? = null
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            displayName?.takeIf { it.isNotBlank() }?.let { updates["displayName"] = it.take(100) }
            if (language == "bn" || language == "en") updates["language"] = language
            if (themeMode in listOf("light", "dark", "system")) updates["themeMode"] = themeMode!!
            azanAlertsEnabled?.let { updates["azanAlertsEnabled"] = it }
            db.collection("users").document(userId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- FAVORITES ---
    fun observeFavorites(userId: String): Flow<List<FavoriteItem>> = flow {
        val path = "users/$userId/favorites"
        emitAll(
            db.collection("users").document(userId).collection("favorites")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FavoriteItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    suspend fun toggleFavorite(
        userId: String,
        itemId: String,
        itemType: String,
        title: String,
        subtitle: String,
        mediaUrl: String? = null,
        currentlyFavorite: Boolean
    ): Result<Boolean> {
        val safeId = sanitizeDocId(itemId)
        val path = "users/$userId/favorites/$safeId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(userId).collection("favorites").document(safeId)
            if (currentlyFavorite) {
                docRef.delete().await()
                Result.success(false)
            } else {
                val allowedType = if (itemType in listOf("surah", "audio", "video", "dua", "hadith", "kids")) itemType else "audio"
                val payload = mapOf(
                    "userId" to uid,
                    "itemId" to safeId,
                    "itemType" to allowedType,
                    "title" to title.take(200).ifBlank { "Untitled" },
                    "subtitle" to subtitle.take(300),
                    "mediaUrl" to mediaUrl?.take(1000),
                    "createdAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- PLAYLISTS ---
    fun observePlaylists(userId: String): Flow<List<UserPlaylist>> = flow {
        val path = "users/$userId/playlists"
        emitAll(
            db.collection("users").document(userId).collection("playlists")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserPlaylist::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    suspend fun createPlaylist(userId: String, name: String): Result<Unit> {
        val path = "users/$userId/playlists"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val trimmed = name.trim().take(100)
            require(trimmed.isNotEmpty()) { "প্লেলিস্টের নাম লিখুন" }
            val docRef = db.collection("users").document(userId).collection("playlists").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "name" to trimmed,
                    "itemIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addItemToPlaylist(userId: String, playlistId: String, itemId: String): Result<Unit> {
        val path = "users/$userId/playlists/$playlistId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(userId).collection("playlists").document(playlistId)
            docRef.update(
                mapOf(
                    "itemIds" to FieldValue.arrayUnion(itemId),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeItemFromPlaylist(userId: String, playlistId: String, itemId: String): Result<Unit> {
        val path = "users/$userId/playlists/$playlistId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(userId).collection("playlists").document(playlistId)
            docRef.update(
                mapOf(
                    "itemIds" to FieldValue.arrayRemove(itemId),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePlaylist(userId: String, playlistId: String): Result<Unit> {
        val path = "users/$userId/playlists/$playlistId"
        return try {
            requireUserId()
            db.collection("users").document(userId).collection("playlists").document(playlistId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- HISTORY ---
    fun observeHistory(userId: String): Flow<List<HistoryEntry>> = flow {
        val path = "users/$userId/history"
        emitAll(
            db.collection("users").document(userId).collection("history")
                .snapshots()
                .map { snap ->
                    snap.toObjects(HistoryEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.watchedAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    suspend fun recordHistory(
        userId: String,
        itemId: String,
        itemType: String,
        title: String,
        subtitle: String
    ): Result<Unit> {
        val safeId = sanitizeDocId(itemId)
        val path = "users/$userId/history/$safeId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val allowedType = if (itemType in listOf("surah", "audio", "video", "kids", "waz")) itemType else "audio"
            val docRef = db.collection("users").document(userId).collection("history").document(safeId)
            val payload = mapOf(
                "userId" to uid,
                "itemId" to safeId,
                "itemType" to allowedType,
                "title" to title.take(200).ifBlank { "Untitled" },
                "subtitle" to subtitle.take(300),
                "watchedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- WATCH LATER ---
    fun observeWatchLater(userId: String): Flow<List<WatchLaterItem>> = flow {
        val path = "users/$userId/watchLater"
        emitAll(
            db.collection("users").document(userId).collection("watchLater")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WatchLaterItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    suspend fun toggleWatchLater(
        userId: String,
        itemId: String,
        title: String,
        subtitle: String,
        mediaUrl: String?,
        currentlySaved: Boolean
    ): Result<Boolean> {
        val safeId = sanitizeDocId(itemId)
        val path = "users/$userId/watchLater/$safeId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(userId).collection("watchLater").document(safeId)
            if (currentlySaved) {
                docRef.delete().await()
                Result.success(false)
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "itemId" to safeId,
                        "title" to title.take(200).ifBlank { "Untitled" },
                        "subtitle" to subtitle.take(300),
                        "mediaUrl" to mediaUrl?.take(1000),
                        "createdAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                ).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- QUIZ SCORES ---
    fun observeQuizScores(userId: String): Flow<List<QuizScore>> = flow {
        val path = "users/$userId/quizScores"
        emitAll(
            db.collection("users").document(userId).collection("quizScores")
                .snapshots()
                .map { snap ->
                    snap.toObjects(QuizScore::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    suspend fun recordQuizScore(
        userId: String,
        category: String,
        correctCount: Int,
        totalQuestions: Int
    ): Result<Unit> {
        val path = "users/$userId/quizScores"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val pointsEarned = (correctCount * 10).toLong().coerceIn(0L, 500L)
            val scoreRef = db.collection("users").document(userId).collection("quizScores").document()
            scoreRef.set(
                mapOf(
                    "userId" to uid,
                    "category" to category.take(100).ifBlank { "সাধারণ জ্ঞান" },
                    "score" to pointsEarned,
                    "totalQuestions" to totalQuestions.toLong().coerceIn(1L, 100L),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("users").document(userId).update(
                mapOf(
                    "quizPoints" to FieldValue.increment(pointsEarned),
                    "quizPlayed" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- SHARED CATALOG (Published filter aligned with firestore.rules) ---
    private fun catalogQuery(collectionName: String, includeDrafts: Boolean): Query {
        val col = db.collection(collectionName)
        return if (includeDrafts && isCurrentUserAdmin()) col else col.whereEqualTo("published", true)
    }

    fun observeMediaCatalog(userId: String, includeDrafts: Boolean = false): Flow<List<MediaCatalogItem>> = flow {
        emitAll(
            catalogQuery("mediaItems", includeDrafts).snapshots()
                .map { snap ->
                    snap.toObjects(MediaCatalogItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, "mediaItems")
        )
    }

    fun observeDuasCatalog(userId: String, includeDrafts: Boolean = false): Flow<List<DuaCatalogItem>> = flow {
        emitAll(
            catalogQuery("duas", includeDrafts).snapshots()
                .map { snap ->
                    snap.toObjects(DuaCatalogItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, "duas")
        )
    }

    fun observeHadithsCatalog(userId: String, includeDrafts: Boolean = false): Flow<List<HadithCatalogItem>> = flow {
        emitAll(
            catalogQuery("hadiths", includeDrafts).snapshots()
                .map { snap ->
                    snap.toObjects(HadithCatalogItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, "hadiths")
        )
    }

    fun observeCategoriesCatalog(userId: String, includeDrafts: Boolean = false): Flow<List<ContentCategory>> = flow {
        emitAll(
            catalogQuery("categories", includeDrafts).snapshots()
                .map { snap ->
                    snap.toObjects(ContentCategory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .logFirestoreErrors(userId, OperationType.LIST, "categories")
        )
    }

    fun observeBooksCatalog(userId: String, includeDrafts: Boolean = false): Flow<List<BookCatalogItem>> = flow {
        emitAll(
            catalogQuery("books", includeDrafts).snapshots()
                .map { snap ->
                    snap.toObjects(BookCatalogItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, "books")
        )
    }

    // --- ADMIN CRUD ---
    fun observeAllUsersForAdmin(userId: String): Flow<List<UserProfile>> = flow {
        if (!isCurrentUserAdmin()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("users").snapshots()
                .map { snap -> snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(userId, OperationType.LIST, "users")
        )
    }

    suspend fun saveMediaItem(item: MediaCatalogItem, existingId: String? = null): Result<Unit> {
        var path = "mediaItems"
        return try {
            val uid = requireUserId()
            val ref = if (existingId.isNullOrBlank()) db.collection("mediaItems").document() else db.collection("mediaItems").document(existingId)
            path = ref.path
            val base = mapOf(
                "title" to item.title.trim().take(200),
                "subtitle" to item.subtitle.trim().take(300),
                "arabicTitle" to item.arabicTitle?.trim()?.takeIf { it.isNotEmpty() }?.take(200),
                "category" to item.category.trim().take(100),
                "mediaType" to item.mediaType,
                "artistOrSpeaker" to item.artistOrSpeaker.trim().take(150),
                "mediaUrl" to item.mediaUrl.trim().take(1000),
                "thumbnailUrl" to item.thumbnailUrl?.trim()?.takeIf { it.isNotEmpty() }?.take(1000),
                "durationText" to item.durationText?.trim()?.takeIf { it.isNotEmpty() }?.take(40),
                "description" to item.description?.trim()?.takeIf { it.isNotEmpty() }?.take(2000),
                "featured" to item.featured,
                "published" to item.published,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            if (existingId.isNullOrBlank()) {
                ref.set(base + mapOf("createdBy" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                ref.update(base).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCatalogDoc(collection: String, docId: String): Result<Unit> {
        val path = "$collection/$docId"
        return try {
            requireUserId()
            db.collection(collection).document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveDuaItem(item: DuaCatalogItem, existingId: String? = null): Result<Unit> {
        var path = "duas"
        return try {
            val uid = requireUserId()
            val ref = if (existingId.isNullOrBlank()) db.collection("duas").document() else db.collection("duas").document(existingId)
            path = ref.path
            val base = mapOf(
                "title" to item.title.trim().take(200),
                "category" to item.category.trim().take(100),
                "arabicText" to item.arabicText.trim().take(2000),
                "pronunciationBn" to item.pronunciationBn.trim().take(2000),
                "meaningBn" to item.meaningBn.trim().take(2000),
                "reference" to item.reference.trim().take(200),
                "published" to item.published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingId.isNullOrBlank()) {
                ref.set(base + mapOf("createdBy" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                ref.update(base).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveHadithItem(item: HadithCatalogItem, existingId: String? = null): Result<Unit> {
        var path = "hadiths"
        return try {
            val uid = requireUserId()
            val ref = if (existingId.isNullOrBlank()) db.collection("hadiths").document() else db.collection("hadiths").document(existingId)
            path = ref.path
            val base = mapOf(
                "title" to item.title.trim().take(200),
                "bookName" to item.bookName.trim().take(120),
                "narrator" to item.narrator.trim().take(200),
                "arabicText" to item.arabicText?.trim()?.takeIf { it.isNotEmpty() }?.take(2000),
                "translationBn" to item.translationBn.trim().take(4000),
                "reference" to item.reference.trim().take(200),
                "published" to item.published,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            if (existingId.isNullOrBlank()) {
                ref.set(base + mapOf("createdBy" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                ref.update(base).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveCategory(item: ContentCategory, existingId: String? = null): Result<Unit> {
        var path = "categories"
        return try {
            val uid = requireUserId()
            val ref = if (existingId.isNullOrBlank()) db.collection("categories").document() else db.collection("categories").document(existingId)
            path = ref.path
            val base = mapOf(
                "nameBn" to item.nameBn.trim().take(100),
                "nameEn" to item.nameEn.trim().take(100),
                "sectionType" to item.sectionType,
                "sortOrder" to item.sortOrder.coerceIn(0L, 1000L),
                "published" to item.published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingId.isNullOrBlank()) {
                ref.set(base + mapOf("createdBy" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                ref.update(base).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveBookItem(item: BookCatalogItem, existingId: String? = null): Result<Unit> {
        var path = "books"
        return try {
            val uid = requireUserId()
            val ref = if (existingId.isNullOrBlank()) db.collection("books").document() else db.collection("books").document(existingId)
            path = ref.path
            val base = mapOf(
                "bookTitleBn" to item.bookTitleBn.trim().take(200),
                "authorBn" to item.authorBn.trim().take(150),
                "chapterTitleBn" to item.chapterTitleBn.trim().take(200),
                "contentBn" to item.contentBn.trim().take(8000),
                "categoryBn" to item.categoryBn.trim().take(100).ifBlank { "ইসলামিক বই" },
                "published" to item.published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingId.isNullOrBlank()) {
                ref.set(base + mapOf("createdBy" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                ref.update(base).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /**
     * Idempotent admin-only seeding of initial verified Islamic catalog into Cloud Firestore.
     * Existing documents are skipped so admin edits are never overwritten.
     */
    suspend fun seedInitialCatalogToFirestore(): Result<Int> {
        return try {
            val uid = requireUserId()
            if (!isCurrentUserAdmin()) {
                return Result.failure(IllegalAccessException("অ্যাডমিন অনুমতি প্রয়োজন"))
            }
            var added = 0

            val mediaSeed = IslamicSeedData.gojolAndNasheedTracks +
                IslamicSeedData.wazAndBayanTracks +
                IslamicSeedData.kidsCartoonTracks +
                IslamicSeedData.videoLibraryTracks
            for (t in mediaSeed) {
                val docId = sanitizeDocId(t.id)
                val ref = db.collection("mediaItems").document(docId)
                if (!ref.get().await().exists()) {
                    val safeType = if (t.mediaType in listOf("quran", "gojol", "nasheed", "hamd", "naat", "waz", "kids", "video", "short")) t.mediaType else "gojol"
                    val payload = mapOf(
                        "title" to t.title.take(200),
                        "subtitle" to t.subtitle.take(300),
                        "arabicTitle" to t.arabicTitle?.take(200),
                        "category" to t.category.ifBlank { "সাধারণ" }.take(100),
                        "mediaType" to safeType,
                        "artistOrSpeaker" to t.artist.take(150),
                        "mediaUrl" to t.mediaUrl.take(1000),
                        "durationText" to t.durationText?.take(40),
                        "description" to t.description?.take(2000),
                        "featured" to (docId in setOf("gojol_1", "waz_1", "kids_1", "vid_1")),
                        "published" to true,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                    ref.set(payload).await()
                    added++
                }
            }

            for (d in IslamicLearningSeed.seedDuas) {
                val docId = sanitizeDocId(d.id)
                val ref = db.collection("duas").document(docId)
                if (!ref.get().await().exists()) {
                    ref.set(
                        mapOf(
                            "title" to d.title.take(200),
                            "category" to d.category.take(100),
                            "arabicText" to d.arabicText.take(2000),
                            "pronunciationBn" to d.pronunciationBn.take(2000),
                            "meaningBn" to d.meaningBn.take(2000),
                            "reference" to d.reference.take(200),
                            "published" to true,
                            "createdBy" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    added++
                }
            }

            for (h in IslamicLearningSeed.seedHadiths) {
                val docId = sanitizeDocId(h.id)
                val ref = db.collection("hadiths").document(docId)
                if (!ref.get().await().exists()) {
                    val payload = mapOf(
                        "title" to h.title.take(200),
                        "bookName" to h.bookName.take(120),
                        "narrator" to h.narrator.take(200),
                        "arabicText" to h.arabicText?.take(2000),
                        "translationBn" to h.translationBn.take(4000),
                        "reference" to h.reference.take(200),
                        "published" to true,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                    ref.set(payload).await()
                    added++
                }
            }

            for (b in IslamicLearningSeed.islamicBooks) {
                val docId = sanitizeDocId(b.id)
                val ref = db.collection("books").document(docId)
                if (!ref.get().await().exists()) {
                    ref.set(
                        mapOf(
                            "bookTitleBn" to b.bookTitleBn.take(200),
                            "authorBn" to b.authorBn.take(150),
                            "chapterTitleBn" to b.chapterTitleBn.take(200),
                            "contentBn" to b.contentBn.take(8000),
                            "categoryBn" to b.categoryBn.take(100),
                            "published" to true,
                            "createdBy" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    added++
                }
            }

            val seedCats = listOf(
                Triple("cat_quran", "কুরআন তিলাওয়াত" to "Quran Recitation", "quran" to 1L),
                Triple("cat_gojol", "গজল ও নাশিদ" to "Gojol & Nasheed", "gojol" to 2L),
                Triple("cat_waz", "ওয়াজ ও বয়ান" to "Waz & Lectures", "waz" to 3L),
                Triple("cat_kids", "শিশুদের কার্টুন" to "Kids Cartoons", "kids" to 4L),
                Triple("cat_video", "ইসলামিক ভিডিও" to "Islamic Videos", "video" to 5L),
                Triple("cat_dua", "দোয়া ও আমল" to "Dua & Amal", "dua" to 6L),
                Triple("cat_hadith", "হাদিস ও বই" to "Hadith & Books", "hadith" to 7L)
            )
            for ((catId, names, sectionOrder) in seedCats) {
                val ref = db.collection("categories").document(catId)
                if (!ref.get().await().exists()) {
                    ref.set(
                        mapOf(
                            "nameBn" to names.first,
                            "nameEn" to names.second,
                            "sectionType" to sectionOrder.first,
                            "sortOrder" to sectionOrder.second,
                            "published" to true,
                            "createdBy" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    added++
                }
            }

            Result.success(added)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seedCatalog")
            Result.failure(e)
        }
    }

    private fun sanitizeDocId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        return cleaned.take(128).ifBlank { "item_0" }
    }
}
