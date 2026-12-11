#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.9.4: the owner's Marine Longarm (input/rifle/Marine_Longarm.blend) baked for the game as the flintlock is (tools/gun_bake.py): an
OBJ under art/gun/ that tools/katana_mesh.py packs into the jar, its materials' toon ramps rows of the guns' one atlas (art/gun/gun.png).
Blender is not in the cloud sessions (nor its Python module), so the .blend is read by tools/blend_read.py and Blender's own steps are
done here: the stock's Subdivision Surface (Catmull-Clark, its two levels), the curves' round bevels swept as tubes with filled caps,
every part decimated by quadric edge collapse to a game's budget, the normals smoothed up to SMOOTH_ANGLE (the owner's sharp edges kept).

The model: every part under "Longarm • grip pivot": the swept walnut stock and fore-end, the satin silver barrel and its six bands, the
dark muzzle face, the lock plate (its silver face and shadow rim), the three lock medallions and their centres, the flint ornament, the
guard bow (pale brass), the raised curl, the forward accent and the trigger (curves). The engraved plate border, a hairline
(bevel radius 0.0045), is left out: thinner than a tenth of a pixel in the hand.

Frame (model px), the flintlock's: the grip's pivot at the origin, the barrel forward along -z (Blender's +x, the muzzle), up +y (Blender
+z), right +x (Blender +y), PX_PER_UNIT px a Blender unit (the rifle 5.9 units, about 35 px: 1.55 blocks at gun/Gun.SCALE). The look:
each material's toon ramp (ROWS, RAMPS: the owner's Principled colours stepped as the flintlock's ramps step) in the atlas; each corner
takes the stop its normal would light under KEY.

Usage: python3 tools/rifle_bake.py        (writes art/gun/longarm.obj and art/gun/gun.png; moves the flintlock's and the ball's rows)
"""
import heapq
import math
import os
import struct
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from blend_read import Blend  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BLEND = os.path.join(ROOT, "input", "rifle", "Marine_Longarm.blend")
OUT = os.path.join(ROOT, "art", "gun")
PIVOT_NAME = "Longarm • grip pivot"
PX_PER_UNIT = 6.0
KEY = np.array([-0.35, 0.55, 0.75])
KEY = KEY / np.linalg.norm(KEY)
ATLAS = 64
SMOOTH_ANGLE = 42.0
# the budget (triangles) of each part once decimated; parts not named keep TRI_SMALL; curves are swept at CURVE_SIDES round
BUDGET = {"Stock • swept walnut grip and fore-end": 1300, "Silver barrel": 520, "Dark muzzle face": 40,
          "Lock plate • silver face": 70, "Lock plate • shadow rim": 70}
TRI_BAND = 64
TRI_SMALL = 36
CURVE_SIDES = 6
CURVE_STEPS = 4
CURVE_LEAST = 0.012
SUBDIVISIONS = 2

# the flintlock's rows (tools/gun_bake.py: its materials' ramps, kept as they are), then the rifle's
FLINTLOCK_ROWS = ["Cel • chestnut", "Cel • lemon brass", "Cel • round shot", "Front rim • reflected sky", "Ink • sepia",
                  "Muzzle • inner shadow", "Wood grain ink"]
RIFLE_ROWS = ["Honey walnut", "Satin silver", "Polished silver edge", "Pale brass", "Graphite accents", "Longarm • bore"]
ROWS = FLINTLOCK_ROWS + RIFLE_ROWS
# the flintlock's ramps' stops (u from unlit to lit), the owner's cel steps; each rifle material's colours at them (sRGB): the owner's
# Principled base colour the lit stop, the shadows under it, the metals' highlights toward white
STOPS = [0.0, 0.125, 0.19, 0.52, 0.82, 0.92]
RAMPS = {
    "Honey walnut": [(86, 58, 34), (103, 70, 41), (129, 88, 52), (156, 108, 64), (173, 121, 72), (186, 131, 79)],
    "Satin silver": [(70, 77, 86), (90, 97, 106), (122, 129, 138), (168, 175, 182), (204, 209, 214), (236, 239, 242)],
    "Polished silver edge": [(94, 100, 108), (118, 124, 132), (158, 165, 172), (210, 216, 221), (236, 240, 243), (255, 255, 255)],
    "Pale brass": [(96, 70, 38), (118, 88, 49), (156, 119, 69), (204, 164, 104), (226, 194, 138), (244, 225, 182)],
    "Graphite accents": [(30, 31, 34), (38, 39, 42), (52, 53, 57), (72, 74, 78), (100, 102, 107), (130, 133, 139)],
    "Longarm • bore": [(14, 12, 14)] * 6,
}


# ------------------------------------------------------------------------------------------------------------------------ reading
def layer(b, me, cd, name):
    off = b.get(me, cd)
    tot = b.get(None, "totlayer", at=off, type_name="CustomData")
    blk = b.deref(b.get(None, "layers", at=off, type_name="CustomData"))
    size = b.tlen[b.types.index("CustomDataLayer")]
    for i in range(tot):
        at = blk["at"] + i * size
        if b.get(None, "name", at=at, type_name="CustomDataLayer") == name:
            return b.get(None, "data", at=at, type_name="CustomDataLayer")
    return None


def material(b, ob, data):
    """The first material slot's name: the object's own if it links one, else its data's."""
    def first(owner):
        mats = b.get(owner, "mat")
        if not mats:
            return None
        blk = b.deref(mats)
        if blk is None:
            return None
        ptr = struct.unpack_from(b.end + "Q", b.data, blk["at"])[0]
        ma = b.deref(ptr)
        return b.get(ma, "id.name")[2:] if ma else None
    bits = b.get(ob, "matbits")
    if bits and b.deref(bits) and b.data[b.deref(bits)["at"]]:
        own = first(ob)
        if own:
            return own
    return first(data)


