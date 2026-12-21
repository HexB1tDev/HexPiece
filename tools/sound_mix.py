# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""6.0.5: the mixing chain of HexPiece's fighting-style and blade sounds (sounds/piece/fight, sounds/piece/blade): it turns a source
clip into the mod's mono 44.1 kHz Ogg Vorbis file, mixed for the game.

For each kind of clip (an impact, a boom, a flame, a rush of air, a blade, a ring of steel, a hum):
- an EQ that brings the clip to its kind's spectral balance (BALANCE: the blows keep most of their weight under 150 Hz, the bass
  boost, with a clear crack in the mids), or a fixed EQ for the blades and rings;
- a compressor, the silence before the sound trimmed, a click at its very end cut;
- a short room reverb (a convolution with a decaying-noise impulse response that darkens as it fades, with early reflections);
- its loudness brought to its kind's (TARGET: the highest momentary loudness, matched to the mod's other sounds) by a soft clip (the
  impacts take a little crunch, the blades none) and a lookahead limiter at -1 dBFS;
- a short fade, mono, 44.1 kHz, Ogg Vorbis.

Usage: python3 tools/sound_mix.py NAME SOURCE OUT.ogg   (NAME: one of KIND's, e.g. punch, kick_heavy, flame_kick, boom, swing, clash;
needs ffmpeg with libvorbis, numpy and scipy)
"""
import os
import subprocess
import sys
import zlib

import numpy as np
from scipy.signal import lfilter

SR = 44100


def kweight(x, sr=SR):
    # pre-filter (high shelf), as pyloudnorm derives it for any rate
    G, Q, fc = 3.99984385397, 0.7071752369554193, 1681.9744509555319
    A = 10 ** (G / 40)
    w0 = 2 * np.pi * fc / sr
    alpha = np.sin(w0) / (2 * Q)
    b = [A * ((A + 1) + (A - 1) * np.cos(w0) + 2 * np.sqrt(A) * alpha), -2 * A * ((A - 1) + (A + 1) * np.cos(w0)),
         A * ((A + 1) + (A - 1) * np.cos(w0) - 2 * np.sqrt(A) * alpha)]
    a = [(A + 1) - (A - 1) * np.cos(w0) + 2 * np.sqrt(A) * alpha, 2 * ((A - 1) - (A + 1) * np.cos(w0)),
         (A + 1) - (A - 1) * np.cos(w0) - 2 * np.sqrt(A) * alpha]
    y = lfilter(b, a, x)
    # RLB high-pass
    Q, fc = 0.5003270373253953, 38.13547087613982
    w0 = 2 * np.pi * fc / sr
    alpha = np.sin(w0) / (2 * Q)
    b = [(1 + np.cos(w0)) / 2, -(1 + np.cos(w0)), (1 + np.cos(w0)) / 2]
    a = [1 + alpha, -2 * np.cos(w0), 1 - alpha]
    return lfilter(b, a, y)


def momentary_max(x, sr=SR):
    y = kweight(np.concatenate([x, np.zeros(int(0.4 * sr))]), sr) ** 2
    win = int(0.4 * sr)
    c = np.cumsum(np.concatenate([[0.0], y]))
    ms = (c[win:] - c[:-win]) / win
    return -0.691 + 10 * np.log10(ms.max() + 1e-15)



# kind: (eq filter chain, reverb seconds, reverb wet, reverb brightness 0..1, peak dBFS, tail seconds kept after the body)
KINDS = {
    "impact": ("highpass=f=45:p=2|"
               "acompressor=threshold=-18dB:ratio=4:attack=2:release=90:makeup=4", 0.9, 0.22, 0.5, -1.0, 0.5),
    "boom": ("highpass=f=34:p=2|"
             "acompressor=threshold=-20dB:ratio=4:attack=4:release=160:makeup=4", 1.8, 0.26, 0.25, -1.0, 1.2),
    "flame": ("highpass=f=40:p=2|"
              "acompressor=threshold=-18dB:ratio=3:attack=3:release=120:makeup=3", 1.0, 0.2, 0.4, -1.5, 0.5),
    "air": ("highpass=f=45:p=2|"
            "acompressor=threshold=-18dB:ratio=3:attack=2:release=80:makeup=3", 0.7, 0.16, 0.5, -2.0, 0.35),
    "blade": ("highpass=f=60:p=2,bass=g=2:f=140:w=0.7,equalizer=f=6000:t=q:w=1.0:g=1.5,"
              "acompressor=threshold=-18dB:ratio=3:attack=1:release=80:makeup=3", 1.1, 0.2, 0.6, -1.5, 0.5),
    "ring": ("highpass=f=70:p=2,bass=g=2:f=150:w=0.7,equalizer=f=5500:t=q:w=1.0:g=1,"
             "acompressor=threshold=-20dB:ratio=2.5:attack=2:release=150:makeup=2", 1.6, 0.25, 0.65, -1.5, 1.0),
    "voice": ("highpass=f=40:p=2|"
              "acompressor=threshold=-20dB:ratio=2.5:attack=5:release=160:makeup=2", 0.8, 0.1, 0.45, -1.5, 0.6),
    "water": ("highpass=f=35:p=2,lowpass=f=9000|"
              "acompressor=threshold=-20dB:ratio=2.5:attack=4:release=140:makeup=2", 0.7, 0.12, 0.35, -2.0, 0.5),
    "hum": ("highpass=f=35:p=2,highpass=f=30,bass=g=5:f=85:w=0.8,acompressor=threshold=-20dB:ratio=3:attack=10:release=200:makeup=3",
            1.4, 0.22, 0.3, -2.0, 0.8),
    # 6.8.3: the deep set (Six Powers' air techniques and the blades): bass-heavy, the top rolled off so nothing rings, hisses or
    # reads as metal; a darker room
    "deep_air": ("highpass=f=38:p=2,lowpass=f=9000:p=2|"
                 "acompressor=threshold=-18dB:ratio=3.5:attack=2:release=90:makeup=3", 0.8, 0.18, 0.3, -1.5, 0.45),
    "deep_blade": ("highpass=f=40:p=2,lowpass=f=8500:p=2|"
                   "acompressor=threshold=-18dB:ratio=3:attack=2:release=90:makeup=3", 1.0, 0.2, 0.3, -1.5, 0.5),
    "deep_ring": ("highpass=f=36:p=2,lowpass=f=7000:p=2|"
                  "acompressor=threshold=-20dB:ratio=2.5:attack=3:release=160:makeup=2", 1.6, 0.24, 0.25, -1.5, 1.0),
}
KIND = {
    "punch": "impact", "punch_heavy": "impact", "kick": "impact", "kick_heavy": "impact", "haki_hit": "impact",
    "whoosh": "air", "whoosh_heavy": "air", "flame_ignite": "flame", "flame_kick": "flame", "flame_whoosh": "flame",
    "flame_out": "flame", "flame_crackle": "flame",
    "air_shot": "deep_air", "air_blade": "deep_air", "air_step": "deep_air", "shave": "deep_air",
    "boom": "boom", "smash": "boom", "charge": "hum", "slam": "boom", "rumble": "boom",
    "throw": "air", "dash": "impact", "catch": "impact",
    "swing": "deep_blade", "swing_heavy": "deep_blade", "cut": "deep_blade", "clash": "deep_ring", "shing": "deep_ring",
    "draw": "deep_blade", "sheathe": "deep_blade", "click": "deep_blade", "draw_ring": "deep_ring",
    # 6.1.7: the Gura Gura no Mi's quakes (sounds/piece/quake): the air shattering, the ground quaking, deep and reverberant
    "quake": "boom", "crumble": "boom", "wave": "boom", "crack": "ring", "hit": "impact",
    # 6.1.9: the wildlife's voices (sounds/piece/wild): calls and cries kept natural, a little room; the sea's sounds underwater
    "voice": "voice", "voice_loud": "voice", "water": "water", "water_hit": "water",
}


# the highest momentary loudness (LUFS) of each clip, matched to the mod's present sounds
TARGET = {"impact": -14.0, "boom": -11.5, "flame": -14.0, "air": -15.0, "blade": -15.0, "ring": -12.0, "hum": -16.0, "voice": -15.0,
          "water": -17.0, "deep_air": -14.5, "deep_blade": -15.0, "deep_ring": -13.0}
TARGET_NAME = {"punch_heavy": -13.0, "kick_heavy": -13.0, "haki_hit": -13.0, "flame_kick": -13.5, "whoosh": -16.5,
               "rumble": -14.0, "catch": -16.0, "air_step": -16.0, "click": -21.0, "sheathe": -17.0,
               "draw": -16.0, "draw_ring": -14.0, "flame_ignite": -14.5,
               "flame_out": -17.0, "flame_crackle": -18.0}
CEILING = 10 ** (-1.0 / 20)


def limit(y):
    """Lookahead peak limiter: 5 ms lookahead, 60 ms release, ceiling -1 dBFS."""
    look = int(0.005 * SR)
    need = np.minimum(1.0, CEILING / np.maximum(np.abs(y), 1e-12))
    pad = np.concatenate([need, np.ones(look)])
    g = np.array([pad[i:i + look + 1].min() for i in range(len(y))])
    rel = np.exp(-1.0 / (0.06 * SR))
    out = np.empty(len(y))
    cur = 1.0
    for i, v in enumerate(g):
        cur = v if v < cur else v + (cur - v) * rel
        out[i] = cur
    return y * out, 20 * np.log10(out.min())


# the most soft-clipping drive (dB) a kind takes on its way to its loudness: impacts take some crunch, blades and rings none
DRIVE = {"impact": 7.0, "boom": 6.0, "flame": 4.0, "air": 3.0, "blade": 0.0, "ring": 0.0, "hum": 3.0, "voice": 2.0, "water": 2.0,
         "deep_air": 4.0, "deep_blade": 2.0, "deep_ring": 1.0}
LIMIT_MOST = 4.0


def loudness(y, target, drive_most):
    """Brings a clip up to its loudness: soft-clips up to drive_most dB (tanh), then limits up to LIMIT_MOST dB."""
    y = y / np.abs(y).max()
    best = None
    for drive in np.arange(0.0, drive_most + 0.01, 0.5):
        k = 10 ** (drive / 20)
        z = np.tanh(y * k) / np.tanh(k) if drive > 0 else y.copy()
        for extra in np.arange(0.0, LIMIT_MOST + 0.01, 0.5):
            w, red = limit(z * 10 ** (extra / 20) * CEILING)
            best = (w, red, drive)
            if momentary_max(w) >= target:
                w *= 10 ** ((target - momentary_max(w)) / 20)
                return w, f"{red:.1f} dB limit, {drive:.1f} dB drive"
    w, red, drive = best
    return w, f"{red:.1f} dB limit, {drive:.1f} dB drive, short of {target} by {target - momentary_max(w):.1f}"


def impulse(seconds, brightness, seed):
    """A room's impulse response: decaying noise, early reflections and a tail that darkens as it fades."""
    rng = np.random.default_rng(seed)
    n = int(seconds * SR)
    t = np.arange(n) / SR
    noise = rng.standard_normal(n)
    # darken: one-pole low-pass whose cutoff falls with time
    out = np.empty(n)
    y = 0.0
    a0 = 0.15 + 0.8 * brightness
    for i in range(n):
        a = a0 * (1.0 - 0.85 * i / n)
        y += a * (noise[i] - y)
        out[i] = y
    env = np.exp(-6.9 * t / seconds)
    ir = out * env
    pre = int(0.012 * SR)
    ir = np.concatenate([np.zeros(pre), ir])
    for d, g in ((0.007, 0.5), (0.013, 0.35), (0.021, 0.25), (0.029, 0.18)):
        ir[int(d * SR)] += g
    return ir / np.sqrt(np.sum(ir ** 2))


