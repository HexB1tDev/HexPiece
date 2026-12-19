# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Neko Neko no Mi, Model: Leopard: HexB1tDev's files packed for the game.

The forms come from HexB1tDev's Leopard pack (input/neko_v5/HexPiece-Leopard-v71.zip, kept unaltered): three Blockbench 4.10 Bedrock
projects sharing one embedded texture (Blockbench/Leopard-Hybrid, Leopard-Awakened and Leopard-Awakening: the hybrid, the awakened
form and the transformation between them, the latter holding both bodies and the ignition's animated flames). The awakened form's
black flame ribbon is part of its rig: two chains of cube links (ribbon_l_00 to 22, ribbon_r_00 to 22) under RIBBON_FIT_ROOT, moved
by every one of its clips. Heaven's Demise is the cutscene HexB1tDev remade (input/neko_v4/Heavens-Demise-Scene.bbmodel): its clip
played on the awakened rig and the scene's own groups (the foe's track, the strike streaks, the rings of light, the beam). The icon
is the first pack's (input/neko_v2/FULL_NEKO_FILES.zip, Logo/). Out of them come the model files dragon/DragonModel reads, one atlas
and the icon:

    assets/hexhaki/lucci/hybrid.sry     the hybrid, its clips and the clips authored here (AUTHORED)
    assets/hexhaki/lucci/awakened.sry   the awakened form, its ribbon's links as parts named "ribbon:", its clips and AUTHORED
    assets/hexhaki/lucci/awaken.sry     the transformation (its clips "awaken", 2.4 s, and "awaken_full", 4.4 s)
    assets/hexhaki/lucci/demise.sry     Heaven's Demise's scene groups alone (no shapes), its clip as "demise"
    assets/hexhaki/textures/piece/lucci/atlas.png
    assets/hexhaki/textures/item/neko_neko_no_mi.png

