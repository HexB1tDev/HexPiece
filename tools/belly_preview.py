#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.2.0: the pregnant belly off-game (the owner: "We're gonna have the same belly model whenever you get pregnant"): a woman's body as
the game draws it (vanilla's slim player model: head, torso, arms, legs, each with the skin's second layer), her bust
(client/render/FemaleFigure.bust, FemaleBody's numbers) and her belly (FemaleFigure.belly: HexGhoul's profile, BELLY_PROFILE and
family/Pregnancy.BELLY_OUT, both read from the Java sources), painted with her own skin as the game paints them (the torso front's
pixels across, the rows down the torso). Each face is cut into small cells, each cell lit by its normal, drawn far to near.

  python3 tools/belly_preview.py out.png [skin.png] [swell ...]
  python3 tools/belly_preview.py out.png children      (every child's skin on its body)
"""
import math
import re
import sys
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT / "src" / "main" / "java" / "com" / "hexhaki" / "piece"


def java_float(path, name):
    m = re.search(name + r"\s*=\s*(-?[\d.]+)F", (SRC / path).read_text())
    return float(m.group(1))


def belly_profile():
    text = (SRC / "FemaleBody.java").read_text()
    body = re.search(r"BELLY_PROFILE = \{(.*?)\};", text, re.S).group(1)
    return [(float(a), float(b)) for a, b in re.findall(r"\{(-?[\d.]+)F, (-?[\d.]+)F\}", body)]


def bust_part(name):
    text = (SRC / "FemaleBody.java").read_text()
    return [(float(a), float(b)) for a, b in re.findall(r"\{(-?[\d.]+)F, (-?[\d.]+)F\}", re.search(name + r" = \{(.*?)\};", text).group(1))]


BELLY_OUT = java_float("family/Pregnancy.java", "BELLY_OUT")
BUST = {k: java_float("FemaleBody.java", k) for k in ("BUST_TOP", "BUST_TIP", "BUST_BOTTOM", "BUST_FRONT", "BUST_OUT")}
PROFILE = belly_profile()


class Face:
    def __init__(self, corners, uvs, tex):
        self.corners = corners  # 4 x (x, y, z) model pixels, y down
        self.uvs = uvs  # 4 x (u, v) in 64ths
        self.tex = tex


def box(x0, y0, z0, w, h, d, u, v, grow=0.0, slim_w=None):
    """vanilla's ModelPart.Cube: six faces of a box at (x0, y0, z0) of w x h x d, its texture laid out from (u, v)."""
    x1, y1, z1 = x0 + w + grow, y0 + h + grow, z0 + d + grow
    x0, y0, z0 = x0 - grow, y0 - grow, z0 - grow
    faces = []
    # each: corners (in order), texture rectangle (u0, v0, u1, v1)
    faces.append(([(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0)], (u + d, v + d, u + d + w, v + d + h)))  # front (-z)
    faces.append(([(x1, y0, z1), (x0, y0, z1), (x0, y1, z1), (x1, y1, z1)], (u + d + w + d, v + d, u + d + w + d + w, v + d + h)))  # back
    faces.append(([(x0, y0, z1), (x0, y0, z0), (x0, y1, z0), (x0, y1, z1)], (u, v + d, u + d, v + d + h)))  # right side (-x)
    faces.append(([(x1, y0, z0), (x1, y0, z1), (x1, y1, z1), (x1, y1, z0)], (u + d + w, v + d, u + d + w + d, v + d + h)))  # left side
    faces.append(([(x0, y0, z1), (x1, y0, z1), (x1, y0, z0), (x0, y0, z0)], (u + d, v, u + d + w, v + d)))  # top
    faces.append(([(x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1)], (u + d + w, v, u + d + w + w, v + d)))  # bottom
    out = []
    for corners, (a, b, c, e) in faces:
        out.append((corners, [(a, b), (c, b), (c, e), (a, e)]))
    return out


def figure_quad(corners, v0, nx):
    """FemaleFigure.quad's own texturing: across the torso front, down its rows."""
    uvs = []
    for x, y, z in corners:
        across = max(-4.0, min(4.0, x))
        u = 24.0 + across - (math.copysign(0.25, across) if nx != 0.0 else 0.0)
        uvs.append((u, v0 + y))
    return uvs


def bust(jacket):
    grow = 0.25 if jacket else 0.0
    x0, x1 = -4.0 - grow, 4.0 + grow
    top, tip, bottom = BUST["BUST_TOP"], BUST["BUST_TIP"], BUST["BUST_BOTTOM"]
    front, deep = BUST["BUST_FRONT"] - grow, BUST["BUST_FRONT"] - BUST["BUST_OUT"]
    v0 = 36.0 if jacket else 20.0
    points = [(top, 0.0)] + [(top + (tip - top) * a, b) for a, b in bust_part("BUST_OVER")]
    points += [(tip + (bottom - tip) * a, b) for a, b in bust_part("BUST_UNDER")] + [(bottom, 0.0)]
    quads = []
    for (ya, fa), (yb, fb) in zip(points, points[1:]):
        za, zb = front - fa * deep, front - fb * deep
        quads.append(([(x0, ya, za), (x1, ya, za), (x1, yb, zb), (x0, yb, zb)], 0.0))
        for x in (x0, x1):
            quads.append(([(x, ya, front), (x, ya, za), (x, yb, zb), (x, yb, front)], math.copysign(1.0, x)))
    return [(c, figure_quad(c, v0, nx)) for c, nx in quads]


def belly(swell, jacket):
    if swell <= 0.01:
        return []
    grow = 0.25 if jacket else 0.0
    x0, x1 = -3.6 - grow, 3.6 + grow
    front = -2.0 - grow
    out = BELLY_OUT * swell
    v0 = 36.0 if jacket else 20.0
    quads = []
    for i in range(len(PROFILE) - 1):
        ya, fa = PROFILE[i]
        yb, fb = PROFILE[i + 1]
        za = front - fa * out - (grow if fa > 0 else 0.0)
        zb = front - fb * out - (grow if fb > 0 else 0.0)
        quads.append(([(x0, ya, za), (x1, ya, za), (x1, yb, zb), (x0, yb, zb)], 0.0))
        for x in (x0, x1):
            quads.append(([(x, ya, front), (x, ya, za), (x, yb, zb), (x, yb, front)], math.copysign(1.0, x)))
    return [(c, figure_quad(c, v0, nx)) for c, nx in quads]


def body(swell, near_arm=True, child=False):
    """Her body in model pixels (the torso's top at y 0): vanilla's slim player model with the second layer, the bust, the belly
    (without her arms, to see her belly's profile from the side)."""
    parts = []
    parts += box(-4, -8, -4, 8, 8, 8, 0, 0) + box(-4, -8, -4, 8, 8, 8, 32, 0, 0.5)
    parts += box(-4, 0, -2, 8, 12, 4, 16, 16) + box(-4, 0, -2, 8, 12, 4, 16, 32, 0.25)
    arm = 4 if child else 3
    if near_arm:
        parts += box(-4 - arm, 0, -2, arm, 12, 4, 40, 16) + box(-4 - arm, 0, -2, arm, 12, 4, 40, 32, 0.25)
        parts += box(4, 0, -2, arm, 12, 4, 32, 48) + box(4, 0, -2, arm, 12, 4, 48, 48, 0.25)
    parts += box(-3.9, 12, -2, 4, 12, 4, 0, 16) + box(-3.9, 12, -2, 4, 12, 4, 0, 32, 0.25)
    parts += box(-0.1, 12, -2, 4, 12, 4, 16, 48) + box(-0.1, 12, -2, 4, 12, 4, 0, 48, 0.25)
    if not child:
        parts += bust(False) + bust(True) + belly(swell, False) + belly(swell, True)
    return parts


def render(skin, swell, yaw, size=360, cells=10, near_arm=True, zoom=1.0, child=False):
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img, "RGBA")
    scale = size / 40.0 * zoom
    cy, sy = math.cos(math.radians(yaw)), math.sin(math.radians(yaw))
    pitch = math.radians(-12)
    cp, sp = math.cos(pitch), math.sin(pitch)
    light = (-0.4, -0.7, -0.6)
    ll = math.sqrt(sum(a * a for a in light))
    light = tuple(a / ll for a in light)
    tw, th = skin.size
    k = tw / 64.0

    def view(p):
        x, y, z = p
        x, z = x * cy - z * sy, x * sy + z * cy
        y, z = y * cp - z * sp, y * sp + z * cp
        return x, y, z

    cells_out = []
    for corners, uvs in body(swell, near_arm, child):
        a, b, c, d = corners
        for i in range(cells):
            for j in range(cells):
                s0, s1, t0, t1 = i / cells, (i + 1) / cells, j / cells, (j + 1) / cells
                pts = []
                for s, t in ((s0, t0), (s1, t0), (s1, t1), (s0, t1)):
                    top = [a[n] + (b[n] - a[n]) * s for n in range(3)]
                    bot = [d[n] + (c[n] - d[n]) * s for n in range(3)]
                    pts.append(tuple(top[n] + (bot[n] - top[n]) * t for n in range(3)))
                sm, tm = (s0 + s1) / 2, (t0 + t1) / 2
                ut = uvs[0][0] + (uvs[1][0] - uvs[0][0]) * sm
                ub = uvs[3][0] + (uvs[2][0] - uvs[3][0]) * sm
                vt = uvs[0][1] + (uvs[1][1] - uvs[0][1]) * sm
                vb = uvs[3][1] + (uvs[2][1] - uvs[3][1]) * sm
                u, v = ut + (ub - ut) * tm, vt + (vb - vt) * tm
                px = skin.getpixel((min(tw - 1, max(0, int(u * k))), min(th - 1, max(0, int(v * k)))))
                if px[3] < 128:
                    continue
                vp = [view(p) for p in pts]
                e1 = [vp[1][n] - vp[0][n] for n in range(3)]
                e2 = [vp[3][n] - vp[0][n] for n in range(3)]
                nrm = (e1[1] * e2[2] - e1[2] * e2[1], e1[2] * e2[0] - e1[0] * e2[2], e1[0] * e2[1] - e1[1] * e2[0])
                nl = math.sqrt(sum(q * q for q in nrm)) or 1.0
                nrm = tuple(q / nl for q in nrm)
                if nrm[2] > 0:
                    nrm = tuple(-q for q in nrm)  # both faces, as cutout
                shade = 0.55 + 0.45 * max(0.0, sum(nrm[n] * light[n] for n in range(3)))
                colour = tuple(int(px[n] * shade) for n in range(3)) + (255,)
                depth = sum(p[2] for p in vp) / 4
                poly = [(size / 2 + p[0] * scale, size * 0.55 + (p[1] - 4 - (zoom - 1) * 4) * scale) for p in vp]
                cells_out.append((depth, poly, colour))
    for depth, poly, colour in sorted(cells_out, key=lambda e: -e[0]):
        draw.polygon(poly, fill=colour)
    return img


