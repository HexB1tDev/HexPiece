#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Uo Uo no Mi's human-form animations, made for it.

Writes src/main/resources/assets/hexhaki/player_animation/uo_<move>.json: the right palm driven out twice and both palms a third time, a
blast of air off each (air_pressure); the chest opened and the arms thrown back as the fire leaves the mouth, held against its push while
it burns (blast_breath); the right arm swung up and swept across to raise the tornado (wind_force), its hand held out at it and shut to
burst it (burst); the arms gathered in and flung open and up as the embers leave the mouth (embers), one arm raised and brought down at the
place they are all sent to (send). Every beat lands on the tick the server has for it (dragon/UoRules.AIR_BEATS, server/UoMoves'
BREATH_AT, SWIPE_AT, EMBERS_AT). No clip keys a leg, nor the body's place or pitch (tools/gura_anims.write_parts), never the head: the
look is always the player's own. These bodies have no waist, so nobody stoops: the back bends a few degrees at the most.

Usage: python3 tools/uo_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gura_anims import ARMS, REST, write_parts  # noqa: E402
from style_anims import arm, p  # noqa: E402

AIR_BEATS = (4, 7, 11)
BREATH_AT = 7
BREATH_LIFE = 30
SWIPE_AT = 6
EMBERS_AT = 8


def air_pressure():
    side = arm(22, 0, -10, -58)
    drawn = p(rightArm=arm(18, 0, 12, -104), leftArm=side, body={"yaw": -20, "bend": 1})
    out = p(rightArm=arm(-91, -5, 2, 0), leftArm=side, body={"yaw": 20, "bend": 2})
    again = p(rightArm=arm(-30, 0, 10, -104), leftArm=side, body={"yaw": -12, "bend": 1})
    both = p(rightArm=arm(24, 0, 14, -108), leftArm=arm(24, 0, -14, -108), body={"yaw": 0, "bend": -7})
    last = p(rightArm=arm(-92, -13, 0, 0), leftArm=arm(-92, 13, 0, 0), body={"yaw": 0, "bend": 6})
    a, b, c = AIR_BEATS
    write_parts("uo_air_pressure", 20, [
        (0, "linear", REST),
        (2.5, "outsine", drawn),
        (a, "outexpo", out),
        (a + 0.8, "outsine", p(out, rightArm={"pitch": -86, "bend": -10}, body={"yaw": 16, "bend": 0})),
        (b - 1, "inoutsine", again),
        (b, "outexpo", out),
        (b + 0.8, "outsine", p(out, rightArm={"pitch": -86, "bend": -10}, body={"yaw": 16, "bend": 0})),
        (c - 1.2, "inoutsine", both),
        (c, "outexpo", last),
        (c + 1, "outback", p(last, rightArm={"pitch": -88, "bend": -8}, leftArm={"pitch": -88, "bend": -8}, body={"bend": 3})),
        (15, "outsine", p(last, rightArm={"pitch": -84, "bend": -12}, leftArm={"pitch": -84, "bend": -12}, body={"bend": 2})),
        (20, "inoutsine", REST),
    ], "Uo Uo: Air Pressure: a palm, a palm, both palms.", ARMS)


def blast_breath():
    drawn = p(rightArm=arm(12, 0, 20, -34), leftArm=arm(12, 0, -20, -34), body={"yaw": 0, "bend": -7})
    thrown = p(rightArm=arm(38, 0, 30, -26), leftArm=arm(38, 0, -30, -26), body={"yaw": 0, "bend": 7})
    beats = [(0, "linear", REST), (4, "outsine", drawn),
             (BREATH_AT - 1, "insine", p(drawn, rightArm={"pitch": 16, "roll": 26}, leftArm={"pitch": 16, "roll": -26}, body={"bend": -9})),
             (BREATH_AT, "outexpo", thrown)]
    # its push against the body while it burns, less and less
    t, sign = BREATH_AT + 2, 1
    while t < BREATH_AT + BREATH_LIFE - 5:
        k = 1.0 - (t - BREATH_AT) / (BREATH_LIFE + 4.0)
        beats.append((t, "inoutsine", p(thrown, rightArm={"pitch": 34 + 4 * sign * k, "roll": 28 + 2 * sign * k}, leftArm={"pitch": 34 - 4 * sign * k, "roll": -28 + 2 * sign * k},
                                        body={"bend": 5 + 1.6 * sign * k, "yaw": 1.2 * sign * k})))
        t += 2
        sign = -sign
    beats += [(BREATH_AT + BREATH_LIFE - 3, "inoutsine", p(thrown, rightArm={"pitch": 22, "roll": 20}, leftArm={"pitch": 22, "roll": -20}, body={"bend": 3})),
              (BREATH_AT + BREATH_LIFE + 4, "inoutsine", REST)]
    write_parts("uo_blast_breath", BREATH_AT + BREATH_LIFE + 4, beats, "Uo Uo: Blast Breath: the chest opened, the fire thrown out of the mouth.", ARMS)


