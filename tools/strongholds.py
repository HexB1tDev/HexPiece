# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""
HexPiece: the warlords' strongholds (npc/WarlordRules, world/Strongholds), drawn here block by block and written as structures: a gothic
keep under a broken nave, an oni's fortress, a great hall of a storm jarl, a bastion of the Marines, a dragon slayer's dojo.

Each is SIZE blocks square, its front (north, z 0) the gate, its warlord's ground at its middle, (MID, 1, MID), open for ARENA blocks round:
the same cell however the game turns it. Layer 0 is the ground's own top block; one walks at y 1.

Each is checked before it is written (tools/village_growth.faults): what must hang or stand has something to, and one can walk from the
gate to its warlord and to every chest.

Usage: python3 tools/strongholds.py [PREVIEW_DIR]
"""
import math
import os
import sys

import structure_view as sv
import village3_build as town
import village_growth as growth
import village_halls as halls

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DATA = os.path.join(ROOT, "src", "main", "resources", "data", "hexhaki")
SIZE = 61
MID = 30
ARENA = 11
# how many layers of each lie under the ground's top block
# gold leaf over stone, and what has lost half of it (ruin/Gilt): nothing a player grows rich on
LEAF, WORN = "hexhaki:gilded_stone", "hexhaki:worn_gilded_stone"
UNDER = {"dojo": 1, "bastion": 0, "hall": 0, "oni": 0, "gothic": 0}


def slab(name, half="bottom"):
    return f"{name}_slab[type={half},waterlogged=false]"


def stair(name, facing, half="bottom"):
    return f"{name}_stairs[facing={facing},half={half}]"


class Keep(halls.House):
    """A stronghold: a house's tools, and those of walls, round towers, spires and arches."""

    def __init__(self, name, seed):
        super().__init__(name, seed)
        self.data = {}

    def disc(self, cx, cz, r, y, state, inner=-1.0):
        """One layer of a round floor, or of a ring from {@code inner} out."""
        k = math.ceil(r)
        for dx in range(-k, k + 1):
            for dz in range(-k, k + 1):
                d = math.hypot(dx, dz)
                if inner < d <= r:
                    self.put(cx + dx, y, cz + dz, self.any(state))

    def drum(self, cx, cz, r, y0, y1, wall, inside="air"):
        """A round tower's wall one block thick from y0 to y1, {@code inside} it (None: left as it is)."""
        for y in range(y0, y1 + 1):
            if inside is not None:
                self.disc(cx, cz, r - 0.9, y, inside)
            self.disc(cx, cz, r, y, wall, r - 0.95)

    def spire(self, cx, cz, r, y, up, body, tip=None):
        """A round pointed roof {@code up} layers high, hollow, its point {@code tip}s one on another."""
        for k in range(up):
            now = r * (1.0 - k / up) ** 0.9
            after = r * (1.0 - (k + 1) / up) ** 0.9
            self.disc(cx, cz, max(0.4, now), y + k, body, min(now - 0.95, after - 0.6))
        for k, t in enumerate(tip or ()):
            self.put(cx, y + up + k, cz, t)

    def crenels(self, cells, y, solid, low):
        """Battlements along {@code cells}: two up, one down."""
        for i, (x, z) in enumerate(cells):
            self.put(x, y, z, self.any(solid))
            if i % 3 != 2:
                self.put(x, y + 1, z, self.any(solid))
            elif low:
                self.put(x, y + 1, z, low)

    def ring_cells(self, cx, cz, r, inner=None):
        """The cells of a round wall's top, in order round it."""
        inner = r - 0.95 if inner is None else inner
        k = math.ceil(r)
        cells = [(cx + dx, cz + dz) for dx in range(-k, k + 1) for dz in range(-k, k + 1) if inner < math.hypot(dx, dz) <= r]
        return sorted(cells, key=lambda c: math.atan2(c[1] - cz, c[0] - cx))

    def pointed(self, x0, x1, y0, spring, z0, z1, state="air", along="x"):
        """A pointed arch's opening from x0 to x1 (through z0..z1), its sides upright to {@code spring}, closing one in every two up."""
        a, b, y = x0, x1, y0
        while a <= b:
            for v in range(a, b + 1):
                for w in range(z0, z1 + 1):
                    p = (v, y, w) if along == "x" else (w, y, v)
                    self.put(*p, self.any(state))
            y += 1
            if y > spring and (y - spring) % 2 == 1:
                a, b = a + 1, b - 1
        return y

    def line(self, points, state, r=0.0):
        """Blocks along a path of points, {@code r} thick (a horn, a bough, a rib)."""
        for (x0, y0, z0, r0), (x1, y1, z1, r1) in zip(points, points[1:]):
            n = int(max(abs(x1 - x0), abs(y1 - y0), abs(z1 - z0)) * 2) + 1
            for i in range(n + 1):
                t = i / n
                x, y, z, q = (a + (b - a) * t for a, b in ((x0, x1), (y0, y1), (z0, z1), (r0, r1)))
                k = math.ceil(q)
                for dx in range(-k, k + 1):
                    for dy in range(-k, k + 1):
                        for dz in range(-k, k + 1):
                            if dx * dx + dy * dy + dz * dz <= q * q + 0.3:
                                self.put(round(x) + dx, round(y) + dy, round(z) + dz, self.any(state))

    def open(self, x0, z0, x1, z1, y0, y1):
        """Air where nothing stands yet: ground that rose here is cleared."""
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                for y in range(y0, y1 + 1):
                    self.over(x, y, z, "air")

    def spoils(self, x, y, z, facing, table="minecraft:chests/stronghold_corridor"):
        self.chest(x, y, z, facing, table)


