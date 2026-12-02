package com.example.media

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

val LocalAmbienceEngine = staticCompositionLocalOf<JahutaAmbienceEngine?> { null }

class JahutaAmbienceEngine(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private var soundPool: SoundPool? = null
    private var touchSoundId: Int = 0
    @Volatile
    private var soundLoaded: Boolean = false
    @Volatile
    private var lastTouchTimeMs: Long = 0L

    init {
        initSoundPool()
    }

    private fun initSoundPool() {
        scope.launch(Dispatchers.IO) {
            runCatching {
                val fxDir = File(appContext.cacheDir, "jahuta_fx").apply { mkdirs() }
                val chimeFile = File(fxDir, "touch_chime_v1.wav")
                if (!chimeFile.exists() || chimeFile.length() < 512L) {
                    writeTouchChimeWav(chimeFile)
                }
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val pool = SoundPool.Builder()
                    .setMaxStreams(3)
                    .setAudioAttributes(attrs)
                    .build()
                pool.setOnLoadCompleteListener { _, sampleId, status ->
                    if (status == 0 && sampleId == touchSoundId) {
                        soundLoaded = true
                    }
                }
                touchSoundId = pool.load(chimeFile.absolutePath, 1)
                soundPool = pool
            }
        }
    }

    fun playTouchChime() {
        val now = System.currentTimeMillis()
        if (now - lastTouchTimeMs < 65L) return
        lastTouchTimeMs = now
        val pool = soundPool ?: return
        if (!soundLoaded || touchSoundId == 0) return
        runCatching {
            pool.play(touchSoundId, 0.32f, 0.32f, 1, 0, 1.0f)
        }
    }

    private fun writeTouchChimeWav(outFile: File) {
        val sampleRate = 22050
        val durationSec = 0.14
        val numSamples = (sampleRate * durationSec).toInt()
        val pcmBytes = ByteArray(numSamples * 2)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val env = (1.0 - exp(-220.0 * t)) * exp(-24.0 * t)
            val tone = 0.55 * sin(2.0 * PI * 987.77 * t) +
                0.30 * sin(2.0 * PI * 1480.0 * t) +
                0.15 * sin(2.0 * PI * 1975.53 * t)
            val s = (tone * env * 22000.0).toInt().coerceIn(-32767, 32767).toShort()
            pcmBytes[i * 2] = (s.toInt() and 0xFF).toByte()
            pcmBytes[i * 2 + 1] = ((s.toInt() shr 8) and 0xFF).toByte()
        }
        val dataSize = pcmBytes.size
        val totalDataLen = dataSize + 36
        FileOutputStream(outFile).use { fos ->
            val header = ByteArray(44)
            header[0] = 'R'.code.toByte(); header[1] = 'I'.code.toByte()
            header[2] = 'F'.code.toByte(); header[3] = 'F'.code.toByte()
            writeIntLe(header, 4, totalDataLen)
            header[8] = 'W'.code.toByte(); header[9] = 'A'.code.toByte()
            header[10] = 'V'.code.toByte(); header[11] = 'E'.code.toByte()
            header[12] = 'f'.code.toByte(); header[13] = 'm'.code.toByte()
            header[14] = 't'.code.toByte(); header[15] = ' '.code.toByte()
            writeIntLe(header, 16, 16)
            writeShortLe(header, 20, 1)
            writeShortLe(header, 22, 1)
            writeIntLe(header, 24, sampleRate)
            writeIntLe(header, 28, sampleRate * 2)
            writeShortLe(header, 32, 2)
            writeShortLe(header, 34, 16)
            header[36] = 'd'.code.toByte(); header[37] = 'a'.code.toByte()
            header[38] = 't'.code.toByte(); header[39] = 'a'.code.toByte()
            writeIntLe(header, 40, dataSize)
            fos.write(header)
            fos.write(pcmBytes)
        }
    }

    private fun writeIntLe(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xFF).toByte()
        buf[offset + 1] = ((value shr 8) and 0xFF).toByte()
        buf[offset + 2] = ((value shr 16) and 0xFF).toByte()
        buf[offset + 3] = ((value shr 24) and 0xFF).toByte()
    }

    private fun writeShortLe(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xFF).toByte()
        buf[offset + 1] = ((value shr 8) and 0xFF).toByte()
    }

    fun release() {
        runCatching { soundPool?.release() }
        soundPool = null
        scope.cancel()
    }
}
