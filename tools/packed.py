#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The jar kept small: the last step before it is written (build.py). Nothing here changes a file of the repository; each function takes what
would have gone into the jar and gives the same thing in fewer bytes.

  model(data)     a rigged model (.sry), the homies (.hom), gzip streams of big-endian records, or the scrap arm's boxes and poses
                  (foundry.bin, the same without gzip), laid out by columns ("HXP1"), read back by com.hexhaki.piece.Packed. Whole
                  numbers come back exactly; 32-bit floats (a clip's places and sizes) come back to the nearest 1/16384.
  mesh(data)      a blade, sheath or gun (.hkm format 2, tools/katana_mesh.py) as format 3, read by client/sword/KatanaMesh: the same
                  quads with the same corners, each corner told by how it differs from its neighbours in the quad.
  atlas(png, ms)  a blade's atlas with the texels no quad of its meshes {ms} comes near painted flat.
  write(path, e)  the jar itself, every entry deflated as tightly as the format allows, or stored where that is no smaller.

"HXP1", big endian: int32 length once read back, int32 sections; each section: int32 n, n bytes as they are, int32 records, uint16
fields, their widths (1, 2 or 4 bytes), then every field: uint8 mode, its byte planes (the highest first). Modes: 0 as it is, 1 the zigzag
of the difference from the record before, 2 that of the difference's own difference, 3 and 4 as 1 and 2 for a float held in 1/16384ths.
After the last section: int32 n, n bytes.
"""
import gzip
import io
import struct
import zlib

import numpy as np

FIXED = 16384


# ---------------------------------------------------------------------------------------------------------------- the rigged models

class Walk:
    """Along a model's bytes, noting where its runs of equal records lie: (start, count, field widths)."""

    def __init__(self, data):
        self.data = data
        self.at = 0
        self.runs = []

    def take(self, kind):
        value = struct.unpack_from(">" + kind, self.data, self.at)[0]
        self.at += struct.calcsize(">" + kind)
        return value

    def text(self):
        self.at += 2 + struct.unpack_from(">H", self.data, self.at)[0]

    def run(self, count, widths):
        self.runs.append((self.at, count, tuple(widths)))
        self.at += count * sum(widths)

    def done(self):
        if self.at != len(self.data):
            raise RuntimeError(f"packed.py: a model of {len(self.data)} bytes was read to {self.at}")
        return self.runs


def boxes(walk):
    count = walk.take("i")
    walk.run(count, [1] * 3 + [4] * 24)


def foundry(walk):
    """jiki/Foundry: two rigs (bodies of boxes, six clips of a 3 x 4 matrix a body), then eleven loose parts."""
    for _ in range(2):
        bodies = walk.take("i")
        for _ in range(bodies):
            walk.take("B")
            boxes(walk)
        for _ in range(6):
            walk.run(walk.take("i"), [4] * (12 * bodies))
    for _ in range(11):
        boxes(walk)
    return walk.done()


def runs(data):
    """The runs of {data}: a .sry's (dragon/DragonModel.read), a .hom's (soru/HomieModel.read) or the foundry's."""
    walk = Walk(data)
    magic = data[:4]
    walk.at = 4
    version = walk.take("i")
    if magic == b"HOMI" and version == 1:
        for _ in range(walk.take("i")):
            walk.text()
            for _ in range(walk.take("i")):
                walk.text()
                walk.at += 14
                vertices, triangles = walk.take("i"), walk.take("i")
                walk.run(vertices, [2] * 3 + [1] * 6)
                walk.run(triangles, [2] * 3)
        return walk.done()
    if magic != b"SRY1":
        walk.at = 0
        return foundry(walk)
    if version not in (1, 2, 3):
        raise RuntimeError(f"packed.py: a model of version {version}")
    for _ in range(walk.take("i")):
        walk.text()
        walk.at += 2 + 4 * 22
    for _ in range(walk.take("i")):
        walk.text()
        walk.at += 1
        vertices, quads = walk.take("i"), walk.take("i")
        walk.run(vertices, [2] * 5 + [1] * 3 + ([2] if version >= 3 else [1]) * 4 + [1] * 4 + ([1] * 3 if version >= 2 else []))
        walk.run(quads, [2] * 4)
    for _ in range(walk.take("i")):
        walk.text()
        walk.at += 4
        frames, channels = walk.take("i"), walk.take("i")
        for _ in range(channels):
            walk.at += 2
            walk.run(frames, [2] * 4 if walk.take("b") == 0 else [4] * 3)
    return walk.done()


def zigzag(values, bits):
    """Differences wrapped to {bits} and folded: 0, -1, 1, -2, ... as 0, 1, 2, 3, ..."""
    whole = (1 << bits) - 1
    half = 1 << (bits - 1)
    values = ((values + half) & whole) - half
    return ((values << 1) ^ (values >> (bits - 1))) & whole


def spread(values, width):
    """{values} as {width} byte planes, the highest first."""
    return b"".join((values >> (8 * (width - 1 - k)) & 255).astype(np.uint8).tobytes() for k in range(width))


def step(values, times):
    for _ in range(times):
        values = np.diff(values, prepend=0)
    return values


def unfolded(values):
    return (values >> 1) ^ -(values & 1)


def column(field, width):
    """The shortest of a field's modes: its mode and its planes (read back here, so that a jar never holds a field that is not itself)."""
    values = np.zeros(len(field), np.int64)
    for k in range(width):
        values = values << 8 | field[:, k]
    ways = []
    if width == 4:
        real = np.ascontiguousarray(field).view(">f4")[:, 0].astype(np.float64)
        if np.isfinite(real).all() and (len(real) == 0 or np.abs(real).max() < 30000.0):
            held = np.rint(real * FIXED).astype(np.int64)
            ways = [(3, zigzag(step(held, 1), 32)), (4, zigzag(step(held, 2), 32))]
    if not ways:
        ways = [(0, values), (1, zigzag(step(values, 1), 8 * width)), (2, zigzag(step(values, 2), 8 * width))]
    held = held if ways[0][0] == 3 else values
    for mode, way in ways:
        back = way
        for _ in range((0, 1, 2, 1, 2)[mode]):
            back = np.cumsum(unfolded(back) if back is way else back)
        if ((back - held) & ((1 << (8 * width)) - 1)).any():
            raise RuntimeError(f"packed.py: a field that mode {mode} does not give back")
    planes = [(mode, spread(way, width)) for mode, way in ways]
    return min(planes, key=lambda p: len(zlib.compress(p[1], 6)))


def model(data):
    """{data} (gzip or not) by columns: see this module's own notes."""
    raw = gzip.decompress(data) if data[:2] == b"\x1f\x8b" else data
    out = [b"HXP1"]
    found = [r for r in runs(raw) if r[1] > 0]
    out.append(struct.pack(">ii", len(raw), len(found)))
    last = 0
    for at, count, widths in found:
        size = sum(widths)
        out.append(struct.pack(">i", at - last) + raw[last:at] + struct.pack(">iH", count, len(widths)) + bytes(widths))
        last = at + count * size
        records = np.frombuffer(raw, np.uint8, count * size, at).reshape(count, size)
        o = 0
        for width in widths:
            mode, planes = column(records[:, o:o + width], width)
            out.append(bytes([mode]) + planes)
            o += width
    out.append(struct.pack(">i", len(raw) - last) + raw[last:])
    return b"".join(out)


# --------------------------------------------------------------------------------------------------------- the blades and the guns

def unplanes(raw, at, count):
    """tools/katana_mesh.py planes undone: the values, and where they end."""
    p = np.frombuffer(raw, np.uint8, 3 * count, at).reshape(3, count).astype(np.int64)
    z = p[0] | p[1] << 8 | p[2] << 16
    return np.cumsum((z >> 1) ^ -(z & 1)), at + 3 * count


def opened(data):
    """A format 2 mesh: its head (through its groups), its corners' five columns, their normals, its quads."""
    raw = gzip.decompress(data)
    if raw[:4] != b"HKM2":
        raise RuntimeError("packed.py: not a format 2 mesh")
    at = 32
    vertices, quads, groups = struct.unpack_from("<iii", raw, at)
    at += 12
    for _ in range(groups):
        at += 2 + struct.unpack_from("<H", raw, at)[0] + 8
    head = raw[:at]
    columns = []
    for _ in range(5):
        values, at = unplanes(raw, at, vertices)
        columns.append(values)
    normals = np.frombuffer(raw, np.int8, 3 * vertices, at).reshape(3, vertices).T.astype(np.int64)
    corners, at = unplanes(raw, at + 3 * vertices, 4 * quads)
    if at != len(raw):
        raise RuntimeError("packed.py: a mesh longer than its quads")
    return head, np.stack(columns, 1), normals, corners.reshape(-1, 4)


def low(values, width):
    """{values} (0 or more) as byte planes, the lowest first."""
    values = np.asarray(values, np.int64)
    if len(values) and (values.min() < 0 or values.max() >= 1 << (8 * width)):
        raise RuntimeError("packed.py: a number too large for its planes")
    return b"".join((values >> (8 * k) & 255).astype(np.uint8).tobytes() for k in range(width))


def folded(values):
    values = np.asarray(values, np.int64)
    return (values << 1) ^ (values >> 63)


def mesh(data):
    """
    {data} (.hkm format 2) as format 3, not gzipped (the jar deflates it), without the vertices no quad has (a far model keeps those of
    the quads it left out). After the head (b"HKM3", version 3, the rest as in format 2):
      quads * 4 numbers  each corner: 0 a new vertex, or how many vertices back it was laid down
      vertices numbers   each new vertex in order: 0 a new place, or how many vertices back that very place was
      int32 places, then x, y, z of the new places, u, v of every vertex: each less what its quad foretells (the corner before it; the
                         fourth: the first and the third less the second; the first of a quad: the last new vertex)
      nx, ny, nz         each less the normal of the vertex at the same place, else of the corner before it, else of the last new vertex
    Numbers are three byte planes, the lowest first (differences folded), a normal's difference one byte (wrapped, folded).
    """
    head, columns, normals, quads = opened(data)
    columns, normals = columns.tolist(), normals.tolist()
    number = {}
    corners, same, places, coords, turns = [], [], [], [], []
    at_place = {}
    before, turned = [0] * 5, [0] * 3
    for quad in quads.tolist():
        for k, v in enumerate(quad):
            if v in number:
                corners.append(len(number) - number[v])
                continue
            corners.append(0)
            here, normal = columns[v], normals[v]
            if k == 0:
                told = before
            elif k < 3:
                told = columns[quad[k - 1]]
            else:
                a, b, c = (columns[q] for q in quad[:3])
                told = [a[j] + c[j] - b[j] for j in range(5)]
            place = tuple(here[:3])
            twin = at_place.get(place)
            if twin is None:
                same.append(0)
                places.append([here[j] - told[j] for j in range(3)])
                lean = normals[quad[k - 1]] if k else turned
            else:
                same.append(len(number) - number[twin])
                lean = normals[twin]
            coords.append([here[j] - told[j] for j in (3, 4)])
            turns.append([(normal[j] - lean[j] + 128 & 255) - 128 for j in range(3)])
            at_place[place] = v
            number[v] = len(number)
            before, turned = here, normal
    places = np.array(places, np.int64).reshape(-1, 3)
    coords = np.array(coords, np.int64).reshape(-1, 2)
    turns = np.array(turns, np.int64).reshape(-1, 3)
    out = [b"HKM3", struct.pack("<i", 3), head[8:32], struct.pack("<i", len(number)), head[36:], low(corners, 3), low(same, 3), struct.pack("<i", len(places))]
    out += [low(folded(places[:, j]), 3) for j in range(3)] + [low(folded(coords[:, j]), 3) for j in range(2)]
    out += [low(folded(turns[:, j]), 1) for j in range(3)]
    return b"".join(out)


# ------------------------------------------------------------------------------------------------------------------- the pictures

def png(image):
    out = io.BytesIO()
    image.save(out, "PNG", optimize=True)
    return out.getvalue()


# How far from a texel a quad covers another may still be sampled (texels): the blades' atlases are drawn unsmoothed.
NEAR = 2


def atlas(data, meshes):
    """A blade's atlas {data} with what no quad of {meshes} (format 2) covers, nor comes within NEAR texels of, painted flat."""
    from PIL import Image, ImageDraw, ImageFilter
    image = Image.open(io.BytesIO(data))
    image.load()
    mask = Image.new("L", image.size)
    draw = ImageDraw.Draw(mask)
    for packed in meshes:
        _, columns, _, quads = opened(packed)
        uv = columns[:, 3:5] / 65535.0 * np.array(image.size)
        for quad in quads:
            draw.polygon([tuple(uv[v]) for v in quad], fill=255, outline=255)
    used = np.asarray(mask.filter(ImageFilter.MaxFilter(2 * NEAR + 1))) > 0
    pixels = np.asarray(image.convert("RGBA")).copy()
    solid = bool((pixels[..., 3] == 255).all())
    pixels[~used] = (0, 0, 0, 255 if solid else 0)
    made = Image.fromarray(pixels)
    return png(made.convert("RGB") if solid else made)


# ----------------------------------------------------------------------------------------------------------------------- the jar

def tight(data):
    """{data} deflated as small as it goes, or None where it is no smaller."""
    import deflate
    made = deflate.deflate_compress(data, 12)
    return made if len(made) < len(data) else None


def write(path, entries):
    """A zip of {entries} (name: bytes) in their order; its times are the format's first day, so the same entries give the same file."""
    from concurrent.futures import ThreadPoolExecutor
    import os
    if len(entries) > 65534:
        raise RuntimeError("packed.py: more entries than a plain zip numbers")
    with ThreadPoolExecutor(max_workers=os.cpu_count() or 4) as pool:
        bodies = list(pool.map(tight, entries.values()))
    index = []
    at = 0
    with open(path, "wb") as out:
        for (name, data), body in zip(entries.items(), bodies):
            raw = name.encode("utf-8")
            method = 0 if body is None else 8
            body = data if body is None else body
            common = struct.pack("<HHHHHIIIHH", 20, 0x800 if len(raw) != len(name) else 0, method, 0, 0x21, zlib.crc32(data), len(body),
                                 len(data), len(raw), 0)
            out.write(b"PK\x03\x04" + common + raw + body)
            index.append(b"PK\x01\x02" + struct.pack("<H", 20) + common + struct.pack("<HHHII", 0, 0, 0, 0, at) + raw)
            at += 30 + len(raw) + len(body)
        whole = b"".join(index)
        out.write(whole + b"PK\x05\x06" + struct.pack("<HHHHIIH", 0, 0, len(index), len(index), len(whole), at, 0))