The models are drawn as Blockbench draws them (tools/azure_bake.py's math): every cube's corners turned about its pivot, every
group's own rest rotation turning what it holds about its pivot (the cubes are kept in the unturned frame, so each bone binds at its
pivot alone), the clips sampled at FPS frames a second and added to each bone's rest in the sense the pack's own game export proves
for each form (export_signs: the pack's projects store their keys turned over against it), Heaven's Demise's as its Blockbench 5
project stores them. One unit of a file is one block at the project's own size (pixels / 16): the game scales the forms
(lucci/LucciForm.SCALE).

Usage: python3 tools/lucci_bake.py OUT_DIR   (writes the files there, and prints each model's size and clips)
"""
import base64
import gzip
import io
import json
import math
import os
import struct
import sys
import zipfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import azure_bake as az  # noqa: E402
import bbmodel_unpack  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PACK = os.path.join(ROOT, "input", "neko_v2", "FULL_NEKO_FILES.zip")
# 6.6.6: HexB1tDev's Leopard pack: the hybrid, the awakened form with its ribbon, the transformation, and their clips
FORMS = os.path.join(ROOT, "input", "neko_v5", "HexPiece-Leopard-v71.zip")
# HexB1tDev's remade Heaven's Demise, a scene of the awakened rig: the clip, the foe's track and the cutscene's effects as groups
DEMISE_SCENE = os.path.join(ROOT, "input", "neko_v4", "Heavens-Demise-Scene.bbmodel")
SCALE = 1.0 / 16.0
FPS = 40.0
EXTENT = 128.0
CUTOUT = 1
# the awakened form's ribbon: its fitting groups and its links (named ribbon_l_00 to 22 and ribbon_r_00 to 22)
RIBBON_BONES = ("RIBBON_FIT_ROOT", "FIT_L", "FIT_R")
RIBBON_LINKS = ("ribbon_l_", "ribbon_r_")

MODELS = "assets/hexhaki/lucci/"
TEXTURES = "assets/hexhaki/textures/piece/lucci/"
ICON = "assets/hexhaki/textures/item/neko_neko_no_mi.png"

# ------------------------------------------------------------------------------------------------------------------ the pack


def project(text):
    """A Blockbench project from its text (a Blockbench 5 file may be stored compressed)."""
    if text.startswith("<lz>"):
        text = bbmodel_unpack.lzutf8_decompress(bbmodel_unpack.binary_string_decode(text[4:])).decode("utf-8")
    return json.loads(text)


def pack_files():
    """{name: project or bytes}: the three forms' projects, Heaven's Demise's scene and the icon. Each form's clips are read in the
    sense its own game export gives them (export_signs)."""
    out = {}
    with zipfile.ZipFile(FORMS) as z:
        for key, name, export in (("hybrid", "Leopard-Hybrid", "lucci_hybrid"), ("awakened", "Leopard-Awakened", "lucci_awakened"),
                                  ("awaken", "Leopard-Awakening", "lucci_transformation")):
            out[key] = project(z.read("Blockbench/" + name + ".bbmodel").decode("utf-8"))
            exported = json.loads(z.read("assets/hexpiece/animations/" + export + ".animation.json").decode("utf-8"))
            out[key][SIGNS] = export_signs(out[key], exported["animations"], name)
    with zipfile.ZipFile(PACK) as z:
        out["icon"] = z.read(next(n for n in z.namelist() if n.lower().endswith(".png") and "logo" in n.lower()))
    with open(DEMISE_SCENE, encoding="utf-8") as h:
        out["demise"] = project(h.read())
    return out


# Where a project's clips were read in the sense its own game export proves (export_signs): kept in the project, so its copies keep it.
SIGNS = "hexpiece:clip_signs"


def clip_signs(project):
    """How a project's stored clip values are added to its bones: as its game export proves them (export_signs), otherwise as its
    Blockbench version stores them (azure_bake.clip_signs)."""
    return project.get(SIGNS) or az.clip_signs(project)


def export_signs(project, exported, name):
    """The signs that make a project's stored clips move its bones as its game export (the pack's Bedrock .animation.json, played as
    GeckoLib and Blockbench play a Bedrock clip: a rotation's x and y and a position's x turned the other way) moves them: every key of
    every clip compared with the export's key at the same time. The Leopard pack's projects carry a Blockbench 4 version yet store
    their keys turned over against their export (as a Blockbench 5 project stores them): read by their version alone, every move ran
    backwards (6.6.6 to 6.6.9). Fails unless nearly every key agrees one way."""
    uuids = {}

    def walk(nodes):
        for n in nodes:
            if isinstance(n, dict):
                if "name" in n:
                    uuids[n["uuid"]] = n["name"]
                walk(n.get("children", []))

    walk(project.get("outliner", []))
    for g in project.get("groups", []):
        if isinstance(g, dict) and "name" in g:
            uuids[g["uuid"]] = g["name"]
    same = turned = 0
    for animation in project.get("animations", []):
        theirs = exported.get(animation["name"], {}).get("bones", {})
        for uuid, animator in (animation.get("animators") or {}).items():
            bone = theirs.get(uuids.get(uuid) or animator.get("name"), {})
            for key in animator.get("keyframes", []):
                channel = bone.get(key["channel"])
                if key["channel"] not in ("rotation", "position") or not isinstance(channel, dict):
                    continue
                at = next((v for t, v in channel.items() if abs(float(t) - az.num(key["time"])) < 1e-4), None)
                if isinstance(at, dict):
                    at = at.get("post", at.get("pre"))
                if isinstance(at, dict):
                    at = at.get("vector")
                if not isinstance(at, list):
                    continue
                point = key["data_points"][0]
                axes = (0, 1) if key["channel"] == "rotation" else (0,)
                for a in axes:
                    try:
                        ours, export = float(point["xyz"[a]]), float(at[a])
                    except (TypeError, ValueError, KeyError):
                        continue
                    if abs(ours) < 1e-3 and abs(export) < 1e-3:
                        continue
                    if abs(ours - export) < 1e-3:
                        same += 1
                    elif abs(ours + export) < 1e-3:
                        turned += 1
    total = same + turned
    if total < 100 or max(same, turned) < 0.995 * total:
        raise RuntimeError(f"{name}: its clips agree with its game export neither way ({same} keys alike, {turned} turned over)")
    # an export's x and y are turned over when played: a project storing them as exported is read turned over, and the other way
    return (1.0, 1.0) if turned > same else (-1.0, -1.0)


def scene_only(project):
    """The Heaven's Demise scene's own groups (hd_*: the foe's stand-in, the strike streaks, the beam, the charge and shock rings) as a
    rig of their own, shapes left out: the client draws each group's effect where the clip puts it and the server holds the foe on
    hd_target's track."""
    copy = dict(project)
    copy["outliner"] = [n for n in project["outliner"] if isinstance(n, dict) and str(n.get("name", "")).startswith("hd_")]
    return copy


def without(project, clip):
    """A project with one of its clips left out (the clip is taken from a newer project of the same rig)."""
    copy = dict(project)
    copy["animations"] = [a for a in project.get("animations", []) if a["name"].split(".")[-1] != clip]
    return copy


# ------------------------------------------------------------------------------------------------------------------ the rig


def rig(project):
    """The bones, every parent before its children: name, uuid, parent index, pivot (pixels, the unturned frame), rest rotation
    (degrees), the cubes and meshes each holds. A group keeps its pivot in the model's frame; an armature sits at its group's pivot
    and its bones' origins are each relative to the bone (or armature) above."""
    elements = {e["uuid"]: e for e in project["elements"]}
    groups = {g["uuid"]: g for g in project.get("groups", []) if isinstance(g, dict)}
    bones = []

    def walk(nodes, parent, base):
        for node in nodes:
            if not isinstance(node, dict):
                continue
            el = elements.get(node["uuid"])
            kind = el.get("type") if el else "group"
            if kind == "armature":
                name, origin, rotation = "armature", list(base), [0.0, 0.0, 0.0]
            elif kind == "armature_bone":
                name = el["name"]
                origin = [base[k] + az.num(el["origin"][k]) for k in range(3)]
                rotation = [az.num(v) for v in el.get("rotation", [0, 0, 0])]
            else:
                group = dict(groups.get(node["uuid"], {}))
                group.update({k: v for k, v in node.items() if k != "children"})
                name = group["name"]
                origin = [az.num(v) for v in group.get("origin", [0, 0, 0])]
                rotation = [az.num(v) for v in group.get("rotation", [0, 0, 0])]
            index = len(bones)
            cubes = []
            meshes = []
            for c in node.get("children", []):
                if isinstance(c, str) and c in elements:
                    t = elements[c].get("type", "cube")
                    if t == "cube":
                        cubes.append(c)
                    elif t == "mesh":
                        meshes.append(c)
            bones.append({"name": name, "uuid": node["uuid"], "parent": parent, "origin": origin, "rotation": rotation, "kind": kind,
                          "cubes": cubes, "meshes": meshes})
            walk(node.get("children", []), index, origin)

    walk(project.get("outliner", []), -1, [0.0, 0.0, 0.0])
    return bones


def weights(project, bones):
    """{(mesh uuid's first six characters, vertex key): [(bone index, weight)]} from the armature bones' vertex weights."""
    import ast
    out = {}
    by_uuid = {b["uuid"]: i for i, b in enumerate(bones)}
    for e in project["elements"]:
        if e.get("type") != "armature_bone":
            continue
        w = e.get("vertex_weights") or {}
        if isinstance(w, str):
            w = ast.literal_eval(w)
        bi = by_uuid.get(e["uuid"])
        if bi is None:
            continue
        for key, value in w.items():
            mesh, vertex = key.split(":", 1)
            if float(value) > 0.0:
                out.setdefault((mesh, vertex), []).append((bi, float(value)))
    return out


def loop(points):
    """The order of a quad's four corners that runs round it (Blockbench keeps a mesh face's corners in any order)."""
    def side(o, a, b, n):
        u = [a[k] - o[k] for k in range(3)]
        v = [b[k] - o[k] for k in range(3)]
        c = [u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0]]
        return c[0] * n[0] + c[1] * n[1] + c[2] * n[2]

    a, b, c, d = points
    u = [c[k] - a[k] for k in range(3)]
    v = [d[k] - b[k] for k in range(3)]
    n = [u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0]]
    for order in ((0, 1, 2, 3), (0, 2, 1, 3), (0, 1, 3, 2)):
        p = [points[i] for i in order]
        # a loop: its diagonals cross (each one's ends on either side of the other)
        if side(p[0], p[2], p[1], n) * side(p[0], p[2], p[3], n) <= 0 and side(p[1], p[3], p[0], n) * side(p[1], p[3], p[2], n) <= 0:
            return order
    return (0, 1, 2, 3)


