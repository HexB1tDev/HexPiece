#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The great houses of the islands' towns, built block by block: a mayor's manor and a noble's estate for each of the two kinds of town
(tools/village3_build.py's: the European town, all cobble, timber and coloured roofs, and the Greek village of white walls and wooden
roofs). tools/village_growth.py writes them as structures, with the towns' further houses.

Every house stands in its own walled grounds; its front, with the gate, looks north (z 0). Layer 0 is the ground's own top block; one
walks on it, and in the ground floor's rooms, at y 1. What is not written stays as it is; what is written as air is opened.
"""
import random

OPP = {"north": "south", "south": "north", "west": "east", "east": "west"}
STEP = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}


class House:
    """Blocks by place (state texts), with the loot of its chests and where its people stand."""

    def __init__(self, name, seed):
        self.name = name
        self.b = {}
        self.loot = {}
        self.spots = []
        self.rng = random.Random(seed)

    def put(self, x, y, z, state):
        self.b[(x, y, z)] = state

    def over(self, x, y, z, state):
        """Only where nothing stands yet."""
        self.b.setdefault((x, y, z), state)

    def fill(self, x0, y0, z0, x1, y1, z1, state):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for y in range(min(y0, y1), max(y0, y1) + 1):
                for z in range(min(z0, z1), max(z0, z1) + 1):
                    self.b[(x, y, z)] = self.any(state)

    def any(self, state):
        """One of several by weight, if {@code state} is such a mixture."""
        if isinstance(state, str):
            return state
        return self.rng.choices([s for s, _ in state], [w for _, w in state])[0]

    def walls(self, x0, y0, z0, x1, y1, z1, state):
        """The four walls of a room, its corners included, open inside."""
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                edge = x in (x0, x1) or z in (z0, z1)
                for y in range(y0, y1 + 1):
                    if edge:
                        self.b[(x, y, z)] = self.any(state)
                    else:
                        self.b[(x, y, z)] = "air"

    def ring(self, x0, y, z0, x1, z1, state):
        """One layer of the four sides; {@code state} may take the side it is on (a function of facing outward)."""
        for x in range(x0, x1 + 1):
            for f, z in (("north", z0), ("south", z1)):
                self.b[(x, y, z)] = state(f) if callable(state) else self.any(state)
        for z in range(z0 + 1, z1):
            for f, x in (("west", x0), ("east", x1)):
                self.b[(x, y, z)] = state(f) if callable(state) else self.any(state)

    # ---------------------------------------------------------------------------------------------------------------- doors and windows
    def door(self, x, z, facing, wood, y=1, hinge="left"):
        """A door one walks through toward {@code facing}."""
        for h, half in ((0, "lower"), (1, "upper")):
            self.put(x, y + h, z, f"{wood}_door[facing={facing},half={half},hinge={hinge},open=false,powered=false]")

    def doors(self, x, z, facing, wood, y=1):
        """A pair of doors side by side: (x, z) the one on the left of who walks in, the other on their right."""
        dx, dz = {"north": (1, 0), "south": (-1, 0), "east": (0, 1), "west": (0, -1)}[facing]
        self.door(x, z, facing, wood, y, "left")
        self.door(x + dx, z + dz, facing, wood, y, "right")

    def window(self, x, y, z, out, tall=2, glass="glass_pane", sill=None, shutter=None, box=None, head=None):
        """A window in the wall at (x, z) looking {@code out}: its glass, and outside a sill, shutters, a box of flowers, a head."""
        dx, dz = STEP[out]
        for h in range(tall):
            self.put(x, y + h, z, glass)
        if sill:
            self.over(x + dx, y - 1, z + dz, f"{sill}[facing={OPP[out]},half=top]" if sill.endswith("stairs") else f"{sill}[type=top]")
        if box:
            self.b[(x + dx, y - 1, z + dz)] = f"{box}_trapdoor[facing={out},half=top,open=false,powered=false]"
        if head:
            self.over(x + dx, y + tall, z + dz, f"{head}[facing={OPP[out]},half=bottom]" if head.endswith("stairs") else f"{head}[type=bottom]")
        if shutter:
            for side in (-1, 1):
                sx, sz = (side, 0) if dx == 0 else (0, side)
                for h in range(tall):
                    self.over(x + dx + sx, y + h, z + dz + sz, f"{shutter}_trapdoor[facing={out},half=bottom,open=true,powered=false]")

    # ------------------------------------------------------------------------------------------------------------------------- roofs
    def hip(self, x0, z0, x1, z1, y, steps, stairs, core, top=None):
        """A roof rising {@code steps} from all four sides: its eaves at (x0..x1, z0..z1) on layer y, {@code top} laid over the hollow."""
        for k in range(steps):
            a, b, c, d = x0 + k, x1 - k, z0 + k, z1 - k
            if a > b or c > d:
                return
            for x in range(a, b + 1):
                self.b[(x, y + k, c)] = f"{stairs}[facing=south,half=bottom]" if c != d else core
                self.b[(x, y + k, d)] = f"{stairs}[facing=north,half=bottom]" if c != d else core
            for z in range(c, d + 1):
                self.b[(a, y + k, z)] = f"{stairs}[facing=east,half=bottom]" if a != b else core
                self.b[(b, y + k, z)] = f"{stairs}[facing=west,half=bottom]" if a != b else core
            if a != b and c != d:
                self.b[(a, y + k, c)] = f"{stairs}[facing=south,half=bottom,shape=outer_left]"
                self.b[(b, y + k, c)] = f"{stairs}[facing=south,half=bottom,shape=outer_right]"
                self.b[(a, y + k, d)] = f"{stairs}[facing=north,half=bottom,shape=outer_right]"
                self.b[(b, y + k, d)] = f"{stairs}[facing=north,half=bottom,shape=outer_left]"
            # a full course behind the stairs, so the slope is closed from below
            if k:
                for x in range(a, b + 1):
                    for z in (c, d):
                        self.over(x, y + k - 1, z, core)
                for z in range(c, d + 1):
                    for x in (a, b):
                        self.over(x, y + k - 1, z, core)
        if top:
            for x in range(x0 + steps, x1 - steps + 1):
                for z in range(z0 + steps, z1 - steps + 1):
                    self.b[(x, y + steps - 1, z)] = top

    def gable(self, x0, z0, x1, z1, y, along, stairs, core, wall, ridge, trim=None):
        """
        A roof of two slopes with its ridge {@code along} x or z, its eaves on layer y over the edges given; the two end walls filled up
        under it with {@code wall}, one block in from the roof's own ends; {@code trim}: the stairs of the ends' outermost course.
        """
        a0, a1 = (z0, z1) if along == "x" else (x0, x1)
        l0, l1 = (x0, x1) if along == "x" else (z0, z1)
        low, high = ("south", "north") if along == "x" else ("east", "west")
        k = 0
        while a0 + k <= a1 - k:
            a, b = a0 + k, a1 - k
            for v in range(l0, l1 + 1):
                mat = trim if trim and v in (l0, l1) else stairs
                for c, f in ((a, low), (b, high)):
                    pos = (v, y + k, c) if along == "x" else (c, y + k, v)
                    self.b[pos] = ridge if a == b else f"{mat}[facing={f},half=bottom]"
                    if a != b and k and l0 < v < l1:
                        self.over(pos[0], pos[1] - 1, pos[2], core)
            for v in (l0 + 1, l1 - 1):
                for c in range(a + 1, b):
                    pos = (v, y + k, c) if along == "x" else (c, y + k, v)
                    self.over(*pos, wall)
            k += 1
        return y + k - 1

    # --------------------------------------------------------------------------------------------------------------------- furniture
    def seat(self, x, y, z, back, wood):
        """A chair with its back to {@code back}."""
        self.put(x, y, z, f"{wood}_stairs[facing={back},half=bottom]")

    def table(self, x0, z0, x1, z1, y, wood, cloth=None):
        """A table on posts, laid with a runner."""
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                self.put(x, y, z, f"{wood}_fence")
                self.put(x, y + 1, z, cloth or f"{wood}_pressure_plate")

    def bed(self, x, y, z, facing, colour):
        """A bed whose foot is at (x, z) and whose head lies one on toward {@code facing}."""
        dx, dz = STEP[facing]
        self.put(x, y, z, f"{colour}_bed[facing={facing},occupied=false,part=foot]")
        self.put(x + dx, y, z + dz, f"{colour}_bed[facing={facing},occupied=false,part=head]")

    def chest(self, x, y, z, facing, loot="minecraft:chests/village/village_plains_house", kind="chest"):
        self.put(x, y, z, f"chest[facing={facing},type=single,waterlogged=false]" if kind == "chest" else f"barrel[facing={facing},open=false]")
        self.loot[(x, y, z)] = loot

    def shelves(self, x0, z0, x1, z1, y0, y1, top=None):
        """Bookshelves along a wall, a few of them with room for more books."""
        self.fill(x0, y0, z0, x1, y1, z1, [("bookshelf", 9), ("chiseled_bookshelf[facing=north]", 0)])
        if top:
            self.fill(x0, y1 + 1, z0, x1, y1 + 1, z1, top)

    def lamp(self, x, y, z, up=0, light="lantern[hanging=true,waterlogged=false]"):
        """A lantern hanging in (x, y, z) from {@code up} links of chain."""
        self.put(x, y, z, light)
        for k in range(up):
            self.put(x, y + 1 + k, z, "chain[axis=y,waterlogged=false]")

    def chandelier(self, x, y, z, up, wood):
        """A wheel of lights at (x, y, z) on {@code up} links of chain: a post, four arms, a lantern under each."""
        for k in range(up):
            self.put(x, y + 1 + k, z, "chain[axis=y,waterlogged=false]")
        self.put(x, y, z, f"{wood}_fence")
        for dx, dz in STEP.values():
            self.put(x + dx, y, z + dz, f"{wood}_fence")
            self.put(x + dx, y - 1, z + dz, "lantern[hanging=true,waterlogged=false]")

    def hearth(self, x, z, out, y, body, mantel, up):
        """A fireplace three wide, its middle at (x, z) against a wall, warming {@code out}; its breast rises {@code up} layers."""
        dx, dz = STEP[out]
        sx, sz = (1, 0) if dx == 0 else (0, 1)
        for side in (-1, 1):
            self.fill(x + sx * side, y, z + sz * side, x + sx * side, y + 1, z + sz * side, body)
        self.put(x, y - 1, z, "netherrack")
        self.put(x, y, z, "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")
        self.put(x, y + 1, z, "air")
        for side in (-1, 0, 1):
            self.put(x + sx * side, y + 2, z + sz * side, body)
            self.over(x + sx * side + dx, y + 2, z + sz * side + dz, f"{mantel}[type=bottom,waterlogged=false]")
            self.fill(x + sx * side, y + 3, z + sz * side, x + sx * side, y + up, z + sz * side, body)
        self.put(x + dx, y, z + dz, "iron_trapdoor[facing=%s,half=bottom,open=true,powered=false]" % out)

    # ---------------------------------------------------------------------------------------------------------------------- grounds
    def tree(self, x, z, log, leaves, tall=4, r=2):
        """A small round tree, its leaves kept."""
        self.put(x, 0, z, "dirt")
        for y in range(1, tall + 1):
            self.put(x, y, z, f"{log}[axis=y]")
        for y in range(tall - 1, tall + 3):
            k = r if y <= tall + 1 else r - 1
            for dx in range(-k, k + 1):
                for dz in range(-k, k + 1):
                    if dx * dx + dz * dz <= k * k + (1 if y in (tall, tall + 1) else 0) and (abs(dx) + abs(dz) or y > tall):
                        self.over(x + dx, y, z + dz, f"{leaves}[distance=1,persistent=true,waterlogged=false]")

    def hedge(self, x0, z0, x1, z1, y1=1, leaves="oak_leaves"):
        self.fill(x0, 1, z0, x1, y1, z1, f"{leaves}[distance=1,persistent=true,waterlogged=false]")

    def flowers(self, x0, z0, x1, z1, kinds, share=0.8):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                if self.b.get((x, 0, z), "") == "grass_block" and (x, 1, z) not in self.b and self.rng.random() < share:
                    self.put(x, 1, z, self.rng.choice(kinds))

    def fountain(self, x, z, r, rim, stone, slab, jet=2):
        """A round basin with a pillar of water in its middle."""
        for dx in range(-r, r + 1):
            for dz in range(-r, r + 1):
                d = (dx * dx + dz * dz) ** 0.5
                if d <= r + 0.3:
                    self.put(x + dx, 0, z + dz, stone)
                    if d > r - 0.75:
                        self.put(x + dx, 1, z + dz, rim)
                    else:
                        self.put(x + dx, 1, z + dz, "water[level=0]")
        for y in range(1, jet + 1):
            self.put(x, y, z, stone)
        self.put(x, jet + 1, z, f"{slab}[type=bottom,waterlogged=false]")


WALL = [("stone_bricks", 7), ("cobblestone", 3), ("mossy_cobblestone", 1), ("cracked_stone_bricks", 1)]
PAVED = [("stone_bricks", 4), ("cobblestone", 4), ("cracked_stone_bricks", 3), ("smooth_stone", 3), ("andesite", 3)]
BLOOMS = ["red_tulip", "white_tulip", "pink_tulip", "oxeye_daisy", "allium", "azure_bluet", "cornflower"]


def grounds(h, w, d, wall, bars, pillar, cap, every, gate):
    """A house's grounds: grass from edge to edge, and round them a low wall with {@code bars} on it between pillars; the gate's cells open."""
    h.fill(0, 0, 0, w - 1, 0, d - 1, "grass_block")
    cells = [(x, 0) for x in range(w)] + [(w - 1, z) for z in range(1, d)] + [(x, d - 1) for x in range(w - 2, -1, -1)] \
        + [(0, z) for z in range(d - 2, 0, -1)]
    for i, (x, z) in enumerate(cells):
        if z == 0 and x in gate:
            continue
        corner = x in (0, w - 1) and z in (0, d - 1)
        run = x if z in (0, d - 1) else z
        length = w if z in (0, d - 1) else d
        near = min(run, length - 1 - run)
        post = corner or near % every == 0
        beside = z == 0 and (x + 1 in gate or x - 1 in gate)
        h.put(x, 0, z, h.any(wall))
        h.put(x, 1, z, h.any(wall))
        if beside:
            for y in (1, 2, 3):
                h.put(x, y, z, pillar)
            h.put(x, 4, z, cap)
            h.put(x, 5, z, "lantern[hanging=false,waterlogged=false]")
        elif post:
            h.put(x, 1, z, pillar)
            h.put(x, 2, z, pillar)
            h.put(x, 3, z, cap)
        else:
            h.put(x, 2, z, bars)


def europe_noble():
    """The noble's estate of a European town: a white house of three blocks under copper roofs long gone green, its forecourt, fountain and gardens."""
    w, d = 37, 36
    h = House("europe_noble", 41)
    quoin = "quartz_pillar[axis=y]"
    white = "calcite"
    band = "smooth_quartz"
    floor = "dark_oak_planks"
    grounds(h, w, d, WALL, "iron_bars", "stone_bricks", "chiseled_stone_bricks", 6, (17, 18, 19))
    # the forecourt: a drive to a round fountain, round it, and to the steps
    h.fill(17, 0, 0, 19, 0, 13, PAVED)
    for x in range(w):
        for z in range(1, 14):
            r = ((x - 18) ** 2 + (z - 6.5) ** 2) ** 0.5
            if r <= 5.4:
                h.put(x, 0, z, h.any(PAVED))
    h.fill(4, 0, 12, 32, 0, 13, PAVED)
    h.fountain(18, 6, 2, "polished_andesite_slab[type=bottom,waterlogged=false]", "polished_andesite", "smooth_quartz_slab", 2)
    # the body: the middle block stands two forward of its wings
    blocks = ((3, 16, 12, 29), (24, 16, 33, 29), (11, 14, 25, 30))
    for x0, z0, x1, z1 in blocks:
        h.fill(x0, -3, z0, x1, -1, z1, WALL)
        h.fill(x0, 0, z0, x1, 0, z1, floor)
        h.walls(x0, 1, z0, x1, 11, z1, white)
        h.ring(x0, 1, z0, x1, z1, "polished_andesite")
        h.ring(x0, 6, z0, x1, z1, band)
        for x in (x0, x1):
            for z in (z0, z1):
                h.fill(x, 1, z, x, 11, z, quoin)
        h.fill(x0 + 1, 6, z0 + 1, x1 - 1, 6, z1 - 1, floor)
        h.fill(x0 + 1, 12, z0 + 1, x1 - 1, 12, z1 - 1, "dark_oak_slab[type=bottom,waterlogged=false]")
        h.ring(x0, 12, z0, x1, z1, band)
    # the wings' inner walls are the middle block's; where they met it is one wall
    for x0, z0, x1, z1 in blocks:
        h.hip(x0 - 1, z0 - 1, x1 + 1, z1 + 1, 12, 5 if x1 - x0 > 10 else 4, "waxed_oxidized_cut_copper_stairs", "waxed_oxidized_cut_copper",
              "waxed_oxidized_cut_copper_slab[type=bottom,waterlogged=false]")
    # windows, both floors, with sills of quartz and green shutters
    look = dict(sill="smooth_quartz_slab", shutter="warped")
    for y, tall in ((2, 3), (8, 2)):
        for x in (5, 8, 28, 31):
            h.window(x, y, 16, "north", tall, **look)
            h.window(x, y, 29, "south", tall, **look)
        for x in (13, 23):
            h.window(x, y, 14, "north", tall, **look)
        for x in (13, 16, 20, 23):
            h.window(x, y, 30, "south", tall, **look)
        for z in (18, 21, 24, 27):
            h.window(3, y, z, "west", tall, **look)
            h.window(33, y, z, "east", tall, **look)
    # the portico: four columns, a balcony with a rail over it, steps up from the drive
    h.fill(15, 0, 11, 21, 0, 13, "polished_andesite")
    for x in (15, 21):
        for y in range(1, 6):
            h.put(x, y, 11, quoin)
            h.put(x, y, 13, quoin)
    for x in range(14, 23):
        for z in range(10, 14):
            edge = z == 10 or x in (14, 22)
            f = "south" if z == 10 else "east" if x == 14 else "west"
            h.put(x, 6, z, f"quartz_stairs[facing={f},half=top]" if edge else band)
    for x in range(15, 22):
        for z in (11, 12, 13):
            if z == 11 or x in (15, 21):
                h.put(x, 7, z, "iron_bars")
    for x in (15, 21):
        h.put(x, 7, 11, "quartz_pillar[axis=y]")
        h.put(x, 8, 11, "lantern[hanging=false,waterlogged=false]")
    h.lamp(18, 5, 12)
    h.doors(18, 14, "south", "dark_oak")
    h.b.pop((17, 1, 14), None)
    h.b.pop((17, 2, 14), None)
    h.door(18, 14, "south", "dark_oak", 1, "left")
    h.door(17, 14, "south", "dark_oak", 1, "right")
    h.put(19, 1, 14, quoin)
    for y in (1, 2, 3, 4, 5):
        h.put(16, y, 14, quoin)
        h.put(19, y, 14, quoin)
    h.fill(17, 3, 14, 18, 4, 14, "glass_pane")
    h.put(17, 5, 14, white)
    h.put(18, 5, 14, white)
    # the balcony's doors
    h.door(18, 14, "south", "dark_oak", 7, "left")
    h.door(17, 14, "south", "dark_oak", 7, "right")
    h.fill(17, 9, 14, 18, 9, 14, "glass_pane")
    # a dormer over the front, with the house's banner under it
    h.fill(16, 12, 13, 19, 14, 14, white)
    h.fill(17, 13, 13, 18, 14, 13, "glass_pane")
    for k, x in enumerate((15, 16, 17)):
        h.fill(x, 14 + k, 12, x, 14 + k, 17, "waxed_oxidized_cut_copper_stairs[facing=east,half=bottom]")
        h.fill(35 - x, 14 + k, 12, 35 - x, 14 + k, 17, "waxed_oxidized_cut_copper_stairs[facing=west,half=bottom]")
    h.fill(16, 15, 13, 19, 15, 13, white)
    h.fill(17, 15, 13, 18, 15, 13, white)
    for x in (16, 19):
        h.put(x, 5, 13, "blue_wall_banner[facing=north]")
    # chimneys
    for x in (5, 31):
        h.fill(x, 12, 27, x + 0, 18, 27, "bricks")
        h.put(x, 19, 27, "brick_wall")
    europe_noble_inside(h)
    europe_noble_garden(h, w, d)
    return h, w, d


