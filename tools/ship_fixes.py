#!/usr/bin/env python3
"""5.1.8 (the owner, of 5.1.7, in the Vermilion Wyrm: "some textures in the ship are a little glitchy ... The bottom floor is pretty
glitchy ... There's just like floating blocks everywhere, and like walls that end with holes ... there's still some textures are bugging,
like, they were trying to match together, but they for some reason don't ... Please, next thing you do is scour the mod for any possible
gaps and glitches everywhere. Like, there can't be any glitches"): each ship's merged model mended before it goes into the jar (the
owner's files are never changed: build.py's fleet_assets lays this over the merged geo, as it lays the banner rows):

- fighting faces: two faces of different cubes in one plane over the same place, facing the same way (GeckoLib draws its cubes unculled,
  so the two flicker). Two planks of one run (the same turn, end to end or edge to edge, overlapping by a sliver) are trimmed to meet
  at the middle of their overlap, flush; any other pair (a floor's top in the plane of her bottom planks' tops, a wall's end in the plane
  of its door post's face) has the face of the smaller one set back {@link INSET} into its own cube, behind the other's.
- floating knees: her lower decks' slanted knees (cubes turned about her length) that touch nothing, hanging in the air, or that stand
  half inside a wall of her rooms: taken out.
- her hull's seams: two side planks of one strake end to end at different turns open a wedge at the joint (the sea seen through it);
  each is lengthened at that end until it closes, the overlap inside the planks.

- picture rails (the boards a wall's frame or clock hangs on) standing in the air off her sloping sides: set between two stanchions,
  floor to deck, one solid for the three (mend_rails).
- stairs whose treads stand on nothing: two stringers under them (mend_stairs).
- any group of her parts touching nothing of her body: moved the least way that sets it against her (mend_floating).

tools/geo_audit.py finds these as the game draws her (and every other glitch it knows); mended() fails the build if one is left.
"""
import json

import numpy as np

INSET = 0.3  # model pixels (1/16 block): how far a fighting face is set back
TOUCH = 0.02  # blocks: closer than this, two cubes touch
PLANE = 0.004  # blocks: two faces this near one plane are in it
SLIVER = 1.6  # model pixels: an overlap of two planks of one run at most this long is trimmed flush
NUDGE = 0.06  # model pixels: how far a sheet too thin to set back is moved off another's plane
ANIMATED = ("mast_", "sail_", "flag_", "helm", "rudder", "anchor", "port_", "starboard_", "chaser_", "seat_", "lantern_")
ROOM_WALLS = ("room_partitions", "crew_quarters", "cargo_hold")


def rx(a):
    c, s = np.cos(a), np.sin(a)
    return np.array([[1, 0, 0, 0], [0, c, -s, 0], [0, s, c, 0], [0, 0, 0, 1]])


def ry(a):
    c, s = np.cos(a), np.sin(a)
    return np.array([[c, 0, s, 0], [0, 1, 0, 0], [-s, 0, c, 0], [0, 0, 0, 1]])


def rz(a):
    c, s = np.cos(a), np.sin(a)
    return np.array([[c, -s, 0, 0], [s, c, 0, 0], [0, 0, 1, 0], [0, 0, 0, 1]])


def tr(x, y, z):
    m = np.eye(4)
    m[:3, 3] = (x, y, z)
    return m


# each face: its corners (of the eight below) and its local axis and end (0 the low end, 1 the high)
FACES = {"west": ((0, 2, 3, 1), 0, 0), "east": ((6, 7, 5, 4), 0, 1), "north": ((0, 6, 4, 2), 2, 0), "south": ((1, 3, 5, 7), 2, 1),
         "up": ((2, 4, 5, 3), 1, 1), "down": ((0, 1, 7, 6), 1, 0)}


class Cube:
    def __init__(self, bone, index, cube, matrix):
        self.bone = bone
        self.index = index
        self.cube = cube
        self.matrix = matrix
        self.update()

    def update(self):
        c = self.cube
        o, s = np.array(c["origin"], float), np.array(c["size"], float)
        inflate = float(c.get("inflate", 0.0))
        o, s = o - inflate, s + 2 * inflate
        origin = np.array([-(o[0] + s[0]), o[1], o[2]]) / 16.0
        size = s / 16.0
        corners = np.array([origin, origin + [0, 0, size[2]], origin + [0, size[1], 0], origin + [0, size[1], size[2]],
                            origin + [size[0], size[1], 0], origin + size, origin + [size[0], 0, 0], origin + [size[0], 0, size[2]]])
        cm = np.eye(4)
        if "rotation" in c:
            cp = np.array(c.get("pivot", [0, 0, 0]), float)
            cp = np.array([-cp[0], cp[1], cp[2]]) / 16.0
            r = c["rotation"]
            cm = tr(*cp) @ rz(np.radians(r[2])) @ ry(np.radians(-r[1])) @ rx(np.radians(-r[0])) @ tr(*-cp)
        full = self.matrix @ cm
        self.pts = (full @ np.c_[corners, np.ones(8)].T).T[:, :3]
        ax = [self.pts[6] - self.pts[0], self.pts[2] - self.pts[0], self.pts[1] - self.pts[0]]
        self.len = np.array([np.linalg.norm(a) for a in ax])
        self.axes = np.array([a / max(1e-12, np.linalg.norm(a)) for a in ax])
        self.half = self.len / 2
        self.centre = self.pts.mean(axis=0)
        self.lo = self.pts.min(axis=0)
        self.hi = self.pts.max(axis=0)

    @property
    def name(self):
        return f"{self.bone}#{self.index}"

    @property
    def animated(self):
        return self.bone.startswith(ANIMATED)

    def face(self, name):
        idx, axis, end = FACES[name]
        q = self.pts[list(idx)]
        n = self.axes[axis] * (1 if end else -1)
        return q, n

    def nudge(self, axis, px):
        """Moves it whole by {@code px} model pixels along its local {@code axis}."""
        o = list(self.cube["origin"])
        o[axis] += -px if axis == 0 else px
        self.cube["origin"] = [round(v, 4) for v in o]
        self.update()

    def trim(self, axis, end, px):
        """Moves its face at {@code end} of local {@code axis} in by {@code px} model pixels (out, if negative)."""
        c = self.cube
        o, s = list(c["origin"]), list(c["size"])
        # local axis 0 runs from the geo's x max (its low end) to its x min (GeckoLib's x mirrored)
        geo = axis
        if axis == 0:
            low_is_min = False
        else:
            low_is_min = True
        at_min = (end == 0) == low_is_min
        if at_min:
            o[geo] += px
        s[geo] -= px
        c["origin"] = [round(v, 4) for v in o]
        c["size"] = [round(v, 4) for v in s]
        self.update()