def bake(project, clips_extra=None, rename=None, more=(), shapes=True, sway=None):
    """The .sry bytes (gzip) of a project and its textures; {more}: other projects of the same rig whose clips are taken too (bone by
    bone by name, each sampled with its own project's signs), where the project has no clip of that name. {sway}: the project's clip
    whose ribbon motion is laid, looped, over every clip taken from {more} (their own ribbon channels dropped: the ribbon stays)."""
    bones = rig(project)
    by_uuid = {b["uuid"]: i for i, b in enumerate(bones)}
    textures = project["textures"]
    sizes = [(az.num(t.get("uv_width", project["resolution"]["width"])), az.num(t.get("uv_height", project["resolution"]["height"])))
             for t in textures]
    elements = {e["uuid"]: e for e in project["elements"]}
    rest_t, rest_q = [], []
    for b in bones:
        r = b["rotation"]
        rest_q.append(az.euler_zyx(math.radians(r[0]), math.radians(r[1]), math.radians(r[2])))
        o = [v * SCALE for v in b["origin"]]
        if b["parent"] < 0:
            rest_t.append(o)
        else:
            po = [v * SCALE for v in bones[b["parent"]]["origin"]]
            rest_t.append([o[k] - po[k] for k in range(3)])
    skin = weights(project, bones)
    parts = []
    for bi, b in enumerate(bones if shapes else []):
        verts, quads = [], []
        for cid in b["cubes"]:
            e = elements[cid]
            if e.get("visibility") is False or e.get("export") is False:
                continue
            inflate = az.num(e.get("inflate", 0))
            f = [az.num(v) - inflate for v in e["from"]]
            t = [az.num(v) + inflate for v in e["to"]]
            pivot = [az.num(v) for v in e.get("origin", [0, 0, 0])]
            r = [az.num(v) for v in e.get("rotation", [0, 0, 0])]
            cq = az.euler_zyx(math.radians(r[0]), math.radians(r[1]), math.radians(r[2]))
            for name, (corners, normal) in az.faces(f[0], f[1], f[2], t[0], t[1], t[2]).items():
                face = e.get("faces", {}).get(name)
                if not face or face.get("texture") is None or face.get("texture") is False:
                    continue
                tw, th = sizes[int(face["texture"])]
                u1, v1, u2, v2 = [az.num(v) for v in face["uv"]]
                uvs = [(u1, v1), (u2, v1), (u2, v2), (u1, v2)]
                turn = int(az.num(face.get("rotation", 0))) // 90 % 4
                n = az.qrot(cq, normal)
                base = len(verts)
                for k, corner in enumerate(corners):
                    rr = az.qrot(cq, [corner[a] - pivot[a] for a in range(3)])
                    u, v = uvs[(k - turn) % 4]
                    verts.append(([(rr[a] + pivot[a]) * SCALE for a in range(3)], (u / tw, v / th), n, [(bi, 1.0)]))
                quads.append((base, base + 1, base + 2, base + 3))
        if quads:
            # the awakened form's black flame ribbon: its links, named so the game finds them (its fire burns along them)
            ribbon = b["name"].startswith(("ribbon_", "a_ribbon_"))
            parts.append((("ribbon:" if ribbon else "") + b["name"], CUTOUT, verts, quads))
        for mid in b["meshes"]:
            m = elements[mid]
            if m.get("visibility") is False or m.get("export") is False:
                continue
            mo = [az.num(v) for v in m.get("origin", [0, 0, 0])]
            mr = [az.num(v) for v in m.get("rotation", [0, 0, 0])]
            mq = az.euler_zyx(math.radians(mr[0]), math.radians(mr[1]), math.radians(mr[2]))
            at = b["origin"]
            vx = {}
            for key, p in m["vertices"].items():
                rp = az.qrot(mq, [az.num(c) for c in p])
                vx[key] = [at[k] + mo[k] + rp[k] for k in range(3)]
            verts, quads = [], []
            for face in m["faces"].values():
                keys = list(face["vertices"])
                if len(keys) < 3 or face.get("texture") is None:
                    continue
                tw, th = sizes[int(face["texture"])]
                if len(keys) == 4:
                    keys = [keys[i] for i in loop([vx[k] for k in keys])]
                p0, p1, p2 = vx[keys[0]], vx[keys[1]], vx[keys[2]]
                u = [p1[k] - p0[k] for k in range(3)]
                v = [p2[k] - p0[k] for k in range(3)]
                n = [u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0]]
                ln = math.sqrt(sum(c * c for c in n)) or 1.0
                n = [c / ln for c in n]
                base = len(verts)
                for key in keys:
                    uv = face["uv"][key]
                    ws = sorted(skin.get((mid[:6], key), []), key=lambda w: -w[1])[:3]
                    total = sum(w for _, w in ws)
                    if total > 1.0:
                        ws = [(i, w / total) for i, w in ws]
                        total = 1.0
                    if total < 1.0:
                        ws.append((bi, 1.0 - total))  # the rest of it stays with the armature
                    verts.append(([c * SCALE for c in vx[key]], (az.num(uv[0]) / tw, az.num(uv[1]) / th), n, ws))
                quads.append((base, base + 1, base + 2, base + 3 if len(keys) == 4 else base + 2))
            if quads:
                parts.append((m["name"], CUTOUT, verts, quads))

    sx, sy = clip_signs(project)
    clips = []
    for animation in project.get("animations", []):
        name = animation["name"].split(".")[-1]
        if rename:
            name = rename.get(name, name)
        clips.append((name, sampled(animation, bones, by_uuid, rest_t, sx, sy)))
    have = {name for name, _ in clips}
    index = {b["name"]: i for i, b in enumerate(bones)}
    ribbon = {i for i, b in enumerate(bones) if b["name"] in RIBBON_BONES or b["name"].startswith(RIBBON_LINKS)}
    swaying = next((a for a in project.get("animations", []) if a["name"].split(".")[-1] == sway), None) if sway else None
    for other in more:
        osx, osy = clip_signs(other)
        by_name = {b["uuid"]: index[b["name"]] for b in rig(other) if b["name"] in index}
        if swaying is not None:
            by_name = {u: i for u, i in by_name.items() if i not in ribbon}
        for animation in other.get("animations", []):
            name = animation["name"].split(".")[-1]
            if name not in have:
                have.add(name)
                frames, channels = sampled(animation, bones, by_name, rest_t, osx, osy)
                if swaying is not None:
                    own = {u: i for u, i in by_uuid.items() if i in ribbon}
                    channels += sampled(swaying, bones, own, rest_t, sx, sy, frames=frames, loop=True)[1]
                clips.append((name, (frames, channels)))
    under = None
    for name, keyed in (clips_extra or {}).items():
        if name == "skid":
            if under is None:
                idle = next(a for a in project["animations"] if a["name"].split(".")[-1] == "idle")
                under = sampled(idle, bones, by_uuid, rest_t, sx, sy)
            keyed = planted(keyed, bones, rest_t, rest_q, under)
        clips.append((name, authored(keyed, bones, rest_t)))
    return write(bones, rest_t, rest_q, parts, clips), textures


