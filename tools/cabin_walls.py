#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.2.7 (the owner, of the sloop's lower deck: "there's still holes in the wall. Like there's walls that have holes in them, and random like
boards that are just sticking out of a wall. Yeah, the bottom floor is full of like sticking out like boards out of nowhere. It also has
like a random sign here that does nothing. And it's not wanted. Like all the fucking walls in this place are not attached to anything or
finish anywhere ... the walls, they're not meant to go outside the ship, but just like finish out ... In fact, I don't even want this
wall here, bro. Like in the smallest ship, in the very smallest one, there's one wall at the very front of the stairs that is not
needed. The other one, like of the room downstairs, that's needed ... The wall needs to be properly finished"): her rooms' walls made
over at build time (the owner's files as they are; build.py's fleet_assets lays this over the merged model and the definition, as it
lays the mends):

- trimmed: the cabin collection's picture rails (the boards on two posts a frame or a clock once hung on, "the random sign that does
  nothing": since 5.2.4 every wall piece hangs on her squares' walls), the hold's slanted boards (hold_outfit: the starters' six
  boards leaning out of her sides over the lower deck) and the flagships' hold knees (posts from her hold's floor leaning onto her side
  through its ledge, holding nothing up) out of every hull; the sloop's wall across her lower deck at the foot of her stairs
  out, its solids with it (definition).
- finished: every wall of her rooms (the collection's partitions, the flagships' crew quarters' and cargo hold's) run out to her side
  and up into her deck: the collection's stop flat, a third of a block to two blocks short of her stepped sides and up to a third short
  of her deck. Each board's outer end is met by boards of its own wood out to her side, strake by strake (her side's inner face, a
  board into her planks and never through them), its panel's top up into her deck; solids for what one could walk into.
"""
import json
import math

import numpy as np

import middle_deck as md
import ship_fixes as sf

OVER = md.OVER  # how far a board runs into her side's planks (blocks)
TOL = 0.08  # a strake: her side's inner face within this over its height (blocks)
STEP = 0.005  # her side's face sampled this often up a wall's end (blocks)
LAP = 0.03  # a strake's board lapped this far over the next one's (into her side or the other board: no seam)
FLUSH = 0.01  # a wall's end this near her side already meets it
SLOOP_FORE_WALL = "cinderfin_sloop"  # the ship whose wall at the foot of her stairs goes (the owner: "in the very smallest one")


def trimmed(ship, geo_bytes):
    """Her picture rails and her hold's slanted boards out; the sloop's wall at the foot of her stairs out."""
    data = json.loads(geo_bytes)
    geo = data["minecraft:geometry"][0]
    for b in geo["bones"]:
        if b["name"].startswith("picture_rail") or b["name"] == "hold_outfit":
            b["cubes"] = []
        elif b["name"] == "lower_decks":
            b["cubes"] = [c for c in b.get("cubes", []) if not side_knee(c)]
        elif ship == SLOOP_FORE_WALL and b["name"] == "room_partitions":
            # (her two walls: aft of her stairs, at z +3.55, and before them, at z -3.51: the fore one out)
            b["cubes"] = [c for c in b.get("cubes", []) if c["origin"][2] + c["size"][2] / 2.0 > 0.0]
    return json.dumps(data, separators=(",", ":")).encode()


def side_knee(cube):
    """The flagships' hold knees: a post from her hold's floor leaning out onto her side, through the ledge of her side (turned only
    about her length, thin, two blocks long). Her stairs' stringers (turned about her width) stay."""
    r = cube.get("rotation") or [0.0, 0.0, 0.0]
    s = cube["size"]
    return abs(r[0]) < 1e-6 and abs(r[1]) < 1e-6 and 120.0 < abs(r[2]) < 175.0 and s[0] <= 4.0 and s[2] <= 4.0 and s[1] >= 24.0


def trimmed_definition(ship, definition):
    """The sloop's fore wall's solids out (its panels and its door's lintel)."""
    if ship == SLOOP_FORE_WALL:
        definition["solids"] = [s for s in definition["solids"] if not (s["id"].startswith("partitions/") and s["center"][2] < 0.0)]


