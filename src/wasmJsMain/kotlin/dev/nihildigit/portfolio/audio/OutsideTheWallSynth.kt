package dev.nihildigit.portfolio.audio

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

/** Single polyphonic score event, modeled after Piko's ShineOnSynth. */
data class SynthScoreNote(
    val startMs: Long,
    val durationMs: Int,
    val frequencyHz: Float,
    val gain: Float = 1f,
    val isPad: Boolean = false,
)

/**
 * Bars 1–8 of Pink Floyd's "Outside the Wall" (Roger Waters, 1979),
 * transcribed directly from the published C Major 6/8 score (MN0045208):
 * "All alone, or in twos, the ones who really love you /
 *  Walk up and down outside the wall."
 */
private fun outsideTheWallScore(eighthMs: Long = 275L): Pair<List<SynthScoreNote>, Long> {
    fun at(eighth: Int) = eighth * eighthMs
    fun len(eighths: Int) = (eighths * eighthMs).toInt()

    // Concert pitch frequencies (A4 = 440 Hz, C Major)
    val d2 = 73.42f
    val f2 = 87.31f
    val g2 = 98.00f
    val c3 = 130.81f
    val d3 = 146.83f
    val e3 = 164.81f
    val f3 = 174.61f
    val g3 = 196.00f
    val a3 = 220.00f
    val b3 = 246.94f
    val c4 = 261.63f
    val d4 = 293.66f
    val e4 = 329.63f
    val f4 = 349.23f

    val notes = buildList {
        // --- Melody (warm clarinet / vocal lead) ---
        // Bar 1 (C): All (2) a-(1) lone (1) or (1) in (1)
        add(SynthScoreNote(at(0), len(2), e4, gain = 0.95f))
        add(SynthScoreNote(at(2), len(1), e4, gain = 0.82f))
        add(SynthScoreNote(at(3), len(1), e4, gain = 0.88f))
        add(SynthScoreNote(at(4), len(1), e4, gain = 0.84f))
        add(SynthScoreNote(at(5), len(1), f4, gain = 0.92f))

        // Bar 2 (C): twos (5) The (1)
        add(SynthScoreNote(at(6), len(5), e4, gain = 1.00f))
        add(SynthScoreNote(at(11), len(1), e4, gain = 0.82f))

        // Bar 3 (C -> F): ones (2) who (1) real-(2) ly (1)
        add(SynthScoreNote(at(12), len(2), e4, gain = 0.94f))
        add(SynthScoreNote(at(14), len(1), c4, gain = 0.85f))
        add(SynthScoreNote(at(15), len(2), c4, gain = 0.90f))
        add(SynthScoreNote(at(17), len(1), d4, gain = 0.88f))

        // Bar 4 (C): love (1) you (5)
        add(SynthScoreNote(at(18), len(1), e4, gain = 0.96f))
        add(SynthScoreNote(at(19), len(5), c4, gain = 0.94f))

        // Bar 5 (G): Walk (3) up (2) and (1)
        add(SynthScoreNote(at(24), len(3), d4, gain = 0.96f))
        add(SynthScoreNote(at(27), len(2), d4, gain = 0.90f))
        add(SynthScoreNote(at(29), len(1), d4, gain = 0.84f))

        // Bar 6 (G7): down (3) out-(1) side (1) the (1)
        add(SynthScoreNote(at(30), len(3), d4, gain = 0.96f))
        add(SynthScoreNote(at(33), len(1), d4, gain = 0.88f))
        add(SynthScoreNote(at(34), len(1), c4, gain = 0.86f))
        add(SynthScoreNote(at(35), len(1), b3, gain = 0.84f))

        // Bar 7–8 (C -> F -> C): wall (9)
        add(SynthScoreNote(at(36), len(9), c4, gain = 1.00f))

        // --- Soft accordion / acoustic pad accompaniment ---
        // Bar 1 (C)
        add(SynthScoreNote(at(0), len(3), c3, gain = 0.85f, isPad = true))
        add(SynthScoreNote(at(0), len(3), g3, gain = 0.70f, isPad = true))
        add(SynthScoreNote(at(3), len(3), c3, gain = 0.78f, isPad = true))
        add(SynthScoreNote(at(3), len(3), g3, gain = 0.65f, isPad = true))

        // Bar 2 (C)
        add(SynthScoreNote(at(6), len(3), c3, gain = 0.85f, isPad = true))
        add(SynthScoreNote(at(6), len(6), g3, gain = 0.68f, isPad = true))
        add(SynthScoreNote(at(9), len(3), g2, gain = 0.75f, isPad = true))

        // Bar 3 (C -> F)
        add(SynthScoreNote(at(12), len(3), c3, gain = 0.85f, isPad = true))
        add(SynthScoreNote(at(12), len(3), g3, gain = 0.68f, isPad = true))
        add(SynthScoreNote(at(15), len(3), f2, gain = 0.82f, isPad = true))
        add(SynthScoreNote(at(15), len(3), a3, gain = 0.68f, isPad = true))

        // Bar 4 (C)
        add(SynthScoreNote(at(18), len(3), c3, gain = 0.85f, isPad = true))
        add(SynthScoreNote(at(18), len(6), g3, gain = 0.68f, isPad = true))
        add(SynthScoreNote(at(21), len(3), g2, gain = 0.72f, isPad = true))

        // Bar 5 (G)
        add(SynthScoreNote(at(24), len(3), g2, gain = 0.82f, isPad = true))
        add(SynthScoreNote(at(24), len(3), b3, gain = 0.66f, isPad = true))
        add(SynthScoreNote(at(27), len(3), d2 * 2f, gain = 0.74f, isPad = true))
        add(SynthScoreNote(at(27), len(3), b3, gain = 0.62f, isPad = true))

        // Bar 6 (G7)
        add(SynthScoreNote(at(30), len(3), g2, gain = 0.82f, isPad = true))
        add(SynthScoreNote(at(30), len(3), b3, gain = 0.66f, isPad = true))
        add(SynthScoreNote(at(33), len(3), g2, gain = 0.78f, isPad = true))
        add(SynthScoreNote(at(33), len(3), f3, gain = 0.62f, isPad = true))

        // Bar 7–8 (C -> F descending cadence -> C resolution)
        add(SynthScoreNote(at(36), len(3), c3, gain = 0.88f, isPad = true))
        add(SynthScoreNote(at(36), len(3), g3, gain = 0.68f, isPad = true))
        add(SynthScoreNote(at(39), len(1), f3, gain = 0.76f, isPad = true))
        add(SynthScoreNote(at(39), len(1), a3, gain = 0.66f, isPad = true))
        add(SynthScoreNote(at(40), len(1), e3, gain = 0.72f, isPad = true))
        add(SynthScoreNote(at(40), len(1), g3, gain = 0.62f, isPad = true))
        add(SynthScoreNote(at(41), len(1), d3, gain = 0.70f, isPad = true))
        add(SynthScoreNote(at(41), len(1), f3, gain = 0.58f, isPad = true))
        add(SynthScoreNote(at(42), len(6), c3, gain = 0.90f, isPad = true))
        add(SynthScoreNote(at(42), len(6), e3, gain = 0.65f, isPad = true))
        add(SynthScoreNote(at(42), len(6), g3, gain = 0.70f, isPad = true))
    }

    return notes to (at(48) + 900L)
}

