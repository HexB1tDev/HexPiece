#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The owner's Observation rework ("while the key is held, we're going to have new animations ... the reference, which is going to be
Ultra Instinct Goku. As soon like you can see his dodges, and I really like them"): the dodges server/ObservationServer.dodge plays.
The reference: calm and upright, the arms hanging loose with the fists half closed, every dodge small and instant (the body slipping
aside, ducking under, bowing, a one-handed flip over, landing on one knee raised), never a guard nor a counter.

  observation_sway_left / _right  the upper body slips aside, leaning away, the weight onto the far leg (the step itself is the server's)
  observation_duck                bowed down and under, the knees giving, the arms hanging, back up
  observation_lean_back           leaned back from it, a foot back, the arms drifting forward
  observation_flip                a crouch, a sideways flip over one planted hand (the body upside down at the top, legs split), landing
                                  with a knee raised, then calm again

The head is never keyed (the player's own look); the legs only where the dodge uses them.

Usage: python3 tools/observation_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

import pika_anims  # noqa: E402
from style_anims import arm, leg, mirror, p  # noqa: E402

ALL = ("body", "torso", "rightArm", "leftArm", "rightLeg", "leftLeg")
# calm: the arms loose at the sides, a little out and bent, the fists low (the reference's stance)
CALM = p(rightArm=arm(4, 0, 9, -14), leftArm=mirror(arm(4, 0, 9, -14)), rightLeg=leg(0, 0, 0), leftLeg=leg(0, 0, 0),
         body={"x": 0, "y": 0, "z": 0, "pitch": 0, "yaw": 0, "roll": 0, "bend": 0, "axis": 0})
REST = p(rightArm=arm(0, 0, 4, -4), leftArm=mirror(arm(0, 0, 4, -4)), rightLeg=leg(0, 0, 0), leftLeg=leg(0, 0, 0),
         body={"x": 0, "y": 0, "z": 0, "pitch": 0, "yaw": 0, "roll": 0, "bend": 0, "axis": 0})


def sway(name, sign):
    """Slipped aside to the player's left ({sign} 1) or right (-1): the whole body leaning away about the feet, the upper body bent
    further, the far leg taking the weight, the near one trailing; the arms swinging late with it."""
    s = sign
    # (tools/anim: the body's roll + leans the whole player to their left about a point 0.7 above the feet, the torso's roll + its upper
    # body to their right; the body's bend always bows forward, whatever its axis: not used here)
    slip = p(CALM, body={"roll": 12 * s, "yaw": -7 * s, "y": -0.02}, torso={"roll": -9 * s},
             rightArm=arm(6, 0, 9 - 10 * s, -18), leftArm=mirror(arm(6, 0, 9 + 10 * s, -18)),
             rightLeg=leg(-3, 5, 5), leftLeg=leg(-3, -5, 5))
    held = p(slip, body={"roll": 13 * s}, torso={"roll": -10 * s})
    pika_anims.write_parts(name, 16, [
        (0, "linear", CALM),
        (2, "outexpo", slip),
        (8, "linear", held),
        (16, "inoutsine", REST),
    ], "Observation (held J): a dodge, slipping aside to the " + ("left" if s > 0 else "right") + ", calm, the arms loose (the owner's"
       " reference: Ultra Instinct).", ALL)


def duck():
    """Bowed down and under it, the knees giving, the arms hanging loose; back up."""
    low = p(CALM, body={"bend": 50, "y": -0.1, "pitch": -4}, rightArm=arm(-10, 0, 10, -20), leftArm=mirror(arm(-10, 0, 10, -20)),
            rightLeg=leg(-16, 2, 30), leftLeg=leg(-16, -2, 30))
    held = p(low, body={"bend": 53, "y": -0.11})
    pika_anims.write_parts("observation_duck", 16, [
        (0, "linear", CALM),
        (2, "outexpo", low),
        (8, "linear", held),
        (16, "inoutsine", REST),
    ], "Observation (held J): a dodge, bowed down under the blow, calm, the arms hanging loose.", ALL)


def lean_back():
    """Leaned back from it about the feet, the upper body further, one foot drawn back; the arms drift forward to balance."""
    back = p(CALM, body={"pitch": 14, "bend": -20, "z": 0.08}, rightArm=arm(-18, 0, 10, -22), leftArm=mirror(arm(-14, 0, 10, -18)),
             rightLeg=leg(16, 0, 8), leftLeg=leg(-6, 0, 4))
    held = p(back, body={"pitch": 15, "bend": -22})
    pika_anims.write_parts("observation_lean_back", 16, [
        (0, "linear", CALM),
        (2, "outexpo", back),
        (8, "linear", held),
        (16, "inoutsine", REST),
    ], "Observation (held J): a dodge, leaned back from the blow, a foot back, calm.", ALL)


def flip():
    """A crouch; a sideways flip over the left hand (the body turned about its middle: upside down at the top, the hand planted at the
    ground, the legs split); the turn carried on to land with the right knee raised (the reference's last frame), then calm."""
    crouch = p(CALM, body={"bend": 16, "y": -0.16}, rightLeg=leg(-20, 2, 36), leftLeg=leg(-20, -2, 36))
    up = p(CALM, body={"roll": 90, "y": 0.35}, leftArm=mirror(arm(-170, 0, 6, -4)), rightArm=arm(-20, 0, 40, -30),
           rightLeg=leg(-4, 26, 10), leftLeg=leg(4, -26, 10))
    top = p(up, body={"roll": 180, "y": 0.55})
    over = p(top, body={"roll": -180})
    down = p(up, body={"roll": -70, "y": 0.25}, rightLeg=leg(-40, 10, 30), leftLeg=leg(6, -14, 6))
    knee = p(CALM, body={"bend": 6, "y": -0.04}, rightLeg=leg(-62, 4, 70), leftLeg=leg(4, -2, 6), rightArm=arm(-8, 0, 16, -30),
             leftArm=mirror(arm(4, 0, 18, -20)))
    pika_anims.write_parts("observation_flip", 24, [
        (0, "linear", CALM),
        (2, "outsine", crouch),
        (5, "insine", up),
        (8, "outsine", top),
        (9, "constant", over),
        (12, "linear", down),
        (14, "outsine", knee),
        (17, "linear", knee),
        (24, "inoutsine", REST),
    ], "Observation (held J): a dodge, a sideways flip over one planted hand, upside down at its top, landing with a knee raised.", ALL)


def main():
    sway("observation_sway_left", 1)
    sway("observation_sway_right", -1)
    duck()
    lean_back()
    flip()
    print("wrote observation_sway_left, observation_sway_right, observation_duck, observation_lean_back, observation_flip")


if __name__ == "__main__":
    main()
