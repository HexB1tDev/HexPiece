#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Murakumogiri's own swings: a great naginata is slow to wind up and falls all at once. Every cut comes off the shoulder it rests on (the
guard), is carried round behind the body at the arm's whole length while the hips turn away, comes through in one great arc (tools/broad.py)
to behind the body on the other side, stands there a moment and is brought back onto the shoulder.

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
import broad as br  # noqa: E402
from broad import K  # noqa: E402
from pole_rig import D, H  # noqa: E402

SLOW = 2
OUT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "src/main/resources/assets/hexhaki/player_animation")
# resting on the right shoulder: the fist in front of it, the shaft up and back over it, the edge to the sky, the head behind
GUARD = dict(fist=H(6.0, 4.4, 6.4), way=D(0.13, 0.66, -1.0), edge=D(0.0, 1.0, 0.66), right=-18.0)


# the great swings (tools/broad.py): one hand at the end of the shaft, the whole arm's length out, the weapon swung through one tilted
# plane from behind the body on one side to behind it on the other; the left arm thrown out against its weight. Slow to wind up, and then
# the blow falls at once. GRIP: where along the shaft the right fist closes; the butt end stands out behind the hand
GRIP = -28.0


def arc(name, keys, edge, end, windows, text, **kw):
    guard = (GUARD["fist"], pr.unit(GUARD["way"]), pr.unit(GUARD["edge"]), GUARD["right"], {"yaw": 0.0, "bend": 0.0}, br.EASY)
    return br.Arc(name + "_naginata", keys, edge, end, guard, windows, "Murakumogiri: " + text, first=kw.pop("first", (0.0, 5.0)), **kw)


def G(t, arm, blade, tilt, yaw, bend=2.0, **kw):
    kw.setdefault("grip", GRIP)
    return K(t, arm, blade, tilt, yaw, bend, **kw)


def to_left(tilt, bend=0.0, low=0.0, wind=0.0):
    """A blow from behind the right side round to behind the left: wound up to tick 7, held a breath, let go through 8 to 12."""
    return [G(0, 100, 120, tilt * 0.6, -14, 0, free=br.EASY), G(6.5, 130, 196 + wind, tilt, -50, bend - 4, free=br.WIDE),
            G(8, 134, 204 + wind, tilt, -54, bend - 4, free=br.WIDE), G(9.2, 108, 128, tilt, -36, bend, free=br.WIDE),
            G(10.4, 40, 24, tilt, -4, bend + 3, free=br.WIDE), G(11.6, -28, -66, tilt * 0.9, 28, bend + 5 + low, free=br.BACK),
            G(13.4, -58, -116, tilt * 0.8, 44, bend + 5 + low, free=br.BACK), G(18.5, -62, -124, tilt * 0.8, 46, bend + 5 + low, free=br.BACK)]


def to_right(tilt, bend=0.0, low=0.0):
    """And one from behind the left side round to behind the right."""
    low_hand = max(tilt, -10.0)   # the hand goes round below the face
    return [G(0, 20, 40, tilt * 0.4, 6, 0, free=br.EASY), G(6.5, -62, -146, tilt, 46, bend - 3, free=br.WIDE, rise=low_hand),
            G(8, -64, -154, tilt, 50, bend - 3, free=br.WIDE, rise=low_hand), G(9.2, -46, -96, tilt, 36, bend, free=br.WIDE, rise=low_hand),
            G(10.4, 14, 4, tilt, 6, bend + 3, free=br.WIDE), G(11.6, 78, 92, tilt * 0.9, -26, bend + 4 + low, free=br.BACK),
            G(13.4, 110, 150, tilt * 0.8, -42, bend + 4 + low, free=br.BACK), G(18.5, 114, 160, tilt * 0.8, -44, bend + 4 + low, free=br.BACK)]


