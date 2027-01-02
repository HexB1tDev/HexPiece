#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Napoleon's blade, forged on the curve of HexB1tDev's model: a sabre ground to a true edge, swept to a needle's point, with fangs, back spikes
and a face of its own. Everything is drawn in the model's own plane (x and y as the pack's file has them, +z the side the skull looks to): a
few curves from the mouth to the point and from the mouth to the hat, swept with a half thickness that falls to nothing at the edge. The same
curves paint the steel: a polished bevel with a pointed temper line, black lacquer with a violet sheen behind it.

Used by tools/homies_bake.py (pieces(), paint()); python3 -I tools/napoleon_blade.py OUT.png paints it alone to be looked at.
"""
import math
import os
import sys

import numpy as np
from PIL import Image

# the painting: pixels a unit, and the corner of the model's plane at its upper left
DOTS = 22
LEFT, TOP = -17.7, 46.2
WIDE, TALL = 598, 906
# the fangs' own swatch, beside the painting: across a fang, from its root to its point
FANG = 64, 160

# each curve runs from the mouth to the point (the skull of the blade) or from the mouth to the hat (the jaw): the edge, the line where the
# steel ends, and the back
SKULL = {
    "edge": [(-17.1, 20.3), (-17.45, 24.0), (-17.35, 27.5), (-16.85, 31.0), (-15.95, 34.2), (-14.5, 37.2), (-12.6, 39.9), (-10.1, 42.1),
             (-7.1, 43.8), (-3.7, 44.9), (-0.1, 45.35), (3.5, 45.1), (6.6, 44.3), (9.2, 43.0)],
    "steel": [(-13.2, 22.5), (-13.25, 25.2), (-13.0, 28.0), (-12.3, 31.0), (-11.2, 33.8), (-9.7, 36.1), (-7.9, 38.0), (-5.9, 39.4),
              (-3.6, 40.7), (-1.0, 41.75), (1.8, 42.5), (4.5, 42.95), (6.9, 43.1), (9.2, 43.0)],
    "back": [(-7.8, 25.9), (-7.55, 28.0), (-7.0, 30.4), (-6.1, 32.7), (-5.4, 34.6), (-4.8, 36.4), (-4.1, 38.0), (-2.7, 39.4), (-0.7, 40.7),
             (1.7, 41.75), (4.0, 42.35), (5.9, 42.7), (7.6, 42.9), (9.2, 43.0)],
    "lip": [(-11.45, 23.9), (-9.75, 25.7)],
    "steps": 34,
}
JAW = {
    "edge": [(-16.3, 16.3), (-14.75, 14.15), (-13.1, 12.1), (-11.5, 10.1), (-9.8, 8.1), (-8.1, 6.3)],
    "steel": [(-13.0, 16.6), (-12.4, 15.0), (-11.4, 13.2), (-10.2, 11.5), (-8.9, 9.9), (-7.5, 8.4)],
    "back": [(-8.7, 22.9), (-8.2, 18.8), (-7.7, 15.6), (-7.0, 12.8), (-6.4, 10.4), (-6.6, 8.2)],
    "lip": [(-11.25, 18.8), (-9.9, 21.6)],
    "steps": 16,
}
NECK = {
    "in": [(-9.7, 27.2), (-9.9, 24.6), (-9.9, 22.0), (-9.4, 18.0), (-8.8, 14.5), (-8.2, 11.5), (-7.8, 9.0), (-7.9, 6.3)],
    "out": [(-7.8, 27.2), (-7.95, 24.0), (-7.95, 21.0), (-7.7, 17.6), (-6.95, 14.2), (-5.95, 11.4), (-4.7, 9.2), (-6.7, 5.9)],
    "steps": 18,
}
# the spikes of the back: the two roots on it, a bend and the point
SPIKES = [((-4.05, 38.1), (-5.15, 35.7), (-2.35, 36.75), (0.5, 37.15)), ((-5.45, 34.5), (-6.35, 32.1), (-3.7, 33.0), (-0.7, 31.9)),
          ((-6.75, 31.3), (-7.15, 29.8), (-5.75, 30.25), (-4.5, 29.5))]
# how far along the lips a fang stands (0 the front, 1 the corner), how wide and how long it is
UPPER = [(0.17, 1.6, 3.9), (0.32, 1.4, 3.3), (0.47, 1.25, 2.9), (0.60, 1.1, 2.5), (0.73, 0.95, 2.1), (0.84, 0.75, 1.6), (0.94, 0.55, 1.0)]
LOWER = [(0.15, 1.5, 3.7), (0.29, 1.3, 3.1), (0.43, 1.15, 2.7), (0.56, 1.0, 2.3), (0.69, 0.85, 1.9), (0.81, 0.7, 1.4), (0.92, 0.5, 0.9)]


def spline(points, steps):
    """A Catmull-Rom curve through {points}, {steps} + 1 places on it, as many between any two."""
    p = np.array(points, float)
    p = np.vstack([2 * p[0] - p[1], p, 2 * p[-1] - p[-2]])
    n = len(p) - 3
    out = []
    for i in range(steps + 1):
        t = i / steps * n
        k = min(n - 1, int(t))
        u = t - k
        a, b, c, d = p[k:k + 4]
        out.append(0.5 * (2 * b + (c - a) * u + (2 * a - 5 * b + 4 * c - d) * u * u + (3 * b - a - 3 * c + d) * u ** 3))
    return np.array(out)


def rows(shape):
    """The swept lines of a side: [(places, half thickness, across)], across 0 at the edge, 1 where the steel ends, 2 at the back."""
    n = shape["steps"]
    edge, steel, back = (spline(shape[k], n) for k in ("edge", "steel", "back"))
    lip = shape["lip"]
    fade = np.linspace(0.0, 1.0, n + 1)
    first = np.clip(1.0 - fade * (len(shape["edge"]) - 1), 0.0, 1.0)[:, None]  # the lips' own line leaves the sweep within one stretch
    first = first * first * (3 - 2 * first)
    within = []
    for k, u in enumerate((0.36, 0.72)):
        line = steel + (back - steel) * u
        within.append(line + (np.array(lip[k]) - line[0]) * first)
    # thinner toward the point, where every line runs together
    gap = np.linalg.norm(edge - back, axis=1)
    thin = np.clip(gap / 5.0, 0.0, 1.0)
    bevel = edge + (steel - edge) * 0.55
    return [(edge, 0.0 * thin, 0.0), (bevel, 0.56 * thin, 0.55), (steel, 0.99 * thin, 1.0),
            (steel + (within[0] - steel) * 0.12, 0.845 * thin, 1.04), (within[0], 0.865 * thin, 1.36), (within[1], 0.845 * thin, 1.72),
            (within[1] + (back - within[1]) * 0.62, 0.8 * thin, 1.9), (back, 0.26 * thin, 2.0)]


def at(p):
    return ((p[0] - LEFT) * DOTS, (TOP - p[1]) * DOTS)


def quad(out, bone, corners, uv):
    """Four corners (x, y, z) in the file's own space with their places on the painting; those on one spot are dropped."""
    a, b, c = (np.array(corners[k]) for k in (0, 1, 2))
    d = np.array(corners[3])
    n = np.cross(c - a, d - b)
    length = np.linalg.norm(n)
    if length > 1e-6:
        out.append((bone, [tuple(map(float, v)) for v in corners], [tuple(map(float, v)) for v in uv], tuple(n / length)))


