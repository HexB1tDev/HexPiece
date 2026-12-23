#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.1.9 (the owner, of the brigs' and the flagships' middle floor: "I want decorations in the middle floor as well, the seats in the
middle floor are super pointless, should be decorations, a room and lots of upgradable storage"): their middle floor made over at
build time (the owner's files as they are; build.py's fleet_assets lays this over the merged model and the definition, as it lays the
mends, and tools/dockyard_assets.py takes the rooms in with the collection's own):

- the seat rows out: the brigs' lockers along their lower deck, the flagships' sea chests along their middle deck (their cubes, solids
  and seat points). The starters' thwarts and the collection's chairs, stools and benches stay to sit on.
- a room: the flagships' middle deck gets a wall across it before her stairs (the pack's own partition, its mahogany panels, oak rails
  and brass door posts, cloned and run out to her hull, up to her deck over it), its door on her middle line: before it her fore cabin,
  behind it her cargo deck. The brigs' lower deck between their galley's and their salon's walls is their cargo deck.
- lots of upgradable storage: two-high stacks of stores crates (tools/stores_crates.py: each climbs in place from 27 to 54 slots)
  along her sides, each crate's place pushed to her hull until it stands a hair off it.
- decorations: between the stacks a lamp or plant place and a wall place over it (on her hull where it stands upright, on her walls),
  rugs on her floor, shelves and a table in the fore cabin; and what she comes with ("comes_with": stores crates, lamps, a chart, a
  life ring, a rug, a table and bookcases), so the floor is furnished as she leaves the yard.
"""
import hashlib
import json
import math
import re
from pathlib import Path

import numpy as np

import ship_fixes as sf
import stores_crates

MIDDLE = {"pirate_brig": "brig", "marine_patrol_brig": "brig", "vermilion_wyrm": "flagship", "g8_breakwater": "flagship"}
CABIN_Z = -6.3  # the flagships' new wall across her middle deck (its middle; her stairs' foot is at -4)
DOOR = 0.82  # half her doors' width, between their posts (the pack's partitions')
OVER = 0.05  # how far a new wall's board runs into her hull (blocks)
GAP = 0.03  # how far a crate's place stands off her hull, her walls and its neighbours (blocks)
WALL_Y = 1.158  # a wall place's height over its floor (the collection's own)
SMALL = [[-0.5, 0.0, -0.5], [0.5, 0.0, 0.5]]  # room enough for a lamp's or a plant's place (and its side table)
SEAT_BONE = re.compile(r"seats|seat_\d+")
SEAT_SOLID = re.compile(r"(seats|seat_\d+)/")


# ------------------------------------------------------------------------------------------------------------ the seat rows out

def unseated(ship, geo_bytes):
    """Her model with her seat rows' cubes taken out (their bones kept, empty: her clips may name them)."""
    if ship not in MIDDLE:
        return geo_bytes
    data = json.loads(geo_bytes)
    gone = 0
    for b in data["minecraft:geometry"][0]["bones"]:
        if SEAT_BONE.fullmatch(b["name"]) and b.get("cubes"):
            gone += len(b["cubes"])
            b["cubes"] = []
    if not gone:
        raise RuntimeError(f"{ship}: no seat rows found on her middle floor")
    return json.dumps(data, separators=(",", ":")).encode()


def unseat_definition(ship, definition):
    """Her definition without her seat rows' points and solids."""
    if ship not in MIDDLE:
        return
    definition["points"] = {k: v for k, v in definition["points"].items() if v.get("kind") != "seat"}
    definition["solids"] = [s for s in definition["solids"] if not SEAT_SOLID.match(s["id"])]


# ------------------------------------------------------------------------------------------------------------ fittings through her

# (blocks) a point of a cut part this near her skin along it is going into her (unpierced)
GRAZE = 0.1


def enclosed(hull, p):
    """Whether point {@code p} is in her air within her (her sides either way, a deck over it, a floor under it, her bow or her stern:
    a look along her length can run out through her open doors), or inside one of her parts (her skin): (inside, in her skin)."""
    skin = False
    hit = []
    for way, far in (((-1, 0, 0), 8.0), ((1, 0, 0), 8.0), ((0, 1, 0), 6.0), ((0, -1, 0), 6.0), ((0, 0, -1), 60.0), ((0, 0, 1), 60.0)):
        t, _ = sf.ray(hull, p, np.array(way, float), far=far)
        if t == 0.0:
            skin = True
        hit.append(math.isfinite(t))
    return all(hit[:4]) and (hit[4] or hit[5]) and not skin, skin


