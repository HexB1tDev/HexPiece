#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""6.6.1: the README's gallery cards (docs/gallery/*.jpg), one per subject, all in one look: a painted backdrop (open sea at golden
hour, a night storm, a ship's deck), the subject laid on it with a soft shadow, and a title plate in the lower left. The subjects are
the mod's own assets as the game draws them: the devil fruits' icons from the built jar, and renders made by the repository's own
viewers (passed in as transparent PNGs). No boss appears in the gallery.

Usage: python3 tools/readme_gallery.py fruits OUT.jpg [--jar=build/hexpiece-X.jar] [--bare]
       python3 tools/readme_gallery.py card OUT.jpg TITLE SUBTITLE BACKDROP IMAGE.png[,IMAGE.png...] [--labels=a|b|c] [--weights=2,1,1]
                                       [--uniform]   (one scale for all, standing on one line)
       python3 tools/readme_gallery.py storms OUT.jpg TITLE SUBTITLE BACKDROP IMAGE.png,... [--labels=a|b]   (light, in columns)
       python3 tools/readme_gallery.py icons OUT.jpg TITLE SUBTITLE BACKDROP KEY,KEY,... [--jar=...] [--cols=7]   (items' icons)
       python3 tools/readme_gallery.py katanas OUT_DIR KEY,KEY,...   (each katana and its saya, transparent)
       python3 tools/readme_gallery.py giraffe|phoenix|boss OUT.png YAW PITCH STATE... [--classes=CP]   (a transparent render)
       python3 tools/readme_gallery.py feature OUT.jpg PICTURE [LEFT,TOP,RIGHT,BOTTOM] [--subject=0.8 --kind=dusk]   (a picture of the
                                       front page's table, 960 by 540, without words: a cut of a picture, or a transparent render)
       python3 tools/readme_gallery.py ship OUT.png NAME YAW PITCH [--shell=ID]   (a transparent render; build/ first)
BACKDROP: sea, night, deck, dusk.

The cards as published: fruits; forms (card, dusk, --weights=1.85,1.45,1.6,1.1,1.0: tools/preview/DragonPreview --bare, PhoenixDump through phoenix,
AlloPreview --bare "beast:v_roar:0.75:45:8:22:5" cropped to its contents, LucciPreview --bare, giraffe); haki (storms, night: tools/preview/GalleryShots, one Will each, the camera turned 50 degrees round the storm
between them); swords (katanas, then card --uniform on the deck); clothes (tools/grand_fleet_view.py --bare --skin=, card --uniform,
dusk); pirate_ships and marine_ships (ship at yaw 215, pitch 16, card); food (icons, deck).
"""
import io
import json
import math
import os
import random
import re
import sys
import zipfile

import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
W, H = 1280, 720
FONTS = "/usr/share/fonts/opentype/inter"


def font(weight, size):
    """Inter at a weight (Regular, SemiBold, Bold, ExtraBold), or PIL's own when Inter is not installed."""
    path = os.path.join(FONTS, f"Inter-{weight}.otf")
    try:
        return ImageFont.truetype(path, size)
    except OSError:
        return ImageFont.load_default()


def newest_jar():
    build = os.path.join(ROOT, "build")
    jars = [os.path.join(build, n) for n in os.listdir(build) if n.startswith("hexpiece-") and n.endswith(".jar")]
    return max(jars, key=os.path.getmtime)


def lerp(a, b, t):
    return a + (b - a) * t


def gradient(top, bottom, h, w, power=1.0):
    t = (np.linspace(0.0, 1.0, h) ** power)[:, None, None]
    return np.broadcast_to(np.array(top, np.float32) * (1 - t) + np.array(bottom, np.float32) * t, (h, w, 3)).copy()


def backdrop(kind, w=W, h=H, seed=7):
    """A painted backdrop: 'sea' (open sea at golden hour), 'dusk' (the sea at dusk, rosier), 'night' (a stormy night sky over a dark
    sea) or 'deck' (warm planks of a ship's deck under a lantern's glow). Soft and out of focus, so the subject stands out on it."""
    rng = random.Random(seed)
    if kind == "deck":
        img = gradient((92, 58, 34), (52, 30, 18), h, w)
        planks = 9
        for i in range(planks):
            y0 = int(h * i / planks)
            shade = 0.9 + 0.2 * rng.random()
            img[y0:y0 + 2, :] *= 0.55
            img[y0 + 2:int(h * (i + 1) / planks), :] *= shade
            for _ in range(40):
                gy = rng.randint(y0 + 3, max(y0 + 4, int(h * (i + 1) / planks) - 2))
                gx = rng.randint(0, w - 1)
                ln = rng.randint(40, 260)
                img[gy:gy + 1, gx:gx + ln] *= 0.86
        yy, xx = np.mgrid[0:h, 0:w]
        glow = np.exp(-(((xx - w * 0.5) / (w * 0.45)) ** 2 + ((yy - h * 0.35) / (h * 0.6)) ** 2))[..., None]
        img = img * (0.55 + 0.75 * glow) + np.array([60, 36, 8], np.float32) * glow * 0.35
    else:
        horizon = int(h * (0.6 if kind != "night" else 0.66))
        if kind == "night":
            sky_top, sky_low, sea_near, sea_far = (10, 12, 30), (44, 34, 70), (6, 10, 22), (24, 26, 52)
            sun = None
        elif kind == "dusk":
            sky_top, sky_low, sea_near, sea_far = (40, 52, 110), (236, 140, 112), (18, 40, 74), (120, 96, 120)
            sun = (0.62, 0.92, (255, 196, 150))
        else:
            sky_top, sky_low, sea_near, sea_far = (52, 104, 168), (244, 206, 150), (16, 56, 92), (92, 132, 160)
            sun = (0.7, 0.9, (255, 226, 170))
        img = np.zeros((h, w, 3), np.float32)
        img[:horizon] = gradient(sky_top, sky_low, horizon, w, 1.4)
        img[horizon:] = gradient(sea_far, sea_near, h - horizon, w, 0.6)
        yy, xx = np.mgrid[0:h, 0:w]
        if sun is not None:
            sx, sy, colour = sun[0] * w, sun[1] * horizon, np.array(sun[2], np.float32)
            d = np.sqrt((xx - sx) ** 2 + (yy - sy) ** 2)
            img += colour * (np.exp(-(d / (w * 0.22)) ** 2) * 0.45)[..., None]
            img += colour * (np.exp(-(d / 38.0) ** 2) * 0.8)[..., None]
            # the sun's road on the sea: broken light under it
            for _ in range(260):
                y = rng.uniform(horizon + 2, h)
                spread = (y - horizon) / (h - horizon)
                x = sx + rng.gauss(0, 30 + 220 * spread)
                ln = rng.uniform(8, 40 + 120 * spread)
                a = 0.25 + 0.5 * (1 - spread)
                y0 = int(y)
                x0, x1 = int(max(0, x - ln / 2)), int(min(w, x + ln / 2))
                if x1 > x0:
                    img[y0:y0 + 2, x0:x1] = img[y0:y0 + 2, x0:x1] * (1 - a) + colour * a
        # clouds: soft bands of light (or of storm) over the sky
        clouds = Image.new("L", (w, h), 0)
        cd = ImageDraw.Draw(clouds)
        for _ in range(18 if kind != "night" else 26):
            cx, cy = rng.uniform(-100, w + 100), rng.uniform(h * 0.05, horizon * 0.85)
            rx, ry = rng.uniform(120, 360), rng.uniform(14, 40)
            cd.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], fill=rng.randint(40, 110))
        clouds = np.asarray(clouds.filter(ImageFilter.GaussianBlur(28)), np.float32)[..., None] / 255.0
        tint = np.array((255, 236, 220) if kind != "night" else (70, 62, 110), np.float32)
        img = img * (1 - clouds * 0.55) + tint * clouds * 0.55
        # swell: faint long lines on the sea
        for _ in range(120):
            y = rng.uniform(horizon + 3, h)
            x = rng.uniform(0, w)
            ln = rng.uniform(30, 160) * (0.4 + (y - horizon) / (h - horizon))
            y0, x0, x1 = int(y), int(max(0, x - ln)), int(min(w, x + ln))
            if x1 > x0:
                img[y0:y0 + 1, x0:x1] *= 1.12
        if kind == "night":
            for _ in range(140):  # stars between the clouds
                x, y = rng.randint(0, w - 1), rng.randint(0, int(horizon * 0.7))
                img[y, x] = np.maximum(img[y, x], (200, 200, 230))
    out = Image.fromarray(np.clip(img, 0, 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(1.6))
    return vignette(out)


def vignette(im, strength=0.42):
    w, h = im.size
    yy, xx = np.mgrid[0:h, 0:w]
    d = np.sqrt(((xx - w / 2) / (w / 2)) ** 2 + ((yy - h / 2) / (h / 2)) ** 2)
    v = 1.0 - strength * np.clip(d - 0.35, 0, 1) ** 1.5
    arr = np.asarray(im, np.float32) * v[..., None]
    return Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8))


