#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.3.4 (the owner: "Replace the itsumade model with this one ... use my animations and create your own"): the owner's Itsumade in
Blockbench (input/itsumade_v2/Itsumade_Compressed.bbmodel: "<lz>"-packed, tools/bbmodel_unpack.py), baked to the game's model
(assets/hexhaki/itsumade/itsumade.sry, a DragonModel of version 3, read by dragon/DragonModel) and its texture
(textures/piece/itsumade/itsumade.png), as tools/itsumade_rig_bake.py baked the Blender rig it was made from:

- the frame: the Blockbench file is the same creature turned half round and four times larger than the game's frame (+Y up, the face
  toward -Z, units of ItsuForm.SCALE blocks): every point (x, y, z) -> (-x/4, y/4, -z/4), every turn (rx, ry, rz) -> (-rx, ry, -rz);
- the bones: every group (its origin; no rest turns: every frame is the model's axes, as itsumade/ItsuForm expects);
- the parts: every mesh, each on its group's bone alone (Blockbench parts are rigid), the meshes of one part's name gathered into one
  part (its name without " * bone"); its kind (body, fire, ribbon, hair) by the old model's own (the same names) or by what it is;
  quads kept (wound round their middle), triangles as quads with their last corner twice; each corner its own uv; normals smooth
  within a mesh;
- the texture: the owner's two (the plumage, 2048 square; the painted head, 3030 x 2685, its uvs in 256 units of its height) side by
  side in one atlas;
- the owner's eight animations, as clips at FPS frames a second: each animated bone's turn (a quaternion) and place.

Blockbench shows an animated turn (x, y, z) as (-x, -y, z) on the bone and a move (x, y, z) as (-x, y, z) (its animators' own sign
convention); both are read that way here.

After 4.8.2: the owner's head, mane and neck-root rework (input/itsumade_v4/Itsumade_Head_Mane_NeckRoot_Rework.bbmodel: the neck's
last pieces widened into the head) is the source; its mane (MANE_REMADE) is left out for the remade one (tools/itsumade_mane.py), as the
owner chose ("Remake mane and flames": their model kept as it is).
Usage: python3 tools/itsumade_bb_bake.py [--raw] (--raw: the keys as written, without that convention: for comparison only)
"""
import base64
import gzip
import io
import json
import math
import os
import re
import struct
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bbmodel_unpack  # noqa: E402
import mesh_reduce  # noqa: E402
import itsumade_mane  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
# after 4.8.2 the owner's own rework of the head's mane ("Updated mane model for the head (adapt it to our stuff)": the old hanging locks,
# the nape's locks and the carved strands gone, a sculpted mane of swept locks and undercoat on the head in their place), the rest the
# same model as input/itsumade_v2/Itsumade_Compressed.bbmodel
SRC = os.path.join(ROOT, "input", "itsumade_v4", "Itsumade_Head_Mane_NeckRoot_Rework.bbmodel.gz")
OUT_MODEL = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "itsumade", "itsumade.sry")
OUT_TEXTURE = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "textures", "piece", "itsumade", "itsumade.png")
EXTENT = 128.0
FPS = 30.0  # the owner's keys are at 30 (fast_forward_flight at 60)
UNIT = 4.0
# the atlas: the plumage at (0, 0) at its own 2048, the painted head beside it scaled to HEAD_W wide
ATLAS_W, ATLAS_H = 4096, 2048
HEAD_W = 2048
BODY, FIRE, RIBBON, HAIR = 0, 2, 3, 4
# after 4.8.2: the file's mane, left out for the remade one (tools/itsumade_mane.py)
MANE_REMADE = ("Sculpted mane", "Fine bronze strand lights", "Beard framing sickle")
# clips made into loops: their last seconds crossfaded into their first (fast_forward_flight's 4 s of beats end off its start)
LOOP_FADE = {"fast_forward_flight": 0.4}
# the phone's budget (the owner plays on a phone: 140k faces is near five times the old Itsumade's 30k): each mesh of more than
# KEEP_SMALL faces cut to its share (tools/mesh_reduce.py: kept vertices keep their places and uvs, seams never move)
KEEP_SMALL = 6
SHARES = [
    (("Painted Head",), 0.3), (("Painted Jaw",), 0.35), (("Upper tooth", "Lower tooth", "Inset gum"), 0.3),
    (("Joint lining",), 0.3), (("Ventral shield incisions", "Soft lip of every belly shield", "Short lateral shield creases"), 0.35),
    (("Dorsal flick", "Cloud mantle", "Flame collar", "Terminal fire", "Black cloud", "Cloud collar", "Ember ruff"), 0.45),
    (("Carved flowing mane striae", "Fine bronze strand lights"), 0.5),
    (("Sculpted mane",), 0.7),
    (("L  /  crimson remex", "R  /  crimson remex", "L  /  saffron", "R  /  saffron", "L  /  celadon", "R  /  celadon", "L  /  dorsal",
      "R  /  dorsal", "L  /  shoulder covert", "R  /  shoulder covert", "L  /  tibial", "R  /  tibial", "L  /  rump", "R  /  rump"), 0.6),
]
SHARE_REST = 0.5
# a mesh whose faces each sample a flat patch of the texture (at most TINY texels across: most of the owner's, the plumage's swatches)
# is given its colours as vertex colours instead (the game multiplies them in; their uvs on a white texel), so the reduction keeps
# the colour edges and folds the rest freely; corners within COLOUR_TOL of each other are one colour
TINY = 8.0
TINY_SHARE = 0.9
COLOUR_TOL = 0.05


def share_of(name):
    for names, share in SHARES:
        if name.startswith(names):
            return share
    return SHARE_REST
# the old model's kinds by name (the same parts), then by what a part is
OLD_KINDS = {
    "Beard framing sickle": HAIR, "Black cloud": RIBBON, "Cloud collar  /  incised comma": RIBBON, "Cloud mantle": RIBBON,
    "Continuous flame-edged dorsal fin": FIRE, "Deep mane lock": HAIR, "Dorsal flick": FIRE, "Ember ruff": FIRE, "Flame collar": FIRE,
    "Mane  /": HAIR, "Nape  /": HAIR, "Surface mane lock": HAIR, "Terminal fire": FIRE, "Carved flowing mane striae": HAIR,
    "Fine bronze strand lights": HAIR, "Sculpted mane": HAIR,
}


def kind_of(name, bone):
    for key, kind in OLD_KINDS.items():
        if name.startswith(key):
            return kind
    if bone.startswith(("Lock.", "Mane.")):
        return HAIR
    return BODY


def to_old(p):
    return np.array([-p[0] / UNIT, p[1] / UNIT, -p[2] / UNIT], float)


def rot(deg):
    x, y, z = (math.radians(a) for a in deg)
    cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
    rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
    ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return rz @ ry @ rx


def quat(m):
    t = m[0, 0] + m[1, 1] + m[2, 2]
    if t > 0:
        s = math.sqrt(t + 1.0) * 2
        w, x, y, z = 0.25 * s, (m[2, 1] - m[1, 2]) / s, (m[0, 2] - m[2, 0]) / s, (m[1, 0] - m[0, 1]) / s
    elif m[0, 0] > m[1, 1] and m[0, 0] > m[2, 2]:
        s = math.sqrt(1.0 + m[0, 0] - m[1, 1] - m[2, 2]) * 2
        w, x, y, z = (m[2, 1] - m[1, 2]) / s, 0.25 * s, (m[0, 1] + m[1, 0]) / s, (m[0, 2] + m[2, 0]) / s
    elif m[1, 1] > m[2, 2]:
        s = math.sqrt(1.0 + m[1, 1] - m[0, 0] - m[2, 2]) * 2
        w, x, y, z = (m[0, 2] - m[2, 0]) / s, (m[0, 1] + m[1, 0]) / s, 0.25 * s, (m[1, 2] + m[2, 1]) / s
    else:
        s = math.sqrt(1.0 + m[2, 2] - m[0, 0] - m[1, 1]) * 2
        w, x, y, z = (m[1, 0] - m[0, 1]) / s, (m[0, 2] + m[2, 0]) / s, (m[1, 2] + m[2, 1]) / s, 0.25 * s
    q = np.array([x, y, z, w])
    return q / np.linalg.norm(q)


def eval_num(s):
    try:
        return float(s)
    except (TypeError, ValueError):
        return 0.0


def channel(animator, name, t):
    """A channel's value at t seconds (linear, catmull-rom, step or bezier keys as linear), or None if it has no keys."""
    keys = sorted((k for k in animator.get("keyframes", []) if k["channel"] == name), key=lambda k: float(k["time"]))
    if not keys:
        return None
    vals = [np.array([eval_num(k["data_points"][0].get(a, 0)) for a in "xyz"]) for k in keys]
    times = [float(k["time"]) for k in keys]
    if t <= times[0]:
        return vals[0]
    if t >= times[-1]:
        return vals[-1]
    for i in range(len(times) - 1):
        if times[i] <= t <= times[i + 1]:
            u = (t - times[i]) / max(1e-9, times[i + 1] - times[i])
            if keys[i].get("interpolation") == "step":
                return vals[i]
            if keys[i].get("interpolation") == "catmullrom" or keys[i + 1].get("interpolation") == "catmullrom":
                p0 = vals[i - 1] if i > 0 else vals[i]
                p3 = vals[i + 2] if i + 2 < len(vals) else vals[i + 1]
                p1, p2 = vals[i], vals[i + 1]
                return 0.5 * ((2 * p1) + (-p0 + p2) * u + (2 * p0 - 5 * p1 + 4 * p2 - p3) * u * u + (-p0 + 3 * p1 - 3 * p2 + p3) * u ** 3)
            return vals[i] + (vals[i + 1] - vals[i]) * u
    return vals[-1]


