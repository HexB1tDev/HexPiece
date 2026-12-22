#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Structure files (Minecraft 1.20.1 structure NBT, gzipped) read and drawn for judging
by eye: an isometric view from any of the four corners, each block a cube coloured from its name (by its material's words),
lit on three faces; jigsaw blocks marked (their connector's name), entities marked (our people). Used on
the pieces themselves and on whole villages laid out by tools/village3_layout.py (tools/village3_build.py's preview).

Usage: python3 tools/structure_view.py OUT.png FILE.nbt [FILE.nbt ...] [--corner=0..3] [--cut=Y]   (--cut: nothing from layer Y up,
to see inside)
"""
import gzip
import io
import os
import struct
import sys

from PIL import Image, ImageDraw


def read_nbt(data):
    """The root compound of an NBT file's bytes (gzipped or not) as plain Python values (lists, dicts, numbers, strings)."""
    if data[:2] == b"\x1f\x8b":
        data = gzip.decompress(data)
    f = io.BytesIO(data)
    tag = f.read(1)[0]
    n = struct.unpack(">H", f.read(2))[0]
    f.read(n)
    return _payload(f, tag)


def _payload(f, t):
    if t == 1:
        return struct.unpack(">b", f.read(1))[0]
    if t == 2:
        return struct.unpack(">h", f.read(2))[0]
    if t == 3:
        return struct.unpack(">i", f.read(4))[0]
    if t == 4:
        return struct.unpack(">q", f.read(8))[0]
    if t == 5:
        return struct.unpack(">f", f.read(4))[0]
    if t == 6:
        return struct.unpack(">d", f.read(8))[0]
    if t == 7:
        n = struct.unpack(">i", f.read(4))[0]
        return f.read(n)
    if t == 8:
        n = struct.unpack(">H", f.read(2))[0]
        return f.read(n).decode("utf-8", "replace")
    if t == 9:
        et = f.read(1)[0]
        n = struct.unpack(">i", f.read(4))[0]
        return [_payload(f, et) for _ in range(n)]
    if t == 10:
        d = {}
        while True:
            tt = f.read(1)[0]
            if tt == 0:
                return d
            n = struct.unpack(">H", f.read(2))[0]
            k = f.read(n).decode("utf-8")
            d[k] = _payload(f, tt)
    if t == 11:
        n = struct.unpack(">i", f.read(4))[0]
        return list(struct.unpack(">%di" % n, f.read(4 * n)))
    if t == 12:
        n = struct.unpack(">i", f.read(4))[0]
        return list(struct.unpack(">%dq" % n, f.read(8 * n)))
    raise ValueError(f"NBT tag {t}")


# a block's colour: by its exact name, else by the first of these words in it
WORDS = [
    ("water", (52, 96, 190)), ("lava", (230, 110, 20)), ("glass", (190, 220, 235)), ("leaves", (60, 120, 45)),
    ("grass_block", (92, 150, 56)), ("grass", (100, 160, 60)), ("fern", (80, 140, 60)), ("dirt_path", (150, 122, 70)),
    ("farmland", (110, 75, 45)), ("dirt", (120, 85, 55)), ("sand", (220, 205, 150)), ("gravel", (135, 128, 125)),
    ("deepslate", (62, 62, 68)), ("oxidized", (82, 162, 132)), ("copper", (190, 105, 78)), ("azalea", (105, 130, 50)), ("lightning_rod", (190, 105, 78)),
    ("warped", (45, 105, 104)), ("quartz_pillar", (236, 231, 224)), ("candle", (240, 220, 160)), ("brewing", (90, 80, 70)),
    ("jukebox", (110, 75, 50)), ("pressure_plate", (150, 120, 75)), ("chain", (80, 80, 90)), ("flower_pot", (150, 80, 50)),
    ("cobblestone", (122, 122, 122)), ("mossy", (100, 125, 90)), ("stone_brick", (122, 121, 122)), ("andesite", (135, 135, 135)),
    ("stone", (125, 125, 125)), ("brick", (150, 75, 60)), ("terracotta", (160, 95, 70)), ("concrete", (210, 210, 210)),
    ("white_wool", (235, 235, 235)), ("red_wool", (170, 40, 40)), ("wool", (200, 200, 200)), ("carpet", (190, 60, 60)),
    ("dark_oak", (66, 43, 21)), ("spruce", (110, 80, 45)), ("birch", (215, 200, 140)), ("jungle", (160, 115, 80)),
    ("acacia", (170, 90, 50)), ("mangrove", (115, 50, 45)), ("cherry", (225, 175, 170)), ("stripped_oak", (175, 140, 85)),
    ("oak_log", (105, 85, 50)), ("oak", (165, 132, 80)), ("planks", (165, 132, 80)), ("log", (100, 80, 50)), ("wood", (100, 80, 50)),
    ("hay", (205, 170, 40)), ("barrel", (130, 95, 55)), ("chest", (160, 115, 50)), ("crafting", (140, 100, 60)),
    ("furnace", (110, 110, 110)), ("smoker", (95, 85, 75)), ("lantern", (250, 200, 90)), ("torch", (255, 210, 100)),
    ("campfire", (230, 120, 40)), ("bell", (230, 190, 60)), ("iron", (200, 200, 205)), ("gold", (240, 200, 60)),
    ("flower", (230, 100, 150)), ("poppy", (220, 40, 40)), ("dandelion", (240, 220, 50)), ("wheat", (210, 190, 90)),
    ("carrots", (240, 140, 40)), ("potatoes", (200, 170, 90)), ("beetroots", (150, 40, 60)), ("pumpkin", (220, 130, 30)),
    ("melon", (110, 160, 50)), ("bed", (180, 40, 40)), ("bookshelf", (140, 100, 60)), ("snow", (245, 245, 250)),
    ("ice", (160, 200, 240)), ("quartz", (235, 230, 225)), ("prismarine", (90, 160, 150)), ("sea_lantern", (210, 235, 230)),
    ("wall", (120, 120, 120)), ("fence", (150, 120, 75)), ("door", (150, 115, 70)), ("trapdoor", (150, 115, 70)),
    ("ladder", (150, 115, 70)), ("sign", (170, 135, 85)), ("anvil", (70, 70, 75)), ("cauldron", (70, 70, 75)),
    ("composter", (120, 85, 45)), ("lectern", (150, 115, 70)), ("loom", (160, 130, 90)), ("stonecutter", (130, 130, 130)),
    ("grindstone", (140, 140, 140)), ("table", (140, 100, 60)), ("cobweb", (230, 230, 230)), ("vine", (60, 110, 40)),
    ("lily_pad", (40, 120, 40)), ("kelp", (60, 120, 50)), ("seagrass", (60, 130, 60)), ("coral", (220, 110, 140)),
]
SKIP = {"minecraft:air", "minecraft:structure_void", "minecraft:cave_air", "minecraft:void_air", "minecraft:barrier"}


# the sixteen dyes (a dyed block's colour; terracotta's muted)
DYES = [("light_blue", (58, 175, 217)), ("light_gray", (142, 142, 134)), ("white", (233, 236, 236)), ("orange", (240, 118, 19)),
        ("magenta", (189, 68, 179)), ("yellow", (248, 197, 39)), ("lime", (112, 185, 25)), ("pink", (237, 141, 172)),
        ("gray", (62, 68, 71)), ("cyan", (21, 137, 145)), ("purple", (121, 42, 172)), ("blue", (53, 57, 157)),
        ("brown", (114, 71, 40)), ("green", (84, 109, 27)), ("red", (160, 39, 34)), ("black", (20, 21, 25))]
DYED = ("wool", "carpet", "concrete", "terracotta", "stained_glass", "bed", "banner", "candle", "shulker", "glazed")
MORE = [("tuff", (108, 109, 102)), ("calcite", (223, 224, 220)), ("diorite", (190, 190, 192)), ("granite", (150, 105, 85)),
        ("bone_block", (229, 225, 207)), ("scaffolding", (170, 135, 75)), ("mushroom_stem", (203, 196, 185)),
        ("mushroom_block", (149, 111, 81)), ("tulip", (230, 120, 90)), ("orchid", (40, 160, 220)), ("allium", (180, 120, 220)),
        ("daisy", (235, 235, 220)), ("bluet", (220, 225, 235)), ("lily_of_the_valley", (230, 230, 230)), ("hopper", (70, 70, 75)),
        ("tripwire", (140, 140, 140)), ("bamboo", (195, 175, 85)), ("froglight", (245, 215, 140)), ("shroomlight", (240, 150, 70)),
        ("decorated_pot", (150, 80, 50)), ("note_block", (110, 75, 50)), ("ore", (125, 125, 125))]


def colour(name):
    n = name.split(":", 1)[-1]
    if any(k in n for k in DYED):
        for dye, c in DYES:
            if n.startswith(dye + "_"):
                if "terracotta" in n and "glazed" not in n:
                    return tuple(int(v * 0.6 + w * 0.4) for v, w in zip(c, (150, 95, 70)))
                return c
    for word, c in MORE:
        if word in n:
            return c
    for word, c in WORDS:
        if word in n:
            return c
    return (200, 0, 200)


def blocks_of(root):
    """[(x, y, z, name, nbt or None)] of a structure (its first palette)."""
    palette = root.get("palette") or (root.get("palettes") or [[]])[0]
    out = []
    for b in root.get("blocks", []):
        name = palette[b["state"]]["Name"]
        x, y, z = b["pos"]
        out.append((x, y, z, name, b.get("nbt")))
    return out


def turn(x, z, w, d, corner):
    """Block (x, z) of a w x d structure as seen from corner 0..3 (each a quarter turn)."""
    for _ in range(corner % 4):
        x, z, w, d = d - 1 - z, x, d, w
    return x, z, w, d


def render(placed, size=None, title="", s=8, people=(), marks=True):
    """An isometric view of blocks [(x, y, z, name, nbt)] (any extent); people [(x, y, z, colour)]."""
    pts = [b for b in placed if b[3] not in SKIP]
    if not pts:
        return Image.new("RGB", (200, 100), (120, 170, 210))
    xs = [b[0] for b in pts]
    ys = [b[1] for b in pts]
    zs = [b[2] for b in pts]
    x0, z0, y0 = min(xs), min(zs), min(ys)
    W = max(xs) - x0 + 1
    D = max(zs) - z0 + 1
    H = max(ys) - y0 + 1
    w = (W + D) * s + 40
    h = (W + D) * s // 2 + H * s + 60
    img = Image.new("RGB", (w, h), (150, 190, 225))
    dr = ImageDraw.Draw(img)
    ox = D * s + 20
    oy = H * s + 30
    jig = []
    for (x, y, z, name, nbt) in sorted(pts, key=lambda b: (b[0] + b[2], b[1])):
        x -= x0
        y -= y0
        z -= z0
        c = colour(name)
        px = ox + (x - z) * s
        py = oy + (x + z) * s // 2 - y * s
        top = [(px, py), (px + s, py + s // 2), (px, py + s), (px - s, py + s // 2)]
        left = [(px - s, py + s // 2), (px, py + s), (px, py + 2 * s), (px - s, py + s + s // 2)]
        right = [(px + s, py + s // 2), (px, py + s), (px, py + 2 * s), (px + s, py + s + s // 2)]
        dr.polygon(top, fill=c)
        dr.polygon(left, fill=tuple(int(k * 0.75) for k in c))
        dr.polygon(right, fill=tuple(int(k * 0.58) for k in c))
        if name == "minecraft:jigsaw" and marks:
            jig.append((px, py, (nbt or {}).get("name", "")))
    for px, py, label in jig:
        dr.ellipse((px - 3, py + s // 2 - 3, px + 3, py + s // 2 + 3), fill=(255, 0, 255))
    for (x, y, z, c) in people:
        px = ox + (x - x0 - (z - z0)) * s
        py = oy + (x - x0 + z - z0) * s // 2 - (y - y0) * s
        dr.rectangle((px - 3, py - 2 * s, px + 3, py + s // 2), fill=c, outline=(255, 255, 255))
    dr.text((8, 8), title, fill=(0, 0, 0))
    return img


def parted(state):
    """A block state's text ("oak_stairs[facing=north,half=bottom]", minecraft: understood) as (name, {property: value})."""
    name, _, rest = state.partition("[")
    return (name if ":" in name else "minecraft:" + name), dict(p.split("=", 1) for p in rest.rstrip("]").split(",") if p)


SIDES = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}


def _side(face, depth, y0=0, y1=16, a=0, b=16):
    """A plate {@code depth} sixteenths deep on the {@code face} side of its block, from a to b along it."""
    return {"north": (a, y0, 0, b, y1, depth), "south": (a, y0, 16 - depth, b, y1, 16), "west": (0, y0, a, depth, y1, b),
            "east": (16 - depth, y0, a, 16, y1, b)}[face]


OPPOSITE = {"north": "south", "south": "north", "west": "east", "east": "west"}


def shape(state, joined):
    """The boxes (sixteenths: x0, y0, z0, x1, y1, z1) a block is drawn as; {@code joined}: the sides a fence, a wall or a pane reaches to."""
    name, p = parted(state)
    n = name.split(":", 1)[1]
    f = p.get("facing", "north")
    if n.endswith("_slab"):
        return {"top": [(0, 8, 0, 16, 16, 16)], "double": [(0, 0, 0, 16, 16, 16)]}.get(p.get("type", "bottom"), [(0, 0, 0, 16, 8, 16)])
    if n.endswith("_stairs"):
        top = p.get("half") == "top"
        base = (0, 8, 0, 16, 16, 16) if top else (0, 0, 0, 16, 8, 16)
        y0, y1 = (0, 8) if top else (8, 16)
        turned = p.get("shape", "straight")
        step = _side(f, 8, y0, y1)
        if turned.startswith("outer"):
            side = (_left if turned.endswith("left") else _right)(f)
            o = _side(side, 8, y0, y1)
            step = (max(step[0], o[0]), y0, max(step[2], o[2]), min(step[3], o[3]), y1, min(step[5], o[5]))
        elif turned.startswith("inner"):
            return [base, step, _side((_left if turned.endswith("left") else _right)(f), 8, y0, y1)]
        return [base, step]
    if n.endswith("trapdoor"):
        if p.get("open") == "true":
            return [_side(OPPOSITE[f], 3)]
        return [(0, 13, 0, 16, 16, 16)] if p.get("half") == "top" else [(0, 0, 0, 16, 3, 16)]
    if n.endswith("_door"):
        return [_side(OPPOSITE[f], 3)]
    if n.endswith("fence_gate"):
        return [(0, 5, 6, 16, 16, 10) if f in ("north", "south") else (6, 5, 0, 10, 16, 16)]
    if any(n.endswith(t) for t in ("_fence", "_wall", "_pane", "iron_bars")):
        r = 4 if n.endswith("_wall") else 2 if n.endswith("_fence") else 1
        out = [(8 - r, 0, 8 - r, 8 + r, 16, 8 + r)]
        for s, (dx, dz) in SIDES.items():
            if s in joined:
                out.append((8 - r if dx == 0 else (0 if dx < 0 else 8), 0, 8 - r if dz == 0 else (0 if dz < 0 else 8),
                            8 + r if dx == 0 else (8 if dx < 0 else 16), 14 if r > 2 else 16, 8 + r if dz == 0 else (8 if dz < 0 else 16)))
        return out
    if n.endswith("carpet") or n.endswith("pressure_plate") or n in ("snow", "lily_pad"):
        return [(0, 0, 0, 16, 1, 16)]
    if n.endswith("_bed"):
        return [(0, 3, 0, 16, 9, 16)]
    if n in ("lantern", "soul_lantern"):
        return [(5, 1, 5, 11, 9, 11)] if p.get("hanging") == "true" else [(5, 0, 5, 11, 8, 11)]
    if n == "chain":
        return [(7, 0, 7, 9, 16, 9)] if p.get("axis", "y") == "y" else [(0, 7, 7, 16, 9, 9)] if p["axis"] == "x" else [(7, 7, 0, 9, 9, 16)]
    if n.endswith("candle") or n.startswith("potted_") or n == "flower_pot":
        return [(5, 0, 5, 11, 6, 11)] + ([(4, 6, 4, 12, 14, 12)] if n.startswith("potted_") else [])
    if n.endswith("wall_banner") or n.endswith("wall_sign") or n == "ladder" or n.endswith("wall_fan"):
        return [_side(OPPOSITE[f], 2)]
    if n.endswith("wall_torch"):
        return [_side(OPPOSITE[f], 4, 4, 14, 6, 10)]
    if n.endswith("torch") or n.endswith("_banner"):
        return [(7, 0, 7, 9, 10, 9)]
    if n in ("vine", "glow_lichen"):
        return [_side(s, 1) for s in SIDES if p.get(s) == "true"]
    if n in ("lectern", "enchanting_table", "brewing_stand", "cauldron", "water_cauldron", "decorated_pot", "bell", "grindstone"):
        return [(2, 0, 2, 14, 13, 14)]
    if n == "dirt_path" or n == "farmland":
        return [(0, 0, 0, 16, 15, 16)]
    if n == "water":
        return [(0, 0, 0, 16, 14, 16)]
    if any(w in n for w in ("tulip", "poppy", "dandelion", "daisy", "bluet", "orchid", "allium", "lily_of", "cornflower", "rose_bush",
                            "peony", "lilac", "grass", "fern", "wheat", "carrots", "sapling", "sunflower")) and n != "grass_block":
        return [(4, 0, 4, 12, 13, 12)]
    if n.endswith("button") or n == "tripwire_hook" or n == "lever":
        return [_side(OPPOSITE[f], 2, 5, 11, 5, 11)]
    if n.endswith("_head") or n == "scaffolding" or n == "campfire":
        return [(1, 0, 1, 15, 8, 15)]
    if n in ("end_rod", "lightning_rod"):
        return [(7, 0, 7, 9, 16, 9)]
    return [(0, 0, 0, 16, 16, 16)]


def _left(f):
    return {"north": "west", "west": "south", "south": "east", "east": "north"}[f]


def _right(f):
    return {"north": "east", "east": "south", "south": "west", "west": "north"}[f]


def solid(state):
    """Whether a block fills its whole cube (what stands on it, hangs from it or leans on it is held)."""
    return shape(state, ()) == [(0, 0, 0, 16, 16, 16)]


def seen(blocks, title="", s=12, corner=0, sky=(150, 190, 225)):
    """
    An isometric view of {(x, y, z): state text}, each block in its own shape (slabs, stairs, fences, doors, panes ... as they are), from
    any of the four corners (0: from the south east; each more a quarter turn on). Only what can be seen from there is drawn.
    """
    if corner % 4:
        flat = {}
        for (x, y, z), state in blocks.items():
            for _ in range(corner % 4):
                x, z = -z, x
            flat[(x, y, z)] = turned(state, corner % 4)
        blocks = flat
    kept = {k: v for k, v in blocks.items() if parted(v)[0] not in SKIP}
    full = {k for k, v in kept.items() if solid(v) and "glass" not in v and "leaves" not in v}
    shown = [(k, v) for k, v in kept.items()
             if not ((k[0] + 1, k[1], k[2]) in full and (k[0], k[1] + 1, k[2]) in full and (k[0], k[1], k[2] + 1) in full)]
    x0, x1 = min(k[0] for k in kept), max(k[0] for k in kept)
    y0, y1 = min(k[1] for k in kept), max(k[1] for k in kept)
    z0, z1 = min(k[2] for k in kept), max(k[2] for k in kept)
    w = (x1 - x0 + z1 - z0 + 2) * s + 40
    h = (x1 - x0 + z1 - z0 + 2) * s // 2 + (y1 - y0 + 1) * s + 60
    img = Image.new("RGB", (w, h), sky)
    dr = ImageDraw.Draw(img, "RGBA")
    ox, oy = (z1 - z0 + 1) * s + 20, (y1 - y0 + 1) * s + 30

    def at(x, y, z):
        return ox + (x - z) * s, oy + (x + z) * s / 2 - y * s

    for (x, y, z), state in sorted(shown, key=lambda b: (b[0][0] + b[0][2] + b[0][1], b[0][1])):
        n = parted(state)[0]
        joined = ()
        if any(n.endswith(t) for t in ("_fence", "_wall", "_pane", "iron_bars")):
            joined = [d for d, (dx, dz) in SIDES.items() if (x + dx, y, z + dz) in full or (x + dx, y, z + dz) in kept and any(
                parted(kept[(x + dx, y, z + dz)])[0].endswith(t) for t in ("_fence", "_wall", "_pane", "iron_bars", "glass", "fence_gate"))]
        c = colour(n)
        a = 110 if "glass" in n else 170 if n.endswith(":water") else 255
        shades = 1.0 + (((x * 73 + y * 151 + z * 37) % 7) - 3) * 0.012  # a touch of difference, so blocks of one kind can be told apart
        for (bx0, by0, bz0, bx1, by1, bz1) in sorted(shape(state, joined), key=lambda b: (b[0] + b[2] + b[1])):
            ax, ay, az = x - x0 + bx0 / 16, y - y0 + by0 / 16, z - z0 + bz0 / 16
            cx, cy, cz = x - x0 + bx1 / 16, y - y0 + by1 / 16, z - z0 + bz1 / 16
            for k, face in ((1.0, (at(ax, cy, az), at(cx, cy, az), at(cx, cy, cz), at(ax, cy, cz))),
                            (0.78, (at(ax, cy, cz), at(cx, cy, cz), at(cx, ay, cz), at(ax, ay, cz))),
                            (0.6, (at(cx, cy, az), at(cx, cy, cz), at(cx, ay, cz), at(cx, ay, az)))):
                dr.polygon(face, fill=tuple(min(255, int(v * k * shades)) for v in c) + (a,))
    dr.text((8, 8), title, fill=(0, 0, 0))
    return img


ROUND = ["north", "east", "south", "west"]


def turned(state, quarters):
    """A block state turned {@code quarters} quarter turns clockwise as seen from above."""
    name, p = parted(state)
    q = quarters % 4
    if not q or not p:
        return state
    out = {}
    for k, v in p.items():
        if k in ROUND:
            out[ROUND[(ROUND.index(k) + q) % 4]] = v
        elif v in ROUND:
            out[k] = ROUND[(ROUND.index(v) + q) % 4]
        elif k == "axis" and q % 2 and v in "xz":
            out[k] = "z" if v == "x" else "x"
        elif k == "rotation":
            out[k] = str((int(v) + 4 * q) % 16)
        else:
            out[k] = v
    return name + "[" + ",".join(f"{k}={v}" for k, v in sorted(out.items())) + "]"


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    opts = dict(a[2:].split("=", 1) for a in sys.argv[1:] if a.startswith("--") and "=" in a)
    corner = int(opts.get("corner", "0"))
    cut = int(opts["cut"]) if "cut" in opts else None
    out, files = args[0], args[1:]
    tiles = []
    for path in files:
        root = read_nbt(open(path, "rb").read())
        size = root["size"]
        placed = []
        for (x, y, z, name, nbt) in blocks_of(root):
            if cut is not None and y >= cut:
                continue
            tx, tz, _, _ = turn(x, z, size[0], size[2], corner)
            placed.append((tx, y, tz, name, nbt))
        people = []
        for e in root.get("entities", []):
            x, y, z = e["blockPos"]
            tx, tz, _, _ = turn(x, z, size[0], size[2], corner)
            people.append((tx, y, tz, (40, 80, 220)))
        tiles.append(render(placed, title=f"{os.path.basename(path)} {size}", people=people))
    width = sum(t.width for t in tiles)
    height = max(t.height for t in tiles)
    sheet = Image.new("RGB", (width, height), (255, 255, 255))
    x = 0
    for t in tiles:
        sheet.paste(t, (x, 0))
        x += t.width
    sheet.save(out)
    print(out)


if __name__ == "__main__":
    main()
