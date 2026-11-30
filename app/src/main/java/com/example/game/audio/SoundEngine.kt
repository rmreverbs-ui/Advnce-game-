package com.example.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.sin

class SoundEngine {

    enum class SfxType {
        JUMP,
        LAND,
        COIN,
        STAR,
        CHECKPOINT,
        STOMP,
        HURT,
        VICTORY,
        CLICK
    }

    @Volatile
    private var musicVolume: Float = 0.65f

    @Volatile
    private var sfxVolume: Float = 0.85f

    @Volatile
    private var isBgmRunning: Boolean = false

    @Volatile
    private var isAppForeground: Boolean = true

    private var bgmThread: Thread? = null
    private val sfxExecutor = Executors.newFixedThreadPool(3)
    private val cachedSfx = HashMap<SfxType, ShortArray>()

    init {
        // Pre-synthesize crisp cartoon SFX buffers once for zero-latency playback
        cachedSfx[SfxType.JUMP] = synthSweep(290f, 640f, 0.14f, 0.45f)
        cachedSfx[SfxType.LAND] = synthSweep(150f, 70f, 0.07f, 0.28f)
        cachedSfx[SfxType.COIN] = synthNotes(listOf(987.77f to 0.055f, 1318.51f to 0.11f), 0.42f)
        cachedSfx[SfxType.STAR] = synthNotes(
            listOf(523.25f to 0.06f, 659.25f to 0.06f, 783.99f to 0.06f, 1046.5f to 0.14f),
            0.48f
        )
        cachedSfx[SfxType.CHECKPOINT] = synthNotes(
            listOf(440f to 0.07f, 554.37f to 0.07f, 659.25f to 0.15f),
            0.44f
        )
        cachedSfx[SfxType.STOMP] = synthSweep(440f, 180f, 0.12f, 0.48f)
        cachedSfx[SfxType.HURT] = synthSweep(320f, 110f, 0.22f, 0.5f, squareWave = true)
        cachedSfx[SfxType.VICTORY] = synthNotes(
            listOf(
                523.25f to 0.09f,
                659.25f to 0.09f,
                783.99f to 0.09f,
                1046.50f to 0.26f
            ),
            0.5f
        )
        cachedSfx[SfxType.CLICK] = synthSweep(660f, 820f, 0.04f, 0.30f)
    }

    fun setVolumes(music: Float, sfx: Float) {
        musicVolume = music.coerceIn(0f, 1f)
        sfxVolume = sfx.coerceIn(0f, 1f)
    }

    fun startMusic() {
        isAppForeground = true
        if (isBgmRunning) return
        isBgmRunning = true
        bgmThread = Thread {
            runBgmLoop()
        }.apply {
            name = "MathraBgmThread"
            isDaemon = true
            start()
        }
    }

    fun pauseMusic() {
        isAppForeground = false
    }

    fun resumeMusic() {
        isAppForeground = true
        if (!isBgmRunning) {
            startMusic()
        }
    }

    fun release() {
        isBgmRunning = false
        bgmThread?.interrupt()
        bgmThread = null
        sfxExecutor.shutdownNow()
    }

    fun playSfx(type: SfxType) {
        val vol = sfxVolume
        if (vol <= 0.01f || !isAppForeground) return
        val samples = cachedSfx[type] ?: return
        sfxExecutor.execute {
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(samples.size * 2)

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
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                val scaled = ShortArray(samples.size) { i ->
                    (samples[i] * vol).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                track.write(scaled, 0, scaled.size)
                track.play()
                val durationMs = (samples.size * 1000L) / SAMPLE_RATE + 40L
                Thread.sleep(durationMs)
                track.stop()
                track.release()
            } catch (_: Throwable) {
                // Ignore audio errors on headless/restricted test environments
            }
        }
    }

    private fun runBgmLoop() {
        // Playful C-major / A-minor woodland adventure loop (16 steps)
        val melody = floatArrayOf(
            523.25f, 659.25f, 783.99f, 659.25f,
            880.00f, 783.99f, 659.25f, 587.33f,
            523.25f, 587.33f, 659.25f, 783.99f,
            659.25f, 587.33f, 523.25f, 0f
        )
        val bass = floatArrayOf(
            130.81f, 130.81f, 196.00f, 196.00f,
            174.61f, 174.61f, 196.00f, 196.00f,
            110.00f, 110.00f, 174.61f, 174.61f,
            196.00f, 196.00f, 130.81f, 130.81f
        )

        val stepSamples = (SAMPLE_RATE * 0.24f).toInt()
        val chunk = ShortArray(stepSamples)
        var track: AudioTrack? = null

        try {
            val minBuf = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(stepSamples * 4)

            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            track.play()
            var step = 0
            var phaseM = 0.0
            var phaseB = 0.0

            while (isBgmRunning) {
                val vol = if (isAppForeground) musicVolume else 0f
                val freqM = melody[step % melody.size]
                val freqB = bass[step % bass.size]

                if (vol <= 0.01f) {
                    chunk.fill(0)
                } else {
                    for (i in 0 until stepSamples) {
                        val env = if (i < 350) {
                            i / 350f
                        } else if (i > stepSamples - 700) {
                            (stepSamples - i).coerceAtLeast(0) / 700f
                        } else {
                            1f
                        }
                        val lead = if (freqM > 0f) {
                            phaseM += 2.0 * PI * freqM / SAMPLE_RATE
                            // Soft flute/marimba blend
                            (sin(phaseM) * 0.75 + sin(phaseM * 2.0) * 0.18).toFloat()
                        } else {
                            0f
                        }
                        phaseB += 2.0 * PI * freqB / SAMPLE_RATE
                        val bassSample = sin(phaseB).toFloat() * 0.45f
                        val mix = ((lead * 0.55f + bassSample) * env * vol * 0.18f)
                        chunk[i] = (mix * Short.MAX_VALUE)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }
                }

                track.write(chunk, 0, chunk.size)
                step = (step + 1) % melody.size
            }
        } catch (_: Throwable) {
            // Safe fallback if audio device unavailable
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }

    private fun synthSweep(
        startHz: Float,
        endHz: Float,
        durationSec: Float,
        gain: Float,
        squareWave: Boolean = false
    ): ShortArray {
        val count = (SAMPLE_RATE * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = (1f - t) * (if (i < 120) i / 120f else 1f)
            val raw = if (squareWave) {
                if (sin(phase) >= 0.0) 0.7f else -0.7f
            } else {
                sin(phase).toFloat()
            }
            out[i] = (raw * env * gain * Short.MAX_VALUE)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return out
    }

    private fun synthNotes(notes: List<Pair<Float, Float>>, gain: Float): ShortArray {
        val totalSamples = notes.sumOf { (SAMPLE_RATE * it.second).toInt().coerceAtLeast(1) }
        val out = ShortArray(totalSamples)
        var offset = 0
        var phase = 0.0
        for ((freq, dur) in notes) {
            val len = (SAMPLE_RATE * dur).toInt().coerceAtLeast(1)
            for (i in 0 until len) {
                val t = i.toFloat() / len
                val env = (1f - t * 0.7f) * (if (i < 80) i / 80f else 1f)
                phase += 2.0 * PI * freq / SAMPLE_RATE
                val s = (sin(phase) * 0.8 + sin(phase * 2.0) * 0.2).toFloat()
                if (offset + i < out.size) {
                    out[offset + i] = (s * env * gain * Short.MAX_VALUE)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()
                }
            }
            offset += len
        }
        return out
    }

    companion object {
        private const val SAMPLE_RATE = 22050
    }
}