def piece(c, x0, x1, y0, y1, z0, z1):
    """A board of cube {@code c}'s wood over (x0..x1, y0..y1, z0..z1) of her frame (blocks): its texture at {@code c}'s own density,
    as middle_deck.partitioned lays its boards (a swatch at most 64 texels: a long board in as many pieces as it takes). Its sides'
    rows are the wall's own rows at its height, so a board beside the wall carries the wall's planks on (never its top's trim again
    halfway up); over the wall's top, its top rows."""
    out = []
    top = (c["origin"][1] + c["size"][1]) / 16.0  # the wall's own top (blocks)
    north = c["uv"]["north"]
    density = abs(north["uv_size"][0]) / max(1e-6, c["size"][0])
    pieces = max(1, int(math.ceil((x1 - x0) * 16.0 * density / 64.0 - 1e-9)))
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
            off = 0.0
            if name not in ("up", "down"):
                off = float(max(0.0, min(abs(dv) - sv, round((top - y1) * 16.0 * ov))))
            cu, cv = (u if du >= 0 else u + du), (v if dv >= 0 else v + dv)
            # (its top row: the wall's row {@code off} below the wall's top, from whichever end of the swatch the wall's top is drawn)
            vt, vs = (cv + off, sv) if dv >= 0 else (cv + abs(dv) - off, -sv)
            if du >= 0:
                uv[name] = {"uv": [cu, vt], "uv_size": [su, vs]}
            else:
                uv[name] = {"uv": [cu + su, vt], "uv_size": [-su, vs]}
        out.append({"origin": [round(-b * 16.0, 4), round(y0 * 16.0, 4), round(z0 * 16.0, 4)], "size": [round(v, 4) for v in size],
                    "uv": uv})
    return out


def side_face(hull, side, start, y, zs):
    """Her side's inner face (|x|, blocks) at height {@code y} beyond {@code start}, the farthest over {@code zs} (inf: none)."""
    far = 0.0
    for z in zs:
        t, _ = sf.ray(hull, np.array([side * start, y, z]), np.array([float(side), 0.0, 0.0]), far=4.0)
        if not math.isfinite(t):
            return math.inf
        far = max(far, start + t)
    return far


def outer_face(hull, side, y, zs, beyond):
    """Her side's outer face (|x|) at height {@code y}: the nearest over {@code zs}, looked at from outside her."""
    near = math.inf
    for z in zs:
        t, _ = sf.ray(hull, np.array([side * (beyond + 4.0), y, z]), np.array([-float(side), 0.0, 0.0]), far=8.0)
        near = min(near, beyond + 4.0 - t)
    return near


def strakes(hull, side, start, y0, y1, zs):
    """Her side up a wall's end, from {@code y0} to {@code y1}, in strakes: [(ya, yb, face)], each face her side's farthest over it."""
    ys = np.arange(y0 + STEP / 2.0, y1, STEP)
    faces = [side_face(hull, side, start, float(y), zs) for y in ys]
    if not all(math.isfinite(f) for f in faces):
        return None
    out = []
    lo = hi = faces[0]
    ya = y0
    for i in range(1, len(ys)):
        f = faces[i]
        if max(hi, f) - min(lo, f) > TOL:
            yb = float((ys[i - 1] + ys[i]) / 2.0)
            out.append([ya, yb, hi])
            ya, lo, hi = yb, f, f
        else:
            lo, hi = min(lo, f), max(hi, f)
    out.append([ya, y1, hi])
    return out


