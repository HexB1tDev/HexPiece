# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Broad cuts: the weapon and the arm swung through one tilted plane, from behind the body on one side to behind it on the other, the
arm thrown out nearly straight the whole way (used by tools/blade_moves.py and tools/naginata_cuts.py, solved by tools/pole_rig.py).

A cut is written as keys (K) on its ticks, each a place on that plane as whoever stands before the fighter sees it: how far round the arm
and the blade are (degrees, 0 straight ahead, + to the right, 180 straight behind), how the plane leans (tilt: + the right side high, 90
upright), and the hips. The angles run on monotone curves, so nothing overshoots a key and the blow is as fast as its keys are close.
"""
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import pole_rig as pr  # noqa: E402
import sword_anims as sa  # noqa: E402
import sword_rig as rig  # noqa: E402

# the free arm: hanging easy, thrown out wide for balance, held out in front to aim along, raised behind as a fencer's
EASY = (6.0, 0.0, -8.0, -10.0)
WIDE = (-6.0, 0.0, -78.0, -8.0)
BACK = (38.0, 0.0, -56.0, -8.0)
AIM = (-66.0, 6.0, -14.0, -16.0)
FENCE = (26.0, 0.0, -78.0, -40.0)


# the edge's way: the blade goes to the right (or up), to the left (or down)
RIGHT, LEFT = 0.0, 180.0


# where a katana's or a saber's fist closes (model px along it): the middle of the handle, the guard clear of the hand and the pommel
# standing out below it
HILT = sa.HILT


class K:
    """One key: at tick t the arm {arm} degrees round and the blade {blade}, the plane leaning {tilt}, its front tipped up {lift}; reach:
    px from the shoulder to the fist (8.5: the arm straight); the body's yaw, bend and roll; grip: where along the shaft the fist closes; free: the left arm;
    rise: the lean of the plane the arm itself goes round in, where it is not the blade's (a hand kept below the face)."""

    def __init__(self, t, arm, blade, tilt, yaw, bend=2.0, reach=pr.STRAIGHT, lift=0.0, roll=0.0, grip=None, free=EASY, rise=None):
        self.t, self.arm, self.blade, self.tilt, self.yaw, self.bend = float(t), arm, blade, tilt, yaw, bend
        self.reach, self.lift, self.roll, self.free = reach, lift, roll, free
        self.rise = tilt if rise is None else rise
        self.grip = HILT if grip is None else grip


def _slerp(a, b, u):
    a, b = pr.unit(a), pr.unit(b)
    c = float(np.clip(a @ b, -1, 1))
    w = np.arccos(c)
    if w < 1e-4:
        return a
    if w > np.pi - 1e-3:
        b = pr.unit(b + np.array((0.01, 0.02, 0.0)))
        w = np.arccos(float(np.clip(a @ b, -1, 1)))
    return (np.sin((1 - u) * w) * a + np.sin(u * w) * b) / np.sin(w)


def ease(t, a, b):
    u = min(1.0, max(0.0, (t - a) / (b - a)))
    return u * u * (3 - 2 * u)


