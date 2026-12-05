#!/usr/bin/env python3
"""4.3.1 (the owner: "find like a custom schematic that is free for use, it's completely public, of like a small like different villages,
like schematics for villages that can be placed on islands with certain chances and where humans can spawn and pirates alike, with like
bars and shit like that"): no schematic with a clear free-to-use licence could be found (handoff 96), so the villages are our own,
built here block by block: small seaside villages of five kinds, each one structure file (data/hexhaki/structures/village/<kind>.nbt,
gzipped NBT as Minecraft 1.20.1 saves a structure: DataVersion 3465), with their people in them (townsfolk in the streets, pirates in the
bars). Every file is read back and checked; an isometric render of each is written for judging (PREVIEW, if given).

The piece's layer y 0 is the ground (it is placed one block down: start_height -1), so its paths and floors take the place of the grass;
what is not set (the open ground between the houses) keeps the island's own.

Usage: python3 tools/village_build.py [PREVIEW.png]
"""
import gzip
import io
import os
import random
import struct
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src", "main", "resources", "data", "hexhaki", "structures", "village")
DATA_VERSION = 3465
KINDS = ["harbour", "fisher", "pirate_cove", "orange_grove", "market"]
# 5.1.2: the townsperson's look dressed for the shipwright's trade (npc/CivilianRules.LOOKS: {3, 0}; FleetTests checks it is still 6)
SHIPWRIGHT_LOOK = 6

# ---------------------------------------------------------------------------------------------------------------- NBT (typed values)
END, BYTE, SHORT, INT, LONG, FLOAT, DOUBLE, BYTE_ARRAY, STRING, LIST, COMPOUND, INT_ARRAY = range(12)


def w_str(out, s):
    b = s.encode("utf-8")
    out.write(struct.pack(">H", len(b)) + b)


def w_payload(out, tag, v):
    if tag == BYTE:
        out.write(struct.pack(">b", v))
    elif tag == SHORT:
        out.write(struct.pack(">h", v))
    elif tag == INT:
        out.write(struct.pack(">i", v))
    elif tag == LONG:
        out.write(struct.pack(">q", v))
    elif tag == FLOAT:
        out.write(struct.pack(">f", v))
    elif tag == DOUBLE:
        out.write(struct.pack(">d", v))
    elif tag == STRING:
        w_str(out, v)
    elif tag == LIST:
        etag, items = v
        out.write(struct.pack(">bi", etag if items else END, len(items)))
        for item in items:
            w_payload(out, etag, item)
    elif tag == COMPOUND:
        for key, (t, val) in v.items():
            out.write(struct.pack(">b", t))
            w_str(out, key)
            w_payload(out, t, val)
        out.write(b"\x00")
    else:
        raise ValueError(tag)


def nbt_bytes(root):
    out = io.BytesIO()
    out.write(struct.pack(">b", COMPOUND))
    w_str(out, "")
    w_payload(out, COMPOUND, root)
    return gzip.compress(out.getvalue(), mtime=0)


def r_payload(buf, at, tag):
    if tag == BYTE:
        return struct.unpack_from(">b", buf, at)[0], at + 1
    if tag == SHORT:
        return struct.unpack_from(">h", buf, at)[0], at + 2
    if tag == INT:
        return struct.unpack_from(">i", buf, at)[0], at + 4
    if tag == LONG:
        return struct.unpack_from(">q", buf, at)[0], at + 8
    if tag == FLOAT:
        return struct.unpack_from(">f", buf, at)[0], at + 4
    if tag == DOUBLE:
        return struct.unpack_from(">d", buf, at)[0], at + 8
    if tag == STRING:
        n = struct.unpack_from(">H", buf, at)[0]
        return buf[at + 2:at + 2 + n].decode("utf-8"), at + 2 + n
    if tag == LIST:
        etag, n = struct.unpack_from(">bi", buf, at)
        at += 5
        items = []
        for _ in range(n):
            item, at = r_payload(buf, at, etag)
            items.append(item)
        return items, at
    if tag == COMPOUND:
        out = {}
        while True:
            t = buf[at]
            at += 1
            if t == END:
                return out, at
            n = struct.unpack_from(">H", buf, at)[0]
            key = buf[at + 2:at + 2 + n].decode("utf-8")
            at += 2 + n
            out[key], at = r_payload(buf, at, t)
    raise ValueError(tag)


