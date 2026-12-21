#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""HexPiece's villages (6.8.3): the structure data of the island towns, written into src/main/resources/data/hexhaki/
(structures/village3/, worldgen/template_pool/village3/, worldgen/processor_list/village3/, licenses/village3/).

Source (input/village/k_tav_1.4.zip, sha256 pinned below, its MIT licence and where it came from in it): kogtyv-Towny and Village
(k-TAV) 1.4 by kogtyv, built with Mr_Divar, MIT License. Two of its towns are used whole:
  - the European town (europe_small): a market square or a fountain square, cobbled streets, terraced houses of many kinds (each a
    frame joining its foundation, rooms, facades, a roof in one of twelve colours, and furniture), parks, shops;
  - the Greek village: a town hall square, gravel lanes, white and sandstone houses, shops, farms.
What changes (CHANGES below, shipped beside the licence):
  - every name moves into hexhaki:village3/ (pools, pieces, the processor lists it defines; vanilla's stay vanilla's);
  - its villagers' spots take HexPiece's people (hexhaki:village3/people: townsfolk of every trade and a few pirates, some spots left
    empty); its villager and dropped-item entities are removed (its paintings and item frames stay);
  - every square has a shipwright, a cook and an innkeeper standing in it; every shop with a smoker its cook, every European shop of
    barrels (a bar) its innkeeper and a pirate at a drink;
  - its chests' loot is vanilla's village loot; its broken references are mended (the parks' foundations' pool, a furniture
    connector's misspelt target) or emptied (two street pools and three street pieces it names but never had).
Every file written is read back; every pool, piece and processor list named is written or vanilla's; no villager remains.

Usage: python3 tools/village3_build.py [PREVIEW_DIR]   (PREVIEW_DIR: whole towns laid out by tools/village3_layout.py, drawn)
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

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DATA = os.path.join(ROOT, "src", "main", "resources", "data", "hexhaki")
ZIP = os.path.join(ROOT, "input", "village", "k_tav_1.4.zip")
SHA = "974f4773db31d991f969b5107f3d812edefd6a3b2d0d72f5ed8169b9d0f625e5"
NS = "hexhaki:village3/"
SRC = "data/minecraft/"
DATA_VERSION = 3465
STARTS = {"europe": "minecraft:village/europe/europe_small/centers", "greece": "minecraft:village/greece/village/centers"}
# npc/CivilianRules.LOOKS: (trade ordinal, female): 0..5 fisher, merchant, sailor (m/f), 6 shipwright, 7 innkeeper, 8, 9 farmer, 10
# dockhand, 11 doctor, 12, 13 the cooks
SHIPWRIGHT_LOOK = 6
INNKEEPER_LOOK = 7
COOK_LOOKS = (12, 13)
TOWNSFOLK_LOOKS = (0, 1, 2, 3, 4, 5, 8, 9, 10, 11)
PEOPLE = NS + "people"
PERSON = "hexhaki:person"
# the people's pool: each townsperson's look 3, a pirate 4, an empty spot 63 (the empty element ends the search: about two spots in
# three stay empty, so a town keeps some thirty people, its squares' and shops' included, and its rooms are not crowded)
TOWNSPERSON_WEIGHT = 3
PIRATE_WEIGHT = 4
EMPTY_WEIGHT = 63
VILLAGER_POOLS = {"minecraft:village/villagers/taiga_specific", "minecraft:village/villagers/taiga",
                  "minecraft:village/plains/village/saman/villagers"}
# its references mended: the parks' foundations' pool is "parks" where the jigsaws say "park"
POOL_FIXES = {f"minecraft:village/europe/park/clasic_{i}/fundament": f"minecraft:village/europe/parks/clasic_{i}/fundament"
              for i in (1, 2, 3)}
TARGET_FIXES = {"minecraft:europe_decors_sairs_right": "minecraft:europe_decors_stairs_right"}
# its chests' loot: vanilla's
LOOT = {"minecraft:chests/village_plains_home": "minecraft:chests/village/village_plains_house",
        "minecraft:chests/village_taiga_home": "minecraft:chests/village/village_taiga_house",
        "minecraft:chests/greece/toolsmeat": "minecraft:chests/village/village_butcher",
        "minecraft:chests/greece/cartograph": "minecraft:chests/village/village_cartographer"}
KEPT_ENTITIES = {"minecraft:painting", "minecraft:item_frame", "minecraft:glow_item_frame"}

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
    """Every string anywhere in a typed node."""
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


# ------------------------------------------------------------------------------------------------------------- names
def pinned(path, sha):
    data = open(path, "rb").read()
    digest = hashlib.sha256(data).hexdigest()
    if digest != sha:
        raise SystemExit(f"{os.path.relpath(path, ROOT)} changed (sha256 {digest}): look at it, then pin it in tools/village3_build.py")
    return zipfile.ZipFile(io.BytesIO(data))


class Pack:
    """The pack's pools, pieces and processor lists by their names (minecraft:...), read from the zip."""

    def __init__(self, z):
        self.z = z
        self.pools = {}
        self.processors = {}
        self.pieces = set()
        for name in z.namelist():
            if name.startswith(SRC + "worldgen/template_pool/") and name.endswith(".json"):
                self.pools["minecraft:" + name[len(SRC + "worldgen/template_pool/"):-5]] = json.loads(z.read(name))
            elif name.startswith(SRC + "worldgen/processor_list/") and name.endswith(".json"):
                self.processors["minecraft:" + name[len(SRC + "worldgen/processor_list/"):-5]] = json.loads(z.read(name))
            elif name.startswith(SRC + "structures/") and name.endswith(".nbt"):
                self.pieces.add("minecraft:" + name[len(SRC + "structures/"):-4])

    def piece(self, location):
        return t_read(self.z.read(SRC + "structures/" + location.split(":", 1)[1] + ".nbt"))

    def pool_ref(self, name):
        """A pool a jigsaw or a fallback names, mended, as HexPiece names it (an unknown one emptied; the villagers' ours)."""
        name = POOL_FIXES.get(name, name)
        if name in VILLAGER_POOLS:
            return PEOPLE
        if name == "minecraft:empty":
            return name
        if name not in self.pools:
            return "minecraft:empty"
        return renamed(name)


def renamed(name):
    """A pool's or a piece's name of the pack's as HexPiece's: minecraft:village/<style>/... into hexhaki:village3/<style>/..."""
    if not name.startswith("minecraft:village/"):
        raise SystemExit(f"not the pack's: {name}")
    return NS + name[len("minecraft:village/"):]


def processor_ref(pack, p):
    """A processor list a pool element names: the pack's own moved into hexhaki:village3/, vanilla's kept."""
    if isinstance(p, str) and p in pack.processors:
        return NS + p.split(":", 1)[1]
    return p


# ------------------------------------------------------------------------------------------------------------- the pieces
def palette_of(r):
    return r["palette"][1][1] if "palette" in r else r["palettes"][1][1][0]


def grid_of(r):
    names = [s["Name"][1] for s in palette_of(r)]
    return {tuple(b["pos"][1][1]): names[b["state"][1]] for b in r["blocks"][1][1]}


OPEN = {"minecraft:air", "minecraft:cave_air"}
SOFT = ("carpet", "pressure_plate", "rail", "torch", "button")


def standable(grid, x, y, z):
    """A cell one may stand in: open (air, a carpet, a plate) with open air over it and a block under it, inside the piece."""
    here = grid.get((x, y, z))
    over = grid.get((x, y + 1, z))
    under = grid.get((x, y - 1, z))
    if here is None or over is None or under is None:
        return False
    if not (here in OPEN or any(s in here for s in SOFT)) or over not in OPEN:
        return False
    return under not in OPEN and under not in ("minecraft:structure_void", "minecraft:jigsaw") and "fence" not in under \
        and "wall" not in under


def spots_near(grid, size, aims, y_level=None, count=1, spacing=3.0):
    """Up to {@code count} standable cells nearest the aims (cells), each {@code spacing} from the others; on one level if given."""
    cells = []
    for (x, y, z) in grid:
        if (y_level is None or y == y_level) and standable(grid, x, y, z):
            d = min((x - ax) ** 2 + (y - ay) ** 2 * 4 + (z - az) ** 2 for (ax, ay, az) in aims)
            cells.append((d, y, z, x))
    cells.sort()
    out = []
    for (_, y, z, x) in cells:
        if all((x - ox) ** 2 + (z - oz) ** 2 >= spacing ** 2 for (ox, _, oz) in out):
            out.append((x, y, z))
        if len(out) == count:
            break
    return out


def person_entity(kind, x, y, z, look):
    forge = {"HexPieceStays": (BYTE, 1)}
    if look is not None:
        forge["HexPieceCivilian"] = (COMPOUND, {"Look": (INT, look)})  # npc/Civilian.restore reads its look here
    nbt = {"id": (STRING, "hexhaki:" + kind), "PersistenceRequired": (BYTE, 1), "ForgeData": (COMPOUND, forge)}
    return {"pos": (LIST, (DOUBLE, [x + 0.5, float(y), z + 0.5])), "blockPos": (LIST, (INT, [x, y, z])), "nbt": (COMPOUND, nbt)}


def street_level(r):
    """The level of a square's street connectors (its horizontal jigsaws pointing out): where its people stand."""
    pal = palette_of(r)
    levels = {}
    for b in r["blocks"][1][1]:
        st = pal[b["state"][1]]
        if st["Name"][1] == "minecraft:jigsaw" and st.get("Properties", (COMPOUND, {}))[1].get("orientation", (STRING, "up"))[1] \
                .split("_")[0] in ("north", "south", "east", "west"):
            y = b["pos"][1][1][1]
            levels[y] = levels.get(y, 0) + 1
    return max(levels, key=lambda y: (levels[y], -y)) if levels else None


def square_people(r, rng):
    """A square's people: the shipwright, a cook and the innkeeper, at standable spots nearest its middle on its street level."""
    grid = grid_of(r)
    size = r["size"][1][1]
    level = street_level(r)
    mid = (size[0] / 2.0, level, size[2] / 2.0)
    spots = spots_near(grid, size, [mid], level, 3, 4.0)
    if len(spots) < 3:
        raise SystemExit("a square has no room for its shipwright, cook and innkeeper")
    looks = [SHIPWRIGHT_LOOK, rng.choice(COOK_LOOKS), INNKEEPER_LOOK]
    return [person_entity("civilian", x, y, z, look) for (x, y, z), look in zip(spots, looks)]


def shop_people(rel, r, rng):
    """A shop's people: by its smokers a cook; in a European shop of barrels (a bar) the innkeeper and a pirate."""
    grid = grid_of(r)
    size = r["size"][1][1]
    smokers = [p for p, n in grid.items() if n == "minecraft:smoker"]
    barrels = [p for p, n in grid.items() if n == "minecraft:barrel"]
    out = []
    if smokers:
        for (x, y, z) in spots_near(grid, size, smokers, None, 1):
            out.append(person_entity("civilian", x, y, z, rng.choice(COOK_LOOKS)))
    elif barrels and rel.startswith("europe/"):
        found = spots_near(grid, size, barrels, None, 2, 2.0)
        kinds = [("civilian", INNKEEPER_LOOK), ("pirate", None)]
        for (x, y, z), (kind, look) in zip(found, kinds):
            out.append(person_entity(kind, x, y, z, look))
    return out


def relooted(node):
    t, v = node
    if t == COMPOUND:
        for k, sub in list(v.items()):
            if k == "LootTable" and sub[0] == STRING:
                if sub[1] not in LOOT:
                    raise SystemExit(f"a loot table not mapped: {sub[1]}")
                v[k] = (STRING, LOOT[sub[1]])
            else:
                relooted(sub)
    elif t == LIST:
        et, items = v
        if et in (COMPOUND, LIST):
            for item in items:
                relooted((et, item))


def convert_piece(pack, location, rng):
    """One piece of the pack's: its jigsaws' pools and spots HexPiece's, its villagers and dropped items gone, its people added."""
    root = pack.piece(location)
    r = root[1]
    if r.get("DataVersion", (INT, 0))[1] > DATA_VERSION:
        raise SystemExit(f"{location} is newer than Minecraft 1.20.1")
    for pal in ([r["palette"][1][1]] if "palette" in r else r["palettes"][1][1]):
        for st in pal:
            if not st["Name"][1].startswith("minecraft:"):
                raise SystemExit(f"a block of another mod in {location}: {st['Name'][1]}")
    names = [s["Name"][1] for s in palette_of(r)]
    for b in r["blocks"][1][1]:
        if names[b["state"][1]] != "minecraft:jigsaw" or "nbt" not in b:
            continue
        nbt = b["nbt"][1]
        pool = nbt["pool"][1]
        mended = pack.pool_ref(pool)
        nbt["pool"] = (STRING, mended)
        if mended == PEOPLE:
            nbt["target"] = (STRING, PERSON)
        elif nbt.get("target", (STRING, ""))[1] in TARGET_FIXES:
            nbt["target"] = (STRING, TARGET_FIXES[nbt["target"][1]])
    entities = [e for e in r["entities"][1][1] if e["nbt"][1]["id"][1] in KEPT_ENTITIES]
    rel = location[len("minecraft:village/"):]
    if "/center" in rel:
        entities += square_people(r, rng)
    elif "/shop" in rel:
        entities += shop_people(rel, r, rng)
    r["entities"] = (LIST, (COMPOUND, entities))
    relooted(root)
    return root


def person_piece(kind, look):
    """One of HexPiece's people on a spot: a jigsaw at the foot facing down (onto the spot's floor), room for them over it."""
    jig = {"id": (STRING, "minecraft:jigsaw"), "name": (STRING, PERSON), "target": (STRING, "minecraft:empty"),
           "pool": (STRING, "minecraft:empty"), "final_state": (STRING, "minecraft:structure_void"), "joint": (STRING, "rollable")}
    return (COMPOUND, {
        "DataVersion": (INT, DATA_VERSION),
        "size": (LIST, (INT, [1, 3, 1])),
        "palette": (LIST, (COMPOUND, [{"Name": (STRING, "minecraft:jigsaw"),
                                        "Properties": (COMPOUND, {"orientation": (STRING, "down_north")})}])),
        "blocks": (LIST, (COMPOUND, [{"pos": (LIST, (INT, [0, 0, 0])), "state": (INT, 0), "nbt": (COMPOUND, jig)}])),
        "entities": (LIST, (COMPOUND, [person_entity(kind, 0, 0, 0, look)])),
    })


def person_element(rel, weight):
    return {"weight": weight, "element": {"element_type": "minecraft:single_pool_element", "location": NS + rel,
                                          "processors": "minecraft:empty", "projection": "rigid"}}


def convert_pool(pack, name, d):
    """A pool of the pack's as HexPiece's: its pieces and processors renamed, the pieces it never had left out."""
    out = []
    for e in d["elements"]:
        el = dict(e["element"])
        if "location" in el:
            if el["location"] not in pack.pieces:
                continue
            el["location"] = renamed(el["location"])
        if "processors" in el:
            el["processors"] = processor_ref(pack, el["processors"])
        out.append({"weight": e["weight"], "element": el})
    return {"name": renamed(name), "fallback": pack.pool_ref(d.get("fallback", "minecraft:empty")), "elements": out}


CHANGES = """HexPiece's villages (data/hexhaki/structures/village3/, worldgen/template_pool/village3/, worldgen/processor_list/village3/) are
made by tools/village3_build.py from kogtyv-Towny and Village (k-TAV) 1.4 by kogtyv, built with Mr_Divar (MIT License: k_tav_LICENSE.txt;
where it came from: k_tav_SOURCE.txt; the pack's own notes: k_tav_README.txt).

Used: its European town (europe_small: squares, streets, houses, rooms, facades, roofs, furniture, parks, shops) and its Greek village
(squares, lanes, houses, shops, farms), with the processor lists they name.

Changed:
- every name moved from minecraft:village/ into hexhaki:village3/ (pools and pieces) and the processor lists it defines into
  hexhaki:village3/ (vanilla's processor lists kept);
- its villagers' spots joined to HexPiece's people (hexhaki:village3/people, HexPiece's own pieces); its villager and dropped-item
  entities removed;
- people added: on every square a shipwright, a cook and an innkeeper; in every shop with a smoker a cook; in every European shop of
  barrels an innkeeper and a pirate;
- its chests' loot tables replaced by vanilla's village loot tables;
- the parks' foundation pool references mended (park/ to parks/), a furniture connector's target mended (sairs to stairs), the pools and
  pieces it names but never had left out.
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
    if t_read(data) != root:
        raise SystemExit(f"{path} did not read back as written")


def clear(d):
    if os.path.isdir(d):
        for base, _, files in os.walk(d, topdown=False):
            for f in files:
                os.remove(os.path.join(base, f))
            os.rmdir(base)


def build():
    """Every piece, pool and processor list of the two towns: (pieces {location: root}, pools {name: json}, processors {name: json})."""
    z = pinned(ZIP, SHA)
    pack = Pack(z)
    rng = random.Random(1429)
    pieces, pools, processors = {}, {}, {}
    todo = list(STARTS.values())
    seen = set()
    while todo:
        name = todo.pop()
        if name in seen:
            continue
        seen.add(name)
        d = pack.pools[name]
        pools[renamed(name)] = convert_pool(pack, name, d)
        fb = POOL_FIXES.get(d.get("fallback", "minecraft:empty"), d.get("fallback", "minecraft:empty"))
        if fb in pack.pools and fb not in VILLAGER_POOLS:
            todo.append(fb)
        for e in d["elements"]:
            el = e["element"]
            proc = el.get("processors")
            if isinstance(proc, str) and proc in pack.processors:
                processors[NS + proc.split(":", 1)[1]] = pack.processors[proc]
            loc = el.get("location")
            if loc is None or loc not in pack.pieces or renamed(loc) in pieces:
                continue
            root = convert_piece(pack, loc, rng)
            pieces[renamed(loc)] = root
            names = [s["Name"][1] for s in palette_of(root[1])]
            for b in root[1]["blocks"][1][1]:
                if names[b["state"][1]] == "minecraft:jigsaw" and "nbt" in b:
                    p = b["nbt"][1]["pool"][1]
                    if p.startswith(NS) and p != PEOPLE:
                        todo.append("minecraft:village/" + p[len(NS):])
    # HexPiece's people
    people = []
    for look in TOWNSFOLK_LOOKS:
        pieces[NS + f"people/townsperson_{look}"] = person_piece("civilian", look)
        people.append(person_element(f"people/townsperson_{look}", TOWNSPERSON_WEIGHT))
    pieces[NS + "people/pirate"] = person_piece("pirate", None)
    people.append(person_element("people/pirate", PIRATE_WEIGHT))
    people.append({"weight": EMPTY_WEIGHT, "element": {"element_type": "minecraft:empty_pool_element"}})
    pools[PEOPLE] = {"name": PEOPLE, "fallback": "minecraft:empty", "elements": people}
    for proc in processors.values():
        for p in proc["processors"]:
            if not p["processor_type"].startswith("minecraft:"):
                raise SystemExit(f"a processor of another mod: {p['processor_type']}")
    return z, pieces, pools, processors


def check(pieces, pools, processors):
    """Every pool a jigsaw or a fallback names written (or vanilla's empty), every piece and processor list a pool names written; no
    villager and no name of the pack's old namespace left."""
    for loc, root in pieces.items():
        r = root[1]
        names = [s["Name"][1] for s in palette_of(r)]
        for b in r["blocks"][1][1]:
            if names[b["state"][1]] == "minecraft:jigsaw" and "nbt" in b:
                p = b["nbt"][1]["pool"][1]
                if p != "minecraft:empty" and p not in pools:
                    raise SystemExit(f"{loc}'s jigsaw names a pool not written: {p}")
        for s in strings(root):
            if s.startswith("minecraft:village/") or s == "minecraft:villager":
                raise SystemExit(f"{loc} still names {s}")
    for name, d in pools.items():
        if d["fallback"] != "minecraft:empty" and d["fallback"] not in pools:
            raise SystemExit(f"{name}'s fallback is not written: {d['fallback']}")
        for e in d["elements"]:
            el = e["element"]
            if "location" in el and el["location"] not in pieces:
                raise SystemExit(f"{name} names a piece not written: {el['location']}")
            proc = el.get("processors")
            if isinstance(proc, str) and proc.startswith(NS) and proc not in processors:
                raise SystemExit(f"{name} names a processor list not written: {proc}")


def main():
    preview = sys.argv[1] if len(sys.argv) > 1 else None
    z, pieces, pools, processors = build()
    check(pieces, pools, processors)
    out_s = os.path.join(DATA, "structures", "village3")
    out_p = os.path.join(DATA, "worldgen", "template_pool", "village3")
    out_r = os.path.join(DATA, "worldgen", "processor_list", "village3")
    out_l = os.path.join(DATA, "licenses", "village3")
    for d in (out_s, out_p, out_r, out_l):
        clear(d)
    for loc, root in pieces.items():
        write_nbt(os.path.join(out_s, loc[len(NS):] + ".nbt"), root)
    for name, d in pools.items():
        write_json(os.path.join(out_p, name[len(NS):] + ".json"), d)
    for name, d in processors.items():
        write_json(os.path.join(out_r, name[len(NS):] + ".json"), d)
    os.makedirs(out_l, exist_ok=True)
    for src, dst in (("LICENSE", "k_tav_LICENSE.txt"), ("SOURCE.txt", "k_tav_SOURCE.txt"), ("README.txt", "k_tav_README.txt")):
        with open(os.path.join(out_l, dst), "wb") as f:
            f.write(z.read(src))
    with open(os.path.join(out_l, "CHANGES.txt"), "w", encoding="utf-8") as f:
        f.write(CHANGES)
    people = sum(1 for root in pieces.values() for e in root[1]["entities"][1][1] if e["nbt"][1]["id"][1].startswith("hexhaki:"))
    print(f"Villages: {len(pieces)} pieces, {len(pools)} pools, {len(processors)} processor lists, {people} people set in pieces")
    if preview:
        preview_towns(pieces, pools, processors, preview)


def world_of(pieces, pools, processors):
    import village3_layout as vl
    return vl.World(pools, lambda loc: pieces.get(loc), processors)


# the two structures (worldgen/structure/sea_village.json, sea_village_greece.json): start pool, start height, depth, reach. The
# European houses' frames are 120 blocks tall from 33 under the street, so its reach is the least that holds them (96); the Greek
# village is kept to an island's size (some 75 blocks round its square)
TOWNS = {"europe": (NS + "europe/europe_small/centers", -8, 7, 96), "greece": (NS + "greece/village/centers", 0, 6, 64)}


def preview_towns(pieces, pools, processors, out_dir, seeds=(1, 2, 3)):
    import village3_layout as vl
    os.makedirs(out_dir, exist_ok=True)
    world = world_of(pieces, pools, processors)
    for style, (start, height, size, reach) in TOWNS.items():
        for seed in seeds:
            laid, problems = vl.layout(world, start, size, reach, seed, height)
            grid, people = vl.world_blocks(world, laid, seed)
            xs = [k[0] for k, v in grid.items() if v not in vl.AIRS]
            zs = [k[2] for k, v in grid.items() if v not in vl.AIRS]
            far = max(max(abs(min(xs)), abs(max(xs))), max(abs(min(zs)), abs(max(zs))))
            print(f"  {style} {seed}: {len(laid)} pieces, {len(people)} people, reach {far}, problems {sorted(problems)}")
            vl.plan(grid, people, f"{style} {seed}").save(os.path.join(out_dir, f"{style}-{seed}-plan.png"))
            vl.picture(grid, people, f"{style} {seed}").save(os.path.join(out_dir, f"{style}-{seed}.png"))


if __name__ == "__main__":
    main()
