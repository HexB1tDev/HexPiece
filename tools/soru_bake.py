#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.2.8 (the owner: "Next fruit: Soru Soru no Mi ... I already give you the models. All you have to do is animate them and make it work",
with input/soru/Rework.zip: "HexPiece - Big Moms Homies Rev 5.blend" and the fruit's 2D art, next.png): the owner's six forms baked for the
game, read by soru/HomieModel and drawn by soru/SoruArt (the homies' life is the game's own: their flames lick, their clouds wobble, their
eyes blink and look about, the faces talk; soru/SoruArt).

Run it with Blender's own Python module (CI does not need it: its output is committed):
    python3.13 -m venv /tmp/bpy && /tmp/bpy/bin/pip install bpy        (bpy 5.3)
    /tmp/bpy/bin/python tools/soru_bake.py          (it reads the .blend out of input/soru/Rework.zip, the owner's upload as it came)
It writes src/main/resources/assets/hexhaki/soru/homies.hom.

What it keeps of the owner's file, exactly: each form's every part (meshes, and the curves as Blender makes them into meshes: the cap's
piping and stitches, the bicorne's folds and welts, the ink lines, the lightning's plasma threads) in its own place with its modifiers
applied (the solidified brims, the bevelled crest), each split by material, in the material's own colour: its base colour, or the flames'
painted "Pigment" (per vertex), or the clouds' ramp up their height (the file's "Generated" z through its colour ramp, eased), all turned
from Blender's linear colour to the screen's. What it changes for the game: each part decimated (collapse) to a budget by what it is (the
sun's disc, the fireball and the clouds about two thousand triangles, a flame tongue a few dozen, a tooth a dozen: hundreds of thousands
of faces to about six thousand a form), and each form put in its root's own space, turned to the game's: Blender's (x, y, z) to (x, z, -y),
+y up and the face toward +z.

The parts' kinds (soru/HomieModel: the light and the motion each part gets):
- light: 0 shaded (lit by the world and cel-shaded: Zeus, Napoleon), 1 bright (cel-shaded, never darkened: the suns), 2 flat (the fire's
  own colour, unshaded: flames, rays, embers, the lightning);
- motion: 0 rigid, 1 surface (the disc's slow ripple, the fireball's boil, the clouds' wobble), 2 flame (licking outward), 3 ray (turning
  round the disc and pulsing), 4 eye (blinking), 5 pupil (looking about and blinking), 6 ember (cast off and drifting out), 7 arc (the
  lightning's flicker), 9 brow (Prometheus's fire brows lick), 10 cap (riding the cloud's wobble), 11 dye (Napoleon's pink: the dye's
  colour), 12 blade; the mouth's pieces are told apart but held still (the owner: "revert the smile and just make them blink"): 8 the
  upper teeth and lip, 13 the lower teeth, lip, tongue and chin, 14 the dark inside, 15 the smile's corners, 16 the blush and cheeks.