def bone_matrices(geo):
    bones = {b["name"]: b for b in geo["bones"]}
    mats = {}

    def matrix(name):
        if name in mats:
            return mats[name]
        b = bones[name]
        parent = matrix(b["parent"]) if b.get("parent") else np.eye(4)
        px, py, pz = b.get("pivot", [0, 0, 0])
        pv = np.array([-px, py, pz]) / 16.0
        rest = b.get("rotation", [0, 0, 0])
        rot = (np.radians(-rest[0]), np.radians(-rest[1]), np.radians(rest[2]))
        m = parent @ tr(*pv) @ rz(rot[2]) @ ry(rot[1]) @ rx(rot[0]) @ tr(*-pv)
        mats[name] = m
        return m

    for n in bones:
        matrix(n)
    return bones, mats


def cubes_of(geo):
    bones, mats = bone_matrices(geo)
    out = []
    for name, b in bones.items():
        for i, c in enumerate(b.get("cubes", [])):
            if isinstance(c.get("uv"), dict) and c["uv"]:
                out.append(Cube(name, i, c, mats[name]))
    return out


def sat(a, b, tol=0.0):
    axes = list(a.axes) + list(b.axes)
    for i in range(3):
        for j in range(3):
            c = np.cross(a.axes[i], b.axes[j])
            n = np.linalg.norm(c)
            if n > 1e-6:
                axes.append(c / n)
    d = b.centre - a.centre
    for ax in axes:
        ra = np.sum(a.half * np.abs(a.axes @ ax))
        rb = np.sum(b.half * np.abs(b.axes @ ax))
        if abs(d @ ax) - (ra + rb) > tol:
            return False
    return True


def apart(a, b):
    """Two bones never shown together: two choices of one fitting slot (fleet_merge's option__<slot>__<choice>__<bone>)."""
    if not (a.startswith("option__") and b.startswith("option__")):
        return False
    pa, pb = a.split("__"), b.split("__")
    return pa[1] == pb[1] and pa[2] != pb[2]


def shown(bone):
    """A bone she shows as she is built: not a fitting's choice other than its default (an option's other choices are hidden)."""
    if bone.startswith("option__"):
        return bone.split("__")[2] == "default"
    return not bone.startswith("outfit__")


def ray(cubes, origin, way, far=8.0):
    """How far along {@code way} (unit) from {@code origin} (blocks) the first of {@code cubes} is met, and that cube (inf, None)."""
    best = (float("inf"), None)
    o = np.asarray(origin, float)
    d = np.asarray(way, float)
    for c in cubes:
        if np.any(np.minimum(c.lo, c.hi) > np.maximum(o, o + d * far) + 1e-6) or np.any(c.hi < np.minimum(o, o + d * far) - 1e-6):
            continue
        lo = c.axes @ (o - c.pts[0])
        dl = c.axes @ d
        near_t, far_t = 0.0, far
        hit = True
        for k in range(3):
            if abs(dl[k]) < 1e-12:
                if lo[k] < 0 or lo[k] > c.len[k]:
                    hit = False
                    break
                continue
            t0, t1 = (0 - lo[k]) / dl[k], (c.len[k] - lo[k]) / dl[k]
            if t0 > t1:
                t0, t1 = t1, t0
            near_t, far_t = max(near_t, t0), min(far_t, t1)
            if near_t > far_t:
                hit = False
                break
        if hit and near_t < best[0]:
            best = (near_t, c)
    return best


def near(a, b, tol):
    return not (np.any(a.hi < b.lo - tol) or np.any(a.lo > b.hi + tol))


def inside(p, c, grow=0.0):
    local = c.axes @ (p - c.centre)
    return bool(np.all(np.abs(local) < c.half + grow))


def clip(subject, clip_poly):
    out = subject
    for i in range(len(clip_poly)):
        a, b = clip_poly[i], clip_poly[(i + 1) % len(clip_poly)]
        inp, out = out, []
        if not inp:
            break
        for j in range(len(inp)):
            p, q = inp[j], inp[(j + 1) % len(inp)]
            cp = (b[0] - a[0]) * (p[1] - a[1]) - (b[1] - a[1]) * (p[0] - a[0])
            cq = (b[0] - a[0]) * (q[1] - a[1]) - (b[1] - a[1]) * (q[0] - a[0])
            if cp >= 0:
                out.append(p)
            if (cp >= 0) != (cq >= 0):
                t = cp / (cp - cq)
                out.append((p[0] + (q[0] - p[0]) * t, p[1] + (q[1] - p[1]) * t))
    return out


