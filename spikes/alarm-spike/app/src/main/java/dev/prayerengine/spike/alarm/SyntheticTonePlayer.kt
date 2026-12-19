package dev.prayerengine.spike.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import kotlin.math.PI
import kotlin.math.sin

/**
 * Generator nada buatan (PCM sine-wave chime 3 detik) secara programatik.
 * Sengaja tidak memakai rekaman adzan berhak cipta (aturan HANDOVER §8 T3 & AGENTS G6).
 */
object SyntheticTonePlayer {
    private const val SAMPLE_RATE = 22050

    fun playTestChime(
        context: Context,
        onStarted: () -> Unit,
        onFinished: () -> Unit,
        onFailed: (Throwable) -> Unit,
    ) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        var focusRequest: AudioFocusRequest? = null
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(attrs)
                    .build()
                audioManager.requestAudioFocus(focusRequest)
            } else {
                @Suppress("DEPRECATION")
                audioManager.requestAudioFocus(
                    null,
                    AudioManager.STREAM_ALARM,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK,
                )
            }

            // 3 nada harmonis singkat (total ~2.4 detik)
            val pcm = buildSequence(
                listOf(
                    440.0 to 700,
                    554.37 to 700,
                    659.25 to 900,
                )
            )

            val track = AudioTrack.Builder()
                .setAudioAttributes(attrs)
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            onStarted()

            Thread.sleep(2500)
            track.stop()
            track.release()
            onFinished()
        } catch (t: Throwable) {
            onFailed(t)
        } finally {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && focusRequest != null) {
                audioManager.abandonAudioFocusRequest(focusRequest)
            }
        }
    }

    private fun buildSequence(notes: List<Pair<Double, Int>>): ShortArray {
        val totalSamples = notes.sumOf { (_, ms) -> (SAMPLE_RATE * ms) / 1000 }
        val buffer = ShortArray(totalSamples)
        var offset = 0
        for ((freqHz, durationMs) in notes) {
            val count = (SAMPLE_RATE * durationMs) / 1000
            for (i in 0 until count) {
                val env = when {
                    i < 400 -> i / 400.0
                    i > count - 400 -> (count - i) / 400.0
                    else -> 1.0
                }
                val sample = sin(2.0 * PI * freqHz * i / SAMPLE_RATE) * 0.45 * env
                buffer[offset + i] = (sample * Short.MAX_VALUE).toInt().toShort()
            }
            offset += count
        }
        return buffer
    }
}
