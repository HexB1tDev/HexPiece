#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.4.3: a sunk ship's floating chests (fleet/FloatingCrate, client/fleet/CrateRenderer), the chests as items in their ranks
(client/fleet/ChestItemRenderer) and the crate spear on its line (fleet/CrateHook, client/fleet/CrateHookRenderer) drawn as the game draws
them, for judging (every render is judged by eye).

The chests and the spear are the game's own quads (fleet/ChestArt, fleet/SpearArt, already lit, dumped by tools/preview/CrateDump.java
from build/classes). The scene is a ship of the fleet (tools/fleet_view.py: her model, her pose from the built classes) afloat on the
sea, a figure at her port rail with the spear, chests afloat off her side. The placements are the game's own math, written out here:
  - a chest rides with its foot FloatingCrate.FLOAT_DEPTH (0.32) under the surface, its middle CrateRenderer.MIDDLE over its foot, lifted
    by its bob, turned by its yaw, rolled and pitched about its middle (CrateRenderer.rock);
  - the spear's point: hooked, on the chest's lid at its foot + 0.72, pitched -55; in flight, CrateHook's ballistics;
  - its line from where it is tied (SpearArt.TIED back along it) to the thrower's spear hand (CrateHookRenderer.hand), straight while
    taut, else a lead's hang (CrateHookRenderer.point).
--hook=OUT.png (5.4.9): the boarding hook (fleet/BoardingHook, fleet/HookArt, client/fleet/BoardingHookRenderer): bitten over her port
rail, its thrower drawn up out of the water on its taut rope; the hook close on her rail; thrown, tumbling in flight; the grapnel alone
from three sides. Its orientation as the renderer has it: in flight along its flight, rolled by its tumble; bitten, its crown away from
its thrower's hand along the rope and lying 0.3 in over her rail, rolled 90 (two prongs hooked down over her rail toward them, one up).
--countdown=OUT.png (5.9.6): chests afloat with the time they have left over them, as Minecraft draws a name tag (FloatingCrate's
countdown: white, yellow in its last minute, red in its last ten seconds).
--ranks=OUT.png: the five ranks side by side (as a slot shows them, a three-quarter look afloat, the gold's and the diamond's glint as
it passes, and slot-sized).

