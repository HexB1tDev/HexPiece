#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Murakumogiri's own swings: a great naginata is slow and heavy, and it is swung with both hands. Every cut comes off the shoulder it
rests on (the guard), is wound back while the hips turn away, comes round in one long arc with the hips ahead of it, runs out past the
one it hit and is brought back up over onto the shoulder. The fists slide together toward the butt as the blow goes out, so the blade
reaches furthest where it lands.

The clips are written SLOW times as long as a katana's cut (sword/SwordRules.NAGINATA_SLOW): the server reads the move's own ticks on a
clock that much slower, so a window (a, b) of sword/SwordMove is the clip's ticks SLOW * (a - 1) to SLOW * b. No clip keys a leg or the
head: the walk and the look stay the player's.

Usage: python3 tools/naginata_cuts.py [name ...]   (writes the clips; tools/supreme_blades.py --no-solve writes their paths after)"""
import json
import os
import sys
from concurrent.futures import ProcessPoolExecutor

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import pole_rig as pr  # noqa: E402
from pole_rig import D, FLUNG, H, Hold, Swing  # noqa: E402

SLOW = 2
# the free left hand sighting along a thrust
AIM = (-70.0, 8.0, -6.0, -22.0)
OUT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "src/main/resources/assets/hexhaki/player_animation")
# resting on the right shoulder: the fist in front of it, the shaft up and back over it, the edge to the sky, the head behind
GUARD = dict(fist=H(6.0, 4.4, 6.4), way=D(0.13, 0.66, -1.0), edge=D(0.0, 1.0, 0.66), right=-18.0)


def rest(**more):
    return Hold(GUARD["fist"], GUARD["way"], GUARD["edge"], GUARD["right"], None, **more)


def over(turn=8.0):
    """On the way back up to the shoulder: the shaft stood up in front of the right side, carried by the right hand."""
    return Hold(H(3.8, 3.6, 6.4), D(0.08, 1.0, 0.1), D(0.2, 0.1, 1.0), -18.0, None, turn, 1.0)


# the wind-ups: high over the right shoulder; high over the left (the left hand nearer the blade); level at the right; level at the left
def high_right(turn=-38.0):
    return Hold(H(3.0, 0.4, 4.8), D(0.55, 0.85, -0.5), None, -19.0, -23.5, turn, -4.0)


def high_left(turn=34.0):
    return Hold(H(0.6, 2.4, 6.0), D(-0.72, 0.85, -0.3), None, -25.6, -21.0, turn, -3.0)


def level_right(turn=-44.0, low=0.0):
    return Hold(H(3.4, 5.6 + low, 4.8), D(0.95, 0.16 - 0.05 * low, -0.3), None, -19.0, -23.5, turn, 2.0 + low)


def level_left(turn=40.0):
    return Hold(H(0.6, 5.4, 6.2), D(-0.95, 0.12, -0.05), None, -25.6, -21.0, turn, 2.0)


# where a blow runs out: carried by the right arm alone, the left flung out behind for balance
def out_left(rise=-0.22, turn=34.0, down=5.8):
    return Hold(H(1.0, down, 6.6), D(-0.9, rise, 0.4), None, -22.0, None, turn, 8.0, free=FLUNG)


def past_left(rise=-0.08, turn=42.0, down=5.4):
    return Hold(H(0.8, down, 6.5), D(-1.0, rise, 0.0), D(0.0, 0.2, -1.0), -21.5, None, turn, 6.0, free=FLUNG)


def out_right(rise=-0.22, turn=-30.0, down=6.2):
    return Hold(H(8.6, down, 5.6), D(0.9, rise, 0.45), None, -22.0, None, turn, 7.0, free=FLUNG)


def past_right(rise=-0.06, turn=-36.0, down=5.6):
    return Hold(H(9.6, down, 3.6), D(1.0, rise, -0.05), D(0.0, 0.2, -1.0), -21.0, None, turn, 5.0, free=FLUNG)


def up_left(turn=20.0):
    """Up again from the left, the shaft standing on its way over the front."""
    return Hold(H(2.0, 3.8, 6.8), D(-0.45, 1.0, 0.45), D(-0.3, 0.2, -1.0), -19.0, None, turn, 2.0)


def swings():
    blow = [(0, 0), (6.5, 1), (8, 1.15), (10.2, 2), (12, 3), (15.5, 4), (20, 5), (23.5, 6)]
    back = [(0, 0), (6.5, 1), (8, 1.15), (10.2, 2), (12, 3), (15.5, 4), (22.5, 5)]
    return [
        Swing("sword_kesa_naginata", [
            rest(), high_right(), Hold(H(1.8, 4.2, 8.0), D(0.3, 0.28, 1.0), None, -24.5, -29.4, -4.0, 5.0),
            out_left(), past_left(), up_left(), over(), rest()],
            blow + [(27.5, 7), (28, 7)], 28, [(8, 12)], "Murakumogiri: from over the right shoulder down across to the left"),
        Swing("sword_gyaku_kesa_naginata", [
            rest(), high_left(), Hold(H(1.6, 4.2, 8.0), D(-0.25, 0.28, 1.0), None, -26.4, -21.6, 4.0, 5.0),
            out_right(), past_right(), over(-6.0), rest()],
            back + [(27.5, 6), (28, 6)], 28, [(8, 12)], "Murakumogiri: from over the left shoulder down across to the right"),
        Swing("sword_yoko_naginata", [
            rest(), level_right(), Hold(H(1.8, 5.2, 7.9), D(0.25, 0.0, 1.0), None, -24.5, -29.4, -4.0, 5.0),
            out_left(-0.04, 38.0, 5.6), past_left(0.0, 46.0), up_left(), over(), rest()],
            [(0, 0), (6.5, 1), (8, 1.12), (10.2, 2), (12, 3), (15, 4), (19, 5), (22.5, 6), (25.7, 7), (26, 7)], 26, [(8, 12)],
            "Murakumogiri: level from the right all the way round to the left"),
        Swing("sword_gyaku_yoko_naginata", [
            rest(), level_left(), Hold(H(1.6, 5.2, 8.0), D(-0.25, 0.0, 1.0), None, -26.4, -21.6, 4.0, 5.0),
            out_right(-0.04, -34.0, 5.4), past_right(0.0, -42.0, 5.0), over(-6.0), rest()],
            [(0, 0), (6.5, 1), (8, 1.12), (10.2, 2), (12, 3), (15, 4), (21, 5), (25.7, 6), (26, 6)], 26, [(8, 12)],
            "Murakumogiri: level from the left all the way round to the right"),
        Swing("sword_tsuki_naginata", [
            rest(), Hold(H(7.6, 4.6, 3.4), D(0.12, 1.0, 0.25), D(0, -0.2, 1.0), -13.0, None, -14.0, 1.0),
            Hold(H(7.4, 7.0, -1.6), D(-0.36, 0.03, 1.0), D(0, 1, 0), -6.0, None, -26.0, 1.0, free=AIM),
            Hold(H(7.4, 6.9, -2.2), D(-0.4, 0.02, 1.0), D(0, 1, 0), -6.0, None, -28.0, 1.0, free=AIM),
            Hold(H(5.4, 4.4, 8.2), D(0.16, 0.1, 1.0), D(0, 1, 0), -7.0, None, 12.0, 8.0, free=FLUNG),
            Hold(H(5.4, 4.4, 8.0), D(0.17, 0.11, 1.0), D(0, 1, 0), -7.0, None, 13.0, 8.0, free=FLUNG),
            Hold(H(6.6, 5.0, 5.0), D(0.1, 0.55, 0.85), D(0, 1, -0.6), -13.0, None, 4.0, 3.0), over(0.0), rest()],
            [(0, 0), (3, 1), (6.4, 2), (8.4, 3), (11, 4), (15, 5), (20, 6), (23.5, 7), (27.6, 8), (28, 8)], 28, [(8, 14)],
            "Murakumogiri: couched under the arm and driven straight in"),
        Swing("sword_kiriage_naginata", [
            rest(), Hold(H(7.6, 7.6, 2.0), D(0.55, -0.2, -0.85), D(0.2, -1.0, 0.2), -20.0, None, -40.0, 5.0),
            Hold(H(7.8, 7.4, 4.0), D(1.0, -0.2, 0.0), D(0.0, 0.2, 1.0), -21.0, None, -24.0, 6.0),
            Hold(H(6.2, 7.0, 6.6), D(0.45, -0.2, 1.0), D(-0.6, 0.6, 0.4), -22.5, None, -8.0, 6.0),
            Hold(H(2.2, 4.4, 7.4), D(-0.15, 0.6, 0.8), None, -24.5, -29.4, 10.0, 1.0),
            Hold(H(0.6, 0.8, 6.2), D(-0.4, 1.0, 0.0), None, -20.0, -25.0, 22.0, -5.0),
            Hold(H(0.8, 0.8, 6.2), D(-0.42, 1.0, -0.12), D(-0.4, 0.2, -1.0), -20.0, -25.0, 24.0, -5.0),
            over(6.0), rest()],
            [(0, 0), (6.2, 1), (8, 2), (9.4, 3), (11, 4), (12.6, 5), (16.5, 6), (22, 7), (27.5, 8), (28, 8)], 28, [(8, 12)],
            "Murakumogiri: from low behind the right up past the left shoulder"),
        Swing("sword_makko_naginata", [
            rest(), Hold(H(1.4, -1.2, 6.0), D(0.2, 1.0, -0.12), D(0, 0.1, 1.0), -20.0, -25.0, -10.0, -7.0),
            Hold(H(1.4, -1.6, 5.9), D(0.2, 1.0, -0.2), D(0, 0.2, 1.0), -20.0, -25.0, -12.0, -9.0),
            Hold(H(1.4, 2.0, 7.4), D(0.06, 0.65, 0.8), None, -24.5, -29.4, -4.0, 3.0),
            Hold(H(1.8, 6.2, 7.4), D(0.0, -0.25, 1.0), D(0, -1.0, -0.25), -24.8, -29.6, 4.0, 13.0),
            Hold(H(1.8, 6.2, 7.3), D(0.0, -0.24, 1.0), D(0, -1.0, -0.24), -24.8, -29.6, 4.0, 13.0),
            Hold(H(3.6, 4.2, 6.8), D(0.05, 0.8, 0.7), D(0, 0.6, 0.8), -20.0, None, 4.0, 4.0), over(4.0), rest()],
            [(0, 0), (8, 1), (12, 2), (13.7, 3), (15.2, 4), (20.5, 5), (26, 6), (29.5, 7), (33.6, 8), (34, 8)], 34, [(12, 16)],
            "Murakumogiri: raised straight up to the sky with both hands, and down through whatever stands ahead"),
        Swing("sword_advancing_cut_naginata", [
            rest(), level_right(-42.0, 1.8), Hold(H(1.8, 6.6, 7.4), D(0.25, -0.18, 1.0), None, -24.5, -29.4, -2.0, 9.0),
            out_left(-0.2, 38.0, 6.6), past_left(-0.1, 46.0, 6.0), up_left(), over(), rest()],
            [(0, 0), (6.5, 1), (8, 1.12), (10.2, 2), (12, 3), (15, 4), (19, 5), (22.5, 6), (25.7, 7), (26, 7)], 26, [(8, 12)],
            "Murakumogiri: low across at the knees, on the step"),
        Swing("sword_pivot_cut_naginata", [
            rest(), level_right(-52.0), Hold(H(1.8, 5.0, 8.0), D(0.45, -0.02, 1.0), D(-1.0, 0, 0.45), -24.5, -29.4, 30.0, 5.0),
            Hold(H(1.8, 5.0, 8.0), D(0.4, -0.04, 1.0), D(-1.0, 0, 0.4), -24.5, -29.4, 170.0, 6.0),
            Hold(H(1.8, 5.0, 8.0), D(0.4, -0.04, 1.0), D(-1.0, 0, 0.4), -24.5, -29.4, 310.0, 6.0),
            Hold(H(1.4, 5.4, 6.8), D(-0.6, 0.0, 0.9), D(-1.0, 0, -0.6), -21.5, None, 386.0, 5.0, free=FLUNG),
            Hold(H(1.4, 4.4, 6.8), D(-0.6, 0.6, 0.6), D(-0.4, 0.1, -1.0), -20.0, None, 388.0, 3.0), over(372.0), rest(turn=360.0)],
            [(0, 0), (6.5, 1), (8, 1.12), (11, 2), (15, 3), (19, 4), (21.5, 5), (24, 6), (26.5, 7), (29.7, 8), (30, 8)], 30, [(8, 20)],
            "Murakumogiri: a full turn on the heel behind the blade, everything round it cut", wrap=(23, 360.0)),
        Swing("sword_aerial_cross_naginata", [
            rest(), high_right(-26.0), Hold(H(1.8, 4.2, 8.0), D(0.3, 0.28, 1.0), None, -24.5, -29.4, -4.0, 5.0),
            out_left(-0.3), Hold(H(0.8, 4.6, 6.4), D(-1.0, 0.3, -0.05), D(-0.2, 1.0, 0.4), -23.0, None, 38.0, 3.0),
            high_left(30.0), Hold(H(1.6, 4.2, 8.0), D(-0.25, 0.28, 1.0), None, -26.4, -21.6, 4.0, 5.0),
            out_right(-0.3), past_right(), over(-6.0), rest()],
            [(0, 0), (3.6, 1), (6, 2), (8, 3), (10.2, 4), (13.2, 5), (15.8, 6), (18, 7), (20.4, 8), (24, 9), (27.6, 10), (28, 10)], 28,
            [(4, 8), (14, 18)], "Murakumogiri: down across to the left, and at once back down across to the right"),
        Swing("sword_aerial_wheel_naginata", [
            rest(), Hold(H(2.0, 0.4, 6.2), D(0.2, 1.0, -0.1), D(0, 0.1, 1.0), -20.0, -25.0, -10.0, -6.0),
            Hold(H(1.8, 3.0, 7.8), D(0.08, 0.5, 1.0), None, -24.5, -29.4, 0.0, 4.0),
            Hold(H(2.0, 5.6, 7.4), D(0.04, -0.34, 1.0), D(0, -1.0, -0.34), -24.5, -29.4, 4.0, 11.0),
            Hold(H(2.0, 5.8, 7.4), D(0.0, -0.38, 1.0), D(0, 1.0, 0.38), -24.5, -29.4, 6.0, 11.0),
            Hold(H(1.8, 3.4, 7.8), D(-0.04, 0.4, 1.0), None, -24.5, -29.4, 2.0, 3.0),
            Hold(H(1.4, -0.6, 6.0), D(0.15, 1.0, -0.1), None, -20.0, -25.0, -6.0, -7.0), over(0.0), rest()],
            [(0, 0), (5, 1), (7.4, 2), (9.4, 3), (12.6, 4), (14.8, 5), (18, 6), (24, 7), (29.6, 8), (30, 8)], 30, [(6, 18)],
            "Murakumogiri: down over the top and torn straight back up", floor=False),
        Swing("sword_plunge_naginata", [
            rest(), Hold(H(6.6, -0.6, 5.0), D(0.1, 1.0, -0.05), D(0, 0.1, 1.0), -14.0, None, -8.0, -6.0),
            Hold(H(7.4, 1.0, 5.6), D(0.05, 0.1, 1.0), D(0, -1.0, 0.1), -6.0, None, -4.0, 0.0),
            Hold(H(4.4, 1.8, 7.0), D(-0.04, -1.0, 0.25), D(0, -0.25, -1.0), 2.0, None, 0.0, 8.0),
            Hold(H(1.0, 2.6, 7.0), D(-0.04, -1.0, 0.1), D(0, -0.1, -1.0), 2.0, 7.0, 0.0, 12.0),
            Hold(H(1.0, 2.6, 7.0), D(-0.04, -1.0, 0.1), D(0, -0.1, -1.0), 2.0, 7.0, 0.0, 12.0),
            Hold(H(6.6, 2.8, 6.6), D(0.2, -0.5, 1.0), D(0, 1.0, 0.5), -8.0, None, 0.0, 5.0),
            Hold(H(6.6, 3.4, 5.8), D(0.12, 0.8, 0.7), D(0, 0.7, -0.8), -16.0, None, 2.0, 2.0), rest()],
            [(0, 0), (6.6, 1), (9.4, 2), (11.6, 3), (14, 4), (20.5, 5), (25, 6), (28.6, 7), (33.6, 8), (34, 8)], 34, [(10, 18)],
            "Murakumogiri: turned point down in the air and driven into the ground under the falling body", floor=False),
    ]


def guard_pose():
    import anim
    import supreme_blades as sb
    return anim.Anim(sb.read("sword_guard_naginata")).pose(0)


def make(name):
    import supreme_blades as sb
    sb._naginata()
    swing = next(s for s in swings() if s.name == name)
    g = guard_pose()
    poses, notes = pr.solve(swing, g, g)
    data = pr.clip(swing, poses)
    pr.write(OUT, data)
    return name, notes, pr.faults(data, floor=swing.floor)


def main():
    want = sys.argv[1:]
    names = [s.name for s in swings() if not want or any(w in s.name for w in want)]
    with ProcessPoolExecutor(3) as pool:
        for name, notes, faults in pool.map(make, names):
            print(name)
            for n in notes + faults:
                print("   ", *n)


if __name__ == "__main__":
    main()
