#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The icons of the sea's few finds (treasure/FoundItem), 64x64: the Golden Den Den Mushi, the Seastone Cuffs, the Impact Dial, the Vivre Card and the
Eternal Pose. Each is modelled as distances (a function of a point in space that says how far its nearest surface is and what it is made of), looked
at along rays, lit by one light and a sky, and brought down to the picture's pixels with hard edges and a dark line round it. The two that point
somewhere have sixteen pictures, one to a bearing, as a compass has.

    python3 tools/find_icons.py [NAME...] [--large OUT/]     (a bearing's number runs clockwise from straight ahead, as a compass's angle does)
"""
import json
import os
import sys

import numpy as np
from PIL import Image

SIZE = 64
ROOT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "src/main/resources/assets/hexhaki/textures/item")


# ---------------------------------------------------------------------------------------------------------------- shapes

def capsule(p, a, b, ra, rb):
    a, b = np.array(a, float), np.array(b, float)
    d = b - a
    k = np.clip(((p - a) @ d) / (d @ d), 0, 1)
    return np.linalg.norm(p - a - k[..., None] * d, axis=-1) - (ra + (rb - ra) * k)


def ball(p, c, r):
    return np.linalg.norm(p - np.array(c, float), axis=-1) - r


def box(p, c, half, r):
    q = np.abs(p - np.array(c, float)) - (np.array(half, float) - r)
    return np.linalg.norm(np.maximum(q, 0), axis=-1) + np.minimum(q.max(axis=-1), 0) - r


def disc(p, c, r, half, edge):
    """Round about the upright axis: {r} across, {half} high either way, its edge rounded."""
    q = p - np.array(c, float)
    a = np.hypot(q[..., 0], q[..., 2]) - (r - edge)
    b = np.abs(q[..., 1]) - (half - edge)
    return np.hypot(np.maximum(a, 0), np.maximum(b, 0)) + np.minimum(np.maximum(a, b), 0) - edge


def ring(p, c, r, thick):
    q = p - np.array(c, float)
    return np.hypot(np.hypot(q[..., 0], q[..., 2]) - r, q[..., 1]) - thick


def blend(a, b, k):
    h = np.clip(0.5 + 0.5 * (b - a) / k, 0, 1)
    return b + (a - b) * h - k * h * (1 - h)


def turned(p, axis, angle):
    c, s = np.cos(angle), np.sin(angle)
    x, y, z = p[..., 0], p[..., 1], p[..., 2]
    if axis == "x":
        return np.stack([x, c * y + s * z, c * z - s * y], axis=-1)
    if axis == "y":
        return np.stack([c * x - s * z, y, c * z + s * x], axis=-1)
    return np.stack([c * x + s * y, c * y - s * x, z], axis=-1)


def rough(p, scale, seed=0.0):
    """Soft unevenness, -1 to 1."""
    x, y, z = p[..., 0] * scale + seed, p[..., 1] * scale + seed * 1.7, p[..., 2] * scale - seed
    return (np.sin(x * 1.7 + np.sin(y * 1.3)) + np.sin(y * 2.1 + np.sin(z * 1.9)) + np.sin(z * 1.6 + np.sin(x * 2.3))) / 3


# ---------------------------------------------------------------------------------------------------------------- what they are made of

GOLD = [(58, 22, 8), (112, 50, 10), (176, 94, 16), (226, 148, 28), (250, 196, 62), (255, 232, 140), (255, 250, 214)]
STONE = [(10, 30, 58), (18, 54, 92), (30, 86, 128), (50, 122, 160), (88, 162, 190), (150, 206, 218), (226, 248, 248)]
IRON = [(20, 20, 26), (40, 42, 50), (66, 70, 80), (98, 104, 114), (138, 146, 154), (190, 198, 202), (244, 248, 250)]
SHELL = [(72, 20, 22), (124, 42, 32), (184, 78, 44), (226, 124, 66), (246, 172, 104), (255, 216, 160), (255, 246, 224)]
CREAM = [(96, 66, 48), (146, 108, 80), (196, 158, 122), (226, 196, 160), (244, 224, 196), (254, 242, 224), (255, 254, 248)]
WOOD = [(38, 18, 10), (70, 34, 16), (108, 56, 24), (146, 82, 36), (182, 112, 54), (214, 150, 84), (246, 204, 140)]
PAPER = [(120, 100, 82), (164, 144, 120), (204, 188, 162), (230, 218, 196), (244, 236, 220), (252, 248, 238), (255, 255, 252)]

# name: (its shades if it is polished, or its colour), how it shines, how hard
MADE = {
    "gold": (GOLD, 0.9, 34), "lid": (GOLD, 0.9, 34), "plate": (GOLD, 0.7, 30), "stone": (STONE, 0.35, 14), "iron": (IRON, 0.8, 30), "shell": (SHELL, 0.6, 24),
    "cream": (CREAM, 0.5, 20), "wood": (WOOD, 0.35, 12), "paper": (PAPER, 0.0, 8),
    "white": ((244, 240, 228), 0.9, 34), "black": ((22, 14, 16), 0.9, 34), "red": ((214, 26, 30), 0.9, 34), "glow": ((90, 236, 255), 0.0, 1), "ink": ((60, 40, 34), 0.0, 1),
    "ember": ((255, 150, 40), 0.0, 1), "char": ((44, 30, 26), 0.0, 1),
}
BRIGHT = ("glow", "ember")


def render(field, middle, half, yaw, pitch, big, glass=None):
    """{field}(p) -> [(distance, material)]: seen from {yaw}, {pitch} (degrees), {half} the width of the picture. {glass}: a ball (centre, radius) of it."""
    yaw, pitch = np.radians(yaw), np.radians(pitch)
    ahead = np.array([np.sin(yaw) * np.cos(pitch), -np.sin(pitch), -np.cos(yaw) * np.cos(pitch)])
    right = np.cross(ahead, [0, 1, 0])
    right /= np.linalg.norm(right)
    up = np.cross(right, ahead)
    s = (np.arange(big) + 0.5) / big * 2 - 1
    x, y = np.meshgrid(s * half, -s * half)
    start = np.array(middle, float) - ahead * 6 + x[..., None] * right + y[..., None] * up
    names = [n for _, n in field(start[:1, :1])]

    def near(p):
        d = np.stack([a for a, _ in field(p)])
        return d.min(axis=0), d.argmin(axis=0)

    pts = start.reshape(-1, 3)
    far = np.zeros(len(pts))
    live = np.arange(len(pts))
    hit = np.zeros(len(pts), bool)
    for _ in range(140):
        d, _which = near(pts[live] + far[live, None] * ahead)
        far[live] += d * 0.85
        done = d < 0.0025
        hit[live[done]] = True
        live = live[~done & (far[live] < 12)]
        if len(live) == 0:
            break
    d, _which = near(pts[live] + far[live, None] * ahead)
    hit[live[d < 0.012]] = True
    out = np.zeros((len(pts), 4))
    q = pts[hit] + far[hit, None] * ahead
    _d, which = near(q)
    e = 0.004
    n = np.stack([near(q + np.array(v) * e)[0] - near(q - np.array(v) * e)[0] for v in ((1, 0, 0), (0, 1, 0), (0, 0, 1))], axis=-1)
    n /= np.maximum(1e-9, np.linalg.norm(n, axis=-1))[..., None]
    sun = right * -0.52 + up * 0.72 - ahead * 0.46
    sun /= np.linalg.norm(sun)
    back = ahead - 2 * (n @ ahead)[..., None] * n
    lit = np.clip(n @ sun, 0, 1)
    shut = np.ones(len(q))  # how closed in it is
    for k in (0.06, 0.14, 0.26):
        shut -= (k - np.clip(near(q + n * k)[0], 0, k)) * (0.9 / k) * 0.33
    shut = np.clip(shut, 0, 1)
    sky = np.clip(back @ up * 0.62 + 0.42 - 0.18 * (back @ right), 0, 1)
    colour = np.zeros((len(q), 3))
    for i, name in enumerate(names):
        of = which == i
        if not of.any():
            continue
        shades, shine, hard = MADE[name]
        if isinstance(shades, list):
            ramp = np.array(shades, float)
            matt = name in ("paper", "wood", "stone")
            tone = np.clip((0.12 + (0.22 if matt else 0.50) * sky[of] + (0.66 if matt else 0.40) * lit[of]) * (0.35 + 0.65 * shut[of]), 0, 1) * 6
            lo = np.clip(tone.astype(int), 0, 5)
            c = ramp[lo] + (ramp[lo + 1] - ramp[lo]) * (tone - lo)[..., None]
        elif name in BRIGHT:
            c = np.array(shades, float) * np.ones((of.sum(), 1))
        else:
            c = np.array(shades, float) * (0.42 + 0.72 * lit[of] * shut[of] + 0.12 * sky[of])[..., None]
        glint = np.clip(back[of] @ sun, 0, 1) ** hard
        colour[of] = c + glint[..., None] * np.array([255, 246, 214]) * shine
    out[hit, :3] = np.clip(colour, 0, 255)
    out[hit, 3] = 255
    if glass is not None:
        c, r = np.array(glass[0], float), glass[1]
        to = pts - c
        b = to @ ahead
        k = b * b - (to * to).sum(axis=1) + r * r
        on = (k > 0) & (~hit | (far > -b - np.sqrt(np.maximum(k, 0))))
        m = (to[on] + (-b[on] - np.sqrt(k[on]))[:, None] * ahead) / r
        rim = 1 - np.clip(-(m @ ahead), 0, 1)
        shine = np.clip((ahead - 2 * (m @ ahead)[:, None] * m) @ sun, 0, 1) ** 40
        veil = np.clip(0.10 + 0.62 * rim ** 2.4 + shine, 0, 1)
        tint = np.array([196, 232, 240]) * (0.72 + 0.28 * (1 - rim))[:, None] + shine[:, None] * 90
        under = np.where(out[on, 3:] > 0, out[on, :3], np.array([126, 176, 196]))
        out[on, :3] = np.clip(under * (1 - veil[:, None]) + np.clip(tint, 0, 255) * veil[:, None], 0, 255)
        out[on, 3] = 255
    return out.reshape(big, big, 4).astype(np.uint8)


def small(big, line):
    """Each pixel the mean of the commonest shade in its square, so its edges stay hard; a dark line round it all."""
    inner = SIZE - 2
    k = big.shape[0] // inner
    out = np.zeros((SIZE, SIZE, 4), np.uint8)
    for y in range(inner):
        for x in range(inner):
            block = big[y * k:y * k + k, x * k:x * k + k].reshape(-1, 4).astype(float)
            solid = block[block[:, 3] > 128]
            if len(solid) >= k * k * 0.45:
                bands = (solid[:, :3] @ (0.3, 0.6, 0.1) // 36).astype(int)
                out[y + 1, x + 1, :3] = solid[bands == np.bincount(bands).argmax()][:, :3].mean(axis=0)
                out[y + 1, x + 1, 3] = 255
    solid = out[..., 3] > 0
    near = np.zeros_like(solid)
    near[1:] |= solid[:-1]
    near[:-1] |= solid[1:]
    near[:, 1:] |= solid[:, :-1]
    near[:, :-1] |= solid[:, 1:]
    out[near & ~solid] = line + (255,)
    return Image.fromarray(out)


# ---------------------------------------------------------------------------------------------------------------- the snail

COIL = np.array([-0.30, 1.02, 0.0])
EYES = [((1.20, 1.36, 0.17), (1.10, 1.92, 0.30)), ((1.36, 1.36, -0.15), (1.46, 1.94, -0.26))]
BUTTON = np.array([-0.30, 2.13, 0.0])


def coil(p, ribs=0.055):
    """A tube wound inward, each turn half the one before it, ribbed across."""
    r = np.maximum(np.hypot(p[..., 0], p[..., 1]), 1e-4)
    a = np.arctan2(p[..., 1], p[..., 0])
    b = np.log(0.50) / (2 * np.pi)
    best = np.full(r.shape, 9.0)
    for n in range(-1, 5):
        turn = a + 2 * np.pi * n
        turn = np.where(turn < -1.35, np.nan, turn)
        run = 0.86 * np.exp(b * turn)
        tube = 0.37 * run * (1 + ribs * np.sin(turn * 11.0))
        lift = 0.10 * (0.86 - run)
        best = np.fmin(best, np.hypot(r - run, np.abs(p[..., 2]) - lift * 1.4) - tube)
    return best * 0.8


def snail(p):
    d = capsule(p, (-0.60, 0.12, 0), (1.00, 0.20, 0), 0.18, 0.30)
    d = blend(d, capsule(p, (0.85, 0.22, 0), (1.22, 0.98, 0), 0.30, 0.25), 0.22)
    d = blend(d, ball(p, (1.30, 1.08, 0), 0.34), 0.18)
    d = blend(d, ball(p, (1.56, 0.94, 0), 0.20), 0.12)  # its muzzle
    d = np.maximum(d, -(np.abs(p[..., 1] - 0.93 - 0.35 * (p[..., 0] - 1.56) ** 2) - 0.022 + 9 * np.maximum(0, 1.58 - p[..., 0]) + 9 * np.maximum(0, np.abs(p[..., 2]) - 0.17)))
    # the foot it goes on: broad and soft, drawn out to a tail that curls up
    low = p * np.array([1.0, 1.5, 0.80])
    foot = blend(blend(d, capsule(low, (-0.95, 0.10, 0), (0.98, 0.10, 0), 0.24, 0.32), 0.10), capsule(low, (-1.50, 0.30, 0), (-0.95, 0.10, 0), 0.07, 0.24), 0.12)
    gold = np.minimum(np.maximum(foot * 0.75, -0.06 - p[..., 1]), np.maximum(coil(p - COIL), 0.16 - p[..., 1]))
    for a, b in EYES:
        gold = blend(gold, capsule(p, a, b, 0.085, 0.07), 0.05)
    out = [(np.minimum(gold, ball(p, COIL, 0.14)), "gold")]
    look = np.array([0.55, -0.10, 0.83]) / np.linalg.norm([0.55, -0.10, 0.83])
    for _a, b in EYES:
        c = np.array(b) + np.array([0, 0.10, 0])
        out.append((ball(p, c, 0.250), "white"))
        out.append((np.maximum(ball(p, c, 0.259), 0.206 - (p - c) @ look), "black"))
        out.append((np.maximum(ball(p, c, 0.286), 0.075 - (p - c) @ np.array([0.30, 0.86, 0.10])), "lid"))
    q = p - BUTTON
    out.append((np.maximum(np.hypot(q[..., 0], q[..., 2]) - 0.40, np.abs(q[..., 1] + 0.04) - 0.06) - 0.035, "plate"))
    out.append((np.maximum((np.linalg.norm(q * np.array([1.0, 0.92, 1.0]), axis=-1) - 0.335) * 0.8, -0.02 - q[..., 1]), "red"))
    return out


# ---------------------------------------------------------------------------------------------------------------- the cuffs

def link(p, c, long, wide, thick, flat):
    """One link of a chain along x, lying ({flat}) or standing."""
    q = p - np.array(c, float)
    if not flat:
        q = q[..., [0, 2, 1]]
    x = np.maximum(np.abs(q[..., 0]) - long, 0)
    return np.hypot(np.hypot(x, q[..., 2]) - wide, q[..., 1]) - thick


def cuffs(p):
    out = []
    iron = np.full(p.shape[:-1], 9.0)
    stone = np.full(p.shape[:-1], 9.0)
    ends = []
    for side, tip, lean, at in ((-1, 0.62, 0.34, (-0.95, 0.50, 0.0)), (1, 0.70, -0.30, (0.95, -0.50, 0.25))):
        q = turned(turned(p - np.array(at), "z", lean), "x", tip)
        r = np.hypot(q[..., 0], q[..., 2])
        a = np.arctan2(q[..., 2], q[..., 0])
        # hewn, not cast: a broad band of the sea's own stone in eight faces, worn at its edges
        face = 0.70 / np.cos((a + np.pi / 8) % (np.pi / 4) - np.pi / 8)
        band = np.hypot(np.maximum(np.maximum(r - face, 0.50 - r), 0), np.maximum(np.abs(q[..., 1]) - 0.26, 0)) - 0.06
        stone = np.minimum(stone, band + 0.022 * rough(q, 7.0, side))
        # one iron hoop round its middle, with rivets, and the lock on it
        iron = np.minimum(iron, np.hypot(np.maximum(np.abs(r - 0.77) - 0.03, 0), np.maximum(np.abs(q[..., 1]) - 0.07, 0)) - 0.035)
        for i in range(8):
            t = i * np.pi / 4 + np.pi / 8
            iron = np.minimum(iron, ball(q, (0.83 * np.cos(t), 0.0, 0.83 * np.sin(t)), 0.055))
        iron = np.minimum(iron, box(q, (0.0, 0.0, 0.86), (0.17, 0.19, 0.10), 0.04))
        out.append((np.minimum(ball(q, (0.0, 0.05, 0.965), 0.05), box(q, (0.0, -0.05, 0.965), (0.028, 0.09, 0.03), 0.01)), "black"))
        eye = turned(turned(np.array([[-side * 0.86, 0.0, 0.10]]), "x", -tip), "z", -lean)[0] + np.array(at)
        iron = np.minimum(iron, ball(p, eye, 0.12))
        ends.append(eye)
    # the chain between them, link through link, hanging a little
    m, n = ends[0], ends[1]
    d = (n - m) / np.linalg.norm(n - m)
    side = np.cross(d, [0, 0, 1.0])
    side /= np.linalg.norm(side)
    third = np.cross(d, side)
    local = np.stack([(p - m) @ d, (p - m) @ side, (p - m) @ third], axis=-1)
    long = np.linalg.norm(n - m)
    k = max(3, int(round(long / 0.21)))
    for i in range(k):
        x = long * (i + 0.5) / k
        iron = np.minimum(iron, link(local, (x, 0.0, 0.0), 0.07, 0.095, 0.040, i % 2 == 0))
    out.append((stone * 0.8, "stone"))
    out.append((iron * 0.9, "iron"))
    return out


# ---------------------------------------------------------------------------------------------------------------- the dial

def dial(p):
    """A sky island's shell: a broad low whorl, cream along its ribs, a button at its crown and a mouth that glows."""
    q = turned(p, "x", 0.0)
    r = np.maximum(np.hypot(q[..., 0], q[..., 2]), 1e-4)
    a = np.arctan2(q[..., 2], q[..., 0])
    b = np.log(0.56) / (2 * np.pi)
    best = np.full(r.shape, 9.0)
    ribs = np.full(r.shape, 9.0)
    for n in range(-1, 4):
        turn = a + 2 * np.pi * n
        turn = np.where(turn < -0.2, np.nan, turn)
        run = 0.98 * np.exp(b * turn)
        rise = 0.62 * (0.98 - run)
        tube = 0.44 * run + 0.02
        d = np.hypot(r - run, (q[..., 1] - rise) * 1.05) - tube
        best = np.fmin(best, d + 0.014 * np.cos(turn * 16.0))
        ribs = np.fmin(ribs, np.maximum(d - 0.028, (0.62 - np.cos(turn * 8.0)) * 0.16 * run))
    # its mouth, where the last turn ends
    m = q - np.array([0.98 * np.cos(-0.2) + 0.02, 0.0, 0.98 * np.sin(-0.2) - 0.03])
    lip = np.hypot(np.hypot(m[..., 0], m[..., 1]) - 0.44, m[..., 2] * 0.9) - 0.085
    glow = np.maximum(np.hypot(m[..., 0], m[..., 1]) - 0.40, np.abs(m[..., 2]) - 0.05)
    crown = disc(q, (0.0, 0.80, 0.0), 0.20, 0.07, 0.03)
    return [(best * 0.7, "shell"), (ribs * 0.6, "cream"), (lip * 0.9, "cream"), (glow, "glow"), (crown, "gold")]


