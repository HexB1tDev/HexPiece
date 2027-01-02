# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The stolen tremor of the Yami Yami no Mi, painted: one atlas of glass and broken air (assets/hexhaki/textures/piece/quake.png), made here
from noise and drawn lines alone.

The colours are kept multiplied by their own alpha, so that one picture holds both what covers (the dark edge of a crack, a pane of glass) and
what only shines (a glow: colour with next to no alpha). yami/Glass names the tiles, yami/TremorArt puts them together, client/yami/TremorFx
draws them.

    y    0  BUBBLE 8 tiles of 256: the quake round a fist: a clean sphere of glass, its rim alight, pale sheens standing in it, going round
    y  256  CRAZE  8 tiles of 256: the cracks over that sphere, from a few hairs to all of it crazed
    y  512  WEB    4 tiles of 512: the air broken like a pane: panes between the cracks; the fourth nothing but cracks
    y 1024  BRANCH 4 tiles of 1024 by 256: a crack running through the air from its left end, forking
    y 1536  BOLT   2 tiles of 1024 by 128: white lightning from end to end
    y 1664  WAVE   1024 by 128: a wall of the sea, without end along x, its crest at the top
    y 1792  SHARD  16 tiles of 128: pieces of the broken air
    y 1920  RING   1024 by 128: the front of a shock, without end along x, its edge at the top and its wake under it
            GLOW   at x 1024, four of 128: a soft light, cyan, red and white; the fourth an EYE alight
    y 2048  FLARE  4 tiles of 256: the flash of a blow; beside them GROUND, 4 tiles of 256: the ground cracked open, light in the cracks
    y 2304  BURST  4 tiles of 256: what bursts out of a blow, white (the blow tints it); beside them ROCK, 4 tiles of 256: a face of broken ground

