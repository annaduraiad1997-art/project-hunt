package com.meenavan.tidecast.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates a gentle, soft ambient ocean-wave surf sound locally via AudioTrack.
 * Zero audio asset files, zero internet required, low CPU, and softly filtered.
 */
class OceanSoundPlayer {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playJob: Job? = null
    private var audioTrack: AudioTrack? = null

    @Volatile
    private var isPlaying = false

    fun start() {
        if (isPlaying) return
        isPlaying = true
        playJob = scope.launch {
            runCatching {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(2048)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_AMBIENT)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                audioTrack = track
                track.play()

                val buffer = ShortArray(1024)
                val rng = Random(System.currentTimeMillis())
                var sampleIndex = 0L
                var lp1 = 0.0
                var lp2 = 0.0

                while (isActive && isPlaying) {
                    for (i in buffer.indices) {
                        val t = sampleIndex.toDouble() / sampleRate
                        // Slow, soothing ocean wave swell (~7.5s cycle + subtle secondary harmonic)
                        val waveEnv = 0.25 + 0.75 * (0.5 + 0.5 * sin(2.0 * PI * t / 7.5)) *
                            (0.65 + 0.35 * sin(2.0 * PI * t / 13.0 + 1.1))
                        val white = rng.nextDouble(-1.0, 1.0)
                        // Double low-pass filter produces warm surf rumble instead of harsh hiss
                        lp1 += 0.045 * (white - lp1)
                        lp2 += 0.035 * (lp1 - lp2)
                        val sample = (lp2 * waveEnv * 0.28).coerceIn(-0.95, 0.95)
                        buffer[i] = (sample * Short.MAX_VALUE).toInt().toShort()
                        sampleIndex++
                    }
                    track.write(buffer, 0, buffer.size)
                }
            }
            releaseTrack()
        }
    }

    fun stop() {
        isPlaying = false
        playJob?.cancel()
        playJob = null
        releaseTrack()
    }

    private fun releaseTrack() {
        runCatching {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        }
        audioTrack = null
    }
}
