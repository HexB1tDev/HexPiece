#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.9.5: a ship of the fleet drawn as the game draws her: the owner's GeckoLib geo (input/fleet/HexPiece_Modular_Fleet.zip) with
GeckoLib's own bake and bone math (BakedModelFactory: x mirrored, pivots (-x, y, z), rotations (-x, -y, z); RenderUtils.prepMatrixForBone:
translate (-pos.x, pos.y, pos.z)/16, pivot, Rz Ry Rx, scale, back), her bones laid by the game's own fleet/ShipPose and her muzzles
where the game fires from (fleet/GunAim), both run by tools/preview/FleetDump.java. Her frame: origin amidships at the waterline, +X
starboard, +Y up, -Z bow (blocks). Faces are drawn in their texture's mean colour, lit by a fixed sun; red dots are the game's muzzles,
red lines their bores; cyan dots the stations and the helm; the blue plane is the waterline.

Usage: python3 tools/fleet_view.py OUT.png SHIP [seconds way sail anchor rudder gunYaw gunPitch sinceFired [sinceHurt sinking]]
       [--views=a,b,..] [--zoom=GUN] [--sea=1] (the sea a translucent sheet at the waterline) [--figurehead=ID] (5.2.6: a carving worn)
       [--shell=ID] (5.5.4: a hull shape of the hull collection's: standard, deep_v, round_bilge, icebreaker, twin_keel)
       [--fit=all|socket,socket] [--rig=topsail] [--options=slot=choice;..] (5.0.4: from the built jar's merged geo; bare by default)
       [--atlas=painted.png] (5.0.5: her texture painted, as UiPreview "shipyard" writes it) [--fine=4] (5.1.7: sails and flags textured)
       [--backs=sail_leather.png [--backtiles=x0,y0,x1,y1;..]] (with --fine: a flagship's banner sails' backs in leather, fleet/SailBacks)
       [--sails=OUT] (with --fine: her coloured sails, from tools/preview/SailShots' OUT.png and OUT.txt)
       [--furniture=showroom|place=piece,..|piece@x,y,z[,turn],..] (5.1.6, 5.2.4: her furniture on her grid; --still=1: not moved by
       her hull's sway, as before 5.2.4) [--aim=piece@ex,ey,ez,lx,ly,lz[,turn]] (5.2.5: the hand's placing squares and ghost, held
       from that eye along that look, as client/fleet/FurnitureAim draws them) [--cuty=Y] [--cutx=X] [--cutsx=X] [--cutz=Z] (cutaways) [--centre=x,y,z --span=S]
Views: port, starboard, bow, stern, top, three (three-quarter from the port bow, above), deck (from above the deck, aft), low (port
quarter, low). Run python3 build.py first (it compiles build/classes).
"""
import io
import json
import os
import subprocess
import sys
import zipfile

import numpy as np
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ZIP = os.path.join(ROOT, "input", "fleet", "HexPiece_Modular_Fleet.zip")
VIEWS = {
    "port": (-90, 0), "starboard": (90, 0), "bow": (180, 0), "stern": (0, 0), "top": (0, 89.9),
    "three": (-135, 25), "deck": (0, 35), "low": (-60, 8),
}


def jar():
    """5.0.4: the built jar (its merged geos hold every fitting as a bone: tools/fleet_merge.py), the newest; None before a build.
    5.1.8: HEXPIECE_JAR names another (an older build, to set before and after side by side)."""
    if os.environ.get("HEXPIECE_JAR"):
        return os.environ["HEXPIECE_JAR"]
    build = os.path.join(ROOT, "build")
    jars = [os.path.join(build, n) for n in os.listdir(build) if n.startswith("hexpiece-") and n.endswith(".jar")] if os.path.isdir(build) else []
    return max(jars, key=os.path.getmtime) if jars else None


def atlas(ship):
    """The hull whose atlas {ship} is drawn with in the jar (fleet/ShipTypes.atlas)."""
    return {"marine_patrol_brig": "g8_breakwater", "pirate_brig": "vermilion_wyrm", "kestrel": "pipit", "crownwake": "pipit", "grand_clover": "clover"}.get(ship, ship)


def pack(ship, rig="working"):
    built = jar()
    if built:
        with zipfile.ZipFile(built) as z:
            geo = f"assets/hexpiece/geo/{ship}.geo.json" if rig == "working" else f"assets/hexpiece/geo/rigs/{ship}_{rig}.geo.json"
            geo = json.loads(z.read(geo))
            tex = Image.open(io.BytesIO(z.read(f"assets/hexpiece/textures/entity/ship/{atlas(ship)}.png"))).convert("RGBA")
        return geo["minecraft:geometry"][0], np.asarray(tex).astype(np.float32) / 255.0
    with zipfile.ZipFile(ZIP) as z:
        geo = json.loads(z.read(f"HexPiece_Fleet/assets/hexpiece/geo/{ship}.geo.json"))
        tex = Image.open(io.BytesIO(z.read(f"HexPiece_Fleet/assets/hexpiece/textures/entity/ship/{ship}.png"))).convert("RGBA")
    return geo["minecraft:geometry"][0], np.asarray(tex).astype(np.float32) / 255.0


def shell_hidden(ship, hidden, shell):
    """5.5.4 (the hull collection): every hull shape's bones but {@code shell}'s hidden, as client/fleet/FleetModel hides them (her
    definition's "shells" and "shell_bones", from the built jar)."""
    built = jar()
    if not built:
        return hidden
    with zipfile.ZipFile(built) as z:
        definition = json.loads(z.read(f"data/hexpiece/ships/{ship}.json"))
    shells = {s["id"]: s for s in definition.get("shells", [])}
    if not shells:
        return hidden
    if shell not in shells:
        raise SystemExit(f"{ship} has no hull shape {shell}: {sorted(shells)}")
    return set(hidden) | (set(definition.get("shell_bones", [])) - set(shells[shell]["bones"]))


def carved(geo, hidden, ship, carving):
    """5.2.6: her geo wearing one of the owner's figurehead carvings (--figurehead=ID), as the game draws it: her `figurehead` bone (and
    the look's choices under it) hidden (client/fleet/FleetModel), the carving's fitting for her hull drawn under her hull's moving bone
    at her origin (client/fleet/Carving: every hull's figurehead chain pivots at her origin, unturned). Returns (geo, hidden)."""
    if not carving:
        return geo, hidden
    with zipfile.ZipFile(jar()) as z:
        # (1.8.7: a design wears another hull's carvings, moved to her own bow: ShipType.carvings)
        worn = json.loads(z.read(f"data/hexpiece/ships/{ship}.json")).get("carvings", {"hull": ship, "move": [0.0, 0.0, 0.0]})
        module = json.loads(z.read(f"assets/hexpiece/geo/figureheads/{worn['hull']}/{carving}.geo.json"))["minecraft:geometry"][0]
    by = [-16.0 * worn["move"][0], 16.0 * worn["move"][1], 16.0 * worn["move"][2]]

    def moved(node):
        node = dict(node)
        for key in ("origin", "pivot"):
            if key in node:
                node[key] = [a + b for a, b in zip(node[key], by)]
        if "cubes" in node:
            node["cubes"] = [moved(c) for c in node["cubes"]]
        return node
    geo = dict(geo)
    geo["bones"] = geo["bones"] + [dict(moved(b), name="carving__" + b["name"], parent="visual") for b in module["bones"]]
    return geo, set(hidden) | {"figurehead"}


def resources():
    """The pack's files where the game's classes find them (/assets/hexpiece, /data/hexpiece/ships) for the dump: the built jar's."""
    if jar():
        return jar()
    out = os.path.join(ROOT, "build", "preview", "fleet-res")
    with zipfile.ZipFile(ZIP) as z:
        for ship in ("vermilion_wyrm", "g8_breakwater"):
            for inner, entry in ((f"assets/hexpiece/geo/{ship}.geo.json", f"assets/hexpiece/geo/{ship}.geo.json"),
                                 (f"assets/hexpiece/animations/{ship}.animation.json", f"assets/hexpiece/animations/{ship}.animation.json"),
                                 (f"definitions/{ship}.json", f"data/hexpiece/ships/{ship}.json")):
                path = os.path.join(out, entry)
                data = z.read("HexPiece_Fleet/" + inner)
                # 5.0.1: refreshed whenever the pack's file differs (a kept copy of the old pack drew her new model with her old guns)
                if not os.path.exists(path) or open(path, "rb").read() != data:
                    os.makedirs(os.path.dirname(path), exist_ok=True)
                    with open(path, "wb") as h:
                        h.write(data)
    return out


def dump(ship, state, fit="", rig="working", options="", furniture="", extra=()):
    classes = os.path.join(ROOT, "build", "classes")
    preview = os.path.join(ROOT, "build", "preview")
    os.makedirs(preview, exist_ok=True)
    subprocess.run(["javac", "-nowarn", "-cp", classes, "-d", preview, os.path.join(ROOT, "tools", "preview", "FleetDump.java")], check=True,
                   stderr=subprocess.DEVNULL)
    props = [f"-Dfit={fit}", f"-Doptions={options}", f"-Dfurniture={furniture}"] + ([f"-Dclips=rigs/{ship}_{rig}"] if rig != "working" else [])
    props += list(extra)  # 5.2.0: -Dlight=file (her lights' field written there), -Ddark=, -Dlit=; 5.2.5: -Daim=piece@eye,look[,turn]
    out = subprocess.run(["java"] + props + ["-cp", os.pathsep.join((preview, classes, resources())), "FleetDump", ship] + [str(x) for x in state],
                         check=True, capture_output=True, text=True, cwd=ROOT).stdout
    bones, muzzles, points = {}, [], {}
    hidden = set()
    pieces = []
    doors = {}
    seats = []
    lights = []
    aim = []
    for line in out.splitlines():
        p = line.split()
        if p[0] == "L":  # 5.2.0: a light: what x y z level
            lights.append((p[1], np.array([float(x) for x in p[2:5]]), int(p[5])))
        elif p[0] == "S":  # 5.1.9: a seat: name x y z facing, where one stands up from it x y z
            seats.append((p[1], np.array([float(x) for x in p[2:5]]), float(p[5]), np.array([float(x) for x in p[6:9]])))
        elif p[0] == "D":  # a door's leaf: place bone rx ry rz (degrees) x y z (pixels; GeckoLib's shift along x runs the other way) sx sy sz
            v = [float(x) for x in p[3:]]
            doors.setdefault(p[1], {})[p[2]] = [np.radians(v[0]), np.radians(v[1]), np.radians(v[2]), -v[3], v[4], v[5], v[6], v[7], v[8]]
        elif p[0] == "F":  # 5.1.6: socket piece geo x y z yaw (5.2.4: pitch)
            pieces.append((p[1], p[2], p[3], np.array([float(x) for x in p[4:7]]), float(p[7]), float(p[8]) if len(p) > 8 else 0.0))
        elif p[0] == "H":
            hidden.add(p[1])
        elif p[0] == "B":
            bones[p[1]] = [float(x) for x in p[2:]]
        elif p[0] == "M":
            muzzles.append((p[1], p[2], np.array([float(x) for x in p[3:6]]), np.array([float(x) for x in p[6:9]])))
        elif p[0] == "P":
            points[p[1]] = np.array([float(x) for x in p[2:5]])
        elif p[0] == "Q":  # 5.2.5: the hand's squares (own|faint, four corners)
            aim.append(("square", p[1], np.array([float(x) for x in p[2:14]]).reshape(4, 3)))
        elif p[0] == "G" and len(p) > 2:  # 5.2.5: the hand's ghost (fits|refused, cx cz ux uz a b minY maxY, socket, reason)
            aim.append(("ghost", p[1], [float(x) for x in p[2:10]], p[10] if len(p) > 10 else "", p[11].replace("_", " ") if len(p) > 11 else ""))
    dump.aim = aim
    dump.pieces = pieces
    dump.doors = doors
    dump.seats = seats
    dump.lights = lights
    return bones, muzzles, points, hidden


def hull_matrix(bones):
    """5.2.4: her hull bone's move (fleet/ShipPose.HULL, pivoted at her origin), as client/fleet/FleetRenderer.hull moves her furniture
    with it (GeckoLib's prepMatrixForBone): her sway, her damage pulse, her sinking."""
    p = bones.get("visual", [0, 0, 0, 0, 0, 0, 1, 1, 1])
    return tr(-p[3] / 16.0, p[4] / 16.0, p[5] / 16.0) @ rz(p[2]) @ ry(p[1]) @ rx(p[0]) @ sc(p[6], p[7], p[8])


def furniture_faces(pieces, hull=None):
    """5.1.6: her furniture's faces in her frame: each piece's own geo and the collection's texture, at its place turned by its yaw
    (client/fleet/Furnishing: translate(place) * rotateY(yaw) * rotateX(pitch) * the model); 5.2.4: all of it moved by her hull bone
    ({@code hull}, hull_matrix: as the game draws it; None: her still frame, as before 5.2.4)."""
    out = []
    with zipfile.ZipFile(jar()) as z:
        for socket, piece, geo, pos, yaw, pitch in pieces:
            tex = piece_texture(z, piece, "RGB")
            g = json.loads(z.read("assets/hexpiece/" + geo.split(":", 1)[1]))["minecraft:geometry"][0]
            m = (np.eye(4) if hull is None else hull) @ tr(*pos) @ ry(np.radians(yaw)) @ rx(np.radians(pitch))
            for quad, colour, normal in triangles(g, tex, getattr(dump, "doors", {}).get(socket, {})):
                q = (m @ np.c_[quad, np.ones(len(quad))].T).T[:, :3]
                out.append((q, colour, m[:3, :3] @ normal))
    return out


_TEXTURES = {}


def piece_texture(z, piece, mode):
    """5.2.5: a piece's texture as the game draws it (the catalogue's "texture": the cabin collection's atlas, or the piece's own, as the
    deck lantern's), from the jar {@code z}: an array of {@code mode} ("RGB" or "RGBA") in 0..1."""
    key = (z.filename, piece, mode)
    if key not in _TEXTURES:
        items = {it["id"]: it for it in json.loads(z.read("data/hexpiece/dockyard/items.json"))}
        name = items.get(piece, {}).get("texture", "hexpiece:textures/dockyard.png")
        ns, path = name.split(":", 1)
        _TEXTURES[key] = np.asarray(Image.open(io.BytesIO(z.read(f"assets/{ns}/{path}"))).convert(mode)).astype(np.float32) / 255.0
    return _TEXTURES[key]


def rx(a):
    c, s = np.cos(a), np.sin(a)
    return np.array([[1, 0, 0, 0], [0, c, -s, 0], [0, s, c, 0], [0, 0, 0, 1]])


def ry(a):
    c, s = np.cos(a), np.sin(a)
    return np.array([[c, 0, s, 0], [0, 1, 0, 0], [-s, 0, c, 0], [0, 0, 0, 1]])


def rz(a):
    c, s = np.cos(a), np.sin(a)
    return np.array([[c, -s, 0, 0], [s, c, 0, 0], [0, 0, 1, 0], [0, 0, 0, 1]])


def tr(x, y, z):
    m = np.eye(4)
    m[:3, 3] = (x, y, z)
    return m


def sc(x, y, z):
    return np.diag([x, y, z, 1.0])


FACES = {  # GeckoLib's VertexSet corners (0..7) for each face, and the face's normal before rotation
    "west": ((0, 2, 3, 1), (-1, 0, 0)), "east": ((6, 7, 5, 4), (1, 0, 0)), "north": ((0, 6, 4, 2), (0, 0, -1)),
    "south": ((1, 3, 5, 7), (0, 0, 1)), "up": ((2, 4, 5, 3), (0, 1, 0)), "down": ((0, 1, 7, 6), (0, -1, 0)),
}


def region(tex, uv, size):
    """The texels under a face's uv rectangle (5.4.3: RGBA; the texture keeps its alpha)."""
    h, w = tex.shape[:2]
    u0, v0 = uv
    u1, v1 = u0 + size[0], v0 + size[1]
    u0, u1 = sorted((int(np.floor(u0)), int(np.ceil(u1))))
    v0, v1 = sorted((int(np.floor(v0)), int(np.ceil(v1))))
    u0, v0 = max(0, min(w - 1, u0)), max(0, min(h - 1, v0))
    u1, v1 = max(u0 + 1, min(w, u1)), max(v0 + 1, min(h, v1))
    return tex[v0:v1, u0:u1].reshape(-1, tex.shape[2])


def mean_colour(tex, uv, size):
    """The mean colour of a face's texels; the opaque ones only where there are any (5.4.3: a transparent texel is no colour)."""
    texels = region(tex, uv, size)
    if texels.shape[1] == 4 and (texels[:, 3] > 0.5).any():
        return texels[texels[:, 3] > 0.5, :3].mean(axis=0)
    return texels[:, :3].mean(axis=0)


def opaque(tex, uv, size):
    """5.4.3: whether the game draws a face's texels: the entity cutout drops a transparent texel (the owner's triangular sails are a
    square cube with a triangle drawn on it: before, the preview painted their empty half black)."""
    texels = region(tex, uv, size)
    return texels.shape[1] < 4 or texels[:, 3].mean() >= 0.5


# 5.1.7: each face's corners as GeckoLib bakes them (BakedModelFactory: west trb tlb blb brb, east tlf trf brf blf, north tlb tlf blf
# blb, south trf trb brb brf, up trb trf tlf tlb, down blb blf brf brb; as tools/furniture_icons.py), against its uv corners
# (u+us, v), (u, v), (u, v+vs), (u+us, v+vs); indices into triangles()'s eight corners
BAKED = {"west": (3, 2, 0, 1), "east": (4, 5, 7, 6), "north": (2, 4, 6, 0), "south": (5, 3, 1, 7), "up": (3, 5, 4, 2), "down": (0, 6, 7, 1)}


def textured(pts, idx, uv, tex, step, normal, out):
    """5.1.7 (--fine=STEP): a sail's or flag's face cut into pieces of about STEP texture pixels, each its own mean colour, so a drawn
    flag shows on her sails as the game textures it."""
    v0, v1, v2, v3 = (pts[i] for i in idx)
    u, v = uv["uv"]
    us, vs = uv["uv_size"]
    na = max(1, int(np.ceil(abs(us) / step)))
    nb = max(1, int(np.ceil(abs(vs) / step)))

    def at(a, b):
        return (1 - a) * (1 - b) * v1 + a * (1 - b) * v0 + (1 - a) * b * v2 + a * b * v3

    for i in range(na):
        for j in range(nb):
            a0, a1, b0, b1 = i / na, (i + 1) / na, j / nb, (j + 1) / nb
            quad = np.array([at(a1, b0), at(a0, b0), at(a0, b1), at(a1, b1)])
            if not opaque(tex, (u + a0 * us, v + b0 * vs), ((a1 - a0) * us, (b1 - b0) * vs)):
                continue  # cut out in the game
            colour = mean_colour(tex, (u + a0 * us, v + b0 * vs), ((a1 - a0) * us, (b1 - b0) * vs))
            out.append((quad, colour, normal))


def sail_sheet(path):
    """What her coloured sails are drawn from (fleet/SailPaint), as tools/preview/SailShots writes it: each bone's cell and tile, how many
    cells, the sheet (None where no sail is coloured)."""
    with open(path + ".txt") as f:
        lines = f.read().split("\n")
    if lines[0] == "0":
        return None
    cells = {p[0]: [int(x) for x in p[1:]] for p in (line.split() for line in lines[1:] if line)}
    return cells, int(lines[0]), np.asarray(Image.open(path + ".png").convert("RGBA")).astype(np.float32) / 255.0


def triangles(geo, tex, pose, hidden=(), fine=0, backs=None, sails=None):
    """Every face of every cube in her frame (blocks): [(4 corners, colour, normal)]. {@code backs} (--backs=leather.png, with
    --fine): a flagship's banner sails' backs (fleet/SailBacks: a sail's south face whose uv lies in a flag tile) drawn in that
    leather, the face's place in its tile its place on the leather, as client/fleet/LitGeo draws them. {@code sails} ({@link sail_sheet},
    with --fine): her coloured sails' faces and their cloth's edges drawn from their sheet, as LitGeo draws them."""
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
        m = parent @ tr(-p[3] / 16.0, p[4] / 16.0, p[5] / 16.0) @ tr(*pv) @ rz(rot[2]) @ ry(rot[1]) @ rx(rot[0]) @ sc(p[6], p[7], p[8]) @ tr(*-pv)
        mats[name] = m
        return m

    def shown(name):
        # a hidden bone hides all under it (GeckoLib skips a hidden bone's children)
        while name:
            if name in hidden:
                return False
            name = bones[name].get("parent")
        return True

    out = []
    for name, b in bones.items():
        if not shown(name):
            continue
        m = matrix(name)
        for c in b.get("cubes", []):
            o, s = np.array(c["origin"], float), np.array(c["size"], float)
            origin = np.array([-(o[0] + s[0]), o[1], o[2]]) / 16.0
            size = s / 16.0
            corners = np.array([
                origin, origin + [0, 0, size[2]], origin + [0, size[1], 0], origin + [0, size[1], size[2]],
                origin + [size[0], size[1], 0], origin + size, origin + [size[0], 0, 0], origin + [size[0], 0, size[2]]])
            cm = np.eye(4)
            if "rotation" in c:
                cp = np.array(c.get("pivot", [0, 0, 0]), float)
                cp = np.array([-cp[0], cp[1], cp[2]]) / 16.0
                r = c["rotation"]
                cm = tr(*cp) @ rz(np.radians(r[2])) @ ry(np.radians(-r[1])) @ rx(np.radians(-r[0])) @ tr(*-cp)
            full = m @ cm
            pts = (full @ np.c_[corners, np.ones(8)].T).T[:, :3]
            sewn = sails[0].get(name) if fine and sails is not None else None

            def of_sail(uv):
                cu, cv = uv["uv"][0] + uv["uv_size"][0] / 2.0, uv["uv"][1] + uv["uv_size"][1] / 2.0
                return sewn[1] <= cu <= sewn[3] and sewn[2] <= cv <= sewn[4]

            cloth = sewn is not None and isinstance(c["uv"], dict) and any(of_sail(f) for f in c["uv"].values())
            for face, (idx, n) in FACES.items():
                uv = c["uv"].get(face) if isinstance(c["uv"], dict) else None
                if uv is None:
                    continue
                normal = full[:3, :3] @ np.array(n, float)
                ln = np.linalg.norm(normal)
                if ln < 1e-9:
                    continue
                if fine and backs is not None and face == "south" and name.startswith("sail"):
                    leather, tiles = backs
                    cu, cv = uv["uv"][0] + uv["uv_size"][0] / 2.0, uv["uv"][1] + uv["uv_size"][1] / 2.0
                    tile = next((tl for tl in tiles if tl[0] <= cu <= tl[2] and tl[1] <= cv <= tl[3]), None)
                    if tile is not None:
                        lh, lw = leather.shape[:2]
                        ku, kv = lw / (tile[2] - tile[0]), lh / (tile[3] - tile[1])
                        laid = {"uv": [(uv["uv"][0] - tile[0]) * ku, (uv["uv"][1] - tile[1]) * kv],
                                "uv_size": [uv["uv_size"][0] * ku, uv["uv_size"][1] * kv]}
                        textured(pts, BAKED[face], laid, leather, fine * ku, normal / ln, out)
                        continue
                if cloth:
                    sheet = sails[2]
                    ku, kv = 256.0 / (sewn[3] - sewn[1]), 256.0 / (sewn[4] - sewn[2])
                    if of_sail(uv):
                        laid = {"uv": [sewn[0] * 256 + (uv["uv"][0] - sewn[1]) * ku, (uv["uv"][1] - sewn[2]) * kv],
                                "uv_size": [uv["uv_size"][0] * ku, uv["uv_size"][1] * kv]}
                        textured(pts, BAKED[face], laid, sheet, fine, normal / ln, out)
                    else:
                        out.append((pts[list(idx)], mean_colour(sheet, (sewn[0] * 256 + 100, 258), (4, 4)), normal / ln))
                    continue
                if fine and name.startswith(("sail", "flag")):
                    textured(pts, BAKED[face], uv, tex, fine, normal / ln, out)
                    continue
                out.append((pts[list(idx)], mean_colour(tex, uv["uv"], uv["uv_size"]), normal / ln))
    return out


def project(points, view):
    yaw, pitch = VIEWS[view]
    a, b = np.radians(yaw), np.radians(pitch)
    # camera looks along -Z of its own frame; turn the world by -yaw about up, then tilt by pitch
    r = rx(b)[:3, :3] @ ry(-a)[:3, :3]
    return points @ r.T


def aim_overlay(aim, hull):
    """5.2.5: the hand's placing aim as client/fleet/FurnitureAim draws it: its own squares filled green (fits) or red (refused) with a
    bright edge, the squares about them faint white outlines, its ghost box's edges (the ghost moved by her hull bone {@code hull}, as
    KitAim.box sways its corners): ([(quad, rgb, alpha)], [(a, b, rgb)])."""
    sheets, lines = [], []
    rgb = (0.25, 1.0, 0.38)
    for a in aim:
        if a[0] == "ghost" and a[1] == "refused":
            rgb = (1.0, 0.25, 0.25)
    for a in aim:
        if a[0] == "square":
            q = a[2]
            if a[1] == "own":
                sheets.append((q, rgb, 0.5))
            for k in range(4):
                lines.append((q[k], q[(k + 1) % 4], rgb if a[1] == "own" else (0.95, 0.95, 0.95)))
        elif a[0] == "ghost":
            cx, cz, ux, uz, ha, hb, y0, y1 = a[2]
            vx, vz = -uz, ux
            corners = []
            for y in (y0, y1):
                for sa, sb in ((-1, -1), (1, -1), (1, 1), (-1, 1)):
                    p = np.array([cx + ux * ha * sa + vx * hb * sb, y, cz + uz * ha * sa + vz * hb * sb, 1.0])
                    corners.append((hull @ p)[:3] if hull is not None else p[:3])
            for k in range(4):
                lines.append((corners[k], corners[(k + 1) % 4], rgb))
                lines.append((corners[4 + k], corners[4 + (k + 1) % 4], rgb))
                lines.append((corners[k], corners[4 + k], rgb))
    return sheets, lines


def render(faces, marks, view, size=(900, 520), span=None, centre=None, transparent=False, sea=False, sheets=(), lines=()):
    sun = np.array([0.4, 0.8, 0.45])
    sun /= np.linalg.norm(sun)
    w, h = size
    allp = np.concatenate([f[0] for f in faces])
    pr = project(allp, view)
    lo, hi = pr.min(axis=0), pr.max(axis=0)
    if centre is not None:
        c = project(np.array([centre]), view)[0]
        lo, hi = c - span / 2, c + span / 2
    scale = min((w - 20) / max(1e-6, hi[0] - lo[0]), (h - 20) / max(1e-6, hi[1] - lo[1]))
    ox = w / 2 - (lo[0] + hi[0]) / 2 * scale
    oy = h / 2 + (lo[1] + hi[1]) / 2 * scale
    img = np.full((h, w, 3), (0.62, 0.74, 0.86), np.float32)
    zbuf = np.full((h, w), -np.inf, np.float32)

    def to_screen(p):
        return np.c_[ox + p[:, 0] * scale, oy - p[:, 1] * scale, p[:, 2]]

    def fill(tri, colour, blend=None):
        xs, ys = tri[:, 0], tri[:, 1]
        x0, x1 = int(max(0, np.floor(xs.min()))), int(min(w - 1, np.ceil(xs.max())))
        y0, y1 = int(max(0, np.floor(ys.min()))), int(min(h - 1, np.ceil(ys.max())))
        if x1 < x0 or y1 < y0:
            return
        gx, gy = np.meshgrid(np.arange(x0, x1 + 1) + 0.5, np.arange(y0, y1 + 1) + 0.5)
        (ax, ay, az), (bx, by, bz), (cx, cy, cz) = tri
        den = (by - cy) * (ax - cx) + (cx - bx) * (ay - cy)
        if abs(den) < 1e-9:
            return
        l1 = ((by - cy) * (gx - cx) + (cx - bx) * (gy - cy)) / den
        l2 = ((cy - ay) * (gx - cx) + (ax - cx) * (gy - cy)) / den
        l3 = 1 - l1 - l2
        inside = (l1 >= -1e-4) & (l2 >= -1e-4) & (l3 >= -1e-4)
        z = l1 * az + l2 * bz + l3 * cz
        sub = zbuf[y0:y1 + 1, x0:x1 + 1]
        hit = inside & (z > sub)
        if blend is not None:
            # a translucent sheet over what is behind it (the sea): blended, not written to depth
            region = img[y0:y1 + 1, x0:x1 + 1]
            region[hit] = region[hit] * (1.0 - blend) + np.array(colour) * blend
            return
        sub[hit] = z[hit]
        colour = np.asarray(colour, np.float32)
        if colour.ndim == 2:  # 5.4.3: a colour at each corner (the game's own lit quads), blended over the triangle
            mixed = l1[..., None] * colour[0] + l2[..., None] * colour[1] + l3[..., None] * colour[2]
            img[y0:y1 + 1, x0:x1 + 1][hit] = mixed[hit]
            return
        img[y0:y1 + 1, x0:x1 + 1][hit] = colour

    for quad, colour, normal in faces:
        s = to_screen(project(quad, view))
        # 5.4.3: a face with no normal is already lit (the game's mesh quads: tools/preview/CrateDump), drawn as it comes
        shade = 1.0 if normal is None else 0.55 + 0.45 * abs(float(normal @ sun))
        col = np.clip(np.asarray(colour, np.float32) * shade, 0, 1)
        if col.ndim == 2:
            fill(s[[0, 1, 2]], col[[0, 1, 2]])
            fill(s[[0, 2, 3]], col[[0, 2, 3]])
            continue
        fill(s[[0, 1, 2]], col)
        fill(s[[0, 2, 3]], col)
    if sea:
        r = 34.0
        quad = to_screen(project(np.array([[-r, 0.0, -r], [r, 0.0, -r], [r, 0.0, r], [-r, 0.0, r]]), view))
        fill(quad[[0, 1, 2]], (0.12, 0.32, 0.52), blend=0.55)
        fill(quad[[0, 2, 3]], (0.12, 0.32, 0.52), blend=0.55)
    for quad, colour, alpha in sheets:  # 5.2.5: translucent sheets in front of what is behind them (the hand's squares)
        sq = to_screen(project(np.asarray(quad), view))
        fill(sq[[0, 1, 2]], colour, blend=alpha)
        fill(sq[[0, 2, 3]], colour, blend=alpha)
    for a, b, colour in lines:  # 5.2.5: edges drawn where not behind her (sampled along their length against her depth)
        sa, sb = to_screen(project(np.array([a, b]), view))
        n = int(max(2, np.hypot(*(sb[:2] - sa[:2])) / 2))
        for i in range(n):
            t = (i + 0.5) / n
            px, py, pz = sa + (sb - sa) * t
            xi, yi = int(px), int(py)
            if 0 <= xi < w and 0 <= yi < h and pz >= zbuf[yi, xi] - 0.04:
                for dx in (0, 1):
                    for dy in (0, 1):
                        if 0 <= xi + dx < w and 0 <= yi + dy < h:
                            img[yi + dy, xi + dx] = colour
    if transparent:
        rgba = np.dstack([img, np.isfinite(zbuf).astype(np.float32)])
        return Image.fromarray((rgba * 255).astype(np.uint8), "RGBA")
    pil = Image.fromarray((img * 255).astype(np.uint8))
    draw = ImageDraw.Draw(pil)
    for kind, a, b in marks:
        sa = to_screen(project(np.array([a]), view))[0]
        visible = sa[2] >= zbuf[int(min(h - 1, max(0, sa[1]))), int(min(w - 1, max(0, sa[0])))] - 0.3
        colour = (220, 30, 30) if kind == "muzzle" else (20, 220, 230)
        if b is not None:
            sb = to_screen(project(np.array([b]), view))[0]
            draw.line([(sa[0], sa[1]), (sb[0], sb[1])], fill=colour, width=2)
        r = 4 if visible else 2
        draw.ellipse([sa[0] - r, sa[1] - r, sa[0] + r, sa[1] + r], fill=colour if visible else None, outline=colour)
    return pil


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    opts = dict(a[2:].split("=", 1) for a in sys.argv[1:] if a.startswith("--") and "=" in a)
    out, ship = args[0], args[1]
    state = args[2:] or ["0", "0", "1", "0", "0", "0", "0", "99"]
    views = opts.get("views", "port,three,bow,top").split(",")
    rig = opts.get("rig", "working")
    geo, tex = pack(ship, rig)
    if "atlas" in opts:  # 5.0.5: a painted atlas (UiPreview "shipyard" writes them) in place of the pack's
        tex = np.asarray(Image.open(opts["atlas"]).convert("RGBA")).astype(np.float32) / 255.0
    extra = [f"-Daim={opts['aim']}"] if "aim" in opts else []  # 5.2.5: the hand's squares and ghost (piece@eye,look[,turn])
    bones, muzzles, points, hidden = dump(ship, state, opts.get("fit", ""), rig, opts.get("options", ""), opts.get("furniture", ""), extra)
    sheets, lines = aim_overlay(getattr(dump, "aim", []), None if opts.get("still") == "1" else hull_matrix(bones))
    for a in getattr(dump, "aim", []):
        if a[0] == "ghost":
            print("aim:", a[1], a[3], a[4])
    geo, hidden = carved(geo, hidden, ship, opts.get("figurehead", ""))  # 5.2.6: her figurehead carving
    hidden = shell_hidden(ship, hidden, opts.get("shell", "standard"))  # 5.5.4: her hull's shape
    backs = None
    if "backs" in opts:  # the flagships' leather sail backs (fleet/SailBacks), over her flag tiles (default: her atlas's lower half)
        tiles = [tuple(int(x) for x in tl.split(",")) for tl in opts.get("backtiles", "0,256,256,512;256,256,512,512").split(";")]
        backs = (np.asarray(Image.open(opts["backs"]).convert("RGBA")).astype(np.float32) / 255.0, tiles)
    faces = triangles(geo, tex, bones, hidden, float(opts.get("fine", "0")), backs, sail_sheet(opts["sails"]) if "sails" in opts else None)
    # 5.1.6: cutaways to see into her rooms: her own faces above --cuty (blocks) or wholly to port of --cutx left out
    if "cuty" in opts:
        faces = [f for f in faces if f[0][:, 1].min() < float(opts["cuty"])]
    if "cutx" in opts:
        faces = [f for f in faces if f[0][:, 0].max() > float(opts["cutx"])]
    if "cutsx" in opts:  # her faces wholly to starboard of it (her starboard side cut away, seen from starboard)
        faces = [f for f in faces if f[0][:, 0].min() < float(opts["cutsx"])]
    if "cutz" in opts:  # her faces wholly astern of it (her stern cut away, seen from astern)
        faces = [f for f in faces if f[0][:, 2].min() < float(opts["cutz"])]
    faces += furniture_faces(dump.pieces, None if opts.get("still") == "1" else hull_matrix(bones))
    marks = []
    for gun, name, pos, d in muzzles:
        marks.append(("muzzle", pos, pos + d * 1.5))
    for name, p in points.items():
        if name == "helm_control" or name.endswith("_station"):
            marks.append(("point", p, None))
    zoom = opts.get("zoom")
    centre, span = None, None
    if zoom:
        sel = [m for m in muzzles if m[0] == zoom]
        centre = sel[0][2]
        span = float(opts.get("span", "6"))
    if "centre" in opts:  # 5.1.6: a close look about a point of her frame (x,y,z), --span blocks across
        centre = np.array([float(v) for v in opts["centre"].split(",")])
        span = float(opts.get("span", "8"))
    sea = "sea" in opts
    tiles = [render(faces, marks, v, centre=centre, span=span, sea=sea, sheets=sheets, lines=lines) for v in views]
    cols = 2 if len(tiles) > 1 else 1
    rows = (len(tiles) + cols - 1) // cols
    tw, th = tiles[0].size
    sheet = Image.new("RGB", (tw * cols, th * rows), (255, 255, 255))
    for i, t in enumerate(tiles):
        ImageDraw.Draw(t).text((8, 6), f"{ship} {views[i]}  state {' '.join(state)}  fit {opts.get('fit', 'none')} rig {rig}", fill=(0, 0, 0))
        sheet.paste(t, ((i % cols) * tw, (i // cols) * th))
    sheet.save(out)
    print(out)


if __name__ == "__main__":
    main()
