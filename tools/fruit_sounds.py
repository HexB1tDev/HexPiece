# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""
The Devil Fruits' own sounds, one for each thing a fruit does: HexPiece's takes (input/sounds/<fruit>/*.mp3) laid over one another, cut,
shaped and levelled into the jar (sounds/piece/<fruit>, mono 44.1 kHz Ogg Vorbis), and their events in sounds.json.

A clip is one or more layers: a take, the part of it used, how loud it lies under the others, when it comes in, how fast it runs (which
moves its pitch as well). The low end of a take is eased where it would bury the rest (low), and a clip may be opened above a
frequency (above) or closed above one (below). Everything is levelled by its loudest moment as the other sounds of the
mod are (owner_sounds: MOVE, SMALL, BLAST, LOOP); a loop's end is crossfaded into its start.

Usage: python3 tools/fruit_sounds.py [fruit ...]
"""
import json
import os
import sys
import tempfile

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from owner_sounds import BLAST, LOOP, MOVE, RATE, SMALL, fades, levelled, looped, loudest, ogg, pcm  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TAKES = os.path.join(ROOT, "input", "sounds")
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki")
SOUNDS = os.path.join(ASSETS, "sounds.json")


OWNER = "owner:"


def layer(take, start=0.0, end=None, gain=0.0, at=0.0, speed=1.0, fin=0.002, fout=0.05, voice=1.0, hall=0.0, **tone):
    return dict(take=take, start=start, end=end, gain=gain, at=at, speed=speed, fin=fin, fout=fout, voice=voice, hall=hall, tone=tone)


# fruit -> its clips: {name: (level, crossfade of a loop or 0, fade out, its layers)}, and its events: {event: ({clip: pitch}, volume, blocks)}
FRUITS = {
    "pika": ({
        # the laser off a fingertip; light gathering there, held; the beam let go
        "laser1": (MOVE, 0, 0.25, [layer("laser_3", 0.0, 0.75), layer("laser_2", 0.0, 0.3, -5.0, low=-8.0)]),
        "laser2": (MOVE, 0, 0.25, [layer("laser_2", 0.0, 0.7, low=-6.0), layer("laser_3", 0.0, 0.5, -6.0, speed=1.12)]),
        "charge": (MOVE, 0, 0.25, [layer("gather_1", 0.0, 1.85), layer("charge_1", 0.2, 1.9, -9.0, below=9000.0)]),
        "charge_hold": (LOOP, 0.4, 0, [layer("hold_2", low=-6.0), layer("hold_1", gain=-14.0, below=9000.0)]),
        "beam1": (BLAST, 0, 0.7, [layer("ray_2", 0.0, 1.8, low=-5.0), layer("laser_2", 0.0, 0.5, -3.0, low=-8.0),
                                  layer("beam_1", 0.0, 1.6, -8.0, low=-9.0)]),
        "beam2": (BLAST, 0, 0.7, [layer("ray_1", 0.0, 1.8, low=-5.0), layer("laser_3", 0.0, 0.6, -2.0),
                                  layer("beam_2", 0.0, 1.7, -8.0, low=-9.0)]),
        # light blowing up: its crack and blast, then the light that rains down; a slug's small one
        "explode1": (BLAST, 0, 1.0, [layer("burst_2", 0.0, 2.6, low=-3.0), layer("explode_2", 0.0, 2.6, -5.0, low=-4.0),
                                     layer("glitter_2", 0.0, 2.9, -13.0, 0.18, below=9500.0)]),
        "explode2": (BLAST, 0, 1.0, [layer("burst_3", 0.0, 2.4, low=-4.0), layer("explode_3", 0.0, 2.6, -5.0, low=-4.0),
                                     layer("glitter_1", 0.0, 2.8, -13.0, 0.10, below=9500.0)]),
        "pop1": (MOVE, 0, 0.3, [layer("pop_1", 0.0, 0.75, low=-5.0), layer("reflect_2", 0.0, 0.5, -11.0, 0.02)]),
        "pop2": (MOVE, 0, 0.3, [layer("pop_2", 0.0, 0.7, low=-5.0), layer("reflect_3", 0.0, 0.5, -11.0, 0.02)]),
        "zap1": (SMALL, 0, 0.12, [layer("zap_1", 0.02, 0.34)]),
        "zap2": (SMALL, 0, 0.12, [layer("zap_4", 0.0, 0.34)]),
        "zap3": (SMALL, 0, 0.12, [layer("zap_3", 0.0, 0.30), layer("laser_3", 0.0, 0.25, -9.0, speed=1.35)]),
        # going as light: off, the dash, the way itself, turned back by a wall
        "travel": (MOVE, 0, 0.35, [layer("travel_1", 0.24, 1.1), layer("zip_2", 0.08, 0.6, -7.0, 0.05, low=-8.0)]),
        "zip1": (SMALL, 0, 0.2, [layer("zip_2", 0.06, 0.55, low=-12.0), layer("travel_1", 0.32, 0.8, -4.0, speed=1.3)]),
        "zip2": (SMALL, 0, 0.2, [layer("zip_3", 0.04, 0.5, low=-12.0), layer("travel_1", 0.32, 0.8, -4.0, speed=1.45)]),
        "light_travel": (LOOP, 0.6, 0, [layer("stream_2", speed=0.62, below=7000.0), layer("flight_2", gain=-9.0, below=5000.0)]),
        "reflect1": (SMALL, 0, 0.3, [layer("reflect_2", 0.0, 0.7)]),
        "reflect2": (SMALL, 0, 0.3, [layer("reflect_3", 0.0, 0.7)]),
        # the blows
        "hit_heavy1": (MOVE, 0, 0.25, [layer("heavy_1", 0.0, 0.7, low=-3.0), layer("pop_3", 0.0, 0.5, -8.0, low=-6.0)]),
        "hit_heavy2": (MOVE, 0, 0.25, [layer("heavy_2", 0.0, 0.7, low=-4.0), layer("laser_2", 0.0, 0.4, -9.0, low=-8.0)]),
        "kick_blast1": (BLAST, 0, 0.6, [layer("kick_1", 0.0, 1.6, low=-4.0), layer("burst_2", 0.0, 1.5, -6.0, 0.03, low=-8.0)]),
        "kick_blast2": (BLAST, 0, 0.6, [layer("kick_3", 0.0, 1.6, low=-4.0), layer("burst_3", 0.0, 1.5, -6.0, 0.03, low=-8.0)]),
        # Ama no Murakumo
        "sword_on": (SMALL, 0, 0.3, [layer("sword_on_2", 0.0, 0.95)]),
        "hum": (LOOP, 0.3, 0, [layer("hold_2", 0.0, 2.6, speed=1.2, low=-8.0)]),
        "swing1": (SMALL, 0, 0.2, [layer("swing_2", 0.0, 0.6, low=-6.0)]),
        "swing2": (SMALL, 0, 0.2, [layer("swing_3", 0.0, 0.55, low=-6.0), layer("travel_1", 0.32, 0.7, -10.0, speed=1.6)]),
        "sword_off": (SMALL, 0, 0.35, [layer("bladeoff_2", 0.0, 0.9, low=-8.0)]),
        "sparkle1": (SMALL, 0, 0.4, [layer("sparkle_1", 0.0, 1.1, below=9000.0)]),
        "sparkle2": (SMALL, 0, 0.4, [layer("sparkle_2", 0.0, 1.1, speed=0.8, below=9000.0)]),
    }, {
        "piece.pika.laser": ({"laser1": 1.0, "laser2": 1.0}, 1.0, 48),
        "piece.pika.gather": ({"charge": 1.0}, 1.0, 32),
        "piece.pika.charge_hold": ({"charge_hold": 1.0}, 1.0, 32),
        "piece.pika.lance": ({"beam1": 1.0, "beam2": 1.0}, 1.0, 64),
        "piece.pika.burst": ({"explode1": 1.0, "explode2": 1.0}, 1.0, 80),
        "piece.pika.pop": ({"pop1": 1.0, "pop2": 1.0}, 1.0, 48),
        "piece.pika.zap": ({"zap1": 1.0, "zap2": 1.0, "zap3": 1.0}, 1.0, 32),
        "piece.pika.travel": ({"travel": 1.0}, 1.0, 48),
        "piece.pika.zip": ({"zip1": 1.0, "zip2": 1.0}, 1.0, 32),
        "piece.pika.whoosh": ({"swing1": 0.9, "zip2": 0.9}, 0.9, 24),
        "piece.pika.hit_heavy": ({"hit_heavy1": 1.0, "hit_heavy2": 1.0}, 1.0, 32),
        "piece.pika.kick_blast": ({"kick_blast1": 1.0, "kick_blast2": 1.0}, 1.0, 64),
        "piece.pika.sword_on": ({"sword_on": 1.0}, 1.0, 24),
        "piece.pika.hum": ({"hum": 1.0}, 0.6, 16),
        "piece.pika.swing": ({"swing1": 1.0, "swing2": 1.0}, 1.0, 16),
        "piece.pika.sword_off": ({"sword_off": 1.0}, 1.0, 24),
        "piece.pika.sparkle": ({"sparkle1": 1.0, "sparkle2": 1.0}, 0.7, 16),
        "piece.pika.light_travel": ({"light_travel": 1.0}, 1.0, 48),
        "piece.pika.reflect": ({"reflect1": 1.0, "reflect2": 1.0}, 1.0, 24),
    }),
    "ice": ({
        # spires bursting out of what was struck; a body frozen in an instant; frozen solid ice smashed apart
        "erupt1": (BLAST, 0, 0.6, [layer("erupt_2", 0.38, 1.9), layer("smash_2", 0.0, 1.0, -7.0)]),
        "erupt2": (BLAST, 0, 0.6, [layer("erupt_3", 0.0, 1.7), layer("smash_1", 0.0, 0.9, -8.0)]),
        "snap1": (MOVE, 0, 0.3, [layer("snap_2", 0.0, 0.9), layer("erupt_3", 0.0, 0.5, -9.0, speed=1.25)]),
        "snap2": (MOVE, 0, 0.3, [layer("snap_3", 0.0, 0.9, low=-8.0), layer("snap_2", 0.0, 0.7, -5.0, speed=1.15)]),
        "smash1": (BLAST, 0, 0.6, [layer("smash_1", 0.0, 1.7, low=-3.0), layer("erupt_1", 0.18, 1.7, -8.0, 0.05)]),
        "smash2": (BLAST, 0, 0.6, [layer("smash_3", 0.0, 1.7, low=-3.0), layer("erupt_1", 0.84, 1.9, -9.0, 0.05)]),
        # Ice Age running out over the ground
        "wave": (BLAST, 0, 1.2, [layer("wave_2", 0.0, 3.8, low=-3.0), layer("wave_1", 0.1, 3.9, -7.0)]),
        # the pheasant's wings; a partisan thrown; the skates
        "bird": (MOVE, 0, 0.6, [layer("bird_2", 0.05, 1.8, low=-5.0), layer("bird_1", 0.0, 1.5, -8.0, low=-6.0)]),
        "throw1": (SMALL, 0, 0.2, [layer("throw_2", 0.0, 0.7, low=-6.0)]),
        "throw2": (SMALL, 0, 0.2, [layer("throw_3", 0.0, 0.6, low=-6.0)]),
        "throw3": (SMALL, 0, 0.2, [layer("throw_1", 0.05, 0.7, low=-8.0, speed=1.1)]),
        "skate": (LOOP, 0.5, 0, [layer("skate_1"), layer("skate_2", gain=-9.0)]),
    }, {
        "piece.ice.erupt": ({"erupt1": 1.0, "erupt2": 1.0}, 1.0, 64),
        "piece.ice.snap": ({"snap1": 1.0, "snap2": 1.0}, 1.0, 32),
        "piece.ice.smash": ({"smash1": 1.0, "smash2": 1.0}, 1.0, 64),
        "piece.ice.wave": ({"wave": 1.0}, 1.0, 80),
        "piece.ice.bird": ({"bird": 1.0}, 1.0, 48),
        "piece.ice.throw": ({"throw1": 1.0, "throw2": 1.0, "throw3": 1.0}, 1.0, 32),
        "piece.ice.skate": ({"skate": 1.0}, 0.8, 32),
    }),
    "gura": ({
        # the air struck: thick glass giving at once, its cracks running on; then all of it coming away
        "crack1": (MOVE, 0, 0.4, [layer("shatter_3", 0.0, 1.3), layer("shatter_2", 0.0, 1.5, -5.0)]),
        "crack2": (MOVE, 0, 0.4, [layer("shatter_3", 0.0, 0.32, speed=0.86), layer("shatter_1", 0.06, 1.5, -3.0, 0.03), layer("shatter_2", 0.0, 1.4, -7.0)]),
        "fall": (SMALL, 0, 0.5, [layer("fall_1", 0.0, 1.3, speed=0.88)]),
        # a punch that breaks the air: the crack, the glass and the weight of the blow in one
        "strike1": (BLAST, 0, 0.7, [layer("shatter_2", 0.0, 1.9), layer("shatter_3", 0.0, 1.2, -4.0), layer("heave_2", 0.0, 0.8, -6.0)]),
        "strike2": (BLAST, 0, 0.7, [layer("shatter_2", 0.0, 1.9, speed=0.9), layer("shatter_3", 0.0, 1.2, -3.0, speed=1.08), layer("shatter_1", 0.06, 1.4, -10.0, 0.06)]),
        # slabs of the ground torn up by a blow (the blow at once, never behind it); the whole island pulled over
        "heave1": (BLAST, 0, 0.9, [layer("heave_2", 0.0, 2.4), layer("heave_1", 0.0, 2.2, -8.0)]),
        "heave2": (BLAST, 0, 0.9, [layer("heave_1", 0.0, 2.4), layer("heave_2", 0.0, 0.7, -3.0, speed=0.92)]),
        "tilt": (BLAST, 0, 1.1, [layer("heave_2", 0.0, 0.9, -1.0, speed=0.85), layer("tilt_1", 0.0, 3.4)]),
    }, {
        "piece.gura.crack": ({"crack1": 1.0, "crack2": 1.0}, 1.0, 48),
        "piece.gura.strike": ({"strike1": 1.0, "strike2": 1.0}, 1.0, 80),
        "piece.gura.fall": ({"fall": 1.0}, 0.7, 32),
        "piece.gura.quake": ({"heave1": 1.0, "heave2": 1.0}, 1.0, 96),
        "piece.gura.tilt": ({"tilt": 1.0}, 1.0, 96),
    }),
    # what the Magu Magu no Mi adds to its recordings in sounds/piece/owner, each of them under one of those
    "magu": ({
        # the ground giving way and magma bursting up through it; the hound let loose; the giant fist going; its blast and what rains down after
        "erupt1": (BLAST, 0, 0.8, [layer("erupt_2", 0.0, 2.4), layer("erupt_1", 0.2, 2.4, -3.0), layer("owner:magma_burst", 0.06, 1.7, -7.0)]),
        "erupt2": (BLAST, 0, 0.8, [layer("erupt_1", 0.2, 2.5), layer("erupt_2", 0.0, 0.9, -2.0, speed=0.9), layer("owner:magma_burst", 0.06, 1.7, -7.0)]),
        "hound1": (BLAST, 0, 0.5, [layer("hound_2", 0.0, 2.1), layer("owner:magma_flowing", 0.1, 1.9, -5.0)]),
        "hound2": (BLAST, 0, 0.5, [layer("hound_1", 0.0, 2.3), layer("owner:magma_flowing", 0.1, 1.9, -5.0)]),
        "fling": (MOVE, 0, 0.4, [layer("fling_1", 0.0, 1.5), layer("owner:magma", 0.1, 1.5, -3.0)]),
        "blast1": (BLAST, 0, 1.4, [layer("owner:explosion", 0.06, 3.8), layer("erupt_2", 0.0, 1.6, -4.0), layer("rain_1", 0.0, 2.9, -7.0, 0.3)]),
        "blast2": (BLAST, 0, 1.4, [layer("owner:explosion", 0.06, 3.8, speed=0.92), layer("erupt_1", 0.2, 2.2, -4.0), layer("rain_1", 0.0, 2.9, -7.0, 0.35, speed=1.1)]),
    }, {
        "piece.magu.erupt": ({"erupt1": 1.0, "erupt2": 1.0}, 1.0, 64),
        "piece.magu.roar": ({"hound1": 1.0, "hound2": 1.0}, 1.0, 64),
        "piece.magu.fling": ({"fling": 1.0}, 1.0, 48),
        "piece.magu.blast": ({"blast1": 1.0, "blast2": 1.0}, 1.0, 80),
    }),
    # the Mera Mera no Mi's fire: catching, burning round a fist, the fist let go, the fireflies thrown and lit, a lance hurled and driven in,
    # the body gone up in flame, fire bursting, the Sun burning and its explosion
    "mera": ({
        "catch": (MOVE, 0, 0.3, [layer("catch_1", 0.0, 1.3)]),
        "burn": (LOOP, 0.4, 0, [layer("burn_1")]),
        "fist1": (BLAST, 0, 0.5, [layer("fist_1", 0.0, 1.6), layer("catch_1", 0.5, 1.3, -7.0, 0.05)]),
        "fist2": (BLAST, 0, 0.5, [layer("fist_1", 0.0, 1.6, speed=0.93), layer("lance_1", 0.0, 0.88, -6.0, 0.04)]),
        "scatter": (MOVE, 0, 0.3, [layer("scatter_1", 0.2, 1.0), layer("lance_2", 0.0, 0.88, -3.0, 0.0, speed=1.45, low=-8.0), layer("lance_1", 0.0, 0.88, -5.0, 0.12, speed=1.7, low=-8.0)]),
        "lit": (MOVE, 0, 0.3, [layer("lit_1", 0.4, 0.9, -12.0), layer("catch_1", 0.7, 1.3, 0.0, 0.03, speed=1.35), layer("lance_1", 0.0, 0.88, -3.0, 0.16, speed=1.5, low=-6.0),
                               layer("lance_2", 0.0, 0.88, -4.0, 0.27, speed=1.65, low=-6.0), layer("lance_1", 0.0, 0.88, -5.0, 0.4, speed=1.8, low=-6.0)]),
        "lance1": (MOVE, 0, 0.3, [layer("lance_1", 0.0, 0.88)]),
        "lance2": (MOVE, 0, 0.3, [layer("lance_2", 0.0, 0.88)]),
        "stab": (MOVE, 0, 0.3, [layer("stab_1", 0.0, 0.88)]),
        "ace": (MOVE, 0, 0.35, [layer("ace_1", 0.0, 1.2)]),
        "blast1": (BLAST, 0, 0.9, [layer("blast_1", 0.24, 2.2), layer("blast_2", 0.0, 1.8, -5.0)]),
        "blast2": (BLAST, 0, 0.9, [layer("blast_2", 0.0, 2.2, low=-3.0), layer("blast_1", 0.24, 1.9, -4.0, speed=0.92)]),
        "sun": (LOOP, 0.4, 0, [layer("sun_1", low=-4.0)]),
        "nova1": (BLAST, 0, 1.6, [layer("nova_1", 0.0, 4.0, low=-4.0), layer("blast_1", 0.24, 2.2, -2.0, speed=0.85), layer("owner:explosion", 0.06, 3.8, -5.0)]),
        "nova2": (BLAST, 0, 1.6, [layer("nova_1", 0.0, 4.0, low=-4.0, speed=0.92), layer("blast_2", 0.0, 2.2, -3.0, speed=0.88), layer("owner:explosion", 0.06, 3.8, -4.0, speed=0.95)]),
    }, {
        "piece.mera.ignite": ({"catch": 1.0}, 1.0, 32),
        "piece.mera.roar": ({"burn": 1.0}, 0.6, 24),
        "piece.mera.sun": ({"sun": 1.0}, 0.8, 48),
        "piece.mera.fist": ({"fist1": 1.0, "fist2": 1.0}, 1.0, 48),
        "piece.mera.lance": ({"lance1": 1.0, "lance2": 1.0}, 1.0, 32),
        "piece.mera.scatter": ({"scatter": 1.0}, 0.9, 24),
        "piece.mera.lit": ({"lit": 1.0}, 0.9, 32),
        "piece.mera.vanish": ({"ace": 1.0}, 1.0, 32),
        "piece.mera.impale": ({"stab": 1.0}, 1.0, 32),
        "piece.mera.blast": ({"blast1": 1.0, "blast2": 1.0}, 1.0, 64),
        "piece.mera.nova": ({"nova1": 1.0, "nova2": 1.0}, 1.0, 96),
    }),
    # the Noro Noro no Mi: a burst of photons, the beam and the wave held; something slowing down like a tape stopped by hand; a blow held
    # back, all of them landing at once; the mirror opening, struck, broken; the field spreading and drawn back in; the fingers
    "noro": ({
        "photon1": (MOVE, 0, 0.3, [layer("photon_1", 0.0, 0.75), layer("pane_1", 0.0, 0.5, -9.0, speed=1.5, low=-8.0)]),
        "photon2": (MOVE, 0, 0.3, [layer("photon_1", 0.0, 0.75, speed=0.9), layer("pane_1", 0.0, 0.5, -9.0, speed=1.4, low=-8.0)]),
        "beam": (LOOP, 0.5, 0, [layer("beam_1", 0.2, 3.9, low=-9.0), layer("beam_1", 0.2, 3.9, speed=1.9, low=-9.0)]),
        "spread": (LOOP, 0.4, 0, [layer("beam_1", 0.2, 3.9, speed=0.8, low=-9.0), layer("beam_1", 0.2, 3.9, -3.0, speed=1.4, low=-9.0), layer("field_1", 0.5, 1.9, -1.0, speed=0.72, low=-5.0)]),
        "slow1": (MOVE, 0, 0.5, [layer("slow_1", 0.0, 1.6, low=-6.0)]),
        "slow2": (MOVE, 0, 0.5, [layer("slow_1", 0.0, 1.6, low=-6.0, speed=1.12)]),
        "store1": (MOVE, 0, 0.25, [layer("store_1", 0.0, 0.6, low=-4.0), layer("strike_1", 0.0, 0.3, -10.0, speed=0.8, below=6000.0)]),
        "store2": (MOVE, 0, 0.25, [layer("store_1", 0.0, 0.6, low=-4.0, speed=1.1), layer("strike_1", 0.0, 0.3, -10.0, speed=0.9, below=6000.0)]),
        "store3": (MOVE, 0, 0.25, [layer("store_1", 0.0, 0.6, low=-4.0, speed=0.9), layer("strike_1", 0.0, 0.3, -10.0, speed=0.72, below=6000.0)]),
        "release1": (BLAST, 0, 0.8, [layer("release_1", 0.73, 2.9, low=-3.0), layer("pane_1", 0.0, 1.1, -5.0)]),
        "release2": (BLAST, 0, 0.8, [layer("release_1", 0.73, 2.9, low=-3.0, speed=0.9), layer("pane_1", 0.0, 1.1, -5.0, speed=0.9)]),
        "mirror": (MOVE, 0, 0.4, [layer("pane_1", 0.0, 1.1, low=-4.0), layer("mirror_1", 0.0, 0.9, -9.0, speed=0.5, below=6000.0)]),
        "strike1": (MOVE, 0, 0.25, [layer("strike_1", 0.0, 0.6, below=8000.0), layer("store_1", 0.0, 0.4, -5.0, speed=1.3)]),
        "strike2": (MOVE, 0, 0.25, [layer("strike_1", 0.0, 0.6, below=8000.0, speed=0.88), layer("store_1", 0.0, 0.4, -5.0, speed=1.2)]),
        "shatter": (BLAST, 0, 0.5, [layer("shatter_1", 0.0, 1.5, below=11000.0), layer("pane_1", 0.0, 0.8, -5.0, speed=0.85)]),
        "field": (BLAST, 0, 0.7, [layer("pane_1", 0.0, 1.1, speed=0.62, low=-3.0), layer("field_1", 0.6, 1.95, -2.0, 0.05, fin=0.15, fout=0.5, low=-3.0)]),
        "fold": (MOVE, 0, 0.1, [layer("fold_1", 0.1, 1.08, speed=1.9, low=-3.0, below=9000.0)]),
        "snap": (MOVE, 0, 0.35, [layer("snap_1", 0.0, 0.5), layer("photon_1", 0.0, 0.75, -9.0, 0.03, speed=0.7)]),
    }, {
        "piece.noro.photon": ({"photon1": 1.0, "photon2": 1.0}, 1.0, 32),
        "piece.noro.beam": ({"beam": 1.0}, 1.0, 40),
        "piece.noro.spread": ({"spread": 1.0}, 1.0, 40),
        "piece.noro.slow": ({"slow1": 1.0, "slow2": 1.0}, 0.9, 32),
        "piece.noro.store": ({"store1": 1.0, "store2": 1.0, "store3": 1.0}, 1.0, 24),
        "piece.noro.release": ({"release1": 1.0, "release2": 1.0}, 1.0, 64),
        "piece.noro.mirror": ({"mirror": 1.0}, 1.0, 32),
        "piece.noro.strike": ({"strike1": 1.0, "strike2": 1.0}, 1.0, 32),
        "piece.noro.shatter": ({"shatter": 1.0}, 1.0, 48),
        "piece.noro.field": ({"field": 1.0}, 1.0, 48),
        "piece.noro.fold": ({"fold": 1.0}, 1.0, 40),
        "piece.noro.snap": ({"snap": 1.0}, 1.0, 40),
    }),
    # the vaults of the old world (vault/VaultSounds)
    "vault": ({
        "relic": (MOVE, 0, 0.6, [layer("relic_1")]),
        "set": (MOVE, 0, 0.5, [layer("set_1", 0.0, 1.9)]),
        "rings": (BLAST, 0, 0.8, [layer("rings_1", 0.0, 3.2)]),
        "sinks": (BLAST, 0, 1.0, [layer("sinks_1")]),
        "king1": (MOVE, 0, 0.25, [layer("king_1", 0.0, 1.0)]),
        "king2": (MOVE, 0, 0.25, [layer("king_2", 0.0, 1.0, low=-4.0)]),
        "mirror1": (SMALL, 0, 0.2, [layer("mirror_1", 0.0, 0.7)]),
        "mirror2": (SMALL, 0, 0.2, [layer("mirror_2", 0.36, 0.9)]),
        "bell": (MOVE, 0, 0.8, [layer("bell_1", 0.0, 2.6)]),
        "fire1": (MOVE, 0, 0.3, [layer("fire_1", 0.0, 1.0)]),
        "fire2": (MOVE, 0, 0.3, [layer("fire_2", 0.0, 0.9, low=-4.0)]),
        "plate": (MOVE, 0, 0.5, [layer("plate_1", 0.0, 1.4), layer("done_1", 0.6, 1.5, -9.0, 0.04, fin=0.1, fout=0.6)]),
        "falls": (MOVE, 0, 0.5, [layer("falls_1")]),
        "wrong": (MOVE, 0, 0.9, [layer("wrong_1", 0.0, 1.9)]),
        "done": (BLAST, 0, 1.0, [layer("done_1", 0.1)]),
        "eye": (BLAST, 0, 1.0, [layer("eye_1", 1.2, 5.6), layer("sinks_1", 0.0, 3.2, -9.0, 0.6, fout=1.2)]),
        "gate": (MOVE, 0, 0.6, [layer("gate_1")]),
        "wakes": (BLAST, 0, 0.8, [layer("wakes_1", 0.1), layer("sinks_1", 0.0, 4.0, -7.0, 0.3, fin=0.4, fout=1.5)]),
        "roar": (BLAST, 0, 0.6, [layer("roar_1", 0.0, 2.4)]),
        "step1": (MOVE, 0, 0.3, [layer("step_1", 0.0, 1.0)]),
        "step2": (MOVE, 0, 0.3, [layer("step_1", 0.0, 1.0, speed=0.88)]),
    }, {
        "piece.vault.relic": ({"relic": 1.0}, 1.0, 24),
        "piece.vault.set": ({"set": 1.0}, 1.0, 32),
        "piece.vault.rings": ({"rings": 1.0}, 1.0, 64),
        "piece.vault.sinks": ({"sinks": 1.0}, 1.0, 64),
        "piece.vault.king": ({"king1": 1.0, "king2": 1.0}, 1.0, 24),
        "piece.vault.mirror": ({"mirror1": 1.0, "mirror2": 1.0}, 1.0, 24),
        "piece.vault.bell": ({"bell": 1.0}, 1.0, 40),
        "piece.vault.fire": ({"fire1": 1.0, "fire2": 1.0}, 1.0, 24),
        "piece.vault.plate": ({"plate": 1.0}, 1.0, 24),
        "piece.vault.falls": ({"falls": 1.0}, 1.0, 32),
        "piece.vault.wrong": ({"wrong": 1.0}, 1.0, 32),
        "piece.vault.done": ({"done": 1.0}, 1.0, 48),
        "piece.vault.eye": ({"eye": 1.0}, 1.0, 64),
        "piece.vault.gate": ({"gate": 1.0}, 1.0, 40),
        "piece.vault.wakes": ({"wakes": 1.0}, 1.0, 64),
        "piece.vault.roar": ({"roar": 1.0}, 1.0, 80),
        "piece.vault.step": ({"step1": 1.0, "step2": 1.0}, 1.0, 40),
        # clips it shares with others of the mod
        "piece.vault.sweep": ({"quake/whoosh1": 0.8, "quake/whoosh2": 0.8}, 1.0, 40),
        "piece.vault.slam": ({"quake/boom1": 0.9, "quake/boom2": 0.9}, 1.0, 64),
        "piece.vault.gaze": ({"pika/beam1": 0.7}, 1.0, 64),
        "piece.vault.hurl": ({"gura/heave1": 0.8}, 1.0, 48),
        "piece.vault.lands": ({"gura/strike1": 0.8, "gura/strike2": 0.8}, 1.0, 64),
        "piece.vault.kneels": ({"gura/crack1": 0.75}, 1.0, 64),
        "piece.vault.ends": ({"gura/fall": 0.75}, 1.0, 64),
        "piece.vault.crown": ({"pika/sparkle1": 0.8}, 1.0, 24),
    }),
    "beri": ({
        "split1": (MOVE, 0, 0.4, [layer("split_1", 0.0, 1.2), layer("shoot_1", 0.0, 0.4, -8.0, low=-6.0)]),
        "split2": (MOVE, 0, 0.4, [layer("split_1", 0.0, 1.2, speed=0.88), layer("shoot_1", 0.0, 0.4, -8.0, low=-6.0, speed=0.9)]),
        "join": (MOVE, 0, 0.2, [layer("join_1", 0.06, 0.62, speed=1.35, low=-4.0)]),
        "clap": (BLAST, 0, 0.5, [layer("clap_1", 0.0, 1.1, low=-3.0), layer("split_1", 0.0, 0.14, -4.0, speed=0.8), layer("hit_1", 0.0, 0.3, -6.0, speed=0.8)]),
        "scatter": (MOVE, 0, 0.25, [layer("split_1", 0.0, 0.16), layer("scatter_1", 0.0, 0.8, -2.0, 0.08, speed=1.25), layer("split_1", 0.16, 0.9, -7.0, 0.1, speed=1.3)]),
        "shoot1": (MOVE, 0, 0.2, [layer("shoot_1", 0.0, 0.4, low=-9.0), layer("split_1", 0.0, 0.13, -3.0, speed=1.15)]),
        "shoot2": (MOVE, 0, 0.2, [layer("shoot_1", 0.0, 0.4, low=-9.0, speed=1.12), layer("split_1", 0.15, 0.3, -3.0, speed=1.2)]),
        "hit1": (MOVE, 0, 0.2, [layer("hit_1", 0.0, 0.4, low=-5.0), layer("split_1", 0.0, 0.12, -7.0, speed=0.8)]),
        "hit2": (MOVE, 0, 0.2, [layer("hit_1", 0.0, 0.4, low=-5.0, speed=1.12), layer("split_1", 0.15, 0.27, -7.0, speed=0.85)]),
        "hit3": (MOVE, 0, 0.2, [layer("hit_1", 0.0, 0.4, low=-5.0, speed=0.9), layer("split_1", 0.3, 0.44, -7.0, speed=0.8)]),
        "bounce1": (SMALL, 0, 0.15, [layer("split_1", 0.15, 0.36), layer("scatter_1", 0.0, 0.12, -6.0, speed=0.8)]),
        "bounce2": (SMALL, 0, 0.15, [layer("split_1", 0.3, 0.5, speed=0.92), layer("scatter_1", 0.0, 0.12, -6.0, speed=0.7)]),
    }, {
        "piece.beri.split": ({"split1": 1.0, "split2": 1.0}, 1.0, 32),
        "piece.beri.join": ({"join": 1.0}, 1.0, 32),
        "piece.beri.clap": ({"clap": 1.0}, 1.0, 48),
        "piece.beri.scatter": ({"scatter": 1.0}, 1.0, 32),
        "piece.beri.shoot": ({"shoot1": 1.0, "shoot2": 1.0}, 1.0, 32),
        "piece.beri.hit": ({"hit1": 1.0, "hit2": 1.0, "hit3": 1.0}, 1.0, 32),
        "piece.beri.bounce": ({"bounce1": 1.0, "bounce2": 1.0}, 1.0, 24),
    }),
    # a kitchen: fat flaring in a pan, crisp bites, a great lid clattering on its steam until that throws it off
    "kuku": ({
        "toss1": (MOVE, 0, 0.35, [layer("toss_1", 0.1, 1.0, low=-12.0), layer("pop_1", 0.26, 0.62, -5.0, 0.32, below=9000.0), layer("clank_1", 0.05, 0.2, -13.0, 0.3)]),
        "toss2": (MOVE, 0, 0.35, [layer("toss_1", 0.1, 1.0, low=-12.0, speed=1.14), layer("pop_1", 0.26, 0.62, -5.0, 0.3, speed=0.9, below=9000.0), layer("clank_1", 0.05, 0.2, -13.0, 0.28, speed=1.1)]),
        "flare1": (MOVE, 0, 0.4, [layer("toss_1", 0.1, 1.0, low=-10.0, speed=0.9), layer("mera/scatter_1", 0.0, 0.9, -4.0, 0.1, low=-6.0)]),
        "flare2": (MOVE, 0, 0.4, [layer("toss_1", 0.1, 1.0, low=-10.0, speed=1.04), layer("mera/scatter_1", 0.0, 0.9, -4.0, 0.08, speed=1.12, low=-6.0)]),
        "pop1": (SMALL, 0, 0.15, [layer("pop_1", 0.24, 0.62, below=10000.0)]),
        "pop2": (SMALL, 0, 0.15, [layer("pop_1", 0.24, 0.62, speed=1.16, below=10000.0)]),
        "pop3": (SMALL, 0, 0.15, [layer("pop_1", 0.24, 0.62, speed=0.88, below=10000.0)]),
        "bite1": (SMALL, 0, 0.1, [layer("bite_1", 0.1, 0.55, below=10000.0)]),
        "bite2": (SMALL, 0, 0.1, [layer("bite_1", 0.24, 0.6, speed=1.12, below=10000.0), layer("bite_1", 0.6, 0.95, -4.0, 0.2, below=10000.0)]),
        "bite3": (SMALL, 0, 0.1, [layer("bite_1", 0.1, 0.55, speed=0.88, below=10000.0)]),
        "gulp": (SMALL, 0, 0.1, [layer("bite_1", 1.22, 1.6, -3.0), layer("gulp_1", 0.0, 0.36, 0.0, 0.3)]),
        "drop": (SMALL, 0, 0.12, [layer("supa/whirl_1", 0.0, 0.42, low=-7.0, fin=0.2, fout=0.1)]),
        "dome": (BLAST, 0, 0.12, [layer("clank_1", 0.05, 0.5), layer("rattle_1", 0.0, 0.62, -8.0, 0.1, speed=1.05, low=-8.0), layer("steam_1", 0.0, 0.6, -10.0, 0.08, fin=0.35, fout=0.06)]),
        "feast": (BLAST, 0, 0.8, [layer("steam_1", 0.0, 1.8, -2.0, low=-3.0), layer("toss_1", 0.1, 0.9, -2.0, speed=0.8, fout=0.4), layer("gust/blast_1", 0.0, 1.2, -3.0, fout=0.4), layer("clank_1", 0.05, 0.4, -8.0, speed=0.85)]),
    }, {
        "piece.kuku.toss": ({"toss1": 1.0, "toss2": 1.0}, 0.9, 32),
        "piece.kuku.flare": ({"flare1": 1.0, "flare2": 1.0}, 1.0, 32),
        "piece.kuku.pop": ({"pop1": 1.0, "pop2": 1.0, "pop3": 1.0}, 0.9, 24),
        "piece.kuku.bite": ({"bite1": 1.0, "bite2": 1.0, "bite3": 1.0}, 0.9, 16),
        "piece.kuku.gulp": ({"gulp": 1.0}, 0.9, 16),
        "piece.kuku.drop": ({"drop": 1.0}, 0.8, 32),
        "piece.kuku.dome": ({"dome": 1.0}, 0.9, 48),
        "piece.kuku.feast": ({"feast": 1.0}, 1.0, 64),
    }),
    # ghosts: breath and air, hushed and hollow; the giant's blast lies on the mod's own explosion
    "horo": ({
        "ghost1": (MOVE, 0, 0.3, [layer("ghost_1", 0.0, 0.8), layer("glide_1", 0.0, 0.7, -5.0, low=-8.0)]),
        "ghost2": (MOVE, 0, 0.3, [layer("glide_1", 0.0, 0.75, speed=1.1, low=-7.0), layer("ghost_1", 0.0, 0.8, -3.0, speed=0.88)]),
        "despair1": (MOVE, 0, 0.5, [layer("despair_1", 0.0, 1.45), layer("ghost_1", 0.0, 0.8, -7.0, speed=0.66)]),
        "mini1": (MOVE, 0, 0.35, [layer("ghost_1", 0.0, 0.5, speed=1.5), layer("ghost_1", 0.0, 0.5, -3.0, 0.12, speed=1.75), layer("glide_1", 0.0, 0.5, -4.0, 0.22, speed=1.6, low=-8.0), layer("mini_1", 0.0, 1.15, -8.0, 0.05, below=5000.0)]),
        "pop1": (MOVE, 0, 0.3, [layer("pop_1", 0.0, 0.6, low=-3.0), layer("puff_1", 0.0, 0.35, -8.0, speed=1.2, low=-6.0), layer("glide_1", 0.0, 0.55, -6.0, 0.02, speed=1.3, low=-9.0)]),
        "pop2": (MOVE, 0, 0.3, [layer("pop_1", 0.0, 0.6, low=-3.0, speed=1.14), layer("puff_1", 0.0, 0.35, -8.0, speed=1.35, low=-6.0), layer("ghost_1", 0.0, 0.6, -5.0, 0.02, speed=1.4)]),
        "toku1": (MOVE, 0, 0.45, [layer("toku_1", 0.0, 1.5, speed=1.35, low=-4.0), layer("glide_1", 0.0, 0.75, -4.0, 0.5, speed=0.7, low=-6.0)]),
        "swell1": (MOVE, 0, 0.08, [layer("swell_1", 0.0, 0.42, speed=1.05, low=-5.0)]),
        "boom1": (BLAST, 0, 0.8, [layer("boom_1", 0.0, 2.3, low=-2.0), layer("owner:explosion", 0.0, 2.0, -3.0, speed=1.15), layer("puff_1", 0.0, 0.5, -7.0, speed=0.7), layer("network_1", 0.0, 1.5, -9.0, 0.25, speed=0.8)]),
        "spirit1": (MOVE, 0, 0.5, [layer("spirit_1", 0.0, 1.55, low=-8.0), layer("ghost_1", 0.0, 0.8, -5.0, 0.3, speed=0.62)]),
        "home1": (MOVE, 0, 0.3, [layer("home_1", 0.0, 0.5, below=7000.0, fout=0.2), layer("puff_1", 0.0, 0.5, -7.0, 0.16, speed=0.8, low=-4.0), layer("glide_1", 0.0, 0.7, -5.0, 0.14, speed=0.8, low=-6.0)]),
        "network1": (MOVE, 0, 0.5, [layer("network_1", 0.0, 1.5), layer("ghost_1", 0.0, 0.7, -5.0, 0.1, speed=0.8), layer("ghost_1", 0.0, 0.7, -7.0, 0.3, speed=0.95)]),
    }, {
        "piece.horo.ghost": ({"ghost1": 1.0, "ghost2": 1.0}, 1.0, 24),
        "piece.horo.despair": ({"despair1": 1.0}, 1.0, 24),
        "piece.horo.mini": ({"mini1": 1.0}, 1.0, 32),
        "piece.horo.pop": ({"pop1": 1.0, "pop2": 1.0}, 1.0, 40),
        "piece.horo.toku": ({"toku1": 1.0}, 1.0, 40),
        "piece.horo.swell": ({"swell1": 1.0}, 1.0, 40),
        "piece.horo.boom": ({"boom1": 1.0}, 1.0, 64),
        "piece.horo.spirit": ({"spirit1": 1.0}, 1.0, 24),
        "piece.horo.home": ({"home1": 1.0}, 1.0, 24),
        "piece.horo.network": ({"network1": 1.0}, 1.0, 32),
    }),
    # iron: saws, scrap snapping to a magnet, sparks, a rocket's fire (Damned Punk's own recordings are played as they are: tools/owner_sounds.py)
    "ryu": ({
        # the jaws: the hybrid's snap, the beast's crunch; a foe shaken in them
        "bite1": (SMALL, 0, 0.2, [layer("snap_1", 0.0, 0.5), layer("crunch_1", 0.0, 0.3, -8.0)]),
        "bite2": (SMALL, 0, 0.2, [layer("snap_1", 0.0, 0.5, speed=0.9), layer("growl_1", 0.55, 0.9, -7.0, speed=1.3)]),
        "crunch1": (MOVE, 0, 0.3, [layer("crunch_1", 0.0, 0.8, low=-3.0), layer("snap_1", 0.0, 0.5, -3.0, speed=0.62), layer("stomp_1", 0.12, 0.7, -9.0, speed=1.7)]),
        "crunch2": (MOVE, 0, 0.3, [layer("crunch_1", 0.0, 0.8, low=-3.0, speed=0.88), layer("snap_1", 0.0, 0.5, -3.0, speed=0.7), layer("growl_1", 0.5, 1.0, -9.0, speed=0.8)]),
        # the tail through the air, and what it does to whoever stands in it
        "tail1": (MOVE, 0, 0.3, [layer("tail_1", 0.0, 0.8, low=-8.0, speed=1.5)]),
        "tail2": (MOVE, 0, 0.35, [layer("tail_1", 0.0, 0.8, low=-7.0, speed=1.15), layer("tail_1", 0.0, 0.8, -7.0, 0.05, low=-8.0, speed=1.9)]),
        "hit1": (MOVE, 0, 0.25, [layer("stomp_1", 0.0, 0.7, low=-9.0, speed=1.9), layer("crunch_1", 0.0, 0.5, -5.0, speed=0.8)]),
        "hit2": (MOVE, 0, 0.25, [layer("stomp_1", 0.0, 0.7, low=-9.0, speed=2.2), layer("snap_1", 0.1, 0.4, -5.0, speed=0.7)]),
        # the claws
        "claw1": (MOVE, 0, 0.2, [layer("claw_1", 0.02, 0.5, above=300.0), layer("tail_1", 0.0, 0.6, -6.0, low=-8.0, speed=2.0)]),
        "claw2": (MOVE, 0, 0.2, [layer("claw_1", 0.02, 0.5, speed=0.84, above=260.0), layer("tail_1", 0.0, 0.6, -6.0, low=-8.0, speed=1.8)]),
        # the voices: a breath drawn, the hybrid's roar, the beast's
        "growl1": (MOVE, 0, 0.3, [layer("growl_1", 0.0, 1.5, speed=0.95, fout=0.2)]),
        "growl2": (MOVE, 0, 0.4, [layer("growl_1", 0.0, 1.5, speed=0.7, fout=0.2), layer("bellow_1", 0.1, 0.9, -12.0, low=-6.0, speed=0.9)]),
        "roar1": (BLAST, 0, 0.6, [layer("roar_1", 0.0, 2.1)]),
        "roar2": (BLAST, 0, 0.6, [layer("roar_1", 0.05, 2.1, speed=0.93), layer("growl_1", 0.2, 1.3, -9.0, 0.1)]),
        "bellow1": (BLAST, 0, 1.0, [layer("bellow_1", 0.1, 2.7, low=-9.0), layer("roar_1", 0.0, 2.1, -2.0, 0.12, speed=0.66)]),
        "bellow2": (BLAST, 0, 1.0, [layer("bellow_1", 0.1, 2.7, low=-9.0, speed=0.92), layer("roar_1", 0.0, 2.1, -2.0, 0.08, speed=0.6), layer("growl_1", 0.1, 1.3, -8.0, 0.3, speed=0.6)]),
        # its weight: a step of the charge, a body or a head driven into the ground, the plummet's end
        "step1": (MOVE, 0, 0.25, [layer("stomp_1", 0.0, 0.7, low=-10.0, speed=1.5), layer("gura/heave_1", 0.0, 0.7, -9.0, 0.03)]),
        "step2": (MOVE, 0, 0.25, [layer("stomp_1", 0.0, 0.7, low=-10.0, speed=1.3), layer("crunch_1", 0.3, 0.8, -12.0, speed=0.6)]),
        "slam": (BLAST, 0, 0.8, [layer("stomp_1", 0.0, 0.9, low=-8.0, speed=1.1), layer("crunch_1", 0.0, 0.8, -4.0, 0.02, speed=0.6), layer("owner:quake_tail", 0.0, 1.6, -7.0, 0.05)]),
        "fall": (BLAST, 0, 1.6, [layer("owner:explosion", 0.06, 4.0, -1.0), layer("stomp_1", 0.0, 0.9, -1.0, low=-8.0, speed=0.95), layer("crunch_1", 0.0, 0.8, -5.0, 0.03, speed=0.5),
            layer("owner:quake_tail", 0.0, 2.4, -6.0, 0.2)]),
        # the body growing into the beast, and out of it
        "morph": (MOVE, 0, 0.4, [layer("morph_1", 0.25, 1.6, speed=0.85), layer("growl_1", 0.3, 1.4, -7.0, 0.2, speed=0.8)]),
        "back": (MOVE, 0, 0.3, [layer("morph_1", 0.25, 1.3, speed=1.25), layer("tail_1", 0.0, 0.7, -9.0, low=-8.0, speed=1.8)]),
    }, {
        "piece.ryu.bite": ({"bite1": 1.0, "bite2": 1.0}, 1.0, 24),
        "piece.ryu.crunch": ({"crunch1": 1.0, "crunch2": 1.0}, 1.0, 40),
        "piece.ryu.tail": ({"tail1": 1.0, "tail2": 1.0}, 1.0, 32),
        "piece.ryu.hit": ({"hit1": 1.0, "hit2": 1.0}, 0.9, 32),
        "piece.ryu.claw": ({"claw1": 1.0, "claw2": 1.0}, 0.9, 32),
        "piece.ryu.growl": ({"growl1": 1.0}, 0.9, 32),
        "piece.ryu.growl_beast": ({"growl2": 1.0}, 1.0, 48),
        "piece.ryu.roar": ({"roar1": 1.0, "roar2": 1.0}, 1.0, 64),
        "piece.ryu.bellow": ({"bellow1": 1.0, "bellow2": 1.0}, 1.0, 96),
        "piece.ryu.step": ({"step1": 1.0, "step2": 1.0}, 1.0, 48),
        "piece.ryu.slam": ({"slam": 1.0}, 1.0, 64),
        "piece.ryu.fall": ({"fall": 1.0}, 1.0, 112),
        "piece.ryu.morph": ({"morph": 1.0}, 0.9, 40),
        "piece.ryu.back": ({"back": 1.0}, 0.8, 32),
    }),
    "lucci": ({
        # a finger through a body; the quick jabs of a barrage; a heavy blow of the body
        "finger1": (MOVE, 0, 0.15, [layer("finger_1", 0.0, 0.4), layer("ito/whip_1", 0.0, 0.3, -7.0, speed=1.25)]),
        "finger2": (MOVE, 0, 0.15, [layer("finger_1", 0.0, 0.4, speed=1.12), layer("vanish_1", 0.2, 0.42, -9.0, speed=1.3)]),
        "jab1": (SMALL, 0, 0.12, [layer("finger_1", 0.0, 0.25, speed=1.25, low=-3.0), layer("ito/whip_1", 0.0, 0.2, -5.0, speed=1.5)]),
        "jab2": (SMALL, 0, 0.12, [layer("finger_1", 0.0, 0.25, speed=1.4, low=-3.0), layer("claw_1", 0.12, 0.3, -9.0, speed=1.5)]),
        "jab3": (SMALL, 0, 0.12, [layer("finger_1", 0.0, 0.25, speed=1.12, low=-3.0), layer("ito/whip_1", 0.0, 0.2, -6.0, speed=1.7)]),
        "hit1": (MOVE, 0, 0.25, [layer("jiki/slam_1", 0.0, 0.6, low=-5.0, speed=1.15), layer("finger_1", 0.0, 0.3, -2.0, speed=0.85), layer("king_1", 0.0, 0.4, -8.0, low=-6.0, speed=1.6)]),
        "hit2": (MOVE, 0, 0.25, [layer("tori/talon_1", 0.0, 0.6, low=-4.0, speed=1.1), layer("finger_1", 0.0, 0.3, -2.0, speed=0.78), layer("ito/whip_1", 0.0, 0.3, -8.0)]),
        # the claws; an arm or a leg through the air
        "claw1": (MOVE, 0, 0.15, [layer("claw_1", 0.08, 0.45, above=140.0), layer("finger_1", 0.0, 0.2, -8.0, 0.08, speed=1.2)]),
        "claw2": (MOVE, 0, 0.15, [layer("claw_1", 0.08, 0.45, speed=0.86, above=120.0), layer("suna/slash_1", 0.2, 0.6, -9.0, speed=1.3)]),
        "swing1": (SMALL, 0, 0.2, [layer("mochi/whirl_1", 0.14, 0.6, low=-6.0, speed=1.25), layer("vanish_1", 0.1, 0.4, -10.0, speed=0.8)]),
        "swing2": (SMALL, 0, 0.2, [layer("ryu/tail_1", 0.0, 0.6, low=-9.0, speed=1.9), layer("mochi/whirl_1", 0.14, 0.6, -4.0, low=-6.0, speed=1.45)]),
        # a blade of air off the leg, through a body, two of them meeting
        "blade1": (MOVE, 0, 0.35, [layer("suna/slash_1", 0.16, 0.95), layer("blade_1", 0.42, 1.2, -9.0, 0.06, fin=0.03, fout=0.4, below=9000.0), layer("ryu/tail_1", 0.0, 0.7, -4.0, low=-8.0, speed=1.4)]),
        "blade2": (MOVE, 0, 0.35, [layer("suna/slash_1", 0.16, 0.95, speed=0.9), layer("blade_1", 0.44, 1.2, -10.0, 0.05, fin=0.03, fout=0.4, below=8000.0, speed=0.9), layer("mochi/whirl_1", 0.1, 0.6, -5.0, low=-6.0)]),
        "cut1": (SMALL, 0, 0.15, [layer("ito/slice_1", 0.08, 0.42, below=9000.0), layer("finger_1", 0.0, 0.25, -3.0)]),
        "cut2": (SMALL, 0, 0.15, [layer("jiki/slice_1", 0.08, 0.36, 2.0, below=9000.0), layer("claw_1", 0.12, 0.4, -4.0, speed=1.2)]),
        "meet": (BLAST, 0, 0.8, [layer("king_1", 0.0, 1.5, low=-7.0, speed=1.15), layer("suna/slash_1", 0.2, 0.9, -1.0, speed=0.8), layer("suna/burst_1", 0.4, 1.9, -5.0, 0.02, low=-5.0), layer("jiki/slice_1", 0.06, 0.4, -5.0, below=8000.0, speed=0.8)]),
        # gone faster than the eye
        "vanish1": (SMALL, 0, 0.15, [layer("vanish_1", 0.02, 0.5)]),
        "vanish2": (SMALL, 0, 0.15, [layer("vanish_1", 0.06, 0.5, speed=1.12), layer("ito/whip_1", 0.0, 0.25, -9.0, 0.24)]),
        # the ground broken under a foot or a body; the Six King Gun; a blow stopped by the guard
        "stomp1": (BLAST, 0, 0.6, [layer("ryu/stomp_1", 0.0, 0.8, low=-9.0, speed=1.3), layer("gura/shatter_2", 0.0, 0.9, -7.0, 0.03), layer("finger_1", 0.0, 0.3, -4.0, speed=0.7)]),
        "stomp2": (BLAST, 0, 0.6, [layer("ryu/stomp_1", 0.0, 0.8, low=-9.0, speed=1.16), layer("gura/shatter_3", 0.0, 0.9, -7.0, 0.02), layer("jiki/slam_1", 0.0, 0.5, -5.0)]),
        "king": (BLAST, 0, 1.0, [layer("king_1", 0.0, 2.2, low=-6.0), layer("pika/kick_1", 0.0, 1.1, -2.0, low=-5.0), layer("ito/blast_1", 0.3, 1.6, -6.0, 0.02, speed=0.9)]),
        "guard1": (MOVE, 0, 0.2, [layer("jiki/slam_1", 0.0, 0.5, low=-4.0, speed=1.45), layer("finger_1", 0.0, 0.2, -3.0, speed=0.9)]),
        "guard2": (MOVE, 0, 0.2, [layer("jiki/slam_1", 0.0, 0.5, low=-4.0, speed=1.3), layer("ito/whip_1", 0.0, 0.2, -6.0, speed=0.8)]),
        # the black fire going off; the drive's slam and the beam's foot
        "burst": (BLAST, 0, 0.8, [layer("burst_1", 0.0, 1.7, low=-5.0), layer("mera/blast_1", 0.24, 1.7, -4.0, low=-3.0)]),
        "doom": (BLAST, 0, 1.4, [layer("burst_1", 0.0, 2.2, low=-5.0, speed=0.85), layer("ryu/stomp_1", 0.0, 0.9, -1.0, low=-8.0, speed=1.0), layer("claw_1", 0.08, 0.5, -3.0, speed=0.6), layer("owner:explosion", 0.06, 3.0, -4.0),
            layer("gura/shatter_1", 0.0, 1.2, -9.0, 0.05)]),
        # its voice: the growl it changes with and strikes with, the awakening's roar; the change back
        "growl1": (MOVE, 0, 0.3, [layer("snarl_1", 0.1, 1.5, fout=0.2)]),
        "growl2": (MOVE, 0, 0.3, [layer("snarl_1", 0.3, 1.6, speed=0.9, fout=0.2), layer("ryu/growl_1", 0.3, 1.2, -11.0, speed=1.1)]),
        "roar": (BLAST, 0, 0.8, [layer("roar_1", 0.0, 2.7, low=-4.0), layer("snarl_1", 0.2, 1.6, -6.0, 0.1, speed=0.75), layer("mera/blast_1", 0.24, 1.8, -9.0, 0.3)]),
        "back": (MOVE, 0, 0.3, [layer("vanish_1", 0.02, 0.5, speed=0.7), layer("snarl_1", 1.1, 1.7, -5.0, 0.05, speed=1.15)]),
    }, {
        "piece.lucci.finger": ({"finger1": 1.0, "finger2": 1.0}, 0.9, 32),
        "piece.lucci.jab": ({"jab1": 1.0, "jab2": 1.0, "jab3": 1.0}, 0.7, 24),
        "piece.lucci.hit": ({"hit1": 1.0, "hit2": 1.0}, 0.9, 32),
        "piece.lucci.claw": ({"claw1": 1.0, "claw2": 1.0}, 0.8, 24),
        "piece.lucci.swing": ({"swing1": 1.0, "swing2": 1.0}, 0.8, 24),
        "piece.lucci.blade": ({"blade1": 1.0, "blade2": 1.0}, 1.0, 40),
        "piece.lucci.cut": ({"cut1": 1.0, "cut2": 1.0}, 0.9, 32),
        "piece.lucci.meet": ({"meet": 1.0}, 1.0, 64),
        "piece.lucci.vanish": ({"vanish1": 1.0, "vanish2": 1.0}, 0.9, 32),
        "piece.lucci.stomp": ({"stomp1": 1.0, "stomp2": 1.0}, 1.0, 48),
        "piece.lucci.king": ({"king": 1.0}, 1.0, 80),
        "piece.lucci.guard": ({"guard1": 1.0, "guard2": 1.0}, 0.9, 32),
        "piece.lucci.burst": ({"burst": 1.0}, 1.0, 64),
        "piece.lucci.doom": ({"doom": 1.0}, 1.0, 96),
        "piece.lucci.growl": ({"growl1": 1.0, "growl2": 1.0}, 0.9, 40),
        "piece.lucci.roar": ({"roar": 1.0}, 1.0, 96),
        "piece.lucci.back": ({"back": 1.0}, 0.8, 32),
    }),
    "ushi": ({
        # the fists, the finger and the hooves: through the air, into a body
        "finger1": (MOVE, 0, 0.15, [layer("lucci/finger_1", 0.0, 0.4, speed=0.94), layer("nose_1", 0.0, 0.3, -8.0, speed=1.5)]),
        "finger2": (MOVE, 0, 0.15, [layer("lucci/finger_1", 0.0, 0.4, speed=1.06), layer("nose_1", 0.0, 0.3, -9.0, speed=1.7)]),
        "swing1": (SMALL, 0, 0.2, [layer("neck_1", 0.1, 0.9, low=-7.0, speed=1.7), layer("mochi/whirl_1", 0.14, 0.6, -5.0, low=-6.0, speed=1.35)]),
        "swing2": (SMALL, 0, 0.2, [layer("neck_1", 0.1, 0.9, low=-7.0, speed=1.9), layer("ryu/tail_1", 0.0, 0.6, -5.0, low=-9.0, speed=1.8)]),
        "hit1": (MOVE, 0, 0.2, [layer("jiki/slam_1", 0.0, 0.5, low=-5.0, speed=1.3), layer("lucci/finger_1", 0.0, 0.25, -3.0, speed=0.9)]),
        "hit2": (MOVE, 0, 0.2, [layer("tori/talon_1", 0.0, 0.5, low=-4.0, speed=1.2), layer("lucci/finger_1", 0.0, 0.25, -3.0, speed=0.82)]),
        "heavy1": (MOVE, 0, 0.35, [layer("heel_1", 0.0, 0.7, low=-6.0, speed=1.35), layer("nose_1", 0.0, 0.5, -3.0, speed=0.85), layer("jiki/slam_1", 0.0, 0.5, -6.0)]),
        "heavy2": (MOVE, 0, 0.35, [layer("heel_1", 0.0, 0.7, low=-6.0, speed=1.22), layer("nose_1", 0.0, 0.5, -4.0, speed=0.95), layer("tori/talon_1", 0.0, 0.5, -6.0)]),
        # a blade of air off the leg, through a body; the great one opening in flight
        "blade1": (MOVE, 0, 0.35, [layer("lucci/blade_1", 0.42, 1.3, -3.0, fin=0.02, fout=0.4, below=9000.0), layer("suna/slash_1", 0.16, 0.95, -2.0, speed=1.08)]),
        "blade2": (MOVE, 0, 0.35, [layer("lucci/blade_1", 0.42, 1.3, -3.0, fin=0.02, fout=0.4, below=8000.0, speed=0.92), layer("suna/slash_1", 0.16, 0.95, -2.0, speed=0.96)]),
        "cut1": (SMALL, 0, 0.15, [layer("jiki/slice_1", 0.08, 0.36, 1.0, below=9000.0, speed=0.95), layer("lucci/finger_1", 0.0, 0.25, -4.0)]),
        "cut2": (SMALL, 0, 0.15, [layer("ito/slice_1", 0.08, 0.42, below=9000.0, speed=0.92), layer("lucci/finger_1", 0.0, 0.25, -4.0, speed=1.1)]),
        "open": (MOVE, 0, 0.6, [layer("suna/slash_1", 0.16, 1.0, speed=0.72), layer("lucci/blade_1", 0.4, 1.5, -3.0, 0.02, fin=0.02, fout=0.5, below=7000.0, speed=0.75), layer("tori/rush_1", 0.0, 0.9, -6.0, below=5000.0)]),
        "soru1": (SMALL, 0, 0.15, [layer("lucci/vanish_1", 0.02, 0.5, speed=0.95), layer("lucci/finger_1", 0.0, 0.2, -7.0, speed=1.3)]),
        "soru2": (SMALL, 0, 0.15, [layer("lucci/vanish_1", 0.06, 0.5, speed=1.08), layer("ito/whip_1", 0.0, 0.25, -9.0)]),
        # the square nose fired; the neck drawn in for the cannon, and the cannon
        "nose1": (MOVE, 0, 0.3, [layer("nose_1", 0.0, 0.8, low=-2.0), layer("snort_1", 0.0, 0.7, -7.0, 0.02, speed=1.15)]),
        "nose2": (MOVE, 0, 0.3, [layer("nose_1", 0.0, 0.8, low=-2.0, speed=0.92), layer("snort_1", 0.0, 0.7, -7.0, 0.02, speed=1.05)]),
        "draw": (MOVE, 0, 0.3, [layer("draw_1", 0.0, 1.45, fin=0.05, fout=0.25), layer("snort_1", 0.0, 1.0, -9.0, 0.1, speed=0.7)]),
        "cannon": (BLAST, 0, 1.0, [layer("cannon_1", 0.0, 2.4, low=-5.0), layer("nose_1", 0.0, 0.8, -4.0, speed=0.75), layer("draw_1", 0.9, 1.45, -9.0, 0.02, speed=1.6)]),
        # the neck through the air; the heel on the ground
        "neck1": (MOVE, 0, 0.4, [layer("neck_1", 0.0, 1.4, low=-4.0), layer("tori/wing_1", 0.02, 0.8, -8.0, 0.1, speed=0.8)]),
        "neck2": (MOVE, 0, 0.4, [layer("neck_1", 0.0, 1.4, low=-4.0, speed=0.9), layer("ryu/tail_1", 0.0, 0.8, -8.0, 0.1, low=-9.0, speed=1.2)]),
        "heel1": (BLAST, 0, 0.8, [layer("heel_1", 0.0, 1.9, low=-4.0), layer("owner:explosion", 0.02, 2.2, -5.0), layer("gura/shatter_2", 0.0, 0.9, -9.0, 0.04)]),
        "heel2": (BLAST, 0, 0.8, [layer("heel_1", 0.0, 1.9, low=-4.0, speed=0.9), layer("owner:explosion", 0.02, 2.2, -5.0, speed=0.94), layer("gura/shatter_3", 0.0, 0.9, -9.0, 0.03)]),
        # the change, and back
        "grow": (BLAST, 0, 0.6, [layer("grow_1", 0.0, 1.75, low=-3.0), layer("snort_1", 0.0, 1.1, -3.0, 0.5, speed=0.72), layer("draw_1", 0.4, 1.4, -10.0, speed=1.3)]),
        "shrink": (MOVE, 0, 0.3, [layer("lucci/vanish_1", 0.02, 0.5, speed=0.65), layer("draw_1", 0.6, 1.45, -7.0, speed=1.7), layer("neck_1", 0.1, 1.0, -8.0, low=-6.0, speed=1.5)]),
    }, {
        "piece.ushi.finger": ({"finger1": 1.0, "finger2": 1.0}, 0.9, 32),
        "piece.ushi.swing": ({"swing1": 1.0, "swing2": 1.0}, 0.8, 24),
        "piece.ushi.hit": ({"hit1": 1.0, "hit2": 1.0}, 0.9, 32),
        "piece.ushi.heavy": ({"heavy1": 1.0, "heavy2": 1.0}, 1.0, 40),
        "piece.ushi.blade": ({"blade1": 1.0, "blade2": 1.0}, 1.0, 40),
        "piece.ushi.cut": ({"cut1": 1.0, "cut2": 1.0}, 0.9, 32),
        "piece.ushi.open": ({"open": 1.0}, 1.0, 48),
        "piece.ushi.soru": ({"soru1": 1.0, "soru2": 1.0}, 0.9, 32),
        "piece.ushi.nose": ({"nose1": 1.0, "nose2": 1.0}, 1.0, 40),
        "piece.ushi.draw": ({"draw": 1.0}, 0.9, 32),
        "piece.ushi.cannon": ({"cannon": 1.0}, 1.0, 80),
        "piece.ushi.neck": ({"neck1": 1.0, "neck2": 1.0}, 0.9, 40),
        "piece.ushi.heel": ({"heel1": 1.0, "heel2": 1.0}, 1.0, 64),
        "piece.ushi.grow": ({"grow": 1.0}, 1.0, 48),
        "piece.ushi.shrink": ({"shrink": 1.0}, 0.8, 32),
    }),
    "supa": ({
        # finger blades raked through the air; an arm blade's cut let go, and a great one
        "claw1": (SMALL, 0, 0.12, [layer("claw_1", 0.07, 0.48, below=10000.0), layer("ryu/claw_1", 0.0, 0.4, -8.0, low=-6.0)]),
        "claw2": (SMALL, 0, 0.12, [layer("claw_1", 0.07, 0.48, below=10000.0, speed=1.1), layer("ito/whip_1", 0.0, 0.35, -8.0)]),
        "claw3": (SMALL, 0, 0.12, [layer("claw_1", 0.07, 0.48, below=9000.0, speed=0.88), layer("lucci/claw_1", 0.0, 0.4, -9.0)]),
        "slash1": (MOVE, 0, 0.3, [layer("great_1", 0.0, 0.45, low=-5.0, speed=1.3, fout=0.2), layer("suna/slash_1", 0.16, 0.95, -3.0, speed=1.15), layer("claw_1", 0.0, 0.4, -9.0, speed=0.8, below=9000.0)]),
        "slash2": (MOVE, 0, 0.3, [layer("great_1", 0.0, 0.45, low=-5.0, speed=1.16, fout=0.2), layer("lucci/blade_1", 0.42, 1.2, -4.0, fin=0.02, fout=0.4, below=8000.0), layer("claw_1", 0.0, 0.4, -9.0, speed=0.9, below=9000.0)]),
        "great1": (MOVE, 0, 0.5, [layer("great_1", 0.0, 0.6, speed=0.86, fout=0.25), layer("lucci/blade_1", 0.42, 1.5, -3.0, 0.02, fin=0.02, fout=0.5, below=7000.0, speed=0.82), layer("draw_1", 0.05, 0.4, -9.0)]),
        # blades out of the body; the whole of it turning to steel
        "draw1": (SMALL, 0, 0.15, [layer("draw_1", 0.04, 0.42, below=10000.0, fout=0.12), layer("claw_1", 0.0, 0.35, -12.0, speed=0.75)]),
        "steel1": (MOVE, 0, 0.3, [layer("draw_1", 0.04, 0.45, speed=0.62, fout=0.15), layer("draw_1", 0.04, 0.42, -4.0, 0.16, speed=0.8, fout=0.15), layer("jiki/clank_1", 0.0, 0.4, -5.0, 0.42, speed=0.8, below=6000.0)]),
        # a blade into a body; a blow glancing off steel; a cut spent on a wall; the mark on a body bursting
        "cut1": (SMALL, 0, 0.15, [layer("cut_1", 0.17, 0.44, below=9500.0), layer("lucci/finger_1", 0.0, 0.25, -5.0)]),
        "cut2": (SMALL, 0, 0.15, [layer("cut_1", 0.17, 0.44, below=9500.0, speed=1.12), layer("jiki/slice_1", 0.08, 0.36, -4.0)]),
        "cut3": (SMALL, 0, 0.15, [layer("cut_1", 0.17, 0.44, below=9500.0, speed=0.9), layer("tori/talon_1", 0.0, 0.4, -6.0, low=-6.0)]),
        "glance1": (SMALL, 0, 0.1, [layer("cut_1", 0.2, 0.42, speed=1.25), layer("clang_1", 0.0, 0.12, -5.0, fout=0.09, below=7500.0), layer("jiki/clank_1", 0.0, 0.25, -5.0, speed=1.2, below=7000.0)]),
        "glance2": (SMALL, 0, 0.1, [layer("cut_1", 0.2, 0.42, speed=1.25), layer("clang_1", 0.0, 0.12, -5.0, fout=0.09, below=7500.0, speed=0.9), layer("jiki/clank_1", 0.0, 0.25, -5.0, speed=1.05, below=7000.0)]),
        "clang1": (MOVE, 0, 0.2, [layer("jiki/slam_1", 0.0, 0.5), layer("clang_1", 0.0, 0.14, -6.0, speed=0.76, fout=0.1, below=7000.0), layer("cut_1", 0.17, 0.44, -6.0)]),
        "mark1": (MOVE, 0, 0.4, [layer("cut_1", 0.17, 0.44), layer("blast_1", 0.0, 0.8, -3.0, 0.03, low=-5.0, speed=1.35)]),
        # the X sawing where it hangs; the drill (a loop) and its last thrust; the skates and the whirl (loops)
        "saw1": (MOVE, 0, 0.12, [layer("whirl_1", 0.0, 2.2, speed=1.75, fin=0.03), layer("drill_1", 0.0, 1.3, -7.0, below=6000.0, speed=1.1, fin=0.05), layer("claw_1", 0.0, 0.4, -7.0)]),
        "drill1": (LOOP, 0.3, 0, [layer("drill_1", below=6500.0, low=-3.0)]),
        "thrust1": (BLAST, 0, 0.7, [layer("blast_1", 0.0, 1.5, low=-3.0, speed=1.1), layer("great_1", 0.0, 0.5, -3.0, fout=0.2), layer("lucci/king_1", 0.0, 1.2, -7.0, low=-6.0)]),
        "skate1": (LOOP, 0.3, 0, [layer("skate_1")]),
        "spin1": (LOOP, 0.25, 0, [layer("whirl_1", speed=0.95)]),
        # blades thrown out on every side; the one cut in passing, and the flower of cuts opening
        "blast1": (BLAST, 0, 0.8, [layer("blast_1", 0.0, 1.75), layer("gust/blast_1", 0.0, 1.2, -7.0, low=-5.0), layer("draw_1", 0.04, 0.45, -7.0, 0.04, speed=1.2)]),
        "pass1": (MOVE, 0, 0.35, [layer("great_1", 0.0, 0.5, speed=1.05, fout=0.2), layer("suna/slash_1", 0.16, 1.0, -3.0, speed=1.3), layer("draw_1", 0.04, 0.42, -7.0, speed=1.3)]),
        "bloom1": (BLAST, 0, 0.8, [layer("cut_1", 0.17, 0.44, speed=1.15), layer("cut_1", 0.17, 0.44, -1.0, 0.07, speed=0.95), layer("claw_1", 0.0, 0.45, -3.0, 0.1), layer("blast_1", 0.0, 1.6, -1.0, 0.12, low=-3.0, speed=1.08)]),
    }, {
        "piece.supa.claw": ({"claw1": 1.0, "claw2": 1.0, "claw3": 1.0}, 0.8, 24),
        "piece.supa.slash": ({"slash1": 1.0, "slash2": 1.0}, 0.9, 32),
        "piece.supa.great": ({"great1": 1.0}, 1.0, 40),
        "piece.supa.draw": ({"draw1": 1.0}, 0.8, 24),
        "piece.supa.cut": ({"cut1": 1.0, "cut2": 1.0, "cut3": 1.0}, 0.9, 32),
        "piece.supa.glance": ({"glance1": 1.0, "glance2": 1.0}, 0.8, 32),
        "piece.supa.clang": ({"clang1": 1.0}, 0.9, 32),
        "piece.supa.mark": ({"mark1": 1.0}, 0.9, 40),
        "piece.supa.saw": ({"saw1": 1.0}, 0.9, 40),
        "piece.supa.drill": ({"drill1": 1.0}, 0.9, 40),
        "piece.supa.thrust": ({"thrust1": 1.0}, 1.0, 64),
        "piece.supa.skate": ({"skate1": 1.0}, 0.8, 32),
        "piece.supa.steel": ({"steel1": 1.0}, 0.9, 32),
        "piece.supa.blast": ({"blast1": 1.0}, 1.0, 64),
        "piece.supa.pass": ({"pass1": 1.0}, 1.0, 40),
        "piece.supa.bloom": ({"bloom1": 1.0}, 1.0, 64),
        "piece.supa.spin": ({"spin1": 1.0}, 0.9, 40),
    }),
    "uo": ({
        # the azure dragon's voice: the roar, the snarl it lunges with; its body through the air
        "roar1": (BLAST, 0, 1.0, [layer("roar_1", 0.05, 2.7, low=-3.0), layer("ryu/bellow_1", 0.1, 2.6, -11.0, 0.1, low=-8.0, speed=0.8)]),
        "roar2": (BLAST, 0, 1.0, [layer("roar_1", 0.05, 2.7, low=-3.0, speed=0.9), layer("snarl_1", 0.0, 0.9, -8.0, 0.2, speed=0.7)]),
        "whoosh1": (MOVE, 0, 0.4, [layer("tori/wing_1", 0.02, 0.9, low=-2.0, speed=0.75), layer("tori/rush_1", 0.0, 0.95, -4.0, speed=0.6, below=5000.0)]),
        "whoosh2": (MOVE, 0, 0.4, [layer("tori/wing_1", 0.02, 0.9, low=-2.0, speed=0.66), layer("tori/rush_1", 0.0, 0.95, -5.0, 0.05, speed=0.7, below=5000.0)]),
        "gust": (MOVE, 0, 0.9, [layer("tori/tornado_1", 0.2, 2.6, low=-4.0, speed=0.85, below=4000.0, fin=0.4, fout=1.0), layer("tori/wing_1", 0.02, 0.9, -7.0, 0.2, speed=0.6)]),
        # the change: the whirlwind it breaks out of, over the explosion; the wind it goes back into
        "form": (BLAST, 0, 1.4, [layer("owner:explosion", 0.0, 3.6, 0.0, speed=0.85), layer("tori/tornado_1", 0.0, 2.8, -5.0, low=-4.0, fin=0.1, fout=1.2), layer("snarl_1", 0.0, 0.9, -7.0, 0.25, speed=0.6)]),
        "unform": (MOVE, 0, 0.6, [layer("tori/vortex_1", 0.0, 2.0, low=-3.0, speed=0.9, below=5000.0), layer("roar_1", 1.2, 2.2, -9.0, speed=0.8, fin=0.2)]),
        # Air Pressure off the palm, and where it bursts
        "air1": (MOVE, 0, 0.25, [layer("air_1", 0.0, 0.5, low=-7.0), layer("tori/rush_1", 0.0, 0.6, -7.0, speed=1.3, below=6000.0)]),
        "air2": (MOVE, 0, 0.25, [layer("air_1", 0.0, 0.5, low=-7.0, speed=1.1), layer("mochi/whirl_1", 0.1, 0.6, -6.0, low=-6.0, speed=1.2)]),
        "air_hit1": (BLAST, 0, 0.45, [layer("air_1", 0.0, 0.5, low=-5.0, speed=0.8), layer("burst_1", 0.0, 0.8, -5.0, below=3600.0), layer("suna/burst_1", 0.4, 1.5, -10.0, 0.02, below=5000.0)]),
        "air_hit2": (BLAST, 0, 0.45, [layer("air_1", 0.0, 0.5, low=-5.0, speed=0.9), layer("burst_1", 0.0, 0.8, -5.0, below=3200.0, speed=0.88), layer("tori/wing_1", 0.02, 0.8, -8.0)]),
        # Wind Force: the tornado's howl
        "tornado": (BLAST, 0, 0.9, [layer("tori/tornado_1", 0.0, 2.9, low=-3.0, fin=0.25, fout=0.7), layer("tori/tornado_1", 0.3, 2.9, 0.0, 2.0, low=-3.0, speed=0.9, fin=0.6, fout=0.9), layer("tori/vortex_1", 0.0, 2.0, -8.0, speed=0.7, below=4000.0)]),
        # the breath: caught, and held
        "flame_start": (BLAST, 0, 0.4, [layer("flame_1", 0.0, 1.9, fout=0.5), layer("mera/blast_1", 0.24, 1.2, -5.0, low=-3.0)]),
        "flame_loop": (BLAST, 0, 0.4, [layer("flame_1", 0.25, 3.05, fin=0.2, fout=0.4)]),
        # Blast Breath: the ball gathering in the jaws, held there; the beam of fire
        "gather": (MOVE, 0, 0.6, [layer("hold_1", 0.0, 3.0, -7.0, 0.0, low=-5.0, speed=0.7, fin=1.4, fout=1.0), layer("hold_1", 0.0, 3.0, -4.0, 3.2, low=-5.0, speed=0.84, fin=1.0, fout=1.0),
            layer("hold_1", 0.0, 3.0, -2.0, 5.6, low=-5.0, speed=1.0, fin=0.9, fout=0.6), layer("flame_1", 0.2, 3.0, -9.0, 0.3, speed=0.6, fin=1.5, fout=1.0, below=3000.0),
            layer("flame_1", 0.2, 3.0, -7.0, 4.2, speed=0.68, fin=1.0, fout=0.6, below=4000.0), layer("tori/gather_1", 0.0, 2.0, -8.0, 0.2, speed=0.6)]),
        "charge_hold": (MOVE, 0.4, 0, [layer("hold_1", low=-5.0)]),
        "torrent1": (BLAST, 0, 0.9, [layer("mera/blast_1", 0.24, 1.8, -1.0, low=-3.0, speed=0.85), layer("flame_1", 0.0, 3.2, 0.0, 0.05, speed=0.88, fout=0.8), layer("roar_1", 0.3, 2.2, -9.0, 0.1, speed=0.8)]),
        "torrent2": (BLAST, 0, 0.9, [layer("mera/blast_2", 0.0, 1.6, -1.0, low=-3.0, speed=0.85), layer("flame_1", 0.0, 3.2, 0.0, 0.05, speed=0.95, fout=0.8), layer("hold_1", 0.0, 2.8, -8.0, 0.0, low=-4.0, fout=0.8)]),
        # Dragon Embers: thrown up out of the mouth; one of them landing
        "fireball1": (MOVE, 0, 0.4, [layer("mera/scatter_1", 0.0, 1.2, low=-3.0), layer("snarl_1", 0.0, 0.7, -6.0, speed=0.85)]),
        "fireball2": (MOVE, 0, 0.4, [layer("flame_1", 0.0, 0.9, low=-3.0, speed=1.15, fout=0.3), layer("mera/scatter_1", 0.0, 1.0, -3.0, speed=0.9)]),
        "ember1": (BLAST, 0, 0.6, [layer("mera/blast_1", 0.24, 1.6, low=-3.0), layer("owner:explosion", 0.0, 1.6, -5.0, speed=1.2)]),
        "ember2": (BLAST, 0, 0.6, [layer("mera/blast_2", 0.0, 1.5, low=-3.0), layer("owner:explosion", 0.0, 1.6, -5.0, speed=1.3)]),
        # fire blowing up; the bomb
        "explode1": (BLAST, 0, 1.2, [layer("owner:explosion", 0.0, 3.4), layer("mera/blast_1", 0.24, 2.0, -5.0, speed=0.85)]),
        "explode2": (BLAST, 0, 1.2, [layer("owner:explosion", 0.0, 3.4, speed=0.9), layer("mera/blast_2", 0.0, 1.8, -5.0, speed=0.9)]),
        "bomb": (BLAST, 0, 2.2, [layer("owner:explosion", 0.0, 4.6, speed=0.72), layer("mera/nova_1", 0.0, 3.6, -3.0, 0.02, low=-3.0, speed=0.8), layer("owner:quake_tail", 0.0, 3.2, -6.0, 0.5, fin=0.2, fout=1.0),
            layer("flame_1", 0.2, 3.2, -12.0, 0.6, speed=0.6, fin=0.4, fout=1.6, below=3000.0)]),
        # the Gigantic Bite: the lunge, the jaws shut, somebody ground between them
        "lunge": (MOVE, 0, 0.4, [layer("snarl_1", 0.0, 1.0, speed=0.82), layer("tori/rush_1", 0.0, 0.95, -4.0, speed=0.8, below=5000.0)]),
        "bite1": (BLAST, 0, 0.4, [layer("ryu/snap_1", 0.0, 0.5, speed=0.55), layer("ryu/crunch_1", 0.0, 0.8, -1.0, low=-3.0, speed=0.72), layer("air_1", 0.0, 0.5, -5.0, 0.02, low=-6.0)]),
        "bite2": (BLAST, 0, 0.4, [layer("ryu/snap_1", 0.0, 0.5, speed=0.5), layer("ryu/crunch_1", 0.0, 0.8, -1.0, low=-3.0, speed=0.66), layer("snarl_1", 0.3, 0.8, -9.0, 0.1, speed=0.7)]),
        "grind1": (SMALL, 0, 0.2, [layer("ryu/crunch_1", 0.0, 0.6, low=-3.0, speed=0.85), layer("ryu/growl_1", 0.3, 0.9, -7.0, speed=0.75)]),
        "grind2": (SMALL, 0, 0.2, [layer("ryu/crunch_1", 0.1, 0.7, low=-3.0, speed=0.75), layer("ryu/growl_1", 0.7, 1.3, -7.0, speed=0.7)]),
    }, {
        "piece.uo.roar": ({"roar1": 1.0, "roar2": 1.0}, 1.0, 48),
        "piece.uo.form": ({"form": 1.0}, 1.0, 48),
        "piece.uo.whoosh": ({"whoosh1": 1.0, "whoosh2": 1.0}, 0.9, 32),
        "piece.uo.unform": ({"unform": 1.0}, 0.9, 32),
        "piece.uo.gust": ({"gust": 1.0}, 0.7, 24),
        "piece.uo.air": ({"air1": 1.0, "air2": 1.0}, 0.9, 32),
        "piece.uo.air_hit": ({"air_hit1": 1.0, "air_hit2": 1.0}, 1.0, 32),
        "piece.uo.tornado": ({"tornado": 1.0}, 0.9, 32),
        "piece.uo.flame_start": ({"flame_start": 1.0}, 1.0, 40),
        "piece.uo.flame_loop": ({"flame_loop": 1.0}, 0.9, 40),
        "piece.uo.gather": ({"gather": 1.0}, 0.9, 40),
        "piece.uo.charge_hold": ({"charge_hold": 1.0}, 0.9, 40),
        "piece.uo.torrent": ({"torrent1": 1.0, "torrent2": 1.0}, 1.0, 48),
        "piece.uo.fireball": ({"fireball1": 1.0, "fireball2": 1.0}, 1.0, 32),
        "piece.uo.ember_hit": ({"ember1": 1.0, "ember2": 1.0}, 0.9, 40),
        "piece.uo.explode": ({"explode1": 1.0, "explode2": 1.0}, 1.0, 64),
        "piece.uo.bomb": ({"bomb": 1.0}, 1.0, 80),
        "piece.uo.lunge": ({"lunge": 1.0}, 0.9, 40),
        "piece.uo.bite": ({"bite1": 1.0, "bite2": 1.0}, 1.0, 40),
        "piece.uo.grind": ({"grind1": 1.0, "grind2": 1.0}, 0.9, 32),
    }),
    "tori": ({
        # fire caught; a small shot of it; the vortex let go; a blast along it; a blow's burst
        "catch": (MOVE, 0, 0.3, [layer("mend_1", 0.04, 0.9, speed=1.2), layer("shot_1", 0.0, 0.5, -3.0, 0.02, speed=0.85)]),
        "shot1": (SMALL, 0, 0.15, [layer("shot_1", 0.0, 0.45, speed=1.1)]),
        "shot2": (SMALL, 0, 0.15, [layer("shot_1", 0.0, 0.45, speed=1.28), layer("rush_1", 0.1, 0.5, -8.0, speed=1.4)]),
        "vortex": (BLAST, 0, 0.7, [layer("vortex_1", 0.0, 2.3), layer("rush_1", 0.0, 0.9, -5.0, speed=0.75)]),
        "burst1": (BLAST, 0, 0.5, [layer("mera/blast_2", 0.0, 1.4, low=-3.0), layer("shot_1", 0.0, 0.5, -2.0, speed=0.8)]),
        "burst2": (BLAST, 0, 0.5, [layer("mera/blast_1", 0.24, 1.6), layer("shot_1", 0.0, 0.5, -2.0, speed=0.72)]),
        "hit1": (SMALL, 0, 0.2, [layer("talon_1", 0.0, 0.6, low=-4.0, speed=1.2)]),
        "hit2": (SMALL, 0, 0.2, [layer("talon_1", 0.0, 0.6, low=-4.0, speed=1.35), layer("shot_1", 0.0, 0.4, -5.0)]),
        # the wings: one beat of them; the dash; the tornado's roar
        "wing1": (MOVE, 0, 0.3, [layer("wing_1", 0.02, 0.9, low=-2.0), layer("rush_1", 0.0, 0.7, -8.0, speed=0.8)]),
        "wing2": (MOVE, 0, 0.3, [layer("wing_1", 0.02, 0.9, low=-2.0, speed=0.9), layer("rush_1", 0.0, 0.7, -9.0, speed=0.7)]),
        "rush1": (MOVE, 0, 0.3, [layer("rush_1", 0.0, 0.95), layer("wing_1", 0.02, 0.7, -4.0)]),
        "rush2": (MOVE, 0, 0.3, [layer("rush_1", 0.0, 0.95, speed=0.9), layer("vortex_1", 0.2, 1.0, -8.0, speed=1.3)]),
        "tornado": (LOOP, 0.5, 0, [layer("tornado_1", low=-3.0)]),
        # the talon's blow: its thud, the flames bursting off it, the blast behind it
        "talon": (BLAST, 0, 0.8, [layer("talon_1", 0.0, 1.1), layer("owner:explosion", 0.1, 2.0, -5.0, 0.02), layer("mera/blast_2", 0.0, 1.6, -5.0, 0.02)]),
        # Morning Sun: burning in the beak, let go, bursting; the phoenix's own cry as it rises out of it; flames that mend
        "ball": (LOOP, 0.5, 0, [layer("mera/sun_1", low=-4.0), layer("tornado_1", 0.0, None, -11.0, speed=0.8)]),
        "sun": (BLAST, 0, 0.5, [layer("rush_1", 0.0, 0.95, speed=0.7), layer("gather_1", 0.8, 2.0, -3.0), layer("shot_1", 0.0, 0.5, -3.0, speed=0.6)]),
        "boom1": (BLAST, 0, 1.6, [layer("owner:explosion", 0.06, 4.2, -1.0), layer("mera/nova_1", 0.0, 3.6, -2.0, low=-4.0), layer("vortex_1", 0.0, 2.2, -8.0, 0.25, speed=0.8)]),
        "boom2": (BLAST, 0, 1.6, [layer("owner:explosion", 0.06, 4.2, -1.0, speed=1.06), layer("mera/blast_1", 0.24, 2.2, -2.0, speed=0.8), layer("vortex_1", 0.0, 2.2, -8.0, 0.3, speed=0.72)]),
        "cry": (MOVE, 0, 0.4, [layer("cry_1", 0.0, 1.4, below=5200.0, fin=0.03, speed=0.86)]),
        "mend": (SMALL, 0, 0.3, [layer("mend_1", 0.0, 0.95)]),
    }, {
        "piece.tori.catch": ({"catch": 1.0}, 1.0, 32),
        "piece.tori.shot": ({"shot1": 1.0, "shot2": 1.0}, 0.9, 24),
        "piece.tori.vortex": ({"vortex": 1.0}, 1.0, 40),
        "piece.tori.burst": ({"burst1": 1.0, "burst2": 1.0}, 1.0, 48),
        "piece.tori.hit": ({"hit1": 1.0, "hit2": 1.0}, 0.9, 24),
        "piece.tori.wing": ({"wing1": 1.0, "wing2": 1.0}, 1.0, 40),
        "piece.tori.rush": ({"rush1": 1.0, "rush2": 1.0}, 1.0, 40),
        "piece.tori.tornado": ({"tornado": 1.0}, 0.9, 48),
        "piece.tori.talon": ({"talon": 1.0}, 1.0, 64),
        "piece.tori.ball": ({"ball": 1.0}, 0.8, 40),
        "piece.tori.sun": ({"sun": 1.0}, 1.0, 56),
        "piece.tori.boom": ({"boom1": 1.0, "boom2": 1.0}, 1.0, 96),
        "piece.tori.cry": ({"cry": 1.0}, 0.8, 72),
        "piece.tori.mend": ({"mend": 1.0}, 0.7, 24),
    }),
    "jiki": ({
        "saw1": (MOVE, 0, 0.25, [layer("saw_1", 0.0, 0.8, low=-4.0), layer("clank_1", 0.0, 0.25, -7.0, speed=1.3)]),
        "saw2": (MOVE, 0, 0.25, [layer("saw_1", 0.05, 0.85, low=-4.0, speed=0.9), layer("scrap_1", 0.1, 0.35, -8.0)]),
        "bite": (MOVE, 0, 0.2, [layer("grind_1", 0.0, 0.72, low=-3.0), layer("clank_1", 0.0, 0.25, -4.0)]),
        "cut1": (MOVE, 0, 0.2, [layer("owner:blade_hit", 0.04, 0.55), layer("slice_1", 0.0, 0.34, -3.0), layer("saw_1", 0.1, 0.4, -9.0, speed=1.2)]),
        "cut2": (MOVE, 0, 0.2, [layer("owner:blade_hit", 0.04, 0.55, speed=0.92), layer("slice_1", 0.0, 0.34, -3.0, speed=0.86), layer("saw_1", 0.2, 0.5, -9.0)]),
        "call": (MOVE, 0, 0.3, [layer("owner:punk_charge", 0.0, 0.9, speed=1.25, fout=0.3), layer("scrap_1", 0.0, 0.5, -5.0, 0.1), layer("clank_1", 0.0, 0.3, -5.0)]),
        "throw": (MOVE, 0, 0.25, [layer("saw_1", 0.1, 0.6, -2.0, speed=0.55, below=5000.0), layer("scrap_1", 0.0, 0.5, -3.0)]),
        "field": (BLAST, 0, 0.5, [layer("crash_1", 0.0, 1.2), layer("owner:punk_charge", 0.0, 1.1, -7.0, 0.14, fin=0.1, fout=0.4)]),
        "pulse1": (MOVE, 0, 0.2, [layer("zap_1", 0.0, 0.45), layer("slam_1", 0.0, 0.3, -7.0, speed=1.4)]),
        "pulse2": (MOVE, 0, 0.2, [layer("zap_1", 0.06, 0.5, speed=1.12), layer("slam_1", 0.0, 0.3, -7.0, speed=1.55)]),
        "crush": (MOVE, 0, 0.12, [layer("owner:punk_charge", 0.4, 1.3, speed=1.7), layer("scrap_1", 0.0, 0.5, -2.0, 0.05, speed=1.15)]),
        "blast": (BLAST, 0, 0.9, [layer("owner:explosion", 0.0, 2.3, speed=1.1), layer("crash_1", 0.0, 1.3, -3.0, speed=0.85), layer("zap_1", 0.0, 0.6, -7.0, speed=0.8)]),
        "fist": (BLAST, 0, 0.35, [layer("rocket_1", 0.0, 0.8), layer("clank_1", 0.0, 0.3, -4.0, speed=0.85)]),
        "slam": (BLAST, 0, 0.3, [layer("slam_1", 0.0, 0.7), layer("owner:punch_hit", 0.0, 0.4, -3.0), layer("crash_1", 0.0, 0.45, -8.0, speed=1.2)]),
        "join1": (MOVE, 0, 0.2, [layer("scrap_1", 0.1, 0.5, -3.0), layer("clank_1", 0.0, 0.4, 0.0, 0.2)]),
        "join2": (MOVE, 0, 0.2, [layer("scrap_1", 0.15, 0.5, -3.0, speed=1.12), layer("clank_1", 0.0, 0.4, 0.0, 0.16, speed=1.1)]),
        "return": (MOVE, 0, 0.2, [layer("clank_1", 0.0, 0.35, speed=1.35), layer("zap_1", 0.0, 0.3, -5.0, speed=1.3)]),
        "boots": (MOVE, 0, 0.35, [layer("rocket_1", 0.0, 0.8, speed=0.9), layer("jets_1", 0.0, 0.9, -8.0)]),
        "jets": (LOOP, 0.4, 0, [layer("jets_1", low=-3.0, below=5000.0)]),
        "quake": (BLAST, 0, 0.9, [layer("owner:quake_tail", 0.0, 2.2), layer("owner:quake_crack", 0.05, 0.55, -3.0), layer("crash_1", 0.0, 1.2, -7.0, speed=0.6)]),
    }, {
        "piece.jiki.saw": ({"saw1": 1.0, "saw2": 1.0}, 1.0, 24),
        "piece.jiki.bite": ({"bite": 1.0}, 1.0, 24),
        "piece.jiki.cut": ({"cut1": 1.0, "cut2": 1.0}, 1.0, 24),
        "piece.jiki.call": ({"call": 1.0}, 1.0, 24),
        "piece.jiki.throw": ({"throw": 1.0}, 1.0, 24),
        "piece.jiki.field": ({"field": 1.0}, 1.0, 40),
        "piece.jiki.pulse": ({"pulse1": 1.0, "pulse2": 1.0}, 1.0, 24),
        "piece.jiki.crush": ({"crush": 1.0}, 1.0, 32),
        "piece.jiki.blast": ({"blast": 1.0}, 1.0, 64),
        "piece.jiki.fist": ({"fist": 1.0}, 1.0, 32),
        "piece.jiki.slam": ({"slam": 1.0}, 1.0, 32),
        "piece.jiki.join": ({"join1": 1.0, "join2": 1.0}, 1.0, 24),
        "piece.jiki.return": ({"return": 1.0}, 1.0, 24),
        "piece.jiki.boots": ({"boots": 1.0}, 1.0, 24),
        "piece.jiki.jets": ({"jets": 1.0}, 1.0, 24),
        "piece.jiki.quake": ({"quake": 1.0}, 0.3, 64),
    }),
    # dough: slapped, squeezed, drawn out, swollen, thrown down by the ton, and set on fire
    "mochi": ({
        "stretch1": (MOVE, 0, 0.2, [layer("stretch_1", 0.0, 0.5), layer("whirl_1", 0.16, 0.6, -5.0, speed=1.5), layer("squish_1", 0.3, 0.6, -9.0, 0.04)]),
        "stretch2": (MOVE, 0, 0.2, [layer("stretch_1", 0.0, 0.5, speed=0.88), layer("whirl_1", 0.16, 0.6, -5.0, speed=1.35), layer("squish_1", 0.4, 0.7, -9.0, 0.04)]),
        "slap1": (MOVE, 0, 0.2, [layer("slap_1", 0.0, 0.5, low=-4.0), layer("squish_1", 0.36, 0.7, -9.0, 0.03)]),
        "slap2": (MOVE, 0, 0.2, [layer("slap_1", 0.0, 0.5, low=-4.0, speed=1.12), layer("squish_1", 0.5, 0.8, -9.0, 0.03, speed=1.1)]),
        "slap3": (MOVE, 0, 0.2, [layer("slap_1", 0.0, 0.5, low=-4.0, speed=0.9), layer("squish_1", 0.0, 0.4, -9.0, 0.03, speed=0.9)]),
        "squish1": (MOVE, 0, 0.3, [layer("squish_1", 0.0, 1.1), layer("erupt_1", 0.0, 0.7, -11.0, below=2500.0)]),
        "squish2": (MOVE, 0, 0.3, [layer("squish_1", 0.0, 1.1, speed=0.85), layer("erupt_1", 0.3, 1.1, -11.0, below=2500.0)]),
        "stomp": (MOVE, 0, 0.3, [layer("slam_1", 0.0, 0.7, low=-3.0, speed=1.35), layer("squish_1", 0.36, 0.8, -6.0, 0.05)]),
        "slam": (BLAST, 0, 0.6, [layer("slam_1", 0.0, 1.5), layer("slap_1", 0.0, 0.5, -3.0, speed=0.75), layer("squish_1", 0.3, 1.0, -8.0, 0.1, speed=0.75)]),
        "swell": (MOVE, 0, 0.3, [layer("swell_1", 0.0, 1.35), layer("squish_1", 0.0, 0.9, -12.0, 0.2, speed=0.7)]),
        "fire": (MOVE, 0, 0.35, [layer("flame_1", 0.08, 0.95), layer("stretch_1", 0.0, 0.3, -8.0)]),
        "boom1": (BLAST, 0, 0.8, [layer("blast_1", 0.0, 1.9), layer("squish_1", 0.3, 1.1, -10.0, 0.16)]),
        "boom2": (BLAST, 0, 0.8, [layer("blast_1", 0.0, 1.9, speed=1.1), layer("slam_1", 0.0, 0.7, -6.0), layer("squish_1", 0.0, 0.8, -10.0, 0.16)]),
        "crash": (BLAST, 0, 1.0, [layer("slam_1", 0.0, 1.6, speed=0.85), layer("blast_1", 0.0, 1.7, -4.0, speed=0.9), layer("squish_1", 0.3, 1.1, -10.0, 0.2, speed=0.7)]),
        "scorch": (BLAST, 0, 1.4, [layer("blast_1", 0.0, 2.2, speed=0.72), layer("slam_1", 0.0, 1.6, -3.0, speed=0.75), layer("erupt_1", 0.0, 1.5, -4.0, 0.1, speed=0.7),
                                   layer("squish_1", 0.3, 1.1, -9.0, 0.3, speed=0.65)]),
        "whirl1": (MOVE, 0, 0.3, [layer("whirl_1", 0.06, 0.9), layer("roll_1", 0.0, 0.6, -10.0)]),
        "whirl2": (MOVE, 0, 0.3, [layer("whirl_1", 0.06, 0.9, speed=0.9), layer("roll_1", 1.0, 1.6, -10.0)]),
        "erupt": (BLAST, 0, 0.5, [layer("erupt_1", 0.0, 1.5), layer("slam_1", 0.0, 0.6, -5.0), layer("squish_1", 0.3, 1.1, -7.0, 0.05, speed=0.8)]),
        "fold": (MOVE, 0, 0.35, [layer("squish_1", 0.0, 1.1, speed=0.75), layer("swell_1", 0.0, 1.35, -5.0, 0.1, speed=1.1)]),
        "awaken": (BLAST, 0, 0.7, [layer("erupt_1", 0.0, 1.5), layer("blast_1", 0.0, 1.2, -5.0), layer("swell_1", 0.3, 1.3, -8.0, 0.15), layer("squish_1", 0.3, 1.1, -7.0, 0.3, speed=0.8)]),
        "roll": (LOOP, 0.4, 0, [layer("roll_1")]),
    }, {
        "piece.mochi.stretch": ({"stretch1": 1.0, "stretch2": 1.0}, 1.0, 32),
        "piece.mochi.punch": ({"slap1": 1.0, "slap2": 1.0, "slap3": 1.0}, 1.0, 32),
        "piece.mochi.squish": ({"squish1": 1.0, "squish2": 1.0}, 1.0, 32),
        "piece.mochi.stomp": ({"stomp": 1.0}, 1.0, 32),
        "piece.mochi.slam": ({"slam": 1.0}, 1.0, 40),
        "piece.mochi.inflate": ({"swell": 1.0}, 1.0, 24),
        "piece.mochi.fire": ({"fire": 1.0}, 1.0, 40),
        "piece.mochi.boom": ({"boom1": 1.0, "boom2": 1.0}, 1.0, 64),
        "piece.mochi.crash": ({"crash": 1.0}, 1.0, 64),
        "piece.mochi.scorch": ({"scorch": 1.0}, 1.0, 96),
        "piece.mochi.whirl": ({"whirl1": 1.0, "whirl2": 1.0}, 1.0, 40),
        "piece.mochi.erupt": ({"erupt": 1.0}, 1.0, 48),
        "piece.mochi.fold": ({"fold": 1.0}, 1.0, 32),
        "piece.mochi.awaken": ({"awaken": 1.0}, 1.0, 48),
        "piece.mochi.roll": ({"roll": 1.0}, 1.0, 40),
    }),
    # strings: taut steel cutting the air, drawn tight, whipped, set on fire, a hundred snapping at once; nothing that rings
    # what the Ito Ito no Mi adds to its recordings in sounds/piece/owner (the shots, the slice, the web, the cage, the step)
    "ito": ({
        "swish1": (MOVE, 0, 0.2, [layer("whip_1", 0.0, 0.42, low=-5.0, speed=1.12), layer("owner:ito_shot_1", 0.06, 0.55, -5.0, speed=1.15)]),
        "swish2": (MOVE, 0, 0.2, [layer("whip_1", 0.0, 0.42, low=-5.0, speed=1.24), layer("owner:ito_shot_2", 0.08, 0.5, -5.0, speed=1.15)]),
        "swish3": (MOVE, 0, 0.2, [layer("whip_1", 0.0, 0.42, low=-5.0, speed=1.02), layer("owner:ito_shot_3", 0.08, 0.5, -5.0, speed=1.1)]),
        "shot1": (SMALL, 0, 0.15, [layer("owner:ito_shot_1", 0.06, 0.5), layer("shot_1", 0.0, 0.18, -3.0, 0.07), layer("whip_1", 0.0, 0.26, -6.0, 0.04, low=-6.0, speed=1.6)]),
        "shot2": (SMALL, 0, 0.15, [layer("owner:ito_shot_2", 0.06, 0.5), layer("shot_1", 0.0, 0.18, -3.0, 0.07, speed=1.1), layer("whip_1", 0.0, 0.26, -6.0, 0.04, low=-6.0, speed=1.75)]),
        "shot3": (SMALL, 0, 0.15, [layer("owner:ito_shot_3", 0.06, 0.5), layer("shot_1", 0.0, 0.18, -3.0, 0.07), layer("whip_1", 0.0, 0.26, -6.0, 0.04, low=-6.0, speed=1.5)]),
        "shot4": (SMALL, 0, 0.15, [layer("owner:ito_shot_4", 0.06, 0.5), layer("shot_1", 0.0, 0.18, -3.0, 0.07, speed=1.1), layer("whip_1", 0.0, 0.26, -6.0, 0.04, low=-6.0, speed=1.68)]),
        "slice1": (MOVE, 0, 0.2, [layer("slice_1", 0.1, 0.42, 0.0, 0.04, low=-2.0, below=8000.0), layer("owner:ito_slice", 0.12, 0.62, -2.0, speed=1.1)]),
        "slice2": (MOVE, 0, 0.2, [layer("slice_1", 0.1, 0.42, 0.0, 0.04, low=-2.0, below=8000.0, speed=1.12), layer("owner:ito_slice", 0.12, 0.62, -2.0, speed=1.23)]),
        "slice3": (MOVE, 0, 0.2, [layer("slice_1", 0.1, 0.42, 0.0, 0.04, low=-2.0, below=8000.0, speed=0.9), layer("owner:ito_slice", 0.12, 0.62, -2.0, speed=0.99)]),
        "rake": (BLAST, 0, 0.45, [layer("weave_1", 0.56, 0.86, -5.0, speed=1.1), layer("whip_1", 0.0, 0.6, 0.0, 0.23, speed=0.8), layer("slice_1", 0.0, 0.5, -1.0, 0.24, below=9000.0, speed=0.8),
                                  layer("spike_1", 0.0, 0.3, -7.0, 0.24, speed=0.8)]),
        "burn": (BLAST, 0, 0.35, [layer("burn_1", 0.16, 1.1), layer("whip_1", 0.0, 0.4, -2.0, speed=0.85)]),
        "blast": (BLAST, 0, 0.7, [layer("blast_1", 0.16, 2.0), layer("spike_1", 0.0, 0.3, -5.0, speed=0.7), layer("burst_1", 0.1, 0.7, -15.0, 0.1)]),
        "pull": (MOVE, 0, 0.35, [layer("owner:ito_ability", 0.12, 1.3, 0.0, speed=0.9), layer("whip_1", 0.0, 0.3, -5.0, speed=1.3), layer("creak_1", 0.1, 1.0, -5.0, 0.12, below=5200.0, speed=1.1)]),
        "fling": (MOVE, 0, 0.3, [layer("whip_1", 0.0, 0.6, speed=0.8), layer("weave_1", 0.56, 1.0, -6.0, 0.02)]),
        "crash": (BLAST, 0, 0.35, [layer("spike_1", 0.0, 0.5, low=2.0, speed=0.72), layer("blast_1", 0.36, 0.7, -7.0, below=2500.0)]),
        "web": (MOVE, 0, 0.35, [layer("owner:ito_ability", 0.14, 1.3, 0.0, speed=1.15), layer("weave_1", 0.0, 0.42, -2.0, speed=0.95), layer("creak_1", 0.2, 0.6, -19.0, 0.2, below=4200.0)]),
        "caught1": (SMALL, 0, 0.2, [layer("shot_1", 0.0, 0.18, speed=0.7), layer("creak_1", 0.3, 0.6, -5.0, below=4200.0, speed=1.3), layer("spike_1", 0.0, 0.16, -8.0, speed=1.3)]),
        "caught2": (SMALL, 0, 0.2, [layer("shot_1", 0.0, 0.18, speed=0.62), layer("creak_1", 1.0, 1.3, -5.0, below=4200.0, speed=1.2), layer("spike_1", 0.0, 0.16, -8.0, speed=1.15)]),
        "weave": (MOVE, 0, 0.3, [layer("weave_1", 0.0, 1.05, speed=1.05), layer("owner:ito_ability", 0.1, 1.3, -3.0, 0.1)]),
        "cage": (BLAST, 0, 0.8, [layer("owner:ito_cage", 0.0, 2.2, 0.0, speed=0.9), layer("cage_1", 0.1, 2.35, -3.0), layer("whip_1", 0.0, 0.6, -8.0, speed=0.7)]),
        "burst": (BLAST, 0, 0.4, [layer("burst_1", 0.0, 0.62, low=-3.0, below=9500.0), layer("blast_1", 0.0, 0.7, -4.0, below=3500.0, speed=1.15), layer("whip_1", 0.0, 0.5, -4.0, speed=0.75)]),
        "ground": (BLAST, 0, 0.7, [layer("ground_1", 0.0, 1.8), layer("weave_1", 0.5, 1.1, -8.0, 0.12, speed=0.85)]),
        "spike1": (MOVE, 0, 0.25, [layer("spike_1", 0.0, 0.5, below=9000.0)]),
        "spike2": (MOVE, 0, 0.25, [layer("spike_1", 0.0, 0.5, below=9000.0, speed=1.12)]),
        "step1": (SMALL, 0, 0.15, [layer("owner:ito_skywalk", 0.16, 0.6), layer("shot_1", 0.0, 0.16, -4.0, 0.05, below=6500.0, speed=0.95)]),
        "step2": (SMALL, 0, 0.15, [layer("owner:ito_skywalk", 0.16, 0.6, speed=1.08), layer("shot_1", 0.0, 0.16, -4.0, 0.05, below=6500.0, speed=0.85)]),
    }, {
        "piece.ito.swish": ({"swish1": 1.0, "swish2": 1.0, "swish3": 1.0}, 1.0, 24),
        "piece.ito.shot": ({"shot1": 1.0, "shot2": 1.0, "shot3": 1.0, "shot4": 1.0}, 1.0, 32),
        "piece.ito.slice": ({"slice1": 1.0, "slice2": 1.0, "slice3": 1.0}, 1.0, 32),
        "piece.ito.rake": ({"rake": 1.0}, 1.0, 48),
        "piece.ito.burn": ({"burn": 1.0}, 1.0, 40),
        "piece.ito.blast": ({"blast": 1.0}, 1.0, 64),
        "piece.ito.pull": ({"pull": 1.0}, 1.0, 32),
        "piece.ito.fling": ({"fling": 1.0}, 1.0, 32),
        "piece.ito.crash": ({"crash": 1.0}, 1.0, 40),
        "piece.ito.web": ({"web": 1.0}, 1.0, 32),
        "piece.ito.caught": ({"caught1": 1.0, "caught2": 1.0}, 1.0, 32),
        "piece.ito.weave": ({"weave": 1.0}, 1.0, 32),
        "piece.ito.cage": ({"cage": 1.0}, 1.0, 64),
        "piece.ito.burst": ({"burst": 1.0}, 1.0, 48),
        "piece.ito.ground": ({"ground": 1.0}, 1.0, 48),
        "piece.ito.spike": ({"spike1": 1.0, "spike2": 1.0}, 1.0, 32),
        "piece.ito.step": ({"step1": 1.0, "step2": 1.0}, 1.0, 24),
    }),
    # a held Conqueror's release going off (haki/ConquerorMix): one blast, its low end and the Conqueror's thunder in a single clip, the hit
    # on the tick the drawn-in will goes off (haki/ReleaseRules.DRAWN), and over before the shortest cooldown lets another one out
    "release": ({
        "boom1": (BLAST, 0, 1.6, [layer("boom_2", 0.04, 4.3, 0.0, 0.08), layer("boom_1", 0.0, 4.2, -5.0, 0.08, low=-5.0), layer("owner:conqueror_1", 0.0, 4.3, -5.0)]),
        "boom2": (BLAST, 0, 1.6, [layer("boom_3", 0.0, 4.2, 0.0, 0.08), layer("boom_2", 0.04, 3.4, -2.0, 0.08, speed=0.9), layer("owner:conqueror_2", 0.0, 4.3, -5.0)]),
        "boom3": (BLAST, 0, 1.6, [layer("boom_2", 0.04, 3.8, 0.0, 0.08, speed=0.88), layer("boom_1", 0.0, 4.2, -4.0, 0.08, speed=1.12, low=-5.0), layer("owner:conqueror_3", 0.0, 4.3, -5.0)]),
        "boom4": (BLAST, 0, 1.6, [layer("boom_3", 0.0, 3.9, -1.0, 0.08, speed=0.93), layer("boom_2", 0.04, 4.2, 0.0, 0.08, speed=1.1), layer("owner:conqueror_4", 0.0, 4.3, -5.0)]),
    }, {
        "piece.conqueror.explosion": ({"boom1": 1.0, "boom2": 1.0, "boom3": 1.0, "boom4": 1.0}, 0.25, 64),
    }),
    # a tapped one (server/ConquerorGust): the will punched out as wind, the tearing rush of it over a low push of pressure
    "gust": ({
        "gust1": (MOVE, 0, 0.7, [layer("blast_2", 0.05, 1.7, 0.0, fin=0.004, fout=0.6), layer("blast_3", 0.0, 1.7, -8.0, low=-7.0, fout=0.6), layer("tori/tornado_1", 0.3, 1.9, -17.0, 0.12, above=300.0, fin=0.25, fout=1.0)]),
        "gust2": (MOVE, 0, 0.7, [layer("blast_2", 0.05, 1.7, 0.0, speed=0.88, fin=0.004, fout=0.6), layer("blast_1", 0.0, 1.8, -8.0, low=-7.0, fout=0.6), layer("tori/tornado_1", 0.9, 2.4, -17.0, 0.12, above=300.0, fin=0.25, fout=1.0)]),
        "gust3": (MOVE, 0, 0.7, [layer("blast_2", 0.05, 1.7, 0.0, speed=1.1, fin=0.004, fout=0.5), layer("blast_3", 0.0, 1.7, -7.0, speed=1.1, low=-7.0, fout=0.6), layer("tori/tornado_1", 0.6, 2.1, -17.0, 0.12, speed=1.1, above=300.0, fin=0.25, fout=1.0)]),
    }, {
        "piece.conqueror.gust": ({"gust1": 1.0, "gust2": 1.0, "gust3": 1.0}, 0.9, 40),
    }),
    # the Yami Yami no Mi: a storm of tar and wind, pulled inward; its lowest end eased everywhere, so that it is heard and not only felt.
    # Every event fades over 24 blocks times its loudness: to nearly nothing where the game stops sending it (16 times)
    "yami": ({
        # the dark called into the hand, and beating there (cut to run into itself every 0.7 s)
        "call": (MOVE, 0, 0.5, [layer("call_b_1", 0.1, 1.7), layer("call_1", 0.5, 1.9, -5.0, low=-8.0)]),
        "breath1": (SMALL, 0, 0.35, [layer("breath_b_1", 0.2, 1.3, fin=0.3), layer("breath_1", 0.2, 1.3, -4.0, fin=0.3, low=-9.0)]),
        "breath2": (SMALL, 0, 0.35, [layer("breath_b_1", 1.5, 2.6, fin=0.3), layer("breath_1", 1.6, 2.7, -4.0, fin=0.3, low=-9.0)]),
        "breath3": (SMALL, 0, 0.35, [layer("breath_b_1", 2.7, 3.8, fin=0.3), layer("breath_1", 2.6, 3.7, -4.0, fin=0.3, low=-9.0)]),
        # an arm of it shot out; closed on a neck; somebody crushed; the kick that sends them off
        "reach": (MOVE, 0, 0.25, [layer("reach_1", 0.0, 0.7, low=-4.0), layer("rise_1", 0.18, 0.62, -7.0, speed=1.2, below=7000.0)]),
        "catch1": (MOVE, 0, 0.2, [layer("catch_2", 0.04, 0.5), layer("crush_2", 0.0, 0.5, -5.0, low=-6.0)]),
        "catch2": (MOVE, 0, 0.2, [layer("catch_1", 0.02, 0.45), layer("crush_1", 0.05, 0.55, -5.0, low=-8.0, speed=1.1)]),
        "crush1": (BLAST, 0, 0.3, [layer("crush_1", 0.05, 0.75, low=-9.0), layer("catch_2", 0.12, 0.45, -2.0)]),
        "crush2": (BLAST, 0, 0.3, [layer("kick_2", 0.2, 0.8, low=-12.0, speed=0.9), layer("crush_2", 0.0, 0.6, -2.0, low=-15.0), layer("catch_1", 0.02, 0.4, -6.0)]),
        "kick1": (BLAST, 0, 0.5, [layer("kick_2", 0.18, 1.1, low=-11.0), layer("crush_2", 0.0, 0.5, -5.0, low=-12.0), layer("fist_b_1", 0.86, 1.6, -4.0, below=9000.0)]),
        "kick2": (BLAST, 0, 0.5, [layer("kick_1", 0.5, 1.2, low=-5.0), layer("catch_1", 0.1, 0.4, -3.0), layer("burst_1", 0.15, 1.3, -5.0, low=-8.0)]),
        # the vortex opened; drawing (cut to run into itself every 0.6 s); shut; something small swallowed, and something great
        "vortex": (BLAST, 0, 0.9, [layer("vortex_1", 0.05, 2.0, low=-6.0), layer("draw_1", 0.0, 2.0, -7.0, fin=0.3, low=-5.0)]),
        "draw1": (MOVE, 0, 0.35, [layer("draw_1", 0.1, 1.1, fin=0.3, low=-7.0), layer("vortex_1", 0.55, 1.5, -5.0, fin=0.3, low=-9.0)]),
        "draw2": (MOVE, 0, 0.35, [layer("draw_1", 1.4, 2.4, fin=0.3, low=-7.0), layer("vortex_1", 0.65, 1.6, -6.0, fin=0.3, low=-9.0)]),
        "draw3": (MOVE, 0, 0.35, [layer("draw_1", 2.8, 3.8, fin=0.3, low=-7.0), layer("vortex_1", 0.5, 1.45, -6.0, fin=0.3, low=-9.0, speed=0.95)]),
        "shut": (BLAST, 0, 0.3, [layer("shut_b_1", 0.1, 0.75, below=8000.0), layer("crush_2", 0.0, 0.6, -2.0, 0.27, low=-7.0)]),
        "eat1": (SMALL, 0, 0.1, [layer("eat_b_1", 0.0, 0.45), layer("reach_1", 0.05, 0.5, -9.0, low=-6.0)]),
        "eat2": (SMALL, 0, 0.1, [layer("eat_b_2", 0.0, 0.4, low=-3.0), layer("reach_1", 0.05, 0.5, -9.0, low=-6.0, speed=1.1)]),
        "gulp1": (BLAST, 0, 0.5, [layer("gulp_1", 0.0, 1.5, low=-7.0), layer("eat_b_1", 0.0, 0.5, -2.0, 0.55, speed=0.7)]),
        "gulp2": (BLAST, 0, 0.5, [layer("gulp_2", 0.0, 1.5, low=-7.0), layer("eat_b_2", 0.0, 0.42, -1.0, 0.6, speed=0.75)]),
        # the ground gone to tar; creeping (cut to run into itself every 2 s); somebody pulling at it
        "pit": (MOVE, 0, 0.7, [layer("pit_1", 0.3, 2.2, low=-13.0), layer("vortex_1", 0.03, 1.2, -3.0, low=-10.0, below=5000.0), layer("spread_1", 0.1, 2.0, -5.0, low=-5.0)]),
        "spread1": (SMALL, 0, 0.6, [layer("spread_1", 0.0, 2.6, fin=0.5, low=-15.0), layer("pit_1", 0.3, 2.2, -5.0, fin=0.5, fout=0.5, low=-15.0)]),
        "spread2": (SMALL, 0, 0.6, [layer("spread_1", 0.3, 2.6, fin=0.5, low=-15.0, speed=0.88), layer("pit_1", 0.2, 2.2, -5.0, fin=0.5, fout=0.5, low=-15.0, speed=0.9)]),
        "pull1": (SMALL, 0, 0.1, [layer("pull_1", 0.0, 0.4, speed=0.8), layer("eat_b_2", 0.05, 0.35, -6.0)]),
        "pull2": (SMALL, 0, 0.1, [layer("pull_1", 0.0, 0.4, speed=0.95), layer("sink_b_1", 0.05, 0.3, -8.0, low=-6.0, speed=1.2)]),
        "pull3": (SMALL, 0, 0.1, [layer("pull_1", 0.0, 0.4, speed=0.7), layer("eat_b_1", 0.15, 0.4, -7.0, speed=1.15)]),
        # the Hoard let go; a mass of it landing
        "torrent": (BLAST, 0, 0.7, [layer("torrent_b_1", 0.03, 2.1, low=-9.0), layer("vortex_1", 0.08, 1.3, -3.0, low=-9.0), layer("nova_1", 0.0, 1.4, -6.0, low=-6.0)]),
        "mass1": (BLAST, 0, 0.7, [layer("nova_2", 0.0, 1.3, low=-6.0), layer("mass_1", 0.05, 1.9, -4.0, low=-14.0)]),
        "mass2": (BLAST, 0, 0.7, [layer("burst_1", 0.15, 1.5, low=-9.0), layer("mass_2", 0.15, 2.0, -4.0, low=-15.0)]),
        # down into it, and up again; a dark blow
        "sink": (MOVE, 0, 0.3, [layer("sink_b_1", 0.0, 0.8, low=-6.0), layer("sink_1", 0.0, 0.9, -6.0, low=-5.0)]),
        "rise": (MOVE, 0, 0.3, [layer("rise_1", 0.16, 1.0), layer("sink_b_1", 0.04, 0.4, -7.0, 0.12, low=-6.0, speed=1.4)]),
        "burst1": (BLAST, 0, 0.6, [layer("burst_1", 0.1, 1.5, low=-7.0), layer("gulp_2", 0.0, 0.6, -5.0, low=-8.0)]),
        "burst2": (BLAST, 0, 0.6, [layer("burst_2", 0.0, 1.3, low=-14.0), layer("nova_2", 0.05, 0.9, -2.0, low=-8.0, speed=1.15)]),
        # the ball pressed; thrown; hanging (cut to run into itself every 0.8 s); all sound gone; blown
        "press": (MOVE, 0, 0.06, [layer("press_1", 0.98, 1.74, fin=0.25, low=-9.0), layer("call_b_1", 0.05, 0.8, -3.0)]),
        "throw": (MOVE, 0, 0.3, [layer("throw_1", 0.08, 0.9, low=-8.0), layer("reach_1", 0.03, 0.6, -2.0, low=-5.0, speed=0.9)]),
        "hang1": (MOVE, 0, 0.4, [layer("hang_1", 0.2, 1.45, fin=0.35), layer("draw_1", 0.2, 1.45, -6.0, fin=0.35, low=-8.0)]),
        "hang2": (MOVE, 0, 0.4, [layer("hang_1", 2.3, 3.55, fin=0.35), layer("draw_1", 2.3, 3.55, -6.0, fin=0.35, low=-8.0)]),
        "silence": (MOVE, 0, 0.05, [layer("silence_1", 0.05, 0.65, fin=0.3, below=9000.0)]),  # all sound drawn in, and cut off as the blast comes
        "nova1": (BLAST, 0, 1.4, [layer("nova_1", 0.0, 3.4, low=-6.0), layer("fist_b_1", 0.86, 2.6, -4.0), layer("fist_1", 0.0, 2.6, -6.0, low=-10.0)]),
        "nova2": (BLAST, 0, 1.4, [layer("nova_2", 0.0, 3.4, low=-6.0), layer("mass_2", 0.15, 2.1, -3.0, low=-10.0), layer("gulp_2", 0.0, 1.2, -6.0, low=-8.0)]),
        # the dark awake; the sun gone out; the Black World (cut to run into itself every 1.1 s); the fist closed on it
        "awaken": (BLAST, 0, 0.8, [layer("awaken_b_1", 0.05, 2.9), layer("awaken_1", 0.5, 3.2, -6.0, low=-8.0)]),
        "eclipse": (BLAST, 0, 1.6, [layer("eclipse_1", 0.02, 5.0, low=-4.0), layer("world_b_1", 0.0, 4.9, -6.0, fin=0.5, fout=1.6)]),
        "world1": (MOVE, 0, 0.5, [layer("world_b_1", 0.1, 1.75, fin=0.5), layer("breath_1", 0.1, 1.75, -7.0, fin=0.5, low=-10.0)]),
        "world2": (MOVE, 0, 0.5, [layer("world_b_1", 1.7, 3.35, fin=0.5), layer("breath_1", 1.2, 2.85, -7.0, fin=0.5, low=-10.0)]),
        "world3": (MOVE, 0, 0.5, [layer("world_b_1", 3.2, 4.85, fin=0.5), layer("breath_1", 2.2, 3.85, -7.0, fin=0.5, low=-10.0)]),
        "fist": (BLAST, 0, 1.3, [layer("fist_b_1", 0.86, 3.0), layer("fist_1", 0.0, 2.8, -4.0, low=-10.0), layer("nova_1", 0.0, 1.6, -5.0, low=-7.0)]),
        # the stolen tremor: a tap's crack; the quake gathering in the fist (cut to run into itself every second); pressed small; straining
        "quake_tap1": (MOVE, 0, 0.35, [layer("crack_air_1", 0.0, 0.5, below=9000.0), layer("quake_small_1", 0.0, 0.7, -1.0, low=-9.0), layer("zap_1", 0.0, 0.5, -6.0)]),
        "quake_tap2": (MOVE, 0, 0.35, [layer("crack_air_2", 0.03, 0.5, below=9000.0), layer("quake_small_2", 0.0, 0.7, -1.0, low=-9.0), layer("zap_1", 0.02, 0.5, -6.0, speed=1.12)]),
        "quake_gather1": (MOVE, 0, 0.4, [layer("quake_hum_1", 0.3, 1.7, fin=0.35, low=-16.0), layer("strain_1", 0.1, 1.35, -9.0, fin=0.35, below=5000.0), layer("hang_1", 0.3, 1.7, -5.0, fin=0.35, low=-8.0, speed=1.2)]),
        "quake_gather2": (MOVE, 0, 0.4, [layer("quake_hum_1", 2.0, 3.4, fin=0.35, low=-16.0), layer("strain_2", 0.05, 1.3, -9.0, fin=0.35, below=5000.0), layer("hang_1", 2.0, 3.4, -5.0, fin=0.35, low=-8.0, speed=1.2)]),
        "quake_press": (MOVE, 0, 0.05, [layer("pressed_1", 0.0, 1.75, -4.0, fin=0.2, below=5500.0, speed=0.84), layer("quake_hum_1", 1.0, 3.05, fin=0.4, low=-15.0), layer("press_1", 0.3, 1.74, -2.0, 0.6, fin=0.3, low=-9.0)]),
        "quake_strain1": (SMALL, 0, 0.25, [layer("strain_1", 0.05, 0.75, below=7000.0), layer("sky_grab_1", 0.5, 1.1, -5.0)]),
        "quake_strain2": (SMALL, 0, 0.25, [layer("strain_2", 0.6, 1.35, below=7000.0), layer("sky_grab_1", 0.9, 1.5, -5.0, speed=1.1)]),
        # the air cracked; the blow through it; the whole of it broken
        "quake_crack1": (BLAST, 0, 0.45, [layer("crack_air_2", 0.03, 1.2, below=9500.0), layer("crack_low_1", 0.0, 0.6, low=-11.0), layer("zap_1", 0.0, 0.8, -4.0)]),
        "quake_crack2": (BLAST, 0, 0.45, [layer("crack_air_1", 0.04, 1.1, below=9500.0), layer("crack_low_1", 0.0, 0.6, low=-11.0, speed=0.9), layer("strain_2", 0.0, 0.7, -7.0)]),
        "quake_blow1": (BLAST, 0, 1.0, [layer("quake_big_1", 0.0, 2.6, low=-12.0), layer("glass_fly_1", 0.0, 1.9, -4.0, below=9000.0), layer("fist_b_1", 0.86, 2.4, -3.0)]),
        "quake_blow2": (BLAST, 0, 1.0, [layer("quake_big_2", 0.0, 2.4, low=-13.0), layer("glass_fly_1", 0.05, 1.9, -4.0, below=9000.0, speed=0.9), layer("crack_low_1", 0.0, 0.6, -3.0, low=-8.0), layer("fist_b_1", 0.86, 2.4, -4.0, speed=0.92)]),
        "quake_ruin": (BLAST, 0, 1.6, [layer("quake_end_1", 0.0, 3.6, low=-12.0), layer("glass_fly_1", 0.0, 2.1, -3.0, below=9000.0, speed=0.85), layer("sky_drop_1", 0.0, 3.8, -2.0, low=-7.0), layer("fist_b_1", 0.86, 2.9, -2.0), layer("zap_1", 0.0, 1.2, -6.0, 0.12, speed=0.85)]),
        # driven into somebody held for it
        "quake_break1": (BLAST, 0, 0.7, [layer("glass_fly_1", 0.0, 1.5, below=9500.0), layer("quake_big_2", 0.0, 1.4, low=-12.0), layer("zap_1", 0.0, 0.9, -3.0), layer("kick_1", 0.5, 1.2, -4.0, low=-6.0)]),
        "quake_break2": (BLAST, 0, 0.7, [layer("glass_fly_1", 0.02, 1.6, below=9500.0, speed=1.1), layer("quake_big_1", 0.0, 1.4, low=-12.0), layer("crack_air_2", 0.03, 0.9, -4.0, below=9000.0), layer("kick_2", 0.18, 0.9, -5.0, low=-9.0)]),
        # the fist drawn back; the ground torn up, spike after spike
        "rend_wind": (MOVE, 0, 0.5, [layer("draw_back_1", 0.0, 2.1, low=-12.0), layer("strain_1", 0.0, 1.4, -8.0, 0.3, fin=0.2, below=6000.0), layer("quake_hum_1", 0.5, 2.6, -3.0, fin=0.2, low=-14.0)]),
        "rend": (BLAST, 0, 1.2, [layer("quake_small_1", 0.0, 1.0, -1.0, low=-9.0), layer("rocks_1", 0.0, 2.9, 1.0, 0.04, low=-7.0), layer("rocks_2", 0.0, 2.9, -3.0, 0.16, speed=0.86, low=-10.0), layer("crack_low_1", 0.0, 0.7, -3.0, low=-8.0), layer("glass_fly_1", 0.0, 1.4, -8.0, 0.05, below=9000.0)]),
        # the sky taken hold of, creaking in the hand; and ripped down like a cloth, all its glass with it
        "horizon_seize": (MOVE, 0, 0.5, [layer("sky_grab_1", 0.0, 2.2, below=8000.0), layer("crack_air_1", 0.04, 0.7, -5.0, 0.28, below=9000.0), layer("quake_hum_1", 0.6, 2.7, -4.0, fin=0.3, low=-14.0), layer("strain_2", 0.0, 1.3, -9.0, 0.7, fin=0.2, below=6000.0)]),
        "horizon_tear1": (BLAST, 0, 1.3, [layer("cloth_rip_1", 0.04, 0.9, 1.0, low=-15.0, speed=0.8), layer("crack_air_2", 0.03, 1.1, -3.0, 0.02, below=9500.0), layer("sky_drop_1", 0.0, 3.2, -1.0, 0.16, low=-8.0), layer("glass_fly_1", 0.0, 2.0, -3.0, 0.30, below=9000.0, speed=0.9), layer("quake_big_1", 0.0, 2.0, -3.0, 0.30, low=-12.0)]),
        "horizon_tear2": (BLAST, 0, 1.3, [layer("cloth_rip_1", 0.04, 0.9, 1.0, low=-15.0, speed=0.72), layer("crack_air_1", 0.04, 1.1, -3.0, 0.02, below=9500.0), layer("sky_drop_1", 0.2, 3.4, -1.0, 0.16, low=-8.0), layer("glass_fly_1", 0.0, 2.0, -3.0, 0.28, below=9000.0, speed=0.8), layer("quake_big_2", 0.0, 2.0, -3.0, 0.30, low=-13.0)]),
        # World's End: up; down; and the end
        "end_rise": (BLAST, 0, 0.6, [layer("leap_1", 0.0, 1.6, low=-8.0), layer("quake_small_1", 0.0, 0.9, -3.0, low=-10.0), layer("crack_air_2", 0.03, 0.6, -8.0, below=8000.0)]),
        "end_dive": (BLAST, 0, 0.8, [layer("dive_1", 0.9, 1.2, -6.0, low=-9.0, speed=1.3), layer("sky_punch_1", 0.0, 2.4, 1.0, 0.19, low=-7.0), layer("crack_air_1", 0.04, 1.0, -4.0, 0.19, below=9000.0), layer("torrent_b_1", 0.3, 1.2, -7.0, 0.2, low=-9.0, speed=1.25)]),
        "end_fall": (BLAST, 0, 2.0, [layer("quake_end_1", 0.0, 4.2, low=-12.0), layer("sky_drop_1", 0.0, 4.4, low=-7.0), layer("nova_1", 0.0, 3.4, -4.0, low=-7.0), layer("fist_b_1", 0.86, 3.0, -1.0), layer("glass_fly_1", 0.0, 2.1, -4.0, 0.08, below=9000.0, speed=0.75)]),
        # the theft: the cloth thrown; struck from beneath; thrown off; both powers out; the laugh, and the one under the breath
        "cloth": (MOVE, 0, 0.4, [layer("cloth_throw_1", 0.05, 1.45, low=-16.0), layer("reach_1", 0.0, 0.7, -8.0, 0.1, low=-8.0, speed=0.8)]),
        "cloth_hit1": (MOVE, 0, 0.25, [layer("cloth_thump_1", 0.0, 0.7, low=-10.0), layer("crush_2", 0.0, 0.5, -7.0, low=-10.0, below=2500.0), layer("cloth_throw_1", 0.3, 0.8, -6.0, low=-18.0)]),
        "cloth_hit2": (MOVE, 0, 0.25, [layer("cloth_thump_2", 0.0, 0.7, low=-11.0), layer("crush_1", 0.05, 0.55, -7.0, low=-10.0, below=2500.0), layer("cloth_throw_1", 0.35, 0.85, -6.0, low=-18.0, speed=1.15)]),
        "cloth_off": (BLAST, 0, 0.5, [layer("cloth_rip_1", 0.04, 0.9, low=-15.0), layer("cloth_throw_1", 0.1, 1.3, -4.0, 0.06, low=-16.0, speed=1.2), layer("quake_small_2", 0.0, 0.8, -3.0, low=-10.0)]),
        "both": (BLAST, 0, 1.1, [layer("both_1", 0.0, 2.7, low=-13.0), layer("awaken_b_1", 0.05, 2.6, -3.0), layer("crack_air_1", 0.04, 1.2, -6.0, 0.1, below=9000.0), layer("zap_1", 0.0, 1.2, -5.0, 0.35, speed=0.9)]),
        # his voice and hers, each with a second one far beneath it that laughs along, in a hall without an end
        "laugh": (BLAST, 0, 1.0, [layer("male_laugh_2", 0.0, 3.2, fout=0.3, voice=0.76, hall=0.34), layer("male_laugh_2", 0.0, 3.2, -6.0, fout=0.3, voice=0.5, below=1500.0),
                                  layer("breath_b_1", 0.0, 3.4, -17.0, fin=0.6, fout=0.8, below=900.0)]),
        "chuckle1": (MOVE, 0, 0.5, [layer("male_chuckle_3", 0.0, 1.5, fout=0.2, voice=0.78, hall=0.22), layer("male_chuckle_3", 0.0, 1.5, -7.0, fout=0.2, voice=0.52, below=1500.0)]),
        "chuckle2": (MOVE, 0, 0.5, [layer("male_chuckle_2", 0.0, 1.7, fout=0.2, voice=0.76, hall=0.22), layer("male_chuckle_2", 0.0, 1.7, -7.0, fout=0.2, voice=0.5, below=1500.0)]),
        "laugh_her": (BLAST, 0, 1.0, [layer("female_roar_2", 0.0, 3.3, fout=0.3, voice=0.82, hall=0.34), layer("female_roar_2", 0.0, 3.3, -7.0, fout=0.3, voice=0.5, below=1800.0),
                                      layer("breath_b_1", 0.0, 3.5, -17.0, fin=0.6, fout=0.8, below=900.0)]),
        "chuckle_her1": (MOVE, 0, 0.5, [layer("female_chuckle_3", 0.0, 1.6, fout=0.2, voice=1.16, hall=0.24), layer("female_chuckle_3", 0.0, 1.6, -9.0, fout=0.2, voice=0.66, below=1800.0)]),
        "chuckle_her2": (MOVE, 0, 0.5, [layer("female_chuckle_1", 0.0, 1.5, fout=0.2, voice=0.94, hall=0.24), layer("female_chuckle_1", 0.0, 1.5, -9.0, fout=0.2, voice=0.55, below=1800.0)]),
    }, {
        "piece.yami.call": ({"call": 1.0}, 1.0, 24),
        "piece.yami.breath": ({"breath1": 1.0, "breath2": 1.0, "breath3": 1.0}, 1.0, 24),
        "piece.yami.reach": ({"reach": 1.0}, 1.0, 24),
        "piece.yami.catch": ({"catch1": 1.0, "catch2": 1.0}, 1.0, 24),
        "piece.yami.crush": ({"crush1": 1.0, "crush2": 1.0}, 1.0, 24),
        "piece.yami.kick": ({"kick1": 1.0, "kick2": 1.0}, 1.0, 24),
        "piece.yami.vortex": ({"vortex": 1.0}, 1.0, 24),
        "piece.yami.draw": ({"draw1": 1.0, "draw2": 1.0, "draw3": 1.0}, 1.0, 24),
        "piece.yami.shut": ({"shut": 1.0}, 1.0, 24),
        "piece.yami.eat": ({"eat1": 1.0, "eat2": 1.0}, 1.0, 24),
        "piece.yami.gulp": ({"gulp1": 1.0, "gulp2": 1.0}, 1.0, 24),
        "piece.yami.pit": ({"pit": 1.0}, 1.0, 24),
        "piece.yami.spread": ({"spread1": 1.0, "spread2": 1.0}, 1.0, 24),
        "piece.yami.pull": ({"pull1": 1.0, "pull2": 1.0, "pull3": 1.0}, 1.0, 24),
        "piece.yami.torrent": ({"torrent": 1.0}, 1.0, 24),
        "piece.yami.mass": ({"mass1": 1.0, "mass2": 1.0}, 1.0, 24),
        "piece.yami.sink": ({"sink": 1.0}, 1.0, 24),
        "piece.yami.rise": ({"rise": 1.0}, 1.0, 24),
        "piece.yami.burst": ({"burst1": 1.0, "burst2": 1.0}, 1.0, 24),
        "piece.yami.press": ({"press": 1.0}, 1.0, 24),
        "piece.yami.throw": ({"throw": 1.0}, 1.0, 24),
        "piece.yami.hang": ({"hang1": 1.0, "hang2": 1.0}, 1.0, 24),
        "piece.yami.silence": ({"silence": 1.0}, 1.0, 24),
        "piece.yami.nova": ({"nova1": 1.0, "nova2": 1.0}, 1.0, 24),
        "piece.yami.awaken": ({"awaken": 1.0}, 1.0, 24),
        "piece.yami.eclipse": ({"eclipse": 1.0}, 1.0, 24),
        "piece.yami.world": ({"world1": 1.0, "world2": 1.0, "world3": 1.0}, 1.0, 24),
        "piece.yami.fist": ({"fist": 1.0}, 1.0, 24),
        "piece.yami.quake_tap": ({"quake_tap1": 1.0, "quake_tap2": 1.0}, 1.0, 24),
        "piece.yami.quake_gather": ({"quake_gather1": 1.0, "quake_gather2": 1.0}, 1.0, 24),
        "piece.yami.quake_press": ({"quake_press": 1.0}, 1.0, 24),
        "piece.yami.quake_strain": ({"quake_strain1": 1.0, "quake_strain2": 1.0}, 1.0, 24),
        "piece.yami.quake_crack": ({"quake_crack1": 1.0, "quake_crack2": 1.0}, 1.0, 24),
        "piece.yami.quake_blow": ({"quake_blow1": 1.0, "quake_blow2": 1.0}, 1.0, 24),
        "piece.yami.quake_ruin": ({"quake_ruin": 1.0}, 1.0, 24),
        "piece.yami.quake_break": ({"quake_break1": 1.0, "quake_break2": 1.0}, 1.0, 24),
        "piece.yami.rend_wind": ({"rend_wind": 1.0}, 1.0, 24),
        "piece.yami.rend": ({"rend": 1.0}, 1.0, 24),
        "piece.yami.horizon_seize": ({"horizon_seize": 1.0}, 1.0, 24),
        "piece.yami.horizon_tear": ({"horizon_tear1": 1.0, "horizon_tear2": 1.0}, 1.0, 24),
        "piece.yami.end_rise": ({"end_rise": 1.0}, 1.0, 24),
        "piece.yami.end_dive": ({"end_dive": 1.0}, 1.0, 24),
        "piece.yami.end_fall": ({"end_fall": 1.0}, 1.0, 24),
        "piece.yami.cloth": ({"cloth": 1.0}, 1.0, 24),
        "piece.yami.cloth_hit": ({"cloth_hit1": 1.0, "cloth_hit2": 1.0}, 1.0, 24),
        "piece.yami.cloth_off": ({"cloth_off": 1.0}, 1.0, 24),
        "piece.yami.both": ({"both": 1.0}, 1.0, 24),
        "piece.yami.laugh": ({"laugh": 1.0}, 1.0, 24),
        "piece.yami.chuckle": ({"chuckle1": 1.0, "chuckle2": 1.0}, 1.0, 24),
        "piece.yami.laugh_her": ({"laugh_her": 1.0}, 1.0, 24),
        "piece.yami.chuckle_her": ({"chuckle_her1": 1.0, "chuckle_her2": 1.0}, 1.0, 24),
    }),
}


def shaped(a, low=0.0, above=0.0, below=0.0):
    """{a} with everything under some 140 Hz {low} dB down, nothing under {above} Hz or over {below} Hz (0: not cut), in gentle slopes."""
    if not (low or above or below):
        return a
    n = len(a)
    f = np.fft.rfftfreq(n * 2, 1.0 / RATE)
    g = 10.0 ** (low / 20.0 / (1.0 + (f / 140.0) ** 4))
    if above:
        g = g / np.sqrt(1.0 + (above / np.maximum(f, 1.0)) ** 6)
    if below:
        g = g / np.sqrt(1.0 + (f / below) ** 6)
    return np.fft.irfft(np.fft.rfft(a, n * 2) * g, n * 2)[:n]


def run(a, speed):
    """{a} played {speed} times as fast (its pitch with it)."""
    if speed == 1.0:
        return a
    return np.interp(np.arange(0.0, len(a) - 1.0, speed), np.arange(len(a)), a)


def voiced(a, pitch):
    """{a} with its voice moved to {pitch} times as high (under 1: deeper, and out of a bigger body), as long as it was."""
    if pitch == 1.0:
        return a
    grain, hop, seek = int(RATE * 0.05), int(RATE * 0.0125), int(RATE * 0.012)
    window = np.hanning(grain)
    want = int(len(a) * pitch)  # as long as this, and then played {pitch} times as fast
    src = np.concatenate([np.zeros(seek), a, np.zeros(grain + 2 * seek + hop)])
    out, weight = np.zeros(want + grain), np.zeros(want + grain)
    last = None
    for at in range(0, want, hop):
        near = int(at / pitch) + seek
        if last is not None:  # the grain that goes on best from the one before it
            follows = src[last + hop:last + hop + grain]
            room = src[near - seek:near + seek + grain]
            near += int(np.argmax(np.correlate(room, follows, mode="valid"))) - seek
        near = max(0, min(near, len(src) - grain - hop))
        out[at:at + grain] += src[near:near + grain] * window
        weight[at:at + grain] += window
        last = near
    return run(out / np.maximum(weight, 1.0E-3), pitch)[:len(a)]


def halled(a, much):
    """{a} in a wide dark hall: {much} of it comes back, later and later and duller each time."""
    if not much:
        return a
    out = np.concatenate([a, np.zeros(int(RATE * 1.3))])
    back = a
    for k, at in enumerate((0.071, 0.113, 0.167, 0.229, 0.307, 0.401, 0.523, 0.661, 0.829, 1.03)):
        back = shaped(back, below=3600.0 * 0.86 ** k)
        i = int(at * RATE)
        out[i:i + len(a)] += back * much * 0.84 ** k
    return out


def take(fruit, name):
    """A take's file; {owner:} one of the finished recordings (tools/owner_sounds.py), {fruit/take} another fruit's take."""
    if name.startswith(OWNER):
        return os.path.join(ASSETS, "sounds", "piece", "owner", name[len(OWNER):] + ".ogg")
    return os.path.join(TAKES, *([] if "/" in name else [fruit]), name + ".mp3")


def mixed(fruit, layers, loop):
    parts = []
    for one in layers:
        a = pcm(take(fruit, one["take"]), one["start"], one["end"])
        a = halled(voiced(run(shaped(a, **one["tone"]), one["speed"]), one["voice"]), one["hall"])
        a = a / max(1.0E-9, np.sqrt(np.convolve(a ** 2, np.ones(RATE // 10) / (RATE // 10), mode="valid").max()))  # each as loud as the first
        parts.append((int(one["at"] * RATE), (a if loop else fades(a, one["fin"], one["fout"])) * 10.0 ** (one["gain"] / 20.0)))
    length = (min if loop else max)(at + len(a) for at, a in parts)
    out = np.zeros(length)
    for at, a in parts:
        out[at:at + len(a)] += a[:length - at]
    return out


def make(fruit):
    clips, events = FRUITS[fruit]
    into = os.path.join(ASSETS, "sounds", "piece", fruit)
    os.makedirs(into, exist_ok=True)
    for f in os.listdir(into):
        if f.endswith(".ogg") and f[:-4] not in clips:
            os.remove(os.path.join(into, f))
    takes = sorted({one["take"] for _, _, _, layers in clips.values() for one in layers if not one["take"].startswith(OWNER) and "/" not in one["take"]})
    kept = {f[:-4] for f in os.listdir(os.path.join(TAKES, fruit)) if f.endswith(".mp3")}
    if kept != set(takes):
        raise SystemExit(f"input/sounds/{fruit}: missing {sorted(set(takes) - kept)}, used by nothing {sorted(kept - set(takes))}")
    with tempfile.TemporaryDirectory() as tmp:
        for name, (level, cross, out, layers) in clips.items():
            a = mixed(fruit, layers, cross > 0)
            a = looped(a, cross) if cross else fades(a, 0.002, out)
            a, _ = levelled(a, level, tmp)
            ogg(a, os.path.join(into, name + ".ogg"), tmp)
            print(f"{fruit}/{name:14} {len(a) / RATE:5.2f} s {loudest(a, tmp):6.1f} LUFS, peak {20.0 * np.log10(np.abs(a).max()):5.1f} dB")
    with open(os.path.join(into, "sources.txt"), "w", encoding="utf-8") as h:
        h.write(f"The takes are kept in input/sounds/{fruit}; tools/fruit_sounds.py cuts, mixes and levels them.\n")
        for name in clips:
            h.write(f"{name}.ogg: HexPiece's own sound effect, created for HexPiece by HexB1tDev\n")
    return events


def main():
    with open(SOUNDS, encoding="utf-8") as h:
        data = json.load(h)
    for fruit in sys.argv[1:] or FRUITS:
        for event, (clips, volume, far) in make(fruit).items():
            sounds = []
            for clip, pitch in clips.items():
                one = {"name": f"hexhaki:piece/{clip}" if "/" in clip else f"hexhaki:piece/{fruit}/{clip}"}
                if volume != 1.0:
                    one["volume"] = volume
                if pitch != 1.0:
                    one["pitch"] = pitch
                one["attenuation_distance"] = far
                sounds.append(one)
            data[event] = {"subtitle": data.get(event, {}).get("subtitle", "subtitles.hexhaki." + event), "sounds": sounds}
    with open(SOUNDS, "w", encoding="utf-8") as h:
        json.dump(data, h, indent=2, ensure_ascii=False)
        h.write("\n")


if __name__ == "__main__":
    main()