def area(poly):
    s = 0.0
    for i in range(len(poly)):
        x0, y0 = poly[i]
        x1, y1 = poly[(i + 1) % len(poly)]
        s += x0 * y1 - x1 * y0
    return s / 2


def ccw(poly):
    return poly if area(poly) >= 0 else poly[::-1]


FRONT = 0.05  # blocks: a third cube this near a fighting pair's first may cover their front


def cells_of(c, grow):
    """The whole blocks {@code c}'s box, grown by {@code grow}, covers (5.2.2: fighting()'s grid)."""
    lo = np.floor(c.lo - grow).astype(int)
    hi = np.floor(c.hi + grow).astype(int)
    return [(x, y, z) for x in range(lo[0], hi[0] + 1) for y in range(lo[1], hi[1] + 1) for z in range(lo[2], hi[2] + 1)]


def neighbours(grid, c, grow):
    """Every cube sharing a block of the grid with {@code c}'s box grown by {@code grow}, once each (a superset of those near it)."""
    found = {}
    for cell in cells_of(c, grow):
        for o in grid.get(cell, ()):
            found[id(o)] = o
    return found.values()


def flat(index, quad, basis, u, v, flats):
    """A face's corners in a plane's own axes, counter-clockwise (5.2.2: fighting() works each out once a plane)."""
    key = (index, id(basis))
    out = flats.get(key)
    if out is None:
        out = flats[key] = ccw([(float(p @ u), float(p @ v)) for p in quad])
    return out


def fighting(cubes):
    """[(cube a, face a, cube b, face b, overlap area)]: same-way faces of different cubes in one plane over the same place, the front
    open (not inside a third cube)."""
    entries = []
    for c in cubes:
        for f in FACES:
            if c.cube.get("uv", {}).get(f) is None:
                continue
            q, n = c.face(f)
            nn = n.copy()
            k = int(np.argmax(np.abs(nn)))
            if nn[k] < 0:
                nn = -nn
            d = float(nn @ q.mean(axis=0))
            entries.append((c, f, q, n, nn, d))
    groups = {}
    for i, e in enumerate(entries):
        key = (round(e[4][0], 3), round(e[4][1], 3), round(e[4][2], 3), int(round(e[5] / PLANE)))
        groups.setdefault(key, []).append(i)
    # 5.2.2: the cubes by the blocks they cover (the cubes near a face found among its neighbours, not all of hers: the same answer, a
    # flagship's every shell mended in seconds), and each normal's in-plane axes worked out once
    grid = {}
    for o in cubes:
        for cell in cells_of(o, FRONT):
            grid.setdefault(cell, []).append(o)
    planes = {}
    flats = {}
    normals = [tuple(float(x) for x in e[3]) for e in entries]
    out = []
    seen = set()
    for key, members in groups.items():
        pool = list(members)
        for dd in (-1, 1):
            pool += groups.get((key[0], key[1], key[2], key[3] + dd), [])
        if len(pool) < 2:
            continue
        for i in members:
            ca, fa, qa, na, nna, da = entries[i]
            basis = planes.get(nna.tobytes())
            if basis is None:
                ref = np.array([1.0, 0, 0]) if abs(nna[0]) < 0.9 else np.array([0, 1.0, 0])
                u = np.cross(nna, ref)
                u /= np.linalg.norm(u)
                v = np.cross(nna, u)
                basis = planes[nna.tobytes()] = (u, v)
            u, v = basis
            pa = flat(i, qa, basis, u, v, flats)
            ta = normals[i]
            for j in pool:
                if j == i or (min(i, j), max(i, j)) in seen:
                    continue
                cb, fb, qb, nb, nnb, db = entries[j]
                tb = normals[j]
                if cb is ca or ta[0] * tb[0] + ta[1] * tb[1] + ta[2] * tb[2] < 0.9999 or abs(db - da) > PLANE:
                    continue
                # 5.1.8: a moving part and another in one plane as built (a flag's top on its mast's truck: the flag waves round its
                # hoist, its top staying in that plane) fight wherever she is: the moving one's face sunk into itself, never trimmed
                moving = (ca.animated or cb.animated) and ca.bone != cb.bone
                if apart(ca.bone, cb.bone):
                    continue  # two choices of one fitting: never shown together
                seen.add((min(i, j), max(i, j)))
                inter = clip(pa, flat(j, qb, basis, u, v, flats))
                if len(inter) < 3 or abs(area(inter)) < 0.0005:
                    continue
                cx = sum(p[0] for p in inter) / len(inter)
                cy = sum(p[1] for p in inter) / len(inter)
                centre = nna * da + u * cx + v * cy + na * 0.01
                if any(inside(centre, o) for o in neighbours(grid, ca, FRONT) if near(o, ca, FRONT) and o is not ca and o is not cb):
                    continue
                out.append((ca, fa, cb, fb, abs(area(inter)), moving))
    return out


def run_of(a, b, face_axis):
    """Two planks of one run: turned alike, overlapping by a sliver along one of the face's in-plane axes: (that axis, the overlap in
    model pixels, a's end toward b), or None."""
    for k in range(3):
        if abs(abs(float(a.axes[k] @ b.axes[k])) - 1.0) > 1e-5:
            return None
    for k in range(3):
        if k == face_axis:
            continue
        ax = a.axes[k]
        pa = a.pts @ ax
        pb = b.pts @ ax
        a0, a1, b0, b1 = pa.min(), pa.max(), pb.min(), pb.max()
        if a0 < b0 < a1 < b1:
            over = (a1 - b0) * 16.0
            if 0 < over <= SLIVER:
                return k, over, 1 if float(a.axes[k] @ ax) > 0 else 0
        if b0 < a0 < b1 < a1:
            over = (b1 - a0) * 16.0
            if 0 < over <= SLIVER:
                return k, over, 0 if float(a.axes[k] @ ax) > 0 else 1
    return None


