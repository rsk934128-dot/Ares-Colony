package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundCue {
    TAP,
    BUILD,
    UPGRADE,
    SALVAGE,
    TECH_UNLOCK,
    ALERT,
    MILESTONE,
    SUPPLY_POD,
    ERROR
}

/**
 * Lightweight zero-asset PCM sound synthesizer and haptic controller.
 * Safely degrades on devices without audio output or vibrator hardware.
 */
class ColonyFeedback(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var hapticsEnabled: Boolean = true

    fun play(cue: SoundCue) {
        if (hapticsEnabled) vibrateFor(cue)
        if (soundEnabled) {
            scope.launch {
                runCatching { playToneSequence(cue) }
            }
        }
    }

    private fun vibrateFor(cue: SoundCue) {
        runCatching {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() != true) return

            val durationMs = when (cue) {
                SoundCue.TAP -> 14L
                SoundCue.BUILD, SoundCue.UPGRADE, SoundCue.TECH_UNLOCK -> 32L
                SoundCue.ALERT, SoundCue.ERROR -> 45L
                SoundCue.MILESTONE, SoundCue.SUPPLY_POD -> 55L
                SoundCue.SALVAGE -> 26L
            }
            val amplitude = when (cue) {
                SoundCue.TAP -> 55
                SoundCue.ALERT, SoundCue.ERROR -> 170
                SoundCue.MILESTONE, SoundCue.SUPPLY_POD -> 145
                else -> 105
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        }
    }

    private fun playToneSequence(cue: SoundCue) {
        val sampleRate = 22050
        val notes: List<Pair<Double, Int>> = when (cue) {
            SoundCue.TAP -> listOf(520.0 to 28)
            SoundCue.BUILD -> listOf(360.0 to 48, 540.0 to 72)
            SoundCue.UPGRADE -> listOf(440.0 to 48, 587.3 to 52, 783.9 to 90)
            SoundCue.SALVAGE -> listOf(280.0 to 55, 195.0 to 70)
            SoundCue.TECH_UNLOCK -> listOf(523.2 to 55, 659.2 to 55, 783.9 to 65, 1046.5 to 110)
            SoundCue.ALERT -> listOf(320.0 to 90, 240.0 to 110)
            SoundCue.MILESTONE -> listOf(493.8 to 65, 659.2 to 70, 987.7 to 130)
            SoundCue.SUPPLY_POD -> listOf(293.6 to 70, 440.0 to 80, 587.3 to 120)
            SoundCue.ERROR -> listOf(185.0 to 75, 155.0 to 95)
        }

        val totalSamples = notes.sumOf { (_, ms) -> (sampleRate * ms) / 1000 }
        val pcm = ShortArray(totalSamples)
        var cursor = 0

        for ((freq, durationMs) in notes) {
            val count = (sampleRate * durationMs) / 1000
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / count.coerceAtLeast(1)
                // Soft attack + exponential decay avoids harsh clicks
                val attack = (progress * 12.0).coerceAtMost(1.0)
                val decay = exp(-progress * 3.8)
                val sample = sin(2.0 * PI * freq * t) * attack * decay * 0.24
                if (cursor < pcm.size) {
                    pcm[cursor++] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
        }

        val byteSize = pcm.size * 2
        val track = AudioTrack.Builder()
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
            .setBufferSizeInBytes(byteSize.coerceAtLeast(2048))
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(pcm, 0, pcm.size)
        track.play()
        val waitMs = notes.sumOf { it.second }.toLong() + 40L
        Thread.sleep(waitMs)
        track.stop()
        track.release()
    }
}
