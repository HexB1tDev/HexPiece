#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""
The warlords drawn as the game draws them (client/npc/WarlordRenderer: the player's model with straight limbs, their boxes, their blade in
the hand, at the hip or on the back), beside a player:

  python3 tools/warlord_skins.py OUT.png [KEY...]              all of them (or those), front and back, and their faces
  python3 tools/warlord_preview.py OUT.png KEY CLIP TICK...    one of them in a clip at its ticks, from two sides (CLIP "calm": at his ease)
"""
import math
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parent))
import belly_preview as bp  # noqa: E402
import sword_view as sv  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent
NPC = ROOT / "src/main/resources/assets/hexhaki/textures/piece/npc"
SIZES = {"sojin": 1.0, "seraphine": 1.12, "halvard": 2.05, "rashomaru": 2.2, "valeria": 1.08, "steele": 1.5, "hale": 1.42, "blackmaw": 1.62}
BLADES = {"sojin": "dragonbone", "seraphine": "yakuza_kasen", "halvard": "murakumogiri", "rashomaru": "iron_mace", "valeria": "yoru", "steele": None, "hale": None, "blackmaw": None}
WOMEN = ("seraphine", "valeria")
PARTS = ["body", "head", "rightArm", "leftArm", "rightLeg", "leftLeg", "rightItem", "leftItem"]
CHANNELS = ["x", "y", "z", "pitch", "yaw", "roll", "bend"]
LIMB = {"head": "head", "right_arm": "rightArm", "left_arm": "leftArm", "right_leg": "rightLeg", "left_leg": "leftLeg"}
CAPE = (0.0, 0.0, 2.2)
GRIP = 4.0


def ease(name, x):
    """client/npc/StylePoser.ease."""
    table = {"constant": lambda: 0.0 if x < 1 else 1.0, "insine": lambda: 1 - math.cos(x * math.pi / 2), "outsine": lambda: math.sin(x * math.pi / 2),
             "inoutsine": lambda: -(math.cos(math.pi * x) - 1) / 2, "inquad": lambda: x * x, "outquad": lambda: 1 - (1 - x) ** 2,
             "inoutquad": lambda: 2 * x * x if x < 0.5 else 1 - (-2 * x + 2) ** 2 / 2, "incubic": lambda: x ** 3, "outcubic": lambda: 1 - (1 - x) ** 3,
             "inoutcubic": lambda: 4 * x ** 3 if x < 0.5 else 1 - (-2 * x + 2) ** 3 / 2}
    return table.get(name, lambda: x)()


def sample(clip, tick):
    """client/npc/StylePoser's reading of client/npc/WarlordPoses' own table: {part: ({channel: value}, weight)}."""
    import re
    if not TABLE:
        text = (ROOT / "src/main/java/com/hexhaki/piece/client/npc/WarlordPoses.java").read_text()
        rows = dict(re.findall(r"private static float\[\] (w\d+)\(\) \{\s*return new float\[\] \{([^}]*)\}", text))
        for name, row in re.findall(r'case "([a-z_]+)" -> (w\d+)\(\);', text):
            TABLE[name] = [float(v.strip().rstrip("F")) for v in rows[row].split(",")]
        for name, end, back in re.findall(r'case "([a-z_]+)" -> new int\[\] \{(-?\d+), (-?\d+)\}', text):
            TIMING[name] = (int(end), int(back))
    import warlord_anims as wa
    end, back = TIMING[clip]
    if tick > end:
        tick = end if back < 0 or back >= end else back + (tick - back) % (end - back)
    data, i, out = TABLE[clip], 0, {}
    while i + 2 < len(data):
        part, channel, count = PARTS[int(data[i])], CHANNELS[int(data[i + 1])], int(data[i + 2])
        frames = [data[i + 3 + 3 * k:i + 6 + 3 * k] for k in range(count)]
        v = frames[-1][1] if tick > frames[-1][0] else frames[0][1]
        for (t0, v0, _), (t1, v1, e1) in zip(frames, frames[1:]):
            if t0 <= tick <= t1:
                v = v0 + (v1 - v0) * ease(wa.EASINGS[int(e1)], (tick - t0) / (t1 - t0) if t1 > t0 else 1.0)
                break
        values, first = out.get(part, ({}, 1e9))
        values[channel] = v
        out[part] = (values, min(first, frames[0][0]))
        i += 3 + 3 * count
    for part, (values, first) in out.items():
        w = 1.0 if first <= 0 else min(1.0, max(0.0, tick / first))
        out[part] = (values, w * w * (3 - 2 * w))
    return out


TABLE, TIMING = {}, {}


def rot(axis, deg):
    a = math.radians(deg)
    c, s = math.cos(a), math.sin(a)
    m = np.eye(4)
    i, j = {"x": (1, 2), "y": (2, 0), "z": (0, 1)}[axis]
    m[i, i], m[i, j], m[j, i], m[j, j] = c, -s, s, c
    return m


def trans(x, y, z):
    m = np.eye(4)
    m[:3, 3] = (x, y, z)
    return m


def zyx(pitch, yaw, roll):
    return rot("z", roll) @ rot("y", yaw) @ rot("x", pitch)


def boxes(wide):
    """The player model's boxes (model px, y down, the neck at 0): name -> (pivot, faces)."""
    arm = 4 if wide else 3
    ay = 2.0 if wide else 2.5
    return {"head": ((0, 0, 0), bp.box(-4, -8, -4, 8, 8, 8, 0, 0) + bp.box(-4, -8, -4, 8, 8, 8, 32, 0, 0.5)),
            "body": ((0, 0, 0), bp.box(-4, 0, -2, 8, 12, 4, 16, 16) + bp.box(-4, 0, -2, 8, 12, 4, 16, 32, 0.25)),
            "rightArm": ((-5, ay, 0), bp.box(-arm + 1, -2, -2, arm, 12, 4, 40, 16) + bp.box(-arm + 1, -2, -2, arm, 12, 4, 40, 32, 0.25)),
            "leftArm": ((5, ay, 0), bp.box(-1, -2, -2, arm, 12, 4, 32, 48) + bp.box(-1, -2, -2, arm, 12, 4, 48, 48, 0.25)),
            "rightLeg": ((-1.9, 12, 0), bp.box(-2, 0, -2, 4, 12, 4, 0, 16) + bp.box(-2, 0, -2, 4, 12, 4, 0, 32, 0.25)),
            "leftLeg": ((1.9, 12, 0), bp.box(-2, 0, -2, 4, 12, 4, 16, 48) + bp.box(-2, 0, -2, 4, 12, 4, 0, 48, 0.25))}