def sampled(animation, bones, by_uuid, rest_t, sx, sy, frames=None, loop=False):
    """(frames, channels) of a clip sampled at FPS; {frames}, {loop}: that many frames, the clip played round and round over them."""
    length = az.num(animation.get("length", 0))
    if frames is None:
        frames = max(2, int(round(length * FPS)) + 1)

    def at(i):
        t = i / FPS
        return t % length if loop and length > 0 else t

    channels = []
    for uuid, animator in (animation.get("animators") or {}).items():
        bi = by_uuid.get(uuid)
        if bi is None:
            continue
        keys = {"rotation": [], "position": [], "scale": []}
        for k in animator.get("keyframes", []):
            if k["channel"] in keys:
                point = k["data_points"][0]
                keys[k["channel"]].append((az.num(k["time"]), [az.num(point.get(a, 0)) for a in "xyz"], k.get("interpolation", "linear")))
        for channel in keys.values():
            channel.sort(key=lambda kf: kf[0])
        r0 = bones[bi]["rotation"]
        if keys["rotation"]:
            values = []
            for i in range(frames):
                a = az.sample(keys["rotation"], at(i))
                values.append(az.euler_zyx(math.radians(r0[0] + sx * a[0]), math.radians(r0[1] + sy * a[1]), math.radians(r0[2] + a[2])))
            channels.append((bi, 0, values))
        if keys["position"]:
            values = []
            for i in range(frames):
                a = az.sample(keys["position"], at(i))
                values.append([rest_t[bi][0] + sx * a[0] * SCALE, rest_t[bi][1] + a[1] * SCALE, rest_t[bi][2] + a[2] * SCALE])
            channels.append((bi, 1, values))
        if keys["scale"]:
            channels.append((bi, 2, [az.sample(keys["scale"], at(i), default=1.0) for i in range(frames)]))
    return frames, channels


