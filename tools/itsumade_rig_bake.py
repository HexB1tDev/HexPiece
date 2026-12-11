#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.0.4 (the owner, with input/itsumade/rigged/Saint_Marcus_Mars_Itsumade.blend: "All you have to do in this model is animate it
properly. I gave every fucking bone a fucking bending thing ... Get rid of the previous one"): the owner's rigged Itsumade baked for the
game in the dragon's model format, version 3 (dragon/DragonModel: a colour per vertex, bone ids 16 bits wide: the rig has over a thousand
deforming bones), read by itsumade/ItsuForm and client/itsumade/ItsuFx. It replaces the old model and tools/itsumade_bake.py entirely.

Run it from the repository's root with Blender's own Python module (CI does not need it: its outputs are committed). bpy 5.3 aborts
("InitGoogleLogging() twice") when it runs a script FILE, so the file's text is handed to -c:
    python3 -m venv /tmp/bpy && /tmp/bpy/bin/pip install bpy pillow
    /tmp/bpy/bin/python -c "$(cat tools/itsumade_rig_bake.py)" [--ratio 0.02]
It writes src/main/resources/assets/hexhaki/itsumade/itsumade.sry and src/main/resources/assets/hexhaki/textures/piece/itsumade/itsumade.png.

What it keeps of the owner's file, exactly:
- every DEFORMING bone of the rig "ITSUMADE  |  Pose Rig" (the "guide." and "local." helpers are not bones of the game), at its own
  head, EXCEPT the feathers' (Flight, Saffron, Celadon, Dorsal*, Shoulder.*): each of those hangs from a guide whose ARMATURE
  constraints carry it as a blend of the wing's bones (its last constraint: Wing.Shoulder 0.52 and Wing.Camber.01 0.44, ...; the
  first, its own local bone, is still at rest), so in the game its vertices take that blend directly (the same deformation the
  owner's rig gives them) and the feather bone itself is left out;
- every vertex's own weights from the owner's vertex groups (its four heaviest, normalised, after the feathers' blends); a part the
  file hangs off a bone, rigid on that bone; a part the file left unskinned (the teeth), the weights of the nearest point of a skinned surface (the lower teeth move
  with the jaw);
- every part's own colours: the "Pigment" colour attribute (or the material's colour); the mane's paint (the temple image projected
  by its "Mane pigment rest" attribute, over the pigment by the image's alpha) evaluated at each vertex; the head's painted face (the
  "Anime profile" uvs on the image "Head  /  continuous crown and orbital pigments") in the atlas.
What it changes for the phone: each part decimated (collapse), about 470k faces to the budget (RATIO, RATIO_BY_KIND: under 25k).

The parts' kinds (itsumade/ItsuForm): 0 body, 2 fire (alive, rippling), 3 the black ribbon and its cloud (alive), 4 the mane's hair.
The model's space: Blender's (x, y, z) to the game's (-x, z, y): +Y up, the face toward -Z.
"""
import gzip
import io
import math
import struct
import sys
from pathlib import Path

import bpy  # noqa: I001 (bpy first: it makes bmesh importable)
import bmesh
import numpy as np
from mathutils import Matrix, Vector

ROOT = Path.cwd()
BLEND = ROOT / "input" / "itsumade" / "rigged" / "Saint_Marcus_Mars_Itsumade.blend"
OUT_MODEL = ROOT / "src/main/resources/assets/hexhaki/itsumade/itsumade.sry"
OUT_TEXTURE = ROOT / "src/main/resources/assets/hexhaki/textures/piece/itsumade/itsumade.png"
EXTENT = 128.0
C = Matrix(((-1, 0, 0, 0), (0, 0, 1, 0), (0, 1, 0, 0), (0, 0, 0, 1)))
RIG = "ITSUMADE  |  Pose Rig"
HEAD = "Unified head  /  skull, hooked beak and mandible"
FACE_IMAGE = "Head  /  continuous crown and orbital pigments"
TEMPLE_IMAGE = "Head  /  temple over the bronze mane"
# the atlas: the face's image across its top (1024 x 907, its own aspect), a white square under it for every part coloured per vertex
ATLAS_W, ATLAS_H = 2048, 2048
FACE_REGION = (0, 0, 1024, 907)
# 4.0.5: the rest of the atlas holds each body and hair tube's own tile (TEXTURED): its colours at UP texels a vertex (PAINT_UP for the
# parts the owner's temple image is projected on: the cheek's blaze on the mane), the thin ink lines drawn into it
TILE_RECTS = ((1024, 0, 2048, 1024), (0, 1024, 2048, 2048), (64, 907, 1024, 1024))
UP = 2
PAINT_UP = 5
WHITE = (8, 960, 56, 1016)
# an ink line (a bevelled curve) thinner than this (its bevel's radius, file units) is left out: under a quarter of a game pixel
INK = 0.016
# triangles a part keeps at least (by what it is), and of the head and the mane at least
FLOORS = (("tooth", 6), ("Flight", 10), ("claw", 14), ("Claw", 14), ("feather", 8), ("covert", 8), ("lock", 10), ("Lock", 10),
          ("eye", 40), ("flame", 14), ("Flame", 14))
FLOOR = 10
HEAD_TRIS = 5200
FACE_MATS = ("Face  /  warm keratin",)
# 4.0.5: the share of its triangles a part keeps, by kind (the phone's budget: about 470k faces to under 25k). The feathers, the body and
# the hair keep RATIO; the fire a little more (its tongues' outline is what is seen of it); the black ribbon more still (the owner: "The
# Ribbon should have ALWAYS A PERFECT SHAPE": its arch and its flames' outline kept as modelled). The head is kept at HEAD_TRIS.
RATIO = 0.02
RATIO_BY_KIND = {2: 0.03, 3: 0.05}


def args():
    """--ratio R (the body's share kept), --out DIR (write the model and atlas there instead: a trial bake, the game's left alone)."""
    global OUT_MODEL, OUT_TEXTURE, RATIO_BY_KIND
    ratio = RATIO
    if "--ratio" in sys.argv:
        ratio = float(sys.argv[sys.argv.index("--ratio") + 1])
        RATIO_BY_KIND = {k: max(v, ratio) for k, v in RATIO_BY_KIND.items()}
    if "--out" in sys.argv:
        out = Path(sys.argv[sys.argv.index("--out") + 1])
        OUT_MODEL, OUT_TEXTURE = out / "itsumade.sry", out / "itsumade.png"
    return ratio


def floor_of(name):
    for key, n in FLOORS:
        if key in name:
            return n
    return FLOOR


def srgb(c):
    c = np.clip(np.asarray(c, float), 0.0, 1.0)
    return np.where(c <= 0.0031308, c * 12.92, 1.055 * np.power(c, 1 / 2.4) - 0.055)


def material_base(mat):
    if mat is None or not mat.use_nodes:
        return np.array([0.8, 0.8, 0.8])
    bsdf = next((n for n in mat.node_tree.nodes if n.type == "BSDF_PRINCIPLED"), None)
    if bsdf is None:
        return np.array([0.8, 0.8, 0.8])
    return np.array(bsdf.inputs["Base Color"].default_value[:3])


def kind_of(name, mats):
    mn = " ".join(m.name for m in mats if m)
    if "vermilion flame" in mn or "orange flame interior" in mn:
        return 2
    if "awakening cloud" in mn or "smoke calligraphy" in mn or "curl of cloud" in mn:
        return 3
    if "umber and bronze mane" in mn or "chestnut lock grooves" in mn or "copper filament" in mn or "brushed bronze nape" in mn:
        return 4
    return 0


def load():
    """The owner's objects in an empty scene (opening the file whole aborts bpy here: libraries.load reads it)."""
    bpy.ops.wm.read_factory_settings(use_empty=True)
    with bpy.data.libraries.load(str(BLEND), link=False) as (src, dst):
        dst.objects = list(src.objects)
    for o in dst.objects:
        if o is not None:
            bpy.context.scene.collection.objects.link(o)


# ---------------------------------------------------------------- the rig
class Rig:
    def __init__(self, arm):
        self.arm = arm
        bones = arm.data.bones
        self.deform = [b for b in bones if b.use_deform and not b.name.startswith(("guide.", "local."))]
        names = {b.name for b in self.deform}
        self.resolved = {}

        def resolve(name):
            """The deforming bone {name} rides on (itself if it deforms; a guide: its heaviest constraint target)."""
            seen = set()
            while name and name not in names:
                if name in seen:
                    return None
                seen.add(name)
                b = bones.get(name)
                if b is None:
                    return None
                nxt = None
                if name.startswith("guide."):
                    pb = arm.pose.bones[name]
                    for c in pb.constraints:
                        if c.type == "ARMATURE" and len(c.targets):
                            nxt = max(c.targets, key=lambda t: t.weight).subtarget
                            break
                if nxt is None:
                    nxt = b.parent.name if b.parent else None
                name = nxt
            return name

        self.resolve = resolve
        # the feathers: a deforming bone hung from a guide with ARMATURE constraints is carried by its LAST one's blend of the wing's
        # bones (the earlier, its local bone, is at rest); it is no bone of the game, its vertices take the blend
        self.blend = {}
        for b in self.deform:
            g = b.parent
            if g is None or not g.name.startswith("guide."):
                continue
            arms = [c for c in arm.pose.bones[g.name].constraints if c.type == "ARMATURE" and len(c.targets)]
            if not arms:
                continue
            mix = {}
            for t in arms[-1].targets:
                n = resolve(t.subtarget)
                if n and t.weight > 1e-3:
                    mix[n] = mix.get(n, 0.0) + t.weight
            total = sum(mix.values())
            if total > 0:
                self.blend[b.name] = {n: w / total for n, w in mix.items()}
        # a blend's targets that are feathers themselves are opened up in turn (none in the owner's file: the wing's bones)
        for _ in range(4):
            for k, mix in self.blend.items():
                if any(n in self.blend for n in mix):
                    out = {}
                    for n, w in mix.items():
                        for m, v in (self.blend[n].items() if n in self.blend else ((n, 1.0),)):
                            out[m] = out.get(m, 0.0) + w * v
                    self.blend[k] = out
        self.deform = [b for b in self.deform if b.name not in self.blend]
        kept = {b.name for b in self.deform}
        parent = {}
        for b in self.deform:
            p = resolve(b.parent.name) if b.parent else None
            if p in self.blend:
                p = max(self.blend[p].items(), key=lambda kv: kv[1])[0]
            if p is None and b.name != "Body.Root":
                p = "Body.Root"
            parent[b.name] = p
        # parents before children
        order, placed = [], set()
        pending = [b.name for b in self.deform]
        while pending:
            rest = []
            for n in pending:
                if parent[n] is None or parent[n] in placed:
                    order.append(n)
                    placed.add(n)
                else:
                    rest.append(n)
            if len(rest) == len(pending):
                raise SystemExit("a loop in the bones' parents: " + ", ".join(rest[:5]))
            pending = rest
        self.names = order

        def expand(name):
            """A vertex group's bone as the game's bones and their weights (a feather's: its wing blend)."""
            n = resolve(name)
            if n is None:
                return {}
            if n in self.blend:
                return dict(self.blend[n])
            return {n: 1.0} if n in kept else {}

        self.expand = expand
        self.index = {n: i for i, n in enumerate(order)}
        self.parent = [self.index[parent[n]] if parent[n] else -1 for n in order]
        world = arm.matrix_world
        self.at = [C @ (world @ bones[n].head_local) for n in order]


# ---------------------------------------------------------------- the mane's paint
def mane_paint(mat, temple):
    """The mane material's projection of the temple image: (attribute, (A, a), (B, b)) so uv = (attr . A + a, attr . B + b)."""
    nodes = mat.node_tree.nodes
    attr = next(n for n in nodes if n.type == "ATTRIBUTE")
    dots = sorted([n for n in nodes if n.type == "VECT_MATH" and n.operation == "DOT_PRODUCT"], key=lambda n: n.name)
    adds = sorted([n for n in nodes if n.type == "MATH" and n.operation == "ADD"], key=lambda n: n.name)
    a = (np.array(dots[0].inputs[1].default_value[:3]), adds[0].inputs[1].default_value)
    b = (np.array(dots[1].inputs[1].default_value[:3]), adds[1].inputs[1].default_value)
    mix = next(n for n in nodes if n.type == "MIX_RGB")
    under = np.array(mix.inputs[1].default_value[:3])
    pigment = any(link.to_node == mix and link.to_socket.name == "Color1" for link in mat.node_tree.links)
    return attr.attribute_name, a, b, under, pigment


def sample(img_rgba, u, v):
    """The image at (u, v) (clipped at its edges), bilinear."""
    h, w, _ = img_rgba.shape
    x = min(max(u, 0.0), 1.0) * (w - 1)
    y = (1.0 - min(max(v, 0.0), 1.0)) * (h - 1)
    x0, y0 = int(x), int(y)
    x1, y1 = min(x0 + 1, w - 1), min(y0 + 1, h - 1)
    fx, fy = x - x0, y - y0
    top = img_rgba[y0, x0] * (1 - fx) + img_rgba[y0, x1] * fx
    bot = img_rgba[y1, x0] * (1 - fx) + img_rgba[y1, x1] * fx
    return top * (1 - fy) + bot * fy


# ---------------------------------------------------------------- 4.0.5: the swept tubes, resampled on their own grid
# (the owner, of the first bake's renders: "Can you tell that the textures are pretty glitchy?"). Every part of the owner's file but the
# head is a swept tube: a ring of k points carried through m stations (k x m vertices, quads, two k-gon caps): the feathers 20 x 32,
# the mane's locks 22 x 36, the flames 16 x 30, the body 112 x 293. Collapsing those thin closed shells to a few dozen triangles folded
# their two skins through each other and through the rows beside them (red slivers through the coverts, the tail's cream through its
# indigo stripe). Instead each keeps a subset of its OWN rings and stations (chosen greedily where the shape and the colour bend most:
# a feather's two blade edges first, a colour band's edges), so every kept point is the owner's own vertex and every quad lies on
# the owner's surface: nothing folds, nothing pokes through what it lay under.
TUBES = (  # (name contains, ring points kept, stations kept); the first match wins
    ("Continuous neck, breast and S-curved tail", 36, 80),
    ("remex", 4, 6), ("covert", 4, 5), ("cuff feather", 4, 5), ("rump plume", 4, 5),
    ("mane lock", 4, 7), ("sickle", 4, 7), ("brushed neck lock", 4, 7), ("swept scalp lock", 4, 8),
    ("flowing undercoat", 18, 18), ("scalp-to-neck undercoat", 26, 12),
    ("Dorsal flick", 4, 5), ("Terminal fire", 6, 9), ("Flame collar", 5, 7), ("Ember ruff", 10, 40), ("Ivory ruff", 10, 40),
    ("flame-edged dorsal fin", 8, 80), ("curled filigree", 4, 12),
    ("continuous open mantle", 12, 90), ("Cloud mantle", 6, 9), ("scalloped whorl", 12, 5), ("incised comma", 4, 10),
    ("tooth", 3, 3), ("tongue", 8, 10),
    ("leading edge and violet mantle", 12, 32), ("continuous patagium", 8, 30),
    ("digit", 6, 9), ("hallux", 6, 9), ("talon", 5, 8), ("toe pad", 10, 5), ("tarsometatarsus", 10, 14),
    ("femoral plumage", 10, 12), ("boundary of the indigo flank", 4, 40), ("scutella", 4, 2),
)
# the colour's weight against the shape's (the shape's error is in parts of the part's size)
COLOUR_W = 0.35


def tube_kept(name, k, m):
    for key, kk, mm in TUBES:
        if key in name:
            return min(k, kk), min(m, mm)
    return min(k, max(4, round(k * 0.3))), min(m, max(4, round(m * 0.25)))


# a loose piece of this many faces or fewer that is no tube (a converted curve's end cap: two triangles) is kept whole
SMALL_PIECE = 8


def tube_grid(bm):
    """The part's tubes: for each piece of it, its vertices as rings (station by station, each ring in its first end's order) and
    whether its ends are capped; None if any piece is not a tube. A piece is a tube with two k-gon caps (the owner's meshes) or open
    with two boundary loops of k (a bevelled curve made a mesh; a curve of several splines is several pieces)."""
    seen = set()
    grids = []
    for start in bm.verts:
        if start in seen:
            continue
        comp, todo = {start}, [start]
        while todo:
            v = todo.pop()
            for e in v.link_edges:
                u = e.other_vert(v)
                if u not in comp:
                    comp.add(u)
                    todo.append(u)
        seen |= comp
        faces = {f for v in comp for f in v.link_faces}
        tube = piece_rings(comp, faces)
        if tube is not None:
            grids.append(tube)
        elif len(faces) <= SMALL_PIECE:
            grids.append((None, sorted(faces, key=lambda f: f.index)))  # a curve's end cap, loose: kept whole
        else:
            return None
    return grids or None


def piece_rings(comp, faces):
    """One piece as (rings, capped), or None."""
    caps = [f for f in faces if len(f.verts) != 4]
    if len(caps) == 2 and len(caps[0].verts) == len(caps[1].verts) and len(faces) > 2:
        first, last, capped = list(caps[0].verts), set(caps[1].verts), True
    elif not caps:
        loops = boundary_loops({e for v in comp for e in v.link_edges if e.is_boundary})
        if len(loops) != 2 or len(loops[0]) != len(loops[1]):
            return None
        first, last, capped = loops[0], set(loops[1]), False
    else:
        return None
    k = len(first)
    if k < 3 or len(comp) % k:
        return None
    m = len(comp) // k
    ring = first
    rings = [ring]
    prev, cur = set(), set(ring)
    for _ in range(m - 1):
        nxt = []
        for v in ring:
            cand = [e.other_vert(v) for e in v.link_edges if e.other_vert(v) not in cur and e.other_vert(v) not in prev]
            if len(cand) != 1:
                return None
            nxt.append(cand[0])
        prev, cur = cur, set(nxt)
        if len(cur) != k:
            return None
        ring = nxt
        rings.append(ring)
    if set(rings[-1]) != last:
        return None
    return rings, capped


def boundary_loops(edges):
    """Boundary edges as closed loops of vertices, each in order."""
    nbr = {}
    for e in edges:
        a, b = e.verts
        nbr.setdefault(a, []).append(b)
        nbr.setdefault(b, []).append(a)
    loops, done = [], set()
    for v0 in nbr:
        if v0 in done or len(nbr[v0]) != 2:
            continue
        loop, prev, v = [v0], None, v0
        done.add(v0)
        while True:
            nxt = next((u for u in nbr[v] if u is not prev and u not in done), None)
            if nxt is None:
                break
            loop.append(nxt)
            done.add(nxt)
            prev, v = v, nxt
        loops.append(loop)
    return loops


def seg_err(a, b, p, ca, cb, cp, size):
    """The worst (over the rows given) of how far p lies off the segment a-b (in parts of {size}) plus its colour off the colour
    there."""
    ab = b - a
    t = np.clip(np.sum((p - a) * ab, axis=-1) / np.maximum(np.sum(ab * ab, axis=-1), 1e-12), 0.0, 1.0)[..., None]
    geo = np.linalg.norm(p - (a + ab * t), axis=-1) / size
    col = np.linalg.norm(cp - (ca + (cb - ca) * t), axis=-1)
    return float(np.max(geo + COLOUR_W * col))


def pick_ring(P, Col, keep, size):
    """{keep} of a ring's k points (P, Col: stations x k x 3), cyclic: the two farthest apart first, then where it bends most."""
    m, k, _ = P.shape
    if keep >= k:
        return list(range(k))
    c = P.mean(axis=1, keepdims=True)
    a = int(np.argmax(np.linalg.norm(P - c, axis=2).mean(axis=0)))
    b = int(np.argmax(np.linalg.norm(P - P[:, a:a + 1], axis=2).mean(axis=0)))
    chosen = sorted({a, b})
    while len(chosen) < keep:
        best, at = -1.0, None
        for i, s in enumerate(chosen):
            e = chosen[(i + 1) % len(chosen)]
            for t in range(1, (e - s) % k or k):
                j = (s + t) % k
                if j in chosen:
                    continue
                err = seg_err(P[:, s], P[:, e], P[:, j], Col[:, s], Col[:, e], Col[:, j], size)
                if err > best:
                    best, at = err, j
        if at is None:
            break
        chosen = sorted(chosen + [at])
    return chosen


def pick_stations(P, Col, keep, size):
    """{keep} of the m stations (P, Col: m x kept x 3): both ends, then where the tube bends or its colour turns most."""
    m = P.shape[0]
    if keep >= m:
        return list(range(m))
    chosen = [0, m - 1]
    while len(chosen) < keep:
        best, at = -1.0, None
        for s, e in zip(chosen, chosen[1:]):
            for i in range(s + 1, e):
                err = seg_err(P[s], P[e], P[i], Col[s], Col[e], Col[i], size)
                if err > best:
                    best, at = err, i
        if at is None:
            break
        chosen = sorted(chosen + [at])
    return chosen


def image_rgba(name):
    img = bpy.data.images[name]
    w, h = img.size
    px = np.array(img.pixels[:], np.float32).reshape(h, w, 4)[::-1]  # top row first
    if img.colorspace_settings.name != "sRGB":
        px[..., :3] = srgb(px[..., :3])
    return px


def curve_as_mesh(o):
    """A bevelled curve as a mesh object (its own name, place, materials and parent) so it is decimated as the meshes are."""
    depsgraph = bpy.context.evaluated_depsgraph_get()
    depsgraph.update()
    mesh = bpy.data.meshes.new_from_object(o.evaluated_get(depsgraph))
    m = bpy.data.objects.new(o.name + "  (mesh)", mesh)
    bpy.context.scene.collection.objects.link(m)
    m.matrix_world = o.matrix_world.copy()
    m["curve_parent"] = o.parent.name if o.parent else ""
    m["curve_bone"] = o.parent_bone if o.parent_type == "BONE" else ""
    return m


def bone_of(o, arm):
    """The rig's bone an object hangs from, through any empties between (the head hangs from "Head  /  turn", an empty on the Head
    bone; the lower teeth and the tongue from "Lower jaw  /  hinge", an empty on the Jaw bone), or None."""
    seen = 0
    while o is not None and seen < 16:
        if o.get("curve_bone", ""):
            return o["curve_bone"]
        if o.parent is arm and o.parent_type == "BONE" and o.parent_bone:
            return o.parent_bone
        if o.get("curve_parent", "") and o.parent is None:
            o = bpy.data.objects.get(o["curve_parent"])
        else:
            o = o.parent
        seen += 1
    return None


# ---------------------------------------------------------------- 4.0.5: the tail's fiery mane onto its back
# (the owner, with the back view and a green line down the middle of the tail's back: "The main is still broken, and I told you to
# fucking do the main properly"; before, of the old model: "the fiery mane of my model Is wrong ... it should follow the green line",
# and of this one: "the mane is also on the side ... you got to do the same one to this model"). The flame-edged dorsal fin and its
# flick tongues run down the tail's side; each cross-section of them is turned about the tail's centreline onto the middle of its
# back: the middle of the tail as seen from behind, at every station down its S.
BODY = "Continuous neck, breast and S-curved tail"
FIN = "Continuous flame-edged dorsal fin"
FLICK = "Dorsal flick"


def turn_about(axis, angle):
    """The 3 x 3 rotation by angle (radians) about the unit axis (Rodrigues)."""
    x, y, z = axis
    c, s_ = math.cos(angle), math.sin(angle)
    k = np.array([[0, -z, y], [z, 0, -x], [-y, x, 0]])
    return np.eye(3) + s_ * k + (1 - c) * (k @ k)


BACK = np.array([0.0, 0.0, 1.0])


class Spine:
    """The body tube's centreline (its stations' centres, game space), its tangents and its back."""

    def __init__(self, P, Col):
        self.c = P.mean(axis=1)
        t = np.gradient(self.c, axis=0)
        self.t = t / np.maximum(np.linalg.norm(t, axis=1, keepdims=True), 1e-9)
        # the back: the creature's own back (+Z: its tail's back faces there all down its S) across the tail at each station; the
        # owner's line runs down the middle of the tail as seen from behind (the indigo stripe's middle leans 30 degrees to a flank)
        d = np.tile(BACK, (len(self.c), 1))
        d -= self.t * np.sum(d * self.t, axis=1, keepdims=True)
        self.d = d / np.maximum(np.linalg.norm(d, axis=1, keepdims=True), 1e-9)

    def nearest(self, pts):
        """Each point's nearest station."""
        d = np.linalg.norm(pts[:, None, :] - self.c[None, :, :], axis=2)
        return np.argmin(d, axis=1)

    def angle(self, pts, st):
        """Each point's angle round the centreline from the back (radians, + by the right hand about the tangent)."""
        r = pts - self.c[st]
        t, d = self.t[st], self.d[st]
        r -= t * np.sum(r * t, axis=1, keepdims=True)
        return np.arctan2(np.sum(np.cross(d, r) * t, axis=1), np.sum(d * r, axis=1))

    def fin_table(self, fin_pts):
        """The fin's angle off the back at every station (circular means of its points there, smoothed, filled)."""
        st = self.nearest(fin_pts)
        a = self.angle(fin_pts, st)
        n = len(self.c)
        sums = np.zeros((n, 2))
        np.add.at(sums, st, np.stack([np.cos(a), np.sin(a)], 1))
        have = np.linalg.norm(sums, axis=1) > 1e-6
        idx = np.arange(n)
        ang = np.arctan2(sums[:, 1], sums[:, 0])
        ang = np.unwrap(np.interp(idx, idx[have], np.unwrap(ang[have])))
        for _ in range(8):
            ang[1:-1] = (ang[:-2] + 2 * ang[1:-1] + ang[2:]) / 4
        self.fin = ang
        return ang

    def turn(self, pts, nrms, root=None):
        """The fin's points (and normals) turned onto the back: each about its station's tangent (a flick: all by its root's)."""
        st = self.nearest(pts) if root is None else np.full(len(pts), root)
        out_p, out_n = np.empty_like(pts), np.empty_like(nrms)
        for i in range(len(pts)):
            r = turn_about(self.t[st[i]], -self.fin[st[i]])
            out_p[i] = self.c[st[i]] + r @ (pts[i] - self.c[st[i]])
            out_n[i] = r @ nrms[i]
        return out_p, out_n


# ---------------------------------------------------------------- 4.0.5: the tubes' own tiles
def upsample(grid, up):
    """A tube's per-vertex values (m x k x c) at {up} texels a vertex: ((m - 1) up + 1) x (k up + 1), round the ring (its last
    column the first again), bilinear."""
    m, k = grid.shape[:2]
    y = np.arange((m - 1) * up + 1) / up
    x = np.arange(k * up + 1) / up
    i0 = np.minimum(np.floor(y).astype(int), m - 1)
    i1 = np.minimum(i0 + 1, m - 1)
    fy = (y - i0)[:, None, None]
    j0 = np.floor(x).astype(int) % k
    j1 = (j0 + 1) % k
    fx = (x - np.floor(x))[None, :, None]
    a = grid[i0][:, j0] * (1 - fx) + grid[i0][:, j1] * fx
    b = grid[i1][:, j0] * (1 - fx) + grid[i1][:, j1] * fx
    return a * (1 - fy) + b * fy


def sample_many(img, u, v):
    """The image (top row first, rgba) at many (u, v), bilinear, clipped at its edges."""
    h, w, _ = img.shape
    x = np.clip(u, 0.0, 1.0) * (w - 1)
    y = (1.0 - np.clip(v, 0.0, 1.0)) * (h - 1)
    x0, y0 = np.floor(x).astype(int), np.floor(y).astype(int)
    x1, y1 = np.minimum(x0 + 1, w - 1), np.minimum(y0 + 1, h - 1)
    fx, fy = (x - x0)[..., None], (y - y0)[..., None]
    top = img[y0, x0] * (1 - fx) + img[y0, x1] * fx
    bot = img[y1, x0] * (1 - fx) + img[y1, x1] * fx
    return top * (1 - fy) + bot * fy


def ink_samples(o, step=0.004):
    """A thin curve's centreline in game space, sampled every {step} units, spline by spline."""
    mw = o.matrix_world
    out = []
    for sp in o.data.splines:
        if sp.type == "BEZIER":
            from mathutils.geometry import interpolate_bezier
            bp = sp.bezier_points
            pts = []
            n = len(bp) if sp.use_cyclic_u else len(bp) - 1
            for i in range(n):
                a, b = bp[i], bp[(i + 1) % len(bp)]
                seg = interpolate_bezier(a.co, a.handle_right, b.handle_left, b.co, 12)
                pts.extend(seg if not pts else seg[1:])
        else:
            pts = [Vector(q.co[:3]) for q in sp.points]
            if sp.use_cyclic_u and pts:
                pts.append(pts[0])
        pts = [np.array(C @ (mw @ Vector(q))) for q in pts]
        line = []
        for a, b in zip(pts, pts[1:]):
            n = max(1, int(np.linalg.norm(b - a) / step))
            line.extend(a + (b - a) * (t / n) for t in range(n))
        if pts:
            line.append(pts[-1])
        if line:
            out.append(np.array(line))
    return out


def pack(sizes):
    """Shelf-packs tiles (h, w) into TILE_RECTS: each its (x, y), or None for one that did not fit."""
    order = sorted(range(len(sizes)), key=lambda i: -sizes[i][0])
    places = [None] * len(sizes)
    rects = [list(r) + [r[0], r[1], 0] for r in TILE_RECTS]  # x0, y0, x1, y1, cursor x, shelf y, shelf height
    for i in order:
        h, w = sizes[i]
        for r in rects:
            x0, y0, x1, y1, cx, sy, sh = r
            if cx + w > x1:
                cx, sy, sh = x0, sy + sh + 1, 0
            if cx + w <= x1 and sy + h <= y1:
                places[i] = (cx, sy)
                r[4], r[5], r[6] = cx + w + 1, sy, max(sh, h)
                break
    return places


def main():
    ratio = args()
    load()
    from PIL import Image
    arm = bpy.data.objects[RIG]
    # the rig at its rest (whatever pose the file was saved in): every object hung from a bone placed as the bind has it
    arm.data.pose_position = "REST"
    bpy.context.view_layer.update()
    rig = Rig(arm)
    print(f"{len(rig.names)} deforming bones")
    face = image_rgba(FACE_IMAGE)
    temple = image_rgba(TEMPLE_IMAGE)
    atlas = np.ones((ATLAS_H, ATLAS_W, 3), np.float32)
    fx, fy, fw, fh = FACE_REGION
    atlas[fy:fy + fh, fx:fx + fw] = np.asarray(Image.fromarray((np.clip(face[..., :3], 0, 1) * 255).astype(np.uint8)).resize((fw, fh),
                                                                                                                         Image.LANCZOS),
                                               np.float32) / 255
    white_uv = ((WHITE[0] + WHITE[2]) * 0.5 / ATLAS_W, (WHITE[1] + WHITE[3]) * 0.5 / ATLAS_H)
    # the curves made meshes; the thinnest ink lines left out
    objects, dropped = [], 0
    inks = []
    for o in list(bpy.data.objects):
        if o.type == "CURVE":
            if o.data.bevel_depth * max(o.matrix_world.to_scale()) < INK:
                # 4.0.5: too thin to be a mesh: drawn into the tile of the surface it lies on (the hair's striae and lights, the
                # belly's shield lines, the feathers' quills and vane marks)
                dropped += 1
                inks.append(o)
                continue
            o.data.resolution_u = min(o.data.resolution_u, 2)
            o.data.bevel_resolution = 0
            objects.append(curve_as_mesh(o))
        elif o.type == "MESH":
            objects.append(o)
    print(f"{dropped} ink lines thinner than {INK}: drawn into the tiles")
    # every skinned surface at rest, for the parts with no weights of their own (the nearest point's)
    for o in objects:
        for m in o.modifiers:
            if m.type == "ARMATURE":
                m.show_viewport = False
    depsgraph = bpy.context.evaluated_depsgraph_get()
    skin_pts, skin_w, skin_hair, skin_feather = [], [], [], []
    for o in objects:
        if not any(m.type == "ARMATURE" for m in o.modifiers):
            continue
        hair = kind_of(o.name, [s.material for s in o.material_slots]) == 4
        feather = "remex" in o.name or "covert" in o.name
        groups = {g.index: rig.expand(g.name) for g in o.vertex_groups}
        me = o.data
        mw = o.matrix_world
        step = max(1, len(me.vertices) // 400)
        for vi in range(0, len(me.vertices), step):
            v = me.vertices[vi]
            ws = {}
            for g in v.groups:
                if g.weight > 1e-4:
                    for n, bw in groups.get(g.group, {}).items():
                        ws[n] = ws.get(n, 0.0) + g.weight * bw
            if ws:
                skin_pts.append(tuple(mw @ v.co))
                skin_w.append(ws)
                skin_hair.append(hair)
                # carried mostly by the wing (a feather, the patagium, the leading edge): never lent to a part with no bone of its
                # own (none of those is the wing's: the flank's ink line by the shoulder took the patagium's and tore off folding)
                skin_feather.append(feather or max(ws.items(), key=lambda kv: kv[1])[0].startswith("Wing."))
    skin_np = np.array(skin_pts)
    no_hair = ~np.array(skin_hair)
    # 4.0.5: nor a point the wing carries
    no_lend = no_hair & ~np.array(skin_feather)
    print(f"{len(skin_pts)} skinned points for the unskinned parts")

    def nearest_weights(p, hair=False):
        """The weights of the skinned point nearest {p} (a hair lock's only for hair: the teeth never swing with the mane; never a
        wing feather's)."""
        d = np.sum((skin_np - np.array(p)) ** 2, axis=1)
        if not hair:
            d = np.where(no_lend, d, np.inf)
        return dict(skin_w[int(np.argmin(d))])

    # ---- 4.0.5: the tail's back (the body tube's indigo stripe) and the fin's angle off it
    body = bpy.data.objects[BODY]
    dg = bpy.context.evaluated_depsgraph_get()
    dg.update()
    me_b = body.evaluated_get(dg).to_mesh()
    bm_b = bmesh.new()
    bm_b.from_mesh(me_b)
    (rings_b, _), = tube_grid(bm_b)
    pig_b = bm_b.verts.layers.float_color.get("Pigment")
    spine = Spine(np.array([[tuple(C @ (body.matrix_world @ v.co)) for v in r] for r in rings_b]),
                  np.array([[srgb(np.array(v[pig_b][:3])) for v in r] for r in rings_b]))
    bm_b.free()
    fin = bpy.data.objects[FIN]
    fin_pts = np.array([tuple(C @ (fin.matrix_world @ v.co)) for v in fin.data.vertices])
    table = spine.fin_table(fin_pts)
    print("the tail's mane turned onto its back by", [round(math.degrees(a)) for a in table[::25]], "degrees along the body")

    parts = []
    total = 0
    tubes = 0
    tiles = []  # (texels (h x w x 3), the piece's full grid positions (m x k x 3), up)
    tile_owner = []  # each tile's part's name
    for o in objects:
        tris = sum(len(p.vertices) - 2 for p in o.data.polygons)
        if tris == 0:
            continue
        mats = [s.material for s in o.material_slots]
        kind = kind_of(o.name, mats)
        # 4.0.5: a swept tube (every part but the head) is resampled on its own grid; anything else collapsed as before
        depsgraph = bpy.context.evaluated_depsgraph_get()
        depsgraph.update()
        ev = o.evaluated_get(depsgraph)
        mesh = ev.to_mesh()
        bm = bmesh.new()
        bm.from_mesh(mesh)
        bm.verts.ensure_lookup_table()
        rings = tube_grid(bm) if o.name != HEAD else None
        if rings is None:
            if o.name != HEAD:
                print(f"  not a tube: {o.name} ({tris} triangles, {len(bm.verts)} vertices, {len(bm.faces)} faces)")
            bm.free()
            ev.to_mesh_clear()
            keep = min(1.0, max(RATIO_BY_KIND.get(kind, ratio), floor_of(o.name) / max(1, tris)))
            if o.name == HEAD:
                keep = min(1.0, HEAD_TRIS / tris)
            if keep < 1.0:
                dec = o.modifiers.new("bake_decimate", "DECIMATE")
                dec.decimate_type = "COLLAPSE"
                dec.ratio = keep
                dec.use_collapse_triangulate = True
            depsgraph = bpy.context.evaluated_depsgraph_get()
            depsgraph.update()
            ev = o.evaluated_get(depsgraph)
            mesh = ev.to_mesh()
            bm = bmesh.new()
            bm.from_mesh(mesh)
            bmesh.ops.triangulate(bm, faces=bm.faces[:])
            bm.verts.ensure_lookup_table()
        deform = bm.verts.layers.deform.active
        uv_layer = bm.loops.layers.uv.get("Anime profile") if o.name == HEAD else None
        pig_v = bm.verts.layers.float_color.get("Pigment")
        pig_l = bm.loops.layers.float_color.get("Pigment") if pig_v is None else None
        mane_attr = None
        mane_mat = next((m for m in mats if m and kind_of("", [m]) == 4 and any(n.type == "TEX_IMAGE" for n in m.node_tree.nodes)), None)
        mane = mane_paint(mane_mat, temple) if mane_mat else None
        if mane:
            mane_attr = bm.verts.layers.float_vector.get(mane[0])
        to_world = o.matrix_world
        normal_world = to_world.to_3x3().inverted().transposed()
        groups = {g.index: rig.expand(g.name) for g in o.vertex_groups}
        rigid = None
        hooks = {}
        if not any(m.type == "ARMATURE" for m in o.modifiers):
            bone = bone_of(o, arm)
            if bone:
                rigid = rig.expand(bone) or {"Body.Root": 1.0}
            else:
                # hung from no bone (the leg's scales, the collar's commas): each vertex the weights of the skinned point nearest it
                print(f"  {o.name}: no bone, each vertex the nearest skinned point's weights")
            # a HOOK to an empty on a bone (the head's "Lower jaw" group, hooked to the Jaw's hinge): that group's vertices on that
            # bone by their weight, the rest on the object's own
            for m in o.modifiers:
                if m.type == "HOOK" and m.object is not None and m.vertex_group and m.vertex_group in o.vertex_groups:
                    hb = bone_of(m.object, arm)
                    if hb and rig.expand(hb):
                        hooks[o.vertex_groups[m.vertex_group].index] = (rig.expand(hb), m.strength)
        mat_cols = [srgb(material_base(m)) for m in mats] or [np.array([0.8, 0.8, 0.8])]
        # every vertex's place and normal (game space), the fiery mane's turned onto the tail's back
        wp = np.array([tuple(C @ (to_world @ v.co)) for v in bm.verts])
        wn = np.array([tuple((C.to_3x3() @ (normal_world @ v.normal)).normalized()) for v in bm.verts])
        if o.name.startswith(FIN) and len(wp):
            wp, wn = spine.turn(wp, wn)
        elif o.name.startswith(FLICK) and len(wp):
            # a flick turned whole, by the angle at its root (its point nearest the body's centreline)
            st = spine.nearest(wp)
            near = int(np.argmin(np.linalg.norm(wp - spine.c[st], axis=1)))
            wp, wn = spine.turn(wp, wn, root=int(st[near]))

        def colour_of(v, loop=None, mat_index=None, paint=True):
            """A vertex's own colour: its Pigment (by its corner, or its corners' mean), else its face's material; the mane's paint."""
            if pig_v is not None:
                rgb = srgb(np.array(v[pig_v][:3]))
            elif pig_l is not None:
                loops = [loop] if loop is not None else list(v.link_loops)
                rgb = srgb(np.mean([np.array(lp[pig_l][:3]) for lp in loops], axis=0)) if loops else np.array([0.8, 0.8, 0.8])
            else:
                if mat_index is None:
                    mat_index = v.link_faces[0].material_index if v.link_faces else 0
                rgb = mat_cols[min(mat_index, len(mat_cols) - 1)]
            if mane and mane_attr is not None:
                base = rgb if mane[4] else srgb(mane[3])
                if not paint:
                    return base
                r = np.array(v[mane_attr][:3])
                tex = sample(temple, float(r @ mane[1][0] + mane[1][1]), float(r @ mane[2][0] + mane[2][1]))
                rgb = base * (1 - tex[3]) + tex[:3] * tex[3]
            return rgb

        def weights_of(v):
            if rigid is not None:
                ws = dict(rigid)
                if hooks and deform is not None:
                    for gi, wt in v[deform].items():
                        if gi in hooks and wt > 1e-4:
                            to, strength = hooks[gi]
                            k = min(1.0, wt * strength)
                            ws = {bn: bw_ * (1.0 - k) for bn, bw_ in ws.items()}
                            for bn, bw_ in to.items():
                                ws[bn] = ws.get(bn, 0.0) + bw_ * k
            else:
                ws = {}
                if deform is not None:
                    for gi, wt in v[deform].items():
                        if wt > 1e-4:
                            for nm, bw in groups.get(gi, {}).items():
                                ws[nm] = ws.get(nm, 0.0) + wt * bw
                if not ws:
                    ws = nearest_weights(to_world @ v.co, kind == 4)
            return sorted(ws.items(), key=lambda kv: -kv[1])[:4]

        def place(v):
            return Vector(tuple(wp[v.index])), Vector(tuple(wn[v.index])).normalized()

        verts = []
        vindex = {}
        quads = []
        if rings is not None:
            tubes += 1
            for piece, capped in rings:
                if piece is None:
                    for f in capped:
                        ids = []
                        for v in f.verts:
                            if ("whole", v.index) not in vindex:
                                pos, n = place(v)
                                vindex[("whole", v.index)] = len(verts)
                                verts.append([pos, white_uv, n, colour_of(v, None, f.material_index), weights_of(v), None])
                            ids.append(vindex[("whole", v.index)])
                        for t in range(1, len(ids) - 1):
                            quads.append((ids[0], ids[t], ids[t + 1], ids[t + 1]))
                    continue
                m_, k_ = len(piece), len(piece[0])
                P = np.array([[wp[v.index] for v in ring] for ring in piece])
                Col = np.array([[colour_of(v) for v in ring] for ring in piece])
                size = max(1e-6, float(np.linalg.norm(P.reshape(-1, 3).max(axis=0) - P.reshape(-1, 3).min(axis=0))))
                kk, mm = tube_kept(o.name, k_, m_)
                J = pick_ring(P, Col, kk, size)
                # the ring turned so its first kept point is its first (the tile's seam there: its last column the first again)
                piece = [ring[J[0]:] + ring[:J[0]] for ring in piece]
                P = np.roll(P, -J[0], axis=1)
                Col = np.roll(Col, -J[0], axis=1)
                J = [j - J[0] for j in J]
                I = pick_stations(P[:, J], Col[:, J], mm, size)
                textured = kind in (0, 4) and k_ >= 8
                tile = None
                if textured:
                    base = np.array([[colour_of(v, paint=False) for v in ring] for ring in piece])
                    painted = False
                    if mane and mane_attr is not None:
                        # the owner's temple paint (the cheek's blaze) reaches this lock: its tile PAINT_UP texels a vertex
                        A = upsample(np.array([[tuple(v[mane_attr][:3]) for v in ring] for ring in piece]), 2)
                        painted = float(sample_many(temple, A @ mane[1][0] + mane[1][1], A @ mane[2][0] + mane[2][1])[..., 3].max()) > 0.02
                    up = PAINT_UP if painted else UP
                    tex = upsample(base, up)
                    if painted:
                        A = upsample(np.array([[tuple(v[mane_attr][:3]) for v in ring] for ring in piece]), up)
                        paint = sample_many(temple, A @ mane[1][0] + mane[1][1], A @ mane[2][0] + mane[2][1])
                        tex = tex * (1 - paint[..., 3:4]) + paint[..., :3] * paint[..., 3:4]
                    tile = len(tiles)
                    N = np.roll(np.array([[wn[v.index] for v in ring] for ring in piece]), 0, axis=1)
                    tiles.append([tex, P, up, N])
                    tile_owner.append(o.name)
                grid = {}
                for i in I:
                    for j in J + ([k_] if textured else []):
                        v = piece[i][j % k_]
                        pos, n = place(v)
                        grid[(i, j)] = len(verts)
                        verts.append([pos, white_uv, n, Col[i, j % k_], weights_of(v), (tile, i, j) if textured else None])

                def emit(ids):
                    """A face of the kept grid, wound as the owner's surface faces there (its corners' own normals)."""
                    pts = [verts[x][0] for x in ids]
                    if len(ids) == 4:
                        nq = (pts[1] - pts[0]).cross(pts[3] - pts[0]) + (pts[2] - pts[1]).cross(pts[3] - pts[1])
                    else:
                        nq = (pts[1] - pts[0]).cross(pts[2] - pts[0])
                    avg = sum((verts[x][2] for x in ids), Vector((0, 0, 0)))
                    if nq.dot(avg) < 0:
                        ids = ids[::-1]
                    quads.append(tuple(ids) if len(ids) == 4 else (ids[0], ids[1], ids[2], ids[2]))

                cols = J + [k_ if textured else J[0]]
                for a, b in zip(I, I[1:]):
                    for j, j2 in zip(cols, cols[1:]):
                        emit([grid[(a, j)], grid[(a, j2)], grid[(b, j2)], grid[(b, j)]])
                for end in ((I[0], I[-1]) if capped else ()):
                    fan = [grid[(end, j)] for j in J]
                    for t in range(1, len(fan) - 1):
                        emit([fan[0], fan[t], fan[t + 1]])
        else:
            for f in bm.faces:
                face_mat = mats[f.material_index] if f.material_index < len(mats) else None
                textured = face_mat is not None and face_mat.name.startswith(FACE_MATS) and uv_layer is not None
                ids = []
                for loop in f.loops:
                    v = loop.vert
                    key = (v.index, textured)
                    if textured:
                        u, vv = loop[uv_layer].uv
                        key = (v.index, round(u, 5), round(vv, 5))
                    if key not in vindex:
                        pos, n = place(v)
                        if textured:
                            uv = (fx + u * fw) / ATLAS_W, (fy + (1.0 - vv) * fh) / ATLAS_H
                            rgb = np.array([1.0, 1.0, 1.0])
                        else:
                            uv = white_uv
                            rgb = colour_of(v, loop, f.material_index)
                        vindex[key] = len(verts)
                        verts.append([pos, uv, n, rgb, weights_of(v), None])
                    ids.append(vindex[key])
                for i in range(1, len(ids) - 1):
                    quads.append((ids[0], ids[i], ids[i + 1], ids[i + 1]))
        bm.free()
        ev.to_mesh_clear()
        if len(verts) > 65535:
            raise SystemExit(f"{o.name}: {len(verts)} vertices, more than a part can hold")
        parts.append((o.name, kind, verts, quads))
        total += len(quads)

    # ---- 4.0.5: the thin ink lines drawn into the tiles of the surfaces they lie on
    from mathutils.kdtree import KDTree
    where = [(t, i, j) for t, (tex, P, up, N) in enumerate(tiles) for i in range(P.shape[0]) for j in range(P.shape[1])]
    tree = KDTree(len(where))
    for n, (t, i, j) in enumerate(where):
        tree.insert(tiles[t][1][i, j], n)
    tree.balance()
    stamped = 0
    # 4.0.5: a feather's marks land only on its own family (a covert's vane marks fell on the remex just under it: gold specks on red)
    FAMILIES = (("backgold", ("dorsal golden covert",)), ("backmint", ("dorsal green covert",)), ("gold", ("saffron", "golden covert")),
                ("mint", ("celadon", "green covert")), ("red", ("remex",)), ("purple", ("shoulder covert",)))
    tile_names = [names for names in tile_owner]
    for o in inks:
        family = next((fam for key, fam in FAMILIES if o.name.split("/")[-1].strip().startswith(key)), None)
        radius = o.data.bevel_depth * max(o.matrix_world.to_scale())
        mat = next((sl.material for sl in o.material_slots if sl.material), None)
        colour = srgb(material_base(mat))
        for line in ink_samples(o):
            for q in line:
                # the nearest point of a surface the line lies ON (on its outer side: a feather is so thin that its underside is as
                # near as its top, and the line belongs to the side its own centre stands off)
                n = None
                for co, cand, dist in tree.find_n(q, 40):
                    if dist > max(0.05, 3.0 * radius):
                        break
                    t, i, j = where[cand]
                    if family is not None and not any(f in tile_names[t] for f in family):
                        continue
                    if (q - tiles[t][1][i, j]) @ tiles[t][3][i, j] > -0.25 * radius:
                        n = cand
                        break
                if n is None:
                    continue
                t, i, j = where[n]
                tex, P, up, _ = tiles[t]
                m_, k_ = P.shape[:2]
                ei = P[min(i + 1, m_ - 1), j] - P[max(i - 1, 0), j]
                ej = P[i, (j + 1) % k_] - P[i, (j - 1) % k_]
                d = q - P[i, j]
                a = float(np.clip(d @ ei / max(ei @ ei, 1e-12) * (2 if 0 < i < m_ - 1 else 1), -1, 1))
                b = float(np.clip(d @ ej / max(ej @ ej, 1e-12) * 2, -1, 1))
                cy, cx = min(max((i + a) * up, 0.0), tex.shape[0] - 1.0), ((j + b) * up) % (k_ * up)
                texel = max(1e-6, (np.linalg.norm(ej) / 2 + np.linalg.norm(ei) / (2 if 0 < i < m_ - 1 else 1)) / 2 / up)
                rt = max(0.6, radius / texel)
                y0, y1 = int(max(0, math.floor(cy - rt - 1))), int(min(tex.shape[0] - 1, math.ceil(cy + rt + 1)))
                x0, x1 = int(math.floor(cx - rt - 1)), int(math.ceil(cx + rt + 1))
                ys, xs = np.mgrid[y0:y1 + 1, x0:x1 + 1]
                cover = np.clip(rt + 0.5 - np.hypot(ys - cy, xs - cx), 0, 1)[..., None]
                xs = xs % (k_ * up)
                tex[ys, xs] = tex[ys, xs] * (1 - cover) + colour * cover
                stamped += 1
    for tex, P, up, _ in tiles:
        tex[:, -1] = tex[:, 0]
    print(f"{len(tiles)} tiles, {stamped} ink stamps")
    # ---- the tiles into the atlas, their vertices' uvs
    area = sum(t[0].shape[0] * t[0].shape[1] for t in tiles)
    print(f"tiles: {area} texels, {sum(1 for t in tiles if t[2] == PAINT_UP)} painted at {PAINT_UP} a vertex "
          f"({sum(t[0].shape[0] * t[0].shape[1] for t in tiles if t[2] == PAINT_UP)} texels)")
    places = pack([t[0].shape[:2] for t in tiles])
    if any(pl is None for pl in places):
        raise SystemExit(f"{sum(pl is None for pl in places)} tiles did not fit the atlas")
    for (tex, P, up, _), (x, y) in zip(tiles, places):
        atlas[y:y + tex.shape[0], x:x + tex.shape[1]] = tex
    for name, kind, verts, quads in parts:
        for vt in verts:
            if vt[5] is not None:
                t, i, j = vt[5]
                x, y = places[t]
                up = tiles[t][2]
                vt[1] = ((x + j * up + 0.5) / ATLAS_W, (y + i * up + 0.5) / ATLAS_H)
                vt[3] = np.array([1.0, 1.0, 1.0])
    out_png = io.BytesIO()
    Image.fromarray((np.clip(atlas, 0, 1) * 255).astype(np.uint8)).save(out_png, "PNG", optimize=True)
    # ---- write (version 3: a colour a vertex, bone ids 16 bits wide)
    out = io.BytesIO()
    w = out.write
    w(b"SRY1")
    w(struct.pack(">i", 3))
    w(struct.pack(">i", len(rig.names)))
    for i, nm in enumerate(rig.names):
        pi = rig.parent[i]
        t = rig.at[i] - (rig.at[pi] if pi >= 0 else Vector((0, 0, 0)))
        nb = nm.encode("utf-8")
        w(struct.pack(">H", len(nb)) + nb)
        w(struct.pack(">h", pi))
        w(struct.pack(">3f", t.x, t.y, t.z))
        w(struct.pack(">4f", 0.0, 0.0, 0.0, 1.0))
        w(struct.pack(">3f", 1.0, 1.0, 1.0))
        g = rig.at[i]
        for row in ((1, 0, 0, -g.x), (0, 1, 0, -g.y), (0, 0, 1, -g.z)):
            w(struct.pack(">4f", *row))
    w(struct.pack(">i", len(parts)))
    for name, kind, verts, quads in parts:
        nb = name.encode("utf-8")
        w(struct.pack(">H", len(nb)) + nb)
        w(struct.pack(">b", kind))
        w(struct.pack(">ii", len(verts), len(quads)))
        for p, (u, v), n, rgb, bw, _ in verts:
            for c in (p.x, p.y, p.z):
                w(struct.pack(">h", int(round(max(-1.0, min(1.0, c / EXTENT)) * 32767))))
            w(struct.pack(">HH", int(round(min(max(u, 0.0), 1.0) * 65535)), int(round(min(max(v, 0.0), 1.0) * 65535))))
            w(struct.pack(">bbb", *(int(round(max(-1.0, min(1.0, c)) * 127)) for c in (n.x, n.y, n.z))))
            tot = sum(x[1] for x in bw)
            ids = [rig.index[b] for b, _ in bw] + [0] * (4 - len(bw))
            ws = [int(round(255 * x[1] / tot)) for x in bw] + [0] * (4 - len(bw))
            ws[0] += 255 - sum(ws)
            w(struct.pack(">4H", *ids))
            w(struct.pack(">BBBB", *ws))
            w(struct.pack(">BBB", *(int(round(min(max(c, 0.0), 1.0) * 255)) for c in rgb)))
        for q in quads:
            w(struct.pack(">4H", *q))
    w(struct.pack(">i", 0))
    OUT_MODEL.parent.mkdir(parents=True, exist_ok=True)
    OUT_MODEL.write_bytes(gzip.compress(out.getvalue(), 9, mtime=0))
    OUT_TEXTURE.parent.mkdir(parents=True, exist_ok=True)
    OUT_TEXTURE.write_bytes(out_png.getvalue())
    kinds = {}
    for name, kind, verts, quads in parts:
        kinds[kind] = kinds.get(kind, 0) + len(quads)
    print(f"{tubes} swept tubes resampled on their own grid")
    print(f"itsumade: {len(parts)} parts, {total} faces (by kind {kinds}), {len(rig.names)} bones, "
          f"{OUT_MODEL.stat().st_size // 1024} KB")


main()
