#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Kuku Kuku no Mi's animations: a cook's movements, each its own.

Writes src/main/resources/assets/hexhaki/player_animation/kuku_<move>.json and their keyframes for client/npc/KukuPoses (StylePoser samples
them: the dish in the hand and the flare off it are drawn where the clip has the hand). No clip keys a head or a leg, and the trunk leans no more
than a few degrees: Food Conversion tosses what the right hand holds as if it lay in a pan, the empty hand's flare is swept across from
hip to shoulder, Emergency Meal brings the left hand to the mouth three times, and Quick Feast calls the dome down with a raised arm and opens
both arms as it blows off.

Usage: python3 tools/kuku_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gura_anims import ARMS, REST, write_parts  # noqa: E402
from style_anims import WRITTEN, arm, java_poses, mirror, p  # noqa: E402

# when the pan is tossed (server/KukuKit.TOSS), the bites (BITES), the dome landing and blown open (kuku/KukuArt.FALL, SHUT)
TOSS = 7
BITES = (8, 13, 18)
LANDS = 7
OPENS = 18


def convert():
    hold = p(rightArm=arm(-48, -10, 0, -34), leftArm=arm(-22, 14, -8, -46), body={"yaw": 6, "bend": 3})
    dip = p(rightArm=arm(-30, -8, 0, -30), leftArm=arm(-34, 18, -10, -50), body={"yaw": 9, "bend": 6})
    toss = p(rightArm=arm(-104, -6, 0, -28), leftArm=arm(-52, 10, -34, -40), body={"yaw": -6, "bend": -4})
    write_parts("kuku_convert", 20, [
        (0, "linear", REST),
        (2, "outsine", hold),
        (4, "outsine", dip),
        (TOSS, "outcubic", toss),
        (12, "inoutsine", p(toss, rightArm=arm(-92, -8, 0, -34), leftArm=arm(-46, 12, -28, -44))),
        (20, "inoutsine", REST),
    ], "Kuku Kuku: Food Conversion: what the hand holds dipped and tossed like a pan, dishes leaping out of the flare.", ARMS)


def sweep():
    coil = p(rightArm=arm(-52, -58, 0, -64), leftArm=arm(12, 0, -14, -40), body={"yaw": -22, "bend": 3})
    out = p(rightArm=arm(-88, 44, 0, -6), leftArm=arm(26, 0, -20, -52), body={"yaw": 20, "bend": -2})
    write_parts("kuku_sweep", 18, [
        (0, "linear", REST),
        (3, "outsine", coil),
        (7, "outcubic", out),
        (12, "outsine", p(out, rightArm=arm(-80, 50, 4, -14), body={"yaw": 16})),
        (18, "inoutsine", REST),
    ], "Kuku Kuku: Food Conversion with nothing in hand: the flare swept across in front, whatever flies into it cooked.", ARMS)


def meal():
    # the left hand's: its yaw is inward when positive
    served = p(leftArm=arm(-58, 12, -4, -58), rightArm=arm(-6, 0, 5, -10), body={"yaw": 4})
    mouth = p(leftArm=arm(-84, 34, 0, -92), rightArm=arm(-4, 0, 6, -12), body={"yaw": 8, "bend": -2})
    away = p(leftArm=arm(-68, 26, 0, -84), rightArm=arm(-4, 0, 6, -12), body={"yaw": 6, "bend": 1})
    beats = [(0, "linear", REST), (4, "outsine", served)]
    for k, tick in enumerate(BITES):
        beats.append((tick, "insine" if k else "inoutsine", mouth))
        beats.append((tick + 2, "outsine", away))
    beats.append((24, "outsine", p(leftArm=arm(-30, 8, -20, -30), rightArm=arm(-4, 0, 6, -12), body={"bend": -4})))
    beats.append((30, "inoutsine", REST))
    write_parts("kuku_meal", 30, beats, "Kuku Kuku: Emergency Meal: a dish cooked in the left hand and eaten in three bites.", ARMS)


def feast():
    high = p(rightArm=arm(-168, 0, -6, -8), leftArm=arm(24, 0, -14, -58), body={"yaw": 5, "bend": -5})
    down = p(rightArm=arm(-58, -8, 0, -14), leftArm=arm(26, 0, -16, -62), body={"yaw": -8, "bend": 7})
    open_right = arm(-64, 58, 0, -18)
    shown = p(rightArm=open_right, leftArm=mirror(open_right), body={"yaw": 0, "bend": -6})
    write_parts("kuku_feast", 36, [
        (0, "linear", REST),
        (3, "outsine", high),
        (LANDS, "incubic", down),
        (OPENS - 2, "linear", p(down, rightArm=arm(-52, -14, 0, -30), body={"yaw": -10, "bend": 8})),
        (OPENS + 2, "outcubic", shown),
        (28, "inoutsine", p(shown, rightArm=arm(-58, 54, 2, -24), leftArm=mirror(arm(-58, 54, 2, -24)), body={"bend": -4})),
        (36, "inoutsine", REST),
    ], "Kuku Kuku: Quick Feast: the dome called down with a raised arm, both arms opened as it blows off the feast.", ARMS)


def main():
    convert()
    sweep()
    meal()
    feast()
    names = sorted(n for n in WRITTEN if n.startswith("kuku_"))
    java_poses(names, "KukuPoses", "tools/kuku_anims.py", "the Kuku fruit's animations' keyframes, for the dish and the flare in the hand")
    print(f"wrote {len(names)} Kuku animations and their poses")


if __name__ == "__main__":
    main()
