#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The player's half of haki/RageScene, one clip for the whole scene (a cutscene: it keys the head and the legs).

  rage_grief (RageScene.OVER ticks): reaching out to the one who falls, frozen, down on both knees, shaking harder and harder, still; up in one
  scream with the arms flung wide, gathered in, and flung wider; then quiet, the head hanging, coming up, one jerk of it, and at ease.

Usage: python3 tools/rage_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import style_anims  # noqa: E402
from style_anims import arm, leg, p, rest, write  # noqa: E402

# haki/RageScene's beats
KNEES, STILL, SNAP, SCREAM, GATHER, SURGE, CALM, LIFT, JERK, HOME, OVER = 48, 116, 124, 126, 160, 170, 218, 262, 286, 296, 322

STAND = rest(p(rightArm=arm(0, 0, 4, -4), leftArm=arm(0, 0, -4, -4), rightLeg=leg(0, 1, 2), leftLeg=leg(0, -1, 2)))
SEES = rest(p(body={"bend": -5}, head={"pitch": -4}, rightArm=arm(-22, 0, 14, -22), leftArm=arm(-14, 0, -14, -20), rightLeg=leg(4, 3, 8), leftLeg=leg(-4, -3, 6)))
REACH = rest(p(body={"bend": 15}, head={"pitch": -8}, rightArm=arm(-88, -8, 4, -8), leftArm=arm(-22, 0, -16, -26), rightLeg=leg(-26, 3, 26),
               leftLeg=leg(16, -3, 12)))
SINKS = rest(p(body={"bend": 14}, head={"pitch": 10}, rightArm=arm(-58, -6, 6, -16), leftArm=arm(-8, 0, -8, -14), rightLeg=leg(-14, 4, 34), leftLeg=leg(2, -4, 30)))
KNEEL = rest(p(body={"bend": 17}, head={"pitch": 30}, rightArm=arm(-10, 0, 9, -12), leftArm=arm(-8, 0, -9, -12), rightLeg=leg(-9, 6, 96), leftLeg=leg(-9, -6, 96)))
# the fists closing, the shoulders drawn up round the head
CLENCHED = rest(p(body={"bend": 21}, head={"pitch": 24}, rightArm=arm(-26, -8, 13, -44), leftArm=arm(-26, 8, -13, -44), rightLeg=leg(-9, 6, 96), leftLeg=leg(-9, -6, 96)))
EMPTY = rest(p(body={"bend": 12}, head={"pitch": 7}, rightArm=arm(-12, 0, 11, -20), leftArm=arm(-12, 0, -11, -20), rightLeg=leg(-9, 6, 96), leftLeg=leg(-9, -6, 96)))
BREAKS = rest(p(body={"bend": -20}, head={"pitch": -16}, rightArm=arm(30, 0, 46, -26), leftArm=arm(30, 0, -46, -26), rightLeg=leg(-12, 13, 24), leftLeg=leg(-12, -13, 24)))
GATHERED = rest(p(body={"bend": 34}, head={"pitch": 16}, rightArm=arm(-76, -34, 8, -92), leftArm=arm(-76, 34, -8, -92), rightLeg=leg(-26, 13, 48), leftLeg=leg(-26, -13, 48)))
WIDE = rest(p(body={"bend": -27}, head={"pitch": -25}, rightArm=arm(18, 0, 82, -16), leftArm=arm(18, 0, -82, -16), rightLeg=leg(-10, 17, 22), leftLeg=leg(-10, -17, 22)))
HANGS = rest(p(body={"bend": 15}, head={"pitch": 32}, rightArm=arm(-4, 0, 12, -16), leftArm=arm(-4, 0, -12, -16), rightLeg=leg(-4, 8, 8), leftLeg=leg(-4, -8, 8)))
HEAVES = rest(p(HANGS, body={"bend": 9}, head={"pitch": 27}, rightArm=arm(0, 0, 15, -20), leftArm=arm(0, 0, -15, -20)))
STARES = rest(p(body={"bend": 1}, head={"pitch": -3}, rightArm=arm(2, 0, 13, -14), leftArm=arm(2, 0, -13, -14), rightLeg=leg(-2, 8, 4), leftLeg=leg(-2, -8, 4)))


