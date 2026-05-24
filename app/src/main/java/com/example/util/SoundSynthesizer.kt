package com.example.util

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlin.math.sin

object SoundSynthesizer {

    fun playChirp(frequencyStart: Float, frequencyEnd: Float, durationMs: Int) {
        Thread {
            try {
                val sampleRate = 22050
                val numSamples = (durationMs * sampleRate) / 1000
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val progress = i.toFloat() / numSamples
                    val currentFreq = frequencyStart + (frequencyEnd - frequencyStart) * progress
                    // We calculate phase based on continuous integration of frequency
                    // For short play, a simple linear modulation approximation works beautifully
                    val t = i.toFloat() / sampleRate
                    val angle = 2.0 * Math.PI * currentFreq * t
                    val rawSample = sin(angle).toFloat()

                    // Smooth window envelope to eliminate audio pops & clicks
                    val envelope = if (progress < 0.15f) {
                        progress / 0.15f
                    } else if (progress > 0.82f) {
                        (1.0f - progress) / 0.18f
                    } else {
                        1.0f
                    }

                    buffer[i] = (rawSample * 28000f * envelope).toInt().toShort()
                }

                val audioTrack = AudioTrack(
                    AudioManager.STREAM_MUSIC,
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    buffer.size * 2,
                    AudioTrack.MODE_STATIC
                )
                
                audioTrack.write(buffer, 0, buffer.size)
                audioTrack.play()
                
                // Let it play, then clean up
                Thread.sleep(durationMs.toLong() + 30)
                audioTrack.stop()
                audioTrack.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }

    fun playClick() {
        playChirp(1200f, 950f, 40)
    }

    fun playIntro() {
        // Dramatic sci-fi computer rise
        playChirp(400f, 1300f, 600)
    }

    fun playScanBeep() {
        playChirp(880f, 880f, 35)
    }

    fun playSuccess() {
        // Double electronic sweep chime
        playChirp(850f, 1400f, 220)
        Thread.sleep(120)
        playChirp(1200f, 1950f, 260)
    }
}