def authored(keyed, bones, rest_t, sx=-1.0, sy=-1.0):
    """A clip authored here: {"length": seconds, bone: {"rotation": [(t, [x, y, z])], "position": [...]}}, on every form in one sense, a
    Bedrock clip's as exported (x and y turned over when played), whichever sense the form's own project stores its keys in: degrees
    added to the bone's rest rotation, pixels to its rest place. The torso pitched forward by a positive x, the arms raised forward and
    the elbows bent by a negative x, a thigh forward by a negative x and its shin bent by a positive one, the jaw opened by a positive
    x (each judged on the forms' renders, tools/preview/LucciPreview)."""
    length = keyed["length"]
    frames = max(2, int(round(length * FPS)) + 1)
    names = {b["name"]: i for i, b in enumerate(bones)}
    channels = []
    for bone, chans in keyed.items():
        if bone == "length" or bone not in names:
            continue
        bi = names[bone]
        r0 = bones[bi]["rotation"]
        if "rotation" in chans:
            keys = [(t, v, "linear") for t, v in chans["rotation"]]
            values = []
            for i in range(frames):
                a = smooth_sample(keys, i / FPS)
                values.append(az.euler_zyx(math.radians(r0[0] + sx * a[0]), math.radians(r0[1] + sy * a[1]), math.radians(r0[2] + a[2])))
            channels.append((bi, 0, values))
        if "position" in chans:
            keys = [(t, v, "linear") for t, v in chans["position"]]
            values = []
            for i in range(frames):
                a = smooth_sample(keys, i / FPS)
                values.append([rest_t[bi][0] + sx * a[0] * SCALE, rest_t[bi][1] + a[1] * SCALE, rest_t[bi][2] + a[2] * SCALE])
            channels.append((bi, 1, values))
    return frames, channels


def soles(bones, rest_t, rest_q, layers, frame):
    """The heights of the soles' bones (foot_r, foot_l: model units) with clips laid one over another as the game lays them (each
    (frames, channels); a later one's channels over an earlier one's), {frame} into each (held at its end)."""
    rot = list(rest_q)
    pos = [list(t) for t in rest_t]
    for frames, channels in layers:
        f = min(frame, frames - 1)
        for bi, kind, values in channels:
            if kind == 0:
                rot[bi] = values[f]
            elif kind == 1:
                pos[bi] = values[f]
    wq, wt = [], []
    for i, b in enumerate(bones):
        if b["parent"] < 0:
            wq.append(rot[i])
            wt.append(list(pos[i]))
        else:
            p = b["parent"]
            wq.append(az.qmul(wq[p], rot[i]))
            d = az.qrot(wq[p], pos[i])
            wt.append([wt[p][k] + d[k] for k in range(3)])
    names = {b["name"]: i for i, b in enumerate(bones)}
    return [wt[names[n]][1] for n in ("foot_r", "foot_l")]


def planted(keyed, bones, rest_t, rest_q, under, step=0.05):
    """{keyed}, a clip authored here that moves the legs, with its hips' height solved on the form's own rig so the soles stay where
    they stand at rest (their mean), the idle's frames {under} beneath it as the game plays them: each {step} seconds, the hips lowered
    by how far the feet would rise with the hips at rest height (a lowered hip carries the whole leg down with it)."""
    hips = keyed["hips"]
    flat = dict(keyed)
    flat["hips"] = dict(hips)
    flat["hips"]["position"] = [(t, [v[0], 0.0, v[2]]) for t, v in hips.get("position", [(0.0, [0.0, 0.0, 0.0])])]
    frames, channels = authored(flat, bones, rest_t)
    rest = soles(bones, rest_t, rest_q, [under], 0)
    keys = []
    for i in range(int(round(keyed["length"] / step)) + 1):
        t = i * step
        feet = soles(bones, rest_t, rest_q, [under, (frames, channels)], int(round(t * FPS)))
        rise = (feet[0] - rest[0] + feet[1] - rest[1]) / 2.0
        xz = smooth_sample([(k, v, "linear") for k, v in flat["hips"]["position"]], t)
        keys.append((t, [xz[0], -rise / SCALE, xz[2]]))
    out = dict(keyed)
    out["hips"] = dict(hips)
    out["hips"]["position"] = keys
    return out


def smooth_sample(keys, t):
    """An authored channel eased between its keys (smoothstep), held past its ends."""
    if t <= keys[0][0]:
        return list(keys[0][1])
    for i in range(1, len(keys)):
        if t <= keys[i][0]:
            t0, a, _ = keys[i - 1]
            t1, b, _ = keys[i]
            u = (t - t0) / max(1e-9, t1 - t0)
            u = u * u * (3.0 - 2.0 * u)
            return [a[k] + (b[k] - a[k]) * u for k in range(3)]
    return list(keys[-1][1])


