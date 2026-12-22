#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Magical Root's inventory icon (64 x 64, beside the Devil Fruits' own icons): a gnarled root, its bark wound in ridges as a Devil
Fruit's skin is in swirls, legs twisting out below, green light in the grooves between, a curled stem and two leaves above. Modelled as
a distance field, lit from the upper left, then brought down to pixels: a small palette and a dark outline. numpy, Pillow.

Usage: python3 tools/root_icon.py src/main/resources/assets/hexhaki/textures/item/magical_root.png [preview.png]
"""
import sys

import numpy as np
from PIL import Image

N = 64
OVER = 5  # samples a pixel, each way
COLOURS = 40
OUTLINE = (28, 14, 20)

BARK_DARK = np.array((44, 16, 28)) / 255
BARK = np.array((150, 78, 42)) / 255
BARK_LIGHT = np.array((250, 196, 108)) / 255
GLOW = np.array((70, 236, 150)) / 255
GLOW_HOT = np.array((214, 255, 206)) / 255
LEAF_DARK = np.array((16, 92, 66)) / 255
LEAF_LIGHT = np.array((120, 232, 122)) / 255

# Each strand: points (x, y, z) and the radius at each, y up, the picture's own units (-1 to 1)
BODY = [((0.02, 0.40, 0.0), 0.20), ((-0.03, 0.22, 0.05), 0.33), ((-0.05, 0.02, 0.05), 0.40), ((0.03, -0.18, 0.02), 0.32),
        ((0.12, -0.34, 0.0), 0.21)]
LEGS = [
    [((0.12, -0.30, 0.02), 0.19), ((0.27, -0.50, 0.08), 0.135), ((0.24, -0.70, 0.10), 0.095), ((0.07, -0.82, 0.10), 0.060),
     ((-0.06, -0.80, 0.10), 0.034), ((-0.09, -0.72, 0.10), 0.018)],
    [((-0.12, -0.24, 0.08), 0.19), ((-0.30, -0.42, 0.12), 0.125), ((-0.46, -0.62, 0.10), 0.080), ((-0.62, -0.72, 0.06), 0.048),
     ((-0.74, -0.66, 0.04), 0.028), ((-0.72, -0.56, 0.04), 0.016)],
    [((0.24, -0.04, 0.05), 0.17), ((0.46, -0.14, 0.06), 0.105), ((0.62, -0.32, 0.04), 0.068), ((0.76, -0.42, 0.02), 0.040),
     ((0.84, -0.32, 0.02), 0.022), ((0.79, -0.25, 0.02), 0.014)],
    [((-0.30, 0.10, 0.0), 0.15), ((-0.52, 0.04, 0.02), 0.085), ((-0.68, -0.10, 0.02), 0.052), ((-0.80, -0.08, 0.02), 0.030),
     ((-0.80, 0.02, 0.02), 0.016)],
]
STEM = [((0.02, 0.48, 0.0), 0.085), ((0.04, 0.62, 0.0), 0.060), ((0.14, 0.76, 0.0), 0.048), ((0.30, 0.85, 0.0), 0.042),
        ((0.46, 0.82, 0.0), 0.038), ((0.52, 0.70, 0.0), 0.034), ((0.43, 0.62, 0.0), 0.030), ((0.35, 0.68, 0.0), 0.026)]


# The swirls on its body: each one's middle (x, y), its size and the way it winds
SWIRLS = [((-0.17, 0.27), 1.05, 1), ((0.16, 0.20), 0.90, -1), ((-0.06, -0.06), 1.25, -1), ((0.27, -0.10), 0.80, 1), ((-0.34, 0.03), 0.80, 1),
          ((0.10, -0.33), 0.95, 1), ((-0.20, -0.32), 0.85, 1), ((0.02, 0.47), 0.70, 1)]


def swirls(q):
    """The ridge's height (-1 to 1) of the swirls wound over the body's front: grooves run between them, deepest where two meet."""
    away = np.stack([np.hypot(q[:, 0] - at[0], q[:, 1] - at[1]) / size for at, size, _ in SWIRLS])
    order = np.argsort(away, axis=0)
    first = order[0]
    cols = np.arange(len(q))
    near, next_ = away[first, cols], away[order[1], cols]
    cx = np.array([at[0] for at, _, _ in SWIRLS])[first]
    cy = np.array([at[1] for at, _, _ in SWIRLS])[first]
    way = np.array([w for _, _, w in SWIRLS])[first]
    turn = np.arctan2(q[:, 1] - cy, (q[:, 0] - cx) * way)
    wound = np.sin(turn + near * 2 * np.pi / 0.118)
    wound = np.where(near < 0.03, 1.0, wound)
    border = np.clip((next_ - near) / 0.062, 0, 1)
    return np.clip(wound * 0.75 + 0.25, -0.62, 1) * border - (1 - border)


def smooth(a, b, k):
    h = np.clip(0.5 + 0.5 * (b - a) / k, 0, 1)
    return b + (a - b) * h - k * h * (1 - h)


def curve(points, steps):
    """Its points drawn out along a smooth curve through them."""
    p = np.array([(*at, r) for at, r in points])
    p = np.vstack([2 * p[0] - p[1], p, 2 * p[-1] - p[-2]])
    out = []
    for i in range(1, len(p) - 2):
        for t in np.linspace(0, 1, steps, endpoint=False):
            a, b, c, d = p[i - 1], p[i], p[i + 1], p[i + 2]
            out.append(0.5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t ** 3))
    out.append(p[-2])
    return np.array(out)


def strand(q, points, steps=4, twist=9.0, ridges=3):
    """The distance from each of q to the strand, how far along it the nearest point is, and the ridge's height there (-1 to 1)."""
    line = curve(points, steps)
    best = np.full(len(q), 9.0)
    ridge = np.zeros(len(q))
    run = 0.0
    for a, b in zip(line[:-1], line[1:]):
        ab = b[:3] - a[:3]
        size = float(np.linalg.norm(ab))
        t = np.clip(((q - a[:3]) @ ab) / max(1e-9, size * size), 0, 1)
        near = a[:3] + t[:, None] * ab
        off = q - near
        d = np.linalg.norm(off, axis=1) - (a[3] + (b[3] - a[3]) * t)
        axis = ab / max(1e-9, size)
        side = np.cross(axis, (0.0, 0.0, 1.0))
        side /= max(1e-9, np.linalg.norm(side))
        up = np.cross(side, axis)
        turn = np.arctan2(off @ up, off @ side)
        wave = np.sin(ridges * turn + twist * (run + t * size))
        take = d < best
        best = np.where(take, d, best)
        ridge = np.where(take, wave, ridge)
        run += size
    return best, ridge


