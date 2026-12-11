#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.8.6: the common and uncommon fruits' own clips (the owner: "Common fruits and uncommon need some love and improvement, the legs should
not be animated unless needed"). They used the Light, Gear 5 and Haki clips, five of which key the legs; these key the arms and the upper
body only (tools/gura_anims.write_parts: never a leg, never the head, of the body only its turn, side tilt and bend at the waist).

The Bane Bane's legs and punching arm become springs and the Shari Shari's wheels (client/lesser/LesserLimbs draws them in place of the
body's own): the clips only carry the arms and the body round them.

  bane_punch   Spring Punch: the right shoulder driven forward, the arm (a spring, drawn) shot out and held, drawn back.
  bane_coil    Spring Jump and Spring Cannon wound up: bent at the waist, both arms swung back and down as the springs squeeze.
  bane_launch  Spring Jump let go: both arms flung up overhead.
  bane_hop     Spring Hopper, each bound: the arms thrown out to the sides for balance.
  bane_cannon  Spring Cannon in flight: both arms straight overhead (the body is turned head first along its way, so they lead).
  shari_drive  Wheel Drive and Wheel Charge: leant into the ride, one arm back, one forward, swaying as it goes.
  shari_strike Wheel Strike: the right shoulder driven forward, the arm (a whirling wheel, drawn) held out into the foe.
  beri_scatter Berry Scatter: the arms flung wide as the body flies apart.
  bomu_propel  Bomb Propulsion: bent forward, both arms swept back as the blast throws the body on.

Usage: python3 tools/lesser_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gura_anims import ARMS, REST, RIGHT, tremble, write_parts  # noqa: E402
from style_anims import arm, mirror, p  # noqa: E402


def bane():
    cocked = p(rightArm=arm(24, 0, 14, -70), body={"yaw": -16, "bend": 6})
    out = p(rightArm=arm(-90, -6, 6, 0), body={"yaw": 20, "bend": 8})
    write_parts("bane_punch", 10, [
        (0, "linear", REST),
        (1, "insine", cocked),
        (2, "outexpo", out),
        (6, "linear", p(out, rightArm={"pitch": -88})),
        (10, "inoutsine", REST),
    ], "Bane Bane: Spring Punch: the right shoulder driven forward, the arm a spring shot out at the foe and drawn back.", RIGHT)
    coil = p(rightArm=arm(34, 0, 16, -14), leftArm=mirror(arm(34, 0, 16, -14)), body={"bend": 20})
    write_parts("bane_coil", 7, [
        (0, "linear", REST),
        (5, "outsine", coil),
        (7, "linear", p(coil, body={"bend": 24})),
    ], "Bane Bane: Spring Jump or Spring Cannon wound up: bent at the waist, the arms swung back as the springs squeeze.", ARMS, 6)
    # a V overhead, wide of the head (5.8.6: build.py's lint found the first through the head: with the arm raised overhead a + roll
    # swings it in over the head, a - roll out)
    up = p(rightArm=arm(-158, 0, -24, -8), leftArm=mirror(arm(-158, 0, -24, -8)), body={"bend": -6})
    write_parts("bane_launch", 16, [
        (0, "constant", coil),
        (2, "outexpo", up),
        (9, "outsine", p(up, rightArm={"roll": -40}, leftArm={"roll": 40})),
        (16, "inoutsine", REST),
    ], "Bane Bane: Spring Jump let go: both arms flung up overhead as the springs throw the body high.", ARMS)
    wide = p(rightArm=arm(-26, 0, 64, -24), leftArm=mirror(arm(-26, 0, 64, -24)), body={"bend": 8})
    write_parts("bane_hop", 6, [
        (0, "outsine", p(wide, body={"bend": 14})),
        (3, "inoutsine", p(wide, rightArm={"roll": 74}, leftArm={"roll": -74}, body={"bend": 2})),
        (6, "inoutsine", wide),
    ], "Bane Bane: Spring Hopper, a bound: the arms out to the sides for balance.", ARMS, 8)
    lead = p(rightArm=arm(-172, -4, 8, 0), leftArm=mirror(arm(-172, -4, 8, 0)), body={"bend": 0})
    write_parts("bane_cannon", 18, [
        (0, "constant", coil),
        (2, "outexpo", lead),
        (14, "linear", p(lead, rightArm={"roll": 4}, leftArm={"roll": -4})),
        (18, "inoutsine", REST),
    ], "Bane Bane: Spring Cannon: both arms straight overhead, leading the body as it is shot head first.", ARMS)


def shari():
    ride = p(rightArm=arm(42, 0, 14, -12), leftArm=arm(-38, 8, -8, -54), body={"bend": 18, "yaw": 6})
    beats = [(0, "linear", REST), (4, "outsine", ride)]
    beats += tremble(ride, 10, 150, 10, lambda b, s: p(b, body={"roll": 3 * s, "yaw": 6 + 4 * s},
                                                     rightArm={"pitch": 42 + 6 * s}, leftArm={"pitch": -38 + 6 * s}))
    beats.append((160, "inoutsine", REST))
    write_parts("shari_drive", 160, beats, "Shari Shari: Wheel Drive: leant into the ride on the wheels, one arm back, one forward.", ARMS)
    cocked = p(rightArm=arm(28, 0, 12, -80), body={"yaw": -18, "bend": 6})
    out = p(rightArm=arm(-92, -4, 4, -2), leftArm=arm(24, 0, -10, -18), body={"yaw": 22, "bend": 10})
    write_parts("shari_strike", 12, [
        (0, "linear", REST),
        (1, "insine", cocked),
        (2, "outexpo", out),
        (8, "linear", p(out, rightArm={"pitch": -90}, body={"yaw": 18})),
        (12, "inoutsine", REST),
    ], "Shari Shari: Wheel Strike: the right shoulder driven forward, the arm a whirling wheel ground into the foe.", ARMS)


def beri():
    flung = p(rightArm=arm(-46, 0, 84, -6), leftArm=mirror(arm(-46, 0, 84, -6)), body={"bend": -8})
    write_parts("beri_scatter", 12, [
        (0, "linear", REST),
        (2, "outexpo", flung),
        (8, "outsine", p(flung, rightArm={"roll": 92}, leftArm={"roll": -92})),
        (12, "inoutsine", REST),
    ], "Beri Beri: Berry Scatter: the arms flung wide as the body flies apart.", ARMS)


def bomu():
    swept = p(rightArm=arm(52, 0, 22, -6), leftArm=mirror(arm(52, 0, 22, -6)), body={"bend": 26})
    write_parts("bomu_propel", 18, [
        (0, "linear", REST),
        (2, "outexpo", swept),
        (12, "outsine", p(swept, body={"bend": 20})),
        (18, "inoutsine", REST),
    ], "Bomu Bomu: Bomb Propulsion: bent forward, both arms swept back as the blast throws the body on.", ARMS)


def main():
    bane()
    shari()
    beri()
    bomu()
    print("lesser_anims: 9 clips written")


if __name__ == "__main__":
    main()