def unpierced(ship, geo_bytes):
    """5.1.9: her fittings' long parts that run through her hull into her (the Breakwater's default figurehead: two struts from her
    cutwater up through her fore cabin, across it from her floor to her deck, and out through her forecastle's planks) cut where they
    go into her: each kept from its outside end to a little into her skin, so what is seen of it outside is as it was and nothing of it
    stands in her rooms or on her decks. Her own parts are never cut."""
    data = json.loads(geo_bytes)
    geo = data["minecraft:geometry"][0]
    cubes = sf.cubes_of(geo)
    hull = [c for c in cubes if sf.shown(c.bone) and not c.bone.startswith(("option__", "outfit__")) and not c.animated]
    cut = 0
    for c in cubes:
        if not c.bone.startswith(("option__", "outfit__")):
            continue
        k = int(np.argmax(c.half))
        if c.half[k] < 3.0 * max(c.half[j] for j in range(3) if j != k) or c.half[k] < 0.75:
            continue  # (a long part only: a strut, a spar, a rail)
        a = c.axes[k]
        lo = c.centre - a * c.half[k]
        n = 40
        marks = []
        for i in range(n + 1):
            inside, skin = enclosed(hull, lo + a * (2.0 * c.half[k]) * i / n)
            marks.append("in" if inside else "skin" if skin else "out")
        if "in" not in marks:
            continue
        # kept from its outside end to the furthest sample, before its middle goes into her air, where its middle line and its four
        # edges are all in her skin: its cut face buried in her (a cut nearer her air leaves its edges' corners showing within her, a
        # cut nearer outside shortens what is seen of it outside). Its outside end: one out of her, tried first (from its low end
        # first); 5.2.3: else one only grazing her skin (a hull shell's deeper bow at the Breakwater's cutwater) where the other end
        # gives no buried place
        others = [j for j in range(3) if j != k]
        lines = [np.zeros(3)] + [c.axes[others[0]] * c.half[others[0]] * u + c.axes[others[1]] * c.half[others[1]] * v
                                 for u in (-0.98, 0.98) for v in (-0.98, 0.98)]
        ends = [o for o in (list(range(n + 1)), list(range(n, -1, -1))) if marks[o[0]] != "in"]
        ends.sort(key=lambda o: marks[o[0]] != "out")
        if not ends:
            raise RuntimeError(f"{ship}: {c.bone}#{c.index} stands within her with no end outside her")
        why = None
        for order in ends:
            first_in = next(i for i in order if marks[i] == "in")
            first_skin = next((i for i in order if marks[i] == "skin"), None)
            if first_skin is None or order.index(first_skin) > order.index(first_in):
                why = why or "goes into her without passing her skin"
                continue
            buried = [at for at in range(order.index(first_skin), order.index(first_in))
                      if all(enclosed(hull, lo + a * (2.0 * c.half[k]) * order[at] / n + off)[1] for off in lines)]
            if buried:
                break
            why = "has no place where its cut would be buried in her skin"
        else:
            raise RuntimeError(f"{ship}: {c.bone}#{c.index} {why}")
        keep_at = order[buried[-1]]
        frac = (keep_at / n) if order[0] == 0 else (1.0 - keep_at / n)
        outside_end = lo if order[0] == 0 else lo + a * 2.0 * c.half[k]
        cube = c.cube
        size_k = cube["size"][k]
        o0 = list(cube["origin"])
        for keep_low in (True, False):
            cube["size"][k] = round(size_k * frac, 4)
            cube["origin"] = list(o0)
            if not keep_low:
                cube["origin"][k] = round(o0[k] + size_k * (1.0 - frac), 4)
            c.update()
            ends = [c.centre - c.axes[k] * c.half[k], c.centre + c.axes[k] * c.half[k]]
            if min(np.linalg.norm(e - outside_end) for e in ends) < 1e-3:
                break
        else:
            raise RuntimeError(f"{ship}: {c.bone}#{c.index} could not be cut from its outside end")
        # (5.2.3: a point of it a hair before it goes into her skin may read as within her where her parts close round it, the deep-V
        # Breakwater's armour plates either side of her stem: within GRAZE of her skin along it, it is going into her, not in her air)
        along = [c.centre - c.axes[k] * c.half[k] + c.axes[k] * (2.0 * c.half[k]) * i / n for i in range(n + 1)]
        seen = [enclosed(hull, q) for q in along]
        step = 2.0 * c.half[k] / n
        skins = [i for i, (_, s) in enumerate(seen) if s]
        done = not any(inside and not any(abs(i - j) * step <= GRAZE for j in skins) for i, (inside, _) in enumerate(seen))
        if not done:
            raise RuntimeError(f"{ship}: {c.bone}#{c.index} still stands within her however it is cut")
        # its faces' texture along the cut length shortened with it
        faces = {0: (("north", 0), ("south", 0), ("up", 0), ("down", 0)), 1: (("north", 1), ("south", 1), ("east", 1), ("west", 1)),
                 2: (("east", 0), ("west", 0), ("up", 1), ("down", 1))}[k]
        for name, axis in faces:
            f = cube.get("uv", {}).get(name)
            if f and "uv_size" in f:
                v = f["uv_size"][axis]
                f["uv_size"][axis] = round(math.copysign(max(1.0, abs(v) * frac), v), 4)
        cut += 1
    if not cut:
        return geo_bytes
    return json.dumps(data, separators=(",", ":")).encode()


# ------------------------------------------------------------------------------------------------------------ the fore cabin's wall

def shown_cubes(geo):
    return [c for c in sf.cubes_of(geo) if sf.shown(c.bone) and not c.animated]


def hull_at(cubes, z, y, side, start=2.3):
    """Her inner side at (z, y): how far out from her middle line her first part is, looking out to {@code side} from {@code start}."""
    t, c = sf.ray(cubes, np.array([side * start, y, z]), np.array([float(side), 0.0, 0.0]), far=9.0)
    return start + t, c


def ceiling_at(cubes, x, y, z):
    t, _ = sf.ray(cubes, np.array([x, y, z]), np.array([0.0, 1.0, 0.0]), far=6.0)
    return y + t