def shadowed(base, sprite, at, blur=14, offset=(10, 14), darkness=150):
    """sprite (RGBA) pasted on base at (x, y) over its own soft shadow."""
    alpha = sprite.split()[3]
    shadow = Image.new("RGBA", sprite.size, (0, 0, 0, 0))
    shadow.putalpha(alpha.point(lambda a: min(darkness, a)))
    pad = blur * 3
    canvas = Image.new("RGBA", (sprite.width + pad * 2, sprite.height + pad * 2), (0, 0, 0, 0))
    canvas.paste(shadow, (pad, pad), shadow)
    canvas = canvas.filter(ImageFilter.GaussianBlur(blur))
    base.alpha_composite(canvas, (int(at[0] - pad + offset[0]), int(at[1] - pad + offset[1])))
    base.alpha_composite(sprite, (int(at[0]), int(at[1])))


def plate(base, title, subtitle):
    """The title plate in the lower left: a dark glass band, the title in bold, a line under it in a lighter weight."""
    d = ImageDraw.Draw(base)
    ft, fs = font("ExtraBold", 46), font("Medium", 21)
    tw = d.textlength(title, font=ft)
    sw = d.textlength(subtitle, font=fs) if subtitle else 0
    bw = int(max(tw, sw) + 64)
    band = Image.new("RGBA", (bw, 118), (8, 14, 26, 0))
    bd = ImageDraw.Draw(band)
    for x in range(bw):
        a = int(176 * min(1.0, (bw - x) / 90.0))
        bd.line([(x, 0), (x, 117)], fill=(8, 14, 26, a))
    base.alpha_composite(band, (0, H - 150))
    d.rectangle([0, H - 150, 6, H - 33], fill=(214, 58, 58, 255))
    d.text((30, H - 143), title, font=ft, fill=(255, 255, 255, 255))
    if subtitle:
        d.text((32, H - 82), subtitle, font=fs, fill=(214, 224, 236, 255))
    mark = "HexPiece by HexB1tDev"
    fm = font("SemiBold", 16)
    d.text((W - 22 - d.textlength(mark, font=fm), H - 34), mark, font=fm, fill=(255, 255, 255, 170))


