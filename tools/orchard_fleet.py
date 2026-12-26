# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The four Orchard hulls (input/orchard/Fleet: Pipit, Clover, Kestrel, Crownwake) as the game sails them: designs of the fleet's three
sizes, for players alone (fleet/ShipType.design; no NPC sails one). A fifth is grown from one of them ("of": the Clover as a flagship).

Their files stay as they came. This composes, at build time, the fleet pack's entries for each of them (build.FleetPack reads them after
its own), so that every step the present hulls take is theirs too:
- the definition: her size, strength, price and the hull after hers in the pirates' line, her points as the game reads them (the helm
  steers, the winch weighs the anchor), her gun places;
- the model: the base hull's anchor and chain hung at her port bow, the bones of her guns;
- the clips: her own sway, sails, wind and ensigns, and from the base hull what she came without (the helm, the rudder, the anchor, a
  hit, sinking, every gun's);
- the atlas: her own woods and lawn, the fleet's materials in the cells she left empty (iron, steel, gold, every colour a carving or a
  gun is drawn with), the fleet's banner on her heraldic sails and ensigns; her own parchment stays as the plain cloth;
- the guns: the base hull's own, copied slot for slot (the same names, so a ship refitted from one design to another keeps the guns she
  has), each at a place of the hull's own on a low timber bed that lifts its barrel over her rail. The bed comes and goes with the gun.

The base hull is the pirates' of the same size: the Cinderfin Sloop for the Pipit, the Emberwake Brig for the Clover and the Kestrel, the
Vermilion Wyrm for the Crownwake and the Grand Clover. Her figureheads are that hull's fittings, moved to her stem (carvings()).

Definitions count in blocks (+x starboard, +y up, -z bow), models in sixteenths with x the other way round.
"""
import base64
import io
import json
import math
import os
import zlib

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SOURCE = os.path.join(ROOT, "input", "orchard", "Fleet", "HexPiece_Fleet")
PLANS = os.path.join(ROOT, "input", "orchard", "Fleet", "Planning")
ICONS = os.path.join(ROOT, "input", "orchard", "Fleet", "Icons")
PACK = "HexPiece_Fleet/"

# How far over the deck a gun's bed lifts it, by base hull: its barrel level clears a rail 1.04 blocks high.
LIFT = {"cinderfin_sloop": 0.36, "pirate_brig": 0.36, "vermilion_wyrm": 0.46}


def broadside(rows, names):
    """{gun: (x, deck height, z)} of a broadside: {@code rows} of (starboard x, height, z) bow to stern, {@code names} port and
    starboard name patterns."""
    out = {}
    for side, pattern in zip((-1, 1), names):
        for i, (x, y, z) in enumerate(rows):
            out[pattern.format(i + 1)] = (side * x, y, z)
    return out


NUMBERED = ("port_{}", "starboard_{}")
DESIGNS = {
    "pipit": {
        "base": "cinderfin_sloop", "tier": 1, "price": 900, "upgrade_to": "pirate_brig",
        "guns": broadside([(2.5, 3.0, -5.0)], ("port_gun", "starboard_gun")),
        "anchor": (-3.47, 3.42, -7.6), "rail": 2.7, "carving": (0.0, 1.4, -1.6),
    },
    "clover": {
        "base": "pirate_brig", "tier": 2, "price": 4200, "upgrade_to": "grand_clover",
        "guns": broadside([(4.91, 3.0, -8.25), (5.91, 3.0, -1.6), (5.91, 3.0, 0.65)], NUMBERED),
        "anchor": (-5.36, 3.92, -12.0), "rail": 4.46, "carving": (0.0, 1.5, -1.9),
    },
    "kestrel": {
        "base": "pirate_brig", "tier": 2, "price": 4200, "upgrade_to": "vermilion_wyrm",
        "guns": broadside([(2.98, 3.0, -7.5), (3.91, 3.0, 1.2), (3.91, 3.0, 4.2)], NUMBERED),
        "anchor": (-3.26, 3.42, -12.9), "rail": 2.53, "carving": (0.0, 0.55, -5.8),
    },
    "crownwake": {
        "base": "vermilion_wyrm", "tier": 3, "price": 16000, "upgrade_to": None,
        "guns": {**broadside([(5.87, 6.0, -11.9), (6.75, 6.0, -8.0), (6.93, 6.0, -4.1), (6.93, 6.0, -0.2), (6.93, 6.0, 3.7)], NUMBERED),
                 "chaser_port": (-1.9, 8.0, -17.9), "chaser_starboard": (1.9, 8.0, -17.9)},
        "anchor": (-6.99, 7.47, -15.2), "rail": 5.82, "carving": (0.0, 0.3, -2.4),
    },
    # 1.8.9: the Clover grown into a flagship, her model and her lawn as they are ("of": whose files she is made of), so that her captain
    # keeps the garden to the end: a flagship's hull and guns, and the Clover's own carvings, which fit her stem
    "grand_clover": {
        "of": "clover", "name": "Grand Clover", "base": "vermilion_wyrm", "tier": 3, "price": 16000, "upgrade_to": None,
        "guns": {**broadside([(4.91, 3.0, -8.25), (5.91, 3.0, -1.6), (5.91, 3.0, 0.65), (5.91, 3.0, 5.15), (6.12, 3.0, 7.4)], NUMBERED),
                 "chaser_port": (-1.9, 4.5, -12.0), "chaser_starboard": (1.9, 4.5, -12.0)},
        "anchor": (-5.36, 3.92, -12.0), "rail": 4.46, "carvings": "pirate_brig", "carving": (0.0, 1.5, -1.9),
    },
}
STRENGTH = {"pipit": 450, "clover": 1000, "kestrel": 850, "crownwake": 1400, "grand_clover": 1400}


def source(ship):
    """Whose files a design is made of: her own, or the design's she is grown from."""
    return DESIGNS[ship].get("of", ship)


