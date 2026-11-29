#!/usr/bin/env python3
"""4.2.4: the owner's Lord of the Coast (input/lordofthecoast/Lord_of_the_Coast.bbmodel, a Blockbench 5 armature) posed and skinned as
Blockbench does, rendered flat-shaded with its own texture: to read the rig and the owner's animations (idle_ambient, swim, bite,
lunge, jump) and to judge the game's version against it.

Blockbench's conventions used here: a bone's origin is its offset from its parent's (pixels); rotations are degrees, Euler order ZYX
(R = Rz Ry Rx); an animation's rotation and position keyframes are added to the rest as they are (an armature bone's: with X and Y
negated, as a Bedrock group's animator does, the owner's swim tied the body in knots; as they are it uncoils into the S-wave it was
made as); keyframes catmull-rom (or linear/step); a vertex is skinned by its bones' normalised weights (linear blend).

Usage: python3 tools/lord_view.py OUT.png [--anim NAME] [--times 0,0.5,...] [--views side,front,top,three]
"""
import base64
import io
import json
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
MODEL = os.path.join(ROOT, "input", "lordofthecoast", "Lord_of_the_Coast.bbmodel")


def rot(deg):
    x, y, z = (math.radians(a) for a in deg)
    cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
    rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
    ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return rz @ ry @ rx


class Rig:
    def __init__(self, path=MODEL):
        d = json.load(open(path))
        self.data = d
        els = d["elements"]
        self.by = {e["uuid"]: e for e in els}
        parent = {}
        for e in els:
            for c in e.get("children", []) or []:
                parent[c] = e["uuid"]
        self.bones = [e for e in els if e["type"] == "armature_bone"]
        self.index = {b["uuid"]: i for i, b in enumerate(self.bones)}
        self.parent = [self.index.get(parent.get(b["uuid"]), -1) for b in self.bones]
        self.names = [b["name"] for b in self.bones]
        self.meshes = [e for e in els if e["type"] == "mesh"]
        tex = d["textures"][0]["source"]
        self.texture = np.asarray(Image.open(io.BytesIO(base64.b64decode(tex.split(",", 1)[1]))).convert("RGBA")).astype(np.float32) / 255.0
        self.tw, self.th = d["resolution"]["width"], d["resolution"]["height"]
        # the meshes' points (world px at rest), uvs, faces as triangles
        pts, uvs, tris, part = [], [], [], []
        offset = 0
        self.vertex_index = {}
        for m in self.meshes:
            keys = list(m["vertices"].keys())
            local = {k: i for i, k in enumerate(keys)}
            o = np.array(m["origin"], float)
            r = rot(m.get("rotation", [0, 0, 0]))
            for k in keys:
                pts.append(o + r @ np.array(m["vertices"][k], float))
                self.vertex_index[(m["uuid"][:6], k)] = offset + local[k]
            for f in m["faces"].values():
                vs = f["vertices"]
                if len(vs) < 3:
                    continue
                uv = [f["uv"].get(v, [0, 0]) for v in vs]
                ids = [offset + local[v] for v in vs]
                # Blockbench's quads: vertices in order round the face
                for a, b in ((1, 2), (2, 3)) if len(vs) == 4 else ((1, 2),):
                    tris.append((ids[0], ids[a], ids[b]))
                    uvs.append((uv[0], uv[a], uv[b]))
                    part.append(m["name"])
            offset += len(keys)
        self.points = np.array(pts)
        self.tris = np.array(tris)
        self.uvs = np.array(uvs, float)
        self.part = part
        # weights: each vertex's bones, normalised
        n = len(self.points)
        w = np.zeros((n, len(self.bones)))
        for i, b in enumerate(self.bones):
            for key, value in (b.get("vertex_weights") or {}).items():
                mu, vk = key.split(":")
                j = self.vertex_index.get((mu, vk))
                if j is not None:
                    w[j, i] += float(value)
        total = w.sum(axis=1)
        self.unweighted = int((total == 0).sum())
        w[total == 0, 0] = 1.0  # none: rigid with the master
        self.weights = w / w.sum(axis=1, keepdims=True)
        # the bones' rest frames (world px)
        self.rest = self.frames({})

    def frames(self, pose):
        """Each bone's world rotation and origin for pose {bone index: (rotation degrees (x, y, z) added, position px added)}."""
        rots, origins = [], []
        for i, b in enumerate(self.bones):
            add_r, add_p = pose.get(i, ((0, 0, 0), (0, 0, 0)))
            r_local = rot([b["rotation"][0] + add_r[0], b["rotation"][1] + add_r[1], b["rotation"][2] + add_r[2]])
            off = np.array(b["origin"], float) + np.array(add_p, float)
            p = self.parent[i]
            if p < 0:
                rots.append(r_local)
                origins.append(off)
            else:
                rots.append(rots[p] @ r_local)
                origins.append(origins[p] + rots[p] @ off)
        return np.array(rots), np.array(origins)

    def skin(self, pose):
        rots, origins = self.frames(pose)
        r0, o0 = self.rest
        out = np.zeros_like(self.points)
        for i in range(len(self.bones)):
            wi = self.weights[:, i]
            sel = wi > 0
            if not sel.any():
                continue
            local = (self.points[sel] - o0[i]) @ r0[i]  # into the bone's rest frame (r0 orthonormal: inverse = transpose)
            out[sel] += wi[sel, None] * (local @ rots[i].T + origins[i])
        return out