def partitioned(ship, geo_bytes, solids):
    """5.1.9: the flagships' fore cabin wall at {@link CABIN_Z} across her middle deck, cloned from her own partition (the pack's: its
    panel, its three rails, its door's lintel and posts), run out to her hull on each side and up into her deck over it (no slit under
    her beams), its door on her middle line; its solids added to {@code solids}."""
    if MIDDLE.get(ship) != "flagship":
        return geo_bytes
    data = json.loads(geo_bytes)
    geo = data["minecraft:geometry"][0]
    bones = {b["name"]: b for b in geo["bones"]}
    rp = bones["room_partitions"]
    # her middle deck's own partition (the reading salon's): its cubes over her middle deck's floor
    floor = None
    template = []
    for c in rp["cubes"]:
        y0 = c["origin"][1] / 16.0
        if 2.0 < y0 < 2.6:
            floor = y0 if floor is None else min(floor, y0)
    for c in rp["cubes"]:
        y0, y1 = c["origin"][1] / 16.0, (c["origin"][1] + c["size"][1]) / 16.0
        if y0 >= floor - 0.01 and y1 <= floor + 3.2:
            template.append(c)
    if len(template) < 9:
        raise RuntimeError(f"{ship}: her middle deck's partition not found ({len(template)} cubes)")
    zs = [(c["origin"][2] + c["size"][2] / 2.0) / 16.0 for c in template]
    shift = CABIN_Z - sum(zs) / len(zs)
    cubes = shown_cubes(geo)
    ceiling = min(ceiling_at(cubes, x, floor + 0.5, CABIN_Z) for x in (-3.0, -1.0, 1.0, 3.0))
    walls = {}
    for side in (-1, 1):
        inner = min(hull_at(cubes, CABIN_Z + dz, floor + h, side)[0] for dz in (-0.12, 0.0, 0.12) for h in (0.1, 1.0, 2.0, 2.9))
        # how thick her hull is there: her outer face, looked at from outside
        t, _ = sf.ray(cubes, np.array([side * 12.0, floor + 1.5, CABIN_Z]), np.array([-float(side), 0.0, 0.0]), far=12.0)
        outer = 12.0 - t
        if outer - inner < OVER + 0.04:
            raise RuntimeError(f"{ship}: her hull at the fore cabin's wall is too thin to set its boards in ({outer - inner:.3f})")
        walls[side] = inner
    made = []
    for c in template:
        o, s = c["origin"], c["size"]
        x0, x1 = sorted((-(o[0] + s[0]) / 16.0, -o[0] / 16.0))
        y0, y1 = o[1] / 16.0, (o[1] + s[1]) / 16.0
        z0 = o[2] / 16.0 + shift
        z1 = z0 + s[2] / 16.0
        side = -1 if x1 <= 0.0 else 1 if x0 >= 0.0 else 0
        if side and abs(x1 - x0) > 1.0:
            # a panel or a rail: from its door post out to her hull
            near = min(abs(x0), abs(x1))
            far = walls[side] + OVER
            x0, x1 = sorted((side * near, side * far))
        if y1 > ceiling - 0.2 and (abs(x1 - x0) > 1.0 or side == 0):
            y1 = ceiling + 0.01  # up into her deck: no slit under it
        made.append((c, x0, x1, y0, y1, z0, z1))
    for c, x0, x1, y0, y1, z0, z1 in made:
        # a long board in as many pieces as its swatch takes (64 texels a piece at the template's own density)
        north = c["uv"]["north"]
        density = abs(north["uv_size"][0]) / max(1e-6, c["size"][0])
        width_px = (x1 - x0) * 16.0
        pieces = max(1, int(math.ceil(width_px * density / 64.0 - 1e-9)))
        for k in range(pieces):
            a = x0 + (x1 - x0) * k / pieces
            b = x0 + (x1 - x0) * (k + 1) / pieces
            size = [(b - a) * 16.0, (y1 - y0) * 16.0, (z1 - z0) * 16.0]
            uv = {}
            for name, f in c["uv"].items():
                u, v = f["uv"]
                du, dv = f["uv_size"]
                if name in ("north", "south"):
                    nu, nv = size[0], size[1]
                elif name in ("east", "west"):
                    nu, nv = size[2], size[1]
                else:
                    nu, nv = size[0], size[2]
                ou = abs(du) / max(1e-6, {"north": c["size"][0], "south": c["size"][0], "east": c["size"][2], "west": c["size"][2],
                                          "up": c["size"][0], "down": c["size"][0]}[name])
                ov = abs(dv) / max(1e-6, {"north": c["size"][1], "south": c["size"][1], "east": c["size"][1], "west": c["size"][1],
                                          "up": c["size"][2], "down": c["size"][2]}[name])
                su = max(1.0, min(64.0, round(nu * ou)))
                sv = max(1.0, min(64.0, round(nv * ov)))
                cu, cv = (u if du >= 0 else u + du), (v if dv >= 0 else v + dv)  # its swatch corner
                if du >= 0:
                    uv[name] = {"uv": [cu, cv if dv >= 0 else cv + sv], "uv_size": [su, sv if dv >= 0 else -sv]}
                else:
                    uv[name] = {"uv": [cu + su, cv + sv if dv < 0 else cv], "uv_size": [-su, -sv if dv < 0 else sv]}
            rp["cubes"].append({"origin": [round(-b * 16.0, 4), round(y0 * 16.0, 4), round(z0 * 16.0, 4)],
                                "size": [round(v, 4) for v in size], "uv": uv})
    # its solids: each side's panel, the lintel over its door
    for side in (-1, 1):
        panel = [m for m in made if m[1] * side >= 0 and m[2] * side >= 0 and abs(m[2] - m[1]) > 1.0 and m[4] - m[3] > 2.0]
        x0 = min(min(m[1], m[2]) for m in panel)
        x1 = max(max(m[1], m[2]) for m in panel)
        y0 = min(m[3] for m in panel)
        y1 = max(m[4] for m in panel)
        z0 = min(m[5] for m in panel)
        z1 = max(m[6] for m in panel)
        solids.append({"id": f"partitions/fore cabin panel_{'port' if side < 0 else 'starboard'}",
                       "center": [round((x0 + x1) / 2, 5), round((y0 + y1) / 2, 5), round((z0 + z1) / 2, 5)],
                       "half": [round((x1 - x0) / 2, 5), round((y1 - y0) / 2, 5), round((z1 - z0) / 2, 5)], "rotation_xyz": [0.0, 0.0, 0.0]})
    lintel = [m for m in made if m[1] < 0 < m[2] and m[4] - m[3] < 1.0]
    if lintel:
        m = max(lintel, key=lambda e: e[4] - e[3])
        solids.append({"id": "partitions/fore cabin door lintel",
                       "center": [round((m[1] + m[2]) / 2, 5), round((m[3] + m[4]) / 2, 5), round((m[5] + m[6]) / 2, 5)],
                       "half": [round((m[2] - m[1]) / 2, 5), round((m[4] - m[3]) / 2, 5), round((m[6] - m[5]) / 2, 5)], "rotation_xyz": [0.0, 0.0, 0.0]})
    return json.dumps(data, separators=(",", ":")).encode()


