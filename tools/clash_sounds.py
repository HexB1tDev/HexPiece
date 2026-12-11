#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.4.6: the Conqueror's Haki clash's own sounds, every one from the web (the owner: "I also want a cool free sound from the web of the
moment of impact (big anime explosion) and during the struggle (lighting + strong wind)"). Every clip is a CC0 recording on
Freesound.org (tools/web_sounds.py fetches it, checks its licence, cuts, makes mono, normalises, fades, writes Ogg Vorbis) into
src/main/resources/assets/hexhaki/sounds/piece/conqueror/clash/ with SOURCES.txt.

- clash_impact (piece.conqueror.clash_impact): the moment the two wills collide, and again as the bubble explodes on the loser: a big
  anime explosion blast (sharp, full, a long heavy tail).
- clash_wind (a loop): the struggle's raging wind, gusting round and round for as long as the tug lasts (client/haki/ClashStormSound).
- clash_crackle (a loop): electric arcs crackling under the wind all the while.
- clash_bang: a lightning bang cracking now and then through the struggle (client/haki/ConquerorClashFx).
Choosing: the candidates' spectrograms and loudness (a sharp attack and a long full tail for the impact; a dense, unbroken gusting for
the wind, where "Strong Wind" by florianreichelt falls silent between its gusts).

Usage: python3 tools/clash_sounds.py [--only name,name]   (needs ffmpeg and access to freesound.org and cdn.freesound.org)
"""
import os
import sys

import web_sounds

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/assets/hexhaki/sounds/piece/conqueror/clash")

SOUNDS = {
    "anime_blast": ("Euphrosyyn", 529025),        # "Anime_explosion_blast_3.wav"
    "wind_storm": ("Qvantor", 877972),            # "Wind Storm Gusts, Synthesized"
    "long_crackle": ("ironcross32", 582631),      # "Long Crackle 04.wav"
    "lightning_bang": ("michael_grinnell", 512476),  # "Lightening bang Impact.wav"
}

# our file: (sound, start s, length s or None for the rest, fade in s, fade out s)
CLIPS = {
    "clash_impact": ("anime_blast", 0.0, None, 0.0, 1.2),
    "clash_bang": ("lightning_bang", 0.18, 4.2, 0.0, 1.8),
}

# our loop: (sound, start s, length s, crossfade s)
LOOPS = {
    "clash_wind": ("wind_storm", 4.0, 16.0, 1.5),
    "clash_crackle": ("long_crackle", 0.15, 0.3, 0.1),
}

# (dB under full scale less 1, pushed louder): the loops sit under the impact and the bangs
LEVELS = {
    "clash_wind": (-4.0, False),
    "clash_crackle": (-9.0, False),
}


def level(name):
    return LEVELS.get(name, (0.0, False))


def main():
    only = None
    if len(sys.argv) > 2 and sys.argv[1] == "--only":
        only = set(sys.argv[2].split(","))
    web_sounds.build(SOUNDS, CLIPS, LOOPS, OUT, "The Conqueror's Haki clash's sounds (4.4.6, tools/clash_sounds.py).", only, level)


if __name__ == "__main__":
    main()
