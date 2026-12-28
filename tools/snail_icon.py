#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The icon of the Golden Den Den Mushi (buster/GoldenDenDenItem): a snail of polished gold with a red button on its shell, modelled as distances
(a body, a shell wound as a ribbed spiral, two eyes on stalks), looked at along rays, lit as gold and brought down to the picture's 64 pixels.

    python3 tools/snail_icon.py [LARGE.png]
"""
import os
import sys

import numpy as np
from PIL import Image

SIZE = 64
BIG = 496
ROOT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "src/main/resources/assets/hexhaki/textures/item")
OUT = os.path.join(ROOT, "golden_den_den_mushi.png")
GOLD, LID, WHITE, BLACK, RED, PLATE = range(6)
SHELL = np.array([-0.30, 1.02, 0.0])


def capsule(p, a, b, ra, rb):
    a, b = np.array(a, float), np.array(b, float)
    d = b - a
    k = np.clip(((p - a) @ d) / (d @ d), 0, 1)
    return np.linalg.norm(p - a - k[..., None] * d, axis=-1) - (ra + (rb - ra) * k)


def ball(p, c, r):
    return np.linalg.norm(p - np.array(c, float), axis=-1) - r


def blend(a, b, k):
    h = np.clip(0.5 + 0.5 * (b - a) / k, 0, 1)
    return b + (a - b) * h - k * h * (1 - h)


def shell(p):
    """A tube wound inward, each turn {pitch} of the one before it, ribbed across."""
    q = p - SHELL
    r = np.maximum(np.hypot(q[..., 0], q[..., 1]), 1e-4)
    a = np.arctan2(q[..., 1], q[..., 0])
    b = np.log(0.50) / (2 * np.pi)
    best = np.full(r.shape, 9.0)
    for n in range(-1, 5):
        turn = a + 2 * np.pi * n
        turn = np.where(turn < -1.35, np.nan, turn)
        run = 0.86 * np.exp(b * turn)
        tube = 0.37 * run * (1 + 0.055 * np.sin(turn * 11.0))
        lift = 0.10 * (0.86 - run)
        d = np.hypot(r - run, np.abs(q[..., 2]) - lift * 1.4) - tube
        best = np.fmin(best, d)
    return np.maximum(best * 0.8, 0.16 - p[..., 1])


def body(p):
    d = capsule(p, (-0.60, 0.12, 0), (1.00, 0.20, 0), 0.18, 0.30)
    d = blend(d, capsule(p, (0.85, 0.22, 0), (1.22, 0.98, 0), 0.30, 0.25), 0.22)
    d = blend(d, ball(p, (1.30, 1.08, 0), 0.34), 0.18)
    d = blend(d, ball(p, (1.56, 0.94, 0), 0.20), 0.12)  # its muzzle
    d = np.maximum(d, -(np.abs(p[..., 1] - 0.93 - 0.35 * (p[..., 0] - 1.56) ** 2) - 0.022 + 9 * np.maximum(0, 1.58 - p[..., 0]) + 9 * np.maximum(0, np.abs(p[..., 2]) - 0.17)))
    # the foot it goes on: broad and soft, drawn out to a tail that curls up
    low = p * np.array([1.0, 1.5, 0.80])
    skirt = capsule(low, (-0.95, 0.10, 0), (0.98, 0.10, 0), 0.24, 0.32)
    tail = capsule(low, (-1.50, 0.30, 0), (-0.95, 0.10, 0), 0.07, 0.24)
    return np.maximum(blend(blend(d, skirt, 0.10), tail, 0.12) * 0.75, -0.06 - p[..., 1])


EYES = [((1.20, 1.36, 0.17), (1.10, 1.92, 0.30)), ((1.36, 1.36, -0.15), (1.46, 1.94, -0.26))]
BUTTON = np.array([-0.30, 2.13, 0.0])


def field(p):
    """The nearest thing's distance, and which it is."""
    parts = []
    gold = np.minimum(body(p), shell(p))
    for foot, top in EYES:
        gold = blend(gold, capsule(p, foot, top, 0.085, 0.07), 0.05)
    gold = np.minimum(gold, ball(p, SHELL + np.array([0, 0, 0.0]), 0.14))
    parts.append((gold, GOLD))
    look = np.array([0.55, -0.10, 0.83])
    look = look / np.linalg.norm(look)
    for _, top in EYES:
        c = np.array(top) + np.array([0, 0.10, 0])
        eye = ball(p, c, 0.250)
        side = (p - c) @ look
        parts.append((eye, WHITE))
        parts.append((np.maximum(ball(p, c, 0.259), 0.206 - side), BLACK))
        lid = np.maximum(ball(p, c, 0.286), 0.075 - (p - c) @ np.array([0.30, 0.86, 0.10]))
        parts.append((lid, LID))
    q = p - BUTTON
    rim = np.maximum(np.hypot(q[..., 0], q[..., 2]) - 0.40, np.abs(q[..., 1] + 0.04) - 0.06) - 0.035
    parts.append((rim, PLATE))
    dome = (np.linalg.norm(q * np.array([1.0, 0.92, 1.0]), axis=-1) - 0.335) * 0.8
    dome = np.maximum(dome, -0.02 - q[..., 1])
    parts.append((dome, RED))
    d = np.stack([x for x, _ in parts])
    which = d.argmin(axis=0)
    return d.min(axis=0), np.array([m for _, m in parts])[which]


