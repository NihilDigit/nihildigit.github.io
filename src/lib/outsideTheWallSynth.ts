/**
 * Pure TypeScript synthesis of Pink Floyd's "Outside the Wall" (Bars 1–8, C Major 6/8),
 * ported 1:1 from OutsideTheWallSynth.kt.
 */

interface SynthScoreNote {
  startMs: number;
  durationMs: number;
  frequencyHz: number;
  gain?: number;
  isPad?: boolean;
}

function outsideTheWallScore(eighthMs = 275): { notes: SynthScoreNote[]; totalDurationMs: number } {
  const at = (eighth: number) => eighth * eighthMs;
  const len = (eighths: number) => eighths * eighthMs;

  const d2 = 73.42;
  const f2 = 87.31;
  const g2 = 98.0;
  const c3 = 130.81;
  const d3 = 146.83;
  const e3 = 164.81;
  const f3 = 174.61;
  const g3 = 196.0;
  const a3 = 220.0;
  const b3 = 246.94;
  const c4 = 261.63;
  const d4 = 293.66;
  const e4 = 329.63;
  const f4 = 349.23;

  const notes: SynthScoreNote[] = [
    // Melody (warm clarinet / vocal lead)
    { startMs: at(0), durationMs: len(2), frequencyHz: e4, gain: 0.95 },
    { startMs: at(2), durationMs: len(1), frequencyHz: e4, gain: 0.82 },
    { startMs: at(3), durationMs: len(1), frequencyHz: e4, gain: 0.88 },
    { startMs: at(4), durationMs: len(1), frequencyHz: e4, gain: 0.84 },
    { startMs: at(5), durationMs: len(1), frequencyHz: f4, gain: 0.92 },

    { startMs: at(6), durationMs: len(5), frequencyHz: e4, gain: 1.0 },
    { startMs: at(11), durationMs: len(1), frequencyHz: e4, gain: 0.82 },

    { startMs: at(12), durationMs: len(2), frequencyHz: e4, gain: 0.94 },
    { startMs: at(14), durationMs: len(1), frequencyHz: c4, gain: 0.85 },
    { startMs: at(15), durationMs: len(2), frequencyHz: c4, gain: 0.9 },
    { startMs: at(17), durationMs: len(1), frequencyHz: d4, gain: 0.88 },

    { startMs: at(18), durationMs: len(1), frequencyHz: e4, gain: 0.96 },
    { startMs: at(19), durationMs: len(5), frequencyHz: c4, gain: 0.94 },

    { startMs: at(24), durationMs: len(3), frequencyHz: d4, gain: 0.96 },
    { startMs: at(27), durationMs: len(2), frequencyHz: d4, gain: 0.9 },
    { startMs: at(29), durationMs: len(1), frequencyHz: d4, gain: 0.84 },

    { startMs: at(30), durationMs: len(3), frequencyHz: d4, gain: 0.96 },
    { startMs: at(33), durationMs: len(1), frequencyHz: d4, gain: 0.88 },
    { startMs: at(34), durationMs: len(1), frequencyHz: c4, gain: 0.86 },
    { startMs: at(35), durationMs: len(1), frequencyHz: b3, gain: 0.84 },

    { startMs: at(36), durationMs: len(9), frequencyHz: c4, gain: 1.0 },

    // Soft accordion / acoustic pad accompaniment
    { startMs: at(0), durationMs: len(3), frequencyHz: c3, gain: 0.85, isPad: true },
    { startMs: at(0), durationMs: len(3), frequencyHz: g3, gain: 0.7, isPad: true },
    { startMs: at(3), durationMs: len(3), frequencyHz: c3, gain: 0.78, isPad: true },
    { startMs: at(3), durationMs: len(3), frequencyHz: g3, gain: 0.65, isPad: true },

    { startMs: at(6), durationMs: len(3), frequencyHz: c3, gain: 0.85, isPad: true },
    { startMs: at(6), durationMs: len(6), frequencyHz: g3, gain: 0.68, isPad: true },
    { startMs: at(9), durationMs: len(3), frequencyHz: g2, gain: 0.75, isPad: true },

    { startMs: at(12), durationMs: len(3), frequencyHz: c3, gain: 0.85, isPad: true },
    { startMs: at(12), durationMs: len(3), frequencyHz: g3, gain: 0.68, isPad: true },
    { startMs: at(15), durationMs: len(3), frequencyHz: f2, gain: 0.82, isPad: true },
    { startMs: at(15), durationMs: len(3), frequencyHz: a3, gain: 0.68, isPad: true },

    { startMs: at(18), durationMs: len(3), frequencyHz: c3, gain: 0.85, isPad: true },
    { startMs: at(18), durationMs: len(6), frequencyHz: g3, gain: 0.68, isPad: true },
    { startMs: at(21), durationMs: len(3), frequencyHz: g2, gain: 0.72, isPad: true },

    { startMs: at(24), durationMs: len(3), frequencyHz: g2, gain: 0.82, isPad: true },
    { startMs: at(24), durationMs: len(3), frequencyHz: b3, gain: 0.66, isPad: true },
    { startMs: at(27), durationMs: len(3), frequencyHz: d2 * 2, gain: 0.74, isPad: true },
    { startMs: at(27), durationMs: len(3), frequencyHz: b3, gain: 0.62, isPad: true },

    { startMs: at(30), durationMs: len(3), frequencyHz: g2, gain: 0.82, isPad: true },
    { startMs: at(30), durationMs: len(3), frequencyHz: b3, gain: 0.66, isPad: true },
    { startMs: at(33), durationMs: len(3), frequencyHz: g2, gain: 0.78, isPad: true },
    { startMs: at(33), durationMs: len(3), frequencyHz: f3, gain: 0.62, isPad: true },

    { startMs: at(36), durationMs: len(3), frequencyHz: c3, gain: 0.88, isPad: true },
    { startMs: at(36), durationMs: len(3), frequencyHz: g3, gain: 0.68, isPad: true },
    { startMs: at(39), durationMs: len(1), frequencyHz: f3, gain: 0.76, isPad: true },
    { startMs: at(39), durationMs: len(1), frequencyHz: a3, gain: 0.66, isPad: true },
    { startMs: at(40), durationMs: len(1), frequencyHz: e3, gain: 0.72, isPad: true },
    { startMs: at(40), durationMs: len(1), frequencyHz: g3, gain: 0.62, isPad: true },
    { startMs: at(41), durationMs: len(1), frequencyHz: d3, gain: 0.7, isPad: true },
    { startMs: at(41), durationMs: len(1), frequencyHz: f3, gain: 0.58, isPad: true },
    { startMs: at(42), durationMs: len(6), frequencyHz: c3, gain: 0.9, isPad: true },
    { startMs: at(42), durationMs: len(6), frequencyHz: e3, gain: 0.65, isPad: true },
    { startMs: at(42), durationMs: len(6), frequencyHz: g3, gain: 0.7, isPad: true },
  ];

  return { notes, totalDurationMs: at(48) + 900 };
}

