#!/usr/bin/env python3
"""4.2.5: the Lord of the Coast swimming a set course (tools/preview/LordSwimDump.java: client/npc/LordRenderer's own code, lord/LordLook,
LordPose, LordTrail), drawn over the sea: what is under the surface (y 0) fades into the water's blue the deeper it is, what breaks it is
drawn as it is; a player (1.8 blocks, white) at the surface beside its head for its size. Each row a moment of the course (straight, the
long turn deep, hunting: up to its prey at the surface, stopping to strike); the columns: from above, from a boat beside it, from low behind.
Run python3 build.py first.

Usage: python3 tools/lord_swim_preview.py OUT.png [size]
"""
import os
import struct
import subprocess
import sys

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import lord_preview as lp  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TICKS = [76, 170, 250, 290]
LABELS = ["roaming deep, straight", "the turn (deep)", "hunting: up to its prey", "at the surface, at its prey"]
WATER = np.array([38, 92, 138]) / 255.0
LIGHT = np.array([0.36, 0.86, 0.36])
LIGHT /= np.linalg.norm(LIGHT)
VIEWS = [("from above", 0.0, 89.0, 260.0), ("from a boat beside it", 60.0, 28.0, 200.0), ("low, from behind", 175.0, 14.0, 170.0)]


def dump(size, out):
    classes = os.path.join(ROOT, "build", "classes")
    preview = os.path.join(ROOT, "build", "preview")
    os.makedirs(preview, exist_ok=True)
    subprocess.run(["javac", "-nowarn", "-cp", classes, "-d", preview, os.path.join(ROOT, "tools", "preview", "LordSwimDump.java")],
                   check=True, stderr=subprocess.DEVNULL)
    subprocess.run(["java", "-cp", preview + os.pathsep + classes, "LordSwimDump", out, str(size)] + [str(t) for t in TICKS], check=True,
                   cwd=ROOT, stderr=subprocess.DEVNULL)
    data = open(out, "rb").read()
    count = struct.unpack(">i", data[:4])[0]
    at = 4
    frames = []
    n = None
    for _ in range(count):
        tick = struct.unpack(">i", data[at:at + 4])[0]
        head = np.array(struct.unpack(">3f", data[at + 4:at + 16]))
        swim, yaw = struct.unpack(">2f", data[at + 16:at + 24])
        at += 24
        if n is None:
            n = (len(data) - 4) // count
            n = (n - 24) // 12
        pts = np.frombuffer(data[at:at + n * 12], dtype=">f4").reshape(n, 3).astype(float)
        at += n * 12
        frames.append((tick, head, swim, yaw, pts))
    return frames


def camera(yaw, pitch):
    a, b = np.radians(yaw), np.radians(pitch)
    ry = np.array([[np.cos(a), 0, np.sin(a)], [0, 1, 0], [-np.sin(a), 0, np.cos(a)]])
    rx = np.array([[1, 0, 0], [0, np.cos(b), -np.sin(b)], [0, np.sin(b), np.cos(b)]])
    return rx @ ry