def write(bones, rest_t, rest_q, parts, clips):
    out = io.BytesIO()
    w = out.write
    w(b"SRY1")
    w(struct.pack(">i", 1))
    w(struct.pack(">i", len(bones)))
    if len(bones) > 255:
        raise SystemExit("too many bones for a version 1 model")
    for i, b in enumerate(bones):
        az.utf(w, b["name"])
        w(struct.pack(">h", b["parent"]))
        w(struct.pack(">3f", *rest_t[i]))
        w(struct.pack(">4f", *rest_q[i]))
        w(struct.pack(">3f", 1.0, 1.0, 1.0))
        # bound at its pivot alone: the cubes are kept in the unturned frame
        w(struct.pack(">12f", *az.inverse((0.0, 0.0, 0.0, 1.0), [v * SCALE for v in b["origin"]])))
    w(struct.pack(">i", len(parts)))
    for name, kind, verts, quads in parts:
        az.utf(w, name)
        w(struct.pack(">b", kind))
        w(struct.pack(">i", len(verts)))
        w(struct.pack(">i", len(quads)))
        for p, uv, n, ws in verts:
            for c in p:
                if abs(c) > EXTENT:
                    raise SystemExit(f"{name}: a corner {c:.1f} blocks out")
                w(struct.pack(">h", int(round(c / EXTENT * 32767))))
            w(struct.pack(">HH", az.clamp16(uv[0]), az.clamp16(uv[1])))
            w(struct.pack(">3b", *[max(-127, min(127, int(round(c * 127)))) for c in n]))
            ids = [i for i, _ in ws][:4] + [0] * (4 - min(4, len(ws)))
            bytes_ = [int(round(wt * 255)) for _, wt in ws][:4]
            if bytes_:
                bytes_[0] += 255 - sum(bytes_)  # the weights add up to the whole
            bytes_ += [0] * (4 - len(bytes_))
            w(struct.pack(">4B", *ids))
            w(struct.pack(">4B", *bytes_))
        for q in quads:
            w(struct.pack(">4H", *q))
    w(struct.pack(">i", len(clips)))
    for name, (frames, channels) in clips:
        az.utf(w, name)
        w(struct.pack(">f", FPS))
        w(struct.pack(">i", frames))
        w(struct.pack(">i", len(channels)))
        for bi, kind, values in channels:
            w(struct.pack(">h", bi))
            w(struct.pack(">b", kind))
            for v in values:
                if kind == 0:
                    w(struct.pack(">4h", *[int(round(max(-1.0, min(1.0, c)) * 32767)) for c in v]))
                else:
                    w(struct.pack(">3f", *v))
    return gzip.compress(out.getvalue(), mtime=0)


def texture(project, index):
    return base64.b64decode(project["textures"][index]["source"].split(",", 1)[1])


# ------------------------------------------------------------------------------------------------------------------ the new clips
# The clips the move list marks as new, keyed here on the forms' own rigs in authored()'s sense (a negative x swings a hanging arm
# forward and up; positions in pixels). The legs are keyed only where the move needs them.

def skid():
    """A skid on a miss: leant back, the front leg braced out ahead, the back knee bent, the arms thrown out for balance; the hips'
    height is solved on each form's own rig as it is baked (planted) so both soles stay on the ground."""
    return {
        "length": 0.6,
        "hips": {"rotation": [(0.0, [-4, 0, 0]), (0.2, [-8, 0, 0]), (0.4, [-6, 0, 0]), (0.6, [0, 0, 0])],
                 "position": [(0.0, [0, 0, 0]), (0.2, [0, 0, 1]), (0.4, [0, 0, 0]), (0.6, [0, 0, 0])]},
        "torso": {"rotation": [(0.0, [-4, 0, 0]), (0.2, [-10, 0, 0]), (0.6, [0, 0, 0])]},
        "arm_r": {"rotation": [(0.0, [10, 0, 30]), (0.2, [0, 0, 44]), (0.6, [0, 0, 0])]},
        "arm_l": {"rotation": [(0.0, [10, 0, -30]), (0.2, [0, 0, -44]), (0.6, [0, 0, 0])]},
        "thigh_r": {"rotation": [(0.0, [-28, 0, 0]), (0.2, [-41.8, 0, 0]), (0.4, [-33, 0, 0]), (0.6, [0, 0, 0])]},
        "shin_r": {"rotation": [(0.0, [26, 0, 0]), (0.2, [33.4, 0, 0]), (0.4, [28, 0, 0]), (0.6, [0, 0, 0])]},
        "thigh_l": {"rotation": [(0.0, [12, 0, 0]), (0.2, [20.5, 0, 0]), (0.4, [15, 0, 0]), (0.6, [0, 0, 0])]},
        "shin_l": {"rotation": [(0.0, [30, 0, 0]), (0.2, [41.4, 0, 0]), (0.4, [33, 0, 0]), (0.6, [0, 0, 0])]},
    }