# spectral balance each kind is matched to: the share (dB) of the clip's energy in <150 Hz, 150-600, 600-1.5k, 1.5-4k,
# 4-10k and 10k+; impacts and booms keep most of their weight in the bass (the bass boost) with a clear smack in the mids
BANDS = ((30, 150), (150, 600), (600, 1500), (1500, 4000), (4000, 10000), (10000, 20000))
BALANCE = {"impact": (-2.5, -7, -11, -10, -15, -26), "boom": (-1.5, -7, -12, -13, -19, -32),
           "flame": (-4, -5, -9, -11, -14, -22), "air": (-6, -6, -8, -8, -10, -18),
           # 6.8.3: the deep set: most of the weight under 150 Hz, enough body in the mids to carry, the top kept low
           "deep_air": (-2.5, -6, -10, -13, -19, -32), "deep_blade": (-3, -6, -10, -12, -18, -30),
           "deep_ring": (-2.5, -6, -11, -14, -20, -32)}
BALANCE_NAME = {"throw": (-3, -5, -9, -11, -15, -24), "dash": (-3, -6, -10, -11, -14, -24),
                "flame_out": None}
MOST_BOOST = 12.0
# compressed sources stop near 16 kHz: the top bands take less boost so nothing harsh or swirly is raised
TOP_BOOST = np.array([12.0, 12.0, 12.0, 12.0, 9.0, 6.0])


