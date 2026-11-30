#!/usr/bin/env python3
"""4.4.0: a sloop on the sea as ship/ShipPhysics sails it and someone walking its deck by ship/ShipRider (tools/preview/ShipDump.java: the
game's own code), drawn as blocks over a water plane, the camera following the ship: to judge how smoothly it heaves, rocks, makes way
and turns, and how the rider stays on its deck. Run python3 build.py first (it reads build/classes).

Usage: python3 tools/ship_preview.py OUT.gif [seconds] [fps]
"""
import os
import struct
import subprocess
import sys

import numpy as np
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
W, H = 560, 380
COLOURS = {1: (176, 136, 82), 2: (110, 80, 50), 3: (238, 236, 228), 4: (150, 100, 60), 5: (120, 86, 52)}
WATER = np.array([40, 96, 150]) / 255.0
SKY = (150, 190, 230)
LIGHT = np.array([0.4, 0.85, 0.35])
LIGHT /= np.linalg.norm(LIGHT)
FACES = [((0, 0, 0), (0, 1, 0), (0, 1, 1), (0, 0, 1), (-1, 0, 0)), ((1, 0, 0), (1, 0, 1), (1, 1, 1), (1, 1, 0), (1, 0, 0)),
         ((0, 0, 0), (0, 0, 1), (1, 0, 1), (1, 0, 0), (0, -1, 0)), ((0, 1, 0), (1, 1, 0), (1, 1, 1), (0, 1, 1), (0, 1, 0)),
         ((0, 0, 0), (1, 0, 0), (1, 1, 0), (0, 1, 0), (0, 0, -1)), ((0, 0, 1), (0, 1, 1), (1, 1, 1), (1, 0, 1), (0, 0, 1))]


def dump(seconds, fps):
    classes = os.path.join(ROOT, "build", "classes")
    preview = os.path.join(ROOT, "build", "preview")
    os.makedirs(preview, exist_ok=True)
    subprocess.run(["javac", "-nowarn", "-cp", classes, "-d", preview, os.path.join(ROOT, "tools", "preview", "ShipDump.java")], check=True,
                   stderr=subprocess.DEVNULL)
    out = os.path.join(preview, "ship.bin")
    subprocess.run(["java", "-cp", preview + os.pathsep + classes, "ShipDump", out, str(seconds), str(fps)], check=True,
                   stderr=subprocess.DEVNULL)
    data = open(out, "rb").read()
    sx, sy, sz = struct.unpack(">3i", data[:12])
    at = 12
    cells = np.frombuffer(data[at:at + sx * sy * sz], dtype=np.uint8).reshape(sy, sz, sx)
    at += sx * sy * sz
    (n,) = struct.unpack(">i", data[at:at + 4])
    at += 4
    frames = []
    for _ in range(n):
        frames.append(struct.unpack(">13d", data[at:at + 104]))
        at += 104
    return cells, frames


def rotation(yaw, pitch, roll):
    cy, sy_, cp, sp, cr, sr = np.cos(yaw), np.sin(yaw), np.cos(pitch), np.sin(pitch), np.cos(roll), np.sin(roll)
    ry = np.array([[cy, 0, sy_], [0, 1, 0], [-sy_, 0, cy]])
    rx = np.array([[1, 0, 0], [0, cp, -sp], [0, sp, cp]])
    rz = np.array([[cr, -sr, 0], [sr, cr, 0], [0, 0, 1]])
    return ry @ rx @ rz


def quads(cells):
    """Every block face not hidden by a block beside it: (4 corners ship-local, normal, colour)."""
    sy, sz, sx = cells.shape
    out = []
    for y in range(sy):
        for z in range(sz):
            for x in range(sx):
                c = int(cells[y, z, x])
                if c == 0:
                    continue
                for a, b, cc, d, n in FACES:
                    nx, ny, nz = x + n[0], y + n[1], z + n[2]
                    if 0 <= nx < sx and 0 <= ny < sy and 0 <= nz < sz and cells[ny, nz, nx] not in (0, 2, 4):
                        continue
                    out.append((np.array([a, b, cc, d], float) + [x, y, z], np.array(n, float), COLOURS[c]))
    return out


