#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Horo Horo no Mi's animations, made for it.

Writes src/main/resources/assets/hexhaki/player_animation/horo_<move>.json: a ghost let go off the open palm (negative), one after another
off a hand held out (stream, lower), four little ones let out of the folded arms like doves (mini), the fingers snapped to make them burst
(snap), the giant blown up between the hands and nudged off (gather, toku), the spirit slipping out of the body and back into it (leave,
home), the arms opened wide for the watchers (network). Every beat lands on the tick server/HoroMoves lands it. No clip keys a leg, nor
the body's place or pitch (tools/gura_anims.write_parts), never the head. These bodies have no waist, so nobody stoops: the back bends a
few degrees at the most.

Usage: python3 tools/horo_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gura_anims import ARMS, REST, tremble, write_parts  # noqa: E402
from style_anims import WRITTEN, arm, p  # noqa: E402

# the right palm out ahead, the left hand lifted lightly out of the way
SENT = p(rightArm=arm(-92, -4, 2, -4), leftArm=arm(-14, 0, -16, -36), body={"yaw": 16, "bend": 1})
# the arms folded over the chest, elbows ahead
FOLDED = p(rightArm=arm(-62, -34, -4, -78), leftArm=arm(-56, 34, 4, -80), body={"yaw": 0, "bend": 5})
# the hands round something in front of the chest
ROUND = p(rightArm=arm(-74, -26, 6, -34), leftArm=arm(-74, 26, -6, -34), body={"yaw": 0, "bend": 3})


def negative():
    write_parts("horo_negative", 14, [
        (0, "linear", REST),
        (1, "outsine", p(rightArm=arm(-66, -34, 0, -86), leftArm=arm(-8, 0, -10, -20), body={"yaw": -14, "bend": 2})),
        (3, "outexpo", SENT),
        (7, "outsine", p(SENT, rightArm={"pitch": -104, "bend": -18, "yaw": 2}, body={"yaw": 9, "bend": -3})),
        (14, "inoutsine", REST),
    ], "Horo Horo: Negative Hollow: a ghost let go off the open palm.", ARMS)


def stream():
    # one leaves every six ticks from tick 6 of the hold (four after the first): the palm nudges each of them off
    held = p(SENT, rightArm={"pitch": -90, "bend": -14}, body={"yaw": 12, "bend": 0})
    beats = [(0, "outsine", held)]
    for k in range(4):
        t = 6 * k
        beats += [(t + 1, "outexpo", p(held, rightArm={"pitch": -93, "bend": -2}, body={"yaw": 17})),
                  (t + 4, "inoutsine", p(held, rightArm={"pitch": -99, "bend": -26, "roll": 6}, body={"yaw": 10, "bend": -2}))]
    beats.append((30, "inoutsine", held))
    write_parts("horo_stream", 30, beats, "Horo Horo: Negative Hollow held: one ghost after another nudged off the palm.", ARMS)
    write_parts("horo_lower", 10, [
        (0, "constant", held),
        (2, "outsine", p(held, rightArm={"pitch": -108, "bend": -30, "roll": 10}, body={"yaw": 4, "bend": -4})),
        (10, "inoutsine", REST),
    ], "Horo Horo: Negative Hollow let go: the hand lifted off and lowered.", ARMS)


def mini():
    out = p(rightArm=arm(-112, 0, 46, -14), leftArm=arm(-112, 0, -46, -14), body={"yaw": 0, "bend": -8})
    write_parts("horo_mini", 16, [
        (0, "linear", REST),
        (2, "outsine", FOLDED),
        (4, "outexpo", out),
        (9, "outsine", p(out, rightArm={"pitch": -102, "roll": 56, "bend": -6}, leftArm={"pitch": -102, "roll": -56, "bend": -6}, body={"bend": -5})),
        (16, "inoutsine", REST),
    ], "Horo Horo: Mini Hollow: four little ghosts let out of the folded arms.", ARMS)