def euler(rot):
    x, y, z = rot
    cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
    rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
    ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return rz @ ry @ rx


def local(b, ob):
    m = np.eye(4)
    m[:3, :3] = euler(b.get(ob, "rot")) @ np.diag(b.get(ob, "size"))
    m[:3, 3] = b.get(ob, "loc")
    return m


def world(b, ob):
    """The object's matrix in the world: its parent's, the parent inverse kept at parenting, its own (rotation mode XYZ)."""
    parent = b.deref(b.get(ob, "parent"))
    if parent is None:
        return local(b, ob)
    inv = np.array(b.get(ob, "parentinv")).reshape(4, 4).T
    return world(b, parent) @ inv @ local(b, ob)


def mesh_of(b, me):
    """(vertices n x 3, polygons [[i...]], sharp per polygon) of a Mesh block."""
    nv, npoly, nloop = b.get(me, "totvert"), b.get(me, "totpoly"), b.get(me, "totloop")
    verts = np.array(b.array(layer(b, me, "vdata", "position"), "3f", nv), dtype=float)
    offsets = [v[0] for v in b.array(b.get(me, "poly_offset_indices"), "i", npoly + 1)]
    corners = [v[0] for v in b.array(layer(b, me, "ldata", ".corner_vert"), "i", nloop)]
    polys = [corners[offsets[i]:offsets[i + 1]] for i in range(npoly)]
    sharp_ptr = layer(b, me, "pdata", "sharp_face")
    sharp = [bool(v[0]) for v in b.array(sharp_ptr, "B", npoly)] if sharp_ptr else [False] * npoly
    return verts, polys, sharp


