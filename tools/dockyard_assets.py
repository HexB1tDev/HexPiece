#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.1.5 (the owner: "I want a lot of the things in the ships to be usable ... The crafting table ... should also be usable as a
crafting bench. We also need the item to be like furnaces to be placeable and craftable as well"; their cabin collection,
input/fleet/addon/HexPiece_Cabin_Collection.zip, with its brief Shipyard_Addon_Prompt.md): the collection's furniture for the jar.

- its models (assets/hexpiece/geo/dockyard, the stoves' lit ones too) and texture (textures/dockyard.png), as they are;
- its catalogue (data/hexpiece/dockyard/items.json) with what the game reads off each model: a bed's bedding top at its middle
  ("sleep_y") and a seat's seat height ("seat_y"), its floor-centre pivot kept;
- each ship's rooms (data/hexpiece/dockyard/rooms/<ship>.json), a socket turned round where its piece would face a wall (the
  flagships' aft-stores stoves: the collection's models face north, -z, and turn by +yaw, as every other socket shows);
- an item for each piece (hexhaki:<id>): its name, its model (assets/hexhaki/models/item/<id>.json) and icon drawn from its own
  model (tools/furniture_icons.py), and a crafting recipe (data/hexhaki/recipes/furniture/<id>.json).
"""
import io
import json
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import deck_lantern  # noqa: E402
import decor_parts  # noqa: E402
import furniture_icons  # noqa: E402
import middle_deck  # noqa: E402
import stores_crates  # noqa: E402
from PIL import Image  # noqa: E402

PLANKS = {"tag": "minecraft:planks"}
LOGS = {"tag": "minecraft:logs"}
WOOL = {"tag": "minecraft:wool"}


RUGS = ("captains_runner", "seafoam_rug", "round_compass_mat")


def item(name):
    return {"item": "minecraft:" + name}


# each piece's recipe: its rows and what each letter is (P planks, L logs, W wool; the rest by name), one piece made
RECIPES = {
    "captains_single_bed": (["WWW", "PPP", "G G"], {"W": WOOL, "P": PLANKS, "G": item("gold_nugget")}),
    "gilded_library": (["PGP", "BBB", "PBP"], {"P": PLANKS, "B": item("book"), "G": item("gold_ingot")}),
    "chartroom_bookcase": (["PPP", "BRB", "PPP"], {"P": PLANKS, "B": item("book"), "R": item("paper")}),
    "low_oak_bookcase": (["PPP", "BBB"], {"P": PLANKS, "B": item("book")}),
    "tile_galley_range": ([" C ", "TST", "TTT"], {"C": item("brick"), "T": item("terracotta"), "S": item("smoker")}),
    "cast_iron_stove": ([" I ", "IFI", "III"], {"I": item("iron_ingot"), "F": item("furnace")}),
    "brass_foundry": ([" C ", "CBC", "CCC"], {"C": item("copper_ingot"), "B": item("blast_furnace")}),
    "brick_bread_oven": (["BBB", "BFB", "BBB"], {"B": item("brick"), "F": item("furnace")}),
    "cedar_sea_chest": (["PIP", "PCP"], {"P": PLANKS, "C": item("chest"), "I": item("iron_nugget")}),
    "naval_lockbox": (["III", "ICI", "III"], {"I": item("iron_ingot"), "C": item("chest")}),
    "provision_trunk": (["PSP", "PCP"], {"P": PLANKS, "C": item("chest"), "S": item("string")}),
    "shipwright_toolbox": (["I I", "PCP"], {"P": PLANKS, "C": item("chest"), "I": item("iron_ingot")}),
    "mapmakers_desk": (["RRR", "PTP", "P P"], {"R": item("paper"), "P": PLANKS, "T": item("cartography_table")}),
    "joiners_bench": (["III", "PTP", "P P"], {"I": item("iron_nugget"), "P": PLANKS, "T": item("crafting_table")}),
    "navigation_table": (["MCM", "PPP", "P P"], {"M": item("paper"), "C": item("compass"), "P": PLANKS}),
    "writing_desk": (["FKR", "PPP", "P P"], {"F": item("feather"), "K": item("ink_sac"), "R": item("paper"), "P": PLANKS}),
    "apothecary_table": (["GBG", "PPP", "P P"], {"G": item("glass_bottle"), "B": item("brewing_stand"), "P": PLANKS}),
    "reading_chair": (["P  ", "PWP", "S S"], {"P": PLANKS, "W": WOOL, "S": item("stick")}),
    "captains_armchair": (["PG ", "PWP", "S S"], {"P": PLANKS, "W": WOOL, "S": item("stick"), "G": item("gold_nugget")}),
    "mess_stool": (["PPP", "S S"], {"P": PLANKS, "S": item("stick")}),
    "galley_bench": (["PPP", "PPP", "S S"], {"P": PLANKS, "S": item("stick")}),
    "captains_runner": (["WGW", "WWW"], {"W": WOOL, "G": item("gold_nugget")}),
    "seafoam_rug": (["WCW", "WWW"], {"W": WOOL, "C": item("cyan_dye")}),
    "round_compass_mat": (["WWW", "WCW", "WWW"], {"W": WOOL, "C": item("compass")}),
    "oil_lantern": (["I", "L", "K"], {"I": item("iron_nugget"), "L": item("lantern"), "K": item("ink_sac")}),
    "three_candle_stand": (["CCC", " G "], {"C": item("candle"), "G": item("gold_ingot")}),
    "storm_lamp": (["G", "L", "I"], {"G": item("glass_pane"), "L": item("lantern"), "I": item("iron_ingot")}),
    "reading_lamp": (["C", "L", "P"], {"C": item("copper_ingot"), "L": item("lantern"), "P": PLANKS}),
    "potted_fern": (["F", "P"], {"F": item("fern"), "P": item("flower_pot")}),
    "galley_herbs": (["S", "P"], {"S": item("wheat_seeds"), "P": item("flower_pot")}),
    "flower_vase": (["F", "P"], {"F": item("poppy"), "P": item("flower_pot")}),
    "bonsai_pine": (["S", "P"], {"S": item("spruce_sapling"), "P": item("flower_pot")}),
    "spyglass_cradle": (["G", "P"], {"G": item("spyglass"), "P": PLANKS}),
    "sandglass": (["PGP", " S ", "PGP"], {"P": PLANKS, "G": item("glass"), "S": item("sand")}),
    "bound_journals": (["BBB", " L "], {"B": item("book"), "L": item("leather")}),
    "ink_and_quill": (["F", "K", "B"], {"F": item("feather"), "K": item("ink_sac"), "B": item("glass_bottle")}),
    "tea_service": (["BBB", "PPP"], {"B": item("glass_bottle"), "P": item("flower_pot")}),
    "bread_and_board": (["B", "P"], {"B": item("bread"), "P": PLANKS}),
    "hanging_pan_rack": (["SSS", "I I"], {"S": item("stick"), "I": item("iron_ingot")}),
    "spice_drawers": (["PPP", "PCP"], {"P": PLANKS, "C": item("cocoa_beans")}),
    "washstand": (["P", "C", "P"], {"P": PLANKS, "C": item("cauldron")}),
    "coat_stand": (["S", "S", "P"], {"S": item("stick"), "P": PLANKS}),
    "folded_linen": (["WW", "WW"], {"W": item("white_wool")}),
    "framed_sea_chart": (["M", "F"], {"M": item("map"), "F": item("item_frame")}),
    "embroidered_crest": (["GWG", "WWW", " S "], {"G": item("gold_nugget"), "W": WOOL, "S": item("stick")}),
    "ships_clock": (["P", "C", "P"], {"P": PLANKS, "C": item("clock")}),
    "music_box": (["PGP", "PNP"], {"P": PLANKS, "G": item("gold_ingot"), "N": item("note_block")}),
    "compass_rose": (["PCP"], {"P": item("paper"), "C": item("compass")}),
    "sextant": ([" G ", "GIG", " B "], {"G": item("gold_ingot"), "I": item("glass_pane"), "B": item("copper_ingot")}),
    "mooring_bitts": (["L L", "III"], {"L": LOGS, "I": item("iron_ingot")}),
    "life_ring": (["RWR", "W W", "RWR"], {"R": item("red_wool"), "W": item("white_wool")}),
    "flemished_rope": (["SSS", "S S", "SSS"], {"S": item("string")}),
    "tackle_block": (["S", "P", "I"], {"S": item("string"), "P": PLANKS, "I": item("iron_nugget")}),
    "log_sawhorse": (["LLL", "S S"], {"L": LOGS, "S": item("stick")}),
    "iron_anvil": (["A", "P"], {"A": item("anvil"), "P": PLANKS}),
    "grinding_wheel": (["G", "P"], {"G": item("grindstone"), "P": PLANKS}),
    "loom": (["L", "P"], {"L": item("loom"), "P": PLANKS}),
    "chart_tubes": (["RRR", "LLL"], {"R": item("paper"), "L": item("leather")}),
    "sewing_basket": (["SWS", "PPP"], {"S": item("string"), "W": WOOL, "P": PLANKS}),
    "framed_mirror": (["G", "F"], {"G": item("glass_pane"), "F": item("item_frame")}),
    "sea_charts_rack": (["RRR", "PPP"], {"R": item("paper"), "P": PLANKS}),
    "salon_side_table": (["PPP", " S ", " P "], {"P": PLANKS, "S": item("stick")}),
    # 5.2.5: her deck lantern (tools/deck_lantern.py: the flagships' rail lantern): a lantern on a post of iron bars
    "deck_lantern": (["L", "B", "B"], {"L": item("lantern"), "B": item("iron_bars")}),
    # 5.1.9: the stores crates (tools/stores_crates.py): the first from a chest, each next one from the one under it
    "stores_crate": (["SPS", "PCP", "SPS"], {"S": item("stick"), "P": PLANKS, "C": item("chest")}),
    "iron_banded_crate": (["III", "ICI", "III"], {"I": item("iron_ingot"), "C": {"item": "hexhaki:stores_crate"}}),
    "brass_bound_crate": (["GKG", "KCK", "GKG"], {"G": item("gold_ingot"), "K": item("copper_ingot"),
                                                 "C": {"item": "hexhaki:iron_banded_crate"}}),
    "strongroom_chest": (["DOD", "OCO", "DOD"], {"D": item("diamond"), "O": item("obsidian"),
                                                "C": {"item": "hexhaki:brass_bound_crate"}}),
}

# names that are not just the id's words
NAMES = {
    "captains_single_bed": "Captain's Single Bed", "captains_armchair": "Captain's Armchair", "captains_runner": "Captain's Runner",
    "joiners_bench": "Joiner's Bench", "mapmakers_desk": "Mapmaker's Desk", "shipwright_toolbox": "Shipwright's Toolbox",
    "ships_clock": "Ship's Clock", "three_candle_stand": "Three-Candle Stand", "ink_and_quill": "Ink and Quill",
    "bread_and_board": "Bread and Board", "iron_anvil": "Iron Anvil",
    "iron_banded_crate": "Iron-Banded Crate", "brass_bound_crate": "Brass-Bound Crate",
}


def name(item_id):
    return NAMES.get(item_id) or " ".join(w.capitalize() for w in item_id.split("_"))


def cubes(geo):
    """A model's unrotated cubes as boxes (x0, y0, z0, x1, y1, z1; blocks, GeckoLib's x mirrored), its rotated ones left out."""
    out = []
    for bone in geo["minecraft:geometry"][0]["bones"]:
        for c in bone.get("cubes", []):
            if c.get("rotation"):
                continue
            o, s = c["origin"], c["size"]
            out.append((-(o[0] + s[0]) / 16.0, o[1] / 16.0, o[2] / 16.0, -o[0] / 16.0, (o[1] + s[1]) / 16.0, (o[2] + s[2]) / 16.0))
    return out


def surface(geo, under=None):
    """The top of what is under a model's middle (its floor-centre pivot's column): the highest cube top over (0, 0) below
    {@code under} blocks (a bed's bedding below its headboard's height; a seat's seat below its back's)."""
    top = 0.0
    for x0, y0, z0, x1, y1, z1 in cubes(geo):
        if x0 <= 0.0 <= x1 and z0 <= 0.0 <= z1 and (under is None or y1 <= under):
            top = max(top, y1)
    return top


def at_height(solids, y):
    """A ship's solids that stand at height y, each as (x, z, half x, half z, cos, sin) of its turn: what free() walks along."""
    out = []
    for s in solids:
        c, h = s["center"], s["half"]
        if abs(y - c[1]) <= h[1]:
            a = math.radians((s.get("rotation_xyz") or [0, 0, 0])[1])
            out.append((c[0], c[2], h[0], h[2], math.cos(a), math.sin(a)))
    return out


