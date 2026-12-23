#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.0.2 (the owner: "move on to the new sounds that I currently just made. I labeled all of them as best as I could ... when it starts
to travel, the sound gently appears, not just pops out of nowhere. I added two of them so you can mix them together ... It has to be
really smooth ... Some of them are not correctly labeled for every move, so you have to adapt them ... You also have to crop some of
them. Make sure that none of them are too aggressive. They should all be roughly the same sound. Explosions should be a little louder.
Conqueror's too, but all of them shouldn't be like ear rape"): the owner's own recordings (input/sounds/NewSounds.zip, kept verbatim)
cut, faded and levelled into the jar (sounds/piece/owner, mono 44.1 kHz Ogg Vorbis) and played by the moves they fit.

Levelled by each clip's loudest moment (its maximum momentary loudness, EBU R128's 400 ms window) so a short hit and a long roar sound
as loud as each other, never past a peak ceiling (a clip that would go past it is played quieter, never squashed): moves at MOVE,
the frequent small ones (swings, steps, string shots) at SMALL, the explosions and the Conqueror's at BLAST (a little louder), loops at
their own. A loop's end is crossfaded into its start (equal power) so it goes round without a seam; the ship's is the owner's two
sailing recordings one after the other, each crossfaded into the next.

Usage: python3 tools/owner_sounds.py   (rewrites sounds/piece/owner, the events in sounds.json, their subtitles, and deletes the clips
the owner's replaced that nothing plays any more; tools/vanilla_sounds.py leaves the events here alone)
"""
import hashlib
import io
import json
import os
import subprocess
import sys
import tempfile
import zipfile

import numpy as np

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ZIP = os.path.join(ROOT, "input", "sounds", "NewSounds.zip")
ZIP_SHA256 = "9ef1f9f86e8b24a4b52b215e5ac061c1610b620f1debebbe8d45611f7b74c182"
# 5.1.8: the owner's recordings sent on their own (input/sounds, kept verbatim): the clash's new opening and the Conqueror's new charge
LOOSE = {
    "clash_start_owner.mp3": "104256a69f29a3ea505cbfa332214f1dd3ea036e3c08932e00c8ea1bfe65c924",
    "conqueror_charge_owner.mp3": "d28183e6572ee336524c3fff63e1c54d2df50b14779dbc309b4e160320786a4b",
    # 7.2.2: rubber pulled tight, for the Gomu Gomu no Mi's moves
    "stretch.mp3": "6fc6f4d12a913ca915b529050e09f784f1eea2ca5f4c42744f6b76b636a37e21",
    # 7.2.3: Damned Punk's: the cannon charging (a loop), its beam firing, its explosion
    "Beam_Charge.mp3": "e586b6d4ff2ad4d4f2e2fda4aeee3c0a3aebbd5576357dc095ef87413f2a625d",
    "Beam_Sound.mp3": "d36b9c14cdcdc1d8ad34aad2ad6dbfc9cfffd95002b8ae0b52329a1f88fa762e",
    "PunkExplosion.mp3": "307165e24db0769121c9b8962ac09ef09d2644901bb24e9230e8dfc46e098644",
}
# 5.3.4: the owner's recordings kept elsewhere under input/ (the path from input/; used by their file name): Conquest of the Sea's let-go
ELSEWHERE = {
    "soru/conquest-release.mp3": "9a2112bf9802cbe4d58339af5af9a6bbc526e0030ab5627e2b8bbe70d054af8d",
}
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki")
SOUNDS = os.path.join(ASSETS, "sounds.json")
LANG = os.path.join(ASSETS, "lang", "en_us.json")
PIECE = os.path.join(ASSETS, "sounds", "piece")
OUT = os.path.join(PIECE, "owner")
RATE = 44100

# the levels: maximum momentary loudness (LUFS), peak ceiling (dBFS), and how much more a clip whose sharp peaks hold it under its
# loudness may be brought up (dB), its peaks then eased under the ceiling by a gentle look-ahead limiter (a punch's click is far louder
# at its peak than it sounds: held by its peak alone it would be played much quieter than everything else)
BLAST = (-12.0, -1.0, 3.0)
# Damned Punk's explosion, the loudest clip there is: about twice as loud to the ear as its own beam and well over every other blast
LOUDEST = (-6.5, -0.4, 8.0)
MOVE = (-15.0, -2.0, 6.0)
SMALL = (-17.0, -3.0, 5.0)
LOOP = (-18.0, -3.0, 0.0)
BED = (-16.0, -3.0, 0.0)
# 5.1.5 (the owner: "super low volumes, which is currently happening still"): the ship's way raised from -23 (its quiet stretches
# under -31 on average) and evened first (evened(): its swells and lulls brought nearer its mean, round, so the loop keeps no seam)
SEA = (-15.0, -1.0, 6.0)

# clip -> how it is made. kind: "cut" (start, end, fade in, fade out: seconds), "loop" (start, end, crossfade), "join" (the
# sources one after the other, crossfaded, the end into the start), "swells" (the recording's swells cut apart: the first n)
CLIPS = {
    # the ship under way (the owner's two, mixed one after the other)
    "ship_sailing": dict(kind="join", parts=[("Ship_Sailing.mp3", 0.0, 25.0), ("Ship_Sailing2.mp3", 0.0, 25.0)], cross=3.0, level=SEA,
                         even=0.7),
    # the Conqueror's release (its four booms)
    "conqueror_1": dict(src="Conquerors_1.mp3", kind="cut", start=0.15, end=6.8, fin=0.01, fout=2.2, level=BLAST),
    "conqueror_2": dict(src="Conquerors_2.mp3", kind="cut", start=0.1, end=6.8, fin=0.01, fout=2.2, level=BLAST),
    "conqueror_3": dict(src="Conquerors_3.mp3", kind="cut", start=0.05, end=6.8, fin=0.01, fout=2.2, level=BLAST),
    "conqueror_4": dict(src="Conquerors_4.mp3", kind="cut", start=0.0, end=6.8, fin=0.01, fout=2.2, level=BLAST),
    # the wills clashing: a bed going round while they struggle (the owner's two, the steady part of each)
    # 5.0.3 (the owner: "put the new ones in, alternating between 1 and 2 ... remove the old ones"): the whole of each (their rise and
    # their dying tails left out), the one into the other and back, round; the wills' first collision the first one's own rise
    "haki_clash": dict(kind="join", parts=[("haki_clash_1.mp3", 0.6, 17.5), ("haki_clash_2.mp3", 0.6, 18.0)], cross=2.5, level=BED),
    "haki_clash_start": dict(src="haki_clash_1.mp3", kind="cut", start=0.2, end=2.8, fin=0.01, fout=1.2, level=MOVE),
    # 5.1.8 (the owner: "The sound is to be played exactly at the same time as the clash between wheels happens ... as soon as the
    # fucking thing starts, is to play. And if it goes on for long enough, then the current one that is already in place is the one that
    # plays after"): their clash recording, its whole body (its last great hit at 11.9 s, then let die by 13.4 s; its long quiet tail left
    # out, so a clash that goes on hears the clash's sound as it was soon after)
    "haki_clash_open": dict(src="clash_start_owner.mp3", kind="cut", start=0.0, end=13.4, fin=0.005, fout=1.2, level=BLAST),
    # 5.1.8 (the owner: "this here is the charging conquers hockey new sound while you're holding G ... This is the charging sound. And
    # this applies for anything that can use hockey, including NPCs, players"): the charge from the press (its surge, its dying rumble
    # and the swell after it, 12 s), then, held longer, the rumble and the swell going round at the same loudness as in the charge
    "conqueror_charge": dict(src="conqueror_charge_owner.mp3", kind="cut", start=0.0, end=12.0, fin=0.01, fout=0.8, level=MOVE),
    "conqueror_charge_hold": dict(src="conqueror_charge_owner.mp3", kind="loop", start=5.0, end=11.6, cross=1.0, level=MOVE,
                                  gain_of="conqueror_charge"),
    # explosions
    "explosion": dict(src="New_Explosion_1.mp3", kind="cut", start=0.0, end=7.0, fin=0.005, fout=3.0, level=BLAST),
    "thunder_bagua": dict(src="New_Thunder_Bagua_Sound.mp3", kind="cut", start=0.08, end=8.0, fin=0.005, fout=3.0, level=BLAST),
    # 5.3.4 (the owner: "and heres the sound for the let go of conquest of the sea"): the whole of it, its swell dying by 5.5 s
    "conquest_release": dict(src="conquest-release.mp3", kind="cut", start=0.0, end=5.6, fin=0.005, fout=1.6, level=BLAST),
    "glint_explosion": dict(src="Glint_Explosions.mp3", kind="cut", start=0.0, end=2.9, fin=0.005, fout=0.9, level=BLAST),
    "quake_unleash": dict(src="Quake_Unleash.mp3", kind="cut", start=0.0, end=3.7, fin=0.005, fout=0.9, level=BLAST),
    # Haki
    "armament_on": dict(src="Armament_On_Sound.mp3", kind="cut", start=0.0, end=1.48, fin=0.01, fout=0.25, level=MOVE),
    "sword_armament": dict(src="Sword_Armament_Sound.mp3", kind="cut", start=0.0, end=1.85, fin=0.01, fout=0.45, level=MOVE),
    "haki_punch": dict(src="Haki_Punching.mp3", kind="cut", start=0.0, end=1.5, fin=0.005, fout=0.45, level=MOVE),
    # fists, blades, the mace
    "punch_hit": dict(src="Punch_or_Kick_hit_Hakiless.mp3", kind="cut", start=0.0, end=0.49, fin=0.003, fout=0.15, level=MOVE),
    "miss": dict(src="Hit_Miss.mp3", kind="cut", start=0.0, end=0.49, fin=0.01, fout=0.12, level=SMALL),
    "blade_hit": dict(src="Katana_Saber_Yoru_HIT.mp3", kind="cut", start=0.0, end=0.8, fin=0.003, fout=0.3, level=MOVE),
    "blade_swing": dict(src="Katana_Saber_Yoru_Miss_swing.mp3", kind="cut", start=0.0, end=0.49, fin=0.005, fout=0.15, level=SMALL),
    "mace_hit": dict(src="Mace_Swing_Hit.mp3", kind="cut", start=0.05, end=2.2, fin=0.005, fout=0.8, level=MOVE),
    "mace_swing": dict(src="Mace_swing_miss.mp3", kind="cut", start=0.3, end=1.9, fin=0.02, fout=0.6, level=SMALL),
    # the Light fruit ("Glint"): going as light, its bounce off a block
    "glint_flight": dict(src="Glint_Flight.mp3", kind="loop", start=2.2, end=8.4, cross=1.0, level=LOOP),
    "glint_reflect": dict(src="Glint_Reflect_OFF_BLOCKS.mp3", kind="cut", start=0.0, end=0.49, fin=0.003, fout=0.2, level=SMALL),
    # 5.0.3 (the owner: "Didn't I include, like, light sounds for the charge? ... why does the right-click still have the old one?"):
    # every Light fruit move on the owner's Glint recordings: the light gathering (Glint_Flight's own swell), the beam let go and a dash
    # as light (its loudest part), the sword put away (its dying tail), a small burst (Glint_Explosions' crack)
    "glint_charge": dict(src="Glint_Flight.mp3", kind="cut", start=0.1, end=2.3, fin=0.05, fout=0.3, level=MOVE),
    "glint_beam": dict(src="Glint_Flight.mp3", kind="cut", start=2.4, end=4.6, fin=0.02, fout=0.9, level=MOVE),
    "glint_dash": dict(src="Glint_Flight.mp3", kind="cut", start=3.0, end=3.9, fin=0.03, fout=0.45, level=SMALL),
    "glint_fade": dict(src="Glint_Flight.mp3", kind="cut", start=8.0, end=11.0, fin=0.2, fout=2.0, level=MOVE),
    "glint_pop": dict(src="Glint_Explosions.mp3", kind="cut", start=0.0, end=1.0, fin=0.003, fout=0.5, level=MOVE),
    # the Ito Ito no Mi
    "ito_slice": dict(src="Ito_String_Sounds_Abilities.mp3", kind="cut", start=0.1, end=0.75, fin=0.01, fout=0.3, level=SMALL),
    "ito_cage": dict(src="Ito_BirdCage_Charge.mp3", kind="cut", start=0.0, end=2.2, fin=0.02, fout=1.0, level=MOVE),
    "ito_shot": dict(src="Ito_Right_Clicks.mp3", kind="swells", count=4, level=SMALL),
    "ito_ability": dict(src="Ito_String_Sounds_Abilities.mp3", kind="cut", start=0.0, end=1.6, fin=0.01, fout=0.55, level=MOVE),
    "ito_skywalk": dict(src="Ito_string_skywalk.mp3", kind="cut", start=0.0, end=0.9, fin=0.01, fout=0.35, level=SMALL),
    "ito_charge": dict(src="Ito_String_Charging.mp3", kind="cut", start=0.05, end=2.6, fin=0.05, fout=0.8, level=MOVE),
    "ito_cage_charge": dict(src="Ito_BirdCage_Charge.mp3", kind="loop", start=0.0, end=3.0, cross=0.4, level=LOOP),
    # the Magu Magu no Mi
    "magma": dict(src="MagmaFruit_Sounds.mp3", kind="cut", start=0.0, end=1.7, fin=0.01, fout=0.55, level=MOVE),
    "magma_flowing": dict(src="MagmaFruit_Sounds_Flowing.mp3", kind="cut", start=0.0, end=2.0, fin=0.01, fout=0.7, level=MOVE),
    "magma_bubble": dict(src="MagmaFruit_Sounds_Flowing.mp3", kind="loop", start=0.2, end=1.4, cross=0.4, level=LOOP),
    "magma_burst": dict(src="New_Explosion_1.mp3", kind="cut", start=0.0, end=1.8, fin=0.005, fout=0.9, level=MOVE),
    "magma_sizzle": dict(src="MagmaFruit_Sounds_Flowing.mp3", kind="cut", start=0.0, end=0.9, fin=0.01, fout=0.4, level=SMALL),
    # the Gura Gura no Mi
    "quake_crack": dict(src="Quake_Unleash.mp3", kind="cut", start=0.0, end=0.6, fin=0.003, fout=0.3, level=MOVE),
    "quake_tail": dict(src="Quake_Unleash.mp3", kind="cut", start=1.4, end=3.7, fin=0.1, fout=0.9, level=MOVE),
    "quake_charge": dict(src="Quake_Charging_move.mp3", kind="loop", start=0.0, end=3.0, cross=0.3, level=LOOP),
    # the Tori Tori no Mi, Model: Phoenix
    "tori_transform": dict(src="Tori_Transform.mp3", kind="cut", start=0.0, end=1.9, fin=0.01, fout=0.35, level=MOVE),
    "tori_detransform": dict(src="Tori_Detransform.mp3", kind="cut", start=0.0, end=1.85, fin=0.01, fout=0.35, level=MOVE),
    # the Gomu Gomu no Mi: the whole stretch, and its last short creak alone (the Gatling's fists, many a second)
    "stretch": dict(src="stretch.mp3", kind="cut", start=0.04, end=0.92, fin=0.015, fout=0.08, level=MOVE),
    "stretch_short": dict(src="stretch.mp3", kind="cut", start=0.665, end=0.86, fin=0.004, fout=0.06, level=SMALL,
                          gain_of="stretch"),
    # the Jiki Jiki no Mi's Damned Punk: the charge (a loop as recorded, its seam smoothed); the beam let go (the recording's opening),
    # then its steady part going round for as long as the beam lasts; the explosion from its first instant (3.29 s of near silence before
    # it left out)
    "punk_charge": dict(src="Beam_Charge.mp3", kind="loop", start=0.0, end=None, cross=0.012, quiet_seam=True,
                        level=(-19.0, -3.0, 0.0)),
    "punk_fire": dict(src="Beam_Sound.mp3", kind="cut", start=0.0, end=3.3, fin=0.005, fout=1.1, level=(-16.0, -2.0, 3.0)),
    "punk_beam": dict(src="Beam_Sound.mp3", kind="loop", start=3.0, end=11.0, cross=1.0, even=0.85, level=(-17.0, -2.0, 3.0)),
    "punk_explosion": dict(src="PunkExplosion.mp3", kind="cut", start=3.288, end=9.65, fin=0.001, fout=1.4, level=LOUDEST),
}


def owner(clip, volume=1.0, pitch=1.0):
    return (f"owner/{clip}", volume, pitch)


# event -> (its clips [(clip under sounds/piece, volume, pitch)], how far it carries (blocks), its subtitle, a loop (non-streamed:
# it goes round without a gap)); the events the owner's recordings replace keep their names and subtitles (None: kept as it is)
EVENTS = {
    # 5.0.2: new events
    "piece.fleet.sailing": ([owner("ship_sailing")], 48, "Ship sails along", True),
    "piece.fist.hit": ([owner("punch_hit"), owner("punch_hit", 1.0, 0.9)], 16, "Punch lands", False),
    "piece.fist.haki_hit": ([owner("haki_punch"), owner("haki_punch", 1.0, 0.92)], 24, "Armament punch lands", False),
    "piece.fist.miss": ([owner("miss"), owner("miss", 1.0, 0.9)], 12, "Swing misses", False),
    "piece.sword.hit": ([owner("blade_hit"), owner("blade_hit", 1.0, 0.92)], 16, "Blade cuts", False),
    "piece.sword.armament": ([owner("sword_armament")], 16, "Blade coated with Haki", False),
    "piece.mace.hit": ([owner("mace_hit")], 24, "Kanabo crashes", False),
    "piece.mace.thunder_bagua": ([owner("thunder_bagua", 0.25)], 96, "Thunder Bagua strikes", False),
    "piece.napoleon.conquest": ([owner("conquest_release", 0.25)], 96, "Conquest of the Sea is let go", False),
    "piece.ito.charge": ([owner("ito_charge")], 24, "Strings wind tight", False),
    "piece.ito.cage_charge": ([owner("ito_cage_charge")], 32, "Strings pour skyward", True),
    "piece.tori.transform": ([owner("tori_transform")], 32, "Phoenix bursts into flame", False),
    "piece.tori.detransform": ([owner("tori_detransform")], 32, "Phoenix flames die down", False),
    # rubber: a limb or the body wound up (new), an arm thrown out or grabbing hold, a spring coiled, the body swollen, the Gatling's fists
    "piece.gear.stretch": ([owner("stretch"), owner("stretch", 1.0, 1.06), owner("stretch", 1.0, 0.94)], 32, "Rubber stretches", False),
    "gear5_pistol": ([owner("stretch", 1.0, 1.3), owner("stretch", 1.0, 1.4)], 32, None, False),
    "gear5_rocket": ([owner("stretch", 1.0, 1.1), owner("stretch", 1.0, 1.18)], 32, None, False),
    "gear5_coil": ([owner("stretch", 1.0, 0.85), owner("stretch", 1.0, 0.92)], 32, None, False),
    "gear5_whip": ([owner("stretch", 1.0, 1.0), owner("stretch", 1.0, 1.08)], 32, None, False),
    "gear5_giant": ([owner("stretch", 1.0, 0.62)], 40, None, False),
    # Damned Punk: its charge, its beam let go and running on, its explosion (heard far beyond the beam's own reach)
    "piece.jiki.charge": ([owner("punk_charge")], 32, None, True),
    "piece.jiki.beam": ([owner("punk_fire")], 48, None, False),
    "piece.jiki.beam_hold": ([owner("punk_beam")], 48, "Magnetic beam roars on", True),
    "piece.jiki.burst": ([owner("punk_explosion")], 40, None, False),
    "gear5_gatling": ([owner("stretch_short", 1.0, p) for p in (0.92, 1.0, 1.1, 1.2)], 24, None, False),
    # the owner's recordings on events that were there
    "armament_on": ([owner("armament_on")], 16, None, False),
    "piece.haki.armament_on": ([owner("armament_on")], 16, "Armament Haki coats the body", False),
    "piece.haki.armament_off": ([owner("armament_on", 0.7, 0.8)], 16, "Armament Haki fades", False),
    "haki_punch": ([owner("haki_punch")], 24, None, False),
    "piece.conqueror.explosion": ([owner(f"conqueror_{i}", 0.25) for i in range(1, 5)], 64, None, False),
    "piece.conqueror.explosion_good": ([owner(f"conqueror_{i}", 0.25) for i in range(1, 5)], 64, None, False),
    "piece.conqueror.explosion_evil": ([owner(f"conqueror_{i}", 0.25) for i in range(1, 5)], 64, None, False),
    "piece.conqueror.clash_wind": ([owner("haki_clash")], 48, None, True),
    # 5.0.3 (the owner: "remove the fucking old ones"; of G: "I just want the thunder sounding"): the clash's old layers silent, its
    # first collision the owner's own; the Conqueror's old charge silent, the original's release strike and full release blast the
    # owner's Conqueror's (only where something other than G plays them: G's release is server/ConquerorSounds.explode alone), its
    # rumble and snap silent
    "piece.conqueror.clash_impact": ([owner("haki_clash_start")], 64, None, False),
    # 5.1.8: the clash's opening (client/haki/ConquerorClashFx: the moment the wills collide, the first collision and the struggle after
    # it if the clash goes on), the Conqueror's charge held (client/haki/ConquerorChargeSound: players and warlords alike)
    "piece.conqueror.clash_open": ([owner("haki_clash_open")], 64, "Conqueror's Haki wills collide", False),
    "piece.conqueror.clash_bang": ([], 48, None, False),
    "piece.conqueror.clash_crackle": ([], 48, None, False),
    "piece.conqueror.charge": ([owner("conqueror_charge")], 32, None, False),
    "piece.conqueror.charge_hold": ([owner("conqueror_charge_hold")], 32, None, True),
    "conqueror_release": ([owner(f"conqueror_{i}", 0.5) for i in range(1, 5)], 64, None, False),
    "conqueror_supreme_blast": ([owner(f"conqueror_{i}", 0.5) for i in range(1, 5)], 64, None, False),
    "conqueror_supreme_rumble": ([], 64, None, False),
    "conqueror_supreme_snap": ([], 64, None, False),
    "piece.mace.swing": ([owner("mace_swing"), owner("mace_swing", 1.0, 1.06)], 16, None, False),
    "piece.mace.swing_heavy": ([owner("mace_swing", 1.0, 0.88)], 20, None, False),
    "piece.pika.explode": ([owner("glint_explosion")], 80, None, False),
    "piece.pika.light_travel": ([owner("glint_flight")], 48, None, True),
    "piece.pika.reflect": ([owner("glint_reflect"), owner("glint_reflect", 1.0, 1.1)], 24, None, False),
    "piece.ito.shot": ([owner(f"ito_shot_{i}") for i in range(1, 5)], 24, None, False),
    "piece.ito.wave": ([owner("ito_ability")], 32, None, False),
    "piece.ito.web": ([owner("ito_ability", 1.0, 1.15)], 24, None, False),
    "piece.ito.step": ([owner("ito_skywalk"), owner("ito_skywalk", 1.0, 1.08)], 16, None, False),
    "piece.magu.whoosh": ([owner("magma")], 32, None, False),
    "piece.magu.roar": ([owner("magma_flowing")], 40, None, False),
    "piece.magu.boom": ([owner("explosion")], 80, None, False),
    "piece.uo.explode": ([owner("explosion"), owner("explosion", 1.0, 0.9)], 80, None, False),
    # 6.1.7: the Gura Gura no Mi's deep layer, played under its new quakes (gura/GuraSounds.deep)
    "piece.gura.deep": ([owner("quake_unleash", 1.0, 0.72)], 96, "Quake roars", False),
    "piece.gura.deep_crack": ([owner("quake_crack", 1.0, 0.9)], 48, "Air shatters", False),
    "piece.gura.deep_tail": ([owner("quake_tail", 1.0, 0.8)], 48, "Rock groans", False),
    "piece.gura.deep_charge": ([owner("quake_charge")], 32, "Quake gathers", True),
    # 5.0.3: every move of the fruits the owner recorded for on their recordings (adapted where no file was labelled for it)
    "piece.pika.charge": ([owner("glint_charge")], 32, None, False),
    "piece.pika.charge_hold": ([owner("glint_flight", 1.0, 1.15)], 32, None, True),
    "piece.pika.laser": ([owner("glint_reflect", 1.0, 0.8), owner("glint_reflect", 1.0, 0.9)], 48, None, False),
    "piece.pika.beam": ([owner("glint_beam"), owner("glint_beam", 1.0, 1.08)], 64, None, False),
    "piece.pika.pop": ([owner("glint_pop", 1.0, 1.15), owner("glint_pop", 1.0, 1.3)], 48, None, False),
    "piece.pika.zap": ([owner("glint_reflect", 1.0, 1.2), owner("glint_reflect", 1.0, 1.35)], 32, None, False),
    "piece.pika.travel": ([owner("glint_dash")], 48, None, False),
    "piece.pika.zip": ([owner("glint_dash", 1.0, 1.25)], 32, None, False),
    "piece.pika.whoosh": ([owner("glint_dash", 1.0, 1.45), owner("glint_dash", 1.0, 1.55)], 24, None, False),
    "piece.pika.hit": ([owner("punch_hit", 1.0, 1.1), owner("punch_hit", 1.0, 1.2)], 24, None, False),
    "piece.pika.hit_heavy": ([owner("punch_hit", 1.0, 0.85), owner("glint_pop", 0.8, 1.1)], 32, None, False),
    "piece.pika.kick_blast": ([owner("glint_explosion", 1.0, 1.1)], 64, None, False),
    "piece.pika.sword_on": ([owner("glint_charge", 1.0, 1.35)], 24, None, False),
    "piece.pika.hum": ([owner("glint_flight", 0.6, 1.5)], 16, None, True),
    "piece.pika.swing": ([owner("blade_swing", 1.0, 1.2), owner("blade_swing", 1.0, 1.3)], 16, None, False),
    "piece.pika.sword_off": ([owner("glint_fade", 1.0, 1.3)], 24, None, False),
    "piece.pika.parry": ([owner("blade_hit", 1.0, 1.25)], 24, None, False),
    "piece.pika.sparkle": ([owner("glint_reflect", 0.5, 1.5), owner("glint_reflect", 0.5, 1.7)], 16, None, False),
    "piece.ito.swish": ([owner(f"ito_shot_{i}", 1.0, 1.15) for i in range(1, 5)], 16, None, False),
    "piece.ito.slice": ([owner("ito_slice", 1.0, 1.1), owner("ito_slice", 1.0, 1.2)], 24, None, False),
    "piece.ito.burn": ([owner("magma", 1.0, 1.25)], 32, None, False),
    "piece.ito.pull": ([owner("ito_ability", 1.0, 0.75)], 24, None, False),
    "piece.ito.cage": ([owner("ito_cage", 1.0, 0.9)], 48, None, False),
    "piece.magu.bubble": ([owner("magma_bubble", 1.0, 0.75)], 24, None, True),
    "piece.magu.burst": ([owner("magma_burst", 1.0, 1.1), owner("magma_burst", 1.0, 1.0)], 64, None, False),
    "piece.magu.sizzle": ([owner("magma_sizzle", 1.0, 1.35)], 16, None, False),
    # every other fruit's explosion on the owner's (the Phoenix's and the dragon's blasts, the ghost's and the mochi's booms)
    "piece.uo.blast": ([owner("explosion", 1.0, 1.1)], 128, None, False),
    "piece.uo.form": ([owner("explosion", 1.0, 0.85)], 64, None, False),
    "piece.horo.boom": ([owner("explosion", 1.0, 1.15)], 64, None, False),
    "piece.mochi.boom": ([owner("explosion", 1.0, 1.2)], 48, None, False),
    # the mace's own beats on its (the blades' swings and slash: tools/fight_sounds.py), Armament put away on its
    "piece.mace.slam": ([owner("mace_hit", 1.0, 0.85)], 32, None, False),
    "piece.mace.iron": ([owner("mace_hit", 0.6, 1.2)], 24, None, False),
    "armament_off": ([owner("armament_on", 0.7, 0.8)], 16, None, False),
}

# the original's events the owner's recordings replace (build.py RENAMED: their entries may change)
ORIGINAL = ("armament_on", "haki_punch", "armament_off", "conqueror_release", "conqueror_supreme_blast", "conqueror_supreme_rumble",
            "conqueror_supreme_snap")


def unpack(tmp):
    with open(ZIP, "rb") as h:
        data = h.read()
    if hashlib.sha256(data).hexdigest() != ZIP_SHA256:
        raise SystemExit(f"{ZIP} is not the owner's NewSounds.zip this was made for")
    with zipfile.ZipFile(io.BytesIO(data)) as z:
        z.extractall(tmp)
    for name, digest in LOOSE.items():
        with open(os.path.join(os.path.dirname(ZIP), name), "rb") as h:
            data = h.read()
        if hashlib.sha256(data).hexdigest() != digest:
            raise SystemExit(f"input/sounds/{name} is not the owner's recording this was made for")
        with open(os.path.join(tmp, name), "wb") as h:
            h.write(data)
    for name, digest in ELSEWHERE.items():
        with open(os.path.join(ROOT, "input", name), "rb") as h:
            data = h.read()
        if hashlib.sha256(data).hexdigest() != digest:
            raise SystemExit(f"input/{name} is not the owner's recording this was made for")
        with open(os.path.join(tmp, os.path.basename(name)), "wb") as h:
            h.write(data)


def pcm(path, start=0.0, end=None):
    cut = ["-ss", f"{start:.4f}"] + (["-to", f"{end:.4f}"] if end is not None else [])
    raw = subprocess.run(["ffmpeg", "-v", "error", "-hide_banner", "-i", path] + cut + ["-ac", "1", "-ar", str(RATE), "-f", "f32le", "-"],
                         capture_output=True, check=True).stdout
    return np.frombuffer(raw, np.float32).astype(np.float64)


def fades(a, fin, fout):
    a = a.copy()
    n = len(a)
    i = min(n, max(1, int(fin * RATE)))
    o = min(n, max(1, int(fout * RATE)))
    a[:i] *= np.sin(np.linspace(0.0, np.pi / 2, i)) ** 2
    a[n - o:] *= np.cos(np.linspace(0.0, np.pi / 2, o)) ** 2
    return a


def crossfaded(a, b, cross):
    c = min(int(cross * RATE), len(a), len(b))
    t = np.linspace(0.0, np.pi / 2, c)
    return np.concatenate([a[:len(a) - c], a[len(a) - c:] * np.cos(t) + b[:c] * np.sin(t), b[c:]])


def looped(a, cross):
    """Its end crossfaded into its start (equal power): played round and round, no seam."""
    c = int(cross * RATE)
    t = np.linspace(0.0, np.pi / 2, c)
    return np.concatenate([a[len(a) - c:] * np.cos(t) + a[:c] * np.sin(t), a[c:len(a) - c]])


def from_quietest(a, window=0.02):
    """The same loop started at its quietest moment: the few samples an encoder drops at a file's ends fall where they cannot be heard."""
    k = int(window * RATE)
    power = np.concatenate([a, a[:k]]) ** 2
    level = np.convolve(power, np.ones(k), mode="valid")[:len(a)]
    # and there where the wave crosses zero
    at = int(np.argmin(level)) + k // 2
    near = [i % len(a) for i in range(at - k // 2, at + k // 2) if a[i % len(a) - 1] <= 0.0 < a[i % len(a)]]
    return np.roll(a, -(min(near, key=lambda i: abs(a[i])) if near else at % len(a)))


def swells(a, count):
    """The recording's separate swells (cut at the quiet between them), the first {@code count}, each faded at its ends."""
    hop = RATE // 100
    n = len(a) // hop
    env = np.sqrt((a[:n * hop].reshape(n, hop) ** 2).mean(axis=1)) + 1e-9
    smooth = np.convolve(env, np.ones(5) / 5, mode="same")
    lows = [i for i in range(1, n - 1) if smooth[i] <= smooth[i - 1] and smooth[i] < smooth[i + 1]]
    cuts = [0]
    for i in lows:
        if i - cuts[-1] >= 30 and smooth[i] < 0.5 * smooth[cuts[-1]:i].max():
            cuts.append(i)
    cuts.append(n)
    out = []
    for s, e in zip(cuts, cuts[1:]):
        if e - s >= 25:
            out.append(fades(a[s * hop:e * hop], 0.01, 0.12))
    return out[:count]


def wav(a, path):
    pcm16 = (np.clip(a, -1.0, 1.0) * 32767.0).astype("<i2")
    with open(path, "wb") as h:
        h.write(b"RIFF" + (36 + 2 * len(pcm16)).to_bytes(4, "little") + b"WAVEfmt " + (16).to_bytes(4, "little")
                + (1).to_bytes(2, "little") + (1).to_bytes(2, "little") + RATE.to_bytes(4, "little") + (RATE * 2).to_bytes(4, "little")
                + (2).to_bytes(2, "little") + (16).to_bytes(2, "little") + b"data" + (2 * len(pcm16)).to_bytes(4, "little"))
        h.write(pcm16.tobytes())


def loudest(a, tmp):
    """Its maximum momentary loudness (LUFS, EBU R128's 400 ms window; one shorter than that is measured with silence after it)."""
    path = os.path.join(tmp, "measure.wav")
    if len(a) < RATE // 2:
        a = np.pad(a, (0, RATE // 2 - len(a)))
    wav(a / max(1e-9, np.abs(a).max()) * 0.5, path)  # measured at a safe scale, the scale given back
    out = subprocess.run(["ffmpeg", "-nostats", "-hide_banner", "-i", path, "-af", "ebur128=metadata=1,ametadata=print:key=lavfi.r128.M",
                          "-f", "null", "-"], capture_output=True, text=True).stderr
    values = [float(line.split("=")[1]) for line in out.splitlines() if "lavfi.r128.M=" in line]
    m = max(v for v in values if v > -70.0)
    return m - 20.0 * np.log10(0.5 / max(1e-9, np.abs(a).max()))


def limited(a, ceiling_db, attack=0.004):
    """Its peaks eased under the ceiling: the gain each sample needs, the least of it over a look-ahead window, smoothed (a moving
    average over half that window never lets a sample past the ceiling); no click, no pumping on a short clip."""
    ceiling = 10.0 ** (ceiling_db / 20.0)
    need = np.minimum(1.0, ceiling / np.maximum(np.abs(a), 1e-12))
    w = max(1, int(attack * RATE))
    padded = np.concatenate([np.ones(w), need, np.ones(w)])
    least = np.lib.stride_tricks.sliding_window_view(padded, 2 * w + 1).min(axis=1)
    kernel = np.ones(w + 1) / (w + 1)
    smooth = np.convolve(least, kernel, mode="same")
    return a * np.minimum(smooth, least)


def evened(a, strength, window=1.0, smooth=2.0, most=9.0):
    """A loop's swells and lulls brought {@code strength} of the way to its mean loudness (a slow, round gain: its short-term level over
    {@code window} s, the gain smoothed over {@code smooth} s, both measured round the loop's end into its start, so it stays seamless;
    at most {@code most} dB up or down): its quiet stretches no longer fall away under the rest."""
    hop = RATE // 100
    n = len(a) // hop
    frames = np.resize(a, n * hop).reshape(n, hop)
    power = (frames ** 2).mean(axis=1) + 1e-12

    def round_mean(x, seconds):
        k = max(1, int(seconds * 100))
        padded = np.concatenate([x[-k:], x, x[:k]])
        return np.convolve(padded, np.ones(2 * k + 1) / (2 * k + 1), mode="same")[k:k + len(x)]

    level = 10.0 * np.log10(round_mean(power, window))
    mean = 10.0 * np.log10(power.mean())
    gain = np.clip((mean - level) * strength, -most, most)
    gain = round_mean(gain, smooth)
    t = (np.arange(len(a)) / hop) - 0.5
    g = np.interp(t, np.arange(-1, n + 1), np.concatenate([gain[-1:], gain, gain[:1]]))
    return a * 10.0 ** (g / 20.0)


def levelled(a, level, tmp):
    target, ceiling, lift = level
    gain = target - loudest(a, tmp)
    peak = 20.0 * np.log10(max(1e-9, np.abs(a).max()))
    room = ceiling - peak
    if gain <= room:
        return a * 10.0 ** (gain / 20.0), gain
    # held by its peaks: brought up at most {@code lift} more, its peaks limited under the ceiling (never louder than its target)
    gain = min(gain, room + lift)
    return limited(a * 10.0 ** (gain / 20.0), ceiling), gain


def ogg(a, out, tmp):
    path = os.path.join(tmp, "out.wav")
    wav(a, path)
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-hide_banner", "-i", path, "-c:a", "libvorbis", "-q:a", "5", "-ac", "1", "-ar",
                    str(RATE), "-fflags", "+bitexact", "-flags:a", "+bitexact", "-serial_offset", "7", out], check=True)


def make(tmp, src_dir, only=None):
    """Every clip into sounds/piece/owner (or only the named ones, the rest left as they are); a report line each."""
    os.makedirs(OUT, exist_ok=True)
    if not only:
        for f in os.listdir(OUT):
            if f.endswith(".ogg"):
                os.remove(os.path.join(OUT, f))
    report = []
    gains = {}
    for name, spec in CLIPS.items():
        if only and name not in only:
            continue
        kind = spec["kind"]
        if kind == "cut":
            outs = {name: fades(pcm(os.path.join(src_dir, spec["src"]), spec["start"], spec["end"]), spec["fin"], spec["fout"])}
        elif kind == "loop":
            outs = {name: looped(pcm(os.path.join(src_dir, spec["src"]), spec["start"], spec["end"]), spec["cross"])}
            if spec.get("even"):
                outs = {name: evened(outs[name], spec["even"])}
            if spec.get("quiet_seam"):
                outs = {name: from_quietest(outs[name])}
        elif kind == "join":
            parts = [pcm(os.path.join(src_dir, f), s, e) for f, s, e in spec["parts"]]
            # each part to the same loudness first (one is quieter than the other), then one after the other, round
            parts = [p * 10.0 ** ((spec["level"][0] - loudest(p, tmp)) / 20.0) for p in parts]
            joined = parts[0]
            for p in parts[1:]:
                joined = crossfaded(joined, p, spec["cross"])
            outs = {name: looped(joined, spec["cross"])}
            if spec.get("even"):
                outs = {name: evened(outs[name], spec["even"])}
        elif kind == "swells":
            cut = swells(pcm(os.path.join(src_dir, spec["src"])), spec["count"])
            if len(cut) < spec["count"]:
                raise SystemExit(f"{spec['src']}: only {len(cut)} swells")
            outs = {f"{name}_{i + 1}": c for i, c in enumerate(cut)}
        else:
            raise SystemExit(f"{name}: unknown kind {kind}")
        for clip, a in outs.items():
            if spec.get("gain_of"):
                # as loud as in the clip it goes on from (its gain, never past the ceiling)
                if spec["gain_of"] not in gains:
                    raise SystemExit(f"{clip}: make {spec['gain_of']} with it")
                gain = gains[spec["gain_of"]]
                a = limited(a * 10.0 ** (gain / 20.0), spec["level"][1])
            else:
                a, gain = levelled(a, spec["level"], tmp)
            gains[clip] = gain
            ogg(a, os.path.join(OUT, clip + ".ogg"), tmp)
            report.append((clip, len(a) / RATE, gain, loudest(a, tmp), 20.0 * np.log10(np.abs(a).max())))
    return report


def original_entry(event):
    with zipfile.ZipFile(os.path.join(ROOT, "input", "hexhaki-2.1.0.jar")) as jar:
        return json.loads(jar.read("assets/hexhaki/sounds.json"))[event]


def update(report_sources):
    with open(SOUNDS, encoding="utf-8") as h:
        sounds = json.load(h)
    with open(LANG, encoding="utf-8") as h:
        lang = json.load(h)
    replaced = set()
    for event, (clips, distance, subtitle, loop) in EVENTS.items():
        old = sounds.get(event)
        if old is not None:
            for s in old.get("sounds", []):
                n = s if isinstance(s, str) else s.get("name", "")
                if n.startswith("hexhaki:piece/") and not n.startswith("hexhaki:piece/owner/"):
                    replaced.add(n[len("hexhaki:piece/"):])
        if old is None and event in ORIGINAL:
            old = original_entry(event)  # the original's own: its subtitle kept
        entry = {"subtitle": old["subtitle"] if old is not None and "subtitle" in old else f"subtitles.hexhaki.{event}", "sounds": []}
        for clip, volume, pitch in clips:
            s = {"name": f"hexhaki:piece/{clip}"}
            if volume != 1.0:
                s["volume"] = volume
            if pitch != 1.0:
                s["pitch"] = pitch
            s["attenuation_distance"] = distance
            entry["sounds"].append(s)
        sounds[event] = entry
        if subtitle is not None:
            lang[f"subtitles.hexhaki.{event}"] = subtitle
    with open(SOUNDS, "w", encoding="utf-8") as h:
        json.dump(sounds, h, indent=2, ensure_ascii=False)
        h.write("\n")
    with open(LANG, "w", encoding="utf-8") as h:
        json.dump(lang, h, indent=2, ensure_ascii=False)
        h.write("\n")
    # the clips the owner's replaced that nothing plays any more: gone (their credits stay in their folders' SOURCES.txt)
    text = json.dumps(sounds)
    gone = []
    for clip in sorted(replaced):
        if f'"hexhaki:piece/{clip}"' not in text:
            path = os.path.join(PIECE, clip + ".ogg")
            if os.path.exists(path):
                os.remove(path)
                gone.append(clip)
    with open(os.path.join(OUT, "SOURCES.txt"), "w", encoding="utf-8") as h:
        h.write("HexB1tDev's own recordings (input/sounds/NewSounds.zip and the single files in input/sounds, made by HexB1tDev for "
                "HexPiece), cut, faded and levelled by tools/owner_sounds.py.\n")
        for clip, src in sorted(report_sources.items()):
            h.write(f"{clip}.ogg: HexB1tDev's own recording ({src})\n")
    return gone


def sources():
    out = {}
    for name, spec in CLIPS.items():
        src = ", ".join(p[0] for p in spec["parts"]) if spec["kind"] == "join" else spec["src"]
        if spec["kind"] == "swells":
            for i in range(spec["count"]):
                out[f"{name}_{i + 1}"] = src
        else:
            out[name] = src
    return out


def main():
    with tempfile.TemporaryDirectory() as tmp:
        src_dir = os.path.join(tmp, "src")
        unpack(src_dir)
        report = make(tmp, src_dir, sys.argv[1:])
    gone = update(sources())
    print(f"{'clip':24} {'seconds':>7} {'gain dB':>8} {'loudest':>8} {'peak':>6}")
    for clip, seconds, gain, m, peak in report:
        print(f"{clip:24} {seconds:7.2f} {gain:8.1f} {m:8.1f} {peak:6.1f}")
    print("deleted (replaced, played by nothing):", ", ".join(gone) or "none")


if __name__ == "__main__":
    main()
