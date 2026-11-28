#!/usr/bin/env python3
"""4.0.4 (the owner, with input/itsumade/rigged/Saint_Marcus_Mars_Itsumade.blend: "All you have to do in this model is animate it
properly. I gave every fucking bone a fucking bending thing ... Get rid of the previous one"): the owner's rigged Itsumade baked for the
game in the dragon's model format, version 3 (dragon/DragonModel: a colour per vertex, bone ids 16 bits wide: the rig has over a thousand
deforming bones), read by itsumade/ItsuForm and client/itsumade/ItsuFx. It replaces the old model and tools/itsumade_bake.py entirely.

Run it from the repository's root with Blender's own Python module (CI does not need it: its outputs are committed). bpy 5.3 aborts
("InitGoogleLogging() twice") when it runs a script FILE, so the file's text is handed to -c:
    python3 -m venv /tmp/bpy && /tmp/bpy/bin/pip install bpy pillow
    /tmp/bpy/bin/python -c "$(cat tools/itsumade_rig_bake.py)" [--ratio 0.05]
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
What it changes for the phone: each part decimated (collapse), about 470k faces to the budget.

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
ATLAS_W, ATLAS_H = 1024, 1024
FACE_REGION = (0, 0, 1024, 907)
WHITE = (8, 960, 56, 1016)
# an ink line (a bevelled curve) thinner than this (its bevel's radius, file units) is left out: under a quarter of a game pixel
INK = 0.016
# triangles a part keeps at least (by what it is), and of the head and the mane at least
FLOORS = (("tooth", 6), ("Flight", 10), ("claw", 14), ("Claw", 14), ("feather", 8), ("covert", 8), ("lock", 10), ("Lock", 10),
          ("eye", 40), ("flame", 14), ("Flame", 14))
FLOOR = 10
HEAD_TRIS = 5200
FACE_MATS = ("Face  /  warm keratin",)


def args():
    ratio = 0.05
    if "--ratio" in sys.argv:
        ratio = float(sys.argv[sys.argv.index("--ratio") + 1])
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
    for o in list(bpy.data.objects):
        if o.type == "CURVE":
            if o.data.bevel_depth * max(o.matrix_world.to_scale()) < INK:
                dropped += 1
                continue
            o.data.resolution_u = min(o.data.resolution_u, 2)
            o.data.bevel_resolution = 0
            objects.append(curve_as_mesh(o))
        elif o.type == "MESH":
            objects.append(o)
    print(f"{dropped} ink lines thinner than {INK} left out")
    # every skinned surface at rest, for the parts with no weights of their own (the nearest point's)
    for o in objects:
        for m in o.modifiers:
            if m.type == "ARMATURE":
                m.show_viewport = False
    depsgraph = bpy.context.evaluated_depsgraph_get()
    skin_pts, skin_w, skin_hair = [], [], []
    for o in objects:
        if not any(m.type == "ARMATURE" for m in o.modifiers):
            continue
        hair = kind_of(o.name, [s.material for s in o.material_slots]) == 4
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
    skin_np = np.array(skin_pts)
    no_hair = ~np.array(skin_hair)
    print(f"{len(skin_pts)} skinned points for the unskinned parts")

    def nearest_weights(p, hair=False):
        """The weights of the skinned point nearest {p} (a hair lock's only for hair: the teeth never swing with the mane)."""
        d = np.sum((skin_np - np.array(p)) ** 2, axis=1)
        if not hair:
            d = np.where(no_hair, d, np.inf)
        return dict(skin_w[int(np.argmin(d))])

    parts = []
    total = 0
    for o in objects:
        tris = sum(len(p.vertices) - 2 for p in o.data.polygons)
        if tris == 0:
            continue
        mats = [s.material for s in o.material_slots]
        kind = kind_of(o.name, mats)
        keep = min(1.0, max(ratio, floor_of(o.name) / max(1, tris)))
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
        verts = []
        vindex = {}
        quads = []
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
                    p = C @ (to_world @ v.co)
                    n = (C.to_3x3() @ (normal_world @ v.normal)).normalized()
                    if textured:
                        uv = (fx + u * fw) / ATLAS_W, (fy + (1.0 - vv) * fh) / ATLAS_H
                        rgb = np.array([1.0, 1.0, 1.0])
                    else:
                        uv = white_uv
                        if pig_v is not None:
                            rgb = srgb(np.array(v[pig_v][:3]))
                        elif pig_l is not None:
                            rgb = srgb(np.array(loop[pig_l][:3]))
                        else:
                            rgb = mat_cols[min(f.material_index, len(mat_cols) - 1)]
                        if mane and mane_attr is not None:
                            r = np.array(v[mane_attr][:3])
                            tex = sample(temple, float(r @ mane[1][0] + mane[1][1]), float(r @ mane[2][0] + mane[2][1]))
                            base = rgb if mane[4] else srgb(mane[3])
                            rgb = base * (1 - tex[3]) + tex[:3] * tex[3]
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
                    vindex[key] = len(verts)
                    verts.append((p, uv, n, rgb, sorted(ws.items(), key=lambda kv: -kv[1])[:4]))
                ids.append(vindex[key])
            for i in range(1, len(ids) - 1):
                quads.append((ids[0], ids[i], ids[i + 1], ids[i + 1]))
        bm.free()
        ev.to_mesh_clear()
        if len(verts) > 65535:
            raise SystemExit(f"{o.name}: {len(verts)} vertices, more than a part can hold")
        parts.append((o.name, kind, verts, quads))
        total += len(quads)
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
        for p, (u, v), n, rgb, bw in verts:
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
    print(f"itsumade: {len(parts)} parts, {total} faces (by kind {kinds}), {len(rig.names)} bones, "
          f"{OUT_MODEL.stat().st_size // 1024} KB")


main()