def blocked(standing, x, z):
    """Whether one of {@code standing} (at_height) covers (x, z)."""
    for cx, cz, hx, hz, cos, sin in standing:
        dx, dz = x - cx, z - cz
        if abs(dx * cos - dz * sin) <= hx and abs(dx * sin + dz * cos) <= hz:
            return True
    return False


def free(solids, x, y, z, dx, dz, start, most=1.6, step=0.04):
    """How much open floor lies along (dx, dz) from {@code start} blocks off (x, y, z) before her first solid (up to most - start)."""
    # only what stands within the walk's reach: a solid further off than its own corner cannot cover any of its steps
    standing = [s for s in at_height(solids, y) if math.hypot(x - s[0], z - s[1]) <= most + math.hypot(s[2], s[3]) + 0.01]
    t = start
    while t < most:
        if blocked(standing, x + dx * t, z + dz * t):
            return t - start
        t += step
    return most - start


def facing(slot, solids):
    """The open floor in front of a place's piece and behind it (blocks): the least over its width and height of the clear run from
    its envelope's face (its front: the model's -z turned by its yaw)."""
    (ex0, ey0, ez0), (ex1, ey1, ez1) = slot["envelope"]
    px, py, pz = slot["position_blocks"]
    yaw = math.radians(slot["yaw_degrees"])
    fx, fz = -math.sin(yaw), -math.cos(yaw)
    cx, cz = (ex0 + ex1) / 2, (ez0 + ez1) / 2
    along_x = abs(fx) > abs(fz)
    depth = ((ex1 - ex0) if along_x else (ez1 - ez0)) / 2
    width = ((ez1 - ez0) if along_x else (ex1 - ex0)) / 2
    sx, sz = -fz, fx  # across it
    out = []
    for sign in (1, -1):
        least = 99.0
        for k in (-1, 0, 1):
            off = k * max(0.0, width - 0.1)
            for h in (0.3, 0.7, 1.1):
                y = py + min(h, max(0.1, ey1 - py - 0.05))
                least = min(least, free(solids, cx + sx * off, y, cz + sz * off, fx * sign, fz * sign, depth + 0.02))
        out.append(least)
    return out[0], out[1]


