#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.2.4 (the owner, testing 5.2.2: "From now on, all the ships in every layer of each ship, it's gonna be fully customizable. As in,
like, you're gonna distribute the entire layout of the ship into squares, and each decoration is a square or two or three, depending on
their size. You can put beds next to each other ... No more determined spots where everything goes ... Dividing every floor into
squares and each like decoration into their custom square size"): every floor of a ship as the game places furniture on it.

Her floors are read off her built model (her shown cubes as she is drawn: a piece stands flush on what is seen) and her solids (her
deck's collision, her gun kits' places whether fitted or not: nothing set where a gun goes): a vertical look through every sixteenth
of a block finds each surface and the clear height over it. A floor is a connected flat run of surfaces (neighbours within STEP of
each other, within SPREAD of its middle height), at least AREA square blocks, that someone walking her decks reaches (from her weather
deck by steps of at most CLIMB, with headroom HEAD): her hold, her middle floor, her weather deck and her raised decks; never the
bilge under her hold, a stair's tread, a rail's cap or a roof nobody climbs to.

Each floor is written as its raster (top: 1/1024 block over its height, NONE where it is not hers; clear: 1/16 block, CLEAR_MAX
open; where it is not hers, MARGIN samples round it, the room over its height: 0 where a wall stands through it); fleet/DeckGrid reads it and fits every piece on it (its squares, CELL a side, on her frame's half blocks). Her walls, where a
piece hangs (the collection's frames, clock, mirror, life ring and pan rack): for every square of a floor and each of its four sides,
how far her model's wall is (WALL_RAYS looks from the square's middle, across its width and up a hung piece's height), so a piece hangs
flush on it, leaning as her side leans.

  python3 tools/deck_grid.py <jar>            # every ship's floors drawn top-down into build/deck-grid/ to judge
"""
import base64
import json
import math
import os
import sys
import zlib

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ship_fixes as sf  # noqa: E402

RES = 16            # samples a block
CELL = 0.5          # a square (blocks)
STEP = 0.03         # the most one floor's neighbouring samples differ (blocks): a cambered deck, not a stair or her bilge's turn
SPREAD = 0.4        # the most a floor's sample is off its middle height (her weather deck's camber is 0.36 at most)
AREA = 4.0          # the least floor (square blocks): a stair's tread, a rail's cap, a gun's sill are not floors
CLEAR_MIN = 0.3     # the least clear height over a surface for it to be one (blocks)
CLEAR_MAX = 15.9    # an open sky, written as 255 sixteenths
HEAD = 1.5          # the headroom one walks with (crouched under her deck beams at a stair's head)
CLIMB = 0.6         # the most one steps up or down between neighbouring samples
TREAD = 0.35        # how far over her solids' reached surface a floor's sample may lie (her planks drawn over her deck's solid)
SAME = 0.05         # runs this near in height are one floor (her middle floor's two galleries)
NONE = -32768       # top: no floor of this one here (its clear then the room over the floor's height there: 0 in a wall)
MARGIN = 2          # samples kept around a floor's own (what stands at its edges)
LIP = 0.02          # over a floor's height: something there stands through it
WAY_DEEP = 1.0      # how far off a stair's first and last tread nothing is set (a body's room to step on and off it)
WAY_SIDE = 0.1      # and beside its treads
WAY_Y = 0.5         # the floor at a stair's foot or head: this near the height one steps off it at
HANG = 1.16         # a hung piece's foot over its floor (the collection's wall places' own)
WALL_REACH = 1.0    # the farthest a wall is looked for from a square's middle (blocks)
WALL_HEIGHTS = (0.1, 0.4, 0.7, 1.0)          # over HANG: a hung piece's height (the mirror's 0.98 the tallest)
WALL_ACROSS = (-0.2, 0.0, 0.2)               # across the square's side
WALL_UNIT = 1.0 / 128.0                      # a wall distance's unit (blocks); 255 none within WALL_REACH
DIRS = ((0, -1), (1, 0), (0, 1), (-1, 0))    # her bow (-z), starboard (+x), stern (+z), port (-x): a hung piece faces back along it


class Box:
    """One of her solids as the rays see it (as a cube of her model: its corner, axes, lengths, bounds)."""

    def __init__(self, solid):
        c = np.array(solid["center"], float)
        h = np.array(solid["half"], float)
        ax, ay, az = (math.radians(v) for v in solid.get("rotation_xyz", [0, 0, 0]))
        rx = np.array([[1, 0, 0], [0, math.cos(ax), -math.sin(ax)], [0, math.sin(ax), math.cos(ax)]])
        ry = np.array([[math.cos(ay), 0, math.sin(ay)], [0, 1, 0], [-math.sin(ay), 0, math.cos(ay)]])
        rz = np.array([[math.cos(az), -math.sin(az), 0], [math.sin(az), math.cos(az), 0], [0, 0, 1]])
        self.axes = (rz @ ry @ rx).T
        self.len = 2 * h
        self.pts = [c - self.axes[0] * h[0] - self.axes[1] * h[1] - self.axes[2] * h[2]]
        corners = [c + sx * self.axes[0] * h[0] + sy * self.axes[1] * h[1] + sz * self.axes[2] * h[2]
                   for sx in (-1, 1) for sy in (-1, 1) for sz in (-1, 1)]
        self.lo = np.min(corners, axis=0)
        self.hi = np.max(corners, axis=0)


def things(geo_bytes, definition):
    """Her shown cubes (as built, no fitting but her defaults) and solids, and her gun kits' places (their collision, fitted or not)."""
    geo = json.loads(geo_bytes)["minecraft:geometry"][0]
    cubes = [c for c in sf.cubes_of(geo) if sf.shown(c.bone)]
    rails = tuple(definition.get("rail_bones") or ["railings"])
    solids = []
    for s in definition["solids"]:
        b = Box(s)
        b.rail = s["id"].split("/")[0] in rails  # (fleet/Prism.rail: never stepped up onto)
        b.slot = False
        b.id = s["id"]
        if b.rail and not any(abs(a[1]) > 1.0 - 1e-6 for a in b.axes):
            # a leaning rail is what the game makes of it (fleet/Prism.of: its whole bounds), so nothing is set into its collision
            b = Box({"center": list((b.lo + b.hi) / 2), "half": list((b.hi - b.lo) / 2)})
            b.rail = True
            b.slot = False
            b.id = s["id"]
        solids.append(b)
    for slot in definition.get("outfit_slots", []):
        for s in slot.get("collision", []):
            b = Box(s)
            b.rail = False
            b.slot = True  # (solid only with its kit fitted: never a floor, always in the way)
            b.id = s["id"]
            solids.append(b)
    return cubes, solids


def columns(boxes, x0, z0, nx, nz):
    """(column, bottom, top) of every vertical line through a sample's middle inside each box (column = ix * nz + iz)."""
    cols, los, his = [], [], []
    for c in boxes:
        ix0 = max(0, int(math.floor((c.lo[0] - x0) * RES)))
        ix1 = min(nx - 1, int(math.ceil((c.hi[0] - x0) * RES)))
        iz0 = max(0, int(math.floor((c.lo[2] - z0) * RES)))
        iz1 = min(nz - 1, int(math.ceil((c.hi[2] - z0) * RES)))
        if ix1 < ix0 or iz1 < iz0:
            continue
        ix, iz = np.meshgrid(np.arange(ix0, ix1 + 1), np.arange(iz0, iz1 + 1), indexing="ij")
        ix = ix.ravel()
        iz = iz.ravel()
        x = x0 + (ix + 0.5) / RES
        z = z0 + (iz + 0.5) / RES
        lo = np.full(x.shape, -1e9)
        hi = np.full(x.shape, 1e9)
        ok = np.ones(x.shape, bool)
        p0 = c.pts[0]
        for k in range(3):
            a = c.axes[k][0] * (x - p0[0]) + c.axes[k][2] * (z - p0[2]) - c.axes[k][1] * p0[1]
            b = c.axes[k][1]
            if abs(b) < 1e-9:
                ok &= (a >= -1e-9) & (a <= c.len[k] + 1e-9)
                continue
            t0 = -a / b
            t1 = (c.len[k] - a) / b
            lo = np.maximum(lo, np.minimum(t0, t1))
            hi = np.minimum(hi, np.maximum(t0, t1))
        ok &= hi > lo + 1e-6
        cols.append((ix * nz + iz)[ok])
        los.append(lo[ok])
        his.append(hi[ok])
    return np.concatenate(cols), np.concatenate(los), np.concatenate(his)


def surfaces(col, lo, hi):
    """Every surface: (column, top, clear height over it), from the boxes' spans merged in each column."""
    order = np.lexsort((lo, col))
    col, lo, hi = col[order], lo[order], hi[order]
    starts = np.flatnonzero(np.r_[True, col[1:] != col[:-1]])
    ends = np.r_[starts[1:], len(col)]
    oc, ot, oh = [], [], []
    for s, e in zip(starts, ends):
        merged = []
        cl, ch = lo[s], hi[s]
        for j in range(s + 1, e):
            if lo[j] <= ch + 1e-4:
                ch = max(ch, hi[j])
            else:
                merged.append((cl, ch))
                cl, ch = lo[j], hi[j]
        merged.append((cl, ch))
        for k, (a, b) in enumerate(merged):
            over = merged[k + 1][0] - b if k + 1 < len(merged) else 99.0
            if over >= CLEAR_MIN:
                oc.append(int(col[s]))
                ot.append(float(b))
                oh.append(float(over))
    return np.array(oc), np.array(ot), np.array(oh)


def free(spans, y, nz, fx0, fz0, w, h):
    """The room over height y in every column of a raster (sixteenths, 255 for none above): 0 where something stands through y + LIP."""
    col, lo, hi = spans
    ix, iz = col // nz, col % nz
    keep = (hi > y + LIP) & (ix >= fx0) & (ix < fx0 + w) & (iz >= fz0) & (iz < fz0 + h)
    room = np.full(w * h, CLEAR_MAX, float)
    np.minimum.at(room, (ix[keep] - fx0) * h + (iz[keep] - fz0), np.maximum(lo[keep] - y, 0.0))
    return np.clip(np.round(room * 16), 0, 255).astype(np.int32).reshape(w, h)


def union(n):
    parent = list(range(n))

    def find(a):
        while parent[a] != a:
            parent[a] = parent[parent[a]]
            a = parent[a]
        return a

    def join(a, b):
        a, b = find(a), find(b)
        if a != b:
            parent[a] = b
    return find, join


def neighbours(c, nx, nz, by):
    """Each surface's neighbouring surfaces' indices in the four columns beside its own, as (i, j) pairs (each once)."""
    pairs = []
    for i, ci in enumerate(c):
        ix, iz = divmod(int(ci), nz)
        for nb in ((ix + 1) * nz + iz if ix + 1 < nx else -1, ix * nz + iz + 1 if iz + 1 < nz else -1):
            for j in by.get(nb, ()):
                pairs.append((i, j))
    return pairs


def frame_of(boxes):
    lo = np.min([b.lo for b in boxes], axis=0)
    hi = np.max([b.hi for b in boxes], axis=0)
    x0 = math.floor(lo[0]) - 1
    z0 = math.floor(lo[2]) - 1
    nx = int((math.ceil(hi[0]) + 1 - x0) * RES)
    nz = int((math.ceil(hi[2]) + 1 - z0) * RES)
    return x0, z0, nx, nz


def walked(solids, x0, z0, nx, nz):
    """Her solids' surfaces (what one stands on) and which of them someone walking her decks reaches: (columns, tops, reached) arrays.
    From her open weather deck (her solids' biggest flat run under the sky), steps of at most CLIMB with headroom HEAD."""
    c, top, clear = surfaces(*columns(solids, x0, z0, nx, nz))
    # her rails' tops: never stepped up onto (a jump gets onto one, never a walk: her channels outside her rail are no floor of hers)
    railed = set()
    rails = [b for b in solids if b.rail]
    if rails:
        rc, _, rhi = columns(rails, x0, z0, nx, nz)
        railed = {(int(a), round(float(b), 3)) for a, b in zip(rc, rhi)}
    stand = np.array([(int(c[i]), round(float(top[i]), 3)) not in railed for i in range(len(c))], bool)
    by = {}
    for i, ci in enumerate(c):
        by.setdefault(int(ci), []).append(i)
    pairs = neighbours(c, nx, nz, by)
    find, join = union(len(c))
    walk_find, walk_join = union(len(c))
    for i, j in pairs:
        if abs(top[i] - top[j]) <= STEP:
            join(i, j)
        if abs(top[i] - top[j]) <= CLIMB and clear[i] >= HEAD and clear[j] >= HEAD and stand[i] and stand[j]:
            walk_join(i, j)
    runs = {}
    for i in range(len(c)):
        runs.setdefault(find(i), []).append(i)
    sky = max((r for r in runs.values() if np.median(clear[r]) > 50.0), key=len)
    roots = {}
    for i in sky:
        r = walk_find(i)
        roots[r] = roots.get(r, 0) + 1
    root = max(roots, key=roots.get)  # (the walk holding most of her weather deck: its middle may stand under a mast)
    reached = np.array([walk_find(i) == root for i in range(len(c))], bool)
    return c, top, reached


def fits_square(present, n):
    """Where an n x n samples' square lies wholly on a floor (its corner's samples), by a summed table."""
    w, h = present.shape
    if w < n or h < n:
        return np.zeros((0, 0), bool)
    s = np.zeros((w + 1, h + 1), np.int32)
    s[1:, 1:] = np.cumsum(np.cumsum(present.astype(np.int32), 0), 1)
    return (s[n:, n:] - s[:-n, n:] - s[n:, :-n] + s[:-n, :-n]) == n * n


def floors(geo_bytes, definition):
    """Her floors: [{"y", "x0", "z0", "w", "h", "top", "clear"}] lowest first (rasters as arrays), and her shown cubes.

    A floor is drawn on what is seen (her shown cubes and her solids together: a piece stands flush on what is seen), its samples those
    someone walking her solids reaches (her solids' reached surface within TREAD of it); a run kept only if a block's square lies wholly
    on it (a rail's cap, a channel's board, a gun's sill are not floors) and it is AREA at least; runs at one height (her middle
    floor's port and starboard galleries) one floor."""
    cubes, solids = things(geo_bytes, definition)
    every = cubes + solids
    x0, z0, nx, nz = frame_of(every)
    spans = columns(every, x0, z0, nx, nz)
    c, top, clear = surfaces(*spans)
    wc, wtop, wreached = walked(solids, x0, z0, nx, nz)
    on = {}
    for i in np.flatnonzero(wreached):
        on.setdefault(int(wc[i]), []).append(float(wtop[i]))
    reach = np.array([any(abs(t - top[i]) <= TREAD for t in on.get(int(c[i]), ())) for i in range(len(c))], bool)
    # a gun kit's place is no floor (bare, her Breakwater's forecastle mount is air): nothing stands on its top
    kit = [b for b in solids if b.slot]
    if kit:
        kc, _, khi = columns(kit, x0, z0, nx, nz)
        tops = {}
        for ci, hi in zip(kc, khi):
            tops.setdefault(int(ci), []).append(float(hi))
        reach &= np.array([not any(abs(t - top[i]) <= 1e-3 for t in tops.get(int(c[i]), ())) for i in range(len(c))], bool)
    by = {}
    for i, ci in enumerate(c):
        by.setdefault(int(ci), []).append(i)
    find, join = union(len(c))
    for i, j in neighbours(c, nx, nz, by):
        if abs(top[i] - top[j]) <= STEP:
            join(i, j)
    runs = {}
    for i in range(len(c)):
        runs.setdefault(find(i), []).append(i)
    kept = []
    for run in runs.values():
        if len(run) < AREA * RES * RES:
            continue
        run = np.array(run)
        y = float(np.median(top[run]))
        run = run[(np.abs(top[run] - y) <= SPREAD) & reach[run]]
        # what is left of it in parts (a rail's cap gone, her channels outside her rail stand alone): each part a floor of its own
        part_find, part_join = union(len(run))
        where = {int(c[i]): k for k, i in enumerate(run)}
        for k, i in enumerate(run):
            ix, iz = divmod(int(c[i]), nz)
            for nb in ((ix + 1) * nz + iz, ix * nz + iz + 1):
                if nb in where:
                    part_join(k, where[nb])
        parts = {}
        for k in range(len(run)):
            parts.setdefault(part_find(k), []).append(run[k])
        for part in parts.values():
            part = np.array(part)
            if len(part) < AREA * RES * RES:
                continue
            ix = c[part] // nz
            iz = c[part] % nz
            present = np.zeros((nx, nz), bool)
            present[ix, iz] = True
            if not fits_square(present[ix.min():ix.max() + 1, iz.min():iz.max() + 1], RES).any():
                continue
            kept.append((float(np.median(top[part])), part))
    # runs at one height: one floor
    kept.sort(key=lambda k: k[0])
    groups = []
    for y, run in kept:
        if groups and abs(groups[-1][0] - y) <= SAME:
            groups[-1][1].append(run)
        else:
            groups.append([y, [run]])
    out = []
    for _, parts in groups:
        run = np.concatenate(parts)
        y = float(np.median(top[run]))
        ix = c[run] // nz
        iz = c[run] % nz
        fx0, fz0 = max(0, int(ix.min()) - MARGIN), max(0, int(iz.min()) - MARGIN)
        fx1, fz1 = min(nx - 1, int(ix.max()) + MARGIN), min(nz - 1, int(iz.max()) + MARGIN)
        w, h = fx1 - fx0 + 1, fz1 - fz0 + 1
        t = np.full((w, h), NONE, np.int32)
        # where it is not hers: the room over her height there (0 where a wall, a strake or a rail stands through it, high over a
        # hatch): a piece's edge may hang over a hatch's edge, never stand in a wall
        k = free(spans, y, nz, fx0, fz0, w, h)
        t[ix - fx0, iz - fz0] = np.clip(np.round((top[run] - y) * 1024), -32767, 32767)
        k[ix - fx0, iz - fz0] = np.clip(np.round(np.minimum(clear[run], CLEAR_MAX) * 16), 0, 255)
        out.append({"y": round(y, 4), "x0": x0 + fx0 / RES, "z0": z0 + fz0 / RES, "w": w, "h": h, "top": t, "clear": k})
    # her ways kept clear: nothing set at a stair's foot or head (a body's room off its first and last tread)
    for (wx0, wx1, wz0, wz1, wy) in ways(solids):
        for f in out:
            if abs(f["y"] - wy) > WAY_Y:
                continue
            ix0 = max(0, int(math.floor((wx0 - f["x0"]) * RES)))
            ix1 = min(f["w"], int(math.ceil((wx1 - f["x0"]) * RES)))
            iz0 = max(0, int(math.floor((wz0 - f["z0"]) * RES)))
            iz1 = min(f["h"], int(math.ceil((wz1 - f["z0"]) * RES)))
            if ix1 > ix0 and iz1 > iz0:
                f["top"][ix0:ix1, iz0:iz1] = NONE
    return out, cubes


def ways(solids):
    """Her stairs' feet and heads to keep clear: (x0, x1, z0, z1, floor height) each, from her treads (each a step above the one before
    and next to it along her length, as the deck tests find her flights)."""
    treads = sorted((b for b in solids if "tread" in b.id), key=lambda b: b.hi[1])
    flights = []
    for b in treads:
        cx = (b.lo[0] + b.hi[0]) / 2
        into = None
        for f in flights:
            last = f[-1]
            rise = b.hi[1] - last.hi[1]
            if 0.2 < rise < 0.6 and abs(cx - (last.lo[0] + last.hi[0]) / 2) < 0.1 \
                    and (abs(b.lo[2] - last.hi[2]) < 0.1 or abs(b.hi[2] - last.lo[2]) < 0.1):
                into = f
                break
        if into is None:
            into = []
            flights.append(into)
        into.append(b)
    out = []
    for f in flights:
        if len(f) < 3:
            continue
        lo, hi = f[0], f[-1]
        up = 1.0 if (hi.lo[2] + hi.hi[2]) > (lo.lo[2] + lo.hi[2]) else -1.0  # +1: it climbs aft
        x0, x1 = min(b.lo[0] for b in f) - WAY_SIDE, max(b.hi[0] for b in f) + WAY_SIDE
        rise = (hi.hi[1] - lo.hi[1]) / (len(f) - 1)
        foot = lo.lo[2] if up > 0 else lo.hi[2]
        head = hi.hi[2] if up > 0 else hi.lo[2]
        out.append((x0, x1, min(foot, foot - up * WAY_DEEP), max(foot, foot - up * WAY_DEEP), lo.hi[1] - rise))
        out.append((x0, x1, min(head, head + up * WAY_DEEP), max(head, head + up * WAY_DEEP), hi.hi[1]))
    return out


def rays(cubes, origins, way, far):
    """How far along {@code way} (a unit axis of her frame) from each origin the first of {@code cubes} is met (inf: none within far)."""
    best = np.full(len(origins), np.inf)
    lo_all = np.minimum(origins, origins + way * far).min(axis=0)
    hi_all = np.maximum(origins, origins + way * far).max(axis=0)
    for c in cubes:
        if np.any(c.lo > hi_all + 1e-6) or np.any(c.hi < lo_all - 1e-6):
            continue
        lo = (origins - c.pts[0]) @ c.axes.T
        dl = c.axes @ way
        near_t = np.zeros(len(origins))
        far_t = np.full(len(origins), far)
        ok = np.ones(len(origins), bool)
        for k in range(3):
            if abs(dl[k]) < 1e-12:
                ok &= (lo[:, k] >= 0) & (lo[:, k] <= c.len[k])
                continue
            t0 = -lo[:, k] / dl[k]
            t1 = (c.len[k] - lo[:, k]) / dl[k]
            near_t = np.maximum(near_t, np.minimum(t0, t1))
            far_t = np.minimum(far_t, np.maximum(t0, t1))
        ok &= near_t <= far_t
        best = np.where(ok & (near_t < best), near_t, best)
    return best


def walls(floor, cubes):
    """{(cell x, cell z, side): [distances]} of a floor: for each square (its middle a floor sample) and side, her model's wall seen
    from its middle at WALL_HEIGHTS over HANG and WALL_ACROSS its side (row by height), in WALL_UNIT; 255: none within WALL_REACH."""
    shown = [c for c in cubes if not c.animated]
    y = floor["y"]
    cx0 = math.floor(floor["x0"] / CELL)
    cz0 = math.floor(floor["z0"] / CELL)
    cx1 = math.ceil((floor["x0"] + floor["w"] / RES) / CELL)
    cz1 = math.ceil((floor["z0"] + floor["h"] / RES) / CELL)
    cells = [(gx, gz) for gx in range(cx0, cx1) for gz in range(cz0, cz1) if sample(floor, (gx + 0.5) * CELL, (gz + 0.5) * CELL) is not None]
    out = {}
    if not cells:
        return out
    band = [c for c in shown if c.hi[1] >= y + HANG - 0.05 and c.lo[1] <= y + HANG + max(WALL_HEIGHTS) + 0.05]
    for side, (dx, dz) in enumerate(DIRS):
        way = np.array([dx, 0.0, dz], float)
        across = np.array([-dz, 0.0, dx], float)
        origins = np.array([[(gx + 0.5) * CELL, y + HANG + hh, (gz + 0.5) * CELL] + across * a
                            for gx, gz in cells for hh in WALL_HEIGHTS for a in WALL_ACROSS])
        t = rays(band, origins, way, WALL_REACH).reshape(len(cells), len(WALL_HEIGHTS) * len(WALL_ACROSS))
        for (gx, gz), row in zip(cells, t):
            if np.all(row >= WALL_REACH):
                continue
            out[(gx, gz, side)] = [255 if not v < WALL_REACH else min(254, int(round(v / WALL_UNIT))) for v in row]
    return out


def sample(floor, x, z):
    """A floor's top at (x, z) of her frame (blocks), or None where it is not hers."""
    ix = int(math.floor((x - floor["x0"]) * RES + 1e-9))
    iz = int(math.floor((z - floor["z0"]) * RES + 1e-9))
    if ix < 0 or iz < 0 or ix >= floor["w"] or iz >= floor["h"] or floor["top"][ix, iz] == NONE:
        return None
    return floor["y"] + floor["top"][ix, iz] / 1024.0


def packed(a, dtype):
    """An array, x-major then z (as fleet/DeckGrid reads it: little-endian), zlib-compressed, base64."""
    return base64.b64encode(zlib.compress(np.ascontiguousarray(a, dtype=dtype).tobytes(), 9)).decode()


def names(fl, definition):
    """Each floor's name, as the game tells it: her widest open floor (under the sky) "Weather deck"; one floor under it "Lower deck";
    more: the lowest "Hold", the others "Middle deck" (the owner's middle floor); over it "Quarterdeck" aft of her middle, "Forecastle"
    fore of it."""
    open_ = [i for i, f in enumerate(fl) if np.median(f["clear"][f["top"] != NONE]) >= 250]
    weather = max(open_, key=lambda i: int((fl[i]["top"] != NONE).sum())) if open_ else len(fl) - 1
    out = []
    for i, f in enumerate(fl):
        if i == weather:
            out.append("Weather deck")
        elif i < weather and weather == 1:
            out.append("Lower deck")
        elif i == 0 and i < weather:
            out.append("Hold")
        elif i < weather:
            out.append("Middle deck")
        else:
            mz = f["z0"] + f["h"] / RES / 2
            out.append("Quarterdeck" if mz > 0 else "Forecastle")
    seen = {}
    for n in out:
        seen[n] = seen.get(n, 0) + 1
    count = {}
    for i, n in enumerate(out):
        if seen[n] > 1:
            count[n] = count.get(n, 0) + 1
            out[i] = f"{n} {count[n]}"
    return out


def grid(ship, geo_bytes, definition):
    """Her grid as data/hexpiece/dockyard/grid/<ship>.json holds it (bytes), and her floors (for the judging pictures)."""
    fl, cubes = floors(geo_bytes, definition)
    if len(fl) < 2:
        raise RuntimeError(f"{ship}: only {len(fl)} floors found on her (her weather deck and at least one below)")
    labels = names(fl, definition)
    floors_out = []
    for f, label in zip(fl, labels):
        wl = walls(f, cubes)
        floors_out.append({"name": label, "y": f["y"], "x0": f["x0"], "z0": f["z0"], "w": f["w"], "h": f["h"],
                           "top": packed(f["top"], "<i2"), "clear": packed(f["clear"], "u1"),
                           "walls": [[gx, gz, side] + row for (gx, gz, side), row in sorted(wl.items())]})
        f["walls"] = wl
    data = {"ship": ship, "res": RES, "cell": CELL, "hang": HANG, "wall_heights": list(WALL_HEIGHTS), "wall_across": list(WALL_ACROSS),
            "wall_unit": WALL_UNIT, "floors": floors_out}
    return json.dumps(data, separators=(",", ":")).encode(), fl, labels


def picture(fl, labels, path):
    """Her floors top-down (bow up): each square her floor's (its clear height green to red under 2.5 blocks), its walls blue."""
    from PIL import Image, ImageDraw
    scale = 48  # pixels a block
    pics = []
    for f, label in zip(fl, labels):
        w, h = f["w"], f["h"]
        img = Image.new("RGB", (int(w / RES * scale) + 20, int(h / RES * scale) + 40), (24, 24, 28))
        px = np.zeros((h, w, 3), np.uint8) + 24
        present = f["top"] != NONE
        v = np.clip(f["clear"] / 16.0 / 2.5, 0, 1)
        px[..., 0] = np.where(present.T, (220 * (1 - v)).T, 24)
        px[..., 1] = np.where(present.T, (60 + 150 * v).T, 24)
        px[..., 2] = np.where(present.T, 60, 28)
        big = Image.fromarray(px).resize((int(w / RES * scale), int(h / RES * scale)), Image.NEAREST)
        img.paste(big, (10, 30))
        d = ImageDraw.Draw(img)
        d.text((10, 8), f"{label}  y {f['y']:.2f}", fill=(255, 255, 255))
        ox = f["x0"]
        oz = f["z0"]
        to = lambda x, z: (10 + (x - ox) * scale, 30 + (z - oz) * scale)  # noqa: E731
        for gx in range(math.floor(ox / CELL), math.ceil((ox + w / RES) / CELL) + 1):
            x = gx * CELL
            d.line([to(x, oz), to(x, oz + h / RES)], fill=(60, 60, 60) if gx % 2 else (90, 90, 90))
        for gz in range(math.floor(oz / CELL), math.ceil((oz + h / RES) / CELL) + 1):
            z = gz * CELL
            d.line([to(ox, z), to(ox + w / RES, z)], fill=(60, 60, 60) if gz % 2 else (90, 90, 90))
        for (gx, gz, side), row in f["walls"].items():
            dist = min(row) * WALL_UNIT
            mx, mz = (gx + 0.5) * CELL, (gz + 0.5) * CELL
            dx, dz = DIRS[side]
            a = to(mx + dx * dist - dz * 0.2, mz + dz * dist + dx * 0.2)
            b = to(mx + dx * dist + dz * 0.2, mz + dz * dist - dx * 0.2)
            d.line([a, b], fill=(80, 160, 255), width=2)
        pics.append(img)
    W = sum(p.width for p in pics) + 10 * len(pics)
    H = max(p.height for p in pics)
    out = Image.new("RGB", (W, H), (255, 255, 255))
    x = 0
    for p in pics:
        out.paste(p, (x, 0))
        x += p.width + 10
    out.save(path)


if __name__ == "__main__":
    import zipfile
    jar = zipfile.ZipFile(sys.argv[1])
    os.makedirs("build/deck-grid", exist_ok=True)
    for ship in sys.argv[2:] or ["cinderfin_sloop", "tern_patrol_cutter", "pirate_brig", "marine_patrol_brig", "vermilion_wyrm",
                                 "g8_breakwater"]:
        data, fl, labels = grid(ship, jar.read(f"assets/hexpiece/geo/{ship}.geo.json"), json.loads(jar.read(f"data/hexpiece/ships/{ship}.json")))
        print(ship, f"{len(data) // 1024} KB", [(lab, f["y"], round(float((f["top"] != NONE).sum()) / RES / RES, 1), len(f["walls"]),
                                                (round(f["x0"], 1), round(f["z0"], 1), round(f["w"] / RES, 1), round(f["h"] / RES, 1))) for f, lab in zip(fl, labels)])
        picture(fl, labels, f"build/deck-grid/{ship}.png")
