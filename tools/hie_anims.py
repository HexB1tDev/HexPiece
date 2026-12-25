#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Hie Hie no Mi's animations: the arms and the upper body only, never the legs, never the head.

Writes src/main/resources/assets/hexhaki/player_animation/hie_<move>.json and their keyframes for client/npc/HiePoses (StylePoser samples
them: the orb and the ice fist sit where the pose puts the fist). Kuzan's way, tall and easy: both arms thrown wide as the partisans form
round him, one arm thrown like a javelin, both swept forward to let them fly; the hand reaching and closing on the one he freezes (Ice
Time); the hands cupped round the orb and pushed out (Ice Ball); both arms flung up and back like wings, then swept forward together as
the pheasant leaves; the open hand raised high and brought down before him (Ice Age), upright all through; the fist cocked at the hip as
he skates and driven through (the ice road), and drawn far back under its gauntlet (the Ice Glove). Every strike lands on the tick
server/HieMoves lands it (the tap's spear on 2, the launch on 1, the grab on arrival, the orb thrown on 7 of the gather, the pheasant on
4, the palm on 5, the punch on 1, the Glove on 6). No clip keys a leg, nor the body's place or pitch (tools/gura_anims.write_parts), and
nobody stoops: the back leans a few degrees at most, back as a blow is wound up and forward as it lands.

Usage: python3 tools/hie_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gura_anims import ARMS, REST, RIGHT, tremble, write_parts  # noqa: E402
from style_anims import WRITTEN, arm, java_poses, mirror, p  # noqa: E402

SPREAD = p(rightArm=arm(-38, 0, 72, -10), leftArm=mirror(arm(-38, 0, 72, -10)), body={"bend": -4})
COCKED = p(rightArm=arm(30, 0, 12, -100), leftArm=arm(-58, 10, -10, -20), body={"yaw": -18, "bend": 6})
CUP = p(rightArm=arm(-58, -36, 4, -68), leftArm=mirror(arm(-58, -36, 4, -68)), body={"bend": 4})


def partisan():
    beats = [(0, "linear", REST), (5, "outback", SPREAD)]
    beats += tremble(SPREAD, 8, 140, 6, lambda b, s: p(b, rightArm={"roll": 72 + 1.5 * s}, leftArm={"roll": -72 - 1.5 * s}))
    write_parts("hie_partisan_raise", 140, beats, "Hie Hie: Ice Block: Partisan: both arms thrown wide as the spears of ice form round him.",
                ARMS)
    wind = p(rightArm=arm(-128, 12, 26, -48), body={"yaw": -24, "bend": -6})
    thrown = p(rightArm=arm(-86, -10, 6, -4), body={"yaw": 24, "bend": 4})
    write_parts("hie_partisan_throw", 10, [
        (0, "linear", REST),
        (1, "insine", wind),
        (2, "outexpo", thrown),
        (5, "outsine", p(thrown, rightArm={"pitch": -80})),
        (10, "inoutsine", REST),
    ], "Hie Hie: Ice Block: Partisan tapped: a spear of ice thrown like a javelin.", RIGHT)
    point = p(rightArm=arm(-88, -14, 8, -4), leftArm=mirror(arm(-88, -14, 8, -4)), body={"bend": 4})
    write_parts("hie_partisan_launch", 14, [
        (0, "constant", SPREAD),
        (2, "outexpo", point),
        (7, "outsine", p(point, rightArm={"pitch": -84}, leftArm={"pitch": -84})),
        (14, "inoutsine", REST),
    ], "Hie Hie: Ice Block: Partisan let go: both arms swept forward, every spear flying.", ARMS)


def ice_time():
    reach = p(rightArm=arm(-80, -6, 10, -10), leftArm=arm(20, 0, -14, -10), body={"bend": 6, "yaw": 12})
    write_parts("hie_grab_reach", 24, [(0, "linear", REST), (3, "outexpo", reach), (24, "constant", reach)],
                "Hie Hie: Ice Time: lunging, the hand reaching out.", ARMS)
    grab = p(reach, rightArm=arm(-90, -4, 4, -30), body={"bend": 4, "yaw": 16})
    write_parts("hie_grab", 14, [
        (0, "constant", reach),
        (1, "outexpo", grab),
        (7, "outsine", p(grab, rightArm={"bend": -34})),
        (14, "inoutsine", REST),
    ], "Hie Hie: Ice Time: the hand closing on them, freezing them solid.", ARMS)