let cachedBlobUrl: string | null = null;
let activeAudio: HTMLAudioElement | null = null;

function synthesizeWavBlobUrl(sampleRate = 22050): string {
  if (cachedBlobUrl) return cachedBlobUrl;

  const { notes, totalDurationMs } = outsideTheWallScore();
  const totalSamples = Math.max(1, Math.floor((sampleRate * totalDurationMs) / 1000));
  const dry = new Float32Array(totalSamples);
  const twoPi = 2 * Math.PI;

  for (const note of notes) {
    const startSample = Math.floor((sampleRate * note.startMs) / 1000);
    if (startSample >= totalSamples) continue;
    const durSamples = Math.max(1, Math.floor((sampleRate * note.durationMs) / 1000));
    const endSample = Math.min(totalSamples, startSample + durSamples);
    const freq = note.frequencyHz;
    const isPad = !!note.isPad;
    const detuneFreq = freq * (isPad ? 1.002 : 1.0018);
    const attackSamples = Math.max(1, Math.floor(sampleRate * (isPad ? 0.12 : 0.035)));
    const releaseSamples = Math.max(1, Math.floor(sampleRate * (isPad ? 0.22 : 0.085)));
    const baseGain = (note.gain ?? 1) * (isPad ? 0.12 : 0.25);

    for (let i = startSample; i < endSample; i++) {
      const local = i - startSample;
      const t = local / sampleRate;
      const attack = local < attackSamples ? local / attackSamples : 1;
      const remaining = endSample - i;
      const release = remaining < releaseSamples ? Math.max(0, Math.min(1, remaining / releaseSamples)) : 1;

      let sample: number;
      if (isPad) {
        const padEnv = 0.88 + 0.12 * Math.exp(-t * 0.7);
        const f1 = Math.sin(twoPi * freq * t);
        const f1b = Math.sin(twoPi * detuneFreq * t + 0.4) * 0.42;
        const f2 = Math.sin(twoPi * freq * 2 * t) * 0.14;
        const f3 = Math.sin(twoPi * freq * 3 * t) * 0.06;
        sample = (f1 + f1b + f2 + f3) * padEnv * attack * release * baseGain;
      } else {
        const env1 = 0.72 + 0.28 * Math.exp(-t * 0.9);
        const env3 = Math.exp(-t * 1.6);
        const vibrato = 1 + 0.0022 * Math.sin(twoPi * 4.7 * t) * (1 - Math.exp(-t * 3.2));
        const f1 = Math.sin(twoPi * freq * vibrato * t) * env1;
        const chorus = Math.sin(twoPi * detuneFreq * t + 0.5) * env1 * 0.18;
        const f2 = Math.sin(twoPi * freq * 2 * t) * Math.exp(-t * 2.4) * 0.07;
        const f3 = Math.sin(twoPi * freq * 3 * t) * env3 * 0.24;
        const f5 = Math.sin(twoPi * freq * 5 * t) * Math.exp(-t * 3.2) * 0.06;
        sample = (f1 + chorus + f2 + f3 + f5) * attack * release * baseGain;
      }
      dry[i] += sample;
    }
  }

  const delay1 = Math.floor(sampleRate * 0.32);
  const fadeOutSamples = Math.floor(sampleRate * 0.8);
  const dataSize = totalSamples * 2;
  const buffer = new ArrayBuffer(44 + dataSize);
  const view = new DataView(buffer);

  const writeAscii = (offset: number, text: string) => {
    for (let i = 0; i < text.length; i++) view.setUint8(offset + i, text.charCodeAt(i));
  };

  writeAscii(0, 'RIFF');
  view.setUint32(4, 36 + dataSize, true);
  writeAscii(8, 'WAVE');
  writeAscii(12, 'fmt ');
  view.setUint32(16, 16, true);
  view.setUint16(20, 1, true);
  view.setUint16(22, 1, true);
  view.setUint32(24, sampleRate, true);
  view.setUint32(28, sampleRate * 2, true);
  view.setUint16(32, 2, true);
  view.setUint16(34, 16, true);
  writeAscii(36, 'data');
  view.setUint32(40, dataSize, true);

  for (let i = 0; i < totalSamples; i++) {
    let mixed = dry[i];
    if (i >= delay1) mixed += dry[i - delay1] * 0.2;
    const tail = i > totalSamples - fadeOutSamples ? Math.max(0, Math.min(1, (totalSamples - i) / fadeOutSamples)) : 1;
    const shaped = Math.tanh(mixed * 1.05) * tail;
    const s = Math.max(-32768, Math.min(32767, Math.round(shaped * 32767)));
    view.setInt16(44 + i * 2, s, true);
  }

  const blob = new Blob([buffer], { type: 'audio/wav' });
  cachedBlobUrl = URL.createObjectURL(blob);
  return cachedBlobUrl;
}

export function playOutsideTheWall(): void {
  stopOutsideTheWall();
  const audio = new Audio(synthesizeWavBlobUrl());
  activeAudio = audio;
  audio.play().catch(() => {});
}

export function stopOutsideTheWall(): void {
  if (activeAudio) {
    activeAudio.pause();
    activeAudio.currentTime = 0;
    activeAudio = null;
  }
}