def turned(rooms, solids):
    """A ship's rooms with each floor place whose piece would face a wall close up (its front: a stove's door, a bookcase's shelves, a
    bed's foot) and has more open floor behind it turned half round, the pieces standing on it turned with it; the turned places' ids.
    Wall pieces (hung above the floor: their backs are their walls', whatever stands before them, as the cutter's chart beside her
    companionway), rugs and tabletop places are left as they are (a tabletop place follows its table)."""
    fixed = []
    slots = [(room, slot) for room in rooms["rooms"] for slot in room["slots"]]
    for room, slot in slots:
        (ex0, ey0, ez0), (ex1, ey1, ez1) = slot["envelope"]
        if slot.get("requires") or ey1 - ey0 < 0.15 or slot["position_blocks"][1] > room["floor_y"] + 0.25:
            continue
        front, back = facing(slot, solids)
        if front < 0.45 and back >= front + 0.25:
            slot["yaw_degrees"] = (slot["yaw_degrees"] + 360) % 360 - 180  # turned half round, kept in -180..180
            fixed.append(slot["socket"])
    for room, slot in slots:
        req = slot.get("requires")
        if req and req.get("socket") in fixed:
            slot["yaw_degrees"] = (slot["yaw_degrees"] + 360) % 360 - 180
            fixed.append(slot["socket"])
    return fixed


