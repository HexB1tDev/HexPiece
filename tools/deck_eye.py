#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.1.8 (the owner, of 5.1.7: "some textures in the ship are a little glitchy. Some of the furniture is not attaching correctly to the
walls. The bottom floor is pretty glitchy ... There's just like floating blocks everywhere, and like walls that end with holes"): a ship
seen from inside, as a player standing on her decks sees her: a first-person camera (perspective, the game's 70 degree field of view)
at a place in her frame, her faces textured from her atlas pixel by pixel (perspective-correct, nearest texel, the game's cutout: a
transparent texel is not drawn), both sides of every face (GeckoLib draws its cubes unculled), shaded as Minecraft shades a block's
sides (up 1.0, north and south 0.8, east and west 0.6, down 0.5), the sea a plane at the waterline. Her pose, hidden bones and furniture
come from the game's own classes (tools/fleet_view.py's dump: tools/preview/FleetDump.java), as tools/fleet_view.py draws her.

Her frame (blocks): origin amidships at the waterline, +X starboard, +Y up, -Z bow. --look=yaw,pitch: yaw 0 looks to her bow, 90 to
starboard, 180 aft, 270 to port; pitch up is positive.

Usage: python3 tools/deck_eye.py OUT.png SHIP --eye=x,y,z --look=yaw,pitch [--fov=70] [--size=960x600] [--furniture=defaults|all|...]
       [--fit=all] [--atlas=painted.png] [--sea=0] [--night[=SKYDARKEN] [--cover=1] (5.2.8: lit faces drawn as LitGeo draws them now)]
