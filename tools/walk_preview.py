#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""People walking and a crowd at their own sizes, drawn as the game draws them (client/npc/OwnBody's steps on the player model).

    java ... WalkDump > dump.txt; python3 tools/walk_preview.py dump.txt walks.png crowd.png
"""
import math
import sys

import numpy as np
from PIL import Image, ImageDraw

R = "src/main/resources/assets/hexhaki/textures/piece/npc/"
RAD = math.pi / 180.0


def rot(axis, a):
    c, s = math.cos(a), math.sin(a)
    m = np.eye(4)
    i, j = {"x": (1, 2), "y": (2, 0), "z": (0, 1)}[axis]
    m[i, i], m[j, j], m[i, j], m[j, i] = c, c, -s, s
    return m


def move(x, y, z):
    m = np.eye(4)
    m[:3, 3] = x, y, z
    return m


def size(x, y, z):
    return np.diag([x, y, z, 1.0])


def texels(skin, u, v, x, y, z, w, h, d, grow):
    """A box's texels as (corners, colour, normal), its sheet at (u, v), grown {grow} pixels."""
    k = skin.width // 64
    px = skin.load()
    gx, gy, gz = (w + 2 * grow) / w, (h + 2 * grow) / h, (d + 2 * grow) / d
    x, y, z = x - grow, y - grow, z - grow
    W, H, D = w * gx, h * gy, d * gz
    faces = [
        ((u + d, v + d, w, h), lambda a, b: (x + a * W, y + b * H, z), (0, 0, -1)),
        ((u + d + w + d, v + d, w, h), lambda a, b: (x + W - a * W, y + b * H, z + D), (0, 0, 1)),
        ((u, v + d, d, h), lambda a, b: (x, y + b * H, z + D - a * D), (-1, 0, 0)),
        ((u + d + w, v + d, d, h), lambda a, b: (x + W, y + b * H, z + a * D), (1, 0, 0)),
        ((u + d, v, w, d), lambda a, b: (x + a * W, y, z + D - b * D), (0, -1, 0)),
    ]
    for (fu, fv, fw, fh), at, n in faces:
        for j in range(fh * k):
            for i in range(fw * k):
                c = px[fu * k + i, fv * k + j]
                if c[3] < 100:
                    continue
                a0, a1, b0, b1 = i / (fw * k), (i + 1) / (fw * k), j / (fh * k), (j + 1) / (fh * k)
                yield [at(a0, b0), at(a1, b0), at(a1, b1), at(a0, b1)], c, n


def person(skin, build, walk, swing, amount, turn):
    """The texels of one person, posed: OwnBody.scale, then the model as OwnBody.limbs leaves it."""
    woman, tall, wide, shoulders, hips, chest = build
    p = walk
    m = rot("y", turn) @ size(1, -1, 1) @ np.eye(4)
    m = m @ move(0, -p[2] / 16, 0) @ rot("z", p[0] * RAD) @ rot("x", p[1] * RAD) @ size(wide, tall, wide) @ move(0, -1.501, 0) @ size(1 / 16, 1 / 16, 1 / 16)
    step = swing * 0.6662
    twist = p[3] * RAD
    parts = {"head": [0, 0, 0, p[9] * RAD, 0, p[10] * RAD, 1], "body": [0, 0, 0, 0, twist, 0, shoulders]}
    gather = min(1.0, abs(p[6]) / 30.0)
    for name, side, phase in (("right_arm", 1, math.pi), ("left_arm", -1, 0.0)):
        parts[name] = [-side * math.cos(twist) * 5 * shoulders, 2.5, side * math.sin(twist) * 5,
                       math.cos(step + phase) * amount * p[4] + p[6] * RAD, twist - side * (34 if p[6] < 0 else 0) * gather * RAD,
                       side * (0.05 + p[5] * RAD) - side * (24 if p[6] > 0 else 0) * gather * RAD, 1]
    for name, side, phase in (("right_leg", 1, 0.0), ("left_leg", -1, math.pi)):
        parts[name] = [-side * (1.9 + 2 * (hips - 1)), 12, 0, math.cos(step + phase) * 1.4 * amount * p[7], 0, side * p[8] * RAD, hips]
    boxes = {"head": ((0, 0), (32, 0), (-4, -8, -4, 8, 8, 8), 0.5), "body": ((16, 16), (16, 32), (-4, 0, -2, 8, 12, 4), 0.25),
             "right_arm": ((40, 16), (40, 32), (-2, -2, -2, 3, 12, 4), 0.25), "left_arm": ((32, 48), (48, 48), (-1, -2, -2, 3, 12, 4), 0.25),
             "right_leg": ((0, 16), (0, 32), (-2, 0, -2, 4, 12, 4), 0.25), "left_leg": ((16, 48), (0, 48), (-2, 0, -2, 4, 12, 4), 0.25)}
    for name, (x, y, z, ax, ay, az, sx) in parts.items():
        own = m @ move(x, y, z) @ rot("z", az) @ rot("y", ay) @ rot("x", ax) @ size(sx, 1, 1)
        inner, outer, box, grow = boxes[name]
        for (u, v), g in ((inner, 0.0), (outer, grow)):
            for corners, c, n in texels(skin, u, v, *box, g):
                q = (own @ np.array([list(k) + [1] for k in corners]).T)[:3].T
                normal = own[:3, :3] @ np.array(n)
                yield q, c, normal / np.linalg.norm(normal)


