# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The shouts of land from a ship's deck (input/sounds/hail, kept verbatim) cut, faded and levelled into the jar
(assets/hexhaki/sounds/piece/hail, mono 44.1 kHz Ogg Vorbis: each is heard from the one who shouts), and their events in sounds.json:
piece.fleet.land_man, land_woman and land_child (fleet/FleetSounds, server/HailSounds).

Every take starts at its first sound and ends as its last one dies away; the takes of the three voices are of one loudness, so that a
child is heard over the deck like anybody else.

Usage: python3 tools/hail_sounds.py [--into DIR]   (--into writes the clips under DIR and leaves sounds.json alone)
"""
import json
import os
import sys
import tempfile

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from love_sounds import loudest  # noqa: E402
from owner_sounds import RATE, fades, limited, ogg, pcm  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TAKES = os.path.join(ROOT, "input", "sounds", "hail")
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki")
SOUNDS = os.path.join(ASSETS, "sounds.json")

# the voice -> its takes
VOICES = {"man": 3, "woman": 2, "child": 2}
# how loud they are made (dBFS, the loudest tenth of a second), and the sample level nothing goes over
LEVEL = -12.0
CEILING = -1.5
# under this (of a take's peak) nothing is heard of it: where it starts and where it ends
QUIET = 0.012
# how far off they are heard at a volume of one (blocks); server/HailSounds plays them louder
FAR = 16


def clip(take):
    path = os.path.join(TAKES, take + ".mp3")
    a = pcm(path, 0.0, 10.0)
    heard = np.nonzero(np.abs(a) > QUIET * np.abs(a).max())[0]
    start, end = max(heard[0] / RATE - 0.01, 0.0), min(heard[-1] / RATE + 0.04, len(a) / RATE)
    a = fades(a[int(start * RATE):int(end * RATE)], 0.004, 0.09)
    return limited(a * 10.0 ** ((LEVEL - loudest(a)) / 20.0), CEILING)


def main():
    into = sys.argv[sys.argv.index("--into") + 1] if "--into" in sys.argv else os.path.join(ASSETS, "sounds", "piece", "hail")
    os.makedirs(into, exist_ok=True)
    with open(SOUNDS, encoding="utf-8") as h:
        data = json.load(h)
    with tempfile.TemporaryDirectory() as tmp:
        for voice, takes in VOICES.items():
            names = [f"{voice}_{i + 1}" for i in range(takes)]
            for name in names:
                a = clip(name)
                ogg(a, os.path.join(into, name + ".ogg"), tmp)
                print(f"hail/{name}: {len(a) / RATE:.2f} s, {loudest(a):.1f} dB, peak {20.0 * np.log10(np.abs(a).max()):.1f} dB")
            event = "piece.fleet.land_" + voice
            data[event] = {"subtitle": "subtitles.hexhaki." + event, "sounds": [
                {"name": "hexhaki:piece/hail/" + name, "volume": 1.0, "pitch": 1.0, "attenuation_distance": FAR} for name in names]}
    if "--into" not in sys.argv:
        with open(SOUNDS, "w", encoding="utf-8") as h:
            json.dump(data, h, indent=2, ensure_ascii=False)
            h.write("\n")


if __name__ == "__main__":
    main()