class Arc:
    """A clip of tools/pole_rig.solve's: its keys; edge: the way the edge is carried (RIGHT: to the right or up, LEFT: to the left or
    down), or [(tick, degrees)] where it turns over; the guard it comes back to over the ticks last, and the pose it takes up over the
    ticks first: the guard, or {begin} (another clip's {frame} at its end)."""

    def __init__(self, name, keys, edge, end, guard, windows, text, first=(0.0, 2.0), last=None, begin=None, floor=True, wrap=None, turned=0.0):
        from scipy.interpolate import PchipInterpolator
        self.name, self.keys, self.end, self.guard, self.windows, self.text = name, keys, end, guard, windows, text
        # turned: degrees the body has gone round by the end (a full turn), taken out of its yaw at wrap (tools/pole_rig.solve)
        self.over = turned
        self.first, self.last, self.floor, self.wrap = first, last or (keys[-1].t, end), floor, wrap
        at = [k.t for k in keys]
        self.begin, self.edge = begin or guard, edge if isinstance(edge, (list, tuple)) else [(0.0, edge)]
        table = np.array([[k.arm, k.blade, k.tilt, k.yaw, k.bend, k.reach, k.lift, k.roll, k.grip, *k.free, k.rise] for k in keys], float)
        self.curve = PchipInterpolator(at, table, axis=0)
        self.span = (at[0], at[-1])

    def plane(self, t):
        v = self.curve(min(self.span[1], max(self.span[0], t)))
        arm, blade, tilt, yaw, bend, reach, lift, roll, grip = (float(x) for x in v[:9])
        body = {"yaw": yaw, "bend": bend, "roll": roll, "pitch": 0.0}
        over = np.radians(float(np.interp(t, [x for x, _ in self.edge], [y for _, y in self.edge])))
        p = np.radians(lift)
        ahead = np.array((0.0, np.sin(p), np.cos(p)))

        def way(a, lean=tilt):
            r = np.radians(lean)
            side = np.array((np.cos(r), np.sin(r), 0.0))
            side = side - ahead * float(side @ ahead)
            a = np.radians(a)
            return np.cos(a) * ahead + np.sin(a) * side / np.linalg.norm(side)

        turned = {"yaw": yaw, "bend": bend, "roll": roll}
        # where on the plane (right, up, forward), brought into the turned body's own frame
        d = sa.world(turned, way(blade))
        e = sa.world(turned, way(blade + 90.0) * np.cos(over) + np.cross(way(blade), way(blade + 90.0)) * np.sin(over))
        out = sa.world(turned, way(arm, float(v[13])))
        return pr.RIGHT.pivot + np.asarray(out) * reach, np.asarray(d), np.asarray(e), grip, body, tuple(float(x) for x in v[9:13])

    def frame(self, t):
        out = self.plane(t)
        if self.first is not None and t < self.first[1]:
            out = self._toward(out, self.begin, 1.0 - ease(t, *self.first))
        if self.last is not None and t > self.last[0]:
            home = self.guard if not self.over else self.guard[:4] + (dict(self.guard[4], yaw=self.guard[4]["yaw"] + self.over),) + self.guard[5:]
            out = self._toward(out, home, ease(t, *self.last))
        fist, d, e, grip, body, free = out
        e = np.asarray(e) - d * float(np.asarray(e) @ d)
        return np.asarray(fist, float), pr.unit(d), pr.unit(e), grip, None, 0.0, free, body

    @staticmethod
    def _toward(out, pose, w):
        """Part of the way to a held pose: the fist goes round the shoulder and the blade round the hand, never through the body."""
        fist, d, e, grip, body, free = out
        gf, gd, ge, gg, gb, gfree = pose
        a, b = fist - pr.RIGHT.pivot, np.asarray(gf, float) - pr.RIGHT.pivot
        fist = pr.RIGHT.pivot + _slerp(a, b, w) * (np.linalg.norm(a) * (1 - w) + np.linalg.norm(b) * w)
        return (fist, _slerp(d, gd, w), np.asarray(e) * (1 - w) + np.asarray(ge, float) * w, grip * (1 - w) + gg * w,
                {k: v * (1 - w) + gb.get(k, 0.0) * w for k, v in body.items()}, tuple(x * (1 - w) + y * w for x, y in zip(free, gfree)))

    def held(self, t):
        """The pose at tick t, for another clip to take up (its begin)."""
        fist, d, e, grip, _, _, free, body = self.frame(t)
        return fist, d, e, grip, body, free


# --- the right arm -------------------------------------------------------------------------------------------------------------------
# how many ways of turning the upper arm about its own line are weighed each tick
TURNS = 120
_AHEAD = rig.rx(-np.pi / 2)[:3, :3]


def _spell(rots):
    """(n, 2, 3): the two ways each rotation reads as (pitch, yaw, roll), degrees."""
    a = np.array([rig.euler_zyx(r) for r in rots], float)
    return np.stack([a, np.stack([a[:, 0] + 180.0, 180.0 - a[:, 1], a[:, 2] + 180.0], axis=1)], axis=1)


