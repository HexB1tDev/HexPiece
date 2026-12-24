#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The player's arms while they carry their partner (cosy/CarryScene) or one of their little ones (cosy/CradleScene): one looped clip of
the arms alone for each, carry_hold.json and cradle_hold.json, so that the player walks, runs, jumps and looks about under it as ever. The
hands' places are the scenes' own (LEFT_HOLD, RIGHT_HOLD), so the arms and whoever is in them meet.

Usage: python3 tools/carry_anims.py
"""
import json
import os
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np  # noqa: E402
import anim  # noqa: E402
import sword_rig as rig  # noqa: E402
from style_anims import OUT, arm, p  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SCENES = os.path.join(ROOT, "src/main/java/com/hexhaki/piece/cosy")
CLIPS = (("carry_hold", "CarryScene.java", "Romance: the partner carried in the arms."),
         ("cradle_hold", "CradleScene.java", "Family: a little one held in the arms."))
# a slow breath (ticks), and how far it lifts the hands (degrees)
BREATH = 72
LIFT = 1.4


def holds(scene):
    """Both hands' places (blocks: right, ahead, up), in the clip's frame (it faces -z)."""
    text = open(os.path.join(SCENES, scene), encoding="utf-8").read()
    out = {}
    for side in ("left", "right"):
        r, u, h = (float(v) for v in re.search(side.upper() + r"_HOLD = \{([^}]*)\}", text).group(1).split(","))
        out[side] = np.array([r, h, -u])
    return out


def at(q, side, y):
    """The middle of an arm, y px below its pivot (4 the elbow, 10 the finger tips), in the clip's frame."""
    part = side + "Arm"
    m = rig.layer_to_entity(q) @ rig.part_matrix(q, part, rig.ARM_PIVOT[part])
    if y > 4.0:
        m = m @ rig.forearm_bend(q, part)
    return np.array(rig.point(m, (-1.0 if side == "right" else 1.0, y, 0.0)))


def reach(q, side, goal):
    """{q} with the tips of {side}'s fingers on {goal}, the elbow down by the player's side."""
    out = 1.0 if side == "right" else -1.0

    def posed(v):
        r = {k: dict(x) for k, x in q.items()}
        r[side + "Arm"] = {"pitch": v[0], "yaw": v[1], "roll": v[2], "bend": v[3]}
        return r

    def cost(v):
        r = posed(v)
        d = at(r, side, 10.0) - goal
        e = at(r, side, 4.0)
        c = 400.0 * float(d @ d) + 1.5 * float(e[1]) - 0.4 * out * float(e[0])
        return c + 0.02 * max(0.0, v[3] + 8.0) ** 2 + 0.02 * max(0.0, -120.0 - v[3]) ** 2 + 2.0e-5 * (v[1] ** 2 + v[2] ** 2)

    best = None
    for start in ((-30.0, 0.0, 6.0 * out, -70.0), (-60.0, 10.0 * out, 0.0, -40.0), (-20.0, -10.0 * out, 14.0 * out, -90.0)):
        v = np.array(start)
        least = cost(v)
        step = 16.0
        while step > 0.05:
            moved = False
            for i in range(4):
                for s in (step, -step):
                    w = v.copy()
                    w[i] += s
                    c = cost(w)
                    if c < least - 1.0e-9:
                        v, least, moved = w, c, True
            if not moved:
                step *= 0.5
        if best is None or least < best[0]:
            best = (least, v)
    return posed(best[1])


def pose(scene):
    q = p(rightArm=arm(0, 0, 0), leftArm=arm(0, 0, 0))
    for side, goal in holds(scene).items():
        q = reach(q, side, goal)
    return q


def clip(name, scene, about):
    q = pose(scene)
    for side, goal in holds(scene).items():
        print(side, {k: round(float(v), 2) for k, v in q[side + "Arm"].items()}, "off by %.4f" % np.linalg.norm(at(q, side, 10.0) - goal),
              "elbow", np.round(at(q, side, 4.0), 3))
    moves = []
    for tick in (0, BREATH // 2, BREATH):
        for part in ("rightArm", "leftArm"):
            for channel, value in q[part].items():
                up = LIFT if tick == BREATH // 2 and channel == "pitch" else 0.0
                moves.append({"tick": tick, "easing": "linear" if tick == 0 else "inoutsine", part: {channel: round(float(value) - up, 3)}})
    data = {"version": 3, "name": name, "author": "HexB1tDev", "description": about,
            "emote": {"beginTick": 0, "endTick": BREATH, "stopTick": BREATH, "isLoop": True, "returnTick": 0, "degrees": True,
                      "easeBeforeKeyframe": True, "moves": moves}}
    path = os.path.join(OUT, name + ".json")
    with open(path, "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")
    print("wrote", name, anim.lint(anim.load(path)))


def main():
    for name, scene, about in CLIPS:
        clip(name, scene, about)


if __name__ == "__main__":
    main()