def shares(x):
    f = np.fft.rfftfreq(len(x), 1 / SR)
    p = np.abs(np.fft.rfft(x)) ** 2
    total = sum(p[(f >= lo) & (f < hi)].sum() for lo, hi in BANDS)
    return np.array([10 * np.log10(p[(f >= lo) & (f < hi)].sum() / total + 1e-12) for lo, hi in BANDS])


def eq(gains):
    g = gains
    return (f"bass=g={g[0]:.2f}:f=110:w=0.7,equalizer=f=300:t=o:w=2:g={g[1]:.2f},equalizer=f=950:t=o:w=1.3:g={g[2]:.2f},"
            f"equalizer=f=2450:t=o:w=1.4:g={g[3]:.2f},equalizer=f=6300:t=o:w=1.3:g={g[4]:.2f},treble=g={g[5]:.2f}:f=11000:w=0.7")


def matched(path, pre, balance):
    """The EQ that brings a clip to the balance (three passes, each band within -12..+12 dB)."""
    gains = np.zeros(len(BANDS))
    for _ in range(4):
        x = decode(path, pre + "," + eq(gains))
        gains = np.clip(gains + 0.8 * (np.array(balance) - shares(x)), -MOST_BOOST, TOP_BOOST)
    return eq(gains), gains


