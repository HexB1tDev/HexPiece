#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Jiki Jiki no Mi's animations, made for it.

Writes src/main/resources/assets/hexhaki/player_animation/jiki_<move>.json: the scrap arm levelled and kicking as each of three saws leaves
its palm (open), flung out and pulled back to call them home (call), held
out to take them in again (catch), the ball of scrap thrown overarm (lob), both hands clapped shut to draw
the dynamo in and flung open as it goes off (crush), the fist shot off the arm (punch), the arm yanked back with whoever the fist has caught
(grab), the body rocked as the fist is back on (join). Every beat lands on the tick jiki/ForgeClock has for it. The scrap arm rides the
right arm of these clips (jiki/ScrapArt). The cannon's clips, the boots' flight and the rest pose are the pack's (tools/jiki_bake.py). No
clip keys a leg, nor the body's place or pitch (tools/gura_anims.write_parts), never the head. These bodies have no waist, so nobody
stoops: the back bends a few degrees at the most.

Usage: python3 tools/jiki_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gura_anims import ARMS, REST, tremble, write_parts  # noqa: E402
from style_anims import WRITTEN, arm, p  # noqa: E402

# the scrap arm levelled along the look, the left hand up under it to hold it steady
LEVEL = p(rightArm=arm(-90, -2, 2, -3), leftArm=arm(-66, 34, 2, -46), body={"yaw": 9, "bend": -1})
# the arm with no fist on it, held out after it
AWAY = p(rightArm=arm(-86, -2, 3, -6), leftArm=arm(-64, 36, 2, -52), body={"yaw": 8, "bend": 1})


def kick(base, k):
    return p(base, rightArm={"pitch": -90 - 9 * k, "bend": -3 - 13 * k}, leftArm={"pitch": -66 - 6 * k}, body={"yaw": 9 - 5 * k, "bend": -1 - 3 * k})


def saws():
    beats = [(0, "linear", REST),
             (3, "outsine", p(rightArm=arm(-58, -6, 6, -66), leftArm=arm(-34, 16, -6, -40), body={"yaw": -12, "bend": 2})),
             (6, "outexpo", LEVEL)]
    for k, t in enumerate((7, 11, 15)):
        beats += [(t + 1, "outexpo", kick(LEVEL, 1.0)), (t + 3.5, "inoutsine", LEVEL)]
    beats.append((22, "inoutsine", REST))
    write_parts("jiki_open", 22, beats, "Jiki Jiki: Saw Barrage: three saws out of the split palm.", ARMS)


def call():
    out = p(rightArm=arm(-94, 8, 6, -4), leftArm=arm(-16, 0, -16, -34), body={"yaw": 15, "bend": 1})
    pull = p(rightArm=arm(-62, -16, 6, -98), leftArm=arm(-24, 0, -18, -30), body={"yaw": -12, "bend": -5})
    write_parts("jiki_call", 14, [
        (0, "linear", REST),
        (2, "outexpo", out),
        (5, "outback", pull),
        (9, "outsine", p(pull, rightArm={"bend": -88}, body={"yaw": -9, "bend": -3})),
        (14, "inoutsine", REST),
    ], "Jiki Jiki: iron called home to the arm.", ARMS)


def catch():
    out = p(rightArm=arm(-88, 2, 4, -5), leftArm=arm(-12, 0, -14, -32), body={"yaw": 11, "bend": 0})
    beats = [(0, "linear", REST), (3, "outsine", out)]
    for t in (5, 9, 13):
        beats += [(t + 1, "outexpo", p(out, rightArm={"pitch": -84, "bend": -30}, body={"yaw": 5, "bend": -4})), (t + 3, "inoutsine", out)]
    beats.append((20, "inoutsine", REST))
    write_parts("jiki_catch", 20, beats, "Jiki Jiki: the arm held out as the saws come home to it.", ARMS)


def lob():
    write_parts("jiki_lob", 16, [
        (0, "linear", REST),
        (4, "outsine", p(rightArm=arm(-172, 4, -10, -64), leftArm=arm(-62, 8, -2, -16), body={"yaw": -18, "bend": -7})),
        (5, "insine", p(rightArm=arm(-176, 4, -10, -70), leftArm=arm(-62, 8, -2, -16), body={"yaw": -19, "bend": -8})),
        (7, "outexpo", p(rightArm=arm(-84, -8, 2, -4), leftArm=arm(-14, 0, -14, -40), body={"yaw": 18, "bend": 7})),
        (10, "outsine", p(rightArm=arm(-54, -14, 2, -10), leftArm=arm(-8, 0, -14, -34), body={"yaw": 20, "bend": 6})),
        (16, "inoutsine", REST),
    ], "Jiki Jiki: Scrap Dynamo: a ball of scrap thrown overarm.", ARMS)