def ice_ball():
    beats = [(0, "linear", REST), (4, "inoutsine", CUP)]
    beats += tremble(CUP, 5, 10, 2, lambda b, s: p(b, rightArm={"yaw": -36 + s}, leftArm={"yaw": 36 - s}))
    beats.append((10, "linear", CUP))
    write_parts("hie_ball_gather", 10, beats, "Hie Hie: Ice Ball: the hands cupped round the orb of ice gathering between them.", ARMS)
    push = p(rightArm=arm(-90, -12, 6, -4), leftArm=mirror(arm(-90, -12, 6, -4)), body={"bend": 4})
    write_parts("hie_ball_throw", 12, [
        (0, "constant", CUP),
        (1, "outexpo", push),
        (5, "outsine", p(push, rightArm={"pitch": -94}, leftArm={"pitch": -94})),
        (12, "inoutsine", REST),
    ], "Hie Hie: Ice Ball: both hands pushed out, the orb thrown.", ARMS)


def pheasant():
    wings = p(rightArm=arm(28, 0, 118, -14), leftArm=mirror(arm(28, 0, 118, -14)), body={"bend": -10})
    loose = p(rightArm=arm(-96, -12, 4, -2), leftArm=mirror(arm(-96, -12, 4, -2)), body={"bend": 4})
    spread = p(rightArm=arm(-84, 0, 30, -4), leftArm=mirror(arm(-84, 0, 30, -4)), body={"bend": 2})
    write_parts("hie_pheasant", 18, [
        (0, "linear", REST),
        (3, "outsine", wings),
        (4, "outexpo", loose),
        (7, "outsine", p(loose, rightArm={"pitch": -100}, leftArm={"pitch": -100})),
        (11, "inoutsine", spread),
        (18, "inoutsine", REST),
    ], "Hie Hie: Ice Block: Pheasant Beak: both arms flung up like wings, then swept forward together, the pheasant of ice let loose.", ARMS)


def ice_age():
    lift = p(rightArm=arm(-168, 0, 16, -22), leftArm=arm(-24, 0, -34, -30), body={"yaw": -14, "bend": -9})
    palm = p(rightArm=arm(-44, -8, 6, -2), leftArm=arm(34, 0, -40, -18), body={"yaw": 16, "bend": 7})
    write_parts("hie_ice_age", 18, [
        (0, "linear", REST),
        (3, "outsine", lift),
        (5, "outexpo", palm),
        (12, "outsine", p(palm, rightArm={"pitch": -38}, body={"bend": 5})),
        (18, "inoutsine", REST),
    ], "Hie Hie: Ice Age: the open hand raised high and brought down before him, the freeze running out ahead.", ARMS)


def road():
    write_parts("hie_road_slide", 30, [(0, "linear", REST), (3, "outexpo", COCKED), (30, "constant", COCKED)],
                "Hie Hie: the ice road: leaning into the slide, the iced fist cocked at the hip.", ARMS)
    punch = p(rightArm=arm(-92, 0, 2, 0), leftArm=arm(24, 0, -16, -40), body={"yaw": 28, "bend": 5})
    write_parts("hie_road_punch", 12, [
        (0, "constant", COCKED),
        (1, "outexpo", punch),
        (5, "outsine", p(punch, rightArm={"pitch": -96}, body={"yaw": 31})),
        (12, "inoutsine", REST),
    ], "Hie Hie: the ice fist driven into them.", ARMS)


def glove():
    """The Ice Glove: the right arm drawn far back while the gauntlet forms (5 ticks), driven straight on the blow (6), held a moment, back."""
    drawn = p(rightArm=arm(42, 10, 18, -112), leftArm=arm(-70, 14, -14, -16), body={"yaw": -36, "bend": -6})
    punch = p(rightArm=arm(-94, 0, 2, 0), leftArm=arm(26, 0, -16, -42), body={"yaw": 32, "bend": 5})
    write_parts("hie_glove", 18, [
        (0, "linear", REST),
        (4, "outsine", drawn),
        (5, "constant", drawn),
        (6, "outexpo", punch),
        (10, "outsine", p(punch, rightArm={"pitch": -98}, body={"yaw": 34})),
        (18, "inoutsine", REST),
    ], "Hie Hie: Ice Glove: the fist drawn back as the gauntlet of ice forms, then driven straight into them.", ARMS)


def main():
    partisan()
    ice_time()
    ice_ball()
    pheasant()
    ice_age()
    road()
    glove()
    names = sorted(n for n in WRITTEN if n.startswith("hie_"))
    java_poses(names, "HiePoses", "tools/hie_anims.py", "the Ice fruit's animations' keyframes, for the orb and the ice fist on the fist")
    print(f"wrote {len(names)} Ice animations and their poses")


if __name__ == "__main__":
    main()