def europe_noble_inside(h):
    """Its rooms: a hall two floors high with the great stair; dining room and kitchen, salon and library; bedrooms, bath and study over."""
    hall = "polished_andesite"
    # doors from the hall to the wings, on both floors
    for x in (11, 12, 24, 25):
        for y in (1, 7):
            for z in (18, 19):
                h.put(x, y, z, "air")
                h.put(x, y + 1, z, "air")
    for y in (1, 7):
        for x in (11, 25):
            h.doors(x, 18, "east", "dark_oak", y)
    # the wings' walls inside the middle block give way to it
    for y in range(1, 12):
        if y == 6:
            continue
        for z in range(17, 29):
            for x in (12, 24):
                h.put(x, y, z, "air")
    for x in range(12, 25):
        for z in range(15, 30):
            h.put(x, 0, z, "polished_andesite" if (x + z) % 2 else "polished_diorite")
    h.fill(17, 1, 15, 18, 1, 18, "blue_carpet")
    # the opening through the first floor, its rail, and the stair up its middle
    h.fill(15, 6, 17, 21, 6, 24, "air")
    for x in range(14, 23):
        for z in range(16, 26):
            if (x in (14, 22) and z <= 24 or z == 16 or z == 25 and x not in (17, 18, 19)) and not (x in (14, 22) and z == 25):
                h.put(x, 7, z, "dark_oak_fence")
    for k in range(6):
        for x in (17, 18, 19):
            h.put(x, 1 + k, 19 + k, "dark_oak_stairs[facing=south,half=bottom]")
            for y in range(1, 1 + k):
                h.put(x, y, 19 + k, "dark_oak_planks")
        for x in (16, 20):
            h.put(x, 1 + k, 19 + k, "polished_andesite")
            for y in range(1, 1 + k):
                h.put(x, y, 19 + k, "polished_andesite")
            if k < 5:
                h.put(x, 2 + k, 19 + k, "dark_oak_fence")
    h.chandelier(18, 9, 18, 2, "dark_oak")
    for x, z in ((13, 16), (23, 16), (13, 28), (23, 28)):
        h.put(x, 1, z, "decorated_pot[cracked=false,facing=north,waterlogged=false]")
    for x in (13, 23):
        h.lamp(x, 5, 22)
        h.lamp(x, 11, 17)
        h.lamp(x, 11, 27)
    h.lamp(18, 5, 27)
    # behind the stair: a sideboard and two armchairs by the garden's doors
    for x in (17, 18):
        h.put(x, 3, 30, "glass_pane")
    h.door(18, 30, "south", "dark_oak", 1, "left")
    h.door(17, 30, "south", "dark_oak", 1, "right")
    h.seat(14, 1, 28, "west", "dark_oak")
    h.seat(22, 1, 28, "east", "dark_oak")
    # the dining room (west, front): a long table laid for eight, a hearth; the kitchen behind it
    h.fill(4, 1, 23, 10, 5, 23, "calcite")
    h.door(9, 23, "south", "dark_oak")
    h.table(7, 18, 7, 21, 1, "dark_oak", "white_carpet")
    for z in range(18, 22):
        h.seat(6, 1, z, "west", "spruce")
        h.seat(8, 1, z, "east", "spruce")
    h.put(7, 2, 18, "candle[candles=3,lit=true,waterlogged=false]")
    h.put(7, 2, 21, "candle[candles=3,lit=true,waterlogged=false]")
    h.chandelier(7, 5, 20, 0, "dark_oak")
    h.lamp(9, 5, 17)
    for x in (4, 5, 6):
        h.put(x, 1, 24, "smooth_quartz")
    h.put(4, 1, 24, "smoker[facing=south,lit=false]")
    h.put(5, 1, 24, "smoker[facing=south,lit=false]")
    h.put(6, 1, 24, "water_cauldron[level=3]")
    h.chest(4, 1, 28, "east", "minecraft:chests/village/village_butcher")
    h.chest(5, 1, 28, "north", "minecraft:chests/village/village_butcher", "barrel")
    h.put(6, 1, 28, "crafting_table")
    h.table(8, 26, 9, 26, 1, "spruce")
    h.lamp(7, 5, 26)
    # the salon (east, front): a hearth, a sofa and armchairs round a rug; the library behind it
    h.fill(26, 1, 23, 32, 5, 23, "calcite")
    h.door(27, 23, "south", "dark_oak")
    h.fill(28, 1, 18, 31, 1, 21, "light_blue_carpet")
    h.hearth(32, 20, "west", 1, "bricks", "polished_andesite_slab", 4)
    for z in (19, 20):
        h.seat(28, 1, z, "west", "birch")
    h.seat(30, 1, 17, "north", "birch")
    h.seat(30, 1, 22, "south", "birch")
    h.put(27, 1, 17, "jukebox[has_record=false]")
    h.put(32, 1, 17, "potted_white_tulip")
    h.lamp(29, 5, 20)
    h.shelves(26, 28, 32, 28, 1, 3)
    for x in (28, 31):
        for y in (2, 3, 4):
            h.put(x, y, 28, "air")
        h.put(x, 1, 28, "bookshelf")
    h.shelves(32, 25, 32, 26, 1, 3)
    h.put(29, 1, 25, "dark_oak_fence")
    h.put(29, 2, 25, "dark_oak_pressure_plate[powered=false]")
    h.seat(28, 1, 25, "west", "dark_oak")
    h.put(26, 1, 25, "lectern[facing=east,has_book=false,powered=false]")
    h.lamp(29, 5, 26)
    # upstairs west: the noble's own room, its bed under a canopy, and the bath behind it
    h.fill(4, 7, 24, 10, 11, 24, "calcite")
    h.door(9, 24, "south", "dark_oak", 7)
    h.fill(5, 7, 18, 9, 7, 22, "blue_carpet")
    h.bed(5, 7, 20, "west", "blue")
    h.bed(5, 7, 21, "west", "blue")
    for z in (19, 22):
        for y in (7, 8, 9):
            h.put(4, y, z, "dark_oak_fence")
            h.put(6, y, z, "dark_oak_fence")
    for x in (4, 5, 6):
        for z in range(19, 23):
            h.put(x, 10, z, "blue_wool" if z in (19, 22) or x == 6 else "dark_oak_slab[type=bottom,waterlogged=false]")
    h.chest(4, 7, 17, "south")
    h.put(6, 7, 17, "potted_blue_orchid")
    h.seat(9, 7, 22, "south", "birch")
    h.lamp(8, 11, 20)
    for x in (4, 5):
        for z in (26, 27, 28):
            h.put(x, 7, z, "smooth_quartz_slab[type=bottom,waterlogged=false]" if x == 5 or z in (26, 28) else "water_cauldron[level=3]")
    h.put(4, 7, 27, "water_cauldron[level=3]")
    h.put(8, 7, 28, "smooth_quartz")
    h.put(8, 8, 28, "potted_fern")
    h.lamp(7, 11, 26)
    # upstairs east: a guest's room and the study
    h.fill(26, 7, 24, 32, 11, 24, "calcite")
    h.door(27, 24, "south", "dark_oak", 7)
    h.fill(27, 7, 20, 30, 7, 22, "red_carpet")
    h.bed(31, 7, 20, "east", "red")
    h.bed(31, 7, 22, "east", "red")
    h.put(32, 7, 21, "dark_oak_planks")
    h.put(32, 8, 21, "lantern[hanging=false,waterlogged=false]")
    h.chest(32, 7, 17, "south")
    h.put(28, 7, 17, "potted_red_tulip")
    h.lamp(29, 11, 20)
    h.shelves(26, 28, 27, 28, 7, 9)
    h.shelves(32, 26, 32, 26, 7, 8)
    h.fill(29, 7, 26, 30, 7, 26, "dark_oak_slab[type=top,waterlogged=false]")
    h.seat(29, 7, 27, "south", "dark_oak")
    h.put(30, 8, 26, "candle[candles=2,lit=true,waterlogged=false]")
    h.lamp(29, 11, 26)
    h.spots += [("noble", 15, 1, 17), ("person", 7, 1, 25)]


