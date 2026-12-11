#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.3.7: the Block Homies off-game (soru/BlockHomieMesh through tools/preview/BlockHomieDump.java): its body the block's own textures
(per side), its limbs cut from the block's particle texture, its face from the face sheet, lit as Minecraft lights entities (two lights,
ambient), z-buffered, crisp. A contact sheet: one row per block, one column per frame.

Usage: python3 tools/block_homie_preview.py --classes <compile of src/main/java> --textures <folder of vanilla block pngs> out.png
         --blocks dirt,stone,... --frames "label:age,walk,speed,punch,left,hurt;..." [--seed N] [--view front|side|back|three]
The textures are Minecraft's (not in the repository): dirt.png, stone.png, ... in the folder given.
"""
import math
import os
import subprocess
import sys

import numpy as np
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
FACE = os.path.join(ROOT, "src/main/resources/assets/hexhaki/textures/piece/soru/block_homie_face.png")
W, H = 260, 300

# block name -> (down, up, side, particle, tint of up, pale face)
BLOCKS = {
    "dirt": ("dirt", "dirt", "dirt", "dirt", None, False),
    "stone": ("stone", "stone", "stone", "stone", None, False),
    "sand": ("sand", "sand", "sand", "sand", None, False),
    "grass": ("dirt", "grass_block_top", "grass_block_side", "dirt", (124, 189, 107), False),
    "oak_log": ("oak_log_top", "oak_log_top", "oak_log", "oak_log", None, False),
    "cobblestone": ("cobblestone", "cobblestone", "cobblestone", "cobblestone", None, False),
    "obsidian": ("obsidian", "obsidian", "obsidian", "obsidian", None, True),
    "oak_planks": ("oak_planks", "oak_planks", "oak_planks", "oak_planks", None, False),
    "gold_block": ("gold_block", "gold_block", "gold_block", "gold_block", None, False),
}
LIGHTS = [np.array(v) / np.linalg.norm(v) for v in ((0.2, 1.0, -0.7), (-0.2, 1.0, 0.7))]


def compiled(classes):
    out = os.path.join(classes, "..", "homie_preview")
    os.makedirs(out, exist_ok=True)
    subprocess.run(["javac", "-proc:none", "-cp", classes, "-d", out, os.path.join(ROOT, "tools", "preview", "BlockHomieDump.java")],
                   check=True, capture_output=True)
    return out + os.pathsep + classes


def dump(cp, f, seed, pale):
    age, walk, speed, punch, left, hurt = f
    text = subprocess.run(["java", "-cp", cp, "BlockHomieDump", str(age), str(walk), str(speed), str(punch), str(int(left)), str(hurt),
                           str(seed), "1" if pale else "0"], check=True, capture_output=True, text=True).stdout
    quads = []
    for line in text.splitlines():
        v = line.split()
        part = int(v[0])
        nums = [float(x) for x in v[1:]]
        quads.append((part, np.array(nums[:12]).reshape(4, 3), np.array(nums[12:20]).reshape(4, 2), np.array(nums[20:23])))
    return quads


def camera(view):
    target = np.array([0.0, 0.62, 0.0])
    eye = {"front": (0.0, 1.0, 3.2), "three": (1.9, 1.25, 2.6), "side": (3.2, 0.9, 0.0), "back": (-1.6, 1.2, -2.8),
           "high": (1.4, 2.6, 2.2)}[view]
    eye = np.array(eye, float)
    f = target - eye
    f /= np.linalg.norm(f)
    r = np.cross(f, [0, 1, 0])
    r /= np.linalg.norm(r)
    return eye, f, r, np.cross(r, f)


def project(cam, p):
    eye, f, r, u = cam
    q = p - eye
    z = q @ f
    k = (H / 2) / math.tan(math.radians(24))
    return np.array([W / 2 + (q @ r) * k / z, H * 0.56 - (q @ u) * k / z, z])


def load(textures, name, tint=None):
    img = np.asarray(Image.open(os.path.join(textures, name + ".png")).convert("RGBA")).astype(float) / 255.0
    img = img[:16]  # an animated texture's first frame
    if tint is not None:
        img = img.copy()
        img[..., :3] *= np.array(tint) / 255.0
    return img


def raster(color, depth, cam, quad, tex, uv_scale, shade, blend=False):
    pts = np.array([project(cam, p) for p in quad[1]])
    if (pts[:, 2] <= 0.05).any():
        return
    uv = quad[2] * uv_scale
    for tri in ((0, 1, 2), (0, 2, 3)):
        p = pts[list(tri)]
        t = uv[list(tri)]
        xs, ys = p[:, 0], p[:, 1]
        x0, x1 = int(max(0, math.floor(xs.min()))), int(min(W - 1, math.ceil(xs.max())))
        y0, y1 = int(max(0, math.floor(ys.min()))), int(min(H - 1, math.ceil(ys.max())))
        if x1 < x0 or y1 < y0:
            continue
        (ax, ay), (bx, by), (cx, cy) = p[0, :2], p[1, :2], p[2, :2]
        den = (by - cy) * (ax - cx) + (cx - bx) * (ay - cy)
        if abs(den) < 1e-9:
            continue
        gx, gy = np.meshgrid(np.arange(x0, x1 + 1) + 0.5, np.arange(y0, y1 + 1) + 0.5)
        w0 = ((by - cy) * (gx - cx) + (cx - bx) * (gy - cy)) / den
        w1 = ((cy - ay) * (gx - cx) + (ax - cx) * (gy - cy)) / den
        w2 = 1 - w0 - w1
        inside = (w0 >= -1e-6) & (w1 >= -1e-6) & (w2 >= -1e-6)
        if not inside.any():
            continue
        # perspective-correct uv and depth
        iz = w0 / p[0, 2] + w1 / p[1, 2] + w2 / p[2, 2]
        z = 1.0 / np.maximum(iz, 1e-9)
        u = (w0 * t[0, 0] / p[0, 2] + w1 * t[1, 0] / p[1, 2] + w2 * t[2, 0] / p[2, 2]) * z
        v = (w0 * t[0, 1] / p[0, 2] + w1 * t[1, 1] / p[1, 2] + w2 * t[2, 1] / p[2, 2]) * z
        th, tw = tex.shape[:2]
        iu = np.clip(np.floor(u).astype(int), 0, tw - 1)
        iv = np.clip(np.floor(v).astype(int), 0, th - 1)
        c = tex[iv, iu]
        ys_, xs_ = np.nonzero(inside)
        for yy, xx in zip(ys_, xs_):
            px, py = x0 + xx, y0 + yy
            a = c[yy, xx, 3]
            if a < 0.1:
                continue
            zz = z[yy, xx]
            if blend:
                if zz > depth[py, px] + 0.02:
                    continue
                color[py, px] = color[py, px] * (1 - a) + c[yy, xx, :3] * shade * a
            else:
                if zz >= depth[py, px]:
                    continue
                depth[py, px] = zz
                color[py, px] = c[yy, xx, :3] * shade


def render(quads, block, textures, cam, faces):
    down, up, side, particle, tint, pale = BLOCKS[block]
    sides = [load(textures, down), load(textures, up, tint), load(textures, side), load(textures, side), load(textures, side),
             load(textures, side)]
    limb = load(textures, particle)
    color = np.zeros((H, W, 3))
    color[:] = np.array([0.62, 0.74, 0.86])
    # the ground, a grass-ish floor with a soft shadow under it
    depth = np.full((H, W), np.inf)
    gy = np.arange(H)[:, None]
    # the ground itself (y 0), so a foot that sinks into it is hidden as in game
    ground = (0, np.array([[-1.4, 0.0, 1.4], [1.4, 0.0, 1.4], [1.4, 0.0, -1.4], [-1.4, 0.0, -1.4]]), np.zeros((4, 2)), np.array([0, 1, 0]))
    raster(color, depth, cam, ground, np.array([[[0.42, 0.55, 0.33, 1.0]]]), 1.0, 1.0)
    later = []
    for q in quads:
        part, xyz, uv, n = q
        shade = min(1.0, 0.4 + 0.6 * sum(max(0.0, float(n @ l)) for l in LIGHTS))
        if part == 1:
            later.append((q, shade))
            continue
        if part >= 2:
            raster(color, depth, cam, q, sides[part - 2], 1.0, shade)
        else:
            raster(color, depth, cam, q, limb, 1.0, shade * 0.82)  # BlockHomieMesh.LIMB_SHADE
    for q, shade in later:
        raster(color, depth, cam, q, faces, 64.0, shade, blend=True)
    return Image.fromarray((np.clip(color, 0, 1) * 255).astype(np.uint8))


def main():
    args = sys.argv[1:]
    opt = {}
    pos = []
    i = 0
    while i < len(args):
        if args[i].startswith("--"):
            opt[args[i][2:]] = args[i + 1]
            i += 2
        else:
            pos.append(args[i])
            i += 1
    cp = compiled(opt["classes"])
    textures = opt["textures"]
    blocks = opt.get("blocks", "dirt").split(",")
    seed = int(opt.get("seed", "3"))
    views = opt.get("view", "three").split(",")
    frames = []
    for spec in opt["frames"].split(";"):
        label, nums = spec.split(":")
        v = [float(x) for x in nums.split(",")]
        frames.append((label, (v[0], v[1], v[2], v[3], v[4] != 0, v[5])))
    faces = np.asarray(Image.open(FACE).convert("RGBA")).astype(float) / 255.0
    rows = [(b, view) for b in blocks for view in views]
    sheet = Image.new("RGB", (W * len(frames), (H + 16) * len(rows)), (30, 30, 36))
    d = ImageDraw.Draw(sheet)
    for r, (block, view) in enumerate(rows):
        cam = camera(view)
        for c, (label, f) in enumerate(frames):
            quads = dump(cp, f, seed, BLOCKS[block][5])
            img = render(quads, block, textures, cam, faces)
            sheet.paste(img, (c * W, r * (H + 16) + 16))
            d.text((c * W + 4, r * (H + 16) + 2), "%s %s %s" % (block, view, label), fill=(230, 230, 230))
    sheet.save(pos[0])
    print("wrote", pos[0])


if __name__ == "__main__":
    main()
