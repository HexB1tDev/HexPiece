# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The ships' doors: HexB1tDev's door kits (input/orchard/Door_kits: oak, navy, shoji and rosewood, each as a single and as a double door)
as furnishings of the shipwright's catalogue, and the door frames of every hull they are hung in.

A door is one piece for whichever frame it is hung in: the frame decides whether it hangs as one leaf or as two (fleet/Doors), so each wood
is one item. The catalogue names its double model as the piece's own and the single one as its other ("active_geometry"). The kits' models
go into the jar as they are; how they swing (their clips: 0.36 seconds, 14 degrees at a quarter of it, 78 at three quarters) is written in
fleet/Doors, which moves the same leaves.

Every frame is written into the hull's floors (data/hexpiece/dockyard/grid/<ship>.json, "doors": room, where its sill's middle is, how wide
and how high it is): a design's from its plans (input/orchard/Fleet/Planning/door_frames), any other hull's from the lintels of its walls.

Usage: python3 tools/doors.py   (checks the kits)
"""
import hashlib
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
KITS = os.path.join(ROOT, "input", "orchard", "Door_kits")
ATLAS = os.path.join(ROOT, "input", "orchard", "resources", "assets", "hexpiece", "textures", "orchard.png")
PLANS = os.path.join(ROOT, "input", "orchard", "Fleet", "Planning", "door_frames")
# of every kit the jar takes, by name and content (digest())
EXPECTED = "1b3990f476bdef7f4c2816d72d5b101de73f3d58875682e4370d30de0eb40a65"
PIXEL = 16.0

# each wood: its name, and what its recipe holds between its planks and its iron besides
WOODS = {
    "oak": ("Ship's Oak Door", {"item": "minecraft:oak_log"}),
    "navy": ("Ship's Navy Door", {"item": "minecraft:blue_dye"}),
    "shoji": ("Ship's Shoji Door", {"item": "minecraft:paper"}),
    "rosewood": ("Ship's Rosewood Door", {"item": "minecraft:red_dye"}),
}
ROWS = ["PPI", "PPD", "PPI"]
# the rooms behind the older hulls' lintels, by what their walls are named
ROOMS = {"captain_quarters": "Captain's quarters", "command_bridge": "Command bridge", "partitions/fore cabin": "Fore cabin", "partitions": "Below deck"}
LINTEL = "door lintel"
JAMB = "quarterdeck/door jamb"


def piece(wood):
    return f"grove_{wood}_door"


def kits():
    """{(wood, "single" or "double"): the kit's model}."""
    return {(wood, kind): open(os.path.join(KITS, f"grove_{wood}_{kind}_door.geo.json"), "rb").read() for wood in WOODS for kind in ("single", "double")}


def digest(read):
    h = hashlib.sha256()
    for key in sorted(read):
        h.update("/".join(key).encode() + b"\0" + hashlib.sha256(read[key]).digest())
    return h.hexdigest()


def bounds(geo):
    """A model's box in blocks as it is drawn, [[min], [max]]."""
    lo, hi = [1e9] * 3, [-1e9] * 3
    for bone in json.loads(geo)["minecraft:geometry"][0]["bones"]:
        for cube in bone.get("cubes", []):
            for i in range(3):
                lo[i] = min(lo[i], cube["origin"][i] / PIXEL)
                hi[i] = max(hi[i], (cube["origin"][i] + cube["size"][i]) / PIXEL)
    return [[round(-hi[0], 5), 0.0, round(lo[2], 5)], [round(-lo[0], 5), round(hi[1], 5), round(hi[2], 5)]]


def assets(pinned=True):
    """{jar entry: bytes}, the catalogue's rows, {lang key: name}, the pieces' ids."""
    from PIL import Image

    import furniture_icons
    read = kits()
    if pinned and digest(read) != EXPECTED:
        raise RuntimeError(f"input/orchard/Door_kits differs from the one inspected: {digest(read)}")
    if open(os.path.join(KITS, "orchard.png"), "rb").read() != open(ATLAS, "rb").read():
        raise RuntimeError("the door kits' atlas is not the furnishings'")
    atlas = Image.open(ATLAS).convert("RGBA")
    out, rows, names, ids = {}, [], {}, []
    for wood, (name, own) in WOODS.items():
        pid = piece(wood)
        for kind in ("single", "double"):
            geo = json.loads(read[wood, kind])
            leaves = {b["name"] for b in geo["minecraft:geometry"][0]["bones"] if b.get("cubes")}
            if leaves != ({"leaf_left"} if kind == "single" else {"leaf_left", "leaf_right"}):
                raise RuntimeError(f"{wood} {kind}: its leaves are {sorted(leaves)}")
            out[f"assets/hexpiece/geo/dockyard/{pid}_{kind}.geo.json"] = read[wood, kind]
        key = {"P": {"tag": "minecraft:planks"}, "I": {"item": "minecraft:iron_ingot"}, "D": own}
        out[f"data/hexhaki/recipes/furniture/{pid}.json"] = json.dumps(
            {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ROWS, "key": key, "result": {"item": "hexhaki:" + pid, "count": 1}}, indent=2).encode()
        out[f"assets/hexhaki/models/item/{pid}.json"] = json.dumps(
            {"parent": "minecraft:item/generated", "textures": {"layer0": f"hexhaki:item/furniture/{pid}"}}).encode()
        out[f"assets/hexhaki/textures/item/furniture/{pid}.png"] = furniture_icons.icon_png(read[wood, "single"], atlas)
        rows.append({
            "id": pid, "category": "doors", "behavior": "door", "pivot": "floor_center", "craftable": True, "removable": True,
            "geometry": f"hexpiece:geo/dockyard/{pid}_double.geo.json", "active_geometry": f"hexpiece:geo/dockyard/{pid}_single.geo.json",
            "texture": "hexpiece:textures/orchard.png", "bounds": bounds(read[wood, "double"]), "name": name,
            "materials": [["#minecraft:planks", 6], ["minecraft:iron_ingot", 2], [own["item"], 1]],
        })
        names["item.hexhaki." + pid] = name
        ids.append(pid)
    return out, rows, names, ids


def planned(source):
    """A design's frames from its plans."""
    out = []
    for f in json.load(open(os.path.join(PLANS, source + ".json"), encoding="utf-8"))["frames"]:
        x, y, z = f["center_sill"]
        out.append({"room": f["room"].replace("\u2019", "'"), "at": [x, y, z], "width": f["width"], "height": f["height"]})
    return out


def walled(definition, floors):
    """Any other hull's frames: the lintels of its walls with the floor under them ({floors}: its decks' heights)."""
    out = []
    for solid in definition["solids"]:
        if LINTEL not in solid["id"]:
            continue
        if any(solid["rotation_xyz"]):
            raise RuntimeError(f"{solid['id']}: a lintel that is not across the ship")
        (x, y, z), (a, b, _) = solid["center"], solid["half"]
        under = [f for f in floors if 1.9 < y - b - f < 3.2]
        if len(under) != 1:
            raise RuntimeError(f"{solid['id']}: {len(under)} floors under it")
        room = next(name for start, name in ROOMS.items() if solid["id"].startswith(start))
        out.append({"room": room, "at": [round(x, 4), under[0], round(z, 4)], "width": round(2 * a, 4), "height": round(y - b - under[0], 4)})
    # a doorway between two jambs that carry the deck above it in place of a lintel (the brigs', under their quarterdecks)
    jambs = [s for s in definition["solids"] if JAMB in s["id"]]
    if len(jambs) not in (0, 2):
        raise RuntimeError(f"{len(jambs)} door jambs")
    if jambs:
        port, starboard = sorted(jambs, key=lambda s: s["center"][0])
        left, right = port["center"][0] + port["half"][0], starboard["center"][0] - starboard["half"][0]
        low, high = port["center"][1] - port["half"][1], port["center"][1] + port["half"][1]
        out.append({"room": "Under the quarterdeck", "at": [round((left + right) / 2, 4), min(floors, key=lambda f: abs(f - low)), round(port["center"][2], 4)],
                    "width": round(right - left, 4), "height": round(high - low, 4)})
    return sorted(out, key=lambda f: (f["at"][1], f["at"][2]))


def frames(grid, definition, source=None):
    """The door frames of a hull (its grid's bytes and its definition); {source}: the design whose plans are read, None for one of the fleet's."""
    return planned(source) if source else walled(definition, [f["y"] for f in json.loads(grid)["floors"]])


def framed(grid, hung):
    """A hull's floors (its grid's bytes) with its door frames {hung}: the same in every shell she wears, her rooms being the same."""
    data = json.loads(grid)
    data["doors"] = hung
    return json.dumps(data, separators=(",", ":")).encode()


def main():
    print(digest(kits()))
    for row in assets(pinned=False)[1]:
        print(row["id"], row["bounds"])


if __name__ == "__main__":
    main()