def render(game, pts, head, yaw_body, view, size=(560, 380)):
    label, yaw, pitch, span = view
    # the camera turned with the Lord's heading, so every row is seen the same way round
    cam = camera(yaw - yaw_body, pitch)
    centre = head.copy()
    centre[1] = 0.0
    p = (pts - centre) @ cam.T
    w, h = size
    scale = w / span
    sx = w / 2 + p[:, 0] * scale
    sy = h / 2 - p[:, 1] * scale
    img = Image.new("RGB", size, tuple(int(c * 255) for c in WATER * 1.15))
    d = ImageDraw.Draw(img)
    # the horizon for the low views (the sea's far edge): sky above
    if pitch < 60:
        far = np.array([[0, 0, -400.0]]) @ np.linalg.inv(cam).T  # a point far ahead of the camera on the surface
        far[0, 1] = 0.0
        q = far @ cam.T
        hy = h / 2 - q[0, 1] * scale
        d.rectangle((0, 0, w, max(0, hy)), fill=(170, 200, 235))
    t = game.tris
    depth = p[t][:, :, 2].mean(axis=1)
    order = np.argsort(depth)
    n = np.cross(pts[t[:, 1]] - pts[t[:, 0]], pts[t[:, 2]] - pts[t[:, 0]])
    n /= np.maximum(1e-9, np.linalg.norm(n, axis=1, keepdims=True))
    shade = 0.42 + 0.58 * np.abs(n @ LIGHT)
    uvc = game.uvs.mean(axis=1)
    tex = game.texture
    tx = np.clip((uvc[:, 0] / game.tw * tex.shape[1]).astype(int), 0, tex.shape[1] - 1)
    ty = np.clip((uvc[:, 1] / game.th * tex.shape[0]).astype(int), 0, tex.shape[0] - 1)
    col = tex[ty, tx, :3] * shade[:, None]
    under = -pts[t][:, :, 1].mean(axis=1)
    fade = np.clip(0.25 + under / 6.0, 0.0, 0.88)
    fade[under <= 0] = 0.0
    col = col * (1 - fade[:, None]) + WATER[None, :] * fade[:, None]
    for k in order:
        c = tuple(int(v) for v in np.clip(col[k] * 255, 0, 255))
        d.polygon([(sx[i], sy[i]) for i in t[k]], fill=c)
    # a player at the surface 5 blocks to its side, for its size
    side = np.array([np.cos(np.radians(yaw_body)), 0, np.sin(np.radians(yaw_body))])
    feet = centre + side * 5.0
    box = np.array([feet + np.array([dx, dy, dz]) for dx in (-0.3, 0.3) for dy in (0.0, 1.8) for dz in (-0.3, 0.3)])
    s = (box - centre) @ cam.T
    bx = w / 2 + s[:, 0] * scale
    by = h / 2 - s[:, 1] * scale
    d.rectangle((bx.min(), by.min(), bx.max(), by.max()), fill=(245, 245, 245), outline=(20, 20, 20))
    return img


STRIKE_TICKS = [306, 310, 314, 342, 348, 354, 382, 388, 398]
STRIKE_LABELS = ["bite: rearing, jaws opening", "bite: the snap", "bite: swimming on", "lunge: rearing back", "lunge: the dash, the strike",
                 "lunge: after", "breach: up out of the water", "breach: at its height", "breach: back in"]


def main():
    out = sys.argv[1]
    size = float(sys.argv[2]) if len(sys.argv) > 2 else 7.5
    sheet(out, size, TICKS, LABELS)
    # the stop, the coil and the strike
    sheet(out.replace(".png", "-strike.png"), size, STRIKE_TICKS, STRIKE_LABELS)


def sheet(out, size, ticks, labels):
    global TICKS, LABELS
    TICKS, LABELS = ticks, labels
    tmp = out + ".bin"
    frames = dump(size, tmp)
    os.remove(tmp)
    game = lp.Game()
    cw, ch = 560, 380
    sheet = Image.new("RGB", (cw * len(VIEWS), ch * len(frames)), (20, 20, 20))
    for r, (tick, head, swim, yaw, pts) in enumerate(frames):
        length = np.linalg.norm(pts.max(axis=0) - pts.min(axis=0))
        print("tick %3d %-26s swim %.2f  head %s  extent %.1f blocks" % (tick, LABELS[r], swim, np.round(head, 1), length))
        for c, view in enumerate(VIEWS):
            img = render(game, pts, head, yaw, view, (cw, ch))
            ImageDraw.Draw(img).text((6, 6), "size %.1f, tick %d: %s / %s (swim %.2f)" % (size, tick, LABELS[r], view[0], swim),
                                     fill=(255, 255, 255))
            sheet.paste(img, (c * cw, r * ch))
    sheet.save(out)


if __name__ == "__main__":
    main()