def _hybrid_clips():
    return {
        # Predatory Pounce's contact and release: the forepaws thrown up high and forward over the one caught, then slammed down onto it,
        # the body pitched low over it, the jaw open, and let go
        "pounce_grab_slam": {
            "length": 0.75,
            "hips": {"rotation": [(0.0, [10, 0, 0]), (0.12, [18, 0, 0]), (0.3, [34, 0, 0]), (0.55, [28, 0, 0]), (0.75, [0, 0, 0])],
                     "position": [(0.0, [0, -2, -2]), (0.12, [0, -3, -4]), (0.3, [0, -9, -8]), (0.55, [0, -8, -7]), (0.75, [0, 0, 0])]},
            "torso": {"rotation": [(0.0, [10, 0, 0]), (0.12, [14, 0, 0]), (0.3, [28, 0, 0]), (0.55, [20, 0, 0]), (0.75, [0, 0, 0])]},
            "neck": {"rotation": [(0.0, [-6, 0, 0]), (0.3, [-20, 0, 0]), (0.75, [0, 0, 0])]},
            "head": {"rotation": [(0.0, [-8, 0, 0]), (0.3, [-14, 0, 0]), (0.55, [-6, 0, 0]), (0.75, [0, 0, 0])]},
            "jaw": {"rotation": [(0.0, [0, 0, 0]), (0.12, [22, 0, 0]), (0.3, [6, 0, 0]), (0.75, [0, 0, 0])]},
            "arm_r": {"rotation": [(0.0, [-80, 0, 8]), (0.12, [-135, 0, 12]), (0.3, [-70, 0, 6]), (0.55, [-60, 0, 6]), (0.75, [0, 0, 0])]},
            "elbow_r": {"rotation": [(0.0, [-20, 0, 0]), (0.12, [-10, 0, 0]), (0.3, [-35, 0, 0]), (0.55, [-25, 0, 0]), (0.75, [0, 0, 0])]},
            "arm_l": {"rotation": [(0.0, [-80, 0, -8]), (0.12, [-135, 0, -12]), (0.3, [-70, 0, -6]), (0.55, [-60, 0, -6]), (0.75, [0, 0, 0])]},
            "elbow_l": {"rotation": [(0.0, [-20, 0, 0]), (0.12, [-10, 0, 0]), (0.3, [-35, 0, 0]), (0.55, [-25, 0, 0]), (0.75, [0, 0, 0])]},
            "thigh_r": {"rotation": [(0.0, [-30, 0, 0]), (0.3, [-55, 0, 4]), (0.55, [-50, 0, 4]), (0.75, [0, 0, 0])]},
            "shin_r": {"rotation": [(0.0, [30, 0, 0]), (0.3, [70, 0, 0]), (0.55, [62, 0, 0]), (0.75, [0, 0, 0])]},
            "thigh_l": {"rotation": [(0.0, [10, 0, 0]), (0.3, [-20, 0, -4]), (0.55, [-18, 0, -4]), (0.75, [0, 0, 0])]},
            "shin_l": {"rotation": [(0.0, [20, 0, 0]), (0.3, [55, 0, 0]), (0.55, [48, 0, 0]), (0.75, [0, 0, 0])]},
            "tail_0": {"rotation": [(0.0, [10, 0, 0]), (0.3, [28, 0, 0]), (0.75, [0, 0, 0])]},
            "tail_1": {"rotation": [(0.0, [6, 0, 0]), (0.3, [16, 6, 0]), (0.75, [0, 0, 0])]},
        },
        "skid": skid(),
    }