def qmul(a, b):
    """Quaternions (x, y, z, w) multiplied: a then b applied as b first (a * b)."""
    ax, ay, az, aw = a
    bx, by, bz, bw = b
    return np.array([aw * bx + ax * bw + ay * bz - az * by, aw * by - ax * bz + ay * bw + az * bx,
                     aw * bz + ax * by - ay * bx + az * bw, aw * bw - ax * bx - ay * by - az * bz])


def axis_matrix(axis, angle):
    """The rotation (3 x 3) by angle (radians) about a unit axis."""
    x, y, z = axis
    c, s_ = math.cos(angle), math.sin(angle)
    t = 1.0 - c
    return np.array([[t * x * x + c, t * x * y - s_ * z, t * x * z + s_ * y],
                     [t * x * y + s_ * z, t * y * y + c, t * y * z - s_ * x],
                     [t * x * z - s_ * y, t * y * z + s_ * x, t * z * z + c]])


class Mane:
    """4.3.5: the tail's mane turned onto the tail's back: each flick bone's turn (about the tail's line at its root), and the fin's
    vertices each turned by the turn eased along the tail at their own place."""

    def __init__(self, tails, centre, tangent, angle, flicks, fin_names):
        self.tails = tails
        self.centre = centre
        self.tangent = tangent
        self.angle = angle
        self.flicks = flicks
        self.fin_names = fin_names

    def at(self, i, p):
        """Where along tail segment i the point p lies: the axis' point there, its way and the turn there."""
        a = self.centre[i]
        b = self.centre[min(i + 1, len(self.centre) - 1)]
        d = b - a
        dd = float(d @ d)
        u = 0.0 if dd < 1e-12 else min(max(float((p - a) @ d) / dd, 0.0), 1.0)
        j = min(i + 1, len(self.centre) - 1)
        t = self.tangent[i] * (1.0 - u) + self.tangent[j] * u
        t = t / np.linalg.norm(t)
        return a + d * u, t, self.angle[i] * (1.0 - u) + self.angle[j] * u

    def place(self, e, bone, pts):
        if bone in self.flicks:
            c, R = self.flicks[bone][1], self.flicks[bone][2]
            return c + (pts - c) @ R.T
        name = e["name"].split(" • ")[0].strip()
        if bone in self.tails and name.startswith(self.fin_names):
            i = self.tails.index(bone)
            out = []
            for p in pts:
                c, t, ang = self.at(i, p)
                out.append(c + axis_matrix(t, ang) @ (p - c))
            return np.array(out)
        return pts

    def turn(self, bone, q):
        if bone not in self.flicks:
            return q
        r = self.flicks[bone][3]
        out = qmul(qmul(r, q), np.array([-r[0], -r[1], -r[2], r[3]]))
        return out / np.linalg.norm(out)

    def move(self, bone, v):
        return v if bone not in self.flicks else self.flicks[bone][2] @ v


