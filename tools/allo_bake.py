# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Ryu Ryu no Mi, Model: Allosaurus: HexB1tDev's files packed for the game.

The forms come from HexB1tDev's Allosaurus pack (input/ryu/HexPiece-Allosaurus-v31.zip, kept unaltered): three Blockbench 4.10
Bedrock projects (their keyframes kept as Blockbench shows them: displayed) sharing one embedded 1024 x 1024 texture (Blockbench/Allosaurus-Hybrid, Allosaurus-Beast and
Allosaurus-Transformations: the hybrid, the full beast and the changes between the forms, the latter holding the player stand-in (p_),
the hybrid (h_) and the beast (b_) at once, each clip scaling the bodies in and out at their roots). Out of them come the model files
dragon/DragonModel reads, one atlas and the paths of the moves that travel:

    assets/hexhaki/allo/hybrid.sry     the hybrid and its clips
    assets/hexhaki/allo/beast.sry      the full beast and its clips
    assets/hexhaki/allo/shift.sry      the changes (z_transform, z_revert, n_transform, n_revert, z_beast_revert) and Extinction
                                       Event (m_extinction from the hybrid, m_beast from the beast); the stand-in's parts in the
                                       player's own skin (p_skin_*: SKIN_PARTS, on a 64 x 64 layout) beside the pack's placeholder
    assets/hexhaki/allo/paths.sry      one bone, "path": for b_x_calibur, m_extinction and m_beast, where the body goes and how it turns
                                       (each clip's _travel version less its own: the root's own leaps and dips stay in the clip)
    assets/hexhaki/textures/piece/allo/atlas.png

The pack's _travel clips are not baked as clips: the game moves the body along the path itself (server/AlloMoves), so the model never
runs ahead of the one wearing it. The models are drawn as tools/lucci_bake.py draws the Leopard's (the same bake, one unit a block at
the project's own size, pixels / 16): the hybrid stands 3.9 blocks, the beast 12 (its doubled size built into its rig and the changes').

