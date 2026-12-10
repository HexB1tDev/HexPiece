#!/usr/bin/env python3
"""5.6.4 (the owner, 2026-12-10: "This is the Tori No Me, the new Phoenix model that we're going to be using. You're going to replace the
current one and use this one. Give it the same animations, same proper look, keep the same transformation. Do not touch the half
transformed version. Simply replace a full form with this one."): the owner's new phoenix (input/phoenix/Marco_-_Phoenix_Rebuilt.blend,
Blender 4.3, zstd-compressed) baked for the full form in the game's model format (dragon/DragonModel: assets/hexhaki/phoenix/marco_full.sry
and its atlas textures/piece/phoenix/marco_full.png). The half form keeps the old model (marco.sry, tools/phoenix_bake.py) untouched.

What it keeps of the owner's file: its eight meshes in their own places and colours (each vertex's "Pigment", glowing as the file's
emission), skinned by their own weights to the file's 20 bones. What it maps for the form's code (phoenix/PhoenixForm, written for the
old file): the bones under the old names the code drives (root, body, neck, head, tail_root, tail.1-3, wing_inner, wing_outer, wing_tip,
leg; the old rig's in-between joints neck_reach, wing_elbow and wing_hand as joints at the new bones' ends, turning nothing of their own;
the new jaw, crest and talons under their own names), the meshes into parts under the old names' kinds (the head and breast "Marco |",
the bill, the eye line, the chest insignia, each wing "Wing L/R |", the crest's fire "Mane |", the tail's ribbons "Tail |", each leg
"Leg L/R |", the embers), its size the old bird's (by the wings' span), and the old file's take "Marco | soaring wingbeat" carried onto
the new bones (each mapped bone turned as its old counterpart turns, in the world: its parent's turn and its own). Decimated for the
phone like the old one (about 11k faces). Model space as the old bake's: Blender's (x, y, z) to the game's (-x, z, y).

Run with Blender's Python module (pip install bpy; zstandard to read the file):  python3 tools/phoenix_full_bake.py
"""
import gzip
import io
import struct
import sys
from pathlib import Path

import bmesh
import bpy
from mathutils import Matrix, Quaternion, Vector

ROOT = Path(__file__).resolve().parent.parent
NEW = ROOT / "input" / "phoenix" / "Marco_-_Phoenix_Rebuilt.blend"
OLD = ROOT / "input" / "marco_phoenix_v2" / "Marco_Phoenix.blend"
OUT_MODEL = ROOT / "src/main/resources/assets/hexhaki/phoenix/marco_full.sry"
OUT_TEXTURE = ROOT / "src/main/resources/assets/hexhaki/textures/piece/phoenix/marco_full.png"
TAKE = "Marco | soaring wingbeat"
EXTENT = 128.0
C = Matrix(((-1, 0, 0, 0), (0, 0, 1, 0), (0, 1, 0, 0), (0, 0, 0, 1)))
C_INV = C.inverted()
# each part's share of its faces kept (the wings' flame tongues are its look: kept finer)
RATIO = {"03": 0.32, "05": 0.4, "04": 0.45, "01": 0.55, "02": 0.7, "06": 0.45, "07": 0.6}
FLOOR = 24

# the bones written, in order (parents first): (name written, the new file's bone or None for a joint, its parent written, the old
# file's bone it turns as in the take)
BONES = [("root", "Root", None, "root"), ("body", "Torso", "root", "body"), ("neck", "Neck", "body", "neck"),
         ("neck_reach", None, "neck", "neck_reach"), ("head", "Head", "neck_reach", "head"), ("jaw", "Jaw", "head", "head"),
         ("crest", "Crest", "head", "head"), ("tail_root", "Tail.00", "body", "tail_root"), ("tail.1", "Tail.01", "tail_root", "tail.2"),
         ("tail.2", "Tail.02", "tail.1", "tail.2"), ("tail.3", "Tail.03", "tail.2", "tail.2")]
