# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The kisses', the laughs' and the babies' own sounds (input/sounds/love, kept verbatim) cut, faded and levelled into the jar
(assets/hexhaki/sounds/piece/love, mono 44.1 kHz Ogg Vorbis: each is heard where the two are) the way tools/owner_sounds.py makes
HexPiece's other sounds, and their events in sounds.json.

A touch of the lips is one short soft contact; a kiss that parts has its little pop; a woman giggles and a man chuckles, each in a voice
of their own; a baby coos; a toddler laughs. Every take starts at its first sound, so that it is heard on the tick its cue names
(cosy/LoveSounds), and the takes of one event are of one loudness. The cues ask for a giggle a little higher than it is; an event's own
pitch here brings it back to the voice as it was made.

Usage: python3 tools/love_sounds.py [--into DIR]   (--into writes the clips under DIR and leaves sounds.json alone)
"""
import json
import os
import sys
import tempfile

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from owner_sounds import RATE, fades, limited, ogg, pcm  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TAKES = os.path.join(ROOT, "input", "sounds", "love")
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki")
SOUNDS = os.path.join(ASSETS, "sounds.json")

# clip -> (its take, start, end, fade out: seconds)
CLIPS = {
    "lips_1": ("lips_8", 0.13, 0.28, 0.05),
    "lips_2": ("lips_9", 0.17, 0.35, 0.05),
    "lips_3": ("lips_5", 0.17, 0.32, 0.05),
    "smack_1": ("smack_1", 0.27, 0.48, 0.05),
    "smack_2": ("smack_2", 0.11, 0.33, 0.05),
    "smack_3": ("smack_3", 0.14, 0.32, 0.05),
    "smack_4": ("smack_5", 0.14, 0.40, 0.06),
    "giggle_1": ("giggle_1", 0.0, 0.72, 0.10),
    "giggle_2": ("giggle_2", 0.0, 1.24, 0.12),
    "giggle_3": ("giggle_3", 0.0, 0.92, 0.10),
    "giggle_4": ("giggle_4", 0.0, 1.20, 0.12),
    "chuckle_1": ("chuckle_1", 0.26, 1.26, 0.12),
    "chuckle_2": ("chuckle_4", 0.03, 1.24, 0.12),
    "chuckle_3": ("chuckle_5", 0.38, 1.30, 0.12),
    "coo_1": ("coo_1", 0.0, 1.36, 0.20),
    "coo_2": ("coo_3", 0.0, 1.24, 0.20),
    "coo_3": ("coo_6", 0.0, 1.22, 0.20),
    "coo_4": ("coo_7", 0.0, 1.18, 0.20),
    "laugh_1": ("laugh_1", 0.0, 1.60, 0.15),
    "laugh_2": ("laugh_2", 0.0, 1.50, 0.15),
    "laugh_3": ("laugh_3", 0.0, 1.62, 0.15),
}
# event -> (its clips' first word, how loud they are made (dBFS, the loudest tenth of a second), their volume and pitch in the game, and
# how far off they are heard (blocks))
EVENTS = {
    "piece.love.lips": ("lips", -19.0, 1.0, 1.0, 12),
    "piece.love.smack": ("smack", -16.0, 1.0, 1.0, 14),
    "piece.love.giggle": ("giggle", -15.0, 1.0, 0.92, 16),
    "piece.love.chuckle": ("chuckle", -15.0, 1.0, 0.92, 16),
    "piece.baby.coo": ("coo", -17.0, 1.0, 1.0, 16),
    "piece.baby.giggle": ("laugh", -16.0, 1.0, 1.0, 16),
}
# no sample over this (dBFS)
CEILING = -3.0


def loudest(a):
    """The loudest tenth of a second of {a} (dBFS): what a sound this short is judged by."""
    n = min(len(a), RATE // 10)
    power = np.convolve(a ** 2, np.ones(n) / n, mode="valid")
    return 10.0 * np.log10(power.max() + 1e-12)


def clip(name, level):
    take, start, end, out = CLIPS[name]
    a = fades(pcm(os.path.join(TAKES, take + ".mp3"), start, end), 0.004, out)
    return limited(a * 10.0 ** ((level - loudest(a)) / 20.0), CEILING)


def main():
    into = sys.argv[sys.argv.index("--into") + 1] if "--into" in sys.argv else os.path.join(ASSETS, "sounds", "piece", "love")
    os.makedirs(into, exist_ok=True)
    with open(SOUNDS, encoding="utf-8") as h:
        data = json.load(h)
    with tempfile.TemporaryDirectory() as tmp:
        for event, (word, level, volume, pitch, far) in EVENTS.items():
            names = [n for n in CLIPS if n.rsplit("_", 1)[0] == word]
            for name in names:
                a = clip(name, level)
                ogg(a, os.path.join(into, name + ".ogg"), tmp)
                print(f"love/{name}: {len(a) / RATE:.2f} s, {loudest(a):.1f} dB, peak {20.0 * np.log10(np.abs(a).max()):.1f} dB")
            data[event] = {"subtitle": "subtitles.hexhaki." + event, "sounds": [
                {"name": "hexhaki:piece/love/" + name, "volume": volume, "pitch": pitch, "attenuation_distance": far} for name in names]}
    if "--into" not in sys.argv:
        with open(SOUNDS, "w", encoding="utf-8") as h:
            json.dump(data, h, indent=2, ensure_ascii=False)
            h.write("\n")


if __name__ == "__main__":
    main()