# ---------------------------------------------------------------------------------------------------------------- the card

def card(way, burning, blank=False):
    """({blank}: nobody's yet, no arrow on it.) A square scrap of white paper lying flat, one corner foremost: that corner lifts and curls toward {way} (radians, 0 up the picture), as if it crawled there."""
    def field(p):
        q = turned(p, "y", way)
        x, z = q[..., 0], q[..., 2]
        u, v = (x + z) * 0.7071, (x - z) * 0.7071
        # torn on two sides, cut on the other two
        torn = 0.022 * np.sin(v * 17.0) + 0.016 * np.sin(v * 31.0 + 2.0)
        also = 0.022 * np.sin(u * 15.0 + 1.0) + 0.016 * np.sin(u * 29.0)
        body = np.maximum(np.maximum(u - 0.70 + torn, -u - 0.70), np.maximum(-v - 0.70 + also, v - 0.70))
        fore = np.maximum(0, -z - 0.30)
        lift = 1.05 * fore ** 1.8 + 0.05 * np.maximum(0, z - 0.45)
        sheet = np.maximum(body, np.abs(q[..., 1] - lift) - 0.024) * 0.55
        out = [(sheet, "paper")]
        # the arrow of its maker's hand
        mark = np.maximum(np.abs(x) - 0.035, np.abs(z - 0.16) - 0.36)
        head = np.maximum(np.abs(np.abs(x) - (z + 0.24) * 0.8) - 0.045, np.maximum(-z - 0.26, z - 0.06))
        if not blank:
            out.append((np.maximum(np.minimum(mark, head), np.abs(q[..., 1] - lift - 0.018) - 0.014) * 0.55, "ink"))
        if burning:
            eaten = body + 0.05 * rough(q, 9.0, 3.0)
            away = -eaten - 0.10
            out[0] = (np.maximum(sheet, (eaten + 0.20) * 0.6), "paper")
            out.append((np.maximum(np.maximum(sheet, away * 0.6), (eaten + 0.03) * 0.6) - 0.004, "ember"))
            out.append((np.maximum(np.maximum(sheet, (-eaten - 0.20) * 0.6), (eaten + 0.10) * 0.6) - 0.002, "char"))
        return out
    return field