def swept(out, bone, lines):
    for (p, zp, _), (q, zq, _) in zip(lines, lines[1:]):
        for i in range(len(p) - 1):
            for side in (1, -1):
                corners = [(*p[i], side * zp[i]), (*q[i], side * zq[i]), (*q[i + 1], side * zq[i + 1]), (*p[i + 1], side * zp[i + 1])]
                uv = [at(p[i]), at(q[i]), at(q[i + 1]), at(p[i + 1])]
                if side < 0:
                    corners, uv = corners[::-1], uv[::-1]
                quad(out, bone, corners, uv)


def closed(out, bone, p, z, dark):
    """The narrow face between the two sides along {p}, painted as one {dark} place."""
    for i in range(len(p) - 1):
        quad(out, bone, [(*p[i], -z[i]), (*p[i], z[i]), (*p[i + 1], z[i + 1]), (*p[i + 1], -z[i + 1])], [dark] * 4)


def fang(out, bone, root, way, wide, tall, back, thick):
    """One fang: six-sided, {thick} at its root (never more than the lip it grows from), its point bent {back} the way the mouth runs."""
    way = way / np.linalg.norm(way)
    side = np.array([-way[1], way[0]])
    ox, oy = WIDE + 2, 2
    rings = []
    for u, k in ((-0.16, 1.0), (0.35, 0.76), (0.72, 0.38), (1.0, 0.0)):
        c = root + way * tall * u + side * back * u * u
        ring = []
        for j in range(6):
            a = math.pi / 3 * j + math.pi / 6
            ring.append((*(c + side * math.cos(a) * wide * 0.5 * k), math.sin(a) * min(thick, wide * 0.46) * k))
        rings.append((ring, u))
    for (a, ua), (b, ub) in zip(rings, rings[1:]):
        for j in range(6):
            k = (j + 1) % 6
            va, vb = (oy + max(0.0, v) * (FANG[1] - 1) for v in (ua, ub))
            ul, ur = ox + FANG[0] * (j % 3) / 3.0, ox + FANG[0] * (j % 3 + 1) / 3.0 - 0.01
            quad(out, bone, [a[j], a[k], b[k], b[j]], [(ul, va), (ur, va), (ur, vb), (ul, vb)])