def mend_fighting(cubes, log):
    pairs = fighting(cubes)
    trims = {}  # (cube, axis, end) -> px
    for ca, fa, cb, fb, ar, moving in pairs:
        if moving:
            # the moving one (both: the later) moved whole into its own side of the plane by twice NUDGE: its face off the other's,
            # its look and its ties unchanged (0.0075 blocks, well within TOUCH)
            c, f = (cb, fb) if (cb.animated and not ca.animated) or (cb.animated == ca.animated and (cb.bone, cb.index) > (ca.bone, ca.index)) else (ca, fa)
            axis, end = FACES[f][1], FACES[f][2]
            trims.setdefault(("sink", id(c)), (c, axis, -2, (-1 if end == 1 else 1) * 2 * NUDGE))
            log.append(f"sunk {c.name}.{f} off {(cb if c is ca else ca).name} (a moving part)")
            continue
        axis_a = FACES[fa][1]
        run = run_of(ca, cb, axis_a)
        if run is not None:
            k, over, end_a = run
            # b's axis k runs the same way or the other: its end toward a
            same = float(ca.axes[k] @ cb.axes[k]) > 0
            end_b = (1 - end_a) if same else end_a
            for c, e in ((ca, end_a), (cb, end_b)):
                key = (id(c), k, e)
                trims[key] = (c, k, e, max(trims.get(key, (None, 0, 0, 0))[3], over / 2))
            log.append(f"flush {ca.name}.{fa} / {cb.name}.{fb} ({over:.2f} px)")
            continue
        # the smaller face set back into its own cube
        qa, _ = ca.face(fa)
        qb, _ = cb.face(fb)
        sa = np.linalg.norm(np.cross(qa[1] - qa[0], qa[3] - qa[0]))
        sb = np.linalg.norm(np.cross(qb[1] - qb[0], qb[3] - qb[0]))
        c, f = (ca, fa) if sa <= sb else (cb, fb)
        axis, end = FACES[f][1], FACES[f][2]
        if c.len[axis] * 16.0 <= 2.2 * INSET:
            other = (cb, fb) if c is ca else (ca, fa)
            if other[0].len[FACES[other[1]][1]] > c.len[axis]:
                c, f = other
                axis, end = FACES[f][1], FACES[f][2]
        # a thin one (a wheel's spoke) set back by a third of its thickness at most
        step = min(INSET, c.len[axis] * 16.0 / 3.0)
        if step < 0.05:
            # two sheets too thin to set back (a wheel's crossing spokes, a tenth of a pixel thick): the later one moved off the plane
            # whole, by NUDGE along its face's way (its look unchanged)
            c, f = (cb, fb) if cb.index > ca.index or cb.bone > ca.bone else (ca, fa)
            axis = FACES[f][1]
            trims.setdefault(("nudge", id(c)), (c, axis, -1, NUDGE))
            log.append(f"nudged {c.name}.{f} off {(cb if c is ca else ca).name}")
            continue
        key = (id(c), axis, end)
        trims[key] = (c, axis, end, max(trims.get(key, (None, 0, 0, 0))[3], step))
        log.append(f"set back {c.name}.{f} ({ar:.3f} blocks^2 under {(cb if c is ca else ca).name})")
    for c, axis, end, px in trims.values():
        if end < 0:
            c.nudge(axis, px)
        else:
            c.trim(axis, end, px)
    return len(pairs)


def mend_knees(geo, cubes, log):
    """Her lower decks' slanted knees that touch nothing or stand half inside a room's wall: out."""
    walls = [c for c in cubes if c.bone in ROOM_WALLS]
    gone = []
    for c in cubes:
        if c.bone != "lower_decks" or "rotation" not in c.cube or abs(c.cube["rotation"][2]) < 90:
            continue
        touching = any(o is not c and near(o, c, TOUCH) and sat(c, o, TOUCH) for o in cubes)
        in_wall = any(near(w, c, 0.0) and sat(w, c, -1e-4) and 0 < sum(inside(p, w, 1e-4) for p in c.pts) < 8 for w in walls)
        if not touching or in_wall:
            gone.append(c)
            log.append(f"knee out: {c.name} ({'in a wall' if in_wall else 'touching nothing'})")
    by_bone = {}
    for c in gone:
        by_bone.setdefault(c.bone, set()).add(id(c.cube))
    for b in geo["bones"]:
        if b["name"] in by_bone:
            b["cubes"] = [c for c in b["cubes"] if id(c) not in by_bone[b["name"]]]
    return len(gone)


POST = 1.6  # model pixels: a picture rail's stanchion, its width along the rail
PROUD = 0.24  # model pixels: how far a stanchion stands proud of its rail's faces
UV_SCALE = 0.75  # the pack's texels to a model pixel (its walls: 72.85 pixels wide on 55 texels)