def sample(rig, name, t):
    """The animation's pose at t seconds: {bone: (rotation, position)}."""
    anim = next(a for a in rig.data["animations"] if a["name"] == name)
    pose = {}
    for uid, animator in anim.get("animators", {}).items():
        i = rig.index.get(uid)
        if i is None:
            continue
        r = channel(animator, "rotation", t, anim)
        p = channel(animator, "position", t, anim)
        pose[i] = (r if r is not None else (0, 0, 0), p if p is not None else (0, 0, 0))
    return pose


def channel(animator, name, t, anim):
    keys = sorted((k for k in animator.get("keyframes", []) if k["channel"] == name), key=lambda k: float(k["time"]))
    if not keys:
        return None
    vals = [np.array([float(eval_num(k["data_points"][0][a])) for a in "xyz"]) for k in keys]
    times = [float(k["time"]) for k in keys]
    if t <= times[0]:
        return vals[0]
    if t >= times[-1]:
        return vals[-1]
    for i in range(len(times) - 1):
        if times[i] <= t <= times[i + 1]:
            u = (t - times[i]) / max(1e-9, times[i + 1] - times[i])
            interp = keys[i + 1].get("interpolation", "linear") if keys[i].get("interpolation") != "step" else "step"
            if keys[i].get("interpolation") == "step":
                return vals[i]
            if keys[i].get("interpolation") == "catmullrom" or keys[i + 1].get("interpolation") == "catmullrom":
                p0 = vals[i - 1] if i > 0 else vals[i]
                p3 = vals[i + 2] if i + 2 < len(vals) else vals[i + 1]
                p1, p2 = vals[i], vals[i + 1]
                return 0.5 * ((2 * p1) + (-p0 + p2) * u + (2 * p0 - 5 * p1 + 4 * p2 - p3) * u * u + (-p0 + 3 * p1 - 3 * p2 + p3) * u ** 3)
            return vals[i] + (vals[i + 1] - vals[i]) * u
    return vals[-1]


def eval_num(s):
    try:
        return float(s)
    except (TypeError, ValueError):
        return 0.0


LIGHT = np.array([0.4, 0.8, 0.45]) / np.linalg.norm([0.4, 0.8, 0.45])
VIEWS = {"side": (0, 0), "front": (90, 0), "top": (0, 89), "three": (40, 25), "back": (180, 0), "below": (30, -35)}


