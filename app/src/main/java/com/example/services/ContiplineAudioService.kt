package com.example.services

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.model.AudioChannel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Persistent motivational audio service using procedural PCM beat synthesis offline,
 * with clean `streamUrlPlaceholder` drop-in hooks for royalty-free MP3 tracks later.
 * Supports automatic volume ducking during rest beeps, rep ticks, and Coach alerts.
 */
class ContiplineAudioService(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050

    val channels: List<AudioChannel> = listOf(
        AudioChannel(
            id = "heavy_iron",
            titleEn = "Heavy Iron / Beast Mode",
            titleAr = "الحديد الثقيل",
            subtitleEn = "128 BPM industrial pulse",
            subtitleAr = "إيقاع صناعي 128 BPM",
            bpm = 128,
            streamUrlPlaceholder = "assets/audio/heavy_iron.mp3",
        ),
        AudioChannel(
            id = "discipline_focus",
            titleEn = "Discipline Focus",
            titleAr = "تركيز الانضباط",
            subtitleEn = "92 BPM deep bronze drone",
            subtitleAr = "نبض عميق للتركيز 92 BPM",
            bpm = 92,
            streamUrlPlaceholder = "assets/audio/discipline_focus.mp3",
        ),
        AudioChannel(
            id = "hiit_surge",
            titleEn = "HIIT Surge",
            titleAr = "اندفاع الكارديو",
            subtitleEn = "144 BPM high-drive cadence",
            subtitleAr = "سرعة عالية 144 BPM",
            bpm = 144,
            streamUrlPlaceholder = "assets/audio/hiit_surge.mp3",
        ),
        AudioChannel(
            id = "recovery_stretch",
            titleEn = "Recovery & Stretch",
            titleAr = "استشفاء ومرونة",
            subtitleEn = "64 BPM calm breathing bed",
            subtitleAr = "هدوء للتنفس والإطالة 64 BPM",
            bpm = 64,
            streamUrlPlaceholder = "assets/audio/recovery_stretch.mp3",
        ),
        AudioChannel(
            id = "sfx_only",
            titleEn = "No Music / SFX Only",
            titleAr = "مؤثرات وتنبيهات فقط",
            subtitleEn = "Pure metallic cues & rest timer",
            subtitleAr = "تنبيهات المؤقت والنقرات فقط",
            bpm = 0,
            isSfxOnly = true,
        ),
    )

    @Volatile var isMuted: Boolean = false
    @Volatile var masterVolume: Float = 0.55f
    @Volatile var autoDuck: Boolean = true
    @Volatile private var duckMultiplier: Float = 1f

    private var loopJob: Job? = null
    private var playingChannel: AudioChannel? = null

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private val clickPcm: ShortArray by lazy { synthTone(freqA = 1480.0, freqB = 2720.0, sec = 0.06, decay = 58.0, gain = 0.34) }
    private val cueBeepPcm: ShortArray by lazy { synthTone(freqA = 880.0, freqB = 1320.0, sec = 0.14, decay = 18.0, gain = 0.45) }
    private val finishChordPcm: ShortArray by lazy { synthTone(freqA = 523.25, freqB = 783.99, sec = 0.28, decay = 10.0, gain = 0.48) }

    fun startChannel(channel: AudioChannel, loop: Boolean, onBeatProgress: (Float) -> Unit) {
        stopMusic()
        playingChannel = channel
        if (channel.isSfxOnly || channel.bpm <= 0) {
            onBeatProgress(0f)
            return
        }
        val beatMs = (60_000L / channel.bpm).coerceAtLeast(250L)
        val beatPcm = synthBeat(channel.id)
        loopJob = scope.launch {
            var step = 0
            while (true) {
                val progress = ((step % 16) / 16f)
                onBeatProgress(progress)
                if (!isMuted && masterVolume > 0.02f) {
                    val effectiveVol = (masterVolume * duckMultiplier).coerceIn(0f, 1f)
                    playPcm(beatPcm, effectiveVol)
                }
                step++
                delay(beatMs)
                if (!loop && step >= 16) break
            }
        }
    }

    fun stopMusic() {
        loopJob?.cancel()
        loopJob = null
        playingChannel = null
    }

    fun playClick() {
        vibrate(14L, 85)
        if (isMuted) return
        scope.launch { playPcm(clickPcm, masterVolume.coerceAtLeast(0.25f)) }
    }

    fun playRestBeepDucking() {
        vibrate(42L, 165)
        if (isMuted) return
        scope.launch {
            duckTemporarily()
            playPcm(cueBeepPcm, 0.75f)
        }
    }

    fun playCoachCueDucking() {
        vibrate(55L, 180)
        if (isMuted) return
        scope.launch {
            duckTemporarily()
            playPcm(finishChordPcm, 0.72f)
        }
    }

    private suspend fun duckTemporarily() {
        if (!autoDuck) return
        duckMultiplier = 0.22f
        delay(650L)
        duckMultiplier = 1f
    }

    private fun vibrate(ms: Long, amp: Int) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(ms, amp.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(ms)
            }
        }
    }

    private fun playPcm(samples: ShortArray, volume: Float) {
        runCatching {
            val scaled = if (volume >= 0.98f) samples else ShortArray(samples.size) { i ->
                (samples[i] * volume).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes((scaled.size * 2).coerceAtLeast(1024))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(scaled, 0, scaled.size)
            track.play()
            Thread.sleep((scaled.size * 1000L / sampleRate) + 25L)
            track.stop()
            track.release()
        }
    }

    private fun synthTone(freqA: Double, freqB: Double, sec: Double, decay: Double, gain: Double): ShortArray {
        val count = (sampleRate * sec).toInt()
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val env = exp(-t * decay)
            val s = (sin(2 * PI * freqA * t) * 0.55 + sin(2 * PI * freqB * t) * 0.45) * env * gain * Short.MAX_VALUE
            s.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun synthBeat(channelId: String): ShortArray {
        val sec = when (channelId) {
            "recovery_stretch" -> 0.42
            "discipline_focus" -> 0.28
            else -> 0.18
        }
        val count = (sampleRate * sec).toInt()
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val wave = when (channelId) {
                "heavy_iron" -> exp(-t * 22.0) * (sin(2 * PI * (68.0 - t * 90.0) * t) * 0.8 + sin(2 * PI * 140.0 * t) * 0.2)
                "hiit_surge" -> exp(-t * 26.0) * (sin(2 * PI * (92.0 - t * 140.0) * t) * 0.75 + sin(2 * PI * 280.0 * t) * 0.25)
                "recovery_stretch" -> exp(-t * 6.0) * (sin(2 * PI * 174.0 * t) * 0.45 + sin(2 * PI * 261.6 * t) * 0.35)
                else -> exp(-t * 10.0) * (sin(2 * PI * 110.0 * t) * 0.65 + sin(2 * PI * 165.0 * t) * 0.25)
            }
            (wave * 0.42 * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }
}
