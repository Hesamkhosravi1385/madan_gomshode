package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.CopyOnWriteArraySet
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural PCM sound synthesizer with strict AudioTrack lifecycle and resource cleanup.
 * Guarantees every AudioTrack is stopped and released even on exceptions, mute toggles,
 * coroutine cancellation, or ViewModel teardown.
 */
class TempleSoundSynth {

    companion object {
        private const val TAG = "TempleSoundSynth"
        private const val SAMPLE_RATE = 22050
        private const val MAX_CONCURRENT_TRACKS = 4
    }

    private val job = SupervisorJob()
    private val scope = CoroutineScope(job + Dispatchers.Default)
    private val activeTracks = CopyOnWriteArraySet<AudioTrack>()
    private val released = AtomicBoolean(false)

    @Volatile
    var isMuted: Boolean = false
        set(value) {
            field = value
            if (value) {
                stopAll()
            }
        }

    fun stopAll() {
        job.cancelChildren()
        val snapshot = activeTracks.toList()
        activeTracks.clear()
        for (track in snapshot) {
            safeReleaseTrack(track)
        }
    }

    fun release() {
        if (released.compareAndSet(false, true)) {
            stopAll()
            scope.cancel()
        }
    }

    fun playButtonClick() = playAsync {
        val durationSec = 0.065
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-t * 68.0)
            val stone = sin(2.0 * PI * (240.0 - 90.0 * (t / durationSec)) * t)
            val click = (Random.nextDouble() * 2.0 - 1.0) * exp(-t * 160.0) * 0.45
            samples[i] = clampPcm((stone * 0.55 + click) * env * 0.55)
        }
        samples
    }

    fun playStoneMoveAndTorch() = playAsync {
        val durationSec = 0.16
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        var lpNoise = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val stepEnv = exp(-t * 42.0)
            val freq = 145.0 * exp(-t * 10.0) + 55.0
            val stepTone = sin(2.0 * PI * freq * t) * stepEnv * 0.55

            val torchT = (t - 0.032).coerceAtLeast(0.0)
            val torchEnv = if (t > 0.032) exp(-torchT * 20.0) * (1.0 - exp(-torchT * 120.0)) else 0.0
            val white = Random.nextDouble() * 2.0 - 1.0
            lpNoise = lpNoise * 0.82 + white * 0.18
            val ember = lpNoise * torchEnv * 0.42

            samples[i] = clampPcm((stepTone + ember) * 0.72)
        }
        samples
    }

    fun playCoinPickup() = playAsync {
        val notes = doubleArrayOf(880.0, 1174.66, 1567.98)
        val totalDur = 0.36
        val count = (SAMPLE_RATE * totalDur).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            var acc = 0.0
            for (n in notes.indices) {
                val start = n * 0.062
                if (t >= start) {
                    val nt = t - start
                    val env = exp(-nt * 14.0) * (1.0 - exp(-nt * 220.0))
                    val fundamental = sin(2.0 * PI * notes[n] * nt)
                    val overtone = sin(2.0 * PI * notes[n] * 2.0 * nt) * 0.35
                    acc += (fundamental + overtone) * env * 0.28
                }
            }
            samples[i] = clampPcm(acc)
        }
        samples
    }

    fun playTrapTrigger() = playAsync {
        val durationSec = 0.38
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val bassEnv = exp(-t * 11.0)
            val bassFreq = 115.0 * exp(-t * 7.0) + 38.0
            val bass = sin(2.0 * PI * bassFreq * t) * bassEnv * 0.75

            val metalEnv = exp(-t * 16.0)
            val clang = (sin(2.0 * PI * 430.0 * t) + sin(2.0 * PI * 613.0 * t) * 0.7) * metalEnv * 0.28
            val burst = (Random.nextDouble() * 2.0 - 1.0) * exp(-t * 28.0) * 0.35
            samples[i] = clampPcm((bass + clang + burst) * 0.72)
        }
        samples
    }

    fun playRuneRotate() = playAsync {
        val durationSec = 0.11
        val count = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val stone = sin(2.0 * PI * 190.0 * t) * exp(-t * 48.0) * 0.45
            val chime = sin(2.0 * PI * 740.0 * t) * exp(-t * 24.0) * 0.35
            samples[i] = clampPcm((stone + chime) * 0.65)
        }
        samples
    }

    fun playRuneAligned() = playAsync {
        val chord = doubleArrayOf(523.25, 659.25, 783.99, 1046.50, 1318.51)
        val totalDur = 0.68
        val count = (SAMPLE_RATE * totalDur).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            var acc = 0.0
            for (idx in chord.indices) {
                val onset = idx * 0.055
                if (t >= onset) {
                    val nt = t - onset
                    val env = exp(-nt * 4.8) * (1.0 - exp(-nt * 95.0))
                    val wave = sin(2.0 * PI * chord[idx] * nt) + 0.25 * sin(2.0 * PI * chord[idx] * 2.0 * nt)
                    acc += wave * env * 0.20
                }
            }
            samples[i] = clampPcm(acc)
        }
        samples
    }

    fun playShrineRestore() = playAsync {
        val totalDur = 0.45
        val count = (SAMPLE_RATE * totalDur).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = sin(PI * (t / totalDur)) * exp(-t * 2.0)
            val sweepFreq = 392.0 + 392.0 * (t / totalDur)
            val tone1 = sin(2.0 * PI * sweepFreq * t)
            val tone2 = sin(2.0 * PI * (sweepFreq * 1.5) * t) * 0.4
            samples[i] = clampPcm((tone1 + tone2) * env * 0.45)
        }
        samples
    }

    fun playToolUse() = playAsync {
        val totalDur = 0.24
        val count = (SAMPLE_RATE * totalDur).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-t * 10.0) * (1.0 - exp(-t * 110.0))
            val freq = 640.0 - 180.0 * (t / totalDur)
            val wave = sin(2.0 * PI * freq * t) + 0.35 * sin(2.0 * PI * (freq * 1.5) * t)
            samples[i] = clampPcm(wave * env * 0.45)
        }
        samples
    }

    fun playGuardianWarning() = playAsync {
        val totalDur = 0.72
        val count = (SAMPLE_RATE * totalDur).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-t * 3.2) * (1.0 - exp(-t * 60.0))
            val gong = sin(2.0 * PI * 130.81 * t) * 0.6 +
                sin(2.0 * PI * 196.0 * t) * 0.3 +
                sin(2.0 * PI * 277.18 * t) * 0.2
            samples[i] = clampPcm(gong * env * 0.6)
        }
        samples
    }

    fun playVictoryFanfare() = playAsync {
        val notes = doubleArrayOf(587.33, 622.25, 739.99, 880.0, 1174.66)
        val totalDur = 0.95
        val count = (SAMPLE_RATE * totalDur).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            var acc = 0.0
            for (idx in notes.indices) {
                val onset = idx * 0.105
                if (t >= onset) {
                    val nt = t - onset
                    val decay = if (idx == notes.lastIndex) 2.8 else 7.5
                    val env = exp(-nt * decay) * (1.0 - exp(-nt * 120.0))
                    val tone = sin(2.0 * PI * notes[idx] * nt) +
                        0.3 * sin(2.0 * PI * notes[idx] * 2.0 * nt)
                    acc += tone * env * 0.24
                }
            }
            samples[i] = clampPcm(acc)
        }
        samples
    }

    private fun clampPcm(value: Double): Short {
        return (value * Short.MAX_VALUE)
            .toInt()
            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            .toShort()
    }

    private fun playAsync(generator: () -> ShortArray) {
        if (isMuted || released.get()) return
        // Bound concurrent tracks to avoid AudioFlinger pool exhaustion
        if (activeTracks.size >= MAX_CONCURRENT_TRACKS) {
            activeTracks.firstOrNull()?.let { oldest ->
                if (activeTracks.remove(oldest)) {
                    safeReleaseTrack(oldest)
                }
            }
        }
        scope.launch {
            if (isMuted || released.get()) return@launch
            var track: AudioTrack? = null
            try {
                val buffer = generator()
                val byteSize = buffer.size * 2
                val minBuf = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                if (minBuf <= 0) return@launch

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
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(byteSize, minBuf))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                if (track.state != AudioTrack.STATE_INITIALIZED) {
                    safeReleaseTrack(track)
                    return@launch
                }

                activeTracks.add(track)
                track.write(buffer, 0, buffer.size)
                if (!isMuted && !released.get()) {
                    track.play()
                    val waitMs = ((buffer.size.toDouble() / SAMPLE_RATE) * 1000.0).toLong() + 60L
                    delay(waitMs)
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                runCatching { Log.w(TAG, "AudioTrack synthesis playback skipped: ${t.message}") }
            } finally {
                if (track != null) {
                    activeTracks.remove(track)
                    safeReleaseTrack(track)
                }
            }
        }
    }

    private fun safeReleaseTrack(track: AudioTrack) {
        try {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.stop()
            }
        } catch (t: Throwable) {
            runCatching { Log.w(TAG, "Failed stopping AudioTrack: ${t.message}") }
        } finally {
            try {
                track.release()
            } catch (t: Throwable) {
                runCatching { Log.w(TAG, "Failed releasing AudioTrack: ${t.message}") }
            }
        }
    }
}