def quads(canvas, cam, tex, units, m, faces):
    th, tw = tex.shape[:2]
    for corners, uvs in faces:
        c = np.array([list(p) + [1.0] for p in corners], float) @ m.T
        s = cam.project(c[:, :3])
        n = np.cross(c[1, :3] - c[0, :3], c[2, :3] - c[0, :3])
        ln = np.linalg.norm(n)
        if ln < 1e-12:
            continue
        shade = 0.55 + 0.45 * abs((n / ln) @ sv.LIGHT)
        cu, cv = sum(u for u, _ in uvs) / 4.0, sum(v for _, v in uvs) / 4.0
        uv = [((u + (cu - u) * 0.004) * tw / units / (tw - 1), (v + (cv - v) * 0.004) * th / units / (th - 1)) for u, v in uvs]
        canvas.tri(s[[0, 1, 2]], uv=[uv[0], uv[1], uv[2]], tex=tex, shade=shade)
        canvas.tri(s[[0, 2, 3]], uv=[uv[0], uv[2], uv[3]], tex=tex, shade=shade)


def figure(canvas, cam, skin, wide, k, offset, pose=None, gear=None, sheet=None, blade=None, held=False, female=False):
    """A body {k} times the model's size at {offset}; {pose}: a sampled clip, or None at his ease; its boxes and blade."""
    pose = pose or {}
    body, bw = pose.get("body", ({}, 0.0))
    b = {c: body.get(c, 0.0) * bw for c in CHANNELS}
    # the model's px (y down, the front -z) to the entity's blocks (y up, the front -z), the body moved and turned about its hips
    m = trans(offset[0], 0, offset[1]) @ trans(b["x"] * k, b["y"] * k, b["z"] * k) @ trans(0, 0.7 * k, 0)
    m = m @ rot("z", b["roll"]) @ rot("y", b["yaw"]) @ rot("x", b["pitch"] - b["bend"] * 0.5) @ trans(0, -0.7 * k, 0)
    m = m @ trans(0, 1.501 * k, 0) @ np.diag([-k / 16.0, -k / 16.0, k / 16.0, 1.0])
    rest = {"rightArm": (0, 0, 3), "leftArm": (0, 0, -3)}
    frames = {}
    for name, (pivot, faces) in boxes(wide).items():
        a = rest.get(name, (0, 0, 0))
        if name in pose:
            v, w = pose[name]
            to = (v.get("pitch", 0) + v.get("bend", 0) * (0.45 if name != "head" else 0), v.get("yaw", 0), v.get("roll", 0))
            a = tuple(p + (q - p) * w for p, q in zip(a, to))
        if name == "body":
            a = (0, 0, 0)
        frames[name] = m @ trans(*pivot) @ zyx(*a)
        quads(canvas, cam, np.asarray(skin.convert("RGBA"), float) / 255.0, 64.0, frames[name], faces)
    frames["cape"] = frames["body"] @ trans(*CAPE) @ rot("x", 7)
    if female:
        for jacket in (False, True):
            quads(canvas, cam, np.asarray(skin.convert("RGBA"), float) / 255.0, 64.0, frames["body"], bp.bust(jacket))
    if gear:
        tex = np.asarray(sheet.convert("RGBA"), float) / 255.0
        for g in gear:
            (x, y, z), (w, h, d) = g["at"], g["size"]
            quads(canvas, cam, tex, 128.0, frames[LIMB.get(g["part"], g["part"])] @ trans(*g["pivot"]) @ zyx(*g["rot"]),
                  bp.box(x, y, z, w, h, d, g["uv"][0], g["uv"][1], g["grow"]))
    if blade:
        size = 1.0 if blade in ("yoru", "iron_mace", "murakumogiri") else 1.25
        item, iw = pose.get("rightItem", ({}, 0.0))
        i = {c: item.get(c, 0.0) * iw for c in CHANNELS}
        if held:
            bend = pose.get("rightArm", ({}, 0.0))[0].get("bend", 0.0)
            at = frames["rightArm"] @ trans(-1.0 if wide else -0.5, 8.5, 0) @ rot("x", bend * 0.55) @ rot("z", i["roll"]) @ rot("y", i["yaw"]) @ rot("x", i["pitch"])
            at = at @ rot("z", -90) @ rot("x", -90) @ trans(0, -(GRIP - i["y"]) * size, 0) @ np.diag([size, size, size, 1])
            sv.draw_katana(canvas, cam, blade, at, blade=True)
        if blade == "yoru" and not held:
            at = frames["body"] @ trans(-7.5, 0.0, 5.4) @ rot("z", -45) @ rot("x", -4)
            sv.draw_katana(canvas, cam, blade, at, blade=True)
        elif size > 1.0:
            at = frames["body"] @ trans(3.4, 10.0, -4.2) @ rot("z", 95.6825) @ rot("y", 22.4011) @ rot("x", 114.953) @ np.diag([size, size, size, 1])
            sv.draw_katana(canvas, cam, blade, at, blade=not held, saya=True)