# ---------------------------------------------------------------------------------------------------------------- the pose

BULB = ((0.0, 0.0, 0.0), 0.74)


def pose(way):
    """A ball of glass between two boards on four turned posts, a plate with a name under it, and in it the needle that never lets go of its island."""
    def field(p):
        wood = np.minimum(disc(p, (0, -0.98, 0), 0.98, 0.11, 0.05), disc(p, (0, 0.98, 0), 0.98, 0.11, 0.05))
        wood = np.minimum(wood, np.minimum(disc(p, (0, -1.13, 0), 0.76, 0.08, 0.04), disc(p, (0, 1.13, 0), 0.76, 0.08, 0.04)))
        gold = np.minimum(ring(p, (0, -0.98, 0), 0.97, 0.05), ring(p, (0, 0.98, 0), 0.97, 0.05))
        for i in range(4):
            a = np.pi / 4 + i * np.pi / 2
            x, z = 0.83 * np.cos(a), 0.83 * np.sin(a)
            post = np.hypot(p[..., 0] - x, p[..., 2] - z) - (0.062 + 0.026 * np.cos(p[..., 1] * 9.0) * (np.abs(p[..., 1]) < 0.9))
            wood = np.minimum(wood, np.maximum(post, np.abs(p[..., 1]) - 0.96) * 0.85)
            gold = np.minimum(gold, ball(p, (x, 0.0, z), 0.10))
        gold = np.minimum(gold, np.minimum(disc(p, (0, -0.80, 0), 0.24, 0.10, 0.04), disc(p, (0, 0.80, 0), 0.24, 0.10, 0.04)))
        q = turned(p, "y", way)
        x, y, z = q[..., 0], q[..., 1], q[..., 2]
        half = np.maximum(0.0, 0.24 * (1 - np.abs(z) / 0.66))
        needle = np.maximum(np.maximum(np.abs(x) - half, np.abs(y) - 0.07 * (1 - np.abs(z) / 0.75)), np.abs(z) - 0.66) * 0.55
        thread = np.maximum(np.hypot(p[..., 0], p[..., 2]) - 0.018, np.maximum(-p[..., 1], p[..., 1] - 0.72))
        return [(wood, "wood"), (gold, "gold"), (np.maximum(needle, z), "red"), (np.maximum(needle, -z), "white"), (np.minimum(thread, ball(p, (0, 0, 0), 0.075)), "iron")]
    return field


