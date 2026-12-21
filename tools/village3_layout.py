#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""A whole village laid out as Minecraft 1.20.1's jigsaw placement lays one out (JigsawPlacement and its Placer), for judging the towns
tools/village3_build.py writes before a world is made:

- the start piece is drawn from the start pool by weight, turned at random, and set so its ground level meets the ground;
- the pieces are expanded breadth first; each jigsaw of a piece, in a shuffled order, tries its pool's pieces in a weighted shuffled order
  (each distinct piece once: a piece that fit nowhere still fits nowhere), every turn of each, every jigsaw of the candidate that can
  attach (facing back, the same top unless the joint is rollable, its name the parent's target); at the structure's depth only the pool's
  fallback is tried, and the empty element ends the search;
- a candidate's box must lie in the free space: a jigsaw pointing out of its piece uses the space the piece was given (at first the
  structure's reach round the start, less the start), one pointing into its piece uses that piece's own box; a piece placed is taken out
  of the space it used;
- rigid pieces on rigid parents keep the parent's heights, anything else meets the ground (here flat); the expansion hack raises a low
  piece's box by the tallest piece of the pools its inward jigsaws name.

The ground is flat (the game lets streets follow the island and stands houses on their foundations). Rule processors are applied (their
block and random-block inputs) and ignored blocks left out, so the picture shows the blocks as they land: an isometric view and a map
from above, with the people's spots marked.
"""
import os
import random

import structure_view as sv

END, BYTE, SHORT, INT, LONG, FLOAT, DOUBLE, BYTE_ARRAY, STRING, LIST, COMPOUND, INT_ARRAY, LONG_ARRAY = range(13)
HORIZONTAL = ["north", "east", "south", "west"]
STEP = {"north": (0, 0, -1), "south": (0, 0, 1), "east": (1, 0, 0), "west": (-1, 0, 0), "up": (0, 1, 0), "down": (0, -1, 0)}
OPP = {"north": "south", "south": "north", "east": "west", "west": "east", "up": "down", "down": "up"}
GROUND = 64  # the first free height of the flat ground (grass at 63)
NONE, CW90, CW180, CCW90 = 0, 1, 2, 3


def turn_dir(d, rot):
    if d in ("up", "down"):
        return d
    return HORIZONTAL[(HORIZONTAL.index(d) + rot) % 4]


def turn_pos(x, y, z, rot):
    """StructureTemplate.transform about the pivot (0, 0, 0), no mirror."""
    if rot == CW90:
        return -z, y, x
    if rot == CCW90:
        return z, y, -x
    if rot == CW180:
        return -x, y, -z
    return x, y, z


class Box:
    __slots__ = ("x0", "y0", "z0", "x1", "y1", "z1")

    def __init__(self, x0, y0, z0, x1, y1, z1):
        self.x0, self.y0, self.z0 = min(x0, x1), min(y0, y1), min(z0, z1)
        self.x1, self.y1, self.z1 = max(x0, x1), max(y0, y1), max(z0, z1)

    def moved(self, dx, dy, dz):
        return Box(self.x0 + dx, self.y0 + dy, self.z0 + dz, self.x1 + dx, self.y1 + dy, self.z1 + dz)

    def inside(self, x, y, z):
        return self.x0 <= x <= self.x1 and self.y0 <= y <= self.y1 and self.z0 <= z <= self.z1

    def within(self, o):
        return o.x0 <= self.x0 and self.x1 <= o.x1 and o.y0 <= self.y0 and self.y1 <= o.y1 and o.z0 <= self.z0 and self.z1 <= o.z1

    def meets(self, o):
        return self.x0 <= o.x1 and o.x0 <= self.x1 and self.y0 <= o.y1 and o.y0 <= self.y1 and self.z0 <= o.z1 and o.z0 <= self.z1


class Space:
    """A free shape: a box less the boxes taken from it."""

    def __init__(self, box, taken=()):
        self.box = box
        self.taken = list(taken)

    def fits(self, b):
        return b.within(self.box) and not any(b.meets(t) for t in self.taken)


class Template:
    def __init__(self, root):
        r = root[1]
        self.size = r["size"][1][1]
        palette = r["palette"][1][1] if "palette" in r else r["palettes"][1][1][0]
        self.names = [s["Name"][1] for s in palette]
        self.props = [{k: v[1] for k, v in s.get("Properties", (COMPOUND, {}))[1].items()} for s in palette]
        self.blocks = []
        self.jigsaws = []
        for b in r["blocks"][1][1]:
            x, y, z = b["pos"][1][1]
            st = b["state"][1]
            name = self.names[st]
            self.blocks.append((x, y, z, st))
            if name == "minecraft:jigsaw" and "nbt" in b:
                nbt = {k: v[1] for k, v in b["nbt"][1].items() if v[0] == STRING}
                front, top = self.props[st].get("orientation", "north_up").split("_")
                self.jigsaws.append((x, y, z, front, top, nbt))
        self.people = [tuple(e["blockPos"][1][1]) for e in r.get("entities", (LIST, (COMPOUND, [])))[1][1]
                       if e["nbt"][1].get("id", (STRING, ""))[1].startswith("hexhaki:")]

    def box(self, rot, ox=0, oy=0, oz=0):
        sx, sy, sz = self.size
        ax, ay, az = turn_pos(0, 0, 0, rot)
        bx, by, bz = turn_pos(sx - 1, sy - 1, sz - 1, rot)
        return Box(ax + ox, ay + oy, az + oz, bx + ox, by + oy, bz + oz)

    def turned_jigsaws(self, rot):
        out = []
        for (x, y, z, front, top, nbt) in self.jigsaws:
            tx, ty, tz = turn_pos(x, y, z, rot)
            out.append(((tx, ty, tz), turn_dir(front, rot), turn_dir(top, rot), nbt))
        return out


def can_attach(a, b):
    """JigsawBlock.canAttach: a's front against b's, the same top unless a's joint rolls, a's target b's name."""
    _, af, at, an = a
    _, bf, bt, bn = b
    joint = an.get("joint") or ("aligned" if af in HORIZONTAL else "rollable")
    return af == OPP[bf] and (joint == "rollable" or at == bt) and an.get("target", "") == bn.get("name", "")


class Piece:
    def __init__(self, element, template, pos, rot, box, depth):
        self.element = element
        self.template = template
        self.pos = pos
        self.rot = rot
        self.box = box
        self.depth = depth


class World:
    """The structure's data: pools by name (their JSON), templates by location (typed roots, read on demand), processor lists."""

    def __init__(self, pools, template_of, processors):
        self.pools = pools
        self.template_of = template_of
        self.processors = processors
        self.cache = {}
        self.max_size = {}

    def template(self, location):
        if location not in self.cache:
            root = self.template_of(location)
            self.cache[location] = Template(root) if root is not None else None
        return self.cache[location]

    def pool_size(self, name):
        if name not in self.max_size:
            best = 0
            for e in self.pools.get(name, {}).get("elements", []):
                el = e["element"]
                if "location" in el and self.template(el["location"]) is not None:
                    best = max(best, self.template(el["location"]).size[1])
            self.max_size[name] = best
        return self.max_size[name]


def shuffled(pool, rng):
    """StructureTemplatePool.getShuffledTemplates, each distinct element once in the order of its first draw."""
    entries = []
    for e in pool.get("elements", []):
        entries += [e["element"]] * int(e["weight"])
    rng.shuffle(entries)
    seen, out = set(), []
    for el in entries:
        key = repr(el)
        if key not in seen:
            seen.add(key)
            out.append(el)
    return out


def layout(world, start_pool, size, reach, seed, start_height=0, expansion_hack=True):
    """The pieces of one village (a list of Piece) and what went wrong (missing pools and pieces)."""
    rng = random.Random(seed)
    problems = set()
    start_el = None
    pool = world.pools[start_pool]
    entries = []
    for e in pool["elements"]:
        entries += [e["element"]] * int(e["weight"])
    start_el = rng.choice(entries)
    t = world.template(start_el["location"])
    rot = rng.randrange(4)
    box = t.box(rot)
    ground = start_height + GROUND
    dy = ground - (box.y0 + 1)  # its ground level (the box's foot plus one) at the start's height
    pos = (0, dy, 0)
    box = box.moved(0, dy, 0)
    start = Piece(start_el, t, pos, rot, box, 0)
    pieces = [start]
    cx, cz = (box.x0 + box.x1) // 2, (box.z0 + box.z1) // 2
    cy = ground
    reach_box = Box(cx - reach, cy - reach, cz - reach, cx + reach, cy + reach, cz + reach)
    queue = [(start, Space(reach_box, [box]))]
    while queue:
        piece, free = queue.pop(0)
        inner = [None]
        parent_rigid = piece.element.get("projection", "rigid") == "rigid"
        jigs = piece.template.turned_jigsaws(piece.rot)
        rng.shuffle(jigs)
        y_base = piece.box.y0
        for jig in jigs:
            (jx, jy, jz), front, top, nbt = jig
            wx, wy, wz = jx + piece.pos[0], jy + piece.pos[1], jz + piece.pos[2]
            sx, sy, sz = STEP[front]
            tx, ty, tz = wx + sx, wy + sy, wz + sz
            pool_name = nbt.get("pool", "minecraft:empty")
            if pool_name == "minecraft:empty":
                continue
            pool = world.pools.get(pool_name)
            if pool is None:
                problems.add(f"no pool {pool_name}")
                continue
            fallback_name = pool.get("fallback", "minecraft:empty")
            fallback = world.pools.get(fallback_name, {"elements": []}) if fallback_name != "minecraft:empty" else {"elements": []}
            if fallback_name != "minecraft:empty" and fallback_name not in world.pools:
                problems.add(f"no fallback {fallback_name}")
                continue
            if piece.box.inside(tx, ty, tz):
                if inner[0] is None:
                    inner[0] = Space(piece.box)
                space = inner[0]
            else:
                space = free
            candidates = []
            if piece.depth != size:
                candidates += shuffled(pool, rng)
            candidates += shuffled(fallback, rng)
            rel_y = wy - y_base
            placed = False
            for el in candidates:
                if el.get("element_type") == "minecraft:empty_pool_element":
                    break
                if "location" not in el:
                    continue
                ct = world.template(el["location"])
                if ct is None:
                    problems.add(f"no piece {el['location']}")
                    continue
                rots = [0, 1, 2, 3]
                rng.shuffle(rots)
                for rot in rots:
                    cj = ct.turned_jigsaws(rot)
                    rng.shuffle(cj)
                    cbox0 = ct.box(rot)
                    lift = 0
                    if expansion_hack and cbox0.y1 - cbox0.y0 + 1 <= 16:
                        for (p2, f2, _, n2) in cj:
                            s2 = STEP[f2]
                            if cbox0.inside(p2[0] + s2[0], p2[1] + s2[1], p2[2] + s2[2]):
                                lift = max(lift, world.pool_size(n2.get("pool", "minecraft:empty")),
                                           world.pool_size(world.pools.get(n2.get("pool", ""), {}).get("fallback", "minecraft:empty")))
                    for c in cj:
                        if not can_attach(jig, c):
                            continue
                        (cx2, cy2, cz2) = c[0]
                        ox, oy, oz = tx - cx2, ty - cy2, tz - cz2
                        cbox = ct.box(rot, ox, oy, oz)
                        child_rigid = el.get("projection", "rigid") == "rigid"
                        k1 = rel_y - cy2 + STEP[front][1]
                        if parent_rigid and child_rigid:
                            l1 = y_base + k1
                        else:
                            l1 = GROUND - cy2
                        shift = l1 - cbox.y0
                        cbox = cbox.moved(0, shift, 0)
                        cpos = (ox, oy + shift, oz)
                        test = cbox
                        if lift > 0:
                            span = max(lift + 1, cbox.y1 - cbox.y0)
                            test = Box(cbox.x0, cbox.y0, cbox.z0, cbox.x1, max(cbox.y1, cbox.y0 + span), cbox.z1)
                        if not space.fits(test):
                            continue
                        space.taken.append(test)
                        child = Piece(el, ct, cpos, rot, test, piece.depth + 1)
                        pieces.append(child)
                        if piece.depth + 1 <= size:
                            queue.append((child, space))
                        placed = True
                        break
                    if placed:
                        break
                if placed:
                    break
    return pieces, problems


# ------------------------------------------------------------------------------------------------------------- the blocks as they land
def processed(world, el, template, rng):
    """The template's blocks [(x, y, z, name)] after its element's rule processors (block and random-block inputs) and ignores."""
    procs = el.get("processors", "minecraft:empty")
    plist = []
    if isinstance(procs, str):
        plist = world.processors.get(procs, {}).get("processors", [])
    elif isinstance(procs, dict):
        plist = procs.get("processors", [])
    legacy = el.get("element_type") == "minecraft:legacy_single_pool_element"  # its air left out (BlockIgnoreProcessor.STRUCTURE_AND_AIR)
    out = []
    for (x, y, z, st) in template.blocks:
        name = template.names[st]
        if name == "minecraft:jigsaw":
            continue
        drop = False
        for p in plist:
            kind = p.get("processor_type", "")
            if kind == "minecraft:block_ignore":
                if any(b.get("Name") == name for b in p.get("blocks", [])):
                    drop = True
            elif kind == "minecraft:rule":
                for rule in p.get("rules", []):
                    ip = rule.get("input_predicate", {})
                    lp = rule.get("location_predicate", {"predicate_type": "minecraft:always_true"})
                    if lp.get("predicate_type") != "minecraft:always_true":
                        continue
                    t = ip.get("predicate_type")
                    hit = False
                    if t == "minecraft:block_match" and ip.get("block") == name:
                        hit = True
                    elif t == "minecraft:random_block_match" and ip.get("block") == name and rng.random() < ip.get("probability", 1):
                        hit = True
                    if hit:
                        name = rule["output_state"]["Name"]
                        break
        if drop or name == "minecraft:structure_void" or legacy and name == "minecraft:air":
            continue
        out.append((x, y, z, name))
    # the jigsaws' final states
    for (x, y, z, front, top, nbt) in template.jigsaws:
        final = nbt.get("final_state", "minecraft:air").split("[")[0]
        if not (legacy and final == "minecraft:air"):
            out.append((x, y, z, final))
    return out


def world_blocks(world, pieces, seed):
    """Every block of a laid out village, later pieces over earlier, by position; and the people's spots."""
    rng = random.Random(seed * 31 + 7)
    grid = {}
    people = []
    for p in pieces:
        for (x, y, z, name) in processed(world, p.element, p.template, rng):
            tx, ty, tz = turn_pos(x, y, z, p.rot)
            grid[(tx + p.pos[0], ty + p.pos[1], tz + p.pos[2])] = name
        for (x, y, z) in p.template.people:
            tx, ty, tz = turn_pos(x, y, z, p.rot)
            people.append((tx + p.pos[0], ty + p.pos[1], tz + p.pos[2]))
    return grid, people


AIRS = {"minecraft:air", "minecraft:void_air", "minecraft:cave_air", "minecraft:structure_void", "minecraft:barrier"}


def picture(grid, people, title, s=4, cut=None):
    """An isometric view (the ground flat grass round it) of a laid out village, only its outer blocks drawn."""
    solid = {k: v for k, v in grid.items() if v not in AIRS and k[1] >= GROUND - 1 and (cut is None or k[1] < cut)}
    xs = [k[0] for k in solid]
    zs = [k[2] for k in solid]
    if not solid:
        return None
    for x in range(min(xs) - 4, max(xs) + 5):
        for z in range(min(zs) - 4, max(zs) + 5):
            if (x, GROUND - 1, z) not in solid and grid.get((x, GROUND - 1, z)) not in AIRS:
                solid[(x, GROUND - 1, z)] = "minecraft:grass_block"
    shown = []
    for (x, y, z), name in solid.items():
        if all((x + dx, y + dy, z + dz) in solid for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, 0, 1), (0, 0, -1))):
            continue
        shown.append((x, y, z, name, None))
    marks = [(x, y, z, (40, 80, 220)) for (x, y, z) in people]
    return sv.render(shown, title=title, s=s, people=marks, marks=False)