# The clips a design takes from her base hull (her own keep the rest); a gun's come with the gun.
BASE_CLIPS = ("turn_port", "turn_starboard", "helm_rotate", "rudder_turn", "lower_anchor", "weigh_anchor", "damage", "sink")
GUN_CLIPS = ("traverse", "elevate", "fire", "reload")

# Her atlas: 64-pixel cells, eight a row. Her heraldic sail and her ensign (with the strip beside it) are the fleet's banner.
CELL = 64
HERALDIC = (0, 256, 256, 512)
PLAIN = (256, 256, 512, 512)
ENSIGN = (0, 192, 128, 256)
# Her anchor hangs from a cathead, a timber run out over her bulwark: how thick it is, how far inboard of her rail it starts and how far
# past the anchor it ends (blocks). ("rail": her rail's outer face there, "anchor": the anchor's own pivot, clear of her side at every
# height it passes on its way down.)
CATHEAD = 0.22
INBOARD = 0.4
PAST = 0.14
# The gun bed's boards: her dark planking and, under them, her darkest wood.
BOARDS = (1, 0)
BEARERS = (2, 0)

# What a captain may paint: her cells hold other woods than the fleet's (build.PAINT_MATERIALS), and her lawn is not painted.
PAINT = {(0, 2): None, (1, 2): "maple"}
# Her flights rise half a block a tread; how far past the edge of the deck over one a body coming down is still higher than its underside.
RISE = 0.5
LIP = 0.5
# Her clear floors: the blades of the lawn are no floor (tools/deck_grid.py reads the turf under them).
LAWN = "lawn_grass"
# Her turf is laid in her deck: grass on top, and under it the planks of that deck, which are the ceiling of the room below. (The turf's
# tile in her atlas, and her deck's, both 64 by 64.)
TURF = "garden"
TURF_TILE = (0, 128)
DECK_TILE = (192, 0)


def _json(path):
    with open(path, encoding="utf-8") as f:
        return json.load(f)


def _bytes(data):
    return json.dumps(data, separators=(",", ":")).encode("utf-8")


def _geometry(data):
    root = json.loads(data)
    return root, root["minecraft:geometry"][0]


def moved(cube, by):
    """A cube of a model moved by {@code by} (blocks, her frame)."""
    out = dict(cube)
    step = (-16.0 * by[0], 16.0 * by[1], 16.0 * by[2])
    for key in ("origin", "pivot"):
        if key in cube:
            out[key] = [round(v + s, 5) for v, s in zip(cube[key], step)]
    return out


