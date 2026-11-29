#!/usr/bin/env python3
"""4.2.4 (the owner: "Add this new mob into our oceans ... hexhaki:lordofthecoast ... they are big and thick at least 15 blocks of length,
size van vary and colors too"): bakes the owner's Lord of the Coast (input/lordofthecoast/Lord_of_the_Coast.bbmodel, read by
tools/lord_view.py's Rig, Blockbench's own conventions) for the game:

  assets/hexhaki/lord/lord.bin         the mesh: bones (parent, rest offset, rest world origin), vertices (rest position px, normal, uv,
                                        up to MAX_WEIGHTS bone weights), triangles (with their part: body, head, inside the mouth), and
                                        the swim pose's middle and forward (the entity's frame: client/npc/LordRenderer, the server)
  assets/hexhaki/lord/lord_anims.bin   the owner's five animations (idle_ambient, swim, bite, lunge, jump) sampled at RATE a second:
                                        each bone's added rotation (degrees, Euler ZYX) and position (px), catmull-rom as Blockbench plays
  assets/hexhaki/textures/piece/lord/lord_N.png   the owner's texture as it is (N 0) and its colour variants (VARIANTS: hue turns)

Java reads them with lord/LordModel and plays them with lord/LordPose (the same math as tools/lord_view.py).
Usage: python3 tools/lord_bake.py
"""
import colorsys
import io
import os
import struct
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import lord_view as lv  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/assets/hexhaki/lord")
TEX = os.path.join(ROOT, "src/main/resources/assets/hexhaki/textures/piece/lord")
RATE = 20
MAX_WEIGHTS = 4
ANIMS = ("idle_ambient", "swim", "bite", "lunge", "jump")
LOOPS = {"idle_ambient", "swim"}
# the parts by their meshes: 0 the body (the hide, the sail, the mouth's corners), 1 the head's outside, 2 inside the mouth (drawn near)
INSIDE = ("Throat", "Tongue", "Gingival", "Maxillary teeth", "Dentary teeth", "Palatal")
BODY = ("Continuous hide", "Continuous dorsal sail", "Commissure membrane")
# colour variants: (hue turn degrees, saturation times, value times) of the owner's texture (variant 0 is the owner's own, untouched)
VARIANTS = ((0.0, 1.0, 1.0), (165.0, 1.05, 0.92), (-25.0, 1.25, 0.9), (95.0, 0.9, 0.95))


def part_of(name):
    if any(name.startswith(p) for p in BODY):
        return 0
    if any(name.startswith(p) for p in INSIDE):
        return 2
    return 1


def normals(points, tris):
    n = np.zeros_like(points)
    face = np.cross(points[tris[:, 1]] - points[tris[:, 0]], points[tris[:, 2]] - points[tris[:, 0]])
    for k in range(3):
        np.add.at(n, tris[:, k], face)
    length = np.linalg.norm(n, axis=1, keepdims=True)
    return n / np.maximum(1e-9, length)


def uv_per_vertex(rig):
    """Each vertex's uv (0..1): the faces' uv for it (Blockbench gives a uv per face corner; a seam vertex takes its first face's)."""
    uv = np.zeros((len(rig.points), 2))
    seen = np.zeros(len(rig.points), bool)
    split = []
    for t, (tri, uvs) in enumerate(zip(rig.tris, rig.uvs)):
        for k in range(3):
            v = tri[k]
            u = (uvs[k][0] / rig.tw, uvs[k][1] / rig.th)
            if not seen[v]:
                uv[v] = u
                seen[v] = True
            elif abs(uv[v][0] - u[0]) > 1e-6 or abs(uv[v][1] - u[1]) > 1e-6:
                split.append((t, k, u))
    return uv, split


def bake_mesh(rig):
    # a seam vertex used with two uvs is split: each (vertex, uv) its own game vertex
    points, tris, parts = rig.points, rig.tris.copy(), [part_of(n) for n in rig.part]
    uv, split = uv_per_vertex(rig)
    extra_points, extra_uv, extra_from = [], [], []
    key = {}
    for t, k, u in split:
        v = tris[t, k]
        ref = (v, round(u[0], 6), round(u[1], 6))
        if ref not in key:
            key[ref] = len(points) + len(extra_points)
            extra_points.append(points[v])
            extra_uv.append(u)
            extra_from.append(v)
        tris[t, k] = key[ref]
    all_points = np.vstack([points, np.array(extra_points).reshape(-1, 3)]) if extra_points else points
    all_uv = np.vstack([uv, np.array(extra_uv).reshape(-1, 2)]) if extra_uv else uv
    source = np.concatenate([np.arange(len(points)), np.array(extra_from, int)]) if extra_from else np.arange(len(points))
    weights = rig.weights[source]
    norm = normals(points, rig.tris)[source]
    return all_points, norm, all_uv, weights, tris, np.array(parts, np.int8)


