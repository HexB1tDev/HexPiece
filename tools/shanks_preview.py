#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.6.5: Shanks off-game beside a player, to judge his size and build (the owner on 4.6.4: "shanks is a man btw!, and he has muscles,
hes also a bit shorter, this is an abomination"). Each figure is vanilla's player model as client/npc/SeaFighterRenderer draws it
(HumanoidMobRenderer: no player 0.9375 scale, so a figure is 2.0 blocks; a player's own 1.875 is drawn for the player beside him), its
skin and second layer from the game's own texture, Shanks with the wide (classic) arms, his left arm and sleeve never drawn, scaled by
his renderer's numbers (read from the Java source), Gryphon in its saya at his left hip as the KatanaLayer lays it. One depth buffer
(tools/sword_view.Canvas), orthographic, from several sides.

  python3 tools/shanks_preview.py out.png [width height ...]     (pairs of scales to compare; default: the renderer's own)
"""
import math
import re
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parent))
import belly_preview as bp  # noqa: E402
import sword_view as sv  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent
TEX = ROOT / "src/main/resources/assets/hexhaki/textures/piece/npc"
RENDERER = ROOT / "src/main/java/com/hexhaki/piece/client/npc/SeaFighterRenderer.java"


def renderer_scale():
    m = re.search(r"SHANKS_WIDTH = ([\d.]+)F;.*?SHANKS_HEIGHT = ([\d.]+)F;", RENDERER.read_text(), re.S)
    return float(m.group(1)), float(m.group(2))


def parts(wide, left_arm=True):
    """The player model's boxes (model px, y down, the neck at 0): (name, pivot, box faces). Classic or slim arms."""
    arm = 4 if wide else 3
    ay = 2.0 if wide else 2.5
    out = [("head", (0, 0, 0), bp.box(-4, -8, -4, 8, 8, 8, 0, 0) + bp.box(-4, -8, -4, 8, 8, 8, 32, 0, 0.5)),
           ("body", (0, 0, 0), bp.box(-4, 0, -2, 8, 12, 4, 16, 16) + bp.box(-4, 0, -2, 8, 12, 4, 16, 32, 0.25)),
           ("rightArm", (-5, ay, 0), bp.box(-arm + 1, -2, -2, arm, 12, 4, 40, 16) + bp.box(-arm + 1, -2, -2, arm, 12, 4, 40, 32, 0.25)),
           ("rightLeg", (-1.9, 12, 0), bp.box(-2, 0, -2, 4, 12, 4, 0, 16) + bp.box(-2, 0, -2, 4, 12, 4, 0, 32, 0.25)),
           ("leftLeg", (1.9, 12, 0), bp.box(-2, 0, -2, 4, 12, 4, 16, 48) + bp.box(-2, 0, -2, 4, 12, 4, 0, 48, 0.25))]
    if left_arm:
        out.append(("leftArm", (5, ay, 0), bp.box(-1, -2, -2, arm, 12, 4, 32, 48) + bp.box(-1, -2, -2, arm, 12, 4, 48, 48, 0.25)))
    return out


def to_entity(scale, offset, model_scale=1.0):
    """Model px -> blocks in the entity's frame (y up, facing -z): LivingEntityRenderer's scale(-1, -1, 1), translate(0, -1.501, 0),
    a player's 0.9375 (model_scale), then the renderer's own scale (Shanks) and where the figure stands."""
    sx, sy, sz = scale
    m = np.eye(4)
    m[0, 0], m[1, 1], m[2, 2] = -sx * model_scale / 16.0, -sy * model_scale / 16.0, sz * model_scale / 16.0
    m[1, 3] = 1.501 * sy * model_scale
    m[0, 3], m[2, 3] = offset
    return m


def clip_pose(name, tick):
    """4.6.5: a player_animation clip sampled at {@code tick} as client/npc/StylePoser samples it (each keyframe's easing on the way
    into it; linear and outquad are all the Conqueror clips use), drawn as SeaFighterRenderer draws an NPC: each limb straight at its
    pitch plus 45% of its bend, the body's bend half of it as a hunch about the hips (0.7 blocks up). Returns {part: (pitch, yaw, roll)}
    in degrees for the model parts and the body's tip (degrees, + forward)."""
    import json
    data = json.load(open(ROOT / "src/main/resources/assets/hexhaki/player_animation" / (name + ".json")))
    emote = data["emote"]
    end, back = int(emote["endTick"]), int(emote.get("returnTick", 0)) if emote.get("isLoop") else -1
    if tick > end:
        tick = end if back < 0 or back >= end else back + (tick - back) % (end - back)
    tracks = {}
    for move in emote["moves"]:
        for part, values in move.items():
            if isinstance(values, dict):
                for channel, value in values.items():
                    tracks.setdefault((part, channel), []).append((move["tick"], value, move.get("easing", "linear")))

    def value(part, channel):
        frames = sorted(tracks.get((part, channel), []))
        if not frames:
            return 0.0
        if tick <= frames[0][0]:
            return frames[0][1]
        for (t0, v0, _), (t1, v1, e1) in zip(frames, frames[1:]):
            if t0 <= tick <= t1:
                t = (tick - t0) / (t1 - t0) if t1 > t0 else 1.0
                t = 1 - (1 - t) ** 2 if e1 == "outquad" else t
                return v0 + (v1 - v0) * t
        return frames[-1][1]

    pose = {}
    for part in ("head", "rightArm", "leftArm", "rightLeg", "leftLeg"):
        fold = 0.45 if part != "head" else 0.0
        pose[part] = (value(part, "pitch") + value(part, "bend") * fold, value(part, "yaw"), value(part, "roll"))
    body = -value("body", "pitch") + value("body", "bend") * 0.5
    return pose, body


def rot_zyx(pitch, yaw, roll):
    """ModelPart's rotation (model space, y down): Rz(roll) Ry(yaw) Rx(pitch), degrees."""
    x, y, z = (math.radians(a) for a in (pitch, yaw, roll))
    rx = np.array([[1, 0, 0], [0, math.cos(x), -math.sin(x)], [0, math.sin(x), math.cos(x)]])
    ry = np.array([[math.cos(y), 0, math.sin(y)], [0, 1, 0], [-math.sin(y), 0, math.cos(y)]])
    rz = np.array([[math.cos(z), -math.sin(z), 0], [math.sin(z), math.cos(z), 0], [0, 0, 1]])
    return rz @ ry @ rx


def draw_figure(canvas, cam, skin, wide, scale, offset, left_arm=True, model_scale=1.0, pose=None):
    tex = np.asarray(skin.convert("RGBA"), float) / 255.0
    th, tw = tex.shape[:2]
    m = to_entity(scale, offset, model_scale)
    limbs, tip = pose if pose else ({}, 0.0)
    if tip:
        # the hunch about the hips (0.7 blocks up, in Minecraft's frame + tips forward; this frame faces -z: the same turn about -x)
        hips = 0.7 * scale[1] * model_scale
        a = math.radians(-tip)
        r = np.eye(4)
        r[1, 1], r[1, 2], r[2, 1], r[2, 2] = math.cos(a), -math.sin(a), math.sin(a), math.cos(a)
        m = trans(offset[0], hips, offset[1]) @ r @ trans(-offset[0], -hips, -offset[1]) @ m
    for name, pivot, faces in parts(wide, left_arm):
        rr = rot_zyx(*limbs[name]) if name in limbs else np.eye(3)
        for corners, uvs in faces:
            local = np.array(corners, float) @ rr.T
            c = np.array([[p[0] + pivot[0], p[1] + pivot[1], p[2] + pivot[2], 1.0] for p in local]) @ m.T
            s = cam.project(c[:, :3])
            centre = np.mean(c[:, :3], axis=0)
            n = np.cross(c[1, :3] - c[0, :3], c[3, :3] - c[0, :3])
            ln = np.linalg.norm(n)
            if ln < 1e-12:
                continue
            n /= ln
            shade = 0.55 + 0.45 * abs(n @ sv.LIGHT)
            # texel centres: u in 64ths of the skin -> 0..1 as Canvas samples it (index = u * (w - 1)), a hair inside the rectangle
            cu = sum(u for u, _ in uvs) / 4.0
            cv = sum(v for _, v in uvs) / 4.0
            uv = [((u + (cu - u) * 0.002) * tw / 64.0 / (tw - 1), (v + (cv - v) * 0.002) * th / 64.0 / (th - 1)) for u, v in uvs]
            canvas.tri(s[[0, 1, 2]], uv=[uv[0], uv[1], uv[2]], tex=tex, shade=shade)
            canvas.tri(s[[0, 2, 3]], uv=[uv[0], uv[2], uv[3]], tex=tex, shade=shade)
            del centre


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


def draw_gryphon(canvas, cam, scale, offset, size=1.25):
    """The KatanaLayer's saya at the left hip (the body part unturned standing): (3.4, 10, -4.2) px, Z 95.68, Y 22.40, X 114.95 degrees,
    then KatanaRenderer's model px at px(katana) blocks (Katana.size), all in the model's frame (px), then to the entity's."""
    px = 1.0 / 16.0
    model = (trans(3.4 * px, 10.0 * px, -4.2 * px) @ rot("z", 95.6825) @ rot("y", 22.4011) @ rot("x", 114.953)
             @ np.diag([px * size, px * size, px * size, 1.0]))
    m = to_entity(scale, offset) @ np.diag([16.0, 16.0, 16.0, 1.0]) @ model
    try:
        sv.draw_katana(canvas, cam, "gryphon", m, saya=True, blade=True)
    except (KeyError, FileNotFoundError, OSError) as failure:
        print("gryphon not drawn:", failure)


def katana_size():
    text = (ROOT / "src/main/java/com/hexhaki/piece/sword/Katana.java").read_text()
    return 1.25 if "1.25" in text else 1.0


def tile(scales, yaw, w, h, pitch=8.0, label=None):
    shanks = Image.open(TEX / "shanks.png")
    player = Image.open(TEX / "pirate_0.png")
    tallest = max(sy for _, sy in scales) * 2.0
    unit = (h - 70) / tallest
    canvas = sv.Canvas(w, h, bg=(232, 236, 240))
    cam = sv.Camera(yaw, pitch, unit, w / 2.0, h - 40)
    # the figures side by side across the view (whatever side it is seen from): the player first, then each Shanks
    theta = math.pi + math.radians(yaw)
    across = (math.cos(theta), math.sin(theta))
    widths = [0.9] + [1.0 * sx + 0.9 for sx, _ in scales]
    total = sum(widths)
    x = -total / 2.0
    spots = []
    for wd in widths:
        spots.append(x + wd / 2.0)
        x += wd
    def at(sx):
        return (across[0] * sx, across[1] * sx)
    draw_figure(canvas, cam, player, False, (1.0, 1.0, 1.0), at(spots[0]), model_scale=0.9375)
    for i, (sx, sy) in enumerate(scales):
        offset = at(spots[i + 1])
        draw_figure(canvas, cam, shanks, True, (sx, sy, sx), offset, left_arm=False)
        draw_gryphon(canvas, cam, (sx, sy, sx), offset, katana_size())
    img = canvas.image()
    d = ImageDraw.Draw(img)
    base = h - 40
    for b in range(0, int(tallest) + 2):
        y = base - b * unit
        d.line([(4, y), (14, y)], fill=(90, 90, 90))
        d.text((16, y - 6), f"{b}", fill=(60, 60, 60))
    if label:
        d.text((24, 8), label, fill=(20, 20, 20))
    return img


def clips_sheet(out):
    """Shanks in each of his Conqueror clips (npc/ShanksRules.CLIPS) at a few moments, front and three-quarter, as his renderer draws them."""
    sw, sh = renderer_scale()
    shanks = Image.open(TEX / "shanks.png")
    clips = [("shanks_charge", (4, 8, 28, 48)), ("shanks_clash", (3, 6, 16, 36)), ("shanks_win", (4, 7, 30, 76)),
             ("shanks_lose", (2, 4, 14, 60))]
    tw, th = 230, 300
    sheet = Image.new("RGB", (tw * 8, th * len(clips)), (255, 255, 255))
    for row, (clip, ticks) in enumerate(clips):
        for col, (tick, yaw) in enumerate([(t, y) for t in ticks for y in (20, 60)]):
            canvas = sv.Canvas(tw, th, bg=(232, 236, 240))
            cam = sv.Camera(yaw, 8.0, (th - 50) / 2.2, tw / 2.0, th - 20)
            draw_figure(canvas, cam, shanks, True, (sw, sh, sw), (0.0, 0.0), left_arm=False, pose=clip_pose(clip, tick))
            draw_gryphon(canvas, cam, (sw, sh, sw), (0.0, 0.0), katana_size())
            img = canvas.image()
            ImageDraw.Draw(img).text((6, 4), f"{clip} t{tick} yaw{yaw}", fill=(20, 20, 20))
            sheet.paste(img, (col * tw, row * th))
    sheet.save(out)
    print(out)


def figure(out, clip, tick, yaw):
    """Shanks posed in {@code clip} at {@code tick}, alone on a clear background, in tools/preview/CutInPreview's figure format: 12 px a
    unit, a player's 1.875 blocks 32 units, the feet at 85% of the height (taller than a player's 480 so his 2.0 blocks fit)."""
    sw, sh = renderer_scale()
    per_block = 12 * 32 / 1.875
    h = 520
    w = 480
    key = (1, 254, 1)
    canvas = sv.Canvas(w, h, bg=key)
    cam = sv.Camera(yaw, 0.0, per_block, w / 2.0, h * 408.0 / 480.0)
    draw_figure(canvas, cam, Image.open(TEX / "shanks.png"), True, (sw, sh, sw), (0.0, 0.0), left_arm=False, pose=clip_pose(clip, tick))
    draw_gryphon(canvas, cam, (sw, sh, sw), (0.0, 0.0), katana_size())
    rgb = canvas.image().convert("RGBA")
    px = np.asarray(rgb).copy()
    clear = (px[..., 0] == key[0]) & (px[..., 1] == key[1]) & (px[..., 2] == key[2])
    px[clear, 3] = 0
    Image.fromarray(px, "RGBA").save(out)
    print(out)


def main():
    out = sys.argv[1] if len(sys.argv) > 1 else "shanks.png"
    if len(sys.argv) > 2 and sys.argv[2] == "clips":
        clips_sheet(out)
        return
    if len(sys.argv) > 2 and sys.argv[2] == "figure":
        figure(out, sys.argv[3], float(sys.argv[4]), float(sys.argv[5]))
        return
    nums = [float(a) for a in sys.argv[2:]]
    scales = [(nums[i], nums[i + 1]) for i in range(0, len(nums) - 1, 2)] or [renderer_scale()]
    views = [(0, "front"), (35, "three-quarter (his right)"), (-90, "his left side"), (180, "back")]
    h = 620
    w = int(80 + (0.9 + sum(sx + 0.9 for sx, _ in scales)) * (h - 70) / (max(sy for _, sy in scales) * 2.0))
    sheet = Image.new("RGB", (w * 2, h * 2), (255, 255, 255))
    for i, (yaw, name) in enumerate(views):
        label = name + "  |  " + "  ".join(f"{sx}x{sy} = {sy * 2.0:.2f} blocks" for sx, sy in scales) + "  (player 1.875)"
        sheet.paste(tile(scales, yaw, w, h, label=label), ((i % 2) * w, (i // 2) * h))
    sheet.save(out)
    print(out)


if __name__ == "__main__":
    main()