def shifted(point, by):
    """A bone's pivot (sixteenths, x mirrored) moved by {@code by} (blocks)."""
    return [round(point[0] - 16.0 * by[0], 5), round(point[1] + 16.0 * by[1], 5), round(point[2] + 16.0 * by[2], 5)]


def board(lo, hi, cell, turn=0.0, about=None):
    """A plank as a model's cube: its corners in her frame (blocks), its wood's atlas cell, turned {@code turn} degrees about the
    vertical through {@code about}; each face shows its own size of the wood, along the grain (the cell's length)."""
    size = [16.0 * (h - l) for l, h in zip(lo, hi)]
    u0, v0 = cell[0] * CELL, cell[1] * CELL

    def face(w, h, at):
        # (the grain runs along u: the longer side of a face lies along it only where it is the face's width, as the pack's boards do)
        w, h = min(CELL - 2.0, w), min(CELL - 2.0, h)
        return {"uv": [u0 + 1 + at % max(1, int(CELL - 1 - w)), v0 + 1 + (at * 7) % max(1, int(CELL - 1 - h))],
                "uv_size": [round(w, 3), round(h, 3)]}

    seed = int(abs(lo[0] * 37 + lo[2] * 53 + lo[1] * 11))
    cube = {"origin": [round(-16.0 * hi[0], 5), round(16.0 * lo[1], 5), round(16.0 * lo[2], 5)], "size": [round(s, 5) for s in size],
            "uv": {"north": face(size[0], size[1], seed), "south": face(size[0], size[1], seed + 5),
                   "east": face(size[2], size[1], seed + 9), "west": face(size[2], size[1], seed + 13),
                   "up": face(size[0], size[2], seed + 3), "down": face(size[0], size[2], seed + 17)}}
    if turn:
        cube["pivot"] = [round(-16.0 * about[0], 5), round(16.0 * about[1], 5), round(16.0 * about[2], 5)]
        cube["rotation"] = [0.0, round(turn, 4), 0.0]
    return cube


def bed(place, lift, solid):
    """The timber bed under a gun at {@code place} (its carriage's middle on the deck), {@code lift} high, laid out by the carriage's own
    solid ({@code solid}: half sizes, turned about the vertical): two bearers across the gun and four boards along it. Returns its cubes
    and its own solid."""
    turn = solid["rotation_xyz"][1]
    across, along = solid["half"][0] + 0.22, solid["half"][2] + 0.1
    cx, cz = solid["center"][0], solid["center"][2]
    y = place[1]
    about = (cx, y, cz)
    cubes = []
    for side in (-1, 1):
        z = cz + side * (along - 0.2)
        cubes.append(board((cx - across + 0.04, y, z - 0.14), (cx + across - 0.04, y + lift - 0.12, z + 0.14), BEARERS, turn, about))
    wide = 2.0 * across / 4
    for i in range(4):
        x0 = cx - across + i * wide
        cubes.append(board((x0 + 0.012, y + lift - 0.12, cz - along), (x0 + wide - 0.012, y + lift, cz + along), BOARDS, turn, about))
    return cubes, {"center": [round(cx, 5), round(y + lift / 2, 5), round(cz, 5)], "half": [round(across, 5), round(lift / 2, 5), round(along, 5)],
                   "rotation_xyz": list(solid["rotation_xyz"])}