def render():
    yaw, pitch = np.radians(-24), np.radians(13)
    ahead = np.array([np.sin(yaw) * np.cos(pitch), -np.sin(pitch), -np.cos(yaw) * np.cos(pitch)])
    right = np.cross(ahead, [0, 1, 0])
    right /= np.linalg.norm(right)
    up = np.cross(right, ahead)
    middle = np.array([0.06, 1.17, 0.0])
    s = (np.arange(BIG) + 0.5) / BIG * 2 - 1
    x, y = np.meshgrid(s * 1.63, -s * 1.63)
    p = middle - ahead * 5 + x[..., None] * right + y[..., None] * up
    gone = np.zeros(x.shape, bool)
    far = np.zeros(x.shape)
    for _ in range(110):
        d, _m = field(p + far[..., None] * ahead)
        d = np.where(gone, 0, d)
        far += d * 0.85
        gone |= far > 10
    hit = p + far[..., None] * ahead
    d, what = field(hit)
    solid = ~gone & (d < 0.012)
    e = 0.004
    n = np.stack([field(hit + np.array(v) * e)[0] - field(hit - np.array(v) * e)[0] for v in ((1, 0, 0), (0, 1, 0), (0, 0, 1))], axis=-1)
    n /= np.maximum(1e-9, np.linalg.norm(n, axis=-1))[..., None]
    sun = right * -0.52 + up * 0.72 - ahead * 0.46
    sun /= np.linalg.norm(sun)
    back = ahead - 2 * (n @ ahead)[..., None] * n
    lit = np.clip(n @ sun, 0, 1)
    shut = np.ones(x.shape)  # how closed in it is
    for k in (0.06, 0.14, 0.26):
        shut -= (k - np.clip(field(hit + n * k)[0], 0, k)) * (0.9 / k) * 0.33
    shut = np.clip(shut, 0, 1)
    shade = np.zeros(x.shape + (3,))
    # polished gold: a dark brown floor and a pale sky seen in it, one hard light
    sky = np.clip(back @ up * 0.62 + 0.42 + 0.18 * (back @ right) * -1, 0, 1)
    ramp = np.array([[58, 22, 8], [112, 50, 10], [176, 94, 16], [226, 148, 28], [250, 196, 62], [255, 232, 140], [255, 250, 214]], float)
    tone = np.clip((0.12 + 0.50 * sky + 0.40 * lit) * (0.35 + 0.65 * shut), 0, 1) * 6
    lo = np.clip(tone.astype(int), 0, 5)
    gold = ramp[lo] + (ramp[lo + 1] - ramp[lo]) * (tone - lo)[..., None]
    shine = np.clip(back @ sun, 0, 1) ** 34
    gold += shine[..., None] * np.array([255, 246, 214]) * 0.9
    for kind, colour in ((WHITE, (244, 240, 228)), (BLACK, (22, 14, 16)), (RED, (214, 26, 30))):
        flat = np.array(colour, float) * (0.42 + 0.72 * lit * shut + 0.12 * sky)[..., None] + shine[..., None] * 230
        shade = np.where((what == kind)[..., None], flat, shade)
    shade = np.where(((what == GOLD) | (what == LID) | (what == PLATE))[..., None], gold * np.where(what == PLATE, 0.86, 1.0)[..., None], shade)
    out = np.zeros((BIG, BIG, 4), np.uint8)
    out[..., :3] = np.clip(shade, 0, 255)
    out[..., 3] = solid * 255
    return out


def small(big):
    """Each pixel the mean of the commonest shade in its square, so its edges stay hard; a dark line round it all."""
    inner = SIZE - 2
    k = BIG // inner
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
    out[near & ~solid] = (38, 12, 10, 255)
    return Image.fromarray(out)


def main():
    big = render()
    if len(sys.argv) > 1:
        Image.fromarray(big).save(sys.argv[1])
    small(big).save(OUT, optimize=True)


if __name__ == "__main__":
    main()