Usage: python3 tools/crate_preview.py OUT.png [SHIP] [--icon=OUT_ICON.png] [--ranks=OUT_RANKS.png] [--countdown=OUT_TAGS.png]   (run python3 build.py first)
"""
import math
import os
import subprocess
import sys

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import fleet_view as fv  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ICON = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "textures", "item", "fleet", "crate_spear.png")
FLOAT_DEPTH = 0.32          # FloatingCrate.FLOAT_DEPTH
TIED = 1.32                 # SpearArt.TIED
MIDDLE = 0.4375             # CrateRenderer.MIDDLE
SPEED, GRAVITY, DRAG = 1.45, 0.045, 0.99  # CrateHook
OAK = np.array([0.60, 0.42, 0.22])
OAK_DARK = np.array([0.40, 0.26, 0.13])
LID = np.array([0.66, 0.47, 0.25])
IRON = np.array([0.66, 0.66, 0.70])
HEMP = np.array([0.62, 0.49, 0.31])


def rock(t, ident, reeled):
    """CrateRenderer.rock: a bob (blocks), a roll and a pitch (degrees)."""
    if reeled:
        return 0.0, 0.0, 0.0
    phase = (ident * 0.618034) % 1.0 * math.pi * 2.0
    return (math.sin(t * 0.09 + phase) * 0.045, math.sin(t * 0.07 + phase * 1.3) * 5.0,
            math.sin(t * 0.055 + phase * 0.7 + 1.1) * 3.5)


def box(lo, hi, colour, m, out):
    """A box (local corners lo, hi) through the 4x4 m, its six faces into out (the stand-in figure)."""
    x0, y0, z0 = lo
    x1, y1, z1 = hi
    c = np.array([[x0, y0, z0], [x1, y0, z0], [x1, y1, z0], [x0, y1, z0], [x0, y0, z1], [x1, y0, z1], [x1, y1, z1], [x0, y1, z1]])
    w = (m @ np.c_[c, np.ones(8)].T).T[:, :3]
    for idx, n in (((0, 1, 2, 3), (0, 0, -1)), ((5, 4, 7, 6), (0, 0, 1)), ((4, 0, 3, 7), (-1, 0, 0)), ((1, 5, 6, 2), (1, 0, 0)),
                   ((3, 2, 6, 7), (0, 1, 0)), ((4, 5, 1, 0), (0, -1, 0))):
        normal = m[:3, :3] @ np.array(n, float)
        out.append((w[list(idx)], np.asarray(colour, float), normal / max(1e-9, np.linalg.norm(normal))))


def dump(specs):
    """The game's quads for CrateDump's pieces: [(corners (4, 3), colours (4, 3), None)] (None: already lit)."""
    classes = os.path.join(ROOT, "build", "classes")
    out = os.path.join(ROOT, "build", "preview")
    os.makedirs(out, exist_ok=True)
    src = os.path.join(ROOT, "tools", "preview", "CrateDump.java")
    stamp = os.path.join(out, "CrateDump.class")
    if not os.path.exists(stamp) or os.path.getmtime(stamp) < os.path.getmtime(src):
        subprocess.run(["javac", "-nowarn", "-proc:none", "-cp", classes, "-d", out, src], check=True, capture_output=True)
    text = subprocess.run(["java", "-cp", out + os.pathsep + classes, "CrateDump", *specs], check=True, capture_output=True,
                          text=True).stdout
    faces = []
    for line in text.splitlines():
        v = line.split()
        corners = np.array([float(x) for x in v[:12]]).reshape(4, 3)
        cols = np.array([[(int(c, 16) >> 16 & 255) / 255.0, (int(c, 16) >> 8 & 255) / 255.0, (int(c, 16) & 255) / 255.0] for c in v[12:16]])
        faces.append((corners, cols, None))
    return faces


def chest(x, y, z, yaw, t, ident, reeled, rank=0, light=1.0):
    """CrateRenderer's spec for a floating chest at its foot (x, y, z)."""
    bob, roll, pitch = rock(t, ident, reeled)
    return f"chest:{rank}:{t}:{-yaw}:{roll}:{pitch}:{x}:{y + bob + MIDDLE}:{z}:{light}"


def spear(point, yaw, rise, light=1.0):
    """CrateHookRenderer's spec for the spear, its point at point."""
    return f"spear:{yaw}:{rise}:{point[0]}:{point[1]}:{point[2]}:{light}"


HOOK_TIED = 0.72  # HookArt.TIED (SHANK 0.6 + 2 x EYE 0.06)


def hook_spec(crown, yaw, rise, roll, light=1.0):
    """BoardingHookRenderer's spec for the grapnel, its crown at crown."""
    return f"hook:{yaw}:{rise}:{roll}:{crown[0]}:{crown[1]}:{crown[2]}:{light}"


def aim(frm, to):
    """The yaw and pitch (an arrow's, degrees) of the way from frm to to."""
    d = np.asarray(to, float) - np.asarray(frm, float)
    return math.degrees(math.atan2(d[0], d[2])), math.degrees(math.atan2(d[1], math.hypot(d[0], d[2])))


