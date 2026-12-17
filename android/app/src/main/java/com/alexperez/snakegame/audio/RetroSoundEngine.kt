package com.alexperez.snakegame.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.sin

/**
 * Zero-asset procedural 8-bit/16-bit chiptune sound synthesizer using Android AudioTrack.
 * Generates crisp retro square/triangle waveforms in memory with smooth envelopes (no clicks).
 */
class RetroSoundEngine {
    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "SnakeRetroAudio").apply { isDaemon = true }
    }

    @Volatile
    var enabled: Boolean = true

    private val eatTracks = arrayOfNulls<AudioTrack>(4)
    private var bonusTrack: AudioTrack? = null
    private var startTrack: AudioTrack? = null
    private var gameOverTrack: AudioTrack? = null
    private var winTrack: AudioTrack? = null
    private var initialized = false
    private var released = false

    fun playEat(combo: Int) {
        if (!enabled || released) return
        val index = (combo - 1).coerceIn(0, eatTracks.lastIndex)
        executor.execute {
            ensureInitialized()
            replayTrack(eatTracks[index])
        }
    }

    fun playBonus() {
        if (!enabled || released) return
        executor.execute {
            ensureInitialized()
            replayTrack(bonusTrack)
        }
    }

    fun playStart() {
        if (!enabled || released) return
        executor.execute {
            ensureInitialized()
            replayTrack(startTrack)
        }
    }

    fun playGameOver() {
        if (!enabled || released) return
        executor.execute {
            ensureInitialized()
            replayTrack(gameOverTrack)
        }
    }

    fun playWin() {
        if (!enabled || released) return
        executor.execute {
            ensureInitialized()
            replayTrack(winTrack)
        }
    }

    fun release() {
        released = true
        executor.execute {
            for (i in eatTracks.indices) {
                releaseQuietly(eatTracks[i])
                eatTracks[i] = null
            }
            releaseQuietly(bonusTrack)
            releaseQuietly(startTrack)
            releaseQuietly(gameOverTrack)
            releaseQuietly(winTrack)
            bonusTrack = null
            startTrack = null
            gameOverTrack = null
            winTrack = null
        }
        executor.shutdown()
    }

    private fun ensureInitialized() {
        if (initialized || released) return
        initialized = true

        // 4 escalating combo eat blips (C5->E5, D5->F#5, E5->G#5, G5->C6)
        val eatPairs = arrayOf(
            523.25 to 659.25,
            587.33 to 739.99,
            659.25 to 880.00,
            783.99 to 1046.50
        )
        for (i in eatPairs.indices) {
            val (f1, f2) = eatPairs[i]
            val pcm = concat(
                synthSquareTone(f1, durationMs = 45, volume = 0.24f),
                synthSquareTone(f2, durationMs = 65, volume = 0.28f)
            )
            eatTracks[i] = buildStaticTrack(pcm)
        }

        // Golden bonus fruit sparkle arpeggio (C6 -> E6 -> G6 -> C7)
        bonusTrack = buildStaticTrack(
            concat(
                synthSquareTone(1046.50, durationMs = 55, volume = 0.24f),
                synthSquareTone(1318.51, durationMs = 55, volume = 0.26f),
                synthSquareTone(1567.98, durationMs = 60, volume = 0.28f),
                synthSquareTone(2093.00, durationMs = 110, volume = 0.30f)
            )
        )

        // Retro arcade start chirp
        startTrack = buildStaticTrack(
            concat(
                synthSquareTone(440.0, durationMs = 45, volume = 0.20f),
                synthSquareTone(659.25, durationMs = 70, volume = 0.22f)
            )
        )

        // Classic descending retro game-over melody
        gameOverTrack = buildStaticTrack(
            concat(
                synthSquareTone(392.00, durationMs = 100, volume = 0.26f),
                synthSquareTone(349.23, durationMs = 100, volume = 0.25f),
                synthSquareTone(311.13, durationMs = 110, volume = 0.24f),
                synthSlideTone(startHz = 261.63, endHz = 130.81, durationMs = 240, volume = 0.24f)
            )
        )

        // Victory fanfare
        winTrack = buildStaticTrack(
            concat(
                synthSquareTone(523.25, durationMs = 70, volume = 0.25f),
                synthSquareTone(659.25, durationMs = 70, volume = 0.26f),
                synthSquareTone(783.99, durationMs = 70, volume = 0.28f),
                synthSquareTone(1046.50, durationMs = 180, volume = 0.30f)
            )
        )
    }

    private fun buildStaticTrack(pcm: ShortArray): AudioTrack? = runCatching {
        val bufferBytes = pcm.size * 2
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
            .setBufferSizeInBytes(bufferBytes)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        if (track.state != AudioTrack.STATE_INITIALIZED) {
            track.release()
            return null
        }
        track.write(pcm, 0, pcm.size)
        track
    }.getOrNull()

    private fun replayTrack(track: AudioTrack?) {
        if (track == null || released) return
        runCatching {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.stop()
            }
            track.reloadStaticData()
            track.play()
        }
    }

    private fun releaseQuietly(track: AudioTrack?) {
        if (track == null) return
        runCatching {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.stop()
            }
            track.release()
        }
    }

    private fun synthSquareTone(freqHz: Double, durationMs: Int, volume: Float): ShortArray {
        val numSamples = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(numSamples)
        val fadeSamples = (numSamples * 0.14f).toInt().coerceAtLeast(16)
        for (i in 0 until numSamples) {
            val phase = (2.0 * PI * freqHz * i) / SAMPLE_RATE
            // Warm 8-bit pulse wave softened slightly with fundamental sine for pleasant phone playback
            val square = if (sin(phase) >= 0.0) 1.0 else -1.0
            val wave = square * 0.65 + sin(phase) * 0.35
            val env = envelope(i, numSamples, fadeSamples)
            out[i] = (wave * env * volume * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthSlideTone(
        startHz: Double,
        endHz: Double,
        durationMs: Int,
        volume: Float
    ): ShortArray {
        val numSamples = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(numSamples)
        val fadeSamples = (numSamples * 0.18f).toInt().coerceAtLeast(24)
        var phase = 0.0
        for (i in 0 until numSamples) {
            val frac = i.toDouble() / numSamples.toDouble()
            val freq = startHz + (endHz - startHz) * frac
            phase += (2.0 * PI * freq) / SAMPLE_RATE
            val square = if (sin(phase) >= 0.0) 1.0 else -1.0
            val wave = square * 0.6 + sin(phase) * 0.4
            val env = envelope(i, numSamples, fadeSamples)
            out[i] = (wave * env * volume * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun envelope(sampleIndex: Int, totalSamples: Int, fadeSamples: Int): Double {
        val attack = (sampleIndex.toDouble() / fadeSamples.coerceAtMost(totalSamples)).coerceAtMost(1.0)
        val release = ((totalSamples - sampleIndex).toDouble() / fadeSamples.coerceAtMost(totalSamples)).coerceAtMost(1.0)
        return minOf(attack, release).coerceIn(0.0, 1.0)
    }

    private fun concat(vararg chunks: ShortArray): ShortArray {
        val total = chunks.sumOf { it.size }
        val result = ShortArray(total)
        var offset = 0
        for (chunk in chunks) {
            chunk.copyInto(result, offset)
            offset += chunk.size
        }
        return result
    }

    companion object {
        private const val SAMPLE_RATE = 22050
    }
}
