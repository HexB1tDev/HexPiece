#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.5.0: a whole Village 2.0 laid out for judging (tools/village2_build.py's preview), its jigsaw pieces joined as the game's jigsaw
placement joins them, simplified: from a town centre, each open side connector (a jigsaw facing out) takes a piece of its pool (by
weight; its fallback's if none fits) turned so one of its connectors named as the side's target faces back into it, where its box
meets no piece already placed, up to the structure's depth (6) and 80 blocks from the start; the bottom connectors (people, decor)
show who stands there. The ground is flat (the game follows the island's ground: streets bend to it, houses stand rigid on it).
Writes village2-<seed>.png (from above at an angle) for a few seeds into the preview directory.
"""
import os
import random

import structure_view as sv

DIRS = {"north": (0, -1), "south": (0, 1), "east": (1, 0), "west": (-1, 0)}
CW = {"north": "east", "east": "south", "south": "west", "west": "north", "up": "up", "down": "down"}
OPP = {"north": "south", "south": "north", "east": "west", "west": "east", "up": "down", "down": "up"}
DEPTH = 6
REACH = 80


def piece_info(root):
    """(size, blocks [(x, y, z, name, nbt)], connectors [(x, y, z, front, name, target, pool)], people [(x, y, z)]) of a typed root."""
    r = root[1]
    size = r["size"][1][1]
    palette = r["palette"][1][1]
    names = [s["Name"][1] for s in palette]
    props = [{k: v[1] for k, v in s.get("Properties", (10, {}))[1].items()} for s in palette]
    blocks, conns = [], []
    for b in r["blocks"][1][1]:
        x, y, z = b["pos"][1][1]
        name = names[b["state"][1]]
        nbt = {k: v[1] for k, v in b["nbt"][1].items()} if "nbt" in b else None
        blocks.append((x, y, z, name, nbt))
        if name == "minecraft:jigsaw" and nbt:
            front = props[b["state"][1]].get("orientation", "north_up").split("_")[0]
            conns.append((x, y, z, front, nbt.get("name"), nbt.get("target"), nbt.get("pool")))
    people = [tuple(e["blockPos"][1][1]) for e in r["entities"][1][1]]
    return size, blocks, conns, people


def turned(x, z, w, d, turns):
    for _ in range(turns):
        x, z, w, d = d - 1 - z, x, d, w
    return x, z, w, d


def face(front, turns):
    for _ in range(turns):
        front = CW[front]
    return front


def pick(pool, rng):
    els = [e for e in pool["elements"] if "location" in e["element"]]
    out = []
    bag = [(e["weight"], e["element"]["location"]) for e in els]
    while bag:
        total = sum(w for w, _ in bag)
        r = rng.uniform(0, total)
        for i, (w, loc) in enumerate(bag):
            r -= w
            if r <= 0:
                out.append(loc)
                bag.pop(i)
                break
    return out


def layout(written, pools, seed):
    ns = "hexhaki:village2/"
    info = {ns + rel: piece_info(root) for rel, root in written.items()}
    rng = random.Random(seed)
    placed = []  # (location, turns, origin, box)
    boxes = []
    starts = pick(pools["town_centers"], rng)
    start = starts[0]
    queue = []

    def place(loc, turns, ox, oy, oz, depth):
        size, blocks, conns, people = info[loc]
        _, _, w, d = turned(0, 0, size[0], size[2], turns)
        box = (ox, oy, oz, ox + w - 1, oy + size[1] - 1, oz + d - 1)
        placed.append((loc, turns, (ox, oy, oz), box))
        boxes.append(box)
        for (x, y, z, front, name, target, pool) in conns:
            tx, tz, _, _ = turned(x, z, size[0], size[2], turns)
            queue.append((ox + tx, oy + y, oz + tz, face(front, turns), target, pool, depth + 1, len(placed) - 1))

    place(start, 0, 0, 0, 0, 0)
    sx, sz = 0, 0
    while queue:
        x, y, z, front, target, pool, depth, parent = queue.pop(0)
        if front in ("up", "down") or depth > DEPTH or not pool.startswith(ns):
            continue
        group = pool[len(ns):]
        if group not in pools:
            continue
        dx, dz = DIRS[front]
        done = False
        for candidates in (pick(pools[group], rng), pick(pools.get(pools[group]["fallback"][len(ns):], {"elements": []}), rng)):
            for loc in candidates:
                size, blocks, conns, people = info[loc]
                turns_list = [0, 1, 2, 3]
                rng.shuffle(turns_list)
                for turns in turns_list:
                    for (cx, cy, cz, cfront, cname, ctarget, cpool) in conns:
                        if cname != target or face(cfront, turns) != OPP[front]:
                            continue
                        tx, tz, w, d = turned(cx, cz, size[0], size[2], turns)
                        ox, oy, oz = x + dx - tx, y - cy, z + dz - tz
                        box = (ox, oy, oz, ox + w - 1, oy + size[1] - 1, oz + d - 1)
                        if any(abs((box[0] + box[3]) / 2 - sx) > REACH or abs((box[2] + box[5]) / 2 - sz) > REACH for _ in [0]):
                            continue
                        if any(not (box[3] < b[0] or box[0] > b[3] or box[5] < b[2] or box[2] > b[5]) for i, b in enumerate(boxes)
                               if i != parent):
                            continue
                        place(loc, turns, ox, oy, oz, depth)
                        done = True
                        break
                    if done:
                        break
                if done:
                    break
            if done:
                break
    return placed, info


def preview(written, pools, out_dir, seeds=(1, 2, 3)):
    os.makedirs(out_dir, exist_ok=True)
    for seed in seeds:
        placed, info = layout(written, pools, seed)
        blocks = []
        people = []
        counts = {}
        for loc, turns, (ox, oy, oz), box in placed:
            size, bl, conns, ppl = info[loc]
            group = loc.split("/")[1]
            counts[group] = counts.get(group, 0) + 1
            for (x, y, z, name, nbt) in bl:
                if name == "minecraft:jigsaw":
                    name = (nbt or {}).get("final_state", "minecraft:air").split("[")[0]
                tx, tz, _, _ = turned(x, z, size[0], size[2], turns)
                blocks.append((ox + tx, oy + y, oz + tz, name, None))
            for (x, y, z) in ppl:
                tx, tz, _, _ = turned(x, z, size[0], size[2], turns)
                colour = (200, 120, 30) if "tavern" in loc or "kitchen" in loc else (40, 80, 220)
                people.append((ox + tx, oy + y, oz + tz, colour))
            # who stands on the bottom connectors (people, the shipwright): a marker
            for (x, y, z, front, name, target, pool) in conns:
                if pool and (pool.endswith("/people") or pool.endswith("/shipwright")):
                    tx, tz, _, _ = turned(x, z, size[0], size[2], turns)
                    people.append((ox + tx, oy + y + 1, oz + tz, (240, 40, 40) if pool.endswith("/shipwright") else (40, 80, 220)))
        title = f"Village 2.0 seed {seed}: " + ", ".join(f"{k} {v}" for k, v in sorted(counts.items()))
        img = sv.render(blocks, title=title, s=4, people=people, marks=False)
        path = os.path.join(out_dir, f"village2-{seed}.png")
        img.save(path)
        print(path)