def mend_rails(geo, cubes, log, solids):
    """5.1.8 (the owner, of 5.1.7: "Some of the furniture is not attaching correctly to the walls ... There's just like floating blocks
    everywhere"): her picture rails (the cabin collection's boards a wall's frame, clock or life ring hangs on) stand in the air, a
    third of a block to nearly two off her hull, whose sides there turn up to fifty degrees toward her bilge: nothing to hang a board
    on. Each is set between two stanchions of its own wood, from her floor under it to the deck over it, flush with its ends, standing
    a little proud of its faces; one solid for the three (in {@code solids}: her definition's), so none is walked through."""
    shown_cubes = [c for c in cubes if shown(c.bone) and not c.animated and not c.bone.startswith("picture_rail")]
    for b in geo["bones"]:
        if not b["name"].startswith("picture_rail") or not b.get("cubes"):
            continue
        rail = b["cubes"][0]
        if rail.get("rotation") or any(abs(v) > 1e-9 for v in b.get("rotation", [0, 0, 0])) or len(b["cubes"]) != 1:
            log.append(f"left {b['name']}: not one upright board")
            continue
        o, sz = rail["origin"], rail["size"]
        thin = 0 if sz[0] < sz[2] else 2
        along = 2 if thin == 0 else 0
        # her frame (blocks) of a geo point (pixels)
        mid = [o[k] + sz[k] / 2.0 for k in range(3)]
        ends = []
        for side in (-1, 1):
            p = list(mid)
            p[along] = o[along] - POST / 2.0 if side < 0 else o[along] + sz[along] + POST / 2.0
            ends.append(p)
        floors, ceilings = [], []
        for p in ends:
            at = np.array([-p[0], p[1], p[2]]) / 16.0
            down, _ = ray(shown_cubes, at, np.array([0.0, -1.0, 0.0]), far=4.0)
            up, _ = ray(shown_cubes, at, np.array([0.0, 1.0, 0.0]), far=4.0)
            floors.append(at[1] - down)
            ceilings.append(at[1] + up)
        if not all(np.isfinite(floors + ceilings)):
            log.append(f"left {b['name']}: no floor or deck over it")
            continue
        y0 = max(floors) * 16.0 - 0.1
        y1 = min(ceilings) * 16.0 + 0.1
        u0, v0 = rail["uv"]["north"]["uv"]
        for k, p in enumerate(ends):
            org = [0.0, y0, 0.0]
            size = [0.0, y1 - y0, 0.0]
            org[thin] = o[thin] - PROUD
            size[thin] = sz[thin] + 2 * PROUD
            org[along] = o[along] - POST if k == 0 else o[along] + sz[along]
            size[along] = POST

            def face(a, bb):
                return {"uv": [u0, v0], "uv_size": [max(1.0, round(a * UV_SCALE)), max(1.0, min(63.0, round(bb * UV_SCALE)))]}
            uv = {"north": face(size[0], size[1]), "south": face(size[0], size[1]), "east": face(size[2], size[1]),
                  "west": face(size[2], size[1]), "up": face(size[0], size[2]), "down": face(size[0], size[2])}
            b["cubes"].append({"origin": [round(v, 4) for v in org], "size": [round(v, 4) for v in size], "uv": uv})
        lo = [0.0] * 3
        hi = [0.0] * 3
        lo[thin], hi[thin] = o[thin] - PROUD, o[thin] + sz[thin] + PROUD
        lo[along], hi[along] = o[along] - POST, o[along] + sz[along] + POST
        lo[1], hi[1] = y0 + 0.1, y1 - 0.1
        centre = [-(lo[0] + hi[0]) / 32.0, (lo[1] + hi[1]) / 32.0, (lo[2] + hi[2]) / 32.0]
        half = [(hi[k] - lo[k]) / 32.0 for k in range(3)]
        solids.append({"id": f"picture_rails/{b['name']}", "center": [round(v, 5) for v in centre], "half": [round(v, 5) for v in half],
                       "rotation_xyz": [0.0, 0.0, 0.0]})
        log.append(f"stanchions for {b['name']} ({(y1 - y0) / 16.0:.2f} blocks tall)")


STRINGER = 2.4  # model pixels: a stair's stringer, square (the pack's own hold stairs')


def stair_runs(bone):
    """A bone's flights of stairs: [[cube index, ...]] of three or more treads alike (unturned, thin, broad), each the last's step up
    and along one way."""
    treads = [(i, c) for i, c in enumerate(bone.get("cubes", [])) if not c.get("rotation") and c["size"][1] <= 4.5
              and max(c["size"][0], c["size"][2]) >= 8]
    alike = {}
    for i, c in treads:
        alike.setdefault(tuple(round(v, 2) for v in c["size"]), []).append((i, c))
    runs = []
    for group in alike.values():
        group.sort(key=lambda t: t[1]["origin"][1])
        o = np.array([t[1]["origin"] for t in group])
        d = np.diff(o, axis=0)
        run = [0]
        for k in range(len(d)):
            if d[k][1] > 0.5 and (len(run) < 2 or np.allclose(d[k], d[k - 1], atol=0.05)) and (abs(d[k][0]) > 0.5) != (abs(d[k][2]) > 0.5):
                run.append(k + 1)
            else:
                if len(run) >= 3:
                    runs.append([group[j][0] for j in run])
                run = [k + 1]
        if len(run) >= 3:
            runs.append([group[j][0] for j in run])
    return runs