def materials(rows, key):
    """5.1.8: what a piece's recipe takes, as the shipwright's menu pays it (fleet/Shipwright.Part: "#tag" or an item id, and how
    many), most first: [[material, count], ...]."""
    counts = {}
    for row in rows:
        for ch in row:
            if ch == " ":
                continue
            ing = key[ch]
            mat = "#" + ing["tag"] if "tag" in ing else ing["item"]
            counts[mat] = counts.get(mat, 0) + 1
    return [[m, n] for m, n in sorted(counts.items(), key=lambda e: (-e[1], e[0]))]


def wall_pieces(rooms):
    """The pieces her wall places take (the collection's frames, clock, mirror, life ring and pan rack): hung, never stood on a floor."""
    out = set()
    for room in rooms["rooms"]:
        for slot in room["slots"]:
            if slot["socket"].endswith("_wall"):
                out.update(slot["compatible"])
    return out


def hung_only(rooms):
    """5.1.8 (the owner, of 5.1.7: "furniture not attaching to walls": a life ring stood on a floor): a wall's piece taken out of every
    place that is not a wall's (the collection lets its small floor places take them too); the places changed."""
    wall = wall_pieces(rooms)
    changed = []
    for room in rooms["rooms"]:
        for slot in room["slots"]:
            if slot["socket"].endswith("_wall"):
                continue
            keep = [c for c in slot["compatible"] if c not in wall]
            if len(keep) != len(slot["compatible"]):
                slot["compatible"] = keep
                changed.append(slot["socket"])
            if slot.get("default_item") in wall:
                slot["default_item"] = None
    for preset in rooms.get("presets", {}).values():
        for socket in [k for k, v in preset.items() if v in wall and not k.endswith("_wall")]:
            del preset[socket]
    return changed