def finished(ship, geo_bytes, solids, log=None):
    """Every wall of her rooms run out to her side and up into her deck (its solids added to {@code solids})."""
    log = [] if log is None else log
    data = json.loads(geo_bytes)
    geo = data["minecraft:geometry"][0]
    bones = {b["name"]: b for b in geo["bones"]}
    cubes = sf.cubes_of(geo)
    walls = [c for c in cubes if c.bone in sf.ROOM_WALLS and c.cube in bones[c.bone].get("cubes", [])]
    hull = [c for c in cubes if sf.shown(c.bone) and not c.animated and c.bone not in sf.ROOM_WALLS
            and not c.bone.startswith(("picture_rail", "option__", "outfit__")) and c.bone != "hold_outfit"]
    made = []
    for c in walls:
        if "rotation" in c.cube or not np.allclose(np.abs(c.axes), np.eye(3), atol=1e-6):
            continue
        ext = c.hi - c.lo
        if ext[0] < 0.25 or ext[2] > 0.3 or ext[0] < ext[2]:
            continue  # (a board across her: her walls run across her; door posts, lintels and fore-and-aft parts stay)
        if abs(c.centre[0]) < 0.3:
            continue  # (over her middle: a lintel)
        side = 1 if c.centre[0] > 0 else -1
        outer = c.hi[0] if side > 0 else -c.lo[0]
        inner = c.lo[0] if side > 0 else -c.hi[0]
        zs = (c.lo[2] + 0.004, (c.lo[2] + c.hi[2]) / 2.0, c.hi[2] - 0.004)
        # (what is near it: her parts, and her other walls' (a long board in pieces goes on in the next: met already))
        others = [w for w in walls if w is not c and w.lo[2] < c.hi[2] + 0.6 and w.hi[2] > c.lo[2] - 0.6]
        def met(w):
            # another of her walls begins at its end (the next piece of a long board, the panel over a door's lintel)
            start = w.lo[0] if side > 0 else -w.hi[0]
            ys = min(w.hi[1], c.hi[1]) - max(w.lo[1], c.lo[1])
            return abs(start - outer) < 0.03 and ys >= 0.5 * (c.hi[1] - c.lo[1]) and w.lo[2] < c.hi[2] and w.hi[2] > c.lo[2]
        if any(met(w) for w in others):
            continue
        near = [h for h in hull if h.lo[2] < c.hi[2] + 0.6 and h.hi[2] > c.lo[2] - 0.6] + others
        panel = ext[1] >= 1.0
        y0, y1 = float(c.lo[1]), float(c.hi[1])
        top = y1
        if panel:
            # up into her deck: her deck over it, its planks' underside (a beam under them is gone into)
            xs = np.linspace(side * (inner + 0.02), side * (outer - 0.02), 6)
            over = []
            for x in xs:
                t, _ = sf.ray(near, np.array([x, y1 + 0.001, zs[1]]), np.array([0.0, 1.0, 0.0]), far=2.0)
                if math.isfinite(t):
                    over.append(t)
            if over and max(over) > FLUSH:
                lowest = min(over)
                reach = max(t for t in over if t - lowest < 0.5)
                top = y1 + reach + 0.01
                # never through her deck: its top over the wall
                for x in xs:
                    t, _ = sf.ray(near, np.array([x, top + 1.0, zs[1]]), np.array([0.0, -1.0, 0.0]), far=1.5)
                    if math.isfinite(t) and top + 1.0 - t <= top + 0.005:
                        raise RuntimeError(f"{ship}: {c.name}'s top would come up through her deck")
        gaps = [side_face(near, side, outer + 0.001, y, zs) - outer for y in np.linspace(y0 + 0.02, min(top, y1 + 0.3) - 0.02, 9)]
        if max(gaps) <= FLUSH and top == y1:
            continue
        if not all(math.isfinite(g) for g in gaps) or max(gaps) > 3.0:
            log.append(f"left {c.name}: no side of hers beyond its end")
            continue
        runs = strakes(near, side, outer + 0.001, y0, top, zs)
        if runs is None:
            log.append(f"left {c.name}: her side open beyond its end")
            continue
        pieces = []
        for k, (ya, yb, face) in enumerate(runs):
            if face - outer <= FLUSH and yb <= y1 + 1e-6:
                continue
            end = face + OVER
            # into her planks, never through them: her outer face over the strake
            skin = min(outer_face(near, side, y, zs, face) for y in np.linspace(ya + 0.005, yb - 0.005, 5))
            if end > skin - 0.01:
                end = (face + skin) / 2.0
                if end - face < 0.004:
                    raise RuntimeError(f"{ship}: her side beyond {c.name} is too thin to set a board in ({skin - face:.3f})")
            a = max(y0, ya - (LAP if k > 0 else 0.0))
            b = min(top, yb + (LAP if k + 1 < len(runs) else 0.0))
            # beside the wall's own board, from its end; over it (up to her deck), from its inner end
            if a < y1:
                pieces.append((outer, end, a, min(b, y1)))
            if b > y1:
                pieces.append((inner, end, max(a, y1), b))
        for (xa, xb, a, b) in pieces:
            x0, x1 = (xa, xb) if side > 0 else (-xb, -xa)
            for cube in piece(c.cube, x0, x1, a, b, float(c.lo[2]), float(c.hi[2])):
                made.append((c.bone, cube))
            if panel:
                solids.append({"id": f"partitions/{c.bone} {c.index} finished {len(solids)}",
                               "center": [round((x0 + x1) / 2.0, 5), round((a + b) / 2.0, 5), round(float(c.centre[2]), 5)],
                               "half": [round((x1 - x0) / 2.0, 5), round((b - a) / 2.0, 5), round(float(ext[2]) / 2.0, 5)],
                               "rotation_xyz": [0.0, 0.0, 0.0]})
        log.append(f"finished {c.name}: {len(pieces)} boards, to her side ({max(gaps):.2f} short) and her deck ({top - y1:.2f})")
    for bone, cube in made:
        bones[bone]["cubes"].append(cube)
    return json.dumps(data, separators=(",", ":")).encode() if made else geo_bytes


if __name__ == "__main__":
    import sys
    import zipfile
    jar = sys.argv[1]
    for ship in sys.argv[2:]:
        with zipfile.ZipFile(jar) as z:
            raw = z.read(f"assets/hexpiece/geo/{ship}.geo.json")
        log, solids = [], []
        finished(ship, trimmed(ship, raw), solids, log)
        print(ship, len(solids), "solids")
        for line in log:
            print("  ", line)
