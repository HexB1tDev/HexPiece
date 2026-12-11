#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.3.6: Maser Cannon's hold (soru_maser), M: Napoleon called into the hand and held forward in both hands while it charges and fires.

The owner's spec: "Player animation: Hold Napoleon forward with both hands during charging and firing." The right hand comes up by the
right shoulder as Napoleon leaps into it (soru/IkokuRules.FLY, as Ikoku Sovereignty's catch), then holds him out level, low, braced at the
hip as a cannon (his great guard, his hat, clear of the body), his point straight along the facing (soru/MaserRules HILT_*,
TIP_*: where the beam leaves), the left palm bracing him under his brim (his handle is too short for a second fist), the body leaning in as the homies gather
and the power charges (MaserRules.CHARGE, 30); the beam's kick at the let-go throws the fist back and the point up a little, then a still
hold into it while it pours (MaserRules.FIRE, 40: the owner's rule, player animations "extremely simple ... Holding a static pose"); then
home to the Kanabo's stance by MaserRules.STANCE_END (76; when Napoleon goes back where he was, server/MaserServer lets the clip go from
MaserRules.BACK, 72, so the arm comes down as he hops back). No head and no legs keyed.

Usage: python3 tools/maser_clip.py [--classes dir]   (a compile of src/main/java; default build/classes)
"""
import argparse
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import napoleon_clips as nc  # noqa: E402
import sword_anims as sa  # noqa: E402
from sword_anims import D, H, Move, b, held, stance_beat  # noqa: E402

NAME = "soru_maser"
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
    # held forward low, braced at the hip as a cannon (a fist held out higher cannot level him: a wrist turns 55 degrees at most), his
    # great guard, his hat, clear of the body: the right fist on his handle, his point straight along the facing, the edge down and out; the left palm bracing him under his brim (his handle is too short for a second fist)
    fwd_blade = (0.0, 0.04, 1.0)
    fwd_edge = (0.7, -0.7, 0.0)
    hold = held(H(2.6, 10.0, 7.5), D(*fwd_blade), edge(fwd_blade, fwd_edge))
    brace = H(0.0, 10.4, 7.2)
    # the beam's kick: the fist thrown back a little, the point up
    kick_blade = (0.0, 0.2, 0.98)
    kick = held(H(2.6, 9.6, 6.4), D(*kick_blade), edge(kick_blade, fwd_edge))
    kick_brace = H(0.0, 10.0, 6.2)
    lean = {"yaw": -4, "bend": 8}
    braced_body = {"yaw": -4, "bend": 12}
    kick_body = {"yaw": -6, "bend": 2}
    # the owner's rule: player animations extremely simple, a static hold (the homies and the beam carry the show)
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
    m = Move(NAME, END, beats, "M, Maser Cannon: Napoleon caught by the right shoulder as he leaps into the hand, held out level and low, "
             "braced at the hip as a cannon, the left palm bracing him under his brim, his point along the facing, leaning into it as "
             "the power charges; the "
             "beam's kick throws the fist back and his point up, then held still into it while it pours; then home.", free_legs=True)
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
        "(5.3.6, Napoleon's own, tools/maser_clip.py: held forward in both hands, written for the Kanabo, his sword arm eased out so "
        "his great guard clears the head and the body) " + sa.MOVES[NAME].description))
    print(f"{NAME}: deepest {worst:+.2f} px (off when negative), the arm eased at most {most:.1f} degrees")


if __name__ == "__main__":
    main()
