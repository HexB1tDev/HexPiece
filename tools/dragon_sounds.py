#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""2.8.6: the Uo Uo no Mi's sounds, every one from the web, free to use (the owner: "giving every move of the dragon custom sounds from
the web. And I mean, don't make any sound yourself. They all have to be from the web, and they have to be the best versions they can be.
So pick something epic for everything. Wind sound effects, fire sound effects, fire like blasts, fire explosions, charging, everything
comes from the web").

Every clip is a CC0 (public domain) recording on Freesound.org, chosen for its rating and downloads; this script fetches each one's
high-quality preview, checks on its page that it is CC0, cuts the part used (seconds into it), makes it mono (Minecraft places only mono
sounds in the world), peak-normalises it to -1 dBFS, fades it in and out and writes it as Ogg Vorbis into
src/main/resources/assets/hexhaki/sounds/piece/uo/, with SOURCES.txt naming every clip's origin. The build never downloads: the .ogg
files are kept in the repository.

Usage: python3 tools/dragon_sounds.py [--only name,name]   (needs ffmpeg and access to freesound.org and cdn.freesound.org; --only
writes just those files, the rest are left as they are; tools/web_sounds.py does the work)
"""
import os
import sys

import web_sounds

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/assets/hexhaki/sounds/piece/uo")

# Freesound sound: (author's page name, sound id)
SOUNDS = {
    "roar_dreeme": ("Dreeme", 546391),            # "Dragon Roar.wav", rated 4.9
    "roar_joel": ("JoelAudio", 85568),            # "DRAGON_ROAR.wav", 27k downloads
    "vortex_boom": ("modusmogulus", 785947),       # "Trailer Vortex Boom"
    "heavy_whoosh": ("SoundBiterSFX", 730959),     # "Heavy Whoosh"
    "low_whoosh": ("FALL-E", 697432),              # "Heavy Whoosh, Swoosh, Low"
    "instant_wind": ("Raclure", 483599),           # "Instant Wind", rated 4.9
    "gusts": ("SamsterBirdies", 565140),           # "Heavy gusts of wind"
    "hurricane": ("Vrymaa", 735350),               # "Wind - Hurricane Typhoon Storm"
    "vortex": ("ShlockFest", 489396),              # "wooshing vortex"
    "swirl": ("Qvantor", 877983),                  # "Whoosh Swirl Spinning"
    "flamethrower": ("AslakHostaker", 395039),     # "Flamethrower_Weapon_Long_Bursts", rated 4.8
    "fire_breath": ("bspiller5", 157616),          # "Fire Breath.wav", 8k downloads
    "dragon_fire": ("soundmast123", 532156),       # "dragon breathe fire", rated 4.9
    "charge": ("Sojan", 407052),                   # "Power Charge", rated 4.8
    "massive": ("Hugofski", 177556),               # "massive explosion"
    "fire_explosion": ("ReadeOnly", 186932),       # "fire_explosion.wav", 13k downloads
    "large_explosion": ("V-ktor", 482993),         # "large explosion 1"
    "fireball": ("julianmateo_", 522705),          # "Fireball, Woosh, Pass, fast", rated 4.9
    "fireball_hit": ("Blankened", 431174),         # "Fireball Explosion.wav", 8k downloads
    "flame_burst": ("magnuswaker", 592572),        # "Flame Burst"
    "deep_boom": ("Za-Games", 539968),             # "Deep Boom", rated 4.9
    "bite": ("LucasDuff", 467701),                 # "monster bite", 9k downloads
}

# our file: (sound, start s, length s or None for the rest, fade in s, fade out s)
CLIPS = {
    # the dragon's roars: the transformation, the bite, the blast's release
    "roar1": ("roar_dreeme", 0.0, 4.4, 0.01, 0.9),
    "roar2": ("roar_dreeme", 5.9, 3.6, 0.02, 0.8),
    "roar3": ("roar_joel", 0.0, None, 0.0, 0.4),
    # the body forming out of the player, and going back
    "form_boom": ("vortex_boom", 0.0, None, 0.0, 0.8),
    "whoosh1": ("heavy_whoosh", 11.3, 3.2, 0.05, 0.9),
    "whoosh2": ("heavy_whoosh", 16.9, 3.0, 0.05, 0.9),
    "whoosh3": ("heavy_whoosh", 0.9, 2.6, 0.05, 0.8),
    "unform": ("low_whoosh", 47.0, 4.3, 0.1, 1.2),
    "lunge": ("low_whoosh", 25.6, 3.2, 0.03, 1.0),
    # wind: flight's gusts, the Air Pressure shot, the Wind Force tornado
    "gust1": ("gusts", 44.0, 4.5, 0.6, 1.4),
    "gust2": ("gusts", 11.0, 4.0, 0.6, 1.3),
    "gust3": ("hurricane", 41.0, 4.0, 0.6, 1.3),
    "air1": ("instant_wind", 1.0, 2.8, 0.05, 0.9),
    "air2": ("swirl", 0.4, 1.6, 0.02, 0.6),
    "air_hit": ("deep_boom", 0.0, 2.2, 0.0, 0.8),
    "tornado1": ("vortex", 50.0, 4.5, 0.5, 1.5),
    "tornado2": ("hurricane", 60.0, 4.5, 0.5, 1.5),
    # fire: the breath's ignition and its roar held, the beam, the embers
    "flame_start": ("flamethrower", 2.0, 2.6, 0.0, 0.6),
    "flame_loop1": ("flamethrower", 5.0, 3.0, 0.15, 0.6),
    "flame_loop2": ("flamethrower", 16.0, 3.0, 0.15, 0.6),
    "beam1": ("dragon_fire", 0.0, 5.0, 0.0, 1.6),
    "beam2": ("fire_breath", 1.2, 4.0, 0.05, 1.4),
    "charge": ("charge", 0.3, 3.2, 0.05, 0.3),
    "charge_build": ("charge", 0.3, 8.5, 0.05, 0.6),
    "fireball1": ("fireball", 0.9, 2.1, 0.02, 0.5),
    "ember_hit1": ("fireball_hit", 0.0, None, 0.0, 0.3),
    "ember_hit2": ("flame_burst", 0.0, 1.6, 0.0, 0.6),
    # explosions: the fireballs' and the beam's blasts, the last and biggest
    "explode1": ("fire_explosion", 1.2, None, 0.0, 0.8),
    "explode2": ("large_explosion", 0.0, None, 0.0, 0.9),
    "blast1": ("massive", 7.3, 6.2, 0.0, 2.5),
    # the Gigantic Bite's jaws
    "bite1": ("bite", 0.3, None, 0.0, 0.3),
}


# 2.9.0 (the owner: "The charge fucking sound, the charging, the blast breath, the sound while it's charging ends all of a sudden"): the
# charge's build-up (the recording rises for its whole 20 s) and a loop of its height held for as long as the key is (UoFx plays both)
LOOPS = {
    "charge_hold": ("charge", 14.5, 4.0, 0.9),
}


# 2.9.3 (the owner: "Reduce all the ... dragon fruit sounds, except the final explosion a little bit. The final explosion sound of the
# blast breath actually goes up a little bit, while the others lower a little bit"): every clip about 3 dB quieter than the one it
# replaces (its gain under -1 dBFS here, measured against the file shipped before: 2.8.6's cut some clips hotter than others), the final
# blast (blast1) compressed to sound louder instead (some 4 dB). Minecraft never plays a sound above its file's own loudness (a volume
# over 1 only carries it further), so the files themselves carry it.
QUIETER = {
    "roar1": 0.0, "roar2": -1.6, "roar3": -3.0, "form_boom": -0.4, "whoosh1": -1.8, "whoosh2": -0.2, "whoosh3": -2.5,
    "unform": -0.1, "lunge": 0.0, "gust1": -0.2, "gust2": -1.9, "gust3": -1.5, "air1": -0.1, "air2": -6.0, "air_hit": -3.0,
    "tornado1": 0.0, "tornado2": -2.5, "flame_start": -2.9, "flame_loop1": -3.1, "flame_loop2": -3.1, "beam1": 0.0, "beam2": -1.7,
    "charge": -0.6, "charge_build": -3.0, "fireball1": -3.1, "ember_hit1": -0.1, "ember_hit2": -4.3, "explode1": -0.1,
    "explode2": -2.4, "bite1": 0.0, "charge_hold": -3.0,
}
LOUDER = ("blast1",)


def level(name):
    return (0.0, True) if name in LOUDER else (QUIETER.get(name, -3.0), False)


def main():
    only = None
    if len(sys.argv) > 2 and sys.argv[1] == "--only":
        only = set(sys.argv[2].split(","))
    web_sounds.build(SOUNDS, CLIPS, LOOPS, OUT, "The Uo Uo no Mi's sounds (tools/dragon_sounds.py).", only, level)


if __name__ == "__main__":
    sys.exit(main())
