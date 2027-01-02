#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Maser Cannon's hold (soru_maser), M: Napoleon called into the hand and held out in both hands while it charges and fires.

The right hand comes up by the right shoulder as Napoleon leaps into it (soru/IkokuRules.FLY, as Ikoku Sovereignty's catch), then holds him
out before the chest, his back turned to the foe: his blade rears up off the fist and arches over, and its hooked point looks straight
ahead along the facing (soru/MaserRules HILT_*, TIP_*: where the beam leaves), his skull turned to whoever holds him, the left palm bracing him
under his brim (his handle is too short for a second fist), the body leaning in as the homies gather
and the power charges (MaserRules.CHARGE, 30); the beam's kick at the let-go throws the fist back and the blade up a little, then a still
hold into it while it pours (MaserRules.FIRE, 40); then
home to the Kanabo's stance by MaserRules.STANCE_END (76; when Napoleon goes back where he was, server/MaserServer lets the clip go from
MaserRules.BACK, 72, so the arm comes down as he hops back). No head and no legs keyed.

Usage: python3 tools/maser_clip.py [--classes dir]   (a compile of src/main/java; default build/classes)
"""
import argparse
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import napoleon_clips as nc  # noqa: E402
import sword_anims as sa  # noqa: E402
from sword_anims import D, H, Move, b, held, stance_beat  # noqa: E402

NAME = "soru_maser"
# How far the blade rears up off the fist (degrees over the level): its hook then looks ahead.
REAR = 72.0
CHARGE = 30
FIRE = 40
BACK = CHARGE + FIRE + 2
END = BACK + 4


def edge(blade, e):
    return D(*sa._edge(blade, e))


def maser():
    sa.PROFILE = sa.MACE
    # catching him: the right fist up by the right shoulder (Ikoku Sovereignty's catch)
    catch_blade = (0.35, 0.55, -0.76)
    catch = held(H(4.4, 5.2, 3.2), D(*catch_blade), edge(catch_blade, (0.9, 0.0, 0.42)))
    # held out before the chest, the blade reared up off the fist, its edge back over the head and its hooked point ahead along the facing, his great
    # guard, his hat, clear of the chin; the left palm bracing him under his brim (his handle is too short for a second fist)
    fwd_blade = (0.0, math.sin(math.radians(REAR)), math.cos(math.radians(REAR)))
    fwd_edge = (0.0, fwd_blade[2], -fwd_blade[1])
    hold = held(H(1.6, 10.0, 9.6), D(*fwd_blade), edge(fwd_blade, fwd_edge))
    brace = H(-1.6, 9.6, 9.0)
    # the beam's kick: the fist thrown back a little, the blade up
    kick_blade = (0.0, math.sin(math.radians(REAR + 12)), math.cos(math.radians(REAR + 12)))
    kick = held(H(1.6, 9.8, 8.6), D(*kick_blade), edge(kick_blade, (0.0, kick_blade[2], -kick_blade[1])))
    kick_brace = H(-1.6, 9.4, 8.0)
    lean = {"yaw": -4, "bend": 8}
    braced_body = {"yaw": -4, "bend": 12}
    kick_body = {"yaw": -6, "bend": 2}
    # a static hold: the homies and the beam carry the show
    beats = [
        b(0, "linear", catch, None, {"yaw": -10, "bend": 4}),
        b(5, "inoutsine", hold, brace, lean),
        b(CHARGE - 1, "inoutsine", hold, brace, braced_body),
        b(CHARGE + 1, "outexpo", kick, kick_brace, kick_body),
        b(CHARGE + 5, "outsine", hold, brace, braced_body),
        b(CHARGE + FIRE, "linear", hold, brace, braced_body),
        b(BACK, "inoutsine", hold, brace, lean),
        stance_beat(END),
    ]
    m = Move(NAME, END, beats, "M, Maser Cannon: Napoleon caught by the right shoulder as he leaps into the hand, held out before the "
             "chest, his blade reared up and arched over, its hooked point looking ahead along the facing, the left palm bracing him under his brim, "
             "leaning into it as the power charges; the "
             "beam's kick throws the fist back and the blade up, then held still into it while it pours; then home.", free_legs=True)
    m.keep_name = True
    sa.write(m)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--classes", default=None)
    args = ap.parse_args()
    sa.ONLY = {NAME}
    maser()
    results = sa.run_pending()
    for name, _text, problems in results:
        if problems:
            print(f"{name} (the Kanabo's blade): {len(problems)} problems, first {problems[:3]}")
    guard = nc.Guard(args.classes)
    worst, most = nc.make(guard, NAME, out=NAME, note=(
        "(Napoleon's own, tools/maser_clip.py: held out in both hands, written for the Kanabo, his sword arm eased out so "
        "his great guard clears the head and the body) " + sa.MOVES[NAME].description))
    print(f"{NAME}: deepest {worst:+.2f} px (off when negative), the arm eased at most {most:.1f} degrees")


if __name__ == "__main__":
    main()