# ------------------------------------------------------------------------------------------------------------ her places

class Box:
    """A piece's box in her frame (blocks): its middle, its turn (the rooms' yaw, degrees) and its half extents (x, y, z of its own),
    as ship_fixes.sat takes a cube."""

    def __init__(self, cx, y0, y1, cz, yaw, ha, hb):
        a = math.radians(yaw)
        self.axes = np.array([[math.cos(a), 0.0, -math.sin(a)], [0.0, 1.0, 0.0], [math.sin(a), 0.0, math.cos(a)]])
        self.half = np.array([ha, (y1 - y0) / 2.0, hb])
        self.centre = np.array([cx, (y0 + y1) / 2.0, cz])
        self.lo = self.centre - np.abs(self.axes.T) @ self.half
        self.hi = self.centre + np.abs(self.axes.T) @ self.half


def to_ship(x, z, yaw, mx, mz):
    """fleet/Dockyard.toShip: a point of a piece's own (mx, mz) at a place (x, z, yaw)."""
    a = math.radians(yaw)
    c, s = math.cos(a), math.sin(a)
    return x + mx * c + mz * s, z - mx * s + mz * c


def piece_box(x, y, z, yaw, bounds, lift=0.03):
    lo, hi = bounds
    cx, cz = to_ship(x, z, yaw, (lo[0] + hi[0]) / 2.0, (lo[2] + hi[2]) / 2.0)
    return Box(cx, y + lo[1] + lift, y + hi[1], cz, yaw, (hi[0] - lo[0]) / 2.0, (hi[2] - lo[2]) / 2.0)


class Prism:
    """One of her definition's solids as fleet/Prism holds an upright one (its turn about y only; any other: its box)."""

    def __init__(self, s):
        c, h, r = s["center"], s["half"], s.get("rotation_xyz", [0, 0, 0])
        self.id = s["id"]
        if abs(r[0]) < 1e-6 and abs(r[2]) < 1e-6:
            a = math.radians(r[1])
            self.ux, self.uz, self.a, self.b = math.cos(a), -math.sin(a), h[0], h[2]
            self.cx, self.cz, self.y0, self.y1 = c[0], c[2], c[1] - h[1], c[1] + h[1]
        else:
            # (a tilted solid: its box, as fleet/Prism.of makes it)
            m = rot(r)
            pts = np.array([[sx * h[0], sy * h[1], sz * h[2]] for sx in (-1, 1) for sy in (-1, 1) for sz in (-1, 1)]) @ m.T + np.array(c)
            lo, hi = pts.min(axis=0), pts.max(axis=0)
            self.ux, self.uz, self.a, self.b = 1.0, 0.0, (hi[0] - lo[0]) / 2, (hi[2] - lo[2]) / 2
            self.cx, self.cz, self.y0, self.y1 = (lo[0] + hi[0]) / 2, (lo[2] + hi[2]) / 2, lo[1], hi[1]

    def has(self, x, y, z):
        dx, dz = x - self.cx, z - self.cz
        return self.y0 <= y <= self.y1 and abs(dx * self.ux + dz * self.uz) <= self.a and abs(-dx * self.uz + dz * self.ux) <= self.b


def rot(r):
    ax, ay, az = (math.radians(v) for v in r)
    rx = np.array([[1, 0, 0], [0, math.cos(ax), -math.sin(ax)], [0, math.sin(ax), math.cos(ax)]])
    ry = np.array([[math.cos(ay), 0, math.sin(ay)], [0, 1, 0], [-math.sin(ay), 0, math.cos(ay)]])
    rz = np.array([[math.cos(az), -math.sin(az), 0], [math.sin(az), math.cos(az), 0], [0, 0, 1]])
    return rz @ ry @ rx


