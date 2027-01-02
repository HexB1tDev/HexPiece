# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The darkness of the Yami Yami no Mi, painted: one atlas of black ink (assets/hexhaki/textures/piece/ink.png), made here from noise alone.

Every tile is flat black with a flowing torn edge that breaks up into fine sprayed grain, the way ink does on paper; grey shows only where
it tears open. yami/Ink names the tiles, yami/DarkArt puts them together, client/yami/YamiFx draws them.

    y    0  PUFF   16 tiles of 256: a mass of it, 8 frames that go round, then 8 in which it tears away to nothing
    y  512  WHEEL  8 tiles of 256: the vortex, from bolts shot out of a palm to eight blades
    y  768  FLAME  16 tiles of 128 by 256: a tongue of black fire, going round
    y 1024  STROKE 2048 by 256: a stream of it, without end along x
    y 1280  SHORE  2048 by 256: the edge of a sea of it: whole at the top, torn and gone at the bottom, without end along x
    y 1536  SWELL  2048 by 256: its side, long grey swells, without end along x
    y 1792  TWIST  2048 by 256: a twister's side, without end along x, the way up it
    y 2048  SCRAP  8 tiles of 128: pieces torn off; beside them GLOBE, 256: the ball
    y 2176  GLOOM  128: a soft round shade; SOLID, 128: black; HAND, 128, and ARM, 256 by 128: the black hand

Usage: python3 tools/ink_art.py
"""
import os

import numpy as np
from PIL import Image

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "hexhaki", "textures", "piece", "ink.png")
GREY = np.array([0x4A, 0x4F, 0x58], dtype=float)
SIZE = 2048
HIGH = 3328


def smooth(a, b, x):
    k = np.clip((x - a) / (b - a), 0.0, 1.0)
    return k * k * (3.0 - 2.0 * k)


def noise(x, y, z, px, py, pz, seed):
    """Value noise, -1 to 1, on a lattice that goes round after px, py, pz cells (0: it does not)."""
    def cell(v, p):
        i = np.floor(v).astype(int)
        f = v - i
        f = f * f * f * (f * (6.0 * f - 15.0) + 10.0)
        return (i % p, (i + 1) % p, f) if p else (i % 251, (i + 1) % 251, f)
    table = np.random.RandomState(seed).uniform(-1.0, 1.0, 4096)
    x0, x1, fx = cell(x, px)
    y0, y1, fy = cell(y, py)
    z0, z1, fz = cell(z, pz)

    def at(a, b, c):
        return table[(a * 1619 + b * 31337 + c * 6971 + (a * b + c * 7) * 13) & 4095]
    low = (at(x0, y0, z0) * (1 - fx) + at(x1, y0, z0) * fx) * (1 - fy) + (at(x0, y1, z0) * (1 - fx) + at(x1, y1, z0) * fx) * fy
    high = (at(x0, y0, z1) * (1 - fx) + at(x1, y0, z1) * fx) * (1 - fy) + (at(x0, y1, z1) * (1 - fx) + at(x1, y1, z1) * fx) * fy
    return low * (1 - fz) + high * fz


def cloud(x, y, z, px, py, pz, seed, octaves=4, rough=0.5):
    total, much, whole = 0.0, 1.0, 0.0
    for o in range(octaves):
        k = 2 ** o
        total = total + much * noise(x * k, y * k, z, px * k, py * k, pz, seed + o * 17)
        whole += much
        much *= rough
    return total / whole


def paint(f, grain, dust, soft, grey=None):
    """A tile out of the field {f} (above 0: ink): black, its edge a hard one, sprayed grain as far out as {dust}; {grey}: 0 to 1 where it shows."""
    core = smooth(-0.012, 0.012, f)
    far = np.clip(1.0 + f / dust, 0.0, 1.0)
    spray = (grain < far ** 1.7).astype(float) * np.clip(0.45 + far, 0.0, 1.0)
    alpha = np.maximum(core, np.maximum(spray * 0.95, soft * far ** 2))
    rgb = np.zeros(f.shape + (3,))
    if grey is not None:
        rgb = rgb + (grey * core)[..., None] * GREY
    return np.dstack([rgb, alpha * 255.0])


def grid(w, h):
    y, x = np.mgrid[0:h, 0:w]
    return (x + 0.5) / w, (y + 0.5) / h


def grains(w, h, seed):
    return np.random.RandomState(seed).uniform(0.0, 1.0, (h, w))


def faded(u, v, edge=0.06):
    """0 on a tile's border, so that nothing is ever cut straight."""
    return smooth(0.0, edge, u) * smooth(0.0, edge, 1 - u) * smooth(0.0, edge, v) * smooth(0.0, edge, 1 - v)


