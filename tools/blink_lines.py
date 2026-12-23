#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The shut eyes of every NPC's face as one clear, dark, even line an eye ("- -"), so that a blink reads from across a street.

The shut-eyes overlays (textures/piece/npc/*_closed.png) lay a lid of the face's own skin over each eye with a line across it. On many
faces that line was a shade of the skin, or only two dots at its ends. This evens them: in each half of the face the overlay's darkest
row is the line, and it is drawn whole, in one warm dark colour, over the width of the eye; a smudge of the open eye's shadow under it
takes the lid's colour. Running it twice changes nothing. tools/npc_skins.py calls lash() on every face it writes.

Usage: python3 tools/blink_lines.py
"""
import glob
import os

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
NPC = os.path.join(ROOT, "src/main/resources/assets/hexhaki/textures/piece/npc")
LASH = (46, 28, 30, 255)


def light(c):
    return sum(c[:3]) / 3.0


def lash(shut):
    """The overlay {shut} (a skin sheet) with an even dark line across each shut eye."""
    k = shut.width // 64
    px = shut.load()
    for half in (0, 1):
        x0, x1 = (8 + 4 * half) * k, (12 + 4 * half) * k
        rows = {}
        for y in range(8 * k, 16 * k):
            on = [x for x in range(x0, x1) if px[x, y][3] > 0]
            if on:
                rows[y] = on
        if not rows:
            continue
        lid = sorted(light(px[x, y]) for y, on in rows.items() for x in on)
        lid = lid[len(lid) * 2 // 3]
        dark = {y: [x for x in on if light(px[x, y]) < 0.72 * lid] for y, on in rows.items()}
        # the lowest of the rows about as dark as the darkest: a brow drawn on the lid is above the line, never under it
        most = max((len(d) for d in dark.values()), default=0)
        if most == 0:
            continue
        line = max(y for y, d in dark.items() if len(d) >= max(1, most - k // 2))
        across = range(min(dark[line]), max(dark[line]) + 1)
        for x in across:
            px[x, line] = LASH
        under = line + 1
        for x in dark.get(under, []):
            above = px[x, line - 1]
            if above[3] > 0:
                px[x, under] = above
    return shut


def main():
    files = sorted(glob.glob(os.path.join(NPC, "*_closed.png")))
    changed = 0
    for path in files:
        old = Image.open(path).convert("RGBA")
        new = lash(old.copy())
        if new.tobytes() != old.tobytes():
            new.save(path)
            changed += 1
    print(f"blink_lines: {changed} of {len(files)} shut eyes redrawn")


if __name__ == "__main__":
    main()
