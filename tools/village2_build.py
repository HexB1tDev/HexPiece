#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.5.0, Village 2.0 (the owner: "the current villages, all of them are literally dog shit ... just get a proper fishing village, multiple
of them from the internet, and place them on the islands. Never on the water, always on islands. Doesn't matter the biome ... NPCs will
inhabit these villages. There should be bars and whatever. They should be booming"; with Cooking in the World Living: the cooks "in a
village"): the villages' structure data, made from two packs off the web and our own buildings, written into
src/main/resources/data/hexhaki/ (structures/village2/, worldgen/template_pool/village2/, worldgen/processor_list/village2/).

Sources (input/village/, sha256 pinned below; each zip keeps its licence and where it came from in SOURCE.txt):
  - repurposed_structures_oak.zip: Repurposed Structures' oak village (TelepathicGrunt, LGPL-3.0): its town centres, streets, houses,
    decor and terminators, and its pools and processors. Kept: everything but its zombie village and its villagers. Changed: every
    name moved into hexhaki:village2/, its villagers' pool made our people's (and each town centre's first one our shipwright's), the
    iron golem pool emptied, its entities stripped, its own pillar processor and lily feature left out (vanilla's only), its houses'
    chests filled by vanilla's plains village house loot.
  - fishermans_coast.zip: Fisherman's Coast (NightBeam Studio, Apache-2.0, NOTICE): its lighthouse, a house of the villages, given an
    entrance (a jigsaw at the foot of its north door's ledge) and stripped of its villager and item frames. Its other buildings stand on
    piles over water (not for an island's ground).
  - Ours (built here, our own work): the tavern (a bar: its counter, barrels, tables, a hearth; the innkeeper and pirates at their
    drinks), the cook's kitchen (stoves, a smoker, barrels, a long table; the cook), and the people (townsfolk of every trade, a few
    pirates; one shipwright at every town centre).
Every file written is read back and checked: no other mod's name anywhere, every pool and processor it names written too, every jigsaw's
pool known. An isometric layout of a whole village (the jigsaw pieces joined as the game joins them, simplified) is drawn for judging.

Usage: python3 tools/village2_build.py [PREVIEW_DIR]
"""
import gzip
import hashlib
import io
import json
import os
import random
import struct
import sys
import zipfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import structure_view as sv  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DATA = os.path.join(ROOT, "src", "main", "resources", "data", "hexhaki")
RS_ZIP = os.path.join(ROOT, "input", "village", "repurposed_structures_oak.zip")
RS_SHA = "20a1da370f72e5be3b7f4e9bfb6ada80c3d8600be635b1089b7c4ecf5a4ac184"
FC_ZIP = os.path.join(ROOT, "input", "village", "fishermans_coast.zip")
FC_SHA = "3aaf6f7adea5dd80138051b8b89c7159e336f6c6c6867b7ae252334d3d224012"
NS = "hexhaki:village2/"
DATA_VERSION = 3465
# npc/CivilianRules.LOOKS: (trade ordinal, female): 0..5 fisher, merchant, sailor (m/f), 6 shipwright, 7 innkeeper, 8, 9 farmer, 10
# dockhand, 11 doctor, 12, 13 the cooks
SHIPWRIGHT_LOOK = 6
INNKEEPER_LOOK = 7
COOK_LOOKS = (12, 13)
TOWNSFOLK_LOOKS = (0, 1, 2, 3, 4, 5, 8, 9, 10, 11)

# ------------------------------------------------------------------------------------------------------------- typed NBT, read and write
END, BYTE, SHORT, INT, LONG, FLOAT, DOUBLE, BYTE_ARRAY, STRING, LIST, COMPOUND, INT_ARRAY, LONG_ARRAY = range(13)


def t_read(data):
    """An NBT file's root as typed nodes: (tag, value); a compound's value a dict of nodes, a list's (element tag, [values])."""
    if data[:2] == b"\x1f\x8b":
        data = gzip.decompress(data)
    f = io.BytesIO(data)
    tag = f.read(1)[0]
    n = struct.unpack(">H", f.read(2))[0]
    f.read(n)
    return (tag, _t_payload(f, tag))


def _t_payload(f, t):
    fmt = {BYTE: ">b", SHORT: ">h", INT: ">i", LONG: ">q", FLOAT: ">f", DOUBLE: ">d"}
    if t in fmt:
        size = struct.calcsize(fmt[t])
        return struct.unpack(fmt[t], f.read(size))[0]
    if t == BYTE_ARRAY:
        n = struct.unpack(">i", f.read(4))[0]
        return f.read(n)
    if t == STRING:
        n = struct.unpack(">H", f.read(2))[0]
        return f.read(n).decode("utf-8")
    if t == LIST:
        et = f.read(1)[0]
        n = struct.unpack(">i", f.read(4))[0]
        return (et, [_t_payload(f, et) for _ in range(n)])
    if t == COMPOUND:
        d = {}
        while True:
            tt = f.read(1)[0]
            if tt == END:
                return d
            n = struct.unpack(">H", f.read(2))[0]
            k = f.read(n).decode("utf-8")
            d[k] = (tt, _t_payload(f, tt))
    if t == INT_ARRAY:
        n = struct.unpack(">i", f.read(4))[0]
        return list(struct.unpack(">%di" % n, f.read(4 * n)))
    if t == LONG_ARRAY:
        n = struct.unpack(">i", f.read(4))[0]
        return list(struct.unpack(">%dq" % n, f.read(8 * n)))
    raise ValueError(f"NBT tag {t}")


def _t_write(out, t, v):
    fmt = {BYTE: ">b", SHORT: ">h", INT: ">i", LONG: ">q", FLOAT: ">f", DOUBLE: ">d"}
    if t in fmt:
        out.write(struct.pack(fmt[t], v))
    elif t == BYTE_ARRAY:
        out.write(struct.pack(">i", len(v)) + v)
    elif t == STRING:
        b = v.encode("utf-8")
        out.write(struct.pack(">H", len(b)) + b)
    elif t == LIST:
        et, items = v
        out.write(bytes([et if items else (et or END)]) + struct.pack(">i", len(items)))
        for item in items:
            _t_write(out, et, item)
    elif t == COMPOUND:
        for k, (tt, vv) in v.items():
            b = k.encode("utf-8")
            out.write(bytes([tt]) + struct.pack(">H", len(b)) + b)
            _t_write(out, tt, vv)
        out.write(bytes([END]))
    elif t == INT_ARRAY:
        out.write(struct.pack(">i", len(v)) + struct.pack(">%di" % len(v), *v))
    elif t == LONG_ARRAY:
        out.write(struct.pack(">i", len(v)) + struct.pack(">%dq" % len(v), *v))
    else:
        raise ValueError(f"NBT tag {t}")


def t_bytes(root):
    """A typed root compound as a gzipped NBT file (an empty root name, as Minecraft saves a structure)."""
    out = io.BytesIO()
    out.write(bytes([COMPOUND]) + struct.pack(">H", 0))
    _t_write(out, COMPOUND, root[1])
    return gzip.compress(out.getvalue(), mtime=0)


def strings(node):
    """Every string anywhere in a typed node (to check for names of other mods)."""
    t, v = node
    if t == STRING:
        yield v
    elif t == COMPOUND:
        for k, sub in v.items():
            yield k
            yield from strings(sub)
    elif t == LIST:
        et, items = v
        for item in items:
            yield from strings((et, item))


# ------------------------------------------------------------------------------------------------------------- the packs
def pinned(path, sha):
    data = open(path, "rb").read()
    digest = hashlib.sha256(data).hexdigest()
    if digest != sha:
        raise SystemExit(f"{os.path.relpath(path, ROOT)} changed (sha256 {digest}): look at it, then pin it in tools/village2_build.py")
    return zipfile.ZipFile(io.BytesIO(data))


# its houses' chests' loot tables: vanilla's plains village's (the oak village is the plains village made over)
LOOT = {"repurposed_structures:chests/villages/oak_house": "minecraft:chests/village/village_plains_house",
        # the lighthouse keeper's chest: a fisher's cottage's
        "fisherman_house:chests/lighthouse": "minecraft:chests/village/village_fisher"}


def relooted(node):
    """Every loot table of the oak village's in a typed node made vanilla's (LOOT), in place."""
    t, v = node
    if t == COMPOUND:
        for k, sub in list(v.items()):
            if k == "LootTable" and sub[0] == STRING and sub[1] in LOOT:
                v[k] = (STRING, LOOT[sub[1]])
            else:
                relooted(sub)
    elif t == LIST:
        et, items = v
        if et in (COMPOUND, LIST):
            for item in items:
                relooted((et, item))


def rename(name):
    """A name of the oak village's moved into ours (pools, pieces, processors); vanilla's kept; the iron golem's emptied."""
    if name == "repurposed_structures:villages/oak/villagers":
        return NS + "people"
    if name.startswith("repurposed_structures:villages/oak/"):
        return NS + name[len("repurposed_structures:villages/oak/"):]
    if name == "minecraft:village/common/iron_golem":
        return "minecraft:empty"
    return name


LEFT_OUT_PROCESSORS = {"pillar_1", "pillar_1_zombified", "zombify"}  # its own pillar processor; the zombie village's


def processor_ref(p):
    if isinstance(p, str):
        if p.startswith("repurposed_structures:villages/oak/") and p.rsplit("/", 1)[1] in LEFT_OUT_PROCESSORS:
            return "minecraft:empty"
        return rename(p)
    return p


def convert_piece(data, town_centre):
    """One oak piece: its jigsaws' pools renamed (a town centre's first villager spot our shipwright's), its entities stripped."""
    root = t_read(data)
    r = root[1]
    palette_key = "palette" if "palette" in r else "palettes"
    palettes = [r["palette"][1][1]] if palette_key == "palette" else [pl for pl in r["palettes"][1][1]]
    first_people = [True]
    first_street = [True]
    for palette in palettes:
        for state in palette:
            if not state["Name"][1].startswith("minecraft:"):
                raise SystemExit(f"a block of another mod: {state['Name'][1]}")
    names = [s["Name"][1] for s in palettes[0]]
    for b in r["blocks"][1][1]:
        if names[b["state"][1]] != "minecraft:jigsaw" or "nbt" not in b:
            continue
        nbt = b["nbt"][1]
        pool = nbt["pool"][1]
        renamed = rename(pool)
        if town_centre and pool == "repurposed_structures:villages/oak/villagers" and first_people[0]:
            renamed = NS + "shipwright"
            first_people[0] = False
        if town_centre and pool == "repurposed_structures:villages/oak/streets" and first_street[0]:
            renamed = NS + "main_street"  # every village's first street its main street (the tavern and the kitchen on it)
            first_street[0] = False
        nbt["pool"] = (STRING, renamed)
        for key in ("name", "target"):
            if key in nbt:
                nbt[key] = (STRING, rename(nbt[key][1]))
    r["entities"] = (LIST, (COMPOUND, []))
    relooted(root)
    return root


def convert_pool(d, group):
    """An oak pool: its elements' pieces and processors renamed; the zombie village's pieces, the lily feature left out."""
    out = []
    for e in d["elements"]:
        el = dict(e["element"])
        if "location" in el:
            if "/zombie/" in el["location"]:
                continue
            el["location"] = rename(el["location"])
        if el.get("element_type") == "minecraft:feature_pool_element" and not el["feature"].startswith("minecraft:"):
            continue
        if "processors" in el:
            el["processors"] = processor_ref(el["processors"])
        out.append({"weight": e["weight"], "element": el})
    return {"name": NS + group, "fallback": rename(d.get("fallback", "minecraft:empty")), "elements": out}


# ------------------------------------------------------------------------------------------------------------- our pieces
class Piece:
    """A structure of ours: blocks by position (name, properties, nbt), entities; y 0 its ground."""

    def __init__(self, w, h, d):
        self.size = (w, h, d)
        self.blocks = {}
        self.people = []

    def set(self, x, y, z, name, nbt=None, **props):
        w, h, d = self.size
        if 0 <= x < w and 0 <= y < h and 0 <= z < d:
            self.blocks[(x, y, z)] = ("minecraft:" + name if ":" not in name else name,
                                      {k: str(v).lower() for k, v in props.items()}, nbt)

    def fill(self, x0, y0, z0, x1, y1, z1, name, **props):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for y in range(min(y0, y1), max(y0, y1) + 1):
                for z in range(min(z0, z1), max(z0, z1) + 1):
                    self.set(x, y, z, name, **props)

    def jigsaw(self, x, y, z, orientation, name, target, pool, final_state):
        self.set(x, y, z, "jigsaw", nbt={"id": (STRING, "minecraft:jigsaw"), "name": (STRING, name), "target": (STRING, target),
                                         "pool": (STRING, pool), "final_state": (STRING, final_state), "joint": (STRING, "rollable")},
                 orientation=orientation)

    def person(self, kind, x, y, z, look=None):
        self.people.append((kind, x, y, z, look))

    def root(self):
        palette = []
        index = {}
        blocks = []
        for (x, y, z), (name, props, nbt) in sorted(self.blocks.items(), key=lambda b: (b[0][1], b[0][2], b[0][0])):
            key = (name, tuple(sorted(props.items())))
            if key not in index:
                index[key] = len(palette)
                entry = {"Name": (STRING, name)}
                if props:
                    entry["Properties"] = (COMPOUND, {k: (STRING, v) for k, v in sorted(props.items())})
                palette.append(entry)
            block = {"pos": (LIST, (INT, [x, y, z])), "state": (INT, index[key])}
            if nbt is not None:
                block["nbt"] = (COMPOUND, nbt)
            blocks.append(block)
        entities = []
        for kind, x, y, z, look in self.people:
            forge = {"HexPieceStays": (BYTE, 1)}
            if look is not None:
                forge["HexPieceCivilian"] = (COMPOUND, {"Look": (INT, look)})  # npc/Civilian.restore reads its look here
            nbt = {"id": (STRING, "hexhaki:" + kind), "PersistenceRequired": (BYTE, 1), "ForgeData": (COMPOUND, forge)}
            entities.append({"pos": (LIST, (DOUBLE, [x + 0.5, float(y), z + 0.5])), "blockPos": (LIST, (INT, [x, y, z])),
                             "nbt": (COMPOUND, nbt)})
        return (COMPOUND, {
            "DataVersion": (INT, DATA_VERSION),
            "size": (LIST, (INT, list(self.size))),
            "palette": (LIST, (COMPOUND, palette)),
            "blocks": (LIST, (COMPOUND, blocks)),
            "entities": (LIST, (COMPOUND, entities)),
        })


def person_piece(kind, look):
    """One of our people standing on a spot of the village (the villagers' pieces' shape: a jigsaw at the foot, room above)."""
    p = Piece(1, 3, 1)
    p.jigsaw(0, 0, 0, "up_north", "minecraft:bottom", "minecraft:bottom", "minecraft:empty", "minecraft:structure_void")
    p.set(0, 1, 0, "air")
    p.set(0, 2, 0, "air")
    p.person(kind, 0, 1, 0, look)
    return p


def entrance(p, x, z_edge_north=True, final="minecraft:dirt_path"):
    """The jigsaw a street joins: at the ground (y 0) on the north edge (z 0), facing out (north), as the oak houses have theirs."""
    p.jigsaw(x, 0, 0, "north_up", "minecraft:building_entrance", "minecraft:building_entrance", NS + "streets", final)


def roof_gable(p, x0, x1, z0, z1, y, stairs, slab):
    """A gable roof along x (its ridge over the middle of z0..z1), stairs on the slopes, a slab ridge if the width is odd."""
    span = z1 - z0 + 1
    for k in range((span + 1) // 2):
        zl = z0 - 1 + k
        zr = z1 + 1 - k
        for x in range(x0 - 1, x1 + 2):
            if zl < zr:
                p.set(x, y + k, zl, stairs, facing="south", half="bottom", shape="straight", waterlogged=False)
                p.set(x, y + k, zr, stairs, facing="north", half="bottom", shape="straight", waterlogged=False)
            elif zl == zr:
                p.set(x, y + k, zl, slab, type="bottom", waterlogged=False)
        # the gable ends' walls under the slopes
        if 0 < k < span // 2 + 1:
            for z in range(zl + 1, zr):
                p.set(x0, y + k, z, "spruce_planks")
                p.set(x1, y + k, z, "spruce_planks")


def tavern(seed):
    """The tavern (a bar): 15 x 11, stone below and timber walls, a gable roof of dark oak; inside, the bar counter along its back with
    barrels and a brewing stand, stools, four tables with candles, a brick hearth, hanging lanterns; the innkeeper behind the counter,
    pirates at their drinks, a townsperson by the hearth. Its door in the middle of its front (north), the street's entrance before it."""
    rng = random.Random(seed)
    w, h, d = 17, 12, 13
    p = Piece(w, h, d)
    x0, x1, z0, z1 = 1, w - 2, 1, d - 2  # a block round it for the roof's eaves
    # foundation, floor, walls
    p.fill(x0, 0, z0, x1, 0, z1, "stone_bricks")
    p.fill(x0 + 1, 0, z0 + 1, x1 - 1, 0, z1 - 1, "spruce_planks")
    for y in range(1, 5):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                edge_x, edge_z = x in (x0, x1), z in (z0, z1)
                if edge_x and edge_z:
                    p.set(x, y, z, "dark_oak_log", axis="y")
                elif edge_x or edge_z:
                    p.set(x, y, z, "stone_bricks" if y == 1 else "oak_planks")
                else:
                    p.set(x, y, z, "air")
    # beams under the ceiling, the ceiling
    p.fill(x0, 5, z0, x1, 5, z1, "spruce_planks")
    for x in range(x0, x1 + 1, 3):
        p.fill(x, 4, z0 + 1, x, 4, z1 - 1, "dark_oak_log", axis="z")
    # windows: front and sides, two high
    for x in (3, 5, 11, 13):
        p.fill(x, 2, z0, x, 3, z0, "glass_pane", north=False, south=False, east=True, west=True, waterlogged=False)
    for z in (4, 8):
        for x in (x0, x1):
            p.fill(x, 2, z, x, 3, z, "glass_pane", north=True, south=True, east=False, west=False, waterlogged=False)
    # the door, the step before it, the entrance
    mid = w // 2
    p.set(mid, 1, z0, "spruce_door", facing="south", half="lower", hinge="left", open=False, powered=False)
    p.set(mid, 2, z0, "spruce_door", facing="south", half="upper", hinge="left", open=False, powered=False)
    p.set(mid - 1, 3, z0 - 1, "lantern", hanging=False, waterlogged=False)
    p.set(mid + 1, 3, z0 - 1, "lantern", hanging=False, waterlogged=False)
    p.set(mid - 1, 2, z0 - 1, "spruce_fence", north=False, south=True, east=False, west=False, waterlogged=False)
    p.set(mid + 1, 2, z0 - 1, "spruce_fence", north=False, south=True, east=False, west=False, waterlogged=False)
    p.set(mid - 1, 1, z0 - 1, "spruce_fence", north=False, south=False, east=False, west=False, waterlogged=False)
    p.set(mid + 1, 1, z0 - 1, "spruce_fence", north=False, south=False, east=False, west=False, waterlogged=False)
    entrance(p, mid)
    # the bar: a counter of spruce along the back with barrels, a brewing stand and bottles behind it
    zc = z1 - 3
    for x in range(x0 + 2, x1 - 1):
        p.set(x, 1, zc, "spruce_planks")
        p.set(x, 2, zc, "spruce_slab", type="bottom", waterlogged=False)
    p.set(x0 + 1, 1, zc, "spruce_fence_gate", facing="east", open=False, powered=False, in_wall=False)
    for x in range(x0 + 2, x1 - 1, 2):
        p.set(x, 1, z1 - 1, "barrel", facing="north", open=False)
        p.set(x, 2, z1 - 1, "barrel", facing="up", open=False)
    for x in range(x0 + 3, x1 - 1, 2):
        p.set(x, 1, z1 - 1, "barrel", facing="north", open=False)
    p.set(7, 3, zc, "brewing_stand", has_bottle_0=True, has_bottle_1=True, has_bottle_2=False)
    p.set(10, 3, zc, "flower_pot")
    # stools before the counter
    for x in range(x0 + 3, x1 - 2, 2):
        p.set(x, 1, zc - 1, "spruce_trapdoor", facing="north", half="top", open=False, powered=False, waterlogged=False)
    # tables with candles
    for (tx, tz) in ((4, 3), (4, 6), (11, 3), (11, 6)):
        p.set(tx, 1, tz, "dark_oak_fence", north=False, south=False, east=False, west=False, waterlogged=False)
        p.set(tx, 2, tz, "dark_oak_pressure_plate", powered=False)
        p.set(tx - 1, 1, tz, "spruce_stairs", facing="east", half="bottom", shape="straight", waterlogged=False)
        p.set(tx + 1, 1, tz, "spruce_stairs", facing="west", half="bottom", shape="straight", waterlogged=False)
        p.set(tx, 1, tz + 1, "red_carpet")
    # the hearth (a brick chimney through the roof) on the east wall
    p.fill(x1 - 1, 1, 3, x1 - 1, 4, 5, "bricks")
    p.set(x1 - 1, 1, 4, "campfire", lit=True, facing="west", signal_fire=False, waterlogged=False)
    p.set(x1 - 1, 2, 4, "air")
    p.fill(x1 - 1, 5, 4, x1 - 1, 9, 4, "bricks")
    # lanterns hung from the beams (every third block from its west wall)
    for x in range(x0 + 3, x1, 3):
        for z in (3, 7):
            p.set(x, 3, z, "lantern", hanging=True, waterlogged=False)
    p.set(x0 + 1, 1, z0 + 1, "jukebox", has_record=False)
    roof_gable(p, x0, x1, z0, z1, 6, "dark_oak_stairs", "dark_oak_slab")
    # its people: the innkeeper behind the counter, pirates at the tables, a townsperson by the hearth
    p.person("civilian", 8, 1, zc + 1, INNKEEPER_LOOK)
    for (tx, tz) in rng.sample([(3, 4), (5, 7), (10, 4), (12, 7), (3, 7)], 3):
        p.person("pirate", tx, 1, tz)
    p.person("civilian", x1 - 2, 1, 6, rng.choice(TOWNSFOLK_LOOKS))
    return p


def kitchen(seed):
    """The cook's kitchen: 11 x 9, cobblestone and brick, a dark gable roof; inside, a range of furnaces and a smoker under a hood, a
    campfire hearth, barrels and a cauldron, a crafting table, a long table with benches; the cook at the range. Its door in the middle
    of its front (north), the street's entrance before it."""
    rng = random.Random(seed)
    w, h, d = 13, 11, 11
    p = Piece(w, h, d)
    x0, x1, z0, z1 = 1, w - 2, 1, d - 2  # a block round it for the roof's eaves
    p.fill(x0, 0, z0, x1, 0, z1, "cobblestone")
    p.fill(x0 + 1, 0, z0 + 1, x1 - 1, 0, z1 - 1, "polished_andesite")
    for y in range(1, 4):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                edge_x, edge_z = x in (x0, x1), z in (z0, z1)
                if edge_x and edge_z:
                    p.set(x, y, z, "stripped_spruce_log", axis="y")
                elif edge_x or edge_z:
                    p.set(x, y, z, "bricks" if y < 3 else "spruce_planks")
                else:
                    p.set(x, y, z, "air")
    p.fill(x0, 4, z0, x1, 4, z1, "spruce_planks")
    for x in (3, 9):
        p.fill(x, 2, z0, x, 2, z0, "glass_pane", north=False, south=False, east=True, west=True, waterlogged=False)
    for z in (4, 6):
        for x in (x0, x1):
            p.set(x, 2, z, "glass_pane", north=True, south=True, east=False, west=False, waterlogged=False)
    mid = w // 2
    p.set(mid, 1, z0, "spruce_door", facing="south", half="lower", hinge="left", open=False, powered=False)
    p.set(mid, 2, z0, "spruce_door", facing="south", half="upper", hinge="left", open=False, powered=False)
    p.set(mid + 1, 2, z0 - 1, "lantern", hanging=False, waterlogged=False)
    p.set(mid + 1, 1, z0 - 1, "barrel", facing="up", open=False)
    entrance(p, mid)
    # the range along the back: furnaces, a smoker, a campfire, a hood of brick stairs and a chimney
    zb = z1 - 1
    p.set(3, 1, zb, "furnace", facing="north", lit=True)
    p.set(4, 1, zb, "smoker", facing="north", lit=True)
    p.set(5, 1, zb, "furnace", facing="north", lit=False)
    p.set(6, 1, zb, "campfire", lit=True, facing="north", signal_fire=False, waterlogged=False)
    p.set(7, 1, zb, "smoker", facing="north", lit=False)
    for x in range(3, 8):
        p.set(x, 3, zb, "brick_stairs", facing="south", half="top", shape="straight", waterlogged=False)
    p.fill(6, 4, zb, 6, 10, zb, "bricks")
    # the work side: barrels, a cauldron, a crafting table, a composter
    p.set(x1 - 1, 1, zb, "barrel", facing="north", open=False)
    p.set(x1 - 1, 2, zb, "barrel", facing="north", open=False)
    p.set(x1 - 1, 1, zb - 1, "cauldron")
    p.set(x1 - 1, 1, zb - 2, "crafting_table")
    p.set(x0 + 1, 1, zb, "composter", level=0)
    # the long table with benches
    for x in range(4, 9):
        p.set(x, 1, 4, "spruce_planks" if x in (4, 8) else "spruce_slab", **({} if x in (4, 8) else {"type": "top", "waterlogged": False}))
        p.set(x, 1, 3, "spruce_stairs", facing="south", half="bottom", shape="straight", waterlogged=False)
        p.set(x, 1, 5, "spruce_stairs", facing="north", half="bottom", shape="straight", waterlogged=False)
    p.set(6, 2, 4, "candle", candles=3, lit=True, waterlogged=False)
    p.set(4, 3, 4, "lantern", hanging=True, waterlogged=False)
    p.set(8, 3, 4, "lantern", hanging=True, waterlogged=False)
    roof_gable(p, x0, x1, z0, z1, 5, "deepslate_tile_stairs", "deepslate_tile_slab")
    p.person("civilian", 5, 1, zb - 1, rng.choice(COOK_LOOKS))
    return p


def lighthouse(fc):
    """Fisherman's Coast's lighthouse, a house of the villages: its villager and item frames stripped, and an entrance (a jigsaw at the
    foot of the ledge before its north door, on its north edge, the street's level its door's)."""
    root = t_read(fc.read("lighthouse.nbt"))
    r = root[1]
    r["entities"] = (LIST, (COMPOUND, []))
    relooted(root)
    palette = r["palette"][1][1]
    names = [s["Name"][1] for s in palette]
    door = None
    for b in r["blocks"][1][1]:
        state = palette[b["state"][1]]
        props = state.get("Properties", (COMPOUND, {}))[1]
        if names[b["state"][1]] == "minecraft:spruce_door" and props.get("facing", (STRING, ""))[1] == "north" \
                and props.get("half", (STRING, ""))[1] == "lower":
            door = b["pos"][1][1]
    if door is None:
        raise SystemExit("the lighthouse's north door is not where it was")
    x, y, z = door[0], door[1] - 1, 0
    jig = {"Name": (STRING, "minecraft:jigsaw"), "Properties": (COMPOUND, {"orientation": (STRING, "north_up")})}
    palette.append(jig)
    blocks = r["blocks"][1][1]
    nbt = {"id": (STRING, "minecraft:jigsaw"), "name": (STRING, "minecraft:building_entrance"),
           "target": (STRING, "minecraft:building_entrance"), "pool": (STRING, NS + "streets"),
           "final_state": (STRING, "minecraft:stone_bricks"), "joint": (STRING, "rollable")}
    blocks[:] = [b for b in blocks if b["pos"][1][1] != [x, y, z]]
    blocks.append({"pos": (LIST, (INT, [x, y, z])), "state": (INT, len(palette) - 1), "nbt": (COMPOUND, nbt)})
    # the ledge from the entrance to the door walkable: stone bricks under, air over
    for zz in range(0, door[2]):
        for yy, name in ((y, "minecraft:stone_bricks"), (y + 1, "minecraft:air"), (y + 2, "minecraft:air")):
            if (zz, yy) == (0, y):
                continue
            palette.append({"Name": (STRING, name)})
            blocks[:] = [b for b in blocks if b["pos"][1][1] != [x, yy, zz]]
            blocks.append({"pos": (LIST, (INT, [x, yy, zz])), "state": (INT, len(palette) - 1)})
    return root


CHANGES = """HexPiece's villages (data/hexhaki/structures/village2/, worldgen/template_pool/village2/, worldgen/processor_list/village2/)
are made by tools/village2_build.py from:

Repurposed Structures' oak village (TelepathicGrunt, LGPL-3.0; repurposed_structures_LICENSE.txt, repurposed_structures_SOURCE.txt):
its town centres, streets, houses, decor, terminators, pools and processors. Changed: every name moved into hexhaki:village2/; its
villagers' pool replaced by HexPiece's people (each town centre's first villager spot a shipwright, its first street the main street with
a tavern and a kitchen); the iron golem pool emptied; entities removed; its pillar processor, its lily feature and its zombie village
left out; its houses' chest loot vanilla's plains village house loot. The structure files stay as open as they came (LGPL-3.0).

Fisherman's Coast's lighthouse (NightBeam Studio 2026, Apache-2.0; fishermans_coast_LICENSE.txt, fishermans_coast_NOTICE.txt,
fishermans_coast_SOURCE.txt). Changed: its villager and item frames removed, its chest's loot vanilla's fisher cottage loot, an
entrance added (a jigsaw block at the foot of the ledge before its north door, the ledge made walkable to it).

The tavern, the kitchen and the people pieces are HexPiece's own.
"""


# ------------------------------------------------------------------------------------------------------------- writing
def write_json(path, d):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(d, f, indent=2)
        f.write("\n")


def write_nbt(path, root):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    data = t_bytes(root)
    with open(path, "wb") as f:
        f.write(data)
    back = t_read(data)
    if back != root:
        raise SystemExit(f"{path} did not read back as written")


def pool(name, elements, fallback="minecraft:empty"):
    return {"name": NS + name, "fallback": fallback, "elements": elements}


def element(location, weight, processors="minecraft:empty"):
    return {"weight": weight, "element": {"element_type": "minecraft:legacy_single_pool_element", "location": NS + location,
                                          "processors": processors, "projection": "rigid"}}


def main():
    preview = sys.argv[1] if len(sys.argv) > 1 else None
    rs = pinned(RS_ZIP, RS_SHA)
    fc = pinned(FC_ZIP, FC_SHA)
    out_s = os.path.join(DATA, "structures", "village2")
    out_p = os.path.join(DATA, "worldgen", "template_pool", "village2")
    out_r = os.path.join(DATA, "worldgen", "processor_list", "village2")
    for d in (out_s, out_p, out_r):
        if os.path.isdir(d):
            for base, _, files in os.walk(d, topdown=False):
                for f in files:
                    os.remove(os.path.join(base, f))
                os.rmdir(base)
    written = {}
    # the oak village's pieces
    for name in rs.namelist():
        if not name.startswith("structures/oak/") or not name.endswith(".nbt"):
            continue
        rel = name[len("structures/oak/"):-4]
        group = rel.split("/")[0]
        if group in ("zombie", "villagers"):
            continue
        root = convert_piece(rs.read(name), group == "town_centers")
        written[rel] = root
    # its processors (its own pillar's and the zombie village's left out)
    for name in rs.namelist():
        if name.startswith("processor_list/oak/") and name.endswith(".json"):
            key = name.rsplit("/", 1)[1][:-5]
            if key in LEFT_OUT_PROCESSORS:
                continue
            d = json.loads(rs.read(name))
            for proc in d["processors"]:
                if not proc["processor_type"].startswith("minecraft:"):
                    raise SystemExit(f"a processor of another mod in {key}: {proc['processor_type']}")
            write_json(os.path.join(out_r, key + ".json"), d)
    # its pools
    pools = {}
    for name in rs.namelist():
        if name.startswith("template_pool/oak/") and name.endswith(".json") and "/zombie/" not in name:
            group = name.rsplit("/", 1)[1][:-5]
            if group == "villagers":
                continue
            pools[group] = convert_pool(json.loads(rs.read(name)), group)
    # ours: the people, the shipwright, the tavern, the kitchen, the lighthouse
    people = []
    for i, look in enumerate(TOWNSFOLK_LOOKS):
        written[f"people/townsperson_{look}"] = person_piece("civilian", look).root()
        people.append(element(f"people/townsperson_{look}", 3))
    written["people/pirate"] = person_piece("pirate", None).root()
    people.append(element("people/pirate", 2))
    written["people/innkeeper"] = person_piece("civilian", INNKEEPER_LOOK).root()
    people.append(element("people/innkeeper", 1))
    pools["people"] = pool("people", people)
    written["people/shipwright"] = person_piece("civilian", SHIPWRIGHT_LOOK).root()
    pools["shipwright"] = pool("shipwright", [element("people/shipwright", 1)])
    # the main street: the oak village's long street (straight_06), its place on the west side nearest its middle (clear of the town
    # centre at one end and the next street at the other) the tavern's, the same on the east the kitchen's, its other places left open
    # (the game tries a piece's places in a shuffled order: a house beside them would take their room): every village has its bar and
    # its cook
    main = t_read(t_bytes(written["streets/straight_06"]))
    taken = {"west": False, "east": False}
    names = [st["Name"][1] for st in main[1]["palette"][1][1]]
    props = [st.get("Properties", (COMPOUND, {}))[1] for st in main[1]["palette"][1][1]]
    mid_z = main[1]["size"][1][1][2] / 2.0
    for b in sorted(main[1]["blocks"][1][1], key=lambda b: (abs(b["pos"][1][1][2] - mid_z), b["pos"][1][1][0])):
        if names[b["state"][1]] != "minecraft:jigsaw":
            continue
        nbt = b["nbt"][1]
        front = props[b["state"][1]]["orientation"][1].split("_")[0]
        if nbt["pool"][1] == NS + "houses" and front in taken:
            if not taken[front]:
                nbt["pool"] = (STRING, NS + ("tavern" if front == "west" else "kitchen"))
                taken[front] = True
            else:
                nbt["pool"] = (STRING, "minecraft:empty")  # its other places left open: the tavern and the kitchen have the room
    if not all(taken.values()):
        raise SystemExit("the main street lost its places for the tavern and the kitchen")
    written["streets/main_street"] = main
    pools["main_street"] = pool("main_street", [element("streets/main_street", 1, "hexhaki:village2/path_randomizer")],
                                fallback=NS + "streets")
    pools["tavern"] = pool("tavern", [element("houses/tavern", 1)], fallback=NS + "houses")
    pools["kitchen"] = pool("kitchen", [element("houses/kitchen", 1)], fallback=NS + "houses")
    written["houses/tavern"] = tavern(41).root()
    written["houses/kitchen"] = kitchen(43).root()
    written["houses/lighthouse"] = lighthouse(fc)
    pools["houses"]["elements"] += [element("houses/tavern", 3), element("houses/kitchen", 3), element("houses/lighthouse", 2)]
    for rel, root in written.items():
        write_nbt(os.path.join(out_s, rel + ".nbt"), root)
    for group, d in pools.items():
        write_json(os.path.join(out_p, group + ".json"), d)
    # the checks: no other mod's name anywhere; every piece a pool names written, every pool a jigsaw names written
    pool_names = {NS + g for g in pools}
    for rel, root in written.items():
        for s in strings(root):
            if "repurposed_structures" in s or "fisherman_house" in s:
                raise SystemExit(f"{rel} still names another mod: {s}")
        r = root[1]
        names = [st["Name"][1] for st in r["palette"][1][1]] if "palette" in r else []
        for b in r["blocks"][1][1]:
            if names and names[b["state"][1]] == "minecraft:jigsaw":
                p = b["nbt"][1]["pool"][1]
                if p.startswith(NS) and p not in pool_names:
                    raise SystemExit(f"{rel}'s jigsaw names a pool not written: {p}")
    processors = {NS + f[:-5] for f in os.listdir(out_r)}
    for group, d in pools.items():
        for e in d["elements"]:
            el = e["element"]
            if "location" in el and el["location"][len(NS):] not in written:
                raise SystemExit(f"pool {group} names a piece not written: {el['location']}")
            proc = el.get("processors")
            if isinstance(proc, str) and proc.startswith(NS) and proc not in processors:
                raise SystemExit(f"pool {group} names a processor not written: {proc}")
        if d["fallback"].startswith(NS) and d["fallback"] not in pool_names:
            raise SystemExit(f"pool {group}'s fallback not written: {d['fallback']}")
    # the packs' licences and where they came from, in the jar beside what they made (Apache-2.0 asks for its NOTICE and the changes)
    out_l = os.path.join(DATA, "licenses", "village2")
    os.makedirs(out_l, exist_ok=True)
    for zf, prefix, names in ((rs, "repurposed_structures_", ("LICENSE.txt", "SOURCE.txt")),
                              (fc, "fishermans_coast_", ("LICENSE", "NOTICE", "SOURCE.txt"))):
        for n in names:
            with open(os.path.join(out_l, prefix + n.replace(".txt", "") + ".txt"), "wb") as f:
                f.write(zf.read(n))
    with open(os.path.join(out_l, "CHANGES.txt"), "w", encoding="utf-8") as f:
        f.write(CHANGES)
    print(f"Village 2.0: {len(written)} pieces, {len(pools)} pools, {len(processors)} processor lists")
    if preview:
        import village2_layout
        village2_layout.preview(written, pools, preview)


if __name__ == "__main__":
    main()
