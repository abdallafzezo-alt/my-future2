package com.mostaqbalak.app.audio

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
 * Pure native Android PCM Sound Effects & Startup Musical Intro Engine.
 * Zero paid audio libraries, zero network calls.
 */
object SoundEffectsEngine {
    private val scope = CoroutineScope(Dispatchers.Default)
    private const val SAMPLE_RATE = 22050

    @Volatile
    var sfxEnabled: Boolean = true

    @Volatile
    var startupSoundEnabled: Boolean = true

    fun playStartupIntro() {
        if (!sfxEnabled || !startupSoundEnabled) return
        val notes = listOf(
            392.0 to 0.45f,  // G4
            493.88 to 0.45f, // B4
            587.33 to 0.45f, // D5
            783.99 to 0.60f, // G5
            987.77 to 0.85f  // B5
        )
        scope.launch {
            playSequence(notes, stepMs = 190, amplitude = 0.24f)
        }
    }

    fun playCorrect() {
        if (!sfxEnabled) return
        val notes = listOf(
            523.25 to 0.2f,
            659.25 to 0.22f,
            783.99 to 0.24f,
            1046.5 to 0.42f
        )
        scope.launch {
            playSequence(notes, stepMs = 75, amplitude = 0.28f)
        }
    }

    fun playIncorrect() {
        if (!sfxEnabled) return
        val notes = listOf(
            310.0 to 0.16f,
            233.08 to 0.24f
        )
        scope.launch {
            playSequence(notes, stepMs = 100, amplitude = 0.20f)
        }
    }

    fun playTap() {
        if (!sfxEnabled) return
        scope.launch {
            playSequence(listOf(540.0 to 0.06f), stepMs = 0, amplitude = 0.15f)
        }
    }

    private fun playSequence(notes: List<Pair<Double, Float>>, stepMs: Int, amplitude: Float) {
        try {
            val totalSeconds = notes.last().second + (notes.size * stepMs / 1000f) + 0.1f
            val totalSamples = (totalSeconds * SAMPLE_RATE).toInt().coerceAtLeast(1024)
            val buffer = ShortArray(totalSamples)

            notes.forEachIndexed { idx, (freq, durSec) ->
                val startSample = ((idx * stepMs) / 1000f * SAMPLE_RATE).toInt()
                val noteSamples = (durSec * SAMPLE_RATE).toInt()
                for (i in 0 until noteSamples) {
                    val pos = startSample + i
                    if (pos >= totalSamples) break
                    val t = i.toDouble() / SAMPLE_RATE
                    val env = if (t < 0.015) t / 0.015 else exp(-4.2 * t)
                    val wave = sin(2.0 * PI * freq * t) + 0.22 * sin(4.0 * PI * freq * t)
                    val sampleVal = (buffer[pos] + (wave * env * amplitude * 22000)).toInt()
                    buffer[pos] = sampleVal.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep((totalSeconds * 1000).toLong())
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Safe fallback if audio hardware is unavailable in emulator/test
        }
    }
}