def swim_frame(rig):
    """The swim pose's middle (mean of its points over the loop) and its forward (tail tip to skull, level), model px."""
    mids, ways = [], []
    skull, tip = rig.names.index("skull"), rig.names.index("tail_42")
    for t in np.linspace(0, 3.2, 9)[:-1]:
        pose = lv.sample(rig, "swim", t)
        mids.append(rig.skin(pose).mean(axis=0))
        origins = rig.frames(pose)[1]
        ways.append(origins[skull] - origins[tip])
    way = np.mean(ways, axis=0)
    way[1] = 0.0
    return np.mean(mids, axis=0), way / np.linalg.norm(way)


def coil_frame(rig):
    """The coiled poses' middle (the idle's points over its loop) and their forward: the way the lunge strikes (the skull's level move
    from the coil to the strike's furthest), model px. The coiled clips (idle, bite, lunge, jump) face this way; the swim its own."""
    mids = [rig.skin(lv.sample(rig, "idle_ambient", t)).mean(axis=0) for t in np.linspace(0, 5.6, 8)[:-1]]
    skull = rig.names.index("skull")
    start = rig.frames(lv.sample(rig, "lunge", 0.0))[1][skull]
    far = max((rig.frames(lv.sample(rig, "lunge", t))[1][skull] for t in np.linspace(0, 1.6, 33)),
              key=lambda o: (o[0] - start[0]) ** 2 + (o[2] - start[2]) ** 2)
    way = far - start
    way[1] = 0.0
    return np.mean(mids, axis=0), way / np.linalg.norm(way)


def bite_point(rig):
    """Between the jaws, in the skull's rest frame (px from its origin): the middle of the upper and lower teeth."""
    skull = rig.names.index("skull")
    teeth = [i for i, name in enumerate(rig.part) if "teeth" in name]
    ids = np.unique(rig.tris[teeth].reshape(-1))
    return rig.points[ids].mean(axis=0) - rig.rest[1][skull]


def write_mesh(rig, path):
    points, norm, uv, weights, tris, parts = bake_mesh(rig)
    middle, forward = swim_frame(rig)
    coil_middle, coil_forward = coil_frame(rig)
    bite = bite_point(rig)
    rest_rots, rest_origins = rig.rest
    out = io.BytesIO()
    out.write(b"HKLD")
    out.write(struct.pack(">i", 2))
    out.write(struct.pack(">6f", *middle, *forward))
    out.write(struct.pack(">6f", *coil_middle, *coil_forward))
    out.write(struct.pack(">3f", *bite))
    out.write(struct.pack(">i", len(rig.bones)))
    for i, b in enumerate(rig.bones):
        name = b["name"].encode("utf-8")
        out.write(struct.pack(">H", len(name)) + name)
        out.write(struct.pack(">i", rig.parent[i]))
        out.write(struct.pack(">3f", *b["origin"]))
        out.write(struct.pack(">3f", *b["rotation"]))
        out.write(struct.pack(">3f", *rest_origins[i]))
    out.write(struct.pack(">i", len(points)))
    heavy = 0
    for v in range(len(points)):
        out.write(struct.pack(">8f", *points[v], *norm[v], *uv[v]))
        w = weights[v]
        order = np.argsort(-w)[:MAX_WEIGHTS]
        order = [int(i) for i in order if w[i] > 1e-4]
        if np.count_nonzero(w > 1e-4) > MAX_WEIGHTS:
            heavy += 1
        total = sum(w[i] for i in order)
        out.write(struct.pack(">B", len(order)))
        for i in order:
            out.write(struct.pack(">hf", i, w[i] / total))
    out.write(struct.pack(">i", len(tris)))
    for t, p in zip(tris, parts):
        out.write(struct.pack(">3ib", int(t[0]), int(t[1]), int(t[2]), int(p)))
    with open(path, "wb") as handle:
        handle.write(out.getvalue())
    print("coil middle %s forward %s, bite point %s" % (np.round(coil_middle, 1), np.round(coil_forward, 3), np.round(bite, 1)))
    return len(points), len(tris), heavy, middle, forward


