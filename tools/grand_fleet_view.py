#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Grand Fleet worn, as the game draws it: each outfit laid on a pose by the game's own classes (armor/ClothDrape, MantleDrive and
ClothGeo, run by tools/preview/GrandFleetDump.java), on the player's skin boxes folded by the same code, the whole body moved as
PlayerAnimator moves it (tools/sword_rig.py body_to_entity), in a contact sheet: one row a case, one column a view.

Poses: stand, walk (vanilla's limb swing at a walk, the right leg back), walk2 (the other foot), sprint, sneak, sneakwalk, stop (the
stride eased out, the mantle settling), or clip:NAME@TICK (a PlayerAnimator clip of assets/hexhaki/player_animation, sampled by
tools/anim.py as PlayerAnimator plays it; parts it does not key stay at rest).

Usage: python3 tools/grand_fleet_view.py OUT.png --outfits=loguetown_officer,marine_recruit --fits=steve,alex --female=0,1
       --poses=stand,walk,clip:style_six_powers_rankyaku@12 [--views=front,three,side,threeback,back] [--slots=chest,legs,feet]
       [--size=220x300] [--scale=125] [--classes=DIR]   (DIR: the game's compiled classes, default build/classes)
       [--jewels=ruby_crown,sun_medallion,...] (worn over it all; --outfits=none: nothing but them) [--bounce=1.0] (a woman's chest off its rest)
       [--troves=halo,kasa,...] (a named treasure, one a case) [--time=0,0.5,...] (seconds of its clock, one a case) [--open=1] (the dragon's eye)
       [--skin=a.png,b.png] (the heads textured with these player skins, one per case in turn) [--bare] (transparent, no labels)
"""
import json
import math
import os
import subprocess
import sys

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import anim  # noqa: E402
import sword_rig as rig  # noqa: E402
import sword_view as sv  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CLIPS = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "player_animation")
SKIN = {0: (214, 176, 140), 1: (226, 186, 150), 2: (205, 165, 130), 3: (220, 180, 145), 4: (190, 152, 120), 5: (204, 166, 132),
        6: (232, 192, 156)}
VIEWS = {"front": 0, "three": 35, "side": 90, "threeback": 145, "back": 180, "left": -90}
LIGHT = sv.LIGHT


def resources():
    """The Grand Fleet's packed resources (build.py grand_fleet_assets) where the game's classes look for them (/assets/...)."""
    sys.path.insert(0, ROOT)
    import build  # noqa: E402
    out = os.path.join(ROOT, "build", "preview", "grand-fleet-res")
    for name, data in build.grand_fleet_assets().items():
        path = os.path.join(out, name)
        if not os.path.exists(path) or os.path.getsize(path) != len(data):
            os.makedirs(os.path.dirname(path), exist_ok=True)
            with open(path, "wb") as h:
                h.write(data)
    return out


# ------------------------------------------------------------------------------------------------ poses, as the game's parts hold them

def rest(slim):
    arm_y = 2.5 if slim else 2.0
    return {"body": [0, 0, 0, 0, 0, 0, 1, 1, 1], "rightArm": [-5, arm_y, 0, 0, 0, 0, 1, 1, 1], "leftArm": [5, arm_y, 0, 0, 0, 0, 1, 1, 1],
            "rightLeg": [-1.9, 12, 0, 0, 0, 0, 1, 1, 1], "leftLeg": [1.9, 12, 0, 0, 0, 0, 1, 1, 1], "head": [0, 0, 0, 0, 0, 0, 1, 1, 1],
            "bend": {}, "walkAmount": 0.0}


def swing(p, phase, amount):
    """Vanilla HumanoidModel.setupAnim's limb swing (limbSwing phase in radians of its cosine, limbSwingAmount)."""
    p["rightArm"][3] += math.cos(phase + math.pi) * amount
    p["leftArm"][3] += math.cos(phase) * amount
    p["rightLeg"][3] += math.cos(phase) * 1.4 * amount
    p["leftLeg"][3] += math.cos(phase + math.pi) * 1.4 * amount
    p["walkAmount"] = amount


def crouch(p):
    """Vanilla's crouch: the body leant 0.5, the arms 0.4 forward and lower, the legs back, the head down."""
    p["body"][3] = 0.5
    p["body"][1] = 3.2
    for arm in ("rightArm", "leftArm"):
        p[arm][3] += 0.4
        p[arm][1] = 5.2
    for leg in ("rightLeg", "leftLeg"):
        p[leg][2] = 4.0
        p[leg][1] = 12.2
    p["head"][1] = 4.2


def pose_of(name, slim):
    """(job pose, PlayerAnimator whole-body channels) for a pose name."""
    p = rest(slim)
    whole = {}
    if name == "walk":
        swing(p, 0.0, 0.86)
    elif name == "walk2":
        swing(p, math.pi, 0.86)
    elif name == "walkmid":
        swing(p, math.pi / 2, 0.86)
    elif name == "sprint":
        swing(p, 0.0, 1.0)
    elif name == "stop":
        swing(p, 0.0, 0.15)
    elif name == "sneak":
        crouch(p)
    elif name == "sneakwalk":
        crouch(p)
        swing(p, 0.0, 0.4)
    elif name.startswith("clip:"):
        clip, tick = name[5:].split("@")
        a = anim.load(os.path.join(CLIPS, clip + ".json")).pose(float(tick))
        for part in ("rightArm", "leftArm", "rightLeg", "leftLeg"):
            c = a[part]
            q = p[part]
            p[part] = [q[0] + c["x"], q[1] + c["y"], q[2] + c["z"], math.radians(c["pitch"]), math.radians(c["yaw"]),
                       math.radians(c["roll"]), 1, 1, 1]
            p["bend"][part] = [0.0, math.radians(c["bend"])]
        t = a["torso"]
        p["body"] = [t["x"], t["y"], t["z"], math.radians(t["pitch"]), math.radians(t["yaw"]), math.radians(t["roll"]), 1, 1, 1]
        h = a["head"]
        p["head"] = [h["x"], h["y"], h["z"], math.radians(h["pitch"]), math.radians(h["yaw"]), math.radians(h["roll"]), 1, 1, 1]
        b = a["body"]
        p["bend"]["body"] = [math.radians(b.get("axis", 0.0)), math.radians(b.get("bend", 0.0))]
        p["bend"]["torso"] = [0.0, math.radians(t.get("bend", 0.0))]
        whole = {"body": {k: b[k] for k in ("x", "y", "z", "pitch", "yaw", "roll")}}
    elif name != "stand":
        raise SystemExit(f"unknown pose {name}")
    return p, whole


# ------------------------------------------------------------------------------------------------ the game's code, run

def dump(frames, classes):
    preview = os.path.join(ROOT, "build", "preview", "grand-fleet")
    os.makedirs(preview, exist_ok=True)
    src = os.path.join(ROOT, "tools", "preview", "GrandFleetDump.java")
    target = os.path.join(preview, "GrandFleetDump.class")
    if not os.path.exists(target) or os.path.getmtime(target) < os.path.getmtime(src):
        subprocess.run(["javac", "-nowarn", "-cp", classes, "-d", preview, src], check=True, stderr=subprocess.DEVNULL)
    job = os.path.join(preview, f"job-{os.getpid()}.json")  # (runs beside each other each have their own)
    with open(job, "w", encoding="utf-8") as h:
        json.dump({"frames": frames}, h)
    out = subprocess.run(["java", "-cp", os.pathsep.join((preview, classes, resources())), "GrandFleetDump", job], check=True,
                         capture_output=True, text=True, cwd=ROOT).stdout
    os.remove(job)
    cloth = {i: [] for i in range(len(frames))}
    skin = {i: [] for i in range(len(frames))}
    mantle = {}
    dump.jewels = {i: [] for i in range(len(frames))}
    for line in out.splitlines():
        t = line.split()
        if t[0] == "C":
            v = list(map(float, t[3:]))
            cloth[int(t[1])].append((int(t[2]), np.array(v[0:15]).reshape(3, 5), np.array(v[15:18])))
        elif t[0] == "F":
            v = list(map(float, t[3:]))
            skin[int(t[1])].append((int(t[2]), np.array(v[0:9]).reshape(3, 3), np.array(v[9:12])))
        elif t[0] == "J":
            v = list(map(float, t[3:]))
            c = int(t[2])
            dump.jewels[int(t[1])].append(((c >> 16 & 255, c >> 8 & 255, c & 255, c >> 25 & 1), np.array(v[0:9]).reshape(3, 3), np.array(v[9:12])))
        elif t[0] == "M":
            mantle[int(t[1])] = tuple(map(float, t[2:5]))
    return cloth, skin, mantle


class Canvas(sv.Canvas):
    """sword_view's canvas, its texels picked as the game picks them (nearest: floor(u * width)), cut out where they are clear."""

    def tri(self, s, color=None, uv=None, tex=None, shade=1.0, extra=None):
        (x0, y0, d0), (x1, y1, d1), (x2, y2, d2) = s
        area = (x1 - x0) * (y2 - y0) - (x2 - x0) * (y1 - y0)
        if abs(area) < 1e-9:
            return
        minx, maxx = max(int(min(x0, x1, x2)), 0), min(int(max(x0, x1, x2)) + 1, self.w - 1)
        miny, maxy = max(int(min(y0, y1, y2)), 0), min(int(max(y0, y1, y2)) + 1, self.h - 1)
        if minx > maxx or miny > maxy:
            return
        xs, ys = np.meshgrid(np.arange(minx, maxx + 1) + 0.5, np.arange(miny, maxy + 1) + 0.5)
        w0 = ((x1 - xs) * (y2 - ys) - (x2 - xs) * (y1 - ys)) / area
        w1 = ((x2 - xs) * (y0 - ys) - (x0 - xs) * (y2 - ys)) / area
        w2 = 1 - w0 - w1
        inside = (w0 >= -1e-4) & (w1 >= -1e-4) & (w2 >= -1e-4)
        d = w0 * d0 + w1 * d1 + w2 * d2
        region = (slice(miny, maxy + 1), slice(minx, maxx + 1))
        vis = inside & (d < self.z[region])
        if not vis.any():
            return
        if tex is not None:
            th, tw = tex.shape[:2]
            u = (w0 * uv[0][0] + w1 * uv[1][0] + w2 * uv[2][0]) * tw
            v = (w0 * uv[0][1] + w1 * uv[1][1] + w2 * uv[2][1]) * th
            texel = tex[np.clip(np.floor(v).astype(int), 0, th - 1), np.clip(np.floor(u).astype(int), 0, tw - 1)]
            vis &= texel[..., 3] > 0.1
            out = texel[..., :3] * shade
        else:
            out = np.broadcast_to(np.array(color, float) / 255.0 * shade, xs.shape + (3,))
        self.rgb[region] = np.where(vis[..., None], out, self.rgb[region])
        self.z[region] = np.where(vis, d, self.z[region])


_TEX = {}


def texture(outfit, fit, res):
    key = (outfit, fit)
    if key not in _TEX:
        path = os.path.join(res, "assets", "hexpiece", "textures", "grand_fleet", outfit, fit, "cloth.png")
        _TEX[key] = np.asarray(Image.open(path).convert("RGBA"), float) / 255.0
    return _TEX[key]


# a head box's faces on a skin (64-wide units): (dominant axis, sign) -> the face's corner on the skin. The dump's head is laid out as
# the model part is (judged on a skin's face: its right side toward -x, its crown toward -y on the box's own axes)
HEAD_UV = {(2, -1): (8, 8), (2, 1): (24, 8), (0, -1): (0, 8), (0, 1): (16, 8), (1, -1): (8, 0), (1, 1): (16, 0)}


def head_uv(pts, lo, hi, layer):
    """The skin coordinates (0..1, v down) of a head triangle's corners: its face found from where it sits on the box (lo..hi), its
    corners placed on that face as Minecraft's box UV lays them; layer 1 is the hat."""
    centre = (lo + hi) / 2.0
    size = np.maximum(hi - lo, 1e-6)
    off = pts.mean(axis=0) - centre
    axis = int(np.argmax(np.abs(off) / size))
    sign = 1 if off[axis] > 0 else -1
    u0, v0 = HEAD_UV[(axis, sign)]
    u0 += 32 * layer
    f = (pts - lo) / size
    if axis == 2:
        s, t = (f[:, 0], f[:, 1]) if sign < 0 else (1.0 - f[:, 0], f[:, 1])
    elif axis == 0:
        s, t = (1.0 - f[:, 2], f[:, 1]) if sign < 0 else (f[:, 2], f[:, 1])
    else:
        s, t = f[:, 0], 1.0 - f[:, 2]
    s = np.clip(s, 0.001, 0.999)
    t = np.clip(t, 0.001, 0.999)
    return np.stack([(u0 + s * 8) / 64.0, (v0 + t * 8) / 64.0], axis=1)


def draw(canvas, cam, to_e, cloth, skin, tex, skin_only=False, face=None, jewels=()):
    """face: a player skin (RGBA floats) to texture the head with, its hat layer over it; the head is left flat without one."""
    rot = to_e[:3, :3]

    def shade_of(n):
        n = rot @ n
        ln = np.linalg.norm(n)
        if ln < 1e-9:
            return 1.0
        n = n / ln
        return 0.55 + 0.45 * abs(float(n @ LIGHT))

    head = [pts for part, pts, n in skin if part == 1]
    lo = np.min([p.min(axis=0) for p in head], axis=0) if head else None
    hi = np.max([p.max(axis=0) for p in head], axis=0) if head else None
    for part, pts, n in skin:
        if face is not None and part == 1:
            for layer, grow in ((0, 1.0), (1, 1.125)):
                grown = (lo + hi) / 2.0 + (pts - (lo + hi) / 2.0) * grow
                e = np.c_[grown, np.ones(3)] @ to_e.T
                canvas.tri(cam.project(e[:, :3]), uv=head_uv(pts, lo, hi, layer), tex=face, shade=shade_of(n))
            continue
        e = np.c_[pts, np.ones(3)] @ to_e.T
        canvas.tri(cam.project(e[:, :3]), SKIN.get(part, (200, 160, 130)), shade=shade_of(n))
    for colour, pts, n in jewels:
        e = np.c_[pts, np.ones(3)] @ to_e.T
        canvas.tri(cam.project(e[:, :3]), colour[:3], shade=1.0 if colour[3] else shade_of(n))
    if skin_only:
        return
    for slot, verts, n in cloth:
        e = np.c_[verts[:, :3], np.ones(3)] @ to_e.T
        canvas.tri(cam.project(e[:, :3]), uv=verts[:, 3:5], tex=tex, shade=shade_of(n))


def main():
    args = {}
    out = None
    for a in sys.argv[1:]:
        if a.startswith("--"):
            k, _, v = a[2:].partition("=")
            args[k] = v
        else:
            out = a
    outfits = args.get("outfits", "loguetown_officer").split(",")
    fits = args.get("fits", "steve").split(",")
    females = [v == "1" for v in args.get("female", "0").split(",")]
    poses = args.get("poses", "stand").split(",")
    views = args.get("views", "front,three,side,back").split(",")
    slots = args.get("slots", "chest,legs,feet").split(",")
    w, h = map(int, args.get("size", "220x300").split("x"))
    scale = float(args.get("scale", "125"))
    pitch = float(args.get("pitch", "8"))
    classes = args.get("classes", os.path.join(ROOT, "build", "classes"))
    troves = args.get("troves", "").split(",")
    times = [float(v) for v in args.get("time", "0").split(",")]
    cases = [(o, f, fe, p) for o in outfits for f in fits for fe in females for p in poses for t in troves for at in times]
    worn = [(t, at) for o in outfits for f in fits for fe in females for p in poses for t in troves for at in times]
    frames = []
    wholes = []
    for outfit, fit, female, pose in cases:
        p, whole = pose_of(pose, fit == "alex")
        p["female"] = female
        p["bounce"] = float(args.get("bounce", "0"))
        p["aside"] = float(args.get("aside", "0"))
        p["swell"] = float(args.get("swell", "0"))
        frames.append({"outfit": outfit, "fit": fit, "slots": slots, "pose": p, "jewels": args["jewels"].split(",") if "jewels" in args else [],
                       "trove": worn[len(frames)][0], "time": worn[len(frames)][1], "open": float(args.get("open", "0"))})
        wholes.append(whole)
    cloth, skin, mantle = dump(frames, classes)
    res = resources()
    bare = "bare" in args
    skins = [np.asarray(Image.open(path).convert("RGBA"), float) / 255.0 for path in args["skin"].split(",")] if "skin" in args else []
    img = Image.new("RGBA" if bare else "RGB", (w * len(views), h * len(cases)), (0, 0, 0, 0) if bare else (246, 244, 238))
    for r, (outfit, fit, female, pose) in enumerate(cases):
        to_e = rig.body_to_entity(wholes[r])
        tex = texture(outfit, fit, res) if outfit != "none" else None
        for c, view in enumerate(views):
            cam = sv.Camera(VIEWS[view], pitch, scale, w / 2, h * 0.93)
            cv = Canvas(w, h)
            draw(cv, cam, to_e, cloth[r], skin[r], tex, face=skins[r % len(skins)] if skins else None, jewels=dump.jewels[r])
            tile = cv.image()
            if bare:
                tile = tile.convert("RGBA")
                tile.putalpha(Image.fromarray(np.where(np.isfinite(cv.z), 255, 0).astype(np.uint8), "L"))
                img.paste(tile, (c * w, r * h))
                continue
            label = f"{worn[r][0]} {outfit} {fit}{' F' if female else ''} {pose.replace('clip:', '')} {view}"
            if r in mantle:
                label += f"  m{mantle[r][0]:.0f}"
            ImageDraw.Draw(tile).text((4, 3), label, fill=(40, 40, 40))
            img.paste(tile, (c * w, r * h))
    img.save(out)
    print(out, len(cases), "cases")


if __name__ == "__main__":
    main()