Usage: python3 tools/quake_art.py [PREVIEW.png]
"""
import os
import sys

import numpy as np
from PIL import Image, ImageDraw

from ink_art import cloud, grid, noise, smooth

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "hexhaki", "textures", "piece", "quake.png")
WIDE, HIGH = 2048, 2560
WHITE = np.array([1.0, 1.0, 1.0])
ICE = np.array([0.72, 0.96, 1.0])
CYAN = np.array([0.36, 0.84, 1.0])
BLUE = np.array([0.10, 0.45, 0.85])
ROSE = np.array([1.0, 0.86, 0.82])
RED = np.array([1.0, 0.10, 0.06])
BLOOD = np.array([0.62, 0.0, 0.02])
NIGHT = np.array([0.01, 0.03, 0.07])
OVER = 3  # lines are drawn this much larger and brought down


def empty(w, h):
    return np.zeros((h, w, 4))


def cover(tile, colour, alpha):
    """{alpha} of {colour} laid over what is there."""
    a = np.clip(alpha, 0.0, 1.0)[..., None]
    tile[..., :3] = tile[..., :3] * (1 - a) + np.asarray(colour) * a
    tile[..., 3:] = tile[..., 3:] * (1 - a) + a


def shine(tile, colour, much):
    """Light added to it: no cover at all."""
    tile[..., :3] += np.asarray(colour) * np.clip(much, 0.0, 4.0)[..., None]


def blur(a, sigma):
    if sigma <= 0.05:
        return a
    n = int(np.ceil(sigma * 3))
    k = np.exp(-0.5 * (np.arange(-n, n + 1) / sigma) ** 2)
    k /= k.sum()
    for axis in (0, 1):
        pad = [(0, 0), (0, 0)]
        pad[axis] = (n, n)
        p = np.pad(a, pad)
        size = a.shape[axis] + 2 * n
        f = np.fft.rfft(p, size * 2, axis=axis)
        kern = np.fft.rfft(k, size * 2)
        shape = [1, 1]
        shape[axis] = -1
        whole = np.fft.irfft(f * kern.reshape(shape), size * 2, axis=axis)
        a = np.take(whole, np.arange(2 * n, 2 * n + a.shape[axis]), axis=axis)
    return a


class Lines:
    """Lines of changing width, drawn large and brought down."""

    def __init__(self, w, h):
        self.w, self.h = w, h
        self.image = Image.new("L", (w * OVER, h * OVER), 0)
        self.draw = ImageDraw.Draw(self.image)

    def line(self, points, wide, tip=None, light=255):
        """Through {points} (x, y in the tile's pixels), {wide} where it starts and {tip} where it ends."""
        tip = wide if tip is None else tip
        n = len(points) - 1
        for i in range(n):
            (x0, y0), (x1, y1) = points[i], points[i + 1]
            a = wide + (tip - wide) * i / n
            b = wide + (tip - wide) * (i + 1) / n
            dx, dy = x1 - x0, y1 - y0
            l = max(1e-6, np.hypot(dx, dy))
            nx, ny = -dy / l, dx / l
            quad = [(x0 + nx * a / 2, y0 + ny * a / 2), (x1 + nx * b / 2, y1 + ny * b / 2), (x1 - nx * b / 2, y1 - ny * b / 2), (x0 - nx * a / 2, y0 - ny * a / 2)]
            self.draw.polygon([(x * OVER, y * OVER) for x, y in quad], fill=light)
            if a > 1.0:
                self.draw.ellipse([(x0 - a / 2) * OVER, (y0 - a / 2) * OVER, (x0 + a / 2) * OVER, (y0 + a / 2) * OVER], fill=light)

    def done(self):
        return np.asarray(self.image.resize((self.w, self.h), Image.LANCZOS), dtype=float) / 255.0


def lit(tile, lines, glow, core=WHITE, edge=4.5, dark=0.75, bright=1.0):
    """Cracks: dark to either side of them, a light standing in them that spills over."""
    cover(tile, NIGHT, np.clip(blur(lines, edge) * 2.6, 0, 1) * dark)
    cover(tile, NIGHT, np.clip(blur(lines, edge * 0.45) * 1.7, 0, 1) * dark * 0.8)
    shine(tile, glow[1], blur(lines, edge * 2.4) * 0.85 * bright)
    shine(tile, glow[0], blur(lines, edge * 0.7) * 0.75 * bright)
    cover(tile, core, np.clip(lines * 1.25, 0, 1))


def jagged(rnd, x0, y0, x1, y1, parts, off):
    """A broken line from one point to another: the breaks sharp, {off} of its length to the side at most."""
    l = np.hypot(x1 - x0, y1 - y0)
    nx, ny = -(y1 - y0) / max(l, 1e-6), (x1 - x0) / max(l, 1e-6)
    inner = (np.arange(1, parts) + rnd.uniform(-0.36, 0.36, max(0, parts - 1))) / parts
    at = np.concatenate([[0], inner, [1]])
    side = rnd.uniform(-1, 1, len(at)) * off * l
    side[0] = side[-1] = 0
    return [(x0 + (x1 - x0) * t + nx * s, y0 + (y1 - y0) * t + ny * s) for t, s in zip(at, side)]


# ------------------------------------------------------------------------------------------------------ the bubble

RIM = 0.76


def sphere(frame, seed):
    u, v = grid(256, 256)
    x, y = u * 2 - 1, 1 - v * 2
    a = np.arctan2(y, x)
    t = frame / 8.0 * 2 * np.pi
    # the glass trembles: its rim is never quite a circle
    wave = 0.0045 * np.sin(a * 3 + t) + 0.0030 * np.sin(a * 5 - 2 * t + 1.3) + 0.0022 * np.sin(a * 11 + 3 * t + 0.4)
    return x, y, np.hypot(x, y) / (RIM * (1.0 + wave)), a, t


def bubble(frame, seed=31):
    tile = empty(256, 256)
    x, y, r, a, t = sphere(frame, seed)
    inside = smooth(1.0, 0.975, r)
    # thin glass: hardly there in the middle, a cooler shade where it turns away
    cover(tile, np.array([0.60, 0.80, 0.88]), inside * (0.07 + 0.10 * r ** 3))
    cover(tile, np.array([0.05, 0.22, 0.34]), inside * 0.34 * smooth(0.72, 0.97, r) * smooth(1.0, 0.955, r))
    # sheens, upright, bent round the sphere
    bent = x / np.sqrt(np.clip(RIM ** 2 - y ** 2, 0.02, 1.0))
    drift = 0.05 * np.sin(t)
    sheen = 0.0
    for at, wide, much in ((-0.58, 0.20, 0.30), (-0.16, 0.09, 0.20), (0.30, 0.24, 0.42), (0.66, 0.10, 0.34)):
        k = np.abs(bent - at - drift * (1 if at > 0 else -1)) / wide
        sheen = np.maximum(sheen, smooth(1.0, 0.72, k) * much)
    sheen = sheen * (0.72 + 0.5 * cloud(bent * 3 + 4, y * 1.2, 0 * x, 0, 0, 0, seed, 2)) * inside * smooth(1.0, 0.86, r)
    cover(tile, np.array([0.86, 0.98, 1.0]), sheen * 0.62)
    # the light in its rim: a hard bright line, a glow close on either side of it, a wide one without
    vary = 0.78 + 0.22 * np.sin(a * 2 + 0.9 + t) + 0.16 * noise(a * 3 + 9, 0 * x + frame * 0.37, 0 * x, 0, 0, 0, seed + 3)
    line = np.exp(-((r - 1.0) / 0.018) ** 2)
    shine(tile, ICE, np.exp(-np.abs(r - 1.0) / 0.055) * 0.60 * vary)
    shine(tile, CYAN, np.where(r > 1, np.exp(-(r - 1.0) / 0.11), np.exp(-(1.0 - r) / 0.085)) * 0.55 * vary * smooth(1.31, 1.10, r))
    cover(tile, WHITE, np.clip(line * 1.2, 0, 1) * np.clip(0.75 + 0.3 * vary, 0, 1))
    # where the light catches it
    for px, py, sx, sy, turn, much in ((-0.40, 0.44, 0.17, 0.045, 0.80, 0.95), (-0.25, 0.545, 0.05, 0.03, 0.4, 0.8), (0.43, -0.43, 0.13, 0.026, 0.80, 0.55)):
        c, s = np.cos(turn), np.sin(turn)
        dx, dy = x - px, y - py
        spot = smooth(1.0, 0.35, np.hypot((dx * c + dy * s) / sx, (dy * c - dx * s) / sy))
        cover(tile, WHITE, spot * much)
        shine(tile, ICE, blur(spot, 5) * 0.35)
    return tile


def craze(stage, seed=77):
    """The cracks over the sphere, {stage} 0 to 7."""
    rnd = np.random.RandomState(seed)
    k = (stage + 1) / 8.0
    fine = Lines(256, 256)
    heavy = Lines(256, 256)
    R = RIM * 128
    roots = []
    for i in range(11):
        a = i * 2 * np.pi / 11 + rnd.uniform(-0.2, 0.2)
        deep = rnd.uniform(0.35, 1.0)
        own = np.random.RandomState(seed + i)
        reach = deep * (0.25 + 0.95 * k) * (1.0 if i < 3 + stage * 1.2 else 0.0)
        if reach <= 0:
            continue
        x0, y0 = 128 + np.cos(a) * R * 0.99, 128 + np.sin(a) * R * 0.99
        b = a + np.pi + own.uniform(-0.55, 0.55)
        x1, y1 = x0 + np.cos(b) * R * reach * 1.15, y0 + np.sin(b) * R * reach * 1.15
        path = jagged(own, x0, y0, x1, y1, 7, 0.10)
        heavy.line(path, 2.6 + 1.2 * k, 0.5)
        roots.append(path)
        for j in range(1, len(path) - 1):
            if own.uniform() < 0.35 + 0.5 * k:
                c = b + own.choice([-1, 1]) * own.uniform(0.5, 1.1)
                l = R * own.uniform(0.14, 0.42) * (0.5 + k)
                px, py = path[j]
                fine.line(jagged(own, px, py, px + np.cos(c) * l, py + np.sin(c) * l, 4, 0.14), 1.7, 0.3)
    lines = np.maximum(heavy.done(), fine.done() * 0.9)
    x, y, r, a, t = sphere(0, seed)
    lines = lines * smooth(1.0, 0.97, r)
    tile = empty(256, 256)
    lit(tile, lines, (ICE, CYAN), edge=2.0, dark=0.55, bright=0.8)
    return tile


# ------------------------------------------------------------------------------------------------------ the broken air

def web(i, seed=131):
    """The air broken by a fist: a few cracks as thick as an arm, straight from break to break; the fourth a star of them with their twigs."""
    size = 512
    rnd = np.random.RandomState(seed + i * 19)
    c = size / 2
    R = size * 0.47
    tile = empty(size, size)
    heavy, fine = Lines(size, size), Lines(size, size)
    if i == 3:
        for s in range(10):
            a = s * 2 * np.pi / 10 + rnd.uniform(-0.20, 0.20)
            l = R * rnd.uniform(0.66, 1.0)
            path = jagged(rnd, c, c, c + np.cos(a) * l, c + np.sin(a) * l, 7, 0.035)
            heavy.line(path, 11.0, 2.2)
            for j in range(2, len(path) - 1):
                for way in ((-1, 1) if rnd.uniform() < 0.45 else (rnd.choice([-1, 1]),)):
                    b = a + way * rnd.uniform(0.55, 0.85)
                    m = l * (0.34 - 0.030 * j) * rnd.uniform(0.7, 1.2)
                    twig = jagged(rnd, *path[j], path[j][0] + np.cos(b) * m, path[j][1] + np.sin(b) * m, 3, 0.07)
                    heavy.line(twig, 6.4 - 0.5 * j, 1.4)
                    if m > 30:
                        d = b - way * rnd.uniform(0.5, 0.9)
                        fine.line([twig[1], (twig[1][0] + np.cos(d) * m * 0.42, twig[1][1] + np.sin(d) * m * 0.42)], 3.2, 0.9)
    else:
        many = (8, 9, 8)[i]
        angles = np.arange(many) * 2 * np.pi / many + rnd.uniform(-0.30, 0.30, many) * 2 * np.pi / many
        reach = rnd.uniform(0.80, 1.0, many)
        stops = np.array([0.0, 0.26, 0.52, 0.78, 1.0])
        spokes = []
        for s in range(many):
            pts, a = [(c, c)], angles[s]
            for j in range(1, len(stops)):
                a += rnd.uniform(-0.14, 0.14) / (0.6 + stops[j])
                rr = R * reach[s] * (stops[j] + (rnd.uniform(-0.08, 0.08) if j < 4 else 0.0))
                pts.append((c + np.cos(a) * rr, c + np.sin(a) * rr))
            spokes.append(pts)
            path = [pts[0]]
            for n, (q0, q1) in enumerate(zip(pts[:-1], pts[1:])):
                path += jagged(rnd, *q0, *q1, 2 if n else 3, 0.07)[1:]
            heavy.line(path, rnd.uniform(11.0, 14.5), 3.2)
            b = np.arctan2(pts[3][1] - c, pts[3][0] - c) + rnd.choice([-1, 1]) * rnd.uniform(0.4, 0.7)  # one fork on the way out
            heavy.line(jagged(rnd, *pts[3], pts[3][0] + np.cos(b) * R * 0.22, pts[3][1] + np.sin(b) * R * 0.22, 3, 0.08), 6.0, 1.6)
        for s in range(many):
            n = (s + 1) % many
            levels = [j for j in (1, 2, 3) if rnd.uniform() < (0.55, 0.85, 0.62)[j - 1]] or [2]
            for j in levels:
                k = min(3, max(1, j + rnd.choice([-1, 0, 1])))  # never two at one height: a pane breaks, no spider spins it
                heavy.line(jagged(rnd, *spokes[s][j], *spokes[n][k], 3, 0.09), rnd.uniform(6.0, 8.5), rnd.uniform(4.0, 6.0))
                quad = [(c, c) if j < 2 else spokes[s][j - 1], spokes[s][j], spokes[n][k], (c, c) if k < 2 else spokes[n][k - 1]]
                im = Image.new("L", (size, size), 0)
                ImageDraw.Draw(im).polygon(quad, fill=255)
                mask = np.asarray(im, dtype=float) / 255.0
                cover(tile, ICE if rnd.uniform() < 0.6 else BLUE, blur(mask, 1.2) * rnd.uniform(0.05, 0.22))
    lit(tile, np.maximum(heavy.done(), fine.done()), (ICE, CYAN), edge=5.0, dark=0.42, bright=1.1)
    # where it was struck
    yy, xx = np.mgrid[0:size, 0:size]
    r = np.hypot(xx - c, yy - c) / R
    shine(tile, ICE, np.exp(-(r / 0.16) ** 2) * 0.9)
    cover(tile, WHITE, smooth(0.11, 0.03, r))
    edge = smooth(1.06, 0.98, np.maximum(np.abs(xx - c), np.abs(yy - c)) / c)[..., None]
    return tile * edge


def branch(i, seed=231):
    w, h = 1024, 256
    rnd = np.random.RandomState(seed + i * 7)
    heavy = Lines(w, h)
    path = jagged(rnd, 4, h / 2, w - 20, h / 2, 9, 0.045)
    path = [(x, float(np.clip(y, 50, h - 50))) for x, y in path]
    heavy.line(path[:2], 1.5, 18.0)  # (it opens from a point: no blunt end stands in the air)
    heavy.line(path[1:], 18.0, 3.0)
    side = 1 if i % 2 else -1
    for j in range(1, len(path) - 1):
        if j % 2 == 0 and rnd.uniform() < 0.35:
            continue
        side = -side
        a = side * rnd.uniform(0.45, 0.8)
        l = rnd.uniform(90, 190) * (1.0 - 0.45 * j / len(path))
        x1, y1 = path[j][0] + np.cos(a) * l, float(np.clip(path[j][1] + np.sin(a) * l, 14, h - 14))
        twig = jagged(rnd, *path[j], x1, y1, 3, 0.08)
        wide = 9.5 * (1.0 - 0.5 * j / len(path))
        heavy.line(twig, wide, 1.6)
        if l > 100:
            b = a * 0.1
            heavy.line([twig[1], (twig[1][0] + np.cos(b) * l * 0.45, twig[1][1] + np.sin(b) * l * 0.45)], wide * 0.6, 1.2)
    tile = empty(w, h)
    lit(tile, heavy.done(), (ICE, CYAN), edge=5.0, dark=0.42, bright=1.1)
    u, v = grid(w, h)
    return tile * (smooth(0, 0.03, v) * smooth(0, 0.03, 1 - v) * smooth(1.0, 0.97, u) * smooth(0.0, 0.03, u))[..., None]


def bolt(i, seed=331):
    w, h = 1024, 128
    rnd = np.random.RandomState(seed + i * 11)
    heavy, fine = Lines(w, h), Lines(w, h)
    # lightning: the whole of it broken by halves, over and over
    pts = [(0.0, h / 2.0), (float(w), h / 2.0)]
    off = 40.0
    while len(pts) < 65:
        out = []
        for p, q in zip(pts[:-1], pts[1:]):
            out += [p, ((p[0] + q[0]) / 2 + rnd.uniform(-0.18, 0.18) * (q[0] - p[0]), np.clip((p[1] + q[1]) / 2 + rnd.uniform(-off, off), 16, h - 16))]
        pts = out + [pts[-1]]
        off *= 0.56
    heavy.line(pts, 4.6, 3.0)
    for j in range(4, len(pts) - 6):
        if rnd.uniform() < 0.20:
            a = rnd.choice([-1, 1]) * rnd.uniform(0.3, 0.9)
            l = rnd.uniform(30, 120)
            x1, y1 = pts[j][0] + np.cos(a) * l, np.clip(pts[j][1] + np.sin(a) * l, 8, h - 8)
            fine.line(jagged(rnd, *pts[j], x1, y1, 5, 0.12), 2.4, 0.4)
    lines = np.maximum(heavy.done(), fine.done())
    tile = empty(w, h)
    lit(tile, lines, (ICE, CYAN), edge=3.6, dark=0.5, bright=1.3)
    u, v = grid(w, h)
    return tile * (smooth(0, 0.08, v) * smooth(0, 0.08, 1 - v))[..., None]


def shard(i, seed=431):
    size = 128
    rnd = np.random.RandomState(seed + i * 13)
    n = rnd.choice([3, 4, 4, 5])
    long_ = rnd.uniform(1.0, 2.4)
    a = np.sort(np.arange(n) * 2 * np.pi / n + rnd.uniform(-0.45, 0.45, n))
    turn = rnd.uniform(0, 2 * np.pi)
    pts = []
    for k in a:
        r = rnd.uniform(0.62, 1.0)
        x, y = np.cos(k) * r, np.sin(k) * r / long_
        pts.append((64 + 54 * (x * np.cos(turn) - y * np.sin(turn)), 64 + 54 * (x * np.sin(turn) + y * np.cos(turn))))
    im = Image.new("L", (size * 4, size * 4), 0)
    ImageDraw.Draw(im).polygon([(x * 4, y * 4) for x, y in pts], fill=255)
    mask = np.asarray(im.resize((size, size), Image.LANCZOS), dtype=float) / 255.0
    yy, xx = np.mgrid[0:size, 0:size]
    lean = rnd.uniform(0, 2 * np.pi)
    g = np.clip(0.5 + ((xx - 64) * np.cos(lean) + (yy - 64) * np.sin(lean)) / 80.0, 0, 1)
    tile = empty(size, size)
    cover(tile, np.array([0.55, 0.88, 1.0]), mask * (0.16 + 0.42 * g))
    cover(tile, NIGHT, mask * 0.30 * (1 - g))
    cover(tile, WHITE, mask * smooth(0.10, 0.02, np.abs(g - 0.55)) * 0.55)
    edges = Lines(size, size)
    for k in range(n):
        edges.line([pts[k], pts[(k + 1) % n]], 2.6 if k % 2 == 0 else 1.5)
    # one line across it: it broke, and not clean
    p, q = pts[0], ((pts[n // 2][0] + pts[(n // 2 + 1) % n][0]) / 2, (pts[n // 2][1] + pts[(n // 2 + 1) % n][1]) / 2)
    edges.line(jagged(rnd, *p, *q, 3, 0.05), 1.3, 0.6)
    lit(tile, edges.done(), (ICE, CYAN), edge=2.2, dark=0.35, bright=0.8)
    u, v = grid(size, size)
    return tile * (smooth(0, 0.04, u) * smooth(0, 0.04, 1 - u) * smooth(0, 0.04, v) * smooth(0, 0.04, 1 - v))[..., None]


def ring(seed=531):
    w, h = 1024, 128
    u, v = grid(w, h)
    x = u * 32
    wave = 0.018 * cloud(x, 0 * v, 0 * x, 32, 0, 0, seed, 3)
    d = v - 0.20 + wave
    tile = empty(w, h)
    streak = np.clip(cloud(x * 6, v * 1.2, 0 * x, 192, 0, 0, seed + 5, 2) * 1.6 + 0.35, 0, 1)
    wake = smooth(0.0, 0.03, d) * np.exp(-np.clip(d, 0, 9) / 0.22)
    cover(tile, np.array([0.05, 0.20, 0.34]), wake * 0.30)
    cover(tile, np.array([0.80, 0.97, 1.0]), wake * (0.18 + 0.62 * streak) * 0.75)
    shine(tile, CYAN, np.exp(-np.abs(d) / 0.075) * 0.55)
    shine(tile, ICE, np.exp(-np.abs(d) / 0.03) * 0.5)
    cover(tile, WHITE, np.exp(-(d / 0.022) ** 2) * (0.75 + 0.25 * streak))
    return tile * (smooth(0, 0.08, v) * smooth(1.0, 0.86, v))[..., None]


def glow(kind):
    u, v = grid(128, 128)
    r = np.hypot(u * 2 - 1, v * 2 - 1)
    tile = empty(128, 128)
    k = smooth(1.0, 0.0, r)
    colour = (CYAN, RED, ICE)[kind]
    shine(tile, colour, k ** 2.2 * 0.8)
    shine(tile, (ICE, np.array([1.0, 0.35, 0.25]), WHITE)[kind], k ** 6 * 0.6)
    return tile


def eye():
    """A pixel of an eye alight, edge to edge: red, hot down its middle."""
    u, v = grid(128, 128)
    x, y = u * 2 - 1, 1 - v * 2
    tile = empty(128, 128)
    one = np.ones_like(x)
    cover(tile, np.array([0.93, 0.02, 0.02]), one)
    cover(tile, np.array([1.0, 0.22, 0.10]), smooth(1.05, 0.25, np.hypot(x / 0.95, y / 1.0)))
    cover(tile, np.array([1.0, 0.80, 0.58]), smooth(0.70, 0.10, np.hypot(x / 0.62, y / 0.95)) * 0.95)
    return tile


def lids():
    """The light about an eye: a red laid over the skin, not a shine added to it (on a pale face that would be pink), close and without a shape."""
    u, v = grid(128, 128)
    x, y = np.abs(u * 2 - 1), np.abs(1 - v * 2)
    tile = empty(128, 128)
    d = (x ** 3 + y ** 3) ** (1 / 3)
    cover(tile, np.array([0.78, 0.0, 0.01]), smooth(1.0, 0.30, d) ** 1.7 * 0.9)
    shine(tile, RED, smooth(0.9, 0.35, d) ** 2 * 0.25)
    return tile


def flare(i, seed=631):
    u, v = grid(256, 256)
    x, y = u * 2 - 1, 1 - v * 2
    r = np.hypot(x, y)
    a = np.arctan2(y, x)
    rays = 0.0
    rnd = np.random.RandomState(seed + i)
    for n in range(7):
        at, wide, long_ = n * 2 * np.pi / 7 + rnd.uniform(-0.35, 0.35), rnd.uniform(0.06, 0.14), rnd.uniform(0.55, 0.98)
        off = np.abs((a - at + np.pi) % (2 * np.pi) - np.pi)
        rays = np.maximum(rays, smooth(wide, 0.0, off) * smooth(long_, 0.0, r) ** 0.8)
    tile = empty(256, 256)
    edge = smooth(1.0, 0.85, r)
    shine(tile, CYAN, (np.exp(-r / 0.24) * 0.7 + rays * 0.35) * edge)
    cover(tile, WHITE, np.clip(smooth(0.42, 0.12, r) + rays ** 2 * 0.9, 0, 1) * edge)
    return tile


def burst(i, seed=931):
    """What bursts out of a blow: light driven outward in hundreds of fine streaks of every length, soft at its edge, hot in its middle. White: the blow gives it its colour (Glass.BURST)."""
    u, v = grid(256, 256)
    x, y = u * 2 - 1, 1 - v * 2
    r = np.hypot(x, y)
    a = np.arctan2(y, x)
    rnd = np.random.RandomState(seed + i * 3)
    far = np.full_like(r, 0.46)
    for n in range(54):
        at = n * 2 * np.pi / 54 + rnd.uniform(-0.09, 0.09)
        off = np.abs((a - at + np.pi) % (2 * np.pi) - np.pi)
        far = np.maximum(far, 0.46 + (0.10 + 0.44 * rnd.uniform() ** 1.6) * smooth(rnd.uniform(0.035, 0.085), 0.0, off))
    k = np.clip(1.0 - r / far, 0, 1)
    tile = empty(256, 256)
    cover(tile, WHITE, (0.55 * k ** 0.8 + 0.45 * k ** 2.5) * smooth(1.0, 0.9, r))
    return tile


def rock(i, seed=1031):
    """A face of broken ground: grey, in flat facets with sharp edges; the ground it comes out of gives it its colour. Its foot at the bottom."""
    size = 256
    rnd = np.random.RandomState(seed + i * 5)
    pts = rnd.uniform(0, size, (26, 2)) * np.array([1.0, 1.0])
    yy, xx = np.mgrid[0:size, 0:size]
    d = np.stack([np.hypot((xx - px) * 1.9, yy - py) for px, py in pts])  # (facets taller than they are wide)
    near = np.sort(d, axis=0)
    which = np.argmin(d, axis=0)
    tone = rnd.uniform(0.66, 0.98, len(pts))[which]
    lean = rnd.uniform(-0.10, 0.10, (len(pts), 2))
    tone = tone + lean[which, 0] * (xx - pts[which, 0]) / 40 + lean[which, 1] * (yy - pts[which, 1]) / 40
    edge = near[1] - near[0]
    tone = tone * (1.0 - 0.34 * smooth(5.0, 0.0, edge)) + 0.16 * smooth(5.0, 0.0, np.abs(edge - 8.0))
    u, v = grid(size, size)
    tone = tone * (1.0 - 0.38 * smooth(0.55, 1.0, v)) + 0.05 * cloud(u * 24, v * 24, 0 * u, 64, 64, 1, seed + i, 3)
    tile = empty(size, size)
    cover(tile, WHITE, np.ones_like(u))
    tile[..., :3] = np.clip(tone, 0.12, 1.0)[..., None]
    return tile


def wave(seed=1131):
    """A wall of the sea, without end along x: foam along its crest and torn down its face, the water under it dark and streaked."""
    w, h = 1024, 128
    u, v = grid(w, h)
    x = u * 32
    top = 0.10 + 0.05 * cloud(x, 0 * v, 0 * x, 32, 0, 0, seed, 3)
    d = v - top
    there = smooth(-0.015, 0.02, d)
    run = np.clip(cloud(x * 3, v * 1.4, 0 * x, 96, 0, 0, seed + 4, 3) * 1.3 + 0.5, 0, 1)
    tile = empty(w, h)
    cover(tile, np.array([0.05, 0.22, 0.34]), there * 0.94)
    cover(tile, np.array([0.13, 0.46, 0.58]), there * smooth(0.95, 0.15, v) * run * 0.8)
    foam = np.exp(-np.clip(d, 0, 9) / 0.10) + 0.75 * smooth(0.62, 0.86, run) * smooth(0.95, 0.1, v)
    cover(tile, np.array([0.90, 0.97, 1.0]), np.clip(foam, 0, 1) * there)
    return tile * smooth(1.0, 0.82, v)[..., None]


def ground(i, seed=731):
    """The ground cracked open round a blow, seen from over it: black gaps with the light of the quake deep in them."""
    size = 256
    rnd = np.random.RandomState(seed + i * 5)
    c = size / 2
    gaps, fine = Lines(size, size), Lines(size, size)
    for s in range(9):
        a = s * 2 * np.pi / 9 + rnd.uniform(-0.25, 0.25)
        l = c * rnd.uniform(0.62, 0.95)
        path = jagged(rnd, c, c, c + np.cos(a) * l, c + np.sin(a) * l, 7, 0.09)
        gaps.line(path, rnd.uniform(9, 15), 0.8)
        for j in range(2, len(path) - 1):
            b = a + rnd.choice([-1, 1]) * rnd.uniform(0.5, 1.0)
            fine.line(jagged(rnd, *path[j], path[j][0] + np.cos(b) * l * 0.28, path[j][1] + np.sin(b) * l * 0.28, 4, 0.12), 4.0, 0.5)
    g = np.maximum(gaps.done(), fine.done())
    tile = empty(size, size)
    cover(tile, NIGHT, np.clip(blur(g, 2.0) * 1.7, 0, 1) * 0.95)
    deep = np.clip(blur(g, 2.6) * 1.6 - 0.75, 0, 1)
    shine(tile, CYAN, deep * 1.1)
    shine(tile, WHITE, deep ** 2 * 0.9)
    return tile


def blanket():
    """The cloth of the theft (yami/Blanket): a coarse weave, a doubled hem; its folds and colour are the mesh's own."""
    n = 128
    rnd = np.random.default_rng(831)
    y, x = np.mgrid[0:n, 0:n]
    over = ((x // 1 + y // 1) % 2).astype(float)
    weave = 0.90 + 0.07 * over + 0.05 * (((x // 4) + (y // 4)) % 2) + rnd.normal(0.0, 0.025, (n, n))
    weave -= 0.05 * (rnd.random((1, n)) > 0.86) + 0.05 * (rnd.random((n, 1)) > 0.86)
    tone = np.repeat(weave[..., None], 3, axis=2) * np.array([1.0, 0.985, 1.0])
    edge = np.minimum(np.minimum(x, n - 1 - x), np.minimum(y, n - 1 - y))
    hem = np.array([0.93, 0.66, 0.70])
    for a, b, k in ((0, 2, 0.62), (4, 5, 0.9), (5, 6, 1.0), (6, 7, 0.9)):
        band = (edge >= a) & (edge < b)
        tone[band] = tone[band] * (hem if a >= 4 else np.array([1.0, 1.0, 1.0])) * k
    stitch = (edge == 2) & ((x + y) % 4 < 2)
    tone[stitch] *= 1.12
    out = np.round(np.clip(tone, 0, 1) * 255).astype(np.uint8)
    path = os.path.join(os.path.dirname(OUT), "blanket.png")
    Image.fromarray(np.dstack([out, np.full((n, n), 255, np.uint8)]), "RGBA").save(path, optimize=True)
    print("wrote", os.path.normpath(path), os.path.getsize(path) // 1024, "KB")


def main():
    blanket()
    sheet = empty(WIDE, HIGH)

    def put(tile, x, y):
        sheet[y:y + tile.shape[0], x:x + tile.shape[1]] = tile
    for i in range(8):
        put(bubble(i), i * 256, 0)
        put(craze(i), i * 256, 256)
    for i in range(4):
        put(web(i), i * 512, 512)
        put(branch(i), i % 2 * 1024, 1024 + i // 2 * 256)
        put(burst(i), i * 256, 2304)
        put(rock(i), 1024 + i * 256, 2304)
        put(eye() if i == 3 else lids() if i == 1 else glow(i), 1024 + i * 128, 1920)
        put(flare(i), i * 256, 2048)
        put(ground(i), 1024 + i * 256, 2048)
    for i in range(16):
        put(shard(i), i * 128, 1792)
    for i in range(2):
        put(bolt(i), i * 1024, 1536)
    put(wave(), 0, 1664)
    put(ring(), 0, 1920)
    sheet = np.clip(sheet, 0.0, 1.0)
    # the game's shader leaves out what has no alpha at all: light alone keeps the least there is
    sheet[..., 3] = np.maximum(sheet[..., 3], np.where(sheet[..., :3].max(axis=2) > 0.006, 1.01 / 255.0, 0.0))
    out = np.round(sheet * 255.0).astype(np.uint8)
    out[..., :3][out[..., 3] == 0] = 0
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    Image.fromarray(out, "RGBA").save(OUT, optimize=True)
    print("wrote", os.path.normpath(OUT), os.path.getsize(OUT) // 1024, "KB")
    if len(sys.argv) > 1:  # over a day sky on the left half of every tile's row, over grass and night below it
        u, v = grid(WIDE, HIGH)
        back = np.where((np.floor(u * WIDE / 128) % 2 == 0)[..., None], np.array([0.56, 0.76, 0.92]), np.array([0.34, 0.45, 0.25]))
        Image.fromarray(np.round(np.clip(sheet[..., :3] + back * (1 - sheet[..., 3:]), 0, 1) * 255).astype(np.uint8)).save(sys.argv[1])


if __name__ == "__main__":
    main()
