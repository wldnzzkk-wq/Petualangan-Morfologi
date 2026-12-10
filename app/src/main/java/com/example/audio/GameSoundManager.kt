package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundEffect {
    CLICK,
    OPEN_CHALLENGE,
    CORRECT,
    WRONG,
    CONTINUE,
    VICTORY,
    GAME_OVER
}

/**
 * Self-contained synthesized audio engine for "Petualangan di Negeri Morfologi":
 * - Cheerful looping fantasy-adventure marimba Backsound (BGM)
 * - Crisp, friendly cartoon SFX for clicks, challenge open, correct, wrong, continue, victory & game over.
 */
class GameSoundManager {

    private val sampleRate = 22050
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private val _isSoundEnabled = MutableStateFlow(true)
    val isSoundEnabled: StateFlow<Boolean> = _isSoundEnabled.asStateFlow()

    @Volatile
    private var isLifecyclePaused = false

    @Volatile
    private var isGamePaused = false

    private var bgmJob: Job? = null
    private val sfxCache = mutableMapOf<SoundEffect, ShortArray>()

    init {
        // Pre-bake PCM buffers off-UI lazily or fast on init
        scope.launch {
            runCatching {
                SoundEffect.entries.forEach { effect ->
                    sfxCache[effect] = synthesizeEffect(effect)
                }
            }
        }
    }

