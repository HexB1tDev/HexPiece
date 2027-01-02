#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Maser Cannon's clip (soru_maser), M: Napoleon called into the hand and pointed straight ahead, level, while it charges and fires.

The right hand comes up by the right shoulder as Napoleon leaps into it (soru/IkokuRules.FLY, as Ikoku Sovereignty's catch); both hands close on him
and draw him back to the hip, then thrust him straight out ahead: both arms out behind him, the body leaning in, his blade level out of the fists with
only its hooked point curling up at the far end. The beam leaves the front of that curve, at the height of the hands (soru/MaserRules HILT_*, FRONT_*).
While Prometheus and Zeus blast their fire and lightning into the blade (MaserRules.POURED to BREATH) the arms shudder harder and harder and the body is
pushed back; for one breath everything is still; the needle of the beam leaves at CHARGE with a flick, and when it swells (NEEDLE ticks on) the recoil
throws arms and body back, then they lean into it, shaking, until it is over (FIRE); then home to the Kanabo's stance by MaserRules.STANCE_END (when
Napoleon goes back where he was, server/MaserServer lets the clip go from MaserRules.BACK, so the arm comes down as he hops back). No head and no legs
keyed.

Both arms and the wrist are solved here for the blade as it is drawn (tools/napoleon_preview.sword_units): his length level along the aim, his hook
up, every point of him off the head and the body, the wrist within a body's, the left hand clamped on behind the right.

