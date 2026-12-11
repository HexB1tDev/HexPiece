#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.8.8: the Bakotsu (input/bakotsu/Bakotsu_-_Dread_Moves.bbmodel: twelve meshes skinned to a 78-bone armature, a 128 x 144
atlas, 25 clips, read by tools/itsu_lite_view.Model as the Itsumade's is) baked to the game's model (assets/hexhaki/bakotsu/bakotsu.sry, a DragonModel of version
3, read by dragon/DragonModel, posed by bakotsu/BakoForm and drawn by client/bakotsu/BakoFx) and its texture (textures/piece/bakotsu/
bakotsu.png: its atlas as it is):

- the frame: the file's creature already faces -Z with its right at +X, as the game's models do (the Itsumade's faced +Z and was
  turned round: tools/itsumade_lite_bake.py), UNIT file units to a model unit (a Blockbench pixel: 1/16 of a block at the scale of 1);
- the bones: its 78 (their names), each at its origin from its parent's, no rest turns;
- the parts: its meshes, each corner at its own place in its atlas (a vertex split where its faces' corners differ),
  smooth normals within a mesh; skinned by its weights. Kinds: the copied ribbon RIBBON (drawn full bright, as the Itsumade's
  arch), the rest BODY;
- its clips, every one (their names in CLIPS): each bone's turn (a quaternion) and its place where the clip moves it, at FPS
  frames a second.

Usage: python3 tools/bakotsu_bake.py [--out DIR]
"""
import gzip
import io
import os
import struct
import sys
import base64

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import itsu_lite_view  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "input", "bakotsu", "Bakotsu_-_Dread_Moves.bbmodel")
OUT_MODEL = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "bakotsu", "bakotsu.sry")
OUT_TEXTURE = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "textures", "piece", "bakotsu", "bakotsu.png")
UNIT = 16.0
EXTENT = 128.0
FPS = 24.0
BODY, RIBBON = 0, 3
RIBBON_MESH = "Copied Itsumade ribbon"
CLIPS = {
    "Z - Transformation": "transform", "Z - Revert": "revert",
    "X - Abyss Teleport (Departure)": "teleport_out", "X - Abyss Teleport (Arrival)": "teleport_in",
    "C - Absolute Zero": "absolute_zero", "V - Death's Gallop": "deaths_gallop", "B - Hell's Stomp": "hells_stomp",
    "N - Frozen Underworld": "frozen_underworld",
    "Bite": "bite", "Double Hoof Slam": "hoof_slam", "Forward Kick": "kick_front", "Gallop": "gallop", "Hind Leg Stretch": "stretch",
    "Idle": "idle", "Jump": "jump", "Land": "land", "Rear Kick": "kick_rear", "Rear Up": "rear_up", "Resting Hind Hoof": "rest_hoof",
    "Roar": "roar", "Skull Beam Pose": "skull_beam", "Sprint": "sprint", "Tail Swish": "tail_swish", "Turn": "turn", "Walk": "walk",
}


def to_game(p):
    return np.asarray(p, float) / UNIT


def quat(m):
    t = m[0, 0] + m[1, 1] + m[2, 2]
    if t > 0:
        s = np.sqrt(t + 1.0) * 2
        return np.array([(m[2, 1] - m[1, 2]) / s, (m[0, 2] - m[2, 0]) / s, (m[1, 0] - m[0, 1]) / s, 0.25 * s])
    if m[0, 0] > m[1, 1] and m[0, 0] > m[2, 2]:
        s = np.sqrt(1.0 + m[0, 0] - m[1, 1] - m[2, 2]) * 2
        return np.array([0.25 * s, (m[0, 1] + m[1, 0]) / s, (m[0, 2] + m[2, 0]) / s, (m[2, 1] - m[1, 2]) / s])
    if m[1, 1] > m[2, 2]:
        s = np.sqrt(1.0 + m[1, 1] - m[0, 0] - m[2, 2]) * 2
        return np.array([(m[0, 1] + m[1, 0]) / s, 0.25 * s, (m[1, 2] + m[2, 1]) / s, (m[0, 2] - m[2, 0]) / s])
    s = np.sqrt(1.0 + m[2, 2] - m[0, 0] - m[1, 1]) * 2
    return np.array([(m[0, 2] + m[2, 0]) / s, (m[1, 2] + m[2, 1]) / s, 0.25 * s, (m[1, 0] - m[0, 1]) / s])


def parts_of(m):
    """[(name, kind, verts[(pos, uv, nrm, [(bone, w)])], quads)]: each mesh with its corners' own places in the atlas."""
    d = m.d
    tex = d["textures"][0]
    uw = float(tex.get("uv_width", tex.get("width", 128)))
    uh = float(tex.get("uv_height", tex.get("height", 144)))
    meshes = {mm["name"]: mm for mm in m.meshes}
    out = []
    for e in d["elements"]:
        if e.get("type") != "mesh":
            continue
        mesh = meshes[e["name"]]
        keys = list(e["vertices"].keys())
        at = {k: i for i, k in enumerate(keys)}
        pts = to_game(mesh["pts"])
        normal = np.zeros((len(keys), 3))
        faces = []
        for f in e["faces"].values():
            vs = f["vertices"]
            if len(vs) < 3:
                continue
            ids = [at[v] for v in vs]
            uv = f.get("uv", {})
            corners = [(at[v], tuple(np.round(np.array(uv.get(v, [0.0, 0.0]), float) / (uw, uh), 6))) for v in vs]
            p3 = pts[ids]
            nn = np.cross(p3[1] - p3[0], p3[2] - p3[0])
            if len(ids) == 4:
                nn = nn + np.cross(p3[2] - p3[0], p3[3] - p3[0])
            for i in ids:
                normal[i] += nn
            faces.append(corners)
        index = {}
        verts = []
        quads = []
        for corners in faces:
            q = []
            for k in corners:
                if k not in index:
                    nn = normal[k[0]]
                    ln = np.linalg.norm(nn)
                    index[k] = len(verts)
                    verts.append((pts[k[0]], k[1], nn / ln if ln > 1e-12 else np.array([0.0, 1.0, 0.0]), mesh["bw"][k[0]]))
                q.append(index[k])
            quads.append(q if len(q) == 4 else [q[0], q[1], q[2], q[2]])
        out.append((e["name"], RIBBON if e["name"] == RIBBON_MESH else BODY, verts, quads))
    return out


def main():
    out_dir = sys.argv[sys.argv.index("--out") + 1] if "--out" in sys.argv else None
    m = itsu_lite_view.Model(SRC)
    nb = len(m.bones)
    world = np.array([to_game(m.rest[b]) for b in range(nb)])
    parts = parts_of(m)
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
            for i in range(frames):
                r = m.channel(anim, b, "rotation", min(length, i / FPS))
                if r is None:
                    break
                values.append(quat(itsu_lite_view.rot(r)))
            if values:
                for i in range(1, len(values)):
                    if float(np.dot(values[i], values[i - 1])) < 0:
                        values[i] = -values[i]
                channels.append((b, 0, values))
            mv = [m.channel(anim, b, "position", min(length, i / FPS)) for i in range(frames)]
            if mv[0] is not None:
                rest_t = world[b] - (world[m.parent[b]] if m.parent[b] >= 0 else 0.0)
                channels.append((b, 1, [rest_t + to_game(x) for x in mv]))
        clips.append((name, frames, channels, loop))
    out = io.BytesIO()
    w = out.write
    w(b"SRY1")
    w(struct.pack(">i", 3))
    w(struct.pack(">i", nb))
    for b in range(nb):
        nm = m.bones[b].encode("utf-8")
        w(struct.pack(">H", len(nm)) + nm)
        w(struct.pack(">h", m.parent[b]))
        t = world[b] - (world[m.parent[b]] if m.parent[b] >= 0 else 0.0)
        w(struct.pack(">3f", *t))
        w(struct.pack(">4f", 0.0, 0.0, 0.0, 1.0))
        w(struct.pack(">3f", 1.0, 1.0, 1.0))
        o = world[b]
        for row in ((1, 0, 0, -o[0]), (0, 1, 0, -o[1]), (0, 0, 1, -o[2])):
            w(struct.pack(">4f", *row))
    w(struct.pack(">i", len(parts)))
    total = 0
    for name, kind, verts, quads in parts:
        if len(verts) > 65535:
            raise SystemExit(f"{name}: {len(verts)} vertices")
        nm = name.encode("utf-8")
        w(struct.pack(">H", len(nm)) + nm)
        w(struct.pack(">b", kind))
        w(struct.pack(">ii", len(verts), len(quads)))
        for p, uv, n, bw in verts:
            if np.max(np.abs(p)) > EXTENT:
                raise SystemExit(f"{name}: a point beyond the model's extent")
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
            w(struct.pack(">BBB", 255, 255, 255))
        for q in quads:
            w(struct.pack(">4H", *q))
        total += len(quads)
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
    model_path = os.path.join(out_dir, "bakotsu.sry") if out_dir else OUT_MODEL
    texture_path = os.path.join(out_dir, "bakotsu.png") if out_dir else OUT_TEXTURE
    os.makedirs(os.path.dirname(model_path), exist_ok=True)
    os.makedirs(os.path.dirname(texture_path), exist_ok=True)
    with open(model_path, "wb") as h:
        h.write(gzip.compress(out.getvalue(), compresslevel=9, mtime=0))
    tex = m.d["textures"][0]
    Image.open(io.BytesIO(base64.b64decode(tex["source"].split(",", 1)[1]))).convert("RGBA").save(texture_path, "PNG", optimize=True)
    skull = world[m.bones.index("Skull")]
    hoof = world[m.bones.index("FL_Hoof")]
    print(f"bakotsu: {len(parts)} parts, {total} faces, {nb} bones, {len(clips)} clips; skull at {np.round(skull, 2)} "
          f"(before the hooves: its face toward -Z), a hoof at {np.round(hoof, 2)}; {sum(len(v) for _, _, v, _ in parts)} vertices")


if __name__ == "__main__":
    main()
