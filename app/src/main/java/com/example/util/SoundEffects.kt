package com.example.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Offline synthesized subtle nautical chime sound effects using AudioTrack.
 * Never fails if audio hardware is unavailable (e.g. headless test environments).
 */
object SoundEffects {
    private val scope = CoroutineScope(Dispatchers.Default)

    fun playAdventureChime(isMuted: Boolean) {
        if (isMuted) return
        playNotes(listOf(523.25 to 180, 659.25 to 180, 783.99 to 280), volume = 0.22)
    }

    fun playCompassTick(isMuted: Boolean) {
        if (isMuted) return
        playNotes(listOf(880.0 to 70), volume = 0.14)
    }

    fun playUnlockFanfare(isMuted: Boolean) {
        if (isMuted) return
        playNotes(listOf(587.33 to 120, 739.99 to 120, 880.0 to 260), volume = 0.20)
    }

    private fun playNotes(notes: List<Pair<Double, Int>>, volume: Double) {
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
                val buffer = ShortArray(totalSamples)
                var offset = 0
                for ((freq, durationMs) in notes) {
                    val count = (sampleRate * durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val envelope = exp(-4.5 * i.toDouble() / count)
                        val sample = sin(2.0 * PI * freq * t) * envelope * volume * Short.MAX_VALUE
                        if (offset < totalSamples) {
                            buffer[offset++] = sample.toInt().toShort()
                        }
                    }
                }
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
                kotlinx.coroutines.delay(notes.sumOf { it.second }.toLong() + 100L)
                track.stop()
                track.release()
            }
        }
    }
}