def mane_onto_back(model, names, parent, origin, owner):
    tails = [names.index("Tail.%02d" % k) for k in range(1, 40) if "Tail.%02d" % k in names]
    centre = [np.array(origin[b], float) for b in tails]
    tangent = []
    for i in range(len(tails)):
        a = centre[max(i - 1, 0)] if i == len(tails) - 1 else centre[i]
        b = centre[i] if i == len(tails) - 1 else centre[i + 1]
        tangent.append((b - a) / max(1e-9, np.linalg.norm(b - a)))
    tail_of = {}
    for b in range(len(names)):
        x = b
        while x >= 0 and x not in tails:
            x = parent[x]
        if x >= 0:
            tail_of[b] = tails.index(x)
    fin_names = ("Continuous flame-edged dorsal fin", "Dorsal flick")
    fire = [np.zeros(3) for _ in tails]
    belly = [np.zeros(3) for _ in tails]
    for e in model["elements"]:
        if e.get("type") != "mesh" or e["uuid"] not in owner:
            continue
        b = owner[e["uuid"]]
        if b not in tail_of:
            continue
        i = tail_of[b]
        name = e["name"].split(" • ")[0].strip()
        kind = "fire" if name.startswith(fin_names) else "belly" if name.startswith(("Ventral shield", "Soft lip")) else None
        if kind is None:
            continue
        o = np.array(e["origin"], float)
        r = rot(e.get("rotation", [0, 0, 0]))
        for v in e["vertices"].values():
            p = to_old(o + r @ np.array(v, float)) - centre[i]
            p = p - tangent[i] * float(p @ tangent[i])
            (fire if kind == "fire" else belly)[i][:] += p
    angle = []
    for i in range(len(tails)):
        t = tangent[i]
        f = fire[i] - t * float(fire[i] @ t)
        g = -(belly[i] - t * float(belly[i] @ t))
        if np.linalg.norm(f) < 1e-9 or np.linalg.norm(g) < 1e-9:
            angle.append(None)
            continue
        f = f / np.linalg.norm(f)
        g = g / np.linalg.norm(g)
        angle.append(math.atan2(float(t @ np.cross(f, g)), float(f @ g)))
    # joints with nothing to measure take their neighbour's; then eased along the tail
    for i in range(len(angle)):
        if angle[i] is None:
            near = [angle[j] for j in range(len(angle)) if angle[j] is not None]
            angle[i] = min(near, key=lambda a: 0) if near else 0.0
            for d in range(1, len(angle)):
                for j in (i - d, i + d):
                    if 0 <= j < len(angle) and angle[j] is not None:
                        angle[i] = angle[j]
                        break
                else:
                    continue
                break
    smooth = [float(np.mean(angle[max(0, i - 1):i + 2])) for i in range(len(angle))]
    mane = Mane(tails, centre, tangent, smooth, {}, fin_names)
    # each flick bone turned whole about the tail's line at its root
    for b in range(len(names)):
        if not names[b].startswith("Dorsal flick") or b not in tail_of:
            continue
        i = tail_of[b]
        c, t, ang = mane.at(i, np.array(origin[b], float))
        R = axis_matrix(t, ang)
        mane.flicks[b] = (i, c, R, quat(R))
        origin[b] = c + R @ (np.array(origin[b], float) - c)
    print("the tail's mane turned onto its back (degrees, joint by joint):", [round(math.degrees(a)) for a in smooth])
    return mane