def grip():
    """KatanaRenderer.GRIP, the handle's place in the fist (model px along the blade)."""
    import re
    text = (ROOT / "src/main/java/com/hexhaki/piece/client/sword/KatanaRenderer.java").read_text()
    return float(re.search(r"float GRIP = (-?[\d.]+)F", text).group(1))


def made_ready():
    import supreme_blades
    supreme_blades.register()
    import warlord_skins as ws
    out = {}
    for i, key in enumerate(ws.KEYS):
        s, closed, gear, wide = ws.WARLORDS[key]()
        ws.pack(gear)
        out[key] = (s.img, closed, gear, wide, ws.sheet(gear, 7000 + i))
    return out


def warlord(canvas, cam, key, made, offset, clip=None, tick=0.0, blade=True):
    skin, _, gear, wide, sheet = made[key]
    pose = sample(clip, tick) if clip else None
    held = clip is not None or key in ("halvard", "rashomaru")
    figure(canvas, cam, skin, wide, SIZES[key] * 0.9375, offset, pose, gear, sheet, BLADES[key] if blade else None, held, key in WOMEN)


def clips(out, key, clip, ticks):
    global GRIP
    GRIP = grip()
    made = made_ready()
    k = SIZES[key]
    w, h = 330, 380
    img = Image.new("RGB", (w * len(ticks), h * 2))
    for row, yaw in enumerate((30, 115)):
        for col, tick in enumerate(ticks):
            canvas = sv.Canvas(w, h, bg=(150, 170, 190))
            cam = sv.Camera(yaw, 8.0, 125.0 / k, w / 2.0, h - 40)
            warlord(canvas, cam, key, made, (0, 0), None if clip == "calm" else clip, tick)
            t = canvas.image()
            d = ImageDraw.Draw(t)
            d.line([(0, h - 40), (w, h - 40)], fill=(120, 140, 160))
            d.text((6, 4), f"{key} {clip} {tick:g}", fill=(20, 20, 20))
            img.paste(t, (w * col, h * row))
    img.save(out)
    print(out)