"""
import gzip
import io
import math
import struct
import sys
from pathlib import Path

import bpy  # noqa: I001
import bmesh  # noqa: F401
from mathutils import Matrix, Vector

ROOT = Path(__file__).resolve().parent.parent
ZIP = ROOT / "input/soru/Rework.zip"
BLEND_IN_ZIP = "HexPiece - Big Moms Homies Rev 5.blend"
OUT = ROOT / "src/main/resources/assets/hexhaki/soru/homies.hom"
EXTENT = 16.0
# the game's space: (x, y, z) to (x, z, -y)
C = Matrix(((1, 0, 0, 0), (0, 0, 1, 0), (0, -1, 0, 0), (0, 0, 0, 1)))

FORMS = (("prometheus_calm", "Prometheus | Calm · ROOT"), ("prometheus_enraged", "Prometheus | Enraged · ROOT"),
         ("zeus_calm", "Zeus | Calm · ROOT"), ("zeus_enraged", "Zeus | Enraged · ROOT"),
         ("napoleon_hat", "Napoleon | Hat · ROOT"), ("napoleon_sword", "Napoleon | Longsword · ROOT"))

SHADED, BRIGHT, FLAT = 0, 1, 2
RIGID, SURFACE, FLAME, RAY, EYE, PUPIL, EMBER, ARC, MOUTH, BROW, CAP, DYE, BLADE, JAW, CAVITY, CORNER, CHEEK = range(17)
# the pink of Napoleon's wool and its velvet backing: the parts the 16 dyes colour (the owner: "changing only the originally pink parts")
DYED = ("Napoleon · raspberry wool", "Napoleon · raspberry velvet backing")


def kind(form, name, material, in_cap, in_fx):
    """(light, motion, triangle budget) of a part, by its form, its object's name and its material."""
    n = name.lower()
    light = BRIGHT if form.startswith("prometheus") else SHADED
    if material in DYED:
        return SHADED, DYE, 1300 if "wool" in material else 800
    if form.startswith("napoleon"):
        if "angry eyebrow" in n:
            return SHADED, BROW, 140
        if "longsword ·" in n:
            return SHADED, BLADE, 200
        if "iris" in n or "pupil" in n or "socket" in n or "eye highlight" in n:
            return SHADED, EYE, 140
        if "expressive ivory skull" in n or "enamel curl" in n:
            return SHADED, RIGID, 420
        if "hollow crown" in n or "yellow ribbon" in n or "lavender frill" in n:
            return SHADED, RIGID, 600
        if "jaw" in n or "engraved curved saber" in n or "blade junction" in n:
            return SHADED, RIGID, 200
        if "seam" in n or "lip" in n or "welt" in n or "tailoring" in n or "flap" in n:
            return SHADED, RIGID, 200
        return SHADED, RIGID, 70
    if in_fx:
        return FLAT, ARC, 60
    if in_cap:
        return SHADED, CAP, 80
    if form.startswith("prometheus"):
        if "sun body" in n:
            return BRIGHT, SURFACE, 2200
        if "living fireball" in n:
            return BRIGHT, SURFACE, 2200
        if "sunlight ray" in n:
            return FLAT, RAY, 32
        if "corona flame" in n:
            return FLAT, FLAME, 36
        if "cast-off ember" in n:
            return FLAT, EMBER, 20
        if "fire eyebrow" in n:
            return FLAT, BROW, 36
        if "pupil" in n or "iris" in n:
            return light, PUPIL, 120
        if "eye" in n:
            return light, EYE, 120
        # the mouth's pieces, told apart (held still: the owner's grins stay as they are)
        if "lower crown" in n:
            return light, JAW, 24
        if "crown" in n:
            return light, MOUTH, 24
        if "tongue" in n or "lower sculpted lip" in n:
            return light, JAW, 160
        if "inlay" in n or "cavity" in n:
            return light, CAVITY, 160
        if "smile crease" in n:
            return light, CORNER, 160
        if "smile" in n or "grin" in n or "lip rim" in n:
            return light, MOUTH, 160
        if "brow" in n or "forehead" in n:
            return light, BROW, 100
        if "cheek" in n or "blush" in n or "flush" in n:
            return light, CHEEK, 110
        return light, RIGID, 110
    # Zeus
    if "continuous cloud sculpt" in n:
        return SHADED, SURFACE, 2400
    if "light contour" in n:
        return SHADED, SURFACE, 70
    if "pupil" in n:
        return SHADED, PUPIL, 110
    if "individual tooth 2." in n:
        return SHADED, JAW, 24
    if "individual tooth" in n:
        return SHADED, MOUTH, 24
    if "tongue" in n or "chin" in n:
        return SHADED, JAW, 150
    if "cavity" in n or "inset" in n:
        return SHADED, CAVITY, 150
    if "smirk" in n or "curl at smile" in n:
        return SHADED, CORNER, 150
    if "smile" in n or "grin" in n or "tooth" in n:
        return SHADED, MOUTH, 150
    if "eye" in n or "crescent" in n or "eyelid" in n or "scowl" in n:
        return SHADED, EYE, 120
    if "cheek" in n:
        return SHADED, CHEEK, 110
    return SHADED, RIGID, 110


def linear_to_srgb(c):
    c = max(0.0, min(1.0, c))
    return 12.92 * c if c <= 0.0031308 else 1.055 * c ** (1 / 2.4) - 0.055


def ramp(node, f):
    """The colour ramp's colour at {f} (its EASE interpolation: eased between stops)."""
    els = node.color_ramp.elements
    f = max(0.0, min(1.0, f))
    if f <= els[0].position:
        return tuple(els[0].color[:3])
    for a, b in zip(els, els[1:]):
        if a.position <= f <= b.position:
            t = (f - a.position) / max(1e-9, b.position - a.position)
            if node.color_ramp.interpolation == 'EASE':
                t = t * t * (3 - 2 * t)
            return tuple(a.color[k] + (b.color[k] - a.color[k]) * t for k in range(3))
    return tuple(els[-1].color[:3])