CHART_TILE = (416.0, 256.0, -96.0, -64.0)


def chart_face(geo, pid):
    """5.2.1: the chart a piece's model lays on its top (an up face showing the pack's chart tile (320,192)-(416,256) whole, as the
    Navigation Table's and the Mapmaker's Desk's): [min x, top y, min z, max x, max z] in blocks as client/fleet/Furnishing draws the
    piece (GeckoLib mirrors the model's x), or None. Her journey's chart (fleet/Chart) is laid over it the way the tile lies on it."""
    found = None
    for bone in geo["minecraft:geometry"][0].get("bones", []):
        for cube in bone.get("cubes", []) or []:
            uv = cube.get("uv")
            up = uv.get("up") if isinstance(uv, dict) else None
            if not up or tuple(float(v) for v in list(up["uv"]) + list(up.get("uv_size", [0, 0]))) != CHART_TILE:
                continue
            if any(cube.get("rotation") or [0, 0, 0]) or any(bone.get("rotation") or [0, 0, 0]) or cube.get("inflate"):
                raise RuntimeError(f"Furniture {pid}: its chart face is turned or inflated (the chart would not lie on it)")
            o, sz = cube["origin"], cube["size"]
            found = [round(-(o[0] + sz[0]) / 16, 4), round((o[1] + sz[1]) / 16, 4), round(o[2] / 16, 4), round(-o[0] / 16, 4),
                     round((o[2] + sz[2]) / 16, 4)]
    return found