def sheet(made, out):
    unit = 100.0
    order = list(made)
    wide = max(300 * len(order), int(unit * (1.6 + sum(1.5 * SIZES[key] + 0.5 for key in order))))
    img = Image.new("RGB", (wide, 560 * 2 + 330), (150, 170, 190))
    for row, yaw in enumerate((25, 205)):
        w, h = wide, 560
        canvas = sv.Canvas(w, h, bg=(150, 170, 190))
        cam = sv.Camera(yaw, 6.0, unit, w / 2.0, h - 40)
        theta = math.pi + math.radians(yaw)
        across = (math.cos(theta), math.sin(theta))
        x = -wide / unit / 2.0 + 0.5
        figure(canvas, cam, Image.open(NPC / "pirate_0.png"), False, 0.9375, (across[0] * x, across[1] * x))
        x += 0.9
        spots = []
        for key in order:
            half = 0.75 * SIZES[key]
            x += half
            spots.append((key, x))
            warlord(canvas, cam, key, made, (across[0] * x, across[1] * x), blade=False)
            x += half + 0.5
        tile = canvas.image()
        for key, at in spots:
            ImageDraw.Draw(tile).text((w / 2 + at * unit - 20, h - 24), key, fill=(20, 20, 20))
        img.paste(tile, (0, 560 * row))
    for i, key in enumerate(order):
        canvas = sv.Canvas(300, 330, bg=(150, 170, 190))
        cam = sv.Camera(18, 4.0, 270.0 / SIZES[key], 150, 330 + 250)
        warlord(canvas, cam, key, made, (0, 0), blade=False)
        img.paste(canvas.image(), (300 * i, 1120))
    img.save(out)
    print(out)


if __name__ == "__main__":
    clips(sys.argv[1], sys.argv[2], sys.argv[3], [float(t) for t in sys.argv[4:]] or [0.0])
