package com.example.ui.util

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.random.Random

object VeloraAudioEngine {
    private var audioTrack: AudioTrack? = null
    private var playJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    fun startGenerating(soundType: String, volume: Float = 0.5f) {
        stop()
        if (soundType == "AMOLED Silence" || soundType == "Silence" || soundType.isBlank()) {
            return
        }

        val sampleRate = 22050
        val minBufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBufferSize <= 0) return

        try {
            audioTrack = AudioTrack(
                AudioManager.STREAM_MUSIC,
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBufferSize * 2,
                AudioTrack.MODE_STREAM
            ).apply {
                setVolume(volume)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return
        }

        try {
            audioTrack?.play()
        } catch (e: Exception) {
            e.printStackTrace()
            return
        }

        playJob = scope.launch {
            val buffer = ShortArray(1024)
            var phase = 0.0f
            val random = Random(System.currentTimeMillis())

            while (isActive) {
                for (i in buffer.indices) {
                    val sample = when (soundType) {
                        "Rain on Leaves" -> {
                            // Crackling rain: base noise + droplet clicks
                            val baseNoise = (random.nextFloat() * 2f - 1f) * 0.06f
                            val droplet = if (random.nextFloat() > 0.990f) {
                                (random.nextFloat() * 2f - 1f) * 0.35f
                            } else {
                                0f
                            }
                            (baseNoise + droplet) * volume
                        }
                        "Zen Forest River" -> {
                            // Gurgling river + soft wind melody
                            val wave1 = sin(phase * 0.003f) * 0.5f + 0.5f
                            val noise = (random.nextFloat() * 2f - 1f) * 0.05f * wave1
                            val bell = sin(phase * 0.08f) * 0.03f * if (sin(phase * 0.0001f) > 0.85f) 1f else 0f
                            (noise + bell) * volume
                        }
                        "Deep Alpha Focus" -> {
                            // Binaural pulse focus carrier
                            val sineL = sin(phase * 0.06f) * 0.2f
                            val sineR = sin(phase * 0.063f) * 0.2f
                            ((sineL + sineR) / 2f) * volume
                        }
                        "Ocean Waves", "Ocean Dream" -> {
                            // Smooth rising/falling ocean tides
                            val tide = sin(phase * 0.0006f) * 0.08f + 0.09f
                            ((random.nextFloat() * 2f - 1f) * tide) * volume
                        }
                        "Pink Cozy Fire", "Camp Fire" -> {
                            // Cozy wood fireplace warmth
                            val baseCozy = (random.nextFloat() * 2f - 1f) * 0.04f
                            val crackle = if (random.nextFloat() > 0.994f) {
                                (random.nextFloat() * 2f - 1f) * 0.32f
                            } else {
                                0f
                            }
                            (baseCozy + crackle) * volume
                        }
                        else -> 0f
                    }

                    val clamped = (sample * Short.MAX_VALUE)
                        .coerceIn(Short.MIN_VALUE.toFloat(), Short.MAX_VALUE.toFloat())
                    buffer[i] = clamped.toInt().toShort()

                    phase += 1.0f
                }

                audioTrack?.run {
                    try {
                        if (state == AudioTrack.STATE_INITIALIZED) {
                            write(buffer, 0, buffer.size)
                        }
                    } catch (e: Exception) {
                        // Suppress background errors during release
                    }
                }
            }
        }
    }

    fun stop() {
        playJob?.cancel()
        playJob = null
        try {
            audioTrack?.apply {
                if (state == AudioTrack.STATE_INITIALIZED) {
                    stop()
                }
                release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        audioTrack = null
    }
}
