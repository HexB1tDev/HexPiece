#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""3.6.7 (the owner: "Mythical Fruit: Tori Tori no Mi, Model: Phoenix ... I made the model and sent it in the zip, first of all animate it
so it looks good"): the owner's phoenix (input/marco_phoenix.zip: Marco_Phoenix.blend, Blender 4.3) baked for the game in the dragon's own
model format (dragon/DragonModel: tools/azure_bake.py writes the dragon's), read by phoenix/PhoenixForm and client/phoenix/PhoenixFx.

Run it with Blender's own Python module (CI does not need it: its outputs are committed):
    python3 -m venv /tmp/bpy && /tmp/bpy/bin/pip install bpy     (bpy 5.3, Python 3.13)
    /tmp/bpy/bin/python tools/phoenix_bake.py [--ratio 0.065]
It writes src/main/resources/assets/hexhaki/phoenix/marco.sry and src/main/resources/assets/hexhaki/textures/piece/phoenix/marco.png.

What it keeps of the owner's file, exactly: every one of the 213 parts in its own place and colour, each skinned to its bone of the
21-bone rig, and the take "Marco | soaring wingbeat" (73 frames at 30 a second). What it changes for the phone: each part decimated
(collapse; at least FLOOR triangles a part) from about 175k triangles to about 11.5k (the dragon is about 10k). Its look: every material of the file is unlit, an
emission whose colour is its base colour (or its fire texture) times a colour ramp of how much the surface faces one fixed light
(dot(normal, LIGHT) * 0.5 + 0.5); the two ramps of the file (cool: plumage, bill, eyes; warm: tail, mane, wings, fire) are written into
the model's part kinds (0 the cool ramp, 2 the warm one, which also ripples like flame in the game) and PhoenixForm keeps their stops.

The model's space: Blender's (x, y, z) to the game's (-x, z, y): +Y up, the head toward -Z (as the dragon's), the left wing toward -X.
Units stay the file's (PhoenixForm.SCALE makes them blocks). The texture: one 1024 x 1024 atlas: the wings' fire (Tidal_fire), the
breast's (Body_revival_fire), the flame tongues' (Flying_tongues) and a palette of every flat colour, each part's UVs moved into its
region.
"""
import gzip
import io
import math
import struct
import sys
import zipfile
from pathlib import Path

import bpy
import bmesh
from mathutils import Matrix, Vector

ROOT = Path(__file__).resolve().parent.parent
ZIP = ROOT / "input" / "marco_phoenix.zip"
# after 4.8.2 (the owner: "got a new phoenix model give it the same fiery skin we got rn"): their new file (the same bird, its wings
# grown swept primaries and coverts of blue fire with flame cinders, its feet articulated raptor's talons: 305 parts, 53 bones)
BLEND = ROOT / "input" / "marco_phoenix_v2" / "Marco_Phoenix.blend"
OUT_MODEL = ROOT / "src/main/resources/assets/hexhaki/phoenix/marco.sry"
OUT_TEXTURE = ROOT / "src/main/resources/assets/hexhaki/textures/piece/phoenix/marco.png"
EXTENT = 128.0
FLOOR = 16
TAKE = "Marco | soaring wingbeat"
ATLAS = 1024
# the atlas regions (x, y, w, h in pixels) of the file's three images; the flat colours go in PALETTE's cells
REGIONS = {"Tidal_fire.png": (0, 0, 1024, 512), "Body_revival_fire.png": (0, 512, 768, 512), "Flying_tongues.png": (768, 512, 256, 88)}
PALETTE = (768, 600, 256, 424)
CELL = 16
# Blender to the game: (x, y, z) -> (-x, z, y)
C = Matrix(((-1, 0, 0, 0), (0, 0, 1, 0), (0, 1, 0, 0), (0, 0, 0, 1)))
C_INV = C.inverted()


def args():
    ratio = 0.065
    if "--ratio" in sys.argv:
        ratio = float(sys.argv[sys.argv.index("--ratio") + 1])
    return ratio


def open_blend():
    if BLEND.exists():
        bpy.ops.wm.open_mainfile(filepath=str(BLEND))
        return
    work = Path("/tmp/phoenix_bake")
    work.mkdir(exist_ok=True)
    with zipfile.ZipFile(ZIP) as z:
        name = next(n for n in z.namelist() if n.endswith(".blend"))
        target = work / Path(name).name
        target.write_bytes(z.read(name))
    bpy.ops.wm.open_mainfile(filepath=str(target))


def material_look(mat):
    """(base rgb (linear) or None if textured, the texture's name or None, the ramp's stops [(pos, rgb)]); after 4.8.2 a plain
    material's own base colour (the new file's feet, talons and cinders), and VERTEX (base) for one painted by its mesh's colours (the
    new feathers' "Fire pigment")."""
    nodes = mat.node_tree.nodes
    image = None
    base = None
    ramp = None
    for n in nodes:
        if n.type == "BSDF_PRINCIPLED":
            bc = n.inputs["Base Color"]
            if bc.is_linked and bc.links[0].from_node.type == "VERTEX_COLOR":
                base = VERTEX
            elif not bc.is_linked and base is None:
                base = tuple(bc.default_value[:3])
    for n in nodes:
        if n.type == "TEX_IMAGE" and n.image:
            image = n.image.name
        if n.type == "MIX_RGB":
            c1 = n.inputs[1]
            if not c1.is_linked:
                base = tuple(c1.default_value[:3])
        if n.type == "VALTORGB":
            ramp = [(e.position, tuple(e.color[:3])) for e in n.color_ramp.elements]
    return base, image, ramp