def puff(frame, seed=11):
    u, v = grid(256, 256)
    x, y = (u * 2 - 1) * 1.02, (1 - v * 2) * 1.02
    t = (frame % 8) / 8.0 * 4.0
    gone = 0.0 if frame < 8 else (frame - 7) / 8.0
    # the ink turns slowly as it boils, and is drawn upward into points
    wx = x + 0.22 * cloud(x * 1.3 + 9, y * 1.3, t, 0, 0, 4, seed, 2)
    wy = y + 0.22 * cloud(x * 1.3, y * 1.3 + 5, t, 0, 0, 4, seed + 5, 2)
    r = np.hypot(wx, wy * 0.94)
    n = cloud(wx * 2.3 + 3, wy * 1.7 + 7, t, 0, 0, 4, seed + 9, 4, 0.55)
    # torn: the points sharpened along the way it blows
    teeth = 1.0 - np.abs(cloud(wx * 5.0, wy * 1.3 + 2, t, 0, 0, 4, seed + 21, 3, 0.5)) * 2.4
    up = smooth(-0.5, 0.8, y)
    f = 0.50 - r + 0.40 * n + (0.05 + 0.17 * up) * teeth
    f = f - gone * (0.30 + 0.35 * r) - gone * 0.55 * np.abs(cloud(wx * 3.6, wy * 2.6 + 3, t, 0, 0, 4, seed + 33, 3, 0.6)) * 2.0
    f = f - smooth(0.72, 1.02, np.hypot(x, y)) * 0.55
    rim = smooth(0.055, 0.03, f) * smooth(0.05, 0.3, cloud(x * 3 + 1, y * 3, t, 0, 0, 4, seed + 41, 2))
    # where it tears open: a few slivers, pointed at both ends
    line = np.abs(cloud(x * 2.2 + y * 1.4, y * 3.4 - x * 2.6, t, 0, 0, 4, seed + 51, 2, 0.4))
    hole = smooth(0.055, 0.03, line - 0.10 * smooth(0.15, 0.55, cloud(x * 2.6 + 7, y * 2.6, t, 0, 0, 4, seed + 57, 2)) + 0.05) * smooth(0.05, 0.16, f)
    return paint(f, grains(256, 256, seed + frame), 0.30, 0.20, np.clip(rim + hole, 0, 1))


def wheel(frame, seed=71):
    u, v = grid(256, 256)
    x, y = (u * 2 - 1) * 1.10, (1 - v * 2) * 1.10
    k = frame / 7.0
    r = np.hypot(x, y)
    a = np.arctan2(y, x)
    bend = 1.20 * smooth(0.15, 1.0, k)  # how far round the tips lag: bolts shoot straight out, blades curve
    wild = 1.0 - smooth(0.0, 0.8, k)
    step = np.pi * 2 / 8
    best = None
    for i in range(8):
        own = np.random.RandomState(seed + i).uniform(-1, 1, 6)
        reach = 0.90 + 0.07 * own[0]
        # a bolt breaks its way out from one side to the other; a blade sweeps round
        jag = np.interp(r, [0, 0.16, 0.34, 0.5, 0.68, 0.84, 1.0], [0, 0.10 * own[1], -0.16 * own[2], 0.15 * own[3], -0.20 * own[4], 0.22 * own[5], 0.1 * own[1]])
        at = i * step + 0.1 * own[2] * wild + wild * jag * 1.5 + bend * r ** 1.5 * -1.0
        off = np.abs((a - at + np.pi) % (2 * np.pi) - np.pi) * r
        off = np.where(np.abs((a - at + np.pi) % (2 * np.pi) - np.pi) > 1.5, 9.0, off)
        along = np.clip(r / reach, 0, 1)
        thin = 0.050 * (1 - along ** 2) ** 0.6 * (1 + 0.5 * np.sin(r * 17 + i * 2.1))
        fat = (0.045 + 0.105 * smooth(0.06, 0.60, along)) * (1 - along ** 3.0) ** 0.8
        blade = smooth(0.25, 0.95, k)
        f = np.where(r > reach, -np.hypot(r - reach, off) - 0.01, thin * (1 - blade) + fat * blade - off)
        best = f if best is None else np.maximum(best, f)
    n = cloud(x * 5 + 2, y * 5, 0 * x + frame * 0.5, 0, 0, 0, seed + 9, 3, 0.6)
    hub = 0.17 - r + 0.05 * n
    f = np.maximum(best + 0.014 * n * (1 + 2 * wild), hub)
    f = f - (1 - faded(u, v, 0.03)) * 0.4
    return paint(f, grains(256, 256, seed + 90 + frame), 0.11, 0.34)


