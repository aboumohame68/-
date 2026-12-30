package com.example.services

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.OpenableColumns
import com.example.model.CustomMusicTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.random.Random

data class MusicPlayerState(
    val currentTrackId: String? = null,
    val isPlaying: Boolean = false,
    val repeatEnabled: Boolean = false,
    val shuffleEnabled: Boolean = false,
)

/**
 * Zero-permission persistent local audio importer & playlist player (MP3/M4A/WAV/OGG)
 * plus lightweight system SFX tone generator and safe haptic feedback engine.
 */
class LocalMusicAndFeedbackService(private val context: Context) {

    private val musicDir: File
        get() = File(context.filesDir, "music").also { if (!it.exists()) it.mkdirs() }

    private var mediaPlayer: MediaPlayer? = null
    private var toneGenerator: ToneGenerator? = null
    private var currentTracks: List<CustomMusicTrack> = emptyList()
    private var currentVolume: Float = 0.55f
    private var isMuted: Boolean = false

    private val _playerState = MutableStateFlow(MusicPlayerState())
    val playerState: StateFlow<MusicPlayerState> = _playerState.asStateFlow()

    private val supportedExtensions = setOf("mp3", "m4a", "wav", "ogg", "aac", "flac")

    fun syncTracks(tracks: List<CustomMusicTrack>) {
        currentTracks = tracks
        val curId = _playerState.value.currentTrackId
        if (curId != null && tracks.none { it.id == curId }) {
            stopAndReleasePlayer()
            _playerState.update { it.copy(currentTrackId = tracks.firstOrNull()?.id, isPlaying = false) }
        } else if (curId == null && tracks.isNotEmpty()) {
            _playerState.update { it.copy(currentTrackId = tracks.first().id) }
        }
    }

