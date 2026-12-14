#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.8.3: the first wardrobe (input/wardrobe/OnePiece_Fitted_Wardrobe.zip, never altered: six pieces, each a Steve and an Alex
Blockbench mesh model) baked for the game, replacing every clothing piece before it; 6.1.0: the Grand Line Wardrobe (48 outfits, below)
baked beside it. Static models: nothing of them moves but with the body part that carries it. Pure Python (numpy, Pillow), so CI
could run it too; its output is committed:

  art/clothes/<piece>.obj, <piece>_slim.obj   each piece's faces, grouped by the body part that carries them, in that part's frame
  art/clothes/clothes.png                     one atlas: the used part of every texture of the pieces, packed (each once)
  src/main/resources/assets/hexhaki/textures/item/armor/<piece>.png   its inventory icon, rendered from the mesh

The files' frame: Blockbench's, the player facing -z, y up from the feet, its right at +x (each model's right_arm group at x 5). The
game's model space (client/armor/ClothesModel): x the player's left, y down from the top of the body, z back, so (x, y, z) -> (-x, 24 - y,
z) (a half turn about z: the faces keep their winding). Each group is carried by the part its top group names (head, body, right_arm,
left_arm, right_leg, left_leg; the coat's tails and drapes are the body's), its faces split as the game bends the part (the body at 6 px
down, the arms 4 px below their pivots, the legs 6: their knees) by where each face's middle is, in its part's frame (model px from the
part's pivot). The Alex models' arms are fitted to the slim arm, whose pivot is half a pixel lower (2.5) than its group says.

Every face is drawn as it was modelled: its four (or three) corners, its texture's own pixels (the atlas keeps them 1:1), lit by its
own flat normal (Blockbench's: the first three corners in its sorted order), never smoothed, decimated or moved.

Usage: python3 tools/wardrobe_bake.py
"""
import json
import math
import os
import zipfile
import base64
import io

import sys

import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
ZIP = os.path.join(ROOT, "input", "wardrobe", "OnePiece_Fitted_Wardrobe.zip")
OUT = os.path.join(ROOT, "art", "clothes")
ICONS = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "textures", "item", "armor")
ATLAS_W = 1024
PAD = 2

# piece -> (the owner's model, which of its top groups (and sub-groups) it takes)
PIECES = {
    "marine_cap": ("marine_outfit", lambda path: path[0] == "head"),
    "marine_shirt": ("marine_outfit", lambda path: path[0] in ("body", "right_arm", "left_arm")),
    "marine_trousers": ("marine_outfit", lambda path: path[-1].endswith("_trousers")),
    "marine_boots": ("marine_outfit", lambda path: path[-1].endswith("_boots")),
    "admiral_coat": ("admiral_coat", lambda path: True),
    "blackbeard_coat": ("blackbeard_coat", lambda path: True),
    "doflamingo_coat": ("doflamingo_feather_coat", lambda path: True),
    "mihawk_coat": ("mihawk_brocade_coat", lambda path: True),
    "straw_hat": ("straw_hat", lambda path: True),
}
FITS = {"steve": "", "alex": "_slim"}
# the game's parts' pivots (model px), as the wearer's model has them (the slim arms' half a pixel lower)
PIVOT = {"head": (0, 0, 0), "body": (0, 0, 0), "right_arm": (-5, 2, 0), "left_arm": (5, 2, 0), "right_leg": (-2, 12, 0),
         "left_leg": (2, 12, 0)}
SLIM_ARM_Y = 2.5
GROUPS = ["head", "body_upper", "body_lower", "right_arm_upper", "right_arm_lower", "left_arm_upper", "left_arm_lower",
          "right_leg_upper", "right_leg_lower", "left_leg_upper", "left_leg_lower"]


# 6.1.0: the Grand Line Wardrobe (input/wardrobe/HexPiece_-_Grand_Line_Wardrobe.bbmodel, never altered): 48 pieces in one
# Blockbench project, each a top group of its own laid out on a grid, under five category groups. Its frame: as the first wardrobe's
# (y up from the feet, the front at -z), each piece's feet at its group's origin; its cubes (some turned, about one axis or several, in
# Blockbench's Z-Y-X order) and its meshes are both read. The pieces' arm and leg groups sit on the other side from the first
# wardrobe's (its right_arm at -x), so each limb group is given to the part it is drawn on (the side its origin lies on), and the piece
# looks in the game as it does in Blockbench. The capes and the fur and feather coats carry a Steve and an Alex fit; the rest one,
# whose sleeves are narrowed to the slim arm for the Alex fit (GL_SLIM). The file's mesh winding is not consistent, so every face's
# normal (the game's light) is found again: a closed mesh's faces turned to point out of it, an open sheet's away from the part it
# hangs on (gl_orient).
GRAND_LINE = os.path.join(ROOT, "input", "wardrobe", "HexPiece_-_Grand_Line_Wardrobe.bbmodel")
GRAND_LINE_SHA256 = "9839cba58ca422c2d50d2e0e8050ca6fd5bafcd1009d96287b64f6ceb5055864"
# the pieces, in the file's order: each one's key is its name made plain (and is its texture's name in the file)
GRAND_LINE_PIECES = [
    "aces_flame_hat", "sabos_goggle_top_hat", "laws_spotted_cap", "choppers_pink_cross_hat", "buggys_captain_hat",
    "rogers_pirate_bicorne", "usopps_sniper_cap", "karasus_crow_mask", "wano_pilgrim_kasa", "sky_island_pilot_cap",
    "twin_cape_keepers_souwester", "water_7_foremans_cap",
    "shanks_black_captain_cape", "dragons_hooded_cloak", "whitebeards_captain_mantle", "wano_night_watch_cloak", "alabasta_dune_cloak",
    "kuja_serpent_cape", "dressrosa_matador_cape", "skypiea_cloud_mantle",
    "crocodiles_fur_collar_overcoat", "kids_crimson_fur_coat", "corazons_black_feather_coat", "pedros_forest_cloak",
    "drum_island_shearling", "zou_snow_scout_mantle", "red_hair_quartermaster_pelt", "elbaf_wolf_pelt_cloak",
    "sabos_revolutionary_tailcoat", "sanjis_black_double_breasted_suit", "luffys_red_vest_sash", "laws_heart_pirate_hoodie",
    "buggys_ringmaster_coat", "brooks_concert_frock_coat", "heart_pirates_deck_coveralls", "galley_la_shipwright_jacket",
    "sabaody_bubble_mechanic_jacket", "revolutionary_courier_bolero", "water_7_dock_boss_waistcoat", "punk_hazard_thermal_parka",
    "zoros_green_wano_robe", "jinbes_wave_kimono", "hancocks_kuja_dress", "robins_archaeologist_field_shirt", "usopps_sniper_overalls",
    "fish_man_island_coral_tunic", "alabasta_oasis_wrap", "elbaf_shieldbearer_tunic",
]
GL_FITS = {"steve": "Steve", "alex": "Alex (slim)"}
GL_PARTS = ("head", "body", "right_arm", "left_arm", "right_leg", "left_leg")
# the slim arm is three pixels across where the classic is four, its inner side where the classic's is: a sleeve made for the classic arm
# narrowed to it about that side (model px across, from the arm's pivot: the right arm's inner side at +1, the left's at -1)
GL_SLIM = 0.75
GL_INNER = {"right_arm": 1.0, "left_arm": -1.0}
# a cube's faces: their corners (top left, top right, bottom right, bottom left as seen from outside) and outward normals, Blockbench's
GL_CUBE = {
    "north": (((1, 1, 0), (0, 1, 0), (0, 0, 0), (1, 0, 0)), (0, 0, -1)),
    "south": (((0, 1, 1), (1, 1, 1), (1, 0, 1), (0, 0, 1)), (0, 0, 1)),
    "west": (((0, 1, 0), (0, 1, 1), (0, 0, 1), (0, 0, 0)), (-1, 0, 0)),
    "east": (((1, 1, 1), (1, 1, 0), (1, 0, 0), (1, 0, 1)), (1, 0, 0)),
    "up": (((0, 1, 0), (1, 1, 0), (1, 1, 1), (0, 1, 1)), (0, 1, 0)),
    "down": (((0, 0, 1), (1, 0, 1), (1, 0, 0), (0, 0, 0)), (0, -1, 0)),
}


def plain(name):
    """A piece's name made a key: no apostrophes or ampersands, lower case, words joined by underscores."""
    out = []
    for ch in name.lower().replace("’", "").replace("'", "").replace("&", " "):
        out.append(ch if ch.isalnum() else " ")
    return "_".join("".join(out).split())


def grand_line():
    """The Grand Line project, parsed (checked against the digest of the file as it was given)."""
    import hashlib
    import bbmodel_unpack
    with open(GRAND_LINE, "rb") as h:
        actual = hashlib.sha256(h.read()).hexdigest()
    if actual != GRAND_LINE_SHA256:
        raise ValueError(f"The Grand Line Wardrobe differs from the one inspected: {actual}")
    return bbmodel_unpack.load(GRAND_LINE)


def gl_rotation(r):
    """Blockbench's element rotation (degrees about x, y, z), as its Z-Y-X Euler order makes it: Rz Ry Rx."""
    ax, ay, az = (math.radians(a) for a in r)
    rx = np.array([[1, 0, 0], [0, math.cos(ax), -math.sin(ax)], [0, math.sin(ax), math.cos(ax)]])
    ry = np.array([[math.cos(ay), 0, math.sin(ay)], [0, 1, 0], [-math.sin(ay), 0, math.cos(ay)]])
    rz = np.array([[math.cos(az), -math.sin(az), 0], [math.sin(az), math.cos(az), 0], [0, 0, 1]])
    return rz @ ry @ rx


def gl_outfits(d):
    """{piece key: (its group, [(element, [its groups from the piece down as (name, origin)])])}."""
    els = {e["uuid"]: e for e in d["elements"]}
    out = {}

    def walk(node, trail, into):
        for c in node.get("children", []):
            if isinstance(c, str):
                into.append((els[c], trail))
            else:
                walk(c, trail + [(c["name"], c.get("origin", [0, 0, 0]))], into)

    for category in d["outliner"]:
        for piece in category["children"]:
            found = []
            walk(piece, [], found)
            out[plain(piece["name"])] = (piece, found)
    return out


def gl_orient(loops, pos, centre):
    """{face index: flipped} for a mesh's faces (each a convex loop of vertex keys): neighbours made to agree across every edge two
    faces share; then each connected set turned so a closed one's faces point out of it, an open one's (a sheet) away from
    {@code centre(point)} (the axis of the part it hangs on)."""
    edges = {}
    for i, loop in enumerate(loops):
        for j in range(len(loop)):
            a, b = loop[j], loop[(j + 1) % len(loop)]
            edges.setdefault((a, b) if a < b else (b, a), []).append((i, a < b))
    flip = [None] * len(loops)
    comps = []
    for start in range(len(loops)):
        if flip[start] is not None:
            continue
        flip[start] = False
        comp = [start]
        stack = [start]
        while stack:
            i = stack.pop()
            loop = loops[i]
            for j in range(len(loop)):
                a, b = loop[j], loop[(j + 1) % len(loop)]
                shared = edges[(a, b) if a < b else (b, a)]
                if len(shared) != 2:
                    continue
                mine = next(dr for k, dr in shared if k == i)
                for k, dr in shared:
                    if k != i and flip[k] is None:
                        flip[k] = (mine ^ flip[i]) == dr
                        comp.append(k)
                        stack.append(k)
        comps.append(comp)
    for comp in comps:
        mine = set(comp)
        closed = all(len(v) == 2 for key, v in edges.items() if v[0][0] in mine)
        score = 0.0
        for i in comp:
            p = [np.array(pos[k]) for k in (loops[i][::-1] if flip[i] else loops[i])]
            n = np.cross(p[1] - p[0], p[2] - p[0])
            if closed:
                for t in range(1, len(p) - 1):
                    score += float(np.dot(p[0], np.cross(p[t], p[t + 1])))
            else:
                m = sum(p) / len(p)
                score += float(np.dot(n, m - centre(m)))
        if score < 0:
            for i in comp:
                flip[i] = not flip[i]
    return flip


def gl_faces(d, piece, fit):
    """As faces(), for one piece of the Grand Line project in one fit ("steve", "alex")."""
    group, found = gl_outfits(d)[piece]
    ox, oy, oz = group.get("origin", [0, 0, 0])
    fits = {c["name"] for c in group["children"] if not isinstance(c, str)} & set(GL_FITS.values())
    slim = fit == "alex"
    out = []
    for e, trail in found:
        names = [n for n, _ in trail]
        if fits:
            if GL_FITS[fit] not in names:
                continue
            derive = False
        else:
            derive = slim
        at = next((i for i, n in enumerate(names) if n in GL_PARTS), None)
        part = names[at] if at is not None else "body"
        if part.endswith(("_arm", "_leg")):
            # the side the limb's group lies on (its origin across, in the game's frame: -x the wearer's right)
            gx = -(trail[at][1][0] - ox)
            part = ("right_" if gx < 0 else "left_") + part.split("_", 1)[1]
        pivot = np.array(PIVOT[part], float)
        if slim and not derive and part in GL_INNER:
            pivot[1] = SLIM_ARM_Y  # an Alex fit's own arms are made on the slim arm, half a pixel lower

        def game(v):
            return np.array([-(v[0] - ox), 24.0 - (v[1] - oy), v[2] - oz])

        def axis_point(m):
            # the part's axis (in the file's frame): the head's middle, else the vertical line through the part's pivot
            if part == "head":
                return np.array([ox, oy + 28.0, oz])
            px = ox - PIVOT[part][0]
            return np.array([px, m[1], oz])

        o = np.array(e.get("origin", [0, 0, 0]), float)
        rot = gl_rotation(e.get("rotation", [0, 0, 0]))
        polys = []  # (file-frame corners, uv corners, texture, file-frame normal)
        if e.get("type", "cube") == "mesh":
            pos = {k: rot @ np.array(v, float) + o for k, v in e["vertices"].items()}
            keys_of = []
            fs = []
            for f in e["faces"].values():
                if f.get("texture") is None or len(f["vertices"]) < 3:
                    continue
                keys_of.append(sorted_corners(list(f["vertices"]), {k: tuple(v) for k, v in pos.items()}))
                fs.append(f)
            flips = gl_orient(keys_of, pos, axis_point)
            for f, keys, flipped in zip(fs, keys_of, flips):
                keys = keys[::-1] if flipped else keys
                p = [pos[k] for k in keys]
                n = np.cross(p[1] - p[0], p[2] - p[0])
                if np.linalg.norm(n) < 1e-9 and len(p) == 4:
                    n = np.cross(p[2] - p[0], p[3] - p[0])
                if np.linalg.norm(n) < 1e-9:
                    continue
                polys.append((p, [tuple(f["uv"][k]) for k in keys], f["texture"], n / np.linalg.norm(n)))
        else:
            lo = np.array(e["from"], float)
            hi = np.array(e["to"], float)
            for side, f in e["faces"].items():
                if f.get("texture") is None:
                    continue
                corners, normal = GL_CUBE[side]
                p = [rot @ (np.where(np.array(c) > 0, hi, lo) - o) + o for c in corners]
                if np.linalg.norm(np.cross(p[1] - p[0], p[3] - p[0])) < 1e-9:
                    continue  # a face of no area (a flat cube's edge)
                u0, v0, u1, v1 = f["uv"]
                uv = [(u0, v0), (u1, v0), (u1, v1), (u0, v1)]
                turn = int(f.get("rotation", 0)) // 90 % 4
                uv = [uv[(i - turn) % 4] for i in range(4)]
                polys.append((p, uv, f["texture"], rot @ np.array(normal, float)))
        for p, uv, tex, n in polys:
            q = [game(v) - pivot for v in p]
            gn = np.array([-n[0], -n[1], n[2]])
            if derive and part in GL_INNER:
                inner = GL_INNER[part]
                q = [np.array([inner + (c[0] - inner) * GL_SLIM, c[1], c[2]]) for c in q]
            mid = sum(q) / len(q)
            if part == "head":
                grp = "head"
            elif part == "body":
                grp = "body_upper" if mid[1] < 6.0 else "body_lower"
            elif part.endswith("_arm"):
                grp = part + ("_upper" if mid[1] < 4.0 else "_lower")
            else:
                grp = part + ("_upper" if mid[1] < 6.0 else "_lower")
            out.append((grp, [(tuple(c), tuple(t)) for c, t in zip(q, uv)], tex, tuple(gn)))
    return out


def models():
    """{(model, fit): the parsed bbmodel}."""
    out = {}
    with zipfile.ZipFile(ZIP) as z:
        for fit in FITS:
            for model in sorted({m for m, _ in PIECES.values()}):
                out[(model, fit)] = json.loads(z.read(f"{fit}/{model}_{fit}.bbmodel"))
    return out


def paths(d):
    """{element uuid: [its groups from the top]}."""
    out = {}

    def walk(node, path):
        for c in node.get("children", []):
            if isinstance(c, str):
                out[c] = path
            else:
                walk(c, path + [c["name"]])

    for top in d["outliner"]:
        if isinstance(top, str):
            out[top] = ["body"]
        else:
            walk(top, [top["name"]])
    return out


def sorted_corners(keys, pos):
    """A quad's corners in Blockbench's order round it: of the three ways round four points, the shortest (the convex outline; the two
    others cross their diagonals)."""
    if len(keys) != 4:
        return keys
    best = None
    for order in ((0, 1, 2, 3), (0, 1, 3, 2), (0, 2, 1, 3)):
        p = [np.array(pos[keys[i]]) for i in order]
        length = sum(np.linalg.norm(p[i] - p[(i + 1) % 4]) for i in range(4))
        if best is None or length < best[0] - 1e-9:
            best = (length, [keys[i] for i in order])
    return best[1]


def faces(d, take, slim):
    """[(group, [(model px in its part's frame, (u px, v px))], texture index, normal)] of the model's faces the piece takes."""
    where = paths(d)
    out = []
    for e in d["elements"]:
        if e.get("type") != "mesh":
            raise ValueError(f"{e['name']}: not a mesh")
        if any(abs(r) > 1e-9 for r in e.get("rotation", [0, 0, 0])):
            raise ValueError(f"{e['name']}: a turned element (not in the owner's files)")
        path = where.get(e["uuid"], ["body"])
        if not take(path):
            continue
        part = path[0]
        o = e.get("origin", [0, 0, 0])
        pos = {k: (-(v[0] + o[0]), 24.0 - (v[1] + o[1]), v[2] + o[2]) for k, v in e["vertices"].items()}
        pivot = list(PIVOT[part])
        if slim and part.endswith("_arm"):
            pivot[1] = SLIM_ARM_Y
        for f in e["faces"].values():
            keys = sorted_corners(list(f["vertices"]), pos)
            if len(keys) < 3:
                continue
            p = [np.array(pos[k]) for k in keys]
            n = np.cross(p[1] - p[0], p[2] - p[0])
            # Blockbench's normal is (b - a) x (c - a) in its own frame; the half turn carries it as it carries the points
            length = np.linalg.norm(n)
            if length < 1e-9:
                if len(p) == 4:
                    n = np.cross(p[2] - p[0], p[3] - p[0])
                    length = np.linalg.norm(n)
                if length < 1e-9:
                    continue
            n = n / length
            mid = sum(p) / len(p) - np.array(pivot)
            if part == "head":
                group = "head"
            elif part == "body":
                group = "body_upper" if mid[1] < 6.0 else "body_lower"
            elif part.endswith("_arm"):
                group = part + ("_upper" if mid[1] < 4.0 else "_lower")
            else:
                group = part + ("_upper" if mid[1] < 6.0 else "_lower")
            corners = [(tuple(p[i] - np.array(pivot)), tuple(f["uv"][keys[i]])) for i in range(len(keys))]
            out.append((group, corners, f.get("texture", 0), tuple(n)))
    return out


def texture_images(d):
    """The model's textures as RGBA arrays, and each one's uv size (the face uvs are in its pixels)."""
    out = []
    for t in d["textures"]:
        raw = base64.b64decode(t["source"].split(",", 1)[1])
        img = Image.open(io.BytesIO(raw)).convert("RGBA")
        uw = t.get("uv_width") or d["resolution"]["width"]
        uh = t.get("uv_height") or d["resolution"]["height"]
        out.append((raw, np.asarray(img), (uw, uh)))
    return out


def merge(boxes):
    """Boxes [x0, y0, x1, y1] merged until none touches another: each result the bounds of those it took in."""
    boxes = [list(b) for b in boxes]
    changed = True
    while changed:
        changed = False
        boxes.sort()
        out = []
        for b in boxes:
            for o in out:
                if b[0] <= o[2] and o[0] <= b[2] and b[1] <= o[3] and o[1] <= b[3]:
                    o[0], o[1], o[2], o[3] = min(o[0], b[0]), min(o[1], b[1]), max(o[2], b[2]), max(o[3], b[3])
                    changed = True
                    break
            else:
                out.append(b)
        boxes = out
    return boxes


class Packer:
    """Shelves of patches in an atlas ATLAS_W wide, as tall as it needs."""

    def __init__(self, width):
        self.w = width
        self.x = 0
        self.y = 0
        self.row = 0

    def place(self, w, h):
        if self.x + w > self.w:
            self.x = 0
            self.y += self.row
            self.row = 0
        at = (self.x, self.y)
        self.x += w
        self.row = max(self.row, h)
        return at

    def height(self):
        return self.y + self.row


def bake():
    ms = models()
    # every texture once (by its bytes), cropped to the texels its faces use
    sheets = {}
    pieces = {}
    gl = grand_line()
    gl_tex = texture_images(gl)
    sources = [(piece, fit, suffix, lambda model=model, take=take, fit=fit: (texture_images(ms[(model, fit)]),
                                                                              faces(ms[(model, fit)], take, fit == "alex")))
               for piece, (model, take) in PIECES.items() for fit, suffix in FITS.items()]
    sources += [(piece, fit, suffix, lambda piece=piece, fit=fit: (gl_tex, gl_faces(gl, piece, fit)))
                for piece in GRAND_LINE_PIECES for fit, suffix in FITS.items()]
    for piece, fit, suffix, read in sources:
        tex, fs = read()
        if not fs:
            raise ValueError(f"{piece} {fit}: no faces")
        out = []
        for group, corners, ti, n in fs:
            raw, img, (uw, uh) = tex[ti]
            sx = img.shape[1] / uw
            sy = img.shape[0] / uh
            key = raw
            sheet = sheets.setdefault(key, {"img": img, "boxes": []})
            uvs = [(u * sx, v * sy) for _, (u, v) in corners]
            sheet["boxes"].append(((min(u for u, _ in uvs), min(v for _, v in uvs)), (max(u for u, _ in uvs), max(v for _, v in uvs))))
            out.append((group, [(c[0], uv) for c, uv in zip(corners, uvs)], key, n))
        pieces[piece + suffix] = out
    # each texture's used texels as islands: every face's texel box (grown by PAD) merged with those it touches, packed apart
    islands = []
    for s in sheets.values():
        h, w = s["img"].shape[:2]
        boxes = []
        for (lo, hi) in s["boxes"]:
            boxes.append([max(0, int(math.floor(lo[0])) - PAD), max(0, int(math.floor(lo[1])) - PAD),
                          min(w, int(math.ceil(hi[0])) + PAD), min(h, int(math.ceil(hi[1])) + PAD)])
        merged = merge(boxes)
        s["islands"] = []
        for box in merged:
            island = {"sheet": s, "box": box}
            islands.append(island)
            s["islands"].append(island)
    packer = Packer(ATLAS_W)
    for island in sorted(islands, key=lambda i: (-(i["box"][3] - i["box"][1]), -(i["box"][2] - i["box"][0]))):
        x0, y0, x1, y1 = island["box"]
        if x1 - x0 > ATLAS_W:
            raise ValueError("a texture island wider than the atlas")
        island["at"] = packer.place(x1 - x0, y1 - y0)
    height = (packer.height() + 15) // 16 * 16
    atlas = np.zeros((height, ATLAS_W, 4), np.uint8)
    for island in islands:
        x0, y0, x1, y1 = island["box"]
        ax, ay = island["at"]
        atlas[ay:ay + (y1 - y0), ax:ax + (x1 - x0)] = island["sheet"]["img"][y0:y1, x0:x1]
    baked = {}
    for name, fs in pieces.items():
        tris = []
        for group, corners, key, n in fs:
            s = sheets[key]
            mu = sum(u for _, (u, _) in corners) / len(corners)
            mv = sum(v for _, (_, v) in corners) / len(corners)
            island = next(i for i in s["islands"] if i["box"][0] <= mu <= i["box"][2] and i["box"][1] <= mv <= i["box"][3])
            x0, y0 = island["box"][:2]
            ax, ay = island["at"]
            tris.append((group, [(p, ((u - x0 + ax) / ATLAS_W, (v - y0 + ay) / height)) for p, (u, v) in corners], n))
        baked[name] = tris
    return baked, atlas


def write(name, tris):
    """The piece's OBJ: its faces group by group (GROUPS' order), each in its part's frame (model px from the part's pivot: x left, y
    down, z back), the texture's v down from the atlas's top flipped as OBJ has it."""
    base = name[:-5] if name.endswith("_slim") else name
    source = ("6.1.0: " + base + " from the Grand Line Wardrobe (input/wardrobe/HexPiece_-_Grand_Line_Wardrobe.bbmodel)"
              if base in GRAND_LINE_PIECES else "4.8.3: the owner's " + name + " (input/wardrobe/OnePiece_Fitted_Wardrobe.zip)")
    lines = [f"# HexPiece {source} baked by tools/wardrobe_bake.py: model px from each part's pivot (x left, y down, z back)"]
    vs, vts, vns = {}, {}, {}
    vlist, tlist, nlist = [], [], []
    body = []

    def index(table, items, key):
        if key not in table:
            table[key] = len(items) + 1
            items.append(key)
        return table[key]

    counts = {}
    for group in GROUPS:
        mine = [t for t in tris if t[0] == group]
        if not mine:
            continue
        body.append(f"g {group}")
        counts[group] = len(mine)
        for _, corners, n in mine:
            nk = tuple(round(c, 4) for c in n)
            ni = index(vns, nlist, nk)
            refs = []
            for p, (u, v) in corners:
                pi = index(vs, vlist, tuple(round(c, 4) for c in p))
                ti = index(vts, tlist, (round(u, 7), round(1.0 - v, 7)))
                refs.append(f"{pi}/{ti}/{ni}")
            body.append("f " + " ".join(refs))
    lines += [f"v {x:.4f} {y:.4f} {z:.4f}" for x, y, z in vlist]
    lines += [f"vt {u:.7f} {v:.7f}" for u, v in tlist]
    lines += [f"vn {x:.4f} {y:.4f} {z:.4f}" for x, y, z in nlist]
    lines += body
    with open(os.path.join(OUT, name + ".obj"), "w", encoding="utf-8") as handle:
        handle.write("\n".join(lines) + "\n")
    print(f"{name}: {len(tris)} faces {counts}")


# --- the icons: each piece rendered from its own mesh, a three-quarter view from the front, flat lit as the game lights it -----------
ICON = 32
SUPER = 8
# 4.8.3: the icons' view: turned this far from the front (degrees), looking down this much, the light's direction (the game's
# inventory light: from the upper left front)
ICON_YAW = 28.0
ICON_PITCH = 18.0
ICON_LIGHT = np.array([-0.45, -0.75, -0.55])
OUTLINE = (24, 20, 26, 255)


def icon(tris, atlas):
    """A 32 px icon of the piece (RGBA), drawn at SUPER times and brought down, with a dark outline."""
    pts = []
    for group, corners, n in tris:
        for p, _ in corners:
            pts.append(place(group, p))
    pts = np.array(pts)
    legs = all(group.endswith(("_leg_upper", "_leg_lower")) for group, _, _ in tris)
    # trousers and boots front on (a pair side by side), the rest turned to show their side
    yaw = math.radians(ICON_YAW * (0.35 if legs else 1.0))
    pitch = math.radians(ICON_PITCH)
    # the view: turned about the up axis (y is down), then tipped
    ry = np.array([[math.cos(yaw), 0, math.sin(yaw)], [0, 1, 0], [-math.sin(yaw), 0, math.cos(yaw)]])
    rx = np.array([[1, 0, 0], [0, math.cos(pitch), -math.sin(pitch)], [0, math.sin(pitch), math.cos(pitch)]])
    view = rx @ ry
    q = pts @ view.T
    # the screen: x right is the model's -x (its right is the viewer's left), y down
    lo = np.array([(-q[:, 0]).min(), q[:, 1].min()])
    hi = np.array([(-q[:, 0]).max(), q[:, 1].max()])
    size = ICON * SUPER
    margin = 1.5 * SUPER
    scale = (size - 2 * margin) / max(hi - lo)
    centre = (lo + hi) / 2
    colour = np.zeros((size, size, 4), float)
    depth = np.full((size, size), 1e9)
    light = ICON_LIGHT / np.linalg.norm(ICON_LIGHT)
    ah, aw = atlas.shape[:2]
    for group, corners, n in tris:
        ps = np.array([place(group, p) for p, _ in corners]) @ view.T
        uv = np.array([uv for _, uv in corners])
        nn = np.array(n) @ view.T
        shade = 0.55 + 0.45 * abs(float(nn @ (light @ view.T)))
        sx = (-ps[:, 0] - centre[0]) * scale + size / 2
        sy = (ps[:, 1] - centre[1]) * scale + size / 2
        for tri in ((0, 1, 2), (0, 2, 3)) if len(corners) == 4 else ((0, 1, 2),):
            raster(colour, depth, sx[list(tri)], sy[list(tri)], ps[list(tri), 2], uv[list(tri)], atlas, shade)
    # brought down: each icon pixel the mean of its block, kept where most of it is covered
    block = colour.reshape(ICON, SUPER, ICON, SUPER, 4)
    alpha = block[..., 3].mean(axis=(1, 3))
    rgb = (block[..., :3] * block[..., 3:4]).sum(axis=(1, 3)) / np.maximum(1e-9, block[..., 3].sum(axis=(1, 3)))[..., None]
    out = np.zeros((ICON, ICON, 4), np.uint8)
    solid = alpha > 0.35
    out[solid, :3] = np.clip(rgb[solid], 0, 255).astype(np.uint8)
    out[solid, 3] = 255
    # the outline: a dark pixel round the shape (the game's own items have one)
    edge = np.zeros_like(solid)
    for dy, dx in ((0, 1), (0, -1), (1, 0), (-1, 0)):
        edge |= np.roll(solid, (dy, dx), axis=(0, 1))
    edge &= ~solid
    out[edge] = OUTLINE
    return Image.fromarray(out, "RGBA")


# the legs in an icon set apart (px each way), so trousers and boots read as a pair
ICON_SPREAD = 0.6


def place(group, p):
    """A point of a group's frame where it is on the standing player (model px); in an icon the legs a little apart."""
    part = group.rsplit("_", 1)[0] if group.endswith(("_upper", "_lower")) else group
    at = np.array(p) + np.array(PIVOT["body" if part.startswith("body") else part])
    if part.endswith("_leg"):
        at[0] += ICON_SPREAD if part.startswith("left") else -ICON_SPREAD
    return at


def raster(colour, depth, xs, ys, zs, uv, atlas, shade):
    ah, aw = atlas.shape[:2]
    x0 = max(0, int(math.floor(xs.min())))
    x1 = min(colour.shape[1] - 1, int(math.ceil(xs.max())))
    y0 = max(0, int(math.floor(ys.min())))
    y1 = min(colour.shape[0] - 1, int(math.ceil(ys.max())))
    if x1 < x0 or y1 < y0:
        return
    area = (xs[1] - xs[0]) * (ys[2] - ys[0]) - (xs[2] - xs[0]) * (ys[1] - ys[0])
    if abs(area) < 1e-9:
        return
    gy, gx = np.mgrid[y0:y1 + 1, x0:x1 + 1]
    px = gx + 0.5
    py = gy + 0.5
    w0 = ((xs[1] - px) * (ys[2] - py) - (xs[2] - px) * (ys[1] - py)) / area
    w1 = ((xs[2] - px) * (ys[0] - py) - (xs[0] - px) * (ys[2] - py)) / area
    w2 = 1.0 - w0 - w1
    inside = (w0 >= -1e-6) & (w1 >= -1e-6) & (w2 >= -1e-6)
    if not inside.any():
        return
    z = w0 * zs[0] + w1 * zs[1] + w2 * zs[2]
    u = w0 * uv[0, 0] + w1 * uv[1, 0] + w2 * uv[2, 0]
    v = w0 * uv[0, 1] + w1 * uv[1, 1] + w2 * uv[2, 1]
    tx = np.clip((u * aw).astype(int), 0, aw - 1)
    ty = np.clip((v * ah).astype(int), 0, ah - 1)
    texel = atlas[ty, tx].astype(float)
    ok = inside & (texel[..., 3] > 25) & (z < depth[gy, gx])
    depth[gy[ok], gx[ok]] = z[ok]
    colour[gy[ok], gx[ok], :3] = texel[ok, :3] * shade
    colour[gy[ok], gx[ok], 3] = 1.0


def main():
    baked, atlas = bake()
    os.makedirs(OUT, exist_ok=True)
    for old in os.listdir(OUT):
        if old.endswith(".obj"):
            os.remove(os.path.join(OUT, old))
    Image.fromarray(atlas, "RGBA").save(os.path.join(OUT, "clothes.png"), optimize=True)
    for name, tris in baked.items():
        write(name, tris)
    os.makedirs(ICONS, exist_ok=True)
    for piece in list(PIECES) + GRAND_LINE_PIECES:
        icon(baked[piece], atlas).save(os.path.join(ICONS, piece + ".png"), optimize=True)
    print(f"atlas {atlas.shape[1]} x {atlas.shape[0]}")


if __name__ == "__main__":
    main()
