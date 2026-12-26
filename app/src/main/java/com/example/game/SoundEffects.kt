package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight procedural paper-craft foley synthesizer.
 * Zero external audio dependencies; plays crisp elastic twangs, cardboard thumps,
 * paper rips, brass bumper boings, and countdown chimes.
 */
class PaperSoundSynth {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    var enabled: Boolean = true

    fun play(event: GameSfxEvent) {
        if (!enabled) return
        scope.launch {
            runCatching {
                when (event) {
                    is GameSfxEvent.SnapLaunch -> playPcm(synthSnap(event.power))
                    is GameSfxEvent.ShockwavePop -> playPcm(synthShockwave(event.intensity))
                    is GameSfxEvent.CollisionThump -> playPcm(synthThump(event.intensity))
                    is GameSfxEvent.BumperBoing -> playPcm(synthBoing(event.intensity))
                    GameSfxEvent.HeartBreak -> playPcm(synthHeartCrack())
                    GameSfxEvent.PaperRipKO -> playPcm(synthPaperRip())
                    GameSfxEvent.CountdownTick -> playPcm(synthChime(523f, 0.10f))
                    GameSfxEvent.CountdownGo -> playPcm(synthChime(784f, 0.18f))
                    GameSfxEvent.ChargeThreshold -> playPcm(synthChime(660f, 0.06f))
                    GameSfxEvent.VictoryFanfare -> {
                        playPcm(synthFanfare())
                    }
                }
            }
        }
    }

    private fun synthSnap(power: Float): ShortArray {
        val len = (sampleRate * 0.13f).toInt()
        val buf = ShortArray(len)
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 28.0).toFloat()
            val freq = 180f + 260f * power + (420f * exp(-t * 36.0)).toFloat()
            phase += 2.0 * PI * freq / sampleRate
            val sample = (sin(phase) * 0.72 + (Random.nextFloat() * 2f - 1f) * 0.18) * env
            buf[i] = (sample * Short.MAX_VALUE * 0.65).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthShockwave(intensity: Float): ShortArray {
        val len = (sampleRate * 0.24f).toInt()
        val buf = ShortArray(len)
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 14.0).toFloat()
            val freq = 260f * exp(-t * 7.5).toFloat() + 65f
            phase += 2.0 * PI * freq / sampleRate
            val noise = (Random.nextFloat() * 2f - 1f) * 0.30f * exp(-t * 22.0).toFloat()
            val sample = (sin(phase) * 0.75 + noise) * env * (0.55f + 0.45f * intensity)
            buf[i] = (sample * Short.MAX_VALUE * 0.7).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthThump(intensity: Float): ShortArray {
        val len = (sampleRate * 0.11f).toInt()
        val buf = ShortArray(len)
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 32.0).toFloat()
            val freq = 155f * exp(-t * 12.0).toFloat() + 55f
            phase += 2.0 * PI * freq / sampleRate
            val sample = sin(phase) * env * intensity.coerceIn(0.3f, 1f)
            buf[i] = (sample * Short.MAX_VALUE * 0.72).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthBoing(intensity: Float): ShortArray {
        val len = (sampleRate * 0.18f).toInt()
        val buf = ShortArray(len)
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 15.0).toFloat()
            val freq = 340f + sin(t * 75f) * 60f + t * 240f
            phase += 2.0 * PI * freq / sampleRate
            val sample = sin(phase) * env * intensity.coerceIn(0.4f, 1f)
            buf[i] = (sample * Short.MAX_VALUE * 0.52).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthHeartCrack(): ShortArray {
        val len = (sampleRate * 0.19f).toInt()
        val buf = ShortArray(len)
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 18.0).toFloat()
            val freq = 420f - t * 1400f
            phase += 2.0 * PI * freq.coerceAtLeast(110f) / sampleRate
            val sample = (sin(phase) * 0.65 + (Random.nextFloat() * 2f - 1f) * 0.25) * env
            buf[i] = (sample * Short.MAX_VALUE * 0.58).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthPaperRip(): ShortArray {
        val len = (sampleRate * 0.30f).toInt()
        val buf = ShortArray(len)
        var prev = 0f
        for (i in 0 until len) {
            val t = i.toFloat() / sampleRate
            val env = (sin((t / 0.30f) * PI).coerceIn(0.0, 1.0)).toFloat()
            val raw = (Random.nextFloat() * 2f - 1f)
            // High-pass papery crinkle
            val crinkle = (raw - prev * 0.72f) * env * (0.65f + 0.35f * sin(t * 95f))
            prev = raw
            buf[i] = (crinkle * Short.MAX_VALUE * 0.68).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthChime(freq: Float, duration: Float): ShortArray {
        val len = (sampleRate * duration).toInt()
        val buf = ShortArray(len)
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 18.0).toFloat()
            phase += 2.0 * PI * freq / sampleRate
            val sample = sin(phase) * env
            buf[i] = (sample * Short.MAX_VALUE * 0.42).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthFanfare(): ShortArray {
        val notes = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.5f)
        val noteLen = (sampleRate * 0.11f).toInt()
        val buf = ShortArray(noteLen * notes.size + (sampleRate * 0.18f).toInt())
        notes.forEachIndexed { idx, freq ->
            var phase = 0.0
            val start = idx * noteLen
            val dur = if (idx == notes.lastIndex) noteLen + (sampleRate * 0.18f).toInt() else noteLen
            for (i in 0 until dur) {
                val t = i.toFloat() / sampleRate
                val env = exp(-t * (if (idx == notes.lastIndex) 6.5 else 14.0)).toFloat()
                phase += 2.0 * PI * freq / sampleRate
                val sample = sin(phase) * env * 0.55f
                if (start + i < buf.size) {
                    buf[start + i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
        }
        return buf
    }

    private fun playPcm(samples: ShortArray) {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        val byteLen = samples.size * 2
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setBufferSizeInBytes(maxOf(minBuf, byteLen))
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(samples, 0, samples.size)
        track.play()
        val sleepMs = (samples.size * 1000L / sampleRate) + 40L
        Thread.sleep(sleepMs)
        track.stop()
        track.release()
    }
}