def hook_sheet(out, faces, deck, ship):
    """--hook: the boarding hook's scenes and close-ups (see the module's notes)."""
    tiles = []
    # C: bitten on her port rail amidships, its thrower halfway up out of the water on the taut rope
    # it bit low on her side (a block under her deck): held at her rail's height (BoardingHook.RAIL_SIT 0.55 over her deck)
    bit = np.array([-2.35, max(deck - 1.0, deck + 0.55), -0.6])
    me = np.array([-6.2, 1.4, -0.7])
    yaw_me = body_yaw_to(me, bit)
    scene = list(faces)
    figure(*me, yaw_me, scene)
    hd = hand(*me, yaw_me)
    yaw, rise = aim(hd, bit)
    # BoardingHookRenderer: caught, its crown INBOARD (0.3) in over her rail along the rope, rolled CAUGHT_ROLL (90)
    flat = np.array([bit[0] - hd[0], 0.0, bit[2] - hd[2]])
    crown = bit + flat / max(1e-6, np.linalg.norm(flat)) * 0.3
    scene += dump([hook_spec(crown, yaw, rise, 90.0)])
    tie = crown - forward(yaw, rise) * HOOK_TIED
    scene += thicken(rope(tie, hd, taut=True))
    fv.VIEWS.update({"hookquarter": (-118, 20), "hookrail": (-70, 25), "hookfly": (-150, 12), "hkside": (-90, 0),
                     "hkthree": (-130, 30), "hkcrown": (0, 10)})
    tiles.append(("C: bitten on her port rail, its thrower drawn up on the taut rope", fv.render(scene, [], "hookquarter", size=(900, 520),
                                                                                                sea=True)))
    tiles.append(("C: the grapnel close on her rail (prongs over it, toward the rope)",
                  fv.render(scene, [], "hookrail", size=(900, 520), sea=True, centre=crown, span=2.2)))
    # E: thrown from the water 12 blocks off, five ticks out, tumbling
    me_e = np.array([-12.0, 0.2, 2.0])
    target = np.array([0.0, deck - 1.0, 0.0])
    eye = me_e + np.array([0.0, 1.62, 0.0])
    look = (target - eye) / np.linalg.norm(target - eye)
    p = eye - np.array([0.0, 0.12, 0.0]) + look * 0.6
    v = look * 1.6 + np.array([0.0, 0.1, 0.0])  # Boarding.SPEED, the cast's lift
    for _ in range(5):
        p = p + v
        v = np.array([v[0] * 0.99, v[1] * 0.99 - 0.05, v[2] * 0.99])
    fy, fr = math.degrees(math.atan2(v[0], v[2])), math.degrees(math.atan2(v[1], math.hypot(v[0], v[2])))
    scene_e = list(faces)
    figure(*me_e, body_yaw_to(me_e, target), scene_e)
    scene_e += dump([hook_spec(p, fy, fr, 5 * 28.0)])
    scene_e += thicken(rope(p - forward(fy, fr) * HOOK_TIED, hand(*me_e, body_yaw_to(me_e, target)), taut=True))
    tiles.append(("E: thrown, tumbling in flight, its rope taut", fv.render(scene_e, [], "hookfly", size=(900, 520), sea=True,
                                                                          centre=(p + me_e) / 2.0, span=9.0)))
    # F: the grapnel alone, flying along +Z
    alone = dump([hook_spec(np.zeros(3), 0.0, 0.0, 0.0)])
    row = Image.new("RGB", (900, 520), (255, 255, 255))
    for i, view in enumerate(("hkside", "hkthree", "hkcrown")):
        img = fv.render(alone, [], view, size=(300, 520), sea=False, centre=np.array([0.0, 0.0, -0.33]), span=0.95)
        row.paste(img, (i * 300, 0))
    tiles.append(("F: the grapnel alone: side, three-quarter, crown on", row))
    sheet = Image.new("RGB", (1800, 1040), (255, 255, 255))
    for i, (label, img) in enumerate(tiles):
        ImageDraw.Draw(img).text((8, 6), f"{ship}: {label}", fill=(0, 0, 0))
        sheet.paste(img, ((i % 2) * 900, (i // 2) * 520))
    sheet.save(out)
    print(out)


def forward(yaw, rise):
    t, r = math.radians(yaw), math.radians(rise)
    return np.array([math.sin(t) * math.cos(r), math.sin(r), math.cos(t) * math.cos(r)])


def figure(x, y, z, body_yaw, out):
    """A stand-in figure (a player's proportions: 1.8 high) facing body_yaw (Minecraft's: 0 faces +z)."""
    m = fv.tr(x, y, z) @ fv.ry(math.radians(-body_yaw))
    skin, shirt, legs = (0.86, 0.66, 0.52), (0.20, 0.42, 0.62), (0.22, 0.22, 0.42)
    box((-0.25, 0.0, -0.125), (0.0, 0.75, 0.125), legs, m, out)
    box((0.0, 0.0, -0.125), (0.25, 0.75, 0.125), legs, m, out)
    box((-0.25, 0.75, -0.125), (0.25, 1.5, 0.125), shirt, m, out)
    box((-0.5, 0.75, -0.125), (-0.25, 1.5, 0.125), shirt, m, out)
    box((0.25, 0.75, -0.125), (0.5, 1.5, 0.125), shirt, m, out)
    box((-0.25, 1.5, -0.25), (0.25, 2.0, 0.25), skin, m, out)


def hand(x, y, z, body_yaw, height=1.8, side=1):
    """CrateHookRenderer.hand: the spear hand (right for a right-handed holder), at the waist's height, a little before them."""
    b = math.radians(body_yaw)
    fx, fz = -math.sin(b), math.cos(b)
    rx, rz = -math.cos(b) * side, -math.sin(b) * side
    return np.array([x + rx * 0.36 + fx * 0.3, y + height * 0.56, z + rz * 0.36 + fz * 0.3])


def rope(butt, hand_at, taut, n=24):
    """CrateHookRenderer.rope/point: the line's points from the butt to the hand."""
    d = hand_at - butt
    pts = []
    for i in range(n + 1):
        f = i / n
        y = d[1] * f if taut else (d[1] * f * f if d[1] > 0.0 else d[1] - d[1] * (1.0 - f) * (1.0 - f))
        pts.append(butt + np.array([d[0] * f, y, d[2] * f]))
    return [(pts[i], pts[i + 1], tuple(int(c * 255) for c in HEMP * (1.0 if i % 2 else 0.72))) for i in range(n)]


def body_yaw_to(frm, to):
    """Minecraft's yaw (0 faces +z, 90 faces -x) from frm toward to."""
    return math.degrees(math.atan2(-(to[0] - frm[0]), to[2] - frm[2]))


def thicken(lines, width=0.035):
    """fleet_view draws lines a pixel or two wide; the rope as thin quads too, so it reads at any zoom."""
    out = []
    for a, b, colour in lines:
        a, b = np.asarray(a, float), np.asarray(b, float)
        d = b - a
        side = np.cross(d, [0.0, 1.0, 0.0])
        if np.linalg.norm(side) < 1e-9:
            side = np.array([width, 0.0, 0.0])
        side = side / np.linalg.norm(side) * width
        up = np.cross(side, d)
        up = up / max(1e-9, np.linalg.norm(up)) * width
        col = np.array(colour, float) / 255.0
        for s in (side, up):
            out.append((np.array([a - s, a + s, b + s, b - s]), col, np.cross(d, s) / max(1e-9, np.linalg.norm(np.cross(d, s)))))
    return out


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    opts = dict(a[2:].split("=", 1) for a in sys.argv[1:] if a.startswith("--") and "=" in a)
    out = args[0]
    ship = args[1] if len(args) > 1 else "cinderfin_sloop"
    geo, tex = fv.pack(ship)
    bones, muzzles, points, hidden = fv.dump(ship, ["1", "0", "2", "0", "0", "0", "0", "99"])
    faces = fv.triangles(geo, tex, bones, hidden, 4.0)
    deck = 2.2 if ship == "cinderfin_sloop" else float(opts.get("deck", "2.2"))
    t = 37.0  # ticks into the chests' rocking
    if "hook" in opts:
        hook_sheet(opts["hook"], faces, deck, ship)
        return
    if "countdown" in opts:
        countdown(opts["countdown"])
        return

    # scene A: a figure at her port rail, its spear hooked into a chest 9 blocks off her port bow quarter; two more chests afloat
    me = np.array([-2.0, deck, -1.0])
    hooked_at = np.array([-10.5, -FLOAT_DEPTH, -4.0])
    yaw_me = body_yaw_to(me, hooked_at)
    scene = list(faces)
    figure(*me, yaw_me, scene)
    specs = [chest(*hooked_at, 20.0, t, 3, False, 1), chest(-8.0, -FLOAT_DEPTH, 4.5, 65.0, t, 7, False, 0),
             chest(-13.5, -FLOAT_DEPTH, 1.5, -30.0, t, 11, False, 2)]
    cast_yaw = body_yaw_to(me, hooked_at) * 1.0
    # its flight's yaw (atan2(vx, vz)) as it struck, then bitten: pitched -55 on the lid
    fly = hooked_at - me
    hook_yaw = math.degrees(math.atan2(fly[0], fly[2]))
    bob, _, _ = rock(t, 3, False)
    hook = hooked_at + np.array([0.0, 0.72, 0.0])
    specs.append(spear(hook, hook_yaw, -55.0))
    scene += dump(specs)
    butt = hook - forward(hook_yaw, -55.0) * TIED
    lines = rope(butt, hand(*me, yaw_me), taut=False)
    scene += thicken(lines)

    # scene B: the cast in flight (taut), six ticks out of the hand, at a chest off her starboard side
    me_b = np.array([2.0, deck, 1.0])
    target = np.array([12.0, -FLOAT_DEPTH, 3.0])
    yaw_b = body_yaw_to(me_b, target)
    look = target - (me_b + np.array([0.0, 1.62, 0.0]))
    look = look / np.linalg.norm(look)
    look = (look + np.array([0.0, 0.35, 0.0]))
    look /= np.linalg.norm(look)
    p = me_b + np.array([0.0, 1.62 - 0.12, 0.0]) + look * 0.6
    v = look * SPEED + np.array([0.0, 0.08, 0.0])
    for _ in range(5):
        p = p + v
        v = np.array([v[0] * DRAG, v[1] * DRAG - GRAVITY, v[2] * DRAG])
    across = math.hypot(v[0], v[2])
    fly_yaw, fly_rise = math.degrees(math.atan2(v[0], v[2])), math.degrees(math.atan2(v[1], across))
    scene_b = list(faces)
    figure(*me_b, yaw_b, scene_b)
    scene_b += dump([chest(*target, -40.0, t, 5, False, 0), spear(p, fly_yaw, fly_rise)])
    butt_b = p - forward(fly_yaw, fly_rise) * TIED
    scene_b += thicken(rope(butt_b, hand(*me_b, yaw_b), taut=True))

    fv.VIEWS.update({"quarter": (-118, 24), "chestlow": (-100, 8), "hookclose": (-60, 30), "castview": (60, 18)})
    tiles = [
        ("A: hooked, the line slack to her rail (port quarter)", fv.render(scene, [], "quarter", size=(900, 520), sea=True)),
        ("A: the hooked chest close (spear in its lid)", fv.render(scene, [], "hookclose", size=(900, 520), sea=True,
                                                                   centre=hook - np.array([0.0, 0.5, 0.0]), span=4.0)),
        ("A: afloat, a third under (low)", fv.render(scene, [], "chestlow", size=(900, 520), sea=True,
                                                     centre=np.array([-8.0, 0.0, 4.5]), span=3.0)),
        ("B: the cast in flight, its line taut", fv.render(scene_b, [], "castview", size=(900, 520), sea=True)),
    ]
    sheet = Image.new("RGB", (1800, 1040), (255, 255, 255))
    for i, (label, img) in enumerate(tiles):
        ImageDraw.Draw(img).text((8, 6), f"{ship}: {label}", fill=(0, 0, 0))
        sheet.paste(img, ((i % 2) * 900, (i // 2) * 520))
    sheet.save(out)
    print(out)
    if "ranks" in opts:
        ranks(opts["ranks"])
    if "icon" in opts:
        icon = Image.open(ICON).convert("RGBA")
        slot = Image.new("RGBA", (18 * 16 + 32, 18 * 16 + 32), (139, 139, 139, 255))
        d = ImageDraw.Draw(slot)
        d.rectangle([16, 16, 16 + 18 * 16 - 1, 16 + 18 * 16 - 1], fill=(139, 139, 139, 255), outline=(55, 55, 55, 255), width=16)
        big = icon.resize((16 * 16, 16 * 16), Image.NEAREST)
        slot.alpha_composite(big, (32, 32))
        small = Image.new("RGBA", (54, 54), (198, 198, 198, 255))
        ImageDraw.Draw(small).rectangle([18, 18, 35, 35], fill=(139, 139, 139, 255))
        small.alpha_composite(icon, (19, 19))
        small = small.resize((54 * 4, 54 * 4), Image.NEAREST)
        both = Image.new("RGBA", (slot.width + small.width + 16, max(slot.height, small.height)), (255, 255, 255, 255))
        both.alpha_composite(slot, (0, 0))
        both.alpha_composite(small, (slot.width + 16, 0))
        both.convert("RGB").save(opts["icon"])
        print(opts["icon"])


TAG_PIXEL = 0.025         # EntityRenderer.renderNameTag: a font pixel in blocks
TAG_OVER = 0.875 + 0.5    # its foot to the tag: the chest's height (0.875) and Minecraft's half block over it
COLOURS = {"f": (255, 255, 255), "e": (255, 255, 85), "c": (255, 85, 85)}  # Minecraft's white, yellow and red


def countdown_text(ticks):
    """ChestArt.countdown and countdownColour: m:ss rounded up, white, yellow in the last minute, red in the last ten seconds."""
    seconds = (max(0, ticks) + 19) // 20
    colour = "c" if ticks <= 200 else "e" if ticks <= 1200 else "f"
    return f"{seconds // 60}:{seconds % 60:02d}", colour


def countdown(out):
    """--countdown=OUT.png: chests afloat and one ashore, each with the countdown over it as Minecraft draws a name tag (its text 9 font
    pixels tall at 0.025 a pixel, a quarter-black box a pixel round it), seen from a player's height a few blocks off and close up."""
    from PIL import ImageFont
    t = 37.0
    chests = [((0.0, -FLOAT_DEPTH, 0.0), 6000, 0), ((2.6, -FLOAT_DEPTH, 1.2), 3020, 1), ((-2.4, -FLOAT_DEPTH, 1.8), 1180, 2),
              ((-0.6, -FLOAT_DEPTH, 3.6), 140, 3)]
    fv.VIEWS.update({"tags": (-160, 16), "tagclose": (-170, 10)})
    font = ImageFont.load_default()
    tiles = []
    for view, centre, span, label in (("tags", np.array([0.0, 0.6, 1.6]), 9.0, "afloat: 5:00, 2:31, 0:59 (yellow), 0:07 (red)"),
                                      ("tagclose", np.array([0.0, 0.7, 0.0]), 3.2, "close: a fresh chest's 5:00")):
        specs = [chest(*at, 20.0 + 50.0 * k, t, 3 + k, False, rank) for k, (at, ticks, rank) in enumerate(chests)]
        faces = dump(specs)
        img = fv.render(faces, [], view, size=(900, 520), sea=True, centre=centre, span=span)
        # the same projection as fv.render with a centre: to place each tag
        c = fv.project(np.array([centre]), view)[0]
        lo, hi = c - span / 2, c + span / 2
        scale = min((900 - 20) / (hi[0] - lo[0]), (520 - 20) / (hi[1] - lo[1]))
        ox = 900 / 2 - (lo[0] + hi[0]) / 2 * scale
        oy = 520 / 2 + (lo[1] + hi[1]) / 2 * scale
        layer = Image.new("RGBA", img.size, (0, 0, 0, 0))
        d = ImageDraw.Draw(layer)
        for at, ticks, rank in chests:
            bob, _, _ = rock(t, 0, False)
            p = fv.project(np.array([[at[0], at[1] + TAG_OVER + bob, at[2]]]), view)[0]
            sx, sy = ox + p[0] * scale, oy - p[1] * scale
            text, colour = countdown_text(ticks)
            px = TAG_PIXEL * scale  # screen pixels a font pixel
            width = sum(2 if ch == ":" else 6 for ch in text) - 1
            d.rectangle([sx - (width / 2 + 1) * px, sy - 1 * px, sx + (width / 2 + 1) * px, sy + 8 * px], fill=(0, 0, 0, 64))
            glyph = Image.new("RGBA", (width + 4, 12), (0, 0, 0, 0))
            ImageDraw.Draw(glyph).text((0, -1), text, fill=COLOURS[colour] + (255,), font=font)
            glyph = glyph.resize((max(1, int(glyph.width * px)), max(1, int(glyph.height * px))), Image.NEAREST)
            layer.alpha_composite(glyph, (int(sx - width / 2 * px), int(sy)))
        img = Image.alpha_composite(img.convert("RGBA"), layer).convert("RGB")
        ImageDraw.Draw(img).text((8, 6), label, fill=(0, 0, 0))
        tiles.append(img)
    sheet = Image.new("RGB", (900, 1040), (255, 255, 255))
    for i, img in enumerate(tiles):
        sheet.paste(img, (0, i * 520))
    sheet.save(out)
    print(out)


NAMES = ("common", "uncommon", "rare", "legendary", "mythical")


def ranks(out):
    """The five ranks side by side: as a slot shows them (Minecraft's chest's slot look: 30 down, 45 round), a three-quarter look as they
    float, their fronts, the legendary's and the mythical's glint at four moments of its pass, and slot-sized (32 and 16 pixels)."""
    fv.VIEWS.update({"slot": (-45 - 180, 30), "afloat": (-150, 18), "front": (180, 12)})
    rows = [("as a slot shows them", "slot", 20.0), ("three-quarter, afloat", "afloat", 20.0), ("their fronts", "front", 20.0)]
    sheet = Image.new("RGB", (1500, 300 * 3 + 300 + 120), (255, 255, 255))
    y = 0
    for label, view, t in rows:
        for k in range(5):
            img = fv.render(dump([f"chest:{k}:{t}:0:0:0:0:0:0:1.0"]), [], view, size=(300, 300), span=1.35, centre=np.zeros(3))
            d = ImageDraw.Draw(img)
            d.text((8, 6), f"{NAMES[k]}: {label}" if k == 0 else NAMES[k], fill=(0, 0, 0))
            sheet.paste(img, (k * 300, y))
        y += 300
    for i, (k, period) in enumerate(((3, 90.0), (4, 60.0))):
        for j, f in enumerate((0.3, 0.45, 0.6)):
            img = fv.render(dump([f"chest:{k}:{period * f}:0:0:0:0:0:0:1.0"]), [], "slot", size=(250, 300), span=1.35,
                            centre=np.zeros(3))
            if j == 0:
                ImageDraw.Draw(img).text((8, 6), f"{NAMES[k]}: its glint passing", fill=(0, 0, 0))
            sheet.paste(img, (i * 750 + j * 250, y))
    y += 300
    # slot-sized: each alone at 32 and 16 pixels on a slot's grey, then shown 2 and 4 times bigger
    x = 10
    for k in range(5):
        one = dump([f"chest:{k}:20:0:0:0:0:0:0:1.0"])
        for px, up in ((32, 2), (16, 4)):
            img = fv.render(one, [], "slot", size=(px * 4, px * 4), transparent=True, span=1.5, centre=np.zeros(3))
            img = img.resize((px, px), Image.LANCZOS)
            slot = Image.new("RGBA", (px, px), (139, 139, 139, 255))
            slot.alpha_composite(img)
            big = slot.convert("RGB").resize((px * up, px * up), Image.NEAREST)
            sheet.paste(big, (x, y + 20))
            x += big.width + 8
        x += 60
    sheet.save(out)
    print(out)


if __name__ == "__main__":
    main()