VERTEX = (1.0, 1.0, 1.0, "vertex")


def material_pigment(mat):
    """After 4.8.2: the colour attribute a material paints with (multiplied into its colour), or None: the new feathers' "Fire pigment"
    (their whole colour), the new breast's "Sternal relief" (over its texture)."""
    for n in mat.node_tree.nodes:
        if n.type == "VERTEX_COLOR" and n.layer_name:
            return n.layer_name
    return None


# after 4.8.2: the new file's articulated feet: lighter (small, many parts), and each part on its leg's bone (the game lays the toes and
# curls them itself, PhoenixForm.foot, as it did the old feet)
FEET = "09 · Articulated raptor feet"
FEET_RATIO = 0.04
# the new flight feathers kept finer (their swept flame outlines are the wings' look: ragged at the body's ratio), the flat insignia
# coarser (a flat sign: its outline holds with few faces)
FEATHERS = "08 · Flight feathers and trailing fire"
FEATHER_RATIO = 0.1
FLAT_RATIO = 0.03
# the three tails' links (the owner: "give it some love with the tails as well"): each a ring (a torus of 360 quads), collapsed it became
# a solid blob; un-subdivided instead (its every other loop dissolved, twice: 90 quads) it stays an open link, written as true quads
TAIL_UNSUB = 2
# the flight feathers likewise (each a flattened tube, 16 round by 44 along): collapsed, the paint lost its gradient from the teal edge to
# the cyan core (the interior points gone); un-subdivided three times (108 faces) the rows across it stay, and so does the gradient
FEATHER_UNSUB = 3
# after 4.8.2: the new file's cinders (their own materials, by name) are the warm kind; its feathers keep the cool (painted by their vertices)
FIRE_NAMES = ("Fire ·",)


def srgb(c):
    c = max(0.0, min(1.0, c))
    return c * 12.92 if c <= 0.0031308 else 1.055 * c ** (1 / 2.4) - 0.055