private var cachedWav: ByteArray? = null

/**
 * Pure-Kotlin mathematical synthesis of "Outside the Wall" (Bars 1–8) as a 16-bit mono WAV,
 * modeled after Piko's ShineOnSynth with warm clarinet-like odd harmonics, soft accordion pad,
 * and gentle 320ms room echo.
 */
fun synthesizeOutsideTheWallWav(sampleRate: Int = 22050): ByteArray {
    cachedWav?.let { return it }
    val (notes, totalDurationMs) = outsideTheWallScore()
    val totalSamples = (sampleRate.toLong() * totalDurationMs / 1000L).toInt().coerceAtLeast(1)
    val dry = FloatArray(totalSamples)
    val twoPi = 2.0 * PI

    for (note in notes) {
        val startSample = (sampleRate.toLong() * note.startMs / 1000L).toInt()
        if (startSample >= totalSamples) continue
        val durSamples = (sampleRate.toLong() * note.durationMs / 1000L).toInt().coerceAtLeast(1)
        val endSample = (startSample + durSamples).coerceAtMost(totalSamples)
        val freq = note.frequencyHz.toDouble()
        val detuneFreq = freq * if (note.isPad) 1.0020 else 1.0018
        val attackSamples = (sampleRate * if (note.isPad) 0.12 else 0.035).toInt().coerceAtLeast(1)
        val releaseSamples = (sampleRate * if (note.isPad) 0.22 else 0.085).toInt().coerceAtLeast(1)
        val baseGain = note.gain.toDouble() * if (note.isPad) 0.12 else 0.25

        for (i in startSample until endSample) {
            val local = i - startSample
            val t = local.toDouble() / sampleRate
            val attack = if (local < attackSamples) local.toDouble() / attackSamples else 1.0
            val remaining = endSample - i
            val release = if (remaining < releaseSamples) {
                (remaining.toDouble() / releaseSamples).coerceIn(0.0, 1.0)
            } else {
                1.0
            }
            val sample = if (note.isPad) {
                // Soft accordion / reed pad
                val padEnv = 0.88 + 0.12 * exp(-t * 0.7)
                val f1 = sin(twoPi * freq * t)
                val f1b = sin(twoPi * detuneFreq * t + 0.4) * 0.42
                val f2 = sin(twoPi * freq * 2.0 * t) * 0.14
                val f3 = sin(twoPi * freq * 3.0 * t) * 0.06
                (f1 + f1b + f2 + f3) * padEnv * attack * release * baseGain
            } else {
                // Warm clarinet-tinted melody (strong fundamental + odd harmonics 3rd/5th, subtle 2nd)
                val env1 = 0.72 + 0.28 * exp(-t * 0.9)
                val env3 = exp(-t * 1.6)
                val vibrato = 1.0 + 0.0022 * sin(twoPi * 4.7 * t) * (1.0 - exp(-t * 3.2))
                val f1 = sin(twoPi * freq * vibrato * t) * env1
                val chorus = sin(twoPi * detuneFreq * t + 0.5) * env1 * 0.18
                val f2 = sin(twoPi * freq * 2.0 * t) * exp(-t * 2.4) * 0.07
                val f3 = sin(twoPi * freq * 3.0 * t) * env3 * 0.24
                val f5 = sin(twoPi * freq * 5.0 * t) * exp(-t * 3.2) * 0.06
                (f1 + chorus + f2 + f3 + f5) * attack * release * baseGain
            }
            dry[i] += sample.toFloat()
        }
    }

    // Gentle 320ms room echo + tail fade-out
    val delay1 = (sampleRate * 0.32).toInt()
    val fadeOutSamples = (sampleRate * 0.8).toInt()
    val pcm = ByteArray(totalSamples * 2)
    for (i in 0 until totalSamples) {
        var mixed = dry[i].toDouble()
        if (i >= delay1) mixed += dry[i - delay1] * 0.20
        val tail = if (i > totalSamples - fadeOutSamples) {
            ((totalSamples - i).toDouble() / fadeOutSamples).coerceIn(0.0, 1.0)
        } else {
            1.0
        }
        val shaped = tanh(mixed * 1.05) * tail
        val s = (shaped * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
        pcm[i * 2] = (s and 0xFF).toByte()
        pcm[i * 2 + 1] = ((s ushr 8) and 0xFF).toByte()
    }

    return wrapPcm16MonoAsWav(pcm, sampleRate).also { cachedWav = it }
}

private fun wrapPcm16MonoAsWav(
    pcm: ByteArray,
    sampleRate: Int,
): ByteArray {
    val dataSize = pcm.size
    val byteRate = sampleRate * 2
    val out = ByteArray(44 + dataSize)
    fun putAscii(offset: Int, text: String) {
        for (i in text.indices) out[offset + i] = text[i].code.toByte()
    }
    fun putIntLE(offset: Int, value: Int) {
        out[offset] = (value and 0xFF).toByte()
        out[offset + 1] = ((value ushr 8) and 0xFF).toByte()
        out[offset + 2] = ((value ushr 16) and 0xFF).toByte()
        out[offset + 3] = ((value ushr 24) and 0xFF).toByte()
    }
    fun putShortLE(offset: Int, value: Int) {
        out[offset] = (value and 0xFF).toByte()
        out[offset + 1] = ((value ushr 8) and 0xFF).toByte()
    }
    putAscii(0, "RIFF")
    putIntLE(4, 36 + dataSize)
    putAscii(8, "WAVE")
    putAscii(12, "fmt ")
    putIntLE(16, 16)
    putShortLE(20, 1)
    putShortLE(22, 1)
    putIntLE(24, sampleRate)
    putIntLE(28, byteRate)
    putShortLE(32, 2)
    putShortLE(34, 16)
    putAscii(36, "data")
    putIntLE(40, dataSize)
    pcm.copyInto(out, destinationOffset = 44)
    return out
}
