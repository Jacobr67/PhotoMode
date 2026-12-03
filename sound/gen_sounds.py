"""Photo Mode: original, fully synthesized sounds (no recordings, no samples, no game sounds).
  shutter.wav  two-stage mechanical camera shutter (blade open + close, small spring ring)
  beep.wav     short soft beep for the self-timer countdown
Usage: python3 sound/gen_sounds.py <output folder>   (Python 3 + numpy)
"""
import numpy as np, wave, sys, os
SR = 44100
OUT = sys.argv[1] if len(sys.argv) > 1 else '.'
os.makedirs(OUT, exist_ok=True)
rng = np.random.default_rng(20261201)

def save(name, sig):
    sig = sig / np.max(np.abs(sig)) * 0.8
    pcm = (sig * 32767).astype('<i2')
    w = wave.open(os.path.join(OUT, name), 'wb'); w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
    w.writeframes(pcm.tobytes()); w.close()
    print(name, len(pcm), 'samples', f'{len(pcm) / SR:.2f} s')

def bandnoise(n, lo, hi):
    x = rng.standard_normal(n)
    f = np.fft.rfft(x); fr = np.fft.rfftfreq(n, 1 / SR)
    f[(fr < lo) | (fr > hi)] = 0
    return np.fft.irfft(f, n)

def click(dur, lo, hi, decay, ring_f, ring_lvl):
    n = int(SR * dur); t = np.arange(n) / SR
    s = bandnoise(n, lo, hi) * np.exp(-t * decay)
    s += ring_lvl * np.sin(2 * np.pi * ring_f * t) * np.exp(-t * decay * 0.6)
    return s * np.minimum(1, t / 0.0008)

L = int(SR * 0.32); sh = np.zeros(L)
a = click(0.09, 1500, 9000, 70, 3100, 0.25); sh[:len(a)] += a
b = click(0.12, 900, 6000, 55, 2300, 0.35) * 0.85; i = int(0.075 * SR); sh[i:i + len(b)] += b
c = click(0.05, 300, 2000, 90, 520, 0.4) * 0.4; i = int(0.012 * SR); sh[i:i + len(c)] += c
sh *= np.minimum(1, (L - np.arange(L)) / (0.03 * SR))
save('shutter.wav', sh)

n = int(SR * 0.12); t = np.arange(n) / SR
bp = np.sin(2 * np.pi * 1760 * t) * 0.8 + np.sin(2 * np.pi * 3520 * t) * 0.15
bp *= np.minimum(1, t / 0.004) * np.minimum(1, (n - np.arange(n)) / (0.03 * SR))
save('beep.wav', bp)