def wind_force():
    write_parts("uo_wind_force", 17, [
        (0, "linear", REST),
        (3.5, "outsine", p(rightArm=arm(-112, 34, 26, -26), leftArm=arm(-30, 10, -12, -34), body={"yaw": -30, "bend": -5})),
        (5, "insine", p(rightArm=arm(-116, 40, 28, -22), leftArm=arm(-26, 10, -14, -32), body={"yaw": -34, "bend": -6})),
        (SWIPE_AT, "outexpo", p(rightArm=arm(-88, -30, 2, 0), leftArm=arm(20, 0, -18, -44), body={"yaw": 26, "bend": 4})),
        (8, "outback", p(rightArm=arm(-82, -44, 2, -6), leftArm=arm(26, 0, -18, -48), body={"yaw": 34, "bend": 5})),
        (11, "outsine", p(rightArm=arm(-78, -42, 2, -12), leftArm=arm(22, 0, -16, -44), body={"yaw": 30, "bend": 4})),
        (17, "inoutsine", REST),
    ], "Uo Uo: Wind Force: the arm swept across, a tornado raised by it.", ARMS)


def burst():
    out = p(rightArm=arm(-92, -4, 2, 0), leftArm=arm(14, 0, -12, -40), body={"yaw": 16, "bend": 1})
    write_parts("uo_burst", 13, [
        (0, "linear", REST),
        (2, "outexpo", out),
        (3.5, "outexpo", p(rightArm=arm(-66, -12, 6, -86), leftArm=arm(18, 0, -14, -46), body={"yaw": -6, "bend": -4})),
        (7, "outsine", p(rightArm=arm(-64, -12, 6, -80), leftArm=arm(16, 0, -14, -44), body={"yaw": -4, "bend": -3})),
        (13, "inoutsine", REST),
    ], "Uo Uo: the hand held out at the tornado, and shut.", ARMS)


def embers():
    write_parts("uo_embers", 24, [
        (0, "linear", REST),
        (5, "outsine", p(rightArm=arm(-46, -26, 4, -96), leftArm=arm(-46, 26, -4, -96), body={"yaw": 0, "bend": 7})),
        (7, "insine", p(rightArm=arm(-42, -28, 4, -102), leftArm=arm(-42, 28, -4, -102), body={"yaw": 0, "bend": 9})),
        (EMBERS_AT, "outexpo", p(rightArm=arm(-138, 34, 0, -12), leftArm=arm(-138, -34, 0, -12), body={"yaw": 0, "bend": -8})),
        (10, "outback", p(rightArm=arm(-146, 38, 0, -14), leftArm=arm(-146, -38, 0, -14), body={"yaw": 0, "bend": -9})),
        (16, "inoutsine", p(rightArm=arm(-140, 36, 0, -18), leftArm=arm(-140, -36, 0, -18), body={"yaw": 0, "bend": -7})),
        (24, "inoutsine", REST),
    ], "Uo Uo: Dragon Embers: the arms flung open and up, fire thrown at the sky.", ARMS)


def send():
    down = p(rightArm=arm(-80, -6, 2, 0), leftArm=arm(24, 0, -14, -46), body={"yaw": 20, "bend": 5})
    write_parts("uo_send", 14, [
        (0, "linear", REST),
        (3, "outsine", p(rightArm=arm(-166, 6, -4, -16), leftArm=arm(-14, 0, -12, -36), body={"yaw": -12, "bend": -6})),
        (5, "outexpo", down),
        (6.5, "outback", p(down, rightArm={"pitch": -74}, body={"yaw": 22, "bend": 6})),
        (9, "outsine", p(down, body={"yaw": 18, "bend": 4})),
        (14, "inoutsine", REST),
    ], "Uo Uo: the embers sent down together on the place pointed at.", ARMS)


def main():
    air_pressure()
    blast_breath()
    wind_force()
    burst()
    embers()
    send()


if __name__ == "__main__":
    main()
