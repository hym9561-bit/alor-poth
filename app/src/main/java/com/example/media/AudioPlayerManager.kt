package com.example.media

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.model.OfflineDownloadInfo
import com.example.model.PlayableTrack
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

data class PlayerUiState(
    val currentTrack: PlayableTrack? = null,
    val queue: List<PlayableTrack> = emptyList(),
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val repeatEnabled: Boolean = false,
    val shuffleEnabled: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val errorMessage: String? = null,
    val isFullPlayerOpen: Boolean = false,
    val activeVideoTrack: PlayableTrack? = null,
    val downloads: List<OfflineDownloadInfo> = emptyList(),
    val downloadingIds: Set<String> = emptySet()
)

class AudioPlayerManager(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val downloadsDir = File(appContext.filesDir, "audio_downloads").apply { mkdirs() }
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var progressJob: Job? = null
    private var pendingPlayAction: (() -> Unit)? = null

    init {
        connectController()
        refreshDownloads()
    }

    private fun connectController() {
        val token = SessionToken(appContext, ComponentName(appContext, AudioPlaybackService::class.java))
        val future = MediaController.Builder(appContext, token).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                try {
                    val mc = future.get()
                    controller = mc
                    attachPlayerListener(mc)
                    pendingPlayAction?.invoke()
                    pendingPlayAction = null
                } catch (e: Exception) {
                    Log.w("AudioPlayer", "Failed connecting MediaController: ${e.message}")
                    _state.update { it.copy(errorMessage = "অডিও প্লেয়ার চালু করা যায়নি") }
                }
            },
            ContextCompat.getMainExecutor(appContext)
        )
    }

    private fun attachPlayerListener(mc: MediaController) {
        mc.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.update { it.copy(isPlaying = isPlaying) }
                if (isPlaying) startProgressLoop() else stopProgressLoop()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                val buffering = playbackState == Player.STATE_BUFFERING
                _state.update {
                    it.copy(
                        isBuffering = buffering,
                        durationMs = mc.duration.coerceAtLeast(0L)
                    )
                }
                if (playbackState == Player.STATE_ENDED) {
                    handleTrackEnded()
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                Log.w("AudioPlayer", "Playback error: ${error.message}")
                _state.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = "অডিও লোড করা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করুন।"
                    )
                }
            }
        })
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                controller?.let { mc ->
                    _state.update {
                        it.copy(
                            positionMs = mc.currentPosition.coerceAtLeast(0L),
                            durationMs = mc.duration.coerceAtLeast(0L)
                        )
                    }
                }
                delay(500L)
            }
        }
    }

    private fun stopProgressLoop() {
        progressJob?.cancel()
        progressJob = null
    }

    fun playTrack(track: PlayableTrack, queue: List<PlayableTrack> = listOf(track)) {
        val safeQueue = if (queue.any { it.id == track.id }) queue else listOf(track) + queue
        _state.update {
            it.copy(
                currentTrack = track,
                queue = safeQueue,
                isBuffering = true,
                errorMessage = null,
                positionMs = 0L,
                durationMs = 0L
            )
        }
        val action = {
            val mc = controller
            if (mc != null) {
                val localFile = getDownloadedFile(track.id)
                val uri = if (localFile.exists() && localFile.length() > 1024L) {
                    Uri.fromFile(localFile)
                } else {
                    Uri.parse(track.mediaUrl)
                }
                val metadata = MediaMetadata.Builder()
                    .setTitle(track.title)
                    .setArtist(track.artist)
                    .setSubtitle(track.subtitle)
                    .build()
                val mediaItem = MediaItem.Builder()
                    .setMediaId(track.id)
                    .setUri(uri)
                    .setMediaMetadata(metadata)
                    .build()
                mc.setMediaItem(mediaItem)
                mc.prepare()
                mc.play()
            }
        }
        if (controller != null) action() else pendingPlayAction = action
    }

    fun togglePlayPause() {
        val mc = controller ?: return
        if (mc.isPlaying) {
            mc.pause()
        } else {
            if (mc.playbackState == Player.STATE_ENDED) {
                mc.seekTo(0L)
            }
            mc.play()
        }
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs.coerceAtLeast(0L))
        _state.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
    }

    fun toggleRepeat() {
        val next = !_state.value.repeatEnabled
        controller?.repeatMode = if (next) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
        _state.update { it.copy(repeatEnabled = next) }
    }

    fun toggleShuffle() {
        _state.update { it.copy(shuffleEnabled = !it.shuffleEnabled) }
    }

    fun setPlaybackSpeed(speed: Float) {
        val safe = speed.coerceIn(0.5f, 2.0f)
        controller?.setPlaybackSpeed(safe)
        _state.update { it.copy(playbackSpeed = safe) }
    }

    fun playOfflineDownload(info: OfflineDownloadInfo) {
        val localFile = File(downloadsDir, info.fileName)
        if (!localFile.exists()) {
            _state.update { it.copy(errorMessage = "ডাউনলোড ফাইলটি পাওয়া যায়নি") }
            refreshDownloads()
            return
        }
        val track = PlayableTrack(
            id = info.id,
            title = info.title,
            subtitle = "অফলাইন সংরক্ষিত",
            artist = info.subtitle,
            mediaUrl = Uri.fromFile(localFile).toString(),
            mediaType = if (info.id.startsWith("surah_")) "surah" else "audio",
            category = "ডাউনলোড"
        )
        playTrack(track, listOf(track))
    }

    fun playNext() {
        val st = _state.value
        val q = st.queue
        if (q.isEmpty()) return
        val currentIdx = q.indexOfFirst { it.id == st.currentTrack?.id }
        val nextTrack = if (st.shuffleEnabled && q.size > 1) {
            val candidates = q.filter { it.id != st.currentTrack?.id }
            candidates.random()
        } else {
            val nextIdx = if (currentIdx < 0 || currentIdx >= q.lastIndex) 0 else currentIdx + 1
            q[nextIdx]
        }
        playTrack(nextTrack, q)
    }

    fun playPrevious() {
        val st = _state.value
        if (st.positionMs > 4000L) {
            seekTo(0L)
            return
        }
        val q = st.queue
        if (q.isEmpty()) return
        val currentIdx = q.indexOfFirst { it.id == st.currentTrack?.id }
        val prevIdx = if (currentIdx <= 0) q.lastIndex else currentIdx - 1
        playTrack(q[prevIdx], q)
    }

    private fun handleTrackEnded() {
        val st = _state.value
        if (st.repeatEnabled && st.currentTrack != null) {
            seekTo(0L)
            controller?.play()
        } else if (st.queue.size > 1) {
            playNext()
        } else {
            _state.update { it.copy(isPlaying = false) }
        }
    }

    fun setFullPlayerOpen(open: Boolean) {
        _state.update { it.copy(isFullPlayerOpen = open) }
    }

    fun openVideoPlayer(track: PlayableTrack?) {
        if (track != null) {
            controller?.pause()
        }
        _state.update { it.copy(activeVideoTrack = track) }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun stopAndClose() {
        controller?.stop()
        _state.update { it.copy(currentTrack = null, isPlaying = false, isFullPlayerOpen = false, positionMs = 0L) }
    }

    // --- OFFLINE DOWNLOAD MANAGER ---
    private fun safeFileName(id: String): String =
        id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80) + ".mp3"

    private fun getDownloadedFile(id: String): File = File(downloadsDir, safeFileName(id))

    fun isDownloaded(id: String): Boolean {
        val f = getDownloadedFile(id)
        return f.exists() && f.length() > 1024L
    }

    fun downloadTrack(track: PlayableTrack, onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        if (track.id in _state.value.downloadingIds) return
        _state.update { it.copy(downloadingIds = it.downloadingIds + track.id) }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                try {
                    val req = Request.Builder().url(track.mediaUrl).build()
                    httpClient.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) {
                            return@withContext Result.failure<Long>(IllegalStateException("HTTP ${resp.code}"))
                        }
                        val target = getDownloadedFile(track.id)
                        val body = resp.body ?: return@withContext Result.failure(IllegalStateException("Empty body"))
                        body.byteStream().use { input ->
                            target.outputStream().use { output ->
                                input.copyTo(output)
                            }
                        }
                        // Save metadata sidecar
                        File(downloadsDir, safeFileName(track.id) + ".meta").writeText("${track.id}|||${track.title}|||${track.artist}")
                        Result.success(target.length())
                    }
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
            _state.update { it.copy(downloadingIds = it.downloadingIds - track.id) }
            refreshDownloads()
            if (result.isSuccess) {
                onResult(true, "ডাউনলোড সম্পন্ন হয়েছে")
            } else {
                onResult(false, "ডাউনলোড ব্যর্থ হয়েছে: ${result.exceptionOrNull()?.message ?: "অজানা ত্রুটি"}")
            }
        }
    }

    fun deleteDownload(id: String) {
        val f = getDownloadedFile(id)
        if (f.exists()) f.delete()
        val meta = File(downloadsDir, safeFileName(id) + ".meta")
        if (meta.exists()) meta.delete()
        refreshDownloads()
    }

    fun refreshDownloads() {
        val items = downloadsDir.listFiles { f -> f.extension == "mp3" && f.length() > 1024L }
            ?.map { mp3 ->
                val metaFile = File(downloadsDir, mp3.name + ".meta")
                val parts = if (metaFile.exists()) metaFile.readText().split("|||") else emptyList()
                OfflineDownloadInfo(
                    id = parts.getOrNull(0) ?: mp3.nameWithoutExtension,
                    title = parts.getOrNull(1) ?: mp3.nameWithoutExtension,
                    subtitle = parts.getOrNull(2) ?: "অফলাইন অডিও",
                    fileName = mp3.name,
                    sizeBytes = mp3.length()
                )
            }.orEmpty()
        _state.update { it.copy(downloads = items) }
    }

    fun release() {
        stopProgressLoop()
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        controller = null
    }
}