class Deck:
    """Her middle floor as her places are laid on it: her model's shown parts and her solids."""

    def __init__(self, geo, solids, floor):
        self.floor = floor
        self.cubes = [c for c in shown_cubes(geo) if c.hi[1] > floor + 0.02 and c.lo[1] < floor + 3.4]
        self.solids = [Prism(s) for s in solids]
        self.taken = []  # the boxes of the places laid so far
        # the same two, as columns: what a box may meet is found among them all at once
        self.lows = np.array([c.lo for c in self.cubes]).reshape(-1, 3)
        self.highs = np.array([c.hi for c in self.cubes]).reshape(-1, 3)
        self.upright = np.array([(q.cx, q.cz, q.y0, q.y1, q.ux, q.uz, q.a, q.b) for q in self.solids]).reshape(-1, 8).T

    def clashes(self, box, tol=GAP):
        """What the box meets: one of her parts, one of her solids (the game's test: points set in from its faces) or a place laid."""
        for i in np.flatnonzero(((self.highs >= box.lo - tol) & (self.lows <= box.hi + tol)).all(axis=1)):
            if sf.sat(self.cubes[i], box, tol):
                return self.cubes[i].name
        inset = 0.06
        cx, cz, y0, y1, ux, uz, a, b = self.upright
        for u in (-box.half[0] + inset, 0.0, box.half[0] - inset):
            for v in (-box.half[2] + inset, 0.0, box.half[2] - inset):
                for h in (-box.half[1] + inset, 0.0, box.half[1] - inset):
                    p = box.centre + box.axes[0] * u + box.axes[2] * v + np.array([0.0, h, 0.0])
                    dx, dz = p[0] - cx, p[2] - cz  # Prism.has, of every solid of hers at once
                    met = np.flatnonzero((y0 <= p[1]) & (p[1] <= y1) & (np.abs(dx * ux + dz * uz) <= a) & (np.abs(-dx * uz + dz * ux) <= b))
                    if met.size:
                        return self.solids[met[0]].id
        for other in self.taken:
            if sf.sat(other, box, tol * 0.5):
                return "a place laid before"
        return None

    def against(self, side, z, yaw, bounds, high, start=None):
        """The place (x) nearest her side {@code side} at {@code z} where a piece of {@code bounds} turned {@code yaw}, {@code high}
        blocks of it standing (a stack), clears everything: pushed out from her middle until it would meet her side, then back off it."""
        x = side * (start if start is not None else 2.0)  # (clear of her stairs, 1.34 either side of her middle line)
        step = 0.01
        best = None
        while abs(x) < 9.0:
            box = piece_box(x, self.floor, z, yaw, [bounds[0], [bounds[1][0], high, bounds[1][2]]])
            why = self.clashes(box)
            if why is None:
                best = x
            elif best is None:
                # (where it starts it must be clear: pushed on from a clash it would pass through her side and stand outside her)
                raise RuntimeError(f"a piece at z {z:.2f} on her {'port' if side < 0 else 'starboard'} side meets {why} where it starts")
            else:
                break
            x += side * step
        if best is None:
            raise RuntimeError(f"no room for a piece at z {z:.2f} on her {'port' if side < 0 else 'starboard'} side")
        return round(best, 3)


def envelope(x, y, z, yaw, compat, catalogue, hung=False):
    """A place's envelope (as the collection writes its own): every piece it takes, turned and set there, grown a little."""
    lo = [1e9, 1e9, 1e9]
    hi = [-1e9, -1e9, -1e9]
    grow = 0.0 if hung else 0.015
    for pid in compat:
        b = catalogue[pid]["bounds"]
        for mx in (b[0][0], b[1][0]):
            for mz in (b[0][2], b[1][2]):
                px, pz = to_ship(x, z, yaw, mx, mz)
                lo[0], hi[0] = min(lo[0], px - grow), max(hi[0], px + grow)
                lo[2], hi[2] = min(lo[2], pz - grow), max(hi[2], pz + grow)
        hi[1] = max(hi[1], y + b[1][1] + (0.0 if hung else 0.02))
    lo[1] = y if hung else y + 0.012
    return [[round(v, 4) for v in lo], [round(v, 4) for v in hi]]


def kinds(cabin_rooms):
    """The collection's own lists of what each kind of place takes, from her rooms: lamps and plants (a floor's small place), what a
    side table holds (its top), a wall's pieces, rugs, tables, shelves, chairs; and a side table's height."""
    out = {}
    for room in cabin_rooms["rooms"]:
        for s in room["slots"]:
            name = s["socket"]
            kind = ("wall" if name.endswith("_wall") else "top" if name.endswith("_top") else "textile" if "floor_textile" in name
                    else next((k for k in ("small", "table", "shelf", "chair", "chest") if f"_{k}_" in name), None))
            if kind and kind not in out:
                out[kind] = list(s["compatible"])
                if kind == "top":
                    out["top_lift"] = round(s["position_blocks"][1] - room["floor_y"], 4)
                    out["top_on"] = s["requires"]["item"]
    for k in ("small", "top", "wall", "textile", "table", "shelf"):
        if k not in out:
            raise RuntimeError(f"her rooms have no {k} place to copy")
    return out