def colourer(obj, mat, mesh):
    """A function (vertex index, local position) -> linear RGB for this object's material."""
    if mat is None:
        return lambda i, p: (0.8, 0.8, 0.8)
    tree = mat.node_tree
    bsdf = next(n for n in tree.nodes if n.type == 'BSDF_PRINCIPLED')
    base = bsdf.inputs['Base Color']
    if not base.is_linked:
        c = tuple(base.default_value[:3])
        return lambda i, p: c
    src = base.links[0].from_node
    if src.type == 'VERTEX_COLOR':
        attr = mesh.color_attributes.get(src.layer_name) or mesh.attributes.get(src.layer_name)
        if attr is None or attr.domain != 'POINT':
            raise RuntimeError(f"{obj.name}: {src.layer_name} is not a point colour")
        cols = [tuple(d.color[:3]) for d in attr.data]
        return lambda i, p: cols[i]
    if src.type == 'VALTORGB':
        # Generated z of the object's own texture space (its bound box), through the ramp
        lo = min(v[2] for v in obj.bound_box)
        hi = max(v[2] for v in obj.bound_box)
        return lambda i, p: ramp(src, (p[2] - lo) / max(1e-9, hi - lo))
    raise RuntimeError(f"{mat.name}: base colour from {src.type}")


def descendants(root):
    out = []
    stack = [(root, False, False)]
    while stack:
        o, in_cap, in_fx = stack.pop()
        cap = in_cap or "cap assembly" in o.name.lower()
        fx = in_fx or o.name.startswith("FX | Lightning")
        if o is not root and o.type in ('MESH', 'CURVE'):
            out.append((o, cap, fx))
        for c in o.children:
            stack.append((c, cap, fx))
    return sorted(out, key=lambda t: t[0].name)


def bake_part(form, root, obj, in_cap, in_fx, depsgraph):
    """Every material of {obj} as its own part: (name, light, motion, positions, normals, colours, triangles)."""
    ev = obj.evaluated_get(depsgraph)
    mesh = bpy.data.meshes.new_from_object(ev, preserve_all_data_layers=True, depsgraph=depsgraph)
    to_root = root.matrix_world.inverted() @ obj.matrix_world
    parts = []
    mats = [s.material for s in obj.material_slots] or [None]
    for mi, mat in enumerate(mats):
        faces = [f for f in mesh.polygons if f.material_index == mi or len(mats) == 1]
        if not faces:
            continue
        colour = colourer(obj, mat, mesh)
        light, motion, budget = kind(form, obj.name, mat.name if mat else "", in_cap, in_fx)
        # this material's colour on every vertex (a point colour, carried through the cut and the decimation as a layer), then a mesh of
        # only this material's faces
        col = mesh.color_attributes.get("soru") or mesh.color_attributes.new("soru", 'FLOAT_COLOR', 'POINT')
        for v in mesh.vertices:
            c = colour(v.index, v.co)
            col.data[v.index].color = (c[0], c[1], c[2], 1.0)
        bm = bmesh.new()
        bm.from_mesh(mesh)
        keep = {f.index for f in faces}
        bm.faces.ensure_lookup_table()
        bmesh.ops.delete(bm, geom=[f for f in bm.faces if f.index not in keep], context='FACES')
        loose = [v for v in bm.verts if not v.link_faces]
        bmesh.ops.delete(bm, geom=loose, context='VERTS')
        sub = bpy.data.meshes.new("part")
        bm.to_mesh(sub)
        bm.free()
        tris = sum(len(p.vertices) - 2 for p in sub.polygons)
        tmp = bpy.data.objects.new("tmp", sub)
        bpy.context.scene.collection.objects.link(tmp)
        if tris > budget:
            mod = tmp.modifiers.new("dec", 'DECIMATE')
            mod.decimate_type = 'COLLAPSE'
            mod.ratio = budget / tris
            mod.use_collapse_triangulate = True
        tmp.modifiers.new("tri", 'TRIANGULATE')
        dg = bpy.context.evaluated_depsgraph_get()
        done = bpy.data.meshes.new_from_object(tmp.evaluated_get(dg), preserve_all_data_layers=True, depsgraph=dg)
        bpy.data.objects.remove(tmp)
        bpy.data.meshes.remove(sub)
        done.transform(C @ to_root)
        cattr = done.color_attributes.get("soru")
        cols = [tuple(cattr.data[k].color[:3]) for k in range(len(done.vertices))] if cattr and cattr.domain == 'POINT' else None
        normals = done.corner_normals
        verts = {}
        pos, nrm, rgb, idx = [], [], [], []
        for poly in done.polygons:
            corners = []
            for li in poly.loop_indices:
                vi = done.loops[li].vertex_index
                nv = normals[li].vector
                key = (vi, round(nv.x, 2), round(nv.y, 2), round(nv.z, 2))
                if key not in verts:
                    verts[key] = len(pos)
                    pos.append(tuple(done.vertices[vi].co))
                    nrm.append((nv.x, nv.y, nv.z))
                    c = cols[vi] if cols else (0.8, 0.8, 0.8)
                    rgb.append(tuple(linear_to_srgb(x) for x in c))
                corners.append(verts[key])
            for k in range(1, len(corners) - 1):
                idx.append((corners[0], corners[k], corners[k + 1]))
        bpy.data.meshes.remove(done)
        if idx:
            name = obj.name if len(mats) == 1 else f"{obj.name} / {mat.name}"
            parts.append((name, light, motion, pos, nrm, rgb, idx))
    bpy.data.meshes.remove(mesh)
    return parts