def shaken(pose, k, body=1.6, limbs=5.0, head=2.2):
    """{pose} shaken by {k} (-1 to 1)."""
    q = {part: dict(values) for part, values in pose.items()}
    q["body"]["roll"] = q["body"].get("roll", 0.0) + body * k
    q["head"]["roll"] = q["head"].get("roll", 0.0) - head * k
    q["head"]["pitch"] = q["head"].get("pitch", 0.0) + head * 0.5 * k
    for side, sign in (("rightArm", 1), ("leftArm", -1)):
        q[side]["pitch"] = q[side].get("pitch", 0.0) + limbs * k * sign
        q[side]["bend"] = q[side].get("bend", 0.0) - limbs * 0.6 * abs(k)
    return q


def between(a, b, w):
    return style_anims.blend_pose(a, b, w)


def beats():
    out = [(0, "linear", STAND), (4, "outquad", SEES), (12, "outcubic", REACH)]
    for i, t in enumerate(range(16, 32, 3)):
        out.append((t, "inoutsine", shaken(REACH, 0.25 if i % 2 else -0.25)))
    out += [(38, "insine", SINKS), (46, "inquad", KNEEL), (48, "outsine", p(KNEEL, head={"pitch": 38}, body={"bend": 22})), (53, "inoutsine", KNEEL)]
    sign = 1
    t = 56
    while t < STILL - 2:
        k = (t - KNEES) / (STILL - KNEES)
        # the fists close over the second half of it, the shaking harder and quicker with every breath
        out.append((t, "inoutsine", shaken(between(KNEEL, CLENCHED, max(0.0, min(1.0, (k - 0.3) / 0.5))), sign * (0.12 + 0.88 * k * k))))
        sign = -sign
        t += 3 if k < 0.45 else 2
    out += [(STILL, "outquad", EMPTY), (SNAP + 1, "linear", EMPTY), (SCREAM + 4, "outcubic", BREAKS)]
    for i, t in enumerate(range(SCREAM + 6, GATHER, 2)):
        out.append((t, "linear", shaken(BREAKS, 0.5 if i % 2 else -0.5, 1.2, 4.0, 1.8)))
    out += [(GATHER + 6, "outquad", GATHERED), (SURGE - 2, "linear", shaken(GATHERED, 0.7)), (SURGE + 3, "outcubic", WIDE)]
    for i, t in enumerate(range(SURGE + 5, CALM - 10, 2)):
        k = 0.8 * (1.0 - 0.5 * (t - SURGE) / (CALM - SURGE))
        out.append((t, "linear", shaken(WIDE, k if i % 2 else -k, 1.2, 4.0, 1.8)))
    out += [(CALM - 8, "linear", WIDE), (CALM + 6, "inoutsine", HANGS), (CALM + 17, "inoutsine", HEAVES), (CALM + 29, "inoutsine", HANGS), (CALM + 38, "inoutsine", HEAVES),
            (LIFT, "inoutsine", HANGS), (LIFT + 13, "inoutsine", STARES), (JERK, "linear", STARES),
            (JERK + 1, "outquad", p(STARES, head={"pitch": 2, "yaw": 15, "roll": 17})), (JERK + 3, "outsine", p(STARES, head={"pitch": -3, "yaw": 5, "roll": 4})),
            (JERK + 4, "outquad", p(STARES, head={"pitch": 1, "yaw": -9, "roll": -12})), (JERK + 7, "outsine", STARES), (HOME, "linear", STARES),
            (OVER - 4, "inoutsine", STAND), (OVER, "linear", STAND)]
    return out


def main():
    write("rage_grief", OVER, beats(), "One of the family falls: on both knees, shaking, still; then up in one scream, and cold.", stop_extra=6)
    for name in style_anims.WRITTEN:
        print("wrote", name)


if __name__ == "__main__":
    main()