for side in ("L", "R"):
    BONES += [(f"wing_inner.{side}", f"Wing.{side}", "body", f"wing_inner.{side}"),
              (f"wing_elbow.{side}", None, f"wing_inner.{side}", f"wing_elbow.{side}"),
              (f"wing_outer.{side}", f"Wing.Mid.{side}", f"wing_elbow.{side}", f"wing_outer.{side}"),
              (f"wing_hand.{side}", None, f"wing_outer.{side}", f"wing_hand.{side}"),
              (f"wing_tip.{side}", f"Wing.Tip.{side}", f"wing_hand.{side}", f"wing_tip.{side}"),
              (f"leg.{side}", f"Leg.{side}", "body", f"leg.{side}"),
              (f"talon.{side}", f"Talon.{side}", f"leg.{side}", f"leg.{side}")]
# a joint stands at the end of the new bone its parent maps
JOINT_AT = {"neck_reach": "Neck", "wing_elbow.L": "Wing.L", "wing_hand.L": "Wing.Mid.L", "wing_elbow.R": "Wing.R",
            "wing_hand.R": "Wing.Mid.R"}


def open_blend(path):
    data = path.read_bytes()
    if data[:4] == b"\x28\xb5\x2f\xfd":
        import zstandard
        data = zstandard.ZstdDecompressor().stream_reader(io.BytesIO(data)).read()
        path = Path("/tmp/phoenix_full_bake.blend")
        path.write_bytes(data)
    bpy.ops.wm.open_mainfile(filepath=str(path))


def srgb(c):
    c = max(0.0, min(1.0, c))
    return c * 12.92 if c <= 0.0031308 else 1.055 * c ** (1 / 2.4) - 0.055


def quantise(ws):
    merged = {}
    for b, wt in ws:
        merged[b] = merged.get(b, 0.0) + wt
    ws = sorted(merged.items(), key=lambda kv: -kv[1])[:4]
    total = sum(wt for _, wt in ws)
    out = [[b, int(round(255 * wt / total))] for b, wt in ws]
    out[0][1] += 255 - sum(q for _, q in out)
    return tuple((b, q) for b, q in out if q > 0)


def old_take():
    """The old file's take: per frame, each old bone's turn in the world from its rest (game space), and the root's move (game units)."""
    open_blend(OLD)
    rig = next(o for o in bpy.data.objects if o.type == "ARMATURE")
    W = rig.matrix_world
    rig.data.pose_position = "REST"
    bpy.context.view_layer.update()
    rest = {b.name: C @ W @ b.matrix_local @ C_INV for b in rig.data.bones}
    tip = max(b.tail_local.x for b in rig.data.bones)
    rig.data.pose_position = "POSE"
    action = bpy.data.actions[TAKE]
    rig.animation_data.action = action
    scene = bpy.context.scene
    first, last = int(action.frame_range[0]), int(action.frame_range[1])
    frames = []
    for f in range(first, last + 1):
        scene.frame_set(f)
        turns = {}
        for pb in rig.pose.bones:
            g = C @ W @ pb.matrix @ C_INV
            r = rest[pb.name]
            turns[pb.name] = (g.to_quaternion() @ r.to_quaternion().inverted(), g.translation - r.translation)
        frames.append(turns)
    return frames, float(scene.render.fps), tip


