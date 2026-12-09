package com.example.audio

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
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Polyphonic EDM Synthesizer, Percussion Engine & Sound Designer for FUN RUSH.
 * - 5 synchronized channels: Kick, Snare/Clap/Perc, Funky Bass, Chord Arp, Lead Melody.
 * - Anti-boredom arrangement: cycles A-B-A-C sections with dynamic fills, octave lifts,
 *   random remix variation tracks on long sessions, and smooth fade-in/crossfades.
 * - Dynamic intensity: Final Round boost + Final Stretch finish-line climax layer.
 * - Soft-knee tanh limiter prevents clipping on both headphones and mobile speakers.
 */
class SoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    @Volatile var masterMuted: Boolean = false
        set(value) {
            field = value
            if (value) stopMusic()
        }

    @Volatile var lobbyMusicEnabled: Boolean = true
    @Volatile var gameplayMusicEnabled: Boolean = true
    @Volatile var sfxEnabled: Boolean = true
    @Volatile var musicVolume: Float = 0.65f
    @Volatile var sfxVolume: Float = 0.80f

    // Dynamic gameplay intensity parameters
    @Volatile var finalRoundBoost: Boolean = false
    @Volatile var finishClimaxActive: Boolean = false

    @Volatile private var currentTrackId: Int = -99
    @Volatile private var isCurrentlyLobby: Boolean = false
    @Volatile private var lastFootstepMs: Long = 0L
    @Volatile private var lastSlideMs: Long = 0L

    private val sampleRate = 32000

    fun startLobbyMusic() {
        isCurrentlyLobby = true
        if (masterMuted || !lobbyMusicEnabled) {
            stopMusic()
            return
        }
        startTrackInternal(MusicCatalog.lobbyTrack, isLobby = true)
    }

    fun startMapMusic(musicThemeId: Int, randomizeVariation: Boolean = false) {
        isCurrentlyLobby = false
        if (masterMuted || !gameplayMusicEnabled) {
            stopMusic()
            return
        }
        val base = MusicCatalog.trackForMap(musicThemeId)
        val chosen = if (randomizeVariation && Random.nextInt(5) == 0) {
            // Anti-boredom occasional cross-track remix pick on repeat runs
            MusicCatalog.mapTracks[(musicThemeId + Random.nextInt(1, 4)) % MusicCatalog.mapTracks.size]
        } else base
        startTrackInternal(chosen, isLobby = false)
    }

    fun previewTrack(track: MusicTrackDefinition) {
        isCurrentlyLobby = track.id == MusicCatalog.lobbyTrack.id
        if (masterMuted) return
        startTrackInternal(track, isLobby = isCurrentlyLobby, forceRestart = true)
    }

    fun refreshPlaybackSettings() {
        if (masterMuted) {
            stopMusic()
            return
        }
        if (isCurrentlyLobby && !lobbyMusicEnabled) stopMusic()
        if (!isCurrentlyLobby && !gameplayMusicEnabled) stopMusic()
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
        currentTrackId = -99
    }

    private fun startTrackInternal(
        track: MusicTrackDefinition,
        isLobby: Boolean,
        forceRestart: Boolean = false
    ) {
        if (!forceRestart && currentTrackId == track.id && musicJob?.isActive == true) return
        stopMusic()
        currentTrackId = track.id

        musicJob = scope.launch {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            val audioTrack = try {
                AudioTrack.Builder()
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
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Throwable) {
                return@launch
            }

            try {
                audioTrack.play()
                var step = 0
                var phaseLead = 0.0
                var phaseLead2 = 0.0
                var phaseBass = 0.0
                var phaseArp = 0.0
                var phaseKick = 0.0
                var fadeEnvelope = 0.0f
                val noiseRng = Random(track.id * 97 + 13)

                while (isActive && !masterMuted && (if (isLobby) lobbyMusicEnabled else gameplayMusicEnabled)) {
                    val tempoMult = when {
                        finishClimaxActive -> 1.09f
                        finalRoundBoost -> 1.05f
                        else -> 1.0f
                    }
                    val effectiveBpm = track.bpm * tempoMult
                    val samplesPerStep = (sampleRate * 60f / effectiveBpm / 4f).toInt().coerceAtLeast(900) // 16th notes
                    val buffer = ShortArray(samplesPerStep)

                    // 64-step 4-section form (A -> B -> A -> C) + anti-boredom octave lift every 2nd cycle
                    val cycle = (step / 64) % 4
                    val sectionIdx = (step / 16) % 4
                    val barStep = step % 16
                    val pattern = when (sectionIdx) {
                        0 -> track.sectionA
                        1 -> track.sectionB
                        2 -> track.sectionA
                        else -> track.sectionC
                    }

                    val melNoteRaw = pattern[barStep]
                    val hasLeadNote = melNoteRaw >= 0
                    val octaveLift = if ((cycle % 2 == 1 && sectionIdx == 3) || finishClimaxActive) 12 else 0
                    val melMidi = if (hasLeadNote) {
                        track.rootMidi + octaveLift + track.scaleIntervals[melNoteRaw % track.scaleIntervals.size]
                    } else 60
                    val leadFreq = midiToFreq(melMidi)

                    val bassDegree = track.bassPattern[barStep]
                    val bassMidi = track.rootMidi - 24 + track.scaleIntervals[bassDegree % track.scaleIntervals.size]
                    val bassFreq = midiToFreq(bassMidi)

                    val chordRoot = track.chordRoots[(step / 4) % track.chordRoots.size]
                    val arpOffsets = intArrayOf(0, 2, 4, 2)
                    val arpDegree = chordRoot + arpOffsets[step % 4]
                    val arpMidi = track.rootMidi - 12 + track.scaleIntervals[arpDegree % track.scaleIntervals.size]
                    val arpFreq = midiToFreq(arpMidi)

                    val isKick = (barStep % 4 == 0) || (track.percStyle == PercStyle.TROPICAL_BONGO && barStep == 10)
                    val isSnare = (barStep == 4 || barStep == 12) || (sectionIdx == 3 && barStep >= 14)
                    val isHat = (barStep % 2 == 1) || finishClimaxActive || finalRoundBoost

                    val targetVol = musicVolume.coerceIn(0f, 1f) * 0.42f

                    for (i in 0 until samplesPerStep) {
                        fadeEnvelope = (fadeEnvelope + 0.00018f).coerceAtMost(1.0f)
                        val t = i.toFloat() / samplesPerStep

                        // 1. Kick drum (pitch-drop sine)
                        var kickSample = 0f
                        if (isKick) {
                            val kickFreq = 52.0 + 130.0 * exp(-t * 10.0)
                            phaseKick += 2.0 * PI * kickFreq / sampleRate
                            kickSample = (sin(phaseKick) * exp(-t * 5.2)).toFloat() * 0.55f
                        }

                        // 2. Snare / Clap / Hi-hat / Percussion
                        var percSample = 0f
                        if (isSnare) {
                            val noise = (noiseRng.nextFloat() * 2f - 1f)
                            percSample += noise * exp(-t * 9.0f) * 0.28f
                        }
                        if (isHat) {
                            val noise = (noiseRng.nextFloat() * 2f - 1f)
                            val hatDecay = if (track.percStyle == PercStyle.WINTER_SLEIGH) 12f else 22f
                            percSample += noise * exp(-t * hatDecay) * (if (finishClimaxActive) 0.14f else 0.09f)
                        }

                        // 3. Funky Bass
                        phaseBass += 2.0 * PI * bassFreq / sampleRate
                        val bassEnv = exp(-t * 3.8f)
                        val bassWave = ((sin(phaseBass) * 0.72 + sin(phaseBass * 2.0) * 0.28)).toFloat() * bassEnv * 0.38f

                        // 4. Chord Arpeggio
                        phaseArp += 2.0 * PI * arpFreq / sampleRate
                        val arpEnv = exp(-t * 5.0f)
                        val arpWave = sin(phaseArp).toFloat() * arpEnv * (if (finalRoundBoost || finishClimaxActive) 0.22f else 0.14f)

                        // 5. Lead Melody with anti-boredom timbre modulation
                        var leadSample = 0f
                        if (hasLeadNote) {
                            phaseLead += 2.0 * PI * leadFreq / sampleRate
                            phaseLead2 += 2.0 * PI * (leadFreq * 1.004) / sampleRate
                            val envLead = when (track.leadType) {
                                SynthLeadType.MARIMBA_PLUCK -> exp(-t * 8.5f)
                                SynthLeadType.BELL_FM -> exp(-t * 6.0f)
                                else -> exp(-t * 3.2f)
                            }
                            val rawLead = when (track.leadType) {
                                SynthLeadType.BRIGHT_SAW -> ((sin(phaseLead) + 0.5 * sin(phaseLead2 * 2.0) + 0.25 * sin(phaseLead * 3.0)) * 0.58).toFloat()
                                SynthLeadType.SQUARE_CHIP -> if (sin(phaseLead) >= 0) 0.62f else -0.62f
                                SynthLeadType.MARIMBA_PLUCK -> (sin(phaseLead) * 0.8 + sin(phaseLead * 4.0) * 0.2 * exp(-t * 14f)).toFloat()
                                SynthLeadType.BELL_FM -> sin(phaseLead + 1.4 * sin(phaseLead * 2.0) * exp(-t * 6f)).toFloat()
                                SynthLeadType.BRASS_SYNTH -> ((sin(phaseLead) + 0.6 * sin(phaseLead * 2.0) + 0.35 * sin(phaseLead * 3.0)) * 0.52).toFloat()
                            }
                            leadSample = rawLead * envLead * 0.34f
                        }

                        // Soft-knee limiter (tanh) avoids digital clipping & harsh volume spikes
                        val summed = (kickSample + percSample + bassWave + arpWave + leadSample) * targetVol * fadeEnvelope
                        val limited = tanh(summed.toDouble()).toFloat()
                        buffer[i] = (limited.coerceIn(-0.96f, 0.96f) * Short.MAX_VALUE).toInt().toShort()
                    }

                    audioTrack.write(buffer, 0, buffer.size)
                    step++
                }
            } catch (_: Throwable) {
            } finally {
                try {
                    audioTrack.pause()
                    audioTrack.flush()
                    audioTrack.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    // --- MATCH INTRO & DYNAMIC FANFARES ---
    fun playMatchIntro() {
        if (masterMuted || !sfxEnabled) return
        playArpeggio(listOf(392f, 493.88f, 587.33f, 783.99f), stepMs = 75)
    }

    fun playCountdown(stepNum: Int) {
        if (masterMuted || !sfxEnabled) return
        when (stepNum) {
            3 -> playToneSweep(440f, 440f, 120, 0, 0.7f)
            2 -> playToneSweep(523.25f, 523.25f, 120, 0, 0.75f)
            1 -> playToneSweep(659.25f, 659.25f, 130, 0, 0.8f)
            else -> playArpeggio(listOf(523.25f, 659.25f, 783.99f, 1046.5f), stepMs = 60)
        }
    }

    fun playFinalRoundStinger() {
        if (masterMuted || !sfxEnabled) return
        playArpeggio(listOf(440f, 554.37f, 659.25f, 880f, 1108.73f), stepMs = 70)
    }

    // --- GAMEPLAY SOUND EFFECTS ---
    fun playFootstep() {
        val now = System.currentTimeMillis()
        if (now - lastFootstepMs < 190L) return
        lastFootstepMs = now
        playToneSweep(160f, 95f, 34, 0, 0.28f)
    }

    fun playSlide() {
        val now = System.currentTimeMillis()
        if (now - lastSlideMs < 240L) return
        lastSlideMs = now
        playToneSweep(640f, 420f, 75, 2, 0.32f)
    }

    fun playJump() = playToneSweep(310f, 720f, 115, 0, 0.75f)
    fun playLand() = playToneSweep(180f, 85f, 55, 0, 0.48f)
    fun playDive() = playToneSweep(580f, 240f, 135, 1, 0.75f)
    fun playBounce() = playToneSweep(250f, 980f, 175, 0, 0.85f)
    fun playBump() = playToneSweep(210f, 70f, 125, 2, 0.85f)
    fun playFall() = playToneSweep(480f, 110f, 270, 1, 0.78f)
    fun playCheckpoint() = playArpeggio(listOf(587.33f, 783.99f, 987.77f), stepMs = 55)
    fun playEmote() = playArpeggio(listOf(523.25f, 659.25f, 783.99f), stepMs = 50)
    fun playCoin() = playArpeggio(listOf(987.77f, 1318.51f), stepMs = 50)
    fun playReward() = playArpeggio(listOf(523.25f, 659.25f, 783.99f, 1046.5f), stepMs = 65)
    fun playClick() = playToneSweep(680f, 840f, 40, 0, 0.55f)
    fun playQualify() = playArpeggio(listOf(523.25f, 659.25f, 783.99f, 1046.5f), stepMs = 80)
    fun playVictory() = playArpeggio(listOf(523.25f, 659.25f, 783.99f, 659.25f, 783.99f, 1046.5f, 1318.51f), stepMs = 85)
    fun playDefeat() = playArpeggio(listOf(440f, 392f, 349.23f, 293.66f), stepMs = 110)

    private fun playToneSweep(
        startFreq: Float,
        endFreq: Float,
        durationMs: Int,
        waveType: Int,
        gain: Float
    ) {
        if (masterMuted || !sfxEnabled) return
        scope.launch {
            val count = (sampleRate * durationMs / 1000).coerceAtLeast(256)
            val samples = ShortArray(count)
            var phase = 0.0
            val vol = sfxVolume.coerceIn(0f, 1f) * gain * 0.42f
            for (i in 0 until count) {
                val p = i.toFloat() / count
                val freq = startFreq + (endFreq - startFreq) * p
                phase += 2.0 * PI * freq / sampleRate
                val env = (1f - p) * (1f - p)
                val raw = when (waveType) {
                    1 -> if (sin(phase) >= 0) 0.7f else -0.7f
                    2 -> (sin(phase) + 0.5 * sin(phase * 2.3)).toFloat() * 0.65f
                    else -> sin(phase).toFloat()
                }
                val limited = tanh((raw * env * vol).toDouble()).toFloat()
                samples[i] = (limited.coerceIn(-0.95f, 0.95f) * Short.MAX_VALUE).toInt().toShort()
            }
            writeSfxBuffer(samples)
        }
    }

    private fun playArpeggio(freqs: List<Float>, stepMs: Int) {
        if (masterMuted || !sfxEnabled) return
        scope.launch {
            val stepSamples = (sampleRate * stepMs / 1000).coerceAtLeast(256)
            val total = stepSamples * freqs.size
            val samples = ShortArray(total)
            var phase = 0.0
            val vol = sfxVolume.coerceIn(0f, 1f) * 0.36f
            freqs.forEachIndexed { idx, freq ->
                for (j in 0 until stepSamples) {
                    val p = j.toFloat() / stepSamples
                    phase += 2.0 * PI * freq / sampleRate
                    val env = exp(-p * 3.0f)
                    val s = tanh((sin(phase) * env * vol)).toFloat()
                    samples[idx * stepSamples + j] = (s.coerceIn(-0.95f, 0.95f) * Short.MAX_VALUE).toInt().toShort()
                }
            }
            writeSfxBuffer(samples)
        }
    }

    private fun writeSfxBuffer(samples: ShortArray) {
        val track = try {
            AudioTrack.Builder()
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
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        } catch (_: Throwable) {
            return
        }
        try {
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep((samples.size * 1000L / sampleRate) + 35L)
        } catch (_: Throwable) {
        } finally {
            try {
                track.release()
            } catch (_: Throwable) {
            }
        }
    }

    private fun midiToFreq(midi: Int): Double {
        return 440.0 * 2.0.pow((midi - 69) / 12.0)
    }
}