def build_atlas(colours):
    """The atlas image (bytes, PNG) and each flat colour's cell centre (u, v)."""
    from PIL import Image
    atlas = Image.new("RGBA", (ATLAS, ATLAS), (0, 0, 0, 255))
    for name, (x, y, w, h) in REGIONS.items():
        img = bpy.data.images[name]
        px = list(img.pixels)
        iw, ih = img.size
        src = Image.new("RGBA", (iw, ih))
        data = []
        for j in range(ih):
            row = (ih - 1 - j) * iw * 4  # Blender's rows start at the bottom
            for i in range(iw):
                k = row + i * 4
                data.append(tuple(int(round(255 * (px[k + c] if img.colorspace_settings.name == "Non-Color" else px[k + c]))) for c in range(3)) + (255,))
        src.putdata(data)
        atlas.paste(src.resize((w, h), Image.LANCZOS), (x, y))
    cells = {}
    px0, py0, pw, ph = PALETTE
    per_row = pw // CELL
    for i, (key, rgb) in enumerate(colours.items()):
        cx = px0 + (i % per_row) * CELL
        cy = py0 + (i // per_row) * CELL
        c = tuple(int(round(255 * srgb(v))) for v in rgb)
        for j in range(CELL):
            for k in range(CELL):
                atlas.putpixel((cx + k, cy + j), c + (255,))
        cells[key] = ((cx + CELL / 2) / ATLAS, (cy + CELL / 2) / ATLAS)
    out = io.BytesIO()
    atlas.save(out, "PNG", optimize=True)
    return out.getvalue(), cells


def quantise(ws):
    """Weights (bone, weight) as bytes summing to 255, the heaviest first; a merged bone's weights added."""
    merged = {}
    for b, wt in ws:
        merged[b] = merged.get(b, 0.0) + wt
    ws = sorted(merged.items(), key=lambda kv: -kv[1])
    total = sum(wt for _, wt in ws)
    out = [[b, int(round(255 * wt / total))] for b, wt in ws]
    out[0][1] += 255 - sum(q for _, q in out)
    return tuple((b, q) for b, q in out if q > 0)


def decompose(m):
    t, q, s = m.decompose()
    return t, q, s


def main():
    ratio = args()
    open_blend()
    rig = next(o for o in bpy.data.objects if o.type == "ARMATURE")
    rig.data.pose_position = "REST"
    bpy.context.view_layer.update()
    bones = list(rig.data.bones)
    index = {b.name: i for i, b in enumerate(bones)}
    W = rig.matrix_world

    def game(m):
        return C @ W @ m @ C_INV

    rest_global = [game(b.matrix_local) for b in bones]
    # ---- the parts
    meshes = [o for o in bpy.data.objects if o.type == "MESH"]
    looks = {}
    ramps = []
    for o in meshes:
        for s in o.material_slots:
            if s.material and s.material.name not in looks:
                looks[s.material.name] = material_look(s.material)
    pigments = {}
    for o in meshes:
        for s in o.material_slots:
            if s.material and s.material.name not in pigments:
                pigments[s.material.name] = material_pigment(s.material)
    for name, (_, _, ramp) in looks.items():
        if ramp and ramp not in ramps:
            ramps.append(ramp)
    flats = {name: (look[0] if look[0] is not VERTEX else (1.0, 1.0, 1.0)) for name, look in looks.items()
             if look[1] is None and look[0] is not None}
    atlas_png, cells = build_atlas(flats)
    depsgraph = bpy.context.evaluated_depsgraph_get()
    parts = []
    total = 0
    for o in meshes:
        tris = sum(len(p.vertices) - 2 for p in o.data.polygons)
        feet = any(c.name == FEET for c in o.users_collection)
        feathers = any(c.name == FEATHERS for c in o.users_collection)
        part_ratio = FEET_RATIO if feet else FEATHER_RATIO if feathers else FLAT_RATIO if o.name.startswith("Insignia") else ratio
        keep = min(1.0, max(part_ratio, FLOOR / max(1, tris)))
        unsub = TAIL_UNSUB if o.name.startswith("Tail ") else FEATHER_UNSUB if feathers and "cinders" not in o.name else 0
        link = unsub > 0
        if link:
            dec = o.modifiers.new("bake_decimate", "DECIMATE")
            dec.decimate_type = "UNSUBDIV"
            dec.iterations = unsub
        elif keep < 1.0:
            dec = o.modifiers.new("bake_decimate", "DECIMATE")
            dec.decimate_type = "COLLAPSE"
            dec.ratio = keep
            dec.use_collapse_triangulate = True
        depsgraph = bpy.context.evaluated_depsgraph_get()
        ev = o.evaluated_get(depsgraph)
        mesh = ev.to_mesh()
        bm = bmesh.new()
        bm.from_mesh(mesh)
        bmesh.ops.triangulate(bm, faces=[f for f in bm.faces if not (link and len(f.verts) == 4)])
        uv_layer = bm.loops.layers.uv.active
        # the bone of each vertex group (the file's parts are each weighted to one bone)
        group_bone = {}
        for g in o.vertex_groups:
            if g.name in index:
                group_bone[g.index] = index[g.name]
        deform = bm.verts.layers.deform.active
        colour_layers = {}
        for mn in set(pigments.get(s.material.name) for s in o.material_slots if s.material):
            if mn and bm.verts.layers.float_color.get(mn) is not None:
                colour_layers[mn] = bm.verts.layers.float_color.get(mn)
        leg_bone = index.get("leg.L" if o.name.startswith("L ") else "leg.R") if feet else None
        to_world = o.matrix_world
        normal_world = to_world.to_3x3().inverted().transposed()
        mat_names = [s.material.name if s.material else None for s in o.material_slots]
        kind = 0
        warm = 0
        for mn in mat_names:
            if mn and looks[mn][2] and ramps.index(looks[mn][2]) == 1:
                warm += 1
        kind = 2 if warm * 2 >= len([m for m in mat_names if m]) and warm > 0 else 0
        if any(mn and mn.startswith(FIRE_NAMES) for mn in mat_names):
            kind = 2  # after 4.8.2: the new feathers and cinders are fire
        verts = []
        vmap = {}
        quads = []
        for f in bm.faces:
            mn = mat_names[f.material_index] if f.material_index < len(mat_names) else None
            base, image, _ = looks.get(mn, (None, None, None)) if mn else ((0.5, 0.5, 0.5), None, None)
            corner = []
            for loop in f.loops:
                v = loop.vert
                if image:
                    u, vv = loop[uv_layer].uv if uv_layer else (0.5, 0.5)
                    x, y, w, h = REGIONS[image]
                    uu = (x + min(max(u, 0.0), 1.0) * (w - 1) + 0.5) / ATLAS
                    vt = (y + (1.0 - min(max(vv, 0.0), 1.0)) * (h - 1) + 0.5) / ATLAS
                else:
                    uu, vt = cells.get(mn, (0.5, 0.5))
                p = C @ (to_world @ v.co)
                n = (C.to_3x3() @ (normal_world @ (v.normal if not f.smooth else v.normal))).normalized()
                if not f.smooth:
                    n = (C.to_3x3() @ (normal_world @ f.normal)).normalized()
                col = (255, 255, 255)
                layer = colour_layers.get(pigments.get(mn)) if mn else None
                if layer is not None:
                    pc = v[layer]
                    col = tuple(int(round(255 * srgb(pc[c]))) for c in range(3))
                # after 4.8.2: up to four bones a vertex, by its own weights (the new body bends at the neck, the new feathers along the
                # wing): was its heaviest bone alone
                skin = ((0, 255),)
                if leg_bone is not None:
                    skin = ((leg_bone, 255),)
                elif deform is not None and v[deform]:
                    ws = sorted(((group_bone[g], wt) for g, wt in v[deform].items() if g in group_bone and wt > 0.0), key=lambda kv: -kv[1])[:4]
                    if ws:
                        skin = quantise(ws)
                key = (round(p.x, 4), round(p.y, 4), round(p.z, 4), round(uu, 5), round(vt, 5), round(n.x, 2), round(n.y, 2), round(n.z, 2), skin,
                       col)
                if key not in vmap:
                    vmap[key] = len(verts)
                    verts.append((p, (uu, vt), n, skin, col))
                corner.append(vmap[key])
            quads.append((corner[0], corner[1], corner[2], corner[3] if len(corner) == 4 else corner[2]))
        bm.free()
        ev.to_mesh_clear()
        if o.modifiers.get("bake_decimate"):
            o.modifiers.remove(o.modifiers["bake_decimate"])
        if len(verts) > 65535:
            raise SystemExit(o.name + ": too many vertices")
        total += len(quads)
        parts.append((o.name, kind, verts, quads))
    # ---- the take: every bone's local transform (the game's space), frame by frame
    rig.data.pose_position = "POSE"
    action = bpy.data.actions[TAKE]
    rig.animation_data.action = action
    scene = bpy.context.scene
    first, last = int(action.frame_range[0]), int(action.frame_range[1])
    frames = []
    for f in range(first, last + 1):
        scene.frame_set(f)
        globals_ = [game(pb.matrix) for pb in rig.pose.bones]
        locals_ = []
        for i, b in enumerate(bones):
            pi = index[b.parent.name] if b.parent else -1
            local = globals_[i] if pi < 0 else globals_[pi].inverted() @ globals_[i]
            locals_.append(decompose(local))
        frames.append(locals_)
    rig.data.pose_position = "REST"
    # ---- write
    out = io.BytesIO()
    w = out.write
    w(b"SRY1")
    w(struct.pack(">i", 2))  # after 4.8.2: each vertex its own colour (the new feathers' fire pigment; white elsewhere)
    w(struct.pack(">i", len(bones)))
    for i, b in enumerate(bones):
        pi = index[b.parent.name] if b.parent else -1
        local = rest_global[i] if pi < 0 else rest_global[pi].inverted() @ rest_global[i]
        t, q, s = decompose(local)
        name = b.name.encode("utf-8")
        w(struct.pack(">H", len(name)) + name)
        w(struct.pack(">h", pi))
        w(struct.pack(">3f", t.x, t.y, t.z))
        w(struct.pack(">4f", q.x, q.y, q.z, q.w))
        w(struct.pack(">3f", s.x, s.y, s.z))
        inv = rest_global[i].inverted()
        for r in range(3):
            w(struct.pack(">4f", inv[r][0], inv[r][1], inv[r][2], inv[r][3]))
    w(struct.pack(">i", len(parts)))
    for name, kind, verts, quads in parts:
        nb = name.encode("utf-8")
        w(struct.pack(">H", len(nb)) + nb)
        w(struct.pack(">b", kind))
        w(struct.pack(">ii", len(verts), len(quads)))
        for p, (u, v), n, skin, col in verts:
            for c in (p.x, p.y, p.z):
                w(struct.pack(">h", int(round(max(-1.0, min(1.0, c / EXTENT)) * 32767))))
            w(struct.pack(">HH", int(round(min(max(u, 0.0), 1.0) * 65535)), int(round(min(max(v, 0.0), 1.0) * 65535))))
            w(struct.pack(">bbb", *(int(round(max(-1.0, min(1.0, c)) * 127)) for c in (n.x, n.y, n.z))))
            bones4 = [b for b, _ in skin] + [0] * (4 - len(skin))
            weights4 = [wt for _, wt in skin] + [0] * (4 - len(skin))
            w(struct.pack(">BBBB", *bones4))
            w(struct.pack(">BBBB", *weights4))
            w(struct.pack(">BBB", *col))
        for q in quads:
            w(struct.pack(">4H", *q))
    w(struct.pack(">i", 1))
    cn = "soar".encode("utf-8")
    w(struct.pack(">H", len(cn)) + cn)
    w(struct.pack(">f", float(scene.render.fps)))
    w(struct.pack(">i", len(frames)))
    w(struct.pack(">i", len(bones) * 2))
    for i in range(len(bones)):
        w(struct.pack(">hb", i, 0))
        for fr in frames:
            q = fr[i][1]
            for c in (q.x, q.y, q.z, q.w):
                w(struct.pack(">h", int(round(max(-1.0, min(1.0, c)) * 32767))))
        w(struct.pack(">hb", i, 1))
        for fr in frames:
            t = fr[i][0]
            w(struct.pack(">3f", t.x, t.y, t.z))
    OUT_MODEL.parent.mkdir(parents=True, exist_ok=True)
    OUT_MODEL.write_bytes(gzip.compress(out.getvalue(), 9, mtime=0))
    OUT_TEXTURE.parent.mkdir(parents=True, exist_ok=True)
    OUT_TEXTURE.write_bytes(atlas_png)
    # after 4.8.2: the arms' wings' blue copy of it (tools/phoenix_arms_texture.py)
    import subprocess
    subprocess.run(["python3", str(ROOT / "tools" / "phoenix_arms_texture.py")], check=True)
    print(f"phoenix: {len(parts)} parts, {total} faces, {len(bones)} bones, take {len(frames)} frames; ramps {len(ramps)}")
    for k, ramp in enumerate(ramps):
        print("  ramp", k, [(round(p, 3), tuple(round(c, 3) for c in rgb)) for p, rgb in ramp])
    print("  light (game space)", tuple(round(c, 4) for c in (C.to_3x3() @ Vector((-0.4294421076774597, -0.5592734217643738, 0.7090787887573242)))))


if __name__ == "__main__":
    main()