def _matrix(e):
    """(..., 3) degrees -> (..., 3, 3), as the game turns a part: roll, then yaw, then pitch."""
    x, y, z = (np.radians(e[..., k]) for k in range(3))
    cx, sx, cy, sy, cz, sz = np.cos(x), np.sin(x), np.cos(y), np.sin(y), np.cos(z), np.sin(z)
    return np.stack([np.stack([cz * cy, cz * sy * sx - sz * cx, cz * sy * cx + sz * sx], -1),
                     np.stack([sz * cy, sz * sy * sx + cz * cx, sz * sy * cx - cz * sx], -1),
                     np.stack([-sy, cy * sx, cy * cx], -1)], -2)


def _wander(a, b, ra, rb, axis):
    """Between two ticks the game runs the three numbers of a rotation evenly, each by itself. (n, n): how far (degrees) that leads
    {axis} off the straight way from ra to rb half way there."""
    best = None
    for s in range(2):
        d = b[None, :, s] - a[:, None, 0]
        d = d - 360.0 * np.round(d / 360.0)
        far = np.abs(d).sum(-1)
        best = (far, d) if best is None else (np.minimum(best[0], far), np.where((far < best[0])[..., None], d, best[1]))
    mid = _matrix(a[:, None, 0] + best[1] * 0.5) @ axis
    va, vb = ra @ axis, rb @ axis
    want = va[:, None] + vb[None]
    want = want / np.maximum(1e-6, np.linalg.norm(want, axis=-1, keepdims=True))
    return np.degrees(np.arccos(np.clip((mid * want).sum(-1), -1, 1)))


def _turn(ra, rb):
    return np.degrees(np.arccos(np.clip((np.einsum("aij,bij->ab", ra, rb) - 1.0) * 0.5, -1, 1)))


# ticks over which a clip's first and last pose, given, hold sway over how the arm is turned
EASE = 6.0


def arm(frames, ticks, first, last, near=None):
    """The right arm and the wrist of every tick. Where the fist is gives the arm's line and the elbow's fold; what is left, the upper
    arm's turn about that line, is chosen for the whole clip at once: an arm never rolls about itself, its elbow folds the way an elbow
    does, and neither it nor the blade wanders between two ticks. near: the arm's rotation of each tick in the clip being steadied, which
    the arm then stays by as far as those rules let it."""
    right = pr.RIGHT
    down, ahead = np.array((0.0, 1.0, 0.0)), np.array((0.0, 0.0, -1.0))
    nodes = []
    for t in ticks:
        fist, d, e, grip = frames[t][:4]
        given = frames[t][4] if near is not None else None
        v = fist - right.pivot
        far = min(float(np.linalg.norm(v)), right.reach[0] - 1e-3)
        u = v / np.linalg.norm(v)
        fold = given if given is not None else 0.0 if far > 8.5 else right.fold(far)
        q = right.local(fold)
        # the arm raised from straight ahead without a turn about itself: its front stays its front
        base = rig._rot_between(ahead, u) @ _AHEAD @ rig._rot_between(q / np.linalg.norm(q), down)
        rots = np.array([rig.raxis(2 * np.pi * k / TURNS, tuple(u))[:3, :3] @ base for k in range(TURNS)])
        off = np.array([min(k, TURNS - k) * 360.0 / TURNS for k in range(TURNS)])
        x = -e
        want = np.stack([x, d, np.cross(x, d)], axis=1)
        wrists = np.array([pr._forearm(r, fold).T @ want @ pr.GRIP3.T for r in rots])
        cost = 0.02 * off ** 2 * min(1.0, fold / 20.0) + 0.0004 * off ** 2 if near is None else 0.01 * _turn(rots, near[t][None])[:, 0] ** 2
        pull = min([1.0] + [(abs(t - at) / EASE) ** 2 for at, p in ((ticks[0], first), (ticks[-1], last)) if p is not None])
        cost = cost * pull
        for k, r in enumerate(rots):
            if fold > 4.0:
                fo, fb = rig.fold_strain(r, -fold, "right")
                cost[k] += 0.5 * (fo * fo + fb * fb)
        if t == ticks[0] and first is not None or t == ticks[-1] and last is not None:
            p = first if t == ticks[0] else last
            rots = np.array([_matrix(np.array([p["rightArm"][c] for c in ("pitch", "yaw", "roll")], float))])
            wrists = np.array([_matrix(np.array([p["rightItem"][c] for c in ("pitch", "yaw", "roll")], float))])
            fold, cost = -p["rightArm"]["bend"], np.zeros(1)
        nodes.append((cost, rots, wrists, fold, _spell(rots), _spell(wrists)))
    best, back = nodes[0][0].copy(), []
    blade = pr.GRIP3 @ np.array((0.0, 1.0, 0.0))
    for a, b in zip(nodes, nodes[1:]):
        step = (0.05 * _turn(a[1], b[1]) ** 2 + 0.6 * _wander(a[4], b[4], a[1], b[1], down) ** 2
                + 0.35 * _wander(a[5], b[5], a[2], b[2], blade) ** 2 + 0.004 * _turn(a[2], b[2]) ** 2)
        total = best[:, None] + step
        back.append(np.argmin(total, axis=0))
        best = total.min(axis=0) + b[0]
    k = int(np.argmin(best))
    pick = [k]
    for row in reversed(back):
        k = int(row[k])
        pick.append(k)
    pick.reverse()
    return ([n[1][i] for n, i in zip(nodes, pick)], [n[2][i] for n, i in zip(nodes, pick)], [n[3] for n in nodes])