def mend_stairs(geo, cubes, log):
    """5.1.8 (the owner, of 5.1.7: "There's just like floating blocks everywhere"): a flight of stairs whose treads stand on nothing (the
    brigs' quarterdeck stairs, the Breakwater's bridge stairs: treads in the air, each a step from the last) given two stringers under
    its treads' ends, of its treads' wood, as the pack's own hold stairs have them: from her floor under it to its top tread."""
    by = {c.name: c for c in cubes}
    solid = [c for c in cubes if shown(c.bone) and not c.animated]
    for b in geo["bones"]:
        for run in stair_runs(b):
            held = sum(any(o is not by[f"{b['name']}#{i}"] and "rotation" in o.cube and near(o, by[f"{b['name']}#{i}"], TOUCH)
                           and sat(by[f"{b['name']}#{i}"], o, TOUCH) for o in cubes) for i in run)
            if held * 2 >= len(run):
                continue  # it has its stringers
            first, last = b["cubes"][run[0]], b["cubes"][run[-1]]
            o0, sz = first["origin"], first["size"]
            step = [b["cubes"][run[1]]["origin"][k] - o0[k] for k in range(3)]
            way = 2 if abs(step[2]) > abs(step[0]) else 0
            across = 0 if way == 2 else 2
            run_len = abs(step[way])
            theta = np.arctan2(step[1], run_len)
            sign = 1.0 if step[way] > 0 else -1.0
            # the tread centres' line, lowered so the stringer's top meets the treads' undersides
            c0 = np.array([o0[k] + sz[k] / 2.0 for k in range(3)])
            off = sz[1] / 2.0 + (STRINGER / 2.0) / np.cos(theta)
            # her floor under the first tread
            under = np.array([-c0[0], o0[1], c0[2]]) / 16.0
            down, _ = ray([c for c in solid if c.bone != b["name"] or c.index not in run], under, np.array([0.0, -1.0, 0.0]), far=4.0)
            if not np.isfinite(down):
                log.append(f"left stairs {b['name']}#{run[0]}..: no floor under them")
                continue
            floor = (under[1] - down) * 16.0
            # along the flight: t (pixels along its way from c0) where the lowered line meets her floor, and the top tread's far edge
            slope = np.tan(theta)
            t0 = (floor - (c0[1] - off)) / slope
            t1 = abs(last["origin"][way] - o0[way])  # (to under the top tread's middle: its end below her upper deck's top)
            length = (t1 - t0) / np.cos(theta)
            tm = (t0 + t1) / 2.0
            centre = c0.copy()
            centre[1] = c0[1] - off + tm * slope
            centre[way] = c0[way] + sign * tm
            u0, v0 = first["uv"]["north"]["uv"]
            for k, at in enumerate((o0[across] + 0.4 + STRINGER / 2.0, o0[across] + sz[across] - 0.4 - STRINGER / 2.0)):
                ctr = centre.copy()
                ctr[across] = at
                size = [STRINGER, length, STRINGER]
                org = [ctr[0] - size[0] / 2.0, ctr[1] - size[1] / 2.0, ctr[2] - size[2] / 2.0]
                tilt = np.degrees(np.pi / 2.0 - theta)
                # its length (its local y) laid along the flight: turned about the axis across it
                rot = [-sign * tilt, 0.0, 0.0] if way == 2 else [0.0, 0.0, -sign * tilt]
                side = {"uv": [u0, v0], "uv_size": [2.0, float(min(64.0, round(length * UV_SCALE)))]}
                end = {"uv": [u0 + 2.0, v0 + 2.0], "uv_size": [-2.0, -2.0]}
                b["cubes"].append({"origin": [round(v, 4) for v in org], "size": [round(v, 4) for v in size],
                                   "uv": {"north": dict(side), "south": dict(side), "west": dict(side), "east": dict(side),
                                          "up": dict(end), "down": dict(end)},
                                   "pivot": [round(v, 4) for v in ctr], "rotation": [round(v, 4) for v in rot]})
            log.append(f"stringers for stairs {b['name']}#{run[0]}..{run[-1]} ({length / 16.0:.2f} blocks long)")


SNAP = 0.35  # blocks: the farthest a floating part is moved to rest against her
SEAT = 0.03  # blocks: how far past touching it is set (into what it meets)
SEAM = 0.2  # 5.1.8: the most a board is reached to close a joint (blocks)


def touching(c, cubes):
    return any(o is not c and near(o, c, TOUCH) and sat(c, o, TOUCH) for o in cubes)


def islands(cubes):
    """Her parts in groups touching one another (at TOUCH), the biggest (her body) first: [[cube, ...], ...]."""
    n = len(cubes)
    parent = list(range(n))

    def find(a):
        while parent[a] != a:
            parent[a] = parent[parent[a]]
            a = parent[a]
        return a
    lo = np.array([c.lo for c in cubes])
    hi = np.array([c.hi for c in cubes])
    for i in range(n):
        for j in np.nonzero(np.all(lo <= hi[i] + TOUCH, axis=1) & np.all(hi >= lo[i] - TOUCH, axis=1))[0]:
            if j > i and find(i) != find(j) and sat(cubes[i], cubes[j], TOUCH):
                parent[find(i)] = find(j)
    groups = {}
    for i in range(n):
        groups.setdefault(find(i), []).append(cubes[i])
    return sorted(groups.values(), key=len, reverse=True)


