#!/usr/bin/env python3
"""5.3.8: the sea's own ships as they come up (server/SeaShipsServer): each hull of both sides fully fitted, her texture painted with her
original paint, heraldic sails and her crew's random flag (fleet/SeaFlags, through tools/preview/SeaShipDump.java and the game's own
fleet/ShipLook.compose), drawn by tools/fleet_view.py from the port bow, her name under her, side by side on one sheet.

Usage: python3 tools/sea_ship_preview.py OUT.png [seed ...]   (default seeds 1 2 3; one row per seed, the six hulls across)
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
    out = sys.argv[1]
    seeds = [int(s) for s in sys.argv[2:]] or [1, 2, 3]
    classes = os.path.join(ROOT, "build", "classes")
    jars = sorted(glob.glob(os.path.join(ROOT, "build", "hexpiece-*.jar")), key=os.path.getmtime)
    cp = classes + os.pathsep + jars[-1]
    work = tempfile.mkdtemp(prefix="sea_ships_")
    subprocess.run(["javac", "-proc:none", "-cp", cp, "-d", work, os.path.join(ROOT, "tools", "preview", "SeaShipDump.java")],
                   check=True, capture_output=True)
    names = {}
    args = [f"{hull}:{side}:{seed}" for seed in seeds for hull, side in HULLS]
    text = subprocess.run(["java", "-cp", work + os.pathsep + cp, "SeaShipDump", work] + args, check=True, capture_output=True,
                          text=True).stdout
    for line in text.splitlines():
        key, name = line.split("\t")
        names[key] = name
    tiles = []
    for seed in seeds:
        row = []
        for hull, side in HULLS:
            shot = os.path.join(work, f"{hull}-{seed}-view.png")
            subprocess.run([sys.executable, os.path.join(ROOT, "tools", "fleet_view.py"), shot, hull, "--views=three", "--fit=all",
                            "--fine=4", "--sea=1", f"--atlas={os.path.join(work, f'{hull}-{seed}.png')}"], check=True,
                           capture_output=True)
            img = Image.open(shot).convert("RGB")
            img.thumbnail((420, 420))
            tile = Image.new("RGB", (420, TILE_H), (24, 30, 40))
            tile.paste(img, ((420 - img.width) // 2, 0))
            ImageDraw.Draw(tile).text((10, TILE_H - 20), f"{names[f'{hull}-{seed}']}  ({hull}, seed {seed})", fill=(235, 235, 235))
            row.append(tile)
        tiles.append(row)
    sheet = Image.new("RGB", (420 * len(HULLS), TILE_H * len(seeds)), (0, 0, 0))
    for r, row in enumerate(tiles):
        for c, tile in enumerate(row):
            sheet.paste(tile, (c * 420, r * TILE_H))
    sheet.save(out)
    print(out)


if __name__ == "__main__":
    main()
