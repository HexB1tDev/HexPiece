# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""
The Jiki Jiki no Mi's cannon sounds beyond the pack's twelve, made from the pack's own clips and sound built here (nothing recorded
elsewhere), written once into src/main/resources/assets/hexhaki/sounds/piece/jiki/ (the build never makes them):

    hum.ogg    the cannon's hum while Damned Punk charges: a seamless two-second loop of the pack's charge (its steady middle, its end
               crossfaded into its start) over a magnetic drone (55 Hz with its harmonics, slowly beating, trembling six times a
               second), a thin whine and the crackle of the field; the client raises its pitch as the charge builds
    roar.ogg   the beam's body under the pack's beam: a thump as it leaves the barrel, a deep sub held for the beam's length, rumbling
               noise and the plasma's hiss
    quake.ogg  the blast's weight under the pack's burst: a boom sweeping down from 80 Hz to 28, the crack of it, the ground's rumble
               rolling on for seconds and the rubble clattering back down

Every clip is mono, 44.1 kHz, Ogg Vorbis; everything random is seeded, so the files come out the same every time.

Usage: python3 tools/jiki_sounds.py   (needs numpy and ffmpeg with libvorbis)
"""
import io
import os
import subprocess
import sys
import zipfile

import numpy as np

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PACK = os.path.join(ROOT, "input", "jiki_v2", "HexPiece-Jiki-Jiki-no-Mi.zip")
SOUNDS = "HexPiece-Jiki-Jiki-no-Mi/overlay/src/main/resources/assets/hexhaki/sounds/piece/jiki/"
OUT = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "sounds", "piece", "jiki")
SR = 44100


def decode(name):
    """One of the pack's clips as mono floats at SR."""
    with zipfile.ZipFile(PACK) as z:
        data = z.read(SOUNDS + name + ".ogg")
    raw = subprocess.run(["ffmpeg", "-v", "error", "-i", "pipe:0", "-ac", "1", "-ar", str(SR), "-f", "f32le", "pipe:1"],
                         input=data, capture_output=True, check=True).stdout
    return np.frombuffer(raw, dtype=np.float32).astype(np.float64)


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


def hum():
    rng = np.random.default_rng(929)
    n = 2 * SR
    t = np.arange(n) / SR
    charge = decode("charge")
    seg = charge[int(0.5 * SR):int(0.5 * SR) + int(2.4 * SR)]
    fade = int(0.4 * SR)
    loop = seg[:n].copy()
    ramp = np.linspace(0.0, np.pi / 2, fade)
    loop[:fade] = seg[:fade] * np.sin(ramp) + seg[n:n + fade] * np.cos(ramp)
    loop = norm(loop, 1.0)
    tremble = 1.0 - 0.25 * (0.5 + 0.5 * np.sin(2 * np.pi * 6 * t))
    drone = sum(np.sin(2 * np.pi * 55 * k * t) / k for k in range(1, 7)) + 0.7 * np.sin(2 * np.pi * 55.5 * t)
    drone = norm(drone * tremble, 1.0)
    whine = np.sin(2 * np.pi * 1320 * t + 2.2 * np.sin(2 * np.pi * 5 * t))
    crackle = np.zeros(n)
    for _ in range(26):
        at = int(rng.uniform(0.01, 1.98) * SR)
        length = int(0.004 * SR)
        burst = rng.standard_normal(length) * np.exp(-np.arange(length) / (0.0012 * SR))
        crackle[at:at + length] += burst * rng.uniform(0.4, 1.0)
    crackle = band(crackle, low=2500)
    mix = 0.62 * loop + 0.42 * drone + 0.05 * whine + 0.6 * norm(crackle, 0.25)
    return norm(soft(norm(mix, 1.0), 1.3), 0.85)


def roar():
    rng = np.random.default_rng(930)
    n = int(2.0 * SR)
    t = np.arange(n) / SR
    env = np.minimum(1.0, t / 0.025) * np.where(t < 1.35, 1.0, 0.5 + 0.5 * np.cos(np.pi * np.clip((t - 1.35) / 0.65, 0, 1)))
    # the sub driven hard: its harmonics carry the roar on small speakers
    sub = soft(np.sin(2 * np.pi * (48 * t - 2 * t * t)) + 0.3 * np.sin(2 * np.pi * (96 * t - 4 * t * t)), 3.0)
    body = band(brown(n, rng), low=30, high=700, order=2)
    grit = band(rng.standard_normal(n), low=180, high=900, order=2) * (0.7 + 0.3 * np.sin(2 * np.pi * 23 * t))
    flicker = band(rng.standard_normal(n), high=20)
    hiss = band(rng.standard_normal(n), low=2000, high=6000) * (0.6 + 0.4 * norm(flicker, 1.0))
    thump = soft(np.sin(2 * np.pi * 70 * t) * np.exp(-t / 0.12), 2.5)
    mix = env * (0.6 * norm(sub, 1.0) + 0.6 * norm(body, 1.0) + 1.1 * norm(grit, 1.0) + 0.3 * norm(hiss, 1.0)) + 0.8 * thump
    return norm(soft(norm(mix, 1.0), 1.5), 0.9)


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
    for name, make in (("hum", hum), ("roar", roar), ("quake", quake)):
        path = os.path.join(OUT, name + ".ogg")
        encode(make(), path)
        print(path)


if __name__ == "__main__":
    sys.exit(main())
