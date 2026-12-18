#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The clash cut-in's portrait off-game (client/haki/ClashPortrait.skin): the player model of a skin's build (wide or slim), both
layers, set in the portrait's stances (STANCE_DARK, STANCE_FRIENDLY, TURN_DARK, TURN_FRIENDLY, read from the Java source), painted with
the skin as the game paints it, lit as the inventory lights a figure (Lighting.setupForEntityInInventory's two lights over 0.4).

Writes two figures for tools/preview/CutInPreview (480 x 480, 12 pixels to a model pixel, the feet at 408, the head's top at 24):
  python3 tools/portrait_preview.py out-dir [skin.png] [slim]
out-dir/friendly.png, out-dir/dark.png, and out-dir/portraits.png (both side by side over a grey card).
"""
import math
import re
import sys
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
SOURCE = ROOT / "src/main/java/com/hexhaki/piece/client/haki/ClashPortrait.java"
SIZE, UNIT, FEET = 480, 12.0, 408.0


def constants():
    text = SOURCE.read_text()

    def floats(name):
        body = re.search(name + r"\s*=\s*\{(.*?)\};", text, re.S).group(1)
        return [float(v.strip().rstrip("F")) for v in body.split(",")]

    def one(name):
        return float(re.search(name + r"\s*=\s*(-?[\d.]+)F", text).group(1))

    return {"dark": floats("STANCE_DARK"), "friendly": floats("STANCE_FRIENDLY"), "turn_dark": one("TURN_DARK"),
            "turn_friendly": one("TURN_FRIENDLY")}


def box(x0, y0, z0, w, h, d, u, v, grow=0.0):
    """vanilla's ModelPart.Cube: six faces of a box at (x0, y0, z0) of w x h x d (in its part's frame), its texture from (u, v)."""
    x1, y1, z1 = x0 + w + grow, y0 + h + grow, z0 + d + grow
    x0, y0, z0 = x0 - grow, y0 - grow, z0 - grow
    faces = [
        ([(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0)], (u + d, v + d, u + d + w, v + d + h)),
        ([(x1, y0, z1), (x0, y0, z1), (x0, y1, z1), (x1, y1, z1)], (u + d + w + d, v + d, u + d + w + d + w, v + d + h)),
        ([(x0, y0, z1), (x0, y0, z0), (x0, y1, z0), (x0, y1, z1)], (u, v + d, u + d, v + d + h)),
        ([(x1, y0, z0), (x1, y0, z1), (x1, y1, z1), (x1, y1, z0)], (u + d + w, v + d, u + d + w + d, v + d + h)),
        ([(x0, y0, z1), (x1, y0, z1), (x1, y0, z0), (x0, y0, z0)], (u + d, v, u + d + w, v + d)),
        ([(x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1)], (u + d + w, v, u + d + w + w, v + d)),
    ]
    return [(c, [(a, b), (cc, b), (cc, e), (a, e)]) for c, (a, b, cc, e) in faces]


def rotate(p, xr, yr, zr):
    """ModelPart.translateAndRotate's turn: rotationZYX(z, y, x), the x turn first."""
    x, y, z = p
    c, s = math.cos(xr), math.sin(xr)
    y, z = y * c - z * s, y * s + z * c
    c, s = math.cos(yr), math.sin(yr)
    x, z = x * c + z * s, -x * s + z * c
    c, s = math.cos(zr), math.sin(zr)
    x, y = x * c - y * s, x * s + y * c
    return x, y, z


def parts(stance, slim):
    """PlayerModel's parts in ClashPortrait.pose's places: (pivot, turn, boxes)."""
    arm_w, arm_y = (3, 2.5) if slim else (4, 2.0)
    s = stance
    return [
        ((0, 0, 0), (s[0], s[1], 0), box(-4, -8, -4, 8, 8, 8, 0, 0) + box(-4, -8, -4, 8, 8, 8, 32, 0, 0.5)),
        ((0, 0, 0), (0, 0, 0), box(-4, 0, -2, 8, 12, 4, 16, 16) + box(-4, 0, -2, 8, 12, 4, 16, 32, 0.25)),
        ((-5, arm_y, 0), (s[2], 0, s[3]),
         box(-arm_w + 1, -2, -2, arm_w, 12, 4, 40, 16) + box(-arm_w + 1, -2, -2, arm_w, 12, 4, 40, 32, 0.25)),
        ((5, arm_y, 0), (s[4], 0, s[5]), box(-1, -2, -2, arm_w, 12, 4, 32, 48) + box(-1, -2, -2, arm_w, 12, 4, 48, 48, 0.25)),
        ((-1.9, 12, 0), (s[6], 0, s[7]), box(-2, 0, -2, 4, 12, 4, 0, 16) + box(-2, 0, -2, 4, 12, 4, 0, 32, 0.25)),
        ((1.9, 12, 0), (s[8], 0, s[9]), box(-2, 0, -2, 4, 12, 4, 16, 48) + box(-2, 0, -2, 4, 12, 4, 0, 48, 0.25)),
    ]


# Lighting.setupForEntityInInventory's two lights in the screen's frame (x right, y down, z away from the viewer)
LIGHTS = [tuple(a / math.sqrt(0.04 + 1 + 1) for a in (0.2, -1.0, -1.0)), tuple(a / math.sqrt(0.04 + 1) for a in (-0.2, -1.0, 0.0))]


def render(skin, stance, turn_deg, slim, cells=8):
    img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img, "RGBA")
    tw, th = skin.size
    k = tw / 64.0
    b = math.radians(turn_deg)
    out = []
    for pivot, turn, faces in parts(stance, slim):
        def place(p):
            q = rotate(p, *turn)
            q = (q[0] + pivot[0], q[1] + pivot[1], q[2] + pivot[2])
            # the whole body turned off square to the viewer (the pose's YP turn, carried into the model's frame)
            return rotate(q, 0.0, b, 0.0)

        for corners, uvs in faces:
            a, bb, c, d = corners
            for i in range(cells):
                for j in range(cells):
                    s0, s1, t0, t1 = i / cells, (i + 1) / cells, j / cells, (j + 1) / cells
                    pts = []
                    for s, t in ((s0, t0), (s1, t0), (s1, t1), (s0, t1)):
                        top = [a[n] + (bb[n] - a[n]) * s for n in range(3)]
                        bot = [d[n] + (c[n] - d[n]) * s for n in range(3)]
                        pts.append(place(tuple(top[n] + (bot[n] - top[n]) * t for n in range(3))))
                    sm, tm = (s0 + s1) / 2, (t0 + t1) / 2
                    ut = uvs[0][0] + (uvs[1][0] - uvs[0][0]) * sm
                    ub = uvs[3][0] + (uvs[2][0] - uvs[3][0]) * sm
                    vt = uvs[0][1] + (uvs[1][1] - uvs[0][1]) * sm
                    vb = uvs[3][1] + (uvs[2][1] - uvs[3][1]) * sm
                    u, v = ut + (ub - ut) * tm, vt + (vb - vt) * tm
                    px = skin.getpixel((min(tw - 1, max(0, int(u * k))), min(th - 1, max(0, int(v * k)))))
                    if px[3] < 26:  # the cutout's own cut (alpha under 0.1)
                        continue
                    e1 = [pts[1][n] - pts[0][n] for n in range(3)]
                    e2 = [pts[3][n] - pts[0][n] for n in range(3)]
                    nrm = (e1[1] * e2[2] - e1[2] * e2[1], e1[2] * e2[0] - e1[0] * e2[2], e1[0] * e2[1] - e1[1] * e2[0])
                    nl = math.sqrt(sum(q * q for q in nrm)) or 1.0
                    nrm = tuple(q / nl for q in nrm)
                    if nrm[2] > 0:
                        nrm = tuple(-q for q in nrm)  # no culling: a face seen from behind lit as its other side
                    shade = min(1.0, 0.4 + 0.6 * sum(max(0.0, sum(nrm[n] * L[n] for n in range(3))) for L in LIGHTS))
                    colour = tuple(int(px[n] * shade) for n in range(3)) + (255,)
                    depth = sum(p[2] for p in pts) / 4
                    poly = [(SIZE / 2 + p[0] * UNIT, FEET + (p[1] - 24.0) * UNIT) for p in pts]
                    out.append((depth, poly, colour))
    for depth, poly, colour in sorted(out, key=lambda e: -e[0]):
        draw.polygon(poly, fill=colour)
    return img


def main():
    out = Path(sys.argv[1])
    out.mkdir(parents=True, exist_ok=True)
    skin_path = sys.argv[2] if len(sys.argv) > 2 else ROOT / "src/main/resources/assets/hexhaki/textures/piece/npc/civilian_5.png"
    slim = len(sys.argv) > 3 and sys.argv[3] == "slim"
    skin = Image.open(skin_path).convert("RGBA")
    k = constants()
    friendly = render(skin, k["friendly"], k["turn_friendly"], slim)
    dark = render(skin, k["dark"], k["turn_dark"], slim)
    friendly.save(out / "friendly.png")
    dark.save(out / "dark.png")
    card = Image.new("RGBA", (SIZE * 2, SIZE), (70, 74, 82, 255))
    card.alpha_composite(friendly, (0, 0))
    card.alpha_composite(dark, (SIZE, 0))
    card.save(out / "portraits.png")
    print(out / "portraits.png")


if __name__ == "__main__":
    main()
