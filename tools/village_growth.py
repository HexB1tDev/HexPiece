#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The buildings a town grows by (server/TownGrowth), written into src/main/resources/data/hexhaki/structures/growth/ with their plans in
data/hexhaki/growth/buildings.txt: for each of the two kinds of town the mayor's manor and the noble's estate (tools/village_halls.py)
and its further houses, made of the town's own pieces (tools/village3_build.py) and closed (their jigsaws worked out here).

Each is checked before it is written: every block that needs another to stand on, hang from or lean on has it, and one can walk from the
gate to where its people stand, to every bed and to every chest.

Usage: python3 tools/village_growth.py [PREVIEW.png]
"""
import os
import random
import sys

import structure_view as sv
import village3_build as town
import village3_layout as jig
import village_halls as halls

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DATA = os.path.join(ROOT, "src", "main", "resources", "data", "hexhaki")
NAMES = "hexhaki:growth/"
STYLES = ("europe", "greece")
ROWS = 12  # the further rows of houses each kind of town has to grow by
DEEP = 4  # how many layers of a house's footing are kept (the ground under them is made good where it stands)
STRING, LIST, COMPOUND, INT = town.STRING, town.LIST, town.COMPOUND, town.INT

AIR = ("minecraft:air", "")
OPEN_WORDS = ("carpet", "_door", "pressure_plate", "tulip", "daisy", "allium", "bluet", "cornflower", "orchid", "poppy", "dandelion", "torch",
              "button", "banner", "sign", "tripwire", "rail", "fern")
PLANTS = ("tulip", "daisy", "allium", "bluet", "cornflower", "orchid", "poppy", "dandelion", "azalea", "sapling", "fern")
SOILS = ("grass_block", "dirt", "podzol", "farmland", "moss_block")


def kind(blocks, p):
    return sv.parted(blocks.get(p, "air"))[0].split(":", 1)[1]


def passable(blocks, p):
    n = kind(blocks, p)
    if n == "air":
        return True
    if n.startswith("potted_") or n.endswith("_leaves") or n in ("azalea", "flowering_azalea"):
        return False
    if n.endswith("trapdoor"):
        return "open=true" in blocks[p]
    return any(w in n for w in OPEN_WORDS)


def height(blocks, p):
    """How high in its cell what stands at p holds whoever steps on it (sixteenths), 0 for nothing."""
    if passable(blocks, p):
        return 0
    n = kind(blocks, p)
    if "water" == n or n.endswith("_fence") or n.endswith("_wall") or n.endswith("_pane") or n == "iron_bars" or "leaves" in n:
        return 24  # not stood on
    return max(b[4] for b in sv.shape(blocks[p], ()))


def reach(blocks, start):
    """Every cell one can walk to from {@code start}: up a step of a block at the most, down three."""
    seen, queue = {start}, [start]
    while queue:
        x, y, z = queue.pop()
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            for dy in (0, 1, -1, -2, -3):
                p = (x + dx, y + dy, z + dz)
                if p in seen or not passable(blocks, p) or not passable(blocks, (p[0], p[1] + 1, p[2])):
                    continue
                under = height(blocks, (p[0], p[1] - 1, p[2]))
                if not 1 <= under <= 16:
                    continue
                if dy > 0 and not passable(blocks, (x, y + 2, z)):
                    continue
                if dy < 0 and any(not passable(blocks, (p[0], y + k, p[2])) for k in range(dy, 2)):
                    continue
                seen.add(p)
                queue.append(p)
    return seen


def faults(h, gate):
    """What is wrong with a house: blocks nothing holds, and what one cannot walk to from {@code gate}."""
    b = h.b
    out = []

    def full(p, top=False, bottom=False):
        s = b.get(p, "air")
        if sv.parted(s)[0] in AIR or passable(b, p):
            return False
        boxes = sv.shape(s, ())
        if top:
            return any(k[4] == 16 and k[0] <= 6 and k[3] >= 10 and k[2] <= 6 and k[5] >= 10 for k in boxes)
        if bottom:
            return any(k[1] == 0 and k[0] <= 6 and k[3] >= 10 and k[2] <= 6 and k[5] >= 10 for k in boxes)
        return sv.solid(s)

    for p, state in b.items():
        n, props = sv.parted(state)
        n = n.split(":", 1)[1]
        x, y, z = p
        down, up = (x, y - 1, z), (x, y + 1, z)
        # sand, gravel and powder fall as soon as they are placed; under the ground's top (y 0) the ground itself is where nothing is drawn
        if (n.endswith("concrete_powder") or n in ("sand", "red_sand", "gravel")) and (down in b or y > 0) \
                and sv.parted(b.get(down, "air"))[0] in AIR + ("minecraft:water",):
            out.append(f"{n} at {p} falls")
        if n in ("lantern", "soul_lantern"):
            if props.get("hanging") == "true":
                k = kind(b, up)
                ok = k == "chain" or k.endswith("_fence") or full(up, bottom=True)
            else:
                ok = kind(b, down).endswith(("_fence", "_wall")) or full(down, top=True)
        elif n == "chain":
            ok = kind(b, up) == "chain" or full(up, bottom=True) or not passable(b, up)
        elif n.endswith("carpet"):
            ok = kind(b, down) != "air"
        elif n.endswith("pressure_plate") or n.endswith("candle"):
            ok = kind(b, down).endswith("_fence") or full(down, top=True)
        elif n.endswith("_door"):
            ok = props["half"] == "upper" and kind(b, down) == n or props["half"] == "lower" and kind(b, up) == n and full(down, top=True)
        elif n.endswith("_bed"):
            dx, dz = halls.STEP[props["facing"]]
            m = 1 if props["part"] == "foot" else -1
            ok = kind(b, (x + m * dx, y, z + m * dz)) == n
        elif any(w in n for w in PLANTS) and not n.startswith("potted_") and not n.endswith("_leaves"):
            ok = kind(b, down) in SOILS
        elif n.endswith("wall_sign"):
            dx, dz = halls.STEP[props["facing"]]
            ok = not passable(b, (x - dx, y, z - dz))
        elif n.endswith(("wall_banner", "wall_torch")) or n == "ladder":
            dx, dz = halls.STEP[props["facing"]]
            ok = full((x - dx, y, z - dz))
        else:
            ok = True
        if not ok:
            out.append(f"{p} {state}: nothing holds it")
    walked = reach(b, gate)
    for who, x, y, z in h.spots:
        if kind(b, (x, y, z)) != "air" or kind(b, (x, y + 1, z)) != "air":
            out.append(f"the {who} cannot stand at {(x, y, z)}")
        if (x, y, z) not in walked:
            out.append(f"no way to the {who}'s spot {(x, y, z)}")
    for p, state in b.items():
        n, props = sv.parted(state)
        if n.endswith("_bed") and props["part"] == "foot" or n in ("minecraft:chest", "minecraft:barrel"):
            x, y, z = p
            if not any((x + dx, y + dy, z + dz) in walked for dx in (-1, 0, 1) for dz in (-1, 0, 1) for dy in (0, -1)):
                out.append(f"no way to the {n} at {p}")
    h.walked = walked
    return out


def floor_plan(h, y, title, s=14):
    """One storey from above: what stands on its floor, from its feet to its eyes; where one can walk marked."""
    from PIL import Image, ImageDraw
    xs, zs = [p[0] for p in h.b], [p[2] for p in h.b]
    x0, z0, x1, z1 = min(xs), min(zs), max(xs), max(zs)
    img = Image.new("RGB", ((x1 - x0 + 1) * s, (z1 - z0 + 1) * s + 16), (255, 255, 255))
    dr = ImageDraw.Draw(img)
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            for yy, k in ((y - 1, 0.55), (y, 1.0), (y + 1, 1.0)):
                state = h.b.get((x, yy, z), "air")
                n = sv.parted(state)[0]
                if n in sv.SKIP:
                    continue
                c = tuple(int(v * k) for v in sv.colour(n))
                for b in sv.shape(state, ()):
                    e = s / 16
                    dr.rectangle(((x - x0 + b[0] / 16) * s, (z - z0 + b[2] / 16) * s + 16, (x - x0 + b[3] / 16) * s - 1, (z - z0 + b[5] / 16) * s + 15),
                                 fill=c, outline=tuple(int(v * 0.8) for v in c) if yy >= y and n != "minecraft:air" else None)
            if (x, y, z) in h.walked:
                dr.rectangle(((x - x0 + 0.42) * s, (z - z0 + 0.42) * s + 16, (x - x0 + 0.58) * s, (z - z0 + 0.58) * s + 16), fill=(0, 220, 60))
    for who, x, yy, z in h.spots:
        if yy == y:
            dr.ellipse(((x - x0 + 0.2) * s, (z - z0 + 0.2) * s + 16, (x - x0 + 0.8) * s, (z - z0 + 0.8) * s + 16), fill=(40, 80, 230))
    dr.text((4, 2), title, fill=(0, 0, 0))
    return img


# ------------------------------------------------------------------------------------------------------------- the towns' own houses, closed
def state_text(name, props):
    return name + ("[" + ",".join(f"{k}={v}" for k, v in sorted(props.items())) + "]" if props else "")


def ruled(world, el, name, props, rng):
    """A block after its piece's processors (tools/village3_layout.processed, its properties kept): (name, properties), None if left out."""
    procs = el.get("processors", "minecraft:empty")
    plist = world.processors.get(procs, {}).get("processors", []) if isinstance(procs, str) else procs.get("processors", [])
    for p in plist:
        if p.get("processor_type") == "minecraft:block_ignore" and any(b.get("Name") == name for b in p.get("blocks", [])):
            return None
        if p.get("processor_type") != "minecraft:rule":
            continue
        for rule in p.get("rules", []):
            ip = rule.get("input_predicate", {})
            t = ip.get("predicate_type")
            if rule.get("location_predicate", {"predicate_type": "minecraft:always_true"}).get("predicate_type") != "minecraft:always_true":
                continue
            if t == "minecraft:block_match" and ip.get("block") == name \
                    or t == "minecraft:random_block_match" and ip.get("block") == name and rng.random() < ip.get("probability", 1):
                name, props = rule["output_state"]["Name"], dict(rule["output_state"].get("Properties", {}))
                break
    return name, props