def render(faces, frame, cam_yaw, cam_pitch, dist):
    x, y, z, yaw, pitch, roll, cx, cy, cz, rx, ry, rz, heading = frame
    R = rotation(yaw, pitch, roll)
    pos = np.array([x, y, z])
    com = np.array([cx, cy, cz])
    target = pos.copy()
    a, b = np.radians(cam_yaw) + yaw, np.radians(cam_pitch)
    eye = target + dist * np.array([np.sin(a) * np.cos(b), np.sin(b), np.cos(a) * np.cos(b)])
    fwd = (target - eye) / np.linalg.norm(target - eye)
    right = np.cross(fwd, [0, 1, 0])
    right /= np.linalg.norm(right)
    up = np.cross(right, fwd)
    focal = W * 0.9

    def project(p):
        d = p - eye
        zc = d @ fwd
        return np.array([W / 2 + (d @ right) / zc * focal, H / 2 - (d @ up) / zc * focal]), zc

    img = Image.new("RGB", (W, H), SKY)
    dr = ImageDraw.Draw(img)
    # the sea: a plane at 63 with the swell's colour, as a horizon fill and a grid
    horizon = project(eye + np.array([fwd[0], 0, fwd[2]]) * 1000 + np.array([0, 63 - eye[1], 0]))[0][1]
    dr.rectangle((0, max(0, horizon), W, H), fill=tuple(int(c * 255) for c in WATER))
    for k in range(-30, 31, 3):
        for line in (((x + k, 63, z - 30), (x + k, 63, z + 30)), ((x - 30, 63, z + k), (x + 30, 63, z + k))):
            pa, za = project(np.array(line[0], float))
            pb, zb = project(np.array(line[1], float))
            if za > 1 and zb > 1:
                dr.line((pa[0], pa[1], pb[0], pb[1]), fill=(60, 116, 170))
    polys = []
    for corners, n, col in faces:
        wc = (corners - com) @ R.T + pos
        wn = R @ n
        if (wc[0] - eye) @ wn >= 0:
            continue
        pts = []
        depth = 0
        ok = True
        for c in wc:
            p, zc = project(c)
            if zc <= 0.1:
                ok = False
                break
            pts.append(tuple(p))
            depth += zc
        if not ok:
            continue
        shade = 0.5 + 0.5 * max(0.0, wn @ LIGHT)
        under = wc[:, 1].mean() < 63.0
        colour = np.array(col) / 255.0 * shade
        if under:
            colour = colour * 0.45 + WATER * 0.55
        polys.append((depth / 4, pts, tuple(int(v * 255) for v in colour)))
    # the rider: a player box (0.6 x 1.8) at its ship-local feet
    feet = (np.array([rx, ry, rz]) - com) @ R.T + pos
    body = []
    for corners, n, col in [(np.array(f[:4], float), np.array(f[4], float), None) for f in FACES]:
        c = (corners - 0.5) * [0.6, 0, 0.6] + [0, 0, 0] + corners * [0, 1.8, 0]
        wc = (c) @ R.T + feet
        wn = R @ n
        if (wc[0] - eye) @ wn >= 0:
            continue
        pts = [tuple(project(p)[0]) for p in wc]
        depth = sum(project(p)[1] for p in wc) / 4
        shade = 0.5 + 0.5 * max(0.0, wn @ LIGHT)
        polys.append((depth, pts, (int(60 * shade + 40), int(110 * shade + 30), int(200 * shade + 30))))
    for _, pts, colour in sorted(polys, key=lambda p: -p[0]):
        dr.polygon(pts, fill=colour, outline=tuple(max(0, c - 30) for c in colour))
    return img


def main():
    out = sys.argv[1]
    seconds = float(sys.argv[2]) if len(sys.argv) > 2 else 14.0
    fps = int(sys.argv[3]) if len(sys.argv) > 3 else 10
    cells, frames = dump(seconds, fps)
    faces = quads(cells)
    images = []
    prev = frames[0]
    for k, f in enumerate(frames):
        speed = np.hypot(f[0] - prev[0], f[2] - prev[2]) * fps
        prev = f
        a = render(faces, f, 125.0, 22.0, 26.0)
        b = render(faces, f, 0.0, 55.0, 30.0)
        im = Image.new("RGB", (W * 2, H))
        im.paste(a, (0, 0))
        im.paste(b, (W, 0))
        d = ImageDraw.Draw(im)
        t = k / fps
        state = "still" if t < 2 else "full ahead" if t < 6 else "rudder to starboard" if t < 10 else "straight"
        d.text((8, 6), "t %.1f s: %s; speed %.1f b/s; pitch %+.1f, roll %+.1f deg" % (
            t, state, speed, np.degrees(f[4]), np.degrees(f[5])), fill=(20, 20, 30))
        images.append(im)
    if out.endswith(".gif"):
        images[0].save(out, save_all=True, append_images=images[1:], duration=int(1000 / fps), loop=0)
    else:
        sheet = Image.new("RGB", (W * 2, H * min(6, len(images))))
        pick = [images[int(i * (len(images) - 1) / 5)] for i in range(6)]
        for i, im in enumerate(pick):
            sheet.paste(im, (0, i * H))
        sheet.save(out)
    print(out, len(images), "frames")


if __name__ == "__main__":
    main()
