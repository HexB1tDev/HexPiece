#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.9.5: the fleet's cannon (fleet/FleetSounds, sound event piece.fleet.cannon), from the web as every explosion's is (the owner: the
explosions are not Minecraft's). A CC0 recording on Freesound.org (tools/web_sounds.py fetches it, checks its licence, cuts, makes mono,
normalises, fades, writes Ogg Vorbis) into src/main/resources/assets/hexhaki/sounds/piece/fleet/ with SOURCES.txt.

- cannon_1, cannon_2 (piece.fleet.cannon, one of the two each shot): qubodup's "Cannon Shot", a black-powder gun fired twice in the
  open: each shot's crack and its boom rolling off, its low end lifted (web_sounds.BASS) so it lands like a ship's gun.

Usage: python3 tools/fleet_sounds.py   (needs ffmpeg and access to freesound.org and cdn.freesound.org)
"""
import os

import web_sounds

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/assets/hexhaki/sounds/piece/fleet")

SOUNDS = {
    "cannon": ("qubodup", 187767),   # "Cannon Shot"
}

# our file: (sound, start s, length s or None for the rest, fade in s, fade out s, eq)
CLIPS = {
    "cannon_1": ("cannon", 0.1, 2.5, 0.004, 0.6, web_sounds.BASS),
    "cannon_2": ("cannon", 6.37, 2.5, 0.004, 0.6, web_sounds.BASS),
}


def main():
    web_sounds.build(SOUNDS, CLIPS, {}, OUT, "The fleet's cannon (tools/fleet_sounds.py).", None, lambda name: (0.0, False))


if __name__ == "__main__":
    main()