def europe_noble_garden(h, w, d):
    """Hedges, beds and trees round the house; a table under a tree behind it."""
    for x0, x1 in ((2, 11), (25, 34)):
        h.hedge(x0, 2, x1, 2)
        h.hedge(x0, 10, x1, 10)
        h.hedge(x0 if x0 == 2 else x1, 3, x0 if x0 == 2 else x1, 9)
        h.flowers(x0, 3, x1, 9, BLOOMS, 0.33)
    for x in (6, 30):
        for k in [k for k in h.b if abs(k[0] - x) < 1 and abs(k[2] - 6) < 1 and k[1] == 1]:
            del h.b[k]
        h.tree(x, 6, "birch_log", "birch_leaves", 5, 2)
    for x in range(4, 33):
        if h.b.get((x, 0, 31)) == "grass_block" and x not in (17, 18):
            h.over(x, 1, 31, "azalea" if x % 3 else "flowering_azalea")
    h.fill(17, 0, 31, 18, 0, 33, PAVED)
    h.flowers(2, 32, 14, 33, BLOOMS, 0.4)
    h.flowers(22, 32, 34, 33, BLOOMS, 0.4)


def europe_mayor():
    """The mayor's manor of a European town: stone below, timber and plaster above under a steep red roof, a bell tower at its corner."""
    w, d = 31, 32
    h = House("europe_mayor", 42)
    stone = [("stone_bricks", 7), ("cracked_stone_bricks", 1), ("cobblestone", 2)]
    plaster = "smooth_sandstone"
    post = "stripped_spruce_log[axis=y]"
    beam_x, beam_z = "stripped_spruce_log[axis=x]", "stripped_spruce_log[axis=z]"
    tile = "mangrove_stairs"
    grounds(h, w, d, WALL, "spruce_fence", "stone_bricks", "chiseled_stone_bricks", 5, (14, 15, 16))
    h.fill(14, 0, 0, 16, 0, 12, PAVED)
    h.fill(6, 0, 8, 19, 0, 12, PAVED)
    # below: a hall between the council's room and the mayor's office
    h.fill(4, -3, 13, 26, -1, 25, WALL)
    h.walls(4, 1, 13, 26, 5, 25, stone)
    h.fill(4, 0, 13, 26, 0, 25, "stone_bricks")
    h.fill(5, 0, 14, 25, 0, 24, "spruce_planks")
    for x in (11, 19):
        h.fill(x, 1, 14, x, 5, 24, "stripped_spruce_wood[axis=y]")
    # above: jettied one block out all round, timber framed
    h.fill(3, 6, 12, 27, 6, 26, "spruce_planks")
    h.walls(3, 7, 12, 27, 11, 26, plaster)

    def frame(x0, z0, x1, z1, every):
        for y in (6, 9, 12):
            for x in range(x0, x1 + 1):
                h.put(x, y, z0, beam_x)
                h.put(x, y, z1, beam_x)
            for z in range(z0, z1 + 1):
                h.put(x0, y, z, beam_z)
                h.put(x1, y, z, beam_z)
        for y in range(7, 12):
            for x in range(x0, x1 + 1, every):
                h.put(x, y, z0, post)
                h.put(x, y, z1, post)
            for z in sorted(set(list(range(z0, z1 + 1, every)) + [z1])):
                h.put(x0, y, z, post)
                h.put(x1, y, z, post)

    frame(3, 12, 27, 26, 4)
    h.fill(4, 12, 13, 26, 12, 25, "spruce_slab[type=bottom,waterlogged=false]")
    # brackets under the jetty
    for x in range(4, 27, 4):
        h.over(x, 5, 12, "spruce_stairs[facing=south,half=top]")
        h.over(x, 5, 26, "spruce_stairs[facing=north,half=top]")
    for z in (13, 17, 21, 25):
        h.over(3, 5, z, "spruce_stairs[facing=east,half=top]")
        h.over(27, 5, z, "spruce_stairs[facing=west,half=top]")
    # the bay over the door, on two posts
    h.fill(11, 6, 11, 19, 6, 11, beam_x)
    h.fill(11, 7, 11, 19, 11, 11, plaster)
    h.fill(12, 7, 12, 18, 11, 12, "air")
    for x in (11, 15, 19):
        h.fill(x, 7, 11, x, 11, 11, post)
    for y in (9, 12):
        h.fill(11, y, 11, 19, y, 11, beam_x)
    for x in (11, 19):
        h.fill(x, 1, 11, x, 5, 11, post)
        h.put(x, 0, 11, "stone_bricks")
    # the roofs: a long one, the bay's gable across it
    h.gable(2, 11, 28, 27, 12, "x", tile, "mangrove_planks", plaster, "mangrove_slab[type=bottom,waterlogged=false]", "spruce_stairs")
    h.gable(10, 9, 20, 18, 12, "z", tile, "mangrove_planks", plaster, "mangrove_slab[type=bottom,waterlogged=false]", "spruce_stairs")
    for x in range(12, 19):
        for y in (12, 13, 14, 15, 16, 17):
            if h.b.get((x, y, 17)) == plaster:
                h.b.pop((x, y, 17))
    for x in (3, 27):
        for y in range(12, 20):
            if h.b.get((x, y, 19)) == plaster:
                h.put(x, y, 19, post)
        h.window(x, 14, 18, "west" if x == 3 else "east", 2)
        h.window(x, 14, 20, "west" if x == 3 else "east", 2)
    h.fill(15, 12, 10, 15, 16, 10, post)
    for x in (13, 14, 16, 17):
        h.window(x, 13, 10, "north", 2 if x in (14, 16) else 1)
    # windows
    for x in (6, 8):
        h.window(x, 2, 13, "north", 2, sill="stone_brick_slab", shutter="spruce")
    for x in (6, 9, 21, 24):
        h.window(x, 2, 25, "south", 2, sill="stone_brick_slab", shutter="spruce")
    for z in (16, 19, 22):
        h.window(4, 2, z, "west", 2, sill="stone_brick_slab", shutter="spruce")
    for z in (17, 23):
        h.window(26, 2, z, "east", 2, sill="stone_brick_slab", shutter="spruce")
    for x in (5, 9):
        h.window(x, 7, 12, "north", 2)
    for x in (5, 9, 13, 17, 21, 25):
        h.window(x, 7, 26, "south", 2)
        h.put(x, 6, 27, "spruce_trapdoor[facing=south,half=top,open=false,powered=false]")
    for z in (14, 18, 22, 24):
        h.window(3, 7, z, "west", 2)
        if z != 14:
            h.window(27, 7, z, "east", 2)
    for x in (13, 17):
        h.window(x, 7, 11, "north", 2)
        h.put(x + 1, 7, 11, "glass_pane")
        h.put(x + 1, 8, 11, "glass_pane")
        h.put(x, 6, 10, "spruce_trapdoor[facing=north,half=top,open=false,powered=false]")
        h.put(x + 1, 6, 10, "spruce_trapdoor[facing=north,half=top,open=false,powered=false]")
    # the bell tower at the corner
    h.fill(21, -3, 7, 27, 0, 13, WALL)
    h.walls(21, 1, 7, 27, 21, 13, stone)
    h.fill(22, 0, 8, 26, 0, 12, "spruce_planks")
    h.fill(22, 6, 8, 26, 6, 12, "spruce_planks")
    h.fill(22, 12, 8, 26, 12, 12, "spruce_planks")
    h.fill(22, 16, 8, 26, 16, 12, "spruce_planks")
    h.ring(20, 16, 6, 28, 14, lambda f: f"stone_brick_stairs[facing={OPP[f]},half=top]")
    for (x, y, z) in [(x, y, z) for x in range(21, 28) for y in range(17, 22) for z in range(7, 14)]:
        corner = x in (21, 27) and z in (7, 13)
        edge = x in (21, 27) or z in (7, 13)
        h.put(x, y, z, "stone_bricks" if corner else "stone_brick_wall" if edge and y == 17 else
              ("stone_brick_stairs[facing=%s,half=top]" % ("east" if x == 22 else "west" if x == 26 else "south" if z == 8 else "north")
               if False else "stone_bricks") if edge and y == 21 else "air")
    h.fill(22, 21, 8, 26, 21, 12, "spruce_slab[type=top,waterlogged=false]")
    h.fill(24, 21, 10, 24, 21, 10, "spruce_planks")
    h.put(24, 20, 10, "bell[attachment=ceiling,facing=north,powered=false]")
    h.hip(20, 6, 28, 14, 22, 5, tile, "mangrove_planks")
    h.put(24, 27, 10, "spruce_fence")
    h.put(24, 28, 10, "lightning_rod[facing=up,powered=false,waterlogged=false]")
    for y, tall in ((2, 2), (8, 2)):
        h.window(24, y, 7, "north", tall, sill="stone_brick_slab", shutter="spruce")
        h.window(27, y, 10, "east", tall, sill="stone_brick_slab", shutter="spruce")
        h.window(21, y, 9, "west", tall, sill="stone_brick_slab", shutter="spruce")
    # its clock
    h.fill(23, 12, 6, 25, 14, 6, "smooth_quartz")
    h.put(24, 13, 5, "polished_blackstone_button[face=wall,facing=north,powered=false]")
    h.put(24, 14, 5, "dark_oak_button[face=wall,facing=north,powered=false]")
    h.put(25, 13, 5, "dark_oak_button[face=wall,facing=north,powered=false]")
    # a chimney for the council's hearth
    h.fill(6, 12, 24, 6, 20, 24, "bricks")
    h.put(6, 21, 24, "brick_wall")
    europe_mayor_inside(h, post)
    europe_mayor_garden(h, w, d)
    return h, w, d