def lips(shape):
    lines = rows(shape)[:6]
    return np.array([line[0][0] for line in lines]), np.array([line[1][0] for line in lines])


def along(line, u):
    step = np.r_[0.0, np.cumsum(np.linalg.norm(np.diff(line, axis=0), axis=1))]
    return np.array([np.interp(u * step[-1], step, line[:, k]) for k in range(line.shape[1])])


def pieces():
    """Every face of the blade: (bone, four corners, four places on the painting in pixels, its normal)."""
    out = []
    skull, jaw = rows(SKULL), rows(JAW)
    gum = (WIDE + 30, FANG[1] + 20)
    for bone, lines in (("blade_upper", skull), ("blade_jaw", jaw)):
        swept(out, bone, lines)
        back, z, _ = lines[-1]
        closed(out, bone, back, z, (WIDE + 30, FANG[1] + 50))
        # the lips: the thickness at the mouth, a dark gum
        closed(out, bone, np.array([line[0][0] for line in lines]), np.array([line[1][0] for line in lines]), gum)
        closed(out, bone, np.array([line[0][-1] for line in lines]), np.array([line[1][-1] for line in lines]), gum)
    n = NECK["steps"]
    inner, outer = spline(NECK["in"], n), spline(NECK["out"], n)
    ones = np.ones(n + 1)
    neck = [(inner, 0.7 * ones, 1.5), (inner + (outer - inner) * 0.7, 0.76 * ones, 1.9), (outer, 0.26 * ones, 2.0)]
    swept(out, "blade", neck)
    closed(out, "blade", outer, neck[-1][1], (WIDE + 30, FANG[1] + 50))
    for a, b, bend, point in SPIKES:
        a, b, bend, point = (np.array(v) for v in (a, b, bend, point))
        mid, half = (a + b) / 2 + (bend - (a + b) / 2) * -0.25, (a - b) / 2
        for side in (1, -1):
            r = [(*(a), side * 0.3), (*(mid), side * 0.72), (*(b), side * 0.3)]
            s = [(*(bend + half * 0.42), side * 0.16), (*bend, side * 0.42), (*(bend - half * 0.42), side * 0.16)]
            tip = (*point, 0.0)
            for k in (0, 1):
                faces = [[r[k], s[k], s[k + 1], r[k + 1]], [s[k], tip, tip, s[k + 1]]]
                for f in faces:
                    f = f if side > 0 else f[::-1]
                    quad(out, "blade_upper", f, [at(v) for v in f])
        for k in (0, 2):
            quad(out, "blade_upper", [(*(a if k == 0 else b), -0.3), (*(a if k == 0 else b), 0.3),
                                      (*(bend + half * (0.42 if k == 0 else -0.42)), 0.16), (*(bend + half * (0.42 if k == 0 else -0.42)), -0.16)],
                 [(WIDE + 30, FANG[1] + 50)] * 4)
    for bone, shape, teeth, sign in (("blade_upper", SKULL, UPPER, -1.0), ("blade_jaw", JAW, LOWER, 1.0)):
        line, thick = lips(shape)
        deep = np.c_[line, thick]
        step = np.r_[0.0, np.cumsum(np.linalg.norm(np.diff(line, axis=0), axis=1))]
        for u, wide, tall in teeth:
            root = along(line, u)
            z = float(np.interp(u * step[-1], step, deep[:, 2]))
            run = along(line, min(1.0, u + 0.06)) - along(line, max(0.0, u - 0.06))
            way = np.array([-run[1], run[0]]) * sign
            way = way / np.linalg.norm(way) + np.array([0.0, 0.55 * sign])
            fang(out, bone, root, way, wide, tall, 0.28 * sign * wide, 0.84 * z)
    return out


