#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.1.8 (the owner, of 5.1.7: "some textures in the ship are a little glitchy ... Some of the furniture is not attaching correctly to
the walls. The bottom floor is pretty glitchy ... There's just like floating blocks everywhere, and like walls that end with holes ... scour
the mod for any possible gaps and glitches everywhere. Like, there can't be any glitches"): every ship's model as the game draws her
(her merged geo from the built jar, her pose and hidden bones from the game's own classes: tools/fleet_view.py's dump), searched for:

- holes: rays cast from her decks' insides (on every floor below her main deck, at a body's knees, chest and eyes, all round) that leave
  her hull without meeting a face: the sea seen through her (a gap between two planks, a wall short of her side);
- fighting faces: two faces of different cubes in one plane (within 0.004 blocks) over the same place, both drawn: GeckoLib draws its
  cubes unculled, so the two flicker as the depth decides between them;
- pokes: a cube of one part (her ribs, her stairs, her fittings) partly inside a wall of her rooms: a plank half through a wall;
- floating pieces: a cube that touches no other (0.02 blocks apart or more from all), hanging in the air;
- furniture off its wall: a piece at a wall's socket whose back is not against the wall.

Usage: python3 tools/geo_audit.py [SHIP ...] [--furniture=defaults|all] [--json=OUT.json] [--quiet]
Run python3 build.py first.
"""
import json
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import deck_eye as de  # noqa: E402
import fleet_view as fv  # noqa: E402

SHIPS = ("cinderfin_sloop", "tern_patrol_cutter", "pirate_brig", "marine_patrol_brig", "vermilion_wyrm", "g8_breakwater")
PLANE_EPS = 0.004
HOLES = "--holes" in sys.argv
SEEN = "--seen" in sys.argv
TOUCH = 0.02


class Cube:
    """A cube in her frame: its eight corners, its centre, its three edge axes (unit) and half sizes, its bone and index."""

    def __init__(self, pts, bone, index, size):
        self.pts = pts
        self.bone = bone
        self.index = index
        self.size = size
        self.centre = pts.mean(axis=0)
        # corners: 0 origin, 6 +x, 2 +y, 1 +z (cube_corners' order)
        ax = [pts[6] - pts[0], pts[2] - pts[0], pts[1] - pts[0]]
        self.half = np.array([np.linalg.norm(a) / 2 for a in ax])
        self.axes = np.array([a / max(1e-12, np.linalg.norm(a)) for a in ax])
        self.lo = pts.min(axis=0)
        self.hi = pts.max(axis=0)

    @property
    def name(self):
        return f"{self.bone}#{self.index}"


def cubes_of(geo, pose, hidden):
    bones, mats = de.bone_matrices(geo, pose)
    shown = de.shown_bones(bones, set(hidden))
    out = []
    for name, b in bones.items():
        if name not in shown:
            continue
        for i, c in enumerate(b.get("cubes", [])):
            if not isinstance(c.get("uv"), dict) or not c["uv"]:
                continue
            full = mats[name] @ de.cube_matrix(c)
            pts = (full @ np.c_[de.cube_corners(c), np.ones(8)].T).T[:, :3]
            out.append(Cube(pts, name, i, np.array(c["size"], float) / 16.0))
    return out


def sat_overlap(a, b, tol=0.0):
    """Whether two boxes overlap (separating axis test), grown by {@code tol}; and the least overlap depth over the axes."""
    axes = list(a.axes) + list(b.axes)
    for i in range(3):
        for j in range(3):
            c = np.cross(a.axes[i], b.axes[j])
            n = np.linalg.norm(c)
            if n > 1e-6:
                axes.append(c / n)
    d = b.centre - a.centre
    least = np.inf
    for ax in axes:
        ra = np.sum(a.half * np.abs(a.axes @ ax))
        rb = np.sum(b.half * np.abs(b.axes @ ax))
        sep = abs(d @ ax) - (ra + rb)
        if sep > tol:
            return False, 0.0
        least = min(least, -sep)
    return True, least


def inside_box(p, c, shrink=0.0):
    q = p - c.centre
    local = c.axes @ q
    return bool(np.all(np.abs(local) < c.half - shrink))


# ---- holes ------------------------------------------------------------------------------------------------------------------------------

def quad_table(faces):
    v1 = np.array([f[0][1] for f in faces])
    e1 = np.array([f[0][0] - f[0][1] for f in faces])
    e2 = np.array([f[0][2] - f[0][1] for f in faces])
    n = np.cross(e1, e2)
    nn = np.linalg.norm(n, axis=1)
    keep = nn > 1e-10
    v1, e1, e2, n = v1[keep], e1[keep], e2[keep], n[keep] / nn[keep, None]
    # the dual basis of (e1, e2) in the face's plane: a = (p - v1) . g1, b = (p - v1) . g2
    g11 = np.einsum("ij,ij->i", e1, e1)
    g22 = np.einsum("ij,ij->i", e2, e2)
    g12 = np.einsum("ij,ij->i", e1, e2)
    det = g11 * g22 - g12 * g12
    det[np.abs(det) < 1e-14] = 1e-14
    g1 = (e1 * g22[:, None] - e2 * g12[:, None]) / det[:, None]
    g2 = (e2 * g11[:, None] - e1 * g12[:, None]) / det[:, None]
    idx = np.nonzero(keep)[0]
    return v1, n, g1, g2, idx


def cast(table, origins, dirs, far=40.0, batch=256):
    """The nearest face each ray meets (its distance, its face index; inf and -1: none)."""
    v1, n, g1, g2, idx = table
    best_t = np.full(len(origins), np.inf)
    best_f = np.full(len(origins), -1)
    for s in range(0, len(origins), batch):
        o = origins[s:s + batch]
        d = dirs[s:s + batch]
        dn = d @ n.T  # R x F
        w = v1[None, :, :] - o[:, None, :]
        num = np.einsum("rfk,fk->rf", w, n)
        with np.errstate(divide="ignore", invalid="ignore"):
            t = num / dn
        ok = (np.abs(dn) > 1e-9) & (t > 1e-4) & (t < far)
        p = o[:, None, :] + t[:, :, None] * d[:, None, :]
        q = p - v1[None, :, :]
        a = np.einsum("rfk,fk->rf", q, g1)
        b = np.einsum("rfk,fk->rf", q, g2)
        ok &= (a >= -1e-5) & (a <= 1 + 1e-5) & (b >= -1e-5) & (b <= 1 + 1e-5)
        t = np.where(ok, t, np.inf)
        j = np.argmin(t, axis=1)
        tt = t[np.arange(len(o)), j]
        best_t[s:s + batch] = tt
        best_f[s:s + batch] = np.where(np.isfinite(tt), idx[j], -1)
    return best_t, best_f


def holes(ship, faces, definition):
    """Rays from her insides below the main deck that leave her without meeting a face: [(floor, from, way)]. Her floors are her
    definition's floor solids (their tops); her insides the points over every floor under her highest, at a body's knees, chest and
    eyes, roofed (a ray straight up meets her within 6 blocks)."""
    floors = []
    for sd in definition.get("solids", []):
        if "floor" in sd["id"].split("/")[-1]:
            c, h = sd["center"], sd["half"]
            floors.append((c[1] + h[1], c, h, sd.get("rotation_xyz", [0, 0, 0])))
    if not floors:
        return []
    main = max(f[0] for f in floors)
    table = quad_table(faces)
    results = []
    angles = np.radians(np.arange(0, 360, 4))
    for top, c, h, rot in floors:
        if top > main - 0.5 or any(abs(r) > 1e-3 for r in rot):
            continue
        xs = np.arange(c[0] - h[0] + 0.25, c[0] + h[0], 0.5)
        zs = np.arange(c[2] - h[2] + 0.25, c[2] + h[2], 0.5)
        pts = np.array([[x, top, z] for x in xs for z in zs])
        if len(pts) == 0:
            continue
        up_t, _ = cast(table, pts + [0.0, 0.05, 0.0], np.tile([0.0, 1.0, 0.0], (len(pts), 1)), far=6.0)
        pts = pts[np.isfinite(up_t) & (up_t > 1.0)]
        for hgt in (0.5, 1.2, 1.62):
            o = np.repeat(pts + np.array([0.0, hgt, 0.0]), len(angles), axis=0)
            for tilt in (0.0, 0.3, -0.3):
                d = np.tile(np.c_[np.sin(angles), np.full(len(angles), tilt), -np.cos(angles)], (len(pts), 1))
                d /= np.linalg.norm(d, axis=1)[:, None]
                t, _ = cast(table, o, d, far=40.0)
                for k in np.nonzero(~np.isfinite(t))[0]:
                    results.append((round(top, 2), o[k], d[k]))
    return results


def leak_exit(o, d, cubes_hull_lo, cubes_hull_hi):
    """Where a leaking ray leaves her bounds (the first point past her model's box, stepped back to her skin's reach)."""
    t_exit = np.inf
    for k in range(3):
        if abs(d[k]) > 1e-9:
            for bound in (cubes_hull_lo[k], cubes_hull_hi[k]):
                t = (bound - o[k]) / d[k]
                if t > 0:
                    t_exit = min(t_exit, t)
    return o + d * min(t_exit, 40.0)


# ---- fighting faces --------------------------------------------------------------------------------------------------------------------

def polygon_clip(subject, clip):
    """Sutherland-Hodgman: the part of convex polygon {@code subject} inside convex {@code clip} (2D, counter-clockwise)."""
    out = subject
    n = len(clip)
    for i in range(n):
        a, b = clip[i], clip[(i + 1) % n]
        inp = out
        out = []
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
    if len(poly) < 3:
        return 0.0
    s = 0.0
    for i in range(len(poly)):
        x0, y0 = poly[i]
        x1, y1 = poly[(i + 1) % len(poly)]
        s += x0 * y1 - x1 * y0
    return s / 2


def ccw(poly):
    return poly if area(poly) >= 0 else poly[::-1]


def fighting(faces, cubes_by_label, solid_check):
    """Pairs of faces of different cubes in one plane over the same place: [(area, label a, label b, centre)]."""
    groups = {}
    keyed = []
    for i, (q, uvs, n, lab) in enumerate(faces):
        nn = n.copy()
        # one key for both sides: the normal turned so its largest component is positive
        k = np.argmax(np.abs(nn))
        if nn[k] < 0:
            nn = -nn
        d = float(nn @ q.mean(axis=0))
        key = (round(nn[0], 3), round(nn[1], 3), round(nn[2], 3), round(d / PLANE_EPS))
        keyed.append((key, nn, d))
        groups.setdefault(key, []).append(i)
    out = []
    seen = set()
    for key, members in groups.items():
        # neighbours in d (the plane eps straddles two keys)
        near = list(members)
        for dd in (-1, 1):
            near += groups.get((key[0], key[1], key[2], key[3] + dd), [])
        if len(near) < 2:
            continue
        for ii in range(len(members)):
            i = members[ii]
            qi, _, ni, li = faces[i]
            nn = keyed[i][1]
            # the plane's own axes
            ref = np.array([1.0, 0, 0]) if abs(nn[0]) < 0.9 else np.array([0, 1.0, 0])
            u = np.cross(nn, ref)
            u /= np.linalg.norm(u)
            v = np.cross(nn, u)
            pi = ccw([(float(p @ u), float(p @ v)) for p in qi])
            for j in near:
                if j == i or (min(i, j), max(i, j)) in seen:
                    continue
                qj, _, nj, lj = faces[j]
                if li.split(".")[0] == lj.split(".")[0]:
                    continue  # one cube's own faces
                if abs(abs(float(nj @ nn)) - 1.0) > 1e-4 or abs(keyed[j][2] - keyed[i][2]) > PLANE_EPS:
                    continue
                if float(nj @ ni) < 0:
                    continue  # facing apart: each one's front is the other's inside (a thin sheet's two sides are one cube's)
                seen.add((min(i, j), max(i, j)))
                pj = ccw([(float(p @ u), float(p @ v)) for p in qj])
                inter = polygon_clip(pi, pj)
                a = abs(area(inter))
                if a < 0.002:
                    continue
                cx = sum(p[0] for p in inter) / len(inter)
                cy = sum(p[1] for p in inter) / len(inter)
                centre = nn * keyed[i][2] + u * cx + v * cy
                # drawn: its front open (not inside any cube, the two's own included)
                if solid_check(centre + ni * 0.01, ()):
                    continue
                out.append((a, li, lj, centre))
    return out


# ---- the audit -------------------------------------------------------------------------------------------------------------------------

def audit(ship, furniture="", quiet=False):
    state = [30, 0.5, 1, 0, 0, 0, 0, 100]
    pose, _, points, hidden = fv.dump(ship, state, "", "working", "", furniture)
    geo, _ = fv.pack(ship)
    import zipfile
    with zipfile.ZipFile(fv.jar()) as z:
        definition = json.loads(z.read(f"data/hexpiece/ships/{ship}.json"))
    faces = de.uv_faces(geo, pose, hidden)
    pieces = getattr(fv.dump, "pieces", [])
    ffaces = de.furniture_uv_faces(pieces)[0] if pieces else []
    cubes = cubes_of(geo, pose, hidden)
    by_label = {c.name: c for c in cubes}
    report = {"ship": ship, "holes": [], "fighting": [], "pokes": [], "floating": [], "furniture": []}

    # buried: a point inside a cube other than the two
    def solid(p, skip):
        names = {s.split(".")[0] for s in skip}
        for c in cubes:
            if c.name in names:
                continue
            if np.all(p > c.lo - 1e-6) and np.all(p < c.hi + 1e-6) and inside_box(p, c, 0.0):
                return True
        return False

    # fighting faces (sails and flags are cloth: their two sheets are drawn apart on purpose? no: checked as all)
    for a, la, lb, centre in sorted(fighting(faces, by_label, solid), key=lambda r: -r[0]):
        report["fighting"].append({"area": round(a, 4), "a": la, "b": lb, "at": [round(x, 3) for x in centre]})

    # pokes: a part's cube partly in a wall of her rooms
    walls = [c for c in cubes if c.bone in ("room_partitions", "crew_quarters", "cargo_hold") or c.bone.startswith("picture_rail")]
    others = [c for c in cubes if c.bone not in ("room_partitions", "crew_quarters", "cargo_hold")]
    for w in walls:
        for c in others:
            if np.any(c.hi < w.lo - 1e-4) or np.any(c.lo > w.hi + 1e-4):
                continue
            hit, depth = sat_overlap(w, c, -1e-4)
            if not hit:
                continue
            # wholly inside the wall: hidden; through it both ways (a beam across): meant; partly: a poke
            corners_in = sum(inside_box(p, w, -1e-4) for p in c.pts)
            if corners_in == 8:
                continue
            report["pokes"].append({"wall": w.name, "part": c.name, "depth": round(depth, 3), "corners_inside": int(corners_in),
                                    "at": [round(x, 3) for x in c.centre]})

    # floating: a cube touching no other
    for c in cubes:
        touching = False
        for o in cubes:
            if o is c or np.any(o.hi < c.lo - TOUCH) or np.any(o.lo > c.hi + TOUCH):
                continue
            if sat_overlap(c, o, TOUCH)[0]:
                touching = True
                break
        if not touching:
            report["floating"].append({"cube": c.name, "at": [round(x, 3) for x in c.centre], "size": [round(x, 3) for x in c.size]})

    # holes
    allp = np.concatenate([f[0] for f in faces])
    lo, hi = allp.min(axis=0), allp.max(axis=0)
    leaks = holes(ship, faces, definition) if HOLES else []
    if SEEN:
        for top, eye, yaw, n, way in holes_seen(ship, faces, definition):
            report["holes"].append({"floor": top, "eye": eye, "yaw": yaw, "pixels": n, "way": way})
    clusters = {}
    table_all = quad_table(faces)
    for fy, o, d in leaks:
        # where it left her: the last of her faces it would have met, were it a little to either side (her skin's gap)
        e = leak_exit(o, d, lo, hi)
        key = (fy, round(e[0]), round(e[1] * 2) / 2, round(e[2]))
        clusters.setdefault(key, []).append((o, d, e))
    for key, rays in sorted(clusters.items(), key=lambda kv: -len(kv[1])):
        o, d, e = rays[0]
        report["holes"].append({"floor": key[0], "leaves_at": [round(x, 2) for x in e], "from": [round(x, 2) for x in o],
                                "rays": len(rays), "way": [round(x, 3) for x in d]})

    # furniture off its wall: a wall piece (its socket's kind is a wall's) whose back is not against a face of hers
    if ffaces:
        table = de and quad_table(faces)
        for socket, piece, g, pos, yaw in pieces:
            mine = [f for f in ffaces if f[3].startswith(f"furniture:{socket}:{piece}:")]
            if not mine:
                continue
            pts = np.concatenate([f[0] for f in mine])
            centre = (pts.min(axis=0) + pts.max(axis=0)) / 2
            best = (np.inf, None)
            for ang in range(0, 360, 15):
                a = np.radians(ang)
                d = np.array([np.sin(a), 0.0, -np.cos(a)])
                t, _ = cast(table, centre[None, :], d[None, :], far=6.0)
                # the piece's own reach that way
                reach = float(np.max((pts - centre) @ d))
                gap = float(t[0]) - reach
                if gap < best[0]:
                    best = (gap, ang)
            report["furniture"].append({"socket": socket, "piece": piece, "gap": round(best[0], 3), "toward": best[1],
                                        "at": [round(x, 3) for x in centre]})
    if not quiet:
        print(f"== {ship}: {len(report['holes'])} holes, {len(report['fighting'])} fighting, {len(report['pokes'])} pokes, "
              f"{len(report['floating'])} floating, furniture {len(report['furniture'])}")
    return report


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    opts = dict(a[2:].split("=", 1) for a in sys.argv[1:] if a.startswith("--") and "=" in a)
    ships = args or list(SHIPS)
    reports = [audit(s, opts.get("furniture", ""), "quiet" in sys.argv) for s in ships]
    if "json" in opts:
        with open(opts["json"], "w") as h:
            json.dump(reports, h, indent=1, default=float)
    for r in reports:
        for kind in ("holes", "fighting", "pokes", "floating", "furniture"):
            items = r[kind]
            if kind == "furniture":
                items = [i for i in items if i["gap"] > 0.05]
            for it in items[:12]:
                print(f"  {r['ship']} {kind}: {it}")



# ---- holes, as a player sees them --------------------------------------------------------------------------------------------------------

def label_render(faces, cam, table=None):
    """Only which face each pixel shows (-1 the sky, -2 the sea): her faces culled to those in front of the camera first."""
    quads = np.array([f[0] for f in faces])  # F x 4 x 3
    cp = (quads - cam.eye) @ cam.rot.T
    front = (cp[:, :, 2] < -cam.near).any(axis=1)
    # inside the view's cone (generously)
    zc = np.minimum(-cp[:, :, 2], 1e9)
    with np.errstate(divide="ignore", invalid="ignore"):
        sx = cp[:, :, 0] / np.maximum(zc, 1e-3) * cam.focal
        sy = cp[:, :, 1] / np.maximum(zc, 1e-3) * cam.focal
    beside = (cp[:, :, 2] > -cam.near).any(axis=1)
    off = ((sx.max(axis=1) < -cam.w) | (sx.min(axis=1) > cam.w) | (sy.max(axis=1) < -cam.h) | (sy.min(axis=1) > cam.h)) & ~beside
    keep = np.nonzero(front & ~off)[0]
    sub = [faces[i] for i in keep]
    blank = np.zeros((1, 1, 3), np.float32)
    # no sea: she sits in it, its plane through her hold; a gap in her below the waterline shows nothing (-1) as one above it does
    img, label = de.render([(q, np.zeros((4, 2)), n, l) for q, _, n, l in sub], cam, blank, sea=False)
    mapped = np.where(label >= 0, keep[np.clip(label, 0, None)], label)
    return mapped


def holes_seen(ship, faces, definition, step=2.0, size=(200, 130), fov=100):
    """Points on her floors under her highest, at a body's chest, looking all round: the pixels that show the sky or the sea within
    15 degrees of level (not up through a hatch): [(floor, eye, yaw, how many pixels, a pixel's way)]."""
    floors = []
    for sd in definition.get("solids", []):
        if "floor" in sd["id"].split("/")[-1]:
            c, h = sd["center"], sd["half"]
            floors.append((c[1] + h[1], c, h, sd.get("rotation_xyz", [0, 0, 0])))
    if not floors:
        return []
    main = max(f[0] for f in floors)
    table = quad_table(faces)
    seen = []
    points = set()
    for top, c, h, rot in floors:
        if top > main - 0.5 or any(abs(r) > 1e-3 for r in rot):
            continue
        for x in np.arange(c[0] - h[0] + step / 2, c[0] + h[0], step):
            for z in np.arange(c[2] - h[2] + step / 2, c[2] + h[2], step):
                points.add((round(x, 2), round(top, 2), round(z, 2)))
    w, hh = size
    ys, xs = np.mgrid[0:hh, 0:w]
    for x, top, z in sorted(points):
        eye = np.array([x, top + 1.2, z])
        up_t, _ = cast(table, eye[None, :], np.array([[0.0, 1.0, 0.0]]), far=6.0)
        if not np.isfinite(up_t[0]):
            continue  # under the open sky (a hatch)
        for yaw in (0, 90, 180, 270):
            cam = de.Camera(eye, yaw, 0, fov, w, hh)
            label = label_render(faces, cam)
            # each pixel's way, its elevation
            vy = (hh / 2 - (ys + 0.5)) / cam.focal
            vx = ((xs + 0.5) - w / 2) / cam.focal
            elev = np.degrees(np.arctan2(vy, np.sqrt(1 + vx * vx)))
            bad = (label == -1) & (np.abs(elev) < 15)
            # 5.1.8: a pixel looking up that leaves her through her main deck's own footprint went out of a hatch or a grating (the sky
            # through her deck, as built), not through a wall
            ways = np.einsum("ij,hwj->hwi", cam.rot.T, np.stack([vx, vy, -np.ones_like(vx)], axis=-1))
            rising = ways[..., 1] > 1e-6
            t = np.where(rising, (main - eye[1]) / np.where(rising, ways[..., 1], 1.0), np.inf)
            px = eye[0] + t * ways[..., 0]
            pz = eye[2] + t * ways[..., 2]
            # (her deck's footprint row by row: at that z, between the outermost of her main floors there: a hatch is a gap in them)
            lo = np.full(px.shape, np.inf)
            hi = np.full(px.shape, -np.inf)
            for ftop, fc, fh, frot in floors:
                if abs(ftop - main) < 0.5:
                    inz = np.abs(pz - fc[2]) <= fh[2] + 0.05
                    lo = np.where(inz, np.minimum(lo, fc[0] - fh[0]), lo)
                    hi = np.where(inz, np.maximum(hi, fc[0] + fh[0]), hi)
            bad &= ~(rising & (px >= lo) & (px <= hi))
            n = int(bad.sum())
            if n:
                yy, xx = np.argwhere(bad)[len(np.argwhere(bad)) // 2]
                d = cam.rot.T @ np.array([vx[yy, xx], vy[yy, xx], -1.0])
                seen.append((top, [round(v, 2) for v in eye], yaw, n, [round(v, 3) for v in d / np.linalg.norm(d)]))
    return seen


if __name__ == "__main__":
    main()
