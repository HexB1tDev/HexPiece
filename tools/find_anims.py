#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The movements that go with the sea's small finds (find/FindRules): the Impact Dial held up to a blow, taking it, and giving it back, and the
Seastone Cuffs snapped onto somebody's wrists.

Writes src/main/resources/assets/hexhaki/player_animation/find_<move>.json. No clip keys a head or a leg, and the trunk leans no more than a
few degrees. The first person's hand moves are style/HandMoves' of the same names.

Usage: python3 tools/find_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gura_anims import ARMS, REST, write_parts  # noqa: E402
from style_anims import arm, p  # noqa: E402

GUARD = 24  # find/FindRules.GUARD


def dial():
    up = p(rightArm=arm(-84, -14, 0, -30), leftArm=arm(8, 0, -12, -34), body={"yaw": -14, "bend": 2})
    write_parts("find_dial_raise", GUARD, [
        (0, "linear", REST),
        (3, "outcubic", up),
        (GUARD - 4, "inoutsine", p(up, rightArm=arm(-80, -16, 0, -36), body={"yaw": -12})),
        (GUARD, "inoutsine", REST),
    ], "Impact Dial: the shell held out to a blow.", ARMS)
    knocked = p(rightArm=arm(-72, -30, 0, -78), leftArm=arm(16, 0, -20, -42), body={"yaw": 16, "bend": -4})
    write_parts("find_dial_take", 14, [
        (0, "linear", up),
        (2, "outcubic", knocked),
        (6, "inoutsine", p(knocked, rightArm=arm(-70, -26, 0, -70), body={"yaw": 12, "bend": -2})),
        (14, "inoutsine", REST),
    ], "Impact Dial: a blow going into the shell, the arm driven back by it.", ARMS)
    coil = p(rightArm=arm(-46, -34, 0, -104), leftArm=arm(-34, 12, -6, -36), body={"yaw": 24, "bend": 4})
    out = p(rightArm=arm(-90, -4, 0, -4), leftArm=arm(22, 0, -18, -56), body={"yaw": -26, "bend": 5})
    write_parts("find_dial_blast", 20, [
        (0, "linear", REST),
        (2, "outsine", coil),
        (4, "outcubic", out),
        (6, "outsine", p(out, rightArm=arm(-99, -6, 0, -18), body={"yaw": -18, "bend": -5})),
        (12, "inoutsine", p(out, rightArm=arm(-92, -8, 0, -18), body={"yaw": -16, "bend": 0})),
        (20, "inoutsine", REST),
    ], "Impact Dial: the blow given back out of the open palm, the arm kicked up by it.", ARMS)


def cuffs():
    wide = p(rightArm=arm(-58, 34, 0, -24), leftArm=arm(-46, -24, 0, -28), body={"yaw": 10, "bend": 3})
    shut = p(rightArm=arm(-66, -22, 0, -22), leftArm=arm(-60, 22, 0, -26), body={"yaw": -8, "bend": 7})
    write_parts("find_cuffs_snap", 14, [
        (0, "linear", REST),
        (2, "outsine", wide),
        (4, "outcubic", shut),
        (7, "outsine", p(shut, rightArm=arm(-58, -26, 0, -40), leftArm=arm(-52, 26, 0, -44), body={"yaw": -4, "bend": 2})),
        (14, "inoutsine", REST),
    ], "Seastone Cuffs: both hands clap the bands round somebody's wrists and pull the chain taut.", ARMS)


def main():
    dial()
    cuffs()
    print("wrote the finds' four animations")


if __name__ == "__main__":
    main()