def plain(name):
    """A lang name without its colour codes."""
    return re.sub("\u00a7.", "", name).strip()


def fruits(out, jar, bare=False):
    """Every devil fruit's icon as the inventory draws it (nearest-neighbour, no smoothing), in up to three rows over the sea, each named.
    BARE: without the title plate and the names, sized for the front page (docs/readme/features/fruits.jpg)."""
    z = zipfile.ZipFile(jar)
    lang = json.loads(z.read("assets/hexhaki/lang/en_us.json"))
    names = sorted(n for n in z.namelist() if n.startswith("assets/hexhaki/textures/item/")
                   and (n.endswith("_no_mi.png") or n.endswith("nika_fruit.png")) and "/black_soul" not in n)
    base = backdrop("sea", seed=11).convert("RGBA")
    cols = max(8, -(-len(names) // 3))  # three rows at most: a fourth would fall behind the title plate
    gap_x, gap_y = min(150, (W - 80) / cols), 150
    size = min(104, int(gap_x - 28))
    x0 = (W - (cols - 1) * gap_x) / 2
    y0 = 58
    if bare:
        gap_y, size, y0 = 214, int(gap_x - 8), 62
    label = font("SemiBold", 15)
    d = ImageDraw.Draw(base)
    for i, n in enumerate(names):
        key = n.split("/")[-1][:-4]
        icon = Image.open(io.BytesIO(z.read(n))).convert("RGBA").resize((size, size), Image.NEAREST)
        in_row = min(cols, len(names) - (i // cols) * cols)  # a short last row is centred
        cx = x0 + (i % cols + (cols - in_row) / 2) * gap_x
        cy = y0 + (i // cols) * gap_y
        bob = 6 * math.sin(i * 1.7)
        shadowed(base, icon, (cx - size / 2, cy + bob), blur=9, offset=(6, 12), darkness=120)
        name = plain(lang.get("item.hexhaki." + key, key)).split(":")[0]
        name = name.replace(" no Mi", "")
        if not bare:
            tw = d.textlength(name, font=label)
            d.text((cx - tw / 2 + 1, cy + size + 6 + bob + 1), name, font=label, fill=(0, 0, 0, 160))
            d.text((cx - tw / 2, cy + size + 6 + bob), name, font=label, fill=(255, 255, 255, 255))
    if bare:
        base.convert("RGB").resize((960, 540), Image.LANCZOS).save(out, quality=88, optimize=True)
        return
    plate(base, "Devil Fruits", f"{len(names)} fruits to find, each with its own powers")
    base.convert("RGB").save(out, quality=90)


def icons(out, title, subtitle, kind, keys, jar, cols=7):
    """Items' icons as the inventory draws them (nearest-neighbour), in rows over a backdrop, each named (two lines where long)."""
    z = zipfile.ZipFile(jar)
    lang = json.loads(z.read("assets/hexhaki/lang/en_us.json"))
    base = backdrop(kind, seed=len(title) * 5 + 1).convert("RGBA")
    size = 96
    rows = (len(keys) + cols - 1) // cols
    gap_x = (W - 120) / cols
    gap_y = min(170, (H - 230) / rows)
    x0 = 60 + gap_x / 2
    y0 = 40
    label = font("SemiBold", 15)
    d = ImageDraw.Draw(base)
    for i, key in enumerate(keys):
        path = next(n for n in z.namelist() if n.startswith("assets/hexhaki/textures/item/") and n.endswith("/" + key + ".png"))
        icon = Image.open(io.BytesIO(z.read(path))).convert("RGBA").resize((size, size), Image.NEAREST)
        cx = x0 + (i % cols) * gap_x
        cy = y0 + (i // cols) * gap_y
        shadowed(base, icon, (cx - size / 2, cy), blur=9, offset=(6, 12), darkness=120)
        words = plain(lang.get("item.hexhaki." + key, key)).split()
        lines = [" ".join(words)]
        if d.textlength(lines[0], font=label) > gap_x - 12:
            best = min(range(1, len(words)), key=lambda k: abs(d.textlength(" ".join(words[:k]), font=label)
                                                               - d.textlength(" ".join(words[k:]), font=label)))
            lines = [" ".join(words[:best]), " ".join(words[best:])]
        for j, line in enumerate(lines):
            tw = d.textlength(line, font=label)
            ty = cy + size + 6 + j * 18
            d.text((cx - tw / 2 + 1, ty + 1), line, font=label, fill=(0, 0, 0, 160))
            d.text((cx - tw / 2, ty), line, font=label, fill=(255, 255, 255, 255))
    plate(base, title, subtitle)
    base.convert("RGB").save(out, quality=90)


def card(out, title, subtitle, kind, images, labels=None, weights=None, uniform=False):
    """A backdrop with transparent renders laid across it side by side (each scaled to fit its share of the width, the shares in
    proportion to weights; uniform: all at the one scale that fits them all, standing on one line), each over its shadow, optionally
    captioned."""
    base = backdrop(kind, seed=len(title) * 7 + 3).convert("RGBA")
    sprites = []
    for path in images:
        im = Image.open(path).convert("RGBA")
        box = im.getbbox()
        sprites.append(im.crop(box) if box else im)
    n = len(sprites)
    weights = weights or [1.0] * n
    area_w, area_h = W - 80, H - 190 - (30 if labels else 0)
    d = ImageDraw.Draw(base)
    cap = font("SemiBold", 19)
    left = 40.0
    fits = [min((area_w * weights[i] / sum(weights) - 30) / s.width, area_h / s.height) for i, s in enumerate(sprites)]
    tallest = max(s.height for s in sprites) * min(fits)
    for i, s in enumerate(sprites):
        share = area_w * weights[i] / sum(weights)
        k = min(fits) if uniform else fits[i]
        s = s.resize((max(1, int(s.width * k)), max(1, int(s.height * k))), Image.LANCZOS)
        cx = left + share / 2
        left += share
        x = cx - s.width / 2
        if uniform:
            y = 30 + (area_h + tallest) / 2 - s.height
        else:
            y = 30 + (area_h - s.height) / 2
        shadowed(base, s, (x, y))
        if labels and i < len(labels) and labels[i]:
            tw = d.textlength(labels[i], font=cap)
            d.text((cx - tw / 2 + 1, y + s.height + 9), labels[i], font=cap, fill=(0, 0, 0, 170))
            d.text((cx - tw / 2, y + s.height + 8), labels[i], font=cap, fill=(255, 255, 255, 255))
    plate(base, title, subtitle)
    base.convert("RGB").save(out, quality=90)


def storms(out, title, subtitle, kind, images, labels):
    """Light on its own (tools/preview/GalleryShots's transparent storms): each image's middle in its own column of the backdrop, with
    no shadow, its sides faded into the next column's, captioned under it."""
    base = backdrop(kind, seed=len(title) * 7 + 3).convert("RGBA")
    d = ImageDraw.Draw(base)
    cap = font("SemiBold", 21)
    n = len(images)
    col = W / n
    area_h = H - 200
    for i, path in enumerate(images):
        im = Image.open(path).convert("RGBA")
        w, h = im.size
        cw = int(h * 0.68 * col / area_h)
        window = im.crop(((w - cw) // 2, int(h * 0.02), (w + cw) // 2, int(h * 0.70)))
        window = window.resize((int(col), area_h), Image.LANCZOS)
        a = np.asarray(window).astype(np.float32)
        x = np.linspace(0.0, 1.0, window.width)
        ramp = np.clip(np.minimum(x, 1.0 - x) / 0.16, 0.0, 1.0)
        y = np.linspace(0.0, 1.0, window.height)
        fall = np.clip(np.minimum((1.0 - y) / 0.36, y / 0.07), 0.0, 1.0) ** 1.4
        a[..., 3] *= (ramp[None, :] ** 1.5) * fall[:, None]
        base.alpha_composite(Image.fromarray(a.astype(np.uint8), "RGBA"), (int(i * col), 24))
        if labels and i < len(labels) and labels[i]:
            cx = (i + 0.5) * col
            tw = d.textlength(labels[i], font=cap)
            d.text((cx - tw / 2 + 1, 24 + area_h + 7), labels[i], font=cap, fill=(0, 0, 0, 170))
            d.text((cx - tw / 2, 24 + area_h + 6), labels[i], font=cap, fill=(255, 255, 255, 255))
    plate(base, title, subtitle)
    base.convert("RGB").save(out, quality=90)


def katanas(out_dir, keys, size=900):
    """Each katana (tools/katana_render.py's renderer, the game's lighting and the blade's shine) upright, a little turned, its saya
    standing behind it to the right: one transparent PNG per katana, named by its key."""
    import katana_render
    meshes, textures = katana_render.load()
    os.makedirs(out_dir, exist_ok=True)
    rot = katana_render.rotation(0.0, 0.25, 0.0)
    for key in keys:
        blade = katana_render.render(meshes[key], textures[key], rot, size, size / 30.0, (0.0, 7.2, 0.0))
        saya = katana_render.render(meshes[key + "_sheath"], textures[key], rot, size, size / 30.0, (0.0, 7.2, 0.0))
        pair = Image.new("RGBA", (int(size * 1.12), size), (0, 0, 0, 0))
        pair.alpha_composite(saya, (int(size * 0.12), -int(size * 0.03)))
        pair.alpha_composite(blade, (0, 0))
        box = pair.getbbox()
        (pair.crop(box) if box else pair).save(os.path.join(out_dir, key + ".png"))


def ortho(faces, yaw, pitch, out, size=(1400, 1400)):
    """The faces drawn as tools/fleet_view.py draws a model (flat-lit, square to the view) from (yaw, pitch), on nothing: a transparent
    PNG, drawn at twice the size and brought down so its edges are smooth."""
    import fleet_view
    fleet_view.VIEWS["gallery"] = (yaw, pitch)
    im = fleet_view.render(faces, [], "gallery", size=(size[0] * 2, size[1] * 2), transparent=True)
    im = im.convert("RGBa").resize(size, Image.LANCZOS).convert("RGBA")
    box = im.getbbox()
    (im.crop(box) if box else im).save(out)


def giraffe(out, classes, state, yaw, pitch):
    """The Ushi Ushi no Mi, Model: Giraffe's hybrid (tools/kaku_view.py), state as kaku_view takes it."""
    import animals_bake
    import beast_view
    import kaku_view
    data = animals_bake.kaku_project()
    geo = animals_bake.geo(data, "kaku", animals_bake.KAKU_LEAVE_OUT)["minecraft:geometry"][0]
    tex = np.asarray(Image.open(io.BytesIO(animals_bake.texture(data))).convert("RGBA")).astype(np.float32) / 255.0
    bones, _, _ = kaku_view.dump(state, classes)
    ortho(beast_view.faces_of(geo, tex, bones, 2.0), yaw, pitch, out)


def phoenix(out, classes, state, yaw, pitch):
    """The Tori Tori no Mi, Model: Phoenix's full bird (tools/phoenix_view.py), state as phoenix_view takes it."""
    import phoenix_pack
    import phoenix_view
    files = phoenix_pack.assets()
    geo = json.loads(files[phoenix_pack.GEO])["minecraft:geometry"][0]
    tex = np.asarray(Image.open(io.BytesIO(files[phoenix_pack.TEXTURE])).convert("RGBA")).astype(np.float32) / 255.0
    bones, _, scale, drawn = phoenix_view.dump(state, classes)
    ortho(phoenix_view.faces(geo, tex, bones, scale, 0.0, False, drawn), yaw, pitch, out)


def boss(out, classes, state, yaw, pitch):
    """A legendary boss (tools/boss_view.py), state as boss_view takes it: its model, its clip, the seconds into it."""
    import boss_view
    geo, tex = boss_view.pack(state[0])
    bones, _, _ = boss_view.dump(state[0], state[1:], classes)
    ortho(boss_view.faces_ordered(geo, tex, bones, 2.0, "zyx"), yaw, pitch, out)


def feature(out, picture, box=None, subject=None, kind="dusk", size=(960, 540)):
    """A picture of the front page (docs/readme/features): 16 to 9 and all of one size, without words on it. PICTURE is cut to BOX (left,
    top, right, bottom; the middle of it when none is given), or is a transparent render laid on a painted backdrop (SUBJECT: how much of
    the height it fills)."""
    w, h = size
    im = Image.open(picture)
    if subject:
        im = im.convert("RGBA")
        im = im.crop(im.getbbox())
        k = min(h * subject / im.height, w * 0.92 / im.width)
        im = im.resize((round(im.width * k), round(im.height * k)), Image.LANCZOS)
        base = backdrop(kind, w, h, seed=5).convert("RGBA")
        shadowed(base, im, ((w - im.width) // 2, (h - im.height) // 2))
        im = vignette(base.convert("RGB"), 0.25)
    else:
        im = im.convert("RGB")
        if box is None:
            iw = min(im.width, im.height * w / h)
            ih = iw * h / w
            box = ((im.width - iw) / 2, (im.height - ih) / 2, (im.width + iw) / 2, (im.height + ih) / 2)
        im = im.crop(tuple(round(v) for v in box)).resize(size, Image.LANCZOS)
    im.convert("RGB").save(out, quality=88, optimize=True)


def ship(out, name, yaw, pitch, shell="standard"):
    """A ship of the fleet (tools/fleet_view.py) with her sails set and her fittings, from the built jar and build/classes."""
    import fleet_view
    geo, tex = fleet_view.pack(name)
    bones, _, _, hidden = fleet_view.dump(name, ["0", "0", "1", "0", "0", "0", "0", "99"])
    hidden = fleet_view.shell_hidden(name, hidden, shell)
    faces = fleet_view.triangles(geo, tex, bones, hidden, 0.0)
    faces += fleet_view.furniture_faces(fleet_view.dump.pieces, fleet_view.hull_matrix(bones))
    ortho(faces, yaw, pitch, out, size=(1800, 1400))


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    opts = dict(a[2:].split("=", 1) for a in sys.argv[1:] if a.startswith("--") and "=" in a)
    if args[0] == "fruits":
        fruits(args[1], opts.get("jar") or newest_jar(), "--bare" in sys.argv)
    elif args[0] == "card":
        card(args[1], args[2], args[3], args[4], args[5].split(","), opts["labels"].split("|") if "labels" in opts else None,
             [float(v) for v in opts["weights"].split(",")] if "weights" in opts else None, "--uniform" in sys.argv)
    elif args[0] == "icons":
        # icons OUT.jpg TITLE SUBTITLE BACKDROP key,key,... [--jar=PATH] [--cols=N]
        icons(args[1], args[2], args[3], args[4], args[5].split(","), opts.get("jar") or newest_jar(), int(opts.get("cols", "7")))
    elif args[0] == "storms":
        # storms OUT.jpg TITLE SUBTITLE BACKDROP a.png,b.png,... --labels=a|b|...
        storms(args[1], args[2], args[3], args[4], args[5].split(","), opts["labels"].split("|") if "labels" in opts else None)
    elif args[0] == "katanas":
        # katanas OUT_DIR key,key,...
        katanas(args[1], args[2].split(","))
    elif args[0] == "feature":
        # feature OUT.jpg PICTURE [LEFT,TOP,RIGHT,BOTTOM] [--subject=0.8 --kind=dusk]
        feature(args[1], args[2], [float(v) for v in args[3].split(",")] if len(args) > 3 else None,
                float(opts["subject"]) if "subject" in opts else None, opts.get("kind", "dusk"))
    elif args[0] in ("giraffe", "phoenix", "boss"):
        # giraffe|phoenix|boss OUT.png YAW PITCH STATE... --classes=CP
        render = {"giraffe": giraffe, "phoenix": phoenix, "boss": boss}[args[0]]
        render(args[1], opts.get("classes", os.path.join(ROOT, "build", "classes")), args[4:], float(args[2]), float(args[3]))
    elif args[0] == "ship":
        # ship OUT.png NAME YAW PITCH [--shell=ID]
        ship(args[1], args[2], float(args[3]), float(args[4]), opts.get("shell", "standard"))
    elif args[0] == "backdrop":
        backdrop(args[2]).save(args[1])
    else:
        raise SystemExit(__doc__)
    print(args[1])


if __name__ == "__main__":
    main()