# ------------------------------------------------------------------------------------------------------------------ subdivision
def catmull_clark(verts, polys):
    """One Catmull-Clark step (Blender's Subdivision Surface, boundaries smoothed): quads only after it."""
    verts = [np.array(v) for v in verts]
    face_pts = [sum(verts[i] for i in p) / len(p) for p in polys]
    edge_faces = {}
    for fi, p in enumerate(polys):
        for k in range(len(p)):
            e = (min(p[k], p[(k + 1) % len(p)]), max(p[k], p[(k + 1) % len(p)]))
            edge_faces.setdefault(e, []).append(fi)
    edge_pt = {}
    for e, fs in edge_faces.items():
        a, c = verts[e[0]], verts[e[1]]
        if len(fs) == 2:
            edge_pt[e] = (a + c + face_pts[fs[0]] + face_pts[fs[1]]) / 4.0
        else:
            edge_pt[e] = (a + c) / 2.0
    v_faces = [[] for _ in verts]
    v_edges = [[] for _ in verts]
    for fi, p in enumerate(polys):
        for i in p:
            v_faces[i].append(fi)
    for e in edge_faces:
        v_edges[e[0]].append(e)
        v_edges[e[1]].append(e)
    new_verts = []
    for i, p0 in enumerate(verts):
        boundary = [e for e in v_edges[i] if len(edge_faces[e]) == 1]
        if boundary:
            if len(boundary) == 2:
                others = [verts[e[0] if e[1] == i else e[1]] for e in boundary]
                new_verts.append(0.75 * p0 + 0.125 * (others[0] + others[1]))
            else:
                new_verts.append(p0)
            continue
        n = len(v_edges[i])
        if n < 3:
            new_verts.append(p0)
            continue
        f = sum(face_pts[fi] for fi in v_faces[i]) / len(v_faces[i])
        r = sum((verts[e[0]] + verts[e[1]]) / 2.0 for e in v_edges[i]) / n
        new_verts.append((f + 2.0 * r + (n - 3.0) * p0) / n)
    base = len(new_verts)
    edge_index = {}
    for e, pt in edge_pt.items():
        edge_index[e] = len(new_verts)
        new_verts.append(pt)
    face_index = []
    for pt in face_pts:
        face_index.append(len(new_verts))
        new_verts.append(pt)
    quads = []
    for fi, p in enumerate(polys):
        k = len(p)
        for j in range(k):
            a, prev, nxt = p[j], p[j - 1], p[(j + 1) % k]
            quads.append([a, edge_index[(min(a, nxt), max(a, nxt))], face_index[fi], edge_index[(min(prev, a), max(prev, a))]])
    assert base == len(verts)
    return np.array(new_verts), quads


# --------------------------------------------------------------------------------------------------------------------- triangles
def triangulate(polys):
    tris = []
    for p in polys:
        for k in range(1, len(p) - 1):
            tris.append([p[0], p[k], p[k + 1]])
    return tris


def weld(verts, tris, eps=1e-6):
    """Coincident vertices made one (a mesh's split seams), degenerate triangles dropped."""
    keys = {}
    remap = []
    out = []
    for v in verts:
        key = tuple(np.round(np.asarray(v) / eps).astype(np.int64))
        if key not in keys:
            keys[key] = len(out)
            out.append(np.asarray(v, dtype=float))
        remap.append(keys[key])
    tris2 = []
    for t in tris:
        a, b, c = (remap[i] for i in t)
        if a != b and b != c and a != c:
            tris2.append([a, b, c])
    return np.array(out), tris2


