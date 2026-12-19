package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.prefs.AudioVisualSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundCue {
    TAP, POP, CHIME, SPARKLE, WATER, FLUFF, PAPER, BOING, TRAIN_BELL, RAIN, DISCOVERY, LULLABY
}

/**
 * 100% offline procedural music-box & sound effects engine built on native AudioTrack.
 * Generates soft harmonic tones with zero external audio downloads.
 */
class UniverseAudioEngine(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var settings = AudioVisualSettings()
    private var ambientJob: Job? = null
    private var isForeground = true

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    // Pentatonic dreamy lullaby frequencies (C5..A5..E6)
    private val lullabyNotes = listOf(
        523.25, 659.25, 783.99, 659.25,
        587.33, 698.46, 880.00, 698.46,
        523.25, 587.33, 659.25, 783.99,
        659.25, 523.25, 392.00, 523.25
    )

    fun applySettings(newSettings: AudioVisualSettings) {
        settings = newSettings
        updateAmbientPlayback()
    }

    fun setForeground(active: Boolean) {
        isForeground = active
        updateAmbientPlayback()
    }

    private fun updateAmbientPlayback() {
        val shouldPlay = isForeground && !settings.isMuted && !settings.quietMode &&
            settings.masterVolume > 0.01f && settings.musicVolume > 0.01f
        if (shouldPlay && ambientJob?.isActive != true) {
            ambientJob = scope.launch {
                var idx = 0
                while (isActive) {
                    val freq = lullabyNotes[idx % lullabyNotes.size]
                    val gain = (settings.masterVolume * settings.musicVolume * 0.14f).coerceIn(0f, 0.25f)
                    if (gain > 0.005f) {
                        playTone(freq, durationMs = 1150, volume = gain, decay = 3.2f, harmonic = 0.22f)
                    }
                    idx++
                    delay(1100L)
                }
            }
        } else if (!shouldPlay) {
            ambientJob?.cancel()
            ambientJob = null
        }
    }

    fun playNote(frequencyHz: Double, durationMs: Int = 420) {
        if (settings.isMuted || settings.masterVolume <= 0.01f || settings.sfxVolume <= 0.01f) return
        val quietFactor = if (settings.quietMode) 0.45f else 1f
        val vol = (settings.masterVolume * settings.sfxVolume * quietFactor * 0.28f).coerceIn(0f, 0.45f)
        scope.launch {
            playTone(frequencyHz, durationMs = durationMs, volume = vol, decay = 4.6f, harmonic = 0.25f)
        }
    }

    fun play(cue: SoundCue) {
        if (settings.hapticsEnabled && (cue == SoundCue.POP || cue == SoundCue.DISCOVERY || cue == SoundCue.FLUFF || cue == SoundCue.BOING)) {
            gentleHaptic(if (cue == SoundCue.DISCOVERY) 24L else 12L)
        }
        if (settings.isMuted || settings.masterVolume <= 0.01f || settings.sfxVolume <= 0.01f) return
        val quietFactor = if (settings.quietMode) 0.4f else 1f
        val vol = (settings.masterVolume * settings.sfxVolume * quietFactor * 0.30f).coerceIn(0f, 0.45f)
        scope.launch {
            when (cue) {
                SoundCue.TAP -> playTone(660.0, 120, vol * 0.7f, 12f, 0.1f)
                SoundCue.POP -> playSweep(320.0, 740.0, 140, vol * 0.9f)
                SoundCue.FLUFF -> playSweep(260.0, 420.0, 180, vol * 0.75f)
                SoundCue.BOING -> playSweep(220.0, 520.0, 240, vol * 0.9f)
                SoundCue.WATER -> playSweep(780.0, 440.0, 190, vol * 0.75f)
                SoundCue.PAPER -> playTone(490.0, 95, vol * 0.55f, 16f, 0.35f)
                SoundCue.RAIN -> playTone(1046.5, 160, vol * 0.5f, 10f, 0.2f)
                SoundCue.CHIME -> playTone(784.0, 420, vol * 0.9f, 4.5f, 0.3f)
                SoundCue.LULLABY -> {
                    playTone(523.25, 380, vol * 0.8f, 4.5f, 0.2f)
                    delay(140)
                    playTone(659.25, 450, vol * 0.85f, 4.0f, 0.2f)
                }
                SoundCue.TRAIN_BELL -> {
                    playTone(880.0, 280, vol * 0.75f, 5.5f, 0.25f)
                    delay(160)
                    playTone(880.0, 320, vol * 0.75f, 5.0f, 0.25f)
                }
                SoundCue.SPARKLE -> {
                    playTone(987.77, 180, vol * 0.6f, 7f, 0.3f)
                    delay(70)
                    playTone(1318.5, 280, vol * 0.7f, 6f, 0.3f)
                }
                SoundCue.DISCOVERY -> {
                    val notes = listOf(523.25, 659.25, 783.99, 1046.5)
                    for (n in notes) {
                        playTone(n, 260, vol * 0.75f, 5.5f, 0.25f)
                        delay(85)
                    }
                }
            }
        }
    }

    fun gentleHaptic(durationMs: Long = 14L) {
        if (!settings.hapticsEnabled) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (_: Exception) {
            // Safe fallback if vibrator is unavailable
        }
    }

    private fun playTone(
        freqHz: Double,
        durationMs: Int,
        volume: Float,
        decay: Float,
        harmonic: Float
    ) {
        val sampleRate = 22050
        val count = (sampleRate * durationMs / 1000).coerceAtLeast(256)
        val buffer = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp((-decay * t).toDouble()) * (i / 180.0).coerceAtMost(1.0)
            val s = sin(2.0 * PI * freqHz * t) + harmonic * sin(4.0 * PI * freqHz * t)
            buffer[i] = (s * env * volume * Short.MAX_VALUE * 0.75).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeBuffer(buffer, sampleRate)
    }

    private fun playSweep(startHz: Double, endHz: Double, durationMs: Int, volume: Float) {
        val sampleRate = 22050
        val count = (sampleRate * durationMs / 1000).coerceAtLeast(256)
        val buffer = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val frac = i.toDouble() / count
            val freq = startHz + (endHz - startHz) * frac
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * frac)
            buffer[i] = (sin(phase) * env * volume * Short.MAX_VALUE * 0.8).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeBuffer(buffer, sampleRate)
    }

    private fun writeBuffer(buffer: ShortArray, sampleRate: Int) {
        var track: AudioTrack? = null
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(buffer.size * 2)
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(maxOf(minBuf, buffer.size * 2))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(buffer, 0, buffer.size)
            track.play()
            val waitMs = (buffer.size * 1000L / sampleRate) + 30L
            Thread.sleep(waitMs.coerceAtMost(1400L))
        } catch (_: Exception) {
            // Gracefully ignore audio hardware unavailability
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Exception) {
            }
        }
    }

    fun release() {
        ambientJob?.cancel()
        ambientJob = null
    }
}
