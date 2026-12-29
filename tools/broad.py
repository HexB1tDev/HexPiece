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
from monotone import Monotone  # noqa: E402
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

    def __init__(self, t, arm, blade, tilt, yaw, bend=2.0, reach=pr.STRAIGHT, lift=0.0, roll=0.0, grip=None, free=EASY, rise=None, free_blade=False):
        self.t, self.arm, self.blade, self.tilt, self.yaw, self.bend = float(t), arm, blade, tilt, yaw, bend
        self.reach, self.lift, self.roll, self.free = reach, lift, roll, free
        self.rise = tilt if rise is None else rise
        self.grip = HILT if grip is None else grip
        self.free_blade = free_blade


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
        self.name, self.keys, self.end, self.guard, self.windows, self.text = name, keys, end, guard, windows, text
        # turned: degrees the body has gone round by the end (a full turn), taken out of its yaw at wrap (tools/pole_rig.solve)
        self.over = turned
        self.first, self.last, self.floor, self.wrap = first, last or (keys[-1].t, end), floor, wrap
        at = [k.t for k in keys]
        self.begin, self.edge = begin or guard, edge if isinstance(edge, (list, tuple)) else [(0.0, edge)]
        for k in keys:
            # the hand cannot carry the blade past itself: how far round it is, never more than LEAD ahead of the arm the way it cuts
            way = np.cos(np.radians(float(np.interp(k.t, [x for x, _ in self.edge], [y for _, y in self.edge]))))
            if abs(way) > 0.5 and not k.free_blade:
                way = 1.0 if way > 0 else -1.0
                k.blade = k.arm + way * float(np.clip((k.blade - k.arm) * way, -SQUARE, LEAD))
        table = np.array([[k.arm, k.blade, k.tilt, k.yaw, k.bend, k.reach, k.lift, k.roll, k.grip, *k.free, k.rise] for k in keys], float)
        self.curve = Monotone(at, table)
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
# The hand is closed on the handle and stays closed: the blade leaves it over the thumb, its edge away from the palm, and the one thing
# the wrist does is to cock it: from square to the forearm (SQUARE) to nearly one line with it, and a little past (PAST). Everything else
# a cut asks for, the arm does. So the weapon never turns about in the fist.
TURNS = 120                 # how many ways of turning the upper arm about its own line are weighed each tick
SQUARE, PAST = 96.0, -14.0  # the cock of the wrist (degrees between the forearm and the blade)
COCKS = np.arange(PAST, SQUARE + 0.1, 3.0)
CLEAR = 0.1                 # the height a point keeps over the floor where the cut lets it (blocks)
# how far past the hand a blade may run out at the end of a cut (degrees)
LEAD = 13.0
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


def _between(v, w):
    return np.degrees(np.arccos(np.clip((v * w).sum(-1), -1, 1)))


def _rolled(ra, rb):
    """(n, n): how far (degrees) each arm turns about its own line on the way from ra to rb."""
    down, ahead = np.array((0.0, 1.0, 0.0)), np.array((0.0, 0.0, 1.0))
    a, b, x, y = (ra @ down)[:, None], (rb @ down)[None], (ra @ ahead)[:, None], (rb @ ahead)[None]
    v, c = np.cross(a, b), (a * b).sum(-1, keepdims=True)
    over = x * c + np.cross(v, np.broadcast_to(x, v.shape)) + v * (v * x).sum(-1, keepdims=True) / np.maximum(1e-3, 1.0 + c)
    return np.degrees(np.arctan2((np.cross(over, np.broadcast_to(y, over.shape)) * b).sum(-1), (over * y).sum(-1)))


def _past(values, limit):
    """How far past a limit, squared."""
    return np.maximum(0.0, values - limit) ** 2