def decimate(verts, tris, target):
    """Quadric edge collapse (Garland and Heckbert) down to about target triangles: boundaries held by their own planes, no collapse
    that flips a face or pinches the surface (the link condition)."""
    if len(tris) <= target:
        return np.array(verts), [list(t) for t in tris]
    V = [np.array(v, dtype=float) for v in verts]
    F = [list(t) for t in tris]
    alive = [True] * len(F)
    vf = [set() for _ in V]
    for fi, t in enumerate(F):
        for i in t:
            vf[i].add(fi)
    Q = [np.zeros((4, 4)) for _ in V]

    def plane(t):
        a, b, c = V[t[0]], V[t[1]], V[t[2]]
        n = np.cross(b - a, c - a)
        ln = np.linalg.norm(n)
        if ln < 1e-14:
            return None, 0.0
        n = n / ln
        return np.append(n, -n @ a), ln * 0.5

    for t in F:
        p, area = plane(t)
        if p is not None:
            k = np.outer(p, p) * max(area, 1e-9)
            for i in t:
                Q[i] += k
    edges = {}
    for fi, t in enumerate(F):
        for k in range(3):
            e = (min(t[k], t[(k + 1) % 3]), max(t[k], t[(k + 1) % 3]))
            edges.setdefault(e, []).append(fi)
    for (u, v), fs in edges.items():
        if len(fs) == 1:
            t = F[fs[0]]
            p, _ = plane(t)
            if p is None:
                continue
            d = V[v] - V[u]
            n = np.cross(d, p[:3])
            ln = np.linalg.norm(n)
            if ln < 1e-14:
                continue
            n /= ln
            bp = np.append(n, -n @ V[u])
            k = np.outer(bp, bp) * 50.0 * float(d @ d)
            Q[u] += k
            Q[v] += k
    version = [0] * len(V)
    removed = [False] * len(V)

    def best(u, v):
        q = Q[u] + Q[v]
        a = q[:3, :3]
        rhs = -q[:3, 3]
        mid = (V[u] + V[v]) / 2.0
        cands = [V[u], V[v], mid]
        try:
            if abs(np.linalg.det(a)) > 1e-12:
                x = np.linalg.solve(a, rhs)
                if np.linalg.norm(x - mid) < 1.5 * np.linalg.norm(V[u] - V[v]) + 1e-9:
                    cands.insert(0, x)
        except np.linalg.LinAlgError:
            pass
        bestc, bestp = None, None
        for x in cands:
            h = np.append(x, 1.0)
            c = float(h @ q @ h)
            if bestc is None or c < bestc - 1e-15:
                bestc, bestp = c, x
        return bestc, bestp

    heap = []
    for (u, v) in edges:
        c, p = best(u, v)
        heapq.heappush(heap, (c, u, v, version[u], version[v]))
    count = len(F)
    while count > target and heap:
        c, u, v, vu, vv = heapq.heappop(heap)
        if removed[u] or removed[v] or version[u] != vu or version[v] != vv:
            continue
        shared = vf[u] & vf[v]
        if not shared:
            continue
        # the link condition: the neighbours both share are only those of the faces on the edge
        nu = {i for fi in vf[u] for i in F[fi]} - {u}
        nv = {i for fi in vf[v] for i in F[fi]} - {v}
        opp = {i for fi in shared for i in F[fi]} - {u, v}
        if (nu & nv) != opp:
            continue
        _, p = best(u, v)
        ok = True
        for fi in (vf[u] | vf[v]) - shared:
            t = F[fi]
            old = [V[i] for i in t]
            new = [p if i in (u, v) else V[i] for i in t]
            n0 = np.cross(old[1] - old[0], old[2] - old[0])
            n1 = np.cross(new[1] - new[0], new[2] - new[0])
            l0, l1 = np.linalg.norm(n0), np.linalg.norm(n1)
            if l1 < 1e-14 or (l0 > 1e-14 and float(n0 @ n1) / (l0 * l1) < 0.25):
                ok = False
                break
        if not ok:
            continue
        for fi in shared:
            alive[fi] = False
            count -= 1
            for i in F[fi]:
                vf[i].discard(fi)
        for fi in list(vf[v]):
            F[fi] = [u if i == v else i for i in F[fi]]
            vf[u].add(fi)
        vf[v] = set()
        removed[v] = True
        V[u] = p
        Q[u] = Q[u] + Q[v]
        version[u] += 1
        for w in {i for fi in vf[u] for i in F[fi]} - {u}:
            c2, _ = best(min(u, w), max(u, w))
            heapq.heappush(heap, (c2, min(u, w), max(u, w), version[min(u, w)], version[max(u, w)]))
    keep = [fi for fi in range(len(F)) if alive[fi]]
    used = sorted({i for fi in keep for i in F[fi]})
    index = {i: k for k, i in enumerate(used)}
    return np.array([V[i] for i in used]), [[index[i] for i in F[fi]] for fi in keep]


