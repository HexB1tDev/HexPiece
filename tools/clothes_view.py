#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""3.8.9: renders the owner's clothes on the player as client/armor/ClothesModel draws them. 4.8.3: the owner's wardrobe
(tools/wardrobe_bake.py's art/clothes): each group of faces on its body part (tools/sword_rig.py's chain), the lower body and the legs
out of the body's bend, the forearms and shins bent with their joints; static (nothing of them moves by itself); a slim wearer in the
Alex meshes on three-pixel arms.

Usage: python3 tools/clothes_view.py <out.png> [--slim] [anim.json tick]   (a pose from an animation; else standing)"""
import os
import sys

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import katana_mesh as km  # noqa: E402
import sword_rig as rig  # noqa: E402
import sword_view as sv  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DIR = os.path.join(ROOT, "art", "clothes")
SETS = [["marine_cap", "marine_shirt", "marine_trousers", "marine_boots"], ["admiral_coat"], ["blackbeard_coat"], ["doflamingo_coat"],
        ["mihawk_coat"], ["straw_hat"]]
PART = {"head": "head", "body": "torso", "right_arm": "rightArm", "left_arm": "leftArm", "right_leg": "rightLeg", "left_leg": "leftLeg"}
_LOADED = {}


def load(name):
    if name not in _LOADED:
        with open(os.path.join(DIR, name + ".obj"), encoding="utf-8") as h:
            _LOADED[name] = km.parse(h.read())
    return _LOADED[name]


def group_matrix(pose, group):
    """Model px of a group's frame -> E (blocks), as ClothesModel.rigid places it."""
    part = group.rsplit("_", 1)[0] if group.endswith(("_upper", "_lower")) else group
    lower = group.endswith("_lower")
    name = PART["body" if part.startswith("body") else part]
    if part.endswith("_leg"):
        p = pose.get(name, {})
        m = rig.body_to_entity(pose) @ rig.part_matrix(pose, name, rig.LEG_PIVOT[name])
        if lower:
            m = m @ rig.tr(0, 6, 0) @ rig.rx(rig.rad(p.get("bend", 0.0))) @ rig.tr(0, -6, 0)
        return m
    if group == "body_lower":
        return rig.body_to_entity(pose) @ rig.part_matrix(pose, "torso", (0, 0, 0))
    if part.endswith("_arm"):
        m = rig.layer_to_entity(pose) @ rig.part_matrix(pose, name, rig.ARM_PIVOT[name])
        return m @ rig.forearm_bend(pose, name) if lower else m
    return rig.layer_to_entity(pose) @ rig.part_matrix(pose, "torso" if part.startswith("body") else "head", (0, 0, 0))


def draw_piece(canvas, cam, pose, name, tex):
    verts, quads, groups = load(name)
    v = np.array(verts, float)
    for gname, first, count in groups:
        m = group_matrix(pose, gname)
        for quad in quads[first:first + count]:
            p = np.c_[v[list(quad), :3], np.ones(4)] @ m.T
            s = cam.project(p[:, :3])
            n = v[quad[0], 5:8] @ m[:3, :3].T
            n /= max(1e-9, np.linalg.norm(n))
            shade = 0.55 + 0.45 * abs(float(n @ sv.LIGHT))
            for tri in ((0, 1, 2), (0, 2, 3)):
                if len({quad[k] for k in tri}) == 3:
                    canvas.tri(s[list(tri)], uv=v[[quad[k] for k in tri], 3:5], tex=tex, shade=shade)


def render(out, pose=None, sets=None, slim=False, views=("front", "three", "side", "threeback", "back"), size=(230, 300), scale=135.0):
    pose = pose or {}
    tex = np.asarray(Image.open(os.path.join(DIR, "clothes.png")).convert("RGBA"), float) / 255.0
    sets = sets or SETS
    yaw_of = {"front": 0, "three": 35, "side": 90, "threeback": 145, "back": 180, "left": -90}
    w, h = size
    img = Image.new("RGB", (w * len(views), h * len(sets)), (246, 244, 238))
    for r, group in enumerate(sets):
        for c, view in enumerate(views):
            cam = sv.Camera(yaw_of[view], 10.0, scale, w / 2, h * 0.93)
            cv = sv.Canvas(w, h)
            sv.draw_figure(cv, cam, pose, arm="slim" if slim else "wide")
            for piece in group:
                draw_piece(cv, cam, pose, piece + ("_slim" if slim else ""), tex)
            tile = cv.image()
            ImageDraw.Draw(tile).text((4, 3), f"{'+'.join(p.split('_')[0] for p in group)} {view}{' alex' if slim else ''}", fill=(60, 60, 60))
            img.paste(tile, (c * w, r * h))
    img.save(out)


if __name__ == "__main__":
    args = [a for a in sys.argv[1:] if a != "--slim"]
    pose = None
    if len(args) > 2:
        import anim
        pose = anim.load(args[1]).pose(float(args[2]))
    render(args[0], pose, slim="--slim" in sys.argv)