def snap():
    up = p(rightArm=arm(-108, -8, 14, -74), leftArm=arm(-10, 0, -12, -26), body={"yaw": -6, "bend": -2})
    write_parts("horo_snap", 12, [
        (0, "linear", REST),
        (1, "outsine", up),
        (2, "outexpo", p(up, rightArm={"pitch": -118, "roll": 22, "bend": -46}, body={"yaw": 6, "bend": -4})),
        (6, "outsine", p(up, rightArm={"pitch": -112, "roll": 20, "bend": -54}, body={"yaw": 4, "bend": -3})),
        (12, "inoutsine", REST),
    ], "Horo Horo: the fingers snapped: the ghosts burst.", ARMS)


def toku():
    wide = p(rightArm=arm(-78, 6, 26, -30), leftArm=arm(-78, -6, -26, -30), body={"yaw": 0, "bend": -6})
    beats = [(0, "linear", REST), (2, "outsine", ROUND)]
    beats += [(5, "outsine", p(wide, rightArm={"roll": 12, "bend": -36}, leftArm={"roll": -12, "bend": -36}, body={"bend": -2})), (8, "outback", wide)]
    beats += [(10, "insine", p(rightArm=arm(-58, 4, 16, -78), leftArm=arm(-58, -4, -16, -78), body={"yaw": 0, "bend": -7})),
              (12, "outexpo", p(rightArm=arm(-92, -8, 4, -2), leftArm=arm(-92, 8, -4, -2), body={"yaw": 0, "bend": 5})),
              (17, "outsine", p(rightArm=arm(-86, -4, 6, -10), leftArm=arm(-86, 4, -6, -10), body={"yaw": 0, "bend": 2})), (23, "inoutsine", REST)]
    write_parts("horo_toku", 23, beats, "Horo Horo: Toku Hollow: a giant blown up between the hands and nudged off.", ARMS)


def leave():
    loose = p(rightArm=arm(-36, 0, 34, -20), leftArm=arm(-36, 0, -34, -20), body={"yaw": 0, "bend": -9})
    write_parts("horo_leave", 18, [
        (0, "linear", REST),
        (2, "outsine", FOLDED),
        (5, "outexpo", loose),
        (11, "outsine", p(loose, rightArm={"pitch": -20, "roll": 26}, leftArm={"pitch": -20, "roll": -26}, body={"bend": -6})),
        (18, "inoutsine", REST),
    ], "Horo Horo: Astral Projection: the spirit slipping out of the body.", ARMS)
    write_parts("horo_home", 13, [
        (0, "constant", p(loose, body={"bend": -7})),
        (3, "outexpo", p(FOLDED, body={"bend": 6})),
        (6, "outsine", p(rightArm=arm(-30, -8, 8, -40), leftArm=arm(-30, 8, -8, -40), body={"yaw": 0, "bend": -3})),
        (13, "inoutsine", REST),
    ], "Horo Horo: Astral Projection: the spirit back in its body.", ARMS)


def network():
    wide = p(rightArm=arm(-64, 0, 72, -10), leftArm=arm(-64, 0, -72, -10), body={"yaw": 0, "bend": -7})
    beats = [(0, "linear", REST), (3, "outsine", p(FOLDED, body={"bend": 6})), (6, "outexpo", wide)]
    beats += tremble(wide, 9, 15, 3, lambda b, s: p(b, rightArm={"pitch": -64 + 2.0 * s}, leftArm={"pitch": -64 - 2.0 * s}))
    beats.append((22, "inoutsine", REST))
    write_parts("horo_network", 22, beats, "Horo Horo: Ghost Network: the arms opened wide, the watchers going out.", ARMS)


def main():
    negative()
    stream()
    mini()
    snap()
    toku()
    leave()
    network()
    print("horo_anims:", ", ".join(n for n in WRITTEN if n.startswith("horo_")))


if __name__ == "__main__":
    main()