def plan(grid, people, title, s=3):
    """The village from above: each column's top block, darker the lower."""
    from PIL import Image, ImageDraw
    top = {}
    for (x, y, z), name in grid.items():
        if name in AIRS or y < GROUND - 1:
            continue
        if (x, z) not in top or y > top[(x, z)][0]:
            top[(x, z)] = (y, name)
    if not top:
        return None
    xs = [k[0] for k in top]
    zs = [k[1] for k in top]
    x0, z0 = min(xs) - 4, min(zs) - 4
    w, d = max(xs) - x0 + 5, max(zs) - z0 + 5
    img = Image.new("RGB", (w * s, d * s + 16), (92, 150, 56))
    dr = ImageDraw.Draw(img)
    for (x, z), (y, name) in top.items():
        c = sv.colour(name)
        k = max(0.55, min(1.25, 0.8 + (y - GROUND) * 0.03))
        c = tuple(min(255, int(v * k)) for v in c)
        dr.rectangle(((x - x0) * s, (z - z0) * s + 16, (x - x0) * s + s - 1, (z - z0) * s + 16 + s - 1), fill=c)
    for (x, y, z) in people:
        dr.ellipse(((x - x0) * s - 2, (z - z0) * s + 14, (x - x0) * s + s + 1, (z - z0) * s + 16 + s + 1), fill=(40, 80, 220))
    dr.text((4, 2), title, fill=(0, 0, 0))
    return img