def wall_backs(rooms, geo_bytes):
    """5.1.8: each wall place's "wall_back": how far behind its place her built model's wall is (blocks; the nearest of nine looks back
    across its width and height, her shown parts only), so fleet/Dockyard.hung sets each piece's back against it. (5.2.4: her old wall
    places only say where a piece hung before her grid; the pieces hang on her grid's walls.)"""
    import numpy as np
    import ship_fixes
    geo = json.loads(geo_bytes)["minecraft:geometry"][0]
    cubes = [c for c in ship_fixes.cubes_of(geo) if ship_fixes.shown(c.bone) and not c.animated]
    out = {}
    for room in rooms["rooms"]:
        for slot in room["slots"]:
            if not slot["socket"].endswith("_wall"):
                continue
            x, y, z = slot["position_blocks"]
            a = math.radians(slot["yaw_degrees"])
            back = np.array([math.sin(a), 0.0, math.cos(a)])
            side = np.array([math.cos(a), 0.0, -math.sin(a)])
            near = []
            for k in (-0.25, 0.0, 0.25):
                for h in (0.2, 0.5, 0.8):
                    t, _ = ship_fixes.ray(cubes, np.array([x, y + h, z]) + side * k, back, far=2.5)
                    near.append(t)
            d = min(near)
            # (5.2.7: a place that hung on a picture rail has her side behind it now: tools/cabin_walls.py takes the rails out)
            if not d < 2.5:
                raise RuntimeError(f"{rooms.get('hull')}: wall place {slot['socket']} has no wall behind it")
            slot["wall_back"] = round(float(d), 4)
            out[slot["socket"]] = slot["wall_back"]
    return out


LANTERN_TEXTURE = "hexpiece:textures/furniture/deck_lantern.png"


def lantern_item(bounds):
    """5.2.5: the deck lantern's catalogue entry (tools/deck_lantern.py), as the collection writes its own lamps'."""
    return {"id": "deck_lantern", "category": "lighting", "behavior": "lamp", "bounds": bounds, "pivot": "floor_center",
            "geometry": "hexpiece:geo/dockyard/deck_lantern.geo.json", "texture": LANTERN_TEXTURE, "craftable": True, "removable": True}


