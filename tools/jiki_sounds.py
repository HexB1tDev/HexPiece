# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The rumble of rock breaking under Damned Punk's beam (the Jiki Jiki no Mi's other sounds are the fruit's own pack, tools/jiki_bake.py,
and HexB1tDev's recordings, tools/owner_sounds.py), written once into src/main/resources/assets/hexhaki/sounds/piece/jiki/ (the build
never makes it):

    quake.ogg  a boom sweeping down from 80 Hz to 28, the crack of it, the ground's rumble rolling on for seconds and the rubble
               clattering back down

Mono, 44.1 kHz, Ogg Vorbis; everything random is seeded, so the file comes out the same every time.

Usage: python3 tools/jiki_sounds.py   (needs numpy and ffmpeg with libvorbis)
"""
import os
import subprocess
import sys

import numpy as np

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "sounds", "piece", "jiki")
SR = 44100


def encode(x, path):
    x = np.clip(x, -1.0, 1.0).astype(np.float32)
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "f32le", "-ar", str(SR), "-ac", "1", "-i", "pipe:0", "-c:a", "libvorbis",
                    "-q:a", "6", path], input=x.tobytes(), check=True)


def band(x, low=None, high=None, order=4):
    """x kept between low and high Hz: a Butterworth-shaped gain of {order} poles at each edge, through its spectrum."""
    n = len(x)
    f = np.maximum(np.fft.rfftfreq(n, 1.0 / SR), 1e-3)
    gain = np.ones_like(f)
    if low:
        gain /= np.sqrt(1.0 + (low / f) ** (2 * order))
    if high:
        gain /= np.sqrt(1.0 + (f / high) ** (2 * order))
    return np.fft.irfft(np.fft.rfft(x) * gain, n)


def brown(n, rng):
    x = np.cumsum(rng.standard_normal(n))
    x -= np.linspace(x[0], x[-1], n)
    return x / (np.abs(x).max() + 1e-9)


def norm(x, peak):
    return x * (peak / (np.abs(x).max() + 1e-9))


def soft(x, drive):
    return np.tanh(drive * x) / np.tanh(drive)


def quake():
    rng = np.random.default_rng(932)
    n = int(4.5 * SR)
    t = np.arange(n) / SR
    freq = 28 + 52 * np.exp(-t / 0.45)
    boom = soft(np.sin(2 * np.pi * np.cumsum(freq) / SR), 2.5) * np.exp(-t / 1.1) * np.minimum(1.0, t / 0.005)
    crack = band(rng.standard_normal(n), high=3000) * np.exp(-t / 0.06)
    blast = band(rng.standard_normal(n), low=250, high=1500, order=2) * np.exp(-t / 0.35) * np.minimum(1.0, t / 0.01)
    wobble = 1.0 + 0.3 * norm(band(rng.standard_normal(n), high=3.5), 1.0)
    rumble = band(brown(n, rng), low=20, high=600, order=2) * (1 - np.exp(-t / 0.08)) * np.exp(-t / 1.5) * wobble
    debris = np.zeros(n)
    for _ in range(70):
        u = rng.uniform()
        at = 0.25 + 3.5 * u ** 1.8
        length = int(rng.uniform(0.015, 0.04) * SR)
        start = int(at * SR)
        if start + length >= n:
            continue
        burst = rng.standard_normal(length) * np.exp(-np.arange(length) / (0.008 * SR))
        debris[start:start + length] += burst * rng.uniform(0.4, 1.0) * np.exp(-at / 1.6)
    debris = band(debris, low=1000, high=4000)
    mix = (0.85 * norm(boom, 1.0) + 0.7 * norm(crack, 1.0) + 1.2 * norm(blast, 1.0) + 0.8 * norm(rumble, 1.0)
           + 0.6 * norm(debris, 1.0))
    mix *= np.where(t > 4.2, 0.5 + 0.5 * np.cos(np.pi * (t - 4.2) / 0.3), 1.0)
    return norm(soft(norm(mix, 1.0), 1.6), 0.95)


def main():
    os.makedirs(OUT, exist_ok=True)
    path = os.path.join(OUT, "quake.ogg")
    encode(quake(), path)
    print(path)


if __name__ == "__main__":
    sys.exit(main())
