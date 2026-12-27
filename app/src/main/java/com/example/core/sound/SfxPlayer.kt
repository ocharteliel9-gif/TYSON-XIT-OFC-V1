package com.example.core.sound

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.core.model.SfxPreset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

object SfxPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private const val SAMPLE_RATE = 22050

    fun play(preset: SfxPreset) {
        scope.launch {
            runCatching {
                val samples = synthesize(preset)
                val byteBuffer = ByteArray(samples.size * 2)
                var i = 0
                for (sample in samples) {
                    val pcm = (sample.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
                    byteBuffer[i++] = (pcm.toInt() and 0xFF).toByte()
                    byteBuffer[i++] = ((pcm.toInt() shr 8) and 0xFF).toByte()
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
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(byteBuffer.size)
                    .build()

                track.write(byteBuffer, 0, byteBuffer.size)
                track.play()
                val durationMs = (samples.size * 1000L) / SAMPLE_RATE + 40L
                kotlinx.coroutines.delay(durationMs)
                track.stop()
                track.release()
            }
        }
    }

    private fun synthesize(preset: SfxPreset): FloatArray = when (preset) {
        SfxPreset.BEEP_ON -> toneSweep(720f, 1180f, 0.11f, 0.35f)
        SfxPreset.BEEP_OFF -> toneSweep(680f, 340f, 0.11f, 0.35f)
        SfxPreset.BUBBLE -> toneSweep(320f, 940f, 0.13f, 0.38f, bubbleWobble = true)
        SfxPreset.CYBER_PULSE -> twoStep(440f, 880f, 0.06f, 0.08f, squareMix = 0.35f)
        SfxPreset.LASER_PING -> toneSweep(1760f, 420f, 0.14f, 0.28f)
        SfxPreset.RELOAD_CLICK -> twoStep(260f, 520f, 0.035f, 0.045f, squareMix = 0.5f)
        SfxPreset.CLASSIC_BEEP -> toneSweep(980f, 980f, 0.10f, 0.28f)
        SfxPreset.SOFT_UI -> toneSweep(520f, 660f, 0.09f, 0.24f)
        SfxPreset.SUCCESS -> threeStep(523.25f, 659.25f, 783.99f, 0.06f)
        SfxPreset.CONFIRM -> twoStep(660f, 990f, 0.055f, 0.085f, squareMix = 0.0f)
        SfxPreset.FUTURE_CLICK -> toneSweep(1200f, 1950f, 0.06f, 0.25f, squareMix = 0.2f)
        SfxPreset.FREEZE_CHIME -> threeStep(1046.5f, 1318.5f, 1568f, 0.055f)
    }

    private fun toneSweep(
        startHz: Float,
        endHz: Float,
        durationSec: Float,
        amp: Float,
        squareMix: Float = 0f,
        bubbleWobble: Boolean = false
    ): FloatArray {
        val count = (SAMPLE_RATE * durationSec).toInt()
        val out = FloatArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            var freq = startHz + (endHz - startHz) * t
            if (bubbleWobble) {
                freq += sin(t * PI * 6.0).toFloat() * 90f
            }
            phase += (2.0 * PI * freq) / SAMPLE_RATE
            val sine = sin(phase).toFloat()
            val sq = if (sine >= 0f) 1f else -1f
            val wave = sine * (1f - squareMix) + sq * squareMix
            val env = when {
                t < 0.08f -> t / 0.08f
                else -> ((1f - t) / 0.92f).coerceIn(0f, 1f)
            }
            out[i] = wave * amp * env
        }
        return out
    }

    private fun twoStep(
        f1: Float,
        f2: Float,
        d1: Float,
        d2: Float,
        squareMix: Float = 0f
    ): FloatArray {
        val a = toneSweep(f1, f1, d1, 0.30f, squareMix)
        val b = toneSweep(f2, f2, d2, 0.32f, squareMix)
        return a + b
    }

    private fun threeStep(f1: Float, f2: Float, f3: Float, stepSec: Float): FloatArray {
        val a = toneSweep(f1, f1, stepSec, 0.24f)
        val b = toneSweep(f2, f2, stepSec, 0.26f)
        val c = toneSweep(f3, f3, stepSec * 1.4f, 0.26f)
        return a + b + c
    }
}
