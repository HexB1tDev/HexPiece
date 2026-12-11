#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""After 4.8.2: the Itsumade's change heard anew (the owner: "Transformation itself is fine. However, the sounds are a little shitty, so I
would suggest make better ones"; of the old Bow's roar, the dragon's own (UoSounds.ROAR): "The sound is atrocious. I don't want that roar
anywhere near me again"). Every sound from the web, never made by hand: CC0 recordings on Freesound.org (tools/web_sounds.py fetches
each, checks its licence, cuts, makes mono, normalises, fades, writes Ogg Vorbis) into src/main/resources/assets/hexhaki/sounds/piece/itsu/
with SOURCES.txt. Chosen by spectrogram (the cuts at each recording's own onsets):

- crack_1 .. crack_8 (piece.itsu.crack, one at random each time): bones breaking and setting as the body lurches into the creature and
  back (server/ItsuServer CRACKS, CRACKS_BACK; played deep, 0.55 to 0.8): single cracks out of "Bones Cracking" (Firestorm002: eight
  sharp separate cracks) and "Bone Breaks (celery snaps)" (ericnorcross81), each from its onset; was Minecraft's bone block breaking.
- ignite (piece.itsu.ignite): its fire catching all over it (ItsuServer IGNITE, as ItsuForm's change lights the fire): a great whoosh
  of flame ("fire_explosion", ReadeOnly).
- douse (piece.itsu.douse): its fire bursting off it as it goes back (ItsuServer, the change back's start): a short burst of flame
  dying away ("Flame Burst", magnuswaker).
4.8.3 (the owner: "disturbing sounds like someone without any air in their lungs ... remove this shit ASAP"): the scream (a "Nazgul
demon voice") and the Yokai Beam's screech (a "Monster screech") are gone; never cut a voice for the Itsumade again.

Usage: python3 tools/itsumade_sounds.py   (needs ffmpeg and access to freesound.org and cdn.freesound.org; $SOUND_CACHE keeps the
downloads)
"""
import os

import web_sounds

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/assets/hexhaki/sounds/piece/itsu")

SOUNDS = {
    "bones": ("Firestorm002", 215140),        # "Bones Cracking"
    "snaps": ("ericnorcross81", 574752),      # "Bone Breaks (celery snaps)"
    "whoosh": ("ReadeOnly", 186932),          # "fire_explosion.wav"
    "burst": ("magnuswaker", 592572),         # "Flame Burst"
}

# our file: (sound, start s, length s, fade in s, fade out s[, eq])
CLIPS = {
    "crack_1": ("bones", 0.29, 0.32, 0.004, 0.12, web_sounds.BASS),
    "crack_2": ("bones", 0.65, 0.32, 0.004, 0.12, web_sounds.BASS),
    "crack_3": ("bones", 1.03, 0.32, 0.004, 0.12, web_sounds.BASS),
    "crack_4": ("bones", 1.67, 0.34, 0.004, 0.12, web_sounds.BASS),
    "crack_5": ("bones", 2.22, 0.34, 0.004, 0.12, web_sounds.BASS),
    "crack_6": ("bones", 2.98, 0.34, 0.004, 0.12, web_sounds.BASS),
    "crack_7": ("snaps", 0.33, 0.24, 0.004, 0.1, web_sounds.BASS),
    "crack_8": ("snaps", 3.76, 0.3, 0.004, 0.1, web_sounds.BASS),
    "ignite": ("whoosh", 0.95, 3.1, 0.15, 0.5, web_sounds.BASS),
    "douse": ("burst", 0.0, 1.9, 0.01, 0.6),
}


def level(name):
    """Each file's level against the loudest (dB, made louder): the cracks a little under the fire."""
    if name.startswith("crack"):
        return -2.0, True
    if name == "douse":
        return -3.0, False
    return 0.0, False


def main():
    web_sounds.build(SOUNDS, CLIPS, {}, OUT, "The Itsumade's change and its Yokai Beam (tools/itsumade_sounds.py).", None, level)


if __name__ == "__main__":
    main()