# ------------------------------------------------------------------------------------------------------------------------ curves
def bezier_points(b, nu):
    size = b.tlen[b.types.index("BezTriple")]
    blk = b.deref(b.get(nu, "bezt"))
    pts = []
    for i in range(b.get(nu, "pntsu")):
        v = b.get(None, "vec", at=blk["at"] + i * size, type_name="BezTriple")
        r = b.get(None, "radius", at=blk["at"] + i * size, type_name="BezTriple")
        pts.append((np.array(v[0:3]), np.array(v[3:6]), np.array(v[6:9]), r))
    return pts


def tube(b, cu, matrix):
    """A curve's round bevel (radius ext2) swept along its Bézier splines, CURVE_SIDES round, the ends capped: (verts, tris)."""
    radius = b.get(cu, "ext2")
    verts, tris = [], []
    for nu in b.listbase(cu, "nurb", "Nurb"):
        if b.get(nu, "type") != 1:
            continue
        pts = bezier_points(b, nu)
        path, rad = [], []
        for seg, ((h0, p0, o0, r0), (i1, p1, h1, r1)) in enumerate(zip(pts, pts[1:])):
            for k in range(CURVE_STEPS + (1 if seg == len(pts) - 2 else 0)):
                t = k / CURVE_STEPS
                s = 1 - t
                path.append(s ** 3 * p0 + 3 * s * s * t * o0 + 3 * s * t * t * i1 + t ** 3 * p1)
                rad.append(radius * (r0 + (r1 - r0) * t))
        path = [(matrix @ np.append(p, 1.0))[:3] for p in path]
        n = len(path)
        tangents = []
        for k in range(n):
            d = path[min(n - 1, k + 1)] - path[max(0, k - 1)]
            tangents.append(d / (np.linalg.norm(d) or 1.0))
        # parallel transport: the ring's frame carried along without twisting
        ref = np.array([0.0, 0.0, 1.0]) if abs(tangents[0][2]) < 0.9 else np.array([1.0, 0.0, 0.0])
        nrm = np.cross(tangents[0], ref)
        nrm /= np.linalg.norm(nrm)
        first = len(verts)
        for k in range(n):
            if k:
                axis = np.cross(tangents[k - 1], tangents[k])
                la = np.linalg.norm(axis)
                if la > 1e-9:
                    axis /= la
                    ang = math.acos(max(-1.0, min(1.0, float(tangents[k - 1] @ tangents[k]))))
                    nrm = nrm * math.cos(ang) + np.cross(axis, nrm) * math.sin(ang) + axis * (axis @ nrm) * (1 - math.cos(ang))
                nrm = nrm - tangents[k] * (nrm @ tangents[k])
                nrm /= np.linalg.norm(nrm)
            bi = np.cross(tangents[k], nrm)
            for j in range(CURVE_SIDES):
                a = 2 * math.pi * j / CURVE_SIDES
                verts.append(path[k] + rad[k] * (math.cos(a) * nrm + math.sin(a) * bi))
        for k in range(n - 1):
            for j in range(CURVE_SIDES):
                a = first + k * CURVE_SIDES + j
                c = first + k * CURVE_SIDES + (j + 1) % CURVE_SIDES
                tris.append([a, c, c + CURVE_SIDES])
                tris.append([a, c + CURVE_SIDES, a + CURVE_SIDES])
        # the caps (Blender's Fill Caps)
        for end, flip in ((0, True), (n - 1, False)):
            centre = len(verts)
            verts.append(path[end])
            for j in range(CURVE_SIDES):
                a = first + end * CURVE_SIDES + j
                c = first + end * CURVE_SIDES + (j + 1) % CURVE_SIDES
                tris.append([centre, c, a] if flip else [centre, a, c])
    return np.array(verts), tris