    fun startBgmIfEnabled() {
        if (!_isSoundEnabled.value || isLifecyclePaused) return
        if (bgmJob?.isActive == true) return

        bgmJob = scope.launch {
            runCatching {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                if (minBuf <= 0) return@runCatching

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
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
                    .setBufferSizeInBytes(minBuf.coerceAtLeast(sampleRate / 2))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                val loopSamples = buildAdventureBgmLoop()
                track.play()

                val chunkSize = 2048
                var cursor = 0
                while (isActive && _isSoundEnabled.value && !isLifecyclePaused) {
                    if (isGamePaused) {
                        val silence = ShortArray(chunkSize)
                        track.write(silence, 0, silence.size)
                        continue
                    }
                    val end = (cursor + chunkSize).coerceAtMost(loopSamples.size)
                    val sliceLen = end - cursor
                    track.write(loopSamples, cursor, sliceLen)
                    cursor = if (end >= loopSamples.size) 0 else end
                }

                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    fun stopBgm() {
        bgmJob?.cancel()
        bgmJob = null
    }

    fun toggleSound() {
        setSoundEnabled(!_isSoundEnabled.value)
    }

    fun setSoundEnabled(enabled: Boolean) {
        _isSoundEnabled.value = enabled
        if (enabled) {
            play(SoundEffect.CLICK)
            startBgmIfEnabled()
        } else {
            stopBgm()
        }
    }

    fun setLifecyclePaused(paused: Boolean) {
        isLifecyclePaused = paused
        if (paused) {
            stopBgm()
        } else {
            startBgmIfEnabled()
        }
    }

    fun setGamePaused(paused: Boolean) {
        isGamePaused = paused
    }

    fun play(effect: SoundEffect) {
        if (!_isSoundEnabled.value) return
        scope.launch {
            runCatching {
                val samples = sfxCache[effect] ?: synthesizeEffect(effect).also { sfxCache[effect] = it }
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val byteCount = (samples.size * 2).coerceAtLeast(minBuf)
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
                    .setBufferSizeInBytes(byteCount)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                val durationMs = ((samples.size * 1000L) / sampleRate) + 80L
                kotlinx.coroutines.delay(durationMs)
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    fun release() {
        stopBgm()
        scope.cancel()
    }

    private fun synthesizeEffect(effect: SoundEffect): ShortArray {
        return when (effect) {
            SoundEffect.CLICK -> renderNotes(
                listOf(
                    Note(659.25, 0.0, 0.045, 0.30),
                    Note(880.00, 0.025, 0.055, 0.25)
                ),
                totalSec = 0.09
            )
            SoundEffect.OPEN_CHALLENGE -> renderNotes(
                listOf(
                    Note(523.25, 0.00, 0.09, 0.28),
                    Note(659.25, 0.06, 0.10, 0.28),
                    Note(783.99, 0.12, 0.14, 0.30)
                ),
                totalSec = 0.28
            )
            SoundEffect.CORRECT -> renderNotes(
                listOf(
                    Note(523.25, 0.00, 0.11, 0.30),
                    Note(659.25, 0.08, 0.11, 0.30),
                    Note(783.99, 0.16, 0.13, 0.32),
                    Note(1046.50, 0.24, 0.26, 0.36)
                ),
                totalSec = 0.52
            )
            SoundEffect.WRONG -> renderNotes(
                listOf(
                    Note(349.23, 0.00, 0.13, 0.28, harmonic = 0.30),
                    Note(293.66, 0.12, 0.14, 0.28, harmonic = 0.30),
                    Note(220.00, 0.24, 0.20, 0.30, harmonic = 0.25)
                ),
                totalSec = 0.46
            )
            SoundEffect.CONTINUE -> renderNotes(
                listOf(
                    Note(493.88, 0.00, 0.09, 0.26),
                    Note(587.33, 0.07, 0.09, 0.28),
                    Note(783.99, 0.14, 0.16, 0.30)
                ),
                totalSec = 0.32
            )
            SoundEffect.VICTORY -> renderNotes(
                listOf(
                    Note(523.25, 0.00, 0.13, 0.32),
                    Note(659.25, 0.11, 0.13, 0.32),
                    Note(783.99, 0.22, 0.13, 0.34),
                    Note(1046.50, 0.34, 0.22, 0.38),
                    Note(783.99, 0.56, 0.13, 0.30),
                    Note(1046.50, 0.69, 0.38, 0.40),
                    Note(523.25, 0.69, 0.38, 0.20)
                ),
                totalSec = 1.12
            )
            SoundEffect.GAME_OVER -> renderNotes(
                listOf(
                    Note(392.00, 0.00, 0.18, 0.28),
                    Note(329.63, 0.18, 0.18, 0.28),
                    Note(293.66, 0.36, 0.18, 0.28),
                    Note(261.63, 0.54, 0.34, 0.30)
                ),
                totalSec = 0.90
            )
        }
    }

    /**
     * Generates a gentle, playful 6.4-second looping fantasy-adventure marimba melody + warm bassline.
     */
    private fun buildAdventureBgmLoop(): ShortArray {
        val beat = 0.40 // 150 BPM eighth-note bouncy adventure groove
        val melody = listOf(
            523.25, 659.25, 783.99, 659.25, // C5 E5 G5 E5
            880.00, 783.99, 659.25, 587.33, // A5 G5 E5 D5
            523.25, 587.33, 659.25, 783.99, // C5 D5 E5 G5
            659.25, 587.33, 523.25, 587.33, // E5 D5 C5 D5
            698.46, 880.00, 783.99, 698.46, // F5 A5 G5 F5
            659.25, 783.99, 659.25, 523.25, // E5 G5 E5 C5
            587.33, 659.25, 783.99, 880.00, // D5 E5 G5 A5
            783.99, 659.25, 587.33, 523.25  // G5 E5 D5 C5
        )
        val bassRoots = listOf(
            261.63, 261.63, 220.00, 220.00,
            196.00, 196.00, 261.63, 196.00,
            174.61, 174.61, 261.63, 261.63,
            196.00, 196.00, 261.63, 196.00
        )

        val stepSec = 0.22
        val totalSec = melody.size * stepSec
        val notes = mutableListOf<Note>()

        melody.forEachIndexed { idx, freq ->
            notes.add(Note(freq = freq, startSec = idx * stepSec, durationSec = stepSec * 0.92, volume = 0.11, harmonic = 0.18))
            if (idx % 2 == 0) {
                val bassFreq = bassRoots[(idx / 2) % bassRoots.size]
                notes.add(Note(freq = bassFreq, startSec = idx * stepSec, durationSec = stepSec * 1.75, volume = 0.08, harmonic = 0.05))
            }
        }
        return renderNotes(notes, totalSec)
    }

    private data class Note(
        val freq: Double,
        val startSec: Double,
        val durationSec: Double,
        val volume: Double,
        val harmonic: Double = 0.22
    )

    private fun renderNotes(notes: List<Note>, totalSec: Double): ShortArray {
        val totalSamples = (totalSec * sampleRate).toInt().coerceAtLeast(1)
        val mix = DoubleArray(totalSamples)

        for (note in notes) {
            val startIdx = (note.startSec * sampleRate).toInt().coerceAtLeast(0)
            val lenSamples = (note.durationSec * sampleRate).toInt().coerceAtLeast(1)
            val attackSamples = (0.012 * sampleRate).toInt().coerceAtLeast(1)

            for (i in 0 until lenSamples) {
                val idx = startIdx + i
                if (idx >= totalSamples) break
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / lenSamples
                val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                val decay = exp(-3.4 * progress)
                val envelope = attack * decay
                val wave = sin(2.0 * PI * note.freq * t) +
                    note.harmonic * sin(2.0 * PI * (note.freq * 2.0) * t)
                mix[idx] += wave * note.volume * envelope
            }
        }

        return ShortArray(totalSamples) { idx ->
            val clamped = mix[idx].coerceIn(-0.95, 0.95)
            (clamped * Short.MAX_VALUE).toInt().toShort()
        }
    }
}