def nbt_read(data):
    buf = gzip.decompress(data)
    assert buf[0] == COMPOUND
    n = struct.unpack_from(">H", buf, 1)[0]
    value, end = r_payload(buf, 3 + n, COMPOUND)
    assert end == len(buf), "trailing bytes"
    return value


# ---------------------------------------------------------------------------------------------------------------- the woods
WOODS = {
    "oak": dict(log="oak_log", planks="oak_planks", stairs="oak_stairs", slab="oak_slab", door="oak_door", fence="oak_fence",
                plate="oak_pressure_plate", trapdoor="oak_trapdoor"),
    "spruce": dict(log="spruce_log", planks="spruce_planks", stairs="spruce_stairs", slab="spruce_slab", door="spruce_door",
                   fence="spruce_fence", plate="spruce_pressure_plate", trapdoor="spruce_trapdoor"),
    "dark_oak": dict(log="dark_oak_log", planks="dark_oak_planks", stairs="dark_oak_stairs", slab="dark_oak_slab", door="dark_oak_door",
                     fence="dark_oak_fence", plate="dark_oak_pressure_plate", trapdoor="dark_oak_trapdoor"),
    "birch": dict(log="birch_log", planks="birch_planks", stairs="birch_stairs", slab="birch_slab", door="birch_door", fence="birch_fence",
                  plate="birch_pressure_plate", trapdoor="birch_trapdoor"),
}
HORIZONTAL = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}
OPPOSITE = {"north": "south", "south": "north", "east": "west", "west": "east"}


