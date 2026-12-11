#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.1.9 (the owner, of the ships' middle floor: "the seats in the middle floor are super pointless, should be decorations, a room and lots
of upgradable storage"): the stores crates, one line of four that a crate climbs in place, its contents kept:

  Stores Crate (27 slots) -> Iron-Banded Crate (36) -> Brass-Bound Crate (45) -> Strongroom Chest (54)

Each is built here as the cabin collection builds its pieces (tools/dockyard_assets.py takes them in with the collection's own): a
GeckoLib model of plain cubes, its floor centre its pivot, its front to the north (-z), every face drawn from the collection's own atlas
(textures/dockyard.png, the same 64-pixel material swatches the ships' atlases share) at the collection's own density (about three
texels to four model pixels). All four have the one size, so one place takes each and a crate is swapped for the next in place.
"""
import json

# the collection's swatches (textures/dockyard.png, 64 x 64 texels each): their top-left corners
OAK = (0, 0)
WALNUT = (64, 0)
CHARCOAL = (128, 0)
BRASS = (256, 0)
SLATS = (320, 0)
STEEL = (384, 0)
DARK_IRON = (448, 0)
LINEN = (64, 64)
GOLD = (320, 64)
BLACK = (128, 128)
MAHOGANY = (320, 128)

DENSITY = 0.75  # texels a model pixel (the collection's: a 14.88-pixel box face on 11 texels)

# the one size (model pixels): 15 wide, 12 deep, 14.4 high, every one of the four (a crate stacked on any of them rests at H: its
# lid's battens, its corner caps)
W, D, H = 15.0, 12.0, 14.4

# the line, lowest first: id, name, rows of nine, the next one up and what climbing to it takes (besides the crate itself)
LINE = [
    ("stores_crate", "Stores Crate", 3),
    ("iron_banded_crate", "Iron-Banded Crate", 4),
    ("brass_bound_crate", "Brass-Bound Crate", 5),
    ("strongroom_chest", "Strongroom Chest", 6),
]
FAMILY = "stores_crate"


def face(swatch, a, b, k, flip=False):
    """One face's uv: a by b model pixels sampled from {@code swatch} at the collection's density, set in from its corner by a little
    that differs cube to cube (k) so two neighbours do not show the same grain; up and down faces as the collection writes them
    (from their far corner, negative sizes)."""
    ua = max(1.0, min(64.0, round(a * DENSITY)))
    vb = max(1.0, min(64.0, round(b * DENSITY)))
    du = (k * 11) % max(1, int(64 - ua) + 1)
    dv = (k * 7) % max(1, int(64 - vb) + 1)
    u0, v0 = swatch[0] + du, swatch[1] + dv
    if flip:
        return {"uv": [u0 + ua, v0 + vb], "uv_size": [-ua, -vb]}
    return {"uv": [u0, v0], "uv_size": [ua, vb]}


class Model:
    def __init__(self):
        self.cubes = []

    def box(self, x0, x1, y0, y1, z0, z1, swatch, top=None):
        """A cube from x0..x1, y0..y1, z0..z1 (model pixels, the game's x: +x her starboard as she faces north), its sides from
        {@code swatch} and its top and bottom from {@code top} (the same if none)."""
        k = len(self.cubes)
        sx, sy, sz = x1 - x0, y1 - y0, z1 - z0
        t = top or swatch
        # GeckoLib's x is mirrored: a cube from x0..x1 in the game is written from -x1
        self.cubes.append({
            "origin": [round(-x1, 4), round(y0, 4), round(z0, 4)], "size": [round(sx, 4), round(sy, 4), round(sz, 4)],
            "uv": {"north": face(swatch, sx, sy, k), "south": face(swatch, sx, sy, k + 1), "east": face(swatch, sz, sy, k + 2),
                   "west": face(swatch, sz, sy, k + 3), "up": face(t, sx, sz, k, flip=True), "down": face(t, sx, sz, k + 1, flip=True)}})

    def geo(self, name):
        return {"format_version": "1.12.0", "minecraft:geometry": [{
            "description": {"identifier": f"geometry.{name}", "texture_width": 512, "texture_height": 512,
                            "visible_bounds_width": 2, "visible_bounds_height": 2, "visible_bounds_offset": [0, 0.5, 0]},
            "bones": [{"name": "root", "pivot": [0, 0, 0], "cubes": self.cubes}]}]}


def crate(m, body, frame, lid, rope=LINEN):
    """The crate all four are: a body of boards between four corner posts, a rail round its foot and round its head, a lid over it, a
    rope handle each side."""
    hw, hd = W / 2.0, D / 2.0
    m.box(-hw + 0.6, hw - 0.6, 0.4, 12.6, -hd + 0.6, hd - 0.6, body, top=OAK)  # the boards
    for sx in (-1, 1):
        for sz in (-1, 1):
            x0, x1 = sorted((sx * (hw - 1.6), sx * hw))
            z0, z1 = sorted((sz * (hd - 1.6), sz * hd))
            m.box(x0, x1, 0.0, 13.0, z0, z1, frame)  # a corner post
    for y0, y1 in ((0.0, 1.4), (11.4, 13.0)):  # the rails at its foot and head, front and back, then its sides
        for sz in (-1, 1):
            z0, z1 = sorted((sz * (hd - 0.9), sz * (hd - 0.1)))
            m.box(-hw + 1.6, hw - 1.6, y0, y1, z0, z1, frame)
        for sx in (-1, 1):
            x0, x1 = sorted((sx * (hw - 0.9), sx * (hw - 0.1)))
            m.box(x0, x1, y0, y1, -hd + 1.6, hd - 1.6, frame)
    m.box(-hw - 0.3, hw + 0.3, 13.0, 14.0, -hd - 0.3, hd + 0.3, lid)  # the lid, its edge proud of the posts
    if rope:
        for sx in (-1, 1):  # a rope handle: two knots and the grip between them
            x0, x1 = sorted((sx * hw, sx * (hw + 0.6)))
            for z in (-2.4, 1.6):
                m.box(x0, x1, 8.4, 9.4, z, z + 0.8, rope)
            g0, g1 = sorted((sx * (hw + 0.6), sx * (hw + 1.1)))
            m.box(g0, g1, 7.6, 8.4, -2.4, 2.4, rope)


def bands(m, metal, ys=((3.2, 4.4), (8.6, 9.8))):
    """Bands of metal round the body, a little proud of its posts."""
    hw, hd = W / 2.0, D / 2.0
    for y0, y1 in ys:
        m.box(-hw - 0.25, hw + 0.25, y0, y1, -hd - 0.25, -hd + 0.05, metal)
        m.box(-hw - 0.25, hw + 0.25, y0, y1, hd - 0.05, hd + 0.25, metal)
        for sx in (-1, 1):
            x0, x1 = sorted((sx * (hw - 0.05), sx * (hw + 0.25)))
            m.box(x0, x1, y0, y1, -hd - 0.05, hd + 0.05, metal)


def caps(m, metal, size=2.2):
    """Corner caps over the lid's four corners and the posts' feet."""
    hw, hd = W / 2.0, D / 2.0
    for sx in (-1, 1):
        for sz in (-1, 1):
            x0, x1 = sorted((sx * (hw + 0.45), sx * (hw + 0.45 - size)))
            z0, z1 = sorted((sz * (hd + 0.45), sz * (hd + 0.45 - size)))
            m.box(x0, x1, 12.8, H, z0, z1, metal)
            x0, x1 = sorted((sx * (hw + 0.2), sx * (hw + 0.2 - size)))
            z0, z1 = sorted((sz * (hd + 0.2), sz * (hd + 0.2 - size)))
            m.box(x0, x1, 0.0, 1.0, z0, z1, metal)


def lock(m, plate, hole=BLACK, wide=2.4, tall=3.2, y=9.6):
    """A lock plate on its front under the lid's edge, its keyhole black."""
    hd = D / 2.0
    m.box(-wide / 2.0, wide / 2.0, y, y + tall, -hd - 0.55, -hd - 0.15, plate)
    m.box(-0.35, 0.35, y + 0.7, y + 1.9, -hd - 0.65, -hd - 0.5, hole)


def straps(m, metal, xs=(-4.2, 3.0)):
    """Two straps over the lid, down its front and back."""
    hd = D / 2.0
    for x in xs:
        m.box(x, x + 1.2, 14.0, 14.3, -hd - 0.35, hd + 0.35, metal)
        for sz in (-1, 1):
            z0, z1 = sorted((sz * (hd + 0.05), sz * (hd + 0.35)))
            m.box(x, x + 1.2, 7.0, 14.0, z0, z1, metal)


def models():
    """{id: GeckoLib model (dict)} for the line."""
    out = {}
    m = Model()
    crate(m, SLATS, WALNUT, OAK)
    for x in (-5.2, 3.6):  # two battens across its lid
        m.box(x, x + 1.6, 14.0, H, -D / 2.0 - 0.1, D / 2.0 + 0.1, WALNUT)
    out["stores_crate"] = m.geo("stores_crate")

    m = Model()
    crate(m, SLATS, WALNUT, OAK)
    bands(m, STEEL)
    caps(m, STEEL, size=1.9)
    lock(m, STEEL, wide=1.8, tall=2.6, y=10.0)
    out["iron_banded_crate"] = m.geo("iron_banded_crate")

    m = Model()
    crate(m, MAHOGANY, WALNUT, MAHOGANY)
    straps(m, BRASS)
    caps(m, BRASS)
    lock(m, BRASS)
    out["brass_bound_crate"] = m.geo("brass_bound_crate")

    m = Model()
    crate(m, DARK_IRON, CHARCOAL, DARK_IRON, rope=None)
    bands(m, GOLD, ys=((0.0, 0.8), (12.2, 13.0)))
    caps(m, GOLD, size=2.4)
    m.box(-W / 2.0 + 1.0, W / 2.0 - 1.0, 14.0, 14.3, -D / 2.0 + 1.0, D / 2.0 - 1.0, DARK_IRON)  # its lid's raised top
    lock(m, GOLD, wide=3.4, tall=4.0, y=8.8)
    for sx in (-1, 1):  # iron grips each side
        x0, x1 = sorted((sx * (W / 2.0), sx * (W / 2.0 + 0.9)))
        m.box(x0, x1, 8.2, 9.0, -2.6, 2.6, STEEL)
    out["strongroom_chest"] = m.geo("strongroom_chest")
    return out


def bounds():
    """The box all four stand in (blocks, about the floor centre): every part of every one of them."""
    lo, hi = [0.0, 0.0, 0.0], [0.0, 0.0, 0.0]
    for geo in models().values():
        for c in geo["minecraft:geometry"][0]["bones"][0]["cubes"]:
            o, s = c["origin"], c["size"]
            box = (-(o[0] + s[0]), o[1], o[2], -o[0], o[1] + s[1], o[2] + s[2])
            for k in range(3):
                lo[k] = min(lo[k], box[k] / 16.0)
                hi[k] = max(hi[k], box[k + 3] / 16.0)
    w = max(-lo[0], hi[0])
    return [[round(-w, 4), 0.0, round(lo[2], 4)], [round(w, 4), round(hi[1], 4), round(hi[2], 4)]]


def catalogue():
    """The line's entries for the collection's catalogue (items.json): as the collection writes its own pieces, with each one's rows,
    its line ("family": a place that takes a crate on top takes any of the line) and the next one up."""
    box = bounds()
    out = []
    for k, (cid, _, rows) in enumerate(LINE):
        entry = {"id": cid, "category": "storage", "behavior": "stores_storage", "bounds": box, "pivot": "floor_center",
                 "geometry": f"hexpiece:geo/dockyard/{cid}.geo.json", "texture": "hexpiece:textures/dockyard.png",
                 "craftable": True, "removable": True, "rows": rows, "family": FAMILY}
        if k + 1 < len(LINE):
            entry["upgrade_to"] = LINE[k + 1][0]
        out.append(entry)
    return out


def names():
    return {cid: name for cid, name, _ in LINE}


if __name__ == "__main__":
    for cid, geo in models().items():
        print(cid, len(geo["minecraft:geometry"][0]["bones"][0]["cubes"]), "cubes", json.dumps(geo)[:0])
