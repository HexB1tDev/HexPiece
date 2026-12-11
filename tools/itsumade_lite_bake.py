#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.8.4 (the owner: "New Itsumade model, adapt it to our fruit ... The only thing needed from the model is to adapt the animations to each
move, and improve the black flame ribbon"; then: "forget the ribbon in the transformed state, mine looks good enough"): the owner's Blockbench Lite
Itsumade (input/itsumade_v5/Itsumade_Blockbench_Lite.bbmodel, read by tools/itsu_lite_view.py) baked to the game's model
(assets/hexhaki/itsumade/itsumade.sry, a DragonModel of version 3, read by dragon/DragonModel; posed by itsumade/ItsuForm) and its
texture (textures/piece/itsumade/itsumade.png: white; every colour is the palette's, carried by the vertices):

- the frame: the file's creature faces +Z with its left wing at +X, UNIT file units to a model unit; the game's faces -Z (+X its
  right): every point (x, y, z) -> (-x, y, -z) / UNIT, every turn R -> F R F (F = diag(-1, 1, -1));
- the bones: the owner's 48 (their names), each at its origin from its parent's, no rest turns;
- the parts: the owner's meshes, each face its palette swatch's colour (on its corners), smooth normals within each colour of a mesh;
  skinned by the owner's weights (up to three bones a vertex). Kinds: the copper mane HAIR; the fire (the tail's dorsal flames and its
  burning end, the throat collar's flames: the flame colours FIRE_COLOURS of those meshes) FIRE, its own part, each vertex's reach
  along its flame (0 where it grows out of the body, 1 at its tips) in its uv's v (the texture is white: itsumade/ItsuForm reads it
  back as the flame's reach to make it lick and flicker); the rest BODY;
- the black flame arch: the owner's own, as they made it (RIBBON: grown in with the change; drawn in its own colours, shaded as the
  body);
- the owner's clips (their Walk, Bite, Flight - Slow, Flight - Fast, Bill and throat study; the showcase is theirs strung together and is
  left out): each bone's turn (a quaternion) and the root's rise and fall, at FPS frames a second.

