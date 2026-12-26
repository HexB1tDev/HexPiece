#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""HexB1tDev's Orchard furnishings (input/orchard: Models' built resources, items.json, lang.json) for the jar.

The pack brings 116 pieces for the shipwright's catalogue: twelve fruit trees, plants, double beds, seats, storage, lamps, rugs, tables
and wall pieces, each with its model, its icon and its recipe, all on one texture of their own. Their files go into the jar as they are;
what the game reads beside them is put right here:

- any planks do where the pack asks for oak, spruce or birch ones, as in every other recipe of the catalogue; the three seats that
  were told apart by their planks alone have rows of their own (OWN);
- names whose owner was missing its apostrophe (NAMES); each piece's name goes with it in the catalogue;
- the pieces that move as they are used, and the plants the sea sways, get the parts they move by (PARTS; tools/decor_parts.split);
- a bed wide enough for two is marked as one ("double": fleet/Dockyard.beds).

The fruit that is picked off the trees (fleet/Orchard) has HexB1tDev's icons (input/orchard_fruits, 64 x 64), each an item of its own.

Usage: python3 tools/orchard.py   (checks the pack against itself)
"""
import hashlib
import json
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import decor_parts  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PACK = os.path.join(ROOT, "input", "orchard")
# of every file the jar takes its furnishings from, by name and content (digest())
EXPECTED = "9a35a32591901a463d68ea2ec6e6552570108a1b587e8972f9d1c9595b0dc926"
FRUITS = os.path.join(ROOT, "input", "orchard_fruits")
FRUITS_EXPECTED = "ee6bae29d9d06f34d7421f803cafaae2ad24d66c78a02e8e0e4b1b8925cb4d44"
PREFIX = "grove_"
PLANKS = ("minecraft:oak_planks", "minecraft:spruce_planks", "minecraft:birch_planks")

NAMES = {
    "fisherman_hammock": "Fisherman's Hammock", "sailors_wardrobe": "Sailor's Wardrobe", "fishmonger_basket": "Fishmonger's Basket",
    "sailmakers_table": "Sailmaker's Table", "jewellers_station": "Jeweller's Station", "ships_bellows": "Ship's Bellows",
    "captains_globe": "Captain's Globe", "ships_barometer": "Ship's Barometer", "glass_front_library": "Glass-Front Library",
    "spice_merchant_cabinet": "Spice Merchant's Cabinet",
}
# rows of their own for the seats, of what the pack makes them of
OWN = {
    "galley_corner_seat": ["P  ", "PMM", "PBP"],
    "high_bar_chair": [" P ", "MBM", "P P"],
}
DOUBLE = ("royal_double_bed",)

# The parts pieces move by, as tools/decor_parts.PARTS has them: {bone: (pivot in the model's pixels, the cubes it takes)}
_POT = [{"leaves": ((0.0, 6.0, 0.0), 15)}, {"leaves": ((0.0, 8.0, 0.0), 15)}, {"leaves": ((0.0, 8.5, 0.0), 3)}]  # (from that cube on)
_FISH = [22, 18, 14, 10, 6]
PARTS = {
    "grandfather_clock": {"hour": ((0.0, 26.0, -4.95), (30,)), "minute": ((0.0, 26.0, -4.81), (29,)), "pendulum": ((0.0, 18.0, -4.6), (14, 15))},
    "captains_globe": {"ball": ((0.0, 15.0, 0.0), tuple(range(16, 32)))},
    "weather_vane": {"vane": ((0.0, 24.0, 0.0), (4, 5, 6, 7, 8))},
    "signal_compass": {"needle": ((0.0, 3.0, 0.0), (6, 7))},
    "star_finder": {"arm": ((0.0, 9.0, 0.0), tuple(range(4, 21)))},
    "ships_barometer": {"dial": ((0.0, 9.0, -0.86), (17,))},
    "lookout_telescope": {"glass": ((0.0, 17.0, 0.0), (4, 5, 6, 7, 8, 9))},
    "tea_kettle": {"kettle": ((0.0, 0.0, 0.0), tuple(range(22)))},
    "ships_bellows": {"board": ((0.0, 6.0, -6.5), (3, 5)), "fold": ((0.0, 4.0, -6.5), (2,))},
    "log_reel": {"reel": ((0.0, 6.0, 0.0), tuple(range(3, 12)))},
    "upright_piano": {f"key_{i + 1}": ((0.0, 13.8, -3.5), (k,)) for i, k in enumerate((18, 21, 25, 28, 31, 35))},
    "soup_cauldron": {"spoon": ((0.0, 8.4, 0.0), (20,))},
    "rice_steamer": {"lid": ((0.0, 8.3, 2.6), (20, 21, 22, 23, 24))},
    "sushi_counter": {f"bite_{i + 1}": ((9.1 - 4.55 * i, 16.4, 0.0), (22 + 3 * i, 23 + 3 * i, 24 + 3 * i)) for i in range(5)},
    "fruit_compote": {"bite_1": ((0.0, 3.1, 0.0), (12,)), "bite_2": ((1.5, 2.4, 2.6), (8,)), "bite_3": ((-3.0, 2.4, 0.0), (6,)),
                      "bite_4": ((2.25, 2.4, -1.3), (9, 10)), "bite_5": ((-1.5, 2.4, 0.0), (7, 11))},
    "fish_drying_rack": {f"bite_{i + 1}": ((-8.0 + 4.0 * i, 18.3, 0.0), tuple(range(k - 1, k + 3))) for i, k in enumerate(_FISH)},
}
PLANTS = {**dict.fromkeys(("aloe_bowl", "snake_plant", "elephant_ear", "blue_agave", "jade_succulent", "bird_of_paradise", "ruby_caladium"), 0),
          **dict.fromkeys(("parlor_palm", "pampas_grass", "dwarf_bamboo", "desert_cactus", "coral_orchid", "sunflower_pot", "hydrangea_tub",
                           "butterfly_bush"), 1),
          **dict.fromkeys(("lily_trough", "lavender_box"), 2)}
# Hands and needles as the parts' poses expect them at rest (fleet/Decor: CLOCK, COMPASS): {piece: {cube: its turn about its part's pivot}}
STRAIGHT = {"grandfather_clock": {30: (0.0, 0.0, -204.0), 29: (0.0, 0.0, -15.0)}, "signal_compass": {6: (0.0, 96.0, 0.0), 7: (0.0, 96.0, 0.0)}}


def files():
    """Every file of the pack the jar's furnishings come from, by its path in it."""
    out = {}
    for top in ("items.json", "lang.json"):
        out[top] = open(os.path.join(PACK, top), "rb").read()
    base = os.path.join(PACK, "resources")
    for folder, _, names in sorted(os.walk(base)):
        for name in sorted(names):
            path = os.path.join(folder, name)
            out["resources/" + os.path.relpath(path, base).replace(os.sep, "/")] = open(path, "rb").read()
    return out


