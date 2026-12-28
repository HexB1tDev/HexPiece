#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""3.1.1: the Gura Gura no Mi's animations (the owner: "Now do Gura Gura, get reference gifs from white beard and black beard both").

Writes src/main/resources/assets/hexhaki/player_animation/gura_<move>.json in tools/style_anims.py's conventions, and their keyframes
for client/npc/GuraPoses (StylePoser samples them: the bubble on the fist sits where the pose puts the fist). Whitebeard's way: heavy, wide,
upright, every blow thrown from the shoulder; the fist drawn back with the bubble on
it and driven out into the air (Kaishin), both arms thrown out to the sides and the air gripped (Shima Yurashi), the leap with the fist
cocked over the head and brought down (Kabutowari, Blackbeard onto Law), both fists driven out (the tsunami), both fists into the ground
(the Splitter). Every strike lands on the tick server/GuraMoves lands it (the tap's punch on 2, the charged punch on 1, the
shake's cracks on 4, the slam on 3, the tsunami on 4, Gekishin on 1, the split on 4). PlayerAnimator freezes every part a clip keys, so
each keys only the parts its move uses, never the head (the look is always the player's own); no stance (between moves the body is the
game's own). These bodies have no waist, so nothing leans or stoops: the back bends a few degrees at the most, the arms carry the weight.

Usage: python3 tools/gura_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import json  # noqa: E402

from anim_hand import spine  # noqa: E402
from style_anims import OUT as ANIM_DIR, PARTS, WRITTEN, arm, java_poses, leg, mirror, p  # noqa: E402

# No clip keys a leg, and the body only by its turn, its side tilt and its bend at the waist (bendy-lib: the upper body only), never its
# place or its pitch (those move the whole model, legs and all). The arms and the upper body do the work; the legs are always the game's
# own (walking, standing, sneaking).
BODY = ("yaw", "roll", "bend")


def write_parts(name, duration, beats, description, parts, stop_extra=3, body=BODY):
    """As tools/pika_anims.write_parts, keying only {parts} (never the head, never a leg) and of the body only its {body} channels."""
    assert "head" not in parts and "rightLeg" not in parts and "leftLeg" not in parts, name + ": the head and the legs are the player's own"
    moves = []
    for tick, easing, q in beats:
        q = spine(q)
        for part in parts:
            values = q.get(part, {})
            for channel in PARTS[part]:
                if part == "body" and channel not in body:
                    continue
                moves.append({"tick": tick, "easing": easing, part: {channel: round(float(values.get(channel, 0.0)), 3)}})
    moves.sort(key=lambda m: m["tick"])
    data = {"version": 3, "name": name, "author": "HexPiece 3.1.2", "description": description,
            "emote": {"beginTick": 0, "endTick": duration, "stopTick": duration + stop_extra, "isLoop": False, "returnTick": 0,
                      "degrees": True, "easeBeforeKeyframe": True, "moves": moves}}
    WRITTEN[name] = data
    with open(os.path.join(ANIM_DIR, name + ".json"), "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")

REST = p(rightArm=arm(0, 0, 4, -4), leftArm=arm(0, 0, -4, -4), rightLeg=leg(0, 0, 0), leftLeg=leg(0, 0, 0),
         body={"yaw": 0, "bend": 0, "pitch": 0, "roll": 0, "x": 0, "y": 0, "z": 0})
RIGHT = ("body", "torso", "rightArm")
ARMS = ("body", "torso", "rightArm", "leftArm")
ALL = ARMS  # never the legs


def tremble(base, start, end, every, wobble):
    """Keyframes from {start} to {end} every {every} ticks, {base} shaken by {wobble}(sign) (the quake held in the fist)."""
    beats = []
    sign = 1
    for t in range(start, end + 1, every):
        beats.append((t, "inoutsine", wobble(base, sign)))
        sign = -sign
    return beats


# ------------------------------------------------------------------------------------------------------ RMB: Kaishin

DRAWN = p(rightArm=arm(32, -10, 22, -92), leftArm=arm(-68, -12, -10, -12), body={"yaw": -28, "bend": -2})


def kaishin():
    wind = p(rightArm=arm(30, -6, 18, -92), leftArm=arm(-46, -10, -10, -18), body={"yaw": -22, "bend": 0})
    strike = p(rightArm=arm(-92, 6, 4, -4), leftArm=arm(18, 0, -14, -46), body={"yaw": 26, "bend": 4})
    write_parts("gura_punch", 8, [
        (0, "linear", REST),
        (1, "insine", wind),
        (2, "outexpo", strike),
        (4, "outback", p(strike, rightArm={"pitch": -97, "bend": -2}, body={"yaw": 29})),
        (8, "inoutsine", REST),
    ], "Gura Gura: Kaishin tapped: a punch into the air, the bubble on the fist, the air cracking where it strikes.", ARMS)
    beats = [(0, "linear", REST), (5, "outexpo", DRAWN)]
    beats += tremble(DRAWN, 7, 120, 2, lambda b, s: p(b, rightArm={"roll": 22 + 3 * s, "bend": -92 - 2 * s}, body={"roll": 1.2 * s}))
    write_parts("gura_charge", 120, beats,
                "Gura Gura: the quake gathered on the drawn-back fist, the other arm out ahead, trembling with it.", ARMS)
    punch = p(rightArm=arm(-95, 4, 2, 0), leftArm=arm(12, 0, -14, -42), body={"yaw": 32, "bend": 5})
    write_parts("gura_release", 12, [
        (0, "constant", DRAWN),
        (1, "outexpo", punch),
        (4, "outback", p(punch, rightArm={"pitch": -99}, body={"yaw": 36})),
        (12, "inoutsine", REST),
    ], "Gura Gura: Kaishin let go: the fist driven out into the air, the air shattering.", ARMS)


# ------------------------------------------------------------------------------------------------------ Z: Shima Yurashi

OUT_R = arm(-20, 0, 78, -8)
OUT = p(rightArm=OUT_R, leftArm=mirror(OUT_R), body={"bend": -3})


def shima():
    gather = p(rightArm=arm(-80, -40, 0, -60), leftArm=mirror(arm(-80, -40, 0, -60)), body={"bend": 3})
    beats = [(0, "linear", REST), (2, "insine", gather), (4, "outexpo", OUT)]
    beats += tremble(OUT, 6, 100, 3, lambda b, s: p(b, rightArm={"roll": 78 + 4 * s, "bend": -8 - 6 * s},
                                                    leftArm={"roll": -78 - 4 * s, "bend": -8 + 6 * s}, body={"roll": 1.5 * s}))
    write_parts("gura_shake", 100, beats,
                "Gura Gura: Shima Yurashi: both arms thrown out to the sides, the air cracking at both fists, the air gripped and shaken.", ARMS)
    # the island pulled over: both hands, still gripping the air, wrenched the same way across the body, the shoulders turning with them
    yank = p(rightArm=arm(-74, -46, 8, -18), leftArm=arm(-18, 26, -56, -30), body={"yaw": -34, "roll": 3, "bend": 3})
    write_parts("gura_tilt", 14, [
        (0, "constant", OUT),
        (2, "outexpo", yank),
        (6, "outsine", p(yank, rightArm={"pitch": -66}, leftArm={"pitch": -14}, body={"yaw": -39, "roll": 3})),
        (14, "inoutsine", REST),
    ], "Gura Gura: the air pulled down, the island tilted.", ARMS)


# ------------------------------------------------------------------------------------------------------ X: Kabutowari

def kabutowari():
    launch = p(rightLeg=leg(-12, 2, 44), leftLeg=leg(-8, -2, 40), rightArm=arm(-150, 0, 16, -10), leftArm=arm(-60, 0, -20, -10),
               body={"bend": 2})
    air = p(rightLeg=leg(-60, 4, 90), leftLeg=leg(-30, -4, 70), rightArm=arm(-168, 0, 16, -10), leftArm=arm(-70, 0, -30, -20),
            body={"bend": -7})
    beats = [(0, "linear", REST), (2, "outexpo", launch), (5, "outexpo", air)]
    for t in range(8, 21, 4):
        beats.append((t, "inoutsine", p(air, rightArm={"pitch": -168 + (3 if t % 8 else -3)})))
    write_parts("gura_leap", 20, beats, "Gura Gura: Kabutowari's leap, the quake fist cocked over the head.", ALL)
    over = p(air, rightArm=arm(-170, 0, 16, -10), body={"bend": -8})
    wind = p(over, rightArm=arm(-175, 0, 16, -10), body={"bend": -10})
    smash = p(rightArm=arm(-30, -8, 4, 0), leftArm=arm(26, 0, -48, -30), rightLeg=leg(-72, 6, 104), leftLeg=leg(18, -4, 110),
              body={"yaw": 26, "bend": 9})
    write_parts("gura_slam", 12, [
        (0, "outsine", over),
        (2, "insine", wind),
        (3, "outexpo", smash),
        (6, "outsine", p(smash, rightArm={"pitch": -26}, body={"yaw": 29, "bend": 8})),
        (12, "inoutsine", REST),
    ], "Gura Gura: Kabutowari: the quake fist brought down on their head, the other arm flung back.", ALL)


# ------------------------------------------------------------------------------------------------------ C: the tsunami

def tsunami():
    # the arms gathered crossed before the chest, then smashed out to either side (on tick 4: the air cracks at both fists and the two
    # walls of water start rising), held a moment, back
    gather = p(rightArm=arm(-100, -40, 0, -50), leftArm=mirror(arm(-100, -40, 0, -50)), body={"bend": 4})
    out = p(rightArm=arm(-12, 0, 72, -4), leftArm=mirror(arm(-12, 0, 72, -4)), body={"bend": -6})
    write_parts("gura_tsunami", 16, [
        (0, "linear", REST),
        (2, "insine", gather),
        (4, "outexpo", out),
        (8, "outback", p(out, rightArm={"roll": 77}, leftArm={"roll": -77})),
        (16, "inoutsine", REST),
    ], "Gura Gura: both arms smashed out to the sides, a wave rising on either side.", ARMS)


# ------------------------------------------------------------------------------------------------------ V: Gekishin

DEEP = p(rightArm=arm(40, -12, 24, -100), leftArm=arm(-60, -14, -14, -20), body={"yaw": -38, "bend": 0})


def gekishin():
    beats = [(0, "linear", REST), (6, "outexpo", DEEP)]
    beats += tremble(DEEP, 8, 100, 2, lambda b, s: p(b, rightArm={"roll": 24 + 3 * s}, body={"roll": 1.5 * s}))
    write_parts("gura_fist_charge", 100, beats, "Gura Gura: Gekishin's bubble gathered on the fist drawn far back, the body coiled.", ARMS)
    coiled = p(DEEP, rightLeg=leg(18, 0, 14), leftLeg=leg(-26, 0, 34))
    hit = p(rightArm=arm(-94, 4, 2, 0), leftArm=arm(16, 0, -16, -50), rightLeg=leg(22, 0, 10), leftLeg=leg(-38, 0, 40),
            body={"yaw": 34, "bend": 5})
    write_parts("gura_gekishin", 10, [
        (0, "constant", coiled),
        (1, "outexpo", hit),
        (4, "outback", p(hit, rightArm={"pitch": -99}, body={"yaw": 38})),
        (10, "inoutsine", REST),
    ], "Gura Gura: Gekishin: the quake driven point-blank into them, lunging.", ALL)


# ------------------------------------------------------------------------------------------------------ B: the Splitter

def split():
    # both fists raised together over the head, then chopped straight down in front (on tick 4, server/GuraMoves.SPLIT_AT, the blade
    # of shattered air is let go along the look), the body upright behind them; arms and body only, so it reads the same in the air
    up = p(rightArm=arm(-168, 4, 14, -34), leftArm=mirror(arm(-168, 4, 14, -34)), body={"bend": -9})
    chop = p(rightArm=arm(-42, -12, 6, 0), leftArm=mirror(arm(-42, -12, 6, 0)), body={"bend": 8})
    write_parts("gura_split", 14, [
        (0, "linear", REST),
        (2, "insine", up),
        (4, "outexpo", chop),
        (7, "outsine", p(chop, rightArm={"pitch": -36}, leftArm={"pitch": -36}, body={"bend": 7})),
        (14, "inoutsine", REST),
    ], "Gura Gura: the Splitter: both fists raised and chopped down, a blade of shattered air sent ahead.", ARMS)


# ------------------------------------------------------------------------------------------------------ End: the ultimate

# the fist cocked high beside the head, the other arm out ahead: the upper arm out to the side and back, the forearm up; the body wound up
# away from the punch, leaning back a little
COCKED = p(rightArm=arm(-88, 64, 10, -100), leftArm=arm(-60, -14, -18, -20), body={"yaw": -24, "bend": -4})


def ultimate():
    beats = [(0, "linear", REST), (8, "outexpo", COCKED)]
    # trembling harder as the bubble grows (server/GuraUltimate.FULL 80), and held so up to its HOLD_MOST 220
    sign = 1
    for t in range(10, 221, 2):
        g = min(1.0, t / 80.0)
        w = 0.6 + 2.4 * g
        beats.append((t, "inoutsine", p(COCKED, rightArm={"roll": 10 + 2.5 * w * sign, "bend": -100 - 1.5 * w * sign},
                                         body={"roll": 0.5 * w * sign, "yaw": -24 - 0.6 * w * sign})))
        sign = -sign
    write_parts("gura_ult_charge", 220, beats,
                "Gura Gura: the ultimate: the right fist cocked back beside the head, the quake bubble swelling on it, trembling harder.", ARMS)
    punch = p(rightArm=arm(-92, 6, 4, -2), leftArm=arm(16, 0, -16, -40), body={"yaw": 36, "bend": 7})
    write_parts("gura_ult_release", 24, [
        (0, "constant", COCKED),
        (2, "outexpo", punch),
        (6, "outback", p(punch, rightArm={"pitch": -84}, body={"yaw": 40, "bend": 8})),
        (14, "outsine", p(punch, rightArm={"pitch": -82}, body={"yaw": 36, "bend": 7})),
        (24, "inoutsine", REST),
    ], "Gura Gura: the ultimate let go: the fist driven out, the ground ahead breaking.", ARMS)
    write_parts("gura_ult_drop", 8, [(0, "constant", COCKED), (8, "inoutsine", REST)],
                "Gura Gura: the ultimate given up before it was full: the fist lowered.", ARMS)


def main():
    kaishin()
    shima()
    kabutowari()
    tsunami()
    gekishin()
    split()
    ultimate()
    names = sorted(n for n in WRITTEN if n.startswith("gura_"))
    java_poses(names, "GuraPoses", "tools/gura_anims.py", "the Gura fruit's animations' keyframes, for the quake bubble on the fist")
    print(f"wrote {len(names)} Gura animations and their poses")


if __name__ == "__main__":
    main()