def raked(solids):
    """Her solids with every raked timber (her stem, cutwater and bowsprit, tilted fore and aft) cut into upright pieces that follow it.
    The game's solids stand upright (fleet/Prism): a tilted one is solid as the whole box about it, which stood 1.3 blocks high over her
    forecastle and half a block into her lower deck. A steep timber is cut by its height, a flat one along its length."""
    out = []
    for s in solids:
        tilt, turn, roll = s["rotation_xyz"]
        if turn or roll or min(abs(math.sin(math.radians(tilt))), abs(math.cos(math.radians(tilt)))) < 0.14 or s["half"][2] < 0.5:
            out.append(s)
            continue
        c, h = s["center"], s["half"]
        cos, sin = math.cos(math.radians(tilt)), math.sin(math.radians(tilt))
        # its outline from the side: (along, across) = (y, z) for a steep one, (z, y) for a flat one
        outline = [(c[1] + cos * v - sin * w, c[2] + sin * v + cos * w)
                   for v, w in ((-h[1], -h[2]), (h[1], -h[2]), (h[1], h[2]), (-h[1], h[2]))]
        steep = abs(sin) > abs(cos)
        points = outline if steep else [(z, y) for y, z in outline]
        lo, hi = min(p[0] for p in points), max(p[0] for p in points)
        n = max(1, math.ceil((hi - lo) / 0.25))
        for i in range(n):
            a, b = lo + (hi - lo) * i / n, lo + (hi - lo) * (i + 1) / n
            across = [p[1] for p in points if a - 1e-9 <= p[0] <= b + 1e-9]
            for p, q in zip(points, points[1:] + points[:1]):
                for at in (a, b):
                    if (p[0] - at) * (q[0] - at) < 0:
                        across.append(p[1] + (q[1] - p[1]) * (at - p[0]) / (q[0] - p[0]))
            y0, y1, z0, z1 = (a, b, min(across), max(across)) if steep else (min(across), max(across), a, b)
            out.append({"id": f"{s['id']}/part_{i}", "center": [c[0], round((y0 + y1) / 2, 5), round((z0 + z1) / 2, 5)],
                        "half": [h[0], round((y1 - y0) / 2, 5), round((z1 - z0) / 2, 5)], "rotation_xyz": [0.0, 0.0, 0.0]})
    return out


def headroom(solids):
    """Her solids with room for a head at the foot of every flight that goes below. The deck over a flight begins right over its lowest
    tread, its underside 1.75 over the tread behind: a body 1.8 high met its edge from there, going down or coming up. The strip of deck
    past that edge keeps its top and its model and is solid from 1.85 over that tread only."""
    out = list(solids)
    treads = [_span(s) for s in solids if s["id"].startswith("stairs/")]
    for foot in treads:
        behind = [t for t in treads if abs(t[1][1] - foot[1][1] - RISE) < 1e-6 and abs(t[0][2] - foot[1][2]) < 1e-6 and abs(t[0][0] - foot[0][0]) < 1e-6]
        if not behind:
            continue
        under = behind[0][1][1] + 1.75
        lip = (foot[0][0] - 0.6, foot[1][0] + 0.6, foot[0][2] - LIP, foot[0][2])
        for s in [s for s in out if not any(s["rotation_xyz"]) and abs(_span(s)[0][1] - under) < 1e-6]:
            lo, hi = _span(s)
            x0, x1, z0, z1 = max(lo[0], lip[0]), min(hi[0], lip[1]), max(lo[2], lip[2]), min(hi[2], lip[3])
            if x1 - x0 < 1e-6 or z1 - z0 < 1e-6:
                continue
            out.remove(s)
            parts = [((lo[0], lo[1], lo[2]), (hi[0], hi[1], z0)), ((lo[0], lo[1], z1), (hi[0], hi[1], hi[2])),
                     ((lo[0], lo[1], z0), (x0, hi[1], z1)), ((x1, lo[1], z0), (hi[0], hi[1], z1)), ((x0, under + 0.1, z0), (x1, hi[1], z1))]
            for i, (a, b) in enumerate(p for p in parts if all(h - l > 1e-6 for l, h in zip(*p))):
                out.append({"id": f"{s['id']}/lip_{i}", "center": [round((l + h) / 2, 5) for l, h in zip(a, b)],
                            "half": [round((h - l) / 2, 5) for l, h in zip(a, b)], "rotation_xyz": [0.0, 0.0, 0.0]})
    return out


def _span(solid):
    return ([c - h for c, h in zip(solid["center"], solid["half"])], [c + h for c, h in zip(solid["center"], solid["half"])])