class Rooms:
    """The places of her middle floor's rooms as they are laid, and what she comes with."""

    def __init__(self, ship, deck, catalogue, kinds_):
        self.ship = ship
        self.deck = deck
        self.cat = catalogue
        self.k = kinds_
        self.rooms = {}
        self.comes = {}
        self.order = []
        self.crate = catalogue[stores_crates.FAMILY]["bounds"]
        self.crate_h = self.crate[1][1]
        self.crates = [cid for cid, _, _ in stores_crates.LINE]

    def room(self, name):
        if name not in self.rooms:
            self.rooms[name] = {"room": name, "floor_y": self.deck.floor, "slots": []}
            self.order.append(name)
        return self.rooms[name]

    def slot(self, room, socket, x, y, z, yaw, compat, hung=False, requires=None, comes=None):
        if not all(math.isfinite(v) for v in (x, y, z, yaw)):
            raise RuntimeError(f"{self.ship}: the place {socket} is nowhere ({x}, {y}, {z}, {yaw})")
        s = {"socket": socket, "position_blocks": [round(x, 4), round(y, 4), round(z, 4)], "yaw_degrees": round(yaw, 3),
             "compatible": compat, "default_item": None, "envelope": envelope(x, y, z, yaw, compat, self.cat, hung)}
        if requires:
            s["requires"] = requires
        self.room(room)["slots"].append(s)
        if comes:
            self.comes[socket] = comes
        return s

    def stack(self, room, n, side, z, yaw=None, comes=1, x=None):
        """Two stores crates' places, one on the other, against her side (or at {@code x}, turned {@code yaw}); the lower one comes
        with a stores crate (5.1.9: "lots of upgradable storage", seen as she leaves the yard), the upper one free."""
        yaw = (-90.0 if side < 0 else 90.0) if yaw is None else yaw
        if x is None:
            x = self.deck.against(side, z, yaw, self.crate, 2 * self.crate_h + 0.02)
        box = piece_box(x, self.deck.floor, z, yaw, [self.crate[0], [self.crate[1][0], 2 * self.crate_h, self.crate[1][2]]])
        why = self.deck.clashes(box)
        if why:
            raise RuntimeError(f"{self.ship}: a stack of crates at {room} {n} meets {why}")
        self.deck.taken.append(box)
        base = f"{room}_stores_{n}"
        self.slot(room, base, x, self.deck.floor, z, yaw, self.crates, comes=stores_crates.FAMILY if comes >= 1 else None)
        self.slot(room, base + "_top", x, self.deck.floor + self.crate_h, z, yaw, self.crates,
                  requires={"socket": base, "item": stores_crates.FAMILY}, comes=stores_crates.FAMILY if comes >= 2 else None)
        return x

    def small(self, room, n, x, z, yaw, comes=None, top=True):
        """A lamp's or a plant's place on her floor (and a side table's top over it)."""
        compat = self.k["small"]
        reach = max(max(abs(self.cat[p]["bounds"][0][0]), abs(self.cat[p]["bounds"][1][0]), abs(self.cat[p]["bounds"][0][2]),
                        abs(self.cat[p]["bounds"][1][2])) for p in compat)
        box = Box(x, self.deck.floor + 0.03, self.deck.floor + 1.0, z, yaw, reach, reach)
        why = self.deck.clashes(box)
        if why:
            raise RuntimeError(f"{self.ship}: the small place {room} {n} meets {why}")
        self.deck.taken.append(box)
        base = f"{room}_small_{n}"
        self.slot(room, base, x, self.deck.floor, z, yaw, compat, comes=comes)
        if top:
            self.slot(room, base + "_top", x, self.deck.floor + self.k["top_lift"], z, yaw, self.k["top"],
                      requires={"socket": base, "item": self.k["top_on"]})

    def wall(self, room, n, side, z, comes=None):
        """A wall's place on her side {@code side} at {@code z}, {@link WALL_Y} over her floor, facing in (her side upright there: a
        frame hung on a sloping side would stand off it): its wall measured on her model by tools/dockyard_assets.py (wall_backs)."""
        y = self.deck.floor + WALL_Y
        inner, _ = hull_at(self.deck.cubes, z, y + 0.5, side)
        low, _ = hull_at(self.deck.cubes, z, y + 0.1, side)
        high, _ = hull_at(self.deck.cubes, z, y + 1.0, side)
        if max(inner, low, high) - min(inner, low, high) > 0.03:
            raise RuntimeError(f"{self.ship}: her side at {room} {n} is not upright ({low:.2f} .. {high:.2f})")
        return self.wall_at(room, n, side * (inner - 0.2), z, -90.0 if side < 0 else 90.0, comes=comes)

    def wall_at(self, room, n, x, z, yaw, y=None, comes=None):
        """A wall's place at (x, z) turned {@code yaw} (its back toward its wall), {@code y} high ({@link WALL_Y} over her floor)."""
        y = self.deck.floor + WALL_Y if y is None else y
        return self.slot(room, f"{room}_{n}_wall", x, y, z, yaw, self.k["wall"], hung=True, comes=comes)

    def widest(self, kind):
        """The bounds of the widest piece (in plan) a place of {@code kind} takes."""
        compat = self.k[kind]
        widest = max(compat, key=lambda p: (self.cat[p]["bounds"][1][0] - self.cat[p]["bounds"][0][0]) *
                     (self.cat[p]["bounds"][1][2] - self.cat[p]["bounds"][0][2]))
        return self.cat[widest]["bounds"]

    def piece(self, room, kind, n, x, z, yaw, comes=None):
        """A table's, a shelf's or a chair's place (its piece the widest it takes), clear of everything."""
        compat = self.k[kind]
        b = self.widest(kind)
        tall = max(self.cat[p]["bounds"][1][1] for p in compat)
        box = piece_box(x, self.deck.floor, z, yaw, [b[0], [b[1][0], tall, b[1][2]]])
        why = self.deck.clashes(box)
        if why:
            raise RuntimeError(f"{self.ship}: the {kind} place {room} {n} meets {why}")
        self.deck.taken.append(box)
        self.slot(room, f"{room}_{kind}_{n}", x, self.deck.floor, z, yaw, compat, comes=comes)

    def rug(self, room, n, x, z, yaw=0.0, comes=None):
        self.slot(room, f"{room}_floor_textile_{n}", x, self.deck.floor + 0.008, z, yaw, self.k["textile"], comes=comes)


def visual_face(deck, x0, x1, z, d, floor):
    """The nearest of her parts seen looking along z (d: -1 to her bow, 1 to her stern) from {@code z}, across x0..x1 and a body's height."""
    near = math.inf
    for x in np.linspace(x0, x1, 8):
        for h in (0.05, 0.2, 0.5, 1.0, 1.5, 1.85):
            t, _ = sf.ray(deck.cubes, np.array([x, floor + h, z]), np.array([0.0, 0.0, float(d)]), far=12.0)
            near = min(near, t)
    if not math.isfinite(near):
        raise RuntimeError("no wall seen along her length")
    return z + d * near


def partition_faces(solids, floor):
    """Her partitions over her floor (her rooms' walls, her magazine's): each wall's face toward her middle (z), fore and aft of it."""
    fore, aft = -99.0, 99.0
    for s in solids:
        # (the marine brig's fore wall is her magazine's: her stores' partition)
        wall = s["id"].startswith("partitions/") or s["id"].startswith("stores/") and "partition" in s["id"]
        if not wall or "lintel" in s["id"]:
            continue
        c, h = s["center"], s["half"]
        if c[1] - h[1] > floor + 0.3 or c[1] + h[1] < floor + 1.5:
            continue
        if c[2] < 0:
            fore = max(fore, c[2] + h[2])
        else:
            aft = min(aft, c[2] - h[2])
    return fore, aft