Usage: python3 tools/maser_clip.py [--classes dir]   (a compile of src/main/java; default build/classes)
"""
import argparse
import json
import math
import multiprocessing
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import anim  # noqa: E402
import napoleon_clips as nc  # noqa: E402
import napoleon_preview as nap  # noqa: E402
import sword_rig as rig  # noqa: E402

NAME = "soru_maser"
PATH = os.path.join(nap.CLIPS, NAME + ".json")
# soru/MaserRules' clock
POURED = 16
BREATH = 58
CHARGE = 64
NEEDLE = 7
FIRE = 52
BACK = CHARGE + FIRE + 2
END = BACK + 4
ARM = ("pitch", "yaw", "roll", "bend")
WRIST = ("pitch", "yaw", "roll")
# the catch and the Kanabo's stance (sword_idle_mace as Napoleon's owner stands: where the clip begins and ends): sword arm, wrist, left arm, body
CATCH = ((4.51, 24.0, 2.43, -88.74), (14.64, 43.72, 46.26), (6.0, 0.0, -8.0, -10.0), (-10.0, 4.0))
HOME = ((-14.87, -16.12, 29.74, 4.42), (37.89, 62.29, 13.23), (-25.0, 24.08, -24.94, -22.66), (-6.0, 2.0))
# the three poses it is made of: the body (yaw, bend), the right fist (blocks: right, up, back), the blade's lift, and the left hand from the right
DRAWN = ((-34.0, 6.0), (0.40, 1.12, -0.24), 16.0, (-0.06, 0.0, -0.14))
HOLD = ((20.0, 6.0), (0.12, 1.25, -0.68), 11.0, (-0.10, -0.04, 0.16))
THROWN = ((4.0, -12.0), (0.20, 1.38, -0.46), 25.0, (-0.08, -0.04, 0.10))


def posed(arm, wrist, left, body):
    pose = anim.load(PATH).pose(0.0)
    pose["rightArm"].update(zip(ARM, arm))
    pose["rightItem"].update(zip(WRIST, wrist))
    pose["leftArm"].update(zip(ARM, left))
    pose["body"].update(yaw=body[0], bend=body[1])
    return pose


def fist(pose, side):
    """Where a fist is: blocks to the right, up, and back of the feet."""
    return np.array(rig.point(rig.layer_to_entity(pose) @ rig.fist_frame(pose, side), (0, 0, 0)))


def over(v, lo, hi):
    return max(0.0, lo - v) + max(0.0, v - hi)


def downhill(cost, first, seeds, spread=25.0):
    rng = np.random.default_rng(3)
    best = None
    for s in range(seeds):
        x, v = nc.simplex(cost, first if s == 0 else first + rng.normal(0.0, spread, len(first)), 20.0 if seeds > 1 else 6.0, 900)
        if best is None or v < best[1]:
            best = (x, v)
    return best


def solve(guard, start, body, at, lift=0.0, seeds=1):
    """The sword arm and wrist (ARM, WRIST: degrees) with the fist {at} (blocks: right, up, back) and his blade {lift} degrees over the level
    straight ahead, his hook up, near {start}."""
    r = math.radians(lift)
    ahead = np.array([0.0, math.sin(r), -math.cos(r)])
    hook = np.array([0.0, math.cos(r), math.sin(r)])
    first = np.array(start, float)

    def cost(x):
        pose = posed(x[:4], x[4:], (0, 0, 0, 0), body)
        m = nap.sword_units(pose, 0.0, nap.HAT_SCALE)[:3, :3]
        a = m @ np.array([0.0, 1.0, 0.0])
        u = m @ np.array([1.0, 0.0, 0.0])
        e1 = math.degrees(math.acos(float(np.clip(a @ ahead / np.linalg.norm(a), -1, 1))))
        e2 = math.degrees(math.acos(float(np.clip(u @ hook / np.linalg.norm(u), -1, 1))))
        near = over(x[0], -125, -15) ** 2 + over(x[1], -60, 60) ** 2 + over(x[2], -20, 75) ** 2 + 2 * over(x[3], -70, 0) ** 2
        return (0.8 * e1 ** 2 + 0.06 * e2 ** 2 + 0.5 * max(0.0, nc.strain(pose, 0.9)) ** 2 + 40 * max(0.0, max(guard.into(pose)) + nc.FIT) ** 2
                + 1500 * float(np.sum((fist(pose, "right") - np.array(at)) ** 2)) + 0.3 * near + 0.0005 * float(np.sum((x - first) ** 2)))

    return downhill(cost, first, seeds)


def clamp(start, arm, body, off, seeds=1):
    """The left arm (ARM) with its hand {off} (blocks: right, up, back) from the right fist: clamped on behind it."""
    first = np.array(start, float)

    def cost(x):
        pose = posed(arm[:4], arm[4:], x, body)
        past = sum((20.0 if what == "arm through the body" else 1.0) * by for what, by in rig.arm_strain(pose, "left"))
        near = over(x[0], -125, -15) ** 2 + over(x[1], -60, 60) ** 2 + over(x[2], -75, 20) ** 2 + 2 * over(x[3], -80, 0) ** 2
        return (900 * float(np.sum((fist(pose, "left") - fist(pose, "right") - np.array(off)) ** 2)) + 0.05 * past ** 2 + 0.3 * near
                + 0.0005 * float(np.sum((x - first) ** 2)))

    return downhill(cost, first, seeds)


def pose_of(job):
    """One of the three poses, solved: (the sword arm and wrist, the left arm, the body)."""
    (body, at, lift, off), classes = job
    guard = nc.Guard(classes)
    arm, price = solve(guard, (-60.0, -5.0, 66.0, -2.0, 36.0, 65.0, -40.0), body, at, lift, 6)
    left, more = clamp((-60.0, 30.0, -30.0, -20.0), arm, body, off, 6)
    return arm, left, body, price, more


def maser(classes):
    with multiprocessing.Pool(3) as pool:
        drawn, hold, thrown = pool.map(pose_of, [(p, classes) for p in (DRAWN, HOLD, THROWN)])
    for name, p in (("drawn back", drawn), ("held out", hold), ("thrown back", thrown)):
        print(f"{name}: {np.round(p[0], 1)} {np.round(p[1], 1)} for {p[3]:.1f}, {p[4]:.1f}")
    lean = hold[2]
    keys = [(0, "linear", CATCH[0] + CATCH[1], CATCH[2], CATCH[3]), (6, "inoutsine") + drawn[:3], (8, "linear") + drawn[:3],
            (11, "outexpo", hold[0], hold[1], (lean[0] + 4.0, lean[1] + 4.0)), (POURED - 1, "inoutsine") + hold[:3]]

    def shaken(way, by, back):
        """Both arms shaken together {way} by {by}, the body pushed {back}."""
        arm = np.array(hold[0], float)
        left = np.array(hold[1], float)
        for a in (arm, left):
            a[0] += way * 1.1 * by  # up and down, the blade with it
            a[1] += way * 0.7 * by
        arm[6] += way * 1.2 * by
        return arm, left, (lean[0] + way * 0.8 * by, lean[1] - back)

    k = 0
    for t in range(POURED + 1, BREATH - 1, 2):
        # the two blasting into him: the arms shudder, harder as he fills, the body pushed back
        u = (t - POURED) / (BREATH - POURED)
        keys.append((t, "inoutsine") + shaken(1.0 if k % 2 == 0 else -1.0, 0.3 + 1.2 * u, 3.0 * u))
        k += 1
    still, left, _ = shaken(0.0, 0.0, 0.0)
    keys += [(BREATH, "outsine", still, left, lean), (CHARGE - 1, "inoutsine", still, left, (lean[0] + 3.0, lean[1] + 1.5)),
             (CHARGE + 1, "outexpo") + shaken(-1.0, 2.2, 5.0), (CHARGE + NEEDLE - 1, "inoutsine", still, left, (lean[0] + 2.0, lean[1] + 1.0)),
             (CHARGE + NEEDLE + 1, "outexpo") + thrown[:3], (CHARGE + NEEDLE + 7, "outsine", still, left, lean)]
    for t in range(CHARGE + NEEDLE + 9, CHARGE + FIRE - 4, 2):
        keys.append((t, "inoutsine") + shaken(1.0 if k % 2 == 0 else -1.0, 1.1, -3.0 if k % 2 == 0 else -1.0))
        k += 1
    keys += [(CHARGE + FIRE, "inoutsine", still, left, lean), (BACK, "inoutsine", still, left, lean), (END, "inoutsine", HOME[0] + HOME[1], HOME[2], HOME[3])]
    return keys


def written(keys):
    moves = []

    def key(t, easing, part, values):
        for channel, value in values:
            moves.append({"tick": t, "easing": easing, part: {channel: round(float(value), 2)}})

    for t, easing, arm, left, body in keys:
        key(t, easing, "body", (("x", 0), ("y", 0), ("z", 0), ("pitch", 0), ("yaw", body[0]), ("roll", 0), ("bend", body[1])))
        key(t, easing, "torso", (("pitch", 0), ("yaw", 0), ("roll", 0)))
        key(t, easing, "leftArm", zip(ARM, left))
        key(t, easing, "rightItem", (("y", 0),))
        key(t, easing, "leftItem", (("x", 0), ("y", 0), ("z", 0), ("pitch", 0), ("yaw", 0), ("roll", 0)))
        key(t, easing, "rightArm", zip(ARM, arm[:4]))
        key(t, easing, "rightItem", zip(WRIST, arm[4:]))
    return {"version": 3, "name": NAME, "author": "HexB1tDev", "description":
            "M, Maser Cannon (tools/maser_clip.py): Napoleon caught by the right shoulder as he leaps into the hand, both hands drawing him back to "
            "the hip, then thrusting him straight out ahead, the body leaning in behind him, his blade level with its hooked point curling up at the far "
            "end; the arms shuddering harder and harder as Prometheus and Zeus blast into him; one still breath; the needle of the beam with a flick, the "
            "recoil of its swelling throwing arms and body back, then leaning into it, shaking, until it is over; then home.",
            "emote": {"beginTick": 0, "endTick": END, "stopTick": END + 4, "isLoop": False, "returnTick": 0, "degrees": True,
                      "easeBeforeKeyframe": True, "moves": moves}}


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--classes", default=None)
    args = ap.parse_args()
    data = written(maser(args.classes))
    guard = nc.Guard(args.classes)
    with open(PATH, "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")
    clip = anim.Anim(data)
    worst = max((max(guard.into(clip.pose(t * 0.5))), t * 0.5) for t in range(END * 2 + 1))
    strained = max((nc.strain(clip.pose(t * 0.5)), t * 0.5) for t in range(END * 2 + 1))
    print(f"{NAME}: deepest {worst[0]:+.2f} px at tick {worst[1]} (off when negative), most past a natural arm {strained[0]:+.1f} at tick {strained[1]}")


if __name__ == "__main__":
    main()