def mend_floating(geo, cubes, log):
    """5.1.8 (the owner: "floating blocks everywhere"): every group of her parts touching nothing of her body (a topsail's yard two
    pixels off its topmast, a gun's barrel off its carriage, her stern gallery off her transom, a plank leaning in her hold a tenth of
    a block off her side, rigging blocks off their mast) moved the least way of her six, at most SNAP, that sets it against her. A
    fitting's things standing in the air where the pack's own cabin table was (the flagships' survey instruments and folded signals:
    the cabin collection's furniture took the table's place, and a piece may stand under them) are not drawn: never in the air, never
    through a chest or a chair."""
    groups = islands(cubes)
    body = groups[0]
    hidden = set()
    for group in groups[1:]:
        name = group[0].name + (f" (+{len(group) - 1})" if len(group) > 1 else "")
        if any(c.bone.startswith("option__") for c in group):
            hidden.update(id(c.cube) for c in group)
            log.append(f"hid {name}: a fitting's things in the air where her cabin's furniture stands")
            continue
        lo = np.min([c.lo for c in group], axis=0) - SNAP
        hi = np.max([c.hi for c in group], axis=0) + SNAP
        near_ones = [o for o in body if np.all(o.hi >= lo) and np.all(o.lo <= hi)]
        saved = [(c, list(c.cube["origin"]), list(c.cube["pivot"]) if "pivot" in c.cube else None) for c in group]

        def place(k, d):
            gd = -d * 16.0 if k == 0 else d * 16.0  # her x is the geo's mirrored
            for c, o0, p0 in saved:
                c.cube["origin"] = [round(o0[j] + (gd if j == k else 0.0), 4) for j in range(3)]
                if p0 is not None:
                    c.cube["pivot"] = [round(p0[j] + (gd if j == k else 0.0), 4) for j in range(3)]
                c.update()

        def meets():
            return any(touching(c, near_ones) for c in group)
        ways = [(k, sgn, SNAP) for k in range(3) for sgn in (-1.0, 1.0)]
        best = None
        for k, sgn, most in ways:
            for step in np.arange(0.01, most + 1e-9, 0.01):
                if best is not None and step >= best[2]:
                    break
                place(k, sgn * step)
                if meets():
                    best = (k, sgn, step)
                    break
        if best is None:
            place(0, 0.0)
            log.append(f"left {name}: nothing within {SNAP} blocks")
            continue
        # a little into what it meets (a face set back later never parts them again)
        place(best[0], best[1] * (best[2] + SEAT))
        log.append(f"moved {name} {best[2] + SEAT:.2f} blocks {'-+'[best[1] > 0]}{'xyz'[best[0]]} against her")
        body.extend(group)
    if hidden:
        for b in geo["bones"]:
            if b.get("cubes"):
                b["cubes"] = [c for c in b["cubes"] if id(c) not in hidden]


def plank(c):
    """5.1.8: an upright board of hers seen from above (turned about the vertical only, longer than 0.8 blocks, under 0.6 thick, taller
    than thick): its
    middle, its length's way and half length, its thickness's way and half, which local axis runs its length, its height; else None."""
    r = c.cube.get("rotation", [0, 0, 0])
    if abs(r[0]) > 1e-6 or abs(r[2]) > 1e-6 or abs(c.axes[1][1]) < 0.9999:
        return None
    a0, a2 = c.axes[0][[0, 2]], c.axes[2][[0, 2]]
    if c.len[0] >= c.len[2]:
        u, hu, v, hv, ku = a0, c.len[0] / 2, a2, c.len[2] / 2, 0
    else:
        u, hu, v, hv, ku = a2, c.len[2] / 2, a0, c.len[0] / 2, 2
    if hu <= 0.4 or hv >= 0.3 or c.len[1] < 2 * hv:
        return None  # (too short, too thick, or lying flat: a floor's strip, a rail's cap)
    return dict(c=c.centre[[0, 2]], u=u / np.linalg.norm(u), hu=hu, v=v / np.linalg.norm(v), hv=hv, ku=ku, y=(c.lo[1], c.hi[1]))


def seams(cubes, reach=SEAM):
    """5.1.8 (the owner: "walls that end with holes"): two boards of one wall meeting end to end and short of each other: a mitre
    open on one side (two runs turned a few degrees apart, their ends touching at their middles), or a jog (the Wyrm's bow: two runs
    of her side 0.12 blocks apart where they meet, a slot between their end faces the sea shows through, looked along): [(a, its end
    (+1/-1), how far it must reach (blocks), b, its end, how far)]."""
    ps = []
    for c in cubes:
        if c.animated or not shown(c.bone):
            continue
        p = plank(c)
        if p is not None:
            ps.append((c, p))
    out = []
    for i in range(len(ps)):
        ca, A = ps[i]
        for j in range(i + 1, len(ps)):
            cb, B = ps[j]
            over = min(A["y"][1], B["y"][1]) - max(A["y"][0], B["y"][0])
            if over < 0.5 * max(A["y"][1] - A["y"][0], B["y"][1] - B["y"][0]):
                continue  # not one row of one wall
            d, sa, sb = min((float(np.linalg.norm(A["c"] + sa * A["u"] * A["hu"] - B["c"] - sb * B["u"] * B["hu"])), sa, sb)
                            for sa in (-1, 1) for sb in (-1, 1))
            if d > A["hv"] + B["hv"] + reach or abs(float(A["u"] @ B["u"])) < 0.5:
                continue
            if abs(float((B["c"] - A["c"]) @ A["u"])) < A["hu"] + B["hu"] - 0.3:
                continue  # one along the other (a strip on a board, a wale on her side): not end to end
            ea = A["c"] + sa * A["u"] * A["hu"]
            eb = B["c"] + sb * B["u"] * B["hu"]
            ext_a = ext_b = 0.0
            if abs(float(A["u"] @ B["u"])) > 0.9999:
                if abs(float((B["c"] - A["c"]) @ A["v"])) > 0.02:
                    continue  # side by side, not end to end
                gap = float((eb - ea) @ (sa * A["u"]))
                if gap <= 1e-4:
                    continue  # touching (one run, flush): closed
                ext_a = ext_b = gap / 2 + 0.002
            else:
                corner = True
                for ka in (-1, 1):
                    pa = A["c"] + ka * A["v"] * A["hv"]
                    kb = 1 if float(A["v"] @ B["v"]) * ka > 0 else -1
                    pb = B["c"] + kb * B["v"] * B["hv"]
                    m = np.array([[A["u"][0], -B["u"][0]], [A["u"][1], -B["u"][1]]])
                    if abs(np.linalg.det(m)) < 1e-9:
                        corner = False
                        break
                    t, s = np.linalg.solve(m, pb - pa)
                    ext_a = max(ext_a, sa * t - A["hu"])
                    ext_b = max(ext_b, sb * s - B["hu"])
                if not corner or max(ext_a, ext_b) > reach:
                    if d > A["hv"] + B["hv"]:
                        continue
                    slot_a = float((eb - ea) @ (sa * A["u"]))
                    slot_b = float((ea - eb) @ (sb * B["u"]))
                    ext_a = slot_a + 0.01 if slot_a > -0.005 else 0.0
                    ext_b = slot_b + 0.01 if slot_b > -0.005 else 0.0
            if max(ext_a, ext_b) <= 0.001 or max(ext_a, ext_b) > reach:
                continue
            out.append((ca, sa, ext_a, cb, sb, ext_b))
    return out