def fruits():
    """{fruit: its icon} of every fruit the trees bear."""
    return {name[:-4]: open(os.path.join(FRUITS, name), "rb").read() for name in sorted(os.listdir(FRUITS)) if name.endswith(".png")}


def digest(pack):
    h = hashlib.sha256()
    for name in sorted(pack):
        h.update(name.encode() + b"\0" + hashlib.sha256(pack[name]).digest())
    return h.hexdigest()


def named(item_id, lang):
    short = item_id[len(PREFIX):]
    return NAMES.get(short, lang["item.hexhaki." + item_id])


def parts(short, geo):
    """{bone: (pivot, cubes)} of a piece's model, None if nothing of it moves."""
    if short in PLANTS:
        many = len(geo["minecraft:geometry"][0]["bones"][0]["cubes"])
        return {bone: (pivot, tuple(range(first, many))) for bone, (pivot, first) in _POT[PLANTS[short]].items()}
    if short == "hanging_ivy":
        return {"leaves": ((0.0, 12.0, 0.0), tuple(range(1, len(geo["minecraft:geometry"][0]["bones"][0]["cubes"]))))}
    if short == "rose_trellis":
        return None  # (its roses are tied to it)
    return PARTS.get(short)


def turned(cube, pivot, turn):
    """{cube} turned about {pivot} by {turn} (degrees, one axis), its own turn about the same axis with it."""
    axis = next(i for i in range(3) if turn[i])
    u, v = ((0, 1) if axis == 2 else (0, 2))
    middle = [cube["origin"][i] + cube["size"][i] / 2 for i in range(3)]
    a = math.radians(-turn[axis])  # (a geometry's turns run clockwise in the plane of its first axis and the other)
    du, dv = middle[u] - pivot[u], middle[v] - pivot[v]
    at = list(middle)
    at[u] = pivot[u] + du * math.cos(a) - dv * math.sin(a)
    at[v] = pivot[v] + du * math.sin(a) + dv * math.cos(a)
    out = dict(cube)
    out["origin"] = [round(at[i] - cube["size"][i] / 2, 5) for i in range(3)]
    own = list(cube.get("rotation", [0.0, 0.0, 0.0]))
    own[axis] = (own[axis] + turn[axis] + 180.0) % 360.0 - 180.0
    out["rotation"], out["pivot"] = own, [round(x, 5) for x in at]
    return out