# ------------------------------------------------------------------------------------------------------------------ the gothic keep
def gothic():
    """A dark keep at the end of a broken nave: ribs with no roof on them, a round window over the throne, swords for gravestones."""
    h = Keep("gothic", 11)
    wall = [("deepslate_bricks", 9), ("cracked_deepslate_bricks", 2), ("deepslate_tiles", 1), ("cobbled_deepslate", 1)]
    fine = [("polished_blackstone_bricks", 8), ("cracked_polished_blackstone_bricks", 1)]
    roof = [("deepslate_tiles", 6), ("cracked_deepslate_tiles", 1)]
    earth = [("coarse_dirt", 5), ("podzol[snowy=false]", 3), ("gravel", 2), ("mossy_cobblestone", 1)]
    paving = [("cobbled_deepslate", 5), ("deepslate_tiles", 3), ("polished_deepslate", 2), ("mossy_cobblestone", 1)]
    soul = "soul_lantern[hanging=true,waterlogged=false]"
    h.fill(1, 0, 1, 59, 0, 59, earth)
    h.fill(27, 0, 0, 33, 0, 15, paving)
    # the curtain wall: two thick, a walk along its top
    for t in (0, 1):
        a, b = 3 + t, 57 - t
        for y in range(0, 10):
            for v in range(a, b + 1):
                for x, z in ((v, a), (v, b), (a, v), (b, v)):
                    h.put(x, y, z, h.any(wall))
    outer = [(v, 3) for v in range(3, 58)] + [(57, v) for v in range(4, 58)] + [(v, 57) for v in range(56, 2, -1)] + [(3, v) for v in range(56, 3, -1)]
    h.crenels(outer, 10, wall, None)
    for x in range(9, 52, 6):  # buttresses outside it
        for z, f in ((2, "south"), (58, "north")):
            if not 24 <= x <= 36:
                h.fill(x, 0, z, x, 6, z, wall)
                h.put(x, 7, z, stair("deepslate_brick", f))
        for q, f in ((2, "east"), (58, "west")):
            h.fill(q, 0, x, q, 6, x, wall)
            h.put(q, 7, x, stair("deepslate_brick", f))
    # the corner towers and their spires
    for cx in (6, 54):
        for cz in (6, 54):
            h.drum(cx, cz, 5.2, 0, 17, wall)
            h.disc(cx, cz, 4.3, 0, paving)
            h.disc(cx, cz, 4.3, 10, "polished_deepslate")
            h.crenels(h.ring_cells(cx, cz, 6.0, 5.1), 17, fine, None)
            h.disc(cx, cz, 6.0, 16, fine, 5.1)
            h.spire(cx, cz, 5.2, 18, 15, roof, ("polished_blackstone_brick_wall", "lightning_rod[facing=up,powered=false,waterlogged=false]"))
            for y in (6, 13):
                for dx, dz in halls.STEP.values():
                    h.put(cx + 5 * dx, y, cz + 5 * dz, "iron_bars")
                    h.put(cx + 5 * dx, y + 1, cz + 5 * dz, "iron_bars")
    # the gatehouse
    for cx in (23, 37):
        h.drum(cx, 4, 3.4, 0, 14, fine, None)
        h.disc(cx, 4, 2.5, 0, paving)
        h.crenels(h.ring_cells(cx, 4, 4.2, 3.3), 14, fine, None)
        h.spire(cx, 4, 3.4, 15, 11, roof, ("polished_blackstone_brick_wall",))
        for y in (5, 10):
            h.put(cx, y, 1, "iron_bars")
            h.put(cx, y + 1, 1, "iron_bars")
    h.fill(26, 1, 2, 34, 13, 6, wall)
    h.fill(26, 13, 2, 34, 13, 6, fine)
    h.crenels([(x, 2) for x in range(26, 35)], 14, fine, None)
    h.pointed(27, 33, 1, 5, 2, 6)
    for x in range(28, 33):
        for y in (9, 10):
            if (x, y, 4) in h.b and h.b[(x, y, 4)] == "air":
                h.put(x, y, 4, "iron_bars")
    for x in (26, 34):
        h.lamp(x, 7, 1, 0, "soul_wall_torch[facing=north]")
    # the nave: walls, buttresses, tall windows of red and purple, ribs open to the sky
    x0, x1, z0, z1 = 15, 45, 14, 47
    for x in range(x0 + 1, x1):
        for z in range(z0, z1 + 1):
            ring = max(abs(x - MID), abs(z - MID))
            h.put(x, 0, z, "polished_blackstone" if (x + z) % 2 else "polished_deepslate")
            if ring == 12 or ring == 7:
                h.put(x, 0, z, "deepslate_tiles")
    h.disc(MID, MID, 3.2, 0, "crying_obsidian", 2.2)
    h.disc(MID, MID, 2.2, 0, "polished_blackstone_bricks")
    h.fill(MID, 0, MID - 2, MID, 0, MID + 2, "red_nether_bricks")
    h.fill(MID - 2, 0, MID, MID + 2, 0, MID, "red_nether_bricks")
    for x, out in ((x0, "west"), (x1, "east")):
        h.fill(x, 0, z0, x, 15, z1, wall)
        h.fill(x, 15, z0, x, 15, z1, fine)
        dx = halls.STEP[out][0]
        for z in range(z0, z1 + 1, 6):
            h.fill(x, 0, z, x, 16, z, fine)
            h.fill(x + dx, 0, z, x + dx, 12, z, fine)
            h.fill(x + 2 * dx, 0, z, x + 2 * dx, 8, z, fine)
            h.put(x + dx, 13, z, stair("polished_blackstone_brick", halls.OPP[out]))
            h.put(x + 2 * dx, 9, z, stair("polished_blackstone_brick", halls.OPP[out]))
            h.put(x, 17, z, "polished_blackstone_brick_wall")
            h.put(x, 18, z, "soul_lantern[hanging=false,waterlogged=false]")
        for z in range(z0 + 3, z1, 6):
            glass = "red_stained_glass_pane" if (z // 6) % 2 else "purple_stained_glass_pane"
            h.pointed(z - 1, z + 1, 4, 11, x, x, glass, "z")
    h.fill(x0, 0, z0, x1, 14, z0, wall)
    h.fill(x0, 15, z0, x1, 15, z0, fine)
    for x in range(x0, x1 + 1):  # its broken front gable
        top = 24 - abs(x - MID) - (3 if x in (33, 34, 38) else 0)
        for y in range(16, max(16, top)):
            h.put(x, y, z0, h.any(wall))
    h.pointed(26, 34, 1, 7, z0, z0)
    for x in (20, 40):
        h.pointed(x - 1, x + 1, 5, 10, z0, z0, "red_stained_glass_pane")
    for z in range(z0 + 6, z1, 6):  # the ribs
        whole = z not in (26, 38)
        for x in range(x0, x1 + 1):
            u = (x - MID) / (MID - x0)
            y = 16 + 9 * (1.0 - abs(u) ** 1.7)
            if not whole and -0.35 < u < 0.6:
                continue
            for k in range(2):
                h.put(x, round(y) - k, z, h.any(fine))
            if abs(u) > 0.55:
                h.put(x, round(y) - 2, z, h.any(fine))
        if whole:
            h.lamp(MID, 21, z, 2, soul)
    h.open(x0 + 1, z0 + 1, x1 - 1, z1, 1, 15)
    # the keep behind it: the throne under a round window, the treasure under the tower
    h.fill(18, 0, 47, 42, 34, 57, wall)
    for y0, y1 in ((1, 13), (15, 23), (25, 33)):
        h.fill(20, y0, 49, 40, y1, 55, "air")
    for x in (18, 42):
        for z in (47, 57):
            h.fill(x, 0, z, x, 36, z, fine)
            h.drum(x, z, 2.2, 0, 37, fine, None)
            h.spire(x, z, 2.6, 38, 9, roof, ("polished_blackstone_brick_wall",))
    h.fill(18, 34, 47, 42, 34, 57, fine)
    h.crenels([(x, 47) for x in range(20, 41)] + [(x, 57) for x in range(20, 41)], 35, fine, None)
    h.crenels([(18, z) for z in range(49, 56)] + [(42, z) for z in range(49, 56)], 35, fine, None)
    k = 0
    while 20 + k <= 40 - k and k < 11:  # the great roof
        zz0, zz1 = 48 + k // 2, 56 - k // 2
        if zz0 > zz1:
            break
        for y in (35 + 2 * k, 36 + 2 * k):
            h.ring(20 + k, y, zz0, 40 - k, zz1, roof)
        k += 1
    h.fill(MID - 1, 35 + 2 * k, 52, MID + 1, 35 + 2 * k, 52, roof)
    h.put(MID, 36 + 2 * k, 52, "polished_blackstone_brick_wall")
    h.put(MID, 37 + 2 * k, 52, "lightning_rod[facing=up,powered=false,waterlogged=false]")
    for dx in range(-5, 6):  # the round window
        for dy in range(-5, 6):
            d = math.hypot(dx, dy)
            if d <= 5.3:
                a = math.atan2(dy, dx)
                spoke = min(abs((a / (math.pi / 4)) % 1.0), 1 - abs((a / (math.pi / 4)) % 1.0)) * d < 0.35
                h.put(MID + dx, 22 + dy, 47, h.any(fine) if d > 4.3 or 1.2 < d and spoke
                      else "red_stained_glass" if d < 3 else "purple_stained_glass")
    h.pointed(28, 32, 1, 5, 47, 48)
    for x in (22, 38):
        for y in (6, 18, 27):
            h.pointed(x - 1, x + 1, y, y + 3, 57, 57, "purple_stained_glass_pane")
    # the throne on its steps, before the keep's door: one goes round it
    h.fill(25, 1, 42, 35, 1, 46, "polished_blackstone_bricks")
    h.fill(27, 2, 43, 33, 2, 45, "polished_blackstone_bricks")
    for x in range(25, 36):
        h.put(x, 1, 41, stair("polished_blackstone_brick", "south"))
    for x in range(27, 34):
        h.put(x, 2, 42, stair("polished_blackstone_brick", "south"))
    for x in range(25, 36):
        h.put(x, 1, 46, stair("polished_blackstone_brick", "north"))
    h.put(MID, 3, 44, stair("polished_blackstone", "south"))
    for x in (MID - 1, MID + 1):
        h.put(x, 3, 44, "polished_blackstone_brick_wall")
    h.fill(MID - 1, 3, 45, MID + 1, 6, 45, "polished_blackstone")
    h.put(MID, 7, 45, "polished_blackstone")
    h.put(MID, 5, 45, "red_nether_bricks")
    for x in (26, 34):
        h.fill(x, 2, 44, x, 3, 44, "polished_blackstone_brick_wall")
        h.put(x, 4, 44, "soul_lantern[hanging=false,waterlogged=false]")
    # inside the keep: books, the spoils
    h.fill(20, 0, 49, 40, 0, 55, "polished_deepslate")
    h.shelves(20, 55, 40, 55, 1, 5, "polished_blackstone_brick_slab[type=bottom,waterlogged=false]")
    h.fill(20, 1, 49, 20, 5, 54, "bookshelf")
    h.fill(40, 1, 49, 40, 5, 54, "bookshelf")
    h.table(28, 52, 32, 52, 1, "dark_oak", "red_carpet")
    for x in (28, 32):
        h.seat(x, 1, 53, "south", "dark_oak")
    h.chandelier(MID, 9, 52, 4, "dark_oak")
    h.spoils(23, 1, 54, "north", "minecraft:chests/stronghold_library")
    h.spoils(37, 1, 54, "north")
    h.spoils(35, 1, 54, "north")
    # swords for gravestones, dead trees
    for i, (x, z) in enumerate([(9, 16), (11, 24), (8, 31), (11, 39), (9, 47), (51, 15), (49, 23), (52, 32), (49, 40), (51, 48), (12, 10), (47, 10)]):
        tall = 3 + (i * 5) % 3
        across = i % 2 == 0
        h.fill(x, 1, z, x, tall, z, "polished_deepslate_wall")
        for d in (-1, 0, 1):
            h.put(x + (d if across else 0), tall + 1, z + (0 if across else d), "polished_blackstone" if d == 0
                  else slab("polished_blackstone", "bottom"))
        h.put(x, tall + 2, z, "polished_blackstone_wall")
        h.put(x, 0, z, "mossy_cobblestone")
    for x, z, s in ((8, 20, 1), (52, 27, -1), (8, 43, 1), (52, 44, -1)):
        h.line([(x, 1, z, 0), (x, 6, z, 0), (x + s, 9, z, 0)], "dark_oak_log[axis=y]")
        h.line([(x, 5, z, 0), (x - s, 7, z + 2, 0)], "dark_oak_log[axis=y]")
        h.line([(x, 6, z, 0), (x + s, 8, z - 2, 0)], "dark_oak_log[axis=y]")
    h.open(5, 5, 55, 56, 1, 12)
    return h


# --------------------------------------------------------------------------------------------------------------------- the oni's fortress
def oni():
    """A black ring of rock and horns round a fighting pit, its gate alight; at its back a red ogre's head as tall as a tower, its mouth the
    way in."""
    h = Keep("oni", 23)
    rock = [("blackstone", 6), ("basalt[axis=y]", 3), ("polished_blackstone", 1), ("cobbled_deepslate", 2)]
    brick = [("polished_blackstone_bricks", 8), ("cracked_polished_blackstone_bricks", 2)]
    bone = [("bone_block[axis=y]", 7), ("calcite", 3), ("smooth_sandstone", 1)]
    hide = [("red_terracotta", 7), ("red_nether_bricks", 3), ("red_concrete", 3)]
    jowl = [("red_nether_bricks", 4), ("red_terracotta", 2), ("nether_bricks", 1)]
    red, dark = "red_concrete", "black_concrete"
    h.disc(MID, MID, 29.6, 0, [("blackstone", 6), ("gravel", 2), ("basalt[axis=y]", 2), ("cobbled_deepslate", 2)])
    h.fill(26, 0, 0, 34, 0, 14, brick)
    # the ring: a rough wall, higher and lower as it goes, with horns
    for x in range(SIZE):
        for z in range(SIZE):
            d = math.hypot(x - MID, z - MID)
            if 26.2 < d <= 30.2 and not (24 <= x <= 36 and z < 12):
                a = math.atan2(z - MID, x - MID)
                top = 7 + 2.5 * math.sin(3 * a + 1) + 1.6 * math.sin(7 * a) + (2 if d < 28.4 else 0) + h.rng.random() * 1.4
                h.fill(x, 0, z, x, round(top), z, rock)
    for k in range(14):
        a = math.radians(-90 + 32 + k * (296 / 13))
        ux, uz = math.cos(a), math.sin(a)
        foot, tip = 27.2, 25.0
        h.line([(MID + ux * foot, 5, MID + uz * foot, 1.4), (MID + ux * 28.6, 11, MID + uz * 28.6, 1.1),
                (MID + ux * 27.4, 16, MID + uz * 27.4, 0.6), (MID + ux * tip, 19, MID + uz * tip, 0.0)], bone)
    # the gate: two horned pillars and a red bar across them
    for x in (23, 37):
        h.fill(x - 1, 0, 3, x + 1, 1, 5, brick)
        h.fill(x, 1, 4, x, 14, 4, red)
        for dx, dz in halls.STEP.values():
            h.fill(x + dx, 1, 4 + dz, x + dx, 2, 4 + dz, dark)
    h.fill(20, 11, 4, 40, 11, 4, red)
    h.fill(18, 15, 4, 42, 15, 4, red)
    h.fill(17, 16, 3, 43, 16, 5, dark)
    h.fill(19, 17, 4, 41, 17, 4, dark)
    for x, s in ((17, -1), (43, 1)):
        h.fill(x, 17, 3, x, 17, 5, dark)
        h.fill(x + s, 17, 4, x + s, 18, 4, dark)
    for x in range(20, 41, 4):  # it burns
        h.put(x, 18, 4, "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")
    h.fill(28, 12, 4, 32, 14, 4, dark)
    h.put(MID, 13, 4, LEAF)
    for x in (26, 34):
        h.lamp(x, 9, 4, 1)
    # the pit
    h.disc(MID, MID, 18.4, 0, brick)
    h.disc(MID, MID, 17.4, 0, "red_nether_bricks", 16.3)
    h.disc(MID, MID, 12.4, 0, "gilded_blackstone", 11.4)
    h.disc(MID, MID, 5.4, 0, "red_nether_bricks", 4.4)
    for k in range(8):
        a = math.pi / 4 * k + math.pi / 8
        for r in range(6, 12):
            h.put(round(MID + math.cos(a) * r), 0, round(MID + math.sin(a) * r), "chiseled_polished_blackstone" if r == 8 else "red_nether_bricks")
    for k in range(10):  # fire bowls round it, and between them stakes with banners
        a = math.radians(-90 + 36 + k * 32)
        x, z = round(MID + math.cos(a) * 20.4), round(MID + math.sin(a) * 20.4)
        if z > 41:
            continue
        h.fill(x, 1, z, x, 2, z, "polished_blackstone_wall")
        h.put(x, 3, z, "netherrack")
        for dx, dz in halls.STEP.values():
            h.put(x + dx, 3, z + dz, slab("blackstone", "top"))
        h.put(x, 4, z, "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")
    for x, z, f in ((8, 22, "east"), (8, 38, "east"), (52, 22, "west"), (52, 38, "west")):
        h.fill(x, 0, z, x, 9, z, "dark_oak_log[axis=y]")
        dx = halls.STEP[f][0]
        h.fill(x + dx, 9, z, x + 3 * dx, 9, z, "dark_oak_log[axis=x]")
        for d in (1, 2, 3):
            h.fill(x + dx * d, 5 + (d % 2), z, x + dx * d, 8, z, "red_wool")
            h.put(x + dx * d, 7, z, "black_wool" if d == 2 else "red_wool")
    # the head
    sx, sy, sz = 30.0, 12.0, 51.0

    def skull(x, y, z):
        u, v, w = (x - sx) / 11.5, (y - sy) / 10.5, (z - sz) / 9.0
        head = u * u + v * v + w * w <= 1.0 and y >= 4
        cheek = ((x - sx) / 8.6) ** 2 + ((y - 5) / 6.0) ** 2 + ((z - sz + 1.5) / 8.4) ** 2 <= 1.0
        brow = ((x - sx) / 10.6) ** 2 + ((y - 16.0) / 2.6) ** 2 + ((z - sz + 5.0) / 5.0) ** 2 <= 1.0
        jaw = abs(x - sx) <= 7.5 and 0 <= y <= 3 and sz - 9 <= z <= sz + 5 and (abs(x - sx) >= 5.5 or z >= sz + 4)
        return head or cheek or brow or jaw

    for x in range(16, 45):
        for z in range(38, 61):
            for y in range(0, 28):
                if skull(x, y, z):
                    deep = all(skull(x + a, y + b, z + c) for a, b, c in ((2, 0, 0), (-2, 0, 0), (0, 2, 0), (0, 0, 2), (0, 0, -2)))
                    h.put(x, y, z, "air" if deep and y > 0 else h.any(hide if y > 2 else jowl))
    for s in (-1, 1):  # the eyes, deep and burning
        ex = sx + s * 5.0
        for x in range(16, 45):
            for y in range(8, 17):
                for z in range(38, 50):
                    slant = (y - 12.2) - s * (x - ex) * 0.35
                    if ((x - ex) / 3.4) ** 2 + (slant / 2.5) ** 2 <= 1.0 and skull(x, y, z):
                        h.put(x, y, z, "air" if z < 46 else "black_concrete")
        for x in range(int(ex) - 1, int(ex) + 3):
            h.put(x - (1 if s > 0 else 0), 12, 46, "shroomlight")
        h.put(round(ex), 13, 46, "shroomlight")
        h.put(round(ex), 12, 45, "red_stained_glass")
    for y in range(7, 11):  # the nose
        for x in range(28, 33):
            if abs(x - MID) <= (11 - y) / 2:
                for z in range(38, 47):
                    if (x, y, z) in h.b and skull(x, y, z):
                        h.put(x, y, z, "air" if z < 45 else "black_concrete")
    h.fill(26, 1, 40, 34, 4, 48, "air")  # the mouth
    for i, x in enumerate(range(24, 37)):
        z = 42 if abs(x - MID) <= 4 else 43
        if x % 2 == 0:
            long = 2 if abs(x - MID) in (4, 6) else 1
            for y in range(6 - long, 6):
                h.put(x, y, z, "bone_block[axis=y]")
        if abs(x - MID) >= 5 and x % 2:
            h.put(x, 3, z + 1, "bone_block[axis=y]")
    h.fill(24, 6, 42, 36, 6, 43, "red_nether_bricks")
    h.fill(25, 5, 43, 35, 5, 47, "black_concrete")
    for x in (25, 35):
        h.fill(x, 1, 43, x, 5, 47, "black_concrete")
    for s in (-1, 1):  # the horns
        h.line([(sx + s * 9, 17, 50, 2.7), (sx + s * 15, 19, 49, 2.4), (sx + s * 20, 24, 48, 2.0), (sx + s * 21, 30, 46, 1.5),
                (sx + s * 18.5, 36, 44, 0.9), (sx + s * 16, 40, 42, 0.0)], bone)
        h.line([(sx + s * 11, 17, 49.5, 3.0), (sx + s * 12.4, 17.6, 49.4, 3.0)], LEAF)
        h.line([(sx + s * 20.8, 28, 46.7, 1.9), (sx + s * 21, 29, 46.3, 1.8)], LEAF)
    # inside: the hoard
    h.fill(24, 0, 44, 36, 0, 56, brick)
    h.fill(25, 1, 47, 35, 7, 55, "air")
    h.fill(26, 1, 41, 34, 4, 48, "air")
    h.fill(26, 0, 34, 34, 0, 46, brick)
    for x, y, z in ((26, 1, 54), (27, 1, 55), (26, 1, 55), (26, 2, 55), (34, 1, 55), (33, 1, 55), (34, 1, 54)):
        h.put(x, y, z, LEAF if y == 1 else WORN)
    for x in (25, 35):
        h.fill(x, 1, 48, x, 1, 48, "polished_blackstone_bricks")
        h.put(x, 2, 48, "lantern[hanging=false,waterlogged=false]")
    h.spoils(29, 1, 55, "north")
    h.spoils(31, 1, 55, "north")
    h.spoils(MID, 1, 55, "north", "minecraft:chests/bastion_treasure")
    # sake by the wall
    for x, z in ((12, 16), (13, 15), (12, 15), (47, 15), (48, 16), (48, 15), (11, 30), (49, 30)):
        h.put(x, 1, z, "barrel[facing=up,open=false]")
    h.put(12, 2, 15, "barrel[facing=up,open=false]")
    h.put(48, 2, 15, "barrel[facing=up,open=false]")
    for x in range(4, 57):
        for z in range(4, 57):
            if math.hypot(x - MID, z - MID) < 27 or 25 <= x <= 35 and z < 12:
                h.open(x, z, x, z, 1, 9)
    return h


# ------------------------------------------------------------------------------------------------------------- the storm jarl's hall
def hall():
    """A mead hall under a roof as steep as a ship's keel turned over, a jarl's shield over its door, within a palisade."""
    h = Keep("hall", 31)
    soil = [("grass_block[snowy=false]", 8), ("coarse_dirt", 2), ("podzol[snowy=false]", 1)]
    way = [("spruce_planks", 6), ("stripped_spruce_wood[axis=x]", 2)]
    plank = [("spruce_planks", 8), ("stripped_spruce_log[axis=y]", 1)]
    post = "dark_oak_log[axis=y]"
    h.fill(1, 0, 1, 59, 0, 59, soil)
    h.fill(26, 0, 1, 34, 0, 9, way)
    # the palisade, sharpened, on a bank of stones
    run = [(x, 2) for x in range(2, 59) if not 25 <= x <= 35] + [(x, 58) for x in range(2, 59)] + [(2, z) for z in range(3, 58)] + [(58, z) for z in range(3, 58)]
    for x, z in run:
        top = 5 + (x * 7 + z * 5) % 3 // 2
        h.fill(x, 0, z, x, 1, z, [("cobblestone", 3), ("mossy_cobblestone", 1)])
        h.fill(x, 2, z, x, top, z, "spruce_log[axis=y]")
        h.put(x, top + 1, z, "spruce_fence")
    # the watch towers at its corners, and either side of the gate
    for cx, cz in ((5, 5), (55, 5), (5, 55), (55, 55), (22, 4), (38, 4)):
        for dx in (-2, 2):
            for dz in (-2, 2):
                h.fill(cx + dx, 0, cz + dz, cx + dx, 13, cz + dz, post)
        h.fill(cx - 3, 9, cz - 3, cx + 3, 9, cz + 3, "spruce_planks")
        for x in range(cx - 3, cx + 4):
            for z in range(cz - 3, cz + 4):
                if max(abs(x - cx), abs(z - cz)) == 3:
                    h.put(x, 10, z, "spruce_fence")
        for dx in (-2, 2):
            for dz in (-2, 2):
                h.put(cx + dx, 10, cz + dz, post)
        h.hip(cx - 3, cz - 3, cx + 3, cz + 3, 14, 4, "dark_oak", "dark_oak_planks")
        h.lamp(cx, 12, cz, 1)
        h.put(cx, 14, cz, "dark_oak_planks")
    # the hall: x 13..47, z 9..56
    x0, x1, z0, z1 = 13, 47, 9, 56
    h.fill(x0, 0, z0, x1, 0, z1, way)
    h.disc(MID, MID, 11.4, 0, "dark_oak_planks", 10.3)
    h.disc(MID, MID, 10.3, 0, "stripped_dark_oak_wood[axis=x]")
    for k in range(8):  # a compass laid in the floor
        a = math.pi / 4 * k
        for q in range(1, 10 if k % 2 == 0 else 6):
            h.put(round(MID + math.cos(a) * q), 0, round(MID + math.sin(a) * q), "birch_planks")
    h.walls(x0, 1, z0, x1, 8, z1, plank)
    for z in list(range(z0, z1 + 1, 6)) + [z1]:
        for x in (x0, x1):
            h.fill(x, 0, z, x, 9, z, post)
    for x in (x0, 19, 25, 35, 41, x1):
        for z in (z0, z1):
            h.fill(x, 0, z, x, 9, z, post)
    h.ring(x0, 9, z0, x1, z1, "stripped_dark_oak_wood[axis=x]")
    # its roof: the eaves one out, one up for one in, the gable ends boarded
    for k in range(18):
        a, b, y = x0 - 1 + k, x1 + 1 - k, 9 + k
        for z in range(z0 - 2, z1 + 3):
            edge = z in (z0 - 2, z1 + 2)
            m = "dark_oak" if edge or (z - z0) % 6 == 0 else "spruce"
            if a < b:
                h.put(a, y, z, stair(m, "east"))
                h.put(b, y, z, stair(m, "west"))
                if k and not edge:
                    h.put(a, y - 1, z, stair(m, "west", "top") if z0 < z < z1 else "dark_oak_planks")
                    h.put(b, y - 1, z, stair(m, "east", "top") if z0 < z < z1 else "dark_oak_planks")
            else:
                h.put(a, y, z, "dark_oak_planks")
                h.put(a, y + 1, z, slab("dark_oak"))
        for z in (z0, z1):
            for x in range(a + 1, b):
                h.put(x, y, z, h.any(plank) if (x - MID) % 6 else "stripped_dark_oak_log[axis=y]")
        for z in range(z0 + 1, z1):
            for x in range(a + 2, b - 1):
                h.over(x, y, z, "air")
    # the trusses
    for z in range(z0 + 6, z1 - 2, 6):
        h.fill(x0 + 5, 14, z, x1 - 5, 14, z, "dark_oak_log[axis=x]")
        h.fill(MID, 15, z, MID, 25, z, post)
        for x in (24, 36):
            h.lamp(x, 11, z, 2)
        for x, f in ((x0 + 1, "east"), (x1 - 1, "west")):
            h.put(x, 8, z, stair("dark_oak", halls.OPP[f], "top"))
    # crossed beams over both gables, as long ships' prows
    for z in (z0 - 2, z1 + 2):
        for s in (-1, 1):
            h.line([(MID - s, 25, z, 0), (MID + s * 3, 31, z, 0), (MID + s * 5, 33, z, 0), (MID + s * 5, 35, z, 0)], "dark_oak_wood[axis=y]")
    # the front: great doors stood open under the jarl's shield, two axes crossed behind it
    h.fill(26, 1, z0, 34, 7, z0, "air")
    for x in (25, 35):
        h.fill(x, 1, z0 - 1, x, 9, z0 - 1, post)
        h.put(x, 5, z0 - 2, "wall_torch[facing=north]")
    h.fill(25, 8, z0 - 1, 35, 8, z0 - 1, "dark_oak_log[axis=x]")
    for s in (-1, 1):
        for i in range(-7, 8):
            h.put(MID + s * i, 15 + i, z0 - 1, "stripped_spruce_wood[axis=y]")
        for dx, y in ((4, 21), (5, 20), (5, 19), (6, 19), (6, 18), (7, 18), (7, 19), (7, 20), (8, 20), (8, 21), (8, 19), (6, 23), (5, 23), (5, 22), (4, 22)):
            h.put(MID + s * dx, y, z0 - 1, "polished_andesite" if (dx + y) % 3 else "smooth_stone")
    for x in range(-5, 6):
        for y in range(-5, 6):
            d = math.hypot(x, y)
            if d <= 5.3:
                h.put(MID + x, 15 + y, z0 - (1 if d > 4.4 else 2), "dark_oak_planks" if d > 4.4 else "iron_block" if d < 1.2
                      else "light_blue_concrete" if x * y > 0 or y == 0 else "white_concrete")
    # inside: tables along the walls, fire pits by the door and the throne, casks
    for x, back, front in ((16, "west", 17), (44, "east", 43)):
        for z in list(range(12, 19)) + list(range(41, 47)):
            h.put(x, 1, z, "spruce_fence")
            h.put(x, 2, z, "spruce_pressure_plate[powered=false]")
            h.put(x + (-1 if back == "west" else 1), 1, z, stair("dark_oak", back))
            h.put(front, 1, z, stair("dark_oak", halls.OPP[back]))
    for z in (14, 47):
        h.fill(27, 1, z - 1, 33, 1, z + 1, "cobbled_deepslate_slab[type=bottom,waterlogged=false]")
        for x in range(28, 33):
            h.put(x, 0, z, "cobblestone")
            h.put(x, 1, z, "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")
    for x, z in ((14, 21), (14, 22), (14, 23), (46, 21), (46, 22), (46, 23), (14, 37), (14, 38), (46, 37), (46, 38)):
        h.put(x, 1, z, "barrel[facing=%s,open=false]" % ("east" if x < 30 else "west"))
        if z in (22, 37):
            h.put(x, 2, z, "barrel[facing=%s,open=false]" % ("east" if x < 30 else "west"))
    # the high seat, a giant's, blue and white cloth down the wall behind it
    h.fill(23, 1, 50, 37, 1, 55, "dark_oak_planks")
    for x in range(23, 38):
        h.put(x, 1, 49, stair("dark_oak", "south"))
    h.fill(28, 2, 52, 32, 2, 54, "stripped_dark_oak_wood[axis=x]")
    h.fill(28, 2, 51, 32, 2, 51, stair("dark_oak", "south"))
    h.fill(28, 3, 54, 32, 8, 54, "stripped_dark_oak_wood[axis=y]")
    h.fill(29, 3, 53, 31, 3, 53, "white_carpet")
    for x in (28, 32):
        h.fill(x, 3, 52, x, 4, 53, "dark_oak_planks")
        h.put(x, 9, 54, "white_concrete")
        h.put(x, 10, 54, "white_concrete")
    h.fill(29, 9, 54, 31, 9, 54, "dark_oak_planks")
    for x in (25, 26, 34, 35):
        h.fill(x, 4, 55, x, 12, 55, "white_wool" if x in (25, 35) else "blue_wool")
    h.spoils(24, 2, 54, "north", "minecraft:chests/shipwreck_treasure")
    h.spoils(36, 2, 54, "north")
    h.spoils(34, 2, 54, "north", "minecraft:chests/shipwreck_supply")
    # outside: boats' ribs, stacks of wood, pines
    for x, z in ((7, 14), (8, 30), (52, 26), (53, 40), (7, 46), (53, 12)):
        h.line([(x, 1, z, 0), (x, 8, z, 0)], "spruce_log[axis=y]")
        for y in range(3, 11):
            q = max(0, (11 - y) // 2 - (y % 2))
            for dx in range(-q, q + 1):
                for dz in range(-q, q + 1):
                    if abs(dx) + abs(dz) <= q + 0:
                        h.over(x + dx, y, z + dz, "spruce_leaves[distance=1,persistent=true,waterlogged=false]")
        h.over(x, 9, z, "spruce_leaves[distance=1,persistent=true,waterlogged=false]")
    h.fill(8, 1, 37, 10, 2, 40, "spruce_log[axis=x]")
    h.fill(50, 1, 32, 52, 2, 35, "spruce_log[axis=x]")
    h.open(3, 3, 57, 57, 1, 10)
    return h


# --------------------------------------------------------------------------------------------------------------------- the Marines' bastion
def bastion():
    """White walls with cannons on them round a drill yard, and over it a hall of three storeys under roofs as green as the sea."""
    h = Keep("bastion", 47)
    white = [("white_concrete", 9), ("quartz_bricks", 2)]
    base = [("polished_andesite", 5), ("stone_bricks", 2)]
    trim, sea = "blue_concrete", "dark_prismarine"
    stone = [("smooth_stone", 6), ("polished_andesite", 2), ("stone", 1)]
    h.fill(1, 0, 1, 59, 0, 59, stone)
    h.fill(27, 0, 0, 33, 0, 14, "polished_andesite")
    # the walls: three thick, a walk on them
    for t in range(3):
        a, b = 3 + t, 57 - t
        for v in range(a, b + 1):
            for x, z in ((v, a), (v, b), (a, v), (b, v)):
                h.fill(x, 0, z, x, 1, z, base)
                h.fill(x, 2, z, x, 8, z, white)
                h.put(x, 9, z, "polished_andesite")
                if t in (0, 2):
                    h.put(x, 7, z, trim)
    outer = [(v, 3) for v in range(3, 58)] + [(57, v) for v in range(4, 58)] + [(v, 57) for v in range(56, 2, -1)] + [(3, v) for v in range(56, 3, -1)]
    h.crenels(outer, 10, white, None)
    for v in range(12, 50, 7):  # the cannons
        if abs(v - MID) < 6:
            continue
        for x, z, ax, dx, dz in ((v, 4, "z", 0, -1), (v, 56, "z", 0, 1), (4, v, "x", -1, 0), (56, v, "x", 1, 0)):
            h.put(x, 10, z, "polished_basalt[axis=%s]" % ax)
            h.put(x + dx, 10, z + dz, "polished_basalt[axis=%s]" % ax)
            h.put(x + dx, 11, z + dz, "air")
            h.put(x + 2 * dx, 10, z + 2 * dz, "polished_basalt[axis=%s]" % ax)
            h.put(x - dx, 10, z - dz, "dark_oak_planks")
    # its corner towers
    for cx in (6, 54):
        for cz in (6, 54):
            h.fill(cx - 5, 0, cz - 5, cx + 5, 1, cz + 5, base)
            h.fill(cx - 5, 2, cz - 5, cx + 5, 16, cz + 5, white)
            h.fill(cx - 4, 1, cz - 4, cx + 4, 15, cz + 4, "air")
            h.fill(cx - 4, 9, cz - 4, cx + 4, 9, cz + 4, "polished_andesite")
            for y in (8, 14):
                h.ring(cx - 5, y, cz - 5, cx + 5, cz + 5, trim)
            h.ring(cx - 6, 16, cz - 6, cx + 6, cz + 6, lambda f: stair("smooth_quartz", halls.OPP[f], "top"))
            for x in (cx - 6, cx + 6):
                for z in (cz - 6, cz + 6):
                    h.put(x, 16, z, slab("smooth_quartz", "top"))
            h.hip(cx - 6, cz - 6, cx + 6, cz + 6, 17, 7, sea, sea)
            h.put(cx, 24, cz, "dark_prismarine")
            h.put(cx, 25, cz, "lightning_rod[facing=up,powered=false,waterlogged=false]")
            for d in (-2, 2):
                for y in (4, 11):
                    for x, z in ((cx + d, cz - 5), (cx + d, cz + 5), (cx - 5, cz + d), (cx + 5, cz + d)):
                        h.put(x, y, z, "light_blue_stained_glass_pane")
                        h.put(x, y + 1, z, "light_blue_stained_glass_pane")
    # the gate
    h.fill(23, 0, 1, 37, 14, 7, white)
    h.fill(23, 0, 1, 37, 1, 7, base)
    h.ring(23, 12, 1, 37, 7, trim)
    h.fill(24, 10, 2, 36, 13, 6, "air")
    h.fill(24, 9, 2, 36, 9, 6, "polished_andesite")
    h.crenels([(x, 1) for x in range(23, 38)] + [(x, 7) for x in range(23, 38)], 15, white, None)
    h.fill(23, 14, 1, 37, 14, 7, "polished_andesite")
    for y in range(1, 9):
        half = 4 if y <= 5 else 3 if y == 6 else 2 if y == 7 else 0
        if half:
            h.fill(MID - half, y, 1, MID + half, y, 7, "air")
    for x in range(28, 33):
        h.put(x, 7, 4, "iron_bars")
    for x in (24, 36):  # white and blue down either side
        h.fill(x, 3, 0, x, 11, 0, "white_wool")
        h.fill(x, 5, 0, x, 6, 0, "blue_wool")
        h.fill(x, 9, 0, x, 9, 0, "blue_wool")
    # the yard: a compass rose
    h.disc(MID, 29, 14.4, 0, "white_concrete", 13.3)
    h.disc(MID, 29, 13.3, 0, "light_gray_concrete")
    for dx in range(-13, 14):
        for dz in range(-13, 14):
            d = math.hypot(dx, dz)
            if d <= 13:
                a = abs(((math.atan2(dz, dx) / (math.pi / 4)) + 0.5) % 1.0 - 0.5)
                k = round(math.atan2(dz, dx) / (math.pi / 4)) % 2
                if a * d * 0.785 < (1.0 - d / (13.0 if k == 0 else 8.5)) * (2.6 if k == 0 else 2.0):
                    left = ((math.atan2(dz, dx) / (math.pi / 4)) + 0.5) % 1.0 < 0.5
                    h.put(MID + dx, 0, 29 + dz, "blue_concrete" if left else "light_blue_concrete")
    # the hall: three storeys, each a step in, each under its own green roof
    tiers = ((12, 43, 48, 55, 1, 9), (16, 45, 44, 54, 10, 17), (21, 46, 39, 53, 18, 25))
    for i, (a, c, b, d, y0, y1) in enumerate(tiers):
        h.fill(a, y0 - 1, c, b, y0 - 1, d, "polished_andesite")
        h.walls(a, y0, c, b, y1, d, white)
        for x in range(a, b + 1, 4):
            for z in (c, d):
                h.fill(x, y0, z, x, y1, z, "quartz_pillar[axis=y]")
        for x in (a, b):
            for z in (c, d):
                h.fill(x, y0, z, x, y1, z, "quartz_pillar[axis=y]")
        h.ring(a, y1, c, b, d, trim)
        h.ring(a - 1, y1 + 1, c - 1, b + 1, d + 1, lambda f: stair("smooth_quartz", halls.OPP[f], "top"))
        for x in (a - 1, b + 1):
            for z in (c - 1, d + 1):
                h.put(x, y1 + 1, z, slab("smooth_quartz", "top"))
        h.fill(a, y1 + 1, c, b, y1 + 1, d, "polished_andesite")
    # the roofs' skirts, and the great roof
    for i, (a, c, b, d, y0, y1) in enumerate(tiers[:2]):
        for k in range(2):
            h.ring(a - 1 + k, y1 + 2 + k, c - 1 + k, b + 1 - k, d + 1 - k, lambda f: stair(sea, halls.OPP[f]))
        n = tiers[i + 1]
        h.fill(n[0] + 1, y1 + 2, n[1] + 1, n[2] - 1, y1 + 3, n[3] - 1, "air")
    a, c, b, d, y0, y1 = tiers[2]
    h.hip(a - 1, c - 1, b + 1, d + 1, y1 + 2, 5, sea, sea, sea)
    h.fill(MID - 3, y1 + 7, 49, MID + 3, y1 + 7, 50, sea)
    for (a, c, b, d, y0, y1) in tiers:  # its windows
        for x in range(a + 2, b - 1, 4):
            if y0 == 1 and abs(x - MID) < 4:
                continue
            for z in (c, d):
                h.fill(x, y0 + 2, z, x, y0 + 4, z, "light_blue_stained_glass_pane")
    # the flag over it
    h.fill(MID, 33, 49, MID, 47, 49, "iron_bars")
    for x in range(1, 12):
        for y in range(38, 46):
            wave = round(0.9 * math.sin(x * 0.7))
            h.put(MID + x, y, 49 + wave, "blue_wool" if y in (39, 40, 43, 44) and x > 1 else "white_wool")
    # its door between columns, and inside: a gambler's table, desks, the spoils behind them
    h.fill(28, 1, 43, 32, 5, 43, "air")
    for x in (26, 34):
        h.fill(x, 1, 41, x, 7, 41, "quartz_pillar[axis=y]")
    h.fill(25, 8, 41, 35, 8, 42, "smooth_quartz")
    for x in range(25, 36):
        h.put(x, 9, 41, slab("smooth_quartz"))
        h.put(x, 9, 42, slab("smooth_quartz"))
    h.fill(13, 1, 44, 47, 8, 54, "air")
    for x in (20, 40):
        h.fill(x, 1, 49, x, 8, 49, "quartz_pillar[axis=y]")
    h.fill(27, 1, 47, 33, 1, 49, "dark_oak_planks")
    h.fill(27, 2, 47, 33, 2, 49, "green_carpet")
    for x in range(27, 34, 2):
        h.seat(x, 1, 50, "south", "dark_oak")
    for x in (16, 44):
        h.lamp(x, 7, 48, 1)
        h.table(x - 1, 52, x + 1, 52, 1, "dark_oak")
        h.seat(x, 1, 53, "south", "dark_oak")
    h.lamp(MID, 6, 48, 2)
    for x in (24, 36):
        h.lamp(x, 7, 48, 1)
    h.spoils(28, 1, 54, "north")
    h.spoils(32, 1, 54, "north")
    h.spoils(MID, 1, 54, "north", "minecraft:chests/stronghold_library")
    h.shelves(14, 54, 26, 54, 1, 3)
    h.shelves(34, 54, 46, 54, 1, 3)
    # lamps round the yard
    for x, z in ((12, 14), (48, 14), (12, 36), (48, 36)):
        h.fill(x, 1, z, x, 4, z, "stone_brick_wall")
        h.put(x, 5, z, "sea_lantern")
        h.put(x, 6, z, slab("smooth_quartz"))
    h.open(6, 6, 54, 54, 1, 10)
    return h


# ----------------------------------------------------------------------------------------------------------------- the dragon slayer's dojo
def dojo():
    """A walled garden of raked sand, stones, a pond and cherry trees, a duelling floor in its middle, and behind it a pagoda; the skull of a
    dragon lies where it fell."""
    h = Keep("dojo", 59)
    plaster = [("white_terracotta", 1), ("calcite", 5)]
    foot = [("cobblestone", 4), ("stone_bricks", 3), ("mossy_cobblestone", 1)]
    tile = "deepslate_tile"
    beam = "dark_oak_log[axis=y]"
    red = "stripped_mangrove_log[axis=y]"
    raked = [("smooth_sandstone", 7), ("cut_sandstone", 2)]
    h.fill(1, 0, 1, 59, 0, 59, "grass_block[snowy=false]")
    # the garden wall under its little roof
    for (x0, z0, x1, z1) in ((3, 3, 57, 3), (3, 57, 57, 57), (3, 3, 3, 57), (57, 3, 57, 57)):
        along = "x" if z0 == z1 else "z"
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                v = x if along == "x" else z
                h.fill(x, 0, z, x, 1, z, foot)
                h.fill(x, 2, z, x, 4, z, beam if v % 6 == 3 else h.any(plaster))
                h.put(x, 5, z, "dark_oak_planks")
                h.put(x, 6, z, slab(tile))
                for d, f in ((-1, "south" if along == "x" else "east"), (1, "north" if along == "x" else "west")):
                    q = (x, 5, z + d) if along == "x" else (x + d, 5, z)
                    h.over(*q, stair(tile, f))
    # the gate: a two storeyed one, red posts
    h.fill(24, 0, 1, 36, 0, 6, "stone_bricks")
    h.fill(24, 1, 1, 36, 6, 6, "air")
    for x in (24, 27, 33, 36):
        for z in (2, 5):
            h.fill(x, 1, z, x, 6, z, red)
    for z in (2, 5):
        h.fill(24, 7, z, 36, 7, z, "stripped_mangrove_log[axis=x]")
        for x in (25, 26, 34, 35):
            h.fill(x, 1, z, x, 6, z, "calcite" if z == 5 else "air")
    h.fill(23, 8, 1, 37, 8, 6, "dark_oak_planks")
    h.hip(21, 0, 39, 7, 8, 2, tile, "deepslate_tiles", "deepslate_tiles")
    h.fill(26, 10, 2, 34, 12, 5, h.any(plaster))
    for x in (26, 30, 34):
        for z in (2, 5):
            h.fill(x, 10, z, x, 12, z, red)
    h.hip(23, 0, 37, 7, 13, 4, tile, "deepslate_tiles", "deepslate_tiles")
    h.fill(27, 17, 3, 33, 17, 4, slab(tile))
    for x in (28, 32):
        h.lamp(x, 6, 2, 0)
    # the way in, stones in raked sand
    for x in range(8, 53):
        for z in range(9, 44):
            h.put(x, 0, z, h.any(raked) if (x + (z // 3)) % 4 else "sandstone")
    h.fill(28, 0, 6, 32, 0, 18, [("stone_bricks", 4), ("mossy_stone_bricks", 1), ("smooth_stone", 2)])
    # the duelling floor
    h.fill(17, 0, 17, 43, 0, 43, "dark_oak_planks")
    h.fill(18, 0, 18, 42, 0, 42, "spruce_planks")
    for k in range(18, 43, 4):
        h.fill(k, 0, 18, k, 0, 42, "stripped_spruce_wood[axis=z]")
    h.disc(MID, MID, 9.4, 0, "red_concrete", 8.4)
    h.disc(MID, MID, 2.4, 0, "red_concrete")
    for x in (17, 43):
        for z in (17, 43):
            h.put(x, 1, z, "stone_brick_wall")
            h.put(x, 2, z, "chiseled_stone_bricks")
            h.put(x, 3, z, "lantern[hanging=false,waterlogged=false]")
            h.put(x, 0, z, "stone_bricks")
    # the pagoda: three storeys, each smaller, their eaves turned up at the corners
    h.fill(16, 0, 45, 44, 0, 57, "stone_bricks")
    storeys = ((18, 46, 42, 56, 1, 6), (21, 47, 39, 55, 10, 14), (24, 48, 36, 54, 18, 22))
    for i, (a, c, b, d, y0, y1) in enumerate(storeys):
        h.fill(a, y0 - 1, c, b, y0 - 1, d, "dark_oak_planks" if i else "spruce_planks")
        h.walls(a, y0, c, b, y1, d, plaster)
        for x in range(a, b + 1, 3):
            for z in (c, d):
                h.fill(x, y0, z, x, y1, z, red)
        for z in range(c, d + 1, (d - c) // 2):
            for x in (a, b):
                h.fill(x, y0, z, x, y1, z, red)
        for x in range(a + 1, b, 3):
            if i == 0 and 27 <= x <= 32:
                continue
            for q in (x, x + 1):
                for z in (c, d):
                    h.fill(q, y0 + 1, z, q, y0 + 3, z, "white_stained_glass_pane")
        h.ring(a, y1, c, b, d, "stripped_mangrove_log[axis=x]")
        steps = 3 if i < 2 else 5
        h.hip(a - 3, c - 3 if i else c - 2, b + 3, d + (2 if d + 3 > 58 else 3), y1 + 1, steps, tile, "deepslate_tiles", "deepslate_tiles")
        z0, z1 = c - 3 if i else c - 2, d + (2 if d + 3 > 58 else 3)
        for x, s in ((a - 3, -1), (b + 3, 1)):
            for z, t in ((z0, -1), (z1, 1)):
                h.put(x, y1 + 2, z, slab(tile))
                h.over(x, y1, z, "dark_oak_fence")
                h.lamp(x, y1 - 1, z, 0)
        if i < 2:
            n = storeys[i + 1]
            h.fill(n[0], y1 + 3, n[1], n[2], n[4] - 1, n[3], "dark_oak_planks")
    h.fill(28, 28, 50, 32, 28, 52, "deepslate_tiles")
    h.fill(MID, 28, 51, MID, 31, 51, LEAF)
    h.put(MID, 32, 51, "lightning_rod[facing=up,powered=false,waterlogged=false]")
    # inside: mats, a low table, blades' racks, the spoils
    h.fill(19, 1, 47, 41, 6, 55, "air")
    h.fill(28, 1, 46, 32, 4, 46, "air")
    h.fill(28, 5, 46, 32, 5, 46, "stripped_mangrove_log[axis=x]")
    for x in range(19, 42):
        for z in range(47, 56):
            h.put(x, 0, z, "bamboo_mosaic" if (x // 3 + z // 3) % 2 else "bamboo_planks")
    for x in (22, MID, 38):
        h.lamp(x, 7, 51, 1)
    h.fill(28, 1, 52, 32, 1, 52, slab("dark_oak", "top"))
    for x in (28, 30, 32):
        h.put(x, 1, 53, "red_carpet")
    for x in (20, 21, 39, 40):
        h.fill(x, 1, 55, x, 2, 55, "chiseled_bookshelf[facing=north,slot_0_occupied=true,slot_1_occupied=true,slot_2_occupied=false,"
               "slot_3_occupied=true,slot_4_occupied=false,slot_5_occupied=true]")
    h.spoils(24, 1, 55, "north", "minecraft:chests/village/village_weaponsmith")
    h.spoils(36, 1, 55, "north")
    h.spoils(MID, 1, 55, "north", "minecraft:chests/simple_dungeon")
    # the pond, its bridge, stones, lanterns, cherry trees
    for x in range(44, 55):
        for z in range(10, 26):
            d = ((x - 49.5) / 5.0) ** 2 + ((z - 18) / 7.0) ** 2
            if d <= 1.0:
                h.put(x, 0, z, "water[level=0]" if d < 0.72 else h.any(foot))
                h.put(x, -1, z, "clay")
    for x in range(44, 56):
        h.put(x, 0, 18, "mangrove_planks")
        for z in (17, 19):
            if x % 3 == 2:
                h.put(x, 0, z, "mangrove_planks")
                h.put(x, 1, z, "mangrove_fence")
    for x, z in ((47, 13), (51, 22), (52, 14)):
        h.put(x, 1, z, "lily_pad")
    for x, z, k in ((10, 14, 1), (12, 15, 0), (47, 31, 1), (49, 33, 0), (48, 33, 1), (10, 37, 1)):
        h.fill(x, 1, z, x, 1 + k, z, "mossy_cobblestone" if k else "stone")
        h.put(x + 1, 1, z, "stone")
    for x, z in ((12, 20), (12, 40), (48, 40)):
        h.put(x, 1, z, "stone_brick_wall")
        h.put(x, 2, z, "chiseled_stone_bricks")
        h.put(x, 3, z, "lantern[hanging=false,waterlogged=false]")
    pink = "cherry_leaves[distance=1,persistent=true,waterlogged=false]"
    for x, z, s in ((8, 8, 1), (52, 7, -1), (8, 48, 1), (53, 44, -1), (9, 27, 1)):
        h.put(x, 0, z, "dirt")
        h.line([(x, 1, z, 0), (x, 4, z, 0), (x + s, 6, z, 0), (x + 2 * s, 8, z + 1, 0)], "cherry_log[axis=y]")
        h.line([(x, 4, z, 0), (x - s, 6, z - 1, 0), (x - 2 * s, 7, z - 1, 0)], "cherry_log[axis=y]")
        for cx, cy, cz, q in ((x + 2 * s, 9, z + 1, 3.2), (x - 2 * s, 8, z - 1, 2.6), (x, 9, z, 2.8)):
            for dx in range(-4, 5):
                for dy in range(-2, 3):
                    for dz in range(-4, 5):
                        if (dx * dx + dz * dz) / (q * q) + dy * dy / 3.4 <= 1.0 and 0 <= cx + dx < SIZE and 0 <= cz + dz < SIZE:
                            h.over(cx + dx, cy + dy, cz + dz, pink)
    # the dragon's skull
    bone = [("bone_block[axis=x]", 5), ("bone_block[axis=y]", 3), ("calcite", 2)]
    for x in range(5, 15):
        for y in range(0, 8):
            for z in range(26, 40):
                u, v, w = (x - 9.5), y, z
                head = (u / 3.6) ** 2 + ((v - 3.2) / 2.9) ** 2 + ((w - 35.5) / 3.2) ** 2 <= 1.0
                snout = abs(u) <= 2.2 - (33 - w) * 0.12 and 2 <= v <= 4.2 - (33 - w) * 0.12 and 27 <= w <= 34
                jaw = abs(u) <= 2.0 - (33 - w) * 0.1 and v <= 0.9 and 28 <= w <= 35
                if head or snout or jaw:
                    h.put(x, max(1, y) if jaw else y, z, h.any(bone))
    for x in (7, 12):
        h.put(x, 4, 33, "black_concrete")
        h.put(x, 4, 34, "black_concrete")
        s = -1 if x == 7 else 1
        h.line([(x, 5, 37, 0.6), (x + s, 7, 40, 0.5), (x + 2 * s, 9, 42, 0.0)], bone)
    for z in (28, 30, 32):
        for x in (8, 11):
            h.put(x, 1, z, "bone_block[axis=y]")
            h.over(x, 2, z, "bone_block[axis=y]")
    h.open(4, 4, 56, 56, 1, 8)
    return h


KEEPS = {"dojo": dojo, "bastion": bastion, "hall": hall, "oni": oni, "gothic": gothic}


def front(blocks, s=8, z0=0, z1=SIZE):
    """From the gate, straight on, from z0 to z1: what stands first in the way, darker the further back."""
    from PIL import Image, ImageDraw
    high = max(p[1] for p in blocks) + 1
    img = Image.new("RGB", (SIZE * s, high * s), (150, 190, 225))
    dr = ImageDraw.Draw(img)
    near = {}
    for (x, y, z), state in blocks.items():
        if z0 <= z <= z1 and state != "air" and z < near.get((x, y), (99, ""))[0]:
            near[(x, y)] = (z, state)
    for (x, y), (z, state) in near.items():
        k = 1.15 - 0.55 * (z - z0) / max(1, z1 - z0)
        c = tuple(min(255, int(v * k)) for v in sv.colour(sv.parted(state)[0]))
        dr.rectangle(((SIZE - 1 - x) * s, (high - 1 - y) * s, (SIZE - x) * s - 1, (high - y) * s - 1), fill=c)
    return img


def main():
    sv.MORE[:0] = [("gilded_blackstone", (70, 50, 40)), ("blackstone", (44, 38, 44)), ("basalt", (76, 76, 82)), ("red_nether_brick", (80, 16, 20)),
                   ("nether_brick", (46, 24, 28)), ("crying_obsidian", (52, 18, 84)), ("obsidian", (20, 16, 32)), ("netherrack", (110, 50, 50)),
                   ("raw_gold", (222, 170, 60)), ("soul_lantern", (120, 230, 235)), ("soul_", (120, 230, 235)), ("coarse_dirt", (110, 80, 55)),
                   ("podzol", (92, 64, 32)), ("dark_prismarine", (52, 92, 78)), ("quartz_bricks", (234, 229, 222)),
                   ("cherry_leaves", (238, 170, 205))]
    want = [a for a in sys.argv[2:]] or list(KEEPS)
    wrong = 0
    made = {}
    for name in want:
        h = KEEPS[name]()
        faults = growth.faults(h, (MID, 1, 0))
        for x in range(MID - ARENA, MID + ARENA + 1):
            for z in range(MID - ARENA, MID + ARENA + 1):
                if math.hypot(x - MID, z - MID) < ARENA and (any(h.b.get((x, y, z), "air") != "air" for y in range(1, 9)) or (x, 0, z) not in h.b):
                    faults.append(f"the arena is not open at {(x, z)}")
        if (MID, 1, MID) not in h.walked:
            faults.append("no way to the warlord")
        for f in faults[:12]:
            print(f"{name}: {f}")
        wrong += len(faults)
        made[name] = h
        print(name, len(h.b), "blocks,", len(faults), "faults, high", max(p[1] for p in h.b))
        if len(sys.argv) > 1:
            shown = {k: v for k, v in h.b.items() if v != "air"}
            front(shown, 8, 8 if name == "oni" else 0).save(os.path.join(sys.argv[1], f"{name}_front.png"))
            for corner in (1, 3):
                sv.seen(shown, f"{name} {corner}", 8, corner).save(os.path.join(sys.argv[1], f"{name}_{corner}.png"))
    if wrong:
        raise SystemExit(f"{wrong} faults")
    if len(want) == len(KEEPS):
        write(made)


def write(made):
    """The strongholds as the game's data: their blocks, each the one piece of a structure of its own, all tried by one structure set."""
    out = os.path.join(DATA, "structures", "stronghold")
    town.clear(out)
    size = 0
    for name, h in made.items():
        root, under, _ = growth.structure(h, SIZE, SIZE)
        if under != UNDER[name]:
            raise SystemExit(f"{name}: {under} layers under the ground")
        path = os.path.join(out, name + ".nbt")
        town.write_nbt(path, root)
        size += os.path.getsize(path)
        town.write_json(os.path.join(DATA, "worldgen", "template_pool", "stronghold", name + ".json"), {
            "fallback": "minecraft:empty",
            "elements": [{"weight": 1, "element": {"element_type": "minecraft:single_pool_element", "projection": "rigid",
                                                   "location": "hexhaki:stronghold/" + name, "processors": "minecraft:empty"}}]})
        town.write_json(os.path.join(DATA, "worldgen", "structure", "stronghold_" + name + ".json"), {
            "type": "minecraft:jigsaw", "biomes": "#hexhaki:has_structure/sea_village", "step": "surface_structures",
            # its ground is made flat under it and opened over it; nothing but its own people is ever born inside
            "terrain_adaptation": "beard_box", "project_start_to_heightmap": "WORLD_SURFACE_WG", "start_height": {"absolute": -under},
            "start_pool": "hexhaki:stronghold/" + name, "size": 1, "max_distance_from_center": 80, "use_expansion_hack": False,
            "spawn_overrides": {k: {"bounding_box": "full", "spawns": []} for k in ("monster", "creature", "ambient")}})
    town.write_json(os.path.join(DATA, "worldgen", "structure_set", "strongholds.json"), {
        "placement": {"type": "minecraft:random_spread", "salt": 1429874327, "spacing": 6, "separation": 3},
        "structures": [{"structure": "hexhaki:stronghold_" + n, "weight": 1} for n in made]})
    # where the gilded stone lies: the strongholds of worlds that were made with gold in its place are gone through for it (server/Gilding)
    with open(os.path.join(DATA, "stronghold_gilt.txt"), "w", encoding="utf-8") as f:
        for name, h in made.items():
            for (x, y, z), state in sorted(h.b.items()):
                if state in (LEAF, WORN):
                    f.write(f"{name.upper()} {x} {y + UNDER[name]} {z} {'minecraft:gold_block' if state == LEAF else 'minecraft:raw_gold_block'}\n")
    print(f"Strongholds: {len(made)}, {size // 1024} KB")


if __name__ == "__main__":
    main()
