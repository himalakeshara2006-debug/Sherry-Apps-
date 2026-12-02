package com.example.media

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import com.example.R
import com.example.data.SampleCulturalCatalog
import com.example.localization.BilingualText
import com.example.model.JahutaSong
import com.example.model.SongCategory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

data class AudioPlayerState(
    val currentSong: JahutaSong? = null,
    val isPlaying: Boolean = false,
    val positionSeconds: Int = 0,
    val isPlayerSheetOpen: Boolean = false,
    val isExternalMp3: Boolean = false
) {
    val progressFraction: Float
        get() {
            val total = currentSong?.durationSeconds ?: 1
            return (positionSeconds.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f)
        }
}

class TraditionalAudioEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playbackJob: Job? = null
    private var synthJob: Job? = null
    private var audioTrack: AudioTrack? = null
    private var mediaPlayer: MediaPlayer? = null

    private val _state = MutableStateFlow(AudioPlayerState())
    val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

    fun playSong(song: JahutaSong, openSheet: Boolean = false) {
        val sameSong = _state.value.currentSong?.id == song.id && !_state.value.isExternalMp3
        if (sameSong && _state.value.isPlaying) {
            if (openSheet) _state.update { it.copy(isPlayerSheetOpen = true) }
            return
        }
        releaseMediaPlayer()
        val startPos = if (sameSong) _state.value.positionSeconds else 0
        _state.update {
            it.copy(
                currentSong = song,
                isPlaying = true,
                positionSeconds = startPos,
                isPlayerSheetOpen = openSheet || it.isPlayerSheetOpen,
                isExternalMp3 = false
            )
        }
        startLoops(song)
    }

    fun playExternalMp3(
        id: String,
        title: String,
        groupOrArtistName: String,
        sourcePathOrUrl: String,
        openSheet: Boolean = true
    ) {
        stopLoops()
        releaseMediaPlayer()

        val mp3Song = JahutaSong(
            id = "mp3_$id",
            title = BilingualText(title, title),
            artistId = id,
            artistName = BilingualText(groupOrArtistName, groupOrArtistName),
            category = SongCategory.SARASWATHI_POOJA,
            durationSeconds = 180,
            tempoBpm = 100,
            basePitchHz = 261.63,
            instruments = BilingualText("Group MP3 Recording • JAHUTA", "නාට්‍ය කණ්ඩායම් MP3 ගීතය"),
            lyricsExcerpt = BilingualText(
                "$title — $groupOrArtistName",
                "$title — $groupOrArtistName"
            ),
            artworkRes = R.drawable.img_jahuta_dholki_music
        )

        _state.update {
            it.copy(
                currentSong = mp3Song,
                isPlaying = false,
                positionSeconds = 0,
                isPlayerSheetOpen = openSheet,
                isExternalMp3 = true
            )
        }

        scope.launch(Dispatchers.IO) {
            try {
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    setDataSource(sourcePathOrUrl)
                    setOnPreparedListener { mp ->
                        val durSec = (mp.duration / 1000).coerceAtLeast(1)
                        _state.update { cur ->
                            cur.copy(
                                currentSong = cur.currentSong?.copy(durationSeconds = durSec),
                                isPlaying = true,
                                positionSeconds = 0
                            )
                        }
                        mp.start()
                        startExternalProgressLoop()
                    }
                    setOnCompletionListener {
                        _state.update { cur -> cur.copy(isPlaying = false, positionSeconds = 0) }
                        playbackJob?.cancel()
                    }
                    setOnErrorListener { _, _, _ ->
                        _state.update { cur -> cur.copy(isPlaying = false) }
                        playbackJob?.cancel()
                        true
                    }
                    prepareAsync()
                }
                mediaPlayer = player
            } catch (_: Throwable) {
                _state.update { cur -> cur.copy(isPlaying = false) }
            }
        }
    }

    private fun startExternalProgressLoop() {
        playbackJob?.cancel()
        playbackJob = scope.launch {
            while (isActive && _state.value.isPlaying && _state.value.isExternalMp3) {
                val posSec = runCatching { (mediaPlayer?.currentPosition ?: 0) / 1000 }.getOrDefault(0)
                _state.update { it.copy(positionSeconds = posSec) }
                delay(500L)
            }
        }
    }

    fun togglePlayPause() {
        val current = _state.value.currentSong ?: return
        if (_state.value.isExternalMp3) {
            val mp = mediaPlayer ?: return
            if (_state.value.isPlaying) {
                runCatching { if (mp.isPlaying) mp.pause() }
                playbackJob?.cancel()
                _state.update { it.copy(isPlaying = false) }
            } else {
                runCatching { mp.start() }
                _state.update { it.copy(isPlaying = true) }
                startExternalProgressLoop()
            }
            return
        }
        if (_state.value.isPlaying) {
            pause()
        } else {
            _state.update { it.copy(isPlaying = true) }
            startLoops(current)
        }
    }

    fun pause() {
        if (_state.value.isExternalMp3) {
            runCatching { mediaPlayer?.takeIf { it.isPlaying }?.pause() }
            playbackJob?.cancel()
            _state.update { it.copy(isPlaying = false) }
            return
        }
        stopLoops()
        _state.update { it.copy(isPlaying = false) }
    }

    fun seekTo(seconds: Int) {
        val song = _state.value.currentSong ?: return
        val clamped = seconds.coerceIn(0, song.durationSeconds)
        if (_state.value.isExternalMp3) {
            runCatching { mediaPlayer?.seekTo(clamped * 1000) }
        }
        _state.update {
            it.copy(positionSeconds = clamped)
        }
    }

    fun skipNext() {
        val current = _state.value.currentSong ?: SampleCulturalCatalog.songs.firstOrNull() ?: return
        if (_state.value.isExternalMp3) {
            playSong(SampleCulturalCatalog.songs.first(), openSheet = _state.value.isPlayerSheetOpen)
            return
        }
        val idx = SampleCulturalCatalog.songs.indexOfFirst { it.id == current.id }
        val next = SampleCulturalCatalog.songs[(idx + 1) % SampleCulturalCatalog.songs.size]
        playSong(next, openSheet = _state.value.isPlayerSheetOpen)
    }

    fun skipPrevious() {
        val current = _state.value.currentSong ?: SampleCulturalCatalog.songs.firstOrNull() ?: return
        if (_state.value.isExternalMp3) {
            playSong(SampleCulturalCatalog.songs.first(), openSheet = _state.value.isPlayerSheetOpen)
            return
        }
        val idx = SampleCulturalCatalog.songs.indexOfFirst { it.id == current.id }
        val prevIdx = if (idx <= 0) SampleCulturalCatalog.songs.lastIndex else idx - 1
        playSong(SampleCulturalCatalog.songs[prevIdx], openSheet = _state.value.isPlayerSheetOpen)
    }

    fun setSheetOpen(open: Boolean) {
        _state.update { it.copy(isPlayerSheetOpen = open) }
    }

    private fun startLoops(song: JahutaSong) {
        stopLoops()
        playbackJob = scope.launch {
            while (isActive) {
                delay(1000L)
                val s = _state.value
                if (!s.isPlaying) break
                val nextSec = s.positionSeconds + 1
                if (nextSec >= song.durationSeconds) {
                    skipNext()
                    break
                } else {
                    _state.update { it.copy(positionSeconds = nextSec) }
                }
            }
        }
        synthJob = scope.launch {
            runDholkiAndDroneSynth(song)
        }
    }

    private fun runDholkiAndDroneSynth(song: JahutaSong) {
        val sampleRate = 22050
        val beatSamples = ((60.0 / song.tempoBpm) * sampleRate).toInt().coerceAtLeast(4000)
        val buffer = ShortArray(beatSamples)
        val minBufSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(beatSamples * 2)

        val track = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBufSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (_: Throwable) {
            null
        }

        if (track == null) return
        audioTrack = track
        try {
            track.play()
            var beatIndex = 0
            val pentatonicRatios = doubleArrayOf(1.0, 1.125, 1.25, 1.5, 1.667, 1.5, 1.25, 1.125)
            while (scope.isActive && _state.value.isPlaying && !_state.value.isExternalMp3) {
                val melodyHz = song.basePitchHz * pentatonicRatios[beatIndex % pentatonicRatios.size]
                val isAccent = beatIndex % 4 == 0
                val isTrebleStrike = beatIndex % 2 == 1
                for (i in 0 until beatSamples) {
                    val t = i.toDouble() / sampleRate
                    val drone = 0.14 * sin(2.0 * PI * (song.basePitchHz * 0.5) * t) +
                        0.12 * sin(2.0 * PI * melodyHz * t) * exp(-1.6 * t)
                    val drum = if (isAccent) {
                        val freqDrop = 145.0 * exp(-18.0 * t) + 68.0
                        0.42 * sin(2.0 * PI * freqDrop * t) * exp(-11.0 * t)
                    } else if (isTrebleStrike) {
                        0.26 * sin(2.0 * PI * 420.0 * t) * exp(-22.0 * t)
                    } else {
                        0.18 * sin(2.0 * PI * 110.0 * t) * exp(-14.0 * t)
                    }
                    val mixed = ((drone + drum) * 18000.0).toInt().coerceIn(-32767, 32767)
                    buffer[i] = mixed.toShort()
                }
                track.write(buffer, 0, buffer.size)
                beatIndex++
            }
        } catch (_: Throwable) {
            // Audio hardware unavailable or interrupted cleanly
        } finally {
            try {
                track.stop()
                track.release()
            } catch (_: Throwable) {
            }
            if (audioTrack === track) audioTrack = null
        }
    }

    private fun stopLoops() {
        playbackJob?.cancel()
        playbackJob = null
        synthJob?.cancel()
        synthJob = null
        try {
            audioTrack?.pause()
            audioTrack?.flush()
        } catch (_: Throwable) {
        }
    }

    private fun releaseMediaPlayer() {
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    fun release() {
        stopLoops()
        releaseMediaPlayer()
    }
}
