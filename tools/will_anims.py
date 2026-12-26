#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Conqueror's Haki of each will: how it is held, let go and tapped (haki/WillClips names the clips, server/ConquerorRelease plays them).

Writes src/main/resources/assets/hexhaki/player_animation/will_<will>_<part>.json, four parts for each of the seven wills, and the tap of
whoever has no will yet (conqueror_tap_stare):
- charge: G held. A build of FULL ticks, then a loop of LOOP at full charge (its two ends the same pose);
- release: a full charge let go (56 ticks): drawn in by tick 2, out at tick 5, held, then let down;
- burst: a partial one (48 ticks), the same at a little less reach;
- tap: G tapped (36 ticks), the will let out on TAP_AT (haki/GustRules.AT).
The wills:
- good, the protector: one arm barring the way to whoever stands behind, a fist on the heart; both palms thrown out before them all;
- strength: the fists pressed knuckle to knuckle, shaking with the force of it; torn apart, both arms flexed;
- king: the arms folded, the chin high, never a tremor; one arm swept out over everybody;
- control: a puppet on its own strings, the forearms hanging dead from raised elbows, the head lolling, tugged up jerk by jerk; then the hands
  are the ones that hold the strings;
- freedom: the hands behind the head, swaying in the wind; both arms flung to the sky, laughing;
- fury: the head held in both hands, shaking to burst; the arms torn down and back, roaring;
- ambition: the arms opening slowly to take in the world, laughing; one hand reaching up for it, closing, drawn in to the chest.
Everybody stands upright (the body's bend within a few degrees); no leg is keyed. An arm is given by the way its upper half and its forearm
point (out from the body, up, ahead), and the angles are worked out from that, so an elbow only ever bends as an elbow does.

Usage: python3 tools/will_anims.py      (then judge: tools/anim_preview.py, tools/dev/moves.sh WillShots)
"""
import json
import math
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import anim  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/assets/hexhaki/player_animation")
FULL = 160
LOOP = 40
RELEASE = 56
BURST = 48
TAP = 36
TAP_AT = 8


# ------------------------------------------------------------------------------------------------------------- an arm from its two halves

def dot(a, b):
    return sum(x * y for x, y in zip(a, b))


def cross(a, b):
    return (a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0])


def unit(v):
    n = math.sqrt(dot(v, v))
    return tuple(x / n for x in v)


def slerp(a, b, t):
    c = max(-1.0, min(1.0, dot(a, b)))
    w = math.acos(c)
    if w < 1e-5:
        return a
    if w > math.pi - 1e-3:  # straight across: by way of ahead
        m = unit((a[0] + b[0], a[1] + b[1], a[2] + b[2] - 0.02))
        return slerp(a, m, 2 * t) if t < 0.5 else slerp(m, b, 2 * t - 1)
    return unit(tuple((math.sin((1 - t) * w) * x + math.sin(t * w) * y) / math.sin(w) for x, y in zip(a, b)))


def ahead_of(u):
    """The way the front of an arm hanging down faces once it has been swung, the shortest way, to point along u."""
    down = (0.0, 1.0, 0.0)
    axis = cross(down, u)
    s = math.sqrt(dot(axis, axis))
    if s < 1e-6:
        return (0.0, 0.0, -1.0)
    return anim.apply(anim.rot_axis(math.atan2(s, dot(down, u)), tuple(x / s for x in axis)), (0.0, 0.0, -1.0))


# an elbow never bends further; an arm bent less than STRAIGHT turns with its shoulder, by HINT
ELBOW = 116.0
STRAIGHT = 10.0
HINT = 0.1


def turn_of(u, f):
    """The right arm whose upper half points along u and forearm along f (model space): its turn (a matrix) and its elbow's bend (degrees)."""
    theta = min(math.radians(ELBOW), math.acos(max(-1.0, min(1.0, dot(u, f)))))
    h = ahead_of(u)
    # an arm all but straight keeps the turn of its shoulder; the more it is bent the more the forearm's way decides it
    share = smooth(theta / math.radians(STRAIGHT))
    w = tuple(share * (f[i] - dot(f, u) * u[i]) + (0.06 + HINT * (1 - share)) * h[i] for i in range(3))
    k = dot(w, u)
    w = unit(tuple(w[i] - k * u[i] for i in range(3)))
    y, z = u, tuple(-c for c in w)
    return np.array([cross(y, z), y, z]).T, -math.degrees(theta)


def angles(m):
    """Every (pitch, yaw, roll) the turn m can be written as: both ways, each a whole turn either way (18, 3)."""
    yaw = math.asin(max(-1.0, min(1.0, -m[2, 0])))
    roll = math.atan2(m[1, 0], m[0, 0])
    pitch = math.atan2(m[2, 1], m[2, 2])
    found = []
    for p, q, r in ((pitch, yaw, roll), (pitch + math.pi, math.pi - yaw, roll + math.pi)):
        p, q, r = (math.degrees(math.remainder(v, 2 * math.pi)) for v in (p, q, r))
        found += [(p + 360.0 * i, q, r + 360.0 * j) for i in (-1, 0, 1) for j in (-1, 0, 1)]
    return np.array(found)


def turns(a):
    """The turns (..., 3, 3) of angles (..., 3)."""
    p, y, r = (np.radians(a[..., i]) for i in range(3))
    cp, sp, cy, sy, cr, sr = np.cos(p), np.sin(p), np.cos(y), np.sin(y), np.cos(r), np.sin(r)
    return np.stack([np.stack([cr * cy, cr * sy * sp - sr * cp, cr * sy * cp + sr * sp], -1),
                     np.stack([sr * cy, sr * sy * sp + cr * cp, sr * sy * cp - cr * sp], -1), np.stack([-sy, cy * sp, cy * cp], -1)], -2)


def apart(a, m):
    """How far (degrees) the turns a are from m."""
    return np.degrees(np.arccos(np.clip((np.einsum("...ij,ij->...", a, m) - 1) / 2, -1, 1)))


def between(a, b):
    """The turn halfway from a to b."""
    u, _, v = np.linalg.svd(a + b)
    return u @ v


class Path:
    """
    The angles of an arm through the turns ms, one a tick, from rest (0, 0, 0) or from {start} on, chosen so that what lies between two ticks
    (the game draws a frame's angles evenly between them) strays least from the way between their turns: an arm never spins because its
    angles were written another way.
    """

    def __init__(self, ms, start=None):
        self.n = len(ms)
        self.cand = [angles(m) for m in ms]
        if start is None:
            self.cand[0] = np.zeros((1, 3))
            begin = np.zeros(1)
        else:
            begin = 1e6 * (np.abs(self.cand[0] - np.array(start)).max(-1) > 1.0)
        self.step = []
        self.back = []
        self.best = [begin]
        for i in range(self.n - 1):
            mids = []
            half = between(ms[i], ms[i + 1])
            for share, goal in ((0.25, between(ms[i], half)), (0.5, half), (0.75, between(half, ms[i + 1]))):
                lerp = self.cand[i][:, None, :] * (1 - share) + self.cand[i + 1][None, :, :] * share
                mids.append(apart(turns(lerp), goal))
            self.step.append(np.max(mids, 0))
            total = self.best[-1][:, None] + self.step[i] ** 2 + 1e-4 * np.abs(self.cand[i][:, None, :] - self.cand[i + 1][None, :, :]).sum(-1)
            self.back.append(total.argmin(0))
            self.best.append(total.min(0))

    def at(self, last, tick):
        """Which of the ways to write it is taken at {tick} if the last is {last}."""
        for i in range(self.n - 2, tick - 1, -1):
            last = int(self.back[i][last])
        return last

    def rests(self):
        """The cost of ending written as at rest, and that end."""
        cost = self.best[-1] + 1e6 * (np.abs(self.cand[-1]).sum(-1) > 1.0)
        return float(cost.min()), int(cost.argmin())

    def written(self, last):
        picks = [self.at(last, i) for i in range(self.n)]
        strays = max((float(self.step[i][picks[i], picks[i + 1]]), i + 1) for i in range(self.n - 1))
        return [self.cand[i][picks[i]] for i in range(self.n)], strays


# ------------------------------------------------------------------------------------------------------------- poses

def way(out, up, ahead):
    return unit((-out, -up, -ahead))


def arm(upper, fore=None):
    u = way(*upper)
    return (u, u if fore is None else way(*fore))


HANGS = ((0.0, 1.0, 0.0), (0.0, 1.0, 0.0))


def pose(right=HANGS, left=None, bend=0.0, side=0.0, head=(0.0, 0.0, 0.0)):
    """right, left: the arms (the left given as if it were the right; the same as it if left out); bend: forward (+) from the waist, side:
    toward its left (+); head: (down +, to its left +, tipped to its left +)."""
    return {"right": right, "left": right if left is None else left, "bend": bend, "side": side, "head": tuple(head)}


REST = pose()


def mix(a, b, t):
    t = max(0.0, min(1.0, t))
    return {"right": tuple(slerp(a["right"][i], b["right"][i], t) for i in (0, 1)),
            "left": tuple(slerp(a["left"][i], b["left"][i], t) for i in (0, 1)),
            "bend": a["bend"] + (b["bend"] - a["bend"]) * t, "side": a["side"] + (b["side"] - a["side"]) * t,
            "head": tuple(x + (y - x) * t for x, y in zip(a["head"], b["head"]))}


def nudge(q, right=(0, 0, 0), left=None, rf=(0, 0, 0), lf=None, bend=0.0, side=0.0, head=(0, 0, 0)):
    """q with each half of its arms leant a little (out, up, ahead) and its body and head turned a few degrees more."""
    left = right if left is None else left
    lf = rf if lf is None else lf

    def lean(v, d):
        return unit((v[0] - d[0], v[1] - d[1], v[2] - d[2]))

    return {"right": (lean(q["right"][0], right), lean(q["right"][1], rf)), "left": (lean(q["left"][0], left), lean(q["left"][1], lf)),
            "bend": q["bend"] + bend, "side": q["side"] + side, "head": tuple(x + y for x, y in zip(q["head"], head))}


def smooth(t):
    t = max(0.0, min(1.0, t))
    return t * t * (3 - 2 * t)


def out(t):
    t = max(0.0, min(1.0, t))
    return 1 - (1 - t) ** 3


# tremors: whole cycles over the loop
A = ((13 / LOOP, 0.11), (17 / LOOP, 0.53), (9 / LOOP, 0.29))
B = ((11 / LOOP, 0.71), (16 / LOOP, 0.37), (7 / LOOP, 0.05))
C = ((15 / LOOP, 0.42), (12 / LOOP, 0.83), (8 / LOOP, 0.61))


def wave(t, f):
    return sum(math.sin(2 * math.pi * (a * t + b)) for a, b in f) / 2.45


def slow(t, cycles, ph=0.0):
    """A slow wave, {cycles} whole ones over the loop."""
    return math.sin(2 * math.pi * (cycles * t / LOOP + ph))


def shake(q, t, much, head=0.0):
    """q trembling: {much} of the arms, {head} degrees of the head."""
    a, b, c = wave(t, A), wave(t, B), wave(t, C)
    m = 0.055 * much
    return nudge(q, right=(m * a, m * b, 0), left=(m * c, -m * a, 0), rf=(m * b, 1.2 * m * c, m * a), lf=(-m * a, 1.2 * m * b, m * c),
                 head=(0.6 * head * b, 0.5 * head * c, head * a))


def jolt(t, at, long=8.0):
    """1 at once, a tick after {at}, then eased away."""
    d = t - at
    return 0.0 if d <= 0 or d > long else d if d < 1 else 1 - smooth((d - 1) / (long - 1))


# ------------------------------------------------------------------------------------------------------------- the wills

class Will:
    """One will: its charge at t (0 to FULL + LOOP), and what it does as it is let go, partly, and tapped."""

    def charge(self, t):
        raise NotImplementedError

    drawn = None  # drawn in, tick 2
    burst = None  # out, tick 5
    over = None  # a little past it, tick 8
    tremble = 1.0  # how it shakes while held out
    stop = 26  # held out so long

    def after(self, t):
        """How it is held out, t ticks after the over: over, trembling less and less."""
        k = max(0.0, 1 - t / 24.0)
        return shake(self.over, t, self.tremble * k, 2.0 * self.tremble * k)

    def let(self, length, stop, reach):
        """The release: {reach} of the way from the letting down to the whole of it."""
        begin, easy = self.charge(FULL), self.easy
        at = {}
        burst, over = mix(easy, self.burst, reach), mix(easy, self.over, reach)
        for t in range(length + 1):
            if t <= 2:
                q = mix(begin, self.drawn, (t / 2.0) ** 2 * (0.5 + 0.5 * reach))
            elif t <= 5:
                q = mix(mix(begin, self.drawn, 0.5 + 0.5 * reach), burst, out((t - 2) / 3.0))
            elif t <= 8:
                q = mix(burst, over, smooth((t - 5) / 3.0))
            elif t <= stop:
                q = mix(easy, self.after(t - 8), reach)
            else:
                mid = stop + (length - stop) * 0.5
                q = mix(mix(easy, self.after(stop - 8), reach), easy, smooth((t - stop) / (mid - stop))) if t <= mid \
                    else mix(easy, REST, smooth((t - mid) / (length - mid)))
            at[t] = q
        return at

    easy = pose(arm((0.12, -0.98, 0.1), (0.05, -0.93, 0.35)), head=(6, 0, 0))
    ready = None  # the tap gathered, tick TAP_AT - 1
    tapped = None  # let out, TAP_AT + 1
    settled = None  # held after it
    lift = None  # on the way up into it from rest, where the straight way there would turn an arm over
    lower = None  # and on the way down again

    def tap(self, t):
        r, h, g = self.ready, self.tapped, self.settled or self.tapped
        if t <= 5:
            q = mix(REST, r, smooth(t / 5.0)) if self.lift is None \
                else mix(REST, self.lift, smooth(t / 3.0)) if t <= 3 else mix(self.lift, r, smooth((t - 3) / 2.5))
        elif t <= TAP_AT - 1:
            q = shake(r, t, 0.6 * self.tremble, self.tremble)
        elif t <= TAP_AT + 1:
            q = mix(r, h, out((t - TAP_AT + 1) / 2.0))
        elif t <= 22:
            k = 1 - (t - TAP_AT - 1) / 14.0
            q = shake(mix(h, g, smooth((t - TAP_AT - 1) / 8.0)), t, 0.7 * self.tremble * k, 1.2 * self.tremble * k)
        else:
            q = mix(g, REST, smooth((t - 22) / (TAP - 22.0))) if self.lower is None \
                else mix(g, self.lower, smooth((t - 22) / 7.0)) if t <= 29 else mix(self.lower, REST, smooth((t - 29) / (TAP - 29.0)))
        return q


def fills(t):
    return smooth((min(t, FULL) - 5) / (FULL - 5.0))


class Good(Will):
    heart = arm((0.02, -0.8, 0.6), (-0.98, 0.16, 0.12))
    low = pose(heart, arm((0.86, -0.42, 0.12), (0.92, -0.32, 0.3)), head=(8, 0, 0), bend=2)
    full = pose(arm((0.12, -0.7, 0.68), (-0.96, 0.24, 0.1)), arm((0.99, 0.02, 0.06), (0.97, 0.06, 0.24)), head=(1, 0, 0), bend=-6)
    drawn = pose(arm((0.3, -0.75, 0.2), (-0.1, 0.45, 0.88)), head=(4, 0, 0), bend=4)
    burst = pose(arm((0.16, -0.02, 0.98), (0.02, 0.1, 0.99)), head=(-2, 0, 0), bend=2)
    over = pose(arm((0.3, 0.04, 0.95), (0.16, 0.2, 0.96)), head=(-3, 0, 0), bend=-3)
    ready = pose(arm((0.25, -0.86, -0.1), (-0.05, 0.12, 0.99)), arm((0.8, -0.55, 0.05), (0.9, -0.36, 0.25)), bend=-2, head=(4, 0, 0))
    tapped = pose(arm((0.12, 0.0, 0.99), (0.02, 0.1, 0.99)), arm((0.98, -0.08, -0.1), (0.98, 0.0, 0.18)), bend=2, head=(-1, 0, 0))

    def charge(self, t):
        s = fills(t)
        q = mix(self.low, self.full, s)
        q = mix(REST, q, smooth(t / 5.0))
        breath = slow(t, 1 if t < 0 else 2) * (0.5 + 0.5 * s)
        q = nudge(q, right=(0, 0.02 * breath, 0), left=(0, 0.03 * breath, 0), bend=-1.6 * breath, head=(-1.2 * breath, 0, 0))
        hit = jolt(t, 60) + jolt(t, 110) + jolt(t, FULL + 20)  # the heart struck
        q = nudge(q, rf=(0.1 * hit, 0, 0.2 * hit), lf=(0, 0, 0), bend=-1.5 * hit)
        return shake(q, t, 0.55 * s, 0.7 * s)


class Strength(Will):
    rise = pose(arm((0.42, -0.86, 0.3), (0.24, -0.12, 0.96)), head=(8, 0, 0), bend=3)
    low = pose(arm((0.16, -0.78, 0.6), (-0.98, 0.1, 0.1)), head=(12, 0, 0), bend=5)
    full = pose(arm((0.2, -0.24, 0.95), (-0.99, 0.06, 0.0)), head=(2, 0, 0), bend=-4)
    drawn = pose(arm((0.12, -0.42, 0.9), (-0.99, 0.12, -0.04)), head=(10, 0, 0), bend=7)
    burst = pose(arm((0.98, 0.12, -0.12), (0.22, 0.95, 0.12)), head=(-14, 0, 0), bend=-9)
    over = pose(arm((0.97, 0.22, -0.16), (0.02, 0.98, 0.2)), head=(-20, 0, 0), bend=-11)
    tremble = 1.7
    ready = pose(arm((0.95, -0.3, 0.05), (0.75, 0.1, 0.66)), bend=-5, head=(2, 0, 0))
    lower = pose(arm((0.3, -0.88, 0.36), (0.05, -0.5, 0.86)), bend=1, head=(3, 0, 0))
    tapped = pose(arm((0.14, -0.38, 0.9), (-0.99, 0.1, 0.0)), bend=4, head=(4, 0, 0))

    def charge(self, t):
        s = fills(t)
        q = mix(REST, self.rise, smooth(t / 5.0)) if t <= 5 else mix(self.rise, mix(self.low, self.full, s), smooth((t - 5) / 6.0))
        press = sum(jolt(t, at, 12) for at in (48, 88, 126, FULL + 18))
        q = nudge(q, right=(-0.12 * press, -0.12 * press, 0.05 * press), rf=(0, -0.08 * press, 0), bend=3 * press, head=(5 * press, 0, 0))
        return shake(q, t, 0.5 + 1.7 * s + 0.8 * press, 0.8 + 2.6 * s)


class King(Will):
    rise = pose(arm((0.2, -0.84, 0.5), (-0.1, 0.0, 0.99)), arm((0.24, -0.92, 0.3), (0.0, -0.2, 0.98)), head=(-3, 0, 0), bend=-1)
    over_ = arm((-0.42, -0.56, 0.72), (-0.97, 0.14, 0.16))
    under = arm((-0.3, -0.84, 0.46), (-0.94, 0.1, 0.32))
    folded = pose(over_, under, head=(-7, 0, 0), bend=-3)
    high = pose(arm((-0.36, -0.46, 0.81), (-0.98, 0.14, 0.12)), arm((-0.24, -0.77, 0.59), (-0.95, 0.1, 0.28)), head=(-15, 0, 0), bend=-6)
    belt = arm((0.24, -0.94, -0.2), (-0.72, -0.5, 0.5))
    drawn = pose(arm((0.0, -0.5, 0.86), (-0.96, 0.24, 0.1)), under, head=(-8, 0, 0), bend=-1)
    burst = pose(arm((0.8, 0.06, 0.6), (0.72, 0.0, 0.7)), under, head=(-9, 0, 0), bend=-5)
    over = pose(arm((0.97, 0.03, 0.2), (0.92, -0.04, 0.4)), under, head=(-13, 0, 0), bend=-7)
    tremble = 0.0
    ready = pose(arm((0.1, -0.62, 0.78), (-0.98, 0.2, 0.05)), belt, bend=-4, head=(-9, 0, 0))
    lift = pose(arm((0.24, -0.86, 0.45), (-0.05, -0.1, 0.99)), arm((0.24, -0.96, 0.0), (-0.1, -0.7, 0.7)), bend=-2, head=(-4, 0, 0))
    tapped = pose(arm((0.62, -0.42, 0.66), (0.72, -0.1, 0.68)), belt, bend=-6, head=(-14, 0, 0))

    def charge(self, t):
        s = fills(t)
        q = mix(REST, self.rise, smooth(t / 6.0)) if t <= 6 else mix(self.rise, mix(self.folded, self.high, s), smooth((t - 6) / 7.0))
        breath = slow(t, 1)
        return nudge(q, right=(0, 0.025 * breath, 0), left=(0, 0.025 * breath, 0), bend=-1.2 * breath, head=(-1.4 * breath, 0, 0))


class Control(Will):
    TUGS = (34, 66, 98, 130)
    slack = pose(arm((0.62, -0.72, 0.3), (0.05, -0.99, 0.12)), arm((0.45, -0.86, 0.25), (0.02, -0.99, 0.12)), head=(27, 0, 20), bend=4, side=4)
    hung = pose(arm((0.86, 0.46, 0.22), (0.05, -0.99, 0.1)), arm((0.98, 0.1, 0.16), (0.02, -0.99, 0.1)), head=(3, 0, -31), bend=-2, side=-6)
    drawn = pose(arm((0.7, 0.68, 0.2), (0.3, 0.1, 0.94)), arm((0.78, 0.6, 0.2), (0.3, 0.1, 0.94)), head=(18, 0, -8), bend=-5)
    burst = pose(arm((0.72, -0.05, 0.7), (-0.05, 0.22, 0.97)), head=(12, 0, 24), bend=0)
    over = pose(arm((0.78, 0.06, 0.62), (-0.12, 0.3, 0.95)), head=(14, 0, 33), bend=0)
    pulled = pose(arm((0.46, -0.72, 0.52), (-0.16, 0.12, 0.98)), head=(17, 0, 36), bend=0)
    easy = pose(arm((0.2, -0.95, 0.2), (0.05, -0.99, 0.1)), head=(24, 0, 12), bend=3)
    tremble = 0.0
    stop = 30
    lift = pose(arm((0.7, -0.62, 0.36), (0.12, -0.96, 0.25)), arm((0.1, -0.99, 0.0), (0.05, -0.99, 0.12)), head=(6, 0, 14), bend=0)
    ready = pose(arm((0.92, 0.16, 0.36), (0.02, -0.98, 0.18)), arm((0.1, -0.99, 0.0), (0.05, -0.99, 0.12)), head=(10, 0, 30), bend=0)
    tapped = pose(arm((0.62, -0.02, 0.78), (0.0, 0.42, 0.9)), arm((0.1, -0.99, 0.0), (0.05, -0.99, 0.12)), head=(6, 0, 36), bend=-2)
    settled = pose(arm((0.7, 0.05, 0.7), (-0.05, 0.16, 0.98)), arm((0.1, -0.99, 0.0), (0.05, -0.99, 0.12)), head=(8, 0, 40), bend=-2)

    def charge(self, t):
        # tugged up by its strings, one jerk after another, dead still between them; the forearms swing from the elbows after each
        up = 0.0
        swing = 0.0
        loll = 0.0
        for i, at in enumerate(self.TUGS):
            d = t - at
            if d > 0:
                up += 0.25 * out(d / 3.0)
                k = math.exp(-d / 11.0) * (1 - smooth((t - FULL + 12) / 12.0))
                swing += (1 if i % 2 == 0 else -1) * math.sin(d * 0.55) * k
                loll += (1 if i % 2 == 0 else -1) * 16.0 * out(d / 2.0) * (1 - smooth((d - 6) / 18.0))
        q = mix(REST, mix(self.slack, self.hung, up), smooth(t / 9.0))
        q = nudge(q, rf=(0.35 * swing, 0, 0.3 * swing), lf=(-0.3 * swing, 0, 0.35 * swing), head=(0, 0, loll))
        if t > FULL:  # hung: only the head still turns over, and the hands sway
            k = 0.5 - 0.5 * math.cos(2 * math.pi * (t - FULL) / LOOP)
            sway = math.sin(2 * math.pi * (t - FULL) / LOOP)
            q = nudge(q, rf=(0.1 * sway, 0, 0.12 * sway), lf=(-0.08 * sway, 0, 0.1 * sway), head=(9 * k, 0, 62 * k), side=5 * k)
        return q

    def after(self, t):
        # the hands hold the strings now: played once, one after the other, then drawn down, never a tremble
        play = math.sin(min(t, 14) * 0.9) * (1 - smooth((t - 9) / 5.0))
        q = nudge(self.over, rf=(0, 0.24 * play, 0), lf=(0, -0.24 * play, 0))
        return mix(q, self.pulled, smooth((t - 10) / 7.0))


class Freedom(Will):
    rise = pose(arm((0.5, -0.2, 0.84), (0.05, 0.85, 0.5)), bend=2)
    behind = pose(arm((0.84, 0.5, 0.2), (-0.62, 0.62, -0.48)), head=(-6, 0, 0), bend=-3)
    wide = pose(arm((0.86, 0.5, 0.1), (-0.62, 0.64, -0.46)), head=(-15, 0, 0), bend=-7)
    drawn = pose(arm((0.7, -0.2, 0.3), (0.1, 0.85, 0.5)), head=(4, 0, 0), bend=5)
    burst = pose(arm((0.55, 0.83, 0.05), (0.42, 0.9, 0.12)), head=(-20, 0, 0), bend=-8)
    over = pose(arm((0.66, 0.74, -0.04), (0.5, 0.85, 0.12)), head=(-25, 0, 0), bend=-10)
    ready = pose(arm((0.62, -0.05, 0.78), (-0.45, 0.85, 0.2)), arm((0.3, -0.93, -0.2), (-0.6, -0.55, 0.55)), head=(4, 0, 5), bend=2, side=3)
    tapped = pose(arm((0.6, 0.3, 0.74), (0.5, 0.56, 0.66)), arm((0.3, -0.93, -0.2), (-0.6, -0.55, 0.55)), head=(-9, 0, -8), bend=-5, side=-3)
    tremble = 0.5

    def charge(self, t):
        s = fills(t)
        q = mix(REST, self.rise, smooth(t / 6.0)) if t <= 6 else mix(self.rise, mix(self.behind, self.wide, s), smooth((t - 6) / 7.0))
        sway = slow(t, 1) * (0.6 + 0.4 * s)
        return nudge(q, right=(0, 0.05 * sway, 0), left=(0, -0.05 * sway, 0), side=5.5 * sway, head=(1.5 * slow(t, 2), 0, 6 * sway))

    def after(self, t):
        laugh = math.sin(t * 1.25) * max(0.0, 1 - t / 26.0)  # the shoulders shake with it
        return nudge(self.over, right=(0.04 * laugh, 0.06 * laugh, 0), rf=(0.03 * laugh, 0, 0), bend=2.2 * laugh, head=(-3.5 * laugh, 0, 0))


class Fury(Will):
    rise = pose(arm((0.42, -0.35, 0.84), (0.2, 0.8, 0.55)), head=(8, 0, 0), bend=4)
    held = pose(arm((0.66, 0.18, 0.62), (-0.52, 0.85, -0.12)), head=(17, 0, 0), bend=6)
    high = pose(arm((0.74, 0.3, 0.5), (-0.56, 0.82, -0.12)), head=(4, 0, 0), bend=-3)
    drawn = pose(arm((0.5, -0.1, 0.86), (0.1, 0.9, 0.4)), head=(20, 0, 0), bend=8)
    burst = pose(arm((0.72, -0.52, -0.45), (0.66, -0.7, -0.05)), head=(-30, 0, 0), bend=-13)
    over = pose(arm((0.8, -0.42, -0.5), (0.74, -0.62, -0.08)), head=(-37, 0, 0), bend=-15)
    tremble = 1.9
    ready = pose(arm((0.3, -0.5, 0.8), (-0.75, 0.5, 0.45)), arm((0.3, -0.92, -0.25), (0.05, -0.6, 0.8)), head=(8, 0, 0), bend=4)
    tapped = pose(arm((0.97, 0.08, 0.2), (0.95, 0.02, 0.3)), arm((0.4, -0.85, -0.35), (0.2, -0.75, 0.62)), head=(-6, 0, 0), bend=-6)

    def charge(self, t):
        s = fills(t)
        q = mix(REST, self.rise, smooth(t / 4.0)) if t <= 4 else mix(self.rise, mix(self.held, self.high, s), smooth((t - 4) / 4.0))
        toss = sum(jolt(t, at, 9) * way_ for at, way_ in ((40, 1), (72, -1), (100, 1), (122, -1), (142, 1), (FULL + 12, -1), (FULL + 27, 1)))
        q = nudge(q, side=5 * toss, head=(-3 * abs(toss), 0, 13 * toss))
        return shake(q, t, 0.6 + 1.6 * s, 1.0 + 3.4 * s)


class Ambition(Will):
    low = pose(arm((0.16, -0.94, 0.28), (-0.12, -0.12, 0.98)), head=(11, 0, 0), bend=4)
    full = pose(arm((0.84, -0.36, 0.38), (0.86, 0.34, 0.38)), head=(-17, 0, 4), bend=-9)
    drawn = pose(arm((0.98, 0.0, -0.1), (0.95, 0.2, 0.2)), head=(-10, 0, 0), bend=-8)
    burst = pose(arm((0.2, 0.66, 0.72), (0.05, 0.8, 0.6)), arm((0.86, -0.46, -0.1), (0.86, -0.2, 0.46)), head=(-22, 0, 0), bend=-5)
    over = pose(arm((0.2, 0.74, 0.64), (0.02, 0.86, 0.5)), arm((0.9, -0.38, -0.12), (0.9, -0.12, 0.42)), head=(-25, 0, 0), bend=-7)
    mine = pose(arm((0.2, -0.62, 0.74), (-0.72, 0.62, 0.3)), arm((0.86, -0.46, -0.1), (0.86, -0.2, 0.46)), head=(6, 0, 5), bend=-3)
    tremble = 0.7
    stop = 34
    ready = pose(arm((0.3, -0.92, 0.1), (0.05, -0.1, 0.99)), arm((0.3, -0.93, -0.2), (-0.6, -0.55, 0.55)), head=(6, 0, 4), bend=1)
    tapped = pose(arm((0.12, 0.02, 0.99), (-0.02, 0.16, 0.98)), arm((0.3, -0.93, -0.2), (-0.6, -0.55, 0.55)), head=(-4, 0, 4), bend=1)
    settled = pose(arm((0.24, -0.72, 0.64), (-0.5, 0.72, 0.48)), arm((0.3, -0.93, -0.2), (-0.6, -0.55, 0.55)), head=(3, 0, 7), bend=-4)

    def charge(self, t):
        s = fills(t)
        q = mix(REST, mix(self.low, self.full, s), smooth(t / 7.0))
        glad = s if t < FULL else 1.0
        laugh = math.sin(2 * math.pi * 6 * t / LOOP) * glad * (0.5 + 0.5 * slow(t, 1, -0.25))
        return nudge(q, right=(0, 0.045 * laugh, 0), rf=(0, 0.05 * laugh, 0), bend=1.6 * laugh, head=(-3 * laugh, 0, 0))

    def after(self, t):
        return shake(mix(self.over, self.mine, smooth((t - 6) / 7.0)), t, 0.7 if t > 13 else 0.3, 0.6)


class Nobody(Will):
    """Whoever has no will yet: the fists clenched at the sides, the chest out (only its tap is played)."""
    tremble = 1.0
    ready = pose(arm((0.34, -0.93, -0.05), (0.1, -0.86, 0.5)), bend=1, head=(4, 0, 0))
    tapped = pose(arm((0.52, -0.8, -0.3), (0.42, -0.9, 0.12)), bend=-6, head=(-3, 0, 0))


WILLS = {"good": Good(), "strength": Strength(), "king": King(), "control": Control(), "freedom": Freedom(), "fury": Fury(), "ambition": Ambition()}


# ------------------------------------------------------------------------------------------------------------- the files

def strained(poses):
    """[(tick, side, degrees)] where an elbow would have to bend a way no shoulder can turn it (the forearm further than this round from ahead)."""
    found = []
    for t, q in sorted(poses.items()):
        for side in ("right", "left"):
            u, f = q[side]
            if math.degrees(math.acos(max(-1.0, min(1.0, dot(u, f))))) > 28.0:
                k = dot(f, u)
                w = unit(tuple(f[i] - k * u[i] for i in range(3)))
                far = math.degrees(math.acos(max(-1.0, min(1.0, dot(w, ahead_of(u))))))
                if far > 132.0:
                    found.append((t, side, round(far)))
    return found


def solved(poses, side):
    return [(np.eye(3), 0.0) if poses[t][side] == HANGS else turn_of(*poses[t][side]) for t in sorted(poses)]


def arm_angles(side, charge, lets, others):
    """
    One arm (given as the right one) through a will's clips: {charge} the hold (None: none), {lets} those that begin where its full charge
    is, {others} those from rest to rest. How the full charge is written is what costs the hold and its releases least together.
    Returns for each clip (its angles and elbow a tick, how far it strays), in that order.
    """
    out_ = []
    if charge is not None:
        hold = solved(charge, side)
        path = Path([m for m, _ in hold])
        best = None
        for last in range(len(path.cand[-1])):
            full = path.at(last, FULL)
            if np.abs(path.cand[FULL][full] - path.cand[-1][last]).max() > 1.0:
                continue
            begin = path.cand[FULL][full]
            ways = [Path([m for m, _ in solved(p, side)], begin) for p in lets]
            cost = float(path.best[-1][last]) + sum(w.rests()[0] for w in ways)
            if best is None or cost < best[0]:
                best = (cost, last, ways)
        assert best is not None, "a loop that does not close"
        out_.append((path.written(best[1]), hold))
        out_ += [(w.written(w.rests()[1]), solved(p, side)) for w, p in zip(best[2], lets)]
    for p in others:
        hold = solved(p, side)
        w = Path([m for m, _ in hold])
        out_.append((w.written(w.rests()[1]), hold))
    return [([list(a) + [bend] for a, (_, bend) in zip(way_, h)], strays) for (way_, strays), h in out_]


def turned(q, right, left):
    """A beat's parts: the waist's bend with the axis it leans about (the lean's size and its way: ahead, back or to a side)."""
    bend, side = q["bend"], q["side"]
    size = math.hypot(bend, side)
    sign = 1.0 if bend >= 0 else -1.0
    axis = math.degrees(math.atan2(side * sign, abs(bend))) if size > 1e-6 else 0.0
    parts = {"body": {"bend": sign * size}, "head": dict(zip(("pitch", "yaw", "roll"), q["head"])),
             "rightArm": dict(zip(("pitch", "yaw", "roll", "bend"), right)),
             "leftArm": dict(zip(("pitch", "yaw", "roll", "bend"), (left[0], -left[1], -left[2], left[3])))}
    if abs(side) > 1e-6:
        parts["body"]["axis"] = axis
    return parts


def write(name, poses, right, left, loop, description, tap=False):
    """The file: a beat a tick."""
    strays = max(right[1], left[1])
    right, left = right[0], left[0]
    beats = []
    sided = any(abs(q["side"]) > 1e-6 for q in poses.values())
    for t in sorted(poses):
        parts = turned(poses[t], right[t], left[t])
        if sided:
            parts["body"].setdefault("axis", 0.0)
        if tap:
            del parts["head"]["yaw"]  # the head keeps turning with the look
            if not any(abs(q["head"][2]) > 1e-6 for q in poses.values()):
                del parts["head"]["roll"]
        beats.append({"tick": t, "easing": "linear", **{p: {c: round(v, 2) + 0.0 for c, v in chs.items()} for p, chs in parts.items()}})
    last = max(poses)
    data = {"version": 3, "name": name, "author": "HexPiece 1.7.8", "description": description,
            "emote": {"beginTick": 0, "endTick": last, "stopTick": last, "isLoop": loop, "returnTick": FULL if loop else 0, "degrees": True,
                      "easeBeforeKeyframe": True, "moves": []}}
    text = json.dumps(data, indent=1).replace('"moves": []', '"moves": [\n' + ",\n".join("   " + json.dumps(m, separators=(",", ":")) for m in beats) + "\n  ]")
    json.loads(text)
    with open(os.path.join(OUT, name + ".json"), "w", encoding="utf-8") as handle:
        handle.write(text + "\n")
    problems = anim.lint(anim.load(os.path.join(OUT, name + ".json")))
    ends = max(abs(v) for p in ("rightArm", "leftArm") for v in beats[-1][p].values())
    if not loop and ends > 0.5:
        problems.append((last, f"ends {ends:.0f} degrees from rest"))
    twisted = strained(poses)
    if twisted:
        problems.append(("elbow", len(twisted), twisted[0], twisted[-1]))
    if strays[0] > 18.0:
        problems.append((strays[1], f"an arm strays {strays[0]:.0f} degrees between two ticks"))
    print(f"{name}: {'clean' if not problems else problems[:4]}; strays {strays[0]:.1f} at {strays[1]}")


TELL = {
    "good": "the protector: an arm barring the way to whoever stands behind, a fist on the heart; both palms thrown out before them",
    "strength": "the fists pressed knuckle to knuckle, shaking; torn apart, both arms flexed",
    "king": "the arms folded, the chin high, never a tremor; one arm swept out over everybody",
    "control": "a puppet on its own strings, tugged up jerk by jerk, the head lolling; then its hands hold the strings",
    "freedom": "the hands behind the head, swaying in the wind; both arms flung to the sky, laughing",
    "fury": "the head held in both hands, shaking to burst; the arms torn down and back in a roar",
    "ambition": "the arms opening to take in the world, laughing; a hand reaching up for it, closing, drawn to the chest",
}


def main():
    for name, will in WILLS.items():
        told = f"The Conqueror's Haki, the Will of {name.capitalize()}: {TELL[name]}. "
        charge = {t: will.charge(t) for t in range(FULL + LOOP + 1)}
        charge[FULL + LOOP] = charge[FULL]
        release, burst = will.let(RELEASE, will.stop, 1.0), will.let(BURST, 20, 0.8)
        tap = {t: will.tap(t) for t in range(TAP + 1)}
        right, left = (arm_angles(side, charge, (release, burst), (tap,)) for side in ("right", "left"))
        write(f"will_{name}_charge", charge, right[0], left[0], True, told + "Held. The upper body only.")
        write(f"will_{name}_release", release, right[1], left[1], False, told + "A full charge let go.")
        write(f"will_{name}_burst", burst, right[2], left[2], False, told + "A partial charge let go.")
        write(f"will_{name}_tap", tap, right[3], left[3], False, told + "Tapped.", tap=True)
    tap = {t: Nobody().tap(t) for t in range(TAP + 1)}
    right, left = (arm_angles(side, None, (), (tap,)) for side in ("right", "left"))
    write("conqueror_tap_stare", tap, right[0], left[0], False,
          "The Conqueror's Haki tapped before a will is found: the fists clenched at the sides, the chest thrown out as it is let out. No legs.", tap=True)


if __name__ == "__main__":
    main()