def ground(q, grip, point):
    """The floor as the arm knows it, of one pose: (the way up, the height of the arms' own middle, how far the point is from the fist along
    the blade, how far it is out to the blade's back); heights in blocks. point: the blade's point in its own model (its back, up it)."""
    m = rig.layer_to_entity(q)
    return m[1, :3], float(m[1, 3]), (point[1] - grip) * rig.SIZE, point[0] * rig.SIZE


def cocked(c):
    """The wrist (3x3) that holds the blade {c} degrees from the forearm's line."""
    return rig.rx(np.radians(90.0 - c))[:3, :3]


def cock(wrist):
    """(the cock of a wrist's hold, how far that hold is from the closed hand's), degrees."""
    b = wrist @ pr.GRIP3 @ np.array((0.0, 1.0, 0.0))
    c = float(np.degrees(np.arctan2(-b[2], b[1])))
    return c, float(_turn(wrist[None], cocked(c)[None])[0, 0])


def _node(fist, d, e, fold, near, exact, fixed, sure, cocks, turns, floor=None):
    """One tick of {arm}: its costs over (the turns of the arm, the cocks of the wrist), the arm's rotations and what the wrist is there."""
    right = pr.RIGHT
    if fixed is not None:
        r = _matrix(np.array([fixed["rightArm"].get(c, 0.0) for c in ("pitch", "yaw", "roll")], float))
        w = _matrix(np.array([fixed["rightItem"].get(c, 0.0) for c in ("pitch", "yaw", "roll")], float))
        return np.abs(cocks - cock(w)[0])[None] * 0.02, r[None], w, -fixed["rightArm"].get("bend", 0.0), None
    down, ahead = np.array((0.0, 1.0, 0.0)), np.array((0.0, 0.0, -1.0))
    v = fist - right.pivot
    far = min(float(np.linalg.norm(v)), right.reach[0] - 1e-3)
    u = v / np.linalg.norm(v)
    if fold is None:
        fold = 0.0 if far > 8.5 else right.fold(far)
    q = right.local(fold)
    # the arm raised from straight ahead without a turn about itself: its front stays its front
    base = rig._rot_between(ahead, u) @ _AHEAD @ rig._rot_between(q / np.linalg.norm(q), down)
    rots = np.array([rig.raxis(np.radians(k), tuple(u))[:3, :3] @ base for k in turns])
    fore = np.array([pr._forearm(r, fold) for r in rots])
    strain = np.zeros(len(turns))
    if fold > 4.0:
        for k, r in enumerate(rots):
            fo, fb = rig.fold_strain(r, -fold, "right")
            strain[k] = 0.5 * (fo * fo + fb * fb)
    for k, r in enumerate(rots):
        strain[k] += 15.0 * max(0.0, rig.shoulder_back(r) - 1.0) ** 2
        if fold > 4.0:
            # the elbow kept out of the body
            x, y, z = rig.euler_zyx(r)
            strain[k] += 400.0 * max(0.0, rig.through_body({"rightArm": {"pitch": x, "yaw": y, "roll": z, "bend": -fold}}, "right") - 0.3) ** 2
    if near is not None:
        strain += 0.002 * _turn(rots, near[None])[:, 0] ** 2
    c = np.radians(cocks)
    if exact:
        # the blade is held by its saya: the hand takes it as it lies
        want = np.stack([-e, d, np.cross(-e, d)], axis=1)
        wrists = np.array([f.T @ want @ pr.GRIP3.T for f in fore])
        family = np.array([cocked(k) for k in cocks])
        return strain[:, None] + 0.06 * _turn(wrists, family) ** 2, rots, wrists, fold, True
    blade = np.einsum("nij,cj->nci", fore, np.stack([0 * c, np.cos(c), -np.sin(c)], 1))
    edge = np.einsum("nij,cj->nci", fore, np.stack([0 * c, np.sin(c), np.cos(c)], 1))
    cost = strain[:, None] + sure * (0.03 * _between(blade, d) ** 2 + 0.006 * _between(edge, e) ** 2)
    if floor is not None:
        up, height, length, back = floor
        cost = cost + 4000.0 * _past(-((fist + blade * length - edge * back) @ up + height), -CLEAR)
    return cost, rots, None, fold, None