def atlas(ship, base_png):
    """Her atlas for the game: her own, the fleet's cells where hers are empty, the fleet's banner on her heraldic tile and ensign."""
    own = Image.open(os.path.join(SOURCE, "assets", "hexpiece", "textures", "entity", "ship", source(ship) + ".png")).convert("RGBA")
    fleet = Image.open(io.BytesIO(base_png)).convert("RGBA")
    if own.size != (512, 512) or fleet.size != own.size:
        raise RuntimeError(f"{ship}: her atlas is {own.size}, the fleet's {fleet.size}")
    out = own.copy()
    for row in range(256 // CELL):
        for col in range(512 // CELL):
            box = (col * CELL, row * CELL, col * CELL + CELL, row * CELL + CELL)
            if len(own.crop(box).getcolors(CELL * CELL)) == 1:
                out.paste(fleet.crop(box), box[:2])
    for box in (HERALDIC, ENSIGN):
        out.paste(fleet.crop(box), box[:2])
    data = io.BytesIO()
    out.save(data, "PNG", optimize=True)
    return data.getvalue()


def composed(ship, read):
    """{pack entry: bytes} of one design. {@code read}: the fleet pack's own entries by name."""
    plan = DESIGNS[ship]
    base = plan["base"]
    lift = LIFT[base]
    out = {}
    base_def = json.loads(read(f"{PACK}definitions/{base}.json"))
    definition = _json(os.path.join(SOURCE, "definitions", source(ship) + ".json"))
    _, base_geo = _geometry(read(f"{PACK}assets/hexpiece/geo/{base}.geo.json"))
    with open(os.path.join(SOURCE, "assets", "hexpiece", "geo", source(ship) + ".geo.json"), "rb") as f:
        root, geo = _geometry(f.read())
    clips = _json(os.path.join(SOURCE, "assets", "hexpiece", "animations", source(ship) + ".animation.json"))
    if source(ship) != ship:
        geo["description"]["identifier"] = f"geometry.hexpiece.{ship}"
        clips["animations"] = {n.replace(f"animation.{source(ship)}.", f"animation.{ship}."): c for n, c in clips["animations"].items()}
        definition["name"] = plan["name"]
    base_clips = json.loads(read(f"{PACK}assets/hexpiece/animations/{base}.animation.json"))["animations"]
    bones = geo["bones"]
    by_name = {b["name"]: b for b in bones}
    base_bones = {b["name"]: b for b in base_geo["bones"]}

    def add(name, parent, pivot=(0.0, 0.0, 0.0), cubes=None):
        if name in by_name:
            raise RuntimeError(f"{ship}: she has a bone {name} already")
        bone = {"name": name, "parent": parent, "pivot": list(pivot)}
        if cubes:
            bone["cubes"] = cubes
        bones.append(bone)
        by_name[name] = bone

    for cube in by_name[TURF]["cubes"] if TURF in by_name else ():
        for side, face in cube["uv"].items():
            if side == "up":
                continue
            u, v = (a - t for a, t in zip(face["uv"], TURF_TILE))
            if not (0 <= u <= u + face["uv_size"][0] <= 64 and 0 <= v <= v + face["uv_size"][1] <= 64):
                raise RuntimeError(f"{ship}: her turf's {side} is not off its tile: {face}")
            face["uv"] = [u + DECK_TILE[0], v + DECK_TILE[1]]

    add("artillery", "visual")
    add("interaction", "visual")

    # her anchor and its chain: the base hull's, moved so that the anchor's own pivot stands at the plan's place
    anchor = base_bones["anchor"]
    home = (-anchor["pivot"][0] / 16.0, anchor["pivot"][1] / 16.0, anchor["pivot"][2] / 16.0)
    by = [p - h for p, h in zip(plan["anchor"], home)]
    by_name["anchor"]["pivot"] = shifted(anchor["pivot"], by)
    by_name["anchor"]["cubes"] = [moved(c, by) for c in anchor["cubes"]]
    chain = base_bones["anchor_chain"]
    add("anchor_chain", "visual", shifted(chain["pivot"], by), [moved(c, by) for c in chain["cubes"]])
    x, z = plan["anchor"][0], plan["anchor"][2]
    y = chain["pivot"][1] / 16.0 + by[1]
    top = max(y, (chain["cubes"][0]["origin"][1] + chain["cubes"][0]["size"][1]) / 16.0 + by[1])
    half = CATHEAD / 2.0
    add("cathead", "visual", (0.0, 0.0, 0.0), [
        board((x - PAST, top - 0.02, z - half), (-plan["rail"] + INBOARD, top - 0.02 + CATHEAD, z + half), BOARDS),
        board((-plan["rail"] - 0.42, top - 0.22, z - half + 0.03), (-plan["rail"] + 0.06, top - 0.02, z + half - 0.03), BEARERS)])

    # her points: the helm steers, the winch stands behind the anchor on her deck; the others as she gives them
    points = {}
    for name, p in definition["points"].items():
        points[name] = dict(p, parent="interaction")
    points["helm_control"]["kind"] = "steer"
    winch = base_def["points"]["anchor_winch"]["rest_blocks"]
    points["anchor_winch"] = {"parent": "interaction", "kind": "anchor",
                              "rest_blocks": [round(w + d, 5) for w, d in zip(winch, by)]}

    # her guns
    guns, slots = [], []
    slot_of = {s["socket"]: s for s in base_def["outfit_slots"]}
    if {g["id"] for g in base_def["guns"]} != set(plan["guns"]):
        raise RuntimeError(f"{ship}: her gun places are not the {base}'s guns")
    names = clips["animations"]
    for gun in base_def["guns"]:
        gid = gun["id"]
        slot = json.loads(json.dumps(slot_of[gun["equipment_socket"]]))
        place = plan["guns"][gid]
        at = slot["anchor_blocks"]
        on_deck = [p - a for p, a in zip(place, at)]
        up = [on_deck[0], on_deck[1] + lift, on_deck[2]]
        bone = gid
        parents = {"": "artillery", "_pitch": gid, "_slide": gid + "_pitch", "_barrel_1": gid + "_slide", "_muzzle_1": gid + "_barrel_1"}
        for tail, parent in parents.items():
            add(gid + tail, parent, shifted(base_bones[gid + tail]["pivot"], up))
        add(gid + "_station", "interaction", shifted(base_bones[gid + "_station"]["pivot"], on_deck))
        add(gid + "_bed", "artillery", shifted(base_bones[bone]["pivot"], up))
        guns.append(gun)
        for m in gun["muzzles"]:
            p = base_def["points"][m]
            points[m] = dict(p, rest_blocks=[round(v + d, 5) for v, d in zip(p["rest_blocks"], up)])
        p = base_def["points"][gun["operator"]]
        points[gun["operator"]] = dict(p, parent="interaction", rest_blocks=[round(v + d, 5) for v, d in zip(p["rest_blocks"], on_deck)])
        # the kit's cubes, their bed with them, and what is solid of it
        entry = slot["resource"].split(":", 1)
        patch_root, patch = _geometry(read(f"{PACK}assets/{entry[0]}/{entry[1]}"))
        for b in patch["bones"]:
            b["pivot"] = shifted(b.get("pivot", [0.0, 0.0, 0.0]), up)
            b["cubes"] = [moved(c, up) for c in b.get("cubes", [])]
        slot["anchor_blocks"] = [round(v, 5) for v in place]
        solids = []
        for s in slot["collision"]:
            solids.append(dict(s, center=[round(v + d, 5) for v, d in zip(s["center"], up)]))
        timbers, solid = bed(place, lift, solids[0])
        patch["bones"].append({"name": gid + "_bed", "pivot": list(by_name[gid + "_bed"]["pivot"]), "cubes": timbers})
        slot["collision"] = solids + [dict(solid, id=f"{gid}/bed")]
        patch["description"]["identifier"] = f"geometry.hexpiece.outfit.{ship}.{gid}"
        slot["resource"] = f"hexpiece:geo/outfits/{ship}/{slot['socket']}.geo.json"
        out[f"{PACK}assets/hexpiece/geo/outfits/{ship}/{slot['socket']}.geo.json"] = _bytes(patch_root)
        slots.append(slot)
        for clip in GUN_CLIPS:
            names[f"animation.{ship}.{gid}_{clip}"] = base_clips[f"animation.{base}.{gid}_{clip}"]
    for clip in BASE_CLIPS:
        names[f"animation.{ship}.{clip}"] = base_clips[f"animation.{base}.{clip}"]

    for key in ("paint_groups", "liveries", "line", "side", "emblem_tile", "flag_tiles", "rigs", "shells"):
        definition.pop(key, None)
    definition.update({
        "design": True, "tier": plan["tier"], "price": plan["price"], "hull_strength": STRENGTH[ship], "points": points, "guns": guns,
        "solids": headroom(raked(definition["solids"])),
        "outfit_slots": slots, "installed_modules": {}, "base_storage_slots": 0,
        "sail_cloth": {"heraldic": list(HERALDIC), "plain": list(PLAIN)},
        "carvings": {"hull": plan.get("carvings", base), "move": list(plan["carving"])}})
    if source(ship) != ship:
        definition["decks_of"] = source(ship)
    if plan["upgrade_to"]:
        definition["upgrade_to"] = plan["upgrade_to"]
    out[f"{PACK}definitions/{ship}.json"] = _bytes(definition)
    out[f"{PACK}assets/hexpiece/geo/{ship}.geo.json"] = _bytes(root)
    out[f"{PACK}assets/hexpiece/animations/{ship}.animation.json"] = _bytes(clips)
    out[f"{PACK}assets/hexpiece/textures/entity/ship/{ship}.png"] = atlas(
        ship, read(f"{PACK}assets/hexpiece/textures/entity/ship/vermilion_wyrm.png"))
    return out


def entries(read):
    """{fleet pack entry: bytes} of every design; {@code read} gives the pack's own."""
    out = {}
    for ship in DESIGNS:
        out.update(composed(ship, read))
    return out


def icon(ship):
    """Her deed's icon, as it came with her (64 x 64)."""
    with open(os.path.join(ICONS, source(ship) + ".png"), "rb") as f:
        data = f.read()
    if source(ship) == ship:
        return data
    # (a grown design's: the same ship under gilded sails)
    image = Image.open(io.BytesIO(data)).convert("RGBA")
    for y in range(image.height):
        for x in range(image.width):
            r, g, b, a = image.getpixel((x, y))
            if a and min(r, g, b) > 120 and max(r, g, b) - min(r, g, b) < 34:
                image.putpixel((x, y), (min(255, round(r * 1.12)), round(g * 0.90), round(b * 0.42), a))
    out = io.BytesIO()
    image.save(out, "PNG", optimize=True)
    return out.getvalue()


def floor_reading(geo_bytes):
    """What tools/deck_grid.py reads her floors from: her model without the blades of her lawn (one stands on its turf)."""
    root, geo = _geometry(geo_bytes)
    for b in geo["bones"]:
        if b["name"] == LAWN:
            b["cubes"] = []
    return _bytes(root)


def doorways(ship, grid_bytes):
    """Her floors as tools/deck_grid.py read them, less the room every one of her doors swings in: nothing is set there. (Taken off the
    floors once they are read: a door is walked through, and what lies behind one is as much hers as the open deck.)"""
    import numpy as np

    import deck_grid as tool
    data = json.loads(grid_bytes)
    res = data["res"]
    for frame in _json(os.path.join(PLANS, "door_frames", source(ship) + ".json"))["frames"]:
        lo, hi = ([f(a, b) for a, b in zip(*frame["swing_reserve"])] for f in (min, max))
        for f in data["floors"]:
            if not lo[1] - 0.5 <= f["y"] <= hi[1] - 0.5:
                continue
            top = np.frombuffer(zlib.decompress(base64.b64decode(f["top"])), "<i2").reshape(f["w"], f["h"]).copy()
            ix0, ix1 = (min(f["w"], max(0, round((x - f["x0"]) * res))) for x in (lo[0], hi[0]))
            iz0, iz1 = (min(f["h"], max(0, round((z - f["z0"]) * res))) for z in (lo[2], hi[2]))
            top[ix0:ix1, iz0:iz1] = tool.NONE
            f["top"] = tool.packed(top, "<i2")
            f["walls"] = [w for w in f["walls"] if not (lo[0] <= (w[0] + 0.5) * tool.CELL <= hi[0] and lo[2] <= (w[1] + 0.5) * tool.CELL <= hi[2])]
    return json.dumps(data, separators=(",", ":")).encode()