def hanging(geo):
    """Where each of a tree's fruits hangs ("fruit_1" ...), about its foot in blocks as the piece is drawn (the model's x mirrored); [] for none."""
    out = []
    for bone in sorted((b for b in geo["minecraft:geometry"][0]["bones"] if b["name"].startswith("fruit_")), key=lambda b: b["name"]):
        weigh, at = 0.0, [0.0, 0.0, 0.0]
        for cube in bone["cubes"]:
            size = cube["size"][0] * cube["size"][1] * cube["size"][2]
            weigh += size
            at = [at[i] + size * (cube["origin"][i] + cube["size"][i] / 2) for i in range(3)]
        out.append([round(at[i] / weigh / 16 * (-1 if i == 0 else 1), 3) for i in range(3)])
    return out


def cushions(geo, high):
    """From where to where a seat with arms is sat on (x, blocks, as drawn): between what stands over its seat at height {@code high} along
    its whole depth; None for a seat with no arms."""
    cubes = [c for b in geo["minecraft:geometry"][0]["bones"] for c in b.get("cubes", [])]
    deep = max(c["size"][2] for c in cubes)
    arms = [(-(c["origin"][0] + c["size"][0]) / 16, -c["origin"][0] / 16) for c in cubes
            if c["size"][2] >= deep * 0.9 and c["size"][0] < 4 and c["origin"][1] + c["size"][1] > high * 16 + 2]
    left = [b for a, b in arms if b < 0]
    right = [a for a, b in arms if a > 0]
    return [round(max(left), 3), round(min(right), 3)] if left and right else None


def model(short, geo):
    """The piece's model with the parts it moves by."""
    own = parts(short, geo)
    if not own:
        return geo
    cubes = geo["minecraft:geometry"][0]["bones"][0]["cubes"]
    for index, turn in STRAIGHT.get(short, {}).items():
        pivot = next(p for p, taken in own.values() if index in taken)
        cubes[index] = turned(cubes[index], pivot, turn)
    return decor_parts.split(PREFIX + short, geo, own)


def recipe(item_id, made):
    """The pack's recipe with any planks for its own, or the piece's own rows (OWN) of the same stuff."""
    key = {}
    for letter, what in made["key"].items():
        key[letter] = {"tag": "minecraft:planks"} if what.get("item") in PLANKS else dict(what)
    rows = list(made["pattern"])
    rows = OWN.get(item_id[len(PREFIX):], rows)
    used = {c for row in rows for c in row if c != " "}
    return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": rows, "key": {k: key[k] for k in sorted(used)},
            "result": {"item": "hexhaki:" + item_id, "count": 1}}


