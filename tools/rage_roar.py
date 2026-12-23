#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Rage's roar (sound events piece.conqueror.rage_roar_male and _female: haki/RageRoar, server/Rage), made from HexB1tDev's own clip
input/EvilConqueror.mp3, kept unchanged.

The clip's roar runs from 3.58 s to its end: a broadband roar with falling sweeps. It is written twice (mono Ogg Vorbis, 44.1 kHz, for
positional playback): a man's with its low end raised, a woman's 2 semitones higher with its formants kept and a lighter bass. The sub
under 38 Hz, which no speaker plays, is cut; the bass is raised near 90 to 160 Hz, where speakers play it; a gentle compressor and a
slow limiter bring it to TARGET.

Needs ffmpeg with rubberband and libvorbis. Usage: python3 tools/rage_roar.py
"""
import os
import subprocess
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SOURCE = os.path.join(ROOT, "input", "EvilConqueror.mp3")
OUT = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "sounds", "piece", "conqueror")

# the roar's part of the clip (seconds)
RELEASE = (3.58, None)

# 2.4.8: the sub no speaker plays, cut (it only took the limiter's headroom); a gentle compressor
SUB = "highpass=f=38:poles=2,highpass=f=38:poles=2"
COMPRESS = "acompressor=threshold=-20dB:ratio=3:attack=10:release=200:makeup=2dB"
FADE = "afade=t=in:d=0.01,areverse,afade=t=in:d=0.25,areverse"

# how loud the finished sounds are (integrated loudness, LUFS; the clip itself is about -23): Minecraft cannot play a file louder than
# it is (a volume over 1 only carries it further). With the energy where speakers play it, -10 is much louder to the ear than 2.4.6's
# -12.7 was (most of that was sub).
TARGET = -9.5


def loudness(path):
    """The integrated loudness (LUFS) of an audio file, by ffmpeg's ebur128."""
    out = subprocess.run(["ffmpeg", "-hide_banner", "-i", path, "-af", "ebur128=framelog=quiet", "-f", "null", "-"], capture_output=True,
                         text=True).stderr
    for line in out.splitlines():
        if line.strip().startswith("I:"):
            return float(line.split()[1])
    raise RuntimeError("no loudness for " + path)


def band(path, cutoff=150):
    """The RMS level (dB) of a file below cutoff Hz: how much low end it has."""
    out = subprocess.run(["ffmpeg", "-hide_banner", "-i", path, "-af", f"lowpass=f={cutoff},lowpass=f={cutoff},astats=metadata=0", "-f",
                          "null", "-"], capture_output=True, text=True).stderr
    for line in out.splitlines():
        if "RMS level dB" in line:
            return float(line.split(":")[-1])
    raise RuntimeError("no level for " + path)


def run(part, chain, name, rate=44100, target=TARGET, fade=FADE):
    """The part shaped by chain, measured, raised to target into a slow limiter (raised again until the file reaches it, or as near
    as the limiter allows), written as Ogg Vorbis."""
    start, end = part
    cut = ["-ss", str(start)] + (["-to", str(end)] if end is not None else [])
    shaped = os.path.join(OUT, name + ".tmp.wav")
    subprocess.run(["ffmpeg", "-hide_banner", "-loglevel", "error", "-y", "-i", SOURCE] + cut + ["-ac", "1", "-ar", str(rate), "-af",
                    f"{SUB},{chain},{COMPRESS}", shaped], check=True)
    gain = target - loudness(shaped)
    final = os.path.join(OUT, name + ".ogg")
    for _ in range(5):
        subprocess.run(["ffmpeg", "-hide_banner", "-loglevel", "error", "-y", "-i", shaped, "-af",
                        f"volume={gain:.2f}dB,alimiter=limit=0.89:attack=5:release=150:level=false,{fade}", "-c:a", "libvorbis",
                        "-q:a", "6", final], check=True)
        missing = target - loudness(final)
        if abs(missing) < 0.25 or gain > 30:
            break
        gain += missing
    os.remove(shaped)
    print(f"{final}: {loudness(final):.1f} LUFS, below 150 Hz {band(final):.1f} dB RMS")


def main():
    if not os.path.exists(SOURCE):
        sys.exit("the clip is missing: " + SOURCE)
    os.makedirs(OUT, exist_ok=True)
    rate = 44100
    run(RELEASE, "lowshelf=g=9:f=160:w=0.6,equalizer=f=90:t=q:w=1:g=3,equalizer=f=2800:t=q:w=1.2:g=2", "rage_roar_male", rate)
    run(RELEASE, f"rubberband=pitch={2 ** (2 / 12):.5f}:formant=preserved,lowshelf=g=5:f=180:w=0.6,equalizer=f=3000:t=q:w=1.2:g=2",
        "rage_roar_female", rate)


if __name__ == "__main__":
    main()