def arm(frames, ticks, first=None, last=None, near=None, exact=(), floors=None):
    """The right arm and the wrist of every tick, chosen for the whole clip at once: the arm's line is where the fist is, and its turn about
    that line and the wrist's cock are the two things that lay the blade. The arm turns no more than the edge asks for, the elbow folds
    the way an elbow does, and the arm does not wander between two ticks. near: the arm's rotation of each tick in the clip being closed on
    its handle; exact: the ticks the saya holds the blade in; floors: each tick's floor (ground), for a clip played standing on it."""
    down = np.array((0.0, 1.0, 0.0))
    turns = [np.arange(TURNS) * 360.0 / TURNS for _ in ticks]
    cocks = [COCKS for _ in ticks]
    for fine in range(2):
        nodes = []
        for i, t in enumerate(ticks):
            fist, d, e, grip = frames[t][:4]
            fixed = first if i == 0 and first is not None else last if i == len(ticks) - 1 and last is not None else None
            nodes.append(_node(fist, np.asarray(d, float), np.asarray(e, float), frames[t][4] if near is not None else None, None if near is None else near[t],
                               t in exact, fixed, 1.0, cocks[i], turns[i], None if floors is None else floors.get(t)))
        spells = [_spell(n[1]) for n in nodes]
        best, back = nodes[0][0].copy(), []
        for i in range(1, len(nodes)):
            a, b = nodes[i - 1], nodes[i]
            off, apart = _wander(spells[i - 1], spells[i], a[1], b[1], down), _between((a[1] @ down)[:, None], (b[1] @ down)[None])
            step = (0.02 * _turn(a[1], b[1]) ** 2 + 0.6 * off ** 2 + 2.0 * _past(np.abs(_rolled(a[1], b[1])), 30.0)
                    + 30.0 * _past(np.hypot(apart, 2.0 * off) - apart, 1.5))
            by = 0.02 * (cocks[i - 1][:, None] - cocks[i][None]) ** 2
            mid = best[:, :, None] + by[None]
            kc = np.argmin(mid, axis=1)
            mid = mid.min(axis=1)
            tot = mid[:, None, :] + step[:, :, None]
            kt = np.argmin(tot, axis=0)
            best = tot.min(axis=0) + b[0]
            back.append((kt, kc))
        kt, kc = np.unravel_index(int(np.argmin(best)), best.shape)
        pick = [(int(kt), int(kc))]
        for bt, bc in reversed(back):
            pt = int(bt[kt, kc])
            pc = int(bc[pt, kc])
            kt, kc = pt, pc
            pick.append((kt, kc))
        pick.reverse()
        if fine == 0:
            turns = [x[i] + np.linspace(-3.0, 3.0, 13) if n[4] is not None or len(n[1]) > 1 else x for x, n, (i, _) in zip(turns, nodes, pick)]
            cocks = [np.clip(x[k] + np.linspace(-3.0, 3.0, 13), PAST, SQUARE) for x, (_, k) in zip(cocks, pick)]
    rots = [n[1][i] for n, (i, _) in zip(nodes, pick)]
    wrists = [n[2][i] if n[4] else n[2] if n[2] is not None else cocked(cocks[k][j]) for k, (n, (i, j)) in enumerate(zip(nodes, pick))]
    return rots, wrists, [n[3] for n in nodes]