def decode(path, chain):
    cmd = ["ffmpeg", "-v", "error", "-i", path, "-af", "aresample=44100," + chain + ",pan=mono|c0=0.5*c0+0.5*c1",
           "-f", "f32le", "-ac", "1", "-ar", str(SR), "-"]
    return np.frombuffer(subprocess.run(cmd, capture_output=True, check=True).stdout, dtype=np.float32).astype(np.float64)


def mix(name, source, out):
    """Mixes {@code source} (any format ffmpeg reads) into {@code out} as the clip {@code name}."""
    base = name
    kind = KINDS[KIND[base]]
    chain, rsec, wet, bright, peak, tail = kind
    raw = source
    balance = BALANCE_NAME.get(base, BALANCE.get(KIND[base]))
    if balance is not None:
        pre, post = chain.split("|")
        fix, gains = matched(raw, pre, balance)
        chain = pre + "," + fix + "," + post
    chain = chain.replace("|", ",")
    x = decode(raw, chain)
    # a source clip may end on a click in its last few milliseconds: cut it and fade the end before the reverb
    x = x[:-int(0.045 * SR)]
    x[-int(0.015 * SR):] *= np.linspace(1, 0, int(0.015 * SR))
    # trim the silence before the sound starts
    level = np.abs(x)
    thr = level.max() * (0.12 if KIND[base] == "blade" else 0.03)
    start = max(0, int(np.argmax(level > thr)) - int(0.004 * SR))
    x = x[start:]
    ir = impulse(rsec, bright, zlib.crc32(base.encode()) & 0xffff)
    n = len(x) + len(ir) - 1
    size = 1 << (n - 1).bit_length()
    w = np.fft.irfft(np.fft.rfft(x, size) * np.fft.rfft(ir, size), size)[:n]
    w *= np.sqrt(np.mean(x ** 2) / max(np.mean(w[:len(x)] ** 2), 1e-12))
    y = np.zeros(n)
    y[:len(x)] = x * (1.0 - wet * 0.5)
    y += w * wet
    # cut after the body plus the tail, where the level falls below -50 dB of the peak
    env = np.convolve(np.abs(y), np.ones(441) / 441, mode="same")
    above = np.nonzero(env > env.max() * 10 ** (-50 / 20))[0]
    end = min(len(y), int(above[-1]) + 1 if len(above) else len(y))
    body_end = int(np.nonzero(np.abs(x) > thr)[0][-1])
    end = min(end, body_end + int(tail * SR))
    y = y[:end]
    fade = min(len(y) // 4, int(0.12 * SR))
    y[-fade:] *= np.linspace(1, 0, fade) ** 2
    y[:int(0.002 * SR)] *= np.linspace(0, 1, int(0.002 * SR))
    y, reduction = loudness(y, TARGET_NAME.get(base, TARGET[KIND[base]]), DRIVE[KIND[base]])
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "f32le", "-ar", str(SR), "-ac", "1", "-i", "-", "-c:a", "libvorbis",
                    "-q:a", "5", "-ar", str(SR), "-ac", "1", out], input=y.astype(np.float32).tobytes(), check=True)
    return len(y) / SR, reduction


def main():
    if len(sys.argv) != 4 or sys.argv[1] not in KIND:
        raise SystemExit("usage: python3 tools/sound_mix.py NAME SOURCE OUT.ogg   (NAME: " + ", ".join(sorted(KIND)) + ")")
    seconds, report = mix(sys.argv[1], sys.argv[2], sys.argv[3])
    print(f"{os.path.basename(sys.argv[3])}: {seconds:.2f} s, {report}")


if __name__ == "__main__":
    main()