def draw(canvas, texel, cx, cy, scale):
    d = ImageDraw.Draw(canvas)
    for q, c, n in sorted(((q, c, n) for q, c, n in texel if n[2] < 0), key=lambda t: -t[0][:, 2].mean()):
        k = 0.72 + 0.28 * max(0.0, 0.5 * n[1] - 0.8 * n[2] + 0.2 * n[0])
        d.polygon([(cx - v[0] * scale, cy - v[1] * scale) for v in q], fill=tuple(min(255, int(x * k)) for x in c[:3]))


def main():
    walks, builds = {}, []
    for line in open(sys.argv[1]):
        t = line.split()
        if t and t[0] == "walk":
            walks.setdefault(t[1], []).append([float(v) for v in t[2:]])
        elif t and t[0] == "build":
            builds.append([t[1] == "true"] + [float(v) for v in t[2:]])
    names = ["civilian_24", "pirate_0", "civilian_26", "pirate_8", "civilian_7", "civilian_16", "pirate_3", "civilian_30", "civilian_31", "civilian_22"]
    cell = 118
    sheet = Image.new("RGB", (cell * 9 + 90, 150 * len(walks)), (74, 92, 108))
    for row, (name, poses) in enumerate(walks.items()):
        skin = Image.open(R + names[row % len(names)] + ".png").convert("RGBA")
        ImageDraw.Draw(sheet).text((6, row * 150 + 66), name, fill=(255, 255, 255))
        for i, col in enumerate((0, 1, 2, 3, 4, 5, 6)):
            v = poses[col]
            draw(sheet, person(skin, [False, 0.9375, 0.9375, 1, 1, 0], v[2:], v[0], v[1], -1.05), 140 + i * cell, row * 150 + 142, 66)
        for i, col in enumerate((0, 2)):
            v = poses[col]
            draw(sheet, person(skin, [False, 0.9375, 0.9375, 1, 1, 0], v[2:], v[0], v[1], 0.0), 140 + (7 + i) * cell, row * 150 + 142, 66)
    sheet.save(sys.argv[2])
    crowd = Image.new("RGB", (len(builds) * 100 + 40, 320), (58, 78, 98))
    still = [0.0] * 4 + [1, 0, 0, 1, 0, 0, 0, 0]
    men, women = [20, 21, 22, 23, 24, 25, 0, 6], [26, 27, 28, 29, 30, 31, 7, 11]
    for i, b in enumerate(builds):
        skin = Image.open(R + f"civilian_{(women if b[0] else men)[i // 2]}.png").convert("RGBA")
        draw(crowd, person(skin, b, still, 0, 0, -0.35), 70 + i * 100, 300, 138)
    crowd.save(sys.argv[3])


if __name__ == "__main__":
    main()