def solve(arc, first=None, last=None, ends=(-6.6, 20.9)):
    """The clip (JSON) of an arc for a weapon whose butt and point stand at {ends} (model px along it), from the pose first to the pose
    last (the guard's); and what is to be known of it."""
    butt, point = pr.BUTT, pr.POINT
    pr.BUTT, pr.POINT = ends
    try:
        ticks = list(range(int(arc.end) + 1))
        frames = pr.settle(arc, {t: arc.frame(t) for t in ticks}, ticks, arc.floor, ends[0] < -20.0)   # a hand runs along a shaft, never along a hilt
    finally:
        pr.BUTT, pr.POINT = butt, point
    rots, wrists, folds = arm(frames, ticks, first, last)
    (ra, ha), (wa, hw) = pr.spelled(rots), pr.spelled(wrists)
    held = {"rightArm": ha, "rightItem": hw}
    poses = {}
    for i, t in enumerate(ticks):
        grip, free, body = frames[t][3], frames[t][6], dict(frames[t][7])
        if arc.wrap is not None and t >= arc.wrap[0]:
            body["yaw"] -= arc.wrap[1]
        if t == 0 and first is not None:
            grip = -2.4 - first["rightItem"].get("y", 0.0)
        poses[t] = {"body": body, "leftArm": dict(zip(pr.ARM_CH, free)),
                    "rightArm": dict(zip(pr.ARM_CH, (*ra[i], -folds[i]))),
                    "rightItem": {"pitch": wa[i][0], "yaw": wa[i][1], "roll": wa[i][2], "y": -2.4 - grip},
                    "held": [part for part, at in held.items() if at == t]}
    data = pr.clip(arc, poses)
    if all(abs(m["body"].get("pitch", 0.0)) < 1e-6 for m in data["emote"]["moves"] if "body" in m):
        for m in data["emote"]["moves"]:
            if "body" in m:
                m["body"].pop("pitch", None)
    return data, [(t, part + " numbers brought home") for part, t in held.items() if t is not None]