Run python3 build.py first (it compiles build/classes and builds the jar this reads her model from).
"""
import io
import json
import os
import sys
import zipfile

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import fleet_view as fv  # noqa: E402

# each face's corners as GeckoLib bakes them, against its uv corners (u+us, v), (u, v), (u, v+vs), (u+us, v+vs) (fleet_view.BAKED)
BAKED = fv.BAKED
NORMALS = {"west": (-1, 0, 0), "east": (1, 0, 0), "north": (0, 0, -1), "south": (0, 0, 1), "up": (0, 1, 0), "down": (0, -1, 0)}


def cube_corners(c):
    """A cube's eight corners in its bone's frame (blocks), as fleet_view.triangles orders them (x mirrored as GeckoLib bakes)."""
    o, s = np.array(c["origin"], float), np.array(c["size"], float)
    inflate = float(c.get("inflate", 0.0))
    o = o - inflate
    s = s + 2 * inflate
    origin = np.array([-(o[0] + s[0]), o[1], o[2]]) / 16.0
    size = s / 16.0
    return np.array([
        origin, origin + [0, 0, size[2]], origin + [0, size[1], 0], origin + [0, size[1], size[2]],
        origin + [size[0], size[1], 0], origin + size, origin + [size[0], 0, 0], origin + [size[0], 0, size[2]]])


def cube_matrix(c):
    cm = np.eye(4)
    if "rotation" in c:
        cp = np.array(c.get("pivot", [0, 0, 0]), float)
        cp = np.array([-cp[0], cp[1], cp[2]]) / 16.0
        r = c["rotation"]
        cm = fv.tr(*cp) @ fv.rz(np.radians(r[2])) @ fv.ry(np.radians(-r[1])) @ fv.rx(np.radians(-r[0])) @ fv.tr(*-cp)
    return cm


def bone_matrices(geo, pose):
    """Each bone's matrix in her frame (fleet_view.triangles' own bone math)."""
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
        p = pose.get(name, [0, 0, 0, 0, 0, 0, 1, 1, 1])
        rot = (np.radians(-rest[0]) + p[0], np.radians(-rest[1]) + p[1], np.radians(rest[2]) + p[2])
        m = parent @ fv.tr(-p[3] / 16.0, p[4] / 16.0, p[5] / 16.0) @ fv.tr(*pv) @ fv.rz(rot[2]) @ fv.ry(rot[1]) @ fv.rx(rot[0]) \
            @ fv.sc(p[6], p[7], p[8]) @ fv.tr(*-pv)
        mats[name] = m
        return m

    for name in bones:
        matrix(name)
    return bones, mats


def shown_bones(bones, hidden):
    out = set()
    for name in bones:
        n = name
        ok = True
        while n:
            if n in hidden:
                ok = False
                break
            n = bones[n].get("parent")
        if ok:
            out.add(name)
    return out


def uv_faces(geo, pose=None, hidden=(), place=None, tag=""):
    """Every face of every shown cube in her frame (blocks): [(4 corners (BAKED order), 4 uv corners (texels), normal, label)];
    {@code place} a 4x4 matrix laid over all (a furniture piece's place)."""
    bones, mats = bone_matrices(geo, pose or {})
    shown = shown_bones(bones, set(hidden))
    out = []
    for name, b in bones.items():
        if name not in shown:
            continue
        for i, c in enumerate(b.get("cubes", [])):
            if not isinstance(c.get("uv"), dict):
                continue
            full = mats[name] @ cube_matrix(c)
            if place is not None:
                full = place @ full
            pts = (full @ np.c_[cube_corners(c), np.ones(8)].T).T[:, :3]
            for face, uv in c["uv"].items():
                if face not in BAKED or uv is None:
                    continue
                n = full[:3, :3] @ np.array(NORMALS[face], float)
                ln = np.linalg.norm(n)
                if ln < 1e-9:
                    continue
                u, v = uv["uv"]
                us, vs = uv["uv_size"]
                uvs = np.array([[u + us, v], [u, v], [u, v + vs], [u + us, v + vs]], float)
                out.append((pts[list(BAKED[face])], uvs, n / ln, f"{tag}{name}#{i}.{face}"))
    return out


def shade(n):
    return n[0] * n[0] * 0.6 + n[1] * n[1] * (1.0 if n[1] > 0 else 0.5) + n[2] * n[2] * 0.8


class Camera:
    def __init__(self, eye, yaw, pitch, fov, w, h):
        a, b = np.radians(yaw), np.radians(pitch)
        f = np.array([np.sin(a) * np.cos(b), np.sin(b), -np.cos(a) * np.cos(b)])
        r = np.array([np.cos(a), 0.0, np.sin(a)])
        u = np.cross(r, f)
        self.rot = np.array([r, u, -f])
        self.eye = np.array(eye, float)
        self.w, self.h = w, h
        self.focal = (h / 2) / np.tan(np.radians(fov) / 2)
        self.near = 0.05

    def to_cam(self, p):
        return (p - self.eye) @ self.rot.T


def clip_near(poly, near):
    """Sutherland-Hodgman against z = -near (camera space: in front is z < -near); each vertex [x, y, z, u, v]."""
    out = []
    n = len(poly)
    for i in range(n):
        a, b = poly[i], poly[(i + 1) % n]
        ina, inb = a[2] <= -near, b[2] <= -near
        if ina:
            out.append(a)
        if ina != inb:
            t = (-near - a[2]) / (b[2] - a[2])
            out.append(a + (b - a) * t)
    return out


# --------------------------------------------------------------------------------------------- 5.2.0: her lights at night


class LightField:
    """5.2.0: her lights' field as fleet/ShipLight lays it (tools/preview/FleetDump -Dlight=FILE): cells half a block wide, each one shut or
    open and its light (16 a level); read as ShipLight.at reads it (the eight cells about a point blended by nearness, a shut one left
    out)."""
    CELL = 0.5
    OFF = 0.3

    def __init__(self, path):
        import struct
        data = open(path, "rb").read()
        assert data[:4] == b"HXLT", path
        nx, ny, nz = struct.unpack(">iii", data[4:16])
        self.origin = np.array(struct.unpack(">ddd", data[16:40]))
        n = nx * ny * nz
        self.dims = np.array([nx, ny, nz])
        self.shut = np.frombuffer(data[40:40 + n], np.uint8).reshape(nz, ny, nx).astype(bool)
        self.light = np.frombuffer(data[40 + n:40 + 3 * n], ">i2").reshape(nz, ny, nx).astype(np.float32)
        lit = np.argwhere(self.light > 0)  # (k, j, i)
        if len(lit):
            lo = self.origin + (lit.min(0)[::-1] - 1) * self.CELL
            hi = self.origin + (lit.max(0)[::-1] + 2) * self.CELL
            self.box = (lo, hi)
        else:
            self.box = None

    def reaches(self, lo, hi):
        if self.box is None:
            return False
        return bool(np.all(hi >= self.box[0]) and np.all(lo <= self.box[1]))

    def at(self, pts):
        pts = np.atleast_2d(pts)
        g = (pts - self.origin) / self.CELL - 0.5
        i0 = np.floor(g).astype(int)
        f = g - i0
        total = np.zeros(len(pts))
        weight = np.zeros(len(pts))
        for c in range(8):
            d = np.array([c & 1, (c >> 1) & 1, (c >> 2) & 1])
            idx = i0 + d
            inside = np.all((idx >= 0) & (idx < self.dims), axis=1)
            ii, jj, kk = (np.clip(idx[:, a], 0, self.dims[a] - 1) for a in range(3))
            open_ = inside & ~self.shut[kk, jj, ii]
            val = np.where(inside, self.light[kk, jj, ii], 0.0)
            w = np.prod(np.where(d == 1, f, 1.0 - f), axis=1)
            total += np.where(open_, w * val, 0.0)
            weight += np.where(open_, w, 0.0)
        return np.where(weight > 1e-6, total / np.maximum(weight, 1e-9), 0.0)


def lightmap(sky_darken=0.2, gamma=0.5):
    """Minecraft 1.20.1's lightmap (LightTexture.updateLightTexture, the overworld, no flash, no night vision): a 16 x 16 table of colours
    by block light (rows) and sky light (columns), the block light's warm flicker at its mean (1.5)."""
    sky_factor = sky_darken * 0.95 + 0.05
    sky_colour = np.array([sky_darken, sky_darken, 1.0]) * 0.65 + 0.35
    table = np.zeros((16, 16, 3))

    def brightness(level):
        f = level / 15.0
        return f / (4.0 - 3.0 * f)

    for b in range(16):
        for k in range(16):
            sb = brightness(k) * sky_factor
            bb = brightness(b) * 1.5
            col = np.array([bb, bb * ((bb * 0.6 + 0.4) * 0.6 + 0.4), bb * (bb * bb * 0.6 + 0.4)])
            col = col + sky_colour * sb
            col = col * 0.96 + 0.75 * 0.04
            col = np.clip(col, 0, 1)
            col = col + ((1 - (1 - col) ** 4) - col) * gamma
            col = col * 0.96 + 0.75 * 0.04
            table[b, k] = np.clip(col, 0, 1)
    return table


def light_colour(table, block, sky=15.0):
    """The lightmap read between its texels (its texture is filtered), block light 0..15 (fractional)."""
    block = np.clip(block, 0.0, 15.0)
    b0 = np.floor(block).astype(int)
    b1 = np.minimum(b0 + 1, 15)
    t = (block - b0)[..., None]
    k = int(sky)
    return table[b0, k] * (1 - t) + table[b1, k] * t


def shown(l0, l1, l2, l3, s, t):
    """fleet/LightCover.shown: the light at (s, t) of a quad, blended over the triangle (v0, v1, v2) or (v2, v3, v0) it lies in."""
    return np.where(s >= t, l0 + s * (l1 - l0) + t * (l2 - l1), l0 + t * (l3 - l0) + s * (l2 - l3))


def cover(v, tol=4.0):
    """fleet/LightCover.cover (5.2.8, 5.5.6): the grid of lights {@code v} ((nt + 1) x (ns + 1)) in as few stretches (i0, j0, i1, j1) as
    show every grid point within {@code tol} (LightCover.TOL: a quarter of a level) of its light, halved along its longer side till it
    does (or is one square)."""
    nt, ns = v.shape[0] - 1, v.shape[1] - 1
    out = []

    def fits(i0, j0, i1, j1):
        jj, ii = np.mgrid[j0:j1 + 1, i0:i1 + 1]
        s = (ii - i0) / (i1 - i0)
        t = (jj - j0) / (j1 - j0)
        return bool(np.all(np.abs(shown(v[j0, i0], v[j0, i1], v[j1, i1], v[j1, i0], s, t) - v[j0:j1 + 1, i0:i1 + 1]) <= tol))

    def split(i0, j0, i1, j1):
        if i1 - i0 == 1 and j1 - j0 == 1 or fits(i0, j0, i1, j1):
            out.append((i0, j0, i1, j1))
        elif i1 - i0 >= j1 - j0:
            mid = (i0 + i1) // 2
            split(i0, j0, mid, j1)
            split(mid, j0, i1, j1)
        else:
            mid = (j0 + j1) // 2
            split(i0, j0, i1, mid)
            split(i0, mid, i1, j1)

    split(0, 0, ns, nt)
    return out


COUNTS = {"faces": 0, "squares": 0, "stretches": 0}


def lit_faces(faces, field, glow=lambda label: False, step=1.0, most=48, covered=False):
    """client/fleet/LitGeo's cut: each face where her light reaches cut into squares about a block wide, each corner's light read off the
    face (ShipLight.at with the face's normal), a glowing piece (a lamp alight) at the full: [(quad, uvs, normal, label, 4 lights 0..240)].
    5.2.8 {@code covered}: its squares drawn as LitGeo draws them now, in as few stretches as show its light (fleet/LightCover), the
    lights rounded as LitGeo rounds them."""
    out = []
    for quad, uvs, n, lab in faces:
        base = 240.0 if glow(lab) else 0.0
        lo, hi = quad.min(0) - LightField.OFF, quad.max(0) + LightField.OFF
        if field is None or not field.reaches(lo, hi):
            out.append((quad, uvs, n, lab, np.full(4, base)))
            continue
        ns = int(max(1, min(most, np.ceil(np.linalg.norm(quad[1] - quad[0]) / step))))
        nt = int(max(1, min(most, np.ceil(np.linalg.norm(quad[3] - quad[0]) / step))))
        s, t = np.meshgrid(np.arange(ns + 1) / ns, np.arange(nt + 1) / nt)

        def bil(c):
            return ((1 - t)[..., None] * ((1 - s)[..., None] * c[0] + s[..., None] * c[1])
                    + t[..., None] * ((1 - s)[..., None] * c[3] + s[..., None] * c[2]))

        pts = bil(quad)
        uv = bil(uvs)
        lights = np.maximum(base, np.minimum(240.0, field.at((pts + n * LightField.OFF).reshape(-1, 3)))).reshape(nt + 1, ns + 1)
        COUNTS["faces"] += 1
        COUNTS["squares"] += ns * nt
        if covered:
            lights = np.round(lights)
            for i0, j0, i1, j1 in cover(lights):
                COUNTS["stretches"] += 1
                corners = [(j0, i0), (j0, i1), (j1, i1), (j1, i0)]
                out.append((np.array([pts[a, b] for a, b in corners]), np.array([uv[a, b] for a, b in corners]), n, lab,
                            np.array([lights[a, b] for a, b in corners])))
            continue
        for j in range(nt):
            for i in range(ns):
                corners = [(j, i), (j, i + 1), (j + 1, i + 1), (j + 1, i)]
                out.append((np.array([pts[a, b] for a, b in corners]), np.array([uv[a, b] for a, b in corners]), n, lab,
                            np.array([lights[a, b] for a, b in corners])))
    return out


def render(faces, cam, tex, sea=True, night=None):
    """{@code night}: (lightmap table, sky light) — each face's fifth entry its corners' block light (16 a level), the picture lit as
    Minecraft's lightmap lights it."""
    w, h = cam.w, cam.h
    img = np.zeros((h, w, 3), np.float32)
    img[:] = (0.62, 0.74, 0.86) if night is None else (0.015, 0.02, 0.05)
    depth = np.zeros((h, w), np.float32)  # 1/distance: the nearest wins
    label = np.full((h, w), -1, np.int32)
    th, tw = tex.shape[:2]
    alpha = tex.shape[2] == 4

    def raster(poly, n, idx, colour=None):
        # poly: camera-space vertices [x, y, z, u, v] (5.2.0: and its block light, at night)
        p = np.array(poly)
        iz = 1.0 / -p[:, 2]
        sx = w / 2 + p[:, 0] * iz * cam.focal
        sy = h / 2 - p[:, 1] * iz * cam.focal
        for k in range(1, len(p) - 1):
            tri = [0, k, k + 1]
            xs, ys = sx[tri], sy[tri]
            x0, x1 = int(max(0, np.floor(xs.min()))), int(min(w - 1, np.ceil(xs.max())))
            y0, y1 = int(max(0, np.floor(ys.min()))), int(min(h - 1, np.ceil(ys.max())))
            if x1 < x0 or y1 < y0:
                continue
            gx, gy = np.meshgrid(np.arange(x0, x1 + 1) + 0.5, np.arange(y0, y1 + 1) + 0.5)
            (ax, bx, cx), (ay, by, cy) = xs, ys
            den = (by - cy) * (ax - cx) + (cx - bx) * (ay - cy)
            if abs(den) < 1e-12:
                continue
            l1 = ((by - cy) * (gx - cx) + (cx - bx) * (gy - cy)) / den
            l2 = ((cy - ay) * (gx - cx) + (ax - cx) * (gy - cy)) / den
            l3 = 1 - l1 - l2
            inside = (l1 >= -1e-6) & (l2 >= -1e-6) & (l3 >= -1e-6)
            if not inside.any():
                continue
            zi = iz[tri]
            d = l1 * zi[0] + l2 * zi[1] + l3 * zi[2]
            sub = depth[y0:y1 + 1, x0:x1 + 1]
            hit = inside & (d > sub)
            if not hit.any():
                continue
            if colour is None:
                uw = l1 * p[tri[0], 3] * zi[0] + l2 * p[tri[1], 3] * zi[1] + l3 * p[tri[2], 3] * zi[2]
                vw = l1 * p[tri[0], 4] * zi[0] + l2 * p[tri[1], 4] * zi[1] + l3 * p[tri[2], 4] * zi[2]
                uu = np.clip(np.floor(uw / d).astype(int), 0, tw - 1)
                vv = np.clip(np.floor(vw / d).astype(int), 0, th - 1)
                texel = tex[vv, uu]
                if alpha:
                    hit &= texel[..., 3] > 0.1
                    texel = texel[..., :3]
                col = texel * shade(n)
                if night is not None:
                    lw = l1 * p[tri[0], 5] * zi[0] + l2 * p[tri[1], 5] * zi[1] + l3 * p[tri[2], 5] * zi[2]
                    col = col * light_colour(night[0], (lw / d) / 16.0, night[1])
            else:
                col = np.broadcast_to(np.array(colour, np.float32), hit.shape + (3,))
                if night is not None:
                    col = col * light_colour(night[0], np.zeros(hit.shape), night[1])
            sub[hit] = d[hit]
            region = img[y0:y1 + 1, x0:x1 + 1]
            region[hit] = col[hit]
            label[y0:y1 + 1, x0:x1 + 1][hit] = idx

    for idx, face in enumerate(faces):
        quad, uvs, n = face[0], face[1], face[2]
        lights = face[4] if len(face) > 4 else np.zeros(4)
        cp = cam.to_cam(quad)
        if (cp[:, 2] > -cam.near).all():
            continue
        poly = [np.r_[cp[i], uvs[i], lights[i]] for i in range(4)]
        poly = clip_near(poly, cam.near)
        if len(poly) >= 3:
            raster(poly, n, idx)
    if sea:
        r = 60.0
        quad = np.array([[-r, 0.0, -r], [r, 0.0, -r], [r, 0.0, r], [-r, 0.0, r]])
        cp = cam.to_cam(quad)
        poly = clip_near([np.r_[cp[i], 0.0, 0.0, 0.0] for i in range(4)], cam.near)
        if len(poly) >= 3:
            raster(poly, np.array([0, 1, 0]), -2, colour=(0.12, 0.32, 0.52))
    return img, label


# 5.1.9: a sitter as Minecraft draws a rider who sits (HumanoidModel.setupAnim, riding: both arms 36 degrees forward, both legs 81 degrees
# forward and 18 degrees out), the player model's parts (pivot, box corner, box size in model pixels, y down, rotation x, y, z) and its
# swatch in SITTER_COLOURS; LivingEntityRenderer: scale(-1, -1, 1), translate(0, -1.501, 0), PlayerRenderer's scale 0.9375.
SITTER_PARTS = [
    ((0, 0, 0), (-4, -8, -4), (8, 8, 8), (0, 0, 0), 0),          # head
    ((0, 0, 0), (-4, 0, -2), (8, 12, 4), (0, 0, 0), 1),          # body
    ((-5, 2, 0), (-3, -2, -2), (4, 12, 4), (-np.pi / 5, 0, 0), 2),  # right arm
    ((5, 2, 0), (-1, -2, -2), (4, 12, 4), (-np.pi / 5, 0, 0), 2),   # left arm
    ((-1.9, 12, 0), (-2, 0, -2), (4, 12, 4), (-1.4137167, np.pi / 10, 0.07853982), 3),   # right leg
    ((1.9, 12, 0), (-2, 0, -2), (4, 12, 4), (-1.4137167, -np.pi / 10, -0.07853982), 3),  # left leg
]
SITTER_COLOURS = [(0.86, 0.66, 0.52), (0.10, 0.62, 0.66), (0.72, 0.52, 0.40), (0.24, 0.26, 0.62)]
SITTER_DROP = 0.59  # fleet/Seats.DROP: the feet this far under the seat's surface


def sitter_faces(seats, swatch_u):
    """Each seat's sitter's faces in her frame: (corners, uvs (one swatch texel at swatch_u + colour), normal, label)."""
    out = []
    for k, (name, at, facing) in enumerate(seats):
        feet = np.array([at[0], at[1] - SITTER_DROP, at[2]])
        f = np.radians(-facing)  # the model's face (-z) turned to the seat's way: Ry(-facing)
        ry = np.array([[np.cos(f), 0, np.sin(f)], [0, 1, 0], [-np.sin(f), 0, np.cos(f)]])
        for pivot, corner, size, (rx_, ry_, rz_), col in SITTER_PARTS:
            cx, sx = np.cos(rx_), np.sin(rx_)
            cy, sy = np.cos(ry_), np.sin(ry_)
            cz, sz = np.cos(rz_), np.sin(rz_)
            mx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
            my = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
            mz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
            rot = mz @ my @ mx
            o, z = np.array(corner, float), np.array(size, float)
            box = [o + z * np.array([i, j, l]) for i in (0, 1) for j in (0, 1) for l in (0, 1)]
            pts = []
            for b in box:
                m = np.array(pivot, float) + rot @ b  # model pixels, y down
                fig = np.array([-m[0] / 16.0, 1.501 - m[1] / 16.0, m[2] / 16.0]) * 0.9375
                pts.append(feet + ry @ fig)
            pts = np.array(pts)
            # faces as index quads of the box (i, j, l bits: x, y, z)
            quads = [(0, 1, 3, 2), (4, 6, 7, 5), (0, 4, 5, 1), (2, 3, 7, 6), (0, 2, 6, 4), (1, 5, 7, 3)]
            for qd in quads:
                q = pts[list(qd)]
                n = np.cross(q[1] - q[0], q[3] - q[0])
                ln = np.linalg.norm(n)
                if ln < 1e-9:
                    continue
                if np.dot(n, q.mean(axis=0) - pts.mean(axis=0)) < 0:
                    n = -n  # outward (the shading tells up from down)
                u = swatch_u + col
                uvs = np.array([[u + 0.2, 0.2], [u + 0.8, 0.2], [u + 0.8, 0.8], [u + 0.2, 0.8]])
                out.append((q, uvs, n / ln, f"sitter:{name}"))
    return out


def sitter_swatches():
    sw = np.zeros((1, len(SITTER_COLOURS), 4), np.float32)
    for i, c in enumerate(SITTER_COLOURS):
        sw[0, i] = (*c, 1.0)
    return sw


def furniture_uv_faces(pieces):
    """Her furniture's faces in her frame (client/fleet/Furnishing: translate(place) * rotateY(yaw) * the model), textured from the
    collection's atlas: (faces, atlas)."""
    out = []
    with zipfile.ZipFile(fv.jar()) as z:
        tex = np.asarray(Image.open(io.BytesIO(z.read("assets/hexpiece/textures/dockyard.png"))).convert("RGBA")).astype(np.float32) / 255.0
        if CHART[0]:
            # 5.2.1: her journey's chart over the chart tile (client/fleet/Furnishing lays it on each chart face the way the tile lies)
            tex = tex.copy()
            tex[192:256, 320:416] = np.asarray(Image.open(CHART[0]).convert("RGBA").resize((96, 64))).astype(np.float32) / 255.0
        # 5.2.5: a piece with a texture of its own (the deck lantern's) drawn from it, laid beside the collection's atlas
        own = {}
        for socket, piece, geo, pos, yaw, pitch in pieces:
            g = json.loads(z.read("assets/hexpiece/" + geo.split(":", 1)[1]))["minecraft:geometry"][0]
            # (5.2.4: a hung piece leans as her wall leans: client/fleet/Furnishing's rotateX(pitch))
            m = fv.tr(*pos) @ fv.ry(np.radians(yaw)) @ fv.rx(np.radians(pitch))
            faces = uv_faces(g, getattr(fv.dump, "doors", {}).get(socket), place=m, tag=f"furniture:{socket}:{piece}:")
            ptex = fv.piece_texture(z, piece, "RGBA")
            if ptex.shape != tex.shape or not np.array_equal(ptex, tex):
                if piece not in own:
                    own[piece] = tex.shape[1]
                    grown = np.zeros((max(tex.shape[0], ptex.shape[0]), tex.shape[1] + ptex.shape[1], 4), np.float32)
                    grown[:tex.shape[0], :tex.shape[1]] = tex
                    grown[:ptex.shape[0], tex.shape[1]:] = ptex
                    tex = grown
                faces = [(f[0], f[1] + np.array([own[piece], 0.0])) + tuple(f[2:]) for f in faces]
            out.extend(faces)
    return out, tex


LEATHER = os.path.join(fv.ROOT, "src/main/resources/assets/hexhaki/textures/piece/fleet/sail_leather.png")


def leathered(ship, faces, tex):
    """1.8.9: the backs of a backed ship's banner sails in leather (fleet/SailBacks): the leather laid beside her atlas, their uv on it."""
    with zipfile.ZipFile(fv.jar()) as z:
        hers = json.loads(z.read(f"data/hexpiece/ships/{ship}.json"))
    if not (hers.get("design") or ship in ("vermilion_wyrm", "g8_breakwater")):
        return faces, tex
    leather = np.asarray(Image.open(LEATHER).convert("RGBA")).astype(np.float32) / 255.0
    lh, lw = leather.shape[:2]
    h, w = tex.shape[:2]
    wide = np.zeros((max(h, lh), w + lw, 4), np.float32)
    wide[:h, :w] = tex
    wide[:lh, w:] = leather
    out = []
    for pts, uvs, n, label in faces:
        if label.startswith("sail") and label.endswith(".south"):
            u, v = uvs.mean(axis=0)
            for x0, y0, x1, y1 in hers.get("flag_tiles") or [hers["emblem_tile"]]:
                if x0 <= u <= x1 and y0 <= v <= y1:
                    uvs = np.c_[w + (uvs[:, 0] - x0) / (x1 - x0) * lw, (uvs[:, 1] - y0) / (y1 - y0) * lh]
                    break
        out.append((pts, uvs, n, label))
    return out, wide


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    opts = dict(a[2:].split("=", 1) for a in sys.argv[1:] if a.startswith("--") and "=" in a)
    CHART[0] = opts.get("chart")
    out, ship = args[0], args[1]
    eye = [float(x) for x in opts["eye"].split(",")]
    yaw, pitch = (float(x) for x in opts.get("look", "0,0").split(","))
    w, h = (int(x) for x in opts.get("size", "960x600").split("x"))
    state = [30, 0.5, 1, 0, 0, 0, 0, 100]
    # 5.2.0: --night[=SKYDARKEN] (her lights at night: Minecraft's lightmap, 0.2 at midnight, 1 at noon; --dark= lamps put out, --lit= stoves
    # burning, sockets by commas)
    night = None
    extra = [f"-Ddoors={opts['doors']}"] if "doors" in opts else []  # (her doors: --doors=d0:90,d1:-40 as far open)
    if "night" in opts or "--night" in sys.argv:
        light_file = os.path.join(os.path.dirname(os.path.abspath(out)), ".light-" + os.path.basename(out) + ".bin")
        extra += [f"-Dlight={light_file}", f"-Ddark={opts.get('dark', '')}", f"-Dlit={opts.get('lit', '')}"]
    bones_pose, _, _, hidden = fv.dump(ship, state, opts.get("fit", ""), opts.get("rig", "working"), opts.get("options", ""),
                                       opts.get("furniture", ""), extra)
    field = None
    if "night" in opts or "--night" in sys.argv:
        field = LightField(light_file)
        os.remove(light_file)
        night = (lightmap(float(opts.get("night", "0.2") or 0.2)), 15.0)
        print("lights:", ", ".join(f"{w} L{lv}" for w, _, lv in getattr(fv.dump, "lights", [])))
    geo, _ = fv.pack(ship, opts.get("rig", "working"))
    if "atlas" in opts:
        tex = np.asarray(Image.open(opts["atlas"]).convert("RGBA")).astype(np.float32) / 255.0
    else:
        with zipfile.ZipFile(fv.jar()) as z:
            tex = np.asarray(Image.open(io.BytesIO(z.read(f"assets/hexpiece/textures/entity/ship/{fv.atlas(ship)}.png"))).convert("RGBA")) \
                .astype(np.float32) / 255.0
    geo, hidden = fv.carved(geo, hidden, ship, opts.get("figurehead", ""))  # 5.2.6: her figurehead carving
    faces = uv_faces(geo, bones_pose, hidden)
    faces, tex = leathered(ship, faces, tex)
    dark = set(opts.get("dark", "").split(","))
    glow = (lambda lab: lab.startswith("furniture:") and lab.split(":")[2] in LAMPS and lab.split(":")[1] not in dark)
    if night is not None:
        faces = lit_faces(faces, field, covered=opts.get("cover", "0") == "1")
        print("lit faces: {faces}, squares: {squares}, drawn as {stretches} stretches (--cover=1)".format(**COUNTS))
    cam = Camera(eye, yaw, pitch, float(opts.get("fov", 70)), w, h)
    img, label = render(faces, cam, tex, sea=opts.get("sea", "1") != "0", night=night)
    pieces = getattr(fv.dump, "pieces", [])
    # 5.1.9: --sitters=all (someone on every seat she has, fleet/Seats) or names: each seat's sitter in the riding pose
    seats = getattr(fv.dump, "seats", [])
    if "sitters" in opts:
        want = opts["sitters"].split(",")
        chosen = [(n, at, f) for n, at, f, _ in seats if "all" in want or n in want]
        if "standers" in opts:
            print("\n".join(f"seat {n}: surface {at.round(3).tolist()} facing {f:.0f}, stands up at {st.round(3).tolist()}" for n, at, f, st in seats
                             if "all" in want or n in want))
    else:
        chosen = []
    if pieces or chosen:
        ffaces, ftex = furniture_uv_faces(pieces) if pieces else ([], np.zeros((1, 1, 4), np.float32))
        sw = sitter_swatches()
        fh, fw = ftex.shape[:2]
        both = np.zeros((max(fh, 1), fw + sw.shape[1], 4), np.float32)
        both[:fh, :fw] = ftex
        both[0, fw:] = sw[0]
        ffaces = ffaces + sitter_faces(chosen, fw)
        if night is not None:
            ffaces = lit_faces(ffaces, field, glow)
        # the furniture and the sitters drawn into the same picture: their own atlas, the same depth
        img, label = render_two(faces, tex, ffaces, both, cam, sea=opts.get("sea", "1") != "0", night=night)
    Image.fromarray((np.clip(img, 0, 1) * 255).astype(np.uint8)).save(out)
    if "labels" in opts:
        allf = faces + ((furniture_uv_faces(pieces)[0] if pieces else []) + sitter_faces(chosen, 0) if pieces or chosen else [])
        ys, xs = (int(v) for v in opts["labels"].split(","))
        print(allf[label[ys, xs]][3] if label[ys, xs] >= 0 else "sky/sea")
    print(out)


LAMPS = {"oil_lantern", "storm_lamp", "reading_lamp", "three_candle_stand", "deck_lantern"}
CHART = [None]  # 5.2.1: --chart=PNG (96 x 64): a journey's chart (fleet/Chart) on her chart tables


def render_two(faces, tex, ffaces, ftex, cam, sea=True, night=None):
    """Her faces and her furniture's, each textured from its own atlas, into one picture (one depth)."""
    # the two atlases side by side: the furniture's uvs moved over by the ship's width
    th, tw = tex.shape[:2]
    fh, fw = ftex.shape[:2]
    hh = max(th, fh)
    both = np.zeros((hh, tw + fw, 4), np.float32)
    both[:th, :tw] = tex
    both[:fh, tw:] = ftex
    moved = [(f[0], f[1] + np.array([tw, 0.0])) + tuple(f[2:]) for f in ffaces]
    return render(faces + moved, cam, both, sea=sea, night=night)


if __name__ == "__main__":
    main()