# ---------------------------------------------------------------------------------------------------------------- the pictures

def shining(name, to):
    """The picture {name} again as {to}: its button alight with what is in it."""
    art = np.asarray(Image.open(os.path.join(ROOT, name + ".png")).convert("RGBA")).astype(float)
    yy, xx = np.mgrid[:SIZE, :SIZE]
    from_button = np.hypot((xx - 30.5) / 4.6, (yy - 22.6) / 3.2)
    light = from_button < 1.0
    k = np.clip(1 - (np.hypot(xx - 30.5, (yy - 22.6) * 1.2) - 4.0) / 19.0, 0, 1) ** 1.5
    a = art[..., 3:] / 255
    glow = np.array([150, 246, 255.0])
    over = 0.85 * k[..., None]
    alpha = a + (1 - a) * over * 0.75
    rgb = (art[..., :3] * (1 - over * 0.62) + glow * over * 0.62) * a + glow * (1 - a)
    rgb[light] = 0.35 * rgb[light] + 0.65 * 255
    Image.fromarray(np.clip(np.concatenate([rgb, alpha * 255], axis=-1), 0, 255).astype(np.uint8)).save(os.path.join(ROOT, to + ".png"), optimize=True)


def effect():
    """The Seastone effect's little picture (18x18): one cuff, seen from before, its lock shut."""
    s = ["..................", "......LLLLLL......", "....LLSSSSSSLL....", "...LSSDDDDDDSSD...", "..LSSD......SSD...", "..LSD........SSD..", ".IIII........IIII.", ".IHHI........IGGI.", ".LSSD.......LSSD..",
         ".LSSD.......LSSD..", ".IIII........IIII.", ".IGGI........IHHI.", "..LSSD......LSSD..", "...LSSIIIIIISSD...", "....DDIGKKGIDD....", "......IGKKGI......", "......IIIIII......", ".................."]
    ink = {"L": (150, 206, 232), "S": (88, 146, 180), "D": (50, 92, 122), "I": (86, 98, 112), "G": (176, 188, 200), "H": (212, 220, 228), "K": (26, 32, 40)}
    out = np.zeros((18, 18, 4), np.uint8)
    for y, row in enumerate(s):
        for x, c in enumerate(row[:18]):
            if c in ink:
                out[y, x] = ink[c] + (255,)
    Image.fromarray(out).save(os.path.join(os.path.dirname(ROOT), "mob_effect", "seastone.png"), optimize=True)