Usage: python3 tools/itsumade_lite_bake.py [--out DIR]
"""
import gzip
import io
import math
import os
import struct
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import itsu_lite_view  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT_MODEL = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "itsumade", "itsumade.sry")
OUT_TEXTURE = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "textures", "piece", "itsumade", "itsumade.png")
# file units to a model unit (the game draws a model unit ItsuForm.SCALE blocks): its wingspan as the old Itsumade's (17.2 units)
UNIT = 19.5
EXTENT = 128.0
FPS = 24.0
BODY, FIRE, RIBBON, HAIR = 0, 2, 3, 4
CLIPS = {"Walk": "walk", "Bite": "bite", "Flight • Slow": "flight_slow", "Flight • Fast": "flight_fast",
         "Bill and throat study": "roar"}
# the meshes whose flame-coloured faces are fire (the tail's dorsal flames and burning end; the throat collar's flames)
FIRE_MESHES = ("Neck, torso and serpent tail", "Throat cloud and flames")
FIRE_COLOURS = {(231, 78, 45), (255, 130, 47), (255, 182, 79), (255, 218, 129)}
ARCH = "Black flame arch"
F = np.diag([-1.0, 1.0, -1.0])


def to_game(p):
    p = np.asarray(p, float)
    return np.array([-p[..., 0], p[..., 1], -p[..., 2]]).T / UNIT if p.ndim > 1 else np.array([-p[0], p[1], -p[2]]) / UNIT


def quat(m):
    t = m[0, 0] + m[1, 1] + m[2, 2]
    if t > 0:
        s = math.sqrt(t + 1.0) * 2
        return np.array([(m[2, 1] - m[1, 2]) / s, (m[0, 2] - m[2, 0]) / s, (m[1, 0] - m[0, 1]) / s, 0.25 * s])
    if m[0, 0] > m[1, 1] and m[0, 0] > m[2, 2]:
        s = math.sqrt(1.0 + m[0, 0] - m[1, 1] - m[2, 2]) * 2
        return np.array([0.25 * s, (m[0, 1] + m[1, 0]) / s, (m[0, 2] + m[2, 0]) / s, (m[2, 1] - m[1, 2]) / s])
    if m[1, 1] > m[2, 2]:
        s = math.sqrt(1.0 + m[1, 1] - m[0, 0] - m[2, 2]) * 2
        return np.array([(m[0, 1] + m[1, 0]) / s, 0.25 * s, (m[1, 2] + m[2, 1]) / s, (m[0, 2] - m[2, 0]) / s])
    s = math.sqrt(1.0 + m[2, 2] - m[0, 0] - m[1, 1]) * 2
    return np.array([(m[0, 2] + m[2, 0]) / s, (m[1, 2] + m[2, 1]) / s, 0.25 * s, (m[1, 0] - m[0, 1]) / s])


def flame_reach(pts, faces, fire):
    """Each fire vertex's reach along its flame: 0 where it meets the body (or, a flame on its own, at its point nearest the body's), 1
    at its farthest (by the way over its faces), within each flame (a connected piece of fire)."""
    n = len(pts)
    edges = {}
    on_body = set()
    fire_v = set()
    for (ids, _), f in zip(faces, fire):
        if f:
            fire_v.update(ids)
            for i in range(len(ids)):
                a, b = ids[i], ids[(i + 1) % len(ids)]
                if a != b:
                    d = float(np.linalg.norm(pts[a] - pts[b]))
                    edges.setdefault(a, []).append((b, d))
                    edges.setdefault(b, []).append((a, d))
        else:
            on_body.update(ids)
    body_pts = pts[sorted(on_body)] if on_body else None
    reach = np.zeros(n)
    seen = set()
    import heapq
    for start in sorted(fire_v):
        if start in seen:
            continue
        comp = []
        stack = [start]
        seen.add(start)
        while stack:
            v = stack.pop()
            comp.append(v)
            for w, _ in edges.get(v, []):
                if w not in seen:
                    seen.add(w)
                    stack.append(w)
        roots = [v for v in comp if v in on_body]
        if not roots:
            if body_pts is not None and len(body_pts):
                dmin = [float(np.min(np.linalg.norm(body_pts - pts[v], axis=1))) for v in comp]
                best = min(dmin)
                roots = [v for v, d in zip(comp, dmin) if d <= best + 0.05 * UNIT]
            else:
                roots = [min(comp, key=lambda v: pts[v][1])]
        dist = {v: math.inf for v in comp}
        heap = []
        for r in roots:
            dist[r] = 0.0
            heapq.heappush(heap, (0.0, r))
        while heap:
            d, v = heapq.heappop(heap)
            if d > dist[v]:
                continue
            for w, e in edges.get(v, []):
                if d + e < dist.get(w, math.inf):
                    dist[w] = d + e
                    heapq.heappush(heap, (d + e, w))
        far = max(d for d in dist.values() if d < math.inf) if any(d < math.inf for d in dist.values()) else 0.0
        for v in comp:
            reach[v] = 0.0 if far <= 1e-9 or dist[v] == math.inf else dist[v] / far
    return reach


def main():
    out_dir = sys.argv[sys.argv.index("--out") + 1] if "--out" in sys.argv else None
    m = itsu_lite_view.Model()
    nb = len(m.bones)
    world = np.array([to_game(m.rest[b]) for b in range(nb)])
    parts = []  # (name, kind, verts[(pos, uv, nrm, [(bone, w)], col)], quads)

    def add_part(name, kind, pts_file, faces, bws, colours, reach=None):
        """A part from file-space points; faces [(ids, colour)]; each vertex's weights; a vertex split by its face's colour."""
        pts = to_game(pts_file)
        index = {}
        verts = []
        quads = []
        normal = {}
        for ids, col in faces:
            p3 = pts[ids]
            # the game's frame is mirrored once (x and z flipped: a turn, not a mirror), so the winding holds
            nn = np.cross(p3[1] - p3[0], p3[2] - p3[0])
            if len(ids) == 4:
                nn = nn + np.cross(p3[2] - p3[0], p3[3] - p3[0])
            key_c = tuple(np.round(col, 4))
            for v in ids:
                normal[(v, key_c)] = normal.get((v, key_c), np.zeros(3)) + nn
        for ids, col in faces:
            key_c = tuple(np.round(col, 4))
            q = []
            for v in ids:
                k = (v, key_c)
                if k not in index:
                    nn = normal[k]
                    ln = np.linalg.norm(nn)
                    r = 0.0 if reach is None else float(reach[v])
                    index[k] = len(verts)
                    verts.append((pts[v], (0.5, r), nn / ln if ln > 1e-12 else np.array([0.0, 1.0, 0.0]), bws[v], col))
                q.append(index[k])
            quads.append(q if len(q) == 4 else [q[0], q[1], q[2], q[2]])
        parts.append((name, kind, verts, quads))

    for mesh in m.meshes:
        name = mesh["name"]
        faces = [(ids, np.asarray(col, float)) for ids, col in mesh["faces"]]
        if name == ARCH:
            # the owner's black flame arch as they made it (the owner: "forget the ribbon in the transformed state, mine looks good
            # enough"): their colours, carried by the chest as they weighted it
            add_part(name, RIBBON, mesh["pts"], faces, mesh["bw"], None)
            continue
        if name in FIRE_MESHES:
            is_fire = [tuple(int(round(c * 255)) for c in col) in FIRE_COLOURS for _, col in faces]
            reach = flame_reach(mesh["pts"], faces, is_fire)
            add_part(name, BODY, mesh["pts"], [f for f, x in zip(faces, is_fire) if not x], mesh["bw"], None)
            add_part(name + " fire", FIRE, mesh["pts"], [f for f, x in zip(faces, is_fire) if x], mesh["bw"], None, reach)
            continue
        add_part(name, HAIR if name == "Copper mane" else BODY, mesh["pts"], faces, mesh["bw"], None)
    names = list(m.bones)
    parent = list(m.parent)
    # ---- the clips
    clips = []
    for src, name in CLIPS.items():
        anim = m.clips[src]
        length = float(anim["length"])
        loop = anim.get("loop") == "loop"
        frames = max(2, int(round(length * FPS)) + 1)
        channels = []
        animated = {m.index[u] for u in (anim.get("animators") or {}) if u in m.index}
        for b in sorted(animated):
            values = []
            any_turn = False
            for i in range(frames):
                r = m.channel(anim, b, "rotation", min(length, i / FPS))
                if r is None:
                    break
                any_turn = True
                rf = itsu_lite_view.rot(r)
                values.append(quat(F @ rf @ F))
            if any_turn:
                for i in range(1, len(values)):
                    if float(np.dot(values[i], values[i - 1])) < 0:
                        values[i] = -values[i]
                channels.append((b, 0, values))
            mv = [m.channel(anim, b, "position", min(length, i / FPS)) for i in range(frames)]
            if mv[0] is not None:
                rest_t = world[b] - (world[m.parent[b]] if m.parent[b] >= 0 else 0.0)
                channels.append((b, 1, [rest_t + to_game(x) for x in mv]))
        clips.append((name, frames, channels, loop))
    # ---- written
    out = io.BytesIO()
    w = out.write
    w(b"SRY1")
    w(struct.pack(">i", 3))
    w(struct.pack(">i", nb))
    for b in range(nb):
        nm = names[b].encode("utf-8")
        w(struct.pack(">H", len(nm)) + nm)
        w(struct.pack(">h", parent[b]))
        t = world[b] - (world[parent[b]] if parent[b] >= 0 else 0.0)
        w(struct.pack(">3f", *t))
        w(struct.pack(">4f", 0.0, 0.0, 0.0, 1.0))
        w(struct.pack(">3f", 1.0, 1.0, 1.0))
        o = world[b]
        for row in ((1, 0, 0, -o[0]), (0, 1, 0, -o[1]), (0, 0, 1, -o[2])):
            w(struct.pack(">4f", *row))
    w(struct.pack(">i", len(parts)))
    total = 0
    kinds = {}
    for name, kind, verts, quads in parts:
        if len(verts) > 65535:
            raise SystemExit(f"{name}: {len(verts)} vertices")
        nm = name.encode("utf-8")
        w(struct.pack(">H", len(nm)) + nm)
        w(struct.pack(">b", kind))
        w(struct.pack(">ii", len(verts), len(quads)))
        for p, uv, n, bw, col in verts:
            for c in p:
                w(struct.pack(">h", int(round(max(-1.0, min(1.0, c / EXTENT)) * 32767))))
            w(struct.pack(">HH", int(round(min(max(uv[0], 0.0), 1.0) * 65535)), int(round(min(max(uv[1], 0.0), 1.0) * 65535))))
            w(struct.pack(">bbb", *(int(round(max(-1.0, min(1.0, c)) * 127)) for c in n)))
            bw = sorted(bw, key=lambda x: -x[1])[:4]
            tw = sum(x[1] for x in bw)
            ws = [int(round(x[1] / tw * 255)) for x in bw]
            ws[0] += 255 - sum(ws)
            bw = bw + [(0, 0.0)] * (4 - len(bw))
            ws = ws + [0] * (4 - len(ws))
            w(struct.pack(">4H", *(x[0] for x in bw)))
            w(struct.pack(">BBBB", *ws))
            w(struct.pack(">BBB", *(int(round(min(max(c, 0.0), 1.0) * 255)) for c in col)))
        for q in quads:
            w(struct.pack(">4H", *q))
        total += len(quads)
        kinds[kind] = kinds.get(kind, 0) + len(quads)
    w(struct.pack(">i", len(clips)))
    for name, frames, channels, loop in clips:
        nm = name.encode("utf-8")
        w(struct.pack(">H", len(nm)) + nm)
        w(struct.pack(">f", FPS))
        w(struct.pack(">i", frames))
        w(struct.pack(">i", len(channels)))
        for b, kind, values in channels:
            w(struct.pack(">h", b))
            w(struct.pack(">b", kind))
            for v in values:
                if kind == 0:
                    w(struct.pack(">4h", *(int(round(max(-1.0, min(1.0, c)) * 32767)) for c in v)))
                else:
                    w(struct.pack(">3f", *v))
    model_path = os.path.join(out_dir, "itsumade.sry") if out_dir else OUT_MODEL
    texture_path = os.path.join(out_dir, "itsumade.png") if out_dir else OUT_TEXTURE
    if out_dir:
        os.makedirs(out_dir, exist_ok=True)
    with open(model_path, "wb") as h:
        h.write(gzip.compress(out.getvalue(), compresslevel=9, mtime=0))
    Image.new("RGB", (16, 16), (255, 255, 255)).save(texture_path, "PNG", optimize=True)
    print(f"itsumade: {len(parts)} parts, {total} faces (by kind {kinds}), {nb} bones, {len(clips)} clips "
          f"{[(c[0], c[1], len(c[2])) for c in clips]}")


if __name__ == "__main__":
    main()