Usage: python3 tools/allo_bake.py OUT_DIR   (writes the files there, and prints each model's size and clips)
"""
import json
import math
import os
import sys
import zipfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import azure_bake as az  # noqa: E402
import lucci_bake as lb  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PACK = os.path.join(ROOT, "input", "ryu", "HexPiece-Allosaurus-v31.zip")
MODELS = "assets/hexhaki/allo/"
TEXTURES = "assets/hexhaki/textures/piece/allo/"
TRAVEL = "_travel"
# (project, clip, the bone that carries the travel)
PATHS = (("hybrid", "b_x_calibur", "root"), ("shift", "m_extinction", "scene"), ("shift", "m_beast", "scene"))


def pack_files():
    """{"hybrid", "beast", "shift": project}."""
    out = {}
    with zipfile.ZipFile(PACK) as z:
        for key, name in (("hybrid", "Allosaurus-Hybrid"), ("beast", "Allosaurus-Beast"), ("shift", "Allosaurus-Transformations")):
            out[key] = displayed(lb.project(z.read("Blockbench/" + name + ".bbmodel").decode("utf-8")))
    return out


def displayed(project):
    """A project marked as keeping its clips' values as Blockbench shows them. These Blockbench 4.10 projects store every keyframe as
    it is displayed (their own Bedrock exports, assets/hexpiece/animations in the pack, hold each rotation's x and y and each position's
    x turned over: a thigh_r of 24.86 degrees on x in the project is -24.86 in the export), where the Leopard's Blockbench 4 projects
    keep the exported sense; az.clip_signs reads the sense off the format's major version."""
    copy = dict(project)
    copy["meta"] = dict(project.get("meta", {}))
    copy["meta"]["format_version"] = "5.0"
    return copy


def short(animation):
    return animation["name"].split(".")[-1]


# The stand-in's parts in the player's own skin: (bone, the group's name, the box (pixels, the stand-in's own size: a player's), the
# skin's base and second layer (u, v), how far the second layer stands out). The pack's _r limbs stand at -x, on the body's left as
# the game draws the rig (facing its -z), so each limb wears the other side's skin: the body seen as the player's own, its right arm
# in the right arm's skin. The arms twice over, the wide (4 pixels) and the slim (3, narrowed on the outer side) as the skin's model
# is; the game draws the one the player wears.
SKIN_PARTS = (
    ("p_head", "p_skin_head", (-4, 24, -4, 4, 32, 4), (0, 0), (32, 0), 0.5),
    ("p_body", "p_skin_body", (-4, 12, -2, 4, 24, 2), (16, 16), (16, 32), 0.25),
    ("p_arm_r", "p_skin_arm_r_wide", (-8, 12, -2, -4, 24, 2), (32, 48), (48, 48), 0.25),
    ("p_arm_r", "p_skin_arm_r_slim", (-7, 12, -2, -4, 24, 2), (32, 48), (48, 48), 0.25),
    ("p_arm_l", "p_skin_arm_l_wide", (4, 12, -2, 8, 24, 2), (40, 16), (40, 32), 0.25),
    ("p_arm_l", "p_skin_arm_l_slim", (4, 12, -2, 7, 24, 2), (40, 16), (40, 32), 0.25),
    ("p_leg_r", "p_skin_leg_r", (-4, 0, -2, 0, 12, 2), (16, 48), (0, 48), 0.25),
    ("p_leg_l", "p_skin_leg_l", (0, 0, -2, 4, 12, 2), (0, 16), (0, 32), 0.25),
)


def box_uv(u, v, w, h, d):
    """A box's faces on a skin laid out as Blockbench lays a box out from (u, v) (the player skin's own layout): the front (north)
    beside the sides, the top and bottom above."""
    return {
        "north": [u + d, v + d, u + d + w, v + d + h],
        "east": [u, v + d, u + d, v + d + h],
        "south": [u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h],
        "west": [u + d + w, v + d, u + 2 * d + w, v + d + h],
        "up": [u + d + w, v + d, u + d, v],
        "down": [u + d + 2 * w, v, u + d + w, v + d],
    }


def dressed(project):
    """The transformation rig with its stand-in's parts in the player's skin: a 64 x 64 texture of its own (the game binds the player's
    skin in its place), and under each stand-in bone a group of its own (p_skin_*) holding the part's two layers, its box sized as a
    player's. The pack's own stand-in stays (p_body and the rest: a placeholder the game leaves out)."""
    copy = dict(project)
    textures = list(project["textures"])
    skin = len(textures)
    textures.append({"name": "skin", "uv_width": 64, "uv_height": 64, "source": ""})
    copy["textures"] = textures
    elements = list(project["elements"])
    outliner = json.loads(json.dumps(project["outliner"]))
    nodes = {}

    def walk(items):
        for n in items:
            if isinstance(n, dict):
                nodes[n["name"]] = n
                walk(n.get("children", []))

    walk(outliner)
    for bone, name, (x0, y0, z0, x1, y1, z1), base, layer, grow in SKIN_PARTS:
        parent = nodes[bone]
        cubes = []
        for k, (uv, inflate) in enumerate(((base, 0.0), (layer, grow))):
            uid = f"{name}_{k}"
            w, h, d = x1 - x0, y1 - y0, z1 - z0
            faces = {f: {"uv": r, "texture": skin} for f, r in box_uv(uv[0], uv[1], w, h, d).items()}
            elements.append({"name": uid, "uuid": uid, "type": "cube", "from": [x0, y0, z0], "to": [x1, y1, z1], "inflate": inflate,
                             "origin": list(parent.get("origin", [0, 0, 0])), "rotation": [0, 0, 0], "faces": faces})
            cubes.append(uid)
        parent.setdefault("children", []).append({"name": name, "uuid": name, "origin": list(parent.get("origin", [0, 0, 0])),
                                                  "rotation": [0, 0, 0], "children": cubes})
    copy["elements"] = elements
    copy["outliner"] = outliner
    return copy


def settled(project):
    """A project without its _travel clips."""
    copy = dict(project)
    copy["animations"] = [a for a in project.get("animations", []) if not short(a).endswith(TRAVEL)]
    return copy


def rests(bones):
    out = []
    for b in bones:
        o = [v * lb.SCALE for v in b["origin"]]
        if b["parent"] < 0:
            out.append(o)
        else:
            po = [v * lb.SCALE for v in bones[b["parent"]]["origin"]]
            out.append([o[k] - po[k] for k in range(3)])
    return out


def qinv(q):
    return (-q[0], -q[1], -q[2], q[3])


def track(project, clip, bone):
    """(frames, positions, rotations) of where {clip}'s _travel version carries the body beyond the clip itself: the {bone}'s place
    and turn in the travel less those in the clip (blocks, model space), a frame at a time at the bake's rate."""
    bones = lb.rig(project)
    by_uuid = {b["uuid"]: i for i, b in enumerate(bones)}
    rest_t = rests(bones)
    bi = [b["name"] for b in bones].index(bone)
    sx, sy = az.clip_signs(project)
    animations = {short(a): a for a in project["animations"]}
    sampled = []
    for name in (clip, clip + TRAVEL):
        frames, channels = lb.sampled(animations[name], bones, by_uuid, rest_t, sx, sy)
        pos = next((v for b, k, v in channels if b == bi and k == 1), None)
        rot = next((v for b, k, v in channels if b == bi and k == 0), None)
        sampled.append((frames, pos, rot))
    (frames, p0, r0), (frames1, p1, r1) = sampled
    n = min(frames, frames1)
    positions, rotations = [], []
    for i in range(n):
        a = p0[i] if p0 else rest_t[bi]
        b = p1[i] if p1 else rest_t[bi]
        positions.append([b[k] - a[k] for k in range(3)])
        qa = r0[i] if r0 else (0.0, 0.0, 0.0, 1.0)
        qb = r1[i] if r1 else (0.0, 0.0, 0.0, 1.0)
        rotations.append(az.qmul(qb, qinv(qa)))
    return n, positions, rotations


def paths(files):
    """The paths model: one bone, "path", at the origin; a clip per travelling move holding the travel's place and turn."""
    bones = [{"name": "path", "uuid": "path", "parent": -1, "origin": [0.0, 0.0, 0.0], "rotation": [0.0, 0.0, 0.0], "kind": "group",
              "cubes": [], "meshes": []}]
    clips = []
    for key, clip, bone in PATHS:
        frames, positions, rotations = track(files[key], clip, bone)
        clips.append((clip, (frames, [(0, 0, rotations), (0, 1, positions)])))
    return lb.write(bones, [[0.0, 0.0, 0.0]], [(0.0, 0.0, 0.0, 1.0)], [], clips)


def assets():
    """{jar entry: bytes}."""
    files = pack_files()
    hybrid, _ = lb.bake(settled(files["hybrid"]))
    beast, _ = lb.bake(settled(files["beast"]))
    shift, _ = lb.bake(dressed(settled(files["shift"])))
    return {
        MODELS + "hybrid.sry": hybrid,
        MODELS + "beast.sry": beast,
        MODELS + "shift.sry": shift,
        MODELS + "paths.sry": paths(files),
        TEXTURES + "atlas.png": lb.texture(files["hybrid"], 0),
    }


def summary():
    files = pack_files()
    for key in ("hybrid", "beast", "shift"):
        p = files[key]
        lo = [1e9] * 3
        hi = [-1e9] * 3
        for e in p["elements"]:
            if e.get("type", "cube") == "cube":
                for k in range(3):
                    lo[k] = min(lo[k], az.num(e["from"][k]))
                    hi[k] = max(hi[k], az.num(e["to"][k]))
        clips = [(short(a), a.get("length")) for a in settled(p).get("animations", [])]
        print(f"{key}: {len(lb.rig(p))} bones, {(hi[1] - lo[1]) / 16:.2f} tall, {(hi[0] - lo[0]) / 16:.2f} wide, {(hi[2] - lo[2]) / 16:.2f}"
              f" long (blocks); clips {clips}")
    for key, clip, bone in PATHS:
        frames, positions, rotations = track(files[key], clip, bone)
        far = max(math.hypot(p[0], p[2]) for p in positions)
        print(f"path {clip}: {frames} frames, {far:.1f} blocks at most from the start, ends {[round(v, 2) for v in positions[-1]]}")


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