def models():
    """The item models: a flat picture each, and for what points or fills which picture stands for which state (client/find/FindModels)."""
    where = os.path.join(os.path.dirname(os.path.dirname(ROOT)), "models", "item")

    def write(name, overrides=(), picture=None):
        data = {"parent": "minecraft:item/generated", "textures": {"layer0": "hexhaki:item/" + (picture or name)}}
        if overrides:
            data["overrides"] = [{"predicate": {"hexhaki:" + k: v for k, v in on.items()}, "model": "hexhaki:item/" + to} for on, to in overrides]
        with open(os.path.join(where, name + ".json"), "w", encoding="utf-8") as handle:
            json.dump(data, handle, indent=2)
            handle.write("\n")

    write("seastone_cuffs")
    write("impact_dial", [({"full": 1}, "impact_dial_full")])
    write("impact_dial_full")
    frames = range(16)
    write("vivre_card", [({"made": 1, "way": i / 16}, "vivre_card_%02d" % i) for i in frames] + [({"made": 1, "burns": 1, "way": i / 16}, "vivre_card_burning_%02d" % i) for i in frames])
    write("eternal_pose", [({"way": i / 16}, "eternal_pose_%02d" % i) for i in frames], "eternal_pose_00")
    for i in frames:
        for name in ("vivre_card_%02d", "vivre_card_burning_%02d", "eternal_pose_%02d"):
            write(name % i)