def sample(img, u, v, place):
    """The texture's colour (bilinear, 0 to 1) at a uv in its own units (256 of its height)."""
    h, w = img.shape[0], img.shape[1]
    x = u / place[4] * w - 0.5
    y = v / place[5] * h - 0.5
    x0 = int(math.floor(x))
    y0 = int(math.floor(y))
    fx = x - x0
    fy = y - y0
    x0c, x1c = min(max(x0, 0), w - 1), min(max(x0 + 1, 0), w - 1)
    y0c, y1c = min(max(y0, 0), h - 1), min(max(y0 + 1, 0), h - 1)
    c = (img[y0c, x0c] * (1 - fx) * (1 - fy) + img[y0c, x1c] * fx * (1 - fy) + img[y1c, x0c] * (1 - fx) * fy
         + img[y1c, x1c] * fx * fy)
    return [float(c[0]), float(c[1]), float(c[2])]


def sorted_quad(points):
    """A quad's four corners in order round it (Blockbench keeps them in any order)."""
    c = points.mean(axis=0)
    n = np.cross(points[1] - points[0], points[2] - points[0])
    if np.linalg.norm(n) < 1e-12:
        n = np.cross(points[2] - points[0], points[3] - points[0])
    n = n / max(1e-12, np.linalg.norm(n))
    a = points[0] - c
    a = a - n * (a @ n)
    a = a / max(1e-12, np.linalg.norm(a))
    b = np.cross(n, a)
    ang = [math.atan2((p - c) @ b, (p - c) @ a) for p in points]
    return list(np.argsort(ang))