# ----------------------------------------------------------------------------------------------------------------------- normals
def corner_normals(verts, tris):
    """Each corner's normal: the area-weighted normals of the faces round its vertex within SMOOTH_ANGLE of its own face's."""
    fn = []
    for t in tris:
        a, b, c = verts[t[0]], verts[t[1]], verts[t[2]]
        fn.append(np.cross(b - a, c - a))
    vf = [[] for _ in verts]
    for fi, t in enumerate(tris):
        for i in t:
            vf[i].append(fi)
    limit = math.cos(math.radians(SMOOTH_ANGLE))
    unit = [n / (np.linalg.norm(n) or 1.0) for n in fn]
    out = []
    for fi, t in enumerate(tris):
        row = []
        for i in t:
            s = np.zeros(3)
            for fj in vf[i]:
                if float(unit[fj] @ unit[fi]) >= limit:
                    s += fn[fj]
            ln = np.linalg.norm(s)
            row.append(s / ln if ln > 1e-12 else unit[fi])
        out.append(row)
    return out


# ------------------------------------------------------------------------------------------------------------------------- parts
def parts():
    """[(name, material, verts (world), tris)] of the rifle, each decimated to its budget."""
    b = Blend(BLEND)
    pivot_ob = next(ob for ob in b.blocks("OB") if b.get(ob, "id.name")[2:] == PIVOT_NAME)
    out = []
    for ob in b.blocks("OB"):
        name = b.get(ob, "id.name")[2:]
        parent = b.deref(b.get(ob, "parent"))
        if parent is None or parent["old"] != pivot_ob["old"]:
            continue
        data = b.deref(b.get(ob, "data"))
        m = world(b, ob)
        kind = b.type_of(data)
        if kind == "Mesh":
            verts, polys, _ = mesh_of(b, data)
            mods = [b.type_of(md) for md in b.listbase(ob, "modifiers", "ModifierData")]
            if "SubsurfModifierData" in mods:
                for _ in range(SUBDIVISIONS):
                    verts, polys = catmull_clark(verts, polys)
            verts = np.array([(m @ np.append(v, 1.0))[:3] for v in verts])
            verts, tris = weld(verts, triangulate(polys))
            budget = BUDGET.get(name, TRI_BAND if name.startswith("Silver band") else TRI_SMALL)
            verts, tris = decimate(verts, tris, budget)
            mat = material(b, ob, data) or "Graphite accents"
            if name == "Dark muzzle face":
                mat = "Longarm • bore"
            out.append((name, mat, verts, tris))
        elif kind == "Curve":
            if b.get(data, "ext2") < CURVE_LEAST:
                continue  # the engraved border: a hairline
            verts, tris = tube(b, data, m)
            out.append((name, material(b, ob, data) or "Graphite accents", verts, tris))
    pivot = world(b, pivot_ob)[:3, 3]
    return out, pivot


def to_game(p, pivot):
    """Blender (x the muzzle, y the lock's other side, z up) -> the guns' frame (px: forward -z, up +y, right +x)."""
    x, y, z = p[0] - pivot[0], p[1] - pivot[1], p[2] - pivot[2]
    return np.array([y, z, -x]) * PX_PER_UNIT


def write(all_parts, pivot):
    lines = ["# HexPiece 4.9.4: the owner's Marine Longarm (Marine_Longarm.blend) baked by tools/rifle_bake.py: model px, the grip's pivot "
             "at 0"]
    vs, vts, vns, faces = [], [], [], []
    for name, mat, verts, tris in sorted(all_parts, key=lambda p: ROWS.index(p[1])):
        row = ROWS.index(mat)
        game = [to_game(v, pivot) for v in verts]
        normals = corner_normals(game, tris)
        for t, ns in zip(tris, normals):
            idx = []
            for i, n in zip(t, ns):
                vs.append(game[i])
                vns.append(n)
                lit = float(np.clip(0.5 + 0.5 * float(n @ KEY), 0.0, 1.0))
                vts.append(((0.5 + lit * (ATLAS - 1.0)) / ATLAS * 0.98 + 0.01, 1.0 - (row + 0.5) / len(ROWS)))
                idx.append(len(vs))
            faces.append((mat, idx))
    for v in vs:
        lines.append(f"v {v[0]:.4f} {v[1]:.4f} {v[2]:.4f}")
    for t in vts:
        lines.append(f"vt {t[0]:.5f} {t[1]:.5f}")
    for n in vns:
        lines.append(f"vn {n[0]:.4f} {n[1]:.4f} {n[2]:.4f}")
    current = None
    for mat, idx in faces:
        group = "01_" + mat.replace(" • ", "_").replace(" ", "_").lower()
        if group != current:
            lines.append(f"g {group}")
            current = group
        lines.append("f " + " ".join(f"{i}/{i}/{i}" for i in idx))
    with open(os.path.join(OUT, "longarm.obj"), "w", encoding="utf-8") as h:
        h.write("\n".join(lines) + "\n")
    arr = np.array(vs)
    print(f"longarm: {len(faces)} triangles, x {arr[:, 0].min():.2f}..{arr[:, 0].max():.2f}, y {arr[:, 1].min():.2f}..{arr[:, 1].max():.2f}, "
          f"z {arr[:, 2].min():.2f}..{arr[:, 2].max():.2f} px")