def swings():
    return [
        arc("sword_kesa", to_left(38.0), br.LEFT, 28, [(8, 12)], "from high behind the right shoulder down across to behind the left"),
        arc("sword_gyaku_kesa", to_right(-38.0), br.RIGHT, 28, [(8, 12)], "from high behind the left shoulder down across to behind the right"),
        arc("sword_yoko", to_left(6.0), br.LEFT, 26, [(8, 12)], "level from behind the right side all the way round to behind the left"),
        arc("sword_gyaku_yoko", to_right(-4.0), br.RIGHT, 26, [(8, 12)], "level from behind the left side all the way round to behind the right"),
        arc("sword_tsuki", [
            G(0, 60, 60, 70, -10, 0, free=br.AIM), G(6, -120, 6, 80, -48, 1, reach=7.8, grip=-8.0, free=br.AIM),
            G(8.4, -124, 4, 80, -52, 1, reach=7.8, grip=-7.0, free=br.AIM), G(9.6, -60, 0, 84, -14, 3, reach=8.0, grip=-10.0, free=br.WIDE),
            G(11, -4, 0, 88, 40, 6, reach=8.4, grip=-18.0, free=br.BACK), G(13, 0, 0, 88, 48, 7, reach=8.4, grip=-20.0, free=br.BACK),
            G(18, 0, 0, 88, 48, 7, reach=8.4, grip=-20.0, free=br.BACK)], br.LEFT, 28, [(8, 14)],
            "drawn back at the full length of the arm and driven straight in, the shaft run out through the hand"),
        arc("sword_kiriage", [
            G(0, 100, 110, 20, -14, 0, free=br.EASY), G(6.5, 118, 196, -44, -48, 4, free=br.WIDE), G(8, 118, 200, -44, -50, 4, free=br.WIDE),
            G(9.4, 82, 108, -46, -30, 5, free=br.WIDE), G(10.6, 22, 10, -48, 0, 2, free=br.WIDE), G(12, -36, -70, -50, 28, -4, free=br.BACK),
            G(13.6, -56, -112, -50, 40, -6, free=br.BACK), G(18.5, -58, -118, -50, 42, -6, free=br.BACK)], br.LEFT, 28, [(8, 12)],
            "from low behind the right side up across past the left shoulder"),
        arc("sword_makko", [
            G(0, 92, 124, 80, -8, 0, grip=-20.0), G(8, 104, 196, 86, -12, -9, grip=-20.0, reach=8.0, free=br.WIDE),
            G(12, 108, 214, 86, -14, -11, grip=-20.0, reach=8.0, free=br.WIDE), G(13.4, 66, 96, 88, -4, -4, free=br.WIDE),
            G(14.8, 4, -10, 90, 14, 6, free=br.BACK), G(16, -28, -42, 90, 24, 9, free=br.BACK), G(23, -29, -43, 90, 25, 9, free=br.BACK)],
            br.LEFT, 34, [(12, 16)], "carried up behind the back and brought down through whatever stands ahead"),
        arc("sword_advancing_cut", to_left(16.0, 3.0, 1.0), br.LEFT, 26, [(8, 12)], "low across at the end of a long step"),
        arc("sword_pivot_cut", [
            G(0, 100, 120, 6, -14, 0, free=br.EASY), G(6.5, 128, 190, 4, -54, 0, free=br.WIDE), G(8, 130, 196, 4, -58, 0, free=br.WIDE),
            G(10, 90, 110, 4, -20, 3, free=br.WIDE), G(14, -70, -80, 2, 130, 4, free=br.WIDE), G(18, -230, -270, 2, 290, 4, free=br.WIDE),
            G(20, -300, -356, 2, 368, 4, free=br.BACK), G(22, -420, -482, 2, 402, 4, free=br.BACK), G(24, -422, -484, 2, 404, 4, free=br.BACK)],
            br.LEFT, 30, [(8, 20)], "a full turn on the heel behind the blade, everything round it cut", wrap=(24, 360.0), turned=360.0),
        arc("sword_aerial_cross", [
            G(0, 100, 130, 24, -14, 0, free=br.EASY), G(4, 128, 192, 40, -42, -4, free=br.WIDE), G(6, 44, 34, 40, -4, 2, free=br.WIDE),
            G(8, -44, -92, 36, 34, 5, free=br.BACK), G(10, -60, -124, 10, 42, 3, free=br.BACK), G(13.4, -62, -152, -40, 46, -3, free=br.WIDE, rise=-10.0),
            G(15.6, 6, -8, -40, 8, 3, free=br.WIDE), G(17.6, 86, 108, -38, -30, 5, free=br.BACK), G(19.6, 110, 152, -36, -42, 5, free=br.BACK),
            G(22, 112, 156, -36, -42, 5, free=br.BACK)], [(0, br.LEFT), (10, br.LEFT), (13.4, br.RIGHT)], 28, [(4, 8), (14, 18)],
            "down across to the left, and at once back down across to the right", first=(0.0, 3.4), floor=False),
        arc("sword_aerial_wheel", [
            G(0, 96, 130, 78, -10, 0, free=br.WIDE), G(5, 104, 176, 80, -16, -7, free=br.WIDE), G(7.4, 40, 40, 84, 0, 0, free=br.WIDE),
            G(9.6, -40, -66, 86, 10, 5, free=br.WIDE), G(12, -120, -154, 84, -30, 1, free=br.WIDE), G(14, -196, -236, 80, -46, -3, free=br.WIDE),
            G(16, -276, -308, 80, -14, -6, free=br.WIDE), G(18, -364, -394, 86, 12, 5, free=br.BACK), G(19.6, -384, -412, 88, 18, 7, free=br.BACK),
            G(23, -386, -414, 88, 19, 7, free=br.BACK)], br.LEFT, 30, [(6, 18)],
            "a whole upright circle at the side and down through the front again", floor=False),
        arc("sword_plunge", [
            G(0, 90, 100, 84, -8, 0, free=br.WIDE), G(6.4, 98, 104, 84, -14, -8, grip=-12.0, free=br.WIDE), G(9, 90, 20, 84, -14, -9, grip=-4.0, reach=8.0, free=br.WIDE),
            G(11.4, 34, -62, 86, 0, 0, grip=0.0, reach=8.0, free=br.WIDE), G(14, -14, -88, 88, 14, 7, grip=2.0, free=br.WIDE),
            G(21, -16, -89, 88, 15, 7, grip=2.0, free=br.WIDE), G(25, 10, -40, 86, 4, 3, grip=-8.0, free=br.WIDE)], br.LEFT, 34, [(10, 18)],
            "turned point down in the air and driven into the ground under the falling body", floor=False),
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
    data, notes = br.solve(swing, g, g, (pr.BUTT, pr.POINT))
    pr.write(OUT, data)
    return name, notes, [f for f in pr.faults(data, floor=swing.floor) if not f[1].endswith("jumps")]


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
