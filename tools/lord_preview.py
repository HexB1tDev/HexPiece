#!/usr/bin/env python3
"""4.2.4: the Lord of the Coast as the game places it (tools/preview/LordDump.java runs lord/LordPose: the owner's rig, their animations
mixed as client/npc/LordRenderer mixes them, placed in the entity's frame), drawn flat-shaded with its texture beside its box (yellow)
and a player (1.8 blocks, blue) for its size, the jaws' point (red) where the server bites from. Run python3 build.py first.

Usage: python3 tools/lord_preview.py OUT.png
"""
import os
import struct
import subprocess
import sys

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import lord_bake as lb  # noqa: E402
import lord_view as lv  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
WIDTH, HEIGHT = 10.0, 7.0  # the box (lord/LordRules: 4.2.5)


def dump(args, out):
    classes = os.path.join(ROOT, "build", "classes")
    preview = os.path.join(ROOT, "build", "preview")
    os.makedirs(preview, exist_ok=True)
    subprocess.run(["javac", "-nowarn", "-cp", classes, "-d", preview, os.path.join(ROOT, "tools", "preview", "LordDump.java")], check=True,
                   stderr=subprocess.DEVNULL)
    subprocess.run(["java", "-cp", preview + os.pathsep + classes, "LordDump", out] + [str(x) for x in args], check=True, cwd=ROOT,
                   stderr=subprocess.DEVNULL)
    data = open(out, "rb").read()
    n = struct.unpack(">i", data[:4])[0]
    pts = np.frombuffer(data[4:4 + n * 12], dtype=">f4").reshape(n, 3).astype(float)
    mouth = np.frombuffer(data[4 + n * 12:4 + n * 12 + 12], dtype=">f4").astype(float)
    return pts, mouth


class Game:
    """The baked mesh's triangles and uvs (the game's own vertices) for the flat renderer."""

    def __init__(self, variant=0):
        rig = lv.Rig()
        points, norm, uv, weights, tris, parts = lb.bake_mesh(rig)
        self.tris = tris
        self.uvs = uv[tris] * np.array([rig.tw, rig.th])
        self.tw, self.th = rig.tw, rig.th
        self.texture = np.asarray(Image.open(os.path.join(ROOT, "src/main/resources/assets/hexhaki/textures/piece/lord/lord_%d.png" % variant))
                                  .convert("RGBA")).astype(np.float32) / 255.0
        self.part = ["x"] * len(tris)


def boxes(view_cam):
    pass


def render(game, pts, mouth, view, size=(520, 360), span=None):
    yaw, pitch = lv.VIEWS[view]
    a, b = np.radians(yaw), np.radians(pitch)
    ry = np.array([[np.cos(a), 0, np.sin(a)], [0, 1, 0], [-np.sin(a), 0, np.cos(a)]])
    rx = np.array([[1, 0, 0], [0, np.cos(b), -np.sin(b)], [0, np.sin(b), np.cos(b)]])
    cam = rx @ ry
    # the box and a player beside it (the player 3 blocks to its side)
    box = np.array([(x, y, z) for x in (-WIDTH / 2, WIDTH / 2) for y in (0, HEIGHT) for z in (-WIDTH / 2, WIDTH / 2)])
    player = np.array([(x, y, z) for x in (-0.3 + WIDTH / 2 + 3, 0.3 + WIDTH / 2 + 3) for y in (0, 1.8) for z in (-0.3, 0.3)])
    allp = np.vstack([pts, box, player]) @ cam.T
    w, h = size
    lo, hi = (allp.min(axis=0), allp.max(axis=0)) if span is None else span
    scale = 0.9 * min(w / max(1e-6, hi[0] - lo[0]), h / max(1e-6, hi[1] - lo[1]))
    cx, cy = (lo[0] + hi[0]) / 2, (lo[1] + hi[1]) / 2

    def proj(q):
        q = q @ cam.T
        return np.stack([w / 2 + (q[:, 0] - cx) * scale, h / 2 - (q[:, 1] - cy) * scale, q[:, 2]], axis=1)

    img, _ = lv.render(game, pts, size, view, fit=(lo, hi))
    d = ImageDraw.Draw(img)
    for corners, colour in ((box, (230, 200, 40)), (player, (40, 80, 220))):
        s = proj(corners)
        for i in range(8):
            for j in range(i + 1, 8):
                if bin(i ^ j).count("1") == 1:
                    d.line((s[i, 0], s[i, 1], s[j, 0], s[j, 1]), fill=colour, width=2)
    m = proj(mouth[None, :])[0]
    d.ellipse((m[0] - 5, m[1] - 5, m[0] + 5, m[1] + 5), outline=(220, 30, 30), width=2)
    return img, (lo, hi)


STATES = [
    ("swimming (size 1)", (1.0, 0.0, 0.8, -1, 0.0, 0.0, 1.0, 0.0)),
    ("swimming, size 1.5", (1.0, 0.0, 0.8, -1, 0.0, 0.0, 1.5, 0.0)),
    ("diving", (1.0, 0.0, 1.6, -1, 0.0, 0.0, 1.0, 20.0)),
    ("half coiled (slowing)", (0.5, 1.0, 1.0, -1, 0.0, 0.0, 1.0, 0.0)),
    ("coiled (idle)", (0.0, 1.0, 0.0, -1, 0.0, 0.0, 1.0, 0.0)),
    ("bite, jaws closing", (0.0, 0.0, 0.0, 2, 0.5, 1.0, 1.0, 0.0)),
    ("lunge, striking", (0.0, 0.0, 0.0, 3, 0.9, 1.0, 1.0, 0.0)),
    ("jump, at its height", (0.0, 0.0, 0.0, 4, 1.05, 1.0, 1.0, 0.0)),
]


def main():
    out = sys.argv[1]
    tmp = out + ".bin"
    game = Game()
    views = ("side", "three", "top")
    cw, ch = 520, 360
    sheet = Image.new("RGB", (cw * len(views), ch * len(STATES)), (30, 30, 30))
    for r, (label, args) in enumerate(STATES):
        pts, mouth = dump(args, tmp)
        print("%-24s length along z %.1f blocks, height %.1f, mouth %s" % (label, pts[:, 2].max() - pts[:, 2].min(),
              pts[:, 1].max() - pts[:, 1].min(), np.round(mouth, 2)))
        for c, view in enumerate(views):
            img, _ = render(game, pts, mouth, view, (cw, ch))
            ImageDraw.Draw(img).text((4, 4), "%s / %s" % (label, view), fill=(0, 0, 0))
            sheet.paste(img, (c * cw, r * ch))
    os.remove(tmp)
    sheet.save(out)


if __name__ == "__main__":
    main()