def flame(frame, seed=131):
    u, v = grid(128, 256)
    x, y = u * 2 - 1, 1 - v
    t = frame / 16.0
    rise = t * 4.0  # (the noise goes round after 4 cells up, in the 16 frames)
    sway = 0.42 * noise(0 * x + 0.5, y * 2.0 - t * 2.0, 0 * x, 0, 2, 0, seed) * smooth(0.05, 0.8, y)
    n = cloud(x * 2.0 + 11, y * 4.0 - rise, 0 * x, 0, 4, 0, seed + 3, 3, 0.55)
    fine = 1.0 - 2.4 * np.abs(cloud(x * 3.6 + 5, y * 4.0 - rise, 0 * x, 0, 4, 0, seed + 13, 2, 0.5))
    # a foot that runs out into the next one's, a waist, a neck, and points torn off over it
    body = 0.15 + 0.46 * np.exp(-y / 0.10) + 0.16 * (1 - y)
    body = body * np.sqrt(np.clip(y / 0.06, 0, 1))
    f = body - np.abs(x - sway) + (0.16 + 0.34 * y) * n + (0.06 + 0.16 * y) * fine
    f = f - smooth(0.45, 1.0, y) * 0.42
    f = f - (1 - smooth(0, 0.14, u) * smooth(0, 0.14, 1 - u) * smooth(0, 0.05, 1 - y)) * 0.7
    rim = smooth(0.05, 0.025, f) * smooth(0.15, 0.4, noise(x * 2 + 3, y * 4 - rise, 0 * x, 0, 4, 0, seed + 29))
    return paint(f, grains(128, 256, seed + 40 + frame), 0.24, 0.24, rim * 0.9)


def stroke(seed=211):
    w, h = 2048, 256
    u, v = grid(w, h)
    y = v * 2 - 1
    x = u * 16
    wy = y + 0.20 * cloud(x * 0.5, y * 0.8 + 3, 0 * x, 8, 0, 0, seed, 2)
    n = cloud(x + 0.9 * wy, wy * 2.1 + 9, 0 * x, 16, 0, 0, seed + 7, 4, 0.55)
    teeth = 1.0 - np.abs(cloud(x + 1.6 * np.abs(wy), wy * 3.0, 0 * x, 16, 0, 0, seed + 17, 3, 0.5)) * 2.0
    f = 0.48 - np.abs(wy) + 0.38 * n + 0.16 * teeth
    f = f - smooth(0.80, 1.0, np.abs(y)) * 0.7
    line = np.abs(cloud(x * 0.5 + wy * 1.0, wy * 4.0 + 4, 0 * x, 8, 0, 0, seed + 27, 2, 0.4))
    hole = smooth(0.03, 0.015, line - 0.07 * smooth(0.1, 0.5, cloud(x, wy * 2 + 9, 0 * x, 16, 0, 0, seed + 31, 2)) + 0.035) * smooth(0.06, 0.18, f)
    rim = smooth(0.06, 0.03, f) * smooth(0.0, 0.25, noise(x, wy * 2, 0 * x, 16, 0, 0, seed + 37))
    return paint(f, grains(w, h, seed + 1), 0.30, 0.20, np.clip(hole + rim, 0, 1))