def one(name, field, middle, half, yaw, pitch, line, glass=None, k=6, large=None):
    big = render(field, middle, half, yaw, pitch, (SIZE - 2) * k, glass)
    if large:
        os.makedirs(large, exist_ok=True)
        Image.fromarray(big).save(os.path.join(large, name + ".png"))
    small(big, line).save(os.path.join(ROOT, name + ".png"), optimize=True)


def main():
    args = sys.argv[1:]
    large = None
    if "--large" in args:
        i = args.index("--large")
        large = args[i + 1]
        del args[i:i + 2]
    def asked(name):
        return not args or name in args
    if asked("golden_den_den_mushi"):
        one("golden_den_den_mushi", snail, (0.06, 1.17, 0.0), 1.63, -24, 13, (38, 12, 10), k=8, large=large)
    if asked("seastone_cuffs"):
        one("seastone_cuffs", cuffs, (0.0, 0.02, 0.0), 1.96, 0, 12, (10, 14, 28), large=large)
    if asked("impact_dial"):
        one("impact_dial", dial, (0.05, 0.20, 0.0), 1.52, 24, 46, (44, 12, 16), large=large)
        shining("impact_dial", "impact_dial_full")
    if asked("vivre_card"):
        one("vivre_card", card(0.0, False, True), (0.0, 0.10, 0.0), 1.16, 0, 58, (52, 40, 34), k=4, large=large)
    if asked("seastone"):
        effect()
    models()
    for i in range(16):
        if asked("vivre_card") or asked("vivre_card_%02d" % i):
            for burning in (False, True):
                one("vivre_card_%s%02d" % ("burning_" if burning else "", i), card(-i * np.pi / 8, burning), (0.0, 0.10, 0.0), 1.16, 0, 58, (52, 40, 34), k=4, large=large)
        if asked("eternal_pose") or asked("eternal_pose_%02d" % i):
            one("eternal_pose_%02d" % i, pose(-i * np.pi / 8), (0.0, 0.0, 0.0), 1.36, 0, 24, (26, 12, 10), BULB, k=4, large=large)


if __name__ == "__main__":
    main()
