package com.jeysi.pawstry.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Zero-dependency procedural storybook audio synthesizer backed by SoundPool + gentle haptics.
 * Generates warm pentatonic marimba/kalimba plucks, brass bakery bells, and cozy harp chords
 * once into app cacheDir so playback is instant, polyphonic, and lightweight.
 */
class CozyAudioEngine(context: Context) {

    enum class CozySound {
        PLUCK_0,
        PLUCK_1,
        PLUCK_2,
        PLUCK_3,
        PLUCK_4,
        OVEN_DING,
        SERVE_CHIME,
        TIP_CLINK,
        DOOR_BELL,
        UPGRADE_HARP,
        RUSH_FANFARE
    }

    private val appContext = context.applicationContext
    private val sampleIds = ConcurrentHashMap<CozySound, Int>()
    private val readyIds = ConcurrentHashMap.newKeySet<Int>()
    private var pluckStep = 0

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(8)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
        .apply {
            setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) readyIds.add(sampleId)
            }
        }

    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    init {
        prepareSynthesizedSounds()
    }

    fun playStationTap(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (soundEnabled) {
            val notes = arrayOf(
                CozySound.PLUCK_0,
                CozySound.PLUCK_1,
                CozySound.PLUCK_2,
                CozySound.PLUCK_3,
                CozySound.PLUCK_4
            )
            play(notes[pluckStep % notes.size], volume = 0.55f)
            pluckStep++
        }
        if (hapticsEnabled) hapticTick()
    }

    fun playOvenDing(soundEnabled: Boolean) {
        if (soundEnabled) play(CozySound.OVEN_DING, volume = 0.45f)
    }

    fun playGuestArrived(soundEnabled: Boolean) {
        if (soundEnabled) play(CozySound.DOOR_BELL, volume = 0.30f)
    }

    fun playGuestServed(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (soundEnabled) play(CozySound.SERVE_CHIME, volume = 0.62f)
        if (hapticsEnabled) hapticClick()
    }

    fun playTipCollected(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (soundEnabled) play(CozySound.TIP_CLINK, volume = 0.58f)
        if (hapticsEnabled) hapticTick()
    }

    fun playUpgrade(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (soundEnabled) play(CozySound.UPGRADE_HARP, volume = 0.70f)
        if (hapticsEnabled) hapticWarmDouble()
    }

    fun playRushFanfare(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (soundEnabled) play(CozySound.RUSH_FANFARE, volume = 0.75f)
        if (hapticsEnabled) hapticWarmDouble()
    }

    private fun play(sound: CozySound, volume: Float) {
        val id = sampleIds[sound] ?: return
        if (id in readyIds) {
            soundPool.play(id, volume, volume, 1, 0, 1f)
        }
    }

    private fun hapticTick() {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        runCatching {
            val effect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
            } else {
                VibrationEffect.createOneShot(12L, 75)
            }
            v.vibrate(effect)
        }
    }

    private fun hapticClick() {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        runCatching {
            val effect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
            } else {
                VibrationEffect.createOneShot(20L, 120)
            }
            v.vibrate(effect)
        }
    }

    private fun hapticWarmDouble() {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        runCatching {
            v.vibrate(
                VibrationEffect.createWaveform(
                    longArrayOf(0L, 18L, 48L, 26L),
                    intArrayOf(0, 115, 0, 165),
                    -1
                )
            )
        }
    }

    private fun prepareSynthesizedSounds() {
        val dir = File(appContext.cacheDir, "cozy_sfx_v1").apply { mkdirs() }

        // F major pentatonic warm wooden marimba plucks: F4, G4, A4, C5, D5
        loadOrCreate(dir, CozySound.PLUCK_0) { synthPluck(349.23, 0.19) }
        loadOrCreate(dir, CozySound.PLUCK_1) { synthPluck(392.00, 0.19) }
        loadOrCreate(dir, CozySound.PLUCK_2) { synthPluck(440.00, 0.19) }
        loadOrCreate(dir, CozySound.PLUCK_3) { synthPluck(523.25, 0.20) }
        loadOrCreate(dir, CozySound.PLUCK_4) { synthPluck(587.33, 0.21) }

        loadOrCreate(dir, CozySound.OVEN_DING) { synthBell(1046.5, 0.38) }
        loadOrCreate(dir, CozySound.SERVE_CHIME) { synthArpeggio(doubleArrayOf(523.25, 659.25, 783.99), 0.055, 0.34) }
        loadOrCreate(dir, CozySound.TIP_CLINK) { synthArpeggio(doubleArrayOf(880.0, 1174.66), 0.045, 0.24) }
        loadOrCreate(dir, CozySound.DOOR_BELL) { synthArpeggio(doubleArrayOf(659.25, 523.25), 0.085, 0.30) }
        loadOrCreate(dir, CozySound.UPGRADE_HARP) { synthArpeggio(doubleArrayOf(349.23, 440.0, 523.25, 698.46), 0.065, 0.46) }
        loadOrCreate(dir, CozySound.RUSH_FANFARE) { synthArpeggio(doubleArrayOf(440.0, 523.25, 659.25, 880.0, 1046.5), 0.06, 0.56) }
    }

    private fun loadOrCreate(dir: File, sound: CozySound, generator: () -> ByteArray) {
        runCatching {
            val file = File(dir, "${sound.name.lowercase()}.wav")
            if (!file.exists() || file.length() < 44) {
                FileOutputStream(file).use { it.write(generator()) }
            }
            val id = soundPool.load(file.absolutePath, 1)
            if (id != 0) sampleIds[sound] = id
        }
    }

    private fun synthPluck(freqHz: Double, durationSec: Double): ByteArray {
        val sampleRate = 22050
        val count = (sampleRate * durationSec).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val attack = (t / 0.008).coerceAtMost(1.0)
            val env = attack * exp(-t * 14.5)
            val body = sin(2.0 * PI * freqHz * t) * 0.76 +
                sin(2.0 * PI * (freqHz * 2.0) * t) * 0.18 * exp(-t * 22.0) +
                sin(2.0 * PI * (freqHz * 3.0) * t) * 0.06 * exp(-t * 35.0)
            samples[i] = (body * env * 22000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        return encodeWav(samples, sampleRate)
    }

    private fun synthBell(freqHz: Double, durationSec: Double): ByteArray {
        val sampleRate = 22050
        val count = (sampleRate * durationSec).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val attack = (t / 0.004).coerceAtMost(1.0)
            val env = attack * exp(-t * 8.0)
            val wave = sin(2.0 * PI * freqHz * t) * 0.68 +
                sin(2.0 * PI * (freqHz * 2.01) * t) * 0.22 * exp(-t * 14.0) +
                sin(2.0 * PI * (freqHz * 3.0) * t) * 0.10 * exp(-t * 24.0)
            samples[i] = (wave * env * 19000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        return encodeWav(samples, sampleRate)
    }

    private fun synthArpeggio(freqs: DoubleArray, stepSec: Double, tailSec: Double): ByteArray {
        val sampleRate = 22050
        val totalSec = stepSec * (freqs.size - 1) + tailSec
        val count = (sampleRate * totalSec).toInt()
        val mix = DoubleArray(count)
        for (n in freqs.indices) {
            val startSample = (n * stepSec * sampleRate).toInt()
            val freq = freqs[n]
            for (i in startSample until count) {
                val t = (i - startSample).toDouble() / sampleRate
                val attack = (t / 0.008).coerceAtMost(1.0)
                val env = attack * exp(-t * 9.0)
                val tone = sin(2.0 * PI * freq * t) * 0.75 +
                    sin(2.0 * PI * (freq * 2.0) * t) * 0.25 * exp(-t * 16.0)
                mix[i] += tone * env * (15500.0 / freqs.size.coerceAtLeast(2) * 1.45)
            }
        }
        val samples = ShortArray(count) { i ->
            mix[i].toInt().coerceIn(-32767, 32767).toShort()
        }
        return encodeWav(samples, sampleRate)
    }

    private fun encodeWav(samples: ShortArray, sampleRate: Int): ByteArray {
        val dataBytes = samples.size * 2
        val out = ByteArrayOutputStream(44 + dataBytes)
        fun writeAscii(s: String) = s.forEach { out.write(it.code) }
        fun writeIntLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
            out.write((v shr 16) and 0xFF)
            out.write((v shr 24) and 0xFF)
        }
        fun writeShortLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
        }

        writeAscii("RIFF")
        writeIntLE(36 + dataBytes)
        writeAscii("WAVE")
        writeAscii("fmt ")
        writeIntLE(16)
        writeShortLE(1) // PCM
        writeShortLE(1) // Mono
        writeIntLE(sampleRate)
        writeIntLE(sampleRate * 2)
        writeShortLE(2)
        writeShortLE(16)
        writeAscii("data")
        writeIntLE(dataBytes)
        for (s in samples) {
            writeShortLE(s.toInt())
        }
        return out.toByteArray()
    }

    fun release() {
        runCatching { soundPool.release() }
    }
}