def shore(seed=311):
    w, h = 2048, 256
    u, v = grid(w, h)
    x = u * 16
    n = cloud(x, v * 1.6 + 2, 0 * x, 16, 0, 0, seed, 4, 0.55)
    teeth = 1.0 - np.abs(cloud(x + 0.6 * v, v * 0.9 + 5, 0 * x, 16, 0, 0, seed + 9, 3, 0.5)) * 2.0
    f = 0.46 - v + 0.30 * n + 0.16 * teeth
    f = np.maximum(f, 0.16 - v) - smooth(0.82, 1.0, v) * 0.7
    rim = smooth(0.05, 0.02, f) * smooth(0.05, 0.3, noise(x * 2, v * 3, 0 * x, 32, 0, 0, seed + 19))
    return paint(f, grains(w, h, seed + 1), 0.34, 0.20, rim)


def swell(seed=411):
    w, h = SIZE, 256
    u, v = grid(w, h)
    x, y = u * 8, v * 8
    bent = y + 0.55 * cloud(x, y * 0.5, 0 * x, 8, 4, 0, seed, 2)
    line = np.abs(noise(x, bent, 0 * x, 8, 8, 0, seed + 5))
    there = cloud(x * 2, y, 0 * x, 16, 8, 0, seed + 15, 2)
    grey = smooth(0.02, 0.0, line - 0.08 * smooth(-0.05, 0.5, there) + 0.010)
    return paint(0 * x + 1.0, grains(w, h, seed), 0.3, 0.0, grey)


def whirl(seed=911):
    """Its surface seen from over it: long grey swells going round and in toward the middle, drawn whole so that nothing is pinched there."""
    u, v = grid(1024, 1024)
    x, y = u * 2 - 1, v * 2 - 1
    r = np.hypot(x, y)
    turn = 4.4 * np.exp(-1.5 * r) - 1.0 * r  # the farther in the farther round: every shape is drawn out along the ring it is on
    a, b = x * np.cos(turn) - y * np.sin(turn) + 4.0, x * np.sin(turn) + y * np.cos(turn) + 4.0
    bent = b + 0.10 * cloud(a * 2.0, b * 2.0, 0 * x, 0, 0, 0, seed, 2)
    line = np.abs(noise(a * 3.4, bent * 3.4, 0 * x, 0, 0, 0, seed + 5))
    there = cloud(a * 5.0, b * 5.0, 0 * x, 0, 0, 0, seed + 15, 2)
    calm = smooth(0.03, 0.14, r)
    grey = smooth(0.014, 0.0, line - 0.050 * smooth(0.0, 0.5, there) * calm + 0.008) * calm
    return paint(0 * x + 1.0, grains(1024, 1024, seed), 0.3, 0.0, grey)


def twist(seed=511):
    """A twister's side: along x the way up it, its two torn sides at the top and the bottom, grey slashes round its body between them."""
    w, h = SIZE, 256
    u, v = grid(w, h)
    y = v * 2 - 1
    x = u * 16
    lean = x + 1.15 * np.sin(np.clip(y, -1, 1) * 1.45)  # (round it: steep at the sides, flat across the middle)
    n = cloud(lean, y * 1.3 + 9, 0 * x, 16, 0, 0, seed + 7, 4, 0.55)
    teeth = 1.0 - np.abs(cloud(x * 2 + 2.4 * np.abs(y), y * 1.4, 0 * x, 32, 0, 0, seed + 17, 2, 0.5)) * 2.2
    f = 0.60 - np.abs(y) + 0.26 * n + 0.17 * teeth
    f = f - smooth(0.84, 1.0, np.abs(y)) * 0.7
    line = np.abs(noise(lean * 2, y * 1.1 + 3, 0 * x, 32, 0, 0, seed + 27))
    there = cloud(lean, y * 1.6 + 5, 0 * x, 16, 0, 0, seed + 31, 2)
    grey = smooth(0.03, 0.0, line - 0.14 * smooth(0.0, 0.55, there) + 0.015) * smooth(0.05, 0.14, f)
    return paint(f, grains(w, h, seed + 1), 0.28, 0.20, grey)