def europe_mayor_inside(h, post):
    """Its rooms: hall and stair; the council's room, the mayor's office in the foot of the tower, the kitchen; bedrooms and archive over."""
    h.put(14, 1, 13, post)
    h.put(17, 1, 13, post)
    for y in (1, 2, 3, 4):
        h.put(13, y, 13, post)
        h.put(16, y, 13, post)
    h.door(15, 13, "south", "spruce", 1, "left")
    h.door(14, 13, "south", "spruce", 1, "right")
    h.fill(14, 3, 13, 15, 3, 13, "glass_pane")
    h.put(17, 1, 13, "stone_bricks")
    h.lamp(15, 5, 12, 0)
    for x in (12, 18):
        h.put(x, 3, 12, "red_wall_banner[facing=north]")
    # the hall: a runner to the garden's door, the stair on its east side
    h.fill(14, 1, 14, 15, 1, 23, "red_carpet")
    h.door(14, 25, "south", "spruce")
    h.fill(17, 6, 15, 18, 6, 20, "air")
    for k in range(6):
        for x in (17, 18):
            h.put(x, 1 + k, 15 + k, "spruce_stairs[facing=south,half=bottom]")
            for y in range(1, 1 + k):
                h.put(x, y, 15 + k, "spruce_planks")
    for z in range(15, 21):
        h.put(16, 7, z, "spruce_fence")
    for x in (16, 17, 18):
        h.put(x, 7, 14, "spruce_fence")
    h.lamp(14, 5, 17)
    h.lamp(14, 5, 22)
    h.put(12, 1, 14, "potted_oak_sapling")
    h.put(12, 1, 23, "decorated_pot[cracked=false,facing=north,waterlogged=false]")
    # the council's room: a long table, benches, the hearth, the town's colours
    h.doors(11, 17, "west", "spruce")
    h.b.pop((11, 1, 16), None)
    h.b.pop((11, 2, 16), None)
    h.door(11, 18, "west", "spruce", 1, "left")
    h.door(11, 17, "west", "spruce", 1, "right")
    h.put(11, 1, 16, "stripped_spruce_wood[axis=y]")
    h.put(11, 2, 16, "stripped_spruce_wood[axis=y]")
    h.table(7, 16, 7, 20, 1, "spruce", "red_carpet")
    for z in range(16, 21):
        h.seat(6, 1, z, "west", "dark_oak")
        h.seat(8, 1, z, "east", "dark_oak")
    h.seat(7, 1, 15, "north", "dark_oak")
    h.put(7, 2, 18, "candle[candles=3,lit=true,waterlogged=false]")
    h.hearth(7, 24, "north", 1, "bricks", "spruce_slab", 4)
    h.chandelier(7, 5, 18, 0, "spruce")
    h.put(5, 3, 14, "red_wall_banner[facing=south]")
    h.put(9, 3, 14, "red_wall_banner[facing=south]")
    # the office: the desk in the tower's foot under its windows, shelves, the deeds' chest; the kitchen behind it
    h.fill(20, 1, 20, 25, 5, 20, "stripped_spruce_wood[axis=y]")
    h.fill(23, 1, 13, 25, 4, 13, "air")
    h.door(19, 14, "east", "spruce")
    h.fill(22, 1, 14, 24, 1, 18, "green_carpet")
    h.fill(23, 1, 10, 25, 1, 10, "dark_oak_slab[type=top,waterlogged=false]")
    h.put(23, 2, 10, "candle[candles=2,lit=true,waterlogged=false]")
    h.put(25, 2, 10, "potted_fern")
    h.seat(24, 1, 9, "north", "dark_oak")
    h.seat(23, 1, 12, "south", "spruce")
    h.seat(25, 1, 12, "south", "spruce")
    h.fill(22, 1, 8, 22, 3, 8, "bookshelf")
    h.fill(26, 1, 8, 26, 3, 8, "bookshelf")
    h.shelves(20, 19, 21, 19, 1, 3)
    h.shelves(24, 19, 25, 19, 1, 3)
    h.chest(25, 1, 15, "west", "minecraft:chests/village/village_cartographer")
    h.put(25, 1, 14, "cartography_table")
    h.put(20, 1, 18, "lectern[facing=east,has_book=false,powered=false]")
    h.lamp(24, 5, 11)
    h.lamp(23, 5, 16)
    h.door(19, 22, "east", "spruce")
    h.put(25, 1, 21, "smoker[facing=west,lit=false]")
    h.put(25, 1, 22, "furnace[facing=west,lit=false]")
    h.put(25, 1, 23, "water_cauldron[level=3]")
    h.chest(25, 1, 24, "west", "minecraft:chests/village/village_butcher", "barrel")
    h.chest(24, 1, 24, "north", "minecraft:chests/village/village_butcher", "barrel")
    h.put(20, 1, 24, "crafting_table")
    h.lamp(22, 5, 22)
    # upstairs: the landing with its shelves
    for x in (11, 19):
        h.fill(x, 7, 13, x, 11, 25, "smooth_sandstone")
        for z in (17, 20, 25):
            h.fill(x, 7, z, x, 11, z, post)
    h.fill(13, 7, 14, 14, 7, 23, "red_carpet")
    h.shelves(12, 25, 12, 25, 7, 9)
    h.shelves(14, 25, 16, 25, 7, 9)
    h.shelves(18, 25, 18, 25, 7, 9)
    h.fill(12, 7, 11, 12, 11, 12, "air")
    h.fill(12, 7, 11, 12, 11, 11, "smooth_sandstone")
    h.put(12, 9, 11, "stripped_spruce_log[axis=x]")
    for x in (13, 14, 16, 17):
        h.put(x, 7, 12, "spruce_slab[type=bottom,waterlogged=false]")
    h.lamp(14, 11, 14)
    h.lamp(14, 11, 21)
    # the mayor's room (west), and a second room behind it
    h.fill(4, 7, 20, 10, 11, 20, "smooth_sandstone")
    h.door(11, 15, "west", "spruce", 7)
    h.door(11, 23, "west", "spruce", 7)
    h.fill(5, 7, 15, 9, 7, 18, "red_carpet")
    h.bed(5, 7, 16, "west", "red")
    h.bed(5, 7, 17, "west", "red")
    h.put(4, 7, 15, "spruce_planks")
    h.put(4, 8, 15, "lantern[hanging=false,waterlogged=false]")
    h.put(4, 7, 18, "spruce_planks")
    h.put(4, 8, 18, "potted_red_tulip")
    h.chest(8, 7, 19, "north")
    h.put(9, 7, 19, "bookshelf")
    h.seat(9, 7, 13, "north", "dark_oak")
    h.lamp(7, 11, 16)
    h.bed(5, 7, 22, "west", "yellow")
    h.bed(5, 7, 24, "west", "light_blue")
    h.put(4, 7, 23, "spruce_planks")
    h.chest(8, 7, 25, "north")
    h.lamp(7, 11, 23)
    # a guest's room (east) that opens into the tower, and the archive behind it
    h.fill(20, 7, 20, 26, 11, 20, "smooth_sandstone")
    h.fill(23, 7, 12, 25, 10, 13, "air")
    h.fill(20, 7, 13, 26, 11, 19, "air")
    h.fill(23, 11, 12, 25, 11, 12, "stripped_spruce_log[axis=x]")
    h.door(19, 13, "east", "spruce", 7)
    h.door(19, 23, "east", "spruce", 7)
    h.bed(25, 7, 17, "east", "green")
    h.bed(25, 7, 18, "east", "green")
    h.put(26, 7, 16, "spruce_planks")
    h.put(26, 8, 16, "potted_white_tulip")
    h.chest(26, 7, 15, "west")
    h.fill(23, 7, 9, 25, 7, 11, "green_carpet")
    h.seat(22, 7, 11, "west", "spruce")
    h.seat(26, 7, 9, "east", "spruce")
    h.lamp(24, 11, 10)
    h.lamp(23, 11, 16)
    h.shelves(20, 25, 20, 25, 7, 9)
    h.shelves(22, 25, 24, 25, 7, 9)
    h.shelves(20, 21, 26, 21, 7, 9)
    h.put(24, 7, 23, "lectern[facing=west,has_book=false,powered=false]")
    h.chest(26, 7, 25, "west", "minecraft:chests/village/village_cartographer")
    h.lamp(23, 11, 23)
    h.lamp(24, 15, 10)
    h.spots += [("mayor", 21, 1, 16), ("person", 22, 1, 23)]