def materials(made):
    """What the recipe takes, counted (the shipwright's menu makes the piece from it)."""
    count = {}
    for row in made["pattern"]:
        for c in row:
            if c != " ":
                what = made["key"][c]
                one = "#" + what["tag"] if "tag" in what else what["item"]
                count[one] = count.get(one, 0) + 1
    return [[k, n] for k, n in count.items()]


def assets(pinned=True):
    """{jar entry: bytes}, the catalogue's rows, {lang key: name}, the pieces' ids."""
    pack = files()
    if pinned and digest(pack) != EXPECTED:
        raise RuntimeError(f"input/orchard differs from the one inspected: {digest(pack)}")
    lang = json.loads(pack["lang.json"])
    items = json.loads(pack["items.json"])
    out = {name[len("resources/"):]: data for name, data in pack.items() if name.startswith("resources/")}
    texts = {}
    ids = []
    recipes = {}
    for it in items:
        pid = it["id"]
        if not pid.startswith(PREFIX):
            raise RuntimeError(f"Orchard piece {pid}: not one of the pack's names")
        entry = f"data/hexhaki/recipes/furniture/{pid}.json"
        made = recipe(pid, json.loads(out[entry]))
        same = json.dumps([[made["key"].get(c) for c in row] for row in made["pattern"]], sort_keys=True)
        if same in recipes:
            raise RuntimeError(f"Orchard pieces {recipes[same]} and {pid} have one recipe")
        recipes[same] = pid
        out[entry] = json.dumps(made, indent=2).encode()
        it["materials"] = materials(made)
        it["name"] = named(pid, lang)
        if pid[len(PREFIX):] in DOUBLE:
            it["double"] = True
        for need in (f"assets/hexpiece/geo/dockyard/{pid}.geo.json", f"assets/hexhaki/models/item/{pid}.json",
                     f"assets/hexhaki/textures/item/furniture/{pid}.png"):
            if need not in out:
                raise RuntimeError(f"Orchard piece {pid}: the pack lacks {need}")
        geo = f"assets/hexpiece/geo/dockyard/{pid}.geo.json"
        fruit = hanging(json.loads(out[geo]))
        if fruit:
            it["fruits"] = fruit
        between = cushions(json.loads(out[geo]), it["seat_y"]) if it["behavior"] == "seat" else None
        if between:
            it["cushions"] = between
        out[geo] = json.dumps(model(pid[len(PREFIX):], json.loads(out[geo])), separators=(",", ":")).encode()
        texts["item.hexhaki." + pid] = it["name"]
        ids.append(pid)
    icons = fruits()
    if pinned and digest(icons) != FRUITS_EXPECTED:
        raise RuntimeError(f"input/orchard_fruits differs from the one inspected: {digest(icons)}")
    trees = {pid[len(PREFIX):-len("_tree")] for pid in ids if pid.endswith("_tree")}
    if set(icons) != trees:
        raise RuntimeError(f"Trees and fruits are not the same: {sorted(set(icons) ^ trees)}")
    for fruit, icon in icons.items():
        out[f"assets/hexhaki/textures/item/orchard_{fruit}.png"] = icon
        out[f"assets/hexhaki/models/item/orchard_{fruit}.json"] = json.dumps(
            {"parent": "minecraft:item/generated", "textures": {"layer0": f"hexhaki:item/orchard_{fruit}"}}).encode()
        texts[f"item.hexhaki.orchard_{fruit}"] = fruit.capitalize()
    return out, items, texts, ids


def main():
    out, items, texts, ids = assets(pinned=False)
    print(f"{len(ids)} pieces, {len(out)} files, digest {digest(files())}, fruits {digest(fruits())}")


if __name__ == "__main__":
    main()
