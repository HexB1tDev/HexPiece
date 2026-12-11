#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.8.4 (the owner: "New Itsumade model, adapt it to our fruit"): the owner's Blockbench Lite Itsumade
(input/itsumade_v5/Itsumade_Blockbench_Lite.bbmodel: ten meshes skinned to a 48-bone armature, a 64 x 20 palette, six clips) drawn as
Blockbench shows it, at rest or at any moment of its clips, to read the file before the bake (tools/itsumade_lite_bake.py) and to
compare the game's poses with the owner's own.

The armature: every bone's origin is its place from its parent's (no rest turns); a vertex is carried by up to three bones by its
weights (each bone's "vertex_weights": "<its mesh's uuid, 6 characters>:<the vertex's key>" -> weight). A keyframe's rotation
(x, y, z degrees) turns the bone as the ZYX Euler order does (Rz Ry Rx), its position moves it (the file's units).

Usage: python3 tools/itsu_lite_view.py out.png [--clip NAME] [--at SECONDS | --frames N] [--views side,front,three,top,back]
       [--size 420] [--sheet COLS]
"""
import io
import json
import math
import os
import sys
import base64

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bbmodel_unpack  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "input", "itsumade_v5", "Itsumade_Blockbench_Lite.bbmodel")


def rot(deg):
    x, y, z = (math.radians(a) for a in deg)
    cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
    rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
    ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return rz @ ry @ rx


def num(v):
    if isinstance(v, (int, float)):
        return float(v)
    s = str(v).strip()
    return float(s) if s else 0.0


class Model:
    def __init__(self, path=SRC):
        d = bbmodel_unpack.load(path)
        self.d = d
        byid = {e["uuid"]: e for e in d["elements"]}
        self.bones = []
        self.parent = []
        self.local = []
        self.index = {}

        def walk(node, p):
            uid = node if isinstance(node, str) else node["uuid"]
            e = byid.get(uid)
            if e is not None and e.get("type") == "armature_bone":
                i = len(self.bones)
                self.bones.append(e["name"])
                self.parent.append(p)
                self.local.append(np.array(e.get("origin", [0, 0, 0]), float))
                self.index[uid] = i
                p = i
            if isinstance(node, dict):
                for c in node.get("children", []):
                    walk(c, p)

        for g in d["outliner"]:
            walk(g, -1)
        nb = len(self.bones)
        self.rest = np.zeros((nb, 3))
        for b in range(nb):
            self.rest[b] = self.local[b] + (self.rest[self.parent[b]] if self.parent[b] >= 0 else 0.0)
        # the meshes: their vertices (the file's space), their faces, their weights
        self.meshes = []
        weights = {}
        for e in d["elements"]:
            if e.get("type") == "armature_bone":
                b = self.index[e["uuid"]]
                for k, w in (e.get("vertex_weights") or {}).items():
                    m, v = k.split(":", 1)
                    weights.setdefault(m, {}).setdefault(v, []).append((b, float(w)))
        tex = d["textures"][0]
        self.palette = np.asarray(Image.open(io.BytesIO(base64.b64decode(tex["source"].split(",", 1)[1]))).convert("RGB"), float) / 255.0
        self.uvw = float(tex.get("uv_width", tex.get("width", 64)))
        self.uvh = float(tex.get("uv_height", tex.get("height", 20)))
        for e in d["elements"]:
            if e.get("type") != "mesh":
                continue
            o = np.array(e.get("origin", [0, 0, 0]), float)
            r = rot(e.get("rotation", [0, 0, 0]))
            keys = list(e["vertices"].keys())
            at = {k: i for i, k in enumerate(keys)}
            pts = np.array([o + r @ np.array(e["vertices"][k], float) for k in keys])
            ws = weights.get(e["uuid"][:6], {})
            bw = [ws.get(k, [(0, 1.0)]) for k in keys]
            faces = []
            for f in e["faces"].values():
                vs = f["vertices"]
                if len(vs) < 3:
                    continue
                uv = f.get("uv", {})
                mu = np.mean([uv.get(v, [0, 0]) for v in vs], axis=0)
                px = int(min(max(mu[0] / self.uvw * self.palette.shape[1], 0), self.palette.shape[1] - 1))
                py = int(min(max(mu[1] / self.uvh * self.palette.shape[0], 0), self.palette.shape[0] - 1))
                faces.append(([at[v] for v in vs], self.palette[py, px]))
            self.meshes.append({"name": e["name"], "pts": pts, "bw": bw, "faces": faces})
        self.clips = {a["name"]: a for a in d.get("animations", [])}

    def channel(self, anim, b, ch, t):
        """A bone's channel at t (Blockbench's linear and catmullrom keys; step holds)."""
        uid = [u for u, i in self.index.items() if i == b]
        an = (anim.get("animators") or {}).get(uid[0]) if uid else None
        if an is None:
            return None
        keys = sorted((k for k in an.get("keyframes", []) if k["channel"] == ch), key=lambda k: k["time"])
        if not keys:
            return None

        def val(k):
            p = k["data_points"][0]
            return np.array([num(p.get("x", 0)), num(p.get("y", 0)), num(p.get("z", 0))])
        if t <= keys[0]["time"]:
            return val(keys[0])
        if t >= keys[-1]["time"]:
            return val(keys[-1])
        for i in range(len(keys) - 1):
            a, b2 = keys[i], keys[i + 1]
            if a["time"] <= t <= b2["time"]:
                u = (t - a["time"]) / max(1e-9, b2["time"] - a["time"])
                if a.get("interpolation") == "step":
                    return val(a)
                if a.get("interpolation") == "catmullrom" or b2.get("interpolation") == "catmullrom":
                    p0 = val(keys[i - 1]) if i > 0 else val(a)
                    p3 = val(keys[i + 2]) if i + 2 < len(keys) else val(b2)
                    p1, p2 = val(a), val(b2)
                    return 0.5 * (2 * p1 + (-p0 + p2) * u + (2 * p0 - 5 * p1 + 4 * p2 - p3) * u * u + (-p0 + 3 * p1 - 3 * p2 + p3) * u ** 3)
                return val(a) * (1 - u) + val(b2) * u
        return val(keys[-1])

    def pose(self, clip=None, t=0.0, sign=(1, 1, 1), msign=(1, 1, 1)):
        """Every bone's world turn and place: rest frames turned by the clip's keys (sign: each axis's sign as read)."""
        nb = len(self.bones)
        R = [None] * nb
        P = np.zeros((nb, 3))
        anim = self.clips.get(clip) if clip else None
        for b in range(nb):
            lr = np.eye(3)
            lt = self.local[b].copy()
            if anim is not None:
                r = self.channel(anim, b, "rotation", t)
                if r is not None:
                    lr = rot([r[0] * sign[0], r[1] * sign[1], r[2] * sign[2]])
                m = self.channel(anim, b, "position", t)
                if m is not None:
                    lt = lt + np.array([m[0] * msign[0], m[1] * msign[1], m[2] * msign[2]])
            p = self.parent[b]
            if p < 0:
                R[b] = lr
                P[b] = lt
            else:
                R[b] = R[p] @ lr
                P[b] = P[p] + R[p] @ lt
        return R, P

    def skinned(self, R, P):
        out = []
        for m in self.meshes:
            pts = np.zeros_like(m["pts"])
            for i, (p, bw) in enumerate(zip(m["pts"], m["bw"])):
                acc = np.zeros(3)
                tw = 0.0
                for b, w in bw:
                    acc += w * (R[b] @ (p - self.rest[b]) + P[b])
                    tw += w
                pts[i] = acc / max(tw, 1e-9)
            out.append(pts)
        return out


VIEWS = {"side": (90.0, 0.0), "front": (0.0, 0.0), "back": (180.0, 0.0), "three": (40.0, 18.0), "top": (90.0, 80.0),
         "low": (55.0, -12.0), "rear": (150.0, 20.0)}


def render(model, all_pts, view, size, centre=None, extent=None, label=None, extra=None):
    """A depth-buffered drawing (every pixel the nearest face's: the feathers' close layers as the game's depth test keeps them)."""
    yaw, pitch = VIEWS[view] if isinstance(view, str) else view
    cy, sy = math.cos(math.radians(yaw)), math.sin(math.radians(yaw))
    cp, sp = math.cos(math.radians(pitch)), math.sin(math.radians(pitch))
    # camera: looking at the model's face (+Z) from the front at yaw 0; yaw turns the camera round the model
    rot_y = np.array([[cy, 0, -sy], [0, 1, 0], [sy, 0, cy]])
    rot_x = np.array([[1, 0, 0], [0, cp, sp], [0, -sp, cp]])
    cam = rot_x @ rot_y
    light = np.array([0.4, 0.75, 0.55])
    light /= np.linalg.norm(light)
    allv = np.concatenate(all_pts)
    if centre is None:
        centre = (allv.max(0) + allv.min(0)) / 2
    if extent is None:
        extent = float(np.max(allv.max(0) - allv.min(0))) * 0.55
    ss = 2
    W = size * ss
    colour = np.empty((W, W, 3), np.float32)
    colour[:] = np.array([196, 214, 230], np.float32) / 255.0
    depth = np.full((W, W), -np.inf, np.float32)
    for m, pts in zip(model.meshes, all_pts):
        v = (pts - centre) @ cam.T
        sx = W / 2 + v[:, 0] / extent * W / 2
        sy2 = W / 2 - v[:, 1] / extent * W / 2
        z = v[:, 2]
        for ids, col in m["faces"]:
            w3 = pts[ids]
            n = np.cross(w3[1] - w3[0], w3[2] - w3[0])
            if len(ids) == 4:
                n = n + np.cross(w3[2] - w3[0], w3[3] - w3[0])
            ln = np.linalg.norm(n)
            shade = 0.55 + 0.45 * abs(float(n @ light)) / ln if ln > 1e-12 else 0.8
            c = np.clip(np.asarray(col, np.float32) * shade, 0, 1)
            for tri in ((ids[0], ids[1], ids[2]),) + (((ids[0], ids[2], ids[3]),) if len(ids) == 4 else ()):
                x0, x1, x2 = sx[list(tri)]
                y0, y1, y2 = sy2[list(tri)]
                z0, z1, z2 = z[list(tri)]
                area = (x1 - x0) * (y2 - y0) - (x2 - x0) * (y1 - y0)
                if abs(area) < 1e-9:
                    continue
                lo_x = max(int(math.floor(min(x0, x1, x2))), 0)
                hi_x = min(int(math.ceil(max(x0, x1, x2))), W - 1)
                lo_y = max(int(math.floor(min(y0, y1, y2))), 0)
                hi_y = min(int(math.ceil(max(y0, y1, y2))), W - 1)
                if lo_x > hi_x or lo_y > hi_y:
                    continue
                gx, gy = np.meshgrid(np.arange(lo_x, hi_x + 1) + 0.5, np.arange(lo_y, hi_y + 1) + 0.5)
                a = ((x1 - gx) * (y2 - gy) - (x2 - gx) * (y1 - gy)) / area
                b = ((x2 - gx) * (y0 - gy) - (x0 - gx) * (y2 - gy)) / area
                cc = 1.0 - a - b
                inside = (a >= -1e-6) & (b >= -1e-6) & (cc >= -1e-6)
                if not inside.any():
                    continue
                zz = a * z0 + b * z1 + cc * z2
                sub = depth[lo_y:hi_y + 1, lo_x:hi_x + 1]
                near = inside & (zz > sub)
                sub[near] = zz[near]
                colour[lo_y:hi_y + 1, lo_x:hi_x + 1][near] = c
    img = Image.fromarray((colour * 255).astype(np.uint8))
    if extra:
        extra(ImageDraw.Draw(img), cam, centre, extent, W)
    img = img.resize((size, size), Image.LANCZOS)
    if label:
        ImageDraw.Draw(img).text((6, 4), label, fill=(20, 20, 30))
    return img


def main():
    out = sys.argv[1]
    args = sys.argv[2:]

    def opt(name, default=None):
        return args[args.index(name) + 1] if name in args else default
    model = Model(opt("--src", SRC))
    size = int(opt("--size", "420"))
    views = opt("--views", "side,front,three").split(",")
    clip = opt("--clip")
    if "--list" in args:
        print("bones:", len(model.bones), "rest extent", model.rest.min(0), model.rest.max(0))
        allp = np.concatenate([m["pts"] for m in model.meshes])
        print("mesh extent", allp.min(0), allp.max(0))
        for n, a in model.clips.items():
            print("clip", n, a.get("length"), a.get("loop"))
        return
    sign = tuple(float(x) for x in opt("--sign", "1,1,1").split(","))
    msign = tuple(float(x) for x in opt("--msign", "1,1,1").split(","))
    frames = int(opt("--frames", "1"))
    length = float(model.clips[clip]["length"]) if clip else 0.0
    times = [float(opt("--at", "0"))] if frames == 1 else [length * i / frames for i in range(frames)]
    rest_pts = model.skinned(*model.pose())
    allv = np.concatenate(rest_pts)
    centre = (allv.max(0) + allv.min(0)) / 2
    extent = float(np.max(allv.max(0) - allv.min(0))) * 0.6
    tiles = []
    for t in times:
        R, P = model.pose(clip, t, sign, msign)
        pts = model.skinned(R, P)
        for v in views:
            tiles.append(render(model, pts, v, size, centre, extent, f"{clip or 'rest'} {t:.2f}s {v}"))
    cols = int(opt("--sheet", str(len(views))))
    rows = (len(tiles) + cols - 1) // cols
    sheet = Image.new("RGB", (cols * size, rows * size), (255, 255, 255))
    for i, im in enumerate(tiles):
        sheet.paste(im, ((i % cols) * size, (i // cols) * size))
    sheet.save(out)
    print("wrote", out, len(tiles), "views")


if __name__ == "__main__":
    main()