# ------------------------------------------------------------------------------------------------------------------- the painting

OVER = 3


def smooth(a, b, v):
    u = np.clip((v - a) / (b - a), 0.0, 1.0)
    return u * u * (3 - 2 * u)


def noise(a, b, seed):
    """Soft value noise of two coordinates (arrays), 0 to 1."""
    ia, ib = np.floor(a).astype(int), np.floor(b).astype(int)
    fa, fb = smooth(0, 1, a - ia), smooth(0, 1, b - ib)

    def dot(i, j):
        h = np.sin(i * 127.1 + j * 311.7 + seed * 74.7) * 43758.5453
        return h - np.floor(h)
    return (dot(ia, ib) * (1 - fa) + dot(ia + 1, ib) * fa) * (1 - fb) + (dot(ia, ib + 1) * (1 - fa) + dot(ia + 1, ib + 1) * fa) * fb


def mix(a, b, u):
    return np.asarray(a, float) + (np.asarray(b, float) - np.asarray(a, float)) * u[..., None]


def field(lines, shape):
    """For every dot of the painting inside a swept side: how far along it is (units), how far across (0 to 2); NaN outside."""
    h, w = shape
    run, over = np.full(shape, np.nan), np.full(shape, np.nan)
    mid = lines[2][0]
    length = np.r_[0.0, np.cumsum(np.linalg.norm(np.diff(mid, axis=0), axis=1))]
    for (p, _, cp), (q, _, cq) in zip(lines, lines[1:]):
        for i in range(len(p) - 1):
            v = [(p[i], length[i], cp), (q[i], length[i], cq), (q[i + 1], length[i + 1], cq), (p[i + 1], length[i + 1], cp)]
            for tri in ((0, 1, 2), (0, 2, 3)):
                xy = np.array([at(v[k][0]) for k in tri]) * OVER
                x0, y0 = np.maximum(0, np.floor(xy.min(axis=0)).astype(int) - 1)
                x1, y1 = np.minimum((w, h), np.ceil(xy.max(axis=0)).astype(int) + 2)
                if x1 <= x0 or y1 <= y0:
                    continue
                gx, gy = np.meshgrid(np.arange(x0, x1) + 0.5, np.arange(y0, y1) + 0.5)
                (ax, ay), (bx, by), (cx, cy) = xy
                area = (bx - ax) * (cy - ay) - (cx - ax) * (by - ay)
                if abs(area) < 1e-6:
                    continue
                wb = ((gx - ax) * (cy - ay) - (cx - ax) * (gy - ay)) / area
                wc = ((bx - ax) * (gy - ay) - (gx - ax) * (by - ay)) / area
                inside = (wb >= -0.01) & (wc >= -0.01) & (wb + wc <= 1.01)
                wa = 1 - wb - wc
                for field_, k in ((run, 1), (over, 2)):
                    value = wa * v[tri[0]][k] + wb * v[tri[1]][k] + wc * v[tri[2]][k]
                    field_[y0:y1, x0:x1][inside] = value[inside]
    return run, over