def render(rig, pts, size=(480, 360), view="three", fit=None, colour=None):
    yaw, pitch = VIEWS[view]
    a, b = math.radians(yaw), math.radians(pitch)
    ry = np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]])
    rx = np.array([[1, 0, 0], [0, math.cos(b), -math.sin(b)], [0, math.sin(b), math.cos(b)]])
    cam = rx @ ry
    p = pts @ cam.T
    w, h = size
    if fit is None:
        lo, hi = p.min(axis=0), p.max(axis=0)
        fit = (lo, hi)
    lo, hi = fit
    scale = 0.9 * min(w / max(1e-6, hi[0] - lo[0]), h / max(1e-6, hi[1] - lo[1]))
    cx, cy = (lo[0] + hi[0]) / 2, (lo[1] + hi[1]) / 2
    sx = w / 2 + (p[:, 0] - cx) * scale
    sy = h / 2 - (p[:, 1] - cy) * scale
    img = Image.new("RGB", size, (190, 210, 230))
    d = ImageDraw.Draw(img)
    t = rig.tris
    depth = p[t][:, :, 2].mean(axis=1)
    order = np.argsort(depth)  # far (-z) first: the camera looks down -z... nearer is larger z
    n = np.cross(pts[t[:, 1]] - pts[t[:, 0]], pts[t[:, 2]] - pts[t[:, 0]])
    n /= np.maximum(1e-9, np.linalg.norm(n, axis=1, keepdims=True))
    shade = 0.45 + 0.55 * np.abs(n @ LIGHT)
    uvc = rig.uvs.mean(axis=1)
    tx = np.clip((uvc[:, 0] / rig.tw * rig.texture.shape[1]).astype(int), 0, rig.texture.shape[1] - 1)
    ty = np.clip((uvc[:, 1] / rig.th * rig.texture.shape[0]).astype(int), 0, rig.texture.shape[0] - 1)
    col = rig.texture[ty, tx, :3]
    if colour is not None:
        col = colour(col)
    for k in order:
        c = tuple(int(v) for v in np.clip(col[k] * shade[k] * 255, 0, 255))
        d.polygon([(sx[i], sy[i]) for i in t[k]], fill=c)
    return img, fit


def main():
    out = sys.argv[1]
    anim = None
    times = [0.0]
    views = ["three", "side", "top"]
    args = sys.argv[2:]
    for i, a in enumerate(args):
        if a == "--anim":
            anim = args[i + 1]
        if a == "--times":
            times = [float(x) for x in args[i + 1].split(",")]
        if a == "--views":
            views = args[i + 1].split(",")
    rig = Rig()
    print("bones", len(rig.bones), "points", len(rig.points), "triangles", len(rig.tris), "unweighted", rig.unweighted)
    cw, ch = 400, 300
    sheet = Image.new("RGB", (cw * len(times), ch * len(views)), (30, 30, 30))
    poses = [rig.skin(sample(rig, anim, t) if anim else {}) for t in times]
    for r, view in enumerate(views):
        allp = np.vstack(poses)
        yaw, pitch = VIEWS[view]
        a, b = math.radians(yaw), math.radians(pitch)
        ry = np.array([[math.cos(a), 0, math.sin(a)], [0, 1, 0], [-math.sin(a), 0, math.cos(a)]])
        rx = np.array([[1, 0, 0], [0, math.cos(b), -math.sin(b)], [0, math.sin(b), math.cos(b)]])
        q = allp @ (rx @ ry).T
        fit = (q.min(axis=0), q.max(axis=0))
        for c, (t, pts) in enumerate(zip(times, poses)):
            img, _ = render(rig, pts, (cw, ch), view, fit)
            ImageDraw.Draw(img).text((4, 4), "%s %s t%.2f" % (anim or "rest", view, t), fill=(0, 0, 0))
            sheet.paste(img, (c * cw, r * ch))
    sheet.save(out)


if __name__ == "__main__":
    main()