def rows_of(path, count):
    """The atlas row of each vt of an OBJ baked for an atlas of count rows (None if one is not on a row's centre)."""
    out = []
    with open(path, encoding="utf-8") as h:
        for line in h:
            if line.startswith("vt "):
                v = float(line.split()[2])
                r = (1.0 - v) * count - 0.5
                if abs(r - round(r)) > 1e-3:
                    return None
                out.append(int(round(r)))
    return out


def move_rows(name):
    """An OBJ baked on the flintlock's atlas of FLINTLOCK_ROWS rows, its vts moved onto the same rows of ROWS (idempotent)."""
    path = os.path.join(OUT, name + ".obj")
    if rows_of(path, len(ROWS)) is not None and rows_of(path, len(FLINTLOCK_ROWS)) is None:
        return
    with open(path, encoding="utf-8") as h:
        text = h.read().splitlines()
    out = []
    for line in text:
        if line.startswith("vt "):
            _, u, v = line.split()[:3]
            r = int(round((1.0 - float(v)) * len(FLINTLOCK_ROWS) - 0.5))
            line = f"vt {u} {1.0 - (r + 0.5) / len(ROWS):.5f}"
        out.append(line)
    with open(path, "w", encoding="utf-8") as h:
        h.write("\n".join(out) + "\n")


def paint(old_count):
    """The atlas: the flintlock's rows as they were (read off the old atlas of old_count rows at their centres), then the rifle's
    ramps."""
    from PIL import Image
    path = os.path.join(OUT, "gun.png")
    old = Image.open(path).convert("RGBA")
    img = np.zeros((len(ROWS) * 4, ATLAS, 4), np.uint8)
    for r, mat in enumerate(ROWS):
        if mat in RAMPS:
            for x in range(ATLAS):
                t = x / (ATLAS - 1.0)
                colour = RAMPS[mat][0]
                for pos, col in zip(STOPS, RAMPS[mat]):
                    if t >= pos:
                        colour = col
                img[r * 4:(r + 1) * 4, x] = list(colour) + [255]
        else:
            y = int((r + 0.5) / old_count * old.size[1])
            for x in range(ATLAS):
                img[r * 4:(r + 1) * 4, x] = old.getpixel((x * old.size[0] // ATLAS, y))
    Image.fromarray(img, "RGBA").resize((ATLAS, ATLAS), Image.NEAREST).save(path)


def main():
    all_parts, pivot = parts()
    for name, mat, verts, tris in all_parts:
        print(f"  {name}: {mat}, {len(tris)} triangles")
    os.makedirs(OUT, exist_ok=True)
    write(all_parts, pivot)
    # the atlas's rows now: the flintlock's alone (as tools/gun_bake.py first baked it) or the rifle's after them (baked here before)
    flint = os.path.join(OUT, "flintlock.obj")
    old_count = len(FLINTLOCK_ROWS) if rows_of(flint, len(FLINTLOCK_ROWS)) is not None and rows_of(flint, len(ROWS)) is None else len(ROWS)
    paint(old_count)
    move_rows("flintlock")
    move_rows("lead_ball")


if __name__ == "__main__":
    main()