def closed(world, roots, laid, rng):
    """A laid out piece of town ({@code laid}: tools/village3_layout.layout's) as {place: state} and {place: a block entity's data}."""
    blocks, data = {}, {}
    for p in laid:
        root = roots(p.element["location"])[1]
        palette = town.palette_of(root)
        legacy = p.element.get("element_type") == "minecraft:legacy_single_pool_element"
        for b in root["blocks"][1][1]:
            st = palette[b["state"][1]]
            name = st["Name"][1]
            props = {k: v[1] for k, v in st.get("Properties", (COMPOUND, {}))[1].items()}
            nbt = b.get("nbt")
            if name == "minecraft:jigsaw":
                name, props = sv.parted(nbt[1].get("final_state", (STRING, "minecraft:air"))[1].partition("{")[0])
                nbt = None
            else:
                made = ruled(world, p.element, name, props, rng)
                if made is None:
                    continue
                name, props = made
            if name == "minecraft:structure_void" or name == "minecraft:barrier" or legacy and name in jig.AIRS:
                continue
            x, y, z = jig.turn_pos(*b["pos"][1][1], p.rot)
            at = (x + p.pos[0], y + p.pos[1], z + p.pos[2])
            blocks[at] = sv.turned(state_text(name, props), p.rot)
            data.pop(at, None)
            if nbt is not None:
                data[at] = nbt
    # a bed of two colours is two halves, each gone the first time anything beside it changes: the head's colour for both
    for (x, y, z), state in list(blocks.items()):
        name, props = sv.parted(state)
        if name.endswith("_bed") and props["part"] == "foot":
            dx, dz = halls.STEP[props["facing"]]
            head = sv.parted(blocks.get((x + dx, y, z + dz), "air"))[0]
            if head.endswith("_bed") and head != name:
                blocks[(x, y, z)] = state_text(head, props)
    return blocks, data


