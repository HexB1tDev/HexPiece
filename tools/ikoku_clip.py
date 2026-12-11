#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.3.5: Ikoku Sovereignty's swing (soru_ikoku), C: Napoleon called into the hand, one powerful horizontal slash.

The owner's spec: "Player animation: Single powerful horizontal weapon swing. Reuse an existing suitable Kanabo animation whenever
possible": Conquest of the Sea's great horizontal swing (tools/conquest_clip.py, written for the Kanabo's blade and fitted for Napoleon's
guard), quicker. The right hand comes up by the right shoulder as Napoleon leaps into it (soru/IkokuRules.FLY), both hands draw him back and up behind
the shoulder as his blade snaps out (IkokuRules.OUT), then one great horizontal swing round from behind through the front at the chest,
stopped level along the look the tick the shockwave leaves it (IkokuRules.LAUNCH, 10), held out pushing, then home to the Kanabo's stance
by the swing's end (IkokuRules.SWING, 26; when Napoleon goes back where he was, server/IkokuServer lets the clip go from IkokuRules.BACK
so the arm comes down as he hops back). No head and no legs keyed.

Usage: python3 tools/ikoku_clip.py [--classes dir]   (a compile of src/main/java; default build/classes)
"""
import argparse
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import napoleon_clips as nc  # noqa: E402
import sword_anims as sa  # noqa: E402
from sword_anims import D, H, L_OUT, Move, b, direct, held, stance_beat  # noqa: E402

NAME = "soru_ikoku"
SWING = 26
LAUNCH = 10


def edge(blade, e):
    return D(*sa._edge(blade, e))


def ikoku():
    sa.PROFILE = sa.MACE
    # Thunder Bagua's held charge (where the click was let go)
    cocked_blade = (0.6, -0.3, -0.74)
    cocked = held(H(2.0, 9.0, 4.0), D(*cocked_blade), edge(cocked_blade, (0.8, 0.0, 0.55)))
    wound = {"yaw": -34, "bend": 12}
    # gathering: the blade drawn back and up behind the right shoulder in both hands, the body wound further round
    back_blade = (0.7, 0.06, -0.71)
    back = held(H(3.6, 7.6, 2.6), D(*back_blade), edge(back_blade, (0.71, 0.0, 0.7)))
    # the swing coming round: the blade out to the right, level, the left hand let go and flung out
    round_blade = (0.9, 0.05, -0.42)
    coming = held(H(7.2, 6.2, 3.8), D(*round_blade), edge(round_blade, (0.42, 0.0, 0.9)))
    # let go: level across the front at the chest, the arm out (the tornado leaves it), stopped a little past the look to the left
    out_blade = (-0.42, 0.0, 0.91)
    launch = held(H(3.0, 9.4, 7.0), D(*out_blade), edge(out_blade, (-0.91, 0.0, -0.42)))
    over_blade = (-0.62, -0.1, 0.78)
    pushed = held(H(1.6, 10.6, 6.0), D(*over_blade), edge(over_blade, (-0.78, 0.0, -0.62)))
    # catching him: the right fist up by the right shoulder, the handle (his blade not out yet) along the forearm
    catch_blade = (0.35, 0.55, -0.76)
    catch = held(H(4.4, 5.2, 3.2), D(*catch_blade), edge(catch_blade, (0.9, 0.0, 0.42)))
    beats = [
        b(0, "linear", catch, None, {"yaw": -10, "bend": 4}),
        b(3, "inoutsine", back, "two", {"yaw": -40, "bend": 12}),
        b(7, "inoutsine", back, "two", {"yaw": -50, "bend": 16}),
        # the great swing: slow to start, then all its weight
        b(9, "insine", coming, L_OUT, {"yaw": -18, "bend": 16}),
        b(LAUNCH, "outexpo", launch, L_OUT, {"yaw": 10, "bend": 14}),
        direct(b(12, "outsine", pushed, L_OUT, {"yaw": 14, "bend": 12})),
        direct(b(16, "inoutsine", pushed, L_OUT, {"yaw": 10, "bend": 10})),
        stance_beat(SWING),
    ]
    m = Move(NAME, SWING, beats, "C, Ikoku Sovereignty: Napoleon caught by the right shoulder as he leaps into the hand, drawn back and "
             "up in both hands as his blade snaps out, then one powerful horizontal swing round from behind through the front, stopped "
             "level along the look as the shockwave leaves it, held out pushing, then home.", free_legs=True)
    m.keep_name = True
    sa.write(m)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--classes", default=None)
    args = ap.parse_args()
    sa.ONLY = {NAME}
    ikoku()
    results = sa.run_pending()
    for name, _text, problems in results:
        if problems:
            print(f"{name} (the Kanabo's blade): {len(problems)} problems, first {problems[:3]}")
    guard = nc.Guard(args.classes)
    worst, most = nc.make(guard, NAME, out=NAME, note=(
        "(5.3.5, Napoleon's own, tools/ikoku_clip.py: Conquest of the Sea's swing quicker, written for the Kanabo, his sword arm eased "
        "out so his great guard clears the head and the body) " + sa.MOVES[NAME].description))
    print(f"{NAME}: deepest {worst:+.2f} px (off when negative), the arm eased at most {most:.1f} degrees")


if __name__ == "__main__":
    main()