def main():
    frames, fps, old_tip = old_take()
    open_blend(NEW)
    rig = next(o for o in bpy.data.objects if o.type == "ARMATURE")
    rig.data.pose_position = "REST"
    bpy.context.view_layer.update()
    W = rig.matrix_world
    new_tip = max(b.tail_local.x for b in rig.data.bones)
    scale = old_tip / new_tip  # the old bird's size, by the wings' span

    def game(m):
        g = C @ W @ m @ C_INV
        g.translation = g.translation * scale
        return g

    bones = rig.data.bones
    names = [b[0] for b in BONES]
    index = {n: i for i, n in enumerate(names)}
    rest_global = []
    for name, src, parent, _ in BONES:
        if src is not None:
            rest_global.append(game(bones[src].matrix_local))
        else:
            at = bones[JOINT_AT[name]]
            m = at.matrix_local.copy()
            m.translation = at.tail_local
            rest_global.append(game(m))
    vertex_bone = {b[1]: index[b[0]] for b in BONES if b[1] is not None}

    # ---- the parts
    meshes = sorted((o for o in bpy.data.objects if o.type == "MESH"), key=lambda o: o.name)
    parts = []
    total = 0
    for o in meshes:
        key = o.name[:2]
        tris = sum(len(p.vertices) - 2 for p in o.data.polygons)
        keep = min(1.0, max(RATIO.get(key, 0.5), FLOOR / max(1, tris)))
        dec = o.modifiers.new("bake_decimate", "DECIMATE")
        dec.decimate_type = "COLLAPSE"
        dec.ratio = keep
        dec.use_collapse_triangulate = True
        depsgraph = bpy.context.evaluated_depsgraph_get()
        ev = o.evaluated_get(depsgraph)
        mesh = ev.to_mesh()
        bm = bmesh.new()
        bm.from_mesh(mesh)
        bmesh.ops.triangulate(bm, faces=bm.faces[:])
        deform = bm.verts.layers.deform.active
        group_bone = {g.index: vertex_bone[g.name] for g in o.vertex_groups if g.name in vertex_bone}
        group_name = {g.index: g.name for g in o.vertex_groups}
        corner_col = bm.loops.layers.float_color.get("Pigment") or bm.loops.layers.color.get("Pigment")
        point_col = bm.verts.layers.float_color.get("Pigment") or bm.verts.layers.color.get("Pigment")
        mats = [s.material.name if s.material else "" for s in o.material_slots]
        to_world = o.matrix_world
        normal_world = to_world.to_3x3().inverted().transposed()
        out = {}

        def part_of(face):
            mat = mats[face.material_index] if face.material_index < len(mats) else ""
            weight = {}
            for v in face.verts:
                if deform is not None:
                    for g, wt in v[deform].items():
                        n = group_name.get(g, "")
                        weight[n] = weight.get(n, 0.0) + wt
            top = max(weight, key=weight.get) if weight else ""
            if key == "01":
                return "Marco | head, neck and breast", 0
            if key == "02":
                if mat.startswith("Face"):
                    return ("Insignia | chest mark", 0) if top in ("Torso", "Neck") else ("Eye | eye line", 0)
                return "Bill | beak", 0
            if key == "03":
                return ("Wing L | flame mantle and wing" if o.name.endswith(".L") else "Wing R | flame mantle and wing"), 2
            if key == "04":
                return "Mane | crest and torso fire", 2
            if key == "05":
                return "Tail | streaming flame ribbons", 2
            if key == "06":
                return ("Leg L | flexed leg and talons" if top.endswith(".L") else "Leg R | flexed leg and talons"), 0
            return "Embers | detachable ember accents", 2

        for f in bm.faces:
            name, kind = part_of(f)
            verts, vmap, quads = out.setdefault(name, ([], {}, []))[0:3] if name in out else out.setdefault(name, ([], {}, []))
            corner = []
            for loop in f.loops:
                v = loop.vert
                p = (C @ (to_world @ v.co)) * scale
                n = (C.to_3x3() @ (normal_world @ v.normal)).normalized()
                if corner_col is not None:
                    c = loop[corner_col]
                elif point_col is not None:
                    c = v[point_col]
                else:
                    c = (1.0, 1.0, 1.0, 1.0)
                col = tuple(int(round(255 * srgb(c[k]))) for k in range(3))
                skin = ((index["body"], 255),)
                if deform is not None and v[deform]:
                    ws = [(group_bone[g], wt) for g, wt in v[deform].items() if g in group_bone and wt > 0.0]
                    if ws:
                        skin = quantise(ws)
                k = (round(p.x, 4), round(p.y, 4), round(p.z, 4), round(n.x, 2), round(n.y, 2), round(n.z, 2), skin, col)
                if k not in vmap:
                    vmap[k] = len(verts)
                    verts.append((p, n, skin, col))
                corner.append(vmap[k])
            quads.append((corner[0], corner[1], corner[2], corner[2]))
            out[name] = (verts, vmap, quads, kind)
        bm.free()
        ev.to_mesh_clear()
        o.modifiers.remove(o.modifiers["bake_decimate"])
        for name, (verts, _, quads, kind) in out.items():
            if len(verts) > 65535:
                raise SystemExit(name + ": too many vertices")
            total += len(quads)
            parts.append((name, kind, verts, quads))

    # ---- the take: each bone turned as its old counterpart, in the world; joints with theirs; children carried by their parents
    take = []
    for turns in frames:
        g = []
        for i, (name, src, parent, old) in enumerate(BONES):
            rest = rest_global[i]
            q, move = turns.get(old, (Quaternion(), Vector()))
            rot = (q @ rest.to_quaternion()).to_matrix().to_4x4()
            if parent is None:
                rot.translation = rest.translation + move * 1.0
            else:
                pi = index[parent]
                local_t = rest_global[pi].inverted() @ rest.translation
                rot.translation = g[pi] @ local_t
            g.append(rot)
        locals_ = []
        for i, (name, src, parent, old) in enumerate(BONES):
            local = g[i] if parent is None else g[index[parent]].inverted() @ g[i]
            t, q, _ = local.decompose()
            locals_.append((t, q))
        take.append(locals_)

    # ---- write (dragon/DragonModel's format, version 2: each vertex its own colour)
    out = io.BytesIO()
    w = out.write
    w(b"SRY1")
    w(struct.pack(">i", 2))
    w(struct.pack(">i", len(BONES)))
    for i, (name, src, parent, old) in enumerate(BONES):
        pi = index[parent] if parent else -1
        local = rest_global[i] if pi < 0 else rest_global[pi].inverted() @ rest_global[i]
        t, q, s = local.decompose()
        nb = name.encode("utf-8")
        w(struct.pack(">H", len(nb)) + nb)
        w(struct.pack(">h", pi))
        w(struct.pack(">3f", t.x, t.y, t.z))
        w(struct.pack(">4f", q.x, q.y, q.z, q.w))
        w(struct.pack(">3f", 1.0, 1.0, 1.0))
        inv = rest_global[i].inverted()
        for r in range(3):
            w(struct.pack(">4f", inv[r][0], inv[r][1], inv[r][2], inv[r][3]))
    w(struct.pack(">i", len(parts)))
    for name, kind, verts, quads in parts:
        nb = name.encode("utf-8")
        w(struct.pack(">H", len(nb)) + nb)
        w(struct.pack(">b", kind))
        w(struct.pack(">ii", len(verts), len(quads)))
        for p, n, skin, col in verts:
            for c in (p.x, p.y, p.z):
                w(struct.pack(">h", int(round(max(-1.0, min(1.0, c / EXTENT)) * 32767))))
            w(struct.pack(">HH", 32767, 32767))  # the atlas's one white middle: each vertex's own colour is its look
            w(struct.pack(">bbb", *(int(round(max(-1.0, min(1.0, c)) * 127)) for c in (n.x, n.y, n.z))))
            bones4 = [b for b, _ in skin] + [0] * (4 - len(skin))
            weights4 = [wt for _, wt in skin] + [0] * (4 - len(skin))
            w(struct.pack(">BBBB", *bones4))
            w(struct.pack(">BBBB", *weights4))
            w(struct.pack(">BBB", *col))
        for q in quads:
            w(struct.pack(">4H", *q))
    w(struct.pack(">i", 1))
    cn = b"soar"
    w(struct.pack(">H", len(cn)) + cn)
    w(struct.pack(">f", fps))
    w(struct.pack(">i", len(take)))
    w(struct.pack(">i", len(BONES) * 2))
    for i in range(len(BONES)):
        w(struct.pack(">hb", i, 0))
        for fr in take:
            q = fr[i][1]
            for c in (q.x, q.y, q.z, q.w):
                w(struct.pack(">h", int(round(max(-1.0, min(1.0, c)) * 32767))))
        w(struct.pack(">hb", i, 1))
        for fr in take:
            t = fr[i][0]
            w(struct.pack(">3f", t.x, t.y, t.z))
    OUT_MODEL.parent.mkdir(parents=True, exist_ok=True)
    OUT_MODEL.write_bytes(gzip.compress(out.getvalue(), 9, mtime=0))
    from PIL import Image
    OUT_TEXTURE.parent.mkdir(parents=True, exist_ok=True)
    buf = io.BytesIO()
    Image.new("RGBA", (16, 16), (255, 255, 255, 255)).save(buf, "PNG")
    OUT_TEXTURE.write_bytes(buf.getvalue())
    print(f"phoenix (full): {len(parts)} parts, {total} faces, {len(BONES)} bones, take {len(take)} frames, scale {scale:.3f}")
    for name, kind, verts, quads in parts:
        print(f"  {name}: {len(verts)} vertices, {len(quads)} faces, kind {kind}")


if __name__ == "__main__":
    main()
