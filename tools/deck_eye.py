#!/usr/bin/env python3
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
       [--fit=all] [--atlas=painted.png] [--sea=0]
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


def render(faces, cam, tex, sea=True):
    w, h = cam.w, cam.h
    img = np.zeros((h, w, 3), np.float32)
    img[:] = (0.62, 0.74, 0.86)
    depth = np.zeros((h, w), np.float32)  # 1/distance: the nearest wins
    label = np.full((h, w), -1, np.int32)
    th, tw = tex.shape[:2]
    alpha = tex.shape[2] == 4

    def raster(poly, n, idx, colour=None):
        # poly: camera-space vertices [x, y, z, u, v]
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
            else:
                col = np.broadcast_to(np.array(colour, np.float32), hit.shape + (3,))
            sub[hit] = d[hit]
            region = img[y0:y1 + 1, x0:x1 + 1]
            region[hit] = col[hit]
            label[y0:y1 + 1, x0:x1 + 1][hit] = idx

    for idx, (quad, uvs, n, _) in enumerate(faces):
        cp = cam.to_cam(quad)
        if (cp[:, 2] > -cam.near).all():
            continue
        poly = [np.r_[cp[i], uvs[i]] for i in range(4)]
        poly = clip_near(poly, cam.near)
        if len(poly) >= 3:
            raster(poly, n, idx)
    if sea:
        r = 60.0
        quad = np.array([[-r, 0.0, -r], [r, 0.0, -r], [r, 0.0, r], [-r, 0.0, r]])
        cp = cam.to_cam(quad)
        poly = clip_near([np.r_[cp[i], 0.0, 0.0] for i in range(4)], cam.near)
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
        for socket, piece, geo, pos, yaw in pieces:
            g = json.loads(z.read("assets/hexpiece/" + geo.split(":", 1)[1]))["minecraft:geometry"][0]
            m = fv.tr(*pos) @ fv.ry(np.radians(yaw))
            out.extend(uv_faces(g, place=m, tag=f"furniture:{socket}:{piece}:"))
    return out, tex


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    opts = dict(a[2:].split("=", 1) for a in sys.argv[1:] if a.startswith("--") and "=" in a)
    out, ship = args[0], args[1]
    eye = [float(x) for x in opts["eye"].split(",")]
    yaw, pitch = (float(x) for x in opts.get("look", "0,0").split(","))
    w, h = (int(x) for x in opts.get("size", "960x600").split("x"))
    state = [30, 0.5, 1, 0, 0, 0, 0, 100]
    bones_pose, _, _, hidden = fv.dump(ship, state, opts.get("fit", ""), opts.get("rig", "working"), opts.get("options", ""),
                                       opts.get("furniture", ""))
    geo, _ = fv.pack(ship, opts.get("rig", "working"))
    if "atlas" in opts:
        tex = np.asarray(Image.open(opts["atlas"]).convert("RGBA")).astype(np.float32) / 255.0
    else:
        with zipfile.ZipFile(fv.jar()) as z:
            tex = np.asarray(Image.open(io.BytesIO(z.read(f"assets/hexpiece/textures/entity/ship/{ship}.png"))).convert("RGBA")) \
                .astype(np.float32) / 255.0
    faces = uv_faces(geo, bones_pose, hidden)
    cam = Camera(eye, yaw, pitch, float(opts.get("fov", 70)), w, h)
    img, label = render(faces, cam, tex, sea=opts.get("sea", "1") != "0")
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
        # the furniture and the sitters drawn into the same picture: their own atlas, the same depth
        img, label = render_two(faces, tex, ffaces, both, cam, sea=opts.get("sea", "1") != "0")
    Image.fromarray((np.clip(img, 0, 1) * 255).astype(np.uint8)).save(out)
    if "labels" in opts:
        allf = faces + ((furniture_uv_faces(pieces)[0] if pieces else []) + sitter_faces(chosen, 0) if pieces or chosen else [])
        ys, xs = (int(v) for v in opts["labels"].split(","))
        print(allf[label[ys, xs]][3] if label[ys, xs] >= 0 else "sky/sea")
    print(out)


def render_two(faces, tex, ffaces, ftex, cam, sea=True):
    """Her faces and her furniture's, each textured from its own atlas, into one picture (one depth)."""
    # the two atlases side by side: the furniture's uvs moved over by the ship's width
    th, tw = tex.shape[:2]
    fh, fw = ftex.shape[:2]
    hh = max(th, fh)
    both = np.zeros((hh, tw + fw, 4), np.float32)
    both[:th, :tw] = tex
    both[:fh, tw:] = ftex
    moved = [(q, uvs + np.array([tw, 0.0]), n, lab) for q, uvs, n, lab in ffaces]
    return render(faces + moved, cam, both, sea=sea)


if __name__ == "__main__":
    main()
