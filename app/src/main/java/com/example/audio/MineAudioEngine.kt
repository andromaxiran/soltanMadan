package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class MineAudioEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null
    @Volatile var soundEnabled: Boolean = true
    @Volatile var musicEnabled: Boolean = true

    private val sampleRate = 22050

    fun playRockHit() {
        if (!soundEnabled) return
        scope.launch {
            playBuffer(0.09f) { t, progress ->
                val thump = sin(2.0 * PI * (115.0 - progress * 65.0) * t) * exp(-progress * 9.0)
                val grit = (Random.nextDouble(-1.0, 1.0)) * exp(-progress * 11.0) * 0.55
                ((thump * 0.7 + grit) * 0.45).toFloat()
            }
        }
    }

    fun playRockBreak() {
        if (!soundEnabled) return
        scope.launch {
            playBuffer(0.22f) { t, progress ->
                val boom = sin(2.0 * PI * (88.0 - progress * 48.0) * t) * exp(-progress * 5.2)
                val crumble = Random.nextDouble(-1.0, 1.0) * exp(-progress * 3.8) * 0.6
                ((boom * 0.8 + crumble) * 0.5).toFloat()
            }
        }
    }

    fun playCoinChime() {
        if (!soundEnabled) return
        scope.launch {
            playBuffer(0.26f) { t, progress ->
                val freq = if (t < 0.085) 880.0 else 1174.66
                val localP = if (t < 0.085) t / 0.085 else (t - 0.085) / 0.175
                val tone = sin(2.0 * PI * freq * t) * exp(-localP * 4.5)
                val shimmer = sin(2.0 * PI * freq * 2.0 * t) * exp(-localP * 7.0) * 0.25
                ((tone + shimmer) * 0.34).toFloat()
            }
        }
    }

    fun playRepairWrench() {
        if (!soundEnabled) return
        scope.launch {
            playBuffer(0.18f) { t, _ ->
                val freq = if (t < 0.07) 640.0 else 960.0
                val localP = if (t < 0.07) t / 0.07 else (t - 0.07) / 0.11
                (sin(2.0 * PI * freq * t) * exp(-localP * 8.0) * 0.32).toFloat()
            }
        }
    }

    fun playLevelUpFanfare() {
        if (!soundEnabled) return
        scope.launch {
            val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.5)
            playBuffer(0.48f) { t, _ ->
                val idx = (t / 0.12).toInt().coerceIn(0, notes.lastIndex)
                val localT = t - idx * 0.12
                val env = exp(-localT * 6.5)
                val wave = sin(2.0 * PI * notes[idx] * t) + 0.3 * sin(4.0 * PI * notes[idx] * t)
                (wave * env * 0.28).toFloat()
            }
        }
    }

    fun setAmbientActive(active: Boolean) {
        if (!active || !musicEnabled) {
            musicJob?.cancel()
            musicJob = null
            return
        }
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            val chordRoots = doubleArrayOf(110.0, 130.81, 146.83, 123.47) // Warm desert industrial A-minor/Dorian feel
            var step = 0
            while (isActive && musicEnabled) {
                val root = chordRoots[step % chordRoots.size]
                step++
                playBuffer(1.9f) { t, progress ->
                    val env = sin(PI * progress).coerceIn(0.0, 1.0)
                    val drone = sin(2.0 * PI * root * t) * 0.38
                    val fifth = sin(2.0 * PI * (root * 1.498) * t) * 0.22
                    val octave = sin(2.0 * PI * (root * 2.0) * t) * 0.10
                    val softEngine = sin(2.0 * PI * 42.0 * t) * 0.08 * (0.6 + 0.4 * sin(2.0 * PI * 3.0 * t))
                    ((drone + fifth + octave + softEngine) * env * 0.075).toFloat()
                }
                delay(180)
            }
        }
    }

    private fun playBuffer(durationSec: Float, generator: (t: Double, progress: Double) -> Float) {
        runCatching {
            val count = (sampleRate * durationSec).toInt().coerceAtLeast(256)
            val pcm = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / count
                val sample = generator(t, progress).coerceIn(-1f, 1f)
                pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
            }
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
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(((durationSec * 1000).toLong() + 40L).coerceAtMost(2400L))
            track.stop()
            track.release()
        }
    }

    fun release() {
        musicJob?.cancel()
        scope.cancel()
    }
}