def write(forms):
    raw = io.BytesIO()
    w = raw.write
    w(b"HOMI")
    w(struct.pack(">ii", 1, len(forms)))

    def utf(s):
        b = s.encode("utf-8")
        w(struct.pack(">H", len(b)) + b)

    for form, parts in forms:
        utf(form)
        w(struct.pack(">i", len(parts)))
        for name, light, motion, pos, nrm, rgb, idx in parts:
            if len(pos) > 65535:
                raise RuntimeError(f"{form} {name}: {len(pos)} vertices")
            utf(name)
            lo = [min(p[k] for p in pos) for k in range(3)]
            hi = [max(p[k] for p in pos) for k in range(3)]
            centre = [(lo[k] + hi[k]) / 2 for k in range(3)]
            w(struct.pack(">bb3f", light, motion, *centre))
            w(struct.pack(">ii", len(pos), len(idx)))
            for p, n, c in zip(pos, nrm, rgb):
                for x in p:
                    if abs(x) >= EXTENT:
                        raise RuntimeError(f"{form} {name}: {x} past the extent")
                w(struct.pack(">3h", *(int(round(x / EXTENT * 32767)) for x in p)))
                ln = math.sqrt(sum(x * x for x in n)) or 1.0
                w(struct.pack(">3b", *(max(-127, min(127, int(round(x / ln * 127)))) for x in n)))
                w(struct.pack(">3B", *(max(0, min(255, int(round(x * 255)))) for x in c)))
            for t in idx:
                w(struct.pack(">3H", *t))
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_bytes(gzip.compress(raw.getvalue(), 9, mtime=0))


def main():
    import tempfile
    import zipfile
    with zipfile.ZipFile(ZIP) as z, tempfile.TemporaryDirectory() as tmp:
        blend = Path(tmp) / "homies.blend"
        blend.write_bytes(z.read(BLEND_IN_ZIP))
        bpy.ops.wm.open_mainfile(filepath=str(blend))
        bake()


def bake():
    depsgraph = bpy.context.evaluated_depsgraph_get()
    forms = []
    for form, root_name in FORMS:
        root = bpy.data.objects[root_name]
        parts = []
        for obj, in_cap, in_fx in descendants(root):
            parts.extend(bake_part(form, root, obj, in_cap, in_fx, depsgraph))
        tris = sum(len(p[6]) for p in parts)
        allp = [v for p in parts for v in p[3]]
        lo = [round(min(v[k] for v in allp), 3) for k in range(3)]
        hi = [round(max(v[k] for v in allp), 3) for k in range(3)]
        print(f"{form}: {len(parts)} parts, {tris} triangles, {sum(len(p[3]) for p in parts)} vertices, box {lo} {hi}")
        forms.append((form, parts))
    write(forms)
    print("wrote", OUT, OUT.stat().st_size, "bytes")


main()
