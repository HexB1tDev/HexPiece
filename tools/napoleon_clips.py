#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.3.3: Napoleon's own clips, from the Kanabo's, his great guard clear of the head and the body.

The owner, of 5.3.2's Napoleon: "it shrinks instead of like keeping the size or increasing ... It is a very, very big blade". From
5.3.3 his hat at the guard is the worn hat's own size (soru/NapoleonRules.SWORD_SCALE), about 1.25 blocks across, and in the Kanabo's
stance and cuts (written for Kaido's club, tools/sword_anims.py) it went 2.6 to 3.7 px into the head and 2 px into the body (at the
old size already 0.6 to 2.3). Each of the Kanabo's clips he plays is copied here with its sword arm and wrist eased, keyframe by keyframe
(the shoulder's pitch, yaw and roll, the wrist's), as little as will keep every point of him FIT px off the head and the body, his blade
turned as little as it can be (it is the same move, at the same pace, in the same rhythm), every pose within what build.py's sword pose
check calls natural (no wrist or arm past a body's, no fist in the face), then checked every quarter tick and solved again where a
moment between two keys still touches. A stance keyed every tick (the idle, the guard, the charge) is eased as one, steady. The client plays these for him (client/sword/SwordClient: "_mace" becomes
"_napoleon"); the server's cuts stay the Kanabo's paths.

Usage: python3 tools/napoleon_clips.py [--classes dir] [names]   (a compile of src/main/java; default build/classes)
       python3 tools/napoleon_clips.py [--classes dir] --audit [names]   (each clip against the natural-pose rules and its clearance)
"""
import argparse
import copy
import json
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import anim  # noqa: E402
import napoleon_preview as nap  # noqa: E402
import sword_anims as sa  # noqa: E402
import sword_rig as rig  # noqa: E402

CLIPS = nap.CLIPS
# the Kanabo's clips Napoleon plays (his cuts at the heavy pace even with Haki, his charge and release always Thunder Bagua's)
SOURCES = ["sword_idle_mace", "sword_guard_mace", "sword_clash_mace", "sword_quick_cut_mace", "sword_kesa_mace", "sword_gyaku_kesa_mace",
           "sword_yoko_mace", "sword_gyaku_yoko_mace", "sword_makko_mace", "sword_kiriage_mace", "sword_tsuki_mace",
           "sword_advancing_cut_mace", "sword_pivot_cut_mace", "sword_aerial_cross_mace", "sword_aerial_wheel_mace",
           "sword_charge_mace_haki", "sword_release_mace_haki"]
CHANNELS = [("rightArm", "pitch"), ("rightArm", "yaw"), ("rightArm", "roll"), ("rightArm", "bend"), ("rightItem", "pitch"),
            ("rightItem", "yaw"), ("rightItem", "roll")]
# the elbow may straighten (bend toward 0: the fist further out), never fold past where the Kanabo's has it nor past straight
# how far off the head and the body every point of him stays (px), and what a quarter tick may still miss by before it is solved again
FIT = 0.35
SLACK = 0.1
# more keys than this to a clip: a stance keyed every tick, eased as one (see steady)
STEADY_KEYS = 40
# the natural pose's weight where a key must be solved again (see make)
NATURAL_HARD = 80.0
BOXES = (("head", ((-4, 4), (-8, 0), (-4, 4))), ("body", ((-4, 4), (0, 12), (-2, 2))))


def target(name):
    return name.replace("_mace", "_napoleon")


class Guard:
    def __init__(self, classes):
        q, _rgb, _alpha = nap.mesh("sword", 1.0, 0.0, -1, 0.0, classes=classes)
        own = q.reshape(-1, 3)
        rng = np.random.default_rng(5)
        keep = rng.choice(len(own), size=min(len(own), 2500), replace=False)
        self.points = np.c_[own[keep], np.ones(len(keep))]

    def into(self, pose):
        """How deep (px) he is in the head and in the body (negative: that far off)."""
        m = nap.sword_units(pose, 0.0, nap.HAT_SCALE)
        pts = self.points @ m.T
        out = []
        for name, box in BOXES:
            inv = np.linalg.inv(rig.layer_to_entity(pose) @ rig.part_matrix(pose, name, (0.0, 0.0, 0.0)))
            loc = pts @ inv.T
            depth = np.min(np.stack([loc[:, i] - box[i][0] for i in range(3)] + [box[i][1] - loc[:, i] for i in range(3)]), axis=0)
            out.append(float(depth.max()))
        return out


def blade_dir(pose):
    m = nap.sword_units(pose, 0.0, nap.HAT_SCALE)
    d = (m @ np.array([0, 8.0, 0, 1]))[:3] - (m @ np.array([0, 1.0, 0, 1]))[:3]
    return d / np.linalg.norm(d)


def strain(pose, soft=1.0):
    """How far (the check's own units over its limit times {soft}) the pose is past what a body does, by build.py's sword pose check
    (tools/sword_anims.clearance): the arm turned, folded or bent past a body's (8 degrees of slack), the arm through the body (0.4 px),
    the fist in the head or before the face. Negative: within."""
    worst = -1.0
    for what, by in rig.arm_strain(pose, "right"):
        limit = 0.4 if what == "arm through the body" else 8.0
        worst = max(worst, (by - limit * soft) * (10.0 if what == "arm through the body" else 1.0))
    # the fist: how deep in the head or the space before the face (px; the boxes and margins of the check), measured so the solver
    # has a slope to follow (a flat penalty left it stuck in front of the face), with a px of room before it when solving (soft < 1)
    depth = fist_in(pose) + (1.0 - soft) * 5.0
    if depth > 0.0:
        worst = max(worst, 1.0 + 3.0 * depth)
    return worst


def fist_in(pose):
    """How deep (px) the right fist is in the head or before the face, as sword_anims.clearance's boxes have them (negative: out)."""
    inv = np.linalg.inv(sa.head_box(pose))
    q = rig.point(inv, rig.point(rig.layer_to_entity(pose) @ rig.fist_frame(pose, "right"), (0, 0, 0)))
    deepest = -99.0
    for lo, hi, margin in (((-4, -8, -4), (4, 0, 4), 0.3), ((-4.5, -8.5, -9.5), (4.5, 1.0, -4.0), 0.0)):
        deepest = max(deepest, min(min(q[i] - (lo[i] + margin), (hi[i] - margin) - q[i]) for i in range(3)))
    return deepest


def bad(guard, pose):
    """How far past either bar a moment is: into the head or the body past FIT (less SLACK), or past a body's natural pose."""
    return max(max(guard.into(pose)) + FIT - SLACK, strain(pose))


def shifted(pose, x):
    p = copy.deepcopy(pose)
    for (part, ch), v in zip(CHANNELS, x):
        p[part][ch] = p[part].get(ch, 0.0) + v
    return p


def simplex(cost, x0, size=10.0, rounds=600):
    """Nelder and Mead's downhill simplex from x0 (degrees)."""
    n = len(x0)
    pts = [np.array(x0, dtype=float)]
    for i in range(n):
        q = np.array(x0, dtype=float)
        q[i] += size
        pts.append(q)
    vals = [cost(q) for q in pts]
    for _ in range(rounds):
        order = np.argsort(vals)
        pts = [pts[i] for i in order]
        vals = [vals[i] for i in order]
        if abs(vals[-1] - vals[0]) < 1e-7 and np.max(np.abs(pts[-1] - pts[0])) < 0.05:
            break
        mid = np.mean(pts[:-1], axis=0)
        xr = mid + (mid - pts[-1])
        fr = cost(xr)
        if fr < vals[0]:
            xe = mid + 2.0 * (mid - pts[-1])
            fe = cost(xe)
            pts[-1], vals[-1] = (xe, fe) if fe < fr else (xr, fr)
        elif fr < vals[-2]:
            pts[-1], vals[-1] = xr, fr
        else:
            xc = mid + 0.5 * (pts[-1] - mid)
            fc = cost(xc)
            if fc < vals[-1]:
                pts[-1], vals[-1] = xc, fc
            else:
                pts = [pts[0] + 0.5 * (q - pts[0]) for q in pts]
                vals = [cost(q) for q in pts]
    i = int(np.argmin(vals))
    return pts[i], vals[i]


def solve(guard, pose, start, natural=2.0):
    """The least easing of the arm and wrist (degrees, CHANNELS) that keeps him FIT off the head and the body, near {start}: the
    downhill simplex from where the last key was, from nothing, and from a few turns about them, the best kept."""
    d0 = blade_dir(pose)
    bend0 = pose["rightArm"].get("bend", 0.0)
    lo, hi = (bend0, 0.0) if bend0 <= 0.0 else (0.0, bend0)

    def cost(x):
        p = shifted(pose, x)
        bend = p["rightArm"]["bend"]
        folded = max(0.0, lo - bend) + max(0.0, bend - hi)  # the elbow only ever straightens
        head, body = guard.into(p)
        turned = np.degrees(np.arccos(np.clip(np.dot(blade_dir(p), d0), -1.0, 1.0)))
        return (40.0 * max(0.0, head + FIT) ** 2 + 40.0 * max(0.0, body + FIT) ** 2 + 0.001 * float(np.sum(x ** 2))
                + 0.001 * float(np.sum((x - start) ** 2)) + 0.008 * turned ** 2 + 0.5 * folded ** 2
                + natural * max(0.0, strain(p, 0.8)) ** 2)

    zero = np.zeros(len(CHANNELS))
    if max(guard.into(pose)) <= -FIT and strain(pose, 0.8) <= 0.0 and not np.any(start):
        return zero
    rng = np.random.default_rng(int(abs(pose["rightArm"]["pitch"]) * 100) % 9973)
    seeds = [np.array(start, dtype=float), zero] + [np.array(start, dtype=float) + rng.normal(0.0, 18.0, len(CHANNELS)) for _ in range(2)]
    best, value = zero, cost(zero)
    for seed in seeds:
        x, v = simplex(cost, seed)
        if v < value:
            best, value = x, v
    return best


def steady(guard, source, keys):
    """One easing for the whole of a stance (a loop keyed every tick, its arm breathing): solved for every moment of it at once, so
    the arm never trembles from one tick to the next (each tick solved on its own came out up to 3 degrees apart) and the loop
    closes where it opens."""
    poses = [source.pose(t) for t in keys[::max(1, len(keys) // 28)]]
    d0 = [blade_dir(p) for p in poses]

    def cost(x):
        total = 0.0
        for p0, b0 in zip(poses, d0):
            p = shifted(p0, x)
            bend = p["rightArm"]["bend"]
            bend0 = p0["rightArm"].get("bend", 0.0)
            lo, hi = (bend0, 0.0) if bend0 <= 0.0 else (0.0, bend0)
            folded = max(0.0, lo - bend) + max(0.0, bend - hi)
            head, body = guard.into(p)
            turned = np.degrees(np.arccos(np.clip(np.dot(blade_dir(p), b0), -1.0, 1.0)))
            total += (40.0 * max(0.0, head + FIT) ** 2 + 40.0 * max(0.0, body + FIT) ** 2 + 0.008 * turned ** 2 + 0.5 * folded ** 2
                      + 2.0 * max(0.0, strain(p, 0.8)) ** 2)
        return total / len(poses) + 0.001 * float(np.sum(x ** 2))

    rng = np.random.default_rng(11)
    best, value = np.zeros(len(CHANNELS)), cost(np.zeros(len(CHANNELS)))
    for seed in [np.zeros(len(CHANNELS))] + [rng.normal(0.0, 18.0, len(CHANNELS)) for _ in range(3)]:
        x, v = simplex(cost, seed)
        if v < value:
            best, value = x, v
    return best


def rebuilt(data, source_anim, offsets):
    """The clip with CHANNELS keyed at every tick in {offsets} (the source's value there plus the offset), their other keys dropped."""
    out = copy.deepcopy(data)
    emote = out["emote"]
    moves = [m for m in emote["moves"] if not any(part in m and ch in m[part] for part, ch in CHANNELS)]
    for (part, ch), column in zip(CHANNELS, range(len(CHANNELS))):
        frames = source_anim.tracks.get((part, ch), [])
        for tick in sorted(offsets):
            # the easing of the segment the key falls in (the next key's own, easeBeforeKeyframe), or its own if it is a key
            easing = "linear"
            for f in frames:
                if f[0] >= tick - 1e-9:
                    easing = f[2]
                    break
            value = source_anim.value(part, ch, tick) + offsets[tick][column]
            moves.append({"tick": tick, "easing": easing, part: {ch: round(float(value), 2)}})
    moves.sort(key=lambda m: m["tick"])
    emote["moves"] = moves
    return out


def make(guard, name, out=None, note=None):
    """{name}'s clip fitted for him, written as {out} (default: its "_napoleon" name; tools/conquest_clip.py fits its own in place)."""
    out = out or target(name)
    path = os.path.join(CLIPS, name + ".json")
    with open(path, encoding="utf-8") as handle:
        data = json.load(handle)
    source = anim.Anim(data)
    keys = sorted({f[0] for part, ch in CHANNELS for f in source.tracks.get((part, ch), [])})
    end = max(source.end, max(keys) if keys else 0)
    offsets = {}
    if len(keys) > STEADY_KEYS:
        # a stance keyed every tick: one easing for all of it (steady, and the loop closes)
        x = steady(guard, source, keys)
        offsets = {t: x for t in keys}
        rounds = 0
    else:
        last = np.zeros(len(CHANNELS))
        for t in keys:
            last = solve(guard, source.pose(t), last)
            offsets[t] = last
        rounds = 16
    result = rebuilt(data, source, offsets)
    worst = -99.0
    tried = set()
    for _round in range(rounds + 1):
        check = anim.Anim(result)
        worst, at = -99.0, None
        t = 0.0
        while t <= end + 1e-9:
            b = bad(guard, check.pose(t))
            if b > worst:
                worst, at = b, t
            t += 0.25
        if worst <= 0.0 or at is None or _round == rounds:
            break
        # a moment between keys still past a bar: a key of its own there (playerAnimator's keys are whole ticks), solved from its
        # nearest key's easing; if both whole ticks round it are keys already, it is as close as the arm allows
        free = [k for k in (int(np.floor(at)), int(np.ceil(at))) if k not in offsets and 0 <= k <= end]
        if not free:
            # both whole ticks round it are keys: the nearest solved again, once, the natural pose weighed far heavier than the clearance
            # (a fist before the face is worse than a pixel of guard in the head)
            k = min(offsets, key=lambda k: abs(k - at))
            if k in tried:
                break
            tried.add(k)
            offsets[k] = solve(guard, source.pose(k), offsets[k], natural=NATURAL_HARD)
            result = rebuilt(data, source, offsets)
            continue
        at = min(free, key=lambda k: abs(k - at))
        near = min(offsets, key=lambda k: abs(k - at))
        offsets[at] = solve(guard, source.pose(at), offsets[near])
        result = rebuilt(data, source, offsets)
    worst = max(max(guard.into(anim.Anim(result).pose(t * 0.25))) for t in range(int(end * 4) + 1))
    result["name"] = out
    result["description"] = (note or ("(5.3.3, Napoleon's: the Kanabo's, his sword arm eased out so his great guard clears the head and "
                                      "the body, tools/napoleon_clips.py) " + data.get("description", "")))
    with open(os.path.join(CLIPS, out + ".json"), "w", encoding="utf-8") as handle:
        json.dump(result, handle, indent=1)
        handle.write("\n")
    most = max(float(np.max(np.abs(v))) for v in offsets.values()) if offsets else 0.0
    return worst, most


def audit(guard, name):
    """One line for a clip of his, next to the Kanabo's it came from: build.py's sword pose check's natural-pose rules (the blade's
    own checks left out: those are the Kanabo's blade's; his guard is measured here instead), read at the Kanabo's pace, and how long
    and how deep his guard is in the head or the body (every quarter tick)."""
    sa.SOLVE = False
    if not sa.MOVES:
        sa.build()
    slowed = sa.slowed
    sa.slowed = lambda n: slowed(n.replace("_napoleon", "_mace"))  # his cuts are read at the Kanabo's slow pace too
    line = []
    for clip in (name, target(name)):
        problems = []
        if name in sa.MOVES:
            move = copy.copy(sa.MOVES[name])
            move.name = clip
            problems = [p for p in sa.clearance(move) if "sword through" not in p[1] and "blade through" not in p[1]]
        a = anim.load(os.path.join(CLIPS, clip + ".json"))
        touching, worst, t = 0, -99.0, 0.0
        while t <= a.end + 1e-9:
            d = max(guard.into(a.pose(t)))
            touching += d > 0.5
            worst = max(worst, d)
            t += 0.25
        line.append(f"{len(problems)} unnatural {problems[:1]}, {touching / 4:.2f} ticks over 0.5 px, deepest {worst:+.2f}")
    sa.slowed = slowed
    return f"{target(name)}: {line[1]} | the Kanabo's: {line[0]}"


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--classes", default=None)
    ap.add_argument("--audit", action="store_true", help="measure his clips against the checks instead of solving them")
    ap.add_argument("only", nargs="*")
    args = ap.parse_args()
    guard = Guard(args.classes)
    if args.audit:
        for name in args.only or SOURCES:
            print(audit(guard, name), flush=True)
        return
    for name in args.only or SOURCES:
        worst, most = make(guard, name)
        print(f"{target(name)}: deepest {worst:+.2f} px (off when negative), the arm eased at most {most:.1f} degrees")


if __name__ == "__main__":
    main()