def one_house(world, pools, roots, element, seed, ground, front):
    """
    One of a town's houses whole: laid out from its first piece as the game would, that piece unturned, its front then to the north, its
    street's level 0 and its first piece's corner at (0, 0): ({place: state}, {place: data}, how wide its first piece is).
    """
    pools["growth:one"] = {"fallback": "minecraft:empty", "elements": [{"element": element, "weight": 1}]}
    laid, problems = jig.layout(world, "growth:one", 12, 80, seed, 0)
    if problems:
        raise SystemExit(f"{element['location']}: {problems}")
    first = laid[0]
    blocks, data = closed(world, roots, laid, random.Random(seed))
    back = (4 - first.rot) % 4  # unturned
    turn = {"north": 0, "east": 3}[front]
    sx, _, sz = first.template.size

    def put(p):
        x, y, z = p[0] - first.pos[0], p[1] - first.pos[1], p[2] - first.pos[2]
        x, y, z = jig.turn_pos(x, y, z, back)
        x, y, z = jig.turn_pos(x, y, z, turn)
        return (x if turn == 0 else x, y - ground, z + (sx - 1 if turn == 3 else 0))

    out = {put(p): sv.turned(s, back + turn) for p, s in blocks.items()}
    return out, {put(p): n for p, n in data.items()}, sz if turn == 3 else sx


