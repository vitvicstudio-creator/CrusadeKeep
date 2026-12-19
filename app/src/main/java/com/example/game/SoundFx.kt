package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Zero-asset synthesized medieval PCM sound effects (hammer, war horn, bow twang, sword clang,
 * catapult boom, and victory fanfare). Runs safely off the UI thread with mute support.
 */
class SoundFx {
    @Volatile
    var enabled: Boolean = true

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050
    private var lastSwordMs = 0L
    private var lastArrowMs = 0L

    fun playBuild() = playAsync {
        val len = (sampleRate * 0.14).toInt()
        ShortArray(len) { i ->
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 28.0)
            val body = sin(2.0 * PI * 195.0 * t) * 0.55 + sin(2.0 * PI * 420.0 * t) * 0.25
            val tap = (Random.nextDouble() * 2.0 - 1.0) * exp(-t * 90.0) * 0.4
            ((body * env + tap) * 20000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    fun playHorn() = playAsync {
        val len = (sampleRate * 0.72).toInt()
        ShortArray(len) { i ->
            val t = i.toDouble() / sampleRate
            val attack = (t / 0.11).coerceIn(0.0, 1.0)
            val release = ((0.72 - t) / 0.25).coerceIn(0.0, 1.0)
            val env = attack * release
            val f = if (t < 0.28) 196.0 else 246.94
            val s = sin(2.0 * PI * f * t) * 0.55 +
                sin(2.0 * PI * f * 2.0 * t) * 0.28 +
                sin(2.0 * PI * f * 3.0 * t) * 0.14
            (s * env * 19000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    fun playArrow() {
        val now = System.currentTimeMillis()
        if (now - lastArrowMs < 130L) return
        lastArrowMs = now
        playAsync {
            val len = (sampleRate * 0.08).toInt()
            ShortArray(len) { i ->
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 48.0)
                val freq = 920.0 - t * 5200.0
                val s = sin(2.0 * PI * freq.coerceAtLeast(220.0) * t) * 0.55 +
                    (Random.nextDouble() * 2.0 - 1.0) * 0.25
                (s * env * 13000.0).toInt().coerceIn(-32767, 32767).toShort()
            }
        }
    }

    fun playSword() {
        val now = System.currentTimeMillis()
        if (now - lastSwordMs < 150L) return
        lastSwordMs = now
        playAsync {
            val len = (sampleRate * 0.11).toInt()
            ShortArray(len) { i ->
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 36.0)
                val clang = sin(2.0 * PI * 1480.0 * t) * 0.35 +
                    sin(2.0 * PI * 2120.0 * t) * 0.22 +
                    (Random.nextDouble() * 2.0 - 1.0) * exp(-t * 65.0) * 0.5
                (clang * env * 14500.0).toInt().coerceIn(-32767, 32767).toShort()
            }
        }
    }

    fun playBoom() = playAsync {
        val len = (sampleRate * 0.34).toInt()
        ShortArray(len) { i ->
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 9.5)
            val rumble = sin(2.0 * PI * (95.0 - t * 140.0).coerceAtLeast(36.0) * t) * 0.75 +
                (Random.nextDouble() * 2.0 - 1.0) * exp(-t * 14.0) * 0.55
            (rumble * env * 23000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    fun playVictory() = playAsync {
        val notes = doubleArrayOf(261.63, 329.63, 392.0, 523.25)
        val noteLen = (sampleRate * 0.14).toInt()
        val total = noteLen * notes.size + (sampleRate * 0.22).toInt()
        ShortArray(total) { i ->
            val nIdx = (i / noteLen).coerceAtMost(notes.lastIndex)
            val localT = (i - nIdx * noteLen).toDouble() / sampleRate
            val freq = notes[nIdx]
            val env = (localT / 0.02).coerceIn(0.0, 1.0) * exp(-localT * 4.5)
            val s = sin(2.0 * PI * freq * localT) * 0.6 + sin(2.0 * PI * freq * 2.0 * localT) * 0.25
            (s * env * 18000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun playAsync(builder: () -> ShortArray) {
        if (!enabled) return
        scope.launch {
            var track: AudioTrack? = null
            try {
                val samples = builder()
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
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                Thread.sleep((samples.size * 1000L) / sampleRate + 60L)
            } catch (_: Throwable) {
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }
}