def leaf(q, root, tip, wide, lift):
    """A leaf from root to tip: (distance, how far across from its vein, -1 to 1)."""
    root, tip = np.array(root), np.array(tip)
    ab = tip - root
    size = np.linalg.norm(ab)
    axis = ab / size
    side = np.cross(axis, (0, 0, 1.0))
    side /= np.linalg.norm(side)
    t = (q - root) @ axis / size
    across = (q - root) @ side - 0.10 * np.sin(np.clip(t, 0, 1) * np.pi)
    c = np.clip(t, 0, 1)
    half = wide * np.sin(np.pi * c ** 0.8) ** 0.9 + 0.004
    z = q[:, 2] - lift * np.sin(c * np.pi) + 0.5 * np.abs(across)
    d = np.maximum(np.maximum(np.abs(across) - half, np.abs(z) - 0.025), np.maximum(-t, t - 1) * size)
    return d * 0.6, across / np.maximum(half, 1e-3)


def field(q):
    """The distance, the material (0 bark, 1 leaf, 2 stem), and the ridge's height or the way across the leaf."""
    d, _ = strand(q, BODY, twist=7.0, ridges=5)
    ridge = swirls(q)
    for k, leg in enumerate(LEGS):
        dl, rl = strand(q, leg, twist=13.0, ridges=3)
        w = np.clip(0.5 + 0.5 * (d - dl) / 0.10, 0, 1)
        d = smooth(d, dl, 0.10)
        ridge = ridge * (1 - w) + rl * w
    d = d + 0.036 * (0.5 - 0.5 * ridge) ** 1.5
    kind = np.zeros(len(q))
    mark = ridge
    ds, rs = strand(q, STEM, twist=16.0, ridges=2)
    take = ds < d
    d, kind, mark = np.where(take, ds, d), np.where(take, 2, kind), np.where(take, rs, mark)
    for root, tip, wide, lift in (((0.05, 0.60, 0.05), (-0.52, 0.86, 0.16), 0.17, 0.10), ((0.05, 0.56, 0.10), (-0.40, 0.50, 0.42), 0.12, 0.06)):
        dl, across = leaf(q, root, tip, wide, lift)
        take = dl < d
        d, kind, mark = np.where(take, dl, d), np.where(take, 1, kind), np.where(take, across, mark)
    return d, kind, mark