def write_anims(rig, path):
    out = io.BytesIO()
    out.write(b"HKLA")
    out.write(struct.pack(">ii", 1, len(ANIMS)))
    total = 0
    for name in ANIMS:
        anim = next(a for a in rig.data["animations"] if a["name"] == name)
        length = float(anim["length"])
        frames = int(round(length * RATE)) + 1
        enc = name.encode("utf-8")
        out.write(struct.pack(">H", len(enc)) + enc)
        out.write(struct.pack(">fbii", length, 1 if name in LOOPS else 0, frames, len(rig.bones)))
        for f in range(frames):
            pose = lv.sample(rig, name, min(length, f / RATE))
            for i in range(len(rig.bones)):
                r, p = pose.get(i, ((0, 0, 0), (0, 0, 0)))
                out.write(struct.pack(">6f", *r, *p))
        total += frames
    with open(path, "wb") as handle:
        handle.write(out.getvalue())
    return total


def mouth_mask(rig):
    """The texture's pixels the inside of the mouth is painted with (its tongue, gums, palate and throat keep their own pink)."""
    from PIL import ImageDraw
    mask = Image.new("L", (rig.texture.shape[1], rig.texture.shape[0]), 0)
    d = ImageDraw.Draw(mask)
    sx, sy = rig.texture.shape[1] / rig.tw, rig.texture.shape[0] / rig.th
    for uvs, name in zip(rig.uvs, rig.part):
        if part_of(name) == 2:
            d.polygon([(u * sx, v * sy) for u, v in uvs], fill=255)
    return np.asarray(mask.filter(__import__("PIL.ImageFilter", fromlist=["MaxFilter"]).MaxFilter(5))).astype(np.float32) / 255.0


def variant(texture, turn, sat, val, keep=None):
    rgba = (texture * 255).astype(np.uint8)
    img = Image.fromarray(rgba, "RGBA")
    if turn == 0 and sat == 1 and val == 1:
        return img
    base = np.asarray(img.convert("RGB")).astype(np.float32)
    hsv = np.asarray(img.convert("RGB").convert("HSV")).astype(np.float32)
    turned = hsv.copy()
    turned[..., 0] = (hsv[..., 0] + turn / 360.0 * 255.0) % 255.0
    turned[..., 1] = np.clip(hsv[..., 1] * sat, 0, 255)
    turned[..., 2] = np.clip(hsv[..., 2] * val, 0, 255)
    rgb = np.asarray(Image.fromarray(turned.astype(np.uint8), "HSV").convert("RGB")).astype(np.float32)
    # the teeth, their gums' pale edges and every near-white or grey stay as they are: the turn fades in with the colour's saturation
    s = hsv[..., 1] / 255.0
    k = np.clip((s - 0.12) / 0.2, 0.0, 1.0)
    k = k * k * (3 - 2 * k)
    if keep is not None:
        k = k * (1.0 - keep)
    k = k[..., None]
    mixed = base * (1 - k) + rgb * k
    out = Image.fromarray(np.clip(mixed, 0, 255).astype(np.uint8), "RGB").convert("RGBA")
    out.putalpha(img.getchannel("A"))
    return out


def main():
    os.makedirs(OUT, exist_ok=True)
    os.makedirs(TEX, exist_ok=True)
    rig = lv.Rig()
    n_points, n_tris, heavy, middle, forward = write_mesh(rig, os.path.join(OUT, "lord.bin"))
    frames = write_anims(rig, os.path.join(OUT, "lord_anims.bin"))
    keep = mouth_mask(rig)
    for i, (turn, sat, val) in enumerate(VARIANTS):
        variant(rig.texture, turn, sat, val, keep).save(os.path.join(TEX, "lord_%d.png" % i), optimize=True)
    print("lord: %d bones, %d vertices (%d with more than %d weights, the strongest kept), %d triangles, %d frames; swim middle %s "
          "forward %s" % (len(rig.bones), n_points, heavy, MAX_WEIGHTS, n_tris, frames, np.round(middle, 1), np.round(forward, 3)))


if __name__ == "__main__":
    main()