def mend_seams(geo, cubes, log):
    """5.1.8: each board of a joint that stops short reached along its length past the other's end (the most any of its joints asks)."""
    reach = {}
    for ca, sa, ea, cb, sb, eb in seams(cubes):
        for c, sgn, e in ((ca, sa, ea), (cb, sb, eb)):
            if e > 0.001:
                key = (id(c), 1 if sgn > 0 else 0)
                if e > reach.get(key, (None, 0))[1]:
                    reach[key] = (c, e)
    for (_, end), (c, e) in reach.items():
        p = plank(c)
        c.trim(p["ku"], end, -e * 16.0)
    if reach:
        log.append(f"seams closed: {len(reach)} board ends reached (the most {max(e for _, e in reach.values()) * 16:.2f} px)")
    return len(reach)


def mend_bare(geo, cubes, log):
    """5.1.8: a part of hers that stands only on a fitting (the Wyrm's forecastle gun shoes, under its carriage's wheels, half a pixel
    over her deck) floats while she is bare, as every ship is bought: grown the least way of its six to her body (at most SNAP, SEAT
    into it), its face on the fitting kept, so it stands on her bare and still carries the fitting. Only a lone, unmoving cube; anything
    else floating bare fails the build."""
    groups = islands([c for c in cubes if shown(c.bone)])
    body = groups[0]
    for group in groups[1:]:
        c = group[0]
        if len(group) != 1 or c.animated:
            raise RuntimeError(f"floating while bare: {[g.name for g in group][:8]}")
        best = None
        for axis in range(3):
            for end in (0, 1):
                way = c.axes[axis] * (1 if end else -1)
                t, hit = ray(body, c.centre, way, far=SNAP + 1.0)
                gap = t - c.half[axis]
                if hit is not None and -TOUCH < gap <= SNAP and (best is None or gap < best[0]):
                    best = (gap, axis, end, hit)
        if best is None:
            raise RuntimeError(f"floating while bare, nothing within reach: {c.name}")
        gap, axis, end, hit = best
        c.trim(axis, end, -(gap + SEAT) * 16.0)
        log.append(f"grown {c.name} {gap * 16:.2f} px to {hit.name} (it stood only on a fitting)")
    return len(groups) - 1


def mended(ship, geo_bytes, log=None, solids=None):
    """The merged geo (bytes) mended: its knees, its picture rails, its stairs, its floating parts, its fighting faces. {@code log}: a
    list the mends are told to; {@code solids}: a list her new parts' solids (her definition's) are put in. Fails if a glitch is left:
    a face still fighting, a part still touching nothing of her (build.py stops: never a ship with one in the jar)."""
    log = [] if log is None else log
    solids = [] if solids is None else solids
    data = json.loads(geo_bytes)
    geo = data["minecraft:geometry"][0]
    cubes = cubes_of(geo)
    mend_knees(geo, cubes, log)
    cubes = cubes_of(geo)
    mend_rails(geo, cubes, log, solids)
    cubes = cubes_of(geo)
    mend_stairs(geo, cubes, log)
    cubes = cubes_of(geo)
    for _ in range(4):
        if not mend_seams(geo, cubes, log):
            break
        cubes = cubes_of(geo)  # (a joint reached may ask a little more once its boards meet: again, till none asks)
    cubes = cubes_of(geo)
    mend_floating(geo, cubes, log)
    cubes = cubes_of(geo)
    mend_bare(geo, cubes, log)
    cubes = cubes_of(geo)
    for _ in range(3):
        for _ in range(12):
            if not mend_fighting(cubes, log):
                break
            cubes = cubes_of(geo)
        else:
            raise RuntimeError(f"{ship}: faces still fighting after twelve rounds of mending")
        left = islands(cubes)
        bare = islands([c for c in cubes if shown(c.bone)])
        if len(left) == 1 and len(bare) == 1:
            break
        if len(left) > 1:
            mend_floating(geo, cubes, log)  # (a face set back parted two again: set together, and the faces looked at again)
            cubes = cubes_of(geo)
        mend_bare(geo, cubes, log)
        cubes = cubes_of(geo)
    else:
        raise RuntimeError(f"{ship}: parts touching nothing of her after mending: {[g[0].name for g in (left[1:] or bare[1:])][:8]}")
    open_seams = seams(cubes)
    if open_seams:
        raise RuntimeError(f"{ship}: joints still open after mending: {[(a.name, b.name) for a, _, _, b, _, _ in open_seams][:8]}")
    return json.dumps(data, separators=(",", ":")).encode()


if __name__ == "__main__":
    import sys
    import zipfile
    jar = sys.argv[1]
    for ship in sys.argv[2:]:
        with zipfile.ZipFile(jar) as z:
            raw = z.read(f"assets/hexpiece/geo/{ship}.geo.json")
        log = []
        out = mended(ship, raw, log)
        print(ship, len(log), "mends;", "left after:", len(fighting(cubes_of(json.loads(out)["minecraft:geometry"][0]))))
        for line in log[:40]:
            print("  ", line)