def children(out):
    """4.2.0: every child's skin (textures/piece/npc/child_<n>.png) on the wide-armed body, from the front and turned."""
    tile = 240
    sheet = Image.new("RGBA", (tile * 6, tile * 2), (40, 46, 58, 255))
    for n in range(12):
        skin = Image.open(ROOT / f"src/main/resources/assets/hexhaki/textures/piece/npc/child_{n}.png").convert("RGBA")
        sheet.alpha_composite(render(skin, 0.0, -25 if n % 2 == 0 else 25, tile, child=True), ((n % 6) * tile, (n // 6) * tile))
    sheet.save(out)
    print(f"children: {out}")


def main():
    out = sys.argv[1]
    if len(sys.argv) > 2 and sys.argv[2] == "children":
        children(out)
        return
    skin = Image.open(sys.argv[2] if len(sys.argv) > 2 else ROOT / "src/main/resources/assets/hexhaki/textures/piece/npc/civilian_5.png").convert("RGBA")
    swells = [float(a) for a in sys.argv[3:]] or [0.0, 0.5, 1.0]
    tile = 360
    sheet = Image.new("RGBA", (tile * len(swells), tile * 3), (40, 46, 58, 255))
    for i, swell in enumerate(swells):
        sheet.alpha_composite(render(skin, swell, -35, tile), (i * tile, 0))
        sheet.alpha_composite(render(skin, swell, -90, tile, near_arm=False, zoom=2.0), (i * tile, tile))
        sheet.alpha_composite(render(skin, swell, -20, tile, zoom=2.0), (i * tile, tile * 2))
    d = ImageDraw.Draw(sheet)
    for i, swell in enumerate(swells):
        d.text((i * tile + 8, 6), f"belly {swell:.2f}", fill=(230, 230, 230, 255))
    sheet.save(out)
    print(f"belly profile {PROFILE}, out {BELLY_OUT}: {out}")


if __name__ == "__main__":
    main()
