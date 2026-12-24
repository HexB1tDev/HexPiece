#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Where every face of the sea's people has its cheeks, for the blush drawn on them afterwards (cosy/CosyBody.blush).

The shut-eyes overlays (textures/piece/npc/<side>_<look>_closed.png) cover each eye exactly, so their lowest painted row is the foot of the
eye; the blush goes right under it, where the picture has bare skin and neither hair nor anything worn over the face. Written to
src/main/java/com/hexhaki/piece/npc/FaceTable.java: a row a look, in the model's pixels from the top of the face (0 to 8) and from its
middle (-4 to 4).

Usage: python3 tools/face_table.py [--check] [--sheet OUT.png]
"""
import glob
import os
import sys

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from notice import JAVA_HEADER  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
NPC = os.path.join(ROOT, "src/main/resources/assets/hexhaki/textures/piece/npc")
JAVA = os.path.join(ROOT, "src/main/java/com/hexhaki/piece/npc/FaceTable.java")


def near(a, b, off=46):
    return a[3] > 200 and b[3] > 200 and max(abs(a[i] - b[i]) for i in range(3)) <= off


def cheeks(name):
    """The foot of the eyes of look {name}, and on either side where its bare cheek begins and ends ([foot, left, left, right, right])."""
    shut = Image.open(os.path.join(NPC, name + "_closed.png")).convert("RGBA")
    skin = Image.open(os.path.join(NPC, name + ".png")).convert("RGBA")
    k = shut.width // 64
    s = skin.width // 64
    eyes = shut.load()
    px = skin.load()
    rows = [y for y in range(8 * k, 16 * k) for x in range(8 * k, 16 * k) if eyes[x, y][3] > 0]
    foot = (max(rows) + 1) / k - 8.0
    top = int(min(foot, 7.0) * s)
    # the colour of the skin: between the eyes and under them, down the middle of the face
    middle = sorted((px[x, 8 * s + y] for y in range(top - s, min(8 * s, top + s)) for x in range(11 * s, 13 * s)), key=lambda c: sum(c[:3]))
    tone = middle[len(middle) * 2 // 3]
    out = [min(foot, 7.0)]
    for side in (-1, 1):
        bare = []
        for step in range(int(0.5 * s), 4 * s):  # from the nose outward
            x = 4 * s + step if side > 0 else 4 * s - 1 - step
            column = [(px[8 * s + x, 8 * s + y], px[40 * s + x, 8 * s + y]) for y in range(top, min(8 * s, top + s))]
            if all(near(face, tone) and over[3] < 40 for face, over in column):
                bare.append(step)
            elif bare and step >= 2 * s:
                break
            else:
                bare = []
        # the outer two pixels of what is bare, one short of the face's edge where there is room
        until = min((bare[-1] + 1) / s, 3.5) if bare else 0.0
        start = max(bare[0] / s, until - 2.0) if bare else 0.0
        if until - start < 0.75:
            start = until = 0.0
        out += [start, until] if side > 0 else [-until, -start]
    return out


def table(side):
    looks = len(glob.glob(os.path.join(NPC, side + "_[0-9]*_closed.png")))
    return [cheeks(f"{side}_{look}") for look in range(looks)]


def source():
    out = [JAVA_HEADER.rstrip("\n"), "package com.hexhaki.piece.npc;", "", "/**",
           " * Written by tools/face_table.py (never by hand): where the bare cheeks of every look are, as its pictures have them. A row a look: how far",
           " * down the face its eyes end (the model's pixels, 0 its top, 8 its chin), then where the cheek on its right begins and ends (from the middle",
           " * of the face, -4 to 4) and the one on its left; nothing where hair hangs over it.", " */", "public final class FaceTable {"]
    for side in ("civilian", "marine", "pirate"):
        out.append(f"    private static final float[][] {side.upper()} = {{")
        rows = ["{" + ", ".join(f"{v + 0.0:.1f}F" for v in row) + "}," for row in table(side)]
        for i in range(0, len(rows), 4):
            out.append("        " + " ".join(rows[i:i + 4]))
        out.append("    };")
    out += ["    /** Of a face that is none of these. */", "    public static final float[] PLAIN = {6.0F, -3.5F, -1.5F, 1.5F, 3.5F};", "",
            "    private FaceTable() {", "    }", "",
            "    /** The cheeks of a townsperson's look. */", "    public static float[] civilian(int look) {",
            "        return CIVILIAN[Math.floorMod(look, CIVILIAN.length)];", "    }", "",
            "    /** ... and of a fighter's. */", "    public static float[] fighter(boolean marine, int look) {",
            "        float[][] own = marine ? MARINE : PIRATE;", "        return own[Math.floorMod(look, own.length)];", "    }", "}", ""]
    return "\n".join(out)


def sheet(path):
    """Every face with its blush on it, eyes open and shut, to look at."""
    names = [f"{side}_{look}" for side in ("civilian", "marine", "pirate") for look in range(len(table(side)))]
    big = 80
    columns = 20
    out = Image.new("RGB", (columns * (big + 4), ((len(names) * 2 + columns - 1) // columns) * (big + 4)), (40, 60, 90))
    for i, name in enumerate(names):
        for shut in (0, 1):
            im = Image.open(os.path.join(NPC, name + ".png")).convert("RGBA")
            k = im.width // 64
            face = im.crop((8 * k, 8 * k, 16 * k, 16 * k)).resize((big, big), 0)
            c = cheeks(name)
            if shut:
                lid = Image.open(os.path.join(NPC, name + "_closed.png")).convert("RGBA")
                face.alpha_composite(lid.crop((8 * k, 8 * k, 16 * k, 16 * k)).resize((big, big), 0))
            red = Image.new("RGBA", (big, big))
            for a, b in (c[1:3], c[3:5]):
                if b > a:
                    red.paste((255, 90, 110, 107), (int((4 + a) * 10), int(c[0] * 10), int((4 + b) * 10), int(min(8, c[0] + 1) * 10)))
            face.alpha_composite(red)
            face.alpha_composite(im.crop((40 * k, 8 * k, 48 * k, 16 * k)).resize((big, big), 0))
            at = i * 2 + shut
            out.paste(face.convert("RGB"), (at % columns * (big + 4) + 2, at // columns * (big + 4) + 2))
    out.save(path)


def main():
    if "--check" in sys.argv:
        with open(JAVA, encoding="utf-8") as handle:
            if handle.read() != source():
                raise SystemExit("face_table: FaceTable.java is not what the pictures say (run python3 tools/face_table.py)")
        print("face_table: ok")
        return
    if "--sheet" in sys.argv:
        sheet(sys.argv[sys.argv.index("--sheet") + 1])
        return
    with open(JAVA, "w", encoding="utf-8") as handle:
        handle.write(source())


if __name__ == "__main__":
    main()