def scrap(i, seed=611):
    u, v = grid(128, 128)
    x, y = u * 2 - 1, 1 - v * 2
    s = seed + i * 31
    n = cloud(x * 1.8 + i * 3.1, y * 1.8 + 2, 0 * x + i, 0, 0, 0, s, 3, 0.6)
    teeth = 1.0 - np.abs(cloud(x * 3.0 + y, y * 1.5 + i, 0 * x, 0, 0, 0, s + 7, 2)) * 2.0
    turn = i * 0.7
    a, b = x * np.cos(turn) + y * np.sin(turn), y * np.cos(turn) - x * np.sin(turn)
    f = 0.36 - np.hypot(a * 1.7, b * 0.75) + 0.30 * n + 0.14 * teeth
    f = f - smooth(0.7, 1.0, np.maximum(np.abs(x), np.abs(y))) * 0.9
    return paint(f, grains(128, 128, s + 1), 0.24, 0.15, smooth(0.06, 0.03, f) * 0.8)


def gloom():
    u, v = grid(128, 128)
    r = np.hypot(u * 2 - 1, v * 2 - 1)
    a = smooth(1.0, 0.0, r) ** 1.4
    return np.dstack([np.zeros((128, 128, 3)), a * 255.0])


def globe(seed=711):
    """The ball, perfectly round: nothing but its edge says that it is there."""
    u, v = grid(256, 256)
    x, y = u * 2 - 1, 1 - v * 2
    r = np.hypot(x, y)
    f = 0.72 - r
    light = smooth(0.030, 0.012, np.abs(f - 0.035)) * smooth(-0.1, 0.8, np.cos(np.arctan2(y, x) - 2.2))
    return paint(f, grains(256, 256, seed), 0.20, 0.30, light * 0.8)


def skin(fingers, seed=811):
    """The black hand: hardly a line on it, thin, where its edges and ({fingers}) its closed fingers catch the light."""
    w, h = (128, 128) if fingers else (256, 128)
    u, v = grid(w, h)
    wave = 0.018 * cloud(u * 3, v * 3, 0 * u, 0, 0, 0, seed, 2)
    worn = smooth(0.0, 0.25, cloud(u * 4 + 3, v * 4, 0 * u, 0, 0, 0, seed + 5, 2))
    edge = np.minimum(v, 1 - v) + wave
    line = smooth(0.016, 0.008, np.abs(edge - 0.045)) * worn
    if fingers:
        for at, long_ in ((0.27, 0.62), (0.5, 0.72), (0.73, 0.58)):
            thin = 0.012 * smooth(long_, 0.3, v)
            line = np.maximum(line, smooth(thin + 0.006, thin, np.abs(u - at + wave)) * smooth(0.10, 0.2, v) * smooth(long_, long_ - 0.1, v))
    return paint(0 * u + 1.0, grains(w, h, seed), 0.3, 0.0, line)


def main():
    sheet = np.zeros((HIGH, SIZE, 4))

    def put(tile, x, y):
        sheet[y:y + tile.shape[0], x:x + tile.shape[1]] = tile
    for i in range(16):
        put(puff(i), i % 8 * 256, i // 8 * 256)
        put(flame(i), i * 128, 768)
    for i in range(8):
        put(wheel(i), i * 256, 512)
        put(scrap(i), i * 128, 2048)
    put(stroke(), 0, 1024)
    put(shore(), 0, 1280)
    put(swell(), 0, 1536)
    put(twist(), 0, 1792)
    put(gloom(), 0, 2176)
    sheet[2176:2304, 128:256] = (0, 0, 0, 255)
    put(skin(True), 256, 2176)
    put(skin(False), 384, 2176)
    put(globe(), 1024, 2048)
    put(whirl(), 0, 2304)
    sheet = np.clip(np.round(sheet), 0, 255).astype(np.uint8)
    sheet[..., :3][sheet[..., 3] == 0] = 0
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    Image.fromarray(sheet, "RGBA").save(OUT, optimize=True)
    print("wrote", os.path.normpath(OUT), os.path.getsize(OUT) // 1024, "KB")


if __name__ == "__main__":
    main()