def steel(a, c, units):
    """The bevel: {a} units along, {c} 0 at the edge to 1 where it ends, {units} wide there."""
    out = mix((236, 244, 252), (150, 174, 204), smooth(0.06, 0.62, c))
    # the temper line: long points toward the edge, a small one between each two
    saw = np.abs(((a * 0.62) % 1.0) * 2 - 1)
    small = np.abs(((a * 1.24 + 0.5) % 1.0) * 2 - 1)
    swell = noise(a * 0.35, a * 0 + 3.0, 5)
    line = 0.74 - 0.26 * saw ** 2.2 * (0.6 + 0.6 * swell) - 0.07 * small ** 3
    deep = smooth(-0.012, 0.02, c - line)
    out = out * (1 - deep[..., None]) + mix((92, 118, 156), (44, 58, 92), smooth(0.5, 1.0, c)) * deep[..., None]
    mist = np.exp(-((c - line) / 0.022) ** 2)
    out = mix(out, (246, 251, 255), 0.85 * mist)
    # folds of the steel under the temper, and grain with the length of the blade
    folds = np.sin((c - line) * 46.0 + 1.6 * noise(a * 0.8, c * 3.0, 9) * 3.0)
    out += (folds * 7.0 * deep * (1 - smooth(0.9, 1.0, c)))[..., None]
    out += ((noise(a * 1.1, c * 60.0, 2) - 0.5) * 13.0)[..., None]
    # the sky in the polish: a long reflection that comes and goes, and slanting gleams
    sky = np.exp(-((c - 0.25) / 0.05) ** 2) * smooth(0.3, 0.75, noise(a * 0.22, a * 0 + 1.0, 12))
    out = mix(out, (255, 255, 255), 0.75 * sky)
    shade = np.exp(-((c - 0.38) / 0.04) ** 2) * 0.35
    out = mix(out, (118, 146, 186), shade * (1 - deep))
    for where, wide in ((6.5, 0.3), (7.3, 0.1), (17.0, 0.42), (18.1, 0.12), (30.0, 0.34), (30.9, 0.1)):
        gleam = np.exp(-(((a + c * 2.6) - where) / wide) ** 4) * (1 - smooth(0.75, 0.98, c))
        out = mix(out, (255, 255, 255), 0.72 * gleam * (1 - 0.55 * deep))
    edge = 1 - smooth(0.035, 0.075, c)
    out = mix(out, (255, 255, 255), edge)
    return out


def lacquer(a, c):
    """The black behind the steel: {c} 1 at the steel to 2 at the back."""
    out = mix((13, 9, 24), (30, 22, 52), smooth(1.05, 1.75, c))
    out += ((noise(a * 0.5, c * 14.0, 21) - 0.5) * 12.0)[..., None] * np.array([0.8, 0.7, 1.3])
    near = np.exp(-((c - 1.10) / 0.035) ** 2)
    out = mix(out, (88, 110, 158), 0.55 * near)
    wave = 1.80 + 0.03 * np.sin(a * 0.7)
    sheen = np.exp(-((c - wave) / 0.075) ** 2) * (0.55 + 0.45 * noise(a * 0.3, a * 0 + 7.0, 4))
    out = mix(out, (92, 72, 150), 0.75 * sheen)
    thin = np.exp(-((c - wave - 0.035) / 0.014) ** 2) * smooth(0.35, 0.7, noise(a * 0.28, a * 0 + 9.0, 14))
    out = mix(out, (186, 166, 236), 0.8 * thin)
    out = mix(out, (6, 4, 12), smooth(1.955, 1.975, c))
    return out


def star(out, x, y, size, ink):
    """A four-pointed gleam."""
    h, w = out.shape[:2]
    cx, cy = (v * OVER for v in at((x, y)))
    r = size * DOTS * OVER
    x0, x1, y0, y1 = int(cx - r), int(cx + r) + 1, int(cy - r), int(cy + r) + 1
    gx, gy = np.meshgrid(np.arange(x0, x1) + 0.5, np.arange(y0, y1) + 0.5)
    dx, dy = np.abs(gx - cx) / r * 1.35, np.abs(gy - cy) / r
    m = np.sqrt(dx) + np.sqrt(dy) < 1.0
    out[y0:y1, x0:x1][m] = ink