def solve(arc, first=None, last=None, ends=(-6.6, 20.9), tip=None):
    """The clip (JSON) of an arc for a weapon whose butt and point stand at {ends} (model px along it), from the pose first to the pose
    last (the guard's); and what is to be known of it."""
    butt, point = pr.BUTT, pr.POINT
    pr.BUTT, pr.POINT = ends
    try:
        ticks = list(range(int(arc.end) + 1))
        frames = pr.settle(arc, {t: arc.frame(t) for t in ticks}, ticks, arc.floor, ends[0] < -20.0)   # a hand runs along a shaft, never along a hilt
    finally:
        pr.BUTT, pr.POINT = butt, point
    floors = {t: ground({"body": frames[t][7]}, frames[t][3], tip) for t in ticks} if arc.floor and tip is not None else None
    rots, wrists, folds = arm(frames, ticks, first, last, floors=floors)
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


def closed(data, exact=(), guard=None, design=None, tip=None):
    """A clip made by the numeric solver, its hand closed on the handle (arm): the fist and the elbow's fold stay where they are at every
    tick, the blade lies as near where it lay as a closed hand lays it, and nothing turns about in the fist. exact: the ticks the saya
    holds the blade in; guard: the guard's own pose, taken up exactly wherever the clip begins or ends in it;
    design: {tick: (fist, blade, edge)}, what the clip was designed as, before the numeric solver took it up; tip: the blade's
    point, for a clip played standing on a floor."""
    import anim
    clip, end = anim.Anim(data), int(data["emote"]["endTick"])
    ticks, frames, near, right = list(range(end + 1)), {}, {}, pr.RIGHT
    floors = {t: ground(clip.pose(t), HILT, tip) for t in ticks if t not in exact} if tip is not None else None

    def lay(q):
        r, w = (_matrix(np.array([q[part].get(c, 0.0) for c in ("pitch", "yaw", "roll")], float)) for part in ("rightArm", "rightItem"))
        fold = -q["rightArm"].get("bend", 0.0)
        hold = pr._forearm(r, fold) @ w @ pr.GRIP3
        return right.pivot + r @ right.local(fold), hold[:, 1], -hold[:, 0], 0.0, fold, r

    for t in ticks:
        *frames[t], near[t] = lay(clip.pose(t))
        if design and t in design:
            fist, d, e = (np.asarray(x, float) for x in design[t])
            v = fist - right.pivot
            far = min(float(np.linalg.norm(v)), right.reach[0] - 1e-3)
            frames[t] = [right.pivot + v / np.linalg.norm(v) * far, pr.unit(d), pr.unit(e - pr.unit(d) * float(e @ pr.unit(d))), 0.0, right.fold(far) if far < 8.5 else 0.0]

    def home(t):
        if guard is None or t in exact:
            return None
        g = lay(guard)
        same = np.linalg.norm(g[0] - frames[t][0]) < 0.6 and _between(g[1], frames[t][1]) < 40.0
        return guard if same else None

    back = data["emote"].get("returnTick", 0) if data["emote"].get("isLoop") else None
    first, last = home(0), home(end)
    if back is not None:
        # a loop ends in the very pose it goes back to
        rots, wrists, folds = arm(frames, ticks, first, None, near, exact, floors)
        pitch = lambda m: dict(zip(("pitch", "yaw", "roll"), rig.euler_zyx(m)))
        last = {"rightArm": {**pitch(rots[back]), "bend": -folds[back]}, "rightItem": pitch(wrists[back])}
        rots, wrists, folds = arm(frames, ticks, first, last, near, exact, floors)
    else:
        rots, wrists, folds = arm(frames, ticks, first, last, near, exact, floors)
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
                    if what not in ("wrist tipped", "wrist bent", "hand turned") and by > (1.1 if what == "arm through the body" else 12.0)]
        out += [(t, "blade through the " + what, round(float(by), 1)) for what, by in rig.sword_hits(q) if by > 0.9 and "handle" not in what]
        low = min(rig.point(rig.blade_matrix(q), (0, y, 0))[1] for y in (rig.BLADE_BASE, rig.BLADE_TIP))
        if move.ground and low < -0.05:
            out.append((t, "in the floor", round(float(low), 2)))
        t += step
    return out
