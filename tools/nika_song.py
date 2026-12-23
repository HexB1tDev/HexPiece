#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Gear 5's song (input/gear5, HexB1tDev's own music, kept verbatim) made ready for the game: from its first sound (so that its beats, 80 a
minute, fall on gear/NikaWake's ticks: its music comes in 6 seconds into it, its last great hit 12 seconds into it, on Gear 5 bursting out
of the body) to where its own ending dies, levelled, into sounds/piece/theme/gear5.ogg (stereo 44.1 kHz Ogg Vorbis). Its event is loaded
with the game's sounds (preload), never streamed: it starts on its tick.

Usage: python3 tools/nika_song.py   (rewrites the clip and its event in sounds.json)
"""
import hashlib
import json
import os
import sys
import tempfile

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from boss_sounds import ASSETS, ROOT, SOUNDS, integrated, stereo, stereo_ogg  # noqa: E402
from owner_sounds import RATE, limited  # noqa: E402

SOURCE = os.path.join(ROOT, "input", "gear5", "Clash_of_the_Pantheon.mp3")
SHA256 = "036dfad382b59ce0d53a6b510265eb441c4bb1070ffb319d0d3288e0c3f9d389"
EVENT = "piece.gear.song"
# its first sound (seconds: every hit in it falls this long after its beat), and where it has died away
START, END, FADE = 0.027, 18.05, 0.25
# integrated loudness (LUFS), peak ceiling (dBFS): over the awakening's own sounds, under an explosion
LEVEL = (-15.0, -1.5)


def main():
    with open(SOURCE, "rb") as h:
        if hashlib.sha256(h.read()).hexdigest() != SHA256:
            raise SystemExit(f"{SOURCE} is not the file this was made for")
    with tempfile.TemporaryDirectory() as tmp:
        a = stereo(SOURCE)[int(START * RATE):int(END * RATE)].copy()
        a[:88] *= np.linspace(0.0, 1.0, 88)[:, None]
        n = int(FADE * RATE)
        a[-n:] *= (np.cos(np.linspace(0.0, np.pi / 2, n)) ** 2)[:, None]
        gain = LEVEL[0] - integrated(a, tmp)
        a *= 10.0 ** (gain / 20.0)
        need = np.abs(a).max(axis=1)
        if 20.0 * np.log10(need.max()) > LEVEL[1]:
            a *= (limited(need, LEVEL[1]) / np.maximum(need, 1e-12))[:, None]
        stereo_ogg(a, os.path.join(ASSETS, "sounds", "piece", "theme", "gear5.ogg"), tmp)
        print(f"theme/gear5: {len(a) / RATE:.2f} s, {gain:+.1f} dB")
    with open(SOUNDS, encoding="utf-8") as h:
        sounds = json.load(h)
    sounds[EVENT] = {"sounds": [{"name": "hexhaki:piece/theme/gear5", "preload": True}]}
    with open(SOUNDS, "w", encoding="utf-8") as h:
        json.dump(sounds, h, indent=2, ensure_ascii=False)
        h.write("\n")


if __name__ == "__main__":
    main()
