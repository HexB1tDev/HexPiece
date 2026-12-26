#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Beri Beri no Mi's animations.

Writes src/main/resources/assets/hexhaki/player_animation/beri_<move>.json: the body drawing itself in before it comes apart (split), whole
again out of the clap with the chest out and the arms thrown open (clap), out of a dodge (scatter), and both arms thrust out as their balls
leave them one after another (strike). While the body is balls it is not drawn (client/beri/BeriFx); these are what is seen before and after.
Every beat lands on the tick server/BeriKit lands it. No clip keys a leg, nor the body's place or pitch (tools/gura_anims.write_parts),
never the head, and nobody stoops: the back bends a few degrees at the most.

Usage: python3 tools/beri_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gura_anims import ARMS, REST, write_parts  # noqa: E402
from style_anims import WRITTEN, arm, p  # noqa: E402

# the arms wrapped close round the chest, elbows out ahead
WRAPPED = p(rightArm=arm(-58, -30, -8, -82), leftArm=arm(-58, 30, 8, -82), body={"yaw": 0, "bend": 5})
# thrown open, the chest out
OPEN = p(rightArm=arm(-38, 0, 74, -16), leftArm=arm(-38, 0, -74, -16), body={"yaw": 0, "bend": -8})
# both arms straight out ahead, fists level with the shoulders
OUT = p(rightArm=arm(-90, 0, 0, -3), leftArm=arm(-90, 0, 0, -3), body={"yaw": 0, "bend": 2})


def split():
    write_parts("beri_split", 12, [
        (0, "linear", REST),
        (2, "outsine", WRAPPED),
        (3, "outexpo", OPEN),
        (7, "outsine", p(OPEN, rightArm={"roll": 66}, leftArm={"roll": -66}, body={"bend": -5})),
        (12, "inoutsine", REST),
    ], "Beri Beri: Body Separation: the arms wrapped close, then thrown open as the body bursts into balls.", ARMS)


def clap():
    write_parts("beri_clap", 14, [
        (0, "constant", p(WRAPPED, body={"bend": 6})),
        (2, "outexpo", OPEN),
        (4, "outsine", p(OPEN, rightArm={"pitch": -34, "roll": 80, "bend": -8}, leftArm={"pitch": -34, "roll": -80, "bend": -8}, body={"bend": -9})),
        (8, "outsine", p(OPEN, rightArm={"pitch": -26, "roll": 54}, leftArm={"pitch": -26, "roll": -54}, body={"bend": -4})),
        (14, "inoutsine", REST),
    ], "Beri Beri: Body Separation: every ball slammed back into its place, the arms thrown open out of the clap.", ARMS)


def scatter():
    write_parts("beri_scatter", 14, [
        (0, "linear", REST),
        (6, "linear", REST),
        (8, "outexpo", p(OPEN, rightArm={"roll": 52, "bend": -26}, leftArm={"roll": -52, "bend": -26}, body={"bend": -4})),
        (14, "inoutsine", REST),
    ], "Beri Beri: Scatter Dodge: whole again out of the last bounce, the arms opened for balance.", ARMS)


def strike():
    # the balls leave right, left, right ... every other tick from tick 3: each one's shoulder is thrown after it
    beats = [
        (0, "linear", REST),
        (1, "outsine", p(rightArm=arm(-52, 6, 12, -74), leftArm=arm(-52, -6, -12, -74), body={"yaw": 0, "bend": -4})),
        (2, "outexpo", OUT),
    ]
    for k in range(6):
        side = -1 if k % 2 == 0 else 1
        beats.append((3 + 2 * k, "outexpo", p(OUT, body={"yaw": 9 * side, "bend": 1})))
    beats += [(16, "inoutsine", p(rightArm=arm(-52, 0, 8, -12), leftArm=arm(-52, 0, -8, -12), body={"yaw": 0, "bend": -1})), (20, "inoutsine", REST)]
    write_parts("beri_strike", 20, beats, "Beri Beri: Sphere Strike: both arms thrust out, a shoulder thrown after each ball that leaves.", ARMS)


def main():
    split()
    clap()
    scatter()
    strike()
    print("beri_anims:", ", ".join(n for n in WRITTEN if n.startswith("beri_")))


if __name__ == "__main__":
    main()