def picture():
    size = N * OVER
    span = np.linspace(-0.98, 0.98, size)
    x, y = np.meshgrid(span, -span)
    x, y = x.ravel(), y.ravel() + 0.02
    z = np.full(x.shape, 1.0)
    live = np.arange(len(x))
    hit = np.zeros(len(x), bool)
    for _ in range(60):
        q = np.stack([x[live], y[live], z[live]], 1)
        d, _, _ = field(q)
        z[live] -= d * 0.6
        done = d < 0.0025
        hit[live[done]] = True
        live = live[~done & (z[live] > -0.7)]
        if not len(live):
            break
    q = np.stack([x[hit], y[hit], z[hit]], 1)
    e = 0.004
    grad = np.stack([field(q + np.eye(3)[i] * e)[0] - field(q - np.eye(3)[i] * e)[0] for i in range(3)], 1)
    n = grad / np.maximum(1e-9, np.linalg.norm(grad, axis=1))[:, None]
    _, kind, mark = field(q)
    light = np.array((-0.52, 0.66, 0.55))
    light /= np.linalg.norm(light)
    lit = np.clip(n @ light, 0, 1)
    # what the light does not reach: how much of the root stands a little way toward it
    shade = np.ones(len(q))
    for reach, much in ((0.06, 0.35), (0.14, 0.35), (0.26, 0.25)):
        shade -= much * np.clip(1 - field(q + (n * 0.4 + light * 0.6) * reach)[0] / (reach * 0.75), 0, 1)
    shade = np.clip(shade, 0.0, 1)
    tone = np.clip(0.13 + 1.05 * lit * (0.32 + 0.68 * shade) - 0.20 * (kind == 0) * np.clip(-mark, 0, 1), 0, 1)
    edge = np.clip(1 - n[:, 2], 0, 1)

    def ramp(dark, mid, bright, t):
        t = t[:, None]
        return np.where(t < 0.5, dark + (mid - dark) * t * 2, mid + (bright - mid) * (t * 2 - 1))

    rgb = ramp(BARK_DARK, BARK, BARK_LIGHT, tone)
    # the light in the grooves, brightest at their floor, spilling a little onto the ridges beside them
    groove = np.clip((-mark - 0.63) / 0.24, 0, 1)
    spill = np.clip((-mark - 0.20) / 0.7, 0, 1) * 0.22
    bright = np.clip(1.25 - 0.45 * edge, 0, 1)
    glow = GLOW * (1 - groove[:, None] * 0.75) + GLOW_HOT * groove[:, None] * 0.75
    rgb = rgb * (1 - (spill * bright)[:, None]) + GLOW * (spill * bright)[:, None] * 0.75
    rgb = np.where((groove > 0)[:, None], rgb * (1 - (groove * bright)[:, None]) + glow * (groove * bright)[:, None], rgb)
    high = (np.clip(n @ np.array((-0.36, 0.50, 0.79)), 0, 1) ** 26) * shade * (mark > 0)
    rgb = rgb + (np.array((1.0, 0.95, 0.80)) - rgb) * (high * 0.65)[:, None]
    green = ramp(LEAF_DARK, (LEAF_DARK + LEAF_LIGHT) / 2, LEAF_LIGHT, np.clip(tone * 1.05 + 0.08 * np.sign(mark), 0, 1))
    vein = np.abs(mark) < 0.13
    green = np.where(vein[:, None], GLOW_HOT * 0.92, green)
    rgb = np.where((kind == 1)[:, None], green, rgb)
    rgb = np.where((kind == 2)[:, None], ramp(LEAF_DARK * 0.8, np.array((0.36, 0.62, 0.24)), np.array((0.86, 0.96, 0.48)),
                                              np.clip(tone + 0.10 * mark, 0, 1)), rgb)
    full = np.zeros((size * size, 4))
    full[hit, :3] = np.clip(rgb, 0, 1)
    full[hit, 3] = 1
    return full.reshape(size, size, 4)


def icon():
    full = picture()
    cells = full.reshape(N, OVER, N, OVER, 4)
    cover = cells[..., 3].mean((1, 3))
    colour = (cells[..., :3] * cells[..., 3:]).sum((1, 3)) / np.maximum(1e-6, cells[..., 3].sum((1, 3)))[..., None]
    solid = cover > 0.42
    # crisper: each pixel pushed a little away from its neighbours' mean, as drawn pixels are
    pad = np.pad(colour, ((1, 1), (1, 1), (0, 0)), mode="edge")
    mean = sum(pad[1 + dy:N + 1 + dy, 1 + dx:N + 1 + dx] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))) / 4
    colour = np.clip(colour + 0.35 * (colour - mean), 0, 1)
    flat = Image.fromarray((colour * 255).round().astype(np.uint8), "RGB").quantize(COLOURS, method=Image.Quantize.MEDIANCUT,
                                                                                       dither=Image.Dither.NONE).convert("RGB")
    out = np.zeros((N, N, 4), np.uint8)
    out[solid, :3] = np.array(flat)[solid]
    out[solid, 3] = 255
    around = np.zeros_like(solid)
    around[1:] |= solid[:-1]
    around[:-1] |= solid[1:]
    around[:, 1:] |= solid[:, :-1]
    around[:, :-1] |= solid[:, 1:]
    rim = around & ~solid
    out[rim] = (*OUTLINE, 255)
    return Image.fromarray(out, "RGBA")


if __name__ == "__main__":
    image = icon()
    image.save(sys.argv[1], optimize=True)
    if len(sys.argv) > 2:
        image.resize((512, 512), Image.NEAREST).save(sys.argv[2])
