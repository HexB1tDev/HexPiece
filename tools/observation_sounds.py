#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The owner's Observation rework: the dodge's sound (server/ObservationServer.dodge), from the web as every Haki sound is (the owner: Haki
sounds are not Minecraft's). A CC0 recording on Freesound.org (tools/web_sounds.py fetches it, checks its licence, cuts, makes mono,
normalises, fades, writes Ogg Vorbis) into src/main/resources/assets/hexhaki/sounds/piece/haki/ with SOURCES.txt.

- dodge (piece.haki.dodge): a quick, light swish of air past the body (a calm dodge: the reference is Ultra Instinct's, never a heavy
  whoosh). Chosen by spectrogram among "quick woosh" (florianreichelt: a steady hiss under all of it), "Whoosh Fast Pass-By" (Qvantor:
  a big, long pass) and this: one clean broadband sweep of 0.3 s.

Usage: python3 tools/observation_sounds.py   (needs ffmpeg and access to freesound.org and cdn.freesound.org)
"""
import os

import web_sounds

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/assets/hexhaki/sounds/piece/haki")

SOUNDS = {
    "bamboo_swoosh": ("zapsplat.com", 719636),   # "Fast whoosh, bamboo swoosh through air, version 1"
}

# our file: (sound, start s, length s or None for the rest, fade in s, fade out s)
CLIPS = {
    "dodge": ("bamboo_swoosh", 0.02, 0.45, 0.01, 0.12),
}


def main():
    web_sounds.build(SOUNDS, CLIPS, {}, OUT, "The Observation rework's dodge (tools/observation_sounds.py).", None, lambda name: (-3.0, False))


if __name__ == "__main__":
    main()