def _awakened_clips():
    clips = _hybrid_clips()
    clips.pop("pounce_grab_slam")
    clips["skid"] = skid()  # its own rig's longer legs: the hips solved lower for the same braced stance
    # Apex Hunt's catch: seized in both hands, the body wound a quarter turn to the side, then the arms flung forward and the body
    # twisted through to throw it on ahead
    clips["hunt_grab_throw"] = {
        "length": 0.9,
        "hips": {"rotation": [(0.0, [12, 0, 0]), (0.15, [14, 10, 0]), (0.45, [8, -40, 0]), (0.62, [18, 25, 0]), (0.9, [0, 0, 0])],
                 "position": [(0.0, [0, -4, -3]), (0.15, [0, -5, -2]), (0.45, [0, -3, 0]), (0.62, [0, -2, -4]), (0.9, [0, 0, 0])]},
        "torso": {"rotation": [(0.0, [10, 0, 0]), (0.15, [12, 10, 0]), (0.45, [4, -30, 0]), (0.62, [20, 30, 0]), (0.9, [0, 0, 0])]},
        "head": {"rotation": [(0.0, [-8, 0, 0]), (0.45, [-4, 20, 0]), (0.62, [-6, -20, 0]), (0.9, [0, 0, 0])]},
        "jaw": {"rotation": [(0.0, [0, 0, 0]), (0.1, [16, 0, 0]), (0.62, [20, 0, 0]), (0.9, [0, 0, 0])]},
        "arm_r": {"rotation": [(0.0, [-80, 0, 10]), (0.15, [-70, 0, 4]), (0.45, [-50, 20, 30]), (0.62, [-105, -10, 10]), (0.9, [0, 0, 0])]},
        "elbow_r": {"rotation": [(0.0, [-10, 0, 0]), (0.15, [-40, 0, 0]), (0.45, [-50, 0, 0]), (0.62, [-4, 0, 0]), (0.9, [0, 0, 0])]},
        "arm_l": {"rotation": [(0.0, [-80, 0, -10]), (0.15, [-70, 0, -4]), (0.45, [-70, 30, -10]), (0.62, [-100, 10, -10]), (0.9, [0, 0, 0])]},
        "elbow_l": {"rotation": [(0.0, [-10, 0, 0]), (0.15, [-40, 0, 0]), (0.45, [-46, 0, 0]), (0.62, [-6, 0, 0]), (0.9, [0, 0, 0])]},
        "thigh_r": {"rotation": [(0.0, [-20, 0, 0]), (0.45, [-10, 0, 6]), (0.62, [14, 0, 0]), (0.9, [0, 0, 0])]},
        "shin_r": {"rotation": [(0.0, [24, 0, 0]), (0.45, [20, 0, 0]), (0.62, [8, 0, 0]), (0.9, [0, 0, 0])]},
        "thigh_l": {"rotation": [(0.0, [10, 0, 0]), (0.45, [4, 0, -6]), (0.62, [-30, 0, 0]), (0.9, [0, 0, 0])]},
        "shin_l": {"rotation": [(0.0, [16, 0, 0]), (0.45, [20, 0, 0]), (0.62, [34, 0, 0]), (0.9, [0, 0, 0])]},
        "tail_0": {"rotation": [(0.0, [8, 0, 0]), (0.45, [8, 30, 0]), (0.62, [10, -30, 0]), (0.9, [0, 0, 0])]},
    }
    # Afterimage Reversal's slip: a low step out to the side, the guard up, the body turned square to the one it slipped
    clips["sidestep"] = {
        "length": 0.35,
        "hips": {"rotation": [(0.0, [0, 0, 0]), (0.12, [6, 20, -10]), (0.24, [4, 30, -4]), (0.35, [0, 0, 0])],
                 "position": [(0.0, [0, 0, 0]), (0.12, [-7, -5, 0]), (0.24, [-4, -3, 0]), (0.35, [0, 0, 0])]},
        "torso": {"rotation": [(0.0, [0, 0, 0]), (0.12, [8, 0, 12]), (0.24, [4, -10, 4]), (0.35, [0, 0, 0])]},
        "arm_r": {"rotation": [(0.0, [0, 0, 0]), (0.12, [-40, 0, 30]), (0.24, [-50, 0, 10]), (0.35, [0, 0, 0])]},
        "elbow_r": {"rotation": [(0.0, [0, 0, 0]), (0.12, [-60, 0, 0]), (0.24, [-50, 0, 0]), (0.35, [0, 0, 0])]},
        "arm_l": {"rotation": [(0.0, [0, 0, 0]), (0.12, [-20, 0, -40]), (0.24, [-30, 0, -20]), (0.35, [0, 0, 0])]},
        "elbow_l": {"rotation": [(0.0, [0, 0, 0]), (0.12, [-50, 0, 0]), (0.24, [-40, 0, 0]), (0.35, [0, 0, 0])]},
        "thigh_r": {"rotation": [(0.0, [0, 0, 0]), (0.12, [-10, 0, 24]), (0.24, [-6, 0, 10]), (0.35, [0, 0, 0])]},
        "shin_r": {"rotation": [(0.0, [0, 0, 0]), (0.12, [24, 0, 0]), (0.35, [0, 0, 0])]},
        "thigh_l": {"rotation": [(0.0, [0, 0, 0]), (0.12, [-20, 0, 6]), (0.24, [-10, 0, 0]), (0.35, [0, 0, 0])]},
        "shin_l": {"rotation": [(0.0, [0, 0, 0]), (0.12, [36, 0, 0]), (0.35, [0, 0, 0])]},
    }
    return clips


def assets():
    """{jar entry: bytes}."""
    files = pack_files()
    hybrid, _ = bake(files["hybrid"], _hybrid_clips())
    # Heaven's Demise: the remade cutscene's clip (the scene's), on the rig of the awakened form, in place of the pack's own; the ribbon
    # it hid stays, swaying as at rest
    awakened, _ = bake(without(files["awakened"], "b_heavens_demise"), _awakened_clips(), more=[files["demise"]], sway="idle")
    demise, _ = bake(scene_only(files["demise"]), rename={"b_heavens_demise": "demise"}, shapes=False)
    awaken, _ = bake(files["awaken"])
    return {
        MODELS + "hybrid.sry": hybrid,
        MODELS + "awakened.sry": awakened,
        MODELS + "awaken.sry": awaken,
        MODELS + "demise.sry": demise,
        TEXTURES + "atlas.png": texture(files["hybrid"], 0),
        ICON: files["icon"],
    }


def summary():
    files = pack_files()
    for key in ("hybrid", "awakened", "awaken"):
        p = files[key]
        lo = [1e9] * 3
        hi = [-1e9] * 3
        for e in p["elements"]:
            if e.get("type", "cube") == "cube":
                for k in range(3):
                    lo[k] = min(lo[k], az.num(e["from"][k]))
                    hi[k] = max(hi[k], az.num(e["to"][k]))
        clips = [(a["name"].split(".")[-1], a.get("length")) for a in p.get("animations", [])]
        print(f"{key}: {len(rig(p))} bones, {(hi[1] - lo[1]) / 16:.2f} tall, {(hi[0] - lo[0]) / 16:.2f} wide, {(hi[2] - lo[2]) / 16:.2f}"
              f" deep (blocks at 1/16); clips {clips}")


def main():
    if len(sys.argv) < 2:
        raise SystemExit(__doc__)
    out = sys.argv[1]
    for name, data in assets().items():
        path = os.path.join(out, name)
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "wb") as h:
            h.write(data)
        print(name, len(data))
    summary()


if __name__ == "__main__":
    main()