def europe_mayor_garden(h, w, d):
    """The forecourt with its well and its flower beds, a kitchen garden behind the house."""
    for x in range(5, 10):
        for z in range(3, 8):
            if (x in (5, 9)) or (z in (3, 7)):
                h.put(x, 0, z, h.any(PAVED))
    for x in range(6, 9):
        for z in range(4, 7):
            mid = x == 7 and z == 5
            h.put(x, 0, z, "cobblestone")
            h.put(x, 1, z, "water[level=0]" if mid else "cobblestone")
            h.put(x, -1, z, "cobblestone")
    for x, z in ((6, 4), (8, 4), (6, 6), (8, 6)):
        h.put(x, 2, z, "spruce_fence")
        h.put(x, 3, z, "spruce_fence")
    for x in range(5, 10):
        for z in range(3, 8):
            rim = x in (5, 9) or z in (3, 7)
            if rim:
                f = "south" if z == 3 else "north" if z == 7 else "east" if x == 5 else "west"
                h.put(x, 4, z, f"mangrove_stairs[facing={f},half=bottom]")
            else:
                h.put(x, 5 if not (x == 7 and z == 5) else 5, z, "mangrove_slab[type=bottom,waterlogged=false]")
                h.put(x, 4, z, "mangrove_planks" if (x, z) != (7, 5) else "mangrove_planks")
    h.put(7, 3, 5, "lantern[hanging=true,waterlogged=false]")
    h.fill(5, 0, 8, 9, 0, 8, PAVED)
    h.hedge(1, 1, 12, 1)
    h.hedge(18, 1, 29, 1)
    h.flowers(1, 2, 4, 11, BLOOMS, 0.3)
    h.flowers(17, 2, 20, 6, BLOOMS, 0.5)
    h.tree(11, 5, "oak_log", "oak_leaves", 4, 2)
    h.tree(29, 17, "oak_log", "oak_leaves", 4, 1)
    for x in range(4, 13):
        for z in (28, 30):
            h.put(x, 0, z, "farmland[moisture=7]")
            h.put(x, 1, z, ("carrots[age=7]", "potatoes[age=7]", "wheat[age=7]")[(x - 4) // 3])
        h.put(x, 0, 29, "water[level=0]" if x in (4, 8, 12) else "dirt_path")
    h.fill(14, 0, 26, 14, 0, 30, PAVED)
    h.put(17, 1, 29, "composter[level=4]")
    h.put(18, 1, 29, "hay_block[axis=y]")
    h.put(19, 1, 29, "hay_block[axis=x]")
    h.put(18, 2, 29, "hay_block[axis=z]")
    h.put(20, 1, 30, "barrel[facing=up,open=false]")
    h.flowers(21, 28, 29, 30, BLOOMS, 0.4)


WHITE = [("calcite", 1)]
LANE = [("gravel", 6), ("smooth_stone", 2), ("andesite", 1)]


def low_gable(h, x0, z0, x1, z1, y, slab, wall):
    """A wide shallow roof of slabs with its ridge along z, half a block up for each across; its two end walls filled one block in."""
    k = 0
    while x0 + k <= x1 - k:
        half = "bottom" if k % 2 == 0 else "top"
        for z in range(z0, z1 + 1):
            for x in {x0 + k, x1 - k}:
                h.b[(x, y + k // 2, z)] = f"{slab}[type={half},waterlogged=false]"
        for z in (z0 + 1, z1 - 1):
            for x in {x0 + k, x1 - k}:
                for yy in range(y, y + k // 2):
                    h.b[(x, yy, z)] = wall
        k += 1
    return y + (k - 1) // 2


def greece_mayor():
    """The mayor's residence of a Greek village: a white hall behind six columns and a pediment, raised on a step, its rooms behind."""
    w, d = 29, 34
    h = House("greece_mayor", 43)
    column = "quartz_pillar[axis=y]"
    white = "calcite"
    grounds(h, w, d, "calcite", "birch_fence", column, "chiseled_quartz_block", 7, (13, 14, 15))
    h.fill(13, 0, 0, 15, 0, 8, LANE)
    h.fill(2, 0, 7, 26, 0, 8, LANE)
    # the step it stands on
    h.fill(2, -3, 10, 26, 0, 30, "smooth_stone")
    h.fill(2, 1, 10, 26, 1, 30, "smooth_stone")
    h.ring(1, 1, 9, 27, 31, lambda f: f"quartz_stairs[facing={OPP[f]},half=bottom]")
    h.ring(1, 0, 9, 27, 31, "smooth_stone")
    for x in range(3, 26):
        for z in range(11, 30):
            h.put(x, 1, z, "polished_diorite" if (x + z) % 2 else "smooth_sandstone")
    # the walls, eight high, under an architrave and a painted frieze
    h.walls(4, 2, 14, 24, 7, 28, white)
    for x in (4, 24):
        for z in (14, 28):
            h.fill(x, 2, z, x, 7, z, column)
    h.ring(4, 2, 14, 24, 28, "polished_diorite")
    for x in (4, 8, 12, 16, 20, 24):
        h.put(x, 2, 11, "chiseled_quartz_block")
        h.fill(x, 3, 11, x, 6, 11, column)
        h.put(x, 7, 11, "chiseled_quartz_block")
    for z in (17, 20, 23, 26):
        for x in (3, 25):
            h.fill(x, 2, z, x, 7, z, column)
    h.fill(3, 8, 10, 25, 8, 29, "smooth_quartz")
    h.fill(5, 8, 15, 23, 8, 27, "birch_slab[type=top,waterlogged=false]")
    h.ring(3, 9, 10, 25, 29, "smooth_quartz")
    for i, x in enumerate(range(3, 26)):
        for z in (10, 29):
            h.put(x, 9, z, "light_blue_terracotta" if i % 3 == 1 else "smooth_quartz")
    for i, z in enumerate(range(11, 29)):
        for x in (3, 25):
            h.put(x, 9, z, "light_blue_terracotta" if i % 3 == 1 else "smooth_quartz")
    low_gable(h, 1, 9, 27, 30, 10, "brick_slab", white)
    # the pediment's own field: a sun in gold between two waves of blue
    for x in range(9, 20):
        h.put(x, 11, 10, "blue_terracotta" if abs(x - 14) in (3, 4, 5) and abs(x - 14) % 2 else white)
    for x, y in ((14, 11), (13, 12), (14, 12), (15, 12), (14, 13)):
        h.put(x, y, 10, "gold_block" if (x, y) == (14, 12) else "yellow_terracotta")
    for x, y in ((1, 11), (27, 11)):
        h.put(x, y, 9, "smooth_quartz")
    # the great doors under a tall light
    for x in (13, 14, 15):
        h.fill(x, 2, 14, x, 6, 14, white)
    h.fill(12, 2, 14, 12, 6, 14, column)
    h.fill(16, 2, 14, 16, 6, 14, column)
    h.door(14, 14, "south", "birch", 2, "left")
    h.door(13, 14, "south", "birch", 2, "right")
    h.put(15, 2, 14, column)
    h.put(15, 3, 14, column)
    h.fill(13, 5, 14, 15, 6, 14, "glass_pane")
    for x in (6, 9, 19, 22):
        h.window(x, 3, 14, "north", 3)
    for z in (16, 19, 22, 25):
        h.window(4, 3, z, "west", 3 if z < 21 else 2)
        h.window(24, 3, z, "east", 3 if z < 21 else 2)
    for x in (7, 14, 21):
        h.window(x, 3, 28, "south", 2)
    for x in (10, 18):
        h.put(x, 5, 13, "blue_wall_banner[facing=north]")
        h.put(x, 2, 13, "decorated_pot[cracked=false,facing=north,waterlogged=false]")
    for x in (6, 14, 22):
        h.lamp(x, 7, 12)
    greece_mayor_inside(h, column)
    # the grounds: olives, a round basin, herbs, benches, an altar of amphorae behind
    for x in (6, 22):
        h.tree(x, 4, "oak_log", "azalea_leaves", 3, 2)
        for k in ((-2, 0), (2, 0)):
            h.put(x + k[0], 1, 6 if k[0] < 0 else 6, "smooth_quartz_slab[type=bottom,waterlogged=false]")
    h.flowers(1, 1, 11, 6, ["cornflower", "white_tulip", "oxeye_daisy", "azure_bluet"], 0.35)
    h.flowers(17, 1, 27, 6, ["cornflower", "white_tulip", "oxeye_daisy", "azure_bluet"], 0.35)
    for x in range(3, 26, 2):
        h.over(x, 1, 32, "flowering_azalea" if x % 4 == 1 else "azalea")
    return h, w, d


def greece_mayor_inside(h, column):
    """Its rooms, feet on y 2: the hall of assembly across the front; the mayor's office, the pantry and a bedroom behind it."""
    white = "calcite"
    h.fill(5, 2, 21, 23, 7, 21, white)
    for x in (11, 17):
        h.fill(x, 2, 22, x, 7, 27, white)
    # the hall: a runner to the mayor's seat, benches either side, columns
    h.fill(13, 2, 15, 14, 2, 18, "light_blue_carpet")
    for x in (8, 20):
        for z in (16, 19):
            h.fill(x, 2, z, x, 7, z, column)
    for x in (10, 18):
        for z in (15, 16, 17, 18):
            h.seat(x, 2, z, "west" if x == 10 else "east", "birch")
    for x in (13, 14, 15):
        h.put(x, 2, 20, "smooth_quartz")
        h.put(x, 2, 19, "quartz_stairs[facing=south,half=bottom]")
    h.put(14, 3, 20, "birch_stairs[facing=south,half=bottom]")
    h.put(14, 5, 20, "blue_wall_banner[facing=north]")
    h.put(11, 2, 20, "decorated_pot[cracked=false,facing=north,waterlogged=false]")
    h.put(17, 2, 20, "decorated_pot[cracked=false,facing=north,waterlogged=false]")
    h.chandelier(14, 7, 17, 0, "birch")
    for x in (6, 22):
        h.lamp(x, 6, 18, 1)
    # the office (west)
    h.door(7, 21, "south", "birch", 2)
    h.fill(6, 2, 24, 9, 2, 26, "blue_carpet")
    h.fill(6, 2, 25, 8, 2, 25, "birch_slab[type=top,waterlogged=false]")
    h.put(6, 3, 25, "candle[candles=2,lit=true,waterlogged=false]")
    h.seat(7, 2, 26, "south", "birch")
    h.fill(10, 2, 23, 10, 4, 26, "bookshelf")
    h.chest(5, 2, 27, "north", "minecraft:chests/village/village_cartographer")
    h.put(5, 2, 22, "cartography_table")
    h.put(9, 2, 22, "lectern[facing=west,has_book=false,powered=false]")
    h.lamp(8, 6, 24, 1)
    # the pantry, with a door to the garden
    h.door(12, 21, "south", "birch", 2)
    h.put(16, 2, 27, "smoker[facing=west,lit=false]")
    h.put(16, 2, 26, "furnace[facing=west,lit=false]")
    h.put(16, 2, 25, "water_cauldron[level=3]")
    h.chest(16, 2, 23, "west", "minecraft:chests/village/village_butcher", "barrel")
    h.chest(16, 3, 23, "west", "minecraft:chests/village/village_butcher", "barrel")
    h.put(12, 2, 27, "crafting_table")
    h.table(13, 24, 14, 24, 2, "birch")
    h.lamp(14, 6, 25, 1)
    # the bedroom (east)
    h.door(21, 21, "south", "birch", 2)
    h.fill(19, 2, 23, 21, 2, 26, "light_blue_carpet")
    h.bed(22, 2, 24, "east", "light_blue")
    h.bed(22, 2, 25, "east", "light_blue")
    h.put(23, 2, 23, "birch_planks")
    h.put(23, 3, 23, "potted_oxeye_daisy")
    h.put(23, 2, 26, "birch_planks")
    h.put(23, 3, 26, "lantern[hanging=false,waterlogged=false]")
    h.chest(18, 2, 27, "north")
    h.put(19, 2, 27, "bookshelf")
    h.put(18, 2, 22, "decorated_pot[cracked=false,facing=north,waterlogged=false]")
    h.lamp(20, 6, 25, 1)
    h.spots += [("mayor", 12, 2, 17), ("person", 13, 2, 25)]


def greece_noble():
    """The noble's villa of a Greek village: white wings with roof terraces round a court of columns and a pool, a blue dome over all."""
    w, d = 37, 36
    h = House("greece_noble", 44)
    column = "quartz_pillar[axis=y]"
    white = "calcite"
    grounds(h, w, d, "calcite", "birch_fence", column, "chiseled_quartz_block", 6, (17, 18, 19))
    h.fill(17, 0, 0, 19, 0, 8, LANE)
    # the wings
    h.fill(3, -3, 9, 33, -1, 32, "smooth_stone")
    h.fill(3, 0, 9, 33, 0, 32, "smooth_sandstone")
    h.walls(3, 1, 9, 33, 5, 32, white)
    h.fill(3, 6, 9, 33, 6, 32, "smooth_sandstone")
    # the court, open to the sky
    h.walls(11, 1, 14, 25, 5, 25, white)
    h.fill(12, 6, 15, 24, 6, 24, "air")
    for x in range(12, 25):
        for z in range(15, 25):
            h.put(x, 0, z, "polished_diorite" if (x + z) % 2 else "smooth_sandstone")
    for x in range(15, 22):
        for z in range(17, 23):
            rim = x in (15, 21) or z in (17, 22)
            h.put(x, 0, z, "smooth_quartz" if rim else "water[level=0]")
            h.put(x, -1, z, "smooth_quartz" if rim else "light_blue_terracotta")
            h.put(x, -2, z, "smooth_stone")
    for x in (13, 16, 20, 23):
        for z in (15, 24):
            h.fill(x, 1, z, x, 5, z, column)
    for z in (18, 21):
        for x in (13, 23):
            h.fill(x, 1, z, x, 5, z, column)
    h.ring(12, 6, 15, 24, 24, "smooth_sandstone")
    h.ring(13, 6, 16, 23, 23, lambda f: f"smooth_sandstone_stairs[facing={OPP[f]},half=top]")
    for x, z in ((12, 15), (24, 15), (12, 24), (24, 24)):
        h.put(x, 1, z, "decorated_pot[cracked=false,facing=north,waterlogged=false]")
    # terraces over the wings: a white parapet
    h.ring(3, 7, 9, 33, 32, white)
    h.ring(3, 8, 9, 33, 32, "smooth_quartz_slab[type=bottom,waterlogged=false]")
    for x, z in ((3, 9), (12, 9), (24, 9), (33, 9), (3, 20), (33, 20), (3, 32), (33, 32)):
        h.put(x, 8, z, "chiseled_quartz_block")
        h.put(x, 9, z, "lantern[hanging=false,waterlogged=false]")
    for x in range(12, 25):
        for z in range(15, 25):
            if x in (12, 24) or z in (15, 24):
                h.put(x, 7, z, "birch_fence")
    # the back wing's upper floor, and the dome on its drum
    h.walls(8, 7, 25, 28, 11, 32, white)
    h.fill(8, 12, 25, 28, 12, 32, "smooth_sandstone")
    h.fill(9, 12, 26, 27, 12, 31, "smooth_sandstone_slab[type=bottom,waterlogged=false]")
    h.ring(8, 13, 25, 28, 32, "smooth_quartz_slab[type=bottom,waterlogged=false]")
    cx, cz = 18, 28.5
    for x in range(12, 25):
        for z in range(23, 35):
            r = ((x - cx) ** 2 + (z - cz) ** 2) ** 0.5
            for y in range(12, 21):
                if y <= 14:
                    if r <= 5.0:
                        h.put(x, y, z, white if r > 3.9 else "air")
                else:
                    up = (r ** 2 + ((y - 14.5) * 0.98) ** 2) ** 0.5
                    if up <= 5.0:
                        h.put(x, y, z, "blue_concrete" if up > 3.9 else "air")
    for x, z in ((18, 23), (18, 24)):
        if h.b.get((x, 13, z)) == white:
            h.fill(17, 13, z, 19, 14, z, "glass_pane")
    for x in (13, 23):
        for z in (28, 29):
            if h.b.get((x, 13, z)) == white:
                h.put(x, 13, z, "glass_pane")
    h.put(18, 20, 28, "blue_concrete")
    h.put(18, 20, 29, "blue_concrete")
    h.put(18, 21, 28, "smooth_quartz")
    h.put(18, 22, 28, "end_rod[facing=up]")
    # the way in: a porch of two columns, doors, a passage to the court
    h.fill(15, 0, 7, 21, 0, 8, "smooth_sandstone")
    for x in (15, 21):
        h.fill(x, 1, 7, x, 5, 7, column)
    h.fill(15, 6, 7, 21, 6, 8, "smooth_quartz")
    h.fill(14, 7, 7, 22, 7, 7, "smooth_quartz_slab[type=bottom,waterlogged=false]")
    h.lamp(18, 5, 8)
    for x in (16, 20):
        h.put(x, 3, 8, "blue_wall_banner[facing=north]")
    greece_noble_inside(h, column)
    # windows, blue-green shutters
    for x in (6, 9, 13, 23, 27, 30):
        h.window(x, 2, 9, "north", 2, sill="smooth_quartz_slab", shutter="warped")
    for z in (12, 15, 21, 24, 28):
        h.window(3, 2, z, "west", 2, sill="smooth_quartz_slab", shutter="warped")
        h.window(33, 2, z, "east", 2, sill="smooth_quartz_slab", shutter="warped")
    for x in (6, 12, 16, 20, 24, 30):
        h.window(x, 2, 32, "south", 2, sill="smooth_quartz_slab", shutter="warped")
    for x in (11, 15, 21, 25):
        h.window(x, 8, 32, "south", 2, sill="smooth_quartz_slab", shutter="warped")
    for x in (11, 14, 22, 25):
        h.window(x, 8, 25, "north", 2, sill="smooth_quartz_slab", shutter="warped")
    # the grounds: cypresses along the front, olives, flowers
    for x in (4, 9, 27, 32):
        h.put(x, 0, 4, "dirt")
        h.put(x, 1, 4, "spruce_log[axis=y]")
        for y in range(2, 8):
            h.put(x, y, 4, "spruce_leaves[distance=1,persistent=true,waterlogged=false]")
            if y < 6:
                for dx, dz in STEP.values():
                    h.over(x + dx, y, 4 + dz, "spruce_leaves[distance=1,persistent=true,waterlogged=false]")
    h.flowers(1, 1, 15, 7, ["cornflower", "white_tulip", "allium", "azure_bluet", "pink_tulip"], 0.3)
    h.flowers(21, 1, 35, 7, ["cornflower", "white_tulip", "allium", "azure_bluet", "pink_tulip"], 0.3)
    for x in range(2, 35, 2):
        h.over(x, 1, 34, "flowering_azalea" if x % 4 == 0 else "azalea")
    return h, w, d


def greece_noble_inside(h, column):
    """Its rooms: dining room and kitchen (west), bath and guests (east), the salon behind the court; the noble's rooms under the dome."""
    white = "calcite"
    door = "warped"

    def way(x, z, facing, y=1):
        h.door(x, z, facing, door, y)

    # the front wing: the passage between two small rooms
    for x in (15, 21):
        h.fill(x, 1, 10, x, 5, 13, white)
    h.put(17, 1, 9, column)
    h.door(18, 9, "south", door, 1, "left")
    h.door(17, 9, "south", door, 1, "right")
    for x in (16, 19):
        h.fill(x, 1, 9, x, 5, 9, column)
    h.fill(17, 3, 9, 18, 4, 9, "glass_pane")
    h.fill(17, 1, 10, 18, 1, 13, "light_blue_carpet")
    h.fill(17, 1, 14, 18, 3, 14, "air")
    h.lamp(18, 5, 11)
    # west: the dining room, then the kitchen
    h.fill(11, 1, 10, 11, 5, 13, "air")
    h.fill(4, 1, 20, 10, 5, 20, white)
    way(15, 12, "west")
    h.table(7, 13, 7, 17, 1, "birch", "white_carpet")
    for z in range(13, 18):
        h.seat(6, 1, z, "west", "birch")
        h.seat(8, 1, z, "east", "birch")
    h.put(7, 2, 15, "candle[candles=3,lit=true,waterlogged=false]")
    h.chandelier(7, 5, 15, 0, "birch")
    h.lamp(12, 5, 12)
    h.put(4, 1, 10, "decorated_pot[cracked=false,facing=north,waterlogged=false]")
    h.put(13, 1, 13, "potted_flowering_azalea_bush")
    way(11, 18, "west")
    way(9, 20, "south")
    for z in (22, 23):
        h.put(4, 1, z, "smoker[facing=east,lit=false]" if z == 22 else "furnace[facing=east,lit=false]")
    h.put(4, 1, 24, "water_cauldron[level=3]")
    h.chest(4, 1, 26, "east", "minecraft:chests/village/village_butcher", "barrel")
    h.chest(4, 1, 27, "east", "minecraft:chests/village/village_butcher")
    h.table(7, 23, 7, 24, 1, "birch")
    h.lamp(7, 5, 24)
    # east: a study by the door, a guests' room, the bath
    way(21, 12, "east")
    h.fill(25, 1, 10, 25, 5, 13, "air")
    h.fill(26, 1, 14, 32, 5, 14, white)
    way(27, 14, "south")
    h.fill(26, 1, 21, 32, 5, 21, white)
    h.shelves(28, 13, 32, 13, 1, 3)
    h.put(32, 1, 11, "lectern[facing=west,has_book=false,powered=false]")
    h.fill(29, 1, 11, 30, 1, 11, "birch_slab[type=top,waterlogged=false]")
    h.seat(29, 1, 10, "north", "birch")
    h.lamp(24, 5, 12)
    h.lamp(30, 5, 11)
    h.fill(28, 1, 16, 30, 1, 19, "light_blue_carpet")
    h.bed(31, 1, 16, "east", "cyan")
    h.bed(31, 1, 19, "east", "cyan")
    h.put(32, 1, 17, "birch_planks")
    h.put(32, 2, 17, "potted_cornflower")
    h.chest(32, 1, 18, "west")
    h.lamp(29, 5, 17)
    way(25, 18, "east")
    way(25, 23, "east")
    for x in range(29, 32):
        for z in range(23, 26):
            h.put(x, 0, z, "water[level=0]")
            h.put(x, -1, z, "light_blue_terracotta")
            h.put(x, -2, z, "smooth_stone")
    h.put(32, 1, 22, "decorated_pot[cracked=false,facing=north,waterlogged=false]")
    h.lamp(28, 5, 24)
    # behind the court: the salon, its hearth, and the stair
    h.fill(10, 1, 26, 10, 5, 31, white)
    h.fill(26, 1, 26, 26, 5, 31, white)
    h.fill(4, 1, 25, 10, 5, 25, "air")
    h.fill(26, 1, 25, 32, 5, 25, "air")
    for x in range(29, 32):
        h.put(x, 0, 25, "water[level=0]")
        h.put(x, -1, 25, "light_blue_terracotta")
    way(10, 28, "east")
    way(26, 28, "east")
    for x in (17, 19):
        h.fill(x, 1, 25, x, 4, 25, column)
    h.fill(18, 1, 25, 18, 3, 25, "air")
    way(18, 25, "south")
    h.fill(14, 1, 28, 18, 1, 30, "blue_carpet")
    h.hearth(16, 31, "north", 1, "polished_diorite", "smooth_quartz_slab", 4)
    h.seat(13, 1, 28, "west", "birch")
    h.seat(13, 1, 29, "west", "birch")
    h.seat(19, 1, 29, "east", "birch")
    h.shelves(11, 31, 12, 31, 1, 3)
    h.lamp(14, 5, 28)
    for k in range(6):
        for z in (30, 31):
            h.put(19 + k, 1 + k, z, "smooth_sandstone_stairs[facing=east,half=bottom]")
            for y in range(1, 1 + k):
                h.put(19 + k, y, z, "smooth_sandstone")
    h.fill(19, 6, 30, 23, 6, 31, "air")
    h.put(24, 6, 30, "smooth_sandstone_stairs[facing=east,half=bottom]")
    h.put(24, 6, 31, "smooth_sandstone_stairs[facing=east,half=bottom]")
    h.fill(24, 7, 30, 24, 10, 31, "air")
    for x in range(19, 25):
        h.put(x, 7, 29, "birch_fence")
    for z in (30, 31):
        h.put(18, 7, z, "birch_fence")
    h.lamp(22, 5, 27)
    # above: a hall under the dome, open to the terraces; the noble's room (west), a chamber (east)
    h.fill(12, 7, 26, 12, 11, 31, white)
    h.fill(26, 7, 26, 26, 11, 31, "air")
    way(12, 27, "west", 7)
    for x in (17, 19):
        h.fill(x, 7, 25, x, 10, 25, column)
    way(18, 25, "north", 7)
    way(28, 28, "east", 7)
    way(8, 28, "west", 7)
    h.fill(16, 7, 27, 20, 7, 28, "blue_carpet")
    h.lamp(18, 13, 28, 5)
    h.fill(13, 7, 31, 15, 7, 31, "bookshelf")
    h.fill(13, 8, 31, 14, 8, 31, "bookshelf")
    h.put(16, 7, 31, "potted_white_tulip")
    h.bed(10, 7, 30, "west", "blue")
    h.bed(10, 7, 31, "west", "blue")
    h.chest(9, 7, 26, "south")
    h.put(11, 7, 26, "potted_cornflower")
    h.lamp(10, 11, 29)
    h.seat(27, 7, 31, "east", "birch")
    h.put(27, 7, 26, "decorated_pot[cracked=false,facing=north,waterlogged=false]")
    h.lamp(26, 11, 28)
    # the terraces: a pergola with vines over a table on the east one, loungers on the west one
    for x in (27, 31):
        for z in (15, 20):
            h.fill(x, 7, z, x, 9, z, "stripped_birch_log[axis=y]")
    for x in range(27, 32):
        for z in range(15, 21):
            if z % 2 == 1 or x in (27, 31):
                h.put(x, 10, z, "stripped_birch_log[axis=%s]" % ("z" if x in (27, 31) else "x"))
            elif (x + z) % 3:
                h.put(x, 10, z, "azalea_leaves[distance=1,persistent=true,waterlogged=false]")
    h.table(29, 17, 29, 18, 7, "birch")
    for z in (17, 18):
        h.seat(28, 7, z, "west", "birch")
        h.seat(30, 7, z, "east", "birch")
    h.lamp(29, 9, 17)
    for z in (14, 17):
        h.put(6, 7, z, "birch_stairs[facing=west,half=bottom]")
        h.put(7, 7, z, "birch_slab[type=bottom,waterlogged=false]")
    for x, z in ((4, 10), (32, 10), (4, 24), (32, 24), (14, 10), (22, 10)):
        h.put(x, 7, z, "potted_azalea_bush")
    h.spots += [("noble", 17, 1, 27), ("person", 8, 1, 26)]
