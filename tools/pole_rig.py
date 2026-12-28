#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Two hands on a long shaft, solved exactly (used by tools/naginata_cuts.py). A swing is written as a few held poses (Hold: where the
right fist is, the way the shaft and its edge point, where along the shaft each fist closes, how the body is turned) and a clock
(tick, pose number) that says when each is reached. Between them the shaft runs on one smooth curve, so a blow never stops at a key,
and every tick is written out.

The arms are found by geometry, not by a search: the distance from the shoulder to the fist gives the elbow's fold, and the one freedom
left (the elbow's swing about the line from the shoulder to the hand) is chosen for the whole clip at once, by the least strain of the
arm and the wrist and the least turning from tick to tick. The wrist then holds the shaft exactly where the swing has it."""
import json
import math
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import anim  # noqa: E402
import sword_rig as rig  # noqa: E402

# how many elbow swings are weighed for each arm and tick
SWINGS = 90
# the least ticks the left hand takes to come to the shaft or to let go of it
LET_GO = 6.0
# the shaft's own ends (model px): the butt and the point
BUTT, POINT = -32.0, 40.0
GRIP3 = rig.GRIP_ROT[:3, :3]
# how far a straight arm's fist is from its shoulder (px)
STRAIGHT = 8.55


def H(right, down, forward):
    """A place in the layer's frame (px): right of the middle, down from the neck, forward of the chest's middle."""
    return np.array([-right, down, -forward], float)


def D(right, up, forward):
    """A direction in the layer's frame."""
    return np.array([-right, -up, -forward], float)


def unit(v):
    v = np.asarray(v, float)
    return v / np.linalg.norm(v)


class Hold:
    """One held pose of a swing. fist: H(...), the right fist; way: D(...), butt to blade; edge: D(...), or None for the way the steel
    travels there; right and left: model px along the shaft where the fists close (left None: the left hand off it, posed by free);
    turn, bend, tip: the body's yaw, bend and roll (degrees); pitch: a somersault's."""

    def __init__(self, fist, way, edge=None, right=-18.0, left=-26.0, turn=0.0, bend=0.0, tip=0.0, pitch=0.0, free=None):
        self.fist, self.way, self.edge = np.asarray(fist, float), unit(way), None if edge is None else unit(edge)
        self.right, self.left, self.turn, self.bend, self.tip, self.pitch, self.free = right, left, turn, bend, tip, pitch, free


# the left arm off the shaft: hanging easy, and flung out behind for balance
EASY = (6.0, 0.0, -8.0, -10.0)
FLUNG = (4.0, 0.0, -50.0, -20.0)


def _curve(values, s, closed=False):
    """The Catmull-Rom curve through values (one a pose) at s (pose numbers, broken)."""
    v = np.asarray(values, float)
    n = len(v)
    i = int(max(0, min(n - 2, math.floor(s))))
    u = s - i
    p1, p2 = v[i], v[i + 1]
    p0 = v[i - 1] if i > 0 else 2 * p1 - p2
    p3 = v[i + 2] if i + 2 < n else 2 * p2 - p1
    m1, m2 = (p2 - p0) * 0.5, (p3 - p1) * 0.5
    h = u * u * (3 - 2 * u)
    return p1 * (1 - h) + p2 * h + m1 * (u ** 3 - 2 * u * u + u) + m2 * (u ** 3 - u * u)


def clock(marks):
    """tick -> pose number, through (tick, pose number) marks, always onward and never past a mark (monotone cubic)."""
    from scipy.interpolate import PchipInterpolator
    t = np.array([m[0] for m in marks], float)
    s = np.array([m[1] for m in marks], float)
    f = PchipInterpolator(t, s)
    return lambda x: float(f(max(t[0], min(t[-1], x))))


class Swing:
    """A clip: its holds, its clock, how long it lasts and the ticks its blows land in."""

    def __init__(self, name, holds, marks, end, windows, text, lead=1.0, wrap=None, floor=True):
        self.name, self.holds, self.marks, self.end, self.windows, self.text = name, holds, marks, end, windows, text
        # the hips go this many ticks ahead of the shaft; wrap: (tick, degrees) where a full turn is taken out of the body's yaw;
        # floor: the shaft is kept out of the ground
        self.lead, self.wrap, self.floor = lead, wrap, floor
        self.at = clock(marks)
        ways = [h.way for h in holds]
        edges = []
        for i, h in enumerate(holds):
            if h.edge is not None:
                edges.append(h.edge)
                continue
            travel = unit(_curve(ways, min(len(ways) - 1, i + 0.05))) - unit(_curve(ways, max(0, i - 0.05)))
            edges.append(unit(travel - h.way * float(travel @ h.way)))
        self.ways, self.edges = ways, edges
        self.fades = self._fades()

    def when(self, i):
        """The tick pose i is reached."""
        t = np.arange(0.0, self.end + 0.01, 0.05)
        return float(t[int(np.argmin([abs(self.at(x) - i) for x in t]))])

    def _fades(self):
        """[(from tick, to tick, held after)]: when the left hand comes to the shaft and when it lets go, never in less than LET_GO."""
        out = []
        for i in range(len(self.holds) - 1):
            a, b = self.holds[i].left is not None, self.holds[i + 1].left is not None
            if a != b:
                t0, t1 = self.when(i), self.when(i + 1)
                out.append((t0, max(t1, t0 + LET_GO), False) if a else (min(t0, t1 - LET_GO), t1, True))
        return out

    def held(self, t):
        """How far the left hand is on the shaft (0 to 1)."""
        on = 1.0 if self.holds[0].left is not None else 0.0
        for t0, t1, after in self.fades:
            if t >= t1:
                on = 1.0 if after else 0.0
            elif t > t0:
                u = (t - t0) / (t1 - t0)
                on = u if after else 1.0 - u
                break
        return on

    def frame(self, t):
        """(the right fist, the shaft's way, its edge, where each fist closes, how far the left is on it, the body) at tick t."""
        s = self.at(t)
        d = unit(_curve(self.ways, s))
        e = _curve(self.edges, s)
        e = unit(e - d * float(e @ d))
        fist = _curve([h.fist for h in self.holds], s)
        right = float(_curve([[h.right] for h in self.holds], s)[0])
        i = int(max(0, min(len(self.holds) - 2, math.floor(s))))
        u = s - i
        a, b = self.holds[i], self.holds[i + 1]
        on = self.held(t)
        near = [(j, h.left) for j, h in enumerate(self.holds) if h.left is not None]
        left = None if not near else float(np.interp(s, [j for j, _ in near], [x for _, x in near]))
        fa, fb = a.free or b.free or EASY, b.free or a.free or EASY
        free = tuple(x * (1 - u) + y * u for x, y in zip(fa, fb))
        s2 = self.at(t + self.lead)
        body = {k: float(_curve([[getattr(h, n)] for h in self.holds], s2)[0])
                for k, n in (("yaw", "turn"), ("bend", "bend"), ("roll", "tip"), ("pitch", "pitch"))}
        return fist, d, e, right, left, on, free, body


# --- the arms -------------------------------------------------------------------------------------------------------------------

class Arm:
    """One arm as geometry: the fist's place for an elbow's fold, and every way to bring it to a point."""

    def __init__(self, side):
        self.side = side
        self.part = side + "Arm"
        self.pivot = np.array(rig.ARM_PIVOT[self.part], float)
        self.fist = np.array((rig.FIST if side == "right" else rig.LEFT_FIST)["wide"], float)
        self.folds = np.arange(0.0, rig.ELBOW_MAX + 0.5, 0.5)
        self.reach = np.array([np.linalg.norm(self.local(b)) for b in self.folds])

    def local(self, fold):
        """The fist from the shoulder, the arm hanging, the elbow folded {fold} degrees (the clip's bend is minus that)."""
        a = math.radians(-fold)
        y, z = self.fist[1] - 4.0, self.fist[2]
        return np.array([self.fist[0], 4.0 + y * math.cos(a) - z * math.sin(a), y * math.sin(a) + z * math.cos(a)])

    def fold(self, far):
        """The elbow's fold that puts the fist {far} px from the shoulder."""
        if far >= self.reach[0]:
            return 0.0
        k = int(np.argmin(np.abs(self.reach - far)))
        return float(self.folds[k])

    def ways(self, target):
        """[(rotation, fold)] of every elbow swing that puts the fist at target (or as far toward it as the arm goes)."""
        v = target - self.pivot
        far = float(np.linalg.norm(v))
        fold = self.fold(far)
        q = self.local(fold)
        base = rig._rot_between(q / np.linalg.norm(q), v / far)
        axis = v / far
        out = []
        for k in range(SWINGS):
            out.append(rig.raxis(2 * math.pi * k / SWINGS, tuple(axis))[:3, :3] @ base)
        return out, fold


RIGHT, LEFT = Arm("right"), Arm("left")


def _forearm(rot, fold):
    return rot @ rig.rx(math.radians(-fold))[:3, :3]


def _depth_box(p, lo, hi):
    return min(min(p[k] - lo[k], hi[k] - p[k]) for k in range(3))


def _arm_cost(arm, rot, fold, wrist, shaft, axis):
    """What one way of holding costs: a human shoulder, elbow and wrist, no arm through the body or the head, no shaft through the
    arm."""
    fo, fb = rig.fold_strain(rot, -fold, arm.side)
    sb = rig.shoulder_back(rot)
    c = 3.0 * (fo * fo + fb * fb + sb * sb)
    fore = _forearm(rot, fold)
    elbow = arm.pivot + rot @ np.array([arm.fist[0], 4.0, 0.0])
    mid = arm.pivot + rot @ np.array([arm.fist[0], 2.0, 0.0])
    low = elbow + fore @ np.array([0.0, 2.0, 0.0])
    hand = elbow + fore @ np.array([0.0, 4.5, 0.0])
    g = rig.ARM_MARGIN + 0.3
    for p in (mid, elbow, low):
        d = _depth_box(p, (-4 - g, 0.5, -2 - g), (4 + g, 12.0, 2 + g))
        if d > 0:
            c += 400.0 * d * d
    for p in (elbow, low, hand):
        d = _depth_box(p, (-5.4, -9.4, -5.4), (5.4, 1.0, 5.4))
        if d > 0:
            c += 400.0 * d * d
    if wrist is not None:
        dev, pro, spin = rig.wrist_angles(wrist)
        # (a round shaft turns in the fist, so how the edge is rolled about it costs next to nothing)
        c += 0.5 * rig._over(dev, -rig.RADIAL, rig.ULNAR) ** 2 + 0.05 * rig._over(pro, -rig.PRONATION, rig.PRONATION) ** 2
        c += 0.004 * dev * dev + 0.001 * pro * pro + 0.0002 * spin * spin
    elif axis is not None:
        # the left fist's own hold runs along its -z: square to the shaft shows least when it lies along it
        c += (1.0 - abs(float(fore[:, 2] @ axis))) * 260.0
    # the elbow hangs rather than wings out
    c += 0.6 * max(0.0, -(rot @ np.array([0.0, 1.0, 0.0]))[1] + 0.2) ** 2 * 20.0
    if shaft is not None:
        pts = shaft[np.linalg.norm(shaft - hand, axis=1) > 3.6]
        x0, x1 = (-3.7, 1.7) if arm.side == "right" else (-1.7, 3.7)
        q = (pts - arm.pivot) @ rot
        d = np.minimum.reduce([q[:, 0] - x0, x1 - q[:, 0], q[:, 1] + 2.7, 4.0 - q[:, 1], q[:, 2] + 2.7, 2.7 - q[:, 2]]).max()
        q = (pts - (arm.pivot + rot @ np.array([0.0, 4.0, 0.0]))) @ fore
        d = max(d, np.minimum.reduce([q[:, 0] - x0, x1 - q[:, 0], q[:, 1], 2.6 - q[:, 1], q[:, 2] + 2.7, 2.7 - q[:, 2]]).max())
        if d > 0:
            c += 120.0 * d * d
    return c


def _path(costs, rots, wrists, weight):
    """The cheapest way through the ticks: one swing a tick (dynamic programming over the turn between ticks)."""
    n = len(costs)
    best = np.array(costs[0])
    back = []
    for t in range(1, n):
        a = np.array([r.ravel() for r in rots[t - 1]])
        b = np.array([r.ravel() for r in rots[t]])
        turn = np.degrees(np.arccos(np.clip((a @ b.T - 1.0) * 0.5, -1, 1)))
        move = weight * turn ** 2
        if wrists is not None:
            wa = np.array([r.ravel() for r in wrists[t - 1]])
            wb = np.array([r.ravel() for r in wrists[t]])
            move = move + 0.5 * weight * np.degrees(np.arccos(np.clip((wa @ wb.T - 1.0) * 0.5, -1, 1))) ** 2
        total = best[:, None] + move
        back.append(np.argmin(total, axis=0))
        best = np.min(total, axis=0) + np.array(costs[t])
    k = int(np.argmin(best))
    out = [k]
    for row in reversed(back):
        k = int(row[k])
        out.append(k)
    return out[::-1], float(np.min(best))


def _euler(rot):
    return np.array(rig.euler_zyx(rot))


def spelled(track):
    """Rotations as (pitch, yaw, roll) numbers the game can blend from tick to tick and out of the clip: a plain start, each the
    nearest to the one before, a plain end. Where the turning comes home a whole turn round, the numbers change over at the stillest
    tick: (the numbers, that tick, whose key is held rather than blended to, or None)."""
    import sword_anims as sa
    values = [_euler(r) for r in track]

    def chain(first, rest):
        out = [np.asarray(first, float)]
        for v in rest:
            out.append(np.array(sa._nearest_euler(v, out[-1]), float))
        return out

    def plain(v):
        return float(np.max(np.abs(v - sa._canonical(v)))) <= 0.5

    whole = chain(sa._canonical(values[0]), values[1:])
    if plain(whole[-1]):
        return whole, None
    ends = chain(sa._canonical(values[-1]), values[-2::-1])[::-1]
    n = len(values)
    turn = [rig._turn(track[i - 1], track[i]) + (0.0 if i > n * 0.55 else 30.0) for i in range(1, n)]
    i = 1 + int(np.argmin(turn))
    return whole[:i] + ends[i:], i


def settle(swing, frames, ticks, floor=True, slide=True):
    """The swing as written, given way where a body, a head or the ground is: the fists, the shaft's slant and where along it the hands
    close are moved as little and as smoothly as clears them (least squares over the whole clip at once)."""
    from scipy.optimize import least_squares
    from scipy.sparse import lil_matrix
    n, k = len(ticks), 7
    fist = np.array([frames[t][0] for t in ticks])
    way = np.array([frames[t][1] for t in ticks])
    edge = np.array([frames[t][2] for t in ticks])
    at = np.array([frames[t][3] for t in ticks])
    left = np.array([at[i] - 6.0 if frames[t][4] is None else frames[t][4] for i, t in enumerate(ticks)])
    on = np.array([frames[t][5] for t in ticks])
    side = np.cross(way, edge)
    sure = np.where(on > 0.95, 1.0, 0.0)
    to_e = np.array([rig.layer_to_entity({"body": frames[t][7]}) for t in ticks])
    along = np.linspace(0.0, 1.0, 37)
    line = np.linspace(0.6, 1.0, 5)

    def box(p, lo, hi):
        lo, hi = np.array(lo), np.array(hi)
        return np.maximum(0.0, np.minimum(p - lo, hi - p).min(axis=-1))

    def parts(x):
        v = x.reshape(n, k)
        f = fist + v[:, :3]
        g = at + v[:, 3] if slide else at
        d = way + v[:, 4:5] * edge + v[:, 5:6] * side
        d = d / np.linalg.norm(d, axis=1, keepdims=True)
        return v, f, g, d, left + v[:, 6]

    def cost(x):
        v, f, g, d, lf = parts(x)
        y = BUTT + (POINT - BUTT) * along
        pts = f[:, None, :] + d[:, None, :] * (y[None, :] - g[:, None])[:, :, None]
        lp = f + d * (lf - g)[:, None]
        # the trunk and the legs are one column, so what is in the way of the shaft or an arm goes round it, never up over it
        out = [box(pts, (-4.7, -1.0, -2.7), (4.7, 40.0, 2.7)) * (6.0 if slide else 2.0),
               box(pts, (-4.7, -9.0, -4.7), (4.7, 1.0, 4.7)) * (6.0 if slide else 2.0),
               box(f, (-6.0, -40.0, -4.4), (6.0, 40.0, 4.4))[:, None] * 1.5, box(lp, (-6.0, -40.0, -4.4), (6.0, 40.0, 4.4))[:, None] * 1.5 * sure[:, None]]
        if floor:
            low = np.einsum("nij,npj->npi", to_e[:, :3, :3], pts)[:, :, 1] + to_e[:, None, 1, 3]
            # a shaft is as good as held up by the hand on it; a blade's point has only the wrist to keep it off the ground
            out.append(np.maximum(0.0, (0.5 if slide else 4.0) - low * 16.0) * (0.8 if slide else 4.0))
        for pivot, hand, w in ((RIGHT.pivot, f, np.ones(n)), (LEFT.pivot, lp, sure)):
            out.append(np.maximum(0.0, np.linalg.norm(hand - pivot, axis=1) - STRAIGHT)[:, None] * 6.0 * w[:, None])
            arm = pivot + (hand - pivot)[:, None, :] * line[None, :, None]
            out.append(box(arm, (-5.4, -40.0, -3.4), (5.4, 40.0, 3.4)) * 0.8 * w[:, None])
        out.append(np.maximum(0.0, 4.6 - np.abs(lf - g))[:, None] * 3.0 * sure[:, None])
        out.append(np.maximum(0.0, -31.0 - np.minimum(g, lf))[:, None] * 3.0)
        out.append(v * np.array([0.3, 0.3, 0.3, 0.08, 7.0, 7.0, 0.1]))
        d2 = np.zeros_like(v)
        d2[1:-1] = v[:-2] - 2 * v[1:-1] + v[2:]
        out.append(d2 * np.array([0.6, 0.6, 0.6, 0.3, 9.0, 9.0, 0.3]))
        ends = np.zeros_like(v)
        ends[0], ends[-1] = v[0] * 50.0, v[-1] * 50.0
        out.append(ends)
        return np.concatenate(out, axis=1)

    rows = cost(np.zeros(n * k)).shape[1]
    sparse = lil_matrix((n * rows, n * k), dtype=int)
    for i in range(n):
        for j in range(max(0, i - 1), min(n, i + 2)):
            sparse[i * rows:(i + 1) * rows, j * k:(j + 1) * k] = 1
    best = least_squares(lambda x: cost(x).ravel(), np.full(n * k, 1e-3), jac_sparsity=sparse, max_nfev=60)
    v, f, g, d, lf = parts(best.x)
    for i, t in enumerate(ticks):
        e = unit(edge[i] - d[i] * float(edge[i] @ d[i]))
        frames[t] = (f[i], d[i], e, float(g[i]), float(lf[i]), frames[t][5], frames[t][6], frames[t][7])
    return frames


def solve(swing, first=None, last=None):
    """The swing's every tick: {tick: pose}; first and last: poses (rightArm, leftArm, rightItem) the clip starts from and ends in
    exactly (the guard's). Returns (poses, notes)."""
    ticks = list(range(swing.end + 1))
    notes = []
    frames = settle(swing, {t: swing.frame(t) for t in ticks}, ticks, swing.floor)
    rc, rr, rf, rw, lc, lr, lf = [], [], [], [], [], [], []
    lefts = {}
    for t in ticks:
        fist, d, e, at, left, on, free, body = frames[t]
        v = fist - RIGHT.pivot
        far = np.linalg.norm(v)
        if far > RIGHT.reach[0] - 0.02:
            if far > RIGHT.reach[0] + 0.4:
                notes.append((t, f"right hand out of reach by {far - RIGHT.reach[0]:.1f}"))
            fist = RIGHT.pivot + v / far * (RIGHT.reach[0] - 0.02)
        x = -e
        want = np.stack([x, d, np.cross(x, d)], axis=1)      # model axes in the layer's frame
        shaft = fist + np.linspace(BUTT - at, POINT - at, 48)[:, None] * d
        ways, fold = RIGHT.ways(fist)
        costs, wrists = [], []
        for r in ways:
            w = _forearm(r, fold).T @ want @ GRIP3.T
            wrists.append(w)
            costs.append(_arm_cost(RIGHT, r, fold, w, shaft, None))
        if t == 0 and first is not None or t == ticks[-1] and last is not None:
            q = first if t == 0 else last
            r0 = rig.zyx(*[math.radians(q["rightArm"][c]) for c in ("pitch", "yaw", "roll")])[:3, :3]
            fold = -q["rightArm"]["bend"]
            ways = [r0] * SWINGS
            w0 = rig.wrist(q)[:3, :3]
            wrists = [w0] * SWINGS
            costs = [0.0] * SWINGS
        rc.append(costs), rr.append(ways), rf.append(fold), rw.append(wrists)
        target = fist + d * (left - at)
        lefts[t] = (on, free)
        over_by = np.linalg.norm(target - LEFT.pivot) - LEFT.reach[0]
        if on > 0.99 and over_by > 0.4:
            notes.append((t, f"left hand short of the shaft by {over_by:.1f}"))
        ways, fold = LEFT.ways(target)
        lr.append(ways), lf.append(fold)
        lc.append([on * _arm_cost(LEFT, r, fold, None, shaft, d) for r in ways] if on > 0 else [0.0] * SWINGS)
    pick, _ = _path(rc, rr, rw, 0.02)
    pick_l, _ = _path(lc, lr, None, 0.02)
    right_rot = [rr[i][pick[i]] for i in range(len(ticks))]
    wrist_rot = [rw[i][pick[i]] for i in range(len(ticks))]
    left_rot, left_fold = [], []
    from scipy.spatial.transform import Rotation, Slerp
    for i, t in enumerate(ticks):
        on, free = lefts[t]
        r, f = lr[i][pick_l[i]], lf[i]
        if on < 0.999:
            # the hand leaving the shaft or coming to it: between its hold and the free arm
            free_r = rig.zyx(*[math.radians(x) for x in free[:3]])[:3, :3]
            u = on * on * (3 - 2 * on)
            r = Slerp([0, 1], Rotation.from_matrix(np.stack([free_r, r])))([u])[0].as_matrix()
            f = -free[3] * (1 - u) + f * u
        left_rot.append(r), left_fold.append(f)
    (ra, ha), (wa, hw), (la, hl) = spelled(right_rot), spelled(wrist_rot), spelled(left_rot)
    held = {"rightArm": ha, "rightItem": hw, "leftArm": hl}
    for part, t in held.items():
        if t is not None:
            notes.append((t, part + " held a tick, its numbers brought home"))
    poses = {}
    for i, t in enumerate(ticks):
        fist, d, e, at, left, on, free, body = frames[t]
        if swing.wrap is not None and t >= swing.wrap[0]:
            body = dict(body, yaw=body["yaw"] - swing.wrap[1])
        q = {"body": body,
             "rightArm": {"pitch": ra[i][0], "yaw": ra[i][1], "roll": ra[i][2], "bend": -rf[i]},
             "leftArm": {"pitch": la[i][0], "yaw": la[i][1], "roll": la[i][2], "bend": -left_fold[i]},
             "rightItem": {"pitch": wa[i][0], "yaw": wa[i][1], "roll": wa[i][2], "y": -2.4 - at},
             "held": [part for part, at_tick in held.items() if at_tick == t]}
        poses[t] = q
    return poses, notes


BODY_CH = ("pitch", "yaw", "roll", "bend")
ARM_CH = ("pitch", "yaw", "roll", "bend")
ITEM_CH = ("pitch", "yaw", "roll", "y")


def clip(swing, poses, stop=4):
    """The clip's JSON: every tick keyed; the body, both arms and the wrist, never a leg or the head."""
    moves = []
    for t in sorted(poses):
        ease = "constant" if swing.wrap is not None and t == swing.wrap[0] else "linear"
        for part, channels in (("body", BODY_CH), ("rightArm", ARM_CH), ("leftArm", ARM_CH), ("rightItem", ITEM_CH)):
            moves.append({"tick": t, "easing": ease if part == "body" else "constant" if part in poses[t]["held"] else "linear",
                          part: {c: round(float(poses[t][part].get(c, 0.0)), 3) for c in channels}})
    return {"version": 3, "name": swing.name, "author": "HexPiece", "description": swing.text,
            "emote": {"beginTick": 0, "endTick": swing.end, "stopTick": swing.end + stop, "isLoop": False, "returnTick": 0,
                      "degrees": True, "easeBeforeKeyframe": True, "moves": moves}}


# --- judging ----------------------------------------------------------------------------------------------------------------------

def faults(data, floor=True, step=0.5):
    """[(tick, what, by)]: every frame of the clip as the game shows it: arms past what a body does, the shaft through the body or
    the head, the hands off the shaft, the point deep in the floor, a limb that jumps."""
    a = anim.Anim(data)
    out = []
    t = 0.0
    before = None
    while t <= a.end + 1e-9:
        q = a.pose(t)
        for side in ("right", "left"):
            for what, by in rig.arm_strain(q, side):
                if what in ("wrist bent", "hand turned"):
                    continue  # the shaft turning in the fist: the hand is a block, so it is never seen
                if by > (0.6 if what == "arm through the body" else 12.0):
                    out.append((t, f"{side} {what}", round(by, 1)))
        for what, by in rig.sword_hits(q):
            if by > 0.9:
                out.append((t, "shaft through the " + what, round(by, 1)))
        m = rig.blade_matrix(q)
        low = min(rig.point(m, (0, y, 0))[1] for y in np.linspace(-32, 40, 25))
        if floor and low < -0.12:
            out.append((t, "in the floor", round(low, 2)))
        now = [rig.point(rig.layer_to_entity(q) @ rig.fist_frame(q, s), (0, 0, 0)) for s in ("right", "left")]
        if before is not None:
            for s, p0, p1 in zip(("right", "left"), before, now):
                far = float(np.linalg.norm(p1 - p0)) / step
                if far > 0.75:
                    out.append((t, s + " hand jumps", round(far, 2)))
        before = now
        t += step
    return out


def write(folder, data):
    with open(os.path.join(folder, data["name"] + ".json"), "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")