def assets(cabin, definitions, geos=None, lantern=None):
    """{jar entry: bytes} for the furniture; {lang key: name}; the item ids. {@code definitions}: ship id -> its definition (solids).
    {@code geos}: ship id -> her built model (bytes: each wall place's wall measured on it). {@code lantern}: (the Vermilion Wyrm's
    model as the pack gives it, her atlas) bytes: her rail lantern made the deck lantern (tools/deck_lantern.py), or None."""
    out = {}
    lang = {}
    tex_bytes = cabin.read("assets/hexpiece/textures/dockyard.png")
    tex = Image.open(io.BytesIO(tex_bytes))
    out["assets/hexpiece/textures/dockyard.png"] = tex_bytes
    textures = {"hexpiece:textures/dockyard.png": tex}
    for n in cabin.namelist():
        if n.startswith("assets/hexpiece/geo/dockyard/") and n.endswith(".geo.json"):
            out[n] = cabin.read(n)
            pid = n.rsplit("/", 1)[1][:-len(".geo.json")]
            if pid in decor_parts.PARTS:
                # what moves of a decoration in bones of its own (fleet/Decor)
                out[n] = json.dumps(decor_parts.split(pid, json.loads(out[n])), indent=1).encode()
    items = json.loads(cabin.read("data/hexpiece/dockyard/items.json"))
    # 5.1.9: the stores crates (tools/stores_crates.py), built here from the collection's own atlas, after its own pieces
    for cid, geo in stores_crates.models().items():
        out["assets/hexpiece/geo/dockyard/" + cid + ".geo.json"] = json.dumps(geo, indent=1).encode()
    items.extend(stores_crates.catalogue())
    if lantern:
        # 5.2.5 (the owner: "these ship lights ... They are a thing that also needs to be crafted and placed"): after the collection's
        # own lamps
        model, png, bounds = deck_lantern.lantern(*lantern)
        out["assets/hexpiece/geo/dockyard/deck_lantern.geo.json"] = json.dumps(model, indent=1).encode()
        out["assets/hexpiece/textures/" + LANTERN_TEXTURE.split(":textures/", 1)[1]] = png
        textures[LANTERN_TEXTURE] = Image.open(io.BytesIO(png))
        last = max(i for i, it in enumerate(items) if it["category"] == "lighting")
        items.insert(last + 1, lantern_item(bounds))
    ids = []
    for it in items:
        geo = json.loads(out["assets/hexpiece/geo/dockyard/" + it["id"] + ".geo.json"])
        height = it["bounds"][1][1]
        if it["id"] in RUGS:
            it["behavior"] = "seat"  # one sits down on a rug as on a bench, on the floor
        if it["behavior"] == "bed":
            it["sleep_y"] = round(surface(geo, under=0.75), 4)
        if it["behavior"] == "seat":
            it["seat_y"] = round(surface(geo, under=min(0.7, height)), 4)
        face = chart_face(geo, it["id"])
        if face:
            it["chart"] = face
        if it["id"] not in RECIPES:
            raise RuntimeError(f"Furniture {it['id']} has no recipe")
        rows, key = RECIPES[it["id"]]
        it["materials"] = materials(rows, key)
        if it.get("upgrade_to"):
            # 5.1.9: what climbing to the next one takes, in place (its recipe but the crate itself)
            up_rows, up_key = RECIPES[it["upgrade_to"]]
            it["upgrade"] = [m for m in materials(up_rows, up_key) if m[0] != "hexhaki:" + it["id"]]
        out[f"data/hexhaki/recipes/furniture/{it['id']}.json"] = json.dumps(
            {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": rows, "key": key,
             "result": {"item": "hexhaki:" + it["id"], "count": 1}}, indent=2).encode()
        out[f"assets/hexhaki/models/item/{it['id']}.json"] = json.dumps(
            {"parent": "minecraft:item/generated", "textures": {"layer0": f"hexhaki:item/furniture/{it['id']}"}}, indent=2).encode()
        if it.get("texture", "hexpiece:textures/dockyard.png") not in textures:
            raise RuntimeError(f"Furniture {it['id']}: its texture {it.get('texture')} is not in the jar")
        out[f"assets/hexhaki/textures/item/furniture/{it['id']}.png"] = furniture_icons.icon_png(
            out["assets/hexpiece/geo/dockyard/" + it["id"] + ".geo.json"], textures[it.get("texture", "hexpiece:textures/dockyard.png")])
        lang["item.hexhaki." + it["id"]] = name(it["id"])
        ids.append(it["id"])
    out["data/hexpiece/dockyard/items.json"] = json.dumps(items, indent=1).encode()
    for ship, definition in definitions.items():
        entry = f"data/hexpiece/dockyard/rooms/{ship}.json"
        if entry not in cabin.namelist():
            continue
        rooms = json.loads(cabin.read(entry))
        # 5.1.9: her middle floor's rooms (tools/middle_deck.py: the seat rows' floor made a fore cabin and a cargo deck of stores
        # crates and decorations) and what she comes with there
        if geos and ship in geos:
            more, comes = middle_deck.layout(ship, geos[ship], definition, {it["id"]: it for it in items}, rooms)
            rooms["rooms"].extend(more)
            if comes:
                rooms["comes_with"] = comes
                # the collection's furnished showroom with the middle floor full: every place of it taken (DeckTests walks it)
                full = dict(comes)
                family = {it["id"]: it.get("family", it["id"]) for it in items}
                for room in more:
                    for slot in room["slots"]:
                        if slot["socket"] in full:
                            continue
                        req = slot.get("requires")
                        if req and full.get(req["socket"]) not in [p for p in family if p == req["item"] or family[p] == req["item"]]:
                            continue  # (a top only where its place below holds what bears it: a lamp is no side table)
                        full[slot["socket"]] = slot["compatible"][0] if "_wall" not in slot["socket"] else "framed_sea_chart"
                for preset in rooms.get("presets", {}).values():
                    if preset is rooms.get("presets", {}).get("furnished_residence"):
                        preset.update(full)
        hung_only(rooms)
        if geos and ship in geos:
            wall_backs(rooms, geos[ship])
        rooms["turned"] = turned(rooms, definition["solids"])
        out[entry] = json.dumps(rooms, indent=1).encode()
    return out, lang, ids