class Village:
    """Blocks by position (name, properties), people; y 0 the ground."""

    def __init__(self, width, depth, seed):
        self.w = width
        self.d = depth
        self.blocks = {}
        self.people = []
        self.random = random.Random(seed)

    def set(self, x, y, z, name, **props):
        if 0 <= x < self.w and 0 <= z < self.d and y >= 0:
            self.blocks[(x, y, z)] = ("minecraft:" + name, {k: str(v).lower() for k, v in props.items()})

    def get(self, x, y, z):
        b = self.blocks.get((x, y, z))
        return b[0][10:] if b else None

    def fill(self, x0, y0, z0, x1, y1, z1, name, **props):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for y in range(min(y0, y1), max(y0, y1) + 1):
                for z in range(min(z0, z1), max(z0, z1) + 1):
                    self.set(x, y, z, name, **props)

    def clear(self, x0, y0, z0, x1, y1, z1):
        self.fill(x0, y0, z0, x1, y1, z1, "air")

    def person(self, kind, x, y, z, look=None):
        self.people.append((kind, x, y, z, look))

    # ------------------------------------------------------------------ pieces
    def path(self, x0, z0, x1, z1, block="dirt_path"):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for z in range(min(z0, z1), max(z0, z1) + 1):
                if self.get(x, 0, z) is None:
                    self.set(x, 0, z, block)
                    self.clear(x, 1, z, x, 2, z)

    def lamp(self, x, z, wood):
        self.set(x, 0, z, "cobblestone")
        self.fill(x, 1, z, x, 2, z, WOODS[wood]["fence"], north=False, south=False, east=False, west=False, waterlogged=False)
        self.set(x, 3, z, "lantern", hanging=False, waterlogged=False)

    def house(self, x0, z0, w, d, wood, roof, door_side, height=3, kind="cottage"):
        """Walls of {wood} (logs at the corners), a gable roof of {roof} stairs along z, a door on {door_side}, windows, its inside."""
        W = WOODS[wood]
        R = WOODS[roof]
        x1 = x0 + w - 1
        z1 = z0 + d - 1
        # foundation and floor
        self.fill(x0, 0, z0, x1, 0, z1, "cobblestone")
        self.fill(x0 + 1, 0, z0 + 1, x1 - 1, 0, z1 - 1, W["planks"])
        # walls
        for y in range(1, height + 1):
            for x in range(x0, x1 + 1):
                for z in range(z0, z1 + 1):
                    edge_x = x in (x0, x1)
                    edge_z = z in (z0, z1)
                    if edge_x and edge_z:
                        self.set(x, y, z, W["log"], axis="y")
                    elif edge_x or edge_z:
                        self.set(x, y, z, W["planks"])
                    else:
                        self.set(x, y, z, "air")
        # windows: in the middle of each long wall run, at y 2
        for x in range(x0 + 2, x1 - 1, 3):
            for z in (z0, z1):
                self.set(x, 2, z, "glass_pane", east=True, west=True, north=False, south=False, waterlogged=False)
        for z in range(z0 + 2, z1 - 1, 3):
            for x in (x0, x1):
                self.set(x, 2, z, "glass_pane", north=True, south=True, east=False, west=False, waterlogged=False)
        # the door: the middle of {door_side}
        dx, dz = HORIZONTAL[door_side]
        if door_side in ("north", "south"):
            fx, fz = (x0 + x1) // 2, z0 if door_side == "north" else z1
        else:
            fx, fz = x0 if door_side == "west" else x1, (z0 + z1) // 2
        self.set(fx, 1, fz, W["door"], facing=door_side, half="lower", hinge="left", open=False, powered=False)
        self.set(fx, 2, fz, W["door"], facing=door_side, half="upper", hinge="left", open=False, powered=False)
        # a step and a path out of the door
        self.set(fx + dx, 0, fz + dz, "cobblestone")
        self.clear(fx + dx, 1, fz + dz, fx + dx, 2, fz + dz)
        # the roof: stairs along z, rising to the ridge over x
        top = height + 1
        left = x0 - 1
        right = x1 + 1
        layer = 0
        while left <= right:
            y = top + layer
            for z in range(z0 - 1, z1 + 2):
                if left == right:
                    self.set(left, y, z, R["slab"], type="bottom", waterlogged=False)
                else:
                    self.set(left, y, z, R["stairs"], facing="east", half="bottom", shape="straight", waterlogged=False)
                    self.set(right, y, z, R["stairs"], facing="west", half="bottom", shape="straight", waterlogged=False)
            # the walls' top plate under the eaves (no gap between the wall and the roof)
            if layer == 0:
                for x in (x0, x1):
                    for z in range(z0, z1 + 1):
                        self.set(x, y, z, W["planks"])
            # the gable ends filled, the inside under the roof cleared
            for x in range(left + 1, right):
                if layer == 0 and x in (x0, x1):
                    continue
                for z in (z0, z1):
                    self.set(x, y, z, W["planks"])
                for z in range(z0 + 1, z1):
                    self.set(x, y, z, "air")
            left += 1
            right -= 1
            layer += 1
        return (x0, z0, x1, z1, fx, fz)

    def cottage(self, x0, z0, w, d, wood, roof, door_side, people=1):
        x0, z0, x1, z1, fx, fz = self.house(x0, z0, w, d, wood, roof, door_side)
        W = WOODS[wood]
        # a bed against the back, a table and a lamp, a barrel and a crafting table
        back = z0 + 1 if door_side == "south" else z1 - 1
        toward = "south" if door_side == "south" else "north"
        bx = x0 + 1
        self.set(bx, 1, back, "red_bed", facing=OPPOSITE[toward], part="head", occupied=False)
        self.set(bx, 1, back + (1 if toward == "south" else -1), "red_bed", facing=OPPOSITE[toward], part="foot", occupied=False)
        self.set(x1 - 1, 1, back, "barrel", facing="up", open=False)
        self.set(x1 - 1, 1, back + (1 if toward == "south" else -1), "crafting_table")
        tx = (x0 + x1) // 2 + (1 if (x0 + x1) // 2 + 1 < x1 else 0)
        tz = (z0 + z1) // 2
        if self.get(tx, 1, tz) == "air":
            self.set(tx, 1, tz, W["fence"], north=False, south=False, east=False, west=False, waterlogged=False)
            self.set(tx, 2, tz, "lantern", hanging=False, waterlogged=False)
        for i in range(people):
            self.person("civilian", fx + (i % 2), 1, (z0 + z1) // 2 if door_side in ("east", "west") else tz)

    def tavern(self, x0, z0, wood, roof, door_side, pirates=0, keeper=True, flag=False):
        """The bar: a long room, the counter of barrels along the back, its keeper behind it, stools and tables, a brewing corner."""
        w, d = 11, 9
        x0, z0, x1, z1, fx, fz = self.house(x0, z0, w, d, wood, roof, door_side, height=4, kind="tavern")
        W = WOODS[wood]
        back = z0 + 1 if door_side == "south" else z1 - 1
        step = 1 if door_side == "south" else -1
        # the counter: a row of barrels with slabs on the ends, a gap to get behind it
        counter = back + 2 * step
        for x in range(x0 + 2, x1 - 1):
            if x == x0 + 2:
                continue  # the way behind the counter
            self.set(x, 1, counter, "barrel", facing="up", open=False)
        self.set(x0 + 1, 1, back, "brewing_stand", has_bottle_0=False, has_bottle_1=False, has_bottle_2=False)
        self.set(x0 + 3, 1, back, "cauldron")
        for x in range(x0 + 4, x1):
            self.set(x, 1, back, "barrel", facing=OPPOSITE["south" if step == 1 else "north"], open=False)
            self.set(x, 2, back, "barrel", facing="up", open=False)
        # stools along the counter (the customers' side), tables with a lamp, chairs
        stool_z = counter + step
        for x in range(x0 + 3, x1 - 1, 2):
            self.set(x, 1, stool_z, W["slab"], type="bottom", waterlogged=False)
        table_z = stool_z + 2 * step
        for tx in (x0 + 2, x1 - 2):
            if 0 <= table_z < self.d and z0 < table_z < z1:
                self.set(tx, 1, table_z, W["fence"], north=False, south=False, east=False, west=False, waterlogged=False)
                self.set(tx, 2, table_z, W["plate"], powered=False)
                self.set(tx - 1, 1, table_z, W["stairs"], facing="east", half="bottom", shape="straight", waterlogged=False)
                self.set(tx + 1, 1, table_z, W["stairs"], facing="west", half="bottom", shape="straight", waterlogged=False)
        # lamps on the barrels at the back
        self.set(x1 - 1, 3, back, "lantern", hanging=False, waterlogged=False)
        self.set(x0 + 4, 3, back, "lantern", hanging=False, waterlogged=False)
        if keeper:
            self.person("civilian", x0 + 5, 1, back + step)
        for i in range(pirates):
            self.person("pirate", x0 + 3 + 2 * i, 1, stool_z + step)
        if flag:
            # the pirates' flag: a pole up from the ridge, a black flag with a white skull's mark
            mid = (x0 + x1) // 2
            ridge = 4 + 1 + (w + 1) // 2
            self.fill(mid, ridge, z0, mid, ridge + 5, z0, "dark_oak_fence", north=False, south=False, east=False, west=False,
                      waterlogged=False)
            for fxo in range(1, 5):
                for fy in range(ridge + 3, ridge + 6):
                    self.set(mid + fxo, fy, z0, "black_wool")
            self.set(mid + 2, ridge + 4, z0, "white_wool")
            self.set(mid + 3, ridge + 4, z0, "white_wool")
        return (x0, z0, x1, z1)

    def stall(self, x0, z0, wool, wood):
        W = WOODS[wood]
        for (x, z) in ((x0, z0), (x0 + 2, z0), (x0, z0 + 2), (x0 + 2, z0 + 2)):
            self.set(x, 0, z, "cobblestone")
            self.fill(x, 1, z, x, 2, z, W["fence"], north=False, south=False, east=False, west=False, waterlogged=False)
        self.fill(x0, 3, z0, x0 + 2, 3, z0 + 2, wool + "_wool")
        self.set(x0 + 1, 0, z0 + 1, "dirt_path")
        self.set(x0 + 1, 1, z0, "barrel", facing="up", open=False)
        self.set(x0 + 1, 1, z0 + 2, "barrel", facing="up", open=False)
        self.set(x0 + 1, 2, z0, "melon")
        self.set(x0 + 1, 2, z0 + 2, "pumpkin")

    def yard(self, x0, z0):
        """5.1.2: a shipwright's yard, 9 x 7 (x, z): a slipway with a hull's skeleton on it (her keel along x, her ribs up from it,
        her stem and stern posts), timber stacked, a bench and a barrel, a lamp; the shipwright stands at its front (z0), where the
        village's path runs."""
        x1 = x0 + 8
        z1 = z0 + 6
        mid = z0 + 3
        self.fill(x0, 0, z0, x1, 0, z1, "spruce_planks")
        self.fill(x0, 0, mid, x1, 0, mid, "stripped_spruce_log", axis="x")
        self.clear(x0, 1, z0, x1, 4, z1)
        # her keel, her stem (the bow) and stern posts
        self.fill(x0 + 1, 1, mid, x1 - 1, 1, mid, "stripped_oak_log", axis="x")
        self.fill(x1, 1, mid, x1, 3, mid, "oak_fence", north=False, south=False, east=False, west=False, waterlogged=False)
        self.fill(x0, 1, mid, x0, 2, mid, "stripped_oak_log", axis="y")
        # her ribs: up from the keel and out, a frame every other block
        for x in (x0 + 2, x0 + 4, x0 + 6):
            for z in (mid - 1, mid + 1):
                self.set(x, 1, z, "oak_fence", north=False, south=False, east=False, west=False, waterlogged=False)
            for z in (mid - 2, mid + 2):
                self.fill(x, 2, z, x, 3, z, "oak_fence", north=False, south=False, east=False, west=False, waterlogged=False)
        # timber, the bench, a barrel of nails
        self.fill(x0 + 1, 1, z1, x0 + 3, 1, z1, "oak_planks")
        self.fill(x0 + 1, 2, z1, x0 + 2, 2, z1, "oak_planks")
        self.set(x0 + 5, 1, z1, "crafting_table")
        self.set(x0 + 6, 1, z1, "barrel", facing="up", open=False)
        self.set(x0 + 7, 1, z1, "spruce_log", axis="x")
        self.lamp(x1, z0, "spruce")
        self.person("civilian", x0 + 4, 1, z0, look=SHIPWRIGHT_LOOK)

    def well(self, x0, z0):
        self.fill(x0, 0, z0, x0 + 3, 1, z0 + 3, "cobblestone")
        self.fill(x0 + 1, 0, z0 + 1, x0 + 2, 1, z0 + 2, "water", level=0)
        for (x, z) in ((x0, z0), (x0 + 3, z0), (x0, z0 + 3), (x0 + 3, z0 + 3)):
            self.fill(x, 2, z, x, 3, z, "cobblestone_wall", up=True, north="none", south="none", east="none", west="none", waterlogged=False)
        self.fill(x0, 4, z0, x0 + 3, 4, z0 + 3, "cobblestone_slab", type="bottom", waterlogged=False)

    def orchard(self, x0, z0, rows, cols):
        """Little orange trees (the Cocoyashi kind): a trunk, a round crown of leaves, orange 'fruit' (honeycomb) among them."""
        for r in range(rows):
            for c in range(cols):
                x = x0 + c * 4
                z = z0 + r * 4
                self.set(x, 0, z, "grass_block", snowy=False)
                self.fill(x, 1, z, x, 2, z, "oak_log", axis="y")
                for dx in (-1, 0, 1):
                    for dz in (-1, 0, 1):
                        for dy in (3, 4):
                            if dy == 4 and abs(dx) + abs(dz) == 2:
                                continue
                            self.set(x + dx, dy, z + dz, "oak_leaves", distance=1, persistent=True, waterlogged=False)
                self.set(x + 1, 3, z, "honeycomb_block")
                self.set(x - 1, 3, z + 1, "honeycomb_block")


# ---------------------------------------------------------------------------------------------------------------- the five villages
def harbour():
    v = Village(38, 29, 101)
    v.path(0, 13, 37, 15)
    v.path(13, 0, 15, 28)
    v.well(12, 12)
    v.tavern(1, 1, "oak", "spruce", "south", pirates=1)
    v.cottage(17, 1, 7, 7, "oak", "spruce", "south", people=1)
    v.cottage(1, 18, 7, 9, "spruce", "dark_oak", "north", people=1)
    v.cottage(18, 18, 9, 7, "oak", "dark_oak", "north", people=1)
    v.stall(24, 10, "red", "oak")
    v.lamp(12, 17, "oak")
    v.lamp(17, 11, "oak")
    v.person("civilian", 16, 1, 14)
    v.yard(29, 16)  # 5.1.2: the shipwright's yard, out along the harbour road
    return v


def fisher():
    v = Village(34, 23, 202)
    v.path(0, 10, 33, 12, "gravel")
    v.cottage(1, 1, 7, 7, "spruce", "spruce", "south", people=1)
    v.cottage(10, 1, 7, 7, "spruce", "oak", "south", people=1)
    v.tavern(13, 13, "spruce", "dark_oak", "north", pirates=0)
    v.cottage(1, 15, 7, 7, "birch", "spruce", "north", people=1)
    v.lamp(9, 9, "spruce")
    v.lamp(19, 9, "spruce")
    # drying racks of fish: fences with trapdoors
    for x in (19, 21):
        v.set(x, 0, 2, "cobblestone")
        v.fill(x, 1, 2, x, 2, 2, "spruce_fence", north=False, south=False, east=False, west=False, waterlogged=False)
    v.set(20, 2, 2, "spruce_trapdoor", facing="north", half="top", open=False, powered=False, waterlogged=False)
    v.yard(25, 13)  # 5.1.2: the shipwright's yard at the end of the road
    return v


def pirate_cove():
    v = Village(27, 25, 303)
    v.path(0, 11, 26, 13, "coarse_dirt")
    v.tavern(2, 0, "dark_oak", "dark_oak", "south", pirates=3, keeper=True, flag=True)
    v.cottage(16, 0, 7, 7, "dark_oak", "spruce", "south", people=0)
    v.cottage(1, 16, 7, 7, "spruce", "dark_oak", "north", people=0)
    v.person("pirate", 19, 1, 3)
    v.person("pirate", 4, 1, 19)
    # a camp: a campfire, logs to sit on, barrels of plunder
    v.set(18, 0, 18, "cobblestone")
    v.set(18, 1, 18, "campfire", facing="north", lit=True, signal_fire=False, waterlogged=False)
    v.set(16, 1, 18, "spruce_log", axis="z")
    v.set(20, 1, 18, "spruce_log", axis="z")
    for x in (22, 23):
        v.set(x, 1, 16, "barrel", facing="up", open=False)
    v.set(22, 2, 16, "barrel", facing="up", open=False)
    v.person("pirate", 18, 1, 20)
    v.lamp(12, 9, "dark_oak")
    v.lamp(12, 15, "dark_oak")
    return v


def orange_grove():
    v = Village(27, 27, 404)
    v.path(0, 12, 26, 14)
    v.cottage(1, 1, 7, 7, "birch", "oak", "south", people=1)
    v.cottage(10, 1, 7, 7, "oak", "birch", "south", people=1)
    v.tavern(14, 16, "birch", "oak", "north", pirates=0)
    v.orchard(3, 17, 2, 2)
    v.stall(20, 3, "orange", "birch")
    v.lamp(9, 11, "birch")
    v.person("civilian", 6, 1, 14)
    return v


def market():
    v = Village(29, 25, 505)
    v.path(0, 10, 28, 14)
    for i, wool in enumerate(("red", "yellow", "blue", "lime", "white")):
        v.stall(2 + i * 5, 11, wool, "oak")
    v.cottage(1, 0, 7, 7, "oak", "dark_oak", "south", people=1)
    v.cottage(10, 0, 7, 7, "spruce", "dark_oak", "south", people=0)
    v.tavern(17, 16, "oak", "dark_oak", "north", pirates=1)
    v.cottage(2, 17, 7, 7, "oak", "spruce", "north", people=1)
    v.person("civilian", 5, 1, 14)
    v.person("civilian", 15, 1, 10)
    v.person("civilian", 20, 1, 12)
    return v


BUILDERS = {"harbour": harbour, "fisher": fisher, "pirate_cove": pirate_cove, "orange_grove": orange_grove, "market": market}


# ---------------------------------------------------------------------------------------------------------------- to a structure file
def structure(v):
    xs = [p[0] for p in v.blocks]
    ys = [p[1] for p in v.blocks]
    zs = [p[2] for p in v.blocks]
    size = (max(xs) + 1, max(ys) + 1, max(zs) + 1)
    palette = []
    index = {}
    blocks = []
    for (x, y, z), (name, props) in sorted(v.blocks.items(), key=lambda b: (b[0][1], b[0][2], b[0][0])):
        key = (name, tuple(sorted(props.items())))
        if key not in index:
            index[key] = len(palette)
            entry = {"Name": (STRING, name)}
            if props:
                entry["Properties"] = (COMPOUND, {k: (STRING, val) for k, val in sorted(props.items())})
            palette.append(entry)
        blocks.append({"pos": (LIST, (INT, [x, y, z])), "state": (INT, index[key])})
    entities = []
    for kind, x, y, z, look in v.people:
        forge = {"HexPieceStays": (BYTE, 1)}
        if look is not None:
            forge["HexPieceCivilian"] = (COMPOUND, {"Look": (INT, look)})  # 5.1.2: npc/Civilian.restore reads its look here
        nbt = {"id": (STRING, "hexhaki:" + kind), "PersistenceRequired": (BYTE, 1), "ForgeData": (COMPOUND, forge)}
        entities.append({"pos": (LIST, (DOUBLE, [x + 0.5, float(y), z + 0.5])), "blockPos": (LIST, (INT, [x, y, z])),
                         "nbt": (COMPOUND, nbt)})
    return {
        "DataVersion": (INT, DATA_VERSION),
        "size": (LIST, (INT, list(size))),
        "palette": (LIST, (COMPOUND, palette)),
        "blocks": (LIST, (COMPOUND, blocks)),
        "entities": (LIST, (COMPOUND, entities)),
    }


def check(data, v):
    """The file read back: every block where it was set, its state, every person."""
    s = nbt_read(data)
    assert s["DataVersion"] == DATA_VERSION
    size = s["size"]
    palette = s["palette"]
    assert len(s["blocks"]) == len(v.blocks)
    for b in s["blocks"]:
        x, y, z = b["pos"]
        assert 0 <= x < size[0] and 0 <= y < size[1] and 0 <= z < size[2]
        p = palette[b["state"]]
        name, props = v.blocks[(x, y, z)]
        assert p["Name"] == name and p.get("Properties", {}) == props, (x, y, z, p, name, props)
        assert name.startswith("minecraft:")
    assert len(s["entities"]) == len(v.people)
    for e in s["entities"]:
        assert e["nbt"]["id"] in ("hexhaki:civilian", "hexhaki:pirate")
        bx, by, bz = e["blockPos"]
        assert v.get(bx, by, bz) in (None, "air"), "a person stands in the open: " + str(e["blockPos"])
    return size, len(palette)


# ---------------------------------------------------------------------------------------------------------------- the render
COLOURS = {
    "cobblestone": (122, 122, 122), "cobblestone_wall": (122, 122, 122), "cobblestone_slab": (130, 130, 130), "dirt_path": (148, 122, 65),
    "gravel": (136, 126, 122), "coarse_dirt": (119, 85, 59), "grass_block": (95, 159, 53), "water": (52, 92, 196),
    "oak_log": (109, 85, 50), "oak_planks": (162, 130, 78), "oak_stairs": (162, 130, 78), "oak_slab": (162, 130, 78),
    "spruce_log": (58, 37, 16), "spruce_planks": (114, 84, 48), "spruce_stairs": (114, 84, 48), "spruce_slab": (114, 84, 48),
    "dark_oak_log": (60, 46, 26), "dark_oak_planks": (66, 43, 20), "dark_oak_stairs": (66, 43, 20), "dark_oak_slab": (66, 43, 20),
    "birch_log": (216, 215, 210), "birch_planks": (192, 175, 121), "birch_stairs": (192, 175, 121), "birch_slab": (192, 175, 121),
    "glass_pane": (170, 210, 230), "barrel": (138, 102, 58), "crafting_table": (120, 80, 50), "red_bed": (160, 40, 40),
    "lantern": (250, 200, 90), "brewing_stand": (110, 100, 90), "cauldron": (60, 60, 64), "melon": (110, 150, 40), "pumpkin": (200, 120, 30),
    "oak_leaves": (60, 120, 40), "honeycomb_block": (230, 140, 30), "black_wool": (25, 25, 30), "white_wool": (235, 235, 235),
    "red_wool": (160, 40, 40), "yellow_wool": (230, 200, 50), "blue_wool": (50, 60, 160), "lime_wool": (110, 190, 40),
    "orange_wool": (230, 120, 30), "campfire": (220, 110, 30), "stripped_oak_log": (177, 144, 86), "stripped_spruce_log": (115, 89, 52),
}


def colour(name):
    n = name[10:]
    for key in (n, n.replace("_fence", "_planks").replace("_door", "_planks").replace("_trapdoor", "_planks")
                .replace("_pressure_plate", "_planks")):
        if key in COLOURS:
            return COLOURS[key]
    return (200, 0, 200)


def render(v, title):
    from PIL import Image, ImageDraw
    s = 9  # a block's half-width on screen
    w = (v.w + v.d) * s + 40
    h = (v.w + v.d) * s // 2 + 16 * s + 60
    img = Image.new("RGB", (w, h), (120, 170, 210))
    d = ImageDraw.Draw(img)
    ox = v.d * s + 20
    oy = 16 * s + 30
    # the ground the village stands on (grass), then the blocks far to near
    for x in range(v.w):
        for z in range(v.d):
            px = ox + (x - z) * s
            py = oy + (x + z) * s // 2
            d.polygon([(px, py), (px + s, py + s // 2), (px, py + s), (px - s, py + s // 2)], fill=(84, 140, 50))
    for (x, y, z) in sorted(v.blocks, key=lambda p: (p[0] + p[2], p[1])):
        name, props = v.blocks[(x, y, z)]
        if name.endswith(":air"):
            continue
        c = colour(name)
        px = ox + (x - z) * s
        py = oy + (x + z) * s // 2 - y * s
        top = [(px, py), (px + s, py + s // 2), (px, py + s), (px - s, py + s // 2)]
        left = [(px - s, py + s // 2), (px, py + s), (px, py + 2 * s), (px - s, py + s + s // 2)]
        right = [(px + s, py + s // 2), (px, py + s), (px, py + 2 * s), (px + s, py + s + s // 2)]
        d.polygon(top, fill=c)
        d.polygon(left, fill=tuple(int(k * 0.75) for k in c))
        d.polygon(right, fill=tuple(int(k * 0.58) for k in c))
    for kind, x, y, z, look in v.people:
        px = ox + (x - z) * s
        py = oy + (x + z) * s // 2 - y * s
        col = (40, 40, 40) if kind == "pirate" else (200, 120, 30) if look is not None else (40, 80, 220)
        d.rectangle((px - 3, py - 2 * s, px + 3, py + s // 2), fill=col, outline=(255, 255, 255))
    d.text((8, 8), title, fill=(0, 0, 0))
    return img


def main():
    os.makedirs(OUT, exist_ok=True)
    renders = []
    for kind in KINDS:
        v = BUILDERS[kind]()
        data = nbt_bytes(structure(v))
        size, palette = check(data, v)
        with open(os.path.join(OUT, kind + ".nbt"), "wb") as h:
            h.write(data)
        pirates = sum(1 for p in v.people if p[0] == "pirate")
        print("%-12s size %s, %d blocks, %d states, %d townsfolk, %d pirates" % (kind, size, len(v.blocks), palette,
              len(v.people) - pirates, pirates))
        if len(sys.argv) > 1:
            renders.append(render(v, "%s  (blue: townsfolk, black: pirates)" % kind))
    if renders:
        from PIL import Image
        cols = 2
        cw = max(r.width for r in renders)
        ch = max(r.height for r in renders)
        sheet = Image.new("RGB", (cw * cols, ch * ((len(renders) + cols - 1) // cols)), (40, 40, 40))
        for i, r in enumerate(renders):
            sheet.paste(r, ((i % cols) * cw, (i // cols) * ch))
        sheet.save(sys.argv[1])


if __name__ == "__main__":
    main()