    /**
     * Copies selected SAF audio files permanently into internal storage (`filesDir/music/`).
     * Requires zero broad storage permissions!
     */
    suspend fun importAudioUris(uris: List<Uri>): List<CustomMusicTrack> = withContext(Dispatchers.IO) {
        val imported = mutableListOf<CustomMusicTrack>()
        uris.forEach { uri ->
            runCatching {
                val rawName = queryDisplayName(uri) ?: "track_${System.currentTimeMillis()}.mp3"
                val ext = rawName.substringAfterLast('.', "mp3").lowercase()
                if (ext !in supportedExtensions) {
                    val mime = context.contentResolver.getType(uri)?.lowercase().orEmpty()
                    if (!mime.startsWith("audio/")) return@runCatching
                }
                val safeExt = if (ext in supportedExtensions) ext else "mp3"
                val id = "trk_${UUID.randomUUID().toString().take(8)}"
                val outFile = File(musicDir, "$id.$safeExt")

                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(outFile).use { output ->
                        input.copyTo(output, bufferSize = 16 * 1024)
                    }
                } ?: return@runCatching

                if (outFile.length() < 128L) {
                    outFile.delete()
                    return@runCatching
                }

                val durationSec = extractDurationSeconds(outFile.absolutePath)
                val cleanTitle = rawName.substringBeforeLast('.').ifBlank { "مقطع رياضي" }.take(60)
                imported += CustomMusicTrack(
                    id = id,
                    title = cleanTitle,
                    filePath = outFile.absolutePath,
                    durationSec = durationSec,
                )
            }
        }
        imported
    }

    fun deleteTrackFile(track: CustomMusicTrack) {
        runCatching { File(track.filePath).takeIf { it.exists() }?.delete() }
        if (_playerState.value.currentTrackId == track.id) {
            stopAndReleasePlayer()
        }
    }

    fun applyVolume(volume: Float, muted: Boolean) {
        currentVolume = volume.coerceIn(0f, 1f)
        isMuted = muted
        val eff = if (muted) 0f else currentVolume
        runCatching { mediaPlayer?.setVolume(eff, eff) }
    }

    fun playTrack(trackId: String) {
        val track = currentTracks.firstOrNull { it.id == trackId } ?: return
        val file = File(track.filePath)
        if (!file.exists()) return
        runCatching {
            stopAndReleasePlayer()
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                setDataSource(file.absolutePath)
                val eff = if (isMuted) 0f else currentVolume
                setVolume(eff, eff)
                setOnCompletionListener {
                    playNext(autoTriggered = true)
                }
                setOnErrorListener { _, _, _ ->
                    stopAndReleasePlayer()
                    _playerState.update { it.copy(isPlaying = false) }
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = player
            _playerState.update { it.copy(currentTrackId = track.id, isPlaying = true) }
        }.onFailure {
            stopAndReleasePlayer()
            _playerState.update { it.copy(isPlaying = false) }
        }
    }

    fun togglePlayPause() {
        val state = _playerState.value
        val player = mediaPlayer
        if (player != null && state.currentTrackId != null) {
            runCatching {
                if (player.isPlaying) {
                    player.pause()
                    _playerState.update { it.copy(isPlaying = false) }
                } else {
                    val eff = if (isMuted) 0f else currentVolume
                    player.setVolume(eff, eff)
                    player.start()
                    _playerState.update { it.copy(isPlaying = true) }
                }
            }
        } else {
            val targetId = state.currentTrackId ?: currentTracks.firstOrNull()?.id ?: return
            playTrack(targetId)
        }
    }

    fun pauseIfPlaying() {
        runCatching {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
                _playerState.update { it.copy(isPlaying = false) }
            }
        }
    }

    fun playNext(autoTriggered: Boolean = false) {
        if (currentTracks.isEmpty()) return
        val state = _playerState.value
        if (autoTriggered && state.repeatEnabled && state.currentTrackId != null) {
            playTrack(state.currentTrackId)
            return
        }
        val curIdx = currentTracks.indexOfFirst { it.id == state.currentTrackId }.coerceAtLeast(0)
        val nextTrack = if (state.shuffleEnabled && currentTracks.size > 1) {
            val candidates = currentTracks.filterIndexed { i, _ -> i != curIdx }
            candidates[Random.nextInt(candidates.size)]
        } else {
            currentTracks[(curIdx + 1) % currentTracks.size]
        }
        playTrack(nextTrack.id)
    }

    fun playPrevious() {
        if (currentTracks.isEmpty()) return
        val state = _playerState.value
        val curIdx = currentTracks.indexOfFirst { it.id == state.currentTrackId }.coerceAtLeast(0)
        val prevIdx = if (curIdx - 1 < 0) currentTracks.lastIndex else curIdx - 1
        playTrack(currentTracks[prevIdx].id)
    }

    fun toggleRepeat() {
        _playerState.update { it.copy(repeatEnabled = !it.repeatEnabled) }
    }

    fun toggleShuffle() {
        _playerState.update { it.copy(shuffleEnabled = !it.shuffleEnabled) }
    }

    fun stopAndReleasePlayer() {
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
        _playerState.update { it.copy(isPlaying = false) }
    }

    // --- Lightweight SFX & Haptics ---

    fun playSetCompleteFeedback(sfxEnabled: Boolean, hapticsEnabled: Boolean, muted: Boolean) {
        if (sfxEnabled && !muted) playTone(ToneGenerator.TONE_PROP_ACK, 120)
        if (hapticsEnabled) vibratePulse(40L)
    }

    fun playRestFinishedFeedback(sfxEnabled: Boolean, hapticsEnabled: Boolean, muted: Boolean) {
        if (sfxEnabled && !muted) playTone(ToneGenerator.TONE_PROP_BEEP2, 160)
        if (hapticsEnabled) vibratePulse(65L)
    }

    fun playWorkoutCompleteFeedback(sfxEnabled: Boolean, hapticsEnabled: Boolean, muted: Boolean) {
        if (sfxEnabled && !muted) playTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 260)
        if (hapticsEnabled) vibratePattern(longArrayOf(0L, 60L, 70L, 120L))
    }

    fun playMetronomeTick(enabled: Boolean, muted: Boolean) {
        if (enabled && !muted) playTone(ToneGenerator.TONE_PROP_BEEP, 35)
    }

    private fun playTone(toneType: Int, durationMs: Int) {
        runCatching {
            if (toneGenerator == null) {
                toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 55)
            }
            toneGenerator?.startTone(toneType, durationMs)
        }
    }

    private fun vibratePulse(ms: Long) {
        runCatching {
            val vib = getVibrator() ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(ms)
            }
        }
    }

    private fun vibratePattern(pattern: LongArray) {
        runCatching {
            val vib = getVibrator() ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(pattern, -1)
            }
        }
    }

    private fun getVibrator(): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private fun queryDisplayName(uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull()

    private fun extractDurationSeconds(path: String): Int = runCatching {
        val mmr = MediaMetadataRetriever()
        try {
            mmr.setDataSource(path)
            val ms = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            (ms / 1000L).toInt().coerceAtLeast(0)
        } finally {
            mmr.release()
        }
    }.getOrDefault(0)

    fun releaseAll() {
        stopAndReleasePlayer()
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }
}
