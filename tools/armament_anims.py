#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Armament Haki's own clip (armament_activate.json): the right fist brought up before the shoulder and clenched while the black
climbs the arms (client/haki/HakiSkin takes a second over it), then both thrown down to either side as it sets, the chest out. The arms and the lean of the
upper body only: the legs and the head stay the game's own, so it plays standing, walking or running. Who plays it at all is the
server's to say (server/HakiCoat).

Usage: python3 tools/armament_anims.py
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np  # noqa: E402
import anim  # noqa: E402
import sword_rig as rig  # noqa: E402
from style_anims import OUT, PARTS, arm, mirror, p  # noqa: E402

NAME = "armament_activate"
KEYED = ("body", "torso", "rightArm", "leftArm")


def spot(q, side, y):
    """The middle of an arm, y px below its pivot (4 the elbow, 10 the finger tips), in the upper body's own frame (px: x its left, y down, z back)."""
    part = side + "Arm"
    m = rig.part_matrix(q, part, rig.ARM_PIVOT[part])
    if y > 4.0:
        m = m @ rig.forearm_bend(q, part)
    return np.array(rig.point(m, (-1.0 if side == "right" else 1.0, y, 0.0)))


def reach(q, side, fist, seed):
    """{q} with {side}'s fist at {fist}, the elbow hanging below it and near the ribs."""
    def posed(v):
        r = {k: dict(x) for k, x in q.items()}
        r[side + "Arm"] = {"pitch": v[0], "yaw": v[1], "roll": v[2], "bend": v[3]}
        return r

    def cost(v):
        r = posed(v)
        d = spot(r, side, 9.0) - fist
        c = 4.0 * float(d @ d) - 0.5 * float(spot(r, side, 4.0)[1]) + 0.02 * rig.strain_cost(p(r), side)
        return c + 0.02 * max(0.0, v[3] + 8.0) ** 2 + 0.02 * max(0.0, -128.0 - v[3]) ** 2 + 2.0e-4 * (v[1] ** 2 + v[2] ** 2)

    v = np.array([seed[k] for k in ("pitch", "yaw", "roll", "bend")], float)
    least, step = cost(v), 16.0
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
    return posed(v)


def raised(right, left, **body):
    """The right fist held up before the shoulder, the left one drawn back beside the hip."""
    q = p(torso={}, **body)
    q = reach(q, "right", np.array(right, float), arm(-70, 0, 0, -100))
    return reach(q, "left", np.array(left, float), mirror(arm(20, 0, 12, -70)))


# the fists' places in the upper body's frame (px): the right one up beside the chin, clear of the face, then drawn in as it clenches
UP_R, UP_L = (-7.6, 0.7, -7.2), (7.2, 8.4, -1.4)
TIGHT_R, TIGHT_L = (-7.0, 1.6, -7.2), (7.5, 7.8, -0.2)


def beats():
    """(tick, easing, pose), nothing keyed on tick 0: every part eases out of whatever the player was doing."""
    draw = p(rightArm=arm(24, 0, 16, -38), leftArm=mirror(arm(-16, 0, 10, -30)), body={"bend": 5})
    up = raised(UP_R, UP_L, body={"bend": -3})
    tight = raised(TIGHT_R, TIGHT_L, body={"bend": 5})
    out = [(3, "outsine", draw), (6, "outexpo", up), (9, "inoutsine", tight)]
    for i, tick in enumerate(range(10, 17)):
        shake = (1 if i % 2 == 0 else -1) * (1.2 + 0.3 * i)
        q = p(tight)
        q["rightArm"] = dict(q["rightArm"], pitch=q["rightArm"]["pitch"] + shake, roll=q["rightArm"]["roll"] + shake * 0.7)
        q["leftArm"] = dict(q["leftArm"], roll=q["leftArm"]["roll"] + shake * 0.5)
        out.append((tick, "inoutsine", q))
    down = arm(14, 0, 32, -26)
    over = arm(20, 0, 38, -20)
    hold = arm(-2, 0, 24, -48)
    out += [(17, "inoutsine", tight), (19, "outexpo", p(rightArm=down, leftArm=mirror(down), body={"bend": -8})),
            (21, "outback", p(rightArm=over, leftArm=mirror(over), body={"bend": -10})),
            (26, "inoutsine", p(rightArm=hold, leftArm=mirror(hold), body={"bend": -4}))]
    return out


def main():
    moves = []
    timeline = beats()
    end = timeline[-1][0]
    for tick, easing, q in timeline:
        for part in KEYED:
            for channel in (PARTS[part] if part != "body" else ("bend",)):
                moves.append({"tick": tick, "easing": easing, part: {channel: round(float(q.get(part, {}).get(channel, 0.0)), 3)}})
    data = {"version": 3, "name": NAME, "author": "HexB1tDev",
            "description": "Armament Haki: the right fist brought up and clenched as the black climbs the arms, then both thrown down to either side "
                           "as it sets.",
            "emote": {"beginTick": 0, "endTick": end, "stopTick": end + 5, "isLoop": False, "returnTick": 0, "degrees": True,
                      "easeBeforeKeyframe": True, "moves": moves}}
    path = os.path.join(OUT, NAME + ".json")
    with open(path, "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")
    for tick, _, q in timeline:
        for side in ("right", "left"):
            for what, by in rig.arm_strain(p(q), side):
                if what not in ("wrist tipped", "hand turned", "wrist bent"):
                    print("tick", tick, side, what, round(by, 1))
    clip = anim.load(path)
    hidden = [t / 2.0 for t in range(2 * end) if anim.face_covered(clip.pose(t / 2.0))]
    print("wrote", NAME, anim.lint(clip), "a fist before the face at", hidden)


if __name__ == "__main__":
    main()
