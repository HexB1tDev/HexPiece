#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.3.4: a textured mesh reduced without smearing its painting (for tools/itsumade_bb_bake.py: the owner's Blockbench Itsumade, 140k faces,
cut to what a phone draws every frame).

Half-edge collapses by quadric error (Garland and Heckbert 1997): a vertex is folded into a neighbour that stays exactly where it is with
exactly its own uv, so the kept vertices carry the owner's own uvs and the texture is only stretched across bigger triangles, never moved.
A vertex on a seam (its corners at more than one uv or texture) never moves; one on the mesh's open edge only along that edge (penalty
planes keep the edge's line). A collapse that would flip or crush a face, or tear the surface (the link condition), is refused. What is
left is paired back into quads where two triangles make a flat convex one with no seam between them.

reduce(points, faces, target, tol) -> faces: points (n, 3); faces: [(corners [i, ...], attributes [(a, b, ...), ...], texture)],
triangles or quads, each corner's attributes its uv (or its colour: the bake gives the meshes that only sample flat colours their
colours); target: the faces to keep (as quads where they pair); tol: how far two corners' attributes may differ and still be one (a
seam beyond). Returns faces the same way (only the points it keeps are used).
"""
import heapq
import math

import numpy as np

SEAM_EPS = 1e-6
BOUNDARY_WEIGHT = 120.0
FLIP_DOT = 0.25


def triangulate(points, faces):
    tris = []
    for corners, uvs, tex in faces:
        if len(corners) == 3:
            tris.append((list(corners), [tuple(u) for u in uvs], tex))
        elif len(corners) == 4:
            p = [points[c] for c in corners]
            # split along the shorter diagonal
            if np.linalg.norm(p[0] - p[2]) <= np.linalg.norm(p[1] - p[3]):
                tris.append(([corners[0], corners[1], corners[2]], [tuple(uvs[0]), tuple(uvs[1]), tuple(uvs[2])], tex))
                tris.append(([corners[0], corners[2], corners[3]], [tuple(uvs[0]), tuple(uvs[2]), tuple(uvs[3])], tex))
            else:
                tris.append(([corners[0], corners[1], corners[3]], [tuple(uvs[0]), tuple(uvs[1]), tuple(uvs[3])], tex))
                tris.append(([corners[1], corners[2], corners[3]], [tuple(uvs[1]), tuple(uvs[2]), tuple(uvs[3])], tex))
    return tris


def plane_quadric(a, b, c):
    n = np.cross(b - a, c - a)
    area = np.linalg.norm(n)
    if area < 1e-14:
        return np.zeros((4, 4)), 0.0
    n = n / area
    d = -float(n @ a)
    p = np.array([n[0], n[1], n[2], d])
    return np.outer(p, p) * (area * 0.5), area * 0.5


def err(q, v):
    h = np.array([v[0], v[1], v[2], 1.0])
    return float(h @ q @ h)


def same(a, b, tol):
    return all(abs(x - y) <= tol for x, y in zip(a, b))


def reduce(points, faces, target, tol=SEAM_EPS):
    points = np.asarray(points, float)
    tris = triangulate(points, faces)
    if not tris:
        return []
    want_tris = target * 2
    n = len(points)
    corners = [list(t[0]) for t in tris]
    uvs = [list(t[1]) for t in tris]
    tex = [t[2] for t in tris]
    alive = [True] * len(tris)
    vfaces = [set() for _ in range(n)]
    for f, c in enumerate(corners):
        for v in c:
            vfaces[v].add(f)
    # seams: a vertex seen at attributes further apart than tol (or on two textures)
    seen = [[] for _ in range(n)]
    for f, c in enumerate(corners):
        for k, v in enumerate(c):
            seen[v].append((uvs[f][k], tex[f]))
    seam = [any(t != w[0][1] or not same(a, w[0][0], tol) for a, t in w) for w in seen]
    # the open edge
    edge_faces = {}
    for f, c in enumerate(corners):
        for k in range(3):
            e = (min(c[k], c[(k + 1) % 3]), max(c[k], c[(k + 1) % 3]))
            edge_faces.setdefault(e, []).append(f)
    boundary_edges = {e for e, fs in edge_faces.items() if len(fs) == 1}
    on_boundary = [0] * n
    for a, b in boundary_edges:
        on_boundary[a] += 1
        on_boundary[b] += 1
    # quadrics: the faces' planes, and planes standing on the open edges (keep their line)
    Q = [np.zeros((4, 4)) for _ in range(n)]
    for f, c in enumerate(corners):
        q, _ = plane_quadric(points[c[0]], points[c[1]], points[c[2]])
        for v in c:
            Q[v] += q
    for (a, b) in boundary_edges:
        f = edge_faces[(a, b)][0]
        c = corners[f]
        fn = np.cross(points[c[1]] - points[c[0]], points[c[2]] - points[c[0]])
        e = points[b] - points[a]
        m = np.cross(e, fn)
        ml = np.linalg.norm(m)
        if ml < 1e-12:
            continue
        m = m / ml
        d = -float(m @ points[a])
        p = np.array([m[0], m[1], m[2], d])
        q = np.outer(p, p) * BOUNDARY_WEIGHT * max(1e-6, float(e @ e))
        Q[a] += q
        Q[b] += q

    def neighbours(v):
        out = set()
        for f in vfaces[v]:
            out.update(corners[f])
        out.discard(v)
        return out

    def movable(u, v):
        if seam[u]:
            return False
        if on_boundary[u]:
            # along the open edge only, a vertex with exactly two open edges
            return on_boundary[u] == 2 and (min(u, v), max(u, v)) in boundary_edges
        return True

    version = [0] * n
    heap = []

    def push(u):
        version[u] += 1
        best = None
        for v in neighbours(u):
            if not movable(u, v):
                continue
            c = err(Q[u] + Q[v], points[v])
            if best is None or c < best[0]:
                best = (c, v)
        if best is not None:
            heapq.heappush(heap, (best[0], u, best[1], version[u]))

    for u in range(n):
        if vfaces[u]:
            push(u)
    live = len(tris)
    removed = [False] * n
    while live > want_tris and heap:
        cost, u, v, ver = heapq.heappop(heap)
        if ver != version[u] or removed[u] or removed[v]:
            continue
        shared = [f for f in vfaces[u] if v in corners[f]]
        if not shared:
            push(u)
            continue
        # the link condition: the vertices both rings share are exactly those opposite the edge
        opposite = set()
        for f in shared:
            opposite.update(x for x in corners[f] if x != u and x != v)
        if (neighbours(u) & neighbours(v)) != opposite:
            continue
        # no face flipped or crushed
        ok = True
        for f in vfaces[u]:
            if f in shared:
                continue
            c = corners[f]
            a0 = [points[x] for x in c]
            a1 = [points[v] if x == u else points[x] for x in c]
            n0 = np.cross(a0[1] - a0[0], a0[2] - a0[0])
            n1 = np.cross(a1[1] - a1[0], a1[2] - a1[0])
            l0 = np.linalg.norm(n0)
            l1 = np.linalg.norm(n1)
            if l1 < 1e-12 or l0 > 1e-12 and float(n0 @ n1) / (l0 * l1) < FLIP_DOT:
                ok = False
                break
        if not ok:
            continue
        # v's uv in u's chart (u is on no seam: every face round it is one chart): from a face both share
        f0 = shared[0]
        uv_v = uvs[f0][corners[f0].index(v)]
        for f in shared:
            alive[f] = False
            live -= 1
            for x in corners[f]:
                vfaces[x].discard(f)
        for f in list(vfaces[u]):
            k = corners[f].index(u)
            corners[f][k] = v
            uvs[f][k] = uv_v
            vfaces[v].add(f)
        vfaces[u].clear()
        removed[u] = True
        Q[v] = Q[v] + Q[u]
        # u's open edges are v's now
        if on_boundary[u]:
            e_uv = (min(u, v), max(u, v))
            boundary_edges.discard(e_uv)
            for w in list(neighbours(v)):
                e_old = (min(u, w), max(u, w))
                if e_old in boundary_edges:
                    boundary_edges.discard(e_old)
                    boundary_edges.add((min(v, w), max(v, w)))
            on_boundary[v] = sum(1 for e in boundary_edges if v in e)
        for w in neighbours(v) | {v}:
            push(w)
    out_tris = [(corners[f], uvs[f], tex[f]) for f in range(len(tris)) if alive[f]]
    return pair(points, out_tris, tol)


def pair(points, tris, tol=SEAM_EPS):
    """Triangles paired into quads where two share an edge with no seam on it and make a flat convex quad."""
    points = np.asarray(points, float)
    edge = {}
    for i, (c, uv, t) in enumerate(tris):
        for k in range(3):
            a, b = c[k], c[(k + 1) % 3]
            edge.setdefault((min(a, b), max(a, b)), []).append((i, k))
    normals = []
    for c, uv, t in tris:
        nn = np.cross(points[c[1]] - points[c[0]], points[c[2]] - points[c[0]])
        ln = np.linalg.norm(nn)
        normals.append(nn / ln if ln > 1e-14 else nn)
    cands = []
    for e, fs in edge.items():
        if len(fs) != 2:
            continue
        (i, ki), (j, kj) = fs
        ci, uvi, ti = tris[i]
        cj, uvj, tj = tris[j]
        if ti != tj:
            continue
        # the shared edge's uvs the same on both sides (no seam)
        a, b = ci[ki], ci[(ki + 1) % 3]
        ua = uvi[ki]
        ub = uvi[(ki + 1) % 3]
        if not same(uvj[cj.index(a)], ua, tol) or not same(uvj[cj.index(b)], ub, tol):
            continue
        flat = float(normals[i] @ normals[j])
        if flat < math.cos(math.radians(25.0)):
            continue
        # the quad: i's corners from after the edge round, then j's far corner between b and a
        far_i = ci[(ki + 2) % 3]
        far_j = [x for x in cj if x != a and x != b][0]
        quad = [b, far_i, a, far_j]
        quv = [ub, uvi[(ki + 2) % 3], ua, uvj[cj.index(far_j)]]
        # convex: every corner turns the same way about the mean normal
        nm = normals[i] + normals[j]
        p = [points[x] for x in quad]
        turns = [float(np.cross(p[(k + 1) % 4] - p[k], p[(k + 2) % 4] - p[(k + 1) % 4]) @ nm) for k in range(4)]
        if min(turns) <= 0.0:
            continue
        cands.append((-flat, i, j, quad, quv, ti))
    cands.sort(key=lambda x: x[0])
    used = [False] * len(tris)
    out = []
    for _, i, j, quad, quv, t in cands:
        if used[i] or used[j]:
            continue
        used[i] = used[j] = True
        out.append((quad, quv, t))
    for i, (c, uv, t) in enumerate(tris):
        if not used[i]:
            out.append((list(c), list(uv), t))
    return out