def row(style, number, world, pools, roots):
    """Three or four of a town's houses side by side along a strip of its street, lamps at the strip's ends and a little green behind."""
    rng = random.Random(f"{style}{number}")
    h = halls.House(f"{style}_row_{number + 1}", number)
    h.data = {}
    if style == "europe":
        kinds = [e["element"] for e in pools["hexhaki:village3/europe/europe_small/houses/variant_1"]["elements"]]
        kinds = [k for k in kinds if "longer" not in k["location"] and "corner" not in k["location"]]
        ground, front, gap, wide = 32, "east", 0, 26
        street = halls.PAVED
    else:
        kinds = [e["element"] for e in pools["hexhaki:village3/greece/village/house"]["elements"] if "location" in e["element"]
                 and not any(w in e["element"]["location"] for w in ("birch_decorative_4", "small_"))]
        ground, front, gap, wide = 8, "north", 2, 33
        street = halls.LANE
    x = 0
    deep = 0
    houses = 0
    last = None
    while True:
        el = rng.choice([k for k in kinds if k is not last])
        last = el
        blocks, data, w = one_house(world, pools, roots, el, rng.randrange(1 << 30), ground, front)
        if x + w > wide:
            break
        solid = {p: s for p, s in blocks.items() if -DEEP <= p[1] and not (sv.parted(s)[0] in jig.AIRS and p[1] > 0)}
        side = min(p[0] for p in solid)
        lead = min(p[2] for p in solid if p[1] >= 0)
        for (bx, y, z), s in solid.items():
            h.b[(bx + x + 1, y, z + 3)] = "air" if sv.parted(s)[0] in jig.AIRS else s
        for (bx, y, z), n in data.items():
            if (bx, y, z) in solid:
                h.data[(bx + x + 1, y, z + 3)] = n
        houses += "farm" not in el["location"]
        deep = max(deep, max(p[2] for p in solid) + 3)
        x += w + gap
    w, d = x - gap + 2, deep + 3
    # their footing's outermost blocks may stand out of the row's own strip by a sill or an awning: the strip is what the ground is made for
    for xx in range(w):
        for zz in range(d):
            if (xx, 0, zz) not in h.b or sv.parted(h.b[(xx, 0, zz)])[0] in sv.SKIP:
                h.b[(xx, 0, zz)] = h.any(street) if zz <= 2 else "grass_block"
    for xx in (0, w - 1):
        if (xx, 1, 1) not in h.b:
            if style == "europe":
                h.put(xx, 1, 1, "andesite_wall")
                h.put(xx, 2, 1, "andesite_wall")
                h.put(xx, 3, 1, "lantern[hanging=false,waterlogged=false]")
            else:
                h.put(xx, 1, 1, "oak_fence")
                h.put(xx, 2, 1, "oak_fence")
                h.put(xx, 3, 1, "lantern[hanging=false,waterlogged=false]")
    if style == "greece":
        for xx in range(1, w - 1):
            for zz in range(3, d - 1):
                if h.b[(xx, 0, zz)] == "grass_block" and (xx, 1, zz) not in h.b and rng.random() < 0.3:
                    h.put(xx, 1, zz, rng.choice(["azalea", "flowering_azalea", "oxeye_daisy", "cornflower"]))
    else:
        for xx in range(1, w - 1):
            if h.b[(xx, 0, d - 2)] == "grass_block" and (xx, 1, d - 2) not in h.b and rng.random() < 0.45:
                h.put(xx, 1, d - 2, rng.choice(halls.BLOOMS))
    # what a stall leaves hollow under its floor is earth: its gravel would fall into it
    for (xx, y, zz), s in list(h.b.items()):
        if y < 0 and sv.parted(s)[0] in jig.AIRS | {"air"}:
            h.b[(xx, y, zz)] = "dirt"
    h.houses = houses
    h.spots = [("person", w // 2, 1, 1)]
    return h, w, d


def buildings():
    """Every building of the growth: [(house, style, kind, w, d, the gate's middle)]."""
    out = []
    for style in STYLES:
        for who in ("mayor", "noble"):
            h, w, d = getattr(halls, f"{style}_{who}")()
            h.data, h.houses = {}, 1
            out.append((h, style, who, w, d))
    _, pieces, pools, processors = town.build()
    world = town.world_of(pieces, pools, processors)
    roots = world.template_of
    for style in STYLES:
        for i in range(ROWS):
            h, w, d = row(style, i, world, pools, roots)
            out.append((h, style, "row", w, d))
    return out


# ------------------------------------------------------------------------------------------------------------- written
# what the ground of an island is made of (a town grows on nothing else), and what grows on it and gives way to a house
NATURAL = ["#minecraft:dirt", "#minecraft:sand", "minecraft:gravel", "minecraft:clay", "minecraft:snow_block"]
GROWN = ["#minecraft:leaves", "#minecraft:logs", "#minecraft:flowers", "#minecraft:saplings", "minecraft:grass", "minecraft:tall_grass",
         "minecraft:fern", "minecraft:large_fern", "minecraft:dead_bush", "minecraft:vine", "minecraft:cactus", "minecraft:sugar_cane",
         "minecraft:bamboo", "minecraft:bamboo_sapling", "minecraft:melon", "minecraft:pumpkin", "minecraft:brown_mushroom",
         "minecraft:red_mushroom", "minecraft:brown_mushroom_block", "minecraft:red_mushroom_block", "minecraft:mushroom_stem",
         "minecraft:snow", "minecraft:sweet_berry_bush", "minecraft:azalea", "minecraft:flowering_azalea", "minecraft:moss_carpet",
         "minecraft:cocoa", "minecraft:bee_nest", "minecraft:hanging_roots", "minecraft:pink_petals"]
CHANGES = """The further houses of HexPiece's towns (data/hexhaki/structures/growth/*_row_*.nbt) are made by tools/village_growth.py from the
same pieces of kogtyv-Towny and Village (k-TAV) 1.4 by kogtyv, built with Mr_Divar (MIT License: k_tav_LICENSE.txt; the source's own
notes: k_tav_SOURCE.txt, k_tav_README.txt), laid out by their jigsaws, set side by side and closed. The mayors' manors and the nobles'
estates (*_mayor.nbt, *_noble.nbt) are HexPiece's own (tools/village_halls.py).
"""


# what may lie under the ground where a house's footing goes, and what a tree is
UNDER = ["#hexhaki:growth/natural", "#minecraft:base_stone_overworld", "#minecraft:terracotta", "#minecraft:coal_ores", "#minecraft:iron_ores",
         "#minecraft:copper_ores", "minecraft:sandstone", "minecraft:red_sandstone", "minecraft:calcite", "minecraft:dripstone_block"]
TREES = ["#minecraft:leaves", "#minecraft:logs"]


def structure(h, w, d):
    """A house as a structure file's root: its layers from its footing up, its corner at (0, 0, 0)."""
    low = min(y for _, y, _ in h.b)
    high = max(y for _, y, _ in h.b)
    x0, z0 = min(p[0] for p in h.b), min(p[2] for p in h.b)
    x1, z1 = max(p[0] for p in h.b), max(p[2] for p in h.b)
    if x0 < 0 or z0 < 0 or x1 >= w or z1 >= d:
        raise SystemExit(f"{h.name}: out of its plot: {(x0, z0, x1, z1)} in {(w, d)}")
    states, blocks = {}, []
    for (x, y, z), state in sorted(h.b.items(), key=lambda b: (b[0][1], b[0][2], b[0][0])):
        name, props = sv.parted(state)
        if name.endswith("_leaves") and not props:
            props = {"persistent": "true"}
        key = state_text(name, props)
        if key not in states:
            entry = {"Name": (STRING, name)}
            if props:
                entry["Properties"] = (COMPOUND, {k: (STRING, v) for k, v in sorted(props.items())})
            states[key] = (len(states), entry)
        b = {"pos": (LIST, (INT, [x, y - low, z])), "state": (INT, states[key][0])}
        if (x, y, z) in h.loot:
            kind_of = "minecraft:barrel" if name == "minecraft:barrel" else "minecraft:chest"
            b["nbt"] = (COMPOUND, {"id": (STRING, kind_of), "LootTable": (STRING, h.loot[(x, y, z)])})
        elif (x, y, z) in h.data:
            b["nbt"] = h.data[(x, y, z)]
        blocks.append(b)
    return (COMPOUND, {
        "DataVersion": (INT, town.DATA_VERSION),
        "size": (LIST, (INT, [w, high - low + 1, d])),
        "palette": (LIST, (COMPOUND, [e for _, e in states.values()])),
        "blocks": (LIST, (COMPOUND, blocks)),
        "entities": (LIST, (COMPOUND, []))}), -low, high


def main():
    made = buildings()
    wrong = 0
    out = os.path.join(DATA, "structures", "growth")
    town.clear(out)
    lines = ["# HexPiece: the buildings its towns grow by (tools/village_growth.py): name, town, kind, width, depth, layers under the ground,",
             "# layers over it, houses, the gate's middle, then its people's spots (who:x:y:z; y from the ground's top block)"]
    for h, style, who, w, d in made:
        gate = w // 2
        for f in faults(h, (gate, 1, 0)):
            print(f"{h.name}: {f}")
            wrong += 1
        root, under, over = structure(h, w, d)
        town.write_nbt(os.path.join(out, h.name + ".nbt"), root)
        lines.append(" ".join([h.name, style, who, str(w), str(d), str(under), str(over), str(h.houses), str(gate)]
                              + [f"{a}:{x}:{y}:{z}" for a, x, y, z in h.spots]))
    if wrong:
        raise SystemExit(f"{wrong} faults")
    os.makedirs(os.path.join(DATA, "growth"), exist_ok=True)
    with open(os.path.join(DATA, "growth", "buildings.txt"), "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")
    for name, values in (("natural", NATURAL), ("grown", GROWN), ("under", UNDER), ("trees", TREES)):
        town.write_json(os.path.join(DATA, "tags", "blocks", "growth", name + ".json"), {"replace": False, "values": values})
    with open(os.path.join(DATA, "licenses", "village3", "CHANGES_growth.txt"), "w", encoding="utf-8") as f:
        f.write(CHANGES)
    size = sum(os.path.getsize(os.path.join(out, f)) for f in os.listdir(out))
    print(f"Towns' growth: {len(made)} buildings, {sum(b[0].houses for b in made)} houses, {size // 1024} KB")
    if len(sys.argv) > 1:
        from PIL import Image
        tiles = [sv.seen({k: v for k, v in h.b.items() if k[1] >= 0 and v != "air"}, h.name, 6, 2) for h, _, _, _, _ in made]
        cw, ch = max(t.width for t in tiles), max(t.height for t in tiles)
        sheet = Image.new("RGB", (cw * 4, ch * ((len(tiles) + 3) // 4)), (150, 190, 225))
        for i, t in enumerate(tiles):
            sheet.paste(t, (i % 4 * cw, i // 4 * ch))
        sheet.save(sys.argv[1])


if __name__ == "__main__":
    main()