def wall_angle(deck, side, z0, z1, y):
    """Her side's turn in plan between z0 and z1 (degrees: the yaw a piece set against it, facing in, takes)."""
    x0, _ = hull_at(deck.cubes, z0, y, side)
    x1, _ = hull_at(deck.cubes, z1, y, side)
    # along her side from z0 to z1: (side*(x1-x0), z1-z0); facing in: perpendicular to it toward her middle line
    dx, dz = side * (x1 - x0), z1 - z0
    n = math.hypot(dx, dz)
    fx, fz = -dz / n * side, dx / n * side  # (the inward normal, its x toward her middle)
    if fx * side > 0:
        fx, fz = -fx, -fz
    # fleet/Dockyard.toShip: a piece's front is (-sin yaw, -cos yaw)
    return math.degrees(math.atan2(-fx, -fz))


def layout(ship, geo_bytes, definition, catalogue, cabin_rooms):
    """Her middle floor's rooms and what she comes with, as {@code measured} makes them, kept in build/deck-grid-cache by a hash of all
    they are made from (her model, her solids, the furniture, the tools): a rebuild need not try every place on her again."""
    if MIDDLE.get(ship) is None:
        return [], {}
    here = Path(__file__).resolve().parent
    h = hashlib.sha256()
    for part in (*((here / n).read_bytes() for n in ("middle_deck.py", "ship_fixes.py", "stores_crates.py")), ship.encode(), geo_bytes,
                 json.dumps([definition, catalogue, cabin_rooms], sort_keys=True).encode()):
        h.update(hashlib.sha256(part).digest())
    kept = here.parent / "build" / "deck-grid-cache" / f"rooms-{ship}-{h.hexdigest()[:24]}.json"
    if not kept.exists():
        made = json.dumps(measured(ship, geo_bytes, definition, catalogue, cabin_rooms))
        kept.parent.mkdir(parents=True, exist_ok=True)
        for old in kept.parent.glob(f"rooms-{ship}-*.json"):
            old.unlink()
        part = kept.with_suffix(".part")
        part.write_text(made, encoding="utf-8")
        part.replace(kept)
    rooms, comes = json.loads(kept.read_text(encoding="utf-8"))
    return rooms, comes


