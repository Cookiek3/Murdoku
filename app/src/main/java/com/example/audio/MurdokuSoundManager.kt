package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class MurdokuSoundManager {

    private val executor: ExecutorService = Executors.newSingleThreadExecutor()

    private val placeBuffer: ShortArray by lazy {
        // Zachte houten klik/toon bij plaatsen van persoon of notitie
        synthesizeNotes(
            notes = listOf(NoteSpec(freqHz = 523.25, durationMs = 55, amplitude = 0.22)),
            includeHarmonic = true
        )
    }

    private val tickBuffer: ShortArray by lazy {
        // Subtiele tik bij kruisje (×) of wissen
        synthesizeNotes(
            notes = listOf(NoteSpec(freqHz = 360.0, durationMs = 35, amplitude = 0.14)),
            includeHarmonic = false
        )
    }

    private val hintBuffer: ShortArray by lazy {
        // Zachte tweevoudige bel-klank bij een hint
        synthesizeNotes(
            notes = listOf(
                NoteSpec(freqHz = 659.25, durationMs = 75, amplitude = 0.20),
                NoteSpec(freqHz = 880.00, durationMs = 115, amplitude = 0.22)
            ),
            includeHarmonic = true
        )
    }

    private val solvedBuffer: ShortArray by lazy {
        // Warme opwaartse slotakkoord-melodie bij voltooien van puzzel
        synthesizeNotes(
            notes = listOf(
                NoteSpec(freqHz = 523.25, durationMs = 95, amplitude = 0.22),
                NoteSpec(freqHz = 659.25, durationMs = 95, amplitude = 0.22),
                NoteSpec(freqHz = 783.99, durationMs = 105, amplitude = 0.24),
                NoteSpec(freqHz = 1046.50, durationMs = 200, amplitude = 0.26)
            ),
            includeHarmonic = true
        )
    }

    private val errorBuffer: ShortArray by lazy {
        // Gedempte lage toon bij ongeldige inzending
        synthesizeNotes(
            notes = listOf(
                NoteSpec(freqHz = 220.0, durationMs = 80, amplitude = 0.16),
                NoteSpec(freqHz = 185.0, durationMs = 100, amplitude = 0.15)
            ),
            includeHarmonic = false
        )
    }

    fun playPlace() = playAsync(placeBuffer)

    fun playSoftTick() = playAsync(tickBuffer)

    fun playHint() = playAsync(hintBuffer)

    fun playPuzzleSolved() = playAsync(solvedBuffer)

    fun playError() = playAsync(errorBuffer)

    fun release() {
        runCatching { executor.shutdownNow() }
    }

    private fun playAsync(samples: ShortArray) {
        if (executor.isShutdown) return
        runCatching {
            executor.execute {
                playBlocking(samples)
            }
        }
    }

    private fun playBlocking(samples: ShortArray) {
        runCatching {
            val byteCount = samples.size * 2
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
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(byteCount)
                .build()

            try {
                track.write(samples, 0, samples.size)
                track.play()
                val durationMs = (samples.size * 1000L) / SAMPLE_RATE
                Thread.sleep(durationMs + 25L)
            } finally {
                runCatching { track.stop() }
                runCatching { track.release() }
            }
        }
    }

    private data class NoteSpec(
        val freqHz: Double,
        val durationMs: Int,
        val amplitude: Double
    )

    private fun synthesizeNotes(
        notes: List<NoteSpec>,
        includeHarmonic: Boolean
    ): ShortArray {
        val totalSamples = notes.sumOf { (it.durationMs * SAMPLE_RATE) / 1000 }
        val out = ShortArray(totalSamples)
        var offset = 0
        for (note in notes) {
            val count = (note.durationMs * SAMPLE_RATE) / 1000
            val attackSamples = maxOf(1, (0.006 * SAMPLE_RATE).toInt())
            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE
                val progress = i.toDouble() / count.coerceAtLeast(1)
                val attackEnv = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                val decayEnv = exp(-4.8 * progress)
                val fundamental = sin(2.0 * PI * note.freqHz * t)
                val harmonic = if (includeHarmonic) 0.25 * sin(2.0 * PI * note.freqHz * 2.0 * t) else 0.0
                val sample = (fundamental + harmonic) * note.amplitude * attackEnv * decayEnv
                out[offset + i] = (sample * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }
            offset += count
        }
        return out
    }

    companion object {
        private const val SAMPLE_RATE = 22050
    }
}