def steady(data):
    """A clip made by the numeric solver, its right arm chosen again for the whole clip at once (arm): the fist, the elbow's fold and the
    blade stay where they are at every tick, and the arm no longer turns about itself on the way from one to the next."""
    import anim
    clip, end = anim.Anim(data), int(data["emote"]["endTick"])
    ticks, frames, near, right = list(range(end + 1)), {}, {}, pr.RIGHT
    for t in ticks:
        q = clip.pose(t)
        r, w = (_matrix(np.array([q[part].get(c, 0.0) for c in ("pitch", "yaw", "roll")], float)) for part in ("rightArm", "rightItem"))
        fold = -q["rightArm"].get("bend", 0.0)
        hold = pr._forearm(r, fold) @ w @ pr.GRIP3
        frames[t] = (right.pivot + r @ right.local(fold), hold[:, 1], -hold[:, 0], 0.0, fold)
        near[t] = r
    # a loop ends in the very pose it returns to, so its end is left free here and closed on that pose below
    back = data["emote"].get("returnTick", 0) if data["emote"].get("isLoop") else None
    rots, wrists, folds = arm(frames, ticks, clip.pose(0), clip.pose(end) if back is None else None, near)
    (ra, ha), (wa, hw) = pr.spelled(rots), pr.spelled(wrists)
    moves = [m for m in data["emote"]["moves"] if "rightArm" not in m and "rightItem" not in m]
    for i, t in enumerate(ticks):
        q = clip.pose(t)
        rest = {c: q["rightItem"].get(c, 0.0) for c in ("x", "y", "z")}
        for part, values, held in (("rightArm", dict(zip(pr.ARM_CH, (*ra[i], -folds[i]))), ha),
                                   ("rightItem", {**dict(zip(("pitch", "yaw", "roll"), wa[i])), **rest}, hw)):
            moves.append({"tick": t, "easing": "constant" if held == t else "linear", part: {c: round(float(v), 3) for c, v in values.items()}})
    data["emote"]["moves"] = sorted(moves, key=lambda m: m["tick"])
    if back is not None:
        close(data, back, ("rightArm", "rightItem"))
    return data


def standing(q):
    """A written pose as another clip's begin: where its fist is, how its blade lies, its body and its left arm."""
    layer = rig.layer_to_entity(q)[:3, :3]
    blade = np.linalg.inv(layer) @ rig.blade_matrix(q)[:3, :3]
    fist = np.asarray(rig.point(rig.fist_frame(q, "right"), (0, 0, 0)), float)
    left = tuple(float(q["leftArm"].get(c, 0.0)) for c in ("pitch", "yaw", "roll", "bend"))
    return (fist, pr.unit(blade[:, 1]), pr.unit(-blade[:, 0]), -2.4 - float(q["rightItem"].get("y", 0.0)),
            {c: float(q["body"].get(c, 0.0)) for c in ("yaw", "bend", "roll")}, left)


def close(data, back, parts=None):
    """A loop's last tick made the very tick it returns to (all of it, or the parts named)."""
    moves, end = data["emote"]["moves"], data["emote"]["endTick"]
    at = {next(k for k in m if k not in ("tick", "easing")): m for m in moves if m["tick"] == back}
    for m in moves:
        if m["tick"] == end:
            part = next(k for k in m if k not in ("tick", "easing"))
            if parts is None or part in parts:
                m[part] = dict(at[part][part])


def judge(data, move, start=0, step=0.25):
    """[(tick, what, by)]: the frames of a written cut where an arm does what no arm does, or the blade goes through its own body."""
    import anim
    a, out, t = anim.Anim(data), [], float(start)
    while t <= a.end + 1e-9:
        q = a.pose(t)
        for side in ("right", "left"):
            out += [(t, f"{side} {what}", round(float(by), 1)) for what, by in rig.arm_strain(q, side)
                    if what not in ("wrist bent", "hand turned") and by > (0.6 if what == "arm through the body" else 12.0)]
        out += [(t, "blade through the " + what, round(float(by), 1)) for what, by in rig.sword_hits(q) if by > 0.9 and "handle" not in what]
        low = min(rig.point(rig.blade_matrix(q), (0, y, 0))[1] for y in (rig.BLADE_BASE, rig.BLADE_TIP))
        if move.ground and low < -0.05:
            out.append((t, "in the floor", round(float(low), 2)))
        t += step
    return out