def measured(ship, geo_bytes, definition, catalogue, cabin_rooms):
    """Her middle floor's rooms ({room, floor_y, z_limits, slots}) and what she comes with ({socket: piece})."""
    kind = MIDDLE.get(ship)
    if kind is None:
        return [], {}
    geo = json.loads(geo_bytes)["minecraft:geometry"][0]
    if kind == "brig":
        floor = -0.8
    else:
        floor = 2.28
    deck = Deck(geo, definition["solids"], floor)
    r = Rooms(ship, deck, catalogue, kinds(cabin_rooms))
    if kind == "brig":
        fore, aft = partition_faces(definition["solids"], floor)
        # (her walls' rails stand a little proud of their solids: her first stack measured off what is seen)
        seen_fore = visual_face(deck, -2.4, -1.0, (fore + aft) / 2.0, -1, floor)
        room = "cargo_deck"
        # her port side: three stacks, a lamp and a picture, three stacks, a plant and a picture; her starboard side: two stacks
        # before her stairs' foot, pictures on her side beside her stairs, a lamp behind them
        z = max(fore, seen_fore) + 2 * GAP + 0.54
        ports = [z, z + 1.1, z + 2.2]
        gap1 = ports[-1] + 1.15
        ports2 = [gap1 + 1.15, gap1 + 2.25, gap1 + 3.35]
        gap2 = (ports2[-1] + 0.54 + aft) / 2.0
        n = 1
        for k, zz in enumerate(ports + ports2):
            r.stack(room, n, -1, zz)
            n += 1
        for k, zz in enumerate(ports[:2]):
            r.stack(room, n, 1, zz, comes=1)
            n += 1
        lamp_x = r.deck.against(-1, gap1, -90.0, SMALL, 1.0)
        r.small(room, 1, lamp_x, gap1, -90.0, comes="storm_lamp")
        plant_x = r.deck.against(-1, gap2, -90.0, SMALL, 1.0)
        r.small(room, 2, plant_x, gap2, -90.0, comes="potted_fern")
        behind = (2.3 + aft) / 2.0
        lamp_x = r.deck.against(1, behind, 90.0, SMALL, 1.0)
        r.small(room, 3, lamp_x, behind, 90.0)
        # (her sides slope out over her floor: no frame hangs on them) her walls fore and aft, either side of their doors
        r.wall_at(room, "f1", -1.65, fore + 0.2, 180.0, comes="life_ring")
        r.wall_at(room, "f2", 1.65, fore + 0.2, 180.0, comes="framed_sea_chart")
        r.wall_at(room, "a1", -1.4, aft - 0.2, 0.0, comes="ships_clock")
        r.rug(room, 1, -1.15, (fore + aft) / 2.0 - 0.4, comes="captains_runner")
        r.rooms[room]["z_limits"] = [round(fore, 3), round(aft, 3)]
    else:
        # its faces: the cloned partition's rails and door posts stand 0.10 and 0.11 off its middle
        cabin_face = CABIN_Z - 0.11
        cargo_face = CABIN_Z + 0.11
        aft = min(s["center"][2] - s["half"][2] for s in definition["solids"]
                  if s["id"].startswith("crew_quarters/") and s["center"][1] - s["half"][1] < floor + 0.3)
        room = "cargo_deck"
        z = cargo_face + GAP + 0.54
        groups = [[z, z + 1.1, z + 2.2]]
        gaps = [groups[0][-1] + 1.15]
        groups.append([gaps[0] + 1.15, gaps[0] + 2.25, gaps[0] + 3.35])
        gaps.append(groups[1][-1] + 1.15)
        groups.append([gaps[1] + 1.15, gaps[1] + 2.25, gaps[1] + 3.35])
        last = aft - GAP - 0.54
        gaps.append((groups[2][-1] + last) / 2.0)
        groups.append([last])
        n = 1
        for side in (-1, 1):
            for g, group in enumerate(groups):
                for k, zz in enumerate(group):
                    r.stack(room, n, side, zz)
                    n += 1
        comes_small = {(-1, 0): "storm_lamp", (1, 1): "storm_lamp", (-1, 2): "potted_fern", (1, 0): "bonsai_pine"}
        comes_wall = {(-1, 0): "framed_sea_chart", (1, 1): "life_ring", (1, 2): "ships_clock", (-1, 1): "embroidered_crest"}
        n = 1
        for side in (-1, 1):
            yaw = -90.0 if side < 0 else 90.0
            for g, zz in enumerate(gaps):
                x = r.deck.against(side, zz, yaw, SMALL, 1.0)
                r.small(room, n, x, zz, yaw, comes=comes_small.get((side, g)))
                r.wall(room, f"{'p' if side < 0 else 's'}{g + 1}", side, zz, comes=comes_wall.get((side, g)))
                n += 1
        r.rug(room, 1, 0.0, (cargo_face + (-4.0)) / 2.0, comes="round_compass_mat")
        r.rug(room, 2, -3.4, 1.0, comes="seafoam_rug")
        r.rug(room, 3, 3.4, 1.0)
        r.rooms[room]["z_limits"] = [round(cargo_face, 3), round(aft, 3)]
        # her fore cabin: shelves and stacks along its wall, stacks, lamps, pictures and a table along her sides, a chart table amid
        # it, a plant at her bow
        room = "fore_cabin"
        shelf = r.widest("shelf")
        for side in (-1, 1):
            sz = cabin_face - GAP - shelf[1][2]
            r.piece(room, "shelf", 1 if side < 0 else 2, side * 2.0, sz, 0.0, comes="chartroom_bookcase")
        n = 1
        for side in (-1, 1):
            for k, x in enumerate((3.55, 4.72)):
                cz = cabin_face - GAP - r.crate[1][2]
                r.stack(room, n, side, cz, yaw=0.0, x=side * x)
                n += 1
        t, _ = sf.ray(deck.cubes, np.array([0.0, floor + 0.5, CABIN_Z]), np.array([0.0, 0.0, -1.0]), far=30.0)
        if not math.isfinite(t):
            raise RuntimeError(f"{ship}: her bow not found from her fore cabin")
        bow = CABIN_Z - t
        # along her sides to her bow (her cabin runs to her stem, narrowing): three stacks, then a lamp under a picture, again and
        # again while her side leaves a crate room and a walk past it (the first on her port side a table)
        comes_small = {(-1, 0): "oil_lantern", (1, 1): "storm_lamp"}
        comes_wall = {(-1, 0): "framed_sea_chart", (1, 0): "ships_clock", (-1, 1): "life_ring"}
        smalls = 1
        for side in (-1, 1):
            k = 0
            zz = -8.45
            while True:
                inner, _ = hull_at(deck.cubes, zz - 0.6, floor + 0.5, side, start=1.0)
                if inner < 2.2:
                    break
                yaw = wall_angle(deck, side, zz - 0.6, zz + 0.6, floor + 0.5)
                if k % 4 == 3:
                    g = k // 4
                    x = deck.against(side, zz, yaw, SMALL, 1.0, start=1.0)
                    r.small(room, smalls, x, zz, yaw, comes=comes_small.get((side, g)))
                    smalls += 1
                    wi, _ = hull_at(deck.cubes, zz, floor + WALL_Y + 0.5, side, start=1.0)
                    r.wall_at(room, f"{'p' if side < 0 else 's'}{g + 1}", side * (wi - 0.2), zz, yaw, comes=comes_wall.get((side, g)))
                elif side < 0 and k == 0:
                    x = deck.against(side, zz, yaw, r.widest("table"), 1.4, start=1.0)
                    r.piece(room, "table", 1, x, zz, yaw, comes="navigation_table")
                else:
                    x = deck.against(side, zz, yaw, r.crate, 2 * r.crate_h + 0.02, start=1.0)
                    r.stack(room, n, side, zz, yaw=yaw, x=x)
                    n += 1
                k += 1
                zz -= 1.15
        # amid it her chart table on her compass mat, its chair before it facing aft to her door
        zt = (-8.0 + bow) / 2.0
        r.piece(room, "table", 2, 0.0, zt, 0.0, comes="mapmakers_desk")
        chair = r.widest("chair")
        r.piece(room, "chair", 1, 0.0, zt - r.widest("table")[1][2] - 0.12 - chair[1][2], 180.0, comes="captains_armchair")
        r.rug(room, 2, 0.0, zt, comes="round_compass_mat")
        # over the stacks along its wall, beside its door: her crest
        r.wall_at(room, "f1", -4.15, cabin_face - 0.2, 0.0, y=floor + 2 * r.crate_h + 0.1, comes="embroidered_crest")
        r.rug(room, 1, 0.0, -9.9, comes="captains_runner")
        # (the Breakwater's figurehead's bars cross her stem's inside: the plant stands aft of them)
        zb = bow + 0.9
        while r.deck.clashes(Box(0.0, floor + 0.03, floor + 1.0, zb, 180.0, 0.5, 0.5)):
            zb += 0.1
            if zb > bow + 4.0:
                raise RuntimeError(f"{ship}: no room for a plant at her bow")
        r.small(room, smalls, 0.0, zb, 180.0, comes="potted_fern")
        r.rooms[room]["z_limits"] = [round(bow, 3), round(cabin_face, 3)]
    return [r.rooms[n] for n in r.order], r.comes