def main():
    flip = "--raw" not in sys.argv
    full = "--full" in sys.argv
    out_dir = sys.argv[sys.argv.index("--out") + 1] if "--out" in sys.argv else None
    model = bbmodel_unpack.load(SRC)
    # ---- the bones: the groups, parents first
    names, parent, origin, uuid_bone, owner = [], [], [], {}, {}

    def walk(node, p):
        i = len(names)
        names.append(node["name"])
        parent.append(p)
        origin.append(to_old(node["origin"]))
        uuid_bone[node["uuid"]] = i
        for c in node.get("children", []):
            if isinstance(c, str):
                owner[c] = i
            else:
                walk(c, i)

    for g in model["outliner"]:
        if isinstance(g, dict):
            walk(g, -1)
    nb = len(names)
    # ---- 4.3.5 (the owner: "The mane on the tail is wrong again. It's on the side instead of being like on top like we've done
    # before"): the tail's fiery mane (its dorsal fin and its flicks) turned round the tail onto its back (opposite its belly shields),
    # as 4.0.5's bake did for the old model; smoothly along the tail (each joint's turn, eased between joints)
    mane = mane_onto_back(model, names, parent, origin, owner)
    # ---- the textures into the atlas
    tex = []
    for t in model["textures"]:
        tex.append(Image.open(io.BytesIO(base64.b64decode(t["source"].split(",", 1)[1]))).convert("RGB"))
    atlas = Image.new("RGB", (ATLAS_W, ATLAS_H), (255, 255, 255))
    plumage = tex[0].resize((2048, 2048), Image.LANCZOS) if tex[0].size != (2048, 2048) else tex[0]
    atlas.paste(plumage, (0, 0))
    hw, hh = tex[1].size
    head_h = int(round(HEAD_W * hh / hw))
    atlas.paste(tex[1].resize((HEAD_W, head_h), Image.LANCZOS), (2048, 0))
    # a white texel for the vertex-coloured meshes (below the head's painting, the atlas' white)
    white = ((2048.0 + 64.0) / ATLAS_W, (ATLAS_H - 32.0) / ATLAS_H)
    assert head_h < ATLAS_H - 64
    sources = [np.asarray(t, np.float32) / 255.0 for t in tex]
    # where a uv of each texture lands (uv units: 256 of the texture's height; the plumage is square)
    places = [(0.0, 0.0, 2048.0 / ATLAS_W, 2048.0 / ATLAS_H, 256.0, 256.0),
              (2048.0 / ATLAS_W, 0.0, HEAD_W / ATLAS_W, head_h / ATLAS_H, 256.0 * hw / hh, 256.0)]
    # ---- the parts
    parts = {}
    head_pts = []
    mane_texels = []
    for e in model["elements"]:
        if e.get("type") != "mesh":
            continue
        name = e["name"].split(" • ")[0].strip()
        bone = owner.get(e["uuid"], 0)
        if name.startswith(MANE_REMADE):
            # after 4.8.2 (the owner chose: keep their model, remake the mane): the file's mane left out (tools/itsumade_mane.py's in its
            # place), its painted colours read for the new one's
            if name.startswith("Sculpted mane"):
                for f in e["faces"].values():
                    uvs = [f.get("uv", {}).get(v) for v in f["vertices"]]
                    uvs = [x for x in uvs if x is not None]
                    if uvs:
                        t = f.get("texture", 0)
                        t = 0 if t is None or t is False else int(t)
                        mu = np.mean(np.array(uvs, float), axis=0)
                        mane_texels.append(sample(sources[min(t, len(sources) - 1)], mu[0], mu[1], places[min(t, len(places) - 1)]))
            continue
        part = parts.setdefault(name, {"kind": kind_of(name, names[bone]), "verts": [], "quads": [], "index": {}})
        o = np.array(e["origin"], float)
        r = rot(e.get("rotation", [0, 0, 0]))
        keys = list(e["vertices"].keys())
        at = {k: i for i, k in enumerate(keys)}
        pts = np.array([to_old(o + r @ np.array(e["vertices"][k], float)) for k in keys])
        pts = mane.place(e, bone, pts)
        if name == "Painted Head":
            head_pts.extend(pts)
        raw = []
        for f in e["faces"].values():
            vs = f["vertices"]
            if len(vs) < 3:
                continue
            if len(vs) == 4:
                order = sorted_quad(np.array([pts[at[v]] for v in vs]))
                vs = [vs[i] for i in order]
            t = f.get("texture", 0)
            t = 0 if t is None or t is False else int(t)
            raw.append(([at[v] for v in vs], [tuple(f.get("uv", {}).get(v, [0.0, 0.0])) for v in vs], t))
        # flat swatches: each corner's colour sampled where its uv falls, the colours carried instead
        full_mesh = False
        tiny = 0
        for vs, uvs, t in raw:
            us = places[min(t, len(places) - 1)][4]
            texels = sources[min(t, len(sources) - 1)].shape[1] / us
            ext = (np.max(uvs, axis=0) - np.min(uvs, axis=0)) * texels
            tiny += 1 if float(ext.max()) < TINY else 0
        coloured = len(raw) > 0 and tiny >= TINY_SHARE * len(raw)
        if coloured:
            # each corner's colour sampled pulled toward its face's middle (a corner's own uv lies on its swatch's edge, where the
            # swatch beside bleeds in)
            out = []
            for vs, uvs, t in raw:
                mu = np.mean(uvs, axis=0)
                img = sources[min(t, len(sources) - 1)]
                pl = places[min(t, len(places) - 1)]
                out.append((vs, [tuple(sample(img, mu[0] + (u - mu[0]) * 0.3, mu[1] + (vv - mu[1]) * 0.3, pl)) for u, vv in uvs], t))
            raw = out
        else:
            # a painted mesh whose every face is its own island (the mane's locks: a strip of the painting each) cannot be folded
            seen = {}
            for vs, uvs, t in raw:
                for v, a in zip(vs, uvs):
                    seen.setdefault(v, set()).add((round(a[0], 4), round(a[1], 4), t))
            if sum(1 for x in seen.values() if len(x) > 1) > 0.5 * max(1, len(seen)):
                full_mesh = True
        if not full and not full_mesh and len(raw) > KEEP_SMALL:
            want = max(KEEP_SMALL, int(round(len(raw) * share_of(name))))
            if want < len(raw):
                cut = mesh_reduce.reduce(pts, raw, want, COLOUR_TOL if coloured else mesh_reduce.SEAM_EPS)
                if len(cut) < len(raw):
                    raw = cut
        # smooth normals within the mesh: each vertex the area-weighted mean of its faces' normals
        normal = np.zeros((len(pts), 3))
        for vs, uvs, t in raw:
            p3 = [pts[v] for v in vs]
            n = np.cross(p3[1] - p3[0], p3[2] - p3[0])
            if len(vs) == 4:
                n = n + np.cross(p3[2] - p3[0], p3[3] - p3[0])
            for v in vs:
                normal[v] += n
        for vs, uvs, t in raw:
            px, py, pw, ph, us, vs_ = places[min(t, len(places) - 1)]
            ids = []
            for v, a in zip(vs, uvs):
                if coloured:
                    uv = white
                    col = tuple(int(round(min(max(c, 0.0), 1.0) * 255)) for c in a)
                else:
                    u, vv = a
                    uv = (px + min(max(u / us, 0.0), 1.0) * pw, py + min(max(vv / vs_, 0.0), 1.0) * ph)
                    col = (255, 255, 255)
                key = (e["uuid"], v, round(uv[0], 6), round(uv[1], 6), col)
                idx = part["index"].get(key)
                if idx is None:
                    n = normal[v]
                    ln = np.linalg.norm(n)
                    idx = len(part["verts"])
                    part["index"][key] = idx
                    part["verts"].append((pts[v], uv, n / ln if ln > 1e-12 else np.array([0.0, 1.0, 0.0]), bone, col))
                ids.append(idx)
            part["quads"].append(ids if len(ids) == 4 else [ids[0], ids[1], ids[2], ids[2]])
    # ---- after 4.8.2: the new mane (tools/itsumade_mane.py): its bones under the Head, its locks skinned along them
    cols = np.array(mane_texels, float)
    lum = cols @ np.array([0.3, 0.59, 0.11])
    order = np.argsort(lum)
    palette = [np.median(cols, axis=0) * 255.0, cols[order[int(0.12 * len(order))]] * 255.0, cols[order[int(0.92 * len(order))]] * 255.0]
    head_bone = names.index("Head")
    new_bones, new_parts = itsumade_mane.build(np.array(head_pts), palette, head_bone)
    first = len(names)
    for bname, bparent, borigin in new_bones:
        names.append(bname)
        parent.append(first + bparent[1] if isinstance(bparent, tuple) else bparent)
        origin.append(np.asarray(borigin, float))
    nb = len(names)

    def bone_of(i):
        return i if not isinstance(i, tuple) else first + i[1]
    for pname, (verts, quads) in new_parts.items():
        parts[pname] = {"kind": HAIR, "verts": [(pos, white, nrm, [(bone_of(b), w) for b, w in bw], col)
                                                for pos, nrm, bw, col in verts], "quads": quads, "index": {}}
    print(f"the mane remade: {len(new_bones)} bones, palette {[tuple(int(c) for c in x) for x in palette]}")
    for name, part in parts.items():
        if len(part["verts"]) > 65535:
            raise SystemExit(f"{name}: {len(part['verts'])} vertices (more than a part may hold)")
    # ---- the owner's animations
    clips = []
    for anim in model.get("animations", []):
        length = float(anim.get("length", 0.0))
        fade = LOOP_FADE.get(anim["name"], 0.0)
        # a clip made into a loop: its last FADE seconds crossfaded into its first (so it runs on seamlessly, FADE shorter)
        frames = max(2, int(round((length - fade) * FPS)) + 1)
        nfade = int(round(fade * FPS))
        channels = []
        for uid, animator in (anim.get("animators") or {}).items():
            b = uuid_bone.get(uid)
            if b is None:
                continue
            has_r = any(k["channel"] == "rotation" for k in animator.get("keyframes", []))
            has_p = any(k["channel"] == "position" for k in animator.get("keyframes", []))
            root = parent[b] < 0
            if has_r:
                def turn_at(t):
                    d = channel(animator, "rotation", t)
                    if flip:
                        d = np.array([-d[0], -d[1], d[2]])
                    return mane.turn(b, quat(rot([-d[0], d[1], -d[2]])))
                values = []
                for i in range(frames):
                    q = turn_at(i / FPS)
                    if i < nfade:
                        # the clip's end (t + its kept length) handing over to its start
                        e = turn_at(i / FPS + (frames - 1) / FPS)
                        u = i / nfade
                        if float(np.dot(e, q)) < 0.0:
                            e = -e
                        q = e * (1.0 - u) + q * u
                        q = q / np.linalg.norm(q)
                    values.append(q)
                channels.append((b, 0, values))
            if has_p:
                rest = origin[b] - (origin[parent[b]] if parent[b] >= 0 else 0.0)

                def move_at(t):
                    d = channel(animator, "position", t)
                    if flip:
                        d = np.array([-d[0], d[1], d[2]])
                    return mane.move(b, np.array([-d[0] / UNIT, d[1] / UNIT, -d[2] / UNIT]))
                raw = [move_at(i / FPS) for i in range(frames)]
                ends = [move_at(i / FPS + (frames - 1) / FPS) for i in range(nfade)]
                if root:
                    # the root's travel (fast_forward_flight flies 36 units ahead and weaves 4 aside): the game moves the creature
                    # itself, so only its rise and fall stay, about their mean
                    mean = float(np.mean([r[1] for r in raw]))
                    raw = [np.array([0.0, r[1] - mean, 0.0]) for r in raw]
                    ends = [np.array([0.0, r[1] - mean, 0.0]) for r in ends]
                values = []
                for i in range(frames):
                    v = raw[i]
                    if i < nfade:
                        u = i / nfade
                        v = ends[i] * (1.0 - u) + v * u
                    values.append(rest + v)
                channels.append((b, 1, values))
        clips.append((anim["name"], frames, channels))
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
        t = origin[b] - (origin[parent[b]] if parent[b] >= 0 else 0.0)
        w(struct.pack(">3f", *t))
        w(struct.pack(">4f", 0.0, 0.0, 0.0, 1.0))
        w(struct.pack(">3f", 1.0, 1.0, 1.0))
        o = origin[b]
        for row in ((1, 0, 0, -o[0]), (0, 1, 0, -o[1]), (0, 0, 1, -o[2])):
            w(struct.pack(">4f", *row))
    w(struct.pack(">i", len(parts)))
    total = 0
    kinds = {}
    for name, part in parts.items():
        nm = name.encode("utf-8")
        w(struct.pack(">H", len(nm)) + nm)
        w(struct.pack(">b", part["kind"]))
        w(struct.pack(">ii", len(part["verts"]), len(part["quads"])))
        for p, uv, n, bone, col in part["verts"]:
            for c in p:
                w(struct.pack(">h", int(round(max(-1.0, min(1.0, c / EXTENT)) * 32767))))
            w(struct.pack(">HH", int(round(min(max(uv[0], 0.0), 1.0) * 65535)), int(round(min(max(uv[1], 0.0), 1.0) * 65535))))
            w(struct.pack(">bbb", *(int(round(max(-1.0, min(1.0, c)) * 127)) for c in n)))
            if isinstance(bone, list):
                # a blend (the remade mane's locks): up to four bones, their weights in 255ths summing to 255
                bw = sorted(bone, key=lambda x: -x[1])[:4]
                total_w = sum(x[1] for x in bw)
                ws = [int(round(x[1] / total_w * 255)) for x in bw]
                ws[0] += 255 - sum(ws)
                bw = bw + [(0, 0.0)] * (4 - len(bw))
                ws = ws + [0] * (4 - len(ws))
                w(struct.pack(">4H", *(x[0] for x in bw)))
                w(struct.pack(">BBBB", *ws))
            else:
                w(struct.pack(">4H", bone, 0, 0, 0))
                w(struct.pack(">BBBB", 255, 0, 0, 0))
            w(struct.pack(">BBB", *col))
        for q in part["quads"]:
            w(struct.pack(">4H", *q))
        total += len(part["quads"])
        kinds[part["kind"]] = kinds.get(part["kind"], 0) + len(part["quads"])
    w(struct.pack(">i", len(clips)))
    for name, frames, channels in clips:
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
    atlas.save(texture_path, "PNG", optimize=True)
    print(f"itsumade: {len(parts)} parts, {total} faces (by kind {kinds}), {nb} bones, {len(clips)} clips "
          f"{[(c[0], c[1], len(c[2])) for c in clips]}; flip={flip}")


if __name__ == "__main__":
    main()