def crush():
    apart = p(rightArm=arm(-84, 6, 34, -22), leftArm=arm(-84, -6, -34, -22), body={"yaw": 0, "bend": -5})
    shut = p(rightArm=arm(-78, -30, 4, -26), leftArm=arm(-78, 30, -4, -26), body={"yaw": 0, "bend": 5})
    beats = [(0, "linear", REST), (2, "outsine", apart), (4, "outexpo", shut)]
    beats += tremble(shut, 5, 7, 1, lambda b, s: p(b, rightArm={"pitch": -78 + 2.5 * s}, leftArm={"pitch": -78 - 2.5 * s}))
    beats += [(8.5, "outexpo", p(rightArm=arm(-70, 8, 58, -8), leftArm=arm(-70, -8, -58, -8), body={"yaw": 0, "bend": -8})),
              (12, "outsine", p(rightArm=arm(-60, 6, 46, -12), leftArm=arm(-60, -6, -46, -12), body={"yaw": 0, "bend": -5})),
              (18, "inoutsine", REST)]
    write_parts("jiki_crush", 18, beats, "Jiki Jiki: Scrap Dynamo drawn in between the hands, and off.", ARMS)


def held(base, first, last, step):
    return tremble(base, first, last, step, lambda b, s: p(b, rightArm={"pitch": b["rightArm"]["pitch"] + 1.4 * s}, body={"bend": b["body"]["bend"] + 0.6 * s}))


def punch():
    beats = [(0, "linear", REST),
             (4, "outsine", p(rightArm=arm(-46, 4, 12, -104), leftArm=arm(-78, 10, 0, -14), body={"yaw": -22, "bend": -2})),
             (5, "insine", p(rightArm=arm(-44, 4, 13, -108), leftArm=arm(-78, 10, 0, -14), body={"yaw": -24, "bend": -3})),
             (7, "outexpo", p(rightArm=arm(-92, -6, 1, 0), leftArm=arm(-20, 0, -12, -78), body={"yaw": 22, "bend": 6})),
             (9, "outsine", p(rightArm=arm(-108, -4, 2, -10), leftArm=arm(-30, 4, -10, -66), body={"yaw": 10, "bend": -7})),
             (14, "inoutsine", AWAY)]
    beats += held(AWAY, 17, 77, 3)
    beats.append((80, "inoutsine", AWAY))
    write_parts("jiki_punch", 80, beats, "Jiki Jiki: Rocket Fist: the fist shot off the arm, the arm held out after it.", ARMS)


def grab():
    pull = p(rightArm=arm(-74, -10, 5, -52), leftArm=arm(-60, 34, 0, -66), body={"yaw": -8, "bend": -6})
    beats = [(0, "constant", AWAY),
             (2, "outexpo", p(rightArm=arm(-96, 4, 2, 0), leftArm=arm(-22, 0, -14, -50), body={"yaw": 18, "bend": 5})),
             (6, "outback", pull)]
    beats += held(pull, 9, 57, 3)
    beats.append((60, "inoutsine", pull))
    write_parts("jiki_grab", 60, beats, "Jiki Jiki: Rocket Fist shut on somebody, the arm pulling them in.", ARMS)


def join():
    write_parts("jiki_join", 12, [
        (0, "constant", AWAY),
        (1, "outexpo", p(rightArm=arm(-66, -4, 6, -66), leftArm=arm(-40, 10, -8, -44), body={"yaw": -13, "bend": -7})),
        (5, "outback", p(rightArm=arm(-96, -10, 4, -76), leftArm=arm(-20, 0, -10, -30), body={"yaw": -4, "bend": -2})),
        (12, "inoutsine", REST),
    ], "Jiki Jiki: the fist back on its arm.", ARMS)


def main():
    saws()
    call()
    catch()
    lob()
    crush()
    punch()
    grab()
    join()
    print("jiki_anims:", ", ".join(n for n in WRITTEN if n.startswith("jiki_")))


if __name__ == "__main__":
    main()