def paint():
    """The blade's painting with the fangs' swatch beside it (RGBA)."""
    h, w = TALL * OVER, WIDE * OVER
    out = np.zeros((h, w, 3))
    out[:] = (18, 13, 32)
    for shape in (JAW, SKULL):
        lines = rows(shape)
        a, c = field(lines, (h, w))
        with np.errstate(invalid="ignore"):
            hard, soft = c < 1.0, c >= 1.0
        units = 4.0
        if hard.any():
            out[hard] = steel(a[hard][None], c[hard][None], units)[0]
            ink = smooth(0.955, 0.965, c[hard])
            out[hard] = mix(out[hard], (8, 6, 16), ink)
        out[soft] = lacquer(a[soft][None], c[soft][None])[0]
    # the spikes: lacquer that lightens to the point
    for a, b, bend, point in SPIKES:
        a, b, bend, point = (np.array(v) for v in (a, b, bend, point))
        half = (a - b) / 2
        poly = [a, bend + half * 0.42, point, bend - half * 0.42, b]
        xy = np.array([at(p) for p in poly]) * OVER
        x0, y0 = np.floor(xy.min(axis=0)).astype(int) - 3
        x1, y1 = np.ceil(xy.max(axis=0)).astype(int) + 3
        gx, gy = np.meshgrid(np.arange(x0, x1) + 0.5, np.arange(y0, y1) + 0.5)
        px, py = gx / OVER / DOTS + LEFT, TOP - gy / OVER / DOTS
        root = (a + b) / 2
        axis = point - root
        u = ((px - root[0]) * axis[0] + (py - root[1]) * axis[1]) / (axis @ axis)
        v = ((px - root[0]) * -axis[1] + (py - root[1]) * axis[0]) / np.linalg.norm(axis)
        m = u > 0.02
        m &= px > min(a[0], b[0]) - 0.3
        ridge = np.exp(-(v / 0.16) ** 2)
        tone = mix((18, 13, 32), (112, 96, 168), smooth(0.35, 1.0, u))
        tone = mix(tone, (206, 190, 250), 0.6 * ridge * smooth(0.1, 0.8, u))
        out[y0:y1, x0:x1][m] = tone[m]
    star(out, -9.35, 31.3, 0.95, (255, 255, 255))
    star(out, -8.55, 30.15, 0.42, (214, 200, 255))
    out = np.clip(out, 0, 255).reshape(TALL, OVER, WIDE, OVER, 3).mean(axis=(1, 3))
    sheet = np.zeros((TALL, WIDE + 2 + FANG[0] + 2, 4), np.uint8)
    sheet[:, :WIDE, :3] = np.round(out)
    sheet[..., 3] = 255
    # the fangs: ivory from a dark root to a white point, lit down one side of each of its faces
    gx, gy = np.meshgrid((np.arange(FANG[0]) + 0.5) / FANG[0], (np.arange(FANG[1]) + 0.5) / FANG[1])
    face = (gx * 3) % 1.0
    ivory = mix((168, 156, 176), (250, 248, 244), smooth(0.02, 0.45, gy))
    ivory = mix(ivory, (70, 40, 66), 1 - smooth(0.03, 0.16, gy))
    ivory = mix(ivory, (255, 255, 255), 0.7 * np.exp(-((face - 0.35) / 0.14) ** 2) * smooth(0.1, 0.3, gy))
    ivory = mix(ivory, (176, 168, 196), 0.55 * smooth(0.72, 1.0, face) * (1 - 0.6 * gy))
    ivory += ((noise(gx * 20, gy * 3, 3) - 0.5) * 8)[..., None]
    sheet[2:2 + FANG[1], WIDE + 2:WIDE + 2 + FANG[0], :3] = np.round(np.clip(ivory, 0, 255))
    sheet[FANG[1] + 10:FANG[1] + 34, WIDE + 2:, :3] = (52, 18, 44)
    sheet[FANG[1] + 40:FANG[1] + 64, WIDE + 2:, :3] = (40, 31, 66)
    return Image.fromarray(sheet, "RGBA")


if __name__ == "__main__":
    paint().save(sys.argv[1])
    print(len(pieces()), "faces,", os.path.getsize(sys.argv[1]), "bytes")
