#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.3.8: the sea's own ships as they come up (server/SeaShipsServer): each hull of both sides fully fitted, her texture painted with her
original paint, heraldic sails and her crew's random flag (fleet/SeaFlags, through tools/preview/SeaShipDump.java and the game's own
fleet/ShipLook.compose), drawn by tools/fleet_view.py from the port bow, her name under her, side by side on one sheet.

5.5.1: --civilian: the passenger ships instead (the sloops and brigs of both lines: no guns, a merchant's flag on her ensign and sails, a merchant's name).

Usage: python3 tools/sea_ship_preview.py OUT.png [seed ...] [--civilian]   (default seeds 1 2 3; one row per seed, the hulls across)
Run python3 build.py first (build/classes and the built jar).
"""
import glob
import os
import subprocess
import sys
import tempfile

from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
HULLS = [("cinderfin_sloop", "pirate"), ("pirate_brig", "pirate"), ("vermilion_wyrm", "pirate"),
         ("tern_patrol_cutter", "marine"), ("marine_patrol_brig", "marine"), ("g8_breakwater", "marine")]
TILE_H = 280


def main():
    civilian = "--civilian" in sys.argv
    argv = [a for a in sys.argv[1:] if not a.startswith("--")]
    out = argv[0]
    seeds = [int(s) for s in argv[1:]] or [1, 2, 3]
    hulls = [(h, "civilian") for h, side in HULLS if h not in ("vermilion_wyrm", "g8_breakwater")] if civilian else HULLS
    classes = os.path.join(ROOT, "build", "classes")
    jars = sorted(glob.glob(os.path.join(ROOT, "build", "hexpiece-*.jar")), key=os.path.getmtime)
    cp = classes + os.pathsep + jars[-1]
    work = tempfile.mkdtemp(prefix="sea_ships_")
    subprocess.run(["javac", "-proc:none", "-cp", cp, "-d", work, os.path.join(ROOT, "tools", "preview", "SeaShipDump.java")],
                   check=True, capture_output=True)
    names = {}
    fits = {}
    args = [f"{hull}:{side}:{seed}" for seed in seeds for hull, side in hulls]
    text = subprocess.run(["java", "-cp", work + os.pathsep + cp, "SeaShipDump", work] + args, check=True, capture_output=True,
                          text=True).stdout
    for line in text.splitlines():
        key, name, fit = line.split("\t")
        names[key] = name
        fits[key] = fit
    tiles = []
    for seed in seeds:
        row = []
        for hull, side in hulls:
            shot = os.path.join(work, f"{hull}-{seed}-view.png")
            subprocess.run([sys.executable, os.path.join(ROOT, "tools", "fleet_view.py"), shot, hull, "--views=three",
                            "--fit=" + (fits[f"{hull}-{seed}"] if civilian else "all"),
                            "--fine=4", "--sea=1", f"--atlas={os.path.join(work, f'{hull}-{seed}.png')}"], check=True,
                           capture_output=True)
            img = Image.open(shot).convert("RGB")
            img.thumbnail((420, 420))
            tile = Image.new("RGB", (420, TILE_H), (24, 30, 40))
            tile.paste(img, ((420 - img.width) // 2, 0))
            ImageDraw.Draw(tile).text((10, TILE_H - 20), f"{names[f'{hull}-{seed}']}  ({hull}, seed {seed})", fill=(235, 235, 235))
            row.append(tile)
        tiles.append(row)
    sheet = Image.new("RGB", (420 * len(hulls), TILE_H * len(seeds)), (0, 0, 0))
    for r, row in enumerate(tiles):
        for c, tile in enumerate(row):
            sheet.paste(tile, (c * 420, r * TILE_H))
    sheet.save(out)
    print(out)


if __name__ == "__main__":
    main()
